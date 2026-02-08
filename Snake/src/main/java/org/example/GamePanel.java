package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * The {@code GamePanel} class manages all gameplay logic, rendering,
 * user input, and real-time updates for the Snake game.
 * <p>
 * This class is attached to a {@link GameFrame} and is responsible for:
 * </p>
 * <ul>
 *     <li>Drawing the snake, apples, and score</li>
 *     <li>Tracking and updating the snake's body position</li>
 *     <li>Detecting collisions with walls, apples, and itself</li>
 *     <li>Managing game state transitions (running vs game over)</li>
 *     <li>Receiving key events for directional movement</li>
 * </ul>
 * <p>
 * The game updates are driven by a Swing {@link Timer}, whose speed
 * (delay in ms) is determined by the difficulty selected in {@link GameFrame}.
 * </p>
 */
public class GamePanel extends JPanel implements ActionListener {

    /** Width of the game screen in pixels. */
    static final int SCREEN_WIDTH = 600;

    /** Height of the game screen in pixels. */
    static final int SCREEN_HEIGHT = 600;

    /** Size of a grid unit in the game. */
    static final int UNIT_SIZE = 25;

    /** Maximum number of units possible on the board. */
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / UNIT_SIZE;

    /** Easy mode update speed (ms delay). */
    public static final int DELAY = 75;

    /** Hard mode update speed (ms delay). */
    public static final int DELAY2 = 50;

    /** Pain mode update speed (ms delay). */
    public static final int DELAY3 = 10;

    /** X-coordinates of the snake's body parts. */
    final int[] x = new int[GAME_UNITS];

    /** Y-coordinates of the snake's body parts. */
    final int[] y = new int[GAME_UNITS];

    /** Number of snake body parts. */
    int bodyParts = 6;

    /** Number of apples eaten. */
    int applesEaten;

    /** X-location of apple. */
    int appleX;

    /** Y-location of apple. */
    int appleY;

    /** X-location of poison apple. */
    int apple2X;

    /** Y-location of poison apple. */
    int apple2Y;

    /** Current movement direction (U, D, L, R). */
    char direction = 'R';

    /** Whether the game is currently running. */
    boolean running = false;

    /** Game timer controlling update speed. */
    Timer timer;

    /** Random number generator used for placing apples. */
    Random random;

    /** The update delay chosen by the difficulty menu. */
    private final int chosenDelay;

    /** Restart button shown when the game ends. */
    private JButton restartButton;

    /**
     * Creates a new {@code GamePanel}, prepares graphics settings,
     * registers keyboard input, and uses the passed difficulty delay
     * to configure game speed.
     *
     * @param delay the update interval (ms) based on chosen difficulty
     */
    public GamePanel(int delay) {
        this.chosenDelay = delay;
        this.random = new Random();

        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());

