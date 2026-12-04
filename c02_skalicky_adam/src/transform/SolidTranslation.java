package transform;

import solid.Solid;
import transforms.Vec3D;

import java.util.HashMap;
import java.util.Map;

public class SolidTranslation {
    private final Map<Solid, Vec3D> translations = new HashMap<>();

    public void set(Solid solid, Vec3D initialTranslation) {
        if (solid == null) {
            return;
        }
        translations.put(solid, initialTranslation != null ? initialTranslation : new Vec3D(0.0, 0.0, 0.0));
    }

    public void translate(Solid solid, double dx, double dy, double dz) {
        if (solid == null) {
            return;
        }
        Vec3D current = get(solid);
        translations.put(solid, new Vec3D(
                current.getX() + dx,
                current.getY() + dy,
                current.getZ() + dz
        ));
    }

    public Vec3D get(Solid solid) {
        if (solid == null) {
            return new Vec3D(0.0, 0.0, 0.0);
        }
        return translations.getOrDefault(solid, new Vec3D(0.0, 0.0, 0.0));
    }
}