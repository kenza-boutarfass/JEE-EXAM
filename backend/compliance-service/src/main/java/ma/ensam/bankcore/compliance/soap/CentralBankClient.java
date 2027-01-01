package ma.ensam.bankcore.compliance.soap;

import java.math.BigDecimal;
import ma.ensam.bankcore.centralbank.CentralBankScoreResult;

public interface CentralBankClient {

    CentralBankScoreResult evaluate(String cin, BigDecimal requestedAmount);
}
