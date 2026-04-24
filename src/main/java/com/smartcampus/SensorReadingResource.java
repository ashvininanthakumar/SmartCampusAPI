package com.smartcampus;

import com.smartcampus.model.SensorReading;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

public class SensorReadingResource {

    private String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // GET /api/v1/sensors/{sensorId}/readings
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadings() {
        if (!DataStore.sensors.containsKey(sensorId)) {
            return Response.status(404)
                    .entity("{\"error\":\"Sensor not found\"}")
                    .build();
        }
        List<SensorReading> readings = DataStore.sensorReadings
                .getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(readings).build();
    }

    // POST /api/v1/sensors/{sensorId}/readings
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        if (!DataStore.sensors.containsKey(sensorId)) {
            return Response.status(404)
                    .entity("{\"error\":\"Sensor not found\"}")
                    .build();
        }

        // Block if sensor is under MAINTENANCE
        String status = DataStore.sensors.get(sensorId).getStatus();
        if ("MAINTENANCE".equalsIgnoreCase(status)) {
            return Response.status(403)
                    .entity("{\"error\":\"Sensor is under MAINTENANCE and cannot accept readings\"}")
                    .build();
        }

        // Generate a unique ID and timestamp
        reading.setId(UUID.randomUUID().toString());
        reading.setTimestamp(System.currentTimeMillis());

        // Save the reading
        DataStore.sensorReadings
                .computeIfAbsent(sensorId, k -> new ArrayList<>())
                .add(reading);

        // Update the sensor's currentValue
        DataStore.sensors.get(sensorId).setCurrentValue(reading.getValue());

        return Response.status(201).entity(reading).build();
    }
}