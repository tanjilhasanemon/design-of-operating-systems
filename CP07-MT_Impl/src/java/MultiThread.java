package multithread;


import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Callable;
class FindMaxTask implements Callable<Integer> {
private int[] data;
private int start;
private int end;
FindMaxTask(int[] data, int start, int end) {
this.data = data;
this.start = start;
this.end = end;
}
public Integer call() {
int max = Integer.MIN_VALUE;
for (int i = start; i < end; i++) {
if (data[i] > max) max = data[i];
}
return max;
}
}

class ReturnFromThread {
    public int max(int[] data) throws InterruptedException, ExecutionException {
	
if (data.length == 1) {
return data[0];
} else if (data.length == 0) {
throw new IllegalArgumentException();
}
// split the job into 2 pieces
FindMaxTask task1 = new FindMaxTask(data, 0, data.length/2);
FindMaxTask task2 = new FindMaxTask(data, data.length/2, data.length);
// spawn 2 threads
ExecutorService service = Executors.newFixedThreadPool(2);
Future<Integer> future1 = service.submit(task1);
Future<Integer> future2 = service.submit(task2);
return Math.max(future1.get(), future2.get());
}
}
public class MultiThread{
public static void main(String[] args) throws InterruptedException, ExecutionException{
    Random rd = new Random(); // creating Random object
        int[] arr = new int[0x64];
        for (int i = 0; i < arr.length; i++) {
            
         arr[i] = rd.nextInt()%1000; // storing random integers<1000 in an array 
        
         System.out.print(arr[i] + " ");}
//int [] data={10,5,23,5,43,21,93,78,987,8796};
ReturnFromThread multiThread=  new ReturnFromThread();
System.out.print("\nMax= " +multiThread.max(arr)+ "\n");
}
    }