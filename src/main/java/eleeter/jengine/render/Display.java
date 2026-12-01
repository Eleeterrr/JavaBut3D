package eleeter.jengine.render;

import javax.swing.JFrame;
import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

public class Display
{
    private final JFrame frame;
    private final Canvas canvas;
    private final BufferedImage image;
    private final int[] pixels;
    private final BufferStrategy bufferStrategy;

    public Display(int width, int height, String title)
    {
        this.frame = new JFrame(title);
        this.frame.setFocusTraversalKeysEnabled(false);
        this.canvas = new Canvas();
        this.canvas.setFocusable(true);
        this.canvas.setFocusTraversalKeysEnabled(false);
        Dimension size = new Dimension(width, height);
        this.canvas.setPreferredSize(size);
        this.canvas.setMaximumSize(size);
        this.canvas.setMinimumSize(size);

        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame.setResizable(true);
        this.frame.add(this.canvas);
        this.frame.pack();
        this.frame.setLocationRelativeTo(null);
        this.frame.setVisible(true);

        this.canvas.createBufferStrategy(2);
        this.bufferStrategy = this.canvas.getBufferStrategy();

        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        this.pixels = ((DataBufferInt) this.image.getRaster().getDataBuffer()).getData();
    }

    public void swapBuffers(int[] sourcePixels)
    {
        System.arraycopy(sourcePixels, 0, this.pixels, 0, this.pixels.length);
        Graphics javaGraphics = this.bufferStrategy.getDrawGraphics();
        javaGraphics.drawImage(this.image, 0, 0, this.canvas.getWidth(), this.canvas.getHeight(), null);
        javaGraphics.dispose();
        bufferStrategy.show();
    }

    public Canvas getCanvas()
    {
        return this.canvas;
    }

    public JFrame getFrame()
    {
        return this.frame;
    }
}
