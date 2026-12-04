package transform;

import solid.Solid;
import transforms.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class SolidTransform {
    private final Map<Solid, Mat4> baseModels = new HashMap<>();
    private final SolidTranslation translation = new SolidTranslation();
    private final SolidRotation rotation = new SolidRotation();
    private final SolidScale scale = new SolidScale();

    public Vec3D getTranslation(Solid solid) {
        if (solid == null) {
            return new Vec3D(0.0, 0.0, 0.0);
        }
        return translation.get(solid);
    }

    public void register(Solid solid, Mat4 baseModel, Vec3D initialTranslation, Vec3D initialScale) {
        baseModels.put(solid, baseModel != null ? baseModel : new Mat4Identity());
        translation.set(solid, initialTranslation);
        rotation.set(solid, new Vec3D(0.0, 0.0, 0.0));
        scale.set(solid, initialScale);
        apply(solid);
    }

    public void translate(Solid solid, double dx, double dy, double dz) {
        if (solid == null) {
            return;
        }
        translation.translate(solid, dx, dy, dz);
        apply(solid);
    }

    public void translateAll(Collection<Solid> solids, double dx, double dy, double dz) {
        if (solids == null) {
            return;
        }
        for (Solid solid : solids) {
            translate(solid, dx, dy, dz);
        }
    }

    public void rotate(Solid solid, double rotX, double rotY, double rotZ) {
        if (solid == null) {
            return;
        }
        rotation.rotate(solid, rotX, rotY, rotZ);
        apply(solid);
    }

    public void rotateAll(Collection<Solid> solids, double rotX, double rotY, double rotZ) {
        if (solids == null) {
            return;
        }
        for (Solid solid : solids) {
            rotate(solid, rotX, rotY, rotZ);
        }
    }

    public void scaleByFactor(Solid solid, double factorX, double factorY, double factorZ) {
        if (solid == null) {
            return;
        }
        scale.scaleByFactor(solid, factorX, factorY, factorZ);
        apply(solid);
    }

    public void scaleAllByFactor(Collection<Solid> solids, double factorX, double factorY, double factorZ) {
        if (solids == null) {
            return;
        }
        for (Solid solid : solids) {
            scaleByFactor(solid, factorX, factorY, factorZ);
        }
    }

    public void apply(Solid solid) {
        if (solid == null) {
            return;
        }
        Mat4 base = baseModels.getOrDefault(solid, new Mat4Identity());
        Vec3D s = scale.get(solid);
        Vec3D rotAngles = rotation.get(solid);
        Vec3D trans = translation.get(solid);

        Mat4 scaleMatrix = new Mat4Scale(s.getX(), s.getY(), s.getZ());
        Mat4 rotationMatrix = new Mat4RotX(rotAngles.getX())
                .mul(new Mat4RotY(rotAngles.getY()))
                .mul(new Mat4RotZ(rotAngles.getZ()));
        Mat4 translationMatrix = new Mat4Transl(trans.getX(), trans.getY(), trans.getZ());

        solid.setModel(base.mul(scaleMatrix).mul(rotationMatrix).mul(translationMatrix));
    }
}