package com.deploymentqueue.model;

/**
 * JobStatus Enum - Represents different states of a deployment job
 * Each status has an associated ANSI color code for CLI visualization
 * Used to track job lifecycle through the deployment process
 */
public enum JobStatus {
    PENDING("\u001B[33m", "PENDING"),      // Yellow - Job waiting to be processed
    RUNNING("\u001B[36m", "RUNNING"),      // Cyan - Job currently being processed
    COMPLETED("\u001B[32m", "COMPLETED"),  // Green - Job finished successfully
    FAILED("\u001B[31m", "FAILED"),        // Red - Job encountered an error
    CANCELLED("\u001B[35m", "CANCELLED");  // Magenta - Job was manually cancelled

    private final String colorCode;
    private final String displayName;

    JobStatus(String colorCode, String displayName) {
        this.colorCode = colorCode;
        this.displayName = displayName;
    }

    public String getColorCode() {
        return colorCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the colored status string for CLI output
     * Color will be applied based on job state
     */
    public String getColoredStatus() {
        return colorCode + displayName + "\u001B[0m";
    }
}
