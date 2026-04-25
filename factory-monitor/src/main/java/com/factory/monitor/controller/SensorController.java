package com.factory.monitor.controller;

import com.factory.monitor.model.SensorData;
import com.factory.monitor.service.SensorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for sensor ingestion and analytics endpoints.
 * It delegates all business operations to SensorService.
 */
@RestController
@RequestMapping("/api/sensor")
public class SensorController {
    private final SensorService sensorService;

    public SensorController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    /** Accepts sensor JSON payload and stores one reading. */
    @PostMapping("/data")
    public ResponseEntity<Map<String, Object>> postSensorData(@RequestBody SensorData sensorData) {
        SensorData saved = sensorService.processSensorData(sensorData);
        return ResponseEntity.ok(Map.of("status", "saved", "id", saved.getId()));
    }

    /** Returns today's detailed sensor readings for one conveyor. */
    @GetMapping("/today")
    public ResponseEntity<List<SensorData>> getToday(@RequestParam String conveyorId) {
        return ResponseEntity.ok(sensorService.getTodayStats(conveyorId));
    }

    /** Returns last 7-day aggregated conveyor sensor metrics. */
    @GetMapping("/weekly")
    public ResponseEntity<List<Map<String, Object>>> getWeekly(@RequestParam String conveyorId) {
        List<Map<String, Object>> raw = sensorService.getWeeklySummary(conveyorId);
        List<Map<String, Object>> mapped = raw.stream().map(row -> Map.of(
                "date", row.get("date"),
                "totalItems", row.get("total_items"),
                "avgVibration", row.get("avg_vibration"),
                "avgCurrent", row.get("avg_current")))
                .toList();
        return ResponseEntity.ok(mapped);
    }

    /** Returns all sensor_data rows in descending timestamp order. */
    @GetMapping("/all")
    public ResponseEntity<List<SensorData>> getAll() {
        return ResponseEntity.ok(sensorService.getAllData());
    }
}
