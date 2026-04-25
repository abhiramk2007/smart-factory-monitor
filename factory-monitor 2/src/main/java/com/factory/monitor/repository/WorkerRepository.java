package com.factory.monitor.repository;

import com.factory.monitor.model.WorkerEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Repository handling SQL access for worker_events.
 * It stores events and provides daily/weekly attendance summaries.
 */
@Repository
public class WorkerRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<WorkerEvent> workerRowMapper = (rs, rowNum) -> {
        WorkerEvent event = new WorkerEvent();
        event.setId(rs.getLong("id"));
        event.setWorkerId(rs.getString("worker_id"));
        event.setWorkerName(rs.getString("worker_name"));
        event.setConveyorId(rs.getString("conveyor_id"));
        event.setEventType(rs.getString("event_type"));
        event.setTimestamp(rs.getString("timestamp"));
        return event;
    };

    public WorkerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Saves one worker check-in/check-out event. */
    public Long saveEvent(WorkerEvent event) {
        String sql = "INSERT INTO worker_events (worker_id, worker_name, conveyor_id, event_type) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, event.getWorkerId(), event.getWorkerName(), event.getConveyorId(), event.getEventType());
        return jdbcTemplate.queryForObject("SELECT last_insert_rowid()", Long.class);
    }

    /** Returns only today's worker events in timestamp order. */
    public List<WorkerEvent> findEventsToday() {
        String sql = "SELECT * FROM worker_events WHERE date(timestamp) = date('now') ORDER BY timestamp";
        return jdbcTemplate.query(sql, workerRowMapper);
    }

    /** Returns the most recent event for a worker or null when absent. */
    public WorkerEvent findWorkerLastEvent(String workerId) {
        String sql = "SELECT * FROM worker_events WHERE worker_id = ? ORDER BY timestamp DESC LIMIT 1";
        List<WorkerEvent> events = jdbcTemplate.query(sql, workerRowMapper, workerId);
        return events.isEmpty() ? null : events.get(0);
    }

    /** Returns daily check-in count per worker for recent week. */
    public List<Map<String, Object>> findWeeklySummary() {
        String sql = "SELECT worker_id, MAX(worker_name) AS worker_name, date(timestamp) AS date, " +
                "SUM(CASE WHEN event_type = 'CHECK_IN' THEN 1 ELSE 0 END) AS check_ins " +
                "FROM worker_events WHERE date(timestamp) >= date('now', '-6 days') " +
                "GROUP BY worker_id, date(timestamp) ORDER BY date(timestamp), worker_id";
        return jdbcTemplate.queryForList(sql);
    }
}
