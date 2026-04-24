package com.smartcampus.api.resources;

import com.smartcampus.api.models.Reading;
import com.smartcampus.api.models.Sensor;
import com.smartcampus.api.services.SensorService;
import com.smartcampus.api.exceptions.SensorUnavailableException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;
    private final SensorService sensorService = SensorService.getInstance();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public Response getReadings() {
        List<Reading> readings = sensorService.getReadings(sensorId);
        return Response.ok(readings).build();
    }

    @POST
    public Response addReading(Map<String, String> payload) {
        String value = payload.get("value");
        if (value == null || value.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Missing 'value' field"))
                    .build();
        }
        
        Sensor sensor = sensorService.getSensor(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        // Check if sensor is in MAINTENANCE status
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                "Sensor " + sensorId + " is under maintenance and cannot accept new readings."
            );
        }
        
        Reading reading = sensorService.addReading(sensorId, value);
        return Response.status(Response.Status.CREATED)
                .entity(reading)
                .build();
    }
}