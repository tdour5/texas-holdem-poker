import java.util.ArrayList;
import java.io.Serializable;

public class Hand implements Serializable 
{
    private ArrayList<Card> cards;

    public Hand() 
    {
        cards =new ArrayList<Card>();
    }

    public void addCard(Card card) 
    {
        cards.add(card);
    }

    public void removeCard(Card card) 
    {
        cards.remove(card);
    }

    public ArrayList<Card> getCards() 
    {
        return cards;
    }

    public void clear() 
    {
        cards.clear();
    }

    public int size() 
    {
        return cards.size();
    }

    public String toString() 
    {
        String result = "";
        for (Card card : cards) 
        {
            result +=card.toString()+ " ";
        }
        return result.trim();
    }
}