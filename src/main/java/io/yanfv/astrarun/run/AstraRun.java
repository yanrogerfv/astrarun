package io.yanfv.astrarun.run;

import io.yanfv.astrarun.run.modules.GameState;
import io.yanfv.astrarun.run.modules.InputHandler;
import io.yanfv.astrarun.run.modules.PlayerShip;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferStrategy;
import java.util.Random;

/**
 * Astra-Run: A high-performance 2D Space Racing Engine.
 * Engineered by Alpha.
 * * Architecture:
 * - Active Rendering via BufferStrategy (Double Buffering).
 * - Non-blocking Input System (KeySet).
 * - Fixed-Update/Variable-Render Game Loop.
 * - Vector-based Physics with dampening.
 */
public class AstraRun extends Canvas implements Runnable {
    // --- Constants ---
    private static final String TITLE = "Astra Run | Alpha";
    private static final int WIDTH = 1920;
    private static final int HEIGHT = 1080;
    private static final double TARGET_FPS = 60.0;
    private static final double NS_PER_TICK = 1_000_000_000.0 / TARGET_FPS;

    // --- Engine State ---
    private boolean running = false;
    private Thread gameThread;
    private final InputHandler input = new InputHandler();
    private GameState currentState = GameState.PLAYING;

    // --- Entities ---
    private final PlayerShip player;

    // --- Configurations ---
    private boolean showDebug = false; // Toggle for internal performance metrics
    private int starCount = 500; // Number of stars in the background (for future dynamic generation)

    public AstraRun() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        addKeyListener(input);
        setFocusable(true);

        // Initialize Player with starting position and physics properties
        player = new PlayerShip(WIDTH / 2.0, HEIGHT / 2.0, input);
    }

    /**
     * Entry point: Initializes the window and starts the engine thread.
     */
    public static void main() {
        JFrame frame = new JFrame(TITLE);
        AstraRun game = new AstraRun();

        frame.setLayout(new BorderLayout());
        frame.add(game, BorderLayout.CENTER);
        frame.pack();
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        game.start();
    }

    private synchronized void start() {
        if (running) return;
        running = true;
        gameThread = new Thread(this, "AstraRun_MainLoop");
        gameThread.start();
    }

    /**
     * The "Magical" Game Loop.
     * Uses System.nanoTime() for high-precision delta time.
     * Implements "Catch-up" logic to ensure physics stability regardless of render lag.
     */
    @Override
    public void run() {
        long lastTime = System.nanoTime();
        double delta = 0;
        int frames = 0;
        int ticks = 0;
        long timer = System.currentTimeMillis();

        // Establish Active Rendering Strategy
        createBufferStrategy(4); // Triple buffering for maximum smoothness
        BufferStrategy bs = getBufferStrategy();

        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / NS_PER_TICK;
            lastTime = now;

            while (delta >= 1) {
                update(); // Logic/Physics Tick
                ticks++;
                delta--;
            }

            render(bs); // Rendering Frame
            frames++;

            // Performance Monitor (Internal Output)
            if (System.currentTimeMillis() - timer > 1000) {
                timer += 1000;
                System.out.println("Performance: " + ticks + " Ticks, " + frames + " FPS");
                frames = 0;
                ticks = 0;
            }
        }
    }

    private void update() {
        if (currentState == GameState.PLAYING) {
            player.update(input);

            // Screen Wrapping Logic (Modularized for Space)
            if (player.x < 0) player.x = WIDTH;
            if (player.x > WIDTH) player.x = 0;
            if (player.y < 0) player.y = HEIGHT;
            if (player.y > HEIGHT) player.y = 0;
        }
    }

    private void render(BufferStrategy bs) {
        Graphics2D g = (Graphics2D) bs.getDrawGraphics();

        // Enable Anti-aliasing for that "Alpha" polish
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Clear Screen
        g.setColor(new Color(10, 10, 25)); // Deep Space Blue
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Draw Starfield Background (Static for now, Parallax later)
        drawStarfield(g);

        if (currentState == GameState.PLAYING) {
            player.render(g);
        }

        g.dispose();
        bs.show();
    }

    private void drawStarfield(Graphics2D g) {
        g.setColor(Color.WHITE);
        // Deterministic stars based on coordinates (Simple optimization over random allocation)

        Random rng = new Random(42); // Fixed seed for consistent star placement

        for (int i = 0; i < starCount; i++) {
            int x = (i * rng.nextInt()) % WIDTH;
            int y = (i * rng.nextInt()) % HEIGHT;
            g.fillOval(x, y, 2, 2);
        }
    }

    public class Options {
        public enum Resolution {
            STELLAR, ORBIT, HYPER
        }

        public enum Profile {
            PERFORMANCE, BALANCED, QUALITY
        }

        public enum Debug {
            ENABLED, DISABLED
        }

        public enum Difficulty {
            EASY, NORMAL, HARD
        }
    }

}
