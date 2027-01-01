package ma.ensam.bankcore.centralbank;

import jakarta.jws.WebService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@WebService(
        serviceName = "CentralBankScoringService",
        portName = "CentralBankScoringPort",
        targetNamespace = CentralBankScoringService.NAMESPACE,
        endpointInterface = "ma.ensam.bankcore.centralbank.CentralBankScoringService"
)
public class CentralBankScoringServiceImpl implements CentralBankScoringService {

    @Override
    public CentralBankScoreResult evaluateCreditScore(String cin, BigDecimal requestedAmount) {
        String normalizedCin = cin == null ? "" : cin.trim().toUpperCase(Locale.ROOT);
        String now = Instant.now().toString();
        String ref = "BAM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);

        if (normalizedCin.startsWith("BL") || normalizedCin.contains("BLACKLIST")) {
            return new CentralBankScoreResult(
                    normalizedCin,
                    150,
                    true,
                    BigDecimal.ZERO,
                    now,
                    ref
            );
        }

        if (normalizedCin.startsWith("LOW")) {
            return new CentralBankScoreResult(
                    normalizedCin,
                    420,
                    false,
                    new BigDecimal("100000.00"),
                    now,
                    ref
            );
        }

        if (normalizedCin.startsWith("CAP")) {
            return new CentralBankScoreResult(
                    normalizedCin,
                    720,
                    false,
                    new BigDecimal("150000.00"),
                    now,
                    ref
            );
        }

        return new CentralBankScoreResult(
                normalizedCin,
                760,
                false,
                new BigDecimal("500000.00"),
                now,
                ref
        );
    }
}
