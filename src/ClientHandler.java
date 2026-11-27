import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable 
{
    private Socket socket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private PokerServer server;
    private int playerIndex;
    private boolean running;

    public ClientHandler(Socket socket, PokerServer server, int playerIndex) 
    {
        this.socket= socket;
        this.server= server;
        this.playerIndex = playerIndex;
        this.running = true;

        try 
        {
            
            output =new ObjectOutputStream(socket.getOutputStream());
            input =new ObjectInputStream(socket.getInputStream());
        } 
        catch (IOException e) 
        {
            System.out.println("Error setting up player " + playerIndex);
            running =false;
        }
    }

    public void run() 
    {
        while (running) 
        {
            try 
            {
                GameMessage message = (GameMessage) input.readObject();
                server.handleMessage(message, playerIndex);
            } 
            catch (IOException | ClassNotFoundException e) 
            {
                System.out.println("Player " + playerIndex +" disconnected");
                running = false;
            }
        }
    }

    public void sendMessage(GameMessage message) 
    {
        try 
        {
            output.writeObject(message);
            output.flush();
            output.reset(); 
        } 
        catch (IOException e) 
        {
            System.out.println("Error sending message to player " +playerIndex);
            running =false;
        }
    }

    public void stop() 
    {
        running = false;
        try 
        {
            socket.close();
        } 
        catch (IOException e) 
        {
            System.out.println("Error closing socket for player " + playerIndex);
        }
    }

    public int getPlayerIndex() 
    {
        return playerIndex;
    }
}