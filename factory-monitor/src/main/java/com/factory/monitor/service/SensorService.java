package com.factory.monitor.service;

import com.factory.monitor.model.SensorData;
import com.factory.monitor.repository.SensorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * This service handles all business logic for sensor data.
 * It coordinates persistence and alert threshold checks.
 */
@Service
public class SensorService {
    private static final Logger log = LoggerFactory.getLogger(SensorService.class);

    private final SensorRepository sensorRepository;
    private final AlertService alertService;

    public SensorService(SensorRepository sensorRepository, AlertService alertService) {
        this.sensorRepository = sensorRepository;
        this.alertService = alertService;
    }

    /** Processes one sensor payload, stores it, and checks alert thresholds. */
    public SensorData processSensorData(SensorData data) {
        try {
            Long id = sensorRepository.save(data);
            data.setId(id);
            alertService.checkSensorThresholds(data);
            return data;
        } catch (Exception ex) {
            log.error("Failed to process sensor data", ex);
            return new SensorData();
        }
    }

    /** Returns today's detailed readings for a given conveyor. */
    public List<SensorData> getTodayStats(String conveyorId) {
        try {
            return sensorRepository.findTodayByConveyor(conveyorId);
        } catch (Exception ex) {
            log.error("Failed to fetch today stats for {}", conveyorId, ex);
            return Collections.emptyList();
        }
    }

    /** Returns weekly aggregated summary for a given conveyor. */
    public List<Map<String, Object>> getWeeklySummary(String conveyorId) {
        try {
            return sensorRepository.findLast7DaysSummary(conveyorId);
        } catch (Exception ex) {
            log.error("Failed to fetch weekly summary for {}", conveyorId, ex);
            return Collections.emptyList();
        }
    }

    /** Returns all sensor rows across conveyors. */
    public List<SensorData> getAllData() {
        try {
            return sensorRepository.findAll();
        } catch (Exception ex) {
            log.error("Failed to fetch all sensor data", ex);
            return Collections.emptyList();
        }
    }

    /** Returns today's aggregate map for one conveyor card. */
    public Map<String, Object> getTodayAggregate(String conveyorId) {
        try {
            return sensorRepository.findTodayAggregate(conveyorId);
        } catch (Exception ex) {
            log.error("Failed to fetch aggregate for {}", conveyorId, ex);
            return Map.of("total_items", 0, "avg_vibration", 0.0, "avg_current", 0.0);
        }
    }
}
