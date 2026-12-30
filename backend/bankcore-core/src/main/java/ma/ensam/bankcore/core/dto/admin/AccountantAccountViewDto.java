package ma.ensam.bankcore.core.dto.admin;

import ma.ensam.bankcore.core.domain.entity.AccountStatus;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.dto.account.BankAccountResponseDto;
import ma.ensam.bankcore.core.dto.account.BankAccountType;

import java.math.BigDecimal;

/**
 * Vue comptable filtrée (S-08) : exclut strictement toute donnée nominative client
 * (nom, prénom, CIN) afin que le rôle COMPTABLE ne reçoive aucun détail d'identité.
 */
public record AccountantAccountViewDto(
        Long accountId,
        String accountNumber,
        BankAccountType type,
        BigDecimal balance,
        MonetaryCurrency currency,
        AccountStatus status
) {
    public static AccountantAccountViewDto from(BankAccountResponseDto account) {
        return new AccountantAccountViewDto(
                account.id(),
                account.accountNumber(),
                account.type(),
                account.balance().amount(),
                account.balance().currency(),
                account.status()
        );
    }
}
