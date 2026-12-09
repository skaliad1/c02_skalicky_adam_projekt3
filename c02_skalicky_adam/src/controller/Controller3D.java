package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.Cone;
import solid.Cube;
import solid.Curve;
import solid.Gizmo;
import solid.Solid;
import solid.Sphere;
import transform.SolidTransform;
import transforms.*;
import view.Panel;

import java.awt.Color;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class Controller3D {
    private enum ControlMode {
        TRANSFORM("TRANSFORM - šipky posouvají tělesa (XY)"),
        CURVE("CURVE - šipky mění křivku (X: periody, Y: amplituda)");

        private final String label;

        ControlMode(String label) {
            this.label = label;
        }
    }

    private static final double PICK_MAX_DISTANCE_PX = 45.0;
    private static final double MOUSE_LOOK_SENSITIVITY = 0.005;
    private static final double MAX_ZENITH = Math.PI / 2.0 - 0.01;
    private static final double AMPLITUDE_STEP = 0.1;

    private final Panel panel;
    private final LineRasterizer lineRasterizer;
    private final Renderer renderer;

    private final List<Solid> solids = new ArrayList<>();
    private final SolidTransform solidTransform = new SolidTransform();
    private final Gizmo gizmo = new Gizmo(0.9);
    private final Gizmo originAxes = new Gizmo(1.5);
    private Curve curve;
    private int curveIndex = -1;

    private ControlMode mode = ControlMode.TRANSFORM;
    private int activeIndex = 0;
    private boolean globalMode = false;

    private Camera camera;
    private double azimuth = Math.toRadians(90);
    private double zenith = Math.toRadians(-20);

    private final Mat4 perspProj;
    private final Mat4 orthoProj;
    private Mat4 proj;
    private boolean orthoMode = false;

    private int lastMouseX;
    private int lastMouseY;
    private boolean mouseDragging = false;

    public Controller3D(Panel panel) {
        this.panel = panel;

        zenith = clampZenith(zenith);
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -3.5, 1.5))
                .withAzimuth(azimuth)
                .withZenith(zenith)
                .withFirstPerson(true);

        double aspect = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();
        perspProj = new Mat4PerspRH(Math.toRadians(90), aspect, 0.1, 100);
        orthoProj = new Mat4OrthoRH(5.0, 5.0 * aspect, 0.1, 100);
        proj = perspProj;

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
        logMode();
        drawScene();
    }

    private void cycleMode() {
        ControlMode[] values = ControlMode.values();
        mode = values[(mode.ordinal() + 1) % values.length];
        if (mode == ControlMode.CURVE && curveIndex != -1) {
            setLocalActiveSolid(curveIndex);
        }
        logMode();
    }

    private void logMode() {
        System.out.println("Aktivní mod: " + mode.label);
    }

    private double clampZenith(double value) {
        return Math.max(-MAX_ZENITH, Math.min(MAX_ZENITH, value));
    }

    private void updateAngles(double deltaAzimuth, double deltaZenith) {
        azimuth += deltaAzimuth;
        zenith = clampZenith(zenith + deltaZenith);
        camera = camera
                .withAzimuth(azimuth)
                .withZenith(zenith);
    }

    private void initSolids() {
        Solid sphere = new Sphere(12, 18, 1.0, Color.WHITE);
        Solid cube = new Cube();
        Solid cone = new Cone(16, 0.8, 1.6, Color.WHITE);
        curve = new Curve(2, 0.5, 2.2, 80, Color.CYAN);

        registerSolid(sphere, new Mat4Identity(), new Vec3D(-1.8, 0.0, 0.0), new Vec3D(0.7, 0.7, 0.7));
        registerSolid(cube, new Mat4Identity(), new Vec3D(0.0, 0.0, 0.0), new Vec3D(0.5, 0.5, 0.5));
        registerSolid(cone, new Mat4Identity(), new Vec3D(1.8, 0.0, 0.0), new Vec3D(0.6, 0.6, 0.6));
        curveIndex = solids.size();
        registerSolid(curve, new Mat4Identity(), new Vec3D(0.0, 0.0, 1.2), new Vec3D(1.0, 1.0, 1.0));

        setLocalActiveSolid(0);
    }

    private void registerSolid(Solid solid, Mat4 baseTransform, Vec3D initialTranslation, Vec3D initialScale) {
        solids.add(solid);
        solidTransform.register(solid, baseTransform, initialTranslation, initialScale);
    }

    private void setLocalActiveSolid(int index) {
        if (solids.isEmpty()) {
            return;
        }
        globalMode = false;
        activeIndex = Math.floorMod(index, solids.size());
        updateSelectionHighlights();
    }

    private void toggleGlobalMode() {
        if (solids.isEmpty()) {
            return;
        }
        globalMode = !globalMode;
        updateSelectionHighlights();
    }

    private void toggleProjection() {
        orthoMode = !orthoMode;
        proj = orthoMode ? orthoProj : perspProj;
        renderer.setProj(proj);
    }

    private void updateSelectionHighlights() {
        for (int i = 0; i < solids.size(); i++) {
            solids.get(i).setSelected(globalMode || i == activeIndex);
        }
    }

    private Solid getActiveSolid() {
        if (solids.isEmpty()) {
            return null;
        }
        return solids.get(activeIndex);
    }

    private void pickSolidAt(int clickX, int clickY) {
        int bestIndex = -1;
        double bestDist = PICK_MAX_DISTANCE_PX;

        for (int i = 0; i < solids.size(); i++) {
            Solid solid = solids.get(i);
            List<Point2D> pts = renderer.getScreenPoints(solid);
            for (Point2D pt : pts) {
                double dist = pt.distance(clickX, clickY);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestIndex = i;
                }
            }
        }

        if (bestIndex != -1) {
            setLocalActiveSolid(bestIndex);
        }
    }

    private void applyTranslate(double dx, double dy, double dz) {
        if (globalMode) {
            solidTransform.translateAll(solids, dx, dy, dz);
        } else {
            solidTransform.translate(getActiveSolid(), dx, dy, dz);
        }
    }

    private void applyRotate(double rotX, double rotY, double rotZ) {
        if (globalMode) {
            solidTransform.rotateAll(solids, rotX, rotY, rotZ);
        } else {
            solidTransform.rotate(getActiveSolid(), rotX, rotY, rotZ);
        }
    }

    private void applyScale(double factorX, double factorY, double factorZ) {
        if (globalMode) {
            solidTransform.scaleAllByFactor(solids, factorX, factorY, factorZ);
        } else {
            solidTransform.scaleByFactor(getActiveSolid(), factorX, factorY, factorZ);
        }
    }

    private void initListeners() {
        panel.setFocusable(true);
        panel.setFocusTraversalKeysEnabled(false);
        panel.requestFocusInWindow();

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                lastMouseX = e.getX();
                lastMouseY = e.getY();
                mouseDragging = true;

                pickSolidAt(e.getX(), e.getY());
                drawScene();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mouseDragging = false;
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!mouseDragging) {
                    return;
                }
                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;
                lastMouseX = e.getX();
                lastMouseY = e.getY();

                updateAngles(-dx * MOUSE_LOOK_SENSITIVITY, -dy * MOUSE_LOOK_SENSITIVITY);
                drawScene();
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

                int code = e.getKeyCode();

                switch (code) {
                    case KeyEvent.VK_W -> camera = camera.forward(camMoveStep);
                    case KeyEvent.VK_S -> camera = camera.backward(camMoveStep);
                    case KeyEvent.VK_A -> camera = camera.left(camMoveStep);
                    case KeyEvent.VK_D -> camera = camera.right(camMoveStep);
                    case KeyEvent.VK_Q -> updateAngles(camRotStep, 0.0);
                    case KeyEvent.VK_E -> updateAngles(-camRotStep, 0.0);
                    case KeyEvent.VK_SHIFT -> camera = camera.up(camMoveStep);
                    case KeyEvent.VK_CONTROL -> camera = camera.down(camMoveStep);
                    case KeyEvent.VK_P -> toggleProjection();
                    case KeyEvent.VK_M -> cycleMode();

                    case KeyEvent.VK_TAB -> {
                        e.consume();
                        toggleGlobalMode();
                    }
                    case KeyEvent.VK_1 -> setLocalActiveSolid(0);
                    case KeyEvent.VK_2 -> setLocalActiveSolid(1);
                    case KeyEvent.VK_3 -> setLocalActiveSolid(2);
                    case KeyEvent.VK_4 -> setLocalActiveSolid(3);

                    case KeyEvent.VK_R -> applyTranslate(0.0, 0.0, moveStep);
                    case KeyEvent.VK_F -> applyTranslate(0.0, 0.0, -moveStep);

                    case KeyEvent.VK_J -> applyRotate(rotStep, 0.0, 0.0);
                    case KeyEvent.VK_L -> applyRotate(-rotStep, 0.0, 0.0);
                    case KeyEvent.VK_I -> applyRotate(0.0, rotStep, 0.0);
                    case KeyEvent.VK_K -> applyRotate(0.0, -rotStep, 0.0);
                    case KeyEvent.VK_U -> applyRotate(0.0, 0.0, rotStep);
                    case KeyEvent.VK_O -> applyRotate(0.0, 0.0, -rotStep);

                    case KeyEvent.VK_PLUS, KeyEvent.VK_ADD, KeyEvent.VK_EQUALS ->
                            applyScale(scaleUp, scaleUp, scaleUp);
                    case KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT ->
                            applyScale(scaleDown, scaleDown, scaleDown);
                }

                switch (mode) {
                    case TRANSFORM -> {
                        switch (code) {
                            case KeyEvent.VK_LEFT -> applyTranslate(-moveStep, 0.0, 0.0);
                            case KeyEvent.VK_RIGHT -> applyTranslate(moveStep, 0.0, 0.0);
                            case KeyEvent.VK_UP -> applyTranslate(0.0, moveStep, 0.0);
                            case KeyEvent.VK_DOWN -> applyTranslate(0.0, -moveStep, 0.0);
                        }
                    }
                    case CURVE -> {
                        switch (code) {
                            case KeyEvent.VK_LEFT -> curve.setPeriods(curve.getPeriods() - 1);
                            case KeyEvent.VK_RIGHT -> curve.setPeriods(curve.getPeriods() + 1);
                            case KeyEvent.VK_DOWN -> curve.setAmplitude(curve.getAmplitude() - AMPLITUDE_STEP);
                            case KeyEvent.VK_UP -> curve.setAmplitude(curve.getAmplitude() + AMPLITUDE_STEP);
                        }
                    }
                }

                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();
        renderer.setView(camera.getViewMatrix());

        // Osy souřadnicového systému v počátku (0, 0, 0)
        renderer.renderGizmo(originAxes, new Mat4Identity());

        for (Solid solid : solids) {
            renderer.render(solid);
        }

        if (globalMode) {
            for (Solid solid : solids) {
                renderGizmoAtSolid(solid);
            }
        } else {
            renderGizmoAtSolid(getActiveSolid());
        }

        panel.repaint();
    }

    private void renderGizmoAtSolid(Solid target) {
        if (target == null) {
            return;
        }
        Vec3D center = solidTransform.getTranslation(target);
        Mat4 gizmoModel = new Mat4Transl(center.getX(), center.getY(), center.getZ());
        renderer.renderGizmo(gizmo, gizmoModel);
    }
}