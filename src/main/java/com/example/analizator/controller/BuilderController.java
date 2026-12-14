package com.example.analizator.controller;

import com.example.analizator.model.OrganismComparisonResult;
import com.example.analizator.model.ReferenceSequenceEntry;
import com.example.analizator.model.SequenceMatch;
import com.example.analizator.navigation.AppScreen;
import com.example.analizator.navigation.ScreenNavigator;
import com.example.analizator.service.HistoryStore;
import com.example.analizator.service.RecentAnalysesStore;
import com.example.analizator.service.ReferenceCatalogStore;
import com.example.analizator.service.SequenceRecognizer;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class BuilderController {

    @FXML private ComboBox<String> typeCombo;

    @FXML private Button btnA;
    @FXML private Button btnT;
    @FXML private Button btnG;
    @FXML private Button btnC;
    @FXML private Button btnU;
    @FXML private Button btnTataBox;

    @FXML private Button btnCodonStart;
    @FXML private Button btnCodonAla;
    @FXML private Button btnCodonGly;
    @FXML private Button btnCodonSer;
    @FXML private Button btnCodonLeu;
    @FXML private Button btnCodonVal;
    @FXML private Button btnCodonPro;
    @FXML private Button btnCodonPhe;
    @FXML private Button btnCodonStopAmber;
    @FXML private Button btnCodonStopOchre;

    @FXML private TextArea chainArea;
    @FXML private TextFlow coloredChainFlow;
    @FXML private Label chainStatsLabel;
    @FXML private Label nucleotideRuleHintLabel;

    @FXML private Label recognitionSummaryLabel;
    @FXML private VBox recognitionResultsContainer;

    @FXML private Label comparisonSummaryLabel;
    @FXML private VBox comparisonResultsContainer;

    @FXML private TextField refTitleField;
    @FXML private TextField refOrganismField;
    @FXML private ComboBox<String> refGroupCombo;
    @FXML private TextField refRoleField;

    @FXML private Label statusLabel;

    private final SequenceRecognizer recognizer = new SequenceRecognizer();

    private final KeyCodeCombination SHORTCUT_SAVE =
            new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN);
    private final KeyCodeCombination SHORTCUT_BACK =
            new KeyCodeCombination(KeyCode.ESCAPE);

    @FXML
    public void initialize() {
        typeCombo.getItems().addAll("ДНК", "РНК");
        typeCombo.setValue("ДНК");
        typeCombo.valueProperty().addListener((obs, oldVal, newVal) -> onTypeChanged(newVal));

        refGroupCombo.getItems().addAll(
                "Млекопитающее", "Бактерия", "Гриб", "Вирус", "Растение", "Модель"
        );
        refGroupCombo.setValue("Млекопитающее");

        chainArea.textProperty().addListener((obs, oldVal, newVal) -> {
            updateChainStats();
            updateColoredChainFlow();
        });

        updateNucleotideAvailability();
        updateChainStats();
        updateColoredChainFlow();

        setupButtonHoverAnimations();

        setupKeyboardShortcuts();

        setupCloseConfirmation();
    }

    private void setupButtonHoverAnimations() {
        List<Button> buttons = List.of(
                btnA, btnT, btnG, btnC, btnU, btnTataBox,
                btnCodonStart, btnCodonAla, btnCodonGly, btnCodonSer,
                btnCodonLeu, btnCodonVal, btnCodonPro, btnCodonPhe,
                btnCodonStopAmber, btnCodonStopOchre
        );

        for (Button btn : buttons) {
            btn.setOnMouseEntered(e -> {
                ScaleTransition scale = new ScaleTransition(Duration.millis(120), btn);
                scale.setFromX(1.0);
                scale.setFromY(1.0);
                scale.setToX(1.08);
                scale.setToY(1.08);
                scale.play();
            });
            btn.setOnMouseExited(e -> {
                ScaleTransition scale = new ScaleTransition(Duration.millis(120), btn);
                scale.setFromX(1.08);
                scale.setFromY(1.08);
                scale.setToX(1.0);
                scale.setToY(1.0);
                scale.play();
            });
        }
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setTextFill(Color.web("#f87171")); // красный

        TranslateTransition shake = new TranslateTransition(Duration.millis(60), statusLabel);
        shake.setFromX(0);
        shake.setToX(8);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();

        PauseTransition reset = new PauseTransition(Duration.seconds(2.5));
        reset.setOnFinished(e -> statusLabel.setTextFill(Color.web("#7da896")));
        reset.play();
    }

    private void setupKeyboardShortcuts() {
        chainArea.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            newScene.getRoot().addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.S && event.isControlDown()) {
                    onSaveToHistoryClick();
                    event.consume();
                    return;
                }
                if (event.getCode() == KeyCode.ESCAPE) {
                    onBackClick();
                    event.consume();
                }
            });
        });
    }

    private void setupCloseConfirmation() {
        chainArea.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            newScene.windowProperty().addListener((obs2, oldWindow, newWindow) -> {
                if (!(newWindow instanceof Stage stage)) {
                    return;
                }
                stage.setOnCloseRequest(event -> {
                    String seq = cleanSequence();
                    if (seq.isEmpty()) {
                        return; // нечего терять
                    }
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Цепь не сохранена в историю. Закрыть окно?",
                            ButtonType.YES, ButtonType.NO);
                    confirm.setTitle("Подтверждение");
                    confirm.setHeaderText("Несохранённые данные");
                    Optional<ButtonType> answer = confirm.showAndWait();
                    if (answer.isPresent() && answer.get() == ButtonType.NO) {
                        event.consume(); // отменяем закрытие
                    }
                });
            });
        });
    }

    private boolean isRnaMode() {
        return "РНК".equals(typeCombo.getValue());
    }

    private boolean isValidForCurrentMode(String seq) {
        if (seq == null || seq.isEmpty()) {
            return false;
        }
        String allowed = isRnaMode() ? "ACGU" : "ACGT";
        for (int i = 0; i < seq.length(); i++) {
            if (allowed.indexOf(seq.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }

    private String describeInvalidCharacters(String seq) {
        if (isRnaMode() && seq.indexOf('T') >= 0) {
            return "В режиме РНК недопустим тимин (T) и посторонние символы.";
        }
        if (!isRnaMode() && seq.indexOf('U') >= 0) {
            return "В режиме ДНК недопустим урацил (U) и посторонние символы.";
        }
        return "Цепь содержит недопустимые символы для типа " + typeCombo.getValue() + ".";
    }

    private void onTypeChanged(String newType) {
        updateNucleotideAvailability();

        String current = chainArea.getText();
        if (current != null && !current.isEmpty()) {
            String sanitized = "РНК".equals(newType)
                    ? current.replace("T", "").replace("t", "")
                    : current.replace("U", "").replace("u", "");
            if (!sanitized.equals(current)) {
                chainArea.setText(sanitized);
                showError("Удалены нуклеотиды, недопустимые для типа " + newType);
                return;
            }
        }
        updateColoredChainFlow();
        statusLabel.setText("Выбран тип цепи: " + newType);
    }

    private void updateNucleotideAvailability() {
        boolean rna = isRnaMode();

        btnT.setDisable(rna);
        btnU.setDisable(!rna);
        btnTataBox.setDisable(rna);

        btnCodonStart.setText("+ " + adaptTriplet("AUG") + " (Старт / Met)");
        btnCodonAla.setText("+ " + adaptTriplet("GCU") + " (Аланин / Ala)");
        btnCodonGly.setText("+ " + adaptTriplet("GGU") + " (Глицин / Gly)");
        btnCodonSer.setText("+ " + adaptTriplet("UCU") + " (Серин / Ser)");
        btnCodonLeu.setText("+ " + adaptTriplet("CUU") + " (Лейцин / Leu)");
        btnCodonVal.setText("+ " + adaptTriplet("GUU") + " (Валин / Val)");
        btnCodonPro.setText("+ " + adaptTriplet("CCU") + " (Пролин / Pro)");
        btnCodonPhe.setText("+ " + adaptTriplet("UUU") + " (Фенилаланин / Phe)");
        btnCodonStopAmber.setText("+ " + adaptTriplet("UAG") + " (Стоп-кодон)");
        btnCodonStopOchre.setText("+ " + adaptTriplet("UAA") + " (Стоп-кодон)");

        if (rna) {
            nucleotideRuleHintLabel.setText("Режим РНК: тимин (T) недоступен, используется урацил (U)");
        } else {
            nucleotideRuleHintLabel.setText("Режим ДНК: урацил (U) недоступен, используется тимин (T)");
        }
    }

    private String adaptTriplet(String rnaTriplet) {
        return isRnaMode() ? rnaTriplet : rnaTriplet.replace('U', 'T');
    }

    private void appendCodon(String rnaTriplet) {
        appendBases(adaptTriplet(rnaTriplet));
    }

    @FXML private void onAppendCodonStart() { appendCodon("AUG"); }
    @FXML private void onAppendCodonAla() { appendCodon("GCU"); }
    @FXML private void onAppendCodonGly() { appendCodon("GGU"); }
    @FXML private void onAppendCodonSer() { appendCodon("UCU"); }
    @FXML private void onAppendCodonLeu() { appendCodon("CUU"); }
    @FXML private void onAppendCodonVal() { appendCodon("GUU"); }
    @FXML private void onAppendCodonPro() { appendCodon("CCU"); }
    @FXML private void onAppendCodonPhe() { appendCodon("UUU"); }
    @FXML private void onAppendCodonStopAmber() { appendCodon("UAG"); }
    @FXML private void onAppendCodonStopOchre() { appendCodon("UAA"); }

    private void appendBases(String bases) {
        if (bases == null || bases.isEmpty()) {
            return;
        }
        String normalized = bases.toUpperCase(Locale.ROOT);
        if (isRnaMode() && normalized.indexOf('T') >= 0) {
            showError("Тимин (T) недоступен для РНК");
            return;
        }
        if (!isRnaMode() && normalized.indexOf('U') >= 0) {
            showError("Урацил (U) недоступен для ДНК");
            return;
        }

        String current = chainArea.getText() == null ? "" : chainArea.getText();
        chainArea.setText(current + normalized);
        chainArea.positionCaret(chainArea.getText().length());
    }

    @FXML private void onAppendA() { appendBases("A"); }
    @FXML private void onAppendG() { appendBases("G"); }
    @FXML private void onAppendC() { appendBases("C"); }

    @FXML
    private void onAppendT() {
        if (isRnaMode()) {
            showError("Нельзя выбрать тимин (T) в режиме РНК");
            return;
        }
        appendBases("T");
    }

    @FXML
    private void onAppendU() {
        if (!isRnaMode()) {
            showError("Нельзя выбрать урацил (U) в режиме ДНК");
            return;
        }
        appendBases("U");
    }

    @FXML
    private void onAppendTataBox() {
        if (isRnaMode()) {
            showError("Мотив TATAAA относится к ДНК");
            return;
        }
        appendBases("TATAAA");
    }

    @FXML
    private void onBackspaceClick() {
        String current = chainArea.getText();
        if (current == null || current.isEmpty()) {
            return;
        }
        chainArea.setText(current.substring(0, current.length() - 1));
        chainArea.positionCaret(chainArea.getText().length());
    }

    @FXML
    private void onClearClick() {
        chainArea.clear();
        coloredChainFlow.getChildren().clear();
        recognitionResultsContainer.getChildren().clear();
        comparisonResultsContainer.getChildren().clear();
        recognitionSummaryLabel.setText("Нажмите «Распознать мотивы» после сборки цепи");
        comparisonSummaryLabel.setText("Нажмите «Сравнить с организмами» для оценки схожести с эталонами");
        statusLabel.setText("Цепь очищена");
    }

    private String cleanSequence() {
        String raw = chainArea.getText();
        return raw == null ? "" : raw.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private void updateChainStats() {
        String seq = cleanSequence();
        int len = seq.length();
        long gcCount = seq.chars().filter(ch -> ch == 'G' || ch == 'C').count();
        double gcPercent = len == 0 ? 0.0 : (gcCount * 100.0) / len;
        chainStatsLabel.setText(
                String.format(Locale.forLanguageTag("ru"), "Длина: %d • GC: %.1f%%", len, gcPercent)
        );
    }

    private void updateColoredChainFlow() {
        coloredChainFlow.getChildren().clear();
        String seq = cleanSequence();
        if (seq.isEmpty()) {
            Text empty = new Text("Цепь пока пуста");
            empty.setFill(Color.web("#7da896"));
            empty.setFont(Font.font("Consolas", FontWeight.NORMAL, 15));
            coloredChainFlow.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < seq.length(); i++) {
            char ch = seq.charAt(i);
            Text t = new Text(String.valueOf(ch));
            t.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
            t.setFill(colorForBase(ch));
            coloredChainFlow.getChildren().add(t);
        }
    }

    private Color colorForBase(char base) {
        return switch (base) {
            case 'A' -> Color.web("#4ade80");
            case 'T' -> Color.web("#38bdf8");
            case 'U' -> Color.web("#f472b6");
            case 'G' -> Color.web("#facc15");
            case 'C' -> Color.web("#55dbc5");
            default -> Color.web("#f87171");
        };
    }

    @FXML
    private void onRecognizeClick() {
        String seq = cleanSequence();
        if (seq.isEmpty()) {
            recognitionSummaryLabel.setText("Сначала соберите или введите цепь.");
            recognitionResultsContainer.getChildren().clear();
            return;
        }
        if (!isValidForCurrentMode(seq)) {
            String msg = describeInvalidCharacters(seq);
            showError(msg);
            recognitionSummaryLabel.setText(msg);
            recognitionResultsContainer.getChildren().clear();
            return;
        }

        String apiType = isRnaMode() ? "RNA" : "DNA";
        List<SequenceMatch> matches = recognizer.recognize(seq, apiType);
        recognitionResultsContainer.getChildren().clear();

        if (matches.isEmpty()) {
            recognitionSummaryLabel.setText("Известных мотивов в справочнике не найдено.");
            return;
        }

        recognitionSummaryLabel.setText("Найдено совпадений: " + matches.size());
        for (SequenceMatch match : matches) {
            VBox card = new VBox(4);
            card.getStyleClass().add("match-card");

            Label title = new Label(match.title() + " • " + match.matchPercent() + "% (" + match.matchedAtPosition() + ")");
            title.getStyleClass().add("match-title");
            title.setWrapText(true);

            Label role = new Label("Что даёт цепь: " + match.biologicalRole());
            role.getStyleClass().add("match-body");
            role.setWrapText(true);

            Label orgs = new Label("Характерно для: " + String.join(", ", match.organisms()));
            orgs.getStyleClass().add("match-body");
            orgs.setWrapText(true);

            card.getChildren().addAll(title, role, orgs);
            recognitionResultsContainer.getChildren().add(card);
        }
    }

    @FXML
    private void onCompareOrganismsClick() {
        String seq = cleanSequence();
        if (seq.isEmpty()) {
            comparisonSummaryLabel.setText("Сначала соберите или введите цепь.");
            comparisonResultsContainer.getChildren().clear();
            return;
        }
        if (!isValidForCurrentMode(seq)) {
            String msg = describeInvalidCharacters(seq);
            showError(msg);
            comparisonSummaryLabel.setText(msg);
            comparisonResultsContainer.getChildren().clear();
            return;
        }

        String apiType = isRnaMode() ? "RNA" : "DNA";
        List<OrganismComparisonResult> results = ReferenceCatalogStore.compareWithCatalog(seq, apiType);
        comparisonResultsContainer.getChildren().clear();

        if (results.isEmpty()) {
            comparisonSummaryLabel.setText("Нет эталонов для выбранного типа цепи.");
            return;
        }

        OrganismComparisonResult best = results.get(0);
        comparisonSummaryLabel.setText(
                "Наибольшая схожесть: " + best.entry().organismName() + " (" + best.similarityPercent() + "%)"
        );

        for (OrganismComparisonResult item : results) {
            ReferenceSequenceEntry ref = item.entry();
            VBox card = new VBox(4);
            card.getStyleClass().add("match-card");

            Label header = new Label(
                    ref.organismName() + " [" + ref.organismGroup() + "] — " + item.similarityPercent() + "% схожести"
            );
            header.getStyleClass().add("match-title");
            header.setWrapText(true);

            Label kind = new Label(ref.title() + " • " + item.matchKind());
            kind.getStyleClass().add("match-meta");
            kind.setWrapText(true);

            Label role = new Label("Что даёт цепь: " + ref.biologicalRole());
            role.getStyleClass().add("match-body");
            role.setWrapText(true);

            card.getChildren().addAll(header, kind, role);
            comparisonResultsContainer.getChildren().add(card);
        }
    }

    @FXML
    private void onAddToCatalogClick() {
        String seq = cleanSequence();
        if (seq.isEmpty()) {
            showError("Сначала соберите цепь для добавления в справочник.");
            return;
        }
        if (!isValidForCurrentMode(seq)) {
            showError(describeInvalidCharacters(seq));
            return;
        }

        ReferenceCatalogStore.addEntry(
                refTitleField.getText(),
                isRnaMode() ? "RNA" : "DNA",
                seq,
                refOrganismField.getText(),
                refGroupCombo.getValue(),
                refRoleField.getText()
        );

        refTitleField.clear();
        refOrganismField.clear();
        refRoleField.clear();
        statusLabel.setText("Эталон добавлен в справочник");
        onCompareOrganismsClick();
    }

    @FXML
    private void onSaveToHistoryClick() {
        String seq = cleanSequence();
        if (seq.isEmpty()) {
            showError("Нечего сохранять — цепь пуста.");
            return;
        }
        if (!isValidForCurrentMode(seq)) {
            showError(describeInvalidCharacters(seq));
            return;
        }

        long gcCount = seq.chars().filter(ch -> ch == 'G' || ch == 'C').count();
        double gcPercent = Math.round((gcCount * 1000.0) / seq.length()) / 10.0;
        String apiType = isRnaMode() ? "RNA" : "DNA";
        String entryName = (refTitleField.getText() == null || refTitleField.getText().isBlank())
                ? "BUILT_" + apiType
                : refTitleField.getText().trim();

        HistoryStore.addEntry(entryName, apiType, seq.length(), gcPercent, seq);
        RecentAnalysesStore.addAnalysis(entryName, seq.length());
        statusLabel.setText("Сохранено в историю текущего профиля");
    }

    @FXML
    private void onBackClick() {
        try {
            ScreenNavigator.navigateTo(chainArea, AppScreen.MAIN);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Ошибка перехода: " + e.getMessage());
        }
    }
}