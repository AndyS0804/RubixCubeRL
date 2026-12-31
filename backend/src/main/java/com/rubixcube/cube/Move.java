package com.rubixcube.cube;

import java.util.Arrays;
import java.util.List;

/** The 18 face turns. The declaration order is stable and can be used as an RL action index. */
public enum Move {
    U("U", Face.U, 1), U_PRIME("U'", Face.U, 3), U2("U2", Face.U, 2),
    R("R", Face.R, 1), R_PRIME("R'", Face.R, 3), R2("R2", Face.R, 2),
    F("F", Face.F, 1), F_PRIME("F'", Face.F, 3), F2("F2", Face.F, 2),
    D("D", Face.D, 1), D_PRIME("D'", Face.D, 3), D2("D2", Face.D, 2),
    L("L", Face.L, 1), L_PRIME("L'", Face.L, 3), L2("L2", Face.L, 2),
    B("B", Face.B, 1), B_PRIME("B'", Face.B, 3), B2("B2", Face.B, 2);

    private final String notation;
    private final Face face;
    private final int[] permutation;

    Move(String notation, Face face, int quarterTurns) {
        this.notation = notation;
        this.face = face;
        this.permutation = Geometry.permutation(face, quarterTurns);
    }

    public String notation() {
        return notation;
    }

    public Face face() {
        return face;
    }

    /** Facelet i of the new state comes from facelet permutation()[i] of the old one. */
    int[] permutation() {
        return permutation;
    }

    public static Move parse(String notation) {
        for (Move move : values()) {
            if (move.notation.equals(notation)) {
                return move;
            }
        }
        throw new IllegalArgumentException("unknown move: " + notation);
    }

    public static List<Move> parseAll(List<String> notations) {
        return notations.stream().map(Move::parse).toList();
    }

    public static List<String> notations(List<Move> moves) {
        return moves.stream().map(Move::notation).toList();
    }

    public static List<String> allNotations() {
        return notations(Arrays.asList(values()));
    }
}
