package com.example.analizator.model;

public record ComparisonRecord(
        long id,
        long firstSequenceId,
        long secondSequenceId,
        int matches,
        int differences,
        double similarityPercent,
        String createdAt
) {}