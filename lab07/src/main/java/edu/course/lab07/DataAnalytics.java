package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {

    private DataAnalytics() {}

    public static List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    public static List<String> sortedNormalizedCategories(List<Task> tasks) {
        return tasks.stream()
                .map(task -> normalize(task.getCategory()))
                .distinct()
                .sorted()
                .toList();
    }

    public static Map<String, Long> countByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> normalize(task.getCategory()),
                        Collectors.counting()
                ));
    }

    public static Optional<Task> maxByEstimatedHours(List<Task> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(Task::getEstimatedHours)
                        .thenComparing(Task::getId));
    }

    public static List<Task> sortedByHoursAndId(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparingInt(Task::getEstimatedHours)
                        .thenComparing(Task::getId))
                .toList();
    }

    public static Map<String, Double> averageHoursByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> normalize(task.getCategory()),
                        Collectors.averagingInt(Task::getEstimatedHours)
                ));
    }

    private static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }
}
