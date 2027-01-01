package ma.ensam.bankcore.notification;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

/**
 * Envoi SMTP léger vers MailHog (F-26) sans dépendance externe conflictuelle avec WildFly.
 */
public class MailHogEmailSender {

    private static final Logger LOGGER = Logger.getLogger(MailHogEmailSender.class.getName());

    private final String host;
    private final int port;
    private final String fromAddress;
    private final boolean enabled;

    public MailHogEmailSender() {
        this(
                System.getenv().getOrDefault("MAILHOG_HOST", "mailhog"),
                Integer.parseInt(System.getenv().getOrDefault("MAILHOG_PORT", "1025")),
                System.getenv().getOrDefault("MAIL_FROM", "noreply@bankcore.ensam.ma"),
                Boolean.parseBoolean(System.getenv().getOrDefault("MAILHOG_ENABLED", "false"))
        );
    }

    public MailHogEmailSender(String host, int port, String fromAddress, boolean enabled) {
        this.host = host;
        this.port = port;
        this.fromAddress = fromAddress;
        this.enabled = enabled;
    }

    public boolean sendEmail(String toAddress, String subject, String body) {
        if (!enabled) {
            LOGGER.info("[MailHog simulated] To=" + toAddress + " Subject=" + subject);
            return false;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);
            socket.setSoTimeout(2000);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));

            reader.readLine(); // 220 banner
            sendCmd(writer, reader, "HELO bankcore.local");
            sendCmd(writer, reader, "MAIL FROM:<" + fromAddress + ">");
            sendCmd(writer, reader, "RCPT TO:<" + toAddress + ">");
            sendCmd(writer, reader, "DATA");
            writer.write("From: " + fromAddress + "\r\n");
            writer.write("To: " + toAddress + "\r\n");
            writer.write("Subject: " + subject.replace("\r", "").replace("\n", " ") + "\r\n");
            writer.write("Content-Type: text/plain; charset=UTF-8\r\n\r\n");
            writer.write(body + "\r\n.\r\n");
            writer.flush();
            reader.readLine(); // 250 queued
            sendCmd(writer, reader, "QUIT");
            LOGGER.info("[MailHog] Email sent to " + toAddress + " via " + host + ":" + port);
            return true;
        } catch (IOException ex) {
            LOGGER.warning("[MailHog] Failed to deliver email to " + toAddress + ": " + ex.getMessage());
            return false;
        }
    }

    private static void sendCmd(BufferedWriter writer, BufferedReader reader, String cmd) throws IOException {
        writer.write(cmd + "\r\n");
        writer.flush();
        reader.readLine();
    }
}
