package model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Task {
    private final String id;
    private String title;
    private String course;
    private LocalDate deadline;
    private TaskStatus status;

    public Task(String title, String course, LocalDate deadline) {
        this(UUID.randomUUID().toString(), title, course, deadline, TaskStatus.TODO);
    }

    public Task(String id, String title, String course, LocalDate deadline, TaskStatus status) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Task id cannot be empty.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.course = (course == null) ? "" : course.trim();
        this.deadline = deadline;
        this.status = (status == null) ? TaskStatus.TODO : status;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = (course == null) ? "" : course.trim();
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Task status cannot be null.");
        }
        this.status = status;
    }

    public boolean isOverdue() {
        return deadline != null
                && status != TaskStatus.DONE
                && deadline.isBefore(LocalDate.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Task)) {
            return false;
        }
        Task other = (Task) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        String deadlineText = (deadline == null) ? "No deadline" : deadline.toString();
        return String.format("[%s] %s (%s) - Due: %s", status.getDisplayName(), title, course, deadlineText);
    }
}
