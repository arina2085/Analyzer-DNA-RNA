package com.example.analizator.controller;

import com.example.analizator.model.HistoryEntry;
import com.example.analizator.navigation.AppScreen;
import com.example.analizator.navigation.ScreenNavigator;
import com.example.analizator.service.HistoryStore;
import com.example.analizator.service.SequenceAnalyzer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class HistoryController {

    @FXML private Label recordsCountLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    @FXML private ListView<HistoryEntry> historyListView;
    @FXML private Label statusLabel;

    @FXML private Label detailTypeBadge;
    @FXML private Label detailNameLabel;
    @FXML private Label detailDateLabel;
    @FXML private Label detailLengthLabel;
    @FXML private Label detailGcLabel;
    @FXML private TextArea detailSequenceArea;
    @FXML private TextArea detailDerivedArea;

    private final SequenceAnalyzer analyzer = new SequenceAnalyzer();

    private final ObservableList<HistoryEntry> allEntries = FXCollections.observableArrayList(
            new HistoryEntry(1L, "20.11", "DNA_01", "DNA", 120, 48.0,
                    "ATGCGTACGTAGCTAGCTAGCTAGCATGCATGCTAGCTAGCATGCGTACGTAGCTAGCTAGCTAGCATGCATGCTAGCTAGCATGCGTACGTAGCTAGCTAGCTAGCATGCATGCTAGCTAG"),
            new HistoryEntry(2L, "19.11", "RNA_02", "RNA", 85, 52.0,
                    "AUGGCUAAGCUGACCUGAAUUCGAUGCAUAAUGGCUAAGCUGACCUGAAUUCGAUGCAUAAUGGCUAAGCUGACCUGAAUU"),
            new HistoryEntry(3L, "18.11", "DNA_03", "DNA", 200, 41.0,
                    "ATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGC")
    );

    @FXML
    public void initialize() {
        filterCombo.getItems().addAll("Все", "DNA", "RNA");
        filterCombo.setValue("Все");

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        filterCombo.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        historyListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(HistoryEntry item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format(
                            Locale.forLanguageTag("ru"),
                            "%-6s | %-4s | %-7s | %3d п.н. | GC: %.0f%%",
                            item.date(),
                            item.type(),
                            item.name(),
                            item.length(),
                            item.gcPercent()
                    ));
                }
            }
        });

        historyListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, selected) -> showDetails(selected)
        );

        applyFilters();
        if (!historyListView.getItems().isEmpty()) {
            historyListView.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void onBackClick() {
        try {
            ScreenNavigator.navigateTo(searchField, AppScreen.MAIN);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Не удалось вернуться в меню: " + e.getMessage());
        }
    }

    @FXML
    private void onOpenClick() {
        HistoryEntry selected = historyListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Сначала выберите запись в списке");
            return;
        }
        showDetails(selected);
        statusLabel.setText("Открыта запись «" + selected.name() + "»");
    }

    @FXML
    private void onDeleteClick() {
        HistoryEntry selected = historyListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Выберите запись для удаления");
            return;
        }
        HistoryStore.removeEntry(selected);
        applyFilters();
        statusLabel.setText("Запись «" + selected.name() + "» удалена из списка");
    }

    @FXML
    private void onResetFiltersClick() {
        searchField.clear();
        filterCombo.setValue("Все");
        applyFilters();
        statusLabel.setText("Фильтры сброшены");
    }

    private void applyFilters() {
        String query = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toUpperCase(Locale.ROOT);
        String typeFilter = filterCombo.getValue();

        List<HistoryEntry> filtered = HistoryStore.getEntries().stream()
                .filter(entry -> typeFilter == null || "Все".equals(typeFilter) || typeFilter.equalsIgnoreCase(entry.type()))
                .filter(entry -> query.isEmpty()
                        || entry.name().toUpperCase(Locale.ROOT).contains(query)
                        || entry.sequence().toUpperCase(Locale.ROOT).contains(query)
                        || entry.date().contains(query))
                .toList();

        historyListView.setItems(FXCollections.observableArrayList(filtered));
        recordsCountLabel.setText(filtered.size() + " записей");

        if (filtered.isEmpty()) {
            showDetails(null);
        } else if (!filtered.contains(historyListView.getSelectionModel().getSelectedItem())) {
            historyListView.getSelectionModel().selectFirst();
        }
    }

    private void showDetails(HistoryEntry entry) {
        if (entry == null) {
            detailTypeBadge.setText("—");
            detailNameLabel.setText("Запись не выбрана");
            detailDateLabel.setText("—");
            detailLengthLabel.setText("—");
            detailGcLabel.setText("—");
            detailSequenceArea.clear();
            detailDerivedArea.clear();
            return;
        }

        detailTypeBadge.setText(entry.type());
        detailNameLabel.setText(entry.name());
        detailDateLabel.setText(entry.date());
        detailLengthLabel.setText(entry.length() + " п.н.");
        detailGcLabel.setText(String.format(Locale.forLanguageTag("ru"), "%.1f%%", entry.gcPercent()));
        detailSequenceArea.setText(entry.sequence());

        if ("DNA".equalsIgnoreCase(entry.type()) && analyzer.isValidDNA(entry.sequence())) {
            detailDerivedArea.setText("РНК: " + analyzer.transcribeDNAtoRNA(entry.sequence()));
        } else if ("RNA".equalsIgnoreCase(entry.type()) && analyzer.isValidRNA(entry.sequence())) {
            detailDerivedArea.setText("Комплементарная: " + analyzer.getComplementRNA(entry.sequence()));
        } else {
            detailDerivedArea.setText("—");
        }
    }
}