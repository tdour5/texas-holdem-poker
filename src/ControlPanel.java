import java.awt.*;
import javax.swing.*;

public class ControlPanel extends JPanel 
{
    private PokerClient client;
    private PokerGame game;
    private int playerIndex;

    private JButton foldButton;
    private JButton checkButton;
    private JButton callButton;
    private JButton raiseButton;
    private JTextField raiseField;
    private JLabel statusLabel;
    private JLabel chipsLabel;
    private JLabel potLabel;
    private JLabel currentBetLabel;

    public ControlPanel(PokerClient client) 
    {
        this.client =client;
        setBackground(new Color(20,70,20));
        setPreferredSize(new Dimension(900,120));
        setLayout(new BorderLayout(10,5));
        statusLabel =new JLabel("Waiting for game to start...", JLabel.CENTER);
        statusLabel.setForeground(Color.YELLOW);
        statusLabel.setFont(new Font("SansSerif",Font.BOLD, 14));
        add(statusLabel, BorderLayout.NORTH);

        JPanel infoPanel =new JPanel(new FlowLayout(FlowLayout.CENTER,30,5));
        infoPanel.setBackground(new Color(20,70,20));
        chipsLabel =new JLabel("Chips: $0");
        chipsLabel.setForeground(Color.WHITE);
        chipsLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        potLabel= new JLabel("Pot: $0");
        potLabel.setForeground(Color.WHITE);
        potLabel.setFont(new Font("SansSerif",Font.BOLD, 13));
        currentBetLabel = new JLabel("Current Bet: $0");
        currentBetLabel.setForeground(Color.WHITE);
        currentBetLabel.setFont(new Font("SansSerif",Font.BOLD, 13));
        infoPanel.add(chipsLabel);
        infoPanel.add(potLabel);
        infoPanel.add(currentBetLabel);
        add(infoPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel =new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.setBackground(new Color(20,70, 20));
        foldButton =new JButton("Fold");
        checkButton = new JButton("Check");
        callButton =new JButton("Call");
        raiseButton = new JButton("Raise");
        raiseField= new JTextField("0",6);
        foldButton.addActionListener(e -> client.sendFold());
        checkButton.addActionListener(e -> client.sendCheck());
        callButton.addActionListener(e -> client.sendCall());
        raiseButton.addActionListener(e -> 
        {
            try 
            {
                int amount = Integer.parseInt(raiseField.getText().trim());
                if (amount <= 0) 
                {
                    JOptionPane.showMessageDialog(this,"Raise amount must be greater than 0.","Invalid Raise",JOptionPane.ERROR_MESSAGE);
                    return;
                }
                client.sendRaise(amount);
            } 
            catch (NumberFormatException ex) 
            {
                JOptionPane.showMessageDialog(this,"Please enter a valid number.","Invalid Raise",JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonPanel.add(foldButton);
        buttonPanel.add(checkButton);
        buttonPanel.add(callButton);
        buttonPanel.add(new JLabel("Raise $:"));
        buttonPanel.add(raiseField);
        buttonPanel.add(raiseButton);
        add(buttonPanel, BorderLayout.SOUTH);
        enableControls(false);
    }

    public void updateInfo(PokerGame game, int playerIndex) 
    {
        this.game= game;
        this.playerIndex = playerIndex;

        Player player =game.getPlayers().get(playerIndex);
        chipsLabel.setText("Chips: $" + player.getChips());
        potLabel.setText("Pot: $" + game.getPot());
        currentBetLabel.setText("Current Bet: $" + game.getCurrentBet());
        callButton.setText("Call $" + game.getCallAmount());
        checkButton.setEnabled(game.canCheck());
        callButton.setEnabled(!game.canCheck());
    }

    public void enableControls(boolean enabled) 
    {
        foldButton.setEnabled(enabled);
        raiseButton.setEnabled(enabled);
        raiseField.setEnabled(enabled);

        if (enabled&& game !=null) 
        {
            checkButton.setEnabled(game.canCheck());
            callButton.setEnabled(!game.canCheck());
        } 
        else
        {
            checkButton.setEnabled(false);
            callButton.setEnabled(false);
        }
    }

    public void setStatusMessage(String message) 
    {
        statusLabel.setText(message);
    }
}