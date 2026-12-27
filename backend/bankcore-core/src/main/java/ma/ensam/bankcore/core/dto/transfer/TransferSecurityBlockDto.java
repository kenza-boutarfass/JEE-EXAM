package ma.ensam.bankcore.core.dto.transfer;

import ma.ensam.bankcore.core.domain.entity.TransferSecurityBlock;

import java.time.Instant;

public record TransferSecurityBlockDto(
        Long clientId,
        Instant blockedUntil,
        String reason,
        boolean active
) {
    public static TransferSecurityBlockDto from(TransferSecurityBlock block, Instant evaluatedAt) {
        if (block == null) {
            return null;
        }
        return new TransferSecurityBlockDto(
                block.getId(),
                block.getBlockedUntil(),
                block.getReason(),
                block.isActiveAt(evaluatedAt)
        );
    }
}
