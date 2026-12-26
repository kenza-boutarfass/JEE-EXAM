package ma.ensam.bankcore.core.dto.account;

import ma.ensam.bankcore.core.domain.entity.AccountStatus;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.entity.CurrentAccount;
import ma.ensam.bankcore.core.dto.client.MoneyDto;

import java.time.Instant;

public record BankAccountResponseDto(
        Long id,
        String accountNumber,
        String rib,
        BankAccountType type,
        MoneyDto balance,
        MoneyDto overdraftLimit,
        AccountStatus status,
        Long ownerId,
        Instant createdAt
) {
    public static BankAccountResponseDto from(BankAccount account) {
        BankAccountType type = account instanceof CurrentAccount
                ? BankAccountType.CURRENT
                : BankAccountType.SAVINGS;
        return new BankAccountResponseDto(
                account.getId(),
                account.getAccountNumber(),
                account.getRib(),
                type,
                MoneyDto.from(account.getBalance()),
                MoneyDto.from(account.getOverdraftLimit()),
                account.getStatus(),
                account.getOwner().getId(),
                account.getCreatedAt()
        );
    }
}
