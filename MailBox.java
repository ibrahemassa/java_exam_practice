import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MailBox {
  List<String> messages;
  int maxSize;

  public MailBox(int maxSize){
    this.messages = new ArrayList<>();
    this.maxSize = maxSize;
  }

  public synchronized void sendMessage(String message) throws InterruptedException{
    while(this.messages.size() >= this.maxSize){
      wait();
    }
    this.messages.add(message);
    notifyAll();
  }

  public synchronized String getMessage() throws InterruptedException{
    while(this.messages.isEmpty()){
      System.out.println("I'm waiting...");
      wait();
    }

    String message = this.messages.remove(0);
    return message;
  }

  public static void main(String[] args) {
    MailBox mailBox = new MailBox(3);
    Sender s1 = new Sender(mailBox, "s1");
    Sender s2 = new Sender(mailBox, "s2");

    Receiver rec = new Receiver(mailBox);

    s1.start();
    s2.start();
    rec.start();
  }
}

class Sender extends Thread{
  MailBox mailBox;
  String name;

  public Sender(MailBox mailBox, String name){
    this.mailBox = mailBox;
    this.name = name;
  }

  private void sendStreamOfMessage() throws InterruptedException{
    Random rand = new Random();
    for (int i = 0; i < 10; i++) {
      String message = String.format("%d: %s: This is a message", i, this.name);
      this.mailBox.sendMessage(message);
      Thread.sleep(rand.nextInt(5) * 1000);
    }
  }

  @Override
  public void run(){
    try{
      this.sendStreamOfMessage();
    } catch(Exception e){
      System.out.println("Error happened for some reason :(");
    }
  }

}

class Receiver extends Thread{
  MailBox mailBox;

  public Receiver(MailBox mailBox){
    this.mailBox = mailBox;
  }

  private void reveiveMessages() throws InterruptedException{
    for(;;){
      String message = this.mailBox.getMessage();
      System.out.println("Message received: " + message);
    }
  }

  @Override
  public void run(){
    try{
      this.reveiveMessages();
    } catch (Exception e){
      System.out.println("Error happened for some reason :(");
    }
  }
}
