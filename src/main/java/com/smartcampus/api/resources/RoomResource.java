package com.smartcampus.api.resources;

import com.smartcampus.api.models.Room;
import com.smartcampus.api.services.RoomService;
import com.smartcampus.api.exceptions.RoomNotEmptyException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final RoomService roomService = RoomService.getInstance();

    @GET
    public Response getAllRooms() {
        Collection<Room> rooms = roomService.getAllRooms().values();
        return Response.ok(rooms).build();
    }

    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = roomService.getRoom(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Room not found", "roomId", roomId))
                    .build();
        }
        return Response.ok(room).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        String id = UUID.randomUUID().toString();
        room.setId(id);
        roomService.addRoom(room);
        return Response.created(URI.create("/api/v1/rooms/" + id))
                .entity(room)
                .build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) throws RoomNotEmptyException {
        if (!roomService.roomExists(roomId)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Room not found", "roomId", roomId))
                    .build();
        }
        
        if (roomService.hasSensors(roomId)) {
            throw new RoomNotEmptyException("Room " + roomId + " has active sensors. Remove sensors before deletion.");
        }
        
        roomService.removeRoom(roomId);
        return Response.noContent().build();
    }
}