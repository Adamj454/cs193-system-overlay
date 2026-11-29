import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

public class OverlayWindow extends Application {
    // Opacity values for quick visibility toggling while keeping the Stage alive.
    private static final double VISIBLE_OPACITY = 0.65;
    private static final double HIDDEN_OPACITY = 0.0;

    // Compact HUD dimensions and top-right margin so text fills the box cleanly.
    private static final double WINDOW_WIDTH = 290.0;
    private static final double WINDOW_HEIGHT = 112.0;
    private static final double EDGE_MARGIN = 20.0;

    private Label label;
    private ScheduledExecutorService scheduler;
    private AnimationTimer frameTimer;
    private long[] prevTicks;
    private long frameCount;
    private long lastFpsCheckNanos;
    private double currentFps;
    private double currentCpuPercent;
    private double currentUsedGib;
    private double currentTotalGib;
    private boolean hiddenByShortcut = false;

    @Override
    public void start(Stage stage) {
        label = new Label("Initializing telemetry...");
        label.setStyle(
                "-fx-text-fill: #f0f2f5;"
                        + "-fx-font-size: 19px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-family: monospace;"
                        + "-fx-line-spacing: 2px;");

        // Dark HUD card container with rounded corners and tight padding.
        StackPane root = new StackPane(label);
        root.setStyle(
                "-fx-background-color: rgba(28, 30, 36, 0.85);"
                        + "-fx-background-radius: 8;"
                        + "-fx-padding: 10;");

        // Transparent Scene/Stage removes the default white window background.
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT, Color.TRANSPARENT);
        scene.setFill(Color.TRANSPARENT);

        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        CentralProcessor processor = hardware.getProcessor();
        GlobalMemory memory = hardware.getMemory();
        // Capture initial CPU ticks so subsequent polls compute delta CPU usage.
        prevTicks = processor.getSystemCpuLoadTicks();

        // Measure overlay render frame rate over 1-second windows via AnimationTimer.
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

        // Use a daemon thread so background polling never blocks JVM shutdown.
        scheduler = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable runnable) {
                Thread thread = new Thread(runnable, "telemetry-poller");
                thread.setDaemon(true);
                return thread;
            }
        });

        // Poll hardware metrics every second and push formatted text to the UI thread.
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

        // Toggle visibility with Ctrl+Shift+O while the overlay window has focus.
        final KeyCombination toggleShortcut = new KeyCodeCombination(
                KeyCode.O,
                KeyCombination.CONTROL_DOWN,
                KeyCombination.SHIFT_DOWN);

        scene.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                if (toggleShortcut.match(event)) {
                    toggleOverlayOpacity(stage);
                    event.consume();
                }
            }
        });

        stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent event) {
                stopBackgroundTasks();
                Platform.exit();
            }
        });

        // Position near the top-right corner of the primary visual screen bounds.
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double topRightX = bounds.getMaxX() - WINDOW_WIDTH - EDGE_MARGIN;
        double topRightY = bounds.getMinY() + EDGE_MARGIN;

        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setTitle("System Overlay");
        stage.setScene(scene);
        stage.setX(topRightX);
        stage.setY(topRightY);
        stage.setAlwaysOnTop(true);
        stage.setOpacity(VISIBLE_OPACITY);
        stage.show();
    }

    @Override
    public void stop() {
        stopBackgroundTasks();
    }

    private void toggleOverlayOpacity(Stage stage) {
        if (hiddenByShortcut) {
            hiddenByShortcut = false;
            stage.setOpacity(VISIBLE_OPACITY);
        } else {
            hiddenByShortcut = true;
            stage.setOpacity(HIDDEN_OPACITY);
        }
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

        // Convert bytes to binary gibibytes (GiB) for consistent memory readouts.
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
