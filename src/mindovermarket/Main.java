package mindovermarket; // this file belongs to our project's package (folder)

import javax.swing.SwingUtilities; // lets us start the window on Swing's own thread
import javax.swing.UIManager;      // controls the overall "look and feel" of the window

// Main is the starting point of the whole program
public class Main {
    public static void main(String[] args) { // Java always begins running here
        SwingUtilities.invokeLater(() -> {   // Swing windows should be built on the event thread
            try {                            // changing the look can throw an error, so I use try
                // uses the same look on Windows and Mac so our screenshots match
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {          // if it fails, Java just keeps its default look
                System.out.println("Using default look and feel.");
            }
            TransactionManager manager = new TransactionManager(); // create the "brain" that holds the data
            MindOverMarketGUI window = new MindOverMarketGUI(manager); // create the window and give it the brain
            window.setVisible(true);         // actually show the window on screen
        });
    }
}
