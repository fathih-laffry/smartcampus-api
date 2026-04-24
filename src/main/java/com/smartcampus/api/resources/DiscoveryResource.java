package com.smartcampus.api.resources;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/")
public class DiscoveryResource {

    @GET
@Produces(MediaType.APPLICATION_JSON)
public Response getDiscovery() {

    Map<String, Object> discovery = Map.of(

        "api", Map.of(
            "name", "SmartCampus API",
            "version", "1.0",
            "status", "stable"
        ),

        "contact", Map.of(
            "email", "smartcampus@university.edu"
        ),

        // 🔥 HATEOAS-style navigation
        "links", Map.of(
            "self", "/api/v1",
            "rooms", "/api/v1/rooms",
            "sensors", "/api/v1/sensors"
        ),

        // 🔥 Rich metadata
        "resources", Map.of(
            "rooms", Map.of(
                "href", "/api/v1/rooms",
                "methods", new String[]{"GET", "POST", "DELETE"}
            ),
            "sensors", Map.of(
                "href", "/api/v1/sensors",
                "methods", new String[]{"GET", "POST"}
            )
        )
    );

    return Response.ok(discovery).build();
}
}