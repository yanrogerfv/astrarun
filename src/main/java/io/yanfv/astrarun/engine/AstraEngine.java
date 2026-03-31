package io.yanfv.astrarun.engine;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferStrategy;

/**
 * AstraEngine: The high-performance architectural core of Astra-Run.
 * * DESIGN DECISIONS:
 * 1. Threaded Loop: Decouples game logic from the AWT Event Dispatch Thread.
 * 2. System.nanoTime(): Provides nanosecond precision, essential for calculating
 * smooth Delta Time and avoiding "micro-stutter."
 * 3. Active Rendering: Using BufferStrategy for direct control over the video memory,
 * bypassing the standard repaint() mechanism to eliminate flickering.
 * 4. Delta Time (dt): Ensures frame-independent movement. Velocity is pixels-per-second,
 * not pixels-per-frame.
 */
public class AstraEngine implements Runnable {

    // Window Constants
    private static final String GAME_TITLE = "Astra-Run | Alpha";
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;

    // Engine State
    private Thread gameThread;
    private boolean running = false;
    private JFrame window;
    private Canvas canvas;

    // Performance Tuning
    private final double TARGET_FPS = 60.0;
    private final double OPTIMAL_TIME = 1_000_000_000 / TARGET_FPS; // Nanoseconds per frame

    public AstraEngine() {
        initializeWindow();
    }

    private void initializeWindow() {
        window = new JFrame(GAME_TITLE);
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        canvas = new Canvas();
        canvas.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        canvas.setFocusable(true);
        canvas.requestFocus();

        window.add(canvas);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    /**
     * Entry point for the Engine thread.
     */
    public synchronized void start() {
        if (running) return;
        running = true;
        gameThread = new Thread(this, "AstraRun-Core");
        gameThread.start();
    }

    public synchronized void stop() {
        if (!running) return;
        running = false;
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        long lastLoopTime = System.nanoTime();
        long lastFpsTime = 0;
        int fps = 0;

        // The "Magical" Loop
        while (running) {
            long now = System.nanoTime();
            long updateLength = now - lastLoopTime;
            lastLoopTime = now;

            // Delta Time: The ratio of actual time passed vs. our target frame time
            // Use this to scale all physics: position += velocity * deltaTime
            double delta = updateLength / ((double) OPTIMAL_TIME);

            // Update Game Logic
            update(delta);

            // Render Frame
            render();

            // FPS Counter for telemetry
            lastFpsTime += updateLength;
            fps++;
            if (lastFpsTime >= 1_000_000_000) {
                System.out.println("[Alpha-Log] Performance: " + fps + " FPS");
                lastFpsTime = 0;
                fps = 0;
            }

            // Yield to the JVM to prevent 100% CPU pinning if we are ahead of schedule
            try {
                long sleepTime = (lastLoopTime - System.nanoTime() + (long)OPTIMAL_TIME) / 1_000_000;
                if (sleepTime > 0) {
                    Thread.sleep(sleepTime);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Logic Update: All physics, input handling, and AI go here.
     * @param delta The interpolation factor for frame independence.
     */
    private void update(double delta) {
        // TODO: Implement State Pattern for Game Screens (Menu, Racing, Paused)
    }

    /**
     * Active Rendering: Utilizing Double Buffering via BufferStrategy.
     */
    private void render() {
        BufferStrategy bs = canvas.getBufferStrategy();
        if (bs == null) {
            // Triple buffering for maximum smoothness
            canvas.createBufferStrategy(3);
            return;
        }

        Graphics2D g = (Graphics2D) bs.getDrawGraphics();

        // Enable Anti-aliasing for that "Alpha" polish
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Clear Screen - Deep Space Black
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // --- Render Layer Start ---
        drawPlaceholders(g);
        // --- Render Layer End ---

        g.dispose();
        bs.show();
    }

    private void drawPlaceholders(Graphics2D g) {
        g.setColor(Color.CYAN);
        g.drawString("ASTRA-RUN CORE ONLINE", 50, 50);
        g.drawRect(WIDTH/2 - 25, HEIGHT/2 - 25, 50, 50); // Ship Placeholder
    }

    public static void main(String[] args) {
        AstraEngine engine = new AstraEngine();
        engine.start();
    }
}
