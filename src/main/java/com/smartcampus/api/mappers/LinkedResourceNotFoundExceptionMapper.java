package com.smartcampus.api.mappers;

import com.smartcampus.api.exceptions.LinkedResourceNotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        return Response.status(422) // Unprocessable Entity
                .entity(Map.of(
                    "error", "Unprocessable Entity",
                    "message", exception.getMessage(),
                    "status", 422
                ))
                .build();
    }
}