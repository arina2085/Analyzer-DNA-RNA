package com.example.analizator.controller;

import com.example.analizator.model.UserProfile;
import com.example.analizator.navigation.AppScreen;
import com.example.analizator.navigation.ScreenNavigator;
import com.example.analizator.service.UserSessionStore;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.prefs.Preferences;

public class SettingsController {

    private static final String KEY_DEFAULT_TYPE = "default_sequence_type";
    private static final String KEY_PRECISION = "decimal_precision";
    private static final String KEY_AUTO_NORMALIZE = "auto_normalize";
    private static final String KEY_AUTO_SAVE = "auto_save_history";
    private static final String KEY_STOP_CODON = "stop_at_stop_codon";
    private static final String KEY_COLOR_BASES = "color_nucleotides";

    @FXML private ComboBox<String> defaultTypeCombo;
    @FXML private ComboBox<String> precisionCombo;
    @FXML private CheckBox autoNormalizeCheck;
    @FXML private CheckBox autoSaveHistoryCheck;
    @FXML private CheckBox stopAtStopCodonCheck;
    @FXML private CheckBox colorNucleotidesCheck;
    @FXML private CheckBox fullscreenCheck;
    @FXML private TextField dbPathField;
    @FXML private Label statusLabel;

    @FXML private ComboBox<UserProfile> userProfileCombo;
    @FXML private TextField newUserNameField;
    @FXML private TextField newUserRoleField;

    private final Preferences prefs = Preferences.userNodeForPackage(SettingsController.class);

    @FXML
    public void initialize() {
        defaultTypeCombo.getItems().addAll("ДНК", "РНК");
        precisionCombo.getItems().addAll("1 знак (55.0%)", "2 знака (55.00%)");

        dbPathField.setText(Path.of(System.getProperty("user.home"), "analizator.db").toString());

        loadSettings();

        javafx.application.Platform.runLater(() -> {
            if (fullscreenCheck.getScene() != null && fullscreenCheck.getScene().getWindow() instanceof Stage stage) {
                fullscreenCheck.setSelected(stage.isFullScreen());
            }
            fullscreenCheck.selectedProperty().addListener((obs, oldVal, isFull) -> {
                if (fullscreenCheck.getScene() != null && fullscreenCheck.getScene().getWindow() instanceof Stage stage) {
                    stage.setFullScreen(isFull);
                }
            });
        });

        if (userProfileCombo != null) {
            userProfileCombo.setItems(UserSessionStore.getUsers());
            userProfileCombo.setValue(UserSessionStore.getCurrentUser());
            userProfileCombo.valueProperty().addListener((obs, oldUser, newUser) -> {
                if (newUser != null) {
                    UserSessionStore.switchUser(newUser);
                    statusLabel.setText("Активный профиль: " + newUser.name());
                }
            });
        }
    }

    private void loadSettings() {
        defaultTypeCombo.setValue(prefs.get(KEY_DEFAULT_TYPE, "ДНК"));
        precisionCombo.setValue(prefs.get(KEY_PRECISION, "1 знак (55.0%)"));
        autoNormalizeCheck.setSelected(prefs.getBoolean(KEY_AUTO_NORMALIZE, true));
        autoSaveHistoryCheck.setSelected(prefs.getBoolean(KEY_AUTO_SAVE, true));
        stopAtStopCodonCheck.setSelected(prefs.getBoolean(KEY_STOP_CODON, true));
        colorNucleotidesCheck.setSelected(prefs.getBoolean(KEY_COLOR_BASES, true));

        if (fullscreenCheck.getScene() != null && fullscreenCheck.getScene().getWindow() instanceof Stage stage) {
            fullscreenCheck.setSelected(stage.isFullScreen());
        }
    }

    @FXML
    private void onSaveClick() {
        prefs.put(KEY_DEFAULT_TYPE, defaultTypeCombo.getValue());
        prefs.put(KEY_PRECISION, precisionCombo.getValue());
        prefs.putBoolean(KEY_AUTO_NORMALIZE, autoNormalizeCheck.isSelected());
        prefs.putBoolean(KEY_AUTO_SAVE, autoSaveHistoryCheck.isSelected());
        prefs.putBoolean(KEY_STOP_CODON, stopAtStopCodonCheck.isSelected());
        prefs.putBoolean(KEY_COLOR_BASES, colorNucleotidesCheck.isSelected());

        statusLabel.setText("Настройки успешно сохранены ✓");
    }

    @FXML
    private void onResetClick() {
        defaultTypeCombo.setValue("ДНК");
        precisionCombo.setValue("1 знак (55.0%)");
        autoNormalizeCheck.setSelected(true);
        autoSaveHistoryCheck.setSelected(true);
        stopAtStopCodonCheck.setSelected(true);
        colorNucleotidesCheck.setSelected(true);

        onSaveClick();
        statusLabel.setText("Восстановлены настройки по умолчанию");
    }

    @FXML
    private void onOpenAboutClick() {
        goTo(AppScreen.ABOUT);
    }

    @FXML
    private void onBackClick() {
        goTo(AppScreen.MAIN);
    }

    private void goTo(AppScreen screen) {
        try {
            ScreenNavigator.navigateTo(statusLabel, screen);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Не удалось открыть экран: " + e.getMessage());
        }
    }

    @FXML
    private void onCreateUserClick() {
        String name = newUserNameField.getText();
        if (name == null || name.isBlank()) {
            statusLabel.setText("Введите имя профиля");
            return;
        }
        UserProfile created = UserSessionStore.createAndSwitch(name, newUserRoleField.getText());
        userProfileCombo.setValue(created);
        newUserNameField.clear();
        newUserRoleField.clear();
        statusLabel.setText("Создан и выбран профиль: " + created.name());
    }
}