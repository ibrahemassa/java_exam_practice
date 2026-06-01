/**
 * AtomicController
 */
public class AtomicController {
  int finished = 0;
  int entered = 0;
  int leaving = 0;
  boolean actionOpen = true;
  int maxCount;

  public AtomicController(int maxCount){
    this.maxCount = maxCount;
  }

  public synchronized void enterAction(String role) throws InterruptedException{
    while(!actionOpen){
      wait();
    }
    entered++;
    notifyAll();
    if (entered == maxCount){
      actionOpen = false;
    }
  }

  public synchronized void leaveAction(String role) throws InterruptedException{
    finished++;

    System.out.println("Role: " + role + " is ready to leave!");
    while(finished < maxCount){
      wait();
    }
    notifyAll();
    leaving++;
    
    System.out.println("Role: " + role + " has left!");
    if(leaving == maxCount){
      entered = 0;
      leaving = 0;
      finished = 0;
      actionOpen = true;
      notifyAll();
    }
  }
}
