package com.bms.model;

public class Battery_Data {
    private double voltage;
    private double current;
    private double temperature;
    private double stateOfCharge;   // %
    private double capacity;        // mAh
    private boolean charging;
    private boolean discharging;
    private String status = "Unknown";
    private long timestamp = System.currentTimeMillis();

    public double getVoltage() { return voltage; }
    public void setVoltage(double voltage) { this.voltage = voltage; }

    public double getCurrent() { return current; }
    public void setCurrent(double current) { this.current = current; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public double getStateOfCharge() { return stateOfCharge; }
    public void setStateOfCharge(double stateOfCharge) { this.stateOfCharge = stateOfCharge; }

    public double getCapacity() { return capacity; }
    public void setCapacity(double capacity) { this.capacity = capacity; }

    public boolean isCharging() { return charging; }
    public void setCharging(boolean charging) { this.charging = charging; }

    public boolean isDischarging() { return discharging; }
    public void setDischarging(boolean discharging) { this.discharging = discharging; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return String.format(
                "BatteryData{V=%.2fV, I=%.2fA, T=%.1f°C, SOC=%.1f%%, Cap=%.0fmAh, charging=%s, discharging=%s, status=%s}",
                voltage, current, temperature, stateOfCharge, capacity, charging, discharging, status
        );
    }
}
