import java.awt.*;
import java.io.*;
import javax.swing.*;

public class PokerFrame extends JFrame 
{

    private GamePanel gamePanel;
    private ControlPanel controlPanel;
    private PokerClient client;

    public PokerFrame(PokerClient client) 
    {
        super("Texas Hold'em Poker");
        this.client =client;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        gamePanel = new GamePanel();
        controlPanel = new ControlPanel(client);
        add(gamePanel,BorderLayout.CENTER);
        add(controlPanel,BorderLayout.SOUTH);
        setupMenuBar();
        pack();
    }

    private void setupMenuBar() 
    {
        JMenuBar menuBar =new JMenuBar();

        JMenu gameMenu =new JMenu("Game");

        JMenuItem saveItem=new JMenuItem("Save Game");
        JMenuItem loadItem =new JMenuItem("Load Game");
        JMenuItem quitItem=new JMenuItem("Quit");

        saveItem.addActionListener(e ->saveGame());
        loadItem.addActionListener(e ->loadGame());
        quitItem.addActionListener(e -> 
        {
            int confirm =JOptionPane.showConfirmDialog(this,"Are you sure you want to quit?","Quit", JOptionPane.YES_NO_OPTION);
            if (confirm==JOptionPane.YES_OPTION) 
            {
                System.exit(0);
            }
        });

        gameMenu.add(saveItem);
        gameMenu.add(loadItem);
        gameMenu.addSeparator();
        gameMenu.add(quitItem);
        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    private void saveGame() 
    {
        JFileChooser chooser =new JFileChooser();
        chooser.setDialogTitle("Save Game");
        int result =chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) 
        {
            File file =chooser.getSelectedFile();
            try 
            {
                ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file));
                out.writeObject(gamePanel.getGame());
                out.close();
                JOptionPane.showMessageDialog(this,"Game saved successfully!","Save Game",JOptionPane.INFORMATION_MESSAGE);
            } 
            catch (IOException e) 
            {
                JOptionPane.showMessageDialog(this,"Error saving game: " + e.getMessage(),"Save Error",JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadGame() 
    {
        JFileChooser chooser =new JFileChooser();
        chooser.setDialogTitle("Load Game");
        int result= chooser.showOpenDialog(this);

        if (result ==JFileChooser.APPROVE_OPTION) 
        {
            File file = chooser.getSelectedFile();
            try 
            {
                ObjectInputStream in = new ObjectInputStream(new FileInputStream(file));
                PokerGame loadedGame = (PokerGame) in.readObject();
                in.close();
                updateGameState(loadedGame, client.getPlayerIndex());
                JOptionPane.showMessageDialog(this,"Game loaded successfully!","Load Game",JOptionPane.INFORMATION_MESSAGE);
            } 
            catch (IOException | ClassNotFoundException e) 
            {
                JOptionPane.showMessageDialog(this,
                    "Error loading game: " + e.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void updateGameState(PokerGame game, int playerIndex) 
    {
        gamePanel.updateGame(game, playerIndex);
        controlPanel.updateInfo(game, playerIndex);
    }

    public void enableControls(boolean enabled) 
    {
        controlPanel.enableControls(enabled);
    }
    public void setStatusMessage(String message) 
    {
        controlPanel.setStatusMessage(message);
    }
}