package org.example.gyogyszer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * A JavaFX alkalmazás belépési pontja.
 * Az FXML-alapú főablakot tölti be és jeleníti meg.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/MainView.fxml")
            );
            Scene scene = new Scene(loader.load(), 800, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/styles/app.css").toExternalForm()
            );

            primaryStage.setTitle("💊 Gyógyszer Dóziskalkulátor");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(750);
            primaryStage.setMinHeight(600);
            primaryStage.show();
        } catch (IOException e) {
            showErrorAndExit("Nem sikerült betölteni a főablakot!", e);
        }
    }

    private void showErrorAndExit(String message, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Kritikus hiba");
        alert.setHeaderText("Az alkalmazás nem tudott elindulni!");
        alert.setContentText(message + "\n\n" + e.getMessage());
        alert.showAndWait();
        System.exit(1);
    }

    public static void main(String[] args) {
        launch(args);
    }
}