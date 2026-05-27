package com.deploymentqueue.service;

import com.deploymentqueue.model.DeploymentJob;
import com.deploymentqueue.model.JobStatus;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * JobProcessor Service Class - Handles job execution logic
 * 
 * Responsible for:
 * - Taking jobs from queue and processing them
 * - Simulating real deployment with Thread.sleep
 * - Managing job lifecycle transitions (PENDING -> RUNNING -> COMPLETED/FAILED)
 * - Tracking processing history
 * 
 * Features:
 * - 10% random chance of failure for realistic simulation
 * - Tracks both successful and failed job history
 * - Thread-safe operations for job status updates
 */
public class JobProcessor {
    
    // Reference to QueueManager to pull jobs from
    private final QueueManager queueManager;
    
    // List to track processing history (completed and failed jobs)
    private final List<DeploymentJob> processingHistory;
    
    // Random generator for simulating random failures
    private final Random random;

    /**
     * Constructor - Initializes processor with QueueManager reference
     * 
     * @param queueManager The QueueManager instance for job retrieval
     */
    public JobProcessor(QueueManager queueManager) {
        this.queueManager = queueManager;
        this.processingHistory = new ArrayList<>();
        this.random = new Random();
    }

    /**
     * Process the next job in the queue
     * 
     * DSA: Retrieves job from PriorityQueue (O(log n) poll operation)
     * Simulates real-world processing with Thread.sleep
     * Lifecycle: PENDING -> RUNNING (2 sec sleep) -> COMPLETED or FAILED
     * 
     * Job processing flow:
     * 1. Get next job from queue (highest priority)
     * 2. Set status to RUNNING with start time
     * 3. Sleep for 2 seconds (simulating actual work)
     * 4. 90% chance: Mark COMPLETED, 10% chance: Mark FAILED
     * 5. Add to processing history
     * 
     * @return The processed DeploymentJob, or null if queue is empty
     * @throws InterruptedException if thread sleep is interrupted
     */
    public DeploymentJob processNextJob() throws InterruptedException {
        // DSA: O(log n) - get highest priority job from PriorityQueue
        DeploymentJob job = queueManager.pollNextJob();
        
        if (job == null) {
            return null;
        }

        try {
            // Update status to RUNNING and record start time
            job.setStatus(JobStatus.RUNNING);
            job.setStartedAt(LocalDateTime.now());
            queueManager.updateJob(job);

            // Simulate processing with 2-second delay
            // In real world, this would be actual deployment logic
            Thread.sleep(2000);

            // 10% chance of failure (random simulation)
            if (random.nextDouble() < 0.1) {
                job.setStatus(JobStatus.FAILED);
            } else {
                job.setStatus(JobStatus.COMPLETED);
            }

            // Record completion time
            job.setCompletedAt(LocalDateTime.now());
            queueManager.updateJob(job);

            // Add to processing history
            processingHistory.add(job);

            return job;

        } catch (InterruptedException e) {
            // If interrupted, mark as failed and restore status
            job.setStatus(JobStatus.FAILED);
            job.setCompletedAt(LocalDateTime.now());
            queueManager.updateJob(job);
            processingHistory.add(job);
            throw e;
        }
    }

    /**
     * Manually mark a job as failed
     * DSA: O(1) HashMap lookup via QueueManager.getJobById()
     * 
     * Used when external monitoring detects a job failure
     * Updates both status and completion time
     * 
     * @param jobId The ID of the job to mark as failed
     * @return true if job was marked failed, false if job not found
     */
    public boolean markJobFailed(String jobId) {
        DeploymentJob job = queueManager.getJobById(jobId);
        
        if (job == null) {
            return false;
        }

        job.setStatus(JobStatus.FAILED);
        job.setCompletedAt(LocalDateTime.now());
        queueManager.updateJob(job);

        // Add to history if not already there
        if (!processingHistory.contains(job)) {
            processingHistory.add(job);
        }

        return true;
    }

    /**
     * Manually mark a job as cancelled
     * DSA: O(1) HashMap lookup via QueueManager.getJobById()
     * 
     * Used when job is cancelled before or during processing
     * Updates both status and completion time
     * 
     * @param jobId The ID of the job to cancel
     * @return true if job was cancelled, false if job not found
     */
    public boolean markJobCancelled(String jobId) {
        DeploymentJob job = queueManager.getJobById(jobId);
        
        if (job == null) {
            return false;
        }

        job.setStatus(JobStatus.CANCELLED);
        job.setCompletedAt(LocalDateTime.now());
        queueManager.updateJob(job);

        // Add to history if not already there
        if (!processingHistory.contains(job)) {
            processingHistory.add(job);
        }

        return true;
    }

    /**
     * Get the complete processing history
     * DSA: Returns all completed/failed jobs from history list
     * Includes both successful COMPLETED and FAILED jobs
     * 
     * @return List of all processed jobs (completed or failed)
     */
    public List<DeploymentJob> getProcessingHistory() {
        return new ArrayList<>(processingHistory);
    }

    /**
     * Get completed jobs from history
     * DSA: Stream filter operation O(n) on history list
     * 
     * @return List of successfully completed jobs
     */
    public List<DeploymentJob> getCompletedJobs() {
        return processingHistory.stream()
            .filter(job -> job.getStatus() == JobStatus.COMPLETED)
            .collect(Collectors.toList());
    }

    /**
     * Get failed jobs from history
     * DSA: Stream filter operation O(n) on history list
     * 
     * @return List of failed deployment jobs
     */
    public List<DeploymentJob> getFailedJobs() {
        return processingHistory.stream()
            .filter(job -> job.getStatus() == JobStatus.FAILED)
            .collect(Collectors.toList());
    }

    /**
     * Get the size of processing history
     * DSA: O(1) - list size operation
     * 
     * @return Number of processed jobs (completed + failed)
     */
    public int getHistorySize() {
        return processingHistory.size();
    }

    /**
     * Get success rate of processed jobs
     * Calculation: (completed jobs / total processed) * 100
     * 
     * @return Success rate as percentage, or 0 if no jobs processed
     */
    public double getSuccessRate() {
        if (processingHistory.isEmpty()) {
            return 0.0;
        }
        
        long completedCount = processingHistory.stream()
            .filter(job -> job.getStatus() == JobStatus.COMPLETED)
            .count();
        
        return (completedCount / (double) processingHistory.size()) * 100;
    }

    /**
     * Clear processing history
     * Used for reset operations
     */
    public void clearHistory() {
        processingHistory.clear();
    }
}
