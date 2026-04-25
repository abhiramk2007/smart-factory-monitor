package com.factory.monitor.controller;

import com.factory.monitor.model.WorkerEvent;
import com.factory.monitor.service.WorkerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for worker attendance events and summaries.
 * It forwards requests to WorkerService business logic.
 */
@RestController
@RequestMapping("/api/worker")
public class WorkerController {
    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    /** Accepts NFC scan and returns auto-resolved check-in/out status. */
    @PostMapping("/nfc-event")
    public ResponseEntity<Map<String, Object>> postNfcEvent(@RequestBody WorkerEvent event) {
        WorkerEvent saved = workerService.processNfcEvent(event);
        return ResponseEntity.ok(Map.of(
                "status", saved.getEventType(),
                "workerId", saved.getWorkerId(),
                "timestamp", saved.getTimestamp()));
    }

    /** Returns live worker status list for today's active workforce. */
    @GetMapping("/status")
    public ResponseEntity<List<Map<String, Object>>> getWorkerStatus() {
        return ResponseEntity.ok(workerService.getWorkerStatusSummary());
    }

    /** Returns weekly worker attendance/check-in summary rows. */
    @GetMapping("/weekly-summary")
    public ResponseEntity<List<Map<String, Object>>> getWeeklySummary() {
        List<Map<String, Object>> raw = workerService.getWeeklyWorkerSummary();
        List<Map<String, Object>> mapped = raw.stream().map(row -> Map.of(
                "workerId", row.get("worker_id"),
                "workerName", row.get("worker_name"),
                "date", row.get("date"),
                "checkIns", row.get("check_ins")))
                .toList();
        return ResponseEntity.ok(mapped);
    }
}
