import java.util.ArrayList;
import java.io.Serializable;

public class PokerGame implements Serializable
{

    public enum GamePhase 
    {
        preFlop, flop, turn, river, showdown;
    }

    private static final int SMALL_BLIND = 10;
    private static final int BIG_BLIND= 20;

    private ArrayList<Player> players;
    private Deck deck;
    private Hand communityCards;
    private int pot;
    private int currentBet;
    private int lastPotAmount;     
    private int dealerIndex;
    private int currentPlayerIndex;
    private GamePhase phase;
    private ArrayList<Player> playersToAct;  
    private Player lastWinner;

    public PokerGame(ArrayList<Player> players) 
    {
        this.players= players;
        this.deck =new Deck();
        this.communityCards= new Hand();
        this.pot = 0;
        this.currentBet= 0;
        this.dealerIndex = 0;
        this.phase =GamePhase.preFlop;
        this.playersToAct = new ArrayList<Player>();
        this.lastWinner = null;
    }

    public void startRound() 
    {
        deck.reset();
        communityCards.clear();
        pot = 0;
        currentBet = 0;
        lastWinner =null;

        for (Player player: players) 
            {
            player.resetForNewRound();
        }

        for (int i = 0; i< 2; i++) 
        {
            for (Player player : players) 
            {
                if (!player.isEliminated()) 
                {
                player.getHand().addCard(deck.deal());
                }
            }
        }

        int smallBlindIndex = nextActiveIndex(dealerIndex);
        int bigBlindIndex= nextActiveIndex(smallBlindIndex);

        players.get(smallBlindIndex).bet(SMALL_BLIND);
        pot+= SMALL_BLIND;
        players.get(bigBlindIndex).bet(BIG_BLIND);
        pot +=BIG_BLIND;
        currentBet = BIG_BLIND;

        currentPlayerIndex = currentPlayerIndex = nextActiveIndex(bigBlindIndex);
        phase =GamePhase.preFlop;
        setupPlayersToAct(currentPlayerIndex);
    }

    private void setupPlayersToAct(int startIndex) 
    {
        playersToAct.clear();
        int index =startIndex;
        for (int i= 0; i< players.size(); i++) 
        {
            Player player =players.get(index);
            if (!player.isFolded() && !player.isEliminated()) 
            {
                playersToAct.add(player);
            }
            index =(index + 1) % players.size();
        }
    }

    public void handleCall() 
    {
        Player current= getCurrentPlayer();
        int callAmount =currentBet- current.getCurrentBet();
        current.bet(callAmount);
        pot +=callAmount;
        playersToAct.remove(current);
        advanceTurn();
    }

    public void handleCheck() 
    {
        Player current = getCurrentPlayer();
        current.check();
        playersToAct.remove(current);
        advanceTurn();
    }

    public void handleFold() 
    {
        Player current =getCurrentPlayer();
        current.fold();
        playersToAct.remove(current);
        advanceTurn();
    }

    public void handleRaise(int raiseAmount) 
    {
        Player current = getCurrentPlayer();
        int callAmount =currentBet -current.getCurrentBet();
        int totalAmount =callAmount + raiseAmount;
        current.bet(totalAmount);
        pot +=totalAmount;
        currentBet = current.getCurrentBet();

        playersToAct.clear();
        int nextIndex =(currentPlayerIndex + 1) %players.size();
        for (int i =0; i <players.size() - 1;i++) 
        {
            Player player = players.get(nextIndex);
            if (!player.isFolded()) 
            {
                playersToAct.add(player);
            }
            nextIndex= (nextIndex + 1) % players.size();
        }

        advanceTurn();
    }

    private void advanceTurn() 
    {
        int activePlayers = 0;
        for (Player player : players) 
        {
            if (!player.isFolded()) 
            {
                activePlayers++;

            }
        }

        if (activePlayers ==1) 
        {
            phase =GamePhase.showdown;
            determineWinner();
            return;
        }

        if (playersToAct.isEmpty()) 
        {
            advancePhase();
            return;
        }

        currentPlayerIndex= players.indexOf(playersToAct.get(0));
    }

    private void advancePhase() 
    {
        currentBet= 0;
        for (Player player: players) 
        {
            player.resetBet();
        }

        switch (phase) 
        {
            case preFlop:
                for (int i =0; i<3;i++) 
                {
                    communityCards.addCard(deck.deal());
                }
                phase =GamePhase.flop;
                break;
            case flop:
                communityCards.addCard(deck.deal());
                phase= GamePhase.turn;
                break;
            case turn:
                communityCards.addCard(deck.deal());
                phase = GamePhase.river;
                break;
            case river:
                phase =GamePhase.showdown;
                determineWinner();
                return;
            default:
                return;
        }

        int startIndex =(dealerIndex + 1)% players.size();
        while (players.get(startIndex).isFolded() ||players.get(startIndex).isEliminated()) 
        {
            startIndex =(startIndex + 1)% players.size();
        }
        currentPlayerIndex =startIndex;
        setupPlayersToAct(startIndex);
    }

    private int nextActiveIndex(int fromIndex)
    {
        int index= (fromIndex +1) % players.size();
        for (int i=0; i< players.size();i++)
        {
            if ( !players.get(index).isEliminated())
            {
                return index;
            }
            index=(index +1)% players.size();
        }
        return fromIndex;
    }

    public Player determineWinner() 
    {
        Player winner= null;
        HandRank bestRank= null;
        ArrayList<Card> community =communityCards.getCards();

        for (Player player : players) 
            {
            if (!player.isFolded()) 
            {
                ArrayList<Card> allCards = new ArrayList<Card>(community);
                allCards.addAll(player.getHand().getCards());
                HandRank rank = HandEvaluator.evaluate(allCards);

                if (bestRank == null || rank.compareTo(bestRank) > 0) 
                {
                    bestRank = rank;
                    winner = player;
                }
            }
        }

        if (winner != null) 
        {
            lastPotAmount =pot;
            winner.addChips(pot);
            pot= 0;
            lastWinner = winner;
        }

        dealerIndex =(dealerIndex+ 1)% players.size();
        return winner;
    }

    public boolean canCheck() 
    {
        return getCurrentPlayer().getCurrentBet()== currentBet;
    }

    public int getCallAmount() 
    {
        return currentBet -getCurrentPlayer().getCurrentBet();
    }

    public Player getCurrentPlayer()      
    { 
        return players.get(currentPlayerIndex); 
    }
    public int getCurrentPlayerIndex() 
    { 
        return currentPlayerIndex; 
    }
    public ArrayList<Player> getPlayers() 
    { 
        return players; 
    }
    public Hand getCommunityCards()       
    { 
        return communityCards; 
    }
    public int getPot()              
    { 
        return pot; 
    }
    public int getCurrentBet()            
    { 
        return currentBet; 
    }
    public int getLastPotAmount()         
    { 
        return lastPotAmount; 
    }
    public GamePhase getPhase()           
    { 
        return phase; 
    }
    public int getDealerIndex()           
    { 
        return dealerIndex; 
    }
    public Player getLastWinner()         
    { 
        return lastWinner; 
    }
    
}