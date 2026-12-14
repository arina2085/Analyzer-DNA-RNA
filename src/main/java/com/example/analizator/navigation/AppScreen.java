package com.example.analizator.navigation;

public enum AppScreen {
    MAIN("/com/example/analizator/fxml/main.fxml", "DNA/RNA Analyzer"),
    ANALYZER("/com/example/analizator/fxml/analyzer.fxml", "DNA/RNA Analyzer — Новый анализ"),
    COMPARE("/com/example/analizator/fxml/compare.fxml", "DNA/RNA Analyzer — Сравнение последовательностей"),
    HISTORY("/com/example/analizator/fxml/history.fxml", "DNA/RNA Analyzer — История анализов"),
    STATS("/com/example/analizator/fxml/stats.fxml", "DNA/RNA Analyzer — Статистика"),
    SETTINGS("/com/example/analizator/fxml/settings.fxml", "DNA/RNA Analyzer — Настройки"),
    ABOUT("/com/example/analizator/fxml/about.fxml", "DNA/RNA Analyzer — О программе"),
    BUILDER("/com/example/analizator/fxml/builder.fxml", "DNA/RNA Analyzer — Конструктор цепи");

    private final String fxmlPath;
    private final String windowTitle;

    AppScreen(String fxmlPath, String windowTitle) {
        this.fxmlPath = fxmlPath;
        this.windowTitle = windowTitle;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    public String getWindowTitle() {
        return windowTitle;
    }
}