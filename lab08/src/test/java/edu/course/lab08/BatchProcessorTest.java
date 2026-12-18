package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    @Test
    void emptyInputReturnsEmptyList() throws Exception {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        TaskFunction<String, Integer> fn = String::length;

        assertTrue(processor.processSequentially(List.of(), fn).isEmpty());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(List.of(), fn, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void sequentialProcessesSuccessfullyAndHandlesFailure() {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        TaskFunction<String, Integer> fn = s -> {
            if (s.equals("bad")) {
                throw new IllegalArgumentException("bad input");
            }
            return s.length();
        };

        List<TaskResult<Integer>> results = processor.processSequentially(
                List.of("one", "bad", "three"), fn);

        assertEquals(3, results.size());
        assertEquals(0, results.get(0).index());
        assertTrue(results.get(0).isSuccess());
        assertEquals(3, results.get(0).value());

        assertEquals(1, results.get(1).index());
        assertFalse(results.get(1).isSuccess());
        assertNotNull(results.get(1).error());

        assertEquals(2, results.get(2).index());
        assertTrue(results.get(2).isSuccess());
        assertEquals(5, results.get(2).value());
    }

    @Test
    void concurrentPreservesOrderWithDifferentCompletionTimes() throws Exception {
        BatchProcessor<String, String> processor = new BatchProcessor<>();

        CountDownLatch firstTaskCanFinish = new CountDownLatch(1);

        TaskFunction<String, String> fn = s -> {
            if (s.equals("first")) {
                firstTaskCanFinish.await(2, TimeUnit.SECONDS);
                return "first-result";
            }
            if (s.equals("second")) {
                firstTaskCanFinish.countDown();
                return "second-result";
            }
            return "other-result";
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<String>> results = processor.processConcurrently(
                    List.of("first", "second", "third"), fn, executor);

            assertEquals(3, results.size());
            assertEquals(0, results.get(0).index());
            assertEquals("first-result", results.get(0).value());
            assertEquals(1, results.get(1).index());
            assertEquals("second-result", results.get(1).value());
            assertEquals(2, results.get(2).index());
            assertEquals("other-result", results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentPartialFailureDoesNotDropOthers() throws Exception {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        TaskFunction<String, Integer> fn = s -> {
            if (s.equals("bad")) {
                throw new IllegalStateException("boom");
            }
            return s.length();
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of("a", "bad", "ccc"), fn, executor);

            assertEquals(3, results.size());
            assertTrue(results.get(0).isSuccess());
            assertEquals(1, results.get(0).value());
            assertFalse(results.get(1).isSuccess());
            assertNotNull(results.get(1).error());
            assertTrue(results.get(2).isSuccess());
            assertEquals(3, results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void inputListIsNotModified() throws Exception {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        List<String> input = new ArrayList<>(List.of("a", "bb", "ccc"));
        List<String> snapshot = List.copyOf(input);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(input, String::length, executor);
        } finally {
            executor.shutdown();
        }

        processor.processSequentially(input, String::length);
        assertEquals(snapshot, input);
    }

    @Test
    void batchProcessorDoesNotShutdownExecutor() throws Exception {
        BatchProcessor<String, Integer> processor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(List.of("a", "b"), String::length, executor);
            assertFalse(executor.isShutdown(), "BatchProcessor не должен завершать чужой executor");
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
    }

    @Test
    void fileProcessingScenario(@TempDir Path tempDir) throws Exception {
        BatchProcessor<Path, Integer> processor = new BatchProcessor<>();

        Path good1 = tempDir.resolve("good1.txt");
        Path good2 = tempDir.resolve("good2.txt");
        Path missing = tempDir.resolve("missing.txt");

        Files.writeString(good1,
                "id;title;category;estimatedHours;status\n" +
                        "t1;A;backend;3;READY\n" +
                        "t2;B;docs;1;DONE\n");
        Files.writeString(good2,
                "id;title;category;estimatedHours;status\n" +
                        "t3;C;frontend;5;READY\n");

        TaskFunction<Path, Integer> counter = FileRecordCounter::countValidRecords;

        List<TaskResult<Integer>> seq = processor.processSequentially(
                List.of(good1, missing, good2), counter);
        assertEquals(3, seq.size());
        assertTrue(seq.get(0).isSuccess());
        assertEquals(2, seq.get(0).value());
        assertFalse(seq.get(1).isSuccess());
        assertTrue(seq.get(2).isSuccess());
        assertEquals(1, seq.get(2).value());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> conc = processor.processConcurrently(
                    List.of(good1, missing, good2), counter, executor);
            assertEquals(3, conc.size());
            assertTrue(conc.get(0).isSuccess());
            assertEquals(2, conc.get(0).value());
            assertFalse(conc.get(1).isSuccess());
            assertTrue(conc.get(2).isSuccess());
            assertEquals(1, conc.get(2).value());
        } finally {
            executor.shutdown();
        }
    }
}