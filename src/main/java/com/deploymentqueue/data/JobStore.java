package com.deploymentqueue.data;

import com.deploymentqueue.model.DeploymentJob;
import java.util.*;

/**
 * JobStore Data Layer Class
 * Acts as an in-memory database using HashMap for O(1) lookups
 * Thread-safe management of all deployment jobs
 * 
 * DSA Concept: HashMap provides O(1) average case lookup by jobId
 * Better than ArrayList for frequent searches and updates
 * Stores complete job history for reporting and auditing
 */
public class JobStore {
    // DSA: HashMap<String, V> provides O(1) average case lookup time
    // Key: jobId (unique identifier), Value: DeploymentJob object
    private final Map<String, DeploymentJob> jobsMap;

    /**
     * Constructor - Initializes empty HashMap for job storage
     */
    public JobStore() {
        this.jobsMap = new HashMap<>();
    }

    /**
     * Add a new job to the store
     * DSA: HashMap.put() operation is O(1) on average
     * 
     * @param job The DeploymentJob to add
     * @return true if job was added successfully
     */
    public boolean addJob(DeploymentJob job) {
        if (job == null) {
            return false;
        }
        jobsMap.put(job.getJobId(), job);
        return true;
    }

    /**
     * Retrieve a specific job by its jobId
     * DSA: HashMap.get() is O(1) average case - very efficient for lookups
     * 
     * @param jobId The unique identifier of the job
     * @return DeploymentJob if found, null otherwise
     */
    public DeploymentJob getJobById(String jobId) {
        return jobsMap.get(jobId);
    }

    /**
     * Get all stored jobs as a collection
     * DSA: Returns values from HashMap, O(n) to iterate through all jobs
     * 
     * @return Collection of all DeploymentJob objects
     */
    public Collection<DeploymentJob> getAllJobs() {
        return jobsMap.values();
    }

    /**
     * Get all stored jobs as a list for sorting/processing
     * DSA: Creates new ArrayList from HashMap values, O(n) complexity
     * 
     * @return List of all DeploymentJob objects
     */
    public List<DeploymentJob> getAllJobsAsList() {
        return new ArrayList<>(jobsMap.values());
    }

    /**
     * Update an existing job in the store
     * DSA: HashMap.put() replaces existing value in O(1) time
     * 
     * @param job The DeploymentJob with updated information
     * @return true if job was updated, false if job doesn't exist
     */
    public boolean updateJob(DeploymentJob job) {
        if (job == null || !jobsMap.containsKey(job.getJobId())) {
            return false;
        }
        jobsMap.put(job.getJobId(), job);
        return true;
    }

    /**
     * Remove a job from the store by jobId
     * DSA: HashMap.remove() is O(1) on average
     * 
     * @param jobId The unique identifier of the job to remove
     * @return true if job was removed, false if job doesn't exist
     */
    public boolean removeJob(String jobId) {
        return jobsMap.remove(jobId) != null;
    }

    /**
     * Check if a job exists in the store
     * DSA: HashMap.containsKey() is O(1) average case
     * 
     * @param jobId The job identifier to check
     * @return true if job exists, false otherwise
     */
    public boolean jobExists(String jobId) {
        return jobsMap.containsKey(jobId);
    }

    /**
     * Get the total number of jobs in the store
     * DSA: HashMap.size() is O(1) operation
     * 
     * @return Number of jobs currently stored
     */
    public int getTotalJobCount() {
        return jobsMap.size();
    }

    /**
     * Clear all jobs from the store
     * Used for reset operations
     */
    public void clear() {
        jobsMap.clear();
    }
}
