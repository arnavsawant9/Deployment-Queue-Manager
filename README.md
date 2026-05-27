# Deployment Queue Manager

A Java CLI application for managing and executing deployment jobs with priority-based queuing. Built with pure Java 17 and Maven, this project demonstrates advanced Data Structure and Algorithm (DSA) concepts including PriorityQueue, HashMap, and Java Streams.

## Features

✅ **Priority-Based Job Queue** - Jobs are processed based on priority (1-5) using a PriorityQueue (min-heap)
✅ **Job Management** - Submit, search, cancel, and track deployment jobs
✅ **Processing Simulation** - Realistic job execution with random failure simulation (10% failure rate)
✅ **ANSI Colored Output** - Color-coded status and formatted table displays
✅ **Job History** - Track completed, failed, and cancelled jobs with statistics
✅ **Fast Lookups** - O(1) job retrieval using HashMap-based data layer
✅ **Interactive CLI** - Menu-driven interface with input validation

## Project Structure

```
DeploymentQueueManager/
├── src/main/java/com/deploymentqueue/
│   ├── Main.java                    # CLI entry point with menu loop
│   ├── model/
│   │   ├── DeploymentJob.java      # Job model with Comparable interface
│   │   └── JobStatus.java          # Job status enum with ANSI colors
│   ├── service/
│   │   ├── QueueManager.java       # Core DSA: PriorityQueue + HashMap
│   │   └── JobProcessor.java       # Job execution and processing logic
│   ├── util/
│   │   └── ConsoleHelper.java      # CLI formatting and output utilities
│   └── data/
│       └── JobStore.java           # In-memory job storage (HashMap)
├── pom.xml                          # Maven project configuration
└── README.md                        # This file
```

## Technology Stack

- **Language**: Pure Java 17
- **Build Tool**: Apache Maven 3.8+
- **No External Dependencies**: Uses only Java standard library
- **Console/CLI Based**: ANSI color codes for styled output

## DSA Concepts Implemented

### 1. **PriorityQueue (Min-Heap)**
- **Used in**: `QueueManager.java`
- **Purpose**: Maintains pending jobs in priority order
- **Complexity**: 
  - `offer()` (insert): O(log n)
  - `poll()` (remove min): O(log n)
  - `peek()` (view min): O(1)
- **Benefit**: Automatic priority ordering without manual sorting

### 2. **HashMap (O(1) Lookups)**
- **Used in**: `JobStore.java`
- **Purpose**: Fast job retrieval by jobId
- **Complexity**: Average O(1) for get/put operations
- **Benefit**: Efficient lookups and updates of job metadata

### 3. **Comparable Interface**
- **Used in**: `DeploymentJob.java`
- **Purpose**: Natural ordering by priority and creation time
- **Benefit**: Works seamlessly with PriorityQueue

### 4. **Java Streams**
- **Used in**: `QueueManager.java`, `JobProcessor.java`
- **Features**:
  - Filter operations for status-based and name-based searches
  - Functional style for better readability
  - O(n) filtering and mapping operations

### 5. **ArrayList with Collections.sort()**
- **Used in**: `QueueManager.getAllPendingJobs()`
- **Purpose**: Sorted list display of pending jobs
- **Complexity**: O(n log n) sorting

## Building and Running

### Prerequisites
- Java 17 JDK installed
- Maven 3.8+ installed

### Build
```bash
cd "Deployment Queue Manager"
mvn clean package
```

### Run
```bash
# Execute from project directory
mvn exec:java -Dexec.mainClass="com.deploymentqueue.Main"

# Or run the packaged JAR
java -jar target/deployment-queue-manager-1.0.0.jar
```

## Usage Guide

### Main Menu Options

1. **Submit New Deployment Job**
   - Add a new job with app name, version, priority (1-5), and description
   - Job is automatically added to the queue in priority order

2. **View Queue (Pending Jobs)**
   - Display all pending jobs sorted by priority
   - Shows job ID, app name, version, priority, and creation time

3. **Process Next Job**
   - Execute the highest priority pending job
   - Simulates 2-second processing time
   - 90% chance of success, 10% chance of failure
   - Updates job status to COMPLETED or FAILED

4. **View All Jobs**
   - Display all jobs in the system (all statuses)
   - Shows breakdown by status (pending, running, completed, failed, cancelled)

5. **Search Job by App Name**
   - Find jobs by application name (partial matching supported)
   - Case-insensitive search

