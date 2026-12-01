package eleeter.jengine.camera;

import eleeter.jengine.math.Matrix4;
import eleeter.jengine.math.Vector3D;

public class Camera
{
    private Vector3D position;
    private double yaw;
    private double pitch;

    private Vector3D forward;
    private Vector3D right;
    private Vector3D up;

    private double fov;
    private double aspectRatio;
    private double near;
    private double far;

    public Camera(Vector3D position, double fov, double aspectRatio, double near, double far)
    {
        this.position = position;
        this.fov = fov;
        this.aspectRatio = aspectRatio;
        this.near = near;
        this.far = far;
        this.yaw = 0.0;
        this.pitch = 0.0;
        updateVectors();
    }

    public void updateVectors()
    {
        double radYaw = Math.toRadians(yaw);
        double radPitch = Math.toRadians(pitch);

        double x = Math.cos(radPitch) * Math.sin(radYaw);
        double y = Math.sin(radPitch);
        double z = -Math.cos(radPitch) * Math.cos(radYaw);

        this.forward = new Vector3D(x, y, z).normalize();
        Vector3D worldUp = new Vector3D(0.0, 1.0, 0.0);
        this.right = this.forward.crossProduct(worldUp).normalize();
        this.up = this.right.crossProduct(this.forward).normalize();
    }

    public void moveForward(double amount)
    {
        this.position = this.position.add(this.forward.scale(amount));
    }

    public void moveBackward(double amount)
    {
        moveForward(-amount);
    }

    public void moveRight(double amount)
    {
        this.position = this.position.add(this.right.scale(amount));
    }

    public void moveLeft(double amount)
    {
        moveRight(-amount);
    }

    public void moveUp(double amount)
    {
        this.position = new Vector3D(this.position.x, this.position.y + amount, this.position.z);
    }

    public void rotate(double yawOffset, double pitchOffset)
    {
        this.yaw += yawOffset;
        this.pitch = Math.max(-90.0, Math.min(90.0, this.pitch + pitchOffset));
        updateVectors();
    }

    public Matrix4 getViewMatrix()
    {
        return Matrix4.lookAt(position, position.add(forward), up);
    }

    public Matrix4 getProjectionMatrix()
    {
        return Matrix4.perspective((float) Math.toRadians(fov), (float) aspectRatio, (float) near, (float) far);
    }

    public Vector3D getPosition()
    {
        return position;
    }

    public double getNear()
    {
        return near;
    }

    public double getPitch()
    {
        return pitch;
    }

    public double getYaw()
    {
        return yaw;
    }

    public void setPitch(double pitch)
    {
        this.pitch = pitch;
    }

    public void setYaw(double yaw)
    {
        this.yaw = yaw;
    }
}
