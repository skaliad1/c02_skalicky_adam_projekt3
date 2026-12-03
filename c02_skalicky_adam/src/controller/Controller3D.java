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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lineRasterizer;
    private Renderer renderer;

    private final List<Solid> solids = new ArrayList<>();
    private final Map<Solid, Mat4> baseModels = new HashMap<>();
    private final Map<Solid, Vec3D> translations = new HashMap<>();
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

        registerSolid(sphere, new Mat4Scale(0.7, 0.7, 0.7), new Vec3D(-1.8, 0.0, 0.0));
        registerSolid(cube, new Mat4Scale(0.5, 0.5, 0.5), new Vec3D(0.0, 0.0, 0.0));
        registerSolid(cone, new Mat4Scale(0.6, 0.6, 0.6), new Vec3D(1.8, 0.0, 0.0));

        setActiveSolid(0);
    }

    private void registerSolid(Solid solid, Mat4 baseTransform, Vec3D initialTranslation) {
        solids.add(solid);
        baseModels.put(solid, baseTransform);
        translations.put(solid, initialTranslation);
        applyTranslation(solid);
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

    private void moveActiveSolid(double dx, double dy, double dz) {
        Solid active = getActiveSolid();
        if (active == null) {
            return;
        }
        Vec3D current = translations.getOrDefault(active, new Vec3D(0, 0, 0));
        Vec3D updated = new Vec3D(
                current.getX() + dx,
                current.getY() + dy,
                current.getZ() + dz
        );
        translations.put(active, updated);
        applyTranslation(active);
    }

    private void applyTranslation(Solid solid) {
        Mat4 base = baseModels.getOrDefault(solid, new Mat4Identity());
        Vec3D t = translations.getOrDefault(solid, new Vec3D(0, 0, 0));
        solid.setModel(base.mul(new Mat4Transl(t.getX(), t.getY(), t.getZ())));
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

                    // Posunutí aktivního tělesa (X, Y, Z)
                    case KeyEvent.VK_LEFT -> moveActiveSolid(-moveStep, 0.0, 0.0);
                    case KeyEvent.VK_RIGHT -> moveActiveSolid(moveStep, 0.0, 0.0);
                    case KeyEvent.VK_UP -> moveActiveSolid(0.0, moveStep, 0.0);
                    case KeyEvent.VK_DOWN -> moveActiveSolid(0.0, -moveStep, 0.0);
                    case KeyEvent.VK_R -> moveActiveSolid(0.0, 0.0, moveStep);
                    case KeyEvent.VK_F -> moveActiveSolid(0.0, 0.0, -moveStep);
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