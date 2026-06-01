/**
 * Main
 */
public class Main {
  static int count = 3;

  public static void testLatch() throws InterruptedException{
    LatchSystem.CountDownLatch latch = new LatchSystem.CountDownLatch(count);
    for (int i = 0; i < count; i++) {
      int time = (i + 1) * 1000 ;
      latch.addTask(LatchSystem.createWorkerLatch(time, latch));
    }

    latch.await();
    System.out.println("System Ready. All subsystems initialized.");
  }

  public static void testBarrier() throws InterruptedException{
    MyCyclicBarrier barrier = new MyCyclicBarrier(count);
    for (int i = 0; i < count; i++) {
      int time = (i + 1) * 1000 ;
      Thread task = MyCyclicBarrier.createWorkerBarrier(time, barrier, "T" + i);
      task.start();
    }
  }

  public static void testReaderWriter() throws InterruptedException{
    ReadWriteMonitor monitor = new ReadWriteMonitor();

    Runnable reader = () -> {
      String name = Thread.currentThread().getName();

      for (int i = 0; i < 5; i++) {
        try {
          System.out.println(name + " attempting to read");

          String text = monitor.read();

          System.out.println(name + " read: " + text);

          Thread.sleep(500);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
    };

    Runnable writer = () -> {
      String name = Thread.currentThread().getName();

      for (int i = 0; i < 3; i++) {
        try {
          System.out.println(name + " attempting to write");

          monitor.write(name + "-" + i);

          System.out.println(name + " wrote");

          Thread.sleep(1000);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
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
  }

  public static void main(String[] args) throws InterruptedException{
    // new Thread(() -> {try{Main.testLatch();}catch(Exception e){}}).start();
    // new Thread(() -> {try{Main.testBarrier();}catch(Exception e){}}).start();
    Main.testReaderWriter();
  }

}
