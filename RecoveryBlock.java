/**
 * Challenge 6: The Recovery Block Engine
 * * Concept Focus: Dynamic Redundancy, Backward Recovery, and Fault Treatment.
 * * Scenario: A spacecraft navigation calculation requiring high reliability.
 * * Objective: Create a fault-tolerant executor that attempts a primary algorithm, 
 * validates the output via an Acceptance Test, and dynamically switches to an 
 * alternative fallback algorithm if the primary crashes or fails the test. 
 * Must throw a fatal SystemFailureException only if all redundancies fail.
 */

/**
 * RecoveryBlock
 */
public class RecoveryBlock {
  private float primary(int x, int y){
    return x / y;
  }

  private float alternative(int x, int y){
    return x / (y + 1);
  }

  private boolean acceptanceTest(int x, int y, float result){
    if (y != 0){
      return Float.compare(result, x / y) == 0;
    } else if (y == 0){
      return Float.compare(result, x / (y + 1)) == 0;
    }
    return false;
  }

  public float DynamicRedundancy(int x, int y) throws SystemFailureException {
    float result;
    try {
      result = primary(x, y);
      if (acceptanceTest(x, y, result)) {
        return result; 
      }
    } catch (RuntimeException e) {
      System.out.println("Primary failed: " + e.getMessage() + ". Switching to Alternative.");
    }
    try {
      result = alternative(x, y);
      if (acceptanceTest(x, y, result)) {
        return result; 
      }
    } catch (RuntimeException e) {
      System.out.println("Alternative also failed!");
    }

    throw new SystemFailureException(x, y);
  }

  public static void main(String[] args) {
    RecoveryBlock block = new RecoveryBlock();
    try{
      System.err.println(block.DynamicRedundancy(6, 2));
      System.err.println(block.DynamicRedundancy(9, 0));
      System.err.println(block.DynamicRedundancy(9, 2));
    } catch(SystemFailureException e){
      System.out.println(e.getMessage());
    }
  }
}

class SystemFailureException extends Exception{
  String message = "";
  public SystemFailureException(int x, int y){
    this.message = String.format("Can't compute for inputs x=%d and y=%d", x, y);
  }

  @Override
  public String getMessage(){
    return "System Failure !: "+ message;
  }
}
