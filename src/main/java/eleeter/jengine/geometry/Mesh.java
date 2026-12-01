package eleeter.jengine.geometry;

import eleeter.jengine.math.Vector3D;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mesh
{
    private final List<Vector3D> vertices = new ArrayList<>();
    private final List<int[]> faces = new ArrayList<>();
    private final List<Integer> faceColors = new ArrayList<>();

    public static Mesh fromOBJ(String filePath) throws IOException
    {
        return OBJLoader.load(filePath);
    }

    public static Mesh fromOBJ(File file) throws IOException
    {
        return OBJLoader.load(file);
    }

    public static Mesh fromOBJ(Path path) throws IOException
    {
        return OBJLoader.load(path);
    }

    public static Mesh fromOBJ(InputStream in) throws IOException
    {
        return OBJLoader.load(in);
    }

    public void addVertex(Vector3D vertex)
    {
        this.vertices.add(vertex);
    }

    public void addFace(int i0, int i1, int i2, int color)
    {
        this.faces.add(new int[]{i0, i1, i2});
        this.faceColors.add(color);
    }

    public List<Vector3D> getVertices()
    {
        return Collections.unmodifiableList(this.vertices);
    }

    public List<int[]> getFaces()
    {
        return Collections.unmodifiableList(this.faces);
    }

    public List<Integer> getFaceColors()
    {
        return Collections.unmodifiableList(this.faceColors);
    }
}
