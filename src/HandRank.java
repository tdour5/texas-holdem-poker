import java.io.Serializable;

public enum HandRank implements Serializable 
{
    hc("High Card"),
    onep("One Pair"),
    twop("Two Pair"),
    toak("Three of a Kind"),
    straight("Straight"),
    flush("Flush"),
    fullHouse("Full House"),
    foak("Four of a Kind"),
    straightFlush("Straight Flush"),
    royalFlush("Royal Flush");

    private String displayName;

    HandRank(String displayName) 
    {
        this.displayName = displayName;
    }

    public String getDisplayName() 
    {
        return displayName;
    }
}