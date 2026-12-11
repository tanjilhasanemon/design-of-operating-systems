import threading
import sys

# Global variable to store the sum, accessible by all threads
thread_sum = 0
# A lock to ensure thread-safe updates to thread_sum
#sum_lock = threading.Lock()

def calculate_sum(n):
    """
    Calculates the sum of numbers from 1 to n and updates the global sum.
    """
    global thread_sum
    #current_thread_sum = 0
    for i in range(1, n + 1):
        thread_sum += i
       # current_thread_sum += i
    
    # Acquire lock before updating the shared resource
    #with sum_lock:
        #thread_sum += current_thread_sum

if __name__ == "__main__":
    if len(sys.argv) != 2:
        print("Usage: python your_script_name.py <number_n>")
        sys.exit(1)

    try:
        n_value = int(sys.argv[1])
    except ValueError:
        print("Error: Please provide an integer for 'n'.")
        sys.exit(1)

    # Create a new thread to calculate the sum
    child_thread = threading.Thread(target=calculate_sum, args=(n_value,))

    # Start the child thread
    child_thread.start()

    # Wait for the child thread to complete
    child_thread.join()

    print(f"The sum of numbers from 1 to {n_value} is: {thread_sum}")