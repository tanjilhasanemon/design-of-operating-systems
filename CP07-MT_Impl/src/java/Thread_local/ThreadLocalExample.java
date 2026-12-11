package threadlocalexample;
import java.util.Random;

public class ThreadLocalExample {

    // Declare a ThreadLocal variable to store a unique ID for each thread
    private static final ThreadLocal<Integer> threadId = ThreadLocal.withInitial(() -> new Random().nextInt(1000));

    public static void main(String[] args) {
        // Create and start multiple threads
        for (int i = 0; i < 3; i++) {
            Thread thread = new Thread(new WorkerTask(), "WorkerThread-" + i);
            thread.start();
        }
    }

    static class WorkerTask implements Runnable {
        @Override
        public void run() {
            // Get the thread-local ID
            int id = threadId.get();
            System.out.println(Thread.currentThread().getName() + " - Initial ID: " + id);

            // Simulate some work
            try {
                Thread.sleep(new Random().nextInt(500));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Modify the thread-local ID
            threadId.set(id * 2);
            System.out.println(Thread.currentThread().getName() + " - Modified ID: " + threadId.get());

            // Remove the thread-local value (optional, but good practice for resource cleanup)
            threadId.remove();
            System.out.println(Thread.currentThread().getName() + " - ID after removal: " + threadId.get()); // Will get the initial value again
        }
    }
}