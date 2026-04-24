package com.smartcampus.api.services;

import com.smartcampus.api.models.Room;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RoomService {
    private static RoomService instance;
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    private RoomService() {}

    public static synchronized RoomService getInstance() {
        if (instance == null) {
            instance = new RoomService();
        }
        return instance;
    }

    public Map<String, Room> getAllRooms() {
        return rooms;
    }

    public Room getRoom(String id) {
        return rooms.get(id);
    }

    public Room addRoom(Room room) {
        rooms.put(room.getId(), room);
        return room;
    }

    public Room removeRoom(String id) {
        return rooms.remove(id);
    }

    public boolean roomExists(String id) {
        return rooms.containsKey(id);
    }

    public boolean hasSensors(String roomId) {
        Room room = rooms.get(roomId);
        return room != null && !room.getSensorIds().isEmpty();
    }
}