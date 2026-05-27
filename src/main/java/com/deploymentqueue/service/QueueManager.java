package com.deploymentqueue.service;

import com.deploymentqueue.model.DeploymentJob;
import com.deploymentqueue.model.JobStatus;
import com.deploymentqueue.data.JobStore;
import java.util.*;
import java.util.stream.Collectors;

/**
 * QueueManager Service Class - Core DSA Implementation
 * Manages deployment job queue using PriorityQueue data structure
 * 
 * DSA Concepts Used:
 * 1. PriorityQueue<DeploymentJob> - Min-Heap based on priority value
 *    - Maintains jobs in priority order automatically
 *    - peek() and poll() operations are O(log n)
 *    - offer() insertion is O(log n) with automatic reheapification
 * 
 * 2. HashMap (via JobStore) - O(1) average case lookups
 *    - Fast job retrieval by jobId
 *    - Supporting data structure for PriorityQueue
 * 
 * 3. Java Streams - Functional filtering and mapping
 *    - Lambda expressions for searching and filtering
 *    - Declarative style for better readability
 * 
 * The queue maintains pending jobs in priority order while JobStore maintains
 * complete job history (all statuses)
 */
public class QueueManager {
    
    // DSA: PriorityQueue backed by binary min-heap
    // Orders jobs by priority (1=highest, 5=lowest)
    // Time Complexity: peek() = O(1), poll() = O(log n), offer() = O(log n)
    private final PriorityQueue<DeploymentJob> pendingQueue;
    
    // DSA: HashMap for O(1) job lookup and history tracking
    // Stores all jobs regardless of status
    private final JobStore jobStore;

    /**
     * Constructor - Initializes PriorityQueue with custom comparator
     * The comparator uses the Comparable interface implemented in DeploymentJob
     */
    public QueueManager() {
        // Create PriorityQueue using DeploymentJob's compareTo method
        // Jobs with lower priority number will be at the head of the queue
        this.pendingQueue = new PriorityQueue<>();
        this.jobStore = new JobStore();
    }

    /**
     * Submit a new deployment job to the queue
     * DSA: Adds job to both PriorityQueue and JobStore
     * - PriorityQueue: O(log n) insertion with automatic min-heap reordering
     * - JobStore: O(1) HashMap insertion
     * 
     * @param appName Name of the application
     * @param version Version of the application
     * @param priority Priority level (1-5, 1 is highest)
     * @param description Description of the deployment
     * @return The created DeploymentJob object
     */
    public DeploymentJob submitJob(String appName, String version, int priority, String description) {
        // Validate inputs
        if (appName == null || appName.trim().isEmpty()) {
            throw new IllegalArgumentException("App name cannot be empty");
        }
        if (version == null || version.trim().isEmpty()) {
            throw new IllegalArgumentException("Version cannot be empty");
        }
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("Priority must be between 1 and 5");
        }

        // Create new job
        DeploymentJob job = new DeploymentJob(appName, version, priority, description);
        
        // Add to both queue and store
        // PriorityQueue: O(log n) - maintains heap property
        pendingQueue.offer(job);
        
        // JobStore: O(1) - HashMap insertion
        jobStore.addJob(job);
        
