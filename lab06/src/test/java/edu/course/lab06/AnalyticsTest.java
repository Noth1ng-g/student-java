package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AnalyticsTest {

    private List<Task> sampleTasks() {
        return Arrays.asList(
                new Task("t2", "B", "backend", 5, TaskStatus.READY),
                new Task("t1", "A", "frontend", 3, TaskStatus.IN_PROGRESS),
                new Task("t3", "C", "backend", 5, TaskStatus.DONE),
                new Task("t4", "D", "docs", 1, TaskStatus.READY)
        );
    }

    @Test
    void countByStatus() {
        Map<TaskStatus, Integer> map = Analytics.countByStatus(sampleTasks());
        assertEquals(2, map.get(TaskStatus.READY));
        assertEquals(1, map.get(TaskStatus.IN_PROGRESS));
        assertEquals(1, map.get(TaskStatus.DONE));
    }

    @Test
    void uniqueCategories() {
        Set<String> categories = Analytics.uniqueCategories(sampleTasks());
        assertEquals(3, categories.size());
        assertTrue(categories.contains("backend"));
        assertTrue(categories.contains("frontend"));
        assertTrue(categories.contains("docs"));
    }

    @Test
    void sortedByHoursAndId() {
        List<Task> original = sampleTasks();
        List<String> originalIds = original.stream().map(Task::getId).toList();

        List<Task> sorted = Analytics.sortedByHoursAndId(original);

        assertEquals("t4", sorted.get(0).getId()); 
        assertEquals("t1", sorted.get(1).getId()); 
        assertEquals("t2", sorted.get(2).getId());
        assertEquals("t3", sorted.get(3).getId());

        List<String> afterIds = original.stream().map(Task::getId).toList();
        assertEquals(originalIds, afterIds);
    }
}