package transform;

import solid.Solid;
import transforms.Vec3D;

import java.util.HashMap;
import java.util.Map;

public class SolidRotation {
    private final Map<Solid, Vec3D> rotations = new HashMap<>(); // rotX, rotY, rotZ

    public void set(Solid solid, Vec3D initialRotation) {
        if (solid == null) {
            return;
        }
        rotations.put(solid, initialRotation != null ? initialRotation : new Vec3D(0.0, 0.0, 0.0));
    }

    public void rotate(Solid solid, double rotX, double rotY, double rotZ) {
        if (solid == null) {
            return;
        }
        Vec3D current = get(solid);
        rotations.put(solid, new Vec3D(
                current.getX() + rotX,
                current.getY() + rotY,
                current.getZ() + rotZ
        ));
    }

    public Vec3D get(Solid solid) {
        if (solid == null) {
            return new Vec3D(0.0, 0.0, 0.0);
        }
        return rotations.getOrDefault(solid, new Vec3D(0.0, 0.0, 0.0));
    }
}