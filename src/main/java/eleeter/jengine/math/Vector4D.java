package eleeter.jengine.math;

public class Vector4D
{
    public double x, y, z, w;

    public Vector4D(double x, double y, double z, double w)
    {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Vector4D(Vector3D v, double w)
    {
        this(v.x, v.y, v.z, w);
    }

    public Vector3D toVector3D()
    {
        return new Vector3D(x, y, z);
    }
}
