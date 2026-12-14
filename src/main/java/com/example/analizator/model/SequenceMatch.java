package com.example.analizator.model;

import java.util.List;

public record SequenceMatch(
        String title,
        String sequenceType,      // "DNA" или "RNA"
        String pattern,           // эталонный мотив или последовательность
        String biologicalRole,    // что даёт цепь / за что отвечает
        List<String> organisms,   // для каких существ характерно
        int matchPercent,         // степень совпадения (например, 100% — точное/встроенное совпадение)
        String matchedAtPosition  // например, "позиции 1..6" или "полное совпадение"
) {}