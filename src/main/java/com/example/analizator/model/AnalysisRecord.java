package com.example.analizator.model;

public record AnalysisRecord(
        long id,
        long sequenceId,
        int length,
        int countA,
        int countT,
        int countG,
        int countC,
        int countU,
        double gcPercent,
        double atPercent,
        String complementarySequence,
        String rnaSequence,
        String proteinSequence,
        String createdAt
) {}