package com.todo.views;

import com.todo.models.Task;
import com.todo.models.Priority;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Dialog for adding and editing tasks
 */
public class TaskDialog extends JDialog {
    private Task task;
    private boolean confirmed = false;
    
    // Form components
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<Priority> priorityCombo;
    private JTextField dueDateField;
    private JButton okButton;
    private JButton cancelButton;
    
    /**
     * Constructor for adding new task
     */
    public TaskDialog(JFrame parent) {
        this(parent, null);
    }
    
    /**
     * Constructor for editing existing task
     */
    public TaskDialog(JFrame parent, Task task) {
        super(parent, task == null ? "Add New Task" : "Edit Task", true);
        this.task = task;
        initializeComponents();
        layoutComponents();
        setupEventHandlers();
        loadTaskData();
        
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    /**
     * Initializes all UI components
     */
    private void initializeComponents() {
        titleField = new JTextField(30);
        descriptionArea = new JTextArea(4, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        priorityCombo = new JComboBox<>(Priority.values());
        dueDateField = new JTextField(10);
        dueDateField.setText(LocalDate.now().plusDays(7).toString());
        
        okButton = new JButton("OK");
        cancelButton = new JButton("Cancel");
        
        // Set OK as default button
        getRootPane().setDefaultButton(okButton);
    }
    
    /**
     * Arranges components in the dialog
     */
    private void layoutComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(titleField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // Priority
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(priorityCombo, gbc);
        
        // Due Date
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Due Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(dueDateField, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    /**
     * Sets up event handlers
     */
    private void setupEventHandlers() {
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateInput()) {
                    confirmed = true;
                    dispose();
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmed = false;
                dispose();
            }
        });
    }
    
    /**
     * Loads existing task data for editing
     */
    private void loadTaskData() {
        if (task != null) {
            titleField.setText(task.getTitle());
            descriptionArea.setText(task.getDescription());
            priorityCombo.setSelectedItem(task.getPriority());
            dueDateField.setText(task.getDueDate().toString());
        }
    }
    
    /**
     * Validates user input
     */
    private boolean validateInput() {
        // Validate title
        if (titleField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Title cannot be empty!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return false;
        }
        
        // Validate due date
        try {
            LocalDate dueDate = LocalDate.parse(dueDateField.getText().trim());
            if (dueDate.isBefore(LocalDate.now())) {
                int result = JOptionPane.showConfirmDialog(this,
                    "Due date is in the past. Are you sure?", "Past Due Date",
                    JOptionPane.YES_NO_OPTION);
                if (result != JOptionPane.YES_OPTION) {
                    dueDateField.requestFocus();
                    return false;
                }
            }
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid date format. Please use YYYY-MM-DD.", "Date Error",
                JOptionPane.ERROR_MESSAGE);
            dueDateField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    /**
     * Shows the dialog and returns the created/edited task
     */
    public Task showDialog() {
        setVisible(true);
        
        if (confirmed) {
            return createTaskFromInput();
        }
        return null;
    }
    
    /**
     * Creates a task from form input
     */
    private Task createTaskFromInput() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        Priority priority = (Priority) priorityCombo.getSelectedItem();
        LocalDate dueDate = LocalDate.parse(dueDateField.getText().trim());
        
        if (task == null) {
            // Creating new task
            return new Task(title, description, priority, dueDate);
        } else {
            // Editing existing task
            task.setTitle(title);
            task.setDescription(description);
            task.setPriority(priority);
            task.setDueDate(dueDate);
            return task;
        }
    }
}