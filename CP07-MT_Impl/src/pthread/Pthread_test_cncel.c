#include <stdio.h>
#include <pthread.h>
#include <unistd.h> // For usleep

void *cancellable_thread_function(void *arg) {
    // Set cancelability state to PTHREAD_CANCEL_ENABLE (default)
    // Set cancelability type to PTHREAD_CANCEL_DEFERRED (default)

    printf("Thread started. Entering a loop with cancellation points.\n");
	int i;
    for (i = 0; i < 10; ++i) {
        printf("Thread iteration %d...\n", i);
        usleep(200000); // Simulate some work

        // This is a cancellation point. If a cancellation request is pending,
        // the thread will terminate here.
        pthread_testcancel();

        printf("Thread continued after cancellation point.\n");
    }

    printf("Thread completed normally.\n");
    return NULL;
}

int main() {
    pthread_t tid;

    // Create the cancellable thread
    if (pthread_create(&tid, NULL, cancellable_thread_function, NULL) != 0) {
        perror("pthread_create failed");
        return 1;
    }

    // Give the thread some time to start
    usleep(1500000); // 1.5 seconds

    printf("Main thread requesting cancellation of the other thread.\n");
    // Send a cancellation request to the thread
    if (pthread_cancel(tid) != 0) {
        perror("pthread_cancel failed");
        return 1;
    }

    // Wait for the cancelled thread to terminate
    if (pthread_join(tid, NULL) != 0) {
        perror("pthread_join failed");
        return 1;
    }

    printf("Main thread: The cancellable thread has been cancelled and joined.\n");
    return 0;
}