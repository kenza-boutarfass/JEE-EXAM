package ma.ensam.bankcore.portal.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensam.bankcore.portal.filter.RoleAccessFilter;

import java.io.IOException;
import java.util.Set;

@WebServlet(urlPatterns = {"/lang"})
public class LanguageServlet extends HttpServlet {
    private static final Set<String> ALLOWED_TARGETS = Set.of(
            "/login", "/dashboard", "/transfers", "/credits", "/admin", "/audit"
    );

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String lang = "en".equalsIgnoreCase(req.getParameter("code")) ? "en" : "fr";
        HttpSession session = req.getSession(true);
        session.setAttribute("lang", lang);

        String requested = req.getParameter("next");
        boolean authenticated = session.getAttribute(RoleAccessFilter.SESSION_USER) != null;
        String target;
        if (requested != null && ALLOWED_TARGETS.contains(requested)) {
            target = requested;
        } else {
            target = authenticated ? "/dashboard" : "/login";
        }
        resp.sendRedirect(req.getContextPath() + target);
    }
}
