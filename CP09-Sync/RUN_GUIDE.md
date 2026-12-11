# CP9: Process & Thread Synchronization (`Sync`) - Run Guide

This guide provides step-by-step instructions to compile and run all POSIX C and Java synchronization programs across Linux (Ubuntu VM) and Windows.

---

## 1. Running POSIX Pthread Synchronization Programs (Linux / Ubuntu VM)

Navigate to `src/pthread_sync/`:

```bash
cd src/pthread_sync
```

### Quick Start Commands
```bash
# 1. Race Condition Demos (Without Synchronization)
gcc threads_without_sync.c -lpthread -o no_sync1
./no_sync1

gcc threads_without_sync2.c -lpthread -o no_sync2
./no_sync2

# 2. Mutex-Synchronized Versions (Deterministic Output)
gcc thread_sync.c -lpthread -o sync1
./sync1

gcc thread_sync-2.c -lpthread -o sync2
./sync2

# 3. Condition Variable (wait / signal) Demo
gcc multithread_Cond_var.c -lpthread -o cond_var
./cond_var
```

### Line-by-Line Breakdown
* `gcc <file.c> -lpthread -o <binary>`: Compiles the C program and links the POSIX Threads library (`libpthread`).
* `./no_sync2` vs. `./sync2`: Both run `2` threads incrementing `counter` `0xFFFFFFF` (`268,435,455`) times each:
  * `./no_sync2` outputs an inconsistent, smaller number due to lost updates.
  * `./sync2` outputs the exact expected sum: `536870910`.
* `./cond_var`: Thread 1 acquires `lock`, sets `done = 2`, and sleeps on `pthread_cond_wait(&cond1, &lock)`. After 5 seconds, Thread 2 runs, signals `cond1`, and wakes Thread 1.
* *(Compiler Tip: If using GCC 14+ with strict C23 prototypes, change `void* trythis()` / `void* try()` to `void* trythis(void* arg)` / `void* try(void* arg)` if needed.)*

---

## 2. Running Java Synchronization Programs (Linux & Windows)

Navigate to `src/java_sync/`:

```bash
cd src/java_sync
```

> **Important Class & Filename Notes:**
> Every Java file in this directory declares a `package` statement at the top, so always compile with `javac -d .` to generate the matching package folders:
> * `AppSynMonitor.java` -> `package appsynmonitor;` -> `public class AppSynMonitor`
> * `AppSynSemphore.java` -> `package appsynsemaphore;` -> `public class AppSynSemaphore` *(note spelling in class name)*
> * `AppSynSemphore1.java` -> `package appsynsemaphore1;` -> `public class AppSynSemaphore1`
> * `ReentrantEx.java` -> `package reentratex;` -> `public class ReentratEx` *(rename file to `ReentratEx.java` or remove `public` if `javac` complains about filename vs. class name)*
> * `ProducerConsumerDemo.java` -> `package producerconsumerdemo;` -> `public class ProducerConsumerDemo`
> * `LockbasedStack.java` -> `package lockbasedstack;` -> `class LockbasedStack`
> * `LockFreeStack.java` -> `package gfg1;` -> `class GFG1`

### Quick Start Commands
```bash
# 1. Intrinsic Monitor Lock (synchronized)
javac -d . AppSynMonitor.java
java appsynmonitor.AppSynMonitor

# 2. Binary Semaphore Mutual Exclusion
javac -d . AppSynSemphore.java
java appsynsemaphore.AppSynSemaphore

javac -d . AppSynSemphore1.java
java appsynsemaphore1.AppSynSemaphore1

# 3. ReentrantLock Demo
# (If javac enforces filename matching, copy ReentrantEx.java to ReentratEx.java first)
cp ReentrantEx.java ReentratEx.java
javac -d . ReentratEx.java
java reentratex.ReentratEx

# 4. Bounded-Buffer Producer-Consumer (wait / notifyAll)
javac -d . ProducerConsumerDemo.java
java producerconsumerdemo.ProducerConsumerDemo

# 5. Lock-Based Stack vs. Lock-Free CAS Stack Throughput Comparison (500ms benchmark)
javac -d . LockbasedStack.java
java lockbasedstack.LockbasedStack

javac -d . LockFreeStack.java
java gfg1.GFG1
```

### Line-by-Line Breakdown
* `javac -d . <File.java>`: Compiles the source file and places `.class` bytecode into a subdirectory matching its `package` declaration inside the current directory (`.`).
* `java lockbasedstack.LockbasedStack` & `java gfg1.GFG1`: Each spawns 2 daemon push threads and 2 daemon pop threads for `500 ms` (`Thread.sleep(500)`), then prints total operations completed so you can directly compare lock-based vs. lock-free CAS throughput.
