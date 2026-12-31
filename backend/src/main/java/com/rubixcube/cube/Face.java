package com.rubixcube.cube;

/**
 * Faces in facelet order. Axes: x to the right, y up, z towards the viewer.
 * The order matters: {@link #opposite()} relies on it.
 */
public enum Face {
    U(0, 1, 0),
    R(1, 0, 0),
    F(0, 0, 1),
    D(0, -1, 0),
    L(-1, 0, 0),
    B(0, 0, -1);

    final int x;
    final int y;
    final int z;

    Face(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Face opposite() {
        return values()[(ordinal() + 3) % 6];
    }
}
