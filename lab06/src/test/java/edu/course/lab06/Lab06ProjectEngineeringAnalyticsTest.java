package edu.course.lab06;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Lab06ProjectEngineeringAnalytics tests")
class Lab06ProjectEngineeringAnalyticsTest {

    private final List<ProjectTask> tasks = List.of(
            new ProjectTask("1", "Task A", "Backend", 5, TaskStatus.CREATED),
            new ProjectTask("2", "Task B", "Frontend", 3, TaskStatus.IN_PROGRESS),
            new ProjectTask("3", "Task C", "Backend", 5, TaskStatus.DONE),
            new ProjectTask("4", "Task D", "DevOps", 8, TaskStatus.CREATED),
            new ProjectTask("5", "Task E", "Frontend", 3, TaskStatus.READY)
    );

    private final Lab06ProjectEngineeringAnalytics analytics = new Lab06ProjectEngineeringAnalytics();

    @Test
    @DisplayName("countTasksByStatus returns correct counts")
    void countTasksByStatus() {
        Map<TaskStatus, Integer> result = analytics.countTasksByStatus(tasks);
        assertEquals(2, result.get(TaskStatus.CREATED));
        assertEquals(1, result.get(TaskStatus.IN_PROGRESS));
        assertEquals(1, result.get(TaskStatus.READY));
        assertEquals(1, result.get(TaskStatus.DONE));
    }

    @Test
    @DisplayName("uniqueCategories returns distinct categories")
    void uniqueCategories() {
        Set<String> result = analytics.uniqueCategories(tasks);
        assertEquals(3, result.size());
        assertTrue(result.contains("Backend"));
        assertTrue(result.contains("Frontend"));
        assertTrue(result.contains("DevOps"));
    }

    @Test
    @DisplayName("sortByEffort returns new sorted list")
    void sortByEffort() {
        List<ProjectTask> sorted = analytics.sortByEffort(tasks);

       
        assertNotEquals(tasks, sorted);

        
        assertEquals("2", sorted.get(0).getId());
        assertEquals("5", sorted.get(1).getId());

        
        assertEquals("1", sorted.get(2).getId());
        assertEquals("3", sorted.get(3).getId());

       
        assertEquals("4", sorted.get(4).getId());

        
        assertEquals("1", tasks.get(0).getId());
        assertEquals(5, tasks.get(0).getEstimatedHours());
    }

    @Test
    @DisplayName("empty list analytics")
    void emptyList() {
        List<ProjectTask> empty = List.of();
        Map<TaskStatus, Integer> statusMap = analytics.countTasksByStatus(empty);
        assertTrue(statusMap.isEmpty());

        Set<String> categories = analytics.uniqueCategories(empty);
        assertTrue(categories.isEmpty());

        List<ProjectTask> sorted = analytics.sortByEffort(empty);
        assertTrue(sorted.isEmpty());
    }
}
