package eleeter.jengine.render;

import java.util.Arrays;

public class Rasterizer
{
    private final int width;
    private final int height;
    private final int samples;
    private final int sampleWidth;
    private final int sampleHeight;
    private final int[] sampleBuffer;
    private final int[] colorBuffer;
    private final float[] depthBuffer;

    public Rasterizer(int width, int height, int samples)
    {
        if (samples < 1)
        {
            throw new IllegalArgumentException("samples must be at least 1");
        }

        this.width = width;
        this.height = height;
        this.samples = samples;
        this.sampleWidth = width * samples;
        this.sampleHeight = height * samples;
        this.sampleBuffer = new int[this.sampleWidth * this.sampleHeight];
        this.colorBuffer = new int[width * height];
        this.depthBuffer = new float[this.sampleWidth * this.sampleHeight];
    }

    public void clear(int color)
    {
        Arrays.fill(this.sampleBuffer, color);
        Arrays.fill(this.depthBuffer, Float.POSITIVE_INFINITY);
    }

    public void resolve()
    {
        int sampleCount = this.samples * this.samples;

        for (int y = 0; y < this.height; y++)
        {
            for (int x = 0; x < this.width; x++)
            {
                int r = 0;
                int g = 0;
                int b = 0;

                for (int sy = 0; sy < this.samples; sy++)
                {
                    int row = (y * this.samples + sy) * this.sampleWidth + x * this.samples;
                    for (int sx = 0; sx < this.samples; sx++)
                    {
                        int color = this.sampleBuffer[row + sx];
                        r += (color >> 16) & 0xFF;
                        g += (color >> 8) & 0xFF;
                        b += color & 0xFF;
                    }
                }

                this.colorBuffer[y * this.width + x] = (0xFF << 24) | ((r / sampleCount) << 16) | ((g / sampleCount) << 8) | (b / sampleCount);
            }
        }
    }

    public void drawTriangle(double x0, double y0, float z0, double x1, double y1, float z1, double x2, double y2, float z2, int color)
    {
        int minX = Math.max(0, (int) Math.floor(Math.min(x0, Math.min(x1, x2))));
        int maxX = Math.min(this.sampleWidth - 1, (int) Math.ceil(Math.max(x0, Math.max(x1, x2))));
        int minY = Math.max(0, (int) Math.floor(Math.min(y0, Math.min(y1, y2))));
        int maxY = Math.min(this.sampleHeight - 1, (int) Math.ceil(Math.max(y0, Math.max(y1, y2))));

        double area = edge(x0, y0, x1, y1, x2, y2);
        if (Math.abs(area) < 1e-6)
        {
            return;
        }

        boolean ccw = area > 0;

        for (int y = minY; y <= maxY; y++)
        {
            double py = y + 0.5;
            for (int x = minX; x <= maxX; x++)
            {
                double px = x + 0.5;

                double w0 = edge(x1, y1, x2, y2, px, py);
                double w1 = edge(x2, y2, x0, y0, px, py);
                double w2 = edge(x0, y0, x1, y1, px, py);

                boolean inside = ccw ? (w0 >= 0 && w1 >= 0 && w2 >= 0) : (w0 <= 0 && w1 <= 0 && w2 <= 0);

                if (inside)
                {
                    float b0 = (float) (w0 / area);
                    float b1 = (float) (w1 / area);
                    float b2 = (float) (w2 / area);

                    float z = b0 * z0 + b1 * z1 + b2 * z2;
                    int index = y * this.sampleWidth + x;

                    if (z >= 0.0f && z <= 1.0f && z < this.depthBuffer[index])
                    {
                        this.depthBuffer[index] = z;
                        this.sampleBuffer[index] = color;
                    }
                }
            }
        }
    }

    public void drawLine(int x0, int y0, int x1, int y1, int color)
    {
        int dx = Math.abs(x1 - x0);
        int dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;

        int currX = x0;
        int currY = y0;

        while (true)
        {
            if (currX >= 0 && currX < this.sampleWidth && currY >= 0 && currY < this.sampleHeight)
            {
                this.sampleBuffer[currY * this.sampleWidth + currX] = color;
            }

            if (currX == x1 && currY == y1)
            {
                break;
            }

            int e2 = 2 * err;
            if (e2 >= dy)
            {
                err += dy;
                currX += sx;
            }
            if (e2 <= dx)
            {
                err += dx;
                currY += sy;
            }
        }
    }

    public void drawWireframe(int x0, int y0, int x1, int y1, int x2, int y2, int color)
    {
        drawLine(x0, y0, x1, y1, color);
        drawLine(x1, y1, x2, y2, color);
        drawLine(x2, y2, x0, y0, color);
    }

    private static double edge(double ax, double ay, double bx, double by, double cx, double cy)
    {
        return (cx - ax) * (by - ay) - (cy - ay) * (bx - ax);
    }

    public int getWidth()
    {
        return this.width;
    }

    public int getHeight()
    {
        return this.height;
    }

    public int getSampleWidth()
    {
        return this.sampleWidth;
    }

    public int getSampleHeight()
    {
        return this.sampleHeight;
    }

    public int[] getColorBuffer()
    {
        return this.colorBuffer;
    }

    public float[] getDepthBuffer()
    {
        return this.depthBuffer;
    }
}
