package com.todo.views;

import com.todo.models.Task;
import com.todo.models.Priority;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDate;

/**
 * Custom cell renderer for styling task table cells
 * Applies colors based on priority and due dates
 */
public class TaskRenderer extends DefaultTableCellRenderer {
    
    /**
     * Returns the customized component for each cell
     */
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        
        Component component = super.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, column);
        
        // Get the task for this row
        TaskTableModel model = (TaskTableModel) table.getModel();
        Task task = model.getTaskAt(row);
        
        if (task != null) {
            applyTaskStyling(component, task, column, isSelected);
        }
        
        return component;
    }
    
    /**
     * Applies styling based on task properties
     */
    private void applyTaskStyling(Component component, Task task, int column, boolean isSelected) {
        JLabel label = (JLabel) component;
        
        // Default styling
        label.setOpaque(true);
        label.setFont(label.getFont().deriveFont(Font.PLAIN));
        
        // Background colors for selected vs unselected
        if (isSelected) {
            label.setBackground(new Color(220, 240, 255)); // Light blue for selection
            label.setForeground(Color.BLACK);
        } else {
            // Apply priority-based background colors
            Color bgColor = getPriorityColor(task.getPriority());
            label.setBackground(bgColor);
            label.setForeground(Color.BLACK);
        }
        
        // Apply special formatting based on column and task status
        switch (column) {
            case 3: // Priority column
                label.setFont(label.getFont().deriveFont(Font.BOLD));
                break;
                
            case 5: // Status column
                if (task.isCompleted()) {
                    label.setForeground(new Color(0, 128, 0)); // Green for completed
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                } else if (task.isOverdue()) {
                    label.setForeground(Color.RED); // Red for overdue
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                }
                break;
                
            case 4: // Due Date column
                if (task.isOverdue() && !task.isCompleted()) {
                    label.setForeground(Color.RED);
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                } else if (task.isDueToday() && !task.isCompleted()) {
                    label.setForeground(Color.ORANGE);
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                }
                break;
        }
        
        // Strike-through for completed tasks
        if (task.isCompleted()) {
            label.setText("<html><strike>" + label.getText() + "</strike></html>");
        }
    }
    
    /**
     * Returns color based on task priority
     */
    private Color getPriorityColor(Priority priority) {
        switch (priority) {
            case HIGH:
                return new Color(255, 200, 200); // Light red
            case MEDIUM:
                return new Color(255, 255, 200); // Light yellow
            case LOW:
                return new Color(200, 255, 200); // Light green
            default:
                return Color.WHITE;
        }
    }
}
