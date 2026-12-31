package ma.ensam.bankcore.cards.service;

import ma.ensam.bankcore.cards.domain.BankCard;
import ma.ensam.bankcore.cards.domain.CardStatus;
import ma.ensam.bankcore.cards.domain.CardTransaction;
import ma.ensam.bankcore.cards.dto.CardDtos;
import ma.ensam.bankcore.cards.repository.BankCardRepository;
import ma.ensam.bankcore.cards.repository.CardTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Service métier de card-service (F-15 à F-18 et RM-04) :
 * - gestion cartes, plafonds et statuts (ACTIVE, BLOCKED, OPPOSITION) ;
 * - autorisation simulée avec contrôle strict RM-04 (plafond hebdomadaire + proposition
 *   d'augmentation temporaire ; carte expirée ou en opposition jamais autorisée) ;
 * - alertes plafond & expiration et historique des transactions.
 */
@Service
public class CardService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CardService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Duration WEEK = Duration.ofDays(7);

    private final BankCardRepository cardRepository;
    private final CardTransactionRepository transactionRepository;
    private final Clock clock;

    public CardService(
            BankCardRepository cardRepository,
            CardTransactionRepository transactionRepository,
            Clock clock
    ) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.clock = clock;
    }

    @Transactional
    public CardDtos.CardResponse createCard(CardDtos.CreateCardRequest request) {
        String maskedPan = String.format("4532-XXXX-XXXX-%04d", RANDOM.nextInt(10000));
        BankCard card = new BankCard(
                request.clientId(),
                request.accountId(),
                maskedPan,
                request.holderName(),
                request.weeklyLimit().setScale(2, RoundingMode.HALF_UP),
                request.expiryDate()
        );
        return CardDtos.CardResponse.from(cardRepository.save(card));
    }

    @Transactional(readOnly = true)
    public List<CardDtos.CardResponse> listByClient(Long clientId) {
        return cardRepository.findByClientIdOrderByIdDesc(clientId)
                .stream()
                .map(CardDtos.CardResponse::from)
                .toList();
    }

    @Transactional
    public CardDtos.CardResponse updateStatus(Long cardId, CardStatus newStatus) {
        BankCard card = findCard(cardId);
        card.updateStatus(newStatus);
        return CardDtos.CardResponse.from(cardRepository.save(card));
    }

    @Transactional
    public CardDtos.CardResponse applyTemporaryLimit(Long cardId, CardDtos.TemporaryLimitRequest request) {
        BankCard card = findCard(cardId);
        Instant expiresAt = Instant.now(clock).plus(Duration.ofHours(request.durationHours()));
        card.applyTemporaryLimit(request.newTemporaryLimit().setScale(2, RoundingMode.HALF_UP), expiresAt);
        return CardDtos.CardResponse.from(cardRepository.save(card));
    }

    @Transactional
    public CardDtos.PaymentAuthorizeResponse authorizePayment(Long cardId, CardDtos.PaymentAuthorizeRequest req) {
        BankCard card = findCard(cardId);
        Instant now = Instant.now(clock);
        LocalDate today = now.atZone(ZoneOffset.UTC).toLocalDate();
        BigDecimal amount = req.amount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal spentThisWeek = transactionRepository.sumApprovedSince(cardId, now.minus(WEEK));
        BigDecimal effectiveLimit = card.effectiveWeeklyLimit(now);

        // RM-04 : carte en opposition ou bloquée jamais autorisée
        if (card.getStatus() == CardStatus.OPPOSITION) {
            return decline(card, req, amount, spentThisWeek, effectiveLimit,
                    "CARD_IN_OPPOSITION", "Paiement refusé : carte en opposition", false, null, false, now);
        }
        if (card.getStatus() == CardStatus.BLOCKED) {
            return decline(card, req, amount, spentThisWeek, effectiveLimit,
                    "CARD_BLOCKED", "Paiement refusé : carte bloquée", false, null, false, now);
        }

        // RM-04 : carte expirée jamais autorisée + alerte expiration (F-17)
        if (card.isExpiredAt(today)) {
            LOGGER.warn("ALERTE EXPIRATION (F-17) : carte #{} expirée le {}", cardId, card.getExpiryDate());
            return decline(card, req, amount, spentThisWeek, effectiveLimit,
                    "CARD_EXPIRED", "Paiement refusé : carte expirée le " + card.getExpiryDate(),
                    false, null, true, now);
        }

        boolean expiringSoon = card.isExpiringSoonAt(today);
        if (expiringSoon) {
            LOGGER.info("ALERTE EXPIRATION PROCHE (F-17) : carte #{} expire le {}", cardId, card.getExpiryDate());
        }

        // RM-04 : dépassement du plafond hebdomadaire -> refus + proposition d'augmentation temporaire
        BigDecimal projected = spentThisWeek.add(amount);
        if (projected.compareTo(effectiveLimit) > 0) {
            BigDecimal proposed = projected.multiply(new BigDecimal("1.10")).setScale(2, RoundingMode.HALF_UP);
            LOGGER.warn("ALERTE PLAFOND (F-17 / RM-04) : carte #{} plafond {} dépassé ({} demandé), proposition={}",
                    cardId, effectiveLimit, projected, proposed);
            return decline(card, req, amount, spentThisWeek, effectiveLimit,
                    "WEEKLY_LIMIT_EXCEEDED",
                    "Plafond hebdomadaire dépassé. Augmentation temporaire proposée à " + proposed + " MAD.",
                    true, proposed, expiringSoon, now);
        }

        CardTransaction tx = transactionRepository.save(new CardTransaction(
                cardId, amount, req.currency().toUpperCase(), req.merchantName(), req.countryCode(),
                true, "APPROVED", now
        ));
        return new CardDtos.PaymentAuthorizeResponse(
                tx.getId(), cardId, true, "APPROVED", "Paiement autorisé",
                projected, effectiveLimit, false, null, expiringSoon
        );
    }

    @Transactional(readOnly = true)
    public List<CardDtos.CardTransactionResponse> transactions(Long cardId) {
        findCard(cardId);
        return transactionRepository.findByCardIdOrderByOccurredAtDescIdDesc(cardId)
                .stream()
                .map(CardDtos.CardTransactionResponse::from)
                .toList();
    }

    private CardDtos.PaymentAuthorizeResponse decline(
            BankCard card,
            CardDtos.PaymentAuthorizeRequest req,
            BigDecimal amount,
            BigDecimal spentThisWeek,
            BigDecimal effectiveLimit,
            String code,
            String message,
            boolean proposeTemp,
            BigDecimal proposedLimit,
            boolean expirationAlert,
            Instant now
    ) {
        CardTransaction tx = transactionRepository.save(new CardTransaction(
                card.getId(), amount, req.currency().toUpperCase(), req.merchantName(), req.countryCode(),
                false, code, now
        ));
        return new CardDtos.PaymentAuthorizeResponse(
                tx.getId(), card.getId(), false, code, message,
                spentThisWeek, effectiveLimit, proposeTemp, proposedLimit, expirationAlert
        );
    }

    private BankCard findCard(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new NoSuchElementException("Card " + cardId + " not found"));
    }
}
