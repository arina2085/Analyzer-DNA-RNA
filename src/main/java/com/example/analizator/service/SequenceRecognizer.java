package com.example.analizator.service;

import com.example.analizator.model.SequenceMatch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class SequenceRecognizer {

    private record ReferenceEntry(
            String title,
            String type,
            String pattern,
            String role,
            List<String> organisms
    ) {}

    private static final List<ReferenceEntry> CATALOG = List.of(
            new ReferenceEntry(
                    "ТАТА-бокс (промоторный мотив)",
                    "DNA",
                    "TATAAA",
                    "Участвует в инициации транскрипции — помогает РНК-полимеразе закрепиться перед началом гена",
                    List.of("Человек (Homo sapiens)", "Дрожжи (Saccharomyces cerevisiae)", "Растения и многие эукариоты")
            ),
            new ReferenceEntry(
                    "Старт-кодон ATG (ДНК)",
                    "DNA",
                    "ATG",
                    "Соответствует старт-кодону AUG на мРНК — сигнал начала считывания и кодирования метионина (Met)",
                    List.of("Большинство эукариот, бактерий и архей")
            ),
            new ReferenceEntry(
                    "Стоп-кодон TAA (охра, ДНК)",
                    "DNA",
                    "TAA",
                    "Сигнал терминации трансляции — завершает синтез полипептидной цепи",
                    List.of("Большинство организмов с универсальным генетическим кодом")
            ),
            new ReferenceEntry(
                    "Стоп-кодон TAG (янтарный, ДНК)",
                    "DNA",
                    "TAG",
                    "Сигнал терминации трансляции — завершает синтез белковой цепи",
                    List.of("Большинство организмов с универсальным генетическим кодом")
            ),
            new ReferenceEntry(
                    "Стоп-кодон TGA (опал, ДНК)",
                    "DNA",
                    "TGA",
                    "Сигнал терминации трансляции (у ряда организмов может кодировать селеноцистеин или триптофан)",
                    List.of("Большинство организмов с универсальным генетическим кодом")
            ),
            new ReferenceEntry(
                    "Старт-кодон AUG (РНК)",
                    "RNA",
                    "AUG",
                    "Сигнал начала синтеза белка и кодирование метионина (Met)",
                    List.of("Большинство эукариот, бактерий и архей")
            ),
            new ReferenceEntry(
                    "Стоп-кодон UAA (РНК)",
                    "RNA",
                    "UAA",
                    "Сигнал остановки трансляции на рибосоме",
                    List.of("Большинство организмов с универсальным генетическим кодом")
            ),
            new ReferenceEntry(
                    "Стоп-кодон UAG (РНК)",
                    "RNA",
                    "UAG",
                    "Сигнал остановки трансляции на рибосоме",
                    List.of("Большинство организмов с универсальным генетическим кодом")
            ),
            new ReferenceEntry(
                    "Стоп-кодон UGA (РНК)",
                    "RNA",
                    "UGA",
                    "Сигнал остановки трансляции на рибосоме",
                    List.of("Большинство организмов с универсальным генетическим кодом")
            ),
            new ReferenceEntry(
                    "Фрагмент β-глобина человека (HBB)",
                    "DNA",
                    "ATGGTGCATCTGACTCCTGAGGAGAAGTCT",
                    "Фрагмент цепи β-глобина — субъединицы гемоглобина, переносящего кислород в эритроцитах",
                    List.of("Человек (Homo sapiens)", "Приматы")
            ),
            new ReferenceEntry(
                    "Фрагмент lac-оперона кишечной палочки",
                    "DNA",
                    "ATGACCATGATTACGCCAAGCTTTCCAGTC",
                    "Участок регуляции и метаболизма лактозы у бактерий",
                    List.of("Кишечная палочка (Escherichia coli)", "Энтеробактерии")
            ),
            new ReferenceEntry(
                    "Сигнальный старт-кодон мРНК",
                    "RNA",
                    "AUGGCUAAGCUGACCUGAAUUC",
                    "Запускает трансляцию белка и задаёт начальный рамковый участок",
                    List.of("Человек (Homo sapiens)", "Млекопитающее")
            )
    );

    public List<SequenceMatch> recognize(String rawSequence, String rawType) {
        if (rawSequence == null || rawSequence.isBlank()) {
            return List.of();
        }

        String seq = rawSequence.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        String normalizedType = ("РНК".equalsIgnoreCase(rawType) || "RNA".equalsIgnoreCase(rawType))
                ? "RNA"
                : "DNA";

        List<SequenceMatch> results = new ArrayList<>();

        for (ReferenceEntry entry : CATALOG) {
            if (!entry.type().equalsIgnoreCase(normalizedType)) {
                continue;
            }

            if (seq.equals(entry.pattern())) {
                results.add(new SequenceMatch(
                        entry.title(),
                        entry.type(),
                        entry.pattern(),
                        entry.role(),
                        entry.organisms(),
                        100,
                        "Точное совпадение всей цепи"
                ));
            } else {
                int idx = seq.indexOf(entry.pattern());
                if (idx >= 0) {
                    int coverage = Math.min(100, (int) Math.round(entry.pattern().length() * 100.0 / seq.length()));
                    results.add(new SequenceMatch(
                            entry.title(),
                            entry.type(),
                            entry.pattern(),
                            entry.role(),
                            entry.organisms(),
                            coverage,
                            "Найдено в цепи с позиции " + (idx + 1)
                    ));
                }
            }
        }

        results.sort(Comparator.comparingInt(SequenceMatch::matchPercent).reversed());
        return results;
    }
}