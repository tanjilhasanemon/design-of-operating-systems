package appsynsemaphore1;



import java.util.concurrent.Semaphore;
import java.util.logging.Level;
import java.util.logging.Logger;
public class AppSynSemaphore1 {

    private int count=0;
   Semaphore mutex;
   	AppSynSemaphore1(){
        mutex=new Semaphore(1);
    }
        
    public static void main(String[] args) throws InterruptedException {
    AppSynSemaphore1 app=new AppSynSemaphore1();
   app.doWork();
    }
    public void doWork()throws InterruptedException{
    	Thread t1 = new Thread(new Runnable(){
            public void run(){
                for (int i=0;i<0x6FFFFFF;i++){
                    //count++;
                   
                    try {
                        mutex.acquire();
                        ++count;
                        mutex.release();
                        } catch (InterruptedException ex) {
                        Logger.getLogger(AppSynSemaphore1.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            }
        });
    		Thread t2=new Thread(new Runnable(){
    		public void run(){
    			for (int i=0;i<0x6FFFFFF;i++){
    		//count++;
                    try {
                        mutex.acquire();
                        ++count;
                        mutex.release();
                            } catch (InterruptedException ex) {
                        Logger.getLogger(AppSynSemaphore1.class.getName()).log(Level.SEVERE, null, ex);
                    }
    			}
    		}
    	});
    	t1.start();
    	t2.start();
    	try{
    	t1.join();
    	t2.join();
    	}catch(InterruptedException e){
    		e.printStackTrace();
    	}
    		System.out.println("Count is:"+count);
    }
}