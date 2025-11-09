package com.todo.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a single task in the TODO application
 * Demonstrates encapsulation and object-oriented principles
 */
public class Task {
    private int id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private boolean isCompleted;
    private LocalDate createdDate;
    private List<String> tags;
    
    // Constructors
    
    /**
     * Full constructor with all fields
     */
    public Task(int id, String title, String description, Priority priority, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.isCompleted = false;
        this.createdDate = LocalDate.now();
        this.tags = new ArrayList<>();
    }
    
    /**
     * Constructor without ID (ID will be assigned by TaskManager)
     */
    public Task(String title, String description, Priority priority, LocalDate dueDate) {
        this(0, title, description, priority, dueDate);
    }
    
    /**
     * Minimal constructor with only title
     */
    public Task(String title) {
        this(0, title, "", Priority.MEDIUM, LocalDate.now().plusDays(7));
    }
    
    // Getters and Setters (Encapsulation)
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.title = title.trim();
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }
    
    public Priority getPriority() {
        return priority;
    }
    
    public void setPriority(Priority priority) {
        this.priority = priority != null ? priority : Priority.MEDIUM;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate != null ? dueDate : LocalDate.now().plusDays(7);
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    public void setCompleted(boolean completed) {
        this.isCompleted = completed;
    }
    
    public LocalDate getCreatedDate() {
        return createdDate;
    }
    
    public List<String> getTags() {
        return new ArrayList<>(tags); // Return copy to maintain encapsulation
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
    }
    
    // Business Logic Methods
    
    /**
     * Marks the task as completed
     */
    public void markAsComplete() {
        this.isCompleted = true;
    }
    
    /**
     * Marks the task as incomplete
     */
    public void markAsIncomplete() {
        this.isCompleted = false;
    }
    
    /**
     * Adds a tag to the task
     */
    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty() && !tags.contains(tag.trim())) {
            tags.add(tag.trim());
        }
    }
    
    /**
     * Removes a tag from the task
     */
    public boolean removeTag(String tag) {
        return tags.remove(tag);
    }
    
    /**
     * Checks if the task is overdue
     */
    public boolean isOverdue() {
        return !isCompleted && dueDate != null && dueDate.isBefore(LocalDate.now());
    }
    
    /**
     * Checks if the task is due today
     */
    public boolean isDueToday() {
        return dueDate != null && dueDate.equals(LocalDate.now());
    }
    
    /**
     * Returns days until due (negative if overdue)
     */
    public long getDaysUntilDue() {
        if (dueDate == null) return Long.MAX_VALUE;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }
    
    // Overridden methods from Object class (Polymorphism)
    
    @Override
    public String toString() {
        return String.format("Task{id=%d, title='%s', priority=%s, completed=%s, due=%s}", 
                           id, title, priority, isCompleted, dueDate);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return id == task.id;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    // Additional utility methods
    
    /**
     * Returns a summary string for display in lists
     */
    public String toSummaryString() {
        String status = isCompleted ? "✓" : "◯";
        String overdue = isOverdue() ? " (OVERDUE)" : "";
        return String.format("[%s] %s - %s - Due: %s%s", 
                           status, title, priority.getDisplayName(), dueDate, overdue);
    }
    
    /**
     * Creates a deep copy of the task
     */
    public Task copy() {
        Task copy = new Task(this.id, this.title, this.description, this.priority, this.dueDate);
        copy.isCompleted = this.isCompleted;
        copy.createdDate = this.createdDate;
        copy.tags = new ArrayList<>(this.tags);
        return copy;
    }
}
