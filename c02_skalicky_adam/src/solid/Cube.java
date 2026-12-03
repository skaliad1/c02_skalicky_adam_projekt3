package solid;

import transforms.Point3D;

public class Cube extends Solid {

    public Cube() {
        // 8 vrcholů krychle (osy X, Y, Z)
        vb.add(new Point3D(-1, -1, -1)); // 0
        vb.add(new Point3D( 1, -1, -1)); // 1
        vb.add(new Point3D( 1,  1, -1)); // 2
        vb.add(new Point3D(-1,  1, -1)); // 3

        vb.add(new Point3D(-1, -1,  1)); // 4
        vb.add(new Point3D( 1, -1,  1)); // 5
        vb.add(new Point3D( 1,  1,  1)); // 6
        vb.add(new Point3D(-1,  1,  1)); // 7

        // Přední/zadní podstava (Z = -1)
        addEdge(0, 1);
        addEdge(1, 2);
        addEdge(2, 3);
        addEdge(3, 0);

        // Druhá podstava (Z = +1)
        addEdge(4, 5);
        addEdge(5, 6);
        addEdge(6, 7);
        addEdge(7, 4);

        // Spojovací hrany mezi podstavami
        addEdge(0, 4);
        addEdge(1, 5);
        addEdge(2, 6);
        addEdge(3, 7);
    }

    private void addEdge(int startIndex, int endIndex) {
        ib.add(startIndex);
        ib.add(endIndex);
    }
}