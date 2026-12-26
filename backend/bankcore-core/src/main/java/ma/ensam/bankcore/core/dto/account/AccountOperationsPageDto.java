package ma.ensam.bankcore.core.dto.account;

import java.util.List;

public record AccountOperationsPageDto(
        List<AccountOperationResponseDto> items,
        int page,
        int size,
        long totalElements
) {
}
