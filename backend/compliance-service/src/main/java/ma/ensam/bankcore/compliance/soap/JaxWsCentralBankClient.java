package ma.ensam.bankcore.compliance.soap;

import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URL;
import java.util.Map;
import javax.xml.namespace.QName;
import ma.ensam.bankcore.centralbank.CentralBankScoreResult;
import ma.ensam.bankcore.centralbank.CentralBankScoringService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JaxWsCentralBankClient implements CentralBankClient {

    private static final QName SERVICE_QNAME = new QName(
            CentralBankScoringService.NAMESPACE,
            "CentralBankScoringService"
    );

    private volatile String wsdlUrl;

    public JaxWsCentralBankClient(
            @Value("${bankcore.compliance.central-bank-wsdl-url:http://central-bank-soap:8086/ws/central-bank?wsdl}") String wsdlUrl
    ) {
        this.wsdlUrl = wsdlUrl;
    }

    public void setWsdlUrl(String wsdlUrl) {
        this.wsdlUrl = wsdlUrl;
    }

    @Override
    public CentralBankScoreResult evaluate(String cin, BigDecimal requestedAmount) {
        try {
            URL url = URI.create(this.wsdlUrl).toURL();
            Service service = Service.create(url, SERVICE_QNAME);
            CentralBankScoringService port = service.getPort(CentralBankScoringService.class);
            Map<String, Object> ctx = ((BindingProvider) port).getRequestContext();
            ctx.put("com.sun.xml.ws.connect.timeout", 3000);
            ctx.put("com.sun.xml.ws.request.timeout", 3000);
            return port.evaluateCreditScore(cin, requestedAmount);
        } catch (Exception ex) {
            throw new CentralBankUnavailableException("Central Bank SOAP unavailable: " + ex.getMessage(), ex);
        }
    }
}
