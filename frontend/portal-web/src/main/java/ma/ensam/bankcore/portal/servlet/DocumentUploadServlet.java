package ma.ensam.bankcore.portal.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.util.Set;

/**
 * Servlet d'upload multipart (F-04 / S-15) avec contrôle de taille <= 10 Mo et extension autorisée.
 */
@WebServlet(urlPatterns = {"/documents"})
@MultipartConfig(maxFileSize = 10_000_000L, maxRequestSize = 10_500_000L)
public class DocumentUploadServlet extends HttpServlet {
    private static final Set<String> ALLOWED_TYPES = Set.of("application/pdf", "image/jpeg", "image/png");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Part filePart = req.getPart("document");
        if (filePart == null || filePart.getSize() == 0 || filePart.getSize() > 10_000_000L) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Document must be between 1 byte and 10 MB");
            return;
        }
        String contentType = filePart.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            resp.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Only PDF, JPG and PNG are allowed");
            return;
        }
        req.setAttribute("flashMessage", "Justificatif reçu (" + filePart.getSize() + " octets)");
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
