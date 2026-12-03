package solid;

import transforms.Point3D;

public class Arrow extends Solid{

    public Arrow() {
        // naplnit vb
        // FIXME: nyní zadáváme v souřadnicích rasteru, ale až bude celá pipeline, zadáme v model space
        // v0
        vb.add(new Point3D(200,200, 0));
        // v1
        vb.add(new Point3D(300,200, 0));
        // v2
        vb.add(new Point3D(300,250, 0));
        // v3
        vb.add(new Point3D(350,200, 0));
        // v4
        vb.add(new Point3D(300,150, 0));

        // naplnit ib
        ib.add(0);
        ib.add(1);

        ib.add(4);
        ib.add(2);

        ib.add(2);
        ib.add(3);

        ib.add(4);
        ib.add(3);
    }
}
