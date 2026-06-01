class SharedAttendanceRecord {
  int totalPresent;

  public synchronized void incrementAttendance(){
    totalPresent++;
  }

  public int getAttendace(){
    return this.totalPresent;
  }
}

public class CameraNode implements Runnable{
  SharedAttendanceRecord attendanceRecord;
  int times = 1000;

  public CameraNode(SharedAttendanceRecord record){
    this.attendanceRecord = record;
  }

  @Override
  public void run(){
    for (int i = 0; i < times; i++) {
      this.attendanceRecord.incrementAttendance();
    }
  }

  public static void main(String[] args) throws InterruptedException {
    SharedAttendanceRecord record = new SharedAttendanceRecord();

    CameraNode n1 = new CameraNode(record);
    CameraNode n2 = new CameraNode(record);
    CameraNode n3 = new CameraNode(record);

    Thread t1 = new Thread(n1);
    Thread t2 = new Thread(n2);
    Thread t3 = new Thread(n3);

    t1.start();
    t2.start();
    t3.start();

    t1.join();
    t2.join();
    t3.join();

    System.out.println(record.getAttendace());
  }
}
