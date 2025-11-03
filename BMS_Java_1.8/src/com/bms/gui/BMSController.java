package com.bms.gui;

import com.bms.communication.ESP32_Communication;
import com.bms.model.Battery_Data;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

public class BMSController implements ESP32_Communication.BatteryDataListener {

    @FXML private Button connectBtn, disconnectBtn, startBtn, stopBtn, resetBtn, clearHistoryBtn, clearLogBtn, saveLogBtn;
    @FXML private Label statusLabel, interfaceLabel, voltageLabel, currentLabel, temperatureLabel, socLabel, capacityLabel, batteryStatusLabel;
    @FXML private ProgressBar socProgress;
    @FXML private TextArea historyArea, logArea;

    private final ESP32_Communication esp32Comm = new ESP32_Communication();
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm:ss");
    private static final long UI_UPDATE_MIN_PERIOD_MS = 100L; // ~10 Hz
    private final AtomicLong lastUiUpdateMs = new AtomicLong(0);
    private static final int MAX_HISTORY_LINES = 500;

    @FXML
    private void initialize() {
        esp32Comm.addListener(this);

        connectBtn.setOnAction(e -> connect());
        disconnectBtn.setOnAction(e -> disconnect());
        startBtn.setOnAction(e -> startMonitoring());
        stopBtn.setOnAction(e -> stopMonitoring());
        resetBtn.setOnAction(e -> resetESP());
        clearHistoryBtn.setOnAction(e -> historyArea.clear());
        clearLogBtn.setOnAction(e -> logArea.clear());
        saveLogBtn.setOnAction(e -> saveLog());

        updateConnectionStatus(false);
        updateInterfaceInfo();
    }

    private void connect() {
        try {
            boolean ok = esp32Comm.connect();
            if (ok) {
                updateConnectionStatus(true);
                updateInterfaceInfo();
                log("Connected");
            } else alert("Connection Error", "Failed to connect.");
        } catch (Exception ex) {
            onError("Connect failed: " + ex.getMessage());
        }
    }

    private void disconnect() {
        try {
            esp32Comm.stopMonitoring();
            esp32Comm.disconnect();
        } catch (Exception ex) {
            log("WARN: " + ex.getMessage());
        } finally {
            updateConnectionStatus(false);
            updateInterfaceInfo();
            log("Disconnected");
        }
    }

    private void startMonitoring() {
        if (!esp32Comm.isConnected()) { alert("Error", "Not connected."); return; }
        if (esp32Comm.startMonitoring()) log("Started monitoring");
        else alert("Error", "Failed to start monitoring.");
    }

    private void stopMonitoring() {
        if (esp32Comm.stopMonitoring()) log("Stopped monitoring");
    }

    private void resetESP() {
        if (!esp32Comm.isConnected()) { alert("Error", "Not connected."); return; }
        if (esp32Comm.resetESP32()) log("Reset command sent");
        else alert("Error", "Failed to reset.");
    }

    private void saveLog() {
        try (FileWriter fw = new FileWriter("bms-log.txt", false)) {
            fw.write(logArea.getText());
            alert("Success", "Log saved to bms-log.txt");
        } catch (Exception ex) { alert("Error", "Failed to save log: " + ex.getMessage()); }
    }

    private void updateConnectionStatus(boolean c) {
        statusLabel.setText(c ? "Connected" : "Disconnected");
        statusLabel.setStyle(c ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        connectBtn.setDisable(c);
        disconnectBtn.setDisable(!c);
        startBtn.setDisable(!c);
        stopBtn.setDisable(!c);
        resetBtn.setDisable(!c);
    }

    private void updateInterfaceInfo() {
        interfaceLabel.setText("Interface: " + (esp32Comm.isConnected() ? esp32Comm.getInterfaceInfo() : "Disconnected"));
    }

    private void log(String m) {
        String ts = TIME_FMT.format(new Date());
        logArea.appendText("[" + ts + "] " + m + "\n");
    }

    private void appendHistoryLine(String line) {
        historyArea.appendText(line + "\n");
        String[] lines = historyArea.getText().split("\n");
        if (lines.length > MAX_HISTORY_LINES) {
            StringBuilder sb = new StringBuilder();
            for (int i = lines.length - MAX_HISTORY_LINES; i < lines.length; i++) sb.append(lines[i]).append('\n');
            historyArea.setText(sb.toString());
            historyArea.positionCaret(historyArea.getText().length());
        }
    }

    private static double safeNum(double v, double def) {
        return (Double.isNaN(v) || Double.isInfinite(v)) ? def : v;
    }

    private void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle(title); a.setHeaderText(null); a.showAndWait();
    }

    @Override
    public void onDataReceived(Battery_Data raw) {
        long now = System.currentTimeMillis();
        if (now - lastUiUpdateMs.get() < UI_UPDATE_MIN_PERIOD_MS) return;
        lastUiUpdateMs.set(now);

        Platform.runLater(() -> {
            double V = safeNum(raw.getVoltage(), 0);
            double I = safeNum(raw.getCurrent(), 0);
            double T = safeNum(raw.getTemperature(), 0);
            double soc = Math.max(0, Math.min(100, safeNum(raw.getStateOfCharge(), 0)));
            double cap = Math.max(0, safeNum(raw.getCapacity(), 0));
            String st = (raw.getStatus() == null ? "Unknown" : raw.getStatus());

            voltageLabel.setText(String.format("%.2f V", V));
            currentLabel.setText(String.format("%.2f A", I));
            temperatureLabel.setText(String.format("%.1f °C", T));
            socLabel.setText(String.format("%.1f %%", soc));
            capacityLabel.setText(String.format("%.0f mAh", cap));
            batteryStatusLabel.setText(st);
            socProgress.setProgress(soc / 100.0);

            String line = String.format("%s  V=%.2fV  I=%.2fA  T=%.1f°C  SOC=%.1f%%  %s",
                    TIME_FMT.format(new Date(raw.getTimestamp())), V, I, T, soc, st);
            appendHistoryLine(line);
        });
    }

    @Override
    public void onConnectionStatusChanged(boolean c) {
        Platform.runLater(() -> { updateConnectionStatus(c); updateInterfaceInfo(); log(c ? "Connected" : "Disconnected"); });
    }

    @Override
    public void onError(String error) {
        Platform.runLater(() -> { log("ERROR: " + error); alert("Communication Error", error); });
    }
}
