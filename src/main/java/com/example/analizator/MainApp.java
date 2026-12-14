package com.example.analizator;

import com.example.analizator.database.DatabaseManager;
import com.example.analizator.database.SqliteUserRepository;
import com.example.analizator.service.UserSessionStore;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        DatabaseManager.initializeSchema();

        UserSessionStore.setRepository(new SqliteUserRepository());

        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/example/analizator/fxml/main.fxml"));
        Scene scene = new Scene(loader.load(), 900, 600);
        scene.getStylesheets().add(
                MainApp.class.getResource("/com/example/analizator/css/style.css").toExternalForm());

        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
                e.consume();
            }
        });

        stage.setTitle("DNA/RNA Analyzer");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(550);
        stage.setMaximized(true);
        stage.setFullScreenExitHint("Нажмите Esc, чтобы выйти из полноэкранного режима");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}