public class MyCyclicBarrier {
  int currentCount;
  int maxCount;
  int generation = 0;

  public MyCyclicBarrier(int count){
    this.currentCount = count;
    this.maxCount = count;
  }

  public synchronized void await(String name) throws InterruptedException{
    int curGen = this.generation;
    this.currentCount--;
    System.out.println(name + " has reached the barrier!");

    if(this.currentCount == 0){
      this.currentCount = this.maxCount;
      this.generation++;
      System.out.println("Barier is passed!");
      notifyAll();
    } else{
      while(curGen == this.generation){
        wait();
      }
    }
  }

  public static Thread createWorkerBarrier(int time, MyCyclicBarrier barrier, String name){
    return new Thread(() -> {
      try {
        Thread.sleep(time);
        barrier.await(name);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }, name);
  }
}
