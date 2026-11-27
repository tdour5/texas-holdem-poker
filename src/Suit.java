import java.io.Serializable;

public enum Suit implements Serializable 
{
    HEARTS ("H"),DIAMONDS ("D"),CLUBS( "C"),SPADES("S");

    private String symbol;

    Suit(String symbol) 
    {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }
}