# CP8: CPU & Thread Scheduling (`SCH`) - Run Guide

This guide covers compiling and running the Java CPU scheduling simulators and the C/Java thread scheduling programs across Linux (Ubuntu VM) and Windows.

---

## 1. Running the Java CPU Scheduling Simulators

Navigate to `src/cpu_scheduling_java/`:

```bash
cd src/cpu_scheduling_java
```

> **Java Package Note:** `FCFS.java`, `SJFSimulator.java`, and `PriorityScheduler.java` declare `package` statements at the top (`fcfs`, `sjfsimulator`, `priorityscheduler`), whereas `RRSimulator.java` uses the default package. Compiling with `javac -d . *.java` automatically generates the matching package folders.

### Quick Start Commands
```bash
# 1. Compile all simulators into their package directories
javac -d . *.java

# 2. Run First-Come, First-Served (Interactive input)
java fcfs.FCFS

# 3. Run Shortest Job First (Pre-configured 4-process dataset)
java sjfsimulator.SJFSimulator

# 4. Run Priority Scheduler (Interactive input)
java priorityscheduler.PriorityScheduler

# 5. Run Round Robin Simulator (Interactive input: Quantum + Processes)
java RRSimulator
```

### Line-by-Line Breakdown
* `javac -d . *.java`: Compiles every `.java` file and outputs `.class` bytecode into subdirectories matching each file's `package` declaration inside the current folder (`.`).
* `java fcfs.FCFS`: Launches the JVM and executes the `FCFS` main class inside package `fcfs`.
* `java RRSimulator`: Executes `RRSimulator` directly from the current folder since it has no package statement.

### Sample Interactive Input (for `RRSimulator`)
```text
Enter Time Quantum: 2
Enter number of processes: 3
P1 Arrival & Burst: 0 5
P2 Arrival & Burst: 1 3
P3 Arrival & Burst: 2 1
```

---

## 2. Running Thread Scheduling Programs

Navigate to `src/thread_scheduling/`:

```bash
cd src/thread_scheduling
```

### A. Java Thread Priority (`ThreadScheduling.java`)
`ThreadScheduling.java` declares `package app3;` and `public class App3` (rename to `App3.java` or remove `public` if your compiler enforces filename matching):

```bash
javac -d . ThreadScheduling.java
java app3.App3
```

### B. POSIX Pthread Scheduling Scope & Real-Time Policy (Linux / Ubuntu VM)
Compile the C programs with `-lpthread` to link the POSIX Threads library:

```bash
# 1. Contention Scope (PCS vs. SCS)
gcc pthread_scope_scheduling.c -lpthread -o pthread_scope
./pthread_scope

# 2. Real-Time Scheduling Policy (SCHED_OTHER / SCHED_RR / SCHED_FIFO)
# Note: In realtime_schedular.c, replace Unicode '∖n' with standard '\n' for clean newlines
gcc realtime_schedular.c -lpthread -o realtime_schedular
./realtime_schedular
```

### Line-by-Line Breakdown
* `gcc <file.c> -lpthread -o <binary>`: Compiles the C source file and links `libpthread` for POSIX thread attributes and scheduling APIs.
* `./realtime_schedular`: Prints the default thread policy (`SCHED_OTHER`), attempts to set `SCHED_RR`, spawns 6 threads, and joins them. *(Note: Changing policy to `SCHED_RR` or `SCHED_FIFO` on Linux requires root privileges via `sudo ./realtime_schedular` plus `pthread_attr_setinheritsched(&attr, PTHREAD_EXPLICIT_SCHED)`.)*
