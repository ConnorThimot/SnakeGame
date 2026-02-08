package org.example;

import javax.swing.*;

/**
 * The {@code GameFrame} class serves as the main application window
 * for the Snake game. It is responsible for configuring the window
 * properties and embedding a {@link GamePanel} instance into the frame.
 * <p>
 * When a {@code GameFrame} is created, it prompts the player to select
 * a difficulty level (Easy, Hard, or Pain). The chosen difficulty
 * determines the update speed of the game via a delay value passed to
 * {@link GamePanel#GamePanel(int)}.
 * </p>
 */
public class GameFrame extends JFrame {

    /**
     * Constructs the main game window, prompts the player to choose a
     * difficulty level, and initializes the game panel with the selected
     * update speed.
     * <p>
     * This constructor sets the frame title, size behavior, close operation,
     * and centers the window on the screen before making it visible.
     * </p>
     */
    public GameFrame() {

        // difficulty options shown to the user
        String[] options = { "Easy", "Hard", "Pain" };

        // show selection window
        int choice = JOptionPane.showOptionDialog(
                null,
                "Choose difficulty",
                "Snake Difficulty",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        // determine delay based on selection
        int delay;
        switch (choice) {
            case 1 -> delay = GamePanel.DELAY2; // Hard
            case 2 -> delay = GamePanel.DELAY3; // Pain
            default -> delay = GamePanel.DELAY; // Easy (fallback)
        }

        // add game panel configured with chosen difficulty
        this.add(new GamePanel(delay));

        // configure frame
        this.setTitle("Snake");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
        this.pack();
        this.setVisible(true);
        this.setLocationRelativeTo(null);
    }
}