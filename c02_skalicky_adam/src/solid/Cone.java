package solid;

import transforms.Point3D;

import java.awt.Color;

public class Cone extends Solid {

    public Cone() {
        this(16, 1.0, 2.0, Color.CYAN);
    }

    public Cone(int segments, double radius, double height) {
        this(segments, radius, height, Color.CYAN);
    }

    public Cone(int segments, double radius, double height, Color color) {
        if (segments < 3) {
            segments = 3;
        }
        if (color != null) {
            this.color = color;
        }

        double halfZ = height / 2.0;

        // Vrcholy podstavy
        for (int i = 0; i < segments; i++) {
            double angle = 2.0 * Math.PI * i / segments;
            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            vb.add(new Point3D(x, y, -halfZ));
        }

        // Špička kužele
        int apexIndex = vb.size();
        vb.add(new Point3D(0.0, 0.0, halfZ));

        // Hrany podstavy + boční hrany do vrcholu
        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;

            ib.add(i);
            ib.add(next);

            ib.add(i);
            ib.add(apexIndex);
        }
    }
}