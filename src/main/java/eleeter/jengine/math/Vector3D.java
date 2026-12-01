package eleeter.jengine.math;

/*
* a simple Vector3D class
* */
public class Vector3D
{
    public double x, y, z;

    public Vector3D()
    {
        this.x = 0;
        this.y = 0;
        this.z = 0;
    }

    public Vector3D(double x, double y, double z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3D add(Vector3D o)
    {
        return new Vector3D(this.x + o.x, this.y + o.y, this.z + o.z);
    }

    public Vector3D sub(Vector3D o)
    {
        return new Vector3D(this.x - o.x, this.y - o.y, this.z - o.z);
    }

    public Vector3D scale(double s)
    {
        return new Vector3D(this.x * s, this.y * s, this.z * s);
    }

    public double dotProduct(Vector3D o)
    {
        return (x * o.x) + (y * o.y) + (z * o.z);
    }

    public Vector3D crossProduct(Vector3D o)
    {
        return new Vector3D((this.y * o.z) - (this.z * o.y), (this.z * o.x) - (this.x * o.z), (this.x * o.y) - (this.y * o.x));
    }

    public double length()
    {
        return Math.sqrt((x * x) + (y * y) + (z * z));
    }

    public Vector3D normalize()
    {
        double len = length();
        if (len == 0)
        {
            return new Vector3D();
        }
        return new Vector3D(x / len, y / len, z / len);
    }
}
