package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.Cone;
import solid.Cube;
import solid.Solid;
import solid.Sphere;
import transform.SolidTransform;
import transforms.*;
import view.Panel;

import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lineRasterizer;
    private Renderer renderer;

    private final List<Solid> solids = new ArrayList<>();
    private final SolidTransform solidTransform = new SolidTransform();
    private int activeIndex = 0;

    private Camera camera;
    private Mat4 proj;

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

        initSolids();
        initListeners();
        drawScene();
    }

    private void initSolids() {
        Solid sphere = new Sphere(12, 18, 1.0, Color.WHITE);
        Solid cube = new Cube();
        Solid cone = new Cone(16, 0.8, 1.6, Color.WHITE);

        registerSolid(sphere, new Mat4Identity(), new Vec3D(-1.8, 0.0, 0.0), new Vec3D(0.7, 0.7, 0.7));
        registerSolid(cube, new Mat4Identity(), new Vec3D(0.0, 0.0, 0.0), new Vec3D(0.5, 0.5, 0.5));
        registerSolid(cone, new Mat4Identity(), new Vec3D(1.8, 0.0, 0.0), new Vec3D(0.6, 0.6, 0.6));

        setActiveSolid(0);
    }

    private void registerSolid(Solid solid, Mat4 baseTransform, Vec3D initialTranslation, Vec3D initialScale) {
        solids.add(solid);
        solidTransform.register(solid, baseTransform, initialTranslation, initialScale);
    }

    private void setActiveSolid(int index) {
        if (solids.isEmpty()) {
            return;
        }
        activeIndex = Math.floorMod(index, solids.size());
        for (int i = 0; i < solids.size(); i++) {
            solids.get(i).setSelected(i == activeIndex);
        }
    }

    private Solid getActiveSolid() {
        if (solids.isEmpty()) {
            return null;
        }
        return solids.get(activeIndex);
    }

    private void initListeners() {
        panel.setFocusable(true);
        panel.setFocusTraversalKeysEnabled(false);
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
                double moveStep = 0.15;
                double rotStep = Math.toRadians(8);
                double scaleUp = 1.1;
                double scaleDown = 0.9;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W -> camera = camera.forward(camMoveStep);
                    case KeyEvent.VK_S -> camera = camera.backward(camMoveStep);
                    case KeyEvent.VK_A -> camera = camera.left(camMoveStep);
                    case KeyEvent.VK_D -> camera = camera.right(camMoveStep);
                    case KeyEvent.VK_Q -> camera = camera.addAzimuth(camRotStep);
                    case KeyEvent.VK_E -> camera = camera.addAzimuth(-camRotStep);
                    case KeyEvent.VK_SHIFT -> camera = camera.up(camMoveStep);
                    case KeyEvent.VK_CONTROL -> camera = camera.down(camMoveStep);

                    // Výběr aktivního tělesa
                    case KeyEvent.VK_TAB -> {
                        e.consume();
                        setActiveSolid(activeIndex + 1);
                    }
                    case KeyEvent.VK_1 -> setActiveSolid(0);
                    case KeyEvent.VK_2 -> setActiveSolid(1);
                    case KeyEvent.VK_3 -> setActiveSolid(2);

                    // Posunutí tělesa (X, Y, Z)
                    case KeyEvent.VK_LEFT -> solidTransform.translate(getActiveSolid(), -moveStep, 0.0, 0.0);
                    case KeyEvent.VK_RIGHT -> solidTransform.translate(getActiveSolid(), moveStep, 0.0, 0.0);
                    case KeyEvent.VK_UP -> solidTransform.translate(getActiveSolid(), 0.0, moveStep, 0.0);
                    case KeyEvent.VK_DOWN -> solidTransform.translate(getActiveSolid(), 0.0, -moveStep, 0.0);
                    case KeyEvent.VK_R -> solidTransform.translate(getActiveSolid(), 0.0, 0.0, moveStep);
                    case KeyEvent.VK_F -> solidTransform.translate(getActiveSolid(), 0.0, 0.0, -moveStep);

                    // Otočení tělesa (X: J/L, Y: I/K, Z: U/O)
                    case KeyEvent.VK_J -> solidTransform.rotate(getActiveSolid(), rotStep, 0.0, 0.0);
                    case KeyEvent.VK_L -> solidTransform.rotate(getActiveSolid(), -rotStep, 0.0, 0.0);
                    case KeyEvent.VK_I -> solidTransform.rotate(getActiveSolid(), 0.0, rotStep, 0.0);
                    case KeyEvent.VK_K -> solidTransform.rotate(getActiveSolid(), 0.0, -rotStep, 0.0);
                    case KeyEvent.VK_U -> solidTransform.rotate(getActiveSolid(), 0.0, 0.0, rotStep);
                    case KeyEvent.VK_O -> solidTransform.rotate(getActiveSolid(), 0.0, 0.0, -rotStep);

                    // Měřítko tělesa (+ / -)
                    case KeyEvent.VK_PLUS, KeyEvent.VK_ADD, KeyEvent.VK_EQUALS ->
                            solidTransform.scaleByFactor(getActiveSolid(), scaleUp, scaleUp, scaleUp);
                    case KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT ->
                            solidTransform.scaleByFactor(getActiveSolid(), scaleDown, scaleDown, scaleDown);
                }

                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();
        renderer.setView(camera.getViewMatrix());
        for (Solid solid : solids) {
            renderer.render(solid);
        }
        panel.repaint();
    }
}