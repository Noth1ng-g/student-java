package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Analytics {

    private Analytics() {}

    public static Map<TaskStatus, Integer> countByStatus(List<Task> tasks) {
        Map<TaskStatus, Integer> result = new HashMap<>();
        for (Task task : tasks) {
            TaskStatus status = task.getStatus();
            result.put(status, result.getOrDefault(status, 0) + 1);
        }
        return result;
    }

    public static Set<String> uniqueCategories(List<Task> tasks) {
        Set<String> result = new HashSet<>();
        for (Task task : tasks) {
            result.add(task.getCategory());
        }
        return result;
    }

    public static List<Task> sortedByHoursAndId(List<Task> tasks) {
        List<Task> copy = new ArrayList<>(tasks);
        Comparator<Task> comparator = Comparator
                .comparingInt(Task::getEstimatedHours)
                .thenComparing(Task::getId);
        copy.sort(comparator);
        return copy;
    }
}
