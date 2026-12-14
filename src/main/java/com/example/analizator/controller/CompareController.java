package com.example.analizator.controller;

import com.example.analizator.model.ComparisonRecord;
import com.example.analizator.navigation.AppScreen;
import com.example.analizator.navigation.ScreenNavigator;
import com.example.analizator.service.SequenceAnalyzer;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Locale;

public class CompareController {

    @FXML private ComboBox<String> sequenceTypeCombo;
    @FXML private TextArea seq1Input;
    @FXML private TextArea seq2Input;
    @FXML private Label inputInfoLabel;
    @FXML private Label statusLabel;

    @FXML private Label typeBadge;
    @FXML private Label matchesLabel;
    @FXML private Label differencesLabel;
    @FXML private Label similarityLabel;
    @FXML private Label lengthSummaryLabel;

    @FXML private TextFlow seq1DiffFlow;
    @FXML private TextFlow seq2DiffFlow;

    private final SequenceAnalyzer analyzer = new SequenceAnalyzer();
    private ComparisonRecord lastComparison;

    @FXML
    public void initialize() {
        sequenceTypeCombo.getItems().addAll("ДНК", "РНК");
        sequenceTypeCombo.setValue("ДНК");

        seq1Input.textProperty().addListener((obs, oldVal, newVal) -> updateInputInfo());
        seq2Input.textProperty().addListener((obs, oldVal, newVal) -> updateInputInfo());
        sequenceTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            typeBadge.setText(newVal);
            updateInputInfo();
        });
        updateInputInfo();
    }

    private void updateInputInfo() {
        String s1 = normalize(seq1Input.getText());
        String s2 = normalize(seq2Input.getText());
        String type = sequenceTypeCombo.getValue();

        boolean v1 = s1.isEmpty() || isValidForType(s1, type);
        boolean v2 = s2.isEmpty() || isValidForType(s2, type);

        inputInfoLabel.setText("Цепь 1: " + s1.length() + " • Цепь 2: " + s2.length());
        if (v1 && v2) {
            inputInfoLabel.setStyle("-fx-text-fill: #86b3a0;");
        } else {
            inputInfoLabel.setStyle("-fx-text-fill: #ff7b7b;");
        }
    }

    @FXML
    private void onBackClick() {
        goTo(AppScreen.MAIN);
    }

    @FXML
    private void onCompareClick() {
        String s1 = normalize(seq1Input.getText());
        String s2 = normalize(seq2Input.getText());
        String type = sequenceTypeCombo.getValue();

        if (s1.isEmpty() || s2.isEmpty()) {
            statusLabel.setText("Введите обе последовательности для сравнения!");
            return;
        }

        if (!isValidForType(s1, type) || !isValidForType(s2, type)) {
            statusLabel.setText("Ошибка: недопустимые символы для типа " + type + "!");
            return;
        }

        int minLen = Math.min(s1.length(), s2.length());
        int maxLen = Math.max(s1.length(), s2.length());

        int matches = 0;
        for (int i = 0; i < minLen; i++) {
            if (s1.charAt(i) == s2.charAt(i)) {
                matches++;
            }
        }

        int differences = (minLen - matches) + Math.abs(s1.length() - s2.length());
        double similarity = maxLen == 0 ? 0.0 : (matches * 100.0) / maxLen;

        typeBadge.setText(type);
        matchesLabel.setText(String.valueOf(matches));
        differencesLabel.setText(String.valueOf(differences));
        similarityLabel.setText(String.format(Locale.forLanguageTag("ru"), "%.2f%%", similarity));

        if (s1.length() == s2.length()) {
            lengthSummaryLabel.setText("Длина обеих цепей: " + s1.length() + " п.н.");
        } else {
            lengthSummaryLabel.setText(
                    "Длина цепей отличается: №1 = " + s1.length() + " п.н., №2 = " + s2.length() + " п.н. (расчёт по " + maxLen + " позициям)"
            );
        }

        lastComparison = new ComparisonRecord(
                0L, 0L, 0L, matches, differences, similarity, LocalDateTime.now().toString()
        );

        renderDiffFlows(s1, s2);
        statusLabel.setText("Сравнение выполнено!");
    }

    public ComparisonRecord getLastComparison() {
        return lastComparison;
    }

    @FXML
    private void onClearClick() {
        seq1Input.clear();
        seq2Input.clear();
        seq1DiffFlow.getChildren().clear();
        seq2DiffFlow.getChildren().clear();
        matchesLabel.setText("—");
        differencesLabel.setText("—");
        similarityLabel.setText("—");
        lengthSummaryLabel.setText("Длина цепей: —");
        lastComparison = null;
        updateInputInfo();
        statusLabel.setText("Поля очищены.");
    }

    @FXML
    private void onSamplePointMutationClick() {
        loadPair("ДНК", "ATGCGTACGTAGCTAG", "ATGCGTACCTAGCTAG");
    }

    @FXML
    private void onSampleIdenticalClick() {
        loadPair("ДНК", "ATGCGTACGTAGCTAGCTAG", "ATGCGTACGTAGCTAGCTAG");
    }

    @FXML
    private void onSampleDifferentLengthClick() {
        loadPair("РНК", "AUGCGUACGUAGCU", "AUGCGUACGUAGCUAGCU");
    }

    private void loadPair(String type, String first, String second) {
        sequenceTypeCombo.setValue(type);
        seq1Input.setText(first);
        seq2Input.setText(second);
        onCompareClick();
    }

    private void renderDiffFlows(String s1, String s2) {
        seq1DiffFlow.getChildren().clear();
        seq2DiffFlow.getChildren().clear();

        int maxLen = Math.max(s1.length(), s2.length());
        for (int i = 0; i < maxLen; i++) {
            boolean has1 = i < s1.length();
            boolean has2 = i < s2.length();

            if (has1) {
                char c1 = s1.charAt(i);
                boolean same = has2 && c1 == s2.charAt(i);
                Text t1 = new Text(c1 + " ");
                t1.setStyle(diffStyle(has2, same) + "-fx-font-size: 15px; -fx-font-weight: bold; -fx-font-family: Consolas;");
                seq1DiffFlow.getChildren().add(t1);
            }

            if (has2) {
                char c2 = s2.charAt(i);
                boolean same = has1 && c2 == s1.charAt(i);
                Text t2 = new Text(c2 + " ");
                t2.setStyle(diffStyle(has1, same) + "-fx-font-size: 15px; -fx-font-weight: bold; -fx-font-family: Consolas;");
                seq2DiffFlow.getChildren().add(t2);
            }
        }
    }

    private String diffStyle(boolean bothPresent, boolean same) {
        if (!bothPresent) {
            return "-fx-fill: #7fa896;";
        }
        return same ? "-fx-fill: #55d68b;" : "-fx-fill: #ff6b6b;";
    }

    private boolean isValidForType(String seq, String type) {
        return "ДНК".equals(type) ? analyzer.isValidDNA(seq) : analyzer.isValidRNA(seq);
    }

    private String normalize(String text) {
        return text == null ? "" : text.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private void goTo(AppScreen screen) {
        try {
            ScreenNavigator.navigateTo(seq1Input, screen);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Не удалось открыть экран: " + e.getMessage());
        }
    }
}