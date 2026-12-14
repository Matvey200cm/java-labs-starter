package edu.course.lab07;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для DataAnalytics — аналитика Программной инженерии.
 * Покрытие: пустой список, один элемент, несколько статусов и групп,
 * равные ключи сортировки, отсутствие максимального элемента, неизменность входного списка.
 */
class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    // ==================== Подготовительная часть ====================

    @Nested
    @DisplayName("Подготовительная часть: стримы со строками")
    class StreamsPreparationTest {

        @Test
        @DisplayName("Фильтрация, маппинг и сортировка строк")
        void filterMapAndSortStrings() {
            List<String> original = List.of("java", "", "git", "maven", "api");
            List<String> copy = new ArrayList<>(original);

            List<String> result = original.stream()
                    .filter(s -> !s.isEmpty())
                    .map(String::toUpperCase)
                    .sorted(Comparator.comparingInt(String::length)
                            .thenComparing(s -> s))
                    .toList();

            List<String> expected = List.of("API", "GIT", "JAVA", "MAVEN");
            assertEquals(expected, result);

            // Проверка: исходный список не изменился
            assertEquals(copy, original);
        }
    }

    // ==================== Общие операции ====================

    private List<Task> sampleTasks() {
        return List.of(
                new Task("T1", "Setup CI",       "DevOps",     8,  TaskStatus.CREATED),
                new Task("T2", "Auth Module",    "Backend",   16,  TaskStatus.IN_PROGRESS),
                new Task("T3", "Unit Tests",     "Backend",   12,  TaskStatus.CREATED),
                new Task("T4", "Deploy Script",  "DevOps",    6,   TaskStatus.READY),
                new Task("T5", "Code Review",    "Backend",   10,  TaskStatus.IN_PROGRESS),
                new Task("T6", "Docs Update",    "Documentation", 4, TaskStatus.DONE)
        );
    }

    @Nested
    @DisplayName("filterByStatus")
    class FilterByStatusTest {

        @Test
        @DisplayName("Пустой список возвращает пустой список")
        void emptyList() {
            assertTrue(analytics.filterByStatus(List.of(), TaskStatus.CREATED).isEmpty());
        }

        @Test
        @DisplayName("Фильтрация по статусу CREATED")
        void filterCreated() {
            List<Task> tasks = sampleTasks();
            List<Task> result = analytics.filterByStatus(tasks, TaskStatus.CREATED);
            assertEquals(2, result.size());
            assertTrue(result.stream().allMatch(t -> t.getStatus() == TaskStatus.CREATED));
        }

        @Test
        @DisplayName("Фильтрация по статусу DONE")
        void filterDoneStatus() {
            List<Task> tasks = sampleTasks();
            List<Task> result = analytics.filterByStatus(tasks, TaskStatus.DONE);
            assertEquals(1, result.size());
            assertEquals("T6", result.get(0).getId());
        }

        @Test
        @DisplayName("Один элемент — совпадение")
        void singleElementMatch() {
            List<Task> result = analytics.filterByStatus(
                    List.of(new Task("T1", "A", "B", 1, TaskStatus.DONE)),
                    TaskStatus.DONE);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Один элемент — нет совпадения")
        void singleElementNoMatch() {
            List<Task> result = analytics.filterByStatus(
                    List.of(new Task("T1", "A", "B", 1, TaskStatus.DONE)),
                    TaskStatus.CREATED);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Входной список не изменяется")
        void inputListUnchanged() {
            List<Task> tasks = sampleTasks();
            List<Task> snapshot = new ArrayList<>(tasks);
            analytics.filterByStatus(tasks, TaskStatus.CREATED);
            assertEquals(snapshot, tasks);
        }
    }

    @Nested
    @DisplayName("sortedNormalizedCategories")
    class SortedNormalizedCategoriesTest {

        @Test
        @DisplayName("Пустой список возвращает пустой список")
        void emptyList() {
            assertTrue(analytics.sortedNormalizedCategories(List.of()).isEmpty());
        }

        @Test
        @DisplayName("Уникальные категории отсортированы")
        void sortedUniqueCategories() {
            List<Task> tasks = sampleTasks();
            List<String> result = analytics.sortedNormalizedCategories(tasks);
            List<String> expected = List.of("Backend", "DevOps", "Documentation");
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Один элемент")
        void singleElement() {
            List<String> result = analytics.sortedNormalizedCategories(
                    List.of(new Task("T1", "A", "Alpha", 5, TaskStatus.CREATED)));
            assertEquals(List.of("Alpha"), result);
        }

        @Test
        @DisplayName("Входной список не изменяется")
        void inputListUnchanged() {
            List<Task> tasks = sampleTasks();
            List<Task> snapshot = new ArrayList<>(tasks);
            analytics.sortedNormalizedCategories(tasks);
            assertEquals(snapshot, tasks);
        }
    }

    @Nested
    @DisplayName("countByCategory")
    class CountByCategoryTest {

        @Test
        @DisplayName("Пустой список возвращает пустую карту")
        void emptyList() {
            assertTrue(analytics.countByCategory(List.of()).isEmpty());
        }

        @Test
        @DisplayName("Подсчёт по категориям")
        void countByCategory() {
            List<Task> tasks = sampleTasks();
            Map<String, Long> result = analytics.countByCategory(tasks);

            assertEquals(3, result.size());
            assertEquals(3L, result.get("Backend"));
            assertEquals(2L, result.get("DevOps"));
            assertEquals(1L, result.get("Documentation"));
        }

        @Test
        @DisplayName("Один элемент")
        void singleElement() {
            Map<String, Long> result = analytics.countByCategory(
                    List.of(new Task("T1", "A", "Alpha", 5, TaskStatus.CREATED)));
            assertEquals(1, result.size());
            assertEquals(1L, result.get("Alpha"));
        }

        @Test
        @DisplayName("Входной список не изменяется")
        void inputListUnchanged() {
            List<Task> tasks = sampleTasks();
            List<Task> snapshot = new ArrayList<>(tasks);
            analytics.countByCategory(tasks);
            assertEquals(snapshot, tasks);
        }
    }

    @Nested
    @DisplayName("findMaxByEstimatedHours")
    class FindMaxByEstimatedHoursTest {

        @Test
        @DisplayName("Пустой список — Optional пуст")
        void emptyList() {
            Optional<Task> result = analytics.findMaxByEstimatedHours(List.of());
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Один элемент — возвращает его")
        void singleElement() {
            Task task = new Task("T1", "A", "B", 10, TaskStatus.CREATED);
            Optional<Task> result = analytics.findMaxByEstimatedHours(List.of(task));
            assertTrue(result.isPresent());
            assertEquals("T1", result.get().getId());
        }

        @Test
        @DisplayName("Максимальный элемент найден")
        void findMax() {
            List<Task> tasks = sampleTasks();
            Optional<Task> result = analytics.findMaxByEstimatedHours(tasks);
            assertTrue(result.isPresent());
            assertEquals("T2", result.get().getId());
            assertEquals(16, result.get().getEstimatedHours());
        }

        @Test
        @DisplayName("Равные ключи — берётся первый из max")
        void equalKeys() {
            List<Task> tasks = List.of(
                    new Task("T2", "B", "X", 10, TaskStatus.CREATED),
                    new Task("T1", "A", "Y", 10, TaskStatus.IN_PROGRESS));
            Optional<Task> result = analytics.findMaxByEstimatedHours(tasks);
            assertTrue(result.isPresent());
            // max возвращает первый encountered элемент с максимальным значением
            assertEquals("T2", result.get().getId());
        }

        @Test
        @DisplayName("Входной список не изменяется")
        void inputListUnchanged() {
            List<Task> tasks = sampleTasks();
            List<Task> snapshot = new ArrayList<>(tasks);
            analytics.findMaxByEstimatedHours(tasks);
            assertEquals(snapshot, tasks);
        }
    }

    @Nested
    @DisplayName("sortByTwoKeys")
    class SortByTwoKeysTest {

        @Test
        @DisplayName("Пустой список возвращает пустой список")
        void emptyList() {
            assertTrue(analytics.sortByTwoKeys(List.of()).isEmpty());
        }

        @Test
        @DisplayName("Сортировка по estimatedHours и id")
        void sortByTwoKeys() {
            List<Task> tasks = sampleTasks();
            List<Task> result = analytics.sortByTwoKeys(tasks);

            // 4, 6, 8, 10, 12, 16
            assertEquals(4, result.get(0).getEstimatedHours()); // T6
            assertEquals(6, result.get(1).getEstimatedHours()); // T4
            assertEquals(8, result.get(2).getEstimatedHours()); // T1
            assertEquals(10, result.get(3).getEstimatedHours()); // T5
            assertEquals(12, result.get(4).getEstimatedHours()); // T3
            assertEquals(16, result.get(5).getEstimatedHours()); // T2
        }

        @Test
        @DisplayName("Равные estimatedHours — сортировка по id")
        void equalEstimatedHoursSortedById() {
            List<Task> tasks = List.of(
                    new Task("T3", "C", "X", 10, TaskStatus.CREATED),
                    new Task("T1", "A", "Y", 10, TaskStatus.IN_PROGRESS),
                    new Task("T2", "B", "Z", 10, TaskStatus.READY));
            List<Task> result = analytics.sortByTwoKeys(tasks);

            assertEquals("T1", result.get(0).getId());
            assertEquals("T2", result.get(1).getId());
            assertEquals("T3", result.get(2).getId());
        }

        @Test
        @DisplayName("Один элемент")
        void singleElement() {
            Task task = new Task("T1", "A", "B", 5, TaskStatus.CREATED);
            List<Task> result = analytics.sortByTwoKeys(List.of(task));
            assertEquals(1, result.size());
            assertEquals("T1", result.get(0).getId());
        }

        @Test
        @DisplayName("Входной список не изменяется")
        void inputListUnchanged() {
            List<Task> tasks = sampleTasks();
            List<Task> snapshot = new ArrayList<>(tasks);
            analytics.sortByTwoKeys(tasks);
            assertEquals(snapshot, tasks);
        }
    }
}
