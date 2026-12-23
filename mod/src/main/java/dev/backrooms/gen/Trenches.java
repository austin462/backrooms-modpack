package dev.backrooms.gen;

/** 給 Level 49 的狙擊判定用。 */
public final class Trenches {
    public static boolean inside(int x, int z) { return Forties.L49.trench(x, z) <= 2; }

    private Trenches() {}
}
