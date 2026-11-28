import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

public class OverlayWindow extends Application {
    private ScheduledExecutorService scheduler;
    private AnimationTimer frameTimer;
    private long[] prevTicks;
    private long frameCount;
    private long lastFpsCheckNanos;
    private double currentFps;
    private double currentCpuPercent;
    private double currentUsedGib;
    private double currentTotalGib;

    @Override
    public void start(Stage stage) {
        Label label = new Label("Initializing telemetry...");
        Scene scene = new Scene(new StackPane(label), 360, 160);

        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        CentralProcessor processor = hardware.getProcessor();
        GlobalMemory memory = hardware.getMemory();
        prevTicks = processor.getSystemCpuLoadTicks();

        lastFpsCheckNanos = System.nanoTime();
        frameTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                frameCount = frameCount + 1;
                long elapsedNanos = now - lastFpsCheckNanos;
                if (elapsedNanos >= 1_000_000_000L) {
                    currentFps = (frameCount * 1_000_000_000.0) / elapsedNanos;
                    frameCount = 0;
                    lastFpsCheckNanos = now;
                }
            }
        };
        frameTimer.start();

        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                updateHardwareMetrics(processor, memory);
                final String formattedText = formatTelemetry();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        label.setText(formattedText);
                    }
                });
            }
        }, 0L, 1L, TimeUnit.SECONDS);

        stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent event) {
                stopBackgroundTasks();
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
        stopBackgroundTasks();
    }

    private void stopBackgroundTasks() {
        if (frameTimer != null) {
            frameTimer.stop();
        }
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    private void updateHardwareMetrics(CentralProcessor processor, GlobalMemory memory) {
        double load = processor.getSystemCpuLoadBetweenTicks(prevTicks);
        prevTicks = processor.getSystemCpuLoadTicks();
        currentCpuPercent = load * 100.0;

        long totalBytes = memory.getTotal();
        long availableBytes = memory.getAvailable();
        long usedBytes = totalBytes - availableBytes;

        double gib = 1024.0 * 1024.0 * 1024.0;
        currentUsedGib = usedBytes / gib;
        currentTotalGib = totalBytes / gib;
    }

    private String formatTelemetry() {
        return String.format(
                Locale.US,
                "FPS (Overlay): %.1f%nCPU Load: %.1f%%%nMemory: %.2f / %.2f GiB",
                currentFps,
                currentCpuPercent,
                currentUsedGib,
                currentTotalGib);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
