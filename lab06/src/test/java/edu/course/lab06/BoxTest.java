package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void boxStringStoresAndReturnsString() {
        Box<String> box = new Box<>("hello");
        assertEquals("hello", box.get());

        box.set("world");
        assertEquals("world", box.get());
    }

    @Test
    void boxIntegerStoresAndReturnsInteger() {
        Box<Integer> box = new Box<>(42);
        assertEquals(42, box.get());

        box.set(100);
        assertEquals(100, box.get());
    }
}