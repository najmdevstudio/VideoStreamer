package com.najmdevstudio;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.bytedeco.javacv.OpenCVFrameGrabber;

import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private OpenCVFrameGrabber grabber;
    private boolean streaming = true;
    private ImageView imageView;
    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        imageView = new ImageView();
        imageView.setFitWidth(640);
        imageView.setFitHeight(480);
        imageView.setPreserveRatio(true);

        Button pauseBtn = new Button("Pause");
        Button resumeBtn = new Button("Resume");
        Button closeBtn = new Button("Close");

        pauseBtn.setOnAction(e -> streaming = false);
        resumeBtn.setOnAction(e -> streaming = true);
        closeBtn.setOnAction(e -> {
            streaming = false;
            stopCamera();
            Platform.exit();
        });

        HBox controlBox = new HBox(10, pauseBtn, resumeBtn, closeBtn);
        controlBox.setStyle("-fx-padding: 10; -fx-alignment: center;");

        BorderPane root = new BorderPane();
        root.setCenter(imageView);
        root.setBottom(controlBox);

        stage.setScene(new Scene(root, 700, 550));
        stage.setTitle("JavaFX + JavaCV Webcam Viewer");
        stage.show();

        startCamera();
    }

    private void startCamera() {
        grabber = new OpenCVFrameGrabber(0);
        try {
            grabber.start();
        } catch (FrameGrabber.Exception e) {
            throw new RuntimeException("Failed to start webcam: " + e.getMessage(), e);
        }

        Thread cameraThread = new Thread(() -> {
            Java2DFrameConverter converter = new Java2DFrameConverter();
            while (true) {
                if (streaming) {
                    try {
                        Frame frame = grabber.grab();
                        if (frame != null && frame.image != null) {
                            BufferedImage bufferedImage = converter.convert(frame);
                            WritableImage fxImage = SwingFXUtils.toFXImage(bufferedImage, null);
                            Platform.runLater(() -> imageView.setImage(fxImage));
                        }
                        Thread.sleep(15); // ~15 FPS
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    try {
                        Thread.sleep(100); // Don't hammer the CPU when paused
                    } catch (InterruptedException ignored) {}
                }
            }
        });
        cameraThread.setDaemon(true);
        cameraThread.start();
    }

    private void stopCamera() {
        try {
            if (grabber != null) grabber.stop();
        } catch (FrameGrabber.Exception e) {
            e.printStackTrace();
        }
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}