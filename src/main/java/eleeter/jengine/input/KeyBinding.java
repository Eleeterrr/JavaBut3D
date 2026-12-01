package eleeter.jengine.input;

public class KeyBinding
{
    private final String name;
    private int keyCode;

    public KeyBinding(String name, int keyCode)
    {
        this.name = name;
        this.keyCode = keyCode;
    }

    public boolean isDown(Input input)
    {
        return input.isKeyDown(keyCode);
    }

    public boolean isPressed(Input input)
    {
        return input.isKeyPressed(keyCode);
    }

    /* keybind information that we don't need */

    /*
    public String getName()
    {
        return name;
    }

    public int getKeyCode()
    {
        return keyCode;
    }
    */

    public void setKeyCode(int keyCode)
    {
        this.keyCode = keyCode;
    }

}
