import java.io.Serializable;

public class Card implements Serializable 
{
    private int rank;
    private Suit suit;

    public Card(int rank,Suit suit) 
    {
        this.rank =rank;
        this.suit= suit;
    }

    public int getRank() 
    {
        return rank;
    }

    public Suit getSuit() 
    {
        return suit;
    }

    public String getRankDisplay() 
    {
        if (rank== 1)
        {
            return "A";
        }
        if (rank == 11) 
        {
            return "J";
        }
        if (rank ==12)
        {
            return "Q";
        } 
        if (rank ==13)
        {
            return "K";
        }
        return String.valueOf(rank);
    }

    public String toString() 
    {
        return getRankDisplay() +suit.getSymbol();
    }
}