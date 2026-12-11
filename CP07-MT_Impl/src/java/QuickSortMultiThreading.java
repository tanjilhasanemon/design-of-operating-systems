package quicksortmultithreading;


import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class QuickSortMultiThreading extends RecursiveTask<Integer> {

	int start, end;
	int[] arr;

	
	private int partition(int start, int end,int[] arr)
	{

		int i = start, j = end;

		// Decide random pivot
		int pivote = new Random().nextInt(j - i)+ i;

		// Swap the pivoted with end
		// element of array;
		int t = arr[j];
		arr[j] = arr[pivote];
		arr[pivote] = t;
		j--;

		// Start partitioning
		while (i <= j) {

			if (arr[i] <= arr[end]) {
				i++;
				continue;
			}

			if (arr[j] >= arr[end]) {
				j--;
				continue;
			}

			t = arr[j];
			arr[j] = arr[i];
			arr[i] = t;
			j--;
			i++;
		}

		// Swap pivoted to its
		// correct position
		t = arr[j + 1];
		arr[j + 1] = arr[end];
		arr[end] = t;
		return j + 1;
	}

	// Function to implement
	// QuickSortMultiThreading method
	public QuickSortMultiThreading(int start,int end,int[] arr)
	{
		this.arr = arr;
		this.start = start;
		this.end = end;
	}

	@Override
	protected Integer compute()
	{
		// Base case
		if (start >= end)
			return null;

		// Find partition
		int p = partition(start, end, arr);

		// Divide array
		QuickSortMultiThreading left = new QuickSortMultiThreading(start,p - 1,arr);

		QuickSortMultiThreading right = new QuickSortMultiThreading(p + 1,end,arr);

		
		left.fork();
		right.fork();

		
		left.join();
                right.join();

		// We don't want anything as return
		return null;
	}

	// Driver Code
	public static void main(String args[])
	{
	Random rd = new Random(); // creating Random object
        int[] arr = new int[20];
        for (int i = 0; i < arr.length; i++) {
            
         arr[i] = rd.nextInt()%1000; // storing random integers<1000 in an array 
        
         System.out.print(arr[i] + " ");} // printing each array element
		//int[] arr = { 54, 64, 95, 82, 12, 32, 63,87,32,79,98 };

		// Forkjoin ThreadPool to keep
		// thread creation as per resources
		ForkJoinPool pool = ForkJoinPool.commonPool();

		// Start the first thread in fork
		// join pool for range 0, n-1
		pool.invoke(new QuickSortMultiThreading(0, arr.length - 1, arr));

		// Print shorted elements
                System.out.print("\n");
		for (int i = 0; i <=arr.length - 1; i++)
			System.out.print(arr[i] + " ");
	}
}