package com.rubixcube.cube;

import java.util.HashMap;
import java.util.Map;

/** Derives the facelet permutations by rotating stickers in 3D. */
final class Geometry {

    private record Vec(int x, int y, int z) {
        int dot(Vec o) {
            return x * o.x + y * o.y + z * o.z;
        }

        /** Quarter turn around the unit axis n, clockwise when looking from the tip of n. */
        Vec turn(Vec n) {
            int d = dot(n);
            return new Vec(
                    n.x * d - (n.y * z - n.z * y),
                    n.y * d - (n.z * x - n.x * z),
                    n.z * d - (n.x * y - n.y * x));
        }
    }

    private record Sticker(Vec position, Vec normal) {
    }

    private static final Sticker[] STICKERS = new Sticker[54];
    private static final Map<Sticker, Integer> INDEX = new HashMap<>();

    static {
        for (Face face : Face.values()) {
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    int i = face.ordinal() * 9 + row * 3 + col;
                    STICKERS[i] = new Sticker(position(face, row, col), new Vec(face.x, face.y, face.z));
                    INDEX.put(STICKERS[i], i);
                }
            }
        }
    }

    private static Vec position(Face face, int row, int col) {
        return switch (face) {
            case U -> new Vec(col - 1, 1, row - 1);
            case R -> new Vec(1, 1 - row, 1 - col);
            case F -> new Vec(col - 1, 1 - row, 1);
            case D -> new Vec(col - 1, -1, 1 - row);
            case L -> new Vec(-1, 1 - row, col - 1);
            case B -> new Vec(1 - col, 1 - row, -1);
        };
    }

    static int[] permutation(Face face, int quarterTurns) {
        Vec axis = new Vec(face.x, face.y, face.z);
        int[] source = new int[54];
        for (int i = 0; i < 54; i++) {
            Vec position = STICKERS[i].position();
            Vec normal = STICKERS[i].normal();
            if (position.dot(axis) == 1) {
                for (int turn = 0; turn < quarterTurns; turn++) {
                    position = position.turn(axis);
                    normal = normal.turn(axis);
                }
            }
            source[INDEX.get(new Sticker(position, normal))] = i;
        }
        return source;
    }

    private Geometry() {
    }
}
