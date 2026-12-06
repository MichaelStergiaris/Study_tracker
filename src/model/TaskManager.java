package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TaskManager {
    private final List<Task> tasks;

    public TaskManager() {
        this.tasks = new ArrayList<>();
    }

    public Task addTask(String title, String course, LocalDate deadline) {
        Task task = new Task(title, course, deadline);
        tasks.add(task);
        return task;
    }

    public void addTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }
        tasks.add(task);
    }

    public boolean deleteTask(String taskId) {
        if (taskId == null) {
            return false;
        }
        return tasks.removeIf(task -> task.getId().equals(taskId));
    }

    public Task findById(String taskId) {
        if (taskId == null) {
            return null;
        }
        for (Task task : tasks) {
            if (task.getId().equals(taskId)) {
                return task;
            }
        }
        return null;
    }

    public boolean moveTaskLeft(String taskId) {
        Task task = findById(taskId);
        if (task == null || !task.getStatus().canMoveLeft()) {
            return false;
        }
        task.setStatus(task.getStatus().previous());
        return true;
    }

    public boolean moveTaskRight(String taskId) {
        Task task = findById(taskId);
        if (task == null || !task.getStatus().canMoveRight()) {
            return false;
        }
        task.setStatus(task.getStatus().next());
        return true;
    }

    public boolean updateStatus(String taskId, TaskStatus newStatus) {
        Task task = findById(taskId);
        if (task == null || newStatus == null) {
            return false;
        }
        task.setStatus(newStatus);
        return true;
    }

    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(new ArrayList<>(tasks));
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        List<Task> result = new ArrayList<>();
        if (status == null) {
            return result;
        }
        for (Task task : tasks) {
            if (task.getStatus() == status) {
                result.add(task);
            }
        }
        result.sort(Comparator.comparing(
                Task::getDeadline,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));
        return result;
    }

    public void setTasks(List<Task> loadedTasks) {
        tasks.clear();
        if (loadedTasks != null) {
            tasks.addAll(loadedTasks);
        }
    }

    public int size() {
        return tasks.size();
    }
}
