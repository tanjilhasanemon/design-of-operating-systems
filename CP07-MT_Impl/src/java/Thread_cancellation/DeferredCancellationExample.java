package deferredcancellationexample;

import java.util.concurrent.atomic.AtomicBoolean;

public class DeferredCancellationExample {

    public static void main(String[] args) throws InterruptedException {
        AtomicBoolean cancelFlag = new AtomicBoolean(false);
        WorkerThread worker = new WorkerThread(cancelFlag);
        Thread workerThread = new Thread(worker);

        workerThread.start();

        // Let the worker thread run for some time
        Thread.sleep(3000);

        // Request cancellation
        System.out.println("Main thread requesting worker thread cancellation.");
        cancelFlag.set(true);

        // Wait for the worker thread to finish
        workerThread.join();
        System.out.println("Worker thread has terminated.");
    }
}

class WorkerThread implements Runnable {
    private final AtomicBoolean cancelFlag;

    public WorkerThread(AtomicBoolean cancelFlag) {
        this.cancelFlag = cancelFlag;
    }

    @Override
    public void run() {
        System.out.println("Worker thread started.");
        try {
            while (!cancelFlag.get()) {
                // Perform some work
                System.out.println("Worker thread performing work...");
                Thread.sleep(500); // Simulate work and introduce a cancellation point
            }
            System.out.println("Worker thread detected cancellation request and is terminating gracefully.");
        } catch (InterruptedException e) {
            System.out.println("Worker thread interrupted during sleep, terminating.");
            Thread.currentThread().interrupt(); // Restore the interrupted status
        } finally {
            // Clean up resources if necessary
            System.out.println("Worker thread cleanup complete.");
        }
    }
}