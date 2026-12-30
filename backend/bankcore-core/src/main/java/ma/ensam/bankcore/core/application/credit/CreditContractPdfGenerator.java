package ma.ensam.bankcore.core.application.credit;

import ma.ensam.bankcore.core.domain.entity.CreditApplication;
import ma.ensam.bankcore.core.dto.credit.AmortizationLineDto;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Générateur autonome de contrat de crédit au format PDF 1.4 (F-14) sans dépendance externe.
 */
public final class CreditContractPdfGenerator {
    private CreditContractPdfGenerator() {
    }

    public static byte[] generate(CreditApplication application, List<AmortizationLineDto> schedule) {
        List<String> lines = new ArrayList<>();
        lines.add("BANKCORE - CONTRAT DE CREDIT SIMULE (F-14)");
        lines.add("================================================================");
        lines.add("Reference dossier : CR-" + application.getId());
        lines.add("Statut            : " + application.getStatus());
        lines.add("Client            : " + application.getClient().getFirstName()
                + " " + application.getClient().getLastName()
                + " (CIN: " + application.getClient().getCin() + ")");
        lines.add("Montant emprunte  : " + application.getPrincipalAmount().toPlainString()
                + " " + application.getCurrency());
        lines.add("Duree             : " + application.getDurationMonths() + " mois");
        lines.add("Taux annuel       : " + application.getAnnualRatePercent().toPlainString() + " %");
        lines.add("Mensualite        : " + application.getMonthlyInstallment().toPlainString()
                + " " + application.getCurrency());
        lines.add("Cout total interet: " + application.getTotalInterest().toPlainString()
                + " " + application.getCurrency());
        lines.add("Total a rembourser: " + application.getTotalRepayment().toPlainString()
                + " " + application.getCurrency());
        lines.add("Taux d'endettement: " + application.getDebtRatioPercent().toPlainString() + " %");
        if (application.isOverrideApplied()) {
            lines.add("Derogation RM-02  : OUI par " + application.getOverrideBy());
            lines.add("Justification     : " + application.getOverrideJustification());
        }
        lines.add("----------------------------------------------------------------");
        lines.add("TABLEAU D'AMORTISSEMENT (aperçu des echeances)");
        lines.add("Mois | Capital debut | Interets | Principal | Mensualite | Restant");

        int limit = Math.min(schedule.size(), 24);
        for (int i = 0; i < limit; i++) {
            AmortizationLineDto line = schedule.get(i);
            lines.add(String.format(
                    "%4d | %13s | %8s | %9s | %10s | %s",
                    line.installmentNumber(),
                    line.openingBalance().toPlainString(),
                    line.interest().toPlainString(),
                    line.principal().toPlainString(),
                    line.installmentAmount().toPlainString(),
                    line.closingBalance().toPlainString()
            ));
        }
        if (schedule.size() > limit) {
            AmortizationLineDto last = schedule.get(schedule.size() - 1);
            lines.add("... (" + (schedule.size() - limit) + " echeances supplementaires) ...");
            lines.add(String.format(
                    "%4d | %13s | %8s | %9s | %10s | %s",
                    last.installmentNumber(),
                    last.openingBalance().toPlainString(),
                    last.interest().toPlainString(),
                    last.principal().toPlainString(),
                    last.installmentAmount().toPlainString(),
                    last.closingBalance().toPlainString()
            ));
        }

        return renderSimplePdf(lines);
    }

    private static byte[] renderSimplePdf(List<String> lines) {
        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F1 10 Tf\n40 800 Td\n14 TL\n");
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                stream.append("T*\n");
            }
            stream.append('(').append(escapePdfText(lines.get(i))).append(") Tj\n");
        }
        stream.append("ET\n");
        byte[] contentBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(out, "%PDF-1.4\n");

        offsets.add(out.size());
        writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "5 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n");
        out.writeBytes(contentBytes);
        writeAscii(out, "endstream\nendobj\n");

        int xrefOffset = out.size();
        writeAscii(out, "xref\n0 " + (offsets.size() + 1) + "\n");
        writeAscii(out, "0000000000 65535 f \n");
        for (int offset : offsets) {
            writeAscii(out, String.format("%010d 00000 n \n", offset));
        }
        writeAscii(out, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\n");
        writeAscii(out, "startxref\n" + xrefOffset + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) {
        out.writeBytes(text.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static String escapePdfText(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c >= 32 && c <= 126) {
                sb.append(c);
            } else {
                sb.append(' ');
            }
        }
        return sb.toString();
    }
}
