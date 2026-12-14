package com.example.analizator.service;

import com.example.analizator.database.SqliteSequenceDataRepository;
import com.example.analizator.model.OrganismComparisonResult;
import com.example.analizator.model.ReferenceSequenceEntry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class ReferenceCatalogStore {

    private static final SqliteSequenceDataRepository REPO = new SqliteSequenceDataRepository();
    private static final ObservableList<ReferenceSequenceEntry> ENTRIES =
            FXCollections.observableArrayList(REPO.getAllReferenceEntries());

    private static long fallbackCounter = 10L;

    private ReferenceCatalogStore() {}

    public static ObservableList<ReferenceSequenceEntry> getEntries() {
        return ENTRIES;
    }

    public static ReferenceSequenceEntry addEntry(
            String title,
            String sequenceType,
            String sequence,
            String organismName,
            String organismGroup,
            String biologicalRole
    ) {
        String cleanSeq = sequence == null ? "" : sequence.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        String normType = ("РНК".equalsIgnoreCase(sequenceType) || "RNA".equalsIgnoreCase(sequenceType))
                ? "RNA"
                : "DNA";

        ReferenceSequenceEntry created = REPO.addReferenceEntry(
                (title == null || title.isBlank()) ? "Эталон #" + fallbackCounter++ : title.trim(),
                normType,
                cleanSeq,
                (organismName == null || organismName.isBlank()) ? "Не указан" : organismName.trim(),
                (organismGroup == null || organismGroup.isBlank()) ? "Другое" : organismGroup.trim(),
                (biologicalRole == null || biologicalRole.isBlank()) ? "Функция не описана" : biologicalRole.trim()
        );
        ENTRIES.add(0, created);
        return created;
    }

    public static List<OrganismComparisonResult> compareWithCatalog(String rawSequence, String rawType) {
        if (rawSequence == null || rawSequence.isBlank()) {
            return List.of();
        }

        String seq = rawSequence.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        String targetType = ("РНК".equalsIgnoreCase(rawType) || "RNA".equalsIgnoreCase(rawType))
                ? "RNA"
                : "DNA";

        List<OrganismComparisonResult> results = new ArrayList<>();

        for (ReferenceSequenceEntry entry : ENTRIES) {
            if (!entry.sequenceType().equalsIgnoreCase(targetType) || entry.sequence().isEmpty()) {
                continue;
            }

            String ref = entry.sequence();
            int similarity;
            String kind;

            if (seq.equals(ref)) {
                similarity = 100;
                kind = "Точное совпадение";
            } else if (seq.contains(ref)) {
                int pos = seq.indexOf(ref) + 1;
                similarity = Math.min(99, Math.max(60, (int) Math.round(ref.length() * 100.0 / seq.length())));
                kind = "Эталон найден внутри цепи (с поз. " + pos + ")";
            } else if (ref.contains(seq)) {
                int pos = ref.indexOf(seq) + 1;
                similarity = Math.min(95, Math.max(40, (int) Math.round(seq.length() * 100.0 / ref.length())));
                kind = "Цепь является частью эталона (с поз. " + pos + ")";
            } else {
                similarity = positionalSimilarityPercent(seq, ref);
                kind = "Позиционное сравнение нуклеотидов";
            }

            results.add(new OrganismComparisonResult(entry, similarity, kind));
        }

        results.sort(Comparator.comparingInt(OrganismComparisonResult::similarityPercent).reversed());
        return results;
    }

    private static int positionalSimilarityPercent(String a, String b) {
        int minLen = Math.min(a.length(), b.length());
        int maxLen = Math.max(a.length(), b.length());
        if (maxLen == 0) {
            return 0;
        }
        int matches = 0;
        for (int i = 0; i < minLen; i++) {
            if (a.charAt(i) == b.charAt(i)) {
                matches++;
            }
        }
        return (int) Math.round(matches * 100.0 / maxLen);
    }
}