package com.example.analizator.navigation;

import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;

public final class ScreenNavigator {

    private ScreenNavigator() {}

    public static void navigateTo(Node anyNodeOnScene, AppScreen screen) throws IOException {
        URL fxmlUrl = ScreenNavigator.class.getResource(screen.getFxmlPath());
        if (fxmlUrl == null) {
            throw new IOException("Не найден FXML-файл: " + screen.getFxmlPath());
        }
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        Stage stage = (Stage) anyNodeOnScene.getScene().getWindow();
        stage.setTitle(screen.getWindowTitle());

        root.setTranslateY(16);
        root.setScaleX(0.985);
        root.setScaleY(0.985);

        stage.getScene().setRoot(root);

        TranslateTransition slide = new TranslateTransition(Duration.millis(380), root);
        slide.setFromY(16);
        slide.setToY(0);

        ScaleTransition expand = new ScaleTransition(Duration.millis(380), root);
        expand.setFromX(0.985);
        expand.setFromY(0.985);
        expand.setToX(1.0);
        expand.setToY(1.0);

        ParallelTransition together = new ParallelTransition(slide, expand);
        together.play();
    }
}