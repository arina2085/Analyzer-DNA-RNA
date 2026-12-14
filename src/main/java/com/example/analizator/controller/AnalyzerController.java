package com.example.analizator.controller;

import com.example.analizator.model.AnalysisRecord;
import com.example.analizator.navigation.AppScreen;
import com.example.analizator.navigation.ScreenNavigator;
import com.example.analizator.service.*;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.prefs.Preferences;

public class AnalyzerController {

    private static final String KEY_DEFAULT_TYPE = "default_sequence_type";
    private static final String KEY_PRECISION = "decimal_precision";
    private static final String KEY_AUTO_NORMALIZE = "auto_normalize";
    private static final String KEY_AUTO_SAVE = "auto_save_history";
    private static final String KEY_STOP_CODON = "stop_at_stop_codon";
    private static final String KEY_COLOR_BASES = "color_nucleotides";

    @FXML private TextField sequenceNameField;
    @FXML private ComboBox<String> sequenceTypeCombo;
    @FXML private TextArea sequenceInput;
    @FXML private Label validationLabel;
    @FXML private Label statusLabel;

    @FXML private Label seqTitleBadge;
    @FXML private Label typeLabel;
    @FXML private Label aCountLabel, tCountLabel, gCountLabel, cCountLabel, uCountLabel;
    @FXML private Label aPercentLabel, tPercentLabel, gPercentLabel, cPercentLabel, uPercentLabel;
    @FXML private Label gcRowLabel, atRowLabel, lengthLabel;

    @FXML private TextFlow sequencePreviewFlow;
    @FXML private TextArea complementField;
    @FXML private TextArea transcriptionField;
    @FXML private FlowPane codonFlow;
    @FXML private Label proteinLabel;

    private final SequenceAnalyzer analyzer = new SequenceAnalyzer();
    private final Preferences prefs = Preferences.userNodeForPackage(SettingsController.class);
    private AnalysisRecord lastAnalysis;


