package com.bms.communication;

import com.bms.model.Battery_Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class ESP32_Communication {

    public interface BatteryDataListener {
        void onDataReceived(Battery_Data data);
        void onConnectionStatusChanged(boolean connected);
        void onError(String error);
    }

    private final List<BatteryDataListener> listeners = new ArrayList<>();
    private boolean connected = false;
    private boolean monitoring = false;
    private Timer timer;
    private final Random random = new Random();

    public void addListener(BatteryDataListener l) {
        if (l != null && !listeners.contains(l)) listeners.add(l);
    }

    public void removeListener(BatteryDataListener l) {
        listeners.remove(l);
    }

    public boolean connect() {
        connected = true;
        fireConn(true);
        return true;
    }

    public void disconnect() {
        stopMonitoring();
        connected = false;
        fireConn(false);
    }

    public boolean isConnected() {
        return connected;
    }

    public String getInterfaceInfo() {
        return connected ? "Mock Serial Port (/dev/ttyUSB0)" : "Disconnected";
    }

    public boolean startMonitoring() {
        if (!connected) return false;
        if (monitoring) return true;

        monitoring = true;
        timer = new Timer("mock-esp32");
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (!monitoring) return;
                Battery_Data data = new Battery_Data();

                data.setVoltage(3.5 + random.nextDouble() * 0.7);
                data.setCurrent(-0.5 + random.nextDouble());
                data.setTemperature(25 + random.nextDouble() * 10);
                double soc = Math.max(0, Math.min(100, 50 + random.nextGaussian() * 10));
                data.setStateOfCharge(soc);
                data.setCapacity(2200);
                data.setCharging(data.getCurrent() > 0.05);
                data.setStatus(data.isCharging() ? "Charging" : (data.getCurrent() < -0.05 ? "Discharging" : "Idle"));
                data.setTimestamp(System.currentTimeMillis());

                fireData(data);
            }
        }, 0, 500); // ~2 Hz update
        return true;
    }

    public boolean stopMonitoring() {
        monitoring = false;
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        return true;
    }

    public boolean resetESP32() {
        if (!connected) return false;
        stopMonitoring();
        return true;
    }

    private void fireConn(boolean c) {
        for (BatteryDataListener l : new ArrayList<>(listeners)) l.onConnectionStatusChanged(c);
    }

    private void fireData(Battery_Data d) {
        for (BatteryDataListener l : new ArrayList<>(listeners)) l.onDataReceived(d);
    }

    @SuppressWarnings("unused")
    private void fireError(String msg) {
        for (BatteryDataListener l : new ArrayList<>(listeners)) l.onError(msg);
    }
}
