package com.factory.monitor.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Startup data initializer for local demo/testing without ESP32 hardware.
 * It seeds one week of sensor, worker, and alert sample records.
 */
@Component
public class TestDataLoader implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(TestDataLoader.class);
    private final JdbcTemplate jdbcTemplate;

    public TestDataLoader(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Loads dummy rows when sensor_data table is empty. */
    @Override
    public void run(ApplicationArguments args) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sensor_data", Integer.class);
        if (count != null && count == 0) {
            seedSensorData();
            seedWorkerEvents();
            seedAlerts();
            log.info("Test data loaded successfully.");
        }
    }

    private void seedSensorData() {
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            int aItems = 300 + (6 - i) * 25;
            int bItems = 200 + (6 - i) * 30;
            double aVib = i == 2 ? 80 : 25 + (6 - i) * 6;
            double bVib = 20 + (6 - i) * 5;
            double aCurrent = 3.5 + (6 - i) * 0.35;
            double bCurrent = 3.0 + (6 - i) * 0.35;
            jdbcTemplate.update("INSERT INTO sensor_data (conveyor_id, item_count, vibration_level, current_draw, timestamp) VALUES (?, ?, ?, ?, datetime(?))", "conveyor_a", aItems, aVib, aCurrent, day + " 09:00:00");
            jdbcTemplate.update("INSERT INTO sensor_data (conveyor_id, item_count, vibration_level, current_draw, timestamp) VALUES (?, ?, ?, ?, datetime(?))", "conveyor_b", bItems, bVib, bCurrent, day + " 09:00:00");
        }
    }

    private void seedWorkerEvents() {
        String[][] workers = {
                {"W001", "Ravi Kumar", "conveyor_a"},
                {"W002", "Priya Mehta", "conveyor_b"},
                {"W003", "Anil Sharma", "conveyor_a"}
        };
        for (String[] worker : workers) {
            jdbcTemplate.update("INSERT INTO worker_events (worker_id, worker_name, conveyor_id, event_type) VALUES (?, ?, ?, 'CHECK_IN')", worker[0], worker[1], worker[2]);
            jdbcTemplate.update("INSERT INTO worker_events (worker_id, worker_name, conveyor_id, event_type) VALUES (?, ?, ?, 'CHECK_OUT')", worker[0], worker[1], worker[2]);
        }
    }

    private void seedAlerts() {
        jdbcTemplate.update("INSERT INTO alerts (conveyor_id, alert_type, message, severity, resolved) VALUES ('conveyor_a', 'HIGH_VIBRATION', 'Vibration spike detected', 'CRITICAL', 0)");
        jdbcTemplate.update("INSERT INTO alerts (conveyor_id, alert_type, message, severity, resolved) VALUES ('conveyor_b', 'HIGH_CURRENT', 'Current near overload', 'WARNING', 0)");
    }
}