        startGame();
    }

    /**
     * Starts the game by initializing the snake, generating apples,
     * enabling the running state, and starting the timer.
     */
    public void startGame() {
        initializeSnake();
        newApple();
        poisonApple();
        running = true;

        timer = new Timer(chosenDelay, this);
        timer.start();
    }

    /**
     * Initializes the snake so the game does not begin in a self-collision state.
     * The head is placed at the center, and body parts extend to the left.
     */
    private void initializeSnake() {
        x[0] = SCREEN_WIDTH / 2;
        y[0] = SCREEN_HEIGHT / 2;

        for (int i = 1; i < bodyParts; i++) {
            x[i] = x[0] - (i * UNIT_SIZE);
            y[i] = y[0];
        }
    }

    /** {@inheritDoc} */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    /**
     * Renders apples, snake segments, and score during gameplay.
     * If the game has ended, the Game Over text is shown instead.
     *
     * @param g the Graphics object used to render
     */
    public void draw(Graphics g) {
        if (running) {

            // Draw regular apple
            g.setColor(Color.RED);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // Draw poison apple
            g.setColor(Color.GREEN);
            g.fillOval(apple2X, apple2Y, UNIT_SIZE, UNIT_SIZE);

            // Draw snake
            for (int i = 0; i < bodyParts; i++) {
                g.setColor(new Color(
                        random.nextInt(255),
                        random.nextInt(255),
                        random.nextInt(255)
                ));
                g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
            }

            // Draw score
            g.setColor(Color.RED);
            g.setFont(new Font("Times New Roman", Font.BOLD, 40));
            FontMetrics metrics = getFontMetrics(g.getFont());

            g.drawString(
                    "Score: " + applesEaten,
                    (SCREEN_WIDTH - metrics.stringWidth("Score: " + applesEaten)) / 2,
                    g.getFont().getSize()
            );

        } else {
            gameOver(g);
        }
    }

    /**
     * Shows a restart button centered below the Game Over text.
     * Clicking it closes the window and opens a new {@link GameFrame}.
     */
    private void showRestartButton() {
        if (restartButton != null) return; // prevent duplicates

        restartButton = new JButton("Restart");
        restartButton.setFocusable(false);

        restartButton.setBounds(
                (SCREEN_WIDTH / 2) - 75,
                (SCREEN_HEIGHT / 2) + 100,
                150,
                40
        );

        restartButton.addActionListener(e -> {
            SwingUtilities.getWindowAncestor(this).dispose();
            new GameFrame();
        });

        this.setLayout(null);
        this.add(restartButton);
        this.repaint();
    }

    /**
     * Draws the Game Over message and final score,
     * then overlays a Restart button.
     *
     * @param g the Graphics object used for rendering
     */
    public void gameOver(Graphics g) {
        g.setColor(Color.RED);
        g.setFont(new Font("Times New Roman", Font.BOLD, 40));

        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString(
                "Score: " + applesEaten,
                (SCREEN_WIDTH - metrics1.stringWidth("Score: " + applesEaten)) / 2,
                g.getFont().getSize()
        );

        g.setFont(new Font("Times New Roman", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g.getFont());

        g.drawString(
                "Game Over",
                (SCREEN_WIDTH - metrics2.stringWidth("Game Over")) / 2,
                SCREEN_HEIGHT / 2
        );

        showRestartButton();
    }

    /** Generates a new apple location on the grid. */
    public void newApple() {
        appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
    }

    /** Generates a poison apple location. */
    public void poisonApple() {
        apple2X = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        apple2Y = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
    }

    /** Moves the snake one step forward based on current direction. */
    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U': y[0] -= UNIT_SIZE; break;
            case 'D': y[0] += UNIT_SIZE; break;
            case 'L': x[0] -= UNIT_SIZE; break;
            case 'R': x[0] += UNIT_SIZE; break;
        }
    }

    /**
     * Checks collisions with apples and poison apples.
     * Eating an apple increases score; poison ends the game.
     */
    public void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
        if (x[0] == apple2X && y[0] == apple2Y) {
            running = false;
        }
    }

    /**
     * Detects collisions with walls or self-body.
     * Ends the game if a collision is detected.
     */
    public void checkCollisions() {
        // Self-collision
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
                break;
            }
        }

        // Wall collisions
        if (x[0] < 0 || x[0] >= SCREEN_WIDTH ||
                y[0] < 0 || y[0] >= SCREEN_HEIGHT) {
            running = false;
        }

        if (!running) {
            timer.stop();
        }
    }

    /** {@inheritDoc} */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    /**
     * Key listener that updates movement direction
     * while preventing instant 180-degree reversal.
     */
    public class MyKeyAdapter extends KeyAdapter {

        /** {@inheritDoc} */
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {

                case KeyEvent.VK_LEFT:
                    if (direction != 'R') direction = 'L';
                    break;

                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') direction = 'R';
                    break;

                case KeyEvent.VK_UP:
                    if (direction != 'D') direction = 'U';
                    break;

                case KeyEvent.VK_DOWN:
                    if (direction != 'U') direction = 'D';
                    break;
            }
        }
    }
}