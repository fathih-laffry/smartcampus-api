package com.smartcampus.api.services;

import com.smartcampus.api.models.Sensor;
import com.smartcampus.api.models.Reading;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

public class SensorService {
    private static SensorService instance;
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<Reading>> sensorReadings = new ConcurrentHashMap<>();

    private SensorService() {}

    public static synchronized SensorService getInstance() {
        if (instance == null) {
            instance = new SensorService();
        }
        return instance;
    }

    public Map<String, Sensor> getAllSensors() {
        return sensors;
    }

    public Sensor getSensor(String id) {
        return sensors.get(id);
    }

    public Sensor addSensor(Sensor sensor) {
        sensors.put(sensor.getId(), sensor);
        sensorReadings.put(sensor.getId(), new ArrayList<>());
        return sensor;
    }

    public Sensor removeSensor(String id) {
        Sensor removed = sensors.remove(id);
        sensorReadings.remove(id);
        return removed;
    }

    public boolean sensorExists(String id) {
        return sensors.containsKey(id);
    }

    public Reading addReading(String sensorId, String value) {
        Sensor sensor = sensors.get(sensorId);
        if (sensor == null) return null;
        
        String readingId = UUID.randomUUID().toString();
        long timestamp = System.currentTimeMillis();
        Reading reading = new Reading(readingId, timestamp, value, sensorId);
        
        sensorReadings.get(sensorId).add(reading);
        sensor.setCurrentValue(value);
        
        return reading;
    }

    public List<Reading> getReadings(String sensorId) {
        return sensorReadings.getOrDefault(sensorId, new ArrayList<>());
    }
}