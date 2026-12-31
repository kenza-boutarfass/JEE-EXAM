package ma.ensam.bankcore.portal.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensam.bankcore.portal.client.CoreApiClient;

import java.io.IOException;

@WebServlet(urlPatterns = {"/credits"})
public class CreditPortalServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/credits.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String principal = req.getParameter("principal");
        String months = req.getParameter("months");
        String token = (String) req.getSession(false).getAttribute(LoginServlet.SESSION_ACCESS_TOKEN);
        String payload = "{\"principalAmount\":" + principal
                + ",\"currency\":\"MAD\",\"durationMonths\":" + months
                + ",\"annualRatePercent\":6.00}";
        CoreApiClient.ApiCallResult result = CoreApiClient.postJson("/credits/simulations", payload, token);
        req.setAttribute("flashMessage", "API Crédits (HTTP " + result.statusCode() + ") : " + result.body());
        req.getRequestDispatcher("/WEB-INF/views/credits.jsp").forward(req, resp);
    }
}
