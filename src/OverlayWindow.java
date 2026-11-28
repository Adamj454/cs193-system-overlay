import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

public class OverlayWindow extends Application {
    private ScheduledExecutorService scheduler;
    private long[] prevTicks;

    @Override
    public void start(Stage stage) {
        Label label = new Label("Initializing telemetry...");
        Scene scene = new Scene(new StackPane(label), 360, 150);

        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        CentralProcessor processor = hardware.getProcessor();
        GlobalMemory memory = hardware.getMemory();
        prevTicks = processor.getSystemCpuLoadTicks();

        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                String text = formatTelemetry(processor, memory);
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        label.setText(text);
                    }
                });
            }
        }, 0L, 1L, TimeUnit.SECONDS);

        stage.setOnCloseRequest(event -> {
            if (scheduler != null) {
                scheduler.shutdownNow();
            }
        });

        stage.setTitle("System Overlay");
        stage.setScene(scene);
        stage.setAlwaysOnTop(true);
        stage.setOpacity(0.85);
        stage.show();
    }

    @Override
    public void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    private String formatTelemetry(CentralProcessor processor, GlobalMemory memory) {
        double load = processor.getSystemCpuLoadBetweenTicks(prevTicks);
        prevTicks = processor.getSystemCpuLoadTicks();
        double cpuPercent = load * 100.0;

        long totalBytes = memory.getTotal();
        long availableBytes = memory.getAvailable();
        long usedBytes = totalBytes - availableBytes;

        double gib = 1024.0 * 1024.0 * 1024.0;
        double usedGib = usedBytes / gib;
        double totalGib = totalBytes / gib;

        return String.format(
                Locale.US,
                "CPU Load: %.1f%%%nMemory: %.2f / %.2f GiB",
                cpuPercent,
                usedGib,
                totalGib);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
