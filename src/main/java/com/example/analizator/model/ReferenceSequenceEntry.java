package com.example.analizator.model;

public record ReferenceSequenceEntry(
        long id,
        String title,           // название участка / мотива
        String sequenceType,    // "DNA" или "RNA"
        String sequence,        // эталонная последовательность
        String organismName,    // например: "Человек (Homo sapiens)"
        String organismGroup,   // тип: "Млекопитающее", "Бактерия", "Гриб", "Вирус", "Модель"
        String biologicalRole   // что кодирует / что даёт цепь
) {}