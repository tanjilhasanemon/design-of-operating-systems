# CP8: CPU & Thread Scheduling (`SCH`) - Concepts

## Overview
In a multiprogrammed operating system, multiple processes and threads compete for CPU execution time. **CPU Scheduling** is the mechanism by which the OS scheduler selects which ready process or thread runs next on a CPU core—maximizing CPU utilization, throughput, and responsiveness while minimizing waiting and turnaround times.

This module covers two major areas:
1. **Classic CPU Scheduling Algorithms (Simulated in Java):** First-Come, First-Served (FCFS), Shortest Job First (SJF), Priority Scheduling, and Round Robin (RR).
2. **OS & Real-Time Thread Scheduling (Java & POSIX Pthreads):** Thread priority hints, contention scope (PCS vs. SCS), and POSIX real-time scheduling policies (`SCHED_OTHER`, `SCHED_RR`, `SCHED_FIFO`).

---

## 1. Key Scheduling Metrics & Formulas
Operating systems evaluate scheduling algorithms using four core time metrics for each process:
* **Arrival Time ($AT$):** The exact time a process enters the Ready Queue.
* **Burst Time ($BT$):** The total CPU execution time required by the process.
* **Completion Time ($CT$):** The exact time at which the process finishes execution.
* **Turnaround Time ($TAT$):** Total elapsed time from arrival to completion:
  $$TAT = CT - AT$$
* **Waiting Time ($WT$):** Total time a process spends waiting in the Ready Queue:
  $$WT = TAT - BT$$
* **Response Time ($RT$):** Time from arrival until the CPU runs the process for the *first* time:
  $$RT = \text{First Execution Time} - AT$$

---

## 2. CPU Scheduling Algorithms (`src/cpu_scheduling_java/`)

### A. First-Come, First-Served (`FCFS.java`)
* **How it works:** Non-preemptive FIFO algorithm that sorts processes by `arrivalTime` and executes them strictly in arrival order. If the CPU is idle when the next process arrives later (`arrivalTime[i] > completionTime[i - 1]`), the CPU waits until `arrivalTime[i]`.
* **Trade-offs:** Simple to implement, but suffers from the **Convoy Effect**—short processes get stuck waiting behind one long CPU-bound process, inflating average waiting time.

### B. Shortest Job First (`SJFSimulator.java`)
* **How it works:** Non-preemptive algorithm that collects all arrived processes (`arrivalTime <= currentTime`) into a `readyQueue`, sorts them by shortest `burstTime`, and executes the shortest job to completion.
* **Trade-offs:** Provably optimal for minimizing average waiting time among non-preemptive schedulers, but requires knowing burst lengths in advance and can cause **starvation** for long processes if short jobs arrive continuously.

### C. Priority Scheduling (`PriorityScheduler.java`)
* **How it works:** Assigns an integer priority to each process (in this implementation, a **lower number = higher priority**, e.g., Priority `1` executes before Priority `3`). Processes are sorted in ascending priority order and run sequentially.
* **Trade-offs:** High-priority system tasks execute immediately, but low-priority processes risk indefinite **starvation** (resolved in real OS kernels using **aging**, which gradually increases the priority of waiting tasks).

### D. Round Robin (`RRSimulator.java`)
* **How it works:** Preemptive time-sharing algorithm built for interactive systems. Every ready process receives a fixed CPU slice called a **Time Quantum ($q$)** (`executeTime = Math.min(p.remainingTime, quantum)`):
  * If `remainingTime > 0` after the slice, the process is preempted and appended back to the tail of `readyQueue`.
  * Tracks **Response Time ($RT$)** on each process's very first CPU dispatch (`!p.isStarted`).
* **Trade-offs:** Guarantees fair CPU sharing and low response time without starvation, though overly small quantums increase context-switch overhead.

---

## 3. Thread Scheduling (`src/thread_scheduling/`)

### A. Java Thread Priority (`ThreadScheduling.java`)
* Java threads can specify scheduling priority hints between `Thread.MIN_PRIORITY` (1) and `Thread.MAX_PRIORITY` (10) via `setPriority()`.
* Here, `t1` is given priority `9` and `t2` is given priority `1`. Because modern JVMs map Java threads directly onto native OS kernel threads (One-to-One model), actual interleaving still depends on the underlying OS kernel scheduler.

### B. POSIX Contention Scope (`pthread_scope_scheduling.c`)
* **`PTHREAD_SCOPE_PROCESS` (PCS):** Process-Contention Scope—user-level threads compete for CPU time among threads belonging to the *same* process (Many-to-One / Many-to-Many threading models).
* **`PTHREAD_SCOPE_SYSTEM` (SCS):** System-Contention Scope—each thread is bound directly to a kernel thread and competes globally across *all* processes on the machine (used by Linux and Windows).

### C. POSIX Real-Time Scheduling Policies (`realtime_schedular.c`)
POSIX defines three scheduling policies queried/configured via `pthread_attr_getschedpolicy()` and `pthread_attr_setschedpolicy()`:
* **`SCHED_OTHER`:** Standard Linux time-sharing scheduler (CFS — Completely Fair Scheduler).
* **`SCHED_FIFO`:** Real-time First-In, First-Out; the running thread holds the CPU until it terminates, blocks, or explicitly yields.
* **`SCHED_RR`:** Real-time Round-Robin; identical to `SCHED_FIFO` except threads at the same priority level share CPU time in fixed time slices.
