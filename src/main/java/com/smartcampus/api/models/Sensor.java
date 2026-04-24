package com.smartcampus.api.models;

import java.util.ArrayList;
import java.util.List;

public class Sensor {
    private String id;
    private String type;      // "CO2", "TEMP", "OCCUPANCY", "LIGHT"
    private String status;    // "ACTIVE", "MAINTENANCE", "OFFLINE"
    private String roomId;
    private String currentValue;
    private List<String> readingIds; // Store reading IDs

    public Sensor() {
        this.readingIds = new ArrayList<>();
        this.currentValue = "N/A";
        this.status = "ACTIVE";
    }

    public Sensor(String id, String type, String roomId) {
        this.id = id;
        this.type = type;
        this.roomId = roomId;
        this.status = "ACTIVE";
        this.currentValue = "N/A";
        this.readingIds = new ArrayList<>();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getCurrentValue() { return currentValue; }
    public void setCurrentValue(String currentValue) { this.currentValue = currentValue; }

    public List<String> getReadingIds() { return readingIds; }
    public void setReadingIds(List<String> readingIds) { this.readingIds = readingIds; }
}