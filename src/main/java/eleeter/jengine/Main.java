package eleeter.jengine;

import eleeter.jengine.camera.Camera;
import eleeter.jengine.geometry.Cube;
import eleeter.jengine.geometry.Mesh;
import eleeter.jengine.geometry.OBJLoader;
import eleeter.jengine.input.Input;
import eleeter.jengine.input.KeyBindings;
import eleeter.jengine.math.Matrix4;
import eleeter.jengine.math.Vector3D;
import eleeter.jengine.render.Display;
import eleeter.jengine.render.Rasterizer;
import eleeter.jengine.render.Renderer;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import com.sun.management.OperatingSystemMXBean;


public class Main
{
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int ANTIALIASING_SAMPLES = 2;

    public static void main(String[] args) throws InterruptedException
    {
        Display display = new Display(WIDTH, HEIGHT, "Java But 3D");
        Rasterizer rasterizer = new Rasterizer(WIDTH, HEIGHT, ANTIALIASING_SAMPLES);
        Renderer renderer = new Renderer(rasterizer);
        Input input = new Input(display.getCanvas(), display.getFrame());
        display.getCanvas().requestFocus();
        OperatingSystemMXBean osBean = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
        //Thread.sleep(1000);

        long lastCpuTime = osBean.getProcessCpuTime();
        long lastCheckTime = System.nanoTime();
        int availableProcessors = osBean.getAvailableProcessors();


        Camera camera = new Camera(new Vector3D(0.0, 0.0, 3.0), 60.0, (double) WIDTH / (double) HEIGHT, 0.1, 100.0);

        camera.setPitch(36.23999999999995);
        camera.setYaw(-76.55999999999999);

        List<Mesh> meshes = new ArrayList<>();
        meshes.add(new Cube(1.2));

        File modelFile = new File("models/pyramid.obj");
        if (modelFile.exists())
        {
            try
            {
                meshes.add(OBJLoader.load(modelFile, 0xFF4A90E2));
            }
            catch (Exception ignored)
            {
            }
        }

        int activeMeshIndex = 0;
        Matrix4 modelMatrix = new Matrix4().identity();

        long lastTime = System.nanoTime();
        int frames = 0;
        long fpsTimer = System.currentTimeMillis();

        while (true)
        {

            double pitch = camera.getPitch();
            double yaw = camera.getYaw();


            System.out.println("Camera Pitch: " + pitch + " Camera Yaw: " + yaw);


            long now = System.nanoTime();
            double dt = (now - lastTime) / 1_000_000_000.0;
            lastTime = now;

            input.update();

            if (KeyBindings.UNLOCK_CURSOR.isPressed(input))
            {
                input.setCursorLocked(!input.isCursorLocked());
            }

            if (KeyBindings.TOGGLE_WIREFRAME.isPressed(input))
            {
                renderer.setWireframe(!renderer.isWireframe());
            }
            if (KeyBindings.TOGGLE_CULLING.isPressed(input))
            {
                renderer.setCullBackfaces(!renderer.isCullBackfaces());
            }
            if (KeyBindings.TOGGLE_LIGHTING.isPressed(input))
            {
                renderer.setLighting(!renderer.isLighting());
            }
            if (KeyBindings.SWITCH_MODEL.isPressed(input) && meshes.size() > 1)
            {
                activeMeshIndex = (activeMeshIndex + 1) % meshes.size();
            }

            double moveSpeed = 3.0 * dt;
            if (KeyBindings.MOVE_FORWARD.isDown(input)) camera.moveForward(moveSpeed);
            if (KeyBindings.MOVE_BACKWARD.isDown(input)) camera.moveBackward(moveSpeed);
            if (KeyBindings.MOVE_LEFT.isDown(input)) camera.moveLeft(moveSpeed);
            if (KeyBindings.MOVE_RIGHT.isDown(input)) camera.moveRight(moveSpeed);
            if (KeyBindings.MOVE_UP.isDown(input)) camera.moveUp(moveSpeed);
            // if (KeyBindings.MOVE_DOWN.isDown(input)) camera.moveDown(moveSpeed);

            if (input.isCursorLocked())
            {
                double sensitivity = 0.12;
                camera.rotate(input.getDeltaX() * sensitivity, -input.getDeltaY() * sensitivity);
            }

            renderer.clear(0xFF1E1E2E);
            renderer.render(meshes.get(activeMeshIndex), modelMatrix, camera);
            rasterizer.resolve();
            display.swapBuffers(rasterizer.getColorBuffer());

            frames++;
            if (System.currentTimeMillis() - fpsTimer >= 1000)
            {
                long currentCpuTime = osBean.getProcessCpuTime();
                long currentTime = System.nanoTime();

                long cpuDelta = currentCpuTime - lastCpuTime;
                long timeDelta = currentTime - lastCheckTime;
                double cpuUsage = (cpuDelta * 100.0) / (timeDelta * availableProcessors);

                lastCpuTime = currentCpuTime;
                lastCheckTime = currentTime;

                display.getFrame().setTitle(String.format("Java But 3D | CPU: %.1f%% | FPS: %d | Pos: (%.2f, %.2f, %.2f)", cpuUsage, frames, camera.getPosition().x, camera.getPosition().y, camera.getPosition().z));

                frames = 0;
                fpsTimer += 1000;
            }

            //Thread.sleep(1);
        }
    }
}
