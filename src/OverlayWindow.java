import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class OverlayWindow extends Application {
    @Override
    public void start(Stage stage) {
        Label label = new Label("CS 193 System Overlay - Window Check");
        Scene scene = new Scene(new StackPane(label), 320, 140);
        stage.setTitle("System Overlay");
        stage.setScene(scene);
	stage.setAlwaysOnTop(true);
	stage.setOpacity(0.85);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