        return job;
    }

    /**
     * Peek at the next job to be processed without removing it
     * DSA: PriorityQueue.peek() is O(1) - returns root of min-heap
     * Does not modify the queue structure
     * 
     * @return The highest priority pending job, or null if queue is empty
     */
    public DeploymentJob peekNextJob() {
        return pendingQueue.peek();
    }

    /**
     * Get and remove the next job from the queue for processing
     * DSA: PriorityQueue.poll() is O(log n)
     * - Removes root (highest priority)
     * - Reheapifies remaining elements
     * 
     * @return The highest priority pending job, or null if queue is empty
     */
    public DeploymentJob pollNextJob() {
        return pendingQueue.poll();
    }

    /**
     * Get the current size of the pending queue
     * DSA: O(1) operation - returns heap size
     * 
     * @return Number of pending jobs in the queue
     */
    public int getQueueSize() {
        return pendingQueue.size();
    }

    /**
     * Get all pending jobs as a sorted list
     * DSA: O(n log n) due to sorting
     * Creates new ArrayList from queue and sorts by priority
     * 
     * @return List of PENDING jobs sorted by priority
     */
    public List<DeploymentJob> getAllPendingJobs() {
        // DSA: Stream + collect creates new list from queue
        // O(n) to collect from PriorityQueue
        return pendingQueue.stream()
            .sorted()  // O(n log n) sorting by Comparable
            .collect(Collectors.toList());
    }

    /**
     * Get all jobs with a specific status
     * DSA: Java Streams with filter predicate
     * - Creates functional pipeline: source -> filter -> collect
     * - Filter operation is O(n) where n = total jobs in store
     * - Useful for analytics and reporting
     * 
     * @param status The JobStatus to filter by
     * @return List of jobs with the specified status
     */
    public List<DeploymentJob> getJobsByStatus(JobStatus status) {
        // Stream API filter: O(n) iteration through all jobs
        // Predicate tests each job's status
        return jobStore.getAllJobsAsList()
            .stream()
            .filter(job -> job.getStatus() == status)
            .collect(Collectors.toList());
    }

    /**
     * Search for jobs by application name
     * DSA: Java Streams with filter for substring matching
     * O(n) where n = total jobs in store
     * Case-insensitive search for better UX
     * 
     * @param appName The application name to search for (partial match supported)
     * @return List of jobs matching the application name
     */
    public List<DeploymentJob> searchJobByName(String appName) {
        if (appName == null || appName.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchTerm = appName.toLowerCase();
        
        // Stream filter with predicate: O(n) linear search
        return jobStore.getAllJobsAsList()
            .stream()
            .filter(job -> job.getAppName().toLowerCase().contains(searchTerm))
            .collect(Collectors.toList());
    }

    /**
     * Cancel a pending job and remove it from the queue
     * DSA: O(n) operation - must iterate through queue to find and remove
     * PriorityQueue doesn't support efficient removal of non-root elements
     * 
     * @param jobId The job ID to cancel
     * @return true if job was cancelled, false if job not found or not pending
     */
    public boolean cancelJob(String jobId) {
        // Get the job from store
        DeploymentJob job = jobStore.getJobById(jobId);
        
        if (job == null) {
            return false;
        }

        // Can only cancel PENDING jobs
        if (job.getStatus() != JobStatus.PENDING) {
            return false;
        }

        // Remove from priority queue: O(n) - unfortunate limitation of PriorityQueue
        // removeIf uses iterator and removes matching elements
        boolean removed = pendingQueue.removeIf(j -> j.getJobId().equals(jobId));
        
        if (removed) {
            job.setStatus(JobStatus.CANCELLED);
            jobStore.updateJob(job);
            return true;
        }
        
        return false;
    }

    /**
     * Get the job by its unique ID
     * DSA: HashMap lookup is O(1)
     * Directly delegates to JobStore
     * 
     * @param jobId The unique job identifier
     * @return DeploymentJob if found, null otherwise
     */
    public DeploymentJob getJobById(String jobId) {
        return jobStore.getJobById(jobId);
    }

    /**
     * Update a job in both the queue and store
     * DSA: O(1) HashMap update + O(n) if in queue (PriorityQueue doesn't support efficient update)
     * 
     * @param job The job with updated information
     * @return true if update was successful
     */
    public boolean updateJob(DeploymentJob job) {
        if (job == null) {
            return false;
        }
        return jobStore.updateJob(job);
    }

    /**
     * Get all jobs (both pending and completed)
     * Used for displaying complete job history
     * 
     * @return List of all jobs in the system
     */
    public List<DeploymentJob> getAllJobs() {
        return jobStore.getAllJobsAsList();
    }

    /**
     * Get total count of all jobs in the system
     * 
     * @return Number of all jobs
     */
    public int getTotalJobCount() {
        return jobStore.getTotalJobCount();
    }
}
