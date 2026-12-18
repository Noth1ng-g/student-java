package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrepWordsTest {

    @Test
    void prepPartWorksAndDoesNotMutateOriginal() {
        List<String> original = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> snapshot = List.copyOf(original);

        List<String> result = PrepWords.process(original);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(snapshot, original);
    }
}