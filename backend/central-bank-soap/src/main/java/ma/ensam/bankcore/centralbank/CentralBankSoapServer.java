package ma.ensam.bankcore.centralbank;

import com.sun.net.httpserver.HttpServer;
import jakarta.xml.ws.Endpoint;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public final class CentralBankSoapServer {

    private CentralBankSoapServer() {
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("SOAP_PORT", "8086"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/health", exchange -> {
            byte[] body = "{\"status\":\"UP\",\"service\":\"central-bank-soap\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        });

        Endpoint endpoint = Endpoint.create(new CentralBankScoringServiceImpl());
        endpoint.publish(server.createContext("/ws/central-bank"));
        server.start();

        System.out.println("Central Bank SOAP Simulator started on http://0.0.0.0:" + port + "/ws/central-bank?wsdl");
    }
}
