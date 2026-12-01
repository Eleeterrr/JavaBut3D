package eleeter.jengine.geometry;

import eleeter.jengine.math.Vector3D;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/* a simple OBJLoader class to load OBJ models */
public class OBJLoader
{
    private static final int DEFAULT_COLOR = 0xFFCCCCCC;

    public static Mesh load(String filePath) throws IOException
    {
        return load(new File(filePath), DEFAULT_COLOR);
    }

    public static Mesh load(String filePath, int defaultColor) throws IOException
    {
        return load(new File(filePath), defaultColor);
    }

    public static Mesh load(File file) throws IOException
    {
        return load(file, DEFAULT_COLOR);
    }

    public static Mesh load(File file, int defaultColor) throws IOException
    {
        try (InputStream in = new FileInputStream(file))
        {
            return load(in, defaultColor);
        }
    }

    public static Mesh load(Path path) throws IOException
    {
        return load(path.toFile(), DEFAULT_COLOR);
    }

    public static Mesh load(Path path, int defaultColor) throws IOException
    {
        return load(path.toFile(), defaultColor);
    }

    public static Mesh load(InputStream in) throws IOException
    {
        return load(in, DEFAULT_COLOR);
    }

    /* main loader */
    public static Mesh load(InputStream in, int defaultColor) throws IOException
    {
        Mesh mesh = new Mesh();
        List<Vector3D> vertices = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#"))
                {
                    continue;
                }

                String[] parts = line.split("\\s+");
                String type = parts[0];

                /* ensuring it contains enough data to be valid */
                if ("v".equals(type) && parts.length >= 4)
                {
                    double x = Double.parseDouble(parts[1]);
                    double y = Double.parseDouble(parts[2]);
                    double z = Double.parseDouble(parts[3]);

                    Vector3D vertex = new Vector3D(x, y, z);
                    vertices.add(vertex);
                    mesh.addVertex(vertex);
                }
                else if ("f".equals(type) && parts.length >= 4)
                {
                    int vertexCount = parts.length - 1;
                    int[] indices = new int[vertexCount];

                    for (int i = 0; i < vertexCount; i++)
                    {
                        String token = parts[i + 1];
                        int slashIndex = token.indexOf('/');
                        String indexStr = slashIndex != -1 ? token.substring(0, slashIndex) : token;
                        int rawIndex = Integer.parseInt(indexStr);

                        indices[i] = rawIndex < 0 ? vertices.size() + rawIndex : rawIndex - 1;
                    }

                    for (int i = 1; i < vertexCount - 1; i++)
                    {
                        mesh.addFace(indices[0], indices[i], indices[i + 1], defaultColor);
                    }
                }
            }
        }

        return mesh;
    }
}
