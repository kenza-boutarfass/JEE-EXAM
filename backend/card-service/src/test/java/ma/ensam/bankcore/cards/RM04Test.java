package ma.ensam.bankcore.cards;

import ma.ensam.bankcore.cards.domain.CardStatus;
import ma.ensam.bankcore.cards.dto.CardDtos;
import ma.ensam.bankcore.cards.service.CardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests RM-04 et F-15 à F-18 :
 * - dépassement du plafond hebdomadaire refusé + proposition d'augmentation temporaire,
 * - acceptation de l'augmentation temporaire autorise le paiement,
 * - carte expirée ou en opposition jamais autorisée,
 * - historique des transactions par carte.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:card-rm04-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class RM04Test {

    @Autowired
    private CardService cardService;

    @Test
    void paymentAboveWeeklyLimitIsRefusedWithTemporaryIncreaseProposal() {
        CardDtos.CardResponse card = cardService.createCard(new CardDtos.CreateCardRequest(
                10L, 100L, "Salma Idrissi", new BigDecimal("3000.00"), LocalDate.now().plusYears(2)
        ));

        // 1er paiement 2000 MAD -> autorisé
        CardDtos.PaymentAuthorizeResponse first = cardService.authorizePayment(
                card.id(), new CardDtos.PaymentAuthorizeRequest(new BigDecimal("2000.00"), "MAD", "Marjane", "MAR")
        );
        assertTrue(first.approved());
        assertEquals("APPROVED", first.decisionCode());

        // 2e paiement 1500 MAD (total 3500 > 3000) -> refusé + proposition d'augmentation temporaire
        CardDtos.PaymentAuthorizeResponse refused = cardService.authorizePayment(
                card.id(), new CardDtos.PaymentAuthorizeRequest(new BigDecimal("1500.00"), "MAD", "Electroplanet", "MAR")
        );
        assertFalse(refused.approved());
        assertEquals("WEEKLY_LIMIT_EXCEEDED", refused.decisionCode());
        assertTrue(refused.temporaryIncreaseProposed());
        assertNotNull(refused.proposedTemporaryLimit());
        assertTrue(refused.proposedTemporaryLimit().compareTo(new BigDecimal("3500.00")) >= 0);

        // Le client accepte l'augmentation temporaire -> le paiement passe
        cardService.applyTemporaryLimit(
                card.id(), new CardDtos.TemporaryLimitRequest(refused.proposedTemporaryLimit(), 48)
        );
        CardDtos.PaymentAuthorizeResponse approvedAfterIncrease = cardService.authorizePayment(
                card.id(), new CardDtos.PaymentAuthorizeRequest(new BigDecimal("1500.00"), "MAD", "Electroplanet", "MAR")
        );
        assertTrue(approvedAfterIncrease.approved());

        // F-18 : historique des 3 tentatives enregistré
        List<CardDtos.CardTransactionResponse> history = cardService.transactions(card.id());
        assertEquals(3, history.size());
    }

    @Test
    void expiredCardIsNeverAuthorizedAndTriggersExpirationAlert() {
        CardDtos.CardResponse expired = cardService.createCard(new CardDtos.CreateCardRequest(
                11L, 101L, "Omar Tazi", new BigDecimal("5000.00"), LocalDate.now().minusDays(1)
        ));

        CardDtos.PaymentAuthorizeResponse res = cardService.authorizePayment(
                expired.id(), new CardDtos.PaymentAuthorizeRequest(new BigDecimal("100.00"), "MAD", "Cafe", "MAR")
        );
        assertFalse(res.approved());
        assertEquals("CARD_EXPIRED", res.decisionCode());
        assertTrue(res.expirationAlert());
        assertFalse(res.temporaryIncreaseProposed());
    }

    @Test
    void cardInOppositionIsNeverAuthorized() {
        CardDtos.CardResponse card = cardService.createCard(new CardDtos.CreateCardRequest(
                12L, 102L, "Nadia Alami", new BigDecimal("5000.00"), LocalDate.now().plusYears(1)
        ));
        cardService.updateStatus(card.id(), CardStatus.OPPOSITION);

        CardDtos.PaymentAuthorizeResponse res = cardService.authorizePayment(
                card.id(), new CardDtos.PaymentAuthorizeRequest(new BigDecimal("50.00"), "MAD", "Pharmacie", "MAR")
        );
        assertFalse(res.approved());
        assertEquals("CARD_IN_OPPOSITION", res.decisionCode());
        assertFalse(res.temporaryIncreaseProposed());
    }
}
