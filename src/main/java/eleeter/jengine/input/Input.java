package eleeter.jengine.input;

import java.awt.AWTException;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.SwingUtilities;

public class Input
{
    private static final int KEY_COUNT = 65536;

    private final Component component;
    private final boolean[] keysDown = new boolean[KEY_COUNT];
    private final boolean[] keysPressedBuffer = new boolean[KEY_COUNT];
    private final boolean[] keysJustPressed = new boolean[KEY_COUNT];

    private double mouseDeltaX;
    private double mouseDeltaY;
    private double pendingDeltaX;
    private double pendingDeltaY;

    private boolean cursorLocked = true;
    private final Robot robot;
    private final Cursor blankCursor;

    public Input(Component component, Component secondaryComponent)
    {
        this.component = component;
        component.setFocusable(true);
        component.setFocusTraversalKeysEnabled(false);
        component.requestFocus();

        Robot robotInstance = null;
        try
        {
            robotInstance = new Robot();
        } catch (AWTException ignored)
        {
        }
        this.robot = robotInstance;

        BufferedImage cursorImg = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        this.blankCursor = Toolkit.getDefaultToolkit().createCustomCursor(cursorImg, new Point(0, 0), "blank");

        applyCursorState();

        KeyAdapter keyAdapter = new KeyAdapter()
        {
            @Override
            public void keyPressed(KeyEvent e)
            {
                int code = e.getKeyCode();
                if (code >= 0 && code < KEY_COUNT)
                {
                    synchronized (Input.this)
                    {
                        if (!keysDown[code])
                        {
                            keysPressedBuffer[code] = true;
                        }
                        keysDown[code] = true;
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e)
            {
                int code = e.getKeyCode();
                if (code >= 0 && code < KEY_COUNT)
                {
                    synchronized (Input.this)
                    {
                        keysDown[code] = false;
                    }
                }
            }
        };

        component.addKeyListener(keyAdapter);
        if (secondaryComponent != null)
        {
            secondaryComponent.setFocusTraversalKeysEnabled(false);
            secondaryComponent.addKeyListener(keyAdapter);
        }

        component.addFocusListener(new FocusAdapter()
        {
            @Override
            public void focusLost(FocusEvent e)
            {
                synchronized (Input.this)
                {
                    Arrays.fill(keysDown, false);
                    Arrays.fill(keysPressedBuffer, false);
                    Arrays.fill(keysJustPressed, false);
                }
            }
        });

        MouseAdapter mouseAdapter = new MouseAdapter()
        {
            @Override
            public void mousePressed(MouseEvent e)
            {
                component.requestFocus();
                if (!cursorLocked)
                {
                    setCursorLocked(true);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e)
            {
                handleMouse(e);
            }

            @Override
            public void mouseDragged(MouseEvent e)
            {
                handleMouse(e);
            }

            private void handleMouse(MouseEvent e)
            {
                if (!cursorLocked || robot == null || !component.isShowing())
                {
                    return;
                }

                Point center = new Point(component.getWidth() / 2, component.getHeight() / 2);
                SwingUtilities.convertPointToScreen(center, component);

                int dx = e.getXOnScreen() - center.x;
                int dy = e.getYOnScreen() - center.y;

                if (dx == 0 && dy == 0)
                {
                    return;
                }

                synchronized (Input.this)
                {
                    pendingDeltaX += dx;
                    pendingDeltaY += dy;
                }
                robot.mouseMove(center.x, center.y);
            }
        };

        component.addMouseListener(mouseAdapter);
        component.addMouseMotionListener(mouseAdapter);
    }

    public synchronized void update()
    {
        System.arraycopy(this.keysPressedBuffer, 0, this.keysJustPressed, 0, KEY_COUNT);
        Arrays.fill(this.keysPressedBuffer, false);
        this.mouseDeltaX = this.pendingDeltaX;
        this.mouseDeltaY = this.pendingDeltaY;
        this.pendingDeltaX = 0;
        this.pendingDeltaY = 0;
    }

    public synchronized boolean isKeyDown(int keyCode)
    {
        if (keyCode >= 0 && keyCode < KEY_COUNT)
        {
            return this.keysDown[keyCode];
        }
        return false;
    }

    public synchronized boolean isKeyPressed(int keyCode)
    {
        if (keyCode >= 0 && keyCode < KEY_COUNT)
        {
            return this.keysJustPressed[keyCode];
        }
        return false;
    }

    public synchronized double getDeltaX()
    {
        return this.mouseDeltaX;
    }

    public synchronized double getDeltaY()
    {
        return this.mouseDeltaY;
    }

    public boolean isCursorLocked()
    {
        return this.cursorLocked;
    }

    public void setCursorLocked(boolean locked)
    {
        this.cursorLocked = locked;
        applyCursorState();
    }

    private void applyCursorState()
    {
        this.component.setCursor(this.cursorLocked ? this.blankCursor : Cursor.getDefaultCursor());
    }
}
