package edu.neumont.csc150.service;

import edu.neumont.csc150.model.misc.Vector3;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.robot.Robot;
import javafx.stage.Window;

import java.util.HashSet;
import java.util.Set;

public class UserInput implements Injectable {
    private volatile KeyCode keyPressed;
    private final Set<KeyCode> keyDown = new HashSet<>();
    private volatile KeyCode keyUp;

    private volatile MouseEvent leftMouse;
    private volatile MouseEvent middleMouse;
    private volatile MouseEvent rightMouse;
    private double mouseDeltaX;
    private double mouseDeltaY;
    private double lastMouseX;
    private double lastMouseY;
    private boolean hasLastMouse = false;
    public volatile boolean lockMouse = false;
    private Robot robot;

    private final Scene scene;

    public UserInput(Scene scene) {
        this.scene = scene;
    }

    @Override
    public void startService() {
        startKeyboardService();
        startMouseService();
        robot = new Robot();
        scene.setCursor(Cursor.NONE);
    }

    @Override
    public void stopService() {}

    private void startMouseService() {
        scene.setOnMousePressed((event) -> {
            switch (event.getButton()) {
                case PRIMARY -> leftMouse = event;
                case MIDDLE -> middleMouse = event;
                case SECONDARY -> rightMouse = event;
            }
        });

        scene.setOnMouseReleased((event) -> {
            switch (event.getButton()) {
                case PRIMARY -> leftMouse = event;
                case MIDDLE -> middleMouse = event;
                case SECONDARY -> rightMouse = event;
            }
        });

        scene.setOnMouseMoved(this::handleMouseMotion);
        scene.setOnMouseDragged(this::handleMouseMotion);
    }

    private void handleMouseMotion(MouseEvent event) {
        double x = event.getScreenX();
        double y = event.getScreenY();

        if (hasLastMouse) {
            synchronized (this) {
                mouseDeltaX += x - lastMouseX;
                mouseDeltaY += y - lastMouseY;
            }
        }
        lastMouseX = x;
        lastMouseY = y;
        hasLastMouse = true;

        if (lockMouse && robot != null) {
            Window window = scene.getWindow();
            double centerX = window.getX() + window.getWidth() / 2.0;
            double centerY = window.getY() + window.getHeight() / 2.0;
            // Only warp once the cursor has drifted, so the warp's own move event is a no-op.
            if (Math.abs(x - centerX) > 50 || Math.abs(y - centerY) > 50) {
                robot.mouseMove(centerX, centerY);
                lastMouseX = centerX;
                lastMouseY = centerY;
            }
        }
    }

    public synchronized boolean mouseLocked() {
        return lockMouse;
    }

    public synchronized MouseEvent getLeftMouse() {
        return leftMouse;
    }

    public synchronized MouseEvent getMiddleMouse() {
        return middleMouse;
    }

    public synchronized MouseEvent getRightMouse() {
        return rightMouse;
    }

    public synchronized Vector3 getMouseMovement() {
        Vector3 mouse = new Vector3((int) mouseDeltaX, (int) mouseDeltaY, 0);
        mouseDeltaX -= (int) mouseDeltaX;
        mouseDeltaY -= (int) mouseDeltaY;
        return mouse;
    }

    private synchronized void startKeyboardService() {
        scene.setOnKeyPressed((event) -> {
            keyPressed = event.getCode();
            keyDown.add(keyPressed);
        });

        scene.setOnKeyReleased((event) -> {
            keyUp = event.getCode();
            keyDown.remove(keyUp);
        });
    }

    public synchronized char getKeyPressed() {
        if (keyPressed == null)
            return KeyCode.CLEAR.getChar().charAt(0);

        char key = keyPressed.getChar().charAt(0);

        keyPressed = null;

        return key;
    }

    public synchronized Set<KeyCode> getKeyDown() {
        return new HashSet<>(keyDown);
    }

    public synchronized char getKeyUp() {
        if (keyUp == null)
            return KeyCode.CLEAR.getChar().charAt(0);

        char key = keyUp.getChar().charAt(0);

        keyUp = null;

        return key;
    }
}
