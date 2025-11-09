package com.todo.controllers;

import com.todo.models.Task;
import com.todo.models.Priority;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages all task operations and serves as the business logic layer
 * Implements Singleton pattern to ensure only one instance exists
 */
public class TaskManager {
    private List<Task> tasks;
    private int nextId;
    private static TaskManager instance;
    
    // Private constructor for Singleton pattern
    private TaskManager() {
        this.tasks = new ArrayList<>();
        this.nextId = 1;
    }
    
    /**
     * Returns the singleton instance of TaskManager
     */
    public static TaskManager getInstance() {
        if (instance == null) {
            instance = new TaskManager();
        }
        return instance;
    }
    
    /**
     * Adds a new task to the manager
     */
    public void addTask(Task task) {
        task.setId(nextId++);
        tasks.add(task);
    }
    
    /**
     * Deletes a task by its ID
     * Returns true if task was found and deleted, false otherwise
     */
    public boolean deleteTask(int id) {
        return tasks.removeIf(task -> task.getId() == id);
    }
    
    /**
     * Updates an existing task
     * Returns true if task was found and updated, false otherwise
     */
    public boolean updateTask(Task updatedTask) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == updatedTask.getId()) {
                tasks.set(i, updatedTask);
                return true;
            }
        }
        return false;
    }
    
    /**
     * Retrieves a task by its ID
     * Returns the task or null if not found
     */
    public Task getTask(int id) {
        return tasks.stream()
                   .filter(task -> task.getId() == id)
                   .findFirst()
                   .orElse(null);
    }
    
    /**
     * Returns all tasks
     */
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }
    
    /**
     * Returns only completed tasks
     */
    public List<Task> getCompletedTasks() {
        return tasks.stream()
                   .filter(Task::isCompleted)
                   .collect(Collectors.toList());
    }
    
    /**
     * Returns only pending (incomplete) tasks
     */
    public List<Task> getPendingTasks() {
        return tasks.stream()
                   .filter(task -> !task.isCompleted())
                   .collect(Collectors.toList());
    }
    
    /**
     * Searches tasks by title or description
     */
    public List<Task> searchTasks(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllTasks();
        }
        
        String searchQuery = query.toLowerCase().trim();
        return tasks.stream()
                   .filter(task -> task.getTitle().toLowerCase().contains(searchQuery) ||
                                  task.getDescription().toLowerCase().contains(searchQuery))
                   .collect(Collectors.toList());
    }
    
    /**
     * Sorts tasks by priority (HIGH first, then MEDIUM, then LOW)
     */
    public List<Task> sortTasksByPriority() {
        return tasks.stream()
                   .sorted((t1, t2) -> t2.getPriority().compareTo(t1.getPriority()))
                   .collect(Collectors.toList());
    }
    
    /**
     * Sorts tasks by due date (earliest first)
     */
    public List<Task> sortTasksByDate() {
        return tasks.stream()
                   .sorted(Comparator.comparing(Task::getDueDate))
                   .collect(Collectors.toList());
    }
    
    /**
     * Filters tasks by priority level
     */
    public List<Task> filterByPriority(Priority priority) {
        return tasks.stream()
                   .filter(task -> task.getPriority() == priority)
                   .collect(Collectors.toList());
    }
    
    /**
     * Returns total number of tasks
     */
    public int getTaskCount() {
        return tasks.size();
    }
    
    /**
     * Returns number of completed tasks
     */
    public int getCompletedCount() {
        return (int) tasks.stream()
                         .filter(Task::isCompleted)
                         .count();
    }
    
    /**
     * Returns number of pending tasks
     */
    public int getPendingCount() {
        return (int) tasks.stream()
                         .filter(task -> !task.isCompleted())
                         .count();
    }
    
    /**
     * Marks a task as completed
     */
    public boolean markTaskAsCompleted(int id) {
        Task task = getTask(id);
        if (task != null) {
            task.markAsComplete();
            return true;
        }
        return false;
    }
    
    /**
     * Marks a task as incomplete
     */
    public boolean markTaskAsIncomplete(int id) {
        Task task = getTask(id);
        if (task != null) {
            task.markAsIncomplete();
            return true;
        }
        return false;
    }
    
    /**
     * Bulk delete completed tasks
     * Returns number of tasks deleted
     */
    public int deleteCompletedTasks() {
        int initialSize = tasks.size();
        tasks.removeIf(Task::isCompleted);
        return initialSize - tasks.size();
    }
    
    /**
     * Clears all tasks (for testing/reset purposes)
     */
    public void clearAllTasks() {
        tasks.clear();
        nextId = 1;
    }
    
    /**
     * Gets the next available ID (for testing purposes)
     */
    public int getNextId() {
        return nextId;
    }
}
