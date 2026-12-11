package appsynsemaphore;

import java.util.concurrent.Semaphore;
import java.util.logging.Level;
import java.util.logging.Logger;
public class AppSynSemaphore {

    private int count=0;
   Semaphore mutex;
   	AppSynSemaphore(){
        mutex=new Semaphore(1);
    }
        public void next() throws InterruptedException{
		mutex.acquire();
		++count;
		mutex.release();
	}
    public static void main(String[] args) {
    
   AppSynSemaphore app=new AppSynSemaphore();
   app.doWork();
    }
    public void doWork(){
    	Thread t1 = new Thread(new Runnable(){
            public void run(){
                for (int i=0;i<0x6FFFFFF;i++){
                    //count++;
                   
                    try {
                        next();
                        } catch (InterruptedException ex) {
                        Logger.getLogger(AppSynSemaphore.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            }
        });
    		Thread t2=new Thread(new Runnable(){
    		public void run(){
    			for (int i=0;i<0x6FFFFFF;i++){
    		//count++;
                    try {
                        next();
                            } catch (InterruptedException ex) {
                        Logger.getLogger(AppSynSemaphore.class.getName()).log(Level.SEVERE, null, ex);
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