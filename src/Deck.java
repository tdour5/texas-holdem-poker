import java.util.ArrayList;
import java.util.Collections;
import java.io.Serializable;

public class Deck implements Serializable 
{
    private ArrayList<Card> cards;

    public Deck() 
    {
        cards= new ArrayList<Card>();
        build();
    }

    private void build() 
    {
        for (Suit suit:Suit.values()) 
        {
            for (int rank =1;rank <= 13;rank++) 
            {
                cards.add(new Card(rank,suit));
            }
        }
    }

    public void shuffle() 
    {
        Collections.shuffle(cards);
    }

    public Card deal() 
    {
        if (cards.isEmpty()) 
        {
            return null;
        }
        return cards.remove(0);
    }

    public void reset() 
    {
        cards.clear();
        build();
        shuffle();
    }

    public int cardsRemaining() 
    {
        return cards.size();
    }
}