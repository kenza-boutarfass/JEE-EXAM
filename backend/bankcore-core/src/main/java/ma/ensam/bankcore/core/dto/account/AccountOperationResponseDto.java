package ma.ensam.bankcore.core.dto.account;

import ma.ensam.bankcore.core.domain.entity.AccountOperation;
import ma.ensam.bankcore.core.domain.entity.OperationDirection;
import ma.ensam.bankcore.core.dto.client.MoneyDto;

import java.time.Instant;

public record AccountOperationResponseDto(
        Long id,
        OperationDirection direction,
        MoneyDto amount,
        String description,
        Instant occurredAt
) {
    public static AccountOperationResponseDto from(AccountOperation operation) {
        return new AccountOperationResponseDto(
                operation.getId(),
                operation.getDirection(),
                MoneyDto.from(operation.getAmount()),
                operation.getDescription(),
                operation.getOccurredAt()
        );
    }
}
