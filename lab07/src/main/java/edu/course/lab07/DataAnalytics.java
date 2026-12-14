package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Аналитика для задач Программной инженерии.
 * Все методы используют последовательный Stream API, не изменяют входные данные.
 */
public final class DataAnalytics {

    DataAnalytics() {
        // utility class
    }

    /**
     * 1. Отфильтровать объекты по статусу.
     */
    public List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        return tasks.stream()
                .filter(t -> t.getStatus() == status)
                .toList();
    }

    /**
     * 2. Получить отсортированный список нормализованных уникальных категорий.
     */
    public List<String> sortedNormalizedCategories(List<Task> tasks) {
        return tasks.stream()
                .map(Task::getCategory)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * 3. Посчитать число объектов по категории через groupingBy и counting.
     */
    public Map<String, Long> countByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        Task::getCategory,
                        Collectors.counting()
                ));
    }

    /**
     * 4. Найти объект с максимальным числовым показателем (estimatedHours) и вернуть Optional.
     */
    public Optional<Task> findMaxByEstimatedHours(List<Task> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(Task::getEstimatedHours));
    }

    /**
     * 5. Получить новый список объектов, отсортированный по двум ключам:
     *    сначала по estimatedHours (по возрастанию), затем по id (по алфавиту).
     */
    public List<Task> sortByTwoKeys(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator
                        .comparingInt(Task::getEstimatedHours)
                        .thenComparing(Task::getId))
                .toList();
    }
}
