package com.example.analizator.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SequenceAnalyzer {

    private static final String BASES = "UCAG";
    private static final String AMINO_ACID_TABLE =
            "FFLLSSSSYY**CC*WLLLLPPPPHHQQRRRRIIIMTTTTNNKKSSRRVVVVAAAADDEEGGGG";
    private static final Map<Character, String> AMINO_ACID_NAMES = Map.ofEntries(
            Map.entry('F', "Phe"), Map.entry('L', "Leu"), Map.entry('S', "Ser"),
            Map.entry('Y', "Tyr"), Map.entry('C', "Cys"), Map.entry('W', "Trp"),
            Map.entry('P', "Pro"), Map.entry('H', "His"), Map.entry('Q', "Gln"),
            Map.entry('R', "Arg"), Map.entry('I', "Ile"), Map.entry('M', "Met"),
            Map.entry('T', "Thr"), Map.entry('N', "Asn"), Map.entry('K', "Lys"),
            Map.entry('V', "Val"), Map.entry('A', "Ala"), Map.entry('D', "Asp"),
            Map.entry('E', "Glu"), Map.entry('G', "Gly"));

    public boolean isValidDNA(String sequence) {
        return sequence != null && !sequence.isEmpty() && sequence.matches("[ATGC]+");
    }

    public boolean isValidRNA(String sequence) {
        return sequence != null && !sequence.isEmpty() && sequence.matches("[AUGC]+");
    }

    public int getLength(String sequence) {
        return sequence.length();
    }

    public int countNucleotide(String sequence, char nucleotide) {
        int count = 0;
        for (char symbol : sequence.toCharArray()) {
            if (symbol == nucleotide) {
                count++;
            }
        }
        return count;
    }

    public double calculateGC(String sequence) {
        int g = countNucleotide(sequence, 'G');
        int c = countNucleotide(sequence, 'C');
        return (double) (g + c) / sequence.length() * 100;
    }

    public double calculateAT(String sequence) {
        int a = countNucleotide(sequence, 'A');
        int t = countNucleotide(sequence, 'T');
        int u = countNucleotide(sequence, 'U');
        return (double) (a + t + u) / sequence.length() * 100;
    }

    public String getComplementDNA(String sequence) {
        StringBuilder result = new StringBuilder();
        for (char symbol : sequence.toCharArray()) {
            switch (symbol) {
                case 'A' -> result.append('T');
                case 'T' -> result.append('A');
                case 'G' -> result.append('C');
                case 'C' -> result.append('G');
            }
        }
        return result.toString();
    }

    public String getComplementRNA(String sequence) {
        StringBuilder result = new StringBuilder();
        for (char symbol : sequence.toCharArray()) {
            switch (symbol) {
                case 'A' -> result.append('U');
                case 'U' -> result.append('A');
                case 'G' -> result.append('C');
                case 'C' -> result.append('G');
            }
        }
        return result.toString();
    }

    public String transcribeDNAtoRNA(String sequence) {
        return sequence.replace('T', 'U');
    }

    public List<String> getCodons(String rnaSequence) {
        List<String> codons = new ArrayList<>();
        for (int i = 0; i + 3 <= rnaSequence.length(); i += 3) {
            codons.add(rnaSequence.substring(i, i + 3));
        }
        return codons;
    }

    public String codonToAminoAcid(String rnaCodon) {
        if (rnaCodon == null || rnaCodon.length() != 3) {
            return "";
        }
        int index = 0;
        for (char symbol : rnaCodon.toCharArray()) {
            int position = BASES.indexOf(symbol);
            if (position < 0) {
                return "";
            }
            index = index * 4 + position;
        }
        char amino = AMINO_ACID_TABLE.charAt(index);
        return amino == '*' ? "Stop" : AMINO_ACID_NAMES.getOrDefault(amino, "");
    }
}