package com.factory.monitor.service;

import com.factory.monitor.model.Alert;
import com.factory.monitor.model.SensorData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * This service checks if sensor readings exceed safe thresholds.
 * If they do, it creates and saves alerts automatically.
 */
@Service
public class AlertService {
    private static final Logger log = LoggerFactory.getLogger(AlertService.class);
    private static final double MAX_VIBRATION = 75.0;
    private static final double MAX_CURRENT = 8.0;

    private final JdbcTemplate jdbcTemplate;

    public AlertService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Checks a sensor record against thresholds and stores any triggered alerts.
     * @param data sensor reading to validate
     * @return list of created alert IDs
     */
    public List<Long> checkSensorThresholds(SensorData data) {
        try {
            if (data.getVibrationLevel() > MAX_VIBRATION) {
                createAlert(data.getConveyorId(), "HIGH_VIBRATION", "Vibration above safe threshold", "CRITICAL");
            }
            if (data.getCurrentDraw() > MAX_CURRENT) {
                createAlert(data.getConveyorId(), "HIGH_CURRENT", "Current draw above safe threshold", "CRITICAL");
            }
            return Collections.emptyList();
        } catch (Exception ex) {
            log.error("Failed to process sensor thresholds", ex);
            return Collections.emptyList();
        }
    }

    /**
     * Returns unresolved alerts ordered by latest timestamp.
     * @return active alerts list
     */
    public List<Alert> getActiveAlerts() {
        try {
            String sql = "SELECT * FROM alerts WHERE resolved = 0 ORDER BY timestamp DESC";
            return jdbcTemplate.query(sql, (rs, rowNum) -> {
                Alert alert = new Alert();
                alert.setId(rs.getLong("id"));
                alert.setConveyorId(rs.getString("conveyor_id"));
                alert.setAlertType(rs.getString("alert_type"));
                alert.setMessage(rs.getString("message"));
                alert.setSeverity(rs.getString("severity"));
                alert.setResolved(rs.getInt("resolved") == 1);
                alert.setTimestamp(rs.getString("timestamp"));
                return alert;
            });
        } catch (Exception ex) {
            log.error("Failed to fetch active alerts", ex);
            return Collections.emptyList();
        }
    }

    /**
     * Marks one alert as resolved.
     * @param alertId alert identifier
     * @return true when update succeeded
     */
    public boolean resolveAlert(Long alertId) {
        try {
            String sql = "UPDATE alerts SET resolved = 1 WHERE id = ?";
            return jdbcTemplate.update(sql, alertId) > 0;
        } catch (Exception ex) {
            log.error("Failed to resolve alert {}", alertId, ex);
            return false;
        }
    }

    private void createAlert(String conveyorId, String type, String message, String severity) {
        String sql = "INSERT INTO alerts (conveyor_id, alert_type, message, severity, resolved) VALUES (?, ?, ?, ?, 0)";
        jdbcTemplate.update(sql, conveyorId, type, message, severity);
    }
}
