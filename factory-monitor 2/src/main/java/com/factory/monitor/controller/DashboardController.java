package com.factory.monitor.controller;

import com.factory.monitor.model.Alert;
import com.factory.monitor.service.AlertService;
import com.factory.monitor.service.SensorService;
import com.factory.monitor.service.WorkerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller that combines conveyor, worker, and alert metrics.
 * It provides dashboard overview and alert management APIs.
 */
@RestController
@RequestMapping("/api")
public class DashboardController {
    private final SensorService sensorService;
    private final WorkerService workerService;
    private final AlertService alertService;

    public DashboardController(SensorService sensorService, WorkerService workerService, AlertService alertService) {
        this.sensorService = sensorService;
        this.workerService = workerService;
        this.alertService = alertService;
    }

    /** Returns the combined dashboard summary object for UI cards. */
    @GetMapping("/dashboard/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        List<Map<String, Object>> conveyors = List.of(buildConveyorSummary("conveyor_a"), buildConveyorSummary("conveyor_b"));
        List<Map<String, Object>> workers = workerService.getWorkerStatusSummary();
        long activeWorkers = workers.stream().filter(w -> "WORKING".equals(w.get("status"))).count();
        int activeAlerts = alertService.getActiveAlerts().size();

        return ResponseEntity.ok(Map.of(
                "conveyors", conveyors,
                "activeWorkers", activeWorkers,
                "totalWorkersToday", workers.size(),
                "activeAlerts", activeAlerts));
    }

    /** Returns all unresolved alerts for the dashboard alert list. */
    @GetMapping("/alerts/active")
    public ResponseEntity<List<Alert>> getActiveAlerts() {
        return ResponseEntity.ok(alertService.getActiveAlerts());
    }

    /** Marks a specific alert resolved by ID. */
    @PostMapping("/alerts/resolve/{alertId}")
    public ResponseEntity<Map<String, String>> resolveAlert(@PathVariable Long alertId) {
        boolean ok = alertService.resolveAlert(alertId);
        return ResponseEntity.ok(Map.of("status", ok ? "resolved" : "not_found"));
    }

    private Map<String, Object> buildConveyorSummary(String conveyorId) {
        Map<String, Object> agg = sensorService.getTodayAggregate(conveyorId);
        double avgVibration = ((Number) agg.get("avg_vibration")).doubleValue();
        double avgCurrent = ((Number) agg.get("avg_current")).doubleValue();
        String status = avgVibration > 75 || avgCurrent > 8 ? "CRITICAL" : (avgVibration > 60 || avgCurrent > 6.5 ? "WARNING" : "NORMAL");
        return Map.of(
                "conveyorId", conveyorId,
                "todayItemCount", ((Number) agg.get("total_items")).intValue(),
                "avgVibration", avgVibration,
                "avgCurrent", avgCurrent,
                "status", status);
    }
}
