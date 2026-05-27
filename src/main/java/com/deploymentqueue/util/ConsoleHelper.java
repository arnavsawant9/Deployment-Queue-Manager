package com.deploymentqueue.util;

import com.deploymentqueue.model.DeploymentJob;
import com.deploymentqueue.model.JobStatus;
import java.util.List;
import java.util.Scanner;

/**
 * ConsoleHelper Utility Class - Handles all CLI output formatting
 * 
 * Features:
 * - ANSI color codes for colored terminal output
 * - Styled headers and borders using ASCII characters
 * - Table formatting for job lists
 * - Status-based color coding
 * - Message formatting for different levels (INFO, SUCCESS, ERROR)
 * 
 * ANSI Color Codes:
 * - Reset: \u001B[0m (clears all formatting)
 * - Red: \u001B[31m (for errors/failed)
 * - Green: \u001B[32m (for success/completed)
 * - Yellow: \u001B[33m (for warnings/pending)
 * - Blue: \u001B[34m (for info)
 * - Magenta: \u001B[35m (for cancelled)
 * - Cyan: \u001B[36m (for running)
 * - White: \u001B[37m (for default text)
 * - Bold: \u001B[1m (bold text)
 */
public class ConsoleHelper {
    
    // ANSI Color Codes
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BOLD = "\u001B[1m";

