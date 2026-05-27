package com.deploymentqueue.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DeploymentJob Model Class
 * Represents a single deployment task with all metadata
 * Implements Comparable interface to enable natural ordering by priority (DSA: Comparator pattern)
 * Lower priority value = higher importance (1 is highest priority, 5 is lowest)
 * 
 * Used in PriorityQueue to automatically maintain heap ordering
 */
public class DeploymentJob implements Comparable<DeploymentJob> {
    private final String jobId;
    private final String appName;
    private final String version;
    private final int priority;
    private final String description;
    private final LocalDateTime createdAt;
    
    private JobStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    /**
     * Constructor for DeploymentJob
     * Generates unique UUID for jobId and sets creation timestamp
     */
    public DeploymentJob(String appName, String version, int priority, String description) {
        this.jobId = UUID.randomUUID().toString().substring(0, 8);
        this.appName = appName;
        this.version = version;
        this.priority = priority;
        this.description = description;
        this.status = JobStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.startedAt = null;
        this.completedAt = null;
    }

    // Getters and Setters
    public String getJobId() {
        return jobId;
    }

    public String getAppName() {
        return appName;
    }

    public String getVersion() {
        return version;
    }

    public int getPriority() {
        return priority;
    }

    public String getDescription() {
        return description;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    /**
     * Comparable implementation for PriorityQueue ordering
     * DSA Concept: Min-Heap based on priority value
     * Returns negative if this has higher priority (lower number)
     * Returns positive if this has lower priority (higher number)
     * 
     * @param other Another DeploymentJob to compare with
     * @return negative if this.priority < other.priority (higher priority), positive otherwise
     */
    @Override
    public int compareTo(DeploymentJob other) {
        // Compare by priority first (lower number = higher priority)
        if (this.priority != other.priority) {
            return Integer.compare(this.priority, other.priority);
        }
        // If priorities are equal, compare by creation time (FIFO for same priority)
        return this.createdAt.compareTo(other.createdAt);
    }

    /**
     * String representation of DeploymentJob
     * Shows all important details in readable format
     */
    @Override
    public String toString() {
        return String.format(
            "DeploymentJob{jobId='%s', appName='%s', version='%s', priority=%d, status=%s, createdAt=%s}",
            jobId, appName, version, priority, status.getDisplayName(), createdAt
        );
    }

    /**
     * Helper method to get priority label for CLI display
     */
    public String getPriorityLabel() {
        return switch(priority) {
            case 1 -> "CRITICAL";
            case 2 -> "HIGH";
            case 3 -> "MEDIUM";
            case 4 -> "LOW";
            case 5 -> "MINIMAL";
            default -> "UNKNOWN";
        };
    }
}
