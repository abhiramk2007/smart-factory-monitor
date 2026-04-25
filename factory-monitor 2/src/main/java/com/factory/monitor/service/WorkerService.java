package com.factory.monitor.service;

import com.factory.monitor.model.WorkerEvent;
import com.factory.monitor.repository.WorkerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Service containing worker attendance business rules.
 * It determines event type and computes live worker status summaries.
 */
@Service
public class WorkerService {
    private static final Logger log = LoggerFactory.getLogger(WorkerService.class);

    private final WorkerRepository workerRepository;

    public WorkerService(WorkerRepository workerRepository) {
        this.workerRepository = workerRepository;
    }

    /** Processes one NFC scan and auto-assigns CHECK_IN or CHECK_OUT. */
    public WorkerEvent processNfcEvent(WorkerEvent event) {
        try {
            WorkerEvent lastEvent = workerRepository.findWorkerLastEvent(event.getWorkerId());
            String nextType = (lastEvent == null || "CHECK_OUT".equals(lastEvent.getEventType())) ? "CHECK_IN" : "CHECK_OUT";
            event.setEventType(nextType);
            Long id = workerRepository.saveEvent(event);
            event.setId(id);
            event.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            return event;
        } catch (Exception ex) {
            log.error("Failed to process NFC event", ex);
            return new WorkerEvent();
        }
    }

    /** Returns current worker status for all workers seen today. */
    public List<Map<String, Object>> getWorkerStatusSummary() {
        try {
            List<WorkerEvent> todayEvents = workerRepository.findEventsToday();
            Map<String, WorkerEvent> lastEventByWorker = new LinkedHashMap<>();
            for (WorkerEvent event : todayEvents) {
                lastEventByWorker.put(event.getWorkerId(), event);
            }

            List<Map<String, Object>> summary = new ArrayList<>();
            for (WorkerEvent event : lastEventByWorker.values()) {
                String status = "CHECK_IN".equals(event.getEventType()) ? "WORKING" : "IDLE";
                summary.add(Map.of(
                        "workerId", event.getWorkerId(),
                        "workerName", Optional.ofNullable(event.getWorkerName()).orElse("Unknown"),
                        "conveyorId", Optional.ofNullable(event.getConveyorId()).orElse("-"),
                        "status", status,
                        "lastSeen", Optional.ofNullable(event.getTimestamp()).orElse("-")));
            }
            return summary;
        } catch (Exception ex) {
            log.error("Failed to fetch worker status summary", ex);
            return Collections.emptyList();
        }
    }

    /** Returns weekly grouped worker check-in counts. */
    public List<Map<String, Object>> getWeeklyWorkerSummary() {
        try {
            return workerRepository.findWeeklySummary();
        } catch (Exception ex) {
            log.error("Failed to fetch weekly worker summary", ex);
            return Collections.emptyList();
        }
    }
}
