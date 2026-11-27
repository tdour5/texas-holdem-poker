import java.net.*;
import java.io.*;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

public class PokerClient 
{
    private static final int PORT= 12345;
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private int playerIndex;
    private boolean running;
    private PokerFrame frame;

    public PokerClient(String serverAddress) 
    {
        this.running =true;

        try 
        {
            socket= new Socket(serverAddress, PORT);
            output =new ObjectOutputStream(socket.getOutputStream());
            input= new ObjectInputStream(socket.getInputStream());
            System.out.println("Connected to server at " + serverAddress + ":" + PORT);
        } 
        catch (IOException e) 
        {
            System.out.println("Could not connect to server: " + e.getMessage());
            System.exit(1);
        }
    }

    public void start() 
    {
        SwingUtilities.invokeLater(() -> 
        {
            frame =new PokerFrame(this);
            frame.setVisible(true);
        });
        Thread listenThread= new Thread(() -> listen());
        listenThread.setDaemon(true);
        listenThread.start();
    }

    private void listen() 
    {
        while(running) 
            {
            try 
            {
                GameMessage message =(GameMessage) input.readObject();
                handleMessage(message);
            } 
            catch (IOException | ClassNotFoundException e) 
            {
                System.out.println("Disconnected from server");
                running =false;
            }
        }
    }

    private void handleMessage(GameMessage message) 
    {
        switch (message.getType()) 
        {
            case updateState:
                playerIndex =message.getPlayerIndex();
                SwingUtilities.invokeLater(() -> 
                {
                    frame.updateGameState(message.getGameState(), playerIndex);
                });
                break;

            case yourTurn:
                SwingUtilities.invokeLater(() -> 
                {
                    frame.enableControls(true);
                    frame.setStatusMessage("Your turn!");
                });
                break;

            case waitingforplayer:
                SwingUtilities.invokeLater(() -> 
                {
                    frame.enableControls(false);
                    frame.setStatusMessage("Waiting for other players...");
                });
                break;

            case gameOver:
                SwingUtilities.invokeLater(() -> 
                {
                    frame.enableControls(false);
                    JOptionPane.showMessageDialog(frame,message.getNotification(),"Game Over",JOptionPane.INFORMATION_MESSAGE);
                });
            running =false;
            break;
        }
    }

    public void sendFold() 
    {
        sendMessage(new GameMessage(GameMessage.MessageType.fold));
    }

    public void sendCheck() 
    {
        sendMessage(new GameMessage(GameMessage.MessageType.check));
    }

    public void sendCall() 
    {
        sendMessage(new GameMessage(GameMessage.MessageType.call));
    }

    public void sendRaise(int amount) 
    {
        GameMessage message =new GameMessage(GameMessage.MessageType.raise);
        message.setAmount(amount);
        sendMessage(message);
    }

    private void sendMessage(GameMessage message) 
    {
        try 
        {
            output.writeObject(message);
            output.flush();
            output.reset();
        } 
        catch (IOException e) 
        {
            System.out.println("Error sending message: "+e.getMessage());
        }
    }

    public int getPlayerIndex() 
    {
        return playerIndex;
    }

    public static void main(String[] args) 
    {
        String serverAddress= "localhost";

        if (args.length >0) 
        {
            serverAddress =args[0];
        } 
        else 
        {
            System.out.println("No server address given. Defaulting to localhost.");
        }

        System.out.println("Connecting to " + serverAddress + "...");
        new PokerClient(serverAddress).start();
    }
}