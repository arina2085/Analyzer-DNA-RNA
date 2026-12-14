package com.example.analizator.controller;

import com.example.analizator.model.HistoryEntry;
import com.example.analizator.navigation.AppScreen;
import com.example.analizator.navigation.ScreenNavigator;
import com.example.analizator.service.HistoryStore;
import com.example.analizator.service.UserSessionStore;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class StatsController {

    @FXML private Label totalAnalysesLabel;
    @FXML private Label avgLengthLabel;
    @FXML private Label avgGcLabel;

    @FXML private ComboBox<String> typeFilterCombo;
    @FXML private Label dnaSummaryLabel;
    @FXML private Label rnaSummaryLabel;
    @FXML private ProgressBar dnaProgressBar;
    @FXML private ProgressBar rnaProgressBar;
    @FXML private Label statusLabel;

    @FXML private VBox chartCard;
    @FXML private Label chartModeBadge;
    @FXML private BarChart<String, Number> statsBarChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    private boolean chartVisible = true;

    @FXML
    public void initialize() {
        typeFilterCombo.getItems().addAll("Все", "DNA", "RNA");
        typeFilterCombo.setValue("Все");
        typeFilterCombo.valueProperty().addListener((obs, oldVal, newVal) -> refreshStats());

        refreshStats();
        HistoryStore.getEntries().addListener(
                (javafx.collections.ListChangeListener<HistoryEntry>) change -> refreshStats()
        );
    }

    @FXML
    private void onRefreshClick() {
        refreshStats();
    }

    @FXML
    private void onBackClick() {
        goTo(AppScreen.MAIN);
    }

    @FXML
    private void onToggleChartClick() {
        chartVisible = !chartVisible;
        chartCard.setVisible(chartVisible);
        chartCard.setManaged(chartVisible);
        if (chartVisible) {
            updateChart(getFilteredRecords(HistoryStore.getEntries()));
            statusLabel.setText("Диаграмма отображена");
        } else {
            statusLabel.setText("Диаграмма скрыта");
        }
    }

    private void refreshStats() {
        List<HistoryEntry> currentEntries = HistoryStore.getEntries();

        long totalAll = currentEntries.size();
        long dnaAll = currentEntries.stream().filter(r -> "DNA".equalsIgnoreCase(r.type())).count();
        long rnaAll = currentEntries.stream().filter(r -> "RNA".equalsIgnoreCase(r.type())).count();

        double dnaShare = totalAll == 0 ? 0.0 : (double) dnaAll / totalAll;
        double rnaShare = totalAll == 0 ? 0.0 : (double) rnaAll / totalAll;

        dnaProgressBar.setProgress(dnaShare);
        rnaProgressBar.setProgress(rnaShare);
        dnaSummaryLabel.setText(String.format(Locale.forLanguageTag("ru"), "%d (%.0f%%)", dnaAll, dnaShare * 100));
        rnaSummaryLabel.setText(String.format(Locale.forLanguageTag("ru"), "%d (%.0f%%)", rnaAll, rnaShare * 100));

        List<HistoryEntry> filtered = getFilteredRecords(currentEntries);
        double avgLength = filtered.stream().mapToInt(HistoryEntry::length).average().orElse(0.0);
        double avgGc = filtered.stream().mapToDouble(HistoryEntry::gcPercent).average().orElse(0.0);

        totalAnalysesLabel.setText(String.valueOf(filtered.size()));
        avgLengthLabel.setText(String.format(Locale.forLanguageTag("ru"), "%.0f п.н.", avgLength));
        avgGcLabel.setText(String.format(Locale.forLanguageTag("ru"), "%.1f%%", avgGc));

        updateChart(filtered);

        String userName = UserSessionStore.getCurrentUser() != null
                ? UserSessionStore.getCurrentUser().name()
                : "Профиль";
        statusLabel.setText("Профиль: " + userName + " • Фильтр: " + typeFilterCombo.getValue() + " • Записей: " + filtered.size());
    }

    private List<HistoryEntry> getFilteredRecords(List<HistoryEntry> source) {
        String filter = typeFilterCombo.getValue();
        if (filter == null || "Все".equals(filter)) {
            return source;
        }
        return source.stream()
                .filter(r -> filter.equalsIgnoreCase(r.type()))
                .toList();
    }

    private void updateChart(List<HistoryEntry> filtered) {
        statsBarChart.getData().clear();

        XYChart.Series<String, Number> avgLengthSeries = new XYChart.Series<>();
        avgLengthSeries.setName("Средняя длина (п.н.)");

        XYChart.Series<String, Number> avgGcSeries = new XYChart.Series<>();
        avgGcSeries.setName("Средний GC (%)");

        List<String> typesToPlot = "Все".equals(typeFilterCombo.getValue())
                ? List.of("DNA", "RNA")
                : List.of(typeFilterCombo.getValue());

        for (String type : typesToPlot) {
            List<HistoryEntry> byType = filtered.stream()
                    .filter(r -> type.equalsIgnoreCase(r.type()))
                    .toList();

            double len = byType.stream().mapToInt(HistoryEntry::length).average().orElse(0.0);
            double gc = byType.stream().mapToDouble(HistoryEntry::gcPercent).average().orElse(0.0);

            avgLengthSeries.getData().add(new XYChart.Data<>(type, Math.round(len)));
            avgGcSeries.getData().add(new XYChart.Data<>(type, Math.round(gc * 10.0) / 10.0));
        }

        statsBarChart.getData().addAll(avgLengthSeries, avgGcSeries);
    }

    private void goTo(AppScreen screen) {
        try {
            ScreenNavigator.navigateTo(totalAnalysesLabel, screen);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Не удалось открыть экран: " + e.getMessage());
        }
    }
}