package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import ma.ensam.bankcore.core.application.ClientDocumentServiceBean;
import ma.ensam.bankcore.core.dto.client.ClientDocumentResponseDto;

import java.io.InputStream;
import java.net.URI;

@Path("/clients/{clientId}/documents")
@RolesAllowed("BANKCORE_API_USER")
public class ClientDocumentResource {
    @EJB
    private ClientDocumentServiceBean documentService;

    @POST
    @Consumes(MediaType.APPLICATION_OCTET_STREAM)
    @Produces(MediaType.APPLICATION_JSON)
    public Response upload(
            @PathParam("clientId") @Positive long clientId,
            @HeaderParam("X-File-Name") String filename,
            InputStream content,
            @Context UriInfo uriInfo
    ) {
        ClientDocumentResponseDto uploaded = documentService.upload(clientId, filename, content);
        URI location = uriInfo.getAbsolutePathBuilder().path(uploaded.id().toString()).build();
        return Response.created(location).entity(uploaded).build();
    }

    @GET
    @Path("/{documentId}")
    @Produces(MediaType.APPLICATION_JSON)
    public ClientDocumentResponseDto findMetadata(
            @PathParam("clientId") @Positive long clientId,
            @PathParam("documentId") @Positive long documentId
    ) {
        return documentService.findMetadata(clientId, documentId);
    }
}
