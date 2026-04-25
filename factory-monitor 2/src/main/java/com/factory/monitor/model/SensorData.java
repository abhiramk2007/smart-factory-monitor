package com.factory.monitor.model;

/**
 * This class represents one snapshot of sensor readings from a conveyor.
 * It maps directly to a row in the sensor_data table.
 */
public class SensorData {
    private Long id;
    private String conveyorId;
    private int itemCount;
    private double vibrationLevel;
    private double currentDraw;
    private String timestamp;

    public SensorData() {
    }

    public SensorData(Long id, String conveyorId, int itemCount, double vibrationLevel, double currentDraw, String timestamp) {
        this.id = id;
        this.conveyorId = conveyorId;
        this.itemCount = itemCount;
        this.vibrationLevel = vibrationLevel;
        this.currentDraw = currentDraw;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConveyorId() {
        return conveyorId;
    }

    public void setConveyorId(String conveyorId) {
        this.conveyorId = conveyorId;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public double getVibrationLevel() {
        return vibrationLevel;
    }

    public void setVibrationLevel(double vibrationLevel) {
        this.vibrationLevel = vibrationLevel;
    }

    public double getCurrentDraw() {
        return currentDraw;
    }

    public void setCurrentDraw(double currentDraw) {
        this.currentDraw = currentDraw;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
