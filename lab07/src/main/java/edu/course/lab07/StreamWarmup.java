package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public final class StreamWarmup {

    private StreamWarmup() {
    }

    public static List<String> normalizeAndSort(List<String> words) {
        return words.stream()
                .filter(Predicate.not(String::isEmpty))
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}