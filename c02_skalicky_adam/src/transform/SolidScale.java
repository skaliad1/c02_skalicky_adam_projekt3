package transform;

import solid.Solid;
import transforms.Vec3D;

import java.util.HashMap;
import java.util.Map;

public class SolidScale {
    private static final double MIN_SCALE = 0.05;
    private final Map<Solid, Vec3D> scales = new HashMap<>();

    public void set(Solid solid, Vec3D initialScale) {
        if (solid == null) {
            return;
        }
        Vec3D s = initialScale != null ? initialScale : new Vec3D(1.0, 1.0, 1.0);
        scales.put(solid, new Vec3D(
                Math.max(MIN_SCALE, s.getX()),
                Math.max(MIN_SCALE, s.getY()),
                Math.max(MIN_SCALE, s.getZ())
        ));
    }

    public void scaleByFactor(Solid solid, double factorX, double factorY, double factorZ) {
        if (solid == null) {
            return;
        }
        Vec3D current = get(solid);
        scales.put(solid, new Vec3D(
                Math.max(MIN_SCALE, current.getX() * factorX),
                Math.max(MIN_SCALE, current.getY() * factorY),
                Math.max(MIN_SCALE, current.getZ() * factorZ)
        ));
    }

    public Vec3D get(Solid solid) {
        if (solid == null) {
            return new Vec3D(1.0, 1.0, 1.0);
        }
        return scales.getOrDefault(solid, new Vec3D(1.0, 1.0, 1.0));
    }
}