package com.example.analizator.service;

import com.example.analizator.database.SqliteSequenceDataRepository;
import com.example.analizator.model.RecentAnalysisItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RecentAnalysesStore {

    private static final int MAX_ITEMS = 6;
    private static final SqliteSequenceDataRepository REPO = new SqliteSequenceDataRepository();
    private static final Map<Long, List<RecentAnalysisItem>> ITEMS_BY_USER = new HashMap<>();

    private static long nameCounter = 10L;

    private RecentAnalysesStore() {}

    private static List<RecentAnalysisItem> listForCurrentUser() {
        long userId = UserSessionStore.getCurrentUserId();
        return ITEMS_BY_USER.computeIfAbsent(userId, id ->
                new ArrayList<>(REPO.getRecentAnalyses(id, MAX_ITEMS)));
    }

    public static void addAnalysis(String name, int length) {
        String cleanName = (name == null || name.isBlank())
                ? "SEQ_" + String.format("%02d", nameCounter++)
                : name.trim();

        long userId = UserSessionStore.getCurrentUserId();
        RecentAnalysisItem saved = REPO.addRecentAnalysis(userId, cleanName, length);
        REPO.trimRecentAnalyses(userId, MAX_ITEMS);

        List<RecentAnalysisItem> items = listForCurrentUser();
        items.add(0, saved);
        if (items.size() > MAX_ITEMS) {
            items.remove(items.size() - 1);
        }
    }

    public static List<RecentAnalysisItem> getRecent() {
        return Collections.unmodifiableList(listForCurrentUser());
    }
}