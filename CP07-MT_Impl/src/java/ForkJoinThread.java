package forkjointhread;

//import static java.lang.Byte.SIZE;
import java.util.concurrent.*;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;

public class SumTask extends RecursiveTask<Integer>
{
static final int THRESHOLD = 25;
private int begin;
private int end;
private int[] array;
public SumTask(int begin, int end, int[] array) {
this.begin = begin;
this.end = end;
this.array = array;
}
@Override
protected Integer compute() {
if (end - begin < THRESHOLD) {
int sum = 0;
for (int i = begin; i <= end; i++)
sum += array[i];
return sum;
}
else {
int mid = (begin + end) / 2;
SumTask leftTask = new SumTask(begin, mid, array);
SumTask rightTask = new SumTask(mid + 1, end, array);
leftTask.fork();
rightTask.fork();
return rightTask.join() + leftTask.join();
}
}
}
public class ForkJoinThread {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        ForkJoinPool pool = new ForkJoinPool();
        Random rd = new Random(); // creating Random object
        int[] array = new int[0x64];
        for (int i = 0; i < array.length; i++) {
            
         array[i] = rd.nextInt()%1000; // storing random integers<1000 in an array 
        if(array[i]<0)
            array[i]=-array[i];
         System.out.print(array[i] + " ");}
// array contains the integers to be summed

//int [] array={10,5,23,5,43,21,93,78,97,55,4,65,6745};
SumTask task = new SumTask(0, array.length-1, array);
int sum = pool.invoke(task);
System.out.print("\nSum = " + sum + "\n");
System.out.print("Average = " + (double)sum/array.length + "\n");
    }
    
}