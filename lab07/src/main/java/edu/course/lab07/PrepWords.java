package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class PrepWords {

    private PrepWords() {}

    public static List<String> process(List<String> words) {
        return words.stream()
                .filter(s -> !s.isEmpty())
                .map(s -> s.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