    @FXML
    public void initialize() {
        sequenceTypeCombo.getItems().addAll("ДНК", "РНК");
        sequenceTypeCombo.setValue(prefs.get(KEY_DEFAULT_TYPE, "ДНК"));

        sequenceInput.textProperty().addListener((obs, oldVal, newVal) -> updateLiveValidation());
        sequenceTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateLiveValidation());
        updateLiveValidation();
    }

    private String prepareSequence(String raw) {
        if (raw == null) {
            return "";
        }
        boolean autoNormalize = prefs.getBoolean(KEY_AUTO_NORMALIZE, true);
        if (autoNormalize) {
            return raw.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        }
        return raw;
    }

    private String formatPercent(double value) {
        String precisionSetting = prefs.get(KEY_PRECISION, "1 знак (55.0%)");
        String pattern = precisionSetting.startsWith("2") ? "%.2f%%" : "%.1f%%";
        return String.format(Locale.forLanguageTag("ru"), pattern, value);
    }

    private void updateLiveValidation() {
        String seq = prepareSequence(sequenceInput.getText());
        String type = sequenceTypeCombo.getValue();

        if (seq.isEmpty()) {
            validationLabel.setText("Длина: 0 • Ожидание ввода");
            validationLabel.setStyle("-fx-text-fill: #86b3a0;");
            return;
        }

        boolean valid = "ДНК".equals(type) ? analyzer.isValidDNA(seq) : analyzer.isValidRNA(seq);
        if (valid) {
            validationLabel.setText("Корректно • Длина: " + seq.length() + " п.н.");
            validationLabel.setStyle("-fx-text-fill: #55dbc5;");
        } else {
            validationLabel.setText("Недопустимые символы для " + type + " • Длина: " + seq.length());
            validationLabel.setStyle("-fx-text-fill: #ff7b7b;");
        }
    }

    @FXML
    private void onBackClick() {
        try {
            ScreenNavigator.navigateTo(sequenceInput, AppScreen.MAIN);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Не удалось вернуться в меню: " + e.getMessage());
        }
    }

    @FXML
    private void onAnalyzeClick() {
        String sequence = prepareSequence(sequenceInput.getText());

        if (sequence.isEmpty()) {
            statusLabel.setText("Введите последовательность!");
            return;
        }

        String type = sequenceTypeCombo.getValue();
        boolean valid = "ДНК".equals(type) ? analyzer.isValidDNA(sequence) : analyzer.isValidRNA(sequence);
        if (!valid) {
            statusLabel.setText("Ошибка: недопустимые символы в последовательности!");
            return;
        }

        String seqName = (sequenceNameField != null && !sequenceNameField.getText().trim().isEmpty())
                ? sequenceNameField.getText().trim()
                : "Без названия";
        if (seqTitleBadge != null) {
            seqTitleBadge.setText(seqName);
        }

        int length = analyzer.getLength(sequence);
        int countA = analyzer.countNucleotide(sequence, 'A');
        int countT = analyzer.countNucleotide(sequence, 'T');
        int countG = analyzer.countNucleotide(sequence, 'G');
        int countC = analyzer.countNucleotide(sequence, 'C');
        int countU = analyzer.countNucleotide(sequence, 'U');
        double gc = analyzer.calculateGC(sequence);
        double at = analyzer.calculateAT(sequence);

        typeLabel.setText(type);
        lengthLabel.setText(length + " п.н.");

        setBase(aCountLabel, aPercentLabel, countA, length);
        setBase(tCountLabel, tPercentLabel, countT, length);
        setBase(gCountLabel, gPercentLabel, countG, length);
        setBase(cCountLabel, cPercentLabel, countC, length);
        setBase(uCountLabel, uPercentLabel, countU, length);

        gcRowLabel.setText(formatPercent(gc));
        atRowLabel.setText(formatPercent(at));

        String complement = "ДНК".equals(type)
                ? analyzer.getComplementDNA(sequence)
                : analyzer.getComplementRNA(sequence);
        String rna = "ДНК".equals(type)
                ? analyzer.transcribeDNAtoRNA(sequence)
                : sequence;

        complementField.setText(complement);
        transcriptionField.setText("ДНК".equals(type) ? rna : "Транскрипция применяется к ДНК");

        showColoredSequence(sequence);
        String protein = showCodons(rna);

        lastAnalysis = new AnalysisRecord(
                0L, 0L, length,
                countA, countT, countG, countC, countU,
                gc, at, complement, rna, protein,
                LocalDateTime.now().toString()
        );

        boolean autoSave = prefs.getBoolean(KEY_AUTO_SAVE, true);
        if (autoSave) {
            HistoryStore.addEntry(seqName, type, length, gc, sequence);
            RecentAnalysesStore.addAnalysis(seqName, length);
            statusLabel.setText("Анализ «" + seqName + "» выполнен и сохранён в историю!");
        } else {
            statusLabel.setText("Анализ «" + seqName + "» выполнен (автосохранение отключено)");
        }
    }

    public AnalysisRecord getLastAnalysis() {
        return lastAnalysis;
    }

    @FXML
    private void onClearClick() {
        if (sequenceNameField != null) sequenceNameField.clear();
        if (seqTitleBadge != null) seqTitleBadge.setText("Без названия");
        sequenceInput.clear();
        complementField.clear();
        transcriptionField.clear();
        sequencePreviewFlow.getChildren().clear();
        codonFlow.getChildren().clear();

        lengthLabel.setText("—");
        gcRowLabel.setText("—");
        atRowLabel.setText("—");
        proteinLabel.setText("Белок: —");
        resetBase(aCountLabel, aPercentLabel);
        resetBase(tCountLabel, tPercentLabel);
        resetBase(gCountLabel, gPercentLabel);
        resetBase(cCountLabel, cPercentLabel);
        resetBase(uCountLabel, uPercentLabel);
        lastAnalysis = null;
        updateLiveValidation();
        statusLabel.setText("Поля очищены.");
    }

    @FXML
    private void onSampleGlobinClick() {
        loadSample("HBB_GLOBIN", "ATGGTGCATCTGACTCCTGAGGAGAAGTCTGCCGTTACTGCCCTGTGGGGCAAGGTG");
    }

    @FXML
    private void onSampleLacClick() {
        loadSample("LAC_OPERON", "ATGACCATGATTACGCCAAGCTTTCCAGTCGGGAAACCTGTCGTGCCAGCTGCATTAATGAATCGGCCAACGCGCGGGG");
    }

    @FXML
    private void onSampleTataClick() {
        loadSample("TATA_BOX", "TATAAAAGGCTGATCGATCGTATAAA");
    }

    @FXML
    private void onCopyComplementClick() {
        copyToClipboard(complementField.getText(), "Комплементарная цепь скопирована ✓");
    }

    @FXML
    private void onCopyTranscriptClick() {
        copyToClipboard(transcriptionField.getText(), "Транскрипт скопирован ✓");
    }

    private void loadSample(String name, String sequence) {
        if (sequenceNameField != null) sequenceNameField.setText(name);
        sequenceTypeCombo.setValue("ДНК");
        sequenceInput.setText(sequence);
        onAnalyzeClick();
    }

    private void copyToClipboard(String value, String message) {
        if (value == null || value.isEmpty()) {
            statusLabel.setText("Нечего копировать — сначала выполните анализ");
            return;
        }
        ClipboardContent content = new ClipboardContent();
        content.putString(value);
        Clipboard.getSystemClipboard().setContent(content);
        statusLabel.setText(message);
    }

    private void setBase(Label countLabel, Label percentLabel, int count, int length) {
        countLabel.setText(String.valueOf(count));
        percentLabel.setText(formatPercent(count * 100.0 / length));
    }

    private void resetBase(Label countLabel, Label percentLabel) {
        countLabel.setText("0");
        percentLabel.setText(formatPercent(0.0));
    }

    private void showColoredSequence(String sequence) {
        sequencePreviewFlow.getChildren().clear();
        boolean colorEnabled = prefs.getBoolean(KEY_COLOR_BASES, true);

        for (char nucleotide : sequence.toCharArray()) {
            Text text = new Text(nucleotide + " ");
            String fill = colorEnabled ? colorFor(nucleotide) : "-fx-fill: #d8efe4;";
            text.setStyle(fill + "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: Consolas;");
            sequencePreviewFlow.getChildren().add(text);
        }
    }

    private String showCodons(String rna) {
        codonFlow.getChildren().clear();
        List<String> codons = analyzer.getCodons(rna);
        boolean stopAtStopCodon = prefs.getBoolean(KEY_STOP_CODON, true);

        StringBuilder protein = new StringBuilder();
        int index = 0;

        for (String codon : codons) {
            String amino = analyzer.codonToAminoAcid(codon);
            VBox chip = new VBox(2);
            chip.setAlignment(Pos.CENTER);
            chip.getStyleClass().addAll("codon-chip", "codon-c" + (index % 6));

            Label codonLabel = new Label(codon);
            codonLabel.getStyleClass().add("codon-text");
            Label aminoLabel = new Label(amino);
            aminoLabel.getStyleClass().add("codon-aa");
            chip.getChildren().addAll(codonLabel, aminoLabel);
            codonFlow.getChildren().add(chip);

            if ("Stop".equals(amino)) {
                protein.append(protein.length() == 0 ? "Stop" : "-Stop");
                if (stopAtStopCodon) {
                    break;
                }
            } else {
                protein.append(protein.length() == 0 ? amino : "-" + amino);
            }
            index++;
        }

        String result = protein.length() == 0 ? "—" : protein.toString();
        proteinLabel.setText("Белок: " + result);
        return result;
    }

    private String colorFor(char nucleotide) {
        return switch (nucleotide) {
            case 'A' -> "-fx-fill: #55d68b;";
            case 'T' -> "-fx-fill: #ff6b6b;";
            case 'G' -> "-fx-fill: #65aaff;";
            case 'C' -> "-fx-fill: #f5c451;";
            case 'U' -> "-fx-fill: #c792ea;";
            default  -> "-fx-fill: #91a2ba;";
        };
    }

    private void appendToken(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        String current = sequenceInput.getText() == null ? "" : sequenceInput.getText();
        sequenceInput.setText(current + token);
        sequenceInput.positionCaret(sequenceInput.getText().length());
    }

    @FXML private void onAppendA() { appendToken("A"); }
    @FXML private void onAppendT() { appendToken("T"); }
    @FXML private void onAppendG() { appendToken("G"); }
    @FXML private void onAppendC() { appendToken("C"); }
    @FXML private void onAppendU() { appendToken("U"); }

    @FXML private void onAppendStartDna() {
        sequenceTypeCombo.setValue("ДНК");
        appendToken("ATG");
    }

    @FXML private void onAppendStartRna() {
        sequenceTypeCombo.setValue("РНК");
        appendToken("AUG");
    }

    @FXML private void onAppendTataBox() {
        sequenceTypeCombo.setValue("ДНК");
        appendToken("TATAAA");
    }

    @FXML
    private void onBackspaceClick() {
        String current = sequenceInput.getText();
        if (current == null || current.isEmpty()) {
            return;
        }
        sequenceInput.setText(current.substring(0, current.length() - 1));
        sequenceInput.positionCaret(sequenceInput.getText().length());
    }
}