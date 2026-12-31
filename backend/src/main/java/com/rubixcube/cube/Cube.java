package com.rubixcube.cube;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Immutable 3x3 cube. The state is 54 facelets, 9 per face in the order U R F D L B,
 * each face read row by row as seen from outside (same layout as Kociemba's notation).
 */
public record Cube(String state) {

    private static final String COLORS = "URFDLB";

    public static final Cube SOLVED = new Cube(
            "UUUUUUUUURRRRRRRRRFFFFFFFFFDDDDDDDDDLLLLLLLLLBBBBBBBBB");

    public Cube {
        if (state == null || state.length() != 54) {
            throw new IllegalArgumentException("state must contain 54 facelets");
        }
        for (char color : COLORS.toCharArray()) {
            if (state.chars().filter(c -> c == color).count() != 9) {
                throw new IllegalArgumentException("state must contain 9 facelets of each of " + COLORS);
            }
        }
    }

    public boolean isSolved() {
        return SOLVED.state.equals(state);
    }

    public Cube apply(Move move) {
        int[] source = move.permutation();
        char[] next = new char[54];
        for (int i = 0; i < 54; i++) {
            next[i] = state.charAt(source[i]);
        }
        return new Cube(new String(next));
    }

    public Cube apply(List<Move> moves) {
        Cube cube = this;
        for (Move move : moves) {
            cube = cube.apply(move);
        }
        return cube;
    }

    /** Random moves that never trivially cancel each other (no "R R'" nor "R L R"). */
    public static List<Move> randomMoves(int length, Random random) {
        Move[] all = Move.values();
        List<Move> moves = new ArrayList<>(length);
        while (moves.size() < length) {
            Move move = all[random.nextInt(all.length)];
            int size = moves.size();
            if (size > 0) {
                Face last = moves.get(size - 1).face();
                if (move.face() == last) {
                    continue;
                }
                if (size > 1 && move.face() == moves.get(size - 2).face() && last == move.face().opposite()) {
                    continue;
                }
            }
            moves.add(move);
        }
        return moves;
    }
}
