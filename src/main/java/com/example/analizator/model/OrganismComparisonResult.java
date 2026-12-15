package com.example.analizator.model;

public record OrganismComparisonResult(
        ReferenceSequenceEntry entry,
        int similarityPercent, 
        String matchKind    
) {}