    /**
     * Print the application header with styled borders
     * Creates a visually distinctive header for the CLI
     */
    public static void printHeader() {
        System.out.println();
        System.out.println(CYAN + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + "║" + BOLD + "           DEPLOYMENT QUEUE MANAGER v1.0" + RESET + CYAN + "               ║" + RESET);
        System.out.println(CYAN + "║" + "            Manage and Execute Deployment Jobs" + CYAN + "            ║" + RESET);
        System.out.println(CYAN + "╚════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    /**
     * Print the main menu options
     * Shows all available actions user can take
     */
    public static void printMenu() {
        System.out.println(BLUE + "╔════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BLUE + "║" + "                      MAIN MENU" + BLUE + "                         ║" + RESET);
        System.out.println(BLUE + "╠════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BLUE + "║" + RESET + "  1. Submit New Deployment Job");
        System.out.println(BLUE + "║" + RESET + "  2. View Queue (Pending Jobs)");
        System.out.println(BLUE + "║" + RESET + "  3. Process Next Job");
        System.out.println(BLUE + "║" + RESET + "  4. View All Jobs");
        System.out.println(BLUE + "║" + RESET + "  5. Search Job by App Name");
        System.out.println(BLUE + "║" + RESET + "  6. Cancel a Job");
        System.out.println(BLUE + "║" + RESET + "  7. View Processing History");
        System.out.println(BLUE + "║" + RESET + "  8. Exit");
        System.out.println(BLUE + "╚════════════════════════════════════════════════════════════╝" + RESET);
    }

    /**
     * Print a single job with formatted details
     * Color codes based on job status
     * 
     * @param job The DeploymentJob to print
     */
    public static void printJob(DeploymentJob job) {
        if (job == null) {
            printError("Job not found!");
            return;
        }

        String statusColor = job.getStatus().getColorCode();
        String statusDisplay = statusColor + job.getStatus().getDisplayName() + RESET;
        
        System.out.println(WHITE + "┌────────────────────────────────────────────────────────────┐" + RESET);
        System.out.println(WHITE + "│" + RESET + " Job Details");
        System.out.println(WHITE + "├────────────────────────────────────────────────────────────┤" + RESET);
        System.out.printf("%s│%s ID:          %s%s\n", WHITE, RESET, BOLD + job.getJobId() + RESET, WHITE);
        System.out.printf("%s│%s App Name:    %s%s\n", WHITE, RESET, BOLD + job.getAppName() + RESET, WHITE);
        System.out.printf("%s│%s Version:     %s%s\n", WHITE, RESET, BOLD + job.getVersion() + RESET, WHITE);
        System.out.printf("%s│%s Priority:    %s (%d)%s\n", WHITE, RESET, job.getPriorityLabel(), job.getPriority(), WHITE);
        System.out.printf("%s│%s Status:      %s%s\n", WHITE, RESET, statusDisplay, WHITE);
        System.out.printf("%s│%s Description: %s%s\n", WHITE, RESET, job.getDescription(), WHITE);
        System.out.printf("%s│%s Created:     %s%s\n", WHITE, RESET, job.getCreatedAt(), WHITE);
        if (job.getStartedAt() != null) {
            System.out.printf("%s│%s Started:     %s%s\n", WHITE, RESET, job.getStartedAt(), WHITE);
        }
        if (job.getCompletedAt() != null) {
            System.out.printf("%s│%s Completed:   %s%s\n", WHITE, RESET, job.getCompletedAt(), WHITE);
        }
        System.out.println(WHITE + "└────────────────────────────────────────────────────────────┘" + RESET);
    }

    /**
     * Print a list of jobs in table format
     * DSA: O(n) iteration through all jobs for display
     * 
     * @param jobs List of DeploymentJob objects to display
     */
    public static void printQueue(List<DeploymentJob> jobs) {
        if (jobs == null || jobs.isEmpty()) {
            printInfo("No jobs to display!");
            return;
        }

        System.out.println();
        System.out.println(WHITE + "┌──────┬────────────────┬──────────┬──────────┬───────────────┬──────────┐" + RESET);
        System.out.println(WHITE + "│ " + BOLD + "ID   " + RESET + WHITE + "│ " + BOLD + "APP NAME       " + RESET + WHITE + "│ " + 
                          BOLD + "VERSION  " + RESET + WHITE + "│ " + BOLD + "PRIORITY " + RESET + WHITE + "│ " + 
                          BOLD + "STATUS        " + RESET + WHITE + "│ " + BOLD + "CREATED  " + RESET + WHITE + "│" + RESET);
        System.out.println(WHITE + "├──────┼────────────────┼──────────┼──────────┼───────────────┼──────────┤" + RESET);

        // DSA: O(n) iteration through list
        for (DeploymentJob job : jobs) {
            String statusColor = job.getStatus().getColorCode();
            String statusDisplay = statusColor + String.format("%-13s", job.getStatus().getDisplayName()) + RESET;
            String priorityLabel = job.getPriorityLabel();
            
            System.out.printf("%s│ %s │ %-14s │ %-8s │ %-8s │ %s │ %s │%s\n",
                WHITE,
                BOLD + job.getJobId() + RESET,
                job.getAppName(),
                job.getVersion(),
                priorityLabel,
                statusDisplay,
                job.getCreatedAt().toString().substring(0, 10),
                WHITE + RESET);
        }
        System.out.println(WHITE + "└──────┴────────────────┴──────────┴──────────┴───────────────┴──────────┘" + RESET);
        System.out.println();
    }

    /**
     * Print a success message with green formatting
     * Used for operation completion confirmations
     * 
     * @param message The success message to print
     */
    public static void printSuccess(String message) {
        System.out.println(GREEN + "✓ [SUCCESS] " + RESET + BOLD + message + RESET);
    }

    /**
     * Print an error message with red formatting
     * Used for operation failures and exceptions
     * 
     * @param message The error message to print
     */
    public static void printError(String message) {
        System.out.println(RED + "✗ [ERROR] " + RESET + BOLD + message + RESET);
    }

    /**
     * Print an informational message with blue formatting
     * Used for general information and status updates
     * 
     * @param message The info message to print
     */
    public static void printInfo(String message) {
        System.out.println(BLUE + "ℹ [INFO] " + RESET + message);
    }

    /**
     * Print a warning message with yellow formatting
     * Used for warnings and important notices
     * 
     * @param message The warning message to print
     */
    public static void printWarning(String message) {
        System.out.println(YELLOW + "⚠ [WARNING] " + RESET + message);
    }

    /**
     * Print a processing message with cyan formatting
     * Used for active processing status
     * 
     * @param message The processing message to print
     */
    public static void printProcessing(String message) {
        System.out.println(CYAN + "⟳ [PROCESSING] " + RESET + message);
    }

    /**
     * Print a separator line
     * Used to visually separate sections of output
     */
    public static void printSeparator() {
        System.out.println(WHITE + "──────────────────────────────────────────────────────────────" + RESET);
    }

    /**
     * Clear the console screen
     * Works on most terminals but may not work on all systems
     */
    public static void clearScreen() {
        try {
            // Try to clear screen using ANSI escape sequence
            System.out.print("\u001B[2J\u001B[H");
            System.out.flush();
        } catch (Exception e) {
            // If that fails, just print empty lines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

    /**
     * Pause execution and wait for user to press Enter
     * Used to control flow in interactive CLI
     * Note: Uses Scanner to properly consume the entire line including newline
     */
    public static void pauseForUser() {
        System.out.println();
        System.out.print(YELLOW + "Press Enter to continue..." + RESET);
        try {
            // Create a local scanner to read the line
            // This properly consumes the newline character
            Scanner localScanner = new Scanner(System.in);
            localScanner.nextLine();
        } catch (Exception e) {
            // Continue even if exception occurs
        }
    }
}
