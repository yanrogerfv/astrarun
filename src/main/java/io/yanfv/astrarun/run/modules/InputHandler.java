package io.yanfv.astrarun.run.modules;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

/**
 * Input Handler: Uses a HashSet for non-blocking multi-key response.
 */
public class InputHandler extends KeyAdapter {
    private final Set<Integer> activeKeys = new HashSet<>();

    public boolean isPressed(int keyCode) {
        return activeKeys.contains(keyCode);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        activeKeys.add(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        activeKeys.remove(e.getKeyCode());
    }
}