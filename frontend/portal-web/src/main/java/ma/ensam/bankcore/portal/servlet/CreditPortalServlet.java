package ma.ensam.bankcore.portal.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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
        req.setAttribute("flashMessage", "Simulation/demande de crédit enregistrée (" + principal + " MAD / " + months + " mois)");
        req.getRequestDispatcher("/WEB-INF/views/credits.jsp").forward(req, resp);
    }
}
