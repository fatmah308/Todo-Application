package com.todo.models;

/**
 * Represents task priority levels with visual indicators
 */
public enum Priority {
    HIGH("High", "#FF4444", 1),     // Red
    MEDIUM("Medium", "#FFAA00", 2), // Orange
    LOW("Low", "#44FF44", 3);       // Green
    
    private final String displayName;
    private final String colorCode;
    private final int weight;
    
    Priority(String displayName, String colorCode, int weight) {
        this.displayName = displayName;
        this.colorCode = colorCode;
        this.weight = weight;
    }
    
    /**
     * Returns the display name of the priority
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Returns the color code for UI representation
     */
    public String getColorCode() {
        return colorCode;
    }
    
    /**
     * Returns the weight for sorting (lower weight = higher priority)
     */
    public int getWeight() {
        return weight;
    }
    
    /**
     * Returns priority based on display name
     */
    public static Priority fromDisplayName(String displayName) {
        for (Priority priority : values()) {
            if (priority.displayName.equalsIgnoreCase(displayName)) {
                return priority;
            }
        }
        return MEDIUM; // Default to medium if not found
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}