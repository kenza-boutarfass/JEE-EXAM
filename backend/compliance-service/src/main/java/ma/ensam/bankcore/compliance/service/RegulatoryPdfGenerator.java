package ma.ensam.bankcore.compliance.service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import ma.ensam.bankcore.compliance.domain.CreditScoringRecord;
import ma.ensam.bankcore.compliance.domain.KycVerification;
import org.springframework.stereotype.Component;

@Component
public class RegulatoryPdfGenerator {

    public byte[] generateRegulatoryReport(List<KycVerification> nonCompliantKyc, List<CreditScoringRecord> scorings) {
        List<String> lines = new ArrayList<>();
        lines.add("BANKCORE - ETAT REGLEMENTAIRE CONFORMITE & SCORING (F-24)");
        lines.add("Genere le : " + Instant.now());
        lines.add("------------------------------------------------------------");
        lines.add("Dossiers KYC non conformes : " + nonCompliantKyc.size());
        for (KycVerification kyc : nonCompliantKyc) {
            lines.add(" - Client #" + kyc.getClientId() + " | CIN=" + kyc.getCin()
                    + " | Manquants: " + (kyc.getMissingItems() == null ? "N/A" : kyc.getMissingItems()));
        }
        lines.add("------------------------------------------------------------");
        lines.add("Evaluations Scoring Banque Centrale (RM-03) : " + scorings.size());
        for (CreditScoringRecord rec : scorings) {
            lines.add(" - Ref=" + rec.getCreditRequestRef() + " | CIN=" + rec.getCin()
                    + " | Statut=" + rec.getStatus()
                    + " | Score=" + (rec.getCentralBankScore() == null ? "N/A" : rec.getCentralBankScore()));
        }

        return buildSimplePdf(lines);
    }

    private byte[] buildSimplePdf(List<String> lines) {
        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F1 10 Tf\n50 780 Td\n14 TL\n");
        for (String line : lines) {
            String escaped = line
                    .replace("\\", "\\\\")
                    .replace("(", "\\(")
                    .replace(")", "\\)");
            stream.append("(").append(escaped).append(") Tj T*\n");
        }
        stream.append("ET\n");
        byte[] contentBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        write(out, "%PDF-1.4\n");
        offsets.add(out.size());
        write(out, "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n");

        offsets.add(out.size());
        write(out, "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n");

        offsets.add(out.size());
        write(out, "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n");

        offsets.add(out.size());
        write(out, "4 0 obj << /Length " + contentBytes.length + " >> stream\n");
        out.writeBytes(contentBytes);
        write(out, "endstream endobj\n");

        offsets.add(out.size());
        write(out, "5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n");

        int xrefOffset = out.size();
        write(out, "xref\n0 " + (offsets.size() + 1) + "\n");
        write(out, "0000000000 65535 f \n");
        for (int offset : offsets) {
            write(out, String.format("%010d 00000 n \n", offset));
        }
        write(out, "trailer << /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n");
        return out.toByteArray();
    }

    private void write(ByteArrayOutputStream out, String text) {
        out.writeBytes(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
