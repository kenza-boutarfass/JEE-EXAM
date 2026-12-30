package ma.ensam.bankcore.portal.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/transfers"})
public class TransferPortalServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/transfers.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String amount = req.getParameter("amount");
        String beneficiary = req.getParameter("beneficiary");
        req.setAttribute("flashMessage", "Demande de virement soumise (" + amount + " MAD -> " + beneficiary + ")");
        req.getRequestDispatcher("/WEB-INF/views/transfers.jsp").forward(req, resp);
    }
}
