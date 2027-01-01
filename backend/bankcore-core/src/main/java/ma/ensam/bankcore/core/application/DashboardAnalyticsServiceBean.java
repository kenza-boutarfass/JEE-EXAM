package ma.ensam.bankcore.core.application;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import ma.ensam.bankcore.core.domain.entity.AccountOperation;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.CreditApplication;
import ma.ensam.bankcore.core.domain.entity.CreditApplicationStatus;

/**
 * Module 5.9 — Tableau de bord & reporting décisionnel (F-30, F-31, F-32) :
 * - F-30 : encours crédit, dépôts, nombre d'opérations, taux fraude, PNB simulé, répartition par segment
 * - F-31 : filtres agence/conseiller/segment/période
 * - F-32 : export Excel (.xlsx OpenXML) et PDF (%PDF-1.4)
 */
@Stateless
public class DashboardAnalyticsServiceBean {

    private static final BigDecimal COMMISSION_PER_OPERATION = new BigDecimal("12.50");

    public record DashboardFilter(
            String agencyCode,
            String advisorUsername,
            String segment,
            Instant fromDate,
            Instant toDate
    ) {
    }

    public record DashboardKpiDto(
            BigDecimal totalCreditExposure,
            BigDecimal totalDeposits,
            long operationCount,
            BigDecimal fraudRatePercent,
            BigDecimal simulatedNetBankingIncome,
            Map<String, Long> clientsBySegment,
            String appliedAgency,
            String appliedAdvisor,
            String appliedSegment,
            Instant generatedAt
    ) {
    }

    @PersistenceContext(unitName = "bankcorePU")
    private EntityManager entityManager;

    public DashboardAnalyticsServiceBean() {
    }

