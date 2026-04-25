package com.factory.monitor.model;

/**
 * Represents a worker scanning their NFC card.
 * Each row captures a check-in or check-out event.
 */
public class WorkerEvent {
    private Long id;
    private String workerId;
    private String workerName;
    private String conveyorId;
    private String eventType;
    private String timestamp;

    public WorkerEvent() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWorkerId() {
        return workerId;
    }

    public void setWorkerId(String workerId) {
        this.workerId = workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }

    public String getConveyorId() {
        return conveyorId;
    }

    public void setConveyorId(String conveyorId) {
        this.conveyorId = conveyorId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
