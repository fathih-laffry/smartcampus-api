package com.smartcampus.api.models;

public class Reading {
    private String id;
    private long timestamp;
    private String value;
    private String sensorId;

    public Reading() {}

    public Reading(String id, long timestamp, String value, String sensorId) {
        this.id = id;
        this.timestamp = timestamp;
        this.value = value;
        this.sensorId = sensorId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getSensorId() { return sensorId; }
    public void setSensorId(String sensorId) { this.sensorId = sensorId; }
}