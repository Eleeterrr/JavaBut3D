package eleeter.jengine.render;

import eleeter.jengine.camera.Camera;
import eleeter.jengine.geometry.Mesh;
import eleeter.jengine.math.Matrix4;
import eleeter.jengine.math.Vector3D;
import eleeter.jengine.math.Vector4D;
import java.util.List;

public class Renderer
{
    private final Rasterizer rasterizer;
    private boolean wireframe = false;
    private boolean cullBackfaces = true;
    private boolean lighting = true;
    private Vector3D lightDirection = new Vector3D(0.5, 1.0, 0.7).normalize();
    private double ambientLight = 0.25;

    public Renderer(Rasterizer rasterizer)
    {
        this.rasterizer = rasterizer;
    }

    public void clear(int color)
    {
        this.rasterizer.clear(color);
    }

    public void render(Mesh mesh, Matrix4 modelMatrix, Camera camera)
    {
        List<Vector3D> vertices = mesh.getVertices();
        List<int[]> faces = mesh.getFaces();
        List<Integer> colors = mesh.getFaceColors();

        Matrix4 viewMatrix = camera.getViewMatrix();
        Matrix4 projectionMatrix = camera.getProjectionMatrix();
        Vector3D cameraPos = camera.getPosition();
        double nearClip = -camera.getNear();

        for (int i = 0; i < faces.size(); i++)
        {
            int[] face = faces.get(i);
            int baseColor = colors.get(i);

            Vector3D v0 = vertices.get(face[0]);
            Vector3D v1 = vertices.get(face[1]);
            Vector3D v2 = vertices.get(face[2]);

            Vector3D w0 = modelMatrix.transform(v0).toVector3D();
            Vector3D w1 = modelMatrix.transform(v1).toVector3D();
            Vector3D w2 = modelMatrix.transform(v2).toVector3D();

            Vector3D edge1 = w1.sub(w0);
            Vector3D edge2 = w2.sub(w0);
            Vector3D normal = edge1.crossProduct(edge2).normalize();

            if (this.cullBackfaces)
            {
                Vector3D toCamera = cameraPos.sub(w0);
                if (normal.dotProduct(toCamera) <= 0.0)
                {
                    continue;
                }
            }

            int finalColor = baseColor;
            if (this.lighting)
            {
                double diffuse = Math.max(0.0, normal.dotProduct(this.lightDirection));
                double intensity = Math.min(1.0, this.ambientLight + (1.0 - this.ambientLight) * diffuse);

                int r = (int) (((baseColor >> 16) & 0xFF) * intensity);
                int g = (int) (((baseColor >> 8) & 0xFF) * intensity);
                int b = (int) ((baseColor & 0xFF) * intensity);
                finalColor = (0xFF << 24) | (r << 16) | (g << 8) | b;
            }

            Vector3D e0 = viewMatrix.transform(new Vector4D(w0, 1.0)).toVector3D();
            Vector3D e1 = viewMatrix.transform(new Vector4D(w1, 1.0)).toVector3D();
            Vector3D e2 = viewMatrix.transform(new Vector4D(w2, 1.0)).toVector3D();

            Draw(e0, e1, e2, nearClip, projectionMatrix, finalColor);
        }
    }

    private void Draw(Vector3D v0, Vector3D v1, Vector3D v2, double nearClip, Matrix4 projectionMatrix, int color)
    {
        boolean in0 = v0.z <= nearClip;
        boolean in1 = v1.z <= nearClip;
        boolean in2 = v2.z <= nearClip;

        int inCount = (in0 ? 1 : 0) + (in1 ? 1 : 0) + (in2 ? 1 : 0);

        if (inCount == 0)
        {
            return;
        }

        if (inCount == 3)
        {
            Rasterize(v0, v1, v2, projectionMatrix, color);
            return;
        }

        if (inCount == 1)
        {
            if (in1)
            {
                Vector3D temp = v0; v0 = v1; v1 = v2; v2 = temp;
            }
            else if (in2)
            {
                Vector3D temp = v0; v0 = v2; v2 = v1; v1 = temp;
            }

            double t1 = (nearClip - v0.z) / (v1.z - v0.z);
            double t2 = (nearClip - v0.z) / (v2.z - v0.z);

            Vector3D v01 = v0.add(v1.sub(v0).scale(t1));
            Vector3D v02 = v0.add(v2.sub(v0).scale(t2));

            Rasterize(v0, v01, v02, projectionMatrix, color);
            return;
        }

        if (inCount == 2)
        {
            if (!in0)
            {
                Vector3D temp = v0; v0 = v1; v1 = v2; v2 = temp;
            }
            else if (!in1)
            {
                Vector3D temp = v1; v1 = v2; v2 = v0; v0 = temp;
            }

            double t0 = (nearClip - v0.z) / (v2.z - v0.z);
            double t1 = (nearClip - v1.z) / (v2.z - v1.z);

            Vector3D v02 = v0.add(v2.sub(v0).scale(t0));
            Vector3D v12 = v1.add(v2.sub(v1).scale(t1));

            Rasterize(v0, v1, v02, projectionMatrix, color);
            Rasterize(v1, v12, v02, projectionMatrix, color);
        }
    }

