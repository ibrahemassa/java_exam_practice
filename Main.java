/**
 * Main
 */
public class Main {
  static int count = 3;

  public static void testLatch() throws InterruptedException{
    System.out.println("Testing Countdown latch...");
    LatchSystem.CountDownLatch latch = new LatchSystem.CountDownLatch(count);
    for (int i = 0; i < count; i++) {
      int time = (i + 1) * 1000 ;
      latch.addTask(LatchSystem.createWorkerLatch(time, latch, "T" + i));
    }

    latch.await();
    System.out.println("All threads in the latch has finished! -> latch released");
  }

  public static void testBarrier() throws InterruptedException{
    System.out.println("\nTesting Cyclic Barrier...");
    Thread[] threads = new Thread[count];
    MyCyclicBarrier barrier = new MyCyclicBarrier(count);
    for (int i = 0; i < count; i++) {
      int time = (i + 1) * 1000 ;
      threads[i] = MyCyclicBarrier.createWorkerBarrier(time, barrier, "T" + i);
      threads[i].start();
    }

    for (Thread t : threads) {
      t.join();
    }

    System.out.println("Barrier test finished\n");
  }

public static void testReaderWriter() throws InterruptedException {
  System.out.println("\nTesting Reader/Writer monitor...");
  ReadWriteMonitor monitor = new ReadWriteMonitor();

  class StopFlag {
    volatile boolean stop = false;
  }

  StopFlag flag = new StopFlag();

  Runnable reader = () -> {
    String name = Thread.currentThread().getName();

    while (!flag.stop) {
      try {
        System.out.println(name + " attempting to read");
        String text = monitor.read();
        System.out.println(name + " read: " + text);
        Thread.sleep(300);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        break;
      }
    }
    System.out.println(name + " stopped");
  };

  Runnable writer = () -> {
    String name = Thread.currentThread().getName();
    int i = 0;
    while (!flag.stop) {
      try {
        System.out.println(name + " attempting to write");
        monitor.write(name + "-" + i++);
        System.out.println(name + " wrote");
        Thread.sleep(600);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        break;
      }
    }
    System.out.println(name + " stopped");
  };

  Thread r1 = new Thread(reader, "Reader-1");
  Thread r2 = new Thread(reader, "Reader-2");
  Thread r3 = new Thread(reader, "Reader-3");

  Thread w1 = new Thread(writer, "Writer-1");
  Thread w2 = new Thread(writer, "Writer-2");

  r1.start();
  r2.start();
  r3.start();
  w1.start();
  w2.start();

  Thread.sleep(5000);

  flag.stop = true;

  r1.interrupt();
  r2.interrupt();
  r3.interrupt();
  w1.interrupt();
  w2.interrupt();

  r1.join();
  r2.join();
  r3.join();
  w1.join();
  w2.join();

  System.out.println("Reader/Writer test finished\n");
}

public static void testAtomicController() throws InterruptedException {
  System.out.println("\nTesting Atomic Controller...");
  AtomicController controller = new AtomicController(2);
  Thread[] threads = new Thread[4];

  for (int i = 1; i <= 4; i++) {
    int id = i;
    threads[i - 1] = new Thread(() -> {
      try {
        System.out.println("Thread " + id + " attempting to enter");
        controller.enterAction("T" + id);
        System.out.println("Thread " + id + " entered");
        Thread.sleep((long) (Math.random() * 3000));
        controller.leaveAction("T" + id);
        System.out.println("Thread " + id + " completely done");
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    });
    threads[i - 1].start();
  }

  for (Thread t : threads) {
    t.join();
  }

  System.out.println("AtomicController test finished\n");
}

  public static void main(String[] args) throws InterruptedException{
    Main.testLatch();
    
    Main.testBarrier();

    Main.testAtomicController();

    Main.testReaderWriter();
  }
}
