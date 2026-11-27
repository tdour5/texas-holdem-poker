import java.awt.*;
import java.util.ArrayList;
import javax.swing.JPanel;

public class GamePanel extends JPanel 
{

    private static final int cardWidth =60;
    private static final int cardHeight =90;
    private static final int cardArc =10;
    private PokerGame game;
    private int playerIndex;

    public GamePanel() 
    {
        setBackground(new Color(35, 100, 35));
        setPreferredSize(new Dimension(900, 650));
    }

    public void updateGame(PokerGame game, int playerIndex) 
    {
        this.game =game;
        this.playerIndex =playerIndex;
        repaint();
    }
    public PokerGame getGame()
    {
        return game;
    }

    public void paintComponent(Graphics g) 
    {
        super.paintComponent(g);
        if (game == null) return;

        Graphics2D g2d = (Graphics2D) g;
        drawTable(g2d);
        drawPot(g2d);
        drawPhaseInfo(g2d);
        drawCommunityCards(g2d);
        drawPlayerHands(g2d);
    }
    private void drawTable(Graphics2D g2d) 
    {
        int w =getWidth();
        int h =getHeight();

        g2d.setColor(new Color(101, 67, 33));
        g2d.fillOval(40,40, w -80, h - 80);

        g2d.setColor(new Color(35, 120, 35));
        g2d.fillOval(60,60, w -120, h -120);
    }

    private void drawCommunityCards(Graphics2D g2d) 
    {
        ArrayList<Card> community = game.getCommunityCards().getCards();
        int totalWidth = 5 *cardWidth +4*10;
        int startX = (getWidth()- totalWidth) /2;
        int startY = getHeight()/ 2 - cardHeight /2;

        for (int i = 0; i< 5; i++) 
        {
            int x = startX + i * (cardWidth + 10);
            if (i < community.size()) 
            {
                drawCard(g2d, community.get(i),x,startY,true);
            } 
            else 
            {
                drawCardPlaceholder(g2d,x,startY);
            }
        }
    }

    private void drawPlayerHands(Graphics2D g2d) 
    {
        ArrayList<Player> players =game.getPlayers();
        int numPlayers = players.size();

        for (int i = 0; i < numPlayers; i++) 
        {
            Player player =players.get(i);
            if (player.getChips() <=0 &&player.getHand().getCards().isEmpty()) 
            {
                continue;
            }

            Point pos = getPlayerPosition(i, numPlayers);
            drawPlayerInfo(g2d, player, i, pos);

            ArrayList<Card> cards = player.getHand().getCards();
            boolean faceUp = (i == playerIndex)|| (game.getPhase() ==PokerGame.GamePhase.showdown&& !player.isFolded());

            for (int j = 0; j < cards.size(); j++) 
            {
                int cardX = pos.x -cardWidth+j* (cardWidth +5);
                int cardY = pos.y +30;
                drawCard(g2d,cards.get(j), cardX, cardY, faceUp);
            }

            if (i == game.getDealerIndex()) 
            {
                int dealerButtonx = pos.x + cardWidth + 5;
                int dealerButtony = pos.y;
                g2d.setColor(Color.WHITE);
                g2d.fillOval(dealerButtonx, dealerButtony, 22, 22);
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2d.drawString("D", dealerButtonx + 6, dealerButtony + 15);
            }
        }
    }

    private Point getPlayerPosition(int index,int numPlayers) 
    {
        int w =getWidth();
        int h=getHeight();
        double angle =(2* Math.PI *index/numPlayers) -Math.PI /2;
        int radiusX =w /2-120;
        int radiusY= h /2 -110;
        int x =(int)(w /2 +radiusX *Math.cos(angle));
        int y =(int)(h /2 +radiusY *Math.sin(angle));

        return new Point(x, y);
    }

    private void drawPlayerInfo(Graphics2D g2d, Player player, int index, Point pos) 
    {
        boolean isCurrent = (index == game.getCurrentPlayerIndex());
        Color bg = isCurrent ? new Color(200, 170, 0, 200) : new Color(0, 0, 0, 160);

        g2d.setColor(bg);
        g2d.fillRoundRect(pos.x - cardWidth, pos.y - 28, cardWidth * 2 + 10, 26, 8, 8);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif",Font.BOLD, 11));

        String label = player.getName() + "  $" + player.getChips();
        if (player.isFolded())  
        {
            label += "Folded";
        }
        if (isCurrent)
        {  
            label += "*";
        }
        g2d.drawString(label,pos.x -cardWidth+4, pos.y -10);
    }

    private void drawCard(Graphics2D g2d, Card card,int x,int y, boolean faceUp) 
    {
        if (faceUp) 
        {
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(x, y, cardWidth, cardHeight, cardArc, cardArc);
            g2d.setColor(Color.BLACK);
            g2d.drawRoundRect(x, y, cardWidth, cardHeight, cardArc, cardArc);

            boolean isRed =card.getSuit()== Suit.HEARTS|| card.getSuit() ==Suit.DIAMONDS;
            
            if (isRed) 
            {
                g2d.setColor(Color.RED);
            } 
            else 
            {
                g2d.setColor(Color.BLACK);
            }

            g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2d.drawString(card.getRankDisplay(), x+4, y+15);
            g2d.drawString(card.getSuit().getSymbol(), x+4, y+29);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 22));
            g2d.drawString(card.getRankDisplay(),x + cardWidth /2-8,y + cardHeight/ 2+ 8);

        } 
        else 
        {
            g2d.setColor(new Color(25, 25, 140));
            g2d.fillRoundRect(x, y, cardWidth, cardHeight, cardArc, cardArc);
            g2d.setColor(new Color(80, 80, 200));
            for (int i= x + 6; i<x +cardWidth -5; i += 7) 
            {
                g2d.drawLine(i, y +5, i, y+ cardHeight -5);
            }
            g2d.setColor(Color.WHITE);
            g2d.drawRoundRect(x, y, cardWidth, cardHeight, cardArc, cardArc);
        }
    }

    private void drawCardPlaceholder(Graphics2D g2d, int x, int y) 
    {
        g2d.setColor(new Color(0, 90, 0));
        g2d.fillRoundRect(x, y, cardWidth, cardHeight, cardArc, cardArc);
        g2d.setColor(new Color(0, 130, 0));
        g2d.drawRoundRect(x, y, cardWidth, cardHeight, cardArc, cardArc);
    }

    private void drawPot(Graphics2D g2d) 
    {
        int potx = getWidth() /2;
        int poty = getHeight() / 2 - cardHeight/2-35;

        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.fillRoundRect(potx -65, poty -22,130,26, 8, 8);

        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Pot:  $" + game.getPot(), potx -40, poty -3);
    }

    private void drawPhaseInfo(Graphics2D g2d) 
    {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2d.drawString("Phase: " + game.getPhase().toString(), 15, 25);

        if (game.getPhase() == PokerGame.GamePhase.showdown
                && game.getLastWinner() != null) {
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
            String msg = game.getLastWinner().getName()
                    + " wins $" + game.getLastPotAmount() + "!";
            int msgWidth = g2d.getFontMetrics().stringWidth(msg);
            g2d.drawString(msg, getWidth() / 2 - msgWidth / 2, 30);
        }
    }
}