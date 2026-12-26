package ma.ensam.bankcore.core.dto.beneficiary;

import ma.ensam.bankcore.core.domain.entity.Beneficiary;

import java.time.Instant;

public record BeneficiaryResponseDto(
        Long id,
        Long clientId,
        String name,
        String bankName,
        String accountNumber,
        Instant createdAt,
        Instant activeAt,
        boolean active
) {
    public static BeneficiaryResponseDto from(Beneficiary beneficiary) {
        Instant now = Instant.now();
        return new BeneficiaryResponseDto(
                beneficiary.getId(),
                beneficiary.getClient().getId(),
                beneficiary.getName(),
                beneficiary.getBankName(),
                beneficiary.getAccountNumber(),
                beneficiary.getCreatedAt(),
                beneficiary.getActiveAt(),
                beneficiary.isActiveAt(now)
        );
    }
}
