package ma.ensam.bankcore.portal.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/lang"})
public class LanguageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String lang = "en".equalsIgnoreCase(req.getParameter("code")) ? "en" : "fr";
        req.getSession(true).setAttribute("lang", lang);
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}
