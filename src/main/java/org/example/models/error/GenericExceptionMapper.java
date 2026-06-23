package org.example.models.error;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Catches every unhandled {@link Exception} and returns a 500 Internal Server Error.
 * {@link WebApplicationException} is forwarded as-is so JAX-RS built-in error
 * responses (404, 405, etc.) are not swallowed.
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GenericExceptionMapper.class.getName());

    @Override
    public Response toResponse(Exception exception) {

        if (exception instanceof WebApplicationException wae) {
            return wae.getResponse();
        }

        LOG.log(Level.SEVERE, "Unhandled exception", exception);

        return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(
                        ErrorResponse.builder()
                                .code(ErrorCode.INTERNAL_ERROR.getCode())
                                .message(ErrorCode.INTERNAL_ERROR.getMessage())
                                .build()
                )
                .build();
    }
}

