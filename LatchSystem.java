/**
 * Challenge 4: System Boot-up (Timing Synchronization)
 * * Concept Focus: Barrier Synchronization and Custom Latch Implementation.
 * * Scenario: A core application boot sequence that relies on three independent 
 * subsystems (Database, ML Model, GPS) initializing in parallel.
 * * Objective: Implement a pure CountDownLatch that manages a synchronization 
 * barrier. The main thread must halt execution and wait until all worker 
 * threads have signaled their completion before proceeding.
 */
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
