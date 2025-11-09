package com.todo.utils;

import com.todo.models.Task;
import com.todo.models.Priority;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles data persistence - save and load tasks to/from file
 * Uses text file format for simplicity and human readability
 */
public class FileHandler {
    private String filename;
    
    // File format constants
    private static final String FIELD_SEPARATOR = "||";
    private static final String LIST_SEPARATOR = ",";
    private static final String COMMENT_PREFIX = "#";
    
    /**
     * Constructor with custom filename
     */
    public FileHandler(String filename) {
        this.filename = filename;
    }
    
    /**
     * Default constructor - uses "tasks.txt" as filename
     */
    public FileHandler() {
        this("tasks.txt");
    }
    
    /**
     * Saves all tasks to file
     */
    public void saveTasks(List<Task> tasks) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Write header comment
            writer.println(COMMENT_PREFIX + " TODO List Data File");
            writer.println(COMMENT_PREFIX + " Format: id||title||description||priority||dueDate||isCompleted||createdDate||tags");
            writer.println(COMMENT_PREFIX + " Separators: || for fields, , for tags list");
            
            for (Task task : tasks) {
                String serialized = serializeTask(task);
                writer.println(serialized);
            }
            
            System.out.println("Tasks saved successfully: " + tasks.size() + " tasks");
            
        } catch (IOException e) {
            System.err.println("Error saving tasks to file: " + e.getMessage());
            // You could show a dialog to user here
        }
    }
    
    /**
     * Loads tasks from file
     */
    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("No existing data file found. Starting with empty task list.");
            return tasks;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                // Skip empty lines and comments
                if (line.trim().isEmpty() || line.startsWith(COMMENT_PREFIX)) {
                    continue;
                }
                
                try {
                    Task task = deserializeTask(line);
                    if (task != null) {
                        tasks.add(task);
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + ": " + e.getMessage());
                    // Continue with next line instead of failing completely
                }
            }
            
            System.out.println("Tasks loaded successfully: " + tasks.size() + " tasks");
            
        } catch (IOException e) {
            System.err.println("Error loading tasks from file: " + e.getMessage());
        }
        
        return tasks;
    }
    
    /**
     * Serializes a single task to string format
     */
    private String serializeTask(Task task) {
        StringBuilder sb = new StringBuilder();
        
        sb.append(task.getId()).append(FIELD_SEPARATOR);
        sb.append(escapeField(task.getTitle())).append(FIELD_SEPARATOR);
        sb.append(escapeField(task.getDescription())).append(FIELD_SEPARATOR);
        sb.append(task.getPriority().name()).append(FIELD_SEPARATOR);
        sb.append(task.getDueDate()).append(FIELD_SEPARATOR);
        sb.append(task.isCompleted()).append(FIELD_SEPARATOR);
        sb.append(task.getCreatedDate()).append(FIELD_SEPARATOR);
        
        // Serialize tags list
        List<String> tags = task.getTags();
        if (tags.isEmpty()) {
            sb.append("");
        } else {
            StringBuilder tagsBuilder = new StringBuilder();
            for (String tag : tags) {
                if (tagsBuilder.length() > 0) {
                    tagsBuilder.append(LIST_SEPARATOR);
                }
                tagsBuilder.append(escapeTag(tag));
            }
            sb.append(tagsBuilder);
        }
        
        return sb.toString();
    }
    
    /**
     * Deserializes a string to Task object
     */
    private Task deserializeTask(String line) {
        try {
            String[] fields = line.split("\\|\\|", -1); // -1 to preserve trailing empty fields
            
            if (fields.length < 7) {
                throw new IllegalArgumentException("Invalid number of fields: " + fields.length);
            }
            
            int id = Integer.parseInt(fields[0]);
            String title = unescapeField(fields[1]);
            String description = unescapeField(fields[2]);
            Priority priority = Priority.valueOf(fields[3]);
            LocalDate dueDate = LocalDate.parse(fields[4]);
            boolean isCompleted = Boolean.parseBoolean(fields[5]);
            LocalDate createdDate = LocalDate.parse(fields[6]);
            
            // Create task
            Task task = new Task(id, title, description, priority, dueDate);
            task.setCompleted(isCompleted);
            // Note: createdDate is set in constructor, but we override if loading from file
            // In a real scenario, you might want to keep the original created date
            
            // Load tags if present
            if (fields.length > 7 && !fields[7].isEmpty()) {
                String[] tagArray = fields[7].split(LIST_SEPARATOR);
                for (String tag : tagArray) {
                    task.addTag(unescapeTag(tag));
                }
            }
            
            return task;
            
        } catch (Exception e) {
            System.err.println("Failed to deserialize task: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Escapes field content to avoid conflicts with separators
     */
    private String escapeField(String field) {
        if (field == null) return "";
        return field.replace("|", "\\|")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r");
    }
    
    /**
     * Unescapes field content
     */
    private String unescapeField(String field) {
        if (field == null) return "";
        return field.replace("\\|", "|")
                   .replace("\\n", "\n")
                   .replace("\\r", "\r");
    }
    
    /**
     * Escapes tag content
     */
    private String escapeTag(String tag) {
        if (tag == null) return "";
        return tag.replace(",", "\\,")
                 .replace("|", "\\|");
    }
    
    /**
     * Unescapes tag content
     */
    private String unescapeTag(String tag) {
        if (tag == null) return "";
        return tag.replace("\\,", ",")
                 .replace("\\|", "|");
    }
    
    /**
     * Exports tasks to CSV format
     */
    public void exportToCSV(List<Task> tasks, String csvFilename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvFilename))) {
            // Write CSV header
            writer.println("ID,Title,Description,Priority,Due Date,Completed,Created Date,Tags");
            
            for (Task task : tasks) {
                writer.printf("%d,\"%s\",\"%s\",%s,%s,%s,%s,\"%s\"%n",
                    task.getId(),
                    escapeCSVField(task.getTitle()),
                    escapeCSVField(task.getDescription()),
                    task.getPriority(),
                    task.getDueDate(),
                    task.isCompleted(),
                    task.getCreatedDate(),
                    String.join("; ", task.getTags())
                );
            }
            
            System.out.println("Tasks exported to CSV: " + csvFilename);
            
        } catch (IOException e) {
            System.err.println("Error exporting to CSV: " + e.getMessage());
        }
    }
    
    /**
     * Imports tasks from CSV file (basic implementation)
     */
    public List<Task> importFromCSV(String csvFilename) {
        List<Task> tasks = new ArrayList<>();
        // Implementation would be similar to loadTasks but parsing CSV format
        System.out.println("CSV import not yet implemented");
        return tasks;
    }
    
    /**
     * Escapes fields for CSV format
     */
    private String escapeCSVField(String field) {
        if (field == null) return "";
        // Escape quotes by doubling them and wrap in quotes if contains comma or quote
        if (field.contains("\"") || field.contains(",") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
    
    /**
     * Gets the current data filename
     */
    public String getFilename() {
        return filename;
    }
    
    /**
     * Sets a new data filename
     */
    public void setFilename(String filename) {
        this.filename = filename;
    }
    
    /**
     * Checks if data file exists
     */
    public boolean dataFileExists() {
        return new File(filename).exists();
    }
    
    /**
     * Deletes the data file
     */
    public boolean deleteDataFile() {
        File file = new File(filename);
        return file.delete();
    }
}