6. **Cancel a Job**
   - Cancel a pending job
   - Removes it from the queue
   - Only works for PENDING status jobs

7. **View Processing History**
   - Display all completed and failed jobs
   - Shows success rate percentage
   - Statistics on total processed jobs

8. **Exit**
   - Cleanly exit the application

### Example Workflow

```
1. Submit Job: PaymentService v2.1.0, Priority 1
2. Submit Job: AuthService v1.0.3, Priority 2
3. Submit Job: UserAPI v3.2.1, Priority 3
4. View Queue → Shows jobs in priority order
5. Process Next Job → Processes PaymentService (highest priority)
6. View History → Shows completed job statistics
```

## Job Lifecycle

```
PENDING (Job in queue, waiting) 
   ↓
RUNNING (Processing in progress)
   ↓
COMPLETED (Successfully deployed) 
   OR
FAILED (Encountered error)

Alternative:
PENDING → CANCELLED (User cancelled before processing)
```

## Status Colors (ANSI)

- 🟡 **YELLOW** - PENDING (waiting in queue)
- 🔵 **CYAN** - RUNNING (currently processing)
- 🟢 **GREEN** - COMPLETED (finished successfully)
- 🔴 **RED** - FAILED (deployment failed)
- 🟣 **MAGENTA** - CANCELLED (user cancelled)

## Class Responsibilities

### Main.java
- CLI menu loop and user interaction
- Routes user input to service methods
- Delegates all business logic to service classes

### DeploymentJob.java
- Immutable job model with priority-based comparison
- Implements Comparable for PriorityQueue integration
- Tracks job lifecycle and timestamps

### JobStatus.java
- Enum with ANSI color codes
- Provides colored status display for CLI

### JobStore.java
- In-memory database using HashMap
- O(1) job lookup and management
- Maintains complete job history

### QueueManager.java
- **Core DSA component**: Manages PriorityQueue
- Provides high-level queue operations (submit, poll, search)
- Bridges PriorityQueue and JobStore

### JobProcessor.java
- Simulates job execution
- Manages processing history
- Tracks completion statistics

### ConsoleHelper.java
- ANSI color code constants
- Formatted output methods
- Table rendering utilities

## Input Validation

- ✅ Empty string validation for app name, version, description
- ✅ Priority range validation (1-5)
- ✅ Job ID existence checks
- ✅ Status validation for operations (e.g., only PENDING can be cancelled)
- ✅ Exception handling for invalid input

## Edge Cases Handled

- Empty queue operations
- Non-existent job ID lookups
- Invalid priority values
- Cancelled job re-processing prevention
- Duplicate search results
- Processing history display when empty

## Performance Characteristics

| Operation | Time Complexity | Space |
|-----------|-----------------|-------|
| Submit Job | O(log n) | O(1) |
| Get Next Job (peek) | O(1) | O(1) |
| Process Next Job | O(log n) | O(1) |
| Search by Name | O(n) | O(k) where k=results |
| Cancel Job | O(n) | O(1) |
| Get Job by ID | O(1) | O(1) |
| Display All Jobs | O(n log n) | O(n) |
| View History | O(n) | O(n) |

*n = total number of jobs in queue*

## Design Patterns Used

- **Service Layer Pattern**: Business logic separated in service classes
- **Data Access Object (DAO)**: JobStore provides uniform data access
- **Singleton Pattern**: QueueManager and JobProcessor instances in Main
- **Strategy Pattern**: Different processing strategies (complete vs fail)
- **Comparable Pattern**: Natural ordering for PriorityQueue

## Future Enhancements

- Persistent storage (database or JSON file)
- Concurrent processing of multiple jobs
- Job retry logic with backoff
- Scheduled job execution
- Web UI interface
- Docker containerization
- Job dependencies and workflows
- Performance metrics dashboard

## Author Notes

This project is designed as a learning tool for Java developers to understand:
- PriorityQueue and heap-based data structures
- HashMap for efficient lookups
- Comparable interface and natural ordering
- Java Streams for functional programming
- CLI application development
- Service-oriented architecture
- ANSI color codes for terminal styling

## License

Educational Use - Free to modify and distribute

## Questions & Support

For questions about DSA implementation or Java concepts, refer to the detailed comments in each class explaining:
- Why each data structure was chosen
- Time and space complexity analysis
- Design pattern rationale
- Edge case handling
