package ma.ensam.bankcore.cards.api;

import jakarta.validation.Valid;
import ma.ensam.bankcore.cards.dto.CardDtos;
import ma.ensam.bankcore.cards.service.CardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cards")
public class CardController {
    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardDtos.CardResponse create(@Valid @RequestBody CardDtos.CreateCardRequest request) {
        return cardService.createCard(request);
    }

    @GetMapping("/client/{clientId}")
    public List<CardDtos.CardResponse> listByClient(@PathVariable Long clientId) {
        return cardService.listByClient(clientId);
    }

    @PatchMapping("/{cardId}/status")
    public CardDtos.CardResponse updateStatus(
            @PathVariable Long cardId,
            @Valid @RequestBody CardDtos.StatusUpdateRequest request
    ) {
        return cardService.updateStatus(cardId, request.status());
    }

    @PatchMapping("/{cardId}/temporary-limit")
    public CardDtos.CardResponse applyTemporaryLimit(
            @PathVariable Long cardId,
            @Valid @RequestBody CardDtos.TemporaryLimitRequest request
    ) {
        return cardService.applyTemporaryLimit(cardId, request);
    }

    @PostMapping("/{cardId}/authorize")
    public CardDtos.PaymentAuthorizeResponse authorize(
            @PathVariable Long cardId,
            @Valid @RequestBody CardDtos.PaymentAuthorizeRequest request
    ) {
        return cardService.authorizePayment(cardId, request);
    }

    @GetMapping("/{cardId}/transactions")
    public List<CardDtos.CardTransactionResponse> transactions(@PathVariable Long cardId) {
        return cardService.transactions(cardId);
    }
}
