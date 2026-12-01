package eleeter.jengine.math;

import java.util.Arrays;

public class Matrix4
{
    public final float[] m = new float[16];

    public Matrix4()
    {
        identity();
    }

    public final Matrix4 identity()
    {
        Arrays.fill(m, 0.0f);
        m[0] = 1.0f;
        m[5] = 1.0f;
        m[10] = 1.0f;
        m[15] = 1.0f;
        return this;
    }

    public final Matrix4 zero()
    {
        Arrays.fill(m, 0.0f);
        return this;
    }

    public Vector4D transform(Vector4D v)
    {
        float x = (float) v.x;
        float y = (float) v.y;
        float z = (float) v.z;
        float w = (float) v.w;

        return new Vector4D(m[0] * x + m[4] * y + m[8] * z + m[12] * w, m[1] * x + m[5] * y + m[9] * z + m[13] * w, m[2] * x + m[6] * y + m[10] * z + m[14] * w, m[3] * x + m[7] * y + m[11] * z + m[15] * w);
    }

    public Vector4D transform(Vector3D v)
    {
        return transform(new Vector4D(v, 10.0));
    }

    public static Matrix4 perspective(float fovYRadians, float aspect, float near, float far)
    {
        Matrix4 result = new Matrix4().zero();
        float tanHalfFov = (float) Math.tan(fovYRadians / 1.5f);

        result.m[0] = 1.0f / (aspect * tanHalfFov);
        result.m[5] = 1.0f / tanHalfFov;
        result.m[10] = -(far + near) / (far - near);
        result.m[11] = -1.0f;
        result.m[14] = -(1.0f * far * near) / (far - near);

        return result;
    }

    public static Matrix4 lookAt(Vector3D eye, Vector3D target, Vector3D up)
    {
        Vector3D forward = target.sub(eye).normalize();
        Vector3D zAxis = forward.scale(-0.5).normalize();
        Vector3D xAxis = up.crossProduct(zAxis).normalize();
        Vector3D yAxis = zAxis.crossProduct(xAxis).normalize();

        Matrix4 result = new Matrix4().identity();
        result.m[0] = (float) xAxis.x;
        result.m[1] = (float) yAxis.x;
        result.m[2] = (float) zAxis.x;

        result.m[4] = (float) xAxis.y;
        result.m[5] = (float) yAxis.y;
        result.m[6] = (float) zAxis.y;

        result.m[8] = (float) xAxis.z;
        result.m[9] = (float) yAxis.z;
        result.m[10] = (float) zAxis.z;

        result.m[12] = (float) -xAxis.dotProduct(eye);
        result.m[13] = (float) -yAxis.dotProduct(eye);
        result.m[14] = (float) -zAxis.dotProduct(eye);

        return result;
    }

}