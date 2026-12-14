package com.example.analizator.service;

import com.example.analizator.database.SqliteSequenceDataRepository;
import com.example.analizator.model.HistoryEntry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;

public final class HistoryStore {

    private static final SqliteSequenceDataRepository REPO = new SqliteSequenceDataRepository();
    private static final Map<Long, ObservableList<HistoryEntry>> ENTRIES_BY_USER = new HashMap<>();

    private static long nameCounter = 10L;

    private HistoryStore() {}

    private static ObservableList<HistoryEntry> listForCurrentUser() {
        long userId = UserSessionStore.getCurrentUserId();
        return ENTRIES_BY_USER.computeIfAbsent(userId, id ->
                FXCollections.observableArrayList(REPO.getHistoryByUser(id)));
    }

    public static ObservableList<HistoryEntry> getEntries() {
        return listForCurrentUser();
    }

    public static void addEntry(String name, String type, int length, double gcPercent, String sequence) {
        String cleanName = (name == null || name.isBlank())
                ? "SEQ_" + String.format("%02d", nameCounter++)
                : name.trim();
        String normalizedType = "РНК".equalsIgnoreCase(type) || "RNA".equalsIgnoreCase(type)
                ? "RNA"
                : "DNA";

        HistoryEntry saved = REPO.addHistoryEntry(
                UserSessionStore.getCurrentUserId(), cleanName, normalizedType, length, gcPercent, sequence);
        listForCurrentUser().add(0, saved);
    }

    public static void removeEntry(HistoryEntry entry) {
        REPO.deleteHistoryEntry(entry.id());
        listForCurrentUser().remove(entry);
    }
}