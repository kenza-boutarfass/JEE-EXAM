package ma.ensam.bankcore.core.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.Instant;
import ma.ensam.bankcore.core.application.DashboardAnalyticsServiceBean;
import ma.ensam.bankcore.core.application.DashboardAnalyticsServiceBean.DashboardFilter;
import ma.ensam.bankcore.core.application.DashboardAnalyticsServiceBean.DashboardKpiDto;

@Path("/dashboard")
public class DashboardResource {

    private static final String XLSX_MEDIA_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @EJB
    private DashboardAnalyticsServiceBean dashboardService;

    @GET
    @Path("/kpis")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"DIRECTEUR_AGENCE", "ANALYSTE_RISQUE", "COMPTABLE", "CONSEILLER", "ADMIN"})
    public DashboardKpiDto getKpis(
            @QueryParam("agency") String agency,
            @QueryParam("advisor") String advisor,
            @QueryParam("segment") String segment,
            @QueryParam("from") String from,
            @QueryParam("to") String to
    ) {
        return dashboardService.computeKpis(buildFilter(agency, advisor, segment, from, to));
    }

    @GET
    @Path("/export.xlsx")
    @Produces(XLSX_MEDIA_TYPE)
    @RolesAllowed({"DIRECTEUR_AGENCE", "ANALYSTE_RISQUE", "COMPTABLE", "ADMIN"})
    public Response exportXlsx(
            @QueryParam("agency") String agency,
            @QueryParam("advisor") String advisor,
            @QueryParam("segment") String segment,
            @QueryParam("from") String from,
            @QueryParam("to") String to
    ) {
        DashboardKpiDto kpis = dashboardService.computeKpis(buildFilter(agency, advisor, segment, from, to));
        byte[] xlsx = dashboardService.exportExcelXlsx(kpis);
        return Response.ok(xlsx, XLSX_MEDIA_TYPE)
                .header("Content-Disposition", "attachment; filename=\"bankcore-dashboard.xlsx\"")
                .build();
    }

    @GET
    @Path("/export.pdf")
    @Produces("application/pdf")
    @RolesAllowed({"DIRECTEUR_AGENCE", "ANALYSTE_RISQUE", "COMPTABLE", "ADMIN"})
    public Response exportPdf(
            @QueryParam("agency") String agency,
            @QueryParam("advisor") String advisor,
            @QueryParam("segment") String segment,
            @QueryParam("from") String from,
            @QueryParam("to") String to
    ) {
        DashboardKpiDto kpis = dashboardService.computeKpis(buildFilter(agency, advisor, segment, from, to));
        byte[] pdf = dashboardService.exportPdf(kpis);
        return Response.ok(pdf, "application/pdf")
                .header("Content-Disposition", "attachment; filename=\"bankcore-dashboard.pdf\"")
                .build();
    }

    private static DashboardFilter buildFilter(String agency, String advisor, String segment, String from, String to) {
        Instant fromDate = (from != null && !from.isBlank()) ? Instant.parse(from.trim()) : null;
        Instant toDate = (to != null && !to.isBlank()) ? Instant.parse(to.trim()) : null;
        return new DashboardFilter(agency, advisor, segment, fromDate, toDate);
    }
}
