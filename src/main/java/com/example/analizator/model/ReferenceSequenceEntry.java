package com.example.analizator.model;

public record ReferenceSequenceEntry(
        long id,
        String title,     
        String sequenceType,   
        String sequence,   
        String organismName, 
        String organismGroup, 
        String biologicalRole  
) {}
