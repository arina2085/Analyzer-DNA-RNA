package com.example.analizator.controller;

import com.example.analizator.navigation.AppScreen;
import com.example.analizator.navigation.ScreenNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.io.IOException;

public class AboutController {

    @FXML private TextFlow logoRibbon;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        renderLogoRibbon();
    }

    private void renderLogoRibbon() {
        if (logoRibbon == null) {
            return;
        }
        logoRibbon.getChildren().clear();
        String sample = "5' - A T G G C T A A G C U - 3'";
        for (char ch : sample.toCharArray()) {
            Text t = new Text(String.valueOf(ch));
            String color = switch (ch) {
                case 'A' -> "-fx-fill: #55d68b;";
                case 'T' -> "-fx-fill: #ff6b6b;";
                case 'G' -> "-fx-fill: #65aaff;";
                case 'C' -> "-fx-fill: #f5c451;";
                case 'U' -> "-fx-fill: #c792ea;";
                default  -> "-fx-fill: #7fa896;";
            };
            t.setStyle(color + "-fx-font-family: Consolas; -fx-font-size: 12px; -fx-font-weight: bold;");
            logoRibbon.getChildren().add(t);
        }
    }

    @FXML
    private void onBackClick() {
        goTo(AppScreen.SETTINGS);
    }

    @FXML
    private void onOpenAnalizatorClick() {
        goTo(AppScreen.ANALYZER);
    }

    @FXML
    private void onCopyInfoClick() {
        String info = """
                DNA / RNA Sequence Analyzer v1.0.0
                Приложение на JavaFX для анализа биологических последовательностей:
                валидация ДНК/РНК, нуклеотидный состав, GC%, комплементарная цепь,
                транскрипция ДНК → РНК, трансляция кодонов, сравнение и история анализов.
                """;
        ClipboardContent content = new ClipboardContent();
        content.putString(info);
        Clipboard.getSystemClipboard().setContent(content);
        statusLabel.setText("Сведения о программе скопированы в буфер обмена ✓");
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