# CP9: Process & Thread Synchronization (`Sync`) - Concepts

## Overview
When multiple threads execute concurrently and access shared memory (global variables, heap objects, or data structures), the final outcome depends on the exact order in which their instructions interleave. Without coordination, concurrent updates corrupt shared state.

**Thread Synchronization** provides mechanisms to coordinate access to shared resources, enforce mutual exclusion, and order execution across **POSIX C (`pthread`)** and **Java (`java.util.concurrent`)**.

---

## 1. Core Synchronization Problems

### A. Race Conditions (`threads_without_sync.c`, `threads_without_sync2.c`)
* **What happens:** A **race condition** occurs when multiple threads read and modify shared data concurrently without synchronization, making the output non-deterministic.
* **Why `counter += 1` fails without a lock (`threads_without_sync2.c`):** At the CPU machine-instruction level, `counter += 1` is not a single atomic step—it compiles into three instructions:
  1. `LOAD` current `counter` from RAM into a CPU register.
  2. `ADD 1` inside the register.
  3. `STORE` the register back to RAM.
  If Thread 1 and Thread 2 both `LOAD` `counter = 50` before either executes `STORE`, both write `51` back, causing a **lost update**. Running two threads for `0xFFFFFFF` (`268,435,455`) iterations yields a corrupted total far below the true sum of `536,870,910`.

### B. The Critical Section Problem
A **Critical Section** is any code segment that accesses shared variables or resources. Any valid synchronization solution must satisfy three requirements:
1. **Mutual Exclusion:** Only one thread may execute inside the critical section at a time.
2. **Progress:** If no thread is in the critical section, selecting the next thread to enter cannot be postponed indefinitely.
3. **Bounded Waiting:** There is an upper limit on how many times other threads can enter their critical sections after a thread has requested entry.

---

## 2. POSIX C Synchronization Primitives (`src/pthread_sync/`)

### A. Mutex Locks (`thread_sync.c`, `thread_sync-2.c`)
* **Mechanism:** A **Mutex** (Mutual Exclusion lock, `pthread_mutex_t`) acts like a key to a room. A thread must acquire the lock before entering the critical section and release it upon leaving.
* **Lifecycle API:**
  * `pthread_mutex_init(&lock, NULL)`: Initializes the mutex.
  * `pthread_mutex_lock(&lock)`: Acquires the lock (blocks the calling thread if another thread already holds it).
  * `pthread_mutex_unlock(&lock)`: Releases the lock so another waiting thread can enter.
  * `pthread_mutex_destroy(&lock)`: Frees mutex resources after all threads join.
* **Result:** In `thread_sync-2.c`, both threads execute their `0xFFFFFFF` increments sequentially inside the mutex, guaranteeing the exact count `536,870,910`.

### B. Condition Variables (`multithread_Cond_var.c`)
* **Mechanism:** A **Condition Variable** (`pthread_cond_t`) allows threads to sleep efficiently until a specific logical state becomes true, rather than wasting CPU cycles busy-waiting (spinlocking).
* **How `pthread_cond_wait()` works:** It always pairs with a `pthread_mutex_t`. Calling `pthread_cond_wait(&cond1, &lock)` **atomically unlocks `lock` and puts the thread to sleep**. When another thread calls `pthread_cond_signal(&cond1)`, the sleeping thread wakes up and automatically re-acquires `lock` before continuing.

---

## 3. Java Synchronization Mechanisms (`src/java_sync/`)

### A. Intrinsic Monitors (`AppSynMonitor.java`)
* Every Java object has an associated intrinsic lock (monitor). Marking a method `public synchronized void increment()` ensures that only one thread can execute `increment()` on that object instance at any moment, guaranteeing `count == 2 * 0x6FFFFFF` (`234,881,022`).

### B. Counting / Binary Semaphores (`AppSynSemphore.java`, `AppSynSemphore1.java`)
* A **Semaphore** (`java.util.concurrent.Semaphore`) maintains a set of permits.
* Initializing `new Semaphore(1)` creates a **Binary Semaphore** (functionally equivalent to a mutex):
  * `mutex.acquire()`: Consumes 1 permit (blocks if permits == 0).
  * `mutex.release()`: Returns 1 permit, waking a waiting thread.
* *Note:* Unlike a mutex, a semaphore has no concept of thread ownership—any thread can call `release()`, making semaphores ideal for signaling as well as mutual exclusion.

### C. Explicit `ReentrantLock` (`ReentrantEx.java`)
* `ReentrantLock` provides explicit locking with advanced capabilities (fairness policies, timed lock attempts, interruptible lock acquisition).
* **Best Practice (`try / finally`):** Always place `lockObj.unlock()` inside a `finally` block so the lock is guaranteed to be released even if an exception occurs inside the critical section—preventing permanent deadlocks.

### D. Producer-Consumer Bounded Buffer (`ProducerConsumerDemo.java`)
* Solves the classic **Bounded-Buffer Synchronization Problem** (`capacity = 5`):
  * **Producer** checks `while (queue.size() == capacity) { wait(); }`—suspending itself when the buffer is full.
  * **Consumer** checks `while (queue.isEmpty()) { wait(); }`—suspending itself when the buffer is empty.
  * Using `while` instead of `if` protects against **spurious wakeups**, and `notifyAll()` wakes waiting peer threads whenever buffer state changes.

### E. Coarse-Grained Lock-Based vs. Lock-Free Synchronization (`LockbasedStack.java` vs. `LockFreeStack.java`)
* **Lock-Based Stack (`LockbasedStack.java`):** Protects `push()` and `pop()` with `synchronized` methods. Simple and safe, but threads contend for a single monitor lock and suffer OS context-switch overhead when blocked.
* **Lock-Free Stack (`LockFreeStack.java`):** Eliminates locks completely using hardware-backed atomic primitives:
  * `AtomicReference<StackNode<T>> headNode` and `AtomicInteger noOfOperations`.
  * **Compare-And-Swap (`CAS`):** `headNode.compareAndSet(currentHeadNode, newHead)` atomically updates `headNode` *only if* no other thread modified it in the meantime. If another thread changed `headNode`, the thread backs off briefly (`LockSupport.parkNanos(1)`) and retries the loop without ever blocking on an OS lock.
