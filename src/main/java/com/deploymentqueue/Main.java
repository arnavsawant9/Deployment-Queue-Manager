package com.deploymentqueue;

import com.deploymentqueue.model.DeploymentJob;
import com.deploymentqueue.model.JobStatus;
import com.deploymentqueue.service.QueueManager;
import com.deploymentqueue.service.JobProcessor;
import com.deploymentqueue.util.ConsoleHelper;
import java.util.List;
import java.util.Scanner;

/**
 * Main Entry Point for Deployment Queue Manager
 * 
 * This is the CLI interface that orchestrates all interactions between:
 * - QueueManager: Core data structure (PriorityQueue) management
 * - JobProcessor: Job execution and processing logic
 * - ConsoleHelper: Formatted output and user interface
 * 
 * The main loop displays a menu and processes user commands
 * All business logic is delegated to service classes
 */
public class Main {
    
    // Service instances
    private static final QueueManager queueManager = new QueueManager();
    private static final JobProcessor jobProcessor = new JobProcessor(queueManager);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Show header
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();

        // Main menu loop
        boolean running = true;
        while (running) {
            ConsoleHelper.printMenu();
            System.out.print(ConsoleHelper.BOLD + "Enter your choice (1-8): " + ConsoleHelper.RESET);
            
            String choice = scanner.nextLine().trim();
            
            // Route to appropriate handler
            switch (choice) {
                case "1" -> handleSubmitJob();
                case "2" -> handleViewQueue();
                case "3" -> handleProcessNextJob();
                case "4" -> handleViewAllJobs();
                case "5" -> handleSearchJob();
                case "6" -> handleCancelJob();
                case "7" -> handleViewHistory();
                case "8" -> {
                    running = false;
                    ConsoleHelper.printSuccess("Thank you for using Deployment Queue Manager!");
                }
                default -> {
                    ConsoleHelper.clearScreen();
                    ConsoleHelper.printHeader();
                    ConsoleHelper.printError("Invalid choice! Please enter a number between 1 and 8.");
                    ConsoleHelper.pauseForUser();
                    ConsoleHelper.clearScreen();
                    ConsoleHelper.printHeader();
                }
            }
        }

