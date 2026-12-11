# CP7: Multithreaded Programming Implementation (`MT_Impl`) - Run Guide

This guide provides step-by-step compilation and execution instructions for all POSIX C, Windows C, Java, and Python multithreading programs across Linux (Ubuntu VM) and Windows.

---

## 1. POSIX Pthreads in C (Linux / Ubuntu VM)

Navigate to `src/pthread/`:

```bash
cd src/pthread
```

### Quick Start Commands
```bash
# 1. Pthread Summation (pass upper bound N as command-line argument)
# Note: Replace the Unicode '∖n' in printf on line 18 with '\n' if you want a clean newline
gcc Pthread-summation.c -lpthread -o pthread_sum
./pthread_sum 10

# 2. Pthread Deferred Cancellation
gcc Pthread_test_cncel.c -lpthread -o pthread_cancel
./pthread_cancel
```

### Line-by-Line Breakdown
* `gcc <file.c> -lpthread -o <binary>`: Compiles the C file and links the POSIX Threads library (`libpthread`).
* `./pthread_sum 10`: Passes `"10"` as `argv[1]` to `runner()`, computing $\sum_{i=1}^{10} i = 55$.
* `./pthread_cancel`: Spawns a worker thread sleeping `200ms` per iteration; after `1.5s`, `main()` invokes `pthread_cancel(tid)` and terminates the worker at `pthread_testcancel()`.

---

## 2. Windows Win32 Threads in C (Windows OS)

Navigate to `src/windows/`:

```cmd
cd src\windows
```

### Quick Start Commands
> **Syntax Note:** Line 1 of the original faculty file `summation.c` starts with `/#include <windows.h>`. Remove the leading `/` so it reads `#include <windows.h>` before compiling.

```cmd
# Compile using MinGW GCC on Windows:
gcc summation.c -o summation.exe

# Run with an integer upper bound argument:
summation.exe 10
```

### Line-by-Line Breakdown
* `gcc summation.c -o summation.exe`: Compiles the Win32 API `CreateThread` program into a native Windows executable.
* `summation.exe 10`: Passes `10` as `argv[1]`, computing the summation in a Windows worker thread and waiting via `WaitForSingleObject()`.

---

## 3. Java Multithreading & Concurrency (Linux & Windows)

Navigate to `src/java/`:

```bash
cd src/java
```

> **Java Package & Class Notes:**
> * `Driver.java` has no `package` declaration and takes `args[0]`.
> * `DriverExecutor.java`, `MultiThread.java`, `ForkJoinThread.java`, and `QuickSortMultiThreading.java` declare `package` names (`driver`, `multithread`, `forkjointhread`, `quicksortmultithreading`), so compile with `javac -d .`.
> * In `ForkJoinThread.java`, `SumTask` is declared `public` inside `ForkJoinThread.java`; remove `public` from `class SumTask` (making it package-private) before running `javac -d . ForkJoinThread.java`.
> * In `Thread_cancellation/ThreadCancellationDemo.java`, the public class is named `TaskCancellationDemo` (rename file to `TaskCancellationDemo.java` or remove `public` before compiling).
> * In `Thread_local/ThreadLocalDemo.java`, add `System.out.println("value = " + gfg_local.get()); } }` at the end of the file to close `main` and the class.

### Quick Start Commands
```bash
# 1. Basic Runnable Thread (pass integer argument)
javac Driver.java
java Driver 10

# 2. SingleThreadExecutor + Callable + Future (pass integer argument)
javac -d . DriverExecutor.java
java driver.DriverExecutor 10

# 3. Parallel Array Max with FixedThreadPool(2)
javac -d . MultiThread.java
java multithread.MultiThread

# 4. ForkJoinPool Parallel Array Sum & Average
javac -d . ForkJoinThread.java
java forkjointhread.ForkJoinThread

# 5. ForkJoinPool Parallel QuickSort
javac -d . QuickSortMultiThreading.java
java quicksortmultithreading.QuickSortMultiThreading

# 6. Thread Cancellation (Deferred AtomicBoolean & Future.cancel)
javac -d . Thread_cancellation/DeferredCancellationExample.java
java deferredcancellationexample.DeferredCancellationExample

javac -d . Thread_cancellation/ThreadCancellationDemo.java
java taskcancellationdemo.TaskCancellationDemo

# 7. ThreadLocal Isolation Examples
javac -d . Thread_local/ThreadLocalExample.java
java threadlocalexample.ThreadLocalExample

javac -d . Thread_local/ThreadLocalDemo.java
java threadlocaldemo.ThreadLocalDemo
```

---

## 4. Python Multithreading Scripts (Linux & Windows)

Navigate to `src/python/`:

```bash
cd src/python
```

### Quick Start Commands
```bash
# 1. Concurrent Square & Cube Threads
python3 multithread1.py

# 2. Thread Names & Shared Process ID (PID) Verification
python3 multithread2.py

# 3. Multithreaded Summation (pass integer N as CLI argument)
python3 Summation.py 10
```
*(On Windows, use `python` instead of `python3` if `python3` is not aliased.)*
