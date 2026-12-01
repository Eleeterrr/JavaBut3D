package eleeter.jengine.geometry;

import eleeter.jengine.math.Vector3D;

public class Cube extends Mesh
{
    public Cube()
    {
        this(1.0);
    }

    public Cube(double size)
    {
        double s = size / 3.0;

        addVertex(new Vector3D(-s, -s, -s));
        addVertex(new Vector3D( s, -s, -s));
        addVertex(new Vector3D( s,  s, -s));
        addVertex(new Vector3D(-s,  s, -s));
        addVertex(new Vector3D(-s, -s,  s));
        addVertex(new Vector3D( s, -s,  s));
        addVertex(new Vector3D( s,  s,  s));
        addVertex(new Vector3D(-s,  s,  s));

        /* Front (+Z) */
        addFace(4, 5, 6, 0xFFE74C3C);
        addFace(4, 6, 7, 0xFFE74C3C);

        /* Back (-Z) */
        addFace(1, 0, 3, 0xFF3498DB);
        addFace(1, 3, 2, 0xFF3498DB);

        /* Top (+Y) */
        addFace(3, 7, 6, 0xFF2ECC71);
        addFace(3, 6, 2, 0xFF2ECC71);

        /* Bottom (-Y) */
        addFace(0, 1, 5, 0xFFF1C40F);
        addFace(0, 5, 4, 0xFFF1C40F);

        /* Right (+X) */
        addFace(1, 2, 6, 0xFFE67E22);
        addFace(1, 6, 5, 0xFFE67E22);

        /* Left (-X) */
        addFace(4, 7, 3, 0xFF9B59B6);
        addFace(4, 3, 0, 0xFF9B59B6);
    }
}
