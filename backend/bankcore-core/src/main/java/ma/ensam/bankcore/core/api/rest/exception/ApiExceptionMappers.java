package ma.ensam.bankcore.core.api.rest.exception;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.DuplicateClientCinException;
import ma.ensam.bankcore.core.dto.ApiErrorDto;

public final class ApiExceptionMappers {
    private ApiExceptionMappers() {
    }

    @Provider
    public static class ClientNotFoundMapper implements ExceptionMapper<ClientNotFoundException> {
        @Override
        public Response toResponse(ClientNotFoundException exception) {
            return error(Response.Status.NOT_FOUND, "CLIENT_NOT_FOUND", exception.getMessage());
        }
    }

    @Provider
    public static class DuplicateClientCinMapper implements ExceptionMapper<DuplicateClientCinException> {
        @Override
        public Response toResponse(DuplicateClientCinException exception) {
            return error(Response.Status.CONFLICT, "DUPLICATE_CIN", exception.getMessage());
        }
    }

    @Provider
    public static class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {
        @Override
        public Response toResponse(ConstraintViolationException exception) {
            return error(Response.Status.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed");
        }
    }

    private static Response error(Response.Status status, String code, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ApiErrorDto(code, message))
                .build();
    }
}
