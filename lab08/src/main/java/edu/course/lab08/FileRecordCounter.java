package edu.course.lab08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class FileRecordCounter {

    private FileRecordCounter() {}

    public static int countValidRecords(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            return 0;
        }
        String expectedHeader = "id;title;category;estimatedHours;status";
        if (!expectedHeader.equals(lines.get(0).trim())) {
            throw new IOException("Неверный заголовок файла: " + path);
        }

        int valid = 0;
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(";", -1);
            if (parts.length == 5) {
                valid++;
            }
        }
        return valid;
    }
}