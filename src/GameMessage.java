import java.io.Serializable;

public class GameMessage implements Serializable 
{

    public enum MessageType 
    {
        fold, check, call, raise, updateState, yourTurn, waitingforplayer, gameOver
    }

    private MessageType type;
    private int amount;          
    private PokerGame gameState;  
    private String notification; 
    private int playerIndex; 

    public GameMessage(MessageType type) 
    {
        this.type = type;
        this.amount= 0;
        this.gameState = null;
        this.notification= "";
        this.playerIndex =-1;
    }

    public MessageType getType()                  
    { 
        return type; 
    }

    public int getAmount()                        
    { 
        return amount; 
    }
    public void setAmount(int amount)             
    { 
        this.amount = amount; 
    }

    public PokerGame getGameState()               
    { 
        return gameState; 
    }
    public void setGameState(PokerGame gameState) 
    { 
        this.gameState= gameState; 
    }

    public String getNotification()                        
    { 
        return notification; 
    }
    public void setNotification(String notification)       
    { 
        this.notification= notification; 
    }

    public int getPlayerIndex()                   
    { 
        return playerIndex; 
    }
    public void setPlayerIndex(int playerIndex)   
    { 
        this.playerIndex =playerIndex; 
    }
}