package com.smartcampus.api.filters;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.ext.Provider;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.logging.Logger;

@Provider
@PreMatching
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {
    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        // Some clients accidentally keep a request body when switching POST -> GET.
        // Drain and clear it so GET handlers are not tripped by body parsing.
        if ("GET".equalsIgnoreCase(requestContext.getMethod()) && requestContext.hasEntity()) {
            requestContext.getEntityStream().readAllBytes();
            requestContext.setEntityStream(new ByteArrayInputStream(new byte[0]));
            requestContext.getHeaders().remove("Content-Type");
            requestContext.getHeaders().remove("Content-Length");
        }

        LOGGER.info(String.format("REQUEST: %s %s | Accept=%s | Content-Type=%s | Content-Length=%s | HasEntity=%s",
                requestContext.getMethod(),
            requestContext.getUriInfo().getRequestUri().getPath(),
            requestContext.getHeaderString("Accept"),
            requestContext.getHeaderString("Content-Type"),
            requestContext.getHeaderString("Content-Length"),
            requestContext.hasEntity()));
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        LOGGER.info(String.format("RESPONSE: %s %s - Status: %d",
                requestContext.getMethod(),
                requestContext.getUriInfo().getRequestUri().getPath(),
                responseContext.getStatus()));
    }
}