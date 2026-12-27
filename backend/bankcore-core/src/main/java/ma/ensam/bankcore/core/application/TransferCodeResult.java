package ma.ensam.bankcore.core.application;

import ma.ensam.bankcore.core.dto.transfer.TransferDraftResponseDto;

import java.time.Instant;

/**
 * Résultat transactionnel d'une tentative de code : l'incrément des erreurs et
 * le blocage éventuel sont commités avant que le workflow ne renvoie une erreur
 * HTTP, afin qu'un rollback ne perde jamais le compteur de codes erronés.
 */
public record TransferCodeResult(
        TransferDraftResponseDto transfer,
        boolean accepted,
        int remainingAttempts,
        boolean blocked,
        Instant blockedUntil,
        String errorCode,
        String errorMessage
) {
    public static TransferCodeResult success(TransferDraftResponseDto transfer) {
        return new TransferCodeResult(transfer, true, 0, false, null, null, null);
    }

    public static TransferCodeResult failure(
            TransferDraftResponseDto transfer,
            String errorCode,
            String errorMessage,
            int remainingAttempts,
            boolean blocked,
            Instant blockedUntil
    ) {
        return new TransferCodeResult(
                transfer, false, remainingAttempts, blocked, blockedUntil, errorCode, errorMessage
        );
    }
}
