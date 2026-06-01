import java.util.ArrayList;
import java.util.List;

/**
 * LatchSystem
 */
public class LatchSystem {
  static class CountDownLatch{
    List<Thread> tasks;
    int count;


    public CountDownLatch(int count){
      this.tasks = new ArrayList<>();
      this.count = count;
    }


    public void addTask(Thread task){
      if(this.tasks.size() < this.count){
        this.tasks.add(task);
      } else {
        System.out.println("Latch is full!");
      }
    }

    public synchronized void countDown() {
      if (count > 0) {
        count--;
        if (count == 0) {
          notifyAll();
        }
      }
    }


    public synchronized void await() throws InterruptedException{
      for(Thread task: this.tasks){
        task.start();
      }

      while(this.count > 0){
        wait();
      }

      this.tasks.removeAll(this.tasks);
    }
  }


  public static Thread createWorkerLatch(long delayMs, CountDownLatch latch, String name) {
    return new Thread(() -> {
      try {
        Thread.sleep(delayMs);
        latch.countDown();
        System.out.println("Thread: " + name + " has finished!");
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    });
  }

}
