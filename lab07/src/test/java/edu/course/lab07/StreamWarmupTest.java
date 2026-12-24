package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class StreamWarmupTest {

    @Test
    void normalizeAndSortTransformsStringsAndKeepsSourceUnchanged() {
        List<String> source = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> originalCopy = List.copyOf(source);

        List<String> result = StreamWarmup.normalizeAndSort(source);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(originalCopy, source);
    }
}