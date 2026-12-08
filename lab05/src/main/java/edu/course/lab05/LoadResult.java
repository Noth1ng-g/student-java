package edu.course.lab05;

import java.util.ArrayList;
import java.util.List;

public final class LoadResult {
    private final List<Task> tasks = new ArrayList<>();
    private final List<ValidationError> errors = new ArrayList<>();

    public void addTask(Task task) { tasks.add(task); }
    public void addError(ValidationError error) { errors.add(error); }

    public List<Task> getTasks() { return tasks; }
    public List<ValidationError> getErrors() { return errors; }
}
