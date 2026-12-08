package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskFileLoaderTest {

    @TempDir
    Path tempDir;

    private Path createFile(String... lines) throws IOException {
        Path file = tempDir.resolve("test.csv");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void testValidFile() throws IOException {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY"
        );
        LoadResult result = new TaskFileLoader().load(file);
        
        assertEquals(1, result.getTasks().size());
        assertEquals(0, result.getErrors().size());
    }

    @Test
    void testMissingFile() {
        Path missingFile = tempDir.resolve("no_such_file.csv");
        DataLoadingException ex = assertThrows(DataLoadingException.class, () -> {
            new TaskFileLoader().load(missingFile);
        });
        assertNotNull(ex.getCause()); 
    }

    @Test
    void testMixedValidAndInvalidLines() throws IOException {
        Path file = createFile(
                "id;title;category;estimatedHours;status",
                "T-101;Good task;backend;8;READY",
                "T-102;;frontend;5;READY", 
                "T-103;Bad hours;backend;abc;READY", 
                "T-104;Bad status;backend;3;UNKNOWN" 
        );
        
        LoadResult result = new TaskFileLoader().load(file);
        
        assertEquals(1, result.getTasks().size()); 
        assertEquals(3, result.getErrors().size()); 
    }
}