package ma.ensam.bankcore.core.dto.client;

import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientStatus;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;

import java.time.Instant;

public record ClientResponseDto(
        Long id,
        String firstName,
        String lastName,
        String cin,
        MoneyDto monthlyNetIncome,
        FamilyStatus familyStatus,
        String segment,
        ClientStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static ClientResponseDto from(Client client) {
        return new ClientResponseDto(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getCin(),
                MoneyDto.from(client.getMonthlyNetIncome()),
                client.getFamilyStatus(),
                client.getSegment(),
                client.getStatus(),
                client.getCreatedAt(),
                client.getUpdatedAt()
        );
    }
}
