package io.yanfv.astrarun.run.modules;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Physics-enabled Player Entity.
 * Uses vectors for velocity and acceleration to simulate space movement.
 */
public class PlayerShip {
    public double x, y;
    double velX, velY;
    double angle = -Math.PI / 2; // Pointing Up

    final InputHandler inputHandler;

    final double ACCEL = 0.25; // Acceleration per tick when thrusting
    final double DRAG = 0.98; // "Space Friction" for playability
    final double ROTATION_SPEED = 0.1;

    private static final int MAX_PARTICLES = 220;
    private static final int PARTICLES_PER_TICK = 6;
    private final List<Particle> particles = new ArrayList<>(MAX_PARTICLES);
    private final Random rng = new Random();

    public PlayerShip(double x, double y, InputHandler inputHandler) {
        this.x = x;
        this.y = y;
        this.inputHandler = inputHandler;
    }

    public void update(InputHandler input) {
        // Rotation
        if (input.isPressed(KeyEvent.VK_LEFT)) angle -= ROTATION_SPEED;
        if (input.isPressed(KeyEvent.VK_RIGHT)) angle += ROTATION_SPEED;
        if (input.isPressed(KeyEvent.VK_DOWN)) {
            velX *= 0.92;
            velY *= 0.92;
        }

        // Thrust
        if (input.isPressed(KeyEvent.VK_UP)) {
            velX += Math.cos(angle) * ACCEL;
            velY += Math.sin(angle) * ACCEL;
            spawnThrusterParticles();
        }

        // Nitro Boost (Spacebar) - Makes the player a little bit faster when holding space, but with more drag to balance it out. Also adds a bright flare effect.
        if (input.isPressed(KeyEvent.VK_SPACE)) {
            velX += Math.cos(angle) * (1.8);
            velY += Math.sin(angle) * (1.8);
            spawnBlueThrusterParticles();
        }

        // Speed Cap (Optional, can be removed for more "realistic" space physics)
        double speed = Math.hypot(velX, velY);
        double maxSpeed = 12.0;
        if (speed > maxSpeed) {
            double scale = maxSpeed / speed;
            velX *= scale;
            velY *= scale;
        }

        // Apply Velocity
        x += velX;
        y += velY;

        // Apply Drag (Minimize GC by avoiding new Vector objects)
        velX *= DRAG;
        velY *= DRAG;

        updateParticles();
    }

    public void render(Graphics2D g) {
        renderParticles(g);

        AffineTransform old = g.getTransform();

        g.translate(x, y);
        g.rotate(angle);

        // Draw Ship (Vector Shape)
        g.setColor(new Color(0, 200, 255));
        int[] px = {15, -10, -5, -10};
        int[] py = {0, 10, 0, -10};
        g.fillPolygon(px, py, 4);

        // Thruster nozzle glow when boosting
        if (inputHandler.isPressed(KeyEvent.VK_UP)) {
            g.setColor(new Color(255, 170, 60, 230));
            g.fillOval(-16, -4, 10, 8);
        }

        g.setTransform(old);
    }

    private void spawnThrusterParticles() {
        double backX = -Math.cos(angle);
        double backY = -Math.sin(angle);

        double nozzleX = x + backX * 12.0;
        double nozzleY = y + backY * 12.0;

        for (int i = 0; i < PARTICLES_PER_TICK; i++) {
            double spread = (rng.nextDouble() - 0.5) * 0.45;
            double dir = angle + Math.PI + spread;

            double speed = 2.8 + rng.nextDouble() * 2.4;
            double vx = Math.cos(dir) * speed + (rng.nextDouble() - 0.5) * 0.7;
            double vy = Math.sin(dir) * speed + (rng.nextDouble() - 0.5) * 0.7;

            float life = 18f + rng.nextFloat() * 12f;
            float size = 6.5f + rng.nextFloat() * 4.5f;

            particles.add(new Particle(nozzleX, nozzleY, vx, vy, life, size));
        }

        int overflow = particles.size() - MAX_PARTICLES;
        if (overflow > 0) {
            particles.subList(0, overflow).clear();
        }
    }

    private void spawnBlueThrusterParticles() {
        double backX = -Math.cos(angle);
        double backY = -Math.sin(angle);

        double nozzleX = x + backX * 12.0;
        double nozzleY = y + backY * 12.0;

        for (int i = 0; i < PARTICLES_PER_TICK; i++) {
            double spread = (rng.nextDouble() - 0.5) * 0.35;
            double dir = angle + Math.PI + spread;

            double speed = 3.5 + rng.nextDouble() * 3.0;
            double vx = Math.cos(dir) * speed + (rng.nextDouble() - 0.5) * 0.9;
            double vy = Math.sin(dir) * speed + (rng.nextDouble() - 0.5) * 0.9;

            float life = 22f + rng.nextFloat() * 14f;
            float size = 8f + rng.nextFloat() * 6f;

            particles.add(new Particle(nozzleX, nozzleY, vx, vy, life, size));
        }

        int overflow = particles.size() - MAX_PARTICLES;
        if (overflow > 0) {
            particles.subList(0, overflow).clear();
        }
    }

    private void updateParticles() {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x += p.vx;
            p.y += p.vy;

            p.vx *= 0.95;
            p.vy *= 0.95;

            p.life -= 1f;
            p.size *= 0.97f;

            if (p.life <= 0 || p.size < 0.8f) {
                it.remove();
            }
        }
    }

    private void renderParticles(Graphics2D g) {
        for (Particle p : particles) {
            float t = p.life / p.maxLife;

            int r = (int) (80 + 175 * t);
            int gr = (int) (140 + 90 * t);
            int b = (int) (255 - 90 * t);
            int a = (int) (25 + 185 * t);

            g.setColor(new Color(clamp(r), clamp(gr), clamp(b), clamp(a)));

            int d = (int) p.size;
            int px = (int) (p.x - d / 2.0);
            int py = (int) (p.y - d / 2.0);
            g.fillOval(px, py, d, d);
        }
    }

    private int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static final class Particle {
        double x, y;
        double vx, vy;
        float life;
        final float maxLife;
        float size;

        Particle(double x, double y, double vx, double vy, float life, float size) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.life = life;
            this.maxLife = life;
            this.size = size;
        }
    }
}