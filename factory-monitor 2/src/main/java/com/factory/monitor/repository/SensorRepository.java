package com.factory.monitor.repository;

import com.factory.monitor.model.SensorData;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Repository responsible for raw SQL operations on sensor_data table.
 * It stores readings and returns detailed or aggregated sensor information.
 */
@Repository
public class SensorRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SensorData> sensorRowMapper = (rs, rowNum) -> {
        SensorData data = new SensorData();
        data.setId(rs.getLong("id"));
        data.setConveyorId(rs.getString("conveyor_id"));
        data.setItemCount(rs.getInt("item_count"));
        data.setVibrationLevel(rs.getDouble("vibration_level"));
        data.setCurrentDraw(rs.getDouble("current_draw"));
        data.setTimestamp(rs.getString("timestamp"));
        return data;
    };

    public SensorRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Saves one sensor snapshot into sensor_data table. */
    public Long save(SensorData data) {
        String sql = "INSERT INTO sensor_data (conveyor_id, item_count, vibration_level, current_draw) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, data.getConveyorId(), data.getItemCount(), data.getVibrationLevel(), data.getCurrentDraw());
        return jdbcTemplate.queryForObject("SELECT last_insert_rowid()", Long.class);
    }

    /** Returns all readings for one conveyor. */
    public List<SensorData> findByConveyorId(String conveyorId) {
        String sql = "SELECT * FROM sensor_data WHERE conveyor_id = ? ORDER BY timestamp DESC";
        return jdbcTemplate.query(sql, sensorRowMapper, conveyorId);
    }

    /** Returns today's readings for one conveyor only. */
    public List<SensorData> findTodayByConveyor(String conveyorId) {
        String sql = "SELECT * FROM sensor_data WHERE conveyor_id = ? AND date(timestamp) = date('now') ORDER BY timestamp DESC";
        return jdbcTemplate.query(sql, sensorRowMapper, conveyorId);
    }

    /** Returns last 7 day aggregates by date for one conveyor. */
    public List<Map<String, Object>> findLast7DaysSummary(String conveyorId) {
        String sql = "SELECT date(timestamp) AS date, SUM(item_count) AS total_items, AVG(vibration_level) AS avg_vibration, AVG(current_draw) AS avg_current " +
                "FROM sensor_data WHERE conveyor_id = ? AND date(timestamp) >= date('now', '-6 days') " +
                "GROUP BY date(timestamp) ORDER BY date(timestamp)";
        return jdbcTemplate.queryForList(sql, conveyorId);
    }

    /** Returns every reading across conveyors in newest-first order. */
    public List<SensorData> findAll() {
        String sql = "SELECT * FROM sensor_data ORDER BY timestamp DESC";
        return jdbcTemplate.query(sql, sensorRowMapper);
    }

    /** Returns today's aggregate stats for one conveyor. */
    public Map<String, Object> findTodayAggregate(String conveyorId) {
        String sql = "SELECT COALESCE(SUM(item_count),0) AS total_items, COALESCE(AVG(vibration_level),0) AS avg_vibration, COALESCE(AVG(current_draw),0) AS avg_current " +
                "FROM sensor_data WHERE conveyor_id = ? AND date(timestamp) = date('now')";
        return jdbcTemplate.queryForMap(sql, conveyorId);
    }
}
