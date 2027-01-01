package ma.ensam.bankcore.centralbank;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import java.math.BigDecimal;

@WebService(
        name = "CentralBankScoringPortType",
        targetNamespace = CentralBankScoringService.NAMESPACE
)
public interface CentralBankScoringService {

    String NAMESPACE = "http://centralbank.bankcore.ensam.ma/";

    @WebMethod(operationName = "evaluateCreditScore")
    @WebResult(name = "scoreResult")
    CentralBankScoreResult evaluateCreditScore(
            @WebParam(name = "cin") String cin,
            @WebParam(name = "requestedAmount") BigDecimal requestedAmount
    );
}