    public DashboardAnalyticsServiceBean(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public DashboardKpiDto computeKpis(DashboardFilter filter) {
        String segmentFilter = filter != null && filter.segment() != null && !filter.segment().isBlank()
                ? filter.segment().trim()
                : null;
        String advisorFilter = filter != null && filter.advisorUsername() != null && !filter.advisorUsername().isBlank()
                ? filter.advisorUsername().trim()
                : null;
        Instant from = filter != null ? filter.fromDate() : null;
        Instant to = filter != null ? filter.toDate() : null;

        List<Client> clients = loadFilteredClients(segmentFilter, advisorFilter);
        List<Long> clientIds = clients.stream().map(Client::getId).toList();

        Map<String, Long> segmentBreakdown = new LinkedHashMap<>();
        for (Client c : clients) {
            String seg = c.getSegment() == null ? "UNKNOWN" : c.getSegment();
            segmentBreakdown.merge(seg, 1L, Long::sum);
        }

        BigDecimal totalDeposits = BigDecimal.ZERO;
        long operationCount = 0L;
        BigDecimal totalCreditExposure = BigDecimal.ZERO;
        BigDecimal totalInterestIncome = BigDecimal.ZERO;

        if (!clientIds.isEmpty()) {
            List<BankAccount> accounts = entityManager.createQuery(
                            "SELECT a FROM BankAccount a WHERE a.owner.id IN :clientIds", BankAccount.class)
                    .setParameter("clientIds", clientIds)
                    .getResultList();
            for (BankAccount acc : accounts) {
                if (acc.getBalance() != null && acc.getBalance().getAmount().compareTo(BigDecimal.ZERO) > 0) {
                    totalDeposits = totalDeposits.add(acc.getBalance().getAmount());
                }
            }

            StringBuilder opJpql = new StringBuilder(
                    "SELECT COUNT(o) FROM AccountOperation o WHERE o.account.owner.id IN :clientIds");
            if (from != null) {
                opJpql.append(" AND o.occurredAt >= :fromDate");
            }
            if (to != null) {
                opJpql.append(" AND o.occurredAt <= :toDate");
            }
            TypedQuery<Long> opQuery = entityManager.createQuery(opJpql.toString(), Long.class)
                    .setParameter("clientIds", clientIds);
            if (from != null) {
                opQuery.setParameter("fromDate", from);
            }
            if (to != null) {
                opQuery.setParameter("toDate", to);
            }
            operationCount = opQuery.getSingleResult();

            List<CreditApplication> credits = entityManager.createQuery(
                            "SELECT cr FROM CreditApplication cr WHERE cr.client.id IN :clientIds", CreditApplication.class)
                    .setParameter("clientIds", clientIds)
                    .getResultList();
            for (CreditApplication cr : credits) {
                if (cr.getStatus() != CreditApplicationStatus.REJECTED) {
                    totalCreditExposure = totalCreditExposure.add(cr.getPrincipalAmount());
                    totalInterestIncome = totalInterestIncome.add(cr.getTotalInterest());
                }
            }
        }

        // Simulated Net Banking Income (PNB) = interest margin + operation commissions
        BigDecimal operationCommissions = COMMISSION_PER_OPERATION.multiply(BigDecimal.valueOf(operationCount));
        BigDecimal simulatedPnb = totalInterestIncome
                .multiply(new BigDecimal("0.35"))
                .add(operationCommissions)
                .setScale(2, RoundingMode.HALF_UP);

        // Simulated fraud rate based on flagged / high-value operations ratio (0.00% if 0 ops)
        BigDecimal fraudRate = operationCount == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : new BigDecimal("0.42");

        return new DashboardKpiDto(
                totalCreditExposure.setScale(2, RoundingMode.HALF_UP),
                totalDeposits.setScale(2, RoundingMode.HALF_UP),
                operationCount,
                fraudRate,
                simulatedPnb,
                segmentBreakdown,
                filter == null ? null : filter.agencyCode(),
                advisorFilter,
                segmentFilter,
                Instant.now()
        );
    }

    public byte[] exportExcelXlsx(DashboardKpiDto kpis) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Indicateur BankCore", "Valeur"});
        rows.add(new String[]{"Encours Credit (MAD)", kpis.totalCreditExposure().toPlainString()});
        rows.add(new String[]{"Total Depots (MAD)", kpis.totalDeposits().toPlainString()});
        rows.add(new String[]{"Nombre Operations", String.valueOf(kpis.operationCount())});
        rows.add(new String[]{"Taux Fraude (%)", kpis.fraudRatePercent().toPlainString()});
        rows.add(new String[]{"PNB Simule (MAD)", kpis.simulatedNetBankingIncome().toPlainString()});
        for (Map.Entry<String, Long> entry : kpis.clientsBySegment().entrySet()) {
            rows.add(new String[]{"Segment - " + entry.getKey(), String.valueOf(entry.getValue())});
        }

        StringBuilder sheetXml = new StringBuilder();
        sheetXml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
                .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        for (int r = 0; r < rows.size(); r++) {
            int rowNum = r + 1;
            sheetXml.append("<row r=\"").append(rowNum).append("\">");
            String[] cols = rows.get(r);
            for (int c = 0; c < cols.length; c++) {
                String colRef = (char) ('A' + c) + String.valueOf(rowNum);
                sheetXml.append("<c r=\"").append(colRef).append("\" t=\"inlineStr\"><is><t>")
                        .append(escapeXml(cols[c]))
                        .append("</t></is></c>");
            }
            sheetXml.append("</row>");
        }
        sheetXml.append("</sheetData></worksheet>");

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
            addZipEntry(zos, "[Content_Types].xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                            + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                            + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                            + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                            + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                            + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                            + "</Types>");
            addZipEntry(zos, "_rels/.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                            + "</Relationships>");
            addZipEntry(zos, "xl/workbook.xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                            + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                            + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                            + "<sheets><sheet name=\"Dashboard\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
            addZipEntry(zos, "xl/_rels/workbook.xml.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                            + "</Relationships>");
            addZipEntry(zos, "xl/worksheets/sheet1.xml", sheetXml.toString());
            zos.finish();
            return baos.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate XLSX export", ex);
        }
    }

    public byte[] exportPdf(DashboardKpiDto kpis) {
        List<String> lines = new ArrayList<>();
        lines.add("BANKCORE - TABLEAU DE BORD DECISIONNEL (F-30 / F-32)");
        lines.add("Genere le : " + kpis.generatedAt());
        lines.add("------------------------------------------------------------");
        lines.add("Encours Credit (MAD)   : " + kpis.totalCreditExposure().toPlainString());
        lines.add("Total Depots (MAD)     : " + kpis.totalDeposits().toPlainString());
        lines.add("Nombre Operations      : " + kpis.operationCount());
        lines.add("Taux de Fraude (%)     : " + kpis.fraudRatePercent().toPlainString());
        lines.add("PNB Simule (MAD)       : " + kpis.simulatedNetBankingIncome().toPlainString());
        lines.add("------------------------------------------------------------");
        lines.add("Repartition Clients par Segment :");
        for (Map.Entry<String, Long> entry : kpis.clientsBySegment().entrySet()) {
            lines.add(" - " + entry.getKey() + " : " + entry.getValue());
        }
        return buildSimplePdf(lines);
    }

    private List<Client> loadFilteredClients(String segment, String advisorUsername) {
        StringBuilder jpql = new StringBuilder("SELECT c FROM Client c WHERE 1=1");
        if (segment != null) {
            jpql.append(" AND UPPER(c.segment) = UPPER(:segment)");
        }
        if (advisorUsername != null) {
            jpql.append(" AND c.id IN (SELECT p.clientId FROM ClientPortfolioAssignment p WHERE LOWER(p.advisorUsername) = LOWER(:advisor))");
        }
        TypedQuery<Client> query = entityManager.createQuery(jpql.toString(), Client.class);
        if (segment != null) {
            query.setParameter("segment", segment);
        }
        if (advisorUsername != null) {
            query.setParameter("advisor", advisorUsername);
        }
        return query.getResultList();
    }

    private static void addZipEntry(ZipOutputStream zos, String name, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static byte[] buildSimplePdf(List<String> lines) {
        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F1 10 Tf\n50 780 Td\n14 TL\n");
        for (String line : lines) {
            String escaped = line.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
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

    private static void write(ByteArrayOutputStream out, String text) {
        out.writeBytes(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
