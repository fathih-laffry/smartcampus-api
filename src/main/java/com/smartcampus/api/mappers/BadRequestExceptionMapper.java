package com.smartcampus.api.mappers;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {
    @Override
    public Response toResponse(BadRequestException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of(
                        "error", "Bad Request",
                        "message", exception.getMessage() != null
                                ? exception.getMessage()
                                : "The request is malformed or contains invalid parameters.",
                        "status", 400
                ))
                .build();
    }
}