        scanner.close();
    }

    /**
     * Menu Option 1: Submit a new deployment job
     * Prompts user for job details and adds to queue
     */
    private static void handleSubmitJob() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
        ConsoleHelper.printInfo("=== Submit New Deployment Job ===");
        
        try {
            System.out.print("Enter Application Name: ");
            String appName = scanner.nextLine().trim();
            
            if (appName.isEmpty()) {
                ConsoleHelper.printError("Application name cannot be empty!");
                ConsoleHelper.pauseForUser();
                return;
            }

            System.out.print("Enter Application Version: ");
            String version = scanner.nextLine().trim();
            
            if (version.isEmpty()) {
                ConsoleHelper.printError("Version cannot be empty!");
                ConsoleHelper.pauseForUser();
                return;
            }

            System.out.print("Enter Priority (1=Highest, 5=Lowest): ");
            int priority;
            try {
                priority = Integer.parseInt(scanner.nextLine().trim());
                if (priority < 1 || priority > 5) {
                    ConsoleHelper.printError("Priority must be between 1 and 5!");
                    ConsoleHelper.pauseForUser();
                    return;
                }
            } catch (NumberFormatException e) {
                ConsoleHelper.printError("Invalid priority! Please enter a number between 1 and 5.");
                ConsoleHelper.pauseForUser();
                return;
            }

            System.out.print("Enter Job Description: ");
            String description = scanner.nextLine().trim();
            
            if (description.isEmpty()) {
                description = "No description provided";
            }

            // Submit job to queue
            DeploymentJob job = queueManager.submitJob(appName, version, priority, description);
            
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader();
            ConsoleHelper.printSuccess("Job submitted successfully!");
            ConsoleHelper.printInfo("Job ID: " + ConsoleHelper.BOLD + job.getJobId() + ConsoleHelper.RESET);
            ConsoleHelper.printInfo("Queue Size: " + queueManager.getQueueSize());
            
        } catch (Exception e) {
            ConsoleHelper.printError("Error submitting job: " + e.getMessage());
        }
        
        ConsoleHelper.pauseForUser();
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
    }

    /**
     * Menu Option 2: View all pending jobs in priority order
     * Shows jobs that are waiting to be processed
     */
    private static void handleViewQueue() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
        ConsoleHelper.printInfo("=== Pending Jobs Queue ===");
        
        List<DeploymentJob> pendingJobs = queueManager.getAllPendingJobs();
        
        if (pendingJobs.isEmpty()) {
            ConsoleHelper.printInfo("Queue is empty! All jobs have been processed.");
        } else {
            ConsoleHelper.printInfo("Total Pending Jobs: " + pendingJobs.size());
            ConsoleHelper.printQueue(pendingJobs);
        }
        
        ConsoleHelper.pauseForUser();
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
    }

    /**
     * Menu Option 3: Process the next highest priority job
     * Simulates deployment with 2-second processing time
     */
    private static void handleProcessNextJob() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
        
        if (queueManager.getQueueSize() == 0) {
            ConsoleHelper.printWarning("Queue is empty! No jobs to process.");
            ConsoleHelper.pauseForUser();
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader();
            return;
        }

        try {
            DeploymentJob nextJob = queueManager.peekNextJob();
            ConsoleHelper.printInfo("Processing: " + nextJob.getAppName() + " v" + nextJob.getVersion());
            ConsoleHelper.printProcessing("Starting deployment...");
            
            DeploymentJob processedJob = jobProcessor.processNextJob();
            
            if (processedJob != null) {
                if (processedJob.getStatus() == JobStatus.COMPLETED) {
                    ConsoleHelper.printSuccess("Job completed successfully!");
                    ConsoleHelper.printInfo("App: " + processedJob.getAppName() + " v" + processedJob.getVersion());
                } else if (processedJob.getStatus() == JobStatus.FAILED) {
                    ConsoleHelper.printError("Job failed during deployment!");
                    ConsoleHelper.printInfo("App: " + processedJob.getAppName() + " v" + processedJob.getVersion());
                }
                ConsoleHelper.printInfo("Remaining Queue Size: " + queueManager.getQueueSize());
            }
            
        } catch (InterruptedException e) {
            ConsoleHelper.printError("Processing interrupted!");
            Thread.currentThread().interrupt();
        }
        
        ConsoleHelper.pauseForUser();
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
    }

    /**
     * Menu Option 4: View all jobs (pending, running, completed, failed, cancelled)
     * Shows complete job history
     */
    private static void handleViewAllJobs() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
        ConsoleHelper.printInfo("=== All Jobs in System ===");
        
        List<DeploymentJob> allJobs = queueManager.getAllJobs();
        
        if (allJobs.isEmpty()) {
            ConsoleHelper.printInfo("No jobs in the system yet.");
        } else {
            ConsoleHelper.printInfo("Total Jobs: " + allJobs.size());
            
            // Show breakdown by status
            for (JobStatus status : JobStatus.values()) {
                List<DeploymentJob> statusJobs = queueManager.getJobsByStatus(status);
                ConsoleHelper.printInfo(status.getColoredStatus() + ": " + ConsoleHelper.RESET + statusJobs.size() + " jobs");
            }
            
            ConsoleHelper.printSeparator();
            ConsoleHelper.printQueue(allJobs);
        }
        
        ConsoleHelper.pauseForUser();
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
    }

    /**
     * Menu Option 5: Search for jobs by application name
     * Supports partial name matching
     */
    private static void handleSearchJob() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
        ConsoleHelper.printInfo("=== Search Jobs by App Name ===");
        
        System.out.print("Enter Application Name to search: ");
        String searchTerm = scanner.nextLine().trim();
        
        if (searchTerm.isEmpty()) {
            ConsoleHelper.printError("Search term cannot be empty!");
            ConsoleHelper.pauseForUser();
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader();
            return;
        }

        List<DeploymentJob> results = queueManager.searchJobByName(searchTerm);
        
        if (results.isEmpty()) {
            ConsoleHelper.printInfo("No jobs found matching '" + searchTerm + "'");
        } else {
            ConsoleHelper.printInfo("Found " + results.size() + " job(s) matching '" + searchTerm + "':");
            ConsoleHelper.printQueue(results);
        }
        
        ConsoleHelper.pauseForUser();
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
    }

    /**
     * Menu Option 6: Cancel a pending job
     * Removes job from queue and marks as cancelled
     */
    private static void handleCancelJob() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
        ConsoleHelper.printInfo("=== Cancel a Job ===");
        
        System.out.print("Enter Job ID to cancel: ");
        String jobId = scanner.nextLine().trim();
        
        if (jobId.isEmpty()) {
            ConsoleHelper.printError("Job ID cannot be empty!");
            ConsoleHelper.pauseForUser();
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader();
            return;
        }

        DeploymentJob job = queueManager.getJobById(jobId);
        
        if (job == null) {
            ConsoleHelper.printError("Job not found with ID: " + jobId);
        } else if (job.getStatus() != JobStatus.PENDING) {
            ConsoleHelper.printError("Cannot cancel job! Current status: " + job.getStatus().getDisplayName());
            ConsoleHelper.printInfo("Only PENDING jobs can be cancelled.");
        } else {
            if (queueManager.cancelJob(jobId)) {
                ConsoleHelper.printSuccess("Job cancelled successfully!");
                ConsoleHelper.printInfo("Job: " + job.getAppName() + " v" + job.getVersion());
            } else {
                ConsoleHelper.printError("Failed to cancel job!");
            }
        }
        
        ConsoleHelper.pauseForUser();
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
    }

    /**
     * Menu Option 7: View processing history
     * Shows all completed and failed jobs with statistics
     */
    private static void handleViewHistory() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
        ConsoleHelper.printInfo("=== Processing History ===");
        
        List<DeploymentJob> history = jobProcessor.getProcessingHistory();
        
        if (history.isEmpty()) {
            ConsoleHelper.printInfo("No jobs have been processed yet.");
        } else {
            ConsoleHelper.printInfo("Total Processed: " + history.size());
            ConsoleHelper.printInfo("Completed: " + jobProcessor.getCompletedJobs().size());
            ConsoleHelper.printInfo("Failed: " + jobProcessor.getFailedJobs().size());
            ConsoleHelper.printInfo("Success Rate: " + String.format("%.2f%%", jobProcessor.getSuccessRate()));
            
            ConsoleHelper.printSeparator();
            ConsoleHelper.printQueue(history);
        }
        
        ConsoleHelper.pauseForUser();
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader();
    }
}
