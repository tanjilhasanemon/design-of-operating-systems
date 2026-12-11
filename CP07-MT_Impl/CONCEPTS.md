# CP7: Multithreaded Programming Implementation (`MT_Impl`) - Concepts

## Overview
A **thread** is the basic unit of CPU utilization within a process. Unlike separate processes created with `fork()` (which get isolated memory spaces), threads belonging to the same process share:
* **Code section** (program instructions)
* **Data section** (global and static variables)
* **Heap memory & OS resources** (open files, signals)

Each thread maintains its own private:
* **Thread ID (TID)**
* **Program Counter (PC)**
* **Register set**
* **Call Stack** (local variables and function call frames)

This module implements multithreading patterns across **POSIX C (`pthread`)**, **Windows Win32 API**, **Java (`java.util.concurrent`)**, and **Python (`threading`)**.

---

## 1. POSIX Threads (`src/pthread/`)

### A. Shared-Memory Summation (`Pthread-summation.c`)
* **Global Data Sharing:** `int sum` is declared globally, so the worker thread (`runner`) writes directly into `sum`, and the main thread reads the updated value immediately after `pthread_join()`.
* **Lifecycle API:**
  * `pthread_attr_init(&attr)`: Initializes default thread scheduling and stack attributes.
  * `pthread_create(&tid, &attr, runner, argv[1])`: Spawns a new thread executing `runner(argv[1])`.
  * `pthread_join(tid, NULL)`: Suspends the main thread until thread `tid` calls `pthread_exit(0)`.

### B. Deferred Thread Cancellation (`Pthread_test_cncel.c`)
* **Asynchronous vs. Deferred Cancellation:**
  * *Asynchronous cancellation* terminates a target thread immediately, risking unclosed files or corrupted shared data.
  * *Deferred cancellation* (the POSIX default: `PTHREAD_CANCEL_ENABLE` + `PTHREAD_CANCEL_DEFERRED`) sets a pending cancellation flag when `pthread_cancel(tid)` is called, allowing the worker thread to continue until it hits a safe **cancellation point** (`pthread_testcancel()` or blocking calls like `usleep()`).

---

## 2. Windows Win32 Threads (`src/windows/summation.c`)
* **`CreateThread()`:** Allocates a new kernel-scheduled thread inside the calling process's virtual address space, passing `&Param` (`LPVOID`) to `DWORD WINAPI Summation(LPVOID Param)`.
* **Shared Global State:** `DWORD Sum` is shared across threads in the process.
* **Synchronization & Cleanup:**
  * `WaitForSingleObject(ThreadHandle, INFINITE)` blocks the main thread until the worker thread handle transitions to the signaled (terminated) state.
  * `CloseHandle(ThreadHandle)` releases the kernel object reference so no handle leak occurs.

---

## 3. Java Multithreading & Concurrency (`src/java/`)

### A. Basic Runnable vs. Callable & Executor Pools
* **`Driver.java` (`Runnable`):** Passes a shared mutable wrapper object (`Sum sumObject`) into a `Runnable` (`Summation`), starts a raw `Thread`, and waits via `thrd.join()`.
* **`DriverExecutor.java` (`Callable<Integer>` & `Future<Integer>`):** Uses `Executors.newSingleThreadExecutor()` to decouple task submission from thread creation. `Callable.call()` returns a computed `Integer`, retrieved synchronously via `result.get()`.
* **`MultiThread.java` (Parallel Array Max):** Splits a 100-element (`0x64`) random array into two halves (`[0, n/2)` and `[n/2, n)`), submits two `FindMaxTask` (`Callable<Integer>`) tasks to `Executors.newFixedThreadPool(2)`, and combines results via `Math.max(future1.get(), future2.get())`.

### B. Divide-and-Conquer with `ForkJoinPool` (`RecursiveTask`)
* **`ForkJoinThread.java` (`SumTask`):** Recursively splits an array of 100 integers until subarrays are smaller than `THRESHOLD = 25`. Subtasks are forked asynchronously (`leftTask.fork()`, `rightTask.fork()`) and joined (`rightTask.join() + leftTask.join()`), leveraging Java's **work-stealing** thread pool.
* **`QuickSortMultiThreading.java`:** Implements parallel in-place QuickSort using randomized pivot partitioning and recursive `fork()` / `join()` calls on `ForkJoinPool.commonPool()`.

### C. Cooperative Thread Cancellation (`Thread_cancellation/`)
* **`ThreadCancellationDemo.java` (`Future.cancel(true)`):** Submits a task to an `ExecutorService` and calls `future.cancel(true)` after `2.5s`. This sets the thread's interrupt status, causing blocking `Thread.sleep(1000)` to throw `InterruptedException` and exit cleanly.
* **`DeferredCancellationExample.java` (`AtomicBoolean` Flag):** Uses a thread-safe `AtomicBoolean cancelFlag` polled inside `while (!cancelFlag.get())`. This guarantees the worker finishes its current unit of work and executes its `finally` cleanup block before terminating.

### D. Thread-Local Storage (`Thread_local/`)
* **`ThreadLocalDemo.java` & `ThreadLocalExample.java`:** `ThreadLocal<T>` gives every thread its own independent, isolated copy of a variable (`threadId.get()`, `threadId.set()`, `threadId.remove()`). Even though all threads access the same static `ThreadLocal` reference, modifications in `WorkerThread-0` never affect `WorkerThread-1` or `WorkerThread-2`.

---

## 4. Python Multithreading (`src/python/`)
* **`multithread1.py`:** Runs two `threading.Thread` workers (`print_square` and `print_cube`) concurrently and synchronizes completion with `.join()`.
* **`multithread2.py`:** Prints `threading.current_thread().name` alongside `os.getpid()` inside `t1`, `t2`, and `MainThread`—proving empirically that **all threads within a process share the exact same Process ID (PID)**.
* **`Summation.py`:** Demonstrates updating a global variable (`thread_sum`) from a child thread and highlights why a `threading.Lock()` (mutex) is required when multiple threads concurrently mutate shared state.
