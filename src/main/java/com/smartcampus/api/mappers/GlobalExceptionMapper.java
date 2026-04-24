package com.smartcampus.api.mappers;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.Response;
import java.util.Map;
import java.util.logging.Logger;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof WebApplicationException) {
            Response original = ((WebApplicationException) exception).getResponse();
            int status = original != null ? original.getStatus() : 400;

            return Response.status(status)
                    .entity(Map.of(
                        "error", Response.Status.fromStatusCode(status) != null
                                ? Response.Status.fromStatusCode(status).getReasonPhrase()
                                : "Request Error",
                        "message", exception.getMessage() != null ? exception.getMessage() : "Request processing failed.",
                        "status", status
                    ))
                    .build();
        }

        LOGGER.severe("Unhandled exception: " + exception.getMessage());
        exception.printStackTrace();
        
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of(
                    "error", "Internal Server Error",
                    "message", "An unexpected error occurred. Please contact support.",
                    "status", 500
                ))
                .build();
    }
}