    private void Rasterize(Vector3D v0, Vector3D v1, Vector3D v2, Matrix4 projectionMatrix, int color)
    {
        Vector4D p0 = projectionMatrix.transform(v0);
        Vector4D p1 = projectionMatrix.transform(v1);
        Vector4D p2 = projectionMatrix.transform(v2);

        if (p0.w == 0.0 || p1.w == 0.0 || p2.w == 0.0)
        {
            return;
        }

        double invW0 = 1.0 / p0.w;
        double invW1 = 1.0 / p1.w;
        double invW2 = 1.0 / p2.w;

        double ndcX0 = p0.x * invW0;
        double ndcY0 = p0.y * invW0;
        double ndcZ0 = p0.z * invW0;

        double ndcX1 = p1.x * invW1;
        double ndcY1 = p1.y * invW1;
        double ndcZ1 = p1.z * invW1;

        double ndcX2 = p2.x * invW2;
        double ndcY2 = p2.y * invW2;
        double ndcZ2 = p2.z * invW2;

        int width = this.rasterizer.getSampleWidth();
        int height = this.rasterizer.getSampleHeight();

        double sX0 = (ndcX0 + 1.0) * 0.5 * width;
        double sY0 = (1.0 - ndcY0) * 0.5 * height;
        float sZ0 = (float) ((ndcZ0 + 1.0) * 0.5);

        double sX1 = (ndcX1 + 1.0) * 0.5 * width;
        double sY1 = (1.0 - ndcY1) * 0.5 * height;
        float sZ1 = (float) ((ndcZ1 + 1.0) * 0.5);

        double sX2 = (ndcX2 + 1.0) * 0.5 * width;
        double sY2 = (1.0 - ndcY2) * 0.5 * height;
        float sZ2 = (float) ((ndcZ2 + 1.0) * 0.5);

        if (this.wireframe)
        {
            this.rasterizer.drawWireframe((int) Math.round(sX0), (int) Math.round(sY0), (int) Math.round(sX1), (int) Math.round(sY1), (int) Math.round(sX2), (int) Math.round(sY2), color);
        }
        else
        {
            this.rasterizer.drawTriangle(sX0, sY0, sZ0, sX1, sY1, sZ1, sX2, sY2, sZ2, color);
        }
    }

    public Rasterizer getRasterizer()
    {
        return this.rasterizer;
    }

    public boolean isWireframe()
    {
        return this.wireframe;
    }

    public void setWireframe(boolean wireframe)
    {
        this.wireframe = wireframe;
    }

    public boolean isCullBackfaces()
    {
        return this.cullBackfaces;
    }

    public void setCullBackfaces(boolean cullBackfaces)
    {
        this.cullBackfaces = cullBackfaces;
    }

    public boolean isLighting()
    {
        return this.lighting;
    }

    public void setLighting(boolean lighting)
    {
        this.lighting = lighting;
    }

    public Vector3D getLightDirection()
    {
        return this.lightDirection;
    }

    public void setLightDirection(Vector3D lightDirection)
    {
        this.lightDirection = lightDirection.normalize();
    }

    public double getAmbientLight()
    {
        return this.ambientLight;
    }

    public void setAmbientLight(double ambientLight)
    {
        this.ambientLight = ambientLight;
    }
}
