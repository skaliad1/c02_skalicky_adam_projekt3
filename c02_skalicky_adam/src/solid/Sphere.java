package solid;

import transforms.Point3D;

import java.awt.Color;

public class Sphere extends Solid {

    public Sphere() {
        this(12, 18, 0.8, Color.ORANGE);
    }

    public Sphere(int stacks, int slices, double radius) {
        this(stacks, slices, radius, Color.ORANGE);
    }

    public Sphere(int stacks, int slices, double radius, Color color) {
        if (stacks < 2) {
            stacks = 2;
        }
        if (slices < 3) {
            slices = 3;
        }
        if (color != null) {
            this.color = color;
        }

        // Vrcholy po vrstvách od jižního pólu k severnímu pólu
        for (int i = 0; i <= stacks; i++) {
            double v = (double) i / stacks;
            double phi = -Math.PI / 2.0 + v * Math.PI;
            double ringRadius = radius * Math.cos(phi);
            double z = radius * Math.sin(phi);

            for (int j = 0; j < slices; j++) {
                double u = (double) j / slices;
                double theta = u * 2.0 * Math.PI;
                double x = ringRadius * Math.cos(theta);
                double y = ringRadius * Math.sin(theta);
                vb.add(new Point3D(x, y, z));
            }
        }

        // Hrany podél rovnoběžek a poledníků
        for (int i = 0; i <= stacks; i++) {
            int rowStart = i * slices;
            for (int j = 0; j < slices; j++) {
                int nextJ = (j + 1) % slices;

                // Rovnoběžková hrana
                if (i > 0 && i < stacks) {
                    ib.add(rowStart + j);
                    ib.add(rowStart + nextJ);
                }

                // Poledníková hrana do další vrstvy
                if (i < stacks) {
                    int nextRowStart = (i + 1) * slices;
                    ib.add(rowStart + j);
                    ib.add(nextRowStart + j);
                }
            }
        }
    }
}