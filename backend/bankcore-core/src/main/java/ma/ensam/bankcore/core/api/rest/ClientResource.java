package ma.ensam.bankcore.core.api.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import ma.ensam.bankcore.core.application.ClientServiceBean;
import ma.ensam.bankcore.core.dto.client.ClientRequestDto;
import ma.ensam.bankcore.core.dto.client.ClientResponseDto;
import ma.ensam.bankcore.core.dto.client.ClientSearchPageDto;

import java.net.URI;

@Path("/clients")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("BANKCORE_API_USER")
public class ClientResource {
    @EJB
    private ClientServiceBean clientService;

    @GET
    public ClientSearchPageDto search(
            @QueryParam("name") @Size(max = 160) String name,
            @QueryParam("cin") @Size(max = 30) String cin,
            @QueryParam("accountNumber") @Size(max = 34) String accountNumber,
            @QueryParam("segment") @Size(max = 40) String segment,
            @QueryParam("advisor") @Size(max = 80) String advisor,
            @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @QueryParam("size") @DefaultValue("20") @Min(1) @Max(100) int size
    ) {
        return clientService.search(name, cin, accountNumber, segment, advisor, page, size);
    }

    @POST
    public Response create(@NotNull @Valid ClientRequestDto request, @Context UriInfo uriInfo) {
        ClientResponseDto created = ClientResponseDto.from(clientService.create(request));
        URI location = uriInfo.getAbsolutePathBuilder().path(created.id().toString()).build();
        return Response.created(location).entity(created).build();
    }

    @GET
    @Path("/{id}")
    public ClientResponseDto findById(@PathParam("id") @Positive long id) {
        return ClientResponseDto.from(clientService.findById(id));
    }

    @PUT
    @Path("/{id}")
    public ClientResponseDto update(
            @PathParam("id") @Positive long id,
            @NotNull @Valid ClientRequestDto request
    ) {
        return ClientResponseDto.from(clientService.update(id, request));
    }

    @POST
    @Path("/{id}/close")
    public Response close(@PathParam("id") @Positive long id) {
        clientService.close(id);
        return Response.noContent().build();
    }
}
