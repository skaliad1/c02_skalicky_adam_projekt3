package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.Cone;
import solid.Cube;
import solid.Solid;
import solid.Sphere;
import transforms.*;
import view.Panel;

import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lineRasterizer;
    private Renderer renderer;

    private Solid cube;
    private Solid cone;
    private Solid sphere;

    private Camera camera;
    private Mat4 proj;

    // Parametry modelové transformace pro krychli
    private double tx = 0.0, ty = 0.0, tz = 0.0;
    private double rx = 0.0, ry = 0.0, rz = 0.0;
    private double scale = 0.5;

    // Parametry modelové transformace pro kužel
    private double coneTx = 1.6, coneTy = 0.0, coneTz = 0.0;
    private double coneRx = 0.0, coneRy = 0.0, coneRz = 0.0;
    private double coneScale = 0.6;

    // Parametry modelové transformace pro kouli
    private double sphereTx = -1.6, sphereTy = 0.0, sphereTz = 0.0;
    private double sphereRx = 0.0, sphereRy = 0.0, sphereRz = 0.0;
    private double sphereScale = 0.7;

    public Controller3D(Panel panel) {
        this.panel = panel;

        camera = new Camera()
                .withPosition(new Vec3D(0.2, -3.5, 1.5))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-20))
                .withFirstPerson(true);

        proj = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
        );

        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                proj
        );

        cube = new Cube();
        cone = new Cone(16, 0.8, 1.6, Color.CYAN);
        sphere = new Sphere(12, 18, 1.0, Color.ORANGE);

        updateCubeModel();
        updateConeModel();
        updateSphereModel();

        initListeners();
        drawScene();
    }

    private void updateCubeModel() {
        Mat4 s = new Mat4Scale(scale, scale, scale);
        Mat4 rot = new Mat4RotXYZ(rx, ry, rz);
        Mat4 trans = new Mat4Transl(tx, ty, tz);

        cube.setModel(s.mul(rot).mul(trans));
    }

    private void updateConeModel() {
        Mat4 s = new Mat4Scale(coneScale, coneScale, coneScale);
        Mat4 rot = new Mat4RotXYZ(coneRx, coneRy, coneRz);
        Mat4 trans = new Mat4Transl(coneTx, coneTy, coneTz);

        cone.setModel(s.mul(rot).mul(trans));
    }

    private void updateSphereModel() {
        Mat4 s = new Mat4Scale(sphereScale, sphereScale, sphereScale);
        Mat4 rot = new Mat4RotXYZ(sphereRx, sphereRy, sphereRz);
        Mat4 trans = new Mat4Transl(sphereTx, sphereTy, sphereTz);

        sphere.setModel(s.mul(rot).mul(trans));
    }

    private void initListeners() {
        panel.setFocusable(true);
        panel.requestFocusInWindow();

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                double camMoveStep = 0.2;
                double camRotStep = Math.toRadians(5);

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W -> camera = camera.forward(camMoveStep);
                    case KeyEvent.VK_S -> camera = camera.backward(camMoveStep);
                    case KeyEvent.VK_A -> camera = camera.left(camMoveStep);
                    case KeyEvent.VK_D -> camera = camera.right(camMoveStep);

                    case KeyEvent.VK_Q -> camera = camera.addAzimuth(camRotStep);
                    case KeyEvent.VK_E -> camera = camera.addAzimuth(-camRotStep);

                    case KeyEvent.VK_SHIFT -> camera = camera.up(camMoveStep);
                    case KeyEvent.VK_CONTROL -> camera = camera.down(camMoveStep);
                }

                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();
        renderer.setView(camera.getViewMatrix());
        renderer.render(cube);
        renderer.render(cone);
        renderer.render(sphere);
        panel.repaint();
    }
}