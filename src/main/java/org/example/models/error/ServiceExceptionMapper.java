package org.example.models.error;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class ServiceExceptionMapper
        implements ExceptionMapper<ServiceException> {

    @Override
    public Response toResponse(
            ServiceException exception
    ) {

        return Response.status(
                        exception.getErrorCode().getHttpStatus()
                )
                .entity(
                        ErrorResponse.builder()
                                .code(
                                        exception.getErrorCode()
                                                .getCode()
                                )
                                .message(
                                        exception.getUserMessage()
                                )
                                .build()
                )
                .build();
    }
}
