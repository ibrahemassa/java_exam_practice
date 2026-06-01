/**
 * Challenge 7: The Atomic Action Controller
 * * Concept Focus: Atomic Actions, Entry/Exit Protocols, and Concurrency Boundaries.
 * * Scenario: A distributed banking transaction requiring three independent roles 
 * (withdraw, deposit, log) to succeed or fail as a single indivisible unit.
 * * Objective: Enforce a strict Leaving Protocol. Ensure no thread exits the 
 * transaction scope until all participating threads have finished their work 
 * and are explicitly ready to leave, preventing deadlocks during state resets.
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
