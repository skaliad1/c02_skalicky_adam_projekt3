package renderer;

import rasterize.LineRasterizer;
import solid.Gizmo;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.*;

public class Renderer {
    private static final double EPS = 1e-6;

    private int width, height;
    private LineRasterizer lineRasterizer;

    private Mat4 view, proj;
    private final Map<Solid, List<Point2D>> solidScreenPoints = new HashMap<>();

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }

    public void renderGizmo(Gizmo gizmo, Mat4 gizmoModel) {
        if (gizmo == null || gizmoModel == null) {
            return;
        }

        Mat4 mvp = gizmoModel.mul(view).mul(proj);
        List<Point3D> vertices = gizmo.getVb();
        List<Integer> ib = gizmo.getIb();
        List<Color> colors = gizmo.getAxisColors();

        int segmentIndex = 0;
        for (int i = 0; i < ib.size() - 1; i += 2) {
            int indexA = ib.get(i);
            int indexB = ib.get(i + 1);

            if (indexA < 0 || indexB < 0 || indexA >= vertices.size() || indexB >= vertices.size()) {
                segmentIndex++;
                continue;
            }

            int axisIndex = segmentIndex / 3;
            Color axisColor = axisIndex < colors.size() ? colors.get(axisIndex) : Color.WHITE;
            lineRasterizer.setColor(axisColor);

            Point3D pA = vertices.get(indexA).mul(mvp);
            Point3D pB = vertices.get(indexB).mul(mvp);

            Optional<Point3D[]> clippedOpt = clipSegment(pA, pB);
            if (clippedOpt.isEmpty()) {
                segmentIndex++;
                continue;
            }

            Optional<Vec3D> vAOpt = dehomogenize(clippedOpt.get()[0]);
            Optional<Vec3D> vBOpt = dehomogenize(clippedOpt.get()[1]);
            if (vAOpt.isEmpty() || vBOpt.isEmpty()) {
                segmentIndex++;
                continue;
            }

            Vec3D vA = toScreen(vAOpt.get());
            Vec3D vB = toScreen(vBOpt.get());

            lineRasterizer.rasterize(
                    (int) Math.round(vA.getX()),
                    (int) Math.round(vA.getY()),
                    (int) Math.round(vB.getX()),
                    (int) Math.round(vB.getY())
            );

            segmentIndex++;
        }
    }

    public List<Point2D> getScreenPoints(Solid solid) {
        return solidScreenPoints.getOrDefault(solid, Collections.emptyList());
    }

    public void render(Solid solid) {
        Mat4 mvp = solid.getModel().mul(view).mul(proj);
        lineRasterizer.setColor(solid.getActiveColor());

        List<Point3D> vertices = solid.getVb();
        List<Point2D> screenPts = new ArrayList<>(vertices.size());

        for (Point3D v : vertices) {
            Point3D clip = v.mul(mvp);
            if (isInsideViewVolume(clip)) {
                dehomogenize(clip).ifPresent(ndc -> {
                    Vec3D scr = toScreen(ndc);
                    screenPts.add(new Point2D.Double(scr.getX(), scr.getY()));
                });
            }
        }
        solidScreenPoints.put(solid, screenPts);

        for (int i = 0; i < solid.getIb().size() - 1; i += 2) {
            int indexA = solid.getIb().get(i);
            int indexB = solid.getIb().get(i + 1);

            Point3D pA = solid.getVb().get(indexA).mul(mvp);
            Point3D pB = solid.getVb().get(indexB).mul(mvp);

            Optional<Point3D[]> clippedOpt = clipSegment(pA, pB);
            if (clippedOpt.isEmpty()) {
                continue;
            }

            Optional<Vec3D> vAOpt = dehomogenize(clippedOpt.get()[0]);
            Optional<Vec3D> vBOpt = dehomogenize(clippedOpt.get()[1]);
            if (vAOpt.isEmpty() || vBOpt.isEmpty()) {
                continue;
            }

            Vec3D vA = toScreen(vAOpt.get());
            Vec3D vB = toScreen(vBOpt.get());

            lineRasterizer.rasterize(
                    (int) Math.round(vA.getX()),
                    (int) Math.round(vA.getY()),
                    (int) Math.round(vB.getX()),
                    (int) Math.round(vB.getY())
            );
        }
    }

    private Optional<Point3D[]> clipSegment(Point3D a, Point3D b) {
        if (!isInsideViewVolume(a) || !isInsideViewVolume(b)) {
            return Optional.empty();
        }
        return Optional.of(new Point3D[]{a, b});
    }

    private boolean isInsideViewVolume(Point3D p) {
        double w = p.getW();
        if (w <= EPS) {
            return false;
        }
        double x = p.getX();
        double y = p.getY();
        double z = p.getZ();

        return x >= -w && x <= w
                && y >= -w && y <= w
                && z >= 0.0 && z <= w;
    }

    private Optional<Vec3D> dehomogenize(Point3D p) {
        double w = p.getW();
        if (Math.abs(w) < EPS) {
            return Optional.empty();
        }
        return Optional.of(new Point3D(p.getX() / w, p.getY() / w, p.getZ() / w).ignoreW());
    }

    private Vec3D toScreen(Vec3D ndc) {
        double x = (ndc.getX() + 1.0) * 0.5 * width;
        double y = (1.0 - ndc.getY()) * 0.5 * height;
        return new Vec3D(x, y, ndc.getZ());
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}