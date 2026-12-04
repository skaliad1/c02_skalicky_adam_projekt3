package solid;

import transforms.Point3D;

import java.awt.Color;
import java.util.List;

public class Gizmo extends Solid {
    public static final Color COLOR_X = Color.RED;
    public static final Color COLOR_Y = Color.GREEN;
    public static final Color COLOR_Z = Color.BLUE;

    private final List<Color> axisColors;

    public Gizmo() {
        this(1.0);
    }

    public Gizmo(double axisLength) {
        double headLen = axisLength * 0.18;
        double headSpread = axisLength * 0.08;

        vb.add(new Point3D(0.0, 0.0, 0.0));

        int xTip = addVertex(new Point3D(axisLength, 0.0, 0.0));
        int xWing1 = addVertex(new Point3D(axisLength - headLen, headSpread, 0.0));
        int xWing2 = addVertex(new Point3D(axisLength - headLen, -headSpread, 0.0));

        int yTip = addVertex(new Point3D(0.0, axisLength, 0.0));
        int yWing1 = addVertex(new Point3D(headSpread, axisLength - headLen, 0.0));
        int yWing2 = addVertex(new Point3D(-headSpread, axisLength - headLen, 0.0));

        int zTip = addVertex(new Point3D(0.0, 0.0, axisLength));
        int zWing1 = addVertex(new Point3D(headSpread, 0.0, axisLength - headLen));
        int zWing2 = addVertex(new Point3D(-headSpread, 0.0, axisLength - headLen));

        // Osy
        ib.addAll(List.of(0, xTip, xTip, xWing1, xTip, xWing2));
        ib.addAll(List.of(0, yTip, yTip, yWing1, yTip, yWing2));
        ib.addAll(List.of(0, zTip, zTip, zWing1, zTip, zWing2));

        this.axisColors = List.of(COLOR_X, COLOR_Y, COLOR_Z);
    }

    private int addVertex(Point3D p) {
        vb.add(p);
        return vb.size() - 1;
    }

    public List<Color> getAxisColors() {
        return axisColors;
    }
}