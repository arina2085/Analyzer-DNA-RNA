package com.example.analizator.controller;

import com.example.analizator.model.RecentAnalysisItem;
import com.example.analizator.navigation.AppScreen;
import com.example.analizator.navigation.ScreenNavigator;
import com.example.analizator.service.RecentAnalysesStore;
import com.example.analizator.service.UserSessionStore;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

public class MainController {

    @FXML private VBox recentAnalysesBox;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        renderRecentAnalyses();
        if (statusLabel != null && UserSessionStore.getCurrentUser() != null) {
            statusLabel.setText("Профиль: " + UserSessionStore.getCurrentUser().name() + " • Готов к работе");
        }
    }

    private void renderRecentAnalyses() {
        if (recentAnalysesBox == null) {
            return;
        }
        recentAnalysesBox.getChildren().clear();

        List<RecentAnalysisItem> items = RecentAnalysesStore.getRecent();
        for (RecentAnalysisItem item : items) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("recent-row");

            Label nameLabel = new Label(item.name());
            nameLabel.getStyleClass().add("recent-name");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label lengthLabel = new Label(item.length() + " нуклеотидов");
            lengthLabel.getStyleClass().add("recent-length");

            row.getChildren().addAll(nameLabel, spacer, lengthLabel);
            row.setOnMouseClicked(e ->
                    statusLabel.setText("Выбран анализ: " + item.name() + " (" + item.length() + " нуклеотидов)")
            );
            recentAnalysesBox.getChildren().add(row);
        }
    }

    @FXML
    private void onAnalyzeClick() {
        goTo(AppScreen.ANALYZER);
    }

    @FXML
    private void onCompareClick() {
        goTo(AppScreen.COMPARE);
    }

    @FXML
    private void onHistoryClick() {
        goTo(AppScreen.HISTORY);
    }

    @FXML
    private void onStatsClick() {
        goTo(AppScreen.STATS);
    }

    @FXML
    private void onSettingsClick() {
        goTo(AppScreen.SETTINGS);
    }

    @FXML
    private void onOpenBuilderClick() {
        goTo(AppScreen.BUILDER);
    }

    private void goTo(AppScreen screen) {
        try {
            ScreenNavigator.navigateTo(statusLabel, screen);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Не удалось открыть экран: " + e.getMessage());
        }
    }


}