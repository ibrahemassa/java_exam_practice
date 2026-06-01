/**
 * Challenge 2: The Bounded Buffer (Producer-Consumer)
 * * Concept Focus: Condition Synchronization, wait(), notifyAll(), and Custom Monitors.
 * * Scenario: A stress recognition system. A chest strap 
 * acts as a Producer generating heart-rate data, while a processing engine 
 * acts as a Consumer analyzing that data.
 * * Objective: Build a thread-safe bounded buffer from scratch without using 
 * java.util.concurrent. Ensure the producer waits when the buffer is full, 
 * and the consumer waits when the buffer is empty, avoiding spurious wakeups.
 */
import java.util.List;
import java.util.ArrayList;

/**
 * Buffer
 */
public class Buffer {
  private final List<Integer> buffer; 
  private final int maxSize = 10;

  public Buffer(){
    this.buffer = new ArrayList<>();
  }

  public synchronized void put(int ecgData) throws InterruptedException{
    while(buffer.size() >= maxSize){
      wait();
    }
    buffer.add(ecgData);
    System.out.println(Thread.currentThread().getName() +
        " produced " + ecgData);
    notifyAll();
  }

  public synchronized int get() throws InterruptedException{
    while(buffer.isEmpty()){
      wait();
    }
    int val = this.buffer.remove(0);
    System.out.println(Thread.currentThread().getName() + " consumed " + val);
    notifyAll();
    return val;
  }
  public static void main(String[] args) throws InterruptedException {
    Buffer buffer = new Buffer();

    Thread producer1 = new Thread(new Producer(buffer), "Producer-1");
    Thread producer2 = new Thread(new Producer(buffer), "Producer-2");

    Thread consumer1 = new Thread(new Consumer(buffer), "Consumer-1");
    Thread consumer2 = new Thread(new Consumer(buffer), "Consumer-2");

    producer1.start();
    producer2.start();
    consumer1.start();
    consumer2.start();

    producer1.join();
    producer2.join();
    consumer1.join();
    consumer2.join();

    System.out.println("Done.");
  }
}

class Producer implements Runnable {
  private final Buffer buffer;

  public Producer(Buffer buffer) {
    this.buffer = buffer;
  }

  @Override
  public void run() {
    try {
      for (int i = 1; i <= 20; i++) {
        buffer.put(i);
        Thread.sleep(100);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}

class Consumer implements Runnable {
  private final Buffer buffer;

  public Consumer(Buffer buffer) {
    this.buffer = buffer;
  }

  @Override
  public void run() {
    try {
      for (int i = 1; i <= 20; i++) {
        buffer.get();
        Thread.sleep(150);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}

