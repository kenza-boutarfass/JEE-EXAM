package ma.ensam.bankcore.portal.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensam.bankcore.portal.client.CoreApiClient;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin", "/audit"})
public class AdminAuditPortalServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String token = (String) req.getSession(false).getAttribute(LoginServlet.SESSION_ACCESS_TOKEN);
        String apiPath = "/audit".equals(req.getServletPath()) ? "/audit" : "/admin/agencies";
        CoreApiClient.ApiCallResult result = CoreApiClient.get(apiPath, token);
        req.setAttribute("flashMessage", "API " + apiPath + " (HTTP " + result.statusCode() + ") : " + result.body());
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
