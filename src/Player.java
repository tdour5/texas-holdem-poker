import java.io.Serializable;

public class Player implements Serializable 
{
    private String name;
    private int chips;
    private Hand hand;
    private boolean folded;
    private int currentBet;

    public Player(String name,int chips) 
    {
        this.name = name;
        this.chips =chips;
        this.hand =new Hand();
        this.folded = false;
        this.currentBet= 0;
    }

    public void bet(int amount) 
    {
        chips -= amount;
        currentBet +=amount;
    }

    public void resetBet() 
    {
        currentBet =0;
    }

    public void fold() 
    {
        folded= true;
    }

    public void check() 
    {
    }

    public void resetForNewRound() 
    {
        hand.clear();
        folded = false;
        currentBet =0;
    }

    public String getName() 
    {
        return name;
    }

    public int getChips() 
    {
        return chips;
    }

    public Hand getHand() 
    {
        return hand;
    }

    public boolean isFolded() 
    {
        return folded;
    }

    public boolean isEliminated() 
    {
        return chips<= 0;
    }

    public int getCurrentBet() 
    {
        return currentBet;
    }

    public void addChips(int amount) 
    {
        chips +=amount;
    }
}