package com.todo;

import com.todo.views.TaskGUI;
import javax.swing.SwingUtilities;

/**
 * Application entry point
 */
public class Main {
    public static void main(String[] args) {
        // Schedule a job for the event-dispatching thread
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // Create and show the main application window
                TaskGUI mainWindow = new TaskGUI();
                mainWindow.setVisible(true);
            }
        });
    }
}
