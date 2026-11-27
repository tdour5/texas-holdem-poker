import java.util.ArrayList;
import java.util.Collections;

public class HandEvaluator 
{
    public static HandRank evaluate(ArrayList<Card> cards) 
    {
        ArrayList<Card> sorted = new ArrayList<Card>(cards);
        Collections.sort(sorted,(c1, c2) ->c1.getRank() -c2.getRank());

        if (hasRoyalFlush(sorted))    
            return HandRank.royalFlush;
        if (hasStraightFlush(sorted)) 
            return HandRank.straightFlush;
        if (hasFourOfAKind(sorted))   
            return HandRank.foak;
        if (hasFullHouse(sorted))     
            return HandRank.fullHouse;
        if (hasFlush(sorted))         
            return HandRank.flush;
        if (hasStraight(sorted))      
            return HandRank.straight;
        if (hasThreeOfAKind(sorted))  
            return HandRank.toak;
        if (hasTwoPair(sorted))       
            return HandRank.twop;
        if (hasOnePair(sorted))       
            return HandRank.onep;
        return HandRank.hc;
    }

    private static int[] getRankCounts(ArrayList<Card> cards)
    {
        int[] counts= new int[14];
        for (Card card :cards) 
        {
            counts[card.getRank()]++;
        }
        return counts;
    }

    private static boolean hasConsecutiveFive(ArrayList<Integer> ranks) 
    {
        int consecutive = 1;
        for (int i = 1; i < ranks.size(); i++) 
            {
            if (ranks.get(i) ==ranks.get(i - 1) + 1) 
            {
                consecutive++;
                if (consecutive >=5) 
                {   
                    return true;
                }
            } 
            else 
            {
                consecutive= 1;
            }
        }
        return false;
    }

    private static boolean hasRoyalFlush(ArrayList<Card> cards) 
    {
        for (Suit suit : Suit.values()) 
        {
            boolean hasAce =false, hasTen= false, hasJack = false, hasQueen =false, hasKing =false;
            for (Card card : cards) 
                {
                if (card.getSuit()== suit) 
                    {
                    switch (card.getRank()) 
                    {
                        case 1: hasAce= true; 
                            break;
                        case 10: hasTen = true; 
                            break;
                        case 11: hasJack= true; 
                            break;
                        case 12: hasQueen =true; 
                            break;
                        case 13: hasKing= true; 
                            break;
                    }
                }
            }
            if (hasAce && hasTen && hasJack && hasQueen && hasKing) 
                return true;
        }
        return false;
    }

    private static boolean hasStraightFlush(ArrayList<Card> cards) 
    {
        for (Suit suit : Suit.values()) 
        {
            ArrayList<Integer> suitedRanks = new ArrayList<Integer>();
            for (Card card : cards) 
            {
                if (card.getSuit() ==suit) 
                {
                    suitedRanks.add(card.getRank());
                }
            }
            if (suitedRanks.size()>= 5) 
            {
                Collections.sort(suitedRanks);
                if (hasConsecutiveFive(suitedRanks)) 
                {    
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasFourOfAKind(ArrayList<Card> cards) 
    {
        int[] counts = getRankCounts(cards);
        for (int count : counts) 
        {
            if (count >=4) return true;
        }
        return false;
    }

    private static boolean hasFullHouse(ArrayList<Card> cards) 
    {
        int[] counts = getRankCounts(cards);
        int threes =0, twos= 0;
        for (int i = 1;i<= 13; i++) 
        {
            if (counts[i]>= 3) 
            {
                threes++;
            }
            else if (counts[i]>= 2) 
            {
                twos++;
            }
        }
        return (threes >=1 && twos >=1) ||threes>= 2;
    }

    private static boolean hasFlush(ArrayList<Card> cards) 
    {
        for (Suit suit : Suit.values()) 
        {
            int count = 0;
            for (Card card : cards) 
            {
                if (card.getSuit() == suit) count++;
            }
            if (count >= 5) 
            {
                return true;
            }
        }
        return false;
    }

    private static boolean hasStraight(ArrayList<Card> cards) 
    {
        ArrayList<Integer> ranks = new ArrayList<Integer>();
        for (Card card : cards) 
        {
            if (!ranks.contains(card.getRank())) 
            {
                ranks.add(card.getRank());
            }
        }
        Collections.sort(ranks);

        if (hasConsecutiveFive(ranks)) return true;

        if (ranks.contains(1)&& ranks.contains(10)&& ranks.contains(11) && ranks.contains(12) &&ranks.contains(13)) 
        {
            return true;
        }
        return false;
    }

    private static boolean hasThreeOfAKind(ArrayList<Card> cards) 
    {
        int[] counts= getRankCounts(cards);
        for (int count : counts) 
        {
            if (count>= 3) 
            {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTwoPair(ArrayList<Card> cards) 
    {
        int[] counts =getRankCounts(cards);
        int pairs = 0;
        for (int i = 1; i<= 13; i++) 
        {
            if (counts[i]>= 2) 
            {
                pairs++;
            }
        }
        return pairs >=2;
    }

    private static boolean hasOnePair(ArrayList<Card> cards) 
    {
        int[] counts =getRankCounts(cards);
        for (int count: counts) {
            if (count >= 2) 
            {
                return true;
            }
        }
        return false;
    }
}