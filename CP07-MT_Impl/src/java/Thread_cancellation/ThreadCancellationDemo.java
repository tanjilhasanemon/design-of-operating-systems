package taskcancellationdemo;

import java.util.concurrent.*;

public class TaskCancellationDemo {

    public static void main(String[] args) throws InterruptedException {
        ExecutorService executor = Executors.newSingleThreadExecutor();

        // 1. Submit a long-running task and get a Future object
        Future<?> future = executor.submit(() -> {
            try {
                // Simulate a long-running task with interrupt checks
                for (int i = 0; i < 5; i++) {
                    if (Thread.currentThread().isInterrupted()) {
                        System.out.println("Task detected interrupt. Shutting down gracefully.");
                        return; // Exit the task
                    }
                    System.out.println("Task running... Iteration: " + i);
                    Thread.sleep(1000); // Blocking call that throws InterruptedException
                }
            } catch (InterruptedException e) {
                System.out.println("Task caught InterruptedException. Cleaning up and exiting.");
                // Best practice: Re-interrupt the current thread if needed by callers further up the stack
                Thread.currentThread().interrupt(); 
            }
        });

        // The main thread waits for a bit, then decides to cancel
        Thread.sleep(2500); 
        
        // 2. Cancel the task
        // cancel(true) sends an interrupt signal to the thread if it is running
        boolean cancelled = future.cancel(true);
        System.out.println("\nMain thread requested cancellation. Was task cancelled? " + cancelled);

        executor.shutdown();
    }
}