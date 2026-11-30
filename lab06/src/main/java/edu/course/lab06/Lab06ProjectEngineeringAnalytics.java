package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public final class Lab06ProjectEngineeringAnalytics {

  
    public Map<TaskStatus, Integer> countTasksByStatus(List<ProjectTask> tasks) {
        Map<TaskStatus, Integer> result = new HashMap<>();
        for (ProjectTask task : tasks) {
            TaskStatus status = task.getStatus();
            result.merge(status, 1, Integer::sum);
        }
        return result;
    }

   
    public Set<String> uniqueCategories(List<ProjectTask> tasks) {
        Set<String> categories = new HashSet<>();
        for (ProjectTask task : tasks) {
            categories.add(task.getCategory());
        }
        return categories;
    }

 List<ProjectTask> sortByEffort(List<ProjectTask> tasks) {
        List<ProjectTask> sorted = new ArrayList<>(tasks);
        sorted.sort(Comparator.<ProjectTask, Integer>comparing(ProjectTask::getEstimatedHours)
                .thenComparing(ProjectTask::getId));
        return sorted;
    }
}
