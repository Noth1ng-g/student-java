package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TaskFileLoader {

    public LoadResult load(Path path) {
        LoadResult result = new LoadResult();
        List<String> lines;

        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Не удалось прочитать файл: " + path, e);
        }

        if (lines.isEmpty()) {
            return result;
        }

        String expectedHeader = "id;title;category;estimatedHours;status";
        if (!lines.get(0).equals(expectedHeader)) {
            throw new DataLoadingException("Неверный заголовок файла. Ожидался: " + expectedHeader, null);
        }

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue; 

            int lineNumber = i + 1; 
            String[] parts = line.split(";", -1); 

            if (parts.length != 5) {
                result.addError(new ValidationError(lineNumber, "ROW", "Неверное количество столбцов (ожидалось 5)"));
                continue;
            }

            String id = parts[0].trim();
            String title = parts[1].trim();
            String category = parts[2].trim();
            String hoursStr = parts[3].trim();
            String statusStr = parts[4].trim();

            boolean hasError = false;

            if (id.isEmpty()) {
                result.addError(new ValidationError(lineNumber, "id", "ID не может быть пустым"));
                hasError = true;
            }
            if (title.isEmpty()) {
                result.addError(new ValidationError(lineNumber, "title", "Название не может быть пустым"));
                hasError = true;
            }
            if (category.isEmpty()) {
                result.addError(new ValidationError(lineNumber, "category", "Категория не может быть пустой"));
                hasError = true;
            }

            int hours = 0;
            try {
                hours = Integer.parseInt(hoursStr);
                if (hours < 0) {
                    result.addError(new ValidationError(lineNumber, "estimatedHours", "Часы не могут быть отрицательными"));
                    hasError = true;
                }
            } catch (NumberFormatException e) {
                result.addError(new ValidationError(lineNumber, "estimatedHours", "Неверный формат числа: " + hoursStr));
                hasError = true;
            }

            TaskStatus status = null;
            try {
                status = TaskStatus.valueOf(statusStr);
            } catch (IllegalArgumentException e) {
                result.addError(new ValidationError(lineNumber, "status", "Неизвестный статус: " + statusStr));
                hasError = true;
            }

            if (!hasError) {
                result.addTask(new Task(id, title, category, hours, status));
            }
        }

        return result;
    }
}
