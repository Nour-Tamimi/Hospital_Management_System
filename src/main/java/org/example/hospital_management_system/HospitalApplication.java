package org.example.hospital_management_system;

import javafx.application.Application;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.hospital_management_system.util.AnimatedBackground;

import java.io.IOException;

public class HospitalApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/login.fxml"));

        Parent root = loader.load();

        // ITTT: animated background behind the login screen
        AnimatedBackground.install(root);

        Scene scene = new Scene(root, 1280, 800);

        String css = getClass().getResource("/css/hospital.css").toExternalForm();
        scene.getStylesheets().add(css);

        // Login -> Dashboard -> Logout all swap the scene root, so every new
        // root gets its own animated background automatically.
        scene.rootProperty().addListener(
                (obs, oldRoot, newRoot) -> AnimatedBackground.install(newRoot));

        // Apply hospital.css to every pop-up window as well
        // (Add/Edit Patient form, alerts, confirmation and reset-password dialogs).
        Window.getWindows().addListener((ListChangeListener<Window>) change -> {
            while (change.next()) {
                if (!change.wasAdded()) {
                    continue;
                }
                for (Window window : change.getAddedSubList()) {
                    if (window instanceof Stage
                            && window.getScene() != null
                            && !window.getScene().getStylesheets().contains(css)) {
                        window.getScene().getStylesheets().add(css);
                    }
                }
            }
        });

        stage.setTitle("ITTT - Hospital Management System");
        stage.setScene(scene);
        stage.setMaximized(true);   // remove this line if you prefer the 1280x800 start size
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}