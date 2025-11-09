package com.todo.views;

import com.todo.controllers.TaskManager;
import com.todo.models.Task;
import com.todo.models.Priority;
import com.todo.utils.FileHandler;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main application window - TODO List GUI
 */
public class TaskGUI extends JFrame {
    private TaskManager taskManager;
    private FileHandler fileHandler;
    
    // UI Components
    private TaskTableModel tableModel;
    private JTable taskTable;
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private JLabel statsLabel;
    private JButton addButton, editButton, deleteButton, completeButton;
    
    /**
     * Constructor
     */
    public TaskGUI() {
        this.taskManager = TaskManager.getInstance();
        this.fileHandler = new FileHandler();
        initializeUI();
        loadTasks();
    }
    
    /**
     * Initializes the user interface
     */
    private void initializeUI() {
        setTitle("TODO List Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null); // Center on screen
        
        createMenuBar();
        createToolBar();
        createMainPanel();
        createStatusBar();
        
        // Load window position and size preferences
        loadPreferences();
    }
    
    /**
     * Creates the menu bar
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New Task");
        JMenuItem saveItem = new JMenuItem("Save Tasks");
        JMenuItem loadItem = new JMenuItem("Load Tasks");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        newItem.addActionListener(e -> showAddTaskDialog());
        saveItem.addActionListener(e -> saveTasks());
        loadItem.addActionListener(e -> loadTasks());
        exitItem.addActionListener(e -> exitApplication());
        
        fileMenu.add(newItem);
        fileMenu.addSeparator();
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Tasks menu
        JMenu tasksMenu = new JMenu("Tasks");
        JMenuItem markCompleteItem = new JMenuItem("Mark Complete");
        JMenuItem deleteCompletedItem = new JMenuItem("Delete Completed Tasks");
        
        markCompleteItem.addActionListener(e -> markSelectedTaskComplete());
        deleteCompletedItem.addActionListener(e -> deleteCompletedTasks());
        
        tasksMenu.add(markCompleteItem);
        tasksMenu.add(deleteCompletedItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(tasksMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    /**
     * Creates the toolbar
     */
    private void createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        
        addButton = new JButton("Add Task");
        editButton = new JButton("Edit Task");
        deleteButton = new JButton("Delete Task");
        completeButton = new JButton("Mark Complete");
        
        // Set icons (you can add images later)
        addButton.setIcon(UIManager.getIcon("FileView.fileIcon"));
        editButton.setIcon(UIManager.getIcon("FileView.directoryIcon"));
        
        addButton.addActionListener(e -> showAddTaskDialog());
        editButton.addActionListener(e -> showEditTaskDialog());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        completeButton.addActionListener(e -> markSelectedTaskComplete());
        
        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(completeButton);
        toolBar.addSeparator();
        
        // Search field
        toolBar.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { performSearch(); }
            public void removeUpdate(DocumentEvent e) { performSearch(); }
            public void insertUpdate(DocumentEvent e) { performSearch(); }
        });
        toolBar.add(searchField);
        
        // Filter combo
        toolBar.add(new JLabel("Filter:"));
        filterCombo = new JComboBox<>(new String[]{"All Tasks", "Pending", "Completed", "High Priority", "Medium Priority", "Low Priority"});
        filterCombo.addActionListener(e -> applyFilter());
        toolBar.add(filterCombo);
        
        add(toolBar, BorderLayout.NORTH);
    }
    
    /**
     * Creates the main panel with task table
     */
    private void createMainPanel() {
        tableModel = new TaskTableModel();
        taskTable = new JTable(tableModel);
        taskTable.setDefaultRenderer(Object.class, new TaskRenderer());
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.getSelectionModel().addListSelectionListener(e -> updateButtonStates());
        taskTable.setRowHeight(25);
        
        // Set column widths
        taskTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Title
        taskTable.getColumnModel().getColumn(2).setPreferredWidth(250); // Description
        taskTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Priority
        taskTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Due Date
        taskTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Status
        taskTable.getColumnModel().getColumn(6).setPreferredWidth(100); // Created Date
        
        JScrollPane scrollPane = new JScrollPane(taskTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Creates the status bar
     */
    private void createStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEtchedBorder());
        
        statsLabel = new JLabel("Ready");
        statusPanel.add(statsLabel, BorderLayout.WEST);
        
        JLabel versionLabel = new JLabel("TODO App v1.0");
        statusPanel.add(versionLabel, BorderLayout.EAST);
        
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Updates button states based on selection
     */
    private void updateButtonStates() {
        boolean hasSelection = taskTable.getSelectedRow() != -1;
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        completeButton.setEnabled(hasSelection);
    }
    
    /**
     * Shows dialog for adding new task
     */
    public void showAddTaskDialog() {
        TaskDialog dialog = new TaskDialog(this);
        Task newTask = dialog.showDialog();
        
        if (newTask != null) {
            taskManager.addTask(newTask);
            refreshTaskList();
            JOptionPane.showMessageDialog(this, "Task added successfully!");
        }
    }
    
    /**
     * Shows dialog for editing selected task
     */
    public void showEditTaskDialog() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow != -1) {
            Task task = tableModel.getTaskAt(selectedRow);
            TaskDialog dialog = new TaskDialog(this, task);
            Task updatedTask = dialog.showDialog();
            
            if (updatedTask != null) {
                taskManager.updateTask(updatedTask);
                refreshTaskList();
                JOptionPane.showMessageDialog(this, "Task updated successfully!");
            }
        }
    }
    
    /**
     * Deletes the selected task
     */
    public void deleteSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow != -1) {
            Task task = tableModel.getTaskAt(selectedRow);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete task: " + task.getTitle() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                taskManager.deleteTask(task.getId());
                refreshTaskList();
                JOptionPane.showMessageDialog(this, "Task deleted successfully!");
            }
        }
    }
    
    /**
     * Marks selected task as complete
     */
    public void markSelectedTaskComplete() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow != -1) {
            Task task = tableModel.getTaskAt(selectedRow);
            taskManager.markTaskAsCompleted(task.getId());
            refreshTaskList();
            JOptionPane.showMessageDialog(this, "Task marked as complete!");
        }
    }
    
    /**
     * Deletes all completed tasks
     */
    public void deleteCompletedTasks() {
        int count = taskManager.deleteCompletedTasks();
        refreshTaskList();
        JOptionPane.showMessageDialog(this, 
            "Deleted " + count + " completed task(s)!");
    }
    
    /**
     * Performs search based on search field text
     */
    public void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshTaskList();
        } else {
            tableModel.setTasks(taskManager.searchTasks(query));
            updateStatistics();
        }
    }
    
    /**
     * Applies filter based on combo box selection
     */
    public void applyFilter() {
        String filter = (String) filterCombo.getSelectedItem();
        
        switch (filter) {
            case "All Tasks":
                tableModel.setTasks(taskManager.getAllTasks());
                break;
            case "Pending":
                tableModel.setTasks(taskManager.getPendingTasks());
                break;
            case "Completed":
                tableModel.setTasks(taskManager.getCompletedTasks());
                break;
            case "High Priority":
                tableModel.setTasks(taskManager.filterByPriority(Priority.HIGH));
                break;
            case "Medium Priority":
                tableModel.setTasks(taskManager.filterByPriority(Priority.MEDIUM));
                break;
            case "Low Priority":
                tableModel.setTasks(taskManager.filterByPriority(Priority.LOW));
                break;
        }
        updateStatistics();
    }
    
    /**
     * Refreshes the task list display
     */
    public void refreshTaskList() {
        tableModel.setTasks(taskManager.getAllTasks());
        updateStatistics();
        updateButtonStates();
    }
    
    /**
     * Updates the statistics label
     */
    public void updateStatistics() {
        int total = taskManager.getTaskCount();
        int completed = taskManager.getCompletedCount();
        int pending = taskManager.getPendingCount();
        
        statsLabel.setText(String.format(
            "Total: %d | Completed: %d | Pending: %d", total, completed, pending));
    }
    
    /**
     * Loads tasks from file
     */
    public void loadTasks() {
        java.util.List<Task> loadedTasks = fileHandler.loadTasks();
        taskManager.clearAllTasks();
        
        for (Task task : loadedTasks) {
            taskManager.addTask(task);
        }
        
        refreshTaskList();
        JOptionPane.showMessageDialog(this, 
            "Loaded " + loadedTasks.size() + " tasks from file.");
    }
    
    /**
     * Saves tasks to file
     */
    public void saveTasks() {
        fileHandler.saveTasks(taskManager.getAllTasks());
        JOptionPane.showMessageDialog(this, 
            "Saved " + taskManager.getTaskCount() + " tasks to file.");
    }
    
    /**
     * Shows about dialog
     */
    public void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
            "TODO List Application\n\n" +
            "Version 1.0\n" +
            "Developed for OOP Lab\n" +
            "© 2024",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Exits the application with confirmation
     */
    public void exitApplication() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Save tasks before exiting?",
            "Exit Application", JOptionPane.YES_NO_CANCEL_OPTION);
        
        if (confirm != JOptionPane.CANCEL_OPTION) {
            if (confirm == JOptionPane.YES_OPTION) {
                saveTasks();
            }
            dispose();
        }
    }
    
    /**
     * Loads window preferences
     */
    private void loadPreferences() {
        // Could load from preferences file in future
    }
    
    /**
     * Saves window preferences
     */
    private void savePreferences() {
        // Could save to preferences file in future
    }
}