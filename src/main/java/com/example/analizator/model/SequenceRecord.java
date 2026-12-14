package com.example.analizator.model;

public record SequenceRecord(
        long id,
        String name,
        String sequenceText,
        String sequenceType,
        String createdAt
) {}