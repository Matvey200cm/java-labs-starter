package edu.course.lab06;

/**
 * Модель задачи для аналитики Программной инженерии.
 */
public final class ProjectTask {

    private final String id;
    private final String title;
    private final String category;
    private final int estimatedHours;
    private final TaskStatus status;

    public ProjectTask(String id, String title, String category, int estimatedHours, TaskStatus status) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.estimatedHours = estimatedHours;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public TaskStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "ProjectTask{id='%s', title='%s', category='%s', estimatedHours=%d, status=%s}"
                .formatted(id, title, category, estimatedHours, status);
    }
}
