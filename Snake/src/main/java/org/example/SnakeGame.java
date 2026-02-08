package org.example;

/**
 * The {@code SnakeGame} class contains the main entry point of the program.
 * <p>
 * It is responsible for creating the {@link GameFrame}, which initializes
 * and displays the Snake game window.
 * </p>
 */
public class SnakeGame {

    /**
     * The main method that launches the Snake game.
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        new GameFrame();
    }
}