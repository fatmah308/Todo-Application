package com.todo.views;

import com.todo.models.Task;
import com.todo.models.Priority;
import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.util.ArrayList;

/**
 * Custom table model for displaying tasks in a JTable
 * Handles the data representation for the task table
 */
public class TaskTableModel extends AbstractTableModel {
    private List<Task> tasks;
    private final String[] columnNames = {
        "ID", "Title", "Description", "Priority", "Due Date", "Status", "Created Date"
    };
    
    /**
     * Constructor - initializes with empty task list
     */
    public TaskTableModel() {
        this.tasks = new ArrayList<>();
    }
    
    /**
     * Constructor - initializes with provided task list
     */
    public TaskTableModel(List<Task> tasks) {
        this.tasks = tasks != null ? new ArrayList<>(tasks) : new ArrayList<>();
    }
    
    /**
     * Returns the number of rows (tasks)
     */
    @Override
    public int getRowCount() {
        return tasks.size();
    }
    
    /**
     * Returns the number of columns
     */
    @Override
    public int getColumnCount() {
        return columnNames.length;
    }
    
    /**
     * Returns the column name for the given column index
     */
    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
    
    /**
     * Returns the value for a specific cell
     */
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= tasks.size()) {
            return null;
        }
        
        Task task = tasks.get(rowIndex);
        
        switch (columnIndex) {
            case 0: return task.getId();           // ID
            case 1: return task.getTitle();        // Title
            case 2: return task.getDescription();  // Description
            case 3: return task.getPriority();     // Priority
            case 4: return task.getDueDate();      // Due Date
            case 5: return task.isCompleted() ? "Completed" : "Pending"; // Status
            case 6: return task.getCreatedDate();  // Created Date
            default: return null;
        }
    }
    
    /**
     * Returns the class type of each column for proper rendering
     */
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0: return Integer.class;      // ID
            case 1: return String.class;       // Title
            case 2: return String.class;       // Description
            case 3: return Priority.class;     // Priority
            case 4: return java.time.LocalDate.class; // Due Date
            case 5: return String.class;       // Status
            case 6: return java.time.LocalDate.class; // Created Date
            default: return Object.class;
        }
    }
    
    /**
     * Makes cells non-editable directly in the table
     * Editing will be done through the dialog
     */
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false; // All cells are non-editable directly
    }
    
    /**
     * Updates the task list and refreshes the table
     */
    public void setTasks(List<Task> tasks) {
        this.tasks = tasks != null ? new ArrayList<>(tasks) : new ArrayList<>();
        fireTableDataChanged(); // Notify table that data has changed
    }
    
    /**
     * Returns the task at the specified row
     */
    public Task getTaskAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < tasks.size()) {
            return tasks.get(rowIndex);
        }
        return null;
    }
    
    /**
     * Adds a task to the table
     */
    public void addTask(Task task) {
        if (task != null) {
            tasks.add(task);
            fireTableRowsInserted(tasks.size() - 1, tasks.size() - 1);
        }
    }
    
    /**
     * Updates a task in the table
     */
    public void updateTask(Task task) {
        if (task != null) {
            for (int i = 0; i < tasks.size(); i++) {
                if (tasks.get(i).getId() == task.getId()) {
                    tasks.set(i, task);
                    fireTableRowsUpdated(i, i);
                    break;
                }
            }
        }
    }
    
    /**
     * Removes a task from the table
     */
    public void removeTask(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < tasks.size()) {
            tasks.remove(rowIndex);
            fireTableRowsDeleted(rowIndex, rowIndex);
        }
    }
    
    /**
     * Returns all tasks in the model
     */
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }
    
    /**
     * Clears all tasks from the model
     */
    public void clearAllTasks() {
        int size = tasks.size();
        if (size > 0) {
            tasks.clear();
            fireTableRowsDeleted(0, size - 1);
        }
    }
}