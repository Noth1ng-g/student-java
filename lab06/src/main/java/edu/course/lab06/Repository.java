package edu.course.lab06;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Repository<ID, T> {
    private final Map<ID, T> storage = new LinkedHashMap<>();

    public void put(ID id, T value) {
        storage.put(id, value);
    }

    public T get(ID id) {
        return storage.get(id);
    }

    public void remove(ID id) {
        storage.remove(id);
    }

    public int size() {
        return storage.size();
    }

    public boolean containsKey(ID id) {
        return storage.containsKey(id);
    }
}
