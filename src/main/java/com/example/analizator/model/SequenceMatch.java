package com.example.analizator.model;

import java.util.List;

public record SequenceMatch(
        String title,
        String sequenceType, 
        String pattern,       
        String biologicalRole, 
        List<String> organisms, 
        int matchPercent,  
        String matchedAtPosition 
) {}
