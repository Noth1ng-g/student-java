package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private List<Task> sampleTasks() {
        return new ArrayList<>(List.of(
                new Task("t2", "B", " Backend ", 5, TaskStatus.READY),
                new Task("t1", "A", "frontend", 3, TaskStatus.IN_PROGRESS),
                new Task("t3", "C", "backend", 5, TaskStatus.DONE),
                new Task("t4", "D", "Docs", 1, TaskStatus.READY)
        ));
    }

    @Test
    void emptyListAllOperations() {
        List<Task> empty = List.of();

        assertTrue(DataAnalytics.filterByStatus(empty, TaskStatus.READY).isEmpty());
        assertTrue(DataAnalytics.sortedNormalizedCategories(empty).isEmpty());
        assertTrue(DataAnalytics.countByCategory(empty).isEmpty());
        assertTrue(DataAnalytics.maxByEstimatedHours(empty).isEmpty());
        assertTrue(DataAnalytics.sortedByHoursAndId(empty).isEmpty());
        assertTrue(DataAnalytics.averageHoursByCategory(empty).isEmpty());
    }

    @Test
    void singleElementWorks() {
        Task task = new Task("t1", "Solo", " Backend ", 4, TaskStatus.READY);
        List<Task> single = List.of(task);

        assertEquals(List.of(task), DataAnalytics.filterByStatus(single, TaskStatus.READY));
        assertEquals(List.of("backend"), DataAnalytics.sortedNormalizedCategories(single));
        assertEquals(Map.of("backend", 1L), DataAnalytics.countByCategory(single));
        assertEquals(Optional.of(task), DataAnalytics.maxByEstimatedHours(single));
        assertEquals(List.of(task), DataAnalytics.sortedByHoursAndId(single));
        assertEquals(Map.of("backend", 4.0), DataAnalytics.averageHoursByCategory(single));
    }

    @Test
    void filterAndGroupingWithMultipleStatuses() {
        List<Task> tasks = sampleTasks();

        List<Task> ready = DataAnalytics.filterByStatus(tasks, TaskStatus.READY);
        assertEquals(2, ready.size());
        assertEquals("t2", ready.get(0).getId());
        assertEquals("t4", ready.get(1).getId());

        Map<String, Long> counts = DataAnalytics.countByCategory(tasks);
        assertEquals(2L, counts.get("backend"));
        assertEquals(1L, counts.get("frontend"));
        assertEquals(1L, counts.get("docs"));

        List<String> categories = DataAnalytics.sortedNormalizedCategories(tasks);
        assertEquals(List.of("backend", "docs", "frontend"), categories);
    }

    @Test
    void equalPrimarySortKeyUsesIdAsSecondary() {
        List<Task> tasks = List.of(
                new Task("b", "Task B", "cat", 5, TaskStatus.READY),
                new Task("a", "Task A", "cat", 5, TaskStatus.READY),
                new Task("c", "Task C", "cat", 1, TaskStatus.READY)
        );

        List<Task> sorted = DataAnalytics.sortedByHoursAndId(tasks);
        assertEquals(List.of("c", "a", "b"),
                sorted.stream().map(Task::getId).toList());

        Optional<Task> max = DataAnalytics.maxByEstimatedHours(tasks);
        assertTrue(max.isPresent());
        assertEquals("b", max.orElseThrow().getId()); 
    }

    @Test
    void maxOnEmptyIsEmptyOptional() {
        Optional<Task> max = DataAnalytics.maxByEstimatedHours(List.of());
        assertTrue(max.isEmpty());
    }

    @Test
    void originalListIsNotModified() {
        List<Task> original = sampleTasks();
        List<Task> snapshot = List.copyOf(original);

        DataAnalytics.filterByStatus(original, TaskStatus.READY);
        DataAnalytics.sortedNormalizedCategories(original);
        DataAnalytics.countByCategory(original);
        DataAnalytics.maxByEstimatedHours(original);
        DataAnalytics.sortedByHoursAndId(original);
        DataAnalytics.averageHoursByCategory(original);

        assertEquals(snapshot, original);
    }

    @Test
    void averageByCategory() {
        List<Task> tasks = List.of(
                new Task("t1", "A", "backend", 2, TaskStatus.READY),
                new Task("t2", "B", " Backend ", 6, TaskStatus.DONE),
                new Task("t3", "C", "docs", 3, TaskStatus.READY)
        );

        Map<String, Double> avg = DataAnalytics.averageHoursByCategory(tasks);
        assertEquals(4.0, avg.get("backend"), 0.0001);
        assertEquals(3.0, avg.get("docs"), 0.0001);
    }
}