package solid;

import transforms.Point3D;

import java.awt.Color;

public class Curve extends Solid {
    private int periods;
    private double amplitude;
    private double length;
    private int segments;

    public Curve(int periods, double amplitude, double length, int segments, Color color) {
        this.periods = Math.max(1, periods);
        this.amplitude = amplitude;
        this.length = length;
        this.segments = Math.max(4, segments);
        this.color = color != null ? color : Color.CYAN;
        this.selectedColor = Color.YELLOW;
        rebuild();
    }

    public int getPeriods() {
        return periods;
    }

    public void setPeriods(int periods) {
        this.periods = Math.max(1, periods);
        rebuild();
    }

    public double getAmplitude() {
        return amplitude;
    }

    public void setAmplitude(double amplitude) {
        this.amplitude = amplitude;
        rebuild();
    }

    public void rebuild() {
        vb.clear();
        ib.clear();

        double halfLength = length * 0.5;
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            double x = -halfLength + t * length;
            double angle = 2.0 * Math.PI * periods * t;
            double y = amplitude * Math.sin(angle);
            double z = amplitude * 0.5 * Math.cos(angle);

            vb.add(new Point3D(x, y, z));
        }

        for (int i = 0; i < segments; i++) {
            ib.add(i);
            ib.add(i + 1);
        }
    }
}