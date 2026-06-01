public class  ReadWriteMonitor{
  int readers = 0;
  int waitingWriters = 0;
  private boolean isWriting = false;

  private String text = "";

  public synchronized void lockRead() throws InterruptedException{
    while(isWriting || waitingWriters > 0){
      wait();
    }
    readers++;
  }

  public synchronized void unlockRead(){
    readers--;
    notifyAll();
}

  public synchronized void lockWrite() throws InterruptedException{
    waitingWriters++;
    try{
      while (readers > 0 || isWriting) {
        wait();
      }
      isWriting = true;
    } finally{
      waitingWriters--;
    }
  }

  public synchronized void unlockWrite(){
    isWriting = false;
    notifyAll();
  }

  public String read() throws InterruptedException{
    this.lockRead();
    try{
      System.out.println(Thread.currentThread().getName() + " reading... readers=" + readers);
      Thread.sleep(2000);
      return this.text;
    } finally {
      this.unlockRead();
    }
  }

  public void write(String text) throws InterruptedException{
    this.lockWrite();
    try{
      this.text += ", " + text;
    } finally {
      this.unlockWrite();
    }
  }
}

