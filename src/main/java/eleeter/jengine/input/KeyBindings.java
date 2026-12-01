package eleeter.jengine.input;

import java.awt.event.KeyEvent;

public class KeyBindings
{
    public static final KeyBinding MOVE_FORWARD = new KeyBinding("Move Forward", KeyEvent.VK_W);
    public static final KeyBinding MOVE_BACKWARD = new KeyBinding("Move Backward", KeyEvent.VK_S);
    public static final KeyBinding MOVE_LEFT = new KeyBinding("Move Left", KeyEvent.VK_A);
    public static final KeyBinding MOVE_RIGHT = new KeyBinding("Move Right", KeyEvent.VK_D);
    public static final KeyBinding MOVE_UP = new KeyBinding("Move Up", KeyEvent.VK_SPACE);

    /* what's the point of this when we can go down by looking at the downside? */
    // public static final KeyBinding MOVE_DOWN = new KeyBinding("Move Down", KeyEvent.VK_SHIFT);

    public static final KeyBinding TOGGLE_WIREFRAME = new KeyBinding("Toggle Wireframe", KeyEvent.VK_F);
    public static final KeyBinding TOGGLE_CULLING = new KeyBinding("Toggle Culling", KeyEvent.VK_C);
    public static final KeyBinding TOGGLE_LIGHTING = new KeyBinding("Toggle Lighting", KeyEvent.VK_L);
    public static final KeyBinding SWITCH_MODEL = new KeyBinding("Switch Model", KeyEvent.VK_M);
    public static final KeyBinding UNLOCK_CURSOR = new KeyBinding("Unlock Cursor", KeyEvent.VK_ESCAPE);
}
