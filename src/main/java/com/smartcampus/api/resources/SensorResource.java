package com.smartcampus.api.resources;

import com.smartcampus.api.models.Sensor;
import com.smartcampus.api.services.SensorService;
import com.smartcampus.api.services.RoomService;
import com.smartcampus.api.exceptions.LinkedResourceNotFoundException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final SensorService sensorService = SensorService.getInstance();
    private final RoomService roomService = RoomService.getInstance();

    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        Collection<Sensor> sensors = sensorService.getAllSensors().values();
        
        if (type != null && !type.isEmpty()) {
            sensors = sensors.stream()
                    .filter(s -> s.getType().equalsIgnoreCase(type))
                    .collect(Collectors.toList());
        }
        
        return Response.ok(sensors).build();
    }

    @GET
    @Path("/{sensorId}")
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensorService.getSensor(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Sensor not found", "sensorId", sensorId))
                    .build();
        }
        return Response.ok(sensor).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor) throws LinkedResourceNotFoundException {
        // Validate room exists
        if (!roomService.roomExists(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                "Room with ID '" + sensor.getRoomId() + "' does not exist. Cannot create sensor."
            );
        }
        
        String id = UUID.randomUUID().toString();
        sensor.setId(id);
        sensorService.addSensor(sensor);
        
        // Add sensor to room's sensor list
        roomService.getRoom(sensor.getRoomId()).getSensorIds().add(id);
        
        return Response.created(URI.create("/api/v1/sensors/" + id))
                .entity(sensor)
                .build();
    }

    // Sub-resource locator for readings
    @Path("/{sensorId}/readings")
    public SensorReadingResource getSensorReadings(@PathParam("sensorId") String sensorId) {
        if (!sensorService.sensorExists(sensorId)) {
            throw new jakarta.ws.rs.NotFoundException("Sensor not found: " + sensorId);
        }
        return new SensorReadingResource(sensorId);
    }
}