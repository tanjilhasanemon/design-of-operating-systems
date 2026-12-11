package reentratex;

import java.util.concurrent.locks.ReentrantLock;

class LightBulb {
   private ReentrantLock lockObj = new ReentrantLock();
   private static enum STATE {
       OFF,
       ON;
   }

   private STATE currentStateOfBulb = STATE.OFF;
 
   public void toggleState() {
      
       lockObj.lock(); // .......(***)
       try {
          STATE before = currentStateOfBulb;
          STATE result = STATE.OFF;
          System.out.println("WHAT WILL HAPPEN HERE");
          if(before == STATE.OFF) {
             result = STATE.ON;
          }
   
          currentStateOfBulb = result;
          printState();
       } finally {
           lockObj.unlock(); // .....(****)
       }
   }
   
   private void printState() {
        System.out.println("switch press by " +
           Thread.currentThread().getName() + 
           " resulting state " + currentStateOfBulb
       );
   }
}

public class ReentratEx {
    
    public static void main(String [] args) {
        LightBulb livingroomBulb = new LightBulb();
        Thread thread1 = new Thread(() -> {
          livingroomBulb.toggleState();
        });
        thread1.setName("FIRST THREAD");
    
        Thread thread2 = new Thread(() -> {
            livingroomBulb.toggleState();
        });
        thread2.setName("SECOND THREAD");
    
        thread1.start();
        thread2.start();
    }
}