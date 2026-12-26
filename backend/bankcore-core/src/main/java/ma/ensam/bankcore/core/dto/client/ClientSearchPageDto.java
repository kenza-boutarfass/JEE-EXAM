package ma.ensam.bankcore.core.dto.client;

import java.util.List;

public record ClientSearchPageDto(
        List<ClientResponseDto> items,
        int page,
        int size,
        long totalElements
) {
}
