package com.example.analizator.model;

public record HistoryEntry(
        long id,
        String date,
        String name,
        String type,
        int length,
        double gcPercent,
        String sequence
) {}
