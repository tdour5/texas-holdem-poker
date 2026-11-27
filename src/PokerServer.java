import java.net.*;
import java.io.*;
import java.util.ArrayList;

public class PokerServer 
{
    private static final int port= 12345;
    private static final int startingChips = 1000;
    private static final int minPlayers =2;
    private static final int maxPlayers = 9;

    private int numPlayers;
    private ServerSocket serverSocket;
    private ArrayList<ClientHandler> clientHandlers;
    private PokerGame game;

    public PokerServer(int numPlayers) 
    {
        this.numPlayers =numPlayers;
        this.clientHandlers =new ArrayList<ClientHandler>();
    }

    public void start() 
    {
        try 
        {
            serverSocket= new ServerSocket(port, numPlayers);
            System.out.println("Server started on port "+ port);
            System.out.println("Waiting for " +numPlayers + " players to connect...");

            while (clientHandlers.size() <numPlayers) 
            {
                Socket socket = serverSocket.accept();
                int playerIndex =clientHandlers.size();
                System.out.println("Player " +(playerIndex + 1) +  " connected. " + (numPlayers- clientHandlers.size() - 1)+ " more needed.");

                ClientHandler handler = new ClientHandler(socket, this, playerIndex);
                clientHandlers.add(handler);

                Thread thread = new Thread(handler);
                thread.start();
            }

            System.out.println("All players connected. Starting game...");

            ArrayList<Player> players = new ArrayList<Player>();
            for (int i= 0; i < numPlayers; i++) {
                players.add(new Player("Player " + (i + 1), startingChips));
            }

            game = new PokerGame(players);
            game.startRound();

            broadcastGameState();
            notifyCurrentPlayer();

        } 
        catch (IOException e) 
        {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    public synchronized void handleMessage(GameMessage message, int playerIndex) 
    {
        if (playerIndex != game.getCurrentPlayerIndex()) 
        {
            return;
        }

        switch (message.getType()) 
        {
            case fold: game.handleFold();                     break;
            case check: game.handleCheck();                    break;
            case call: game.handleCall();                     break;
            case raise: game.handleRaise(message.getAmount()); break;
            default: return;
        }

        broadcastGameState();

        if (game.getPhase() == PokerGame.GamePhase.showdown) 
        {
            try 
            { 
                Thread.sleep(3000); 
            } 
            catch (InterruptedException e) 
            {

            }

            eliminateAndNotify();

            if (isGameOver()) 
            {
                broadcastGameOver();
                return;
            }

            game.startRound();
            broadcastGameState();
        }

        notifyCurrentPlayer();
    }

    
    private void eliminateAndNotify() 
    {
        for (int i = 0; i< game.getPlayers().size();i++) 
        {
            Player player= game.getPlayers().get(i);
            if (player.isEliminated()) 
            {
                GameMessage eliminated= new GameMessage(GameMessage.MessageType.gameOver);
                eliminated.setNotification("You have been eliminated!");
                clientHandlers.get(i).sendMessage(eliminated);
            }
        }
    }

    private void broadcastGameState() 
    {
        for (int i =0; i < clientHandlers.size(); i++) 
        {
            GameMessage update = new GameMessage(GameMessage.MessageType.updateState);
            update.setGameState(game);
            update.setPlayerIndex(i);
            clientHandlers.get(i).sendMessage(update);
        }
    }

    private void notifyCurrentPlayer() 
    {
        while (game.getPlayers().get(game.getCurrentPlayerIndex()).isEliminated()) 
        {
            game.handleFold();
        }

        int current = game.getCurrentPlayerIndex();

        for  (int i = 0; i< clientHandlers.size(); i++) 
        {
            if (i == current) 
            {
                GameMessage yourTurn = new GameMessage(GameMessage.MessageType.yourTurn);
                clientHandlers.get(i).sendMessage(yourTurn);
            } 
            else 
            {
                GameMessage waiting = new GameMessage(GameMessage.MessageType.waitingforplayer);
                clientHandlers.get(i).sendMessage(waiting);
            }
        }
    }

    private boolean isGameOver() 
    {
        int activePlayers= 0;
        for (Player player : game.getPlayers()) 
        {
            if (!player.isEliminated())activePlayers++;
        }
        return activePlayers <=1;
    }

    private void broadcastGameOver() 
    {
        Player winner= null;
        for (Player player : game.getPlayers()) 
        {
            if (!player.isEliminated()) 
            {
                winner = player;
                break;
            }
        }

        String winnerMessage =(winner!= null ? winner.getName() : "Nobody") + " wins the game!";

        for (ClientHandler handler : clientHandlers) 
        {
            GameMessage gameOver = new GameMessage(GameMessage.MessageType.gameOver);
            gameOver.setNotification(winnerMessage);
            handler.sendMessage(gameOver);
            handler.stop();
        }
    }

    public static void main(String[] args) 
    {
        int numPlayers = minPlayers;

        if (args.length > 0) 
        {
            try 
            {
                numPlayers = Integer.parseInt(args[0]);
                if (numPlayers < minPlayers || numPlayers > maxPlayers) 
                {
                    System.out.println("Player count must be between " + minPlayers + " and " + maxPlayers);
                    numPlayers = minPlayers;
                }
            } 
            catch (NumberFormatException e) 
            {
                numPlayers =2;
                System.out.println("Invalid argument. Defaulting to 2 players.");
            }
        } 
        else 
        {
            numPlayers =2;
            System.out.println("No player count specified. Defaulting to 2 players.");
        }

        System.out.println("Starting game with " + numPlayers+ " players.");
        new PokerServer(numPlayers).start();
    }
}