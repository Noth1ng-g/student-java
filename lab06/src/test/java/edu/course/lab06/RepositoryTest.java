package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Test
    void putGetRemove() {
        Repository<String, Task> repo = new Repository<>();
        Task task = new Task("t1", "A", "cat", 2, TaskStatus.READY);

        repo.put("t1", task);
        assertEquals(1, repo.size());
        assertTrue(repo.containsKey("t1"));
        assertEquals(task, repo.get("t1"));

        repo.remove("t1");
        assertEquals(0, repo.size());
        assertFalse(repo.containsKey("t1"));
    }
}
