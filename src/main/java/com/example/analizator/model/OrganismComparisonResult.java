package com.example.analizator.model;

public record OrganismComparisonResult(
        ReferenceSequenceEntry entry,
        int similarityPercent,    // степень схожести (0..100%)
        String matchKind        // например: "Точное совпадение", "Содержит мотив (поз. 1)", "Схожесть по нуклеотидам"
) {}