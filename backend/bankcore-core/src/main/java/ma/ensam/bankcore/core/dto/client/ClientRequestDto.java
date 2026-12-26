package ma.ensam.bankcore.core.dto.client;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;

public record ClientRequestDto(
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotBlank @Size(max = 30) String cin,
        @NotNull @Valid MoneyDto monthlyNetIncome,
        @NotNull FamilyStatus familyStatus,
        @NotBlank @Size(max = 40) String segment
) {
    public Client toEntity() {
        return new Client(
                firstName,
                lastName,
                cin,
                monthlyNetIncome.toMoney(),
                familyStatus,
                segment
        );
    }

    public void update(Client client) {
        client.updateProfile(
                firstName,
                lastName,
                cin,
                monthlyNetIncome.toMoney(),
                familyStatus,
                segment
        );
    }
}
