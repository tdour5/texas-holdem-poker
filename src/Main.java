import javax.swing.JOptionPane;

public class Main 
{

    public static void main(String[] args) 
    {
        String[] options ={"Start Server", "Join Game"};
        int choice =JOptionPane.showOptionDialog(null,"Welcome to Texas Hold'em Poker!\nWhat would you like to do?","Texas Hold'em Poker", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,null,options,options[0]);

        if (choice ==0) 
        {
            String input =JOptionPane.showInputDialog(null,"How many players? (2-9)","Server Setup",JOptionPane.QUESTION_MESSAGE);

            if (input ==null ||input.trim().isEmpty()) 
            {
                JOptionPane.showMessageDialog(null, "No input given. Exiting.", "Error",JOptionPane.ERROR_MESSAGE);
                return;
            }

            try 
            {
                int numPlayers =Integer.parseInt(input.trim());
                if (numPlayers <2 || numPlayers>9) 
                {
                    JOptionPane.showMessageDialog(null,"Player count must be between 2 and 9.","Error",JOptionPane.ERROR_MESSAGE);
                    return;
                }
                System.out.println("Starting server with " + numPlayers + " players.");
                new PokerServer(numPlayers).start();

            } 
            catch (NumberFormatException e) 
            {
                JOptionPane.showMessageDialog(null,
                    "Invalid input. Please enter a number.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }

        } 
        else if (choice == 1) 
        {
            String serverAddress = JOptionPane.showInputDialog(null, "Enter server IP address:\n(type 'localhost' if on the same machine)", "Join Game",JOptionPane.QUESTION_MESSAGE
            );

            if (serverAddress== null|| serverAddress.trim().isEmpty()) 
            {
                JOptionPane.showMessageDialog(null,"No address entered. Exiting.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            System.out.println("Connecting to "+ serverAddress.trim() +"...");
            new PokerClient(serverAddress.trim()).start();

        } 
        else 
        {
            System.exit(0);
        }
    }
}