import java.util.List;
import java.util.ArrayList;

/**
 * Server
 */
class ClientDisconnectedException extends Exception{
  String message;
  public ClientDisconnectedException(String message){
    this.message = message;
  }

  @Override
  public String getMessage(){
    return "This client has just disconnected lol: " + this.message;
  }
}

class Client {
  public void read() throws ClientDisconnectedException{
    throw new ClientDisconnectedException("Bro");
  }

}
public class Server {
  private final List<Client> clients;

  public Server(){
    this.clients = new ArrayList<>();
  }

  private void addClient(Client client){
    this.clients.add(client);
  }

  private boolean removeClient(Client client){
    this.clients.remove(client);
    return true;
  }

  public static void main(String[] args) {
    Server server = new Server();
    Client c1 = new Client();
    server.addClient(c1);

    try{
      c1.read();
    } catch(ClientDisconnectedException e){
      System.out.println(e.getMessage());
      server.removeClient(c1);
    } finally{
      System.out.println("Finished processing lol");
    }
  }
  
} 
