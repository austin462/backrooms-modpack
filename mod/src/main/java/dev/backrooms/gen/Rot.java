package dev.backrooms.gen;

/** 地形本身的「有多糟」，給遊戲邏輯查。 */
public final class Rot {
    /** Level 33 的腐化程度，0 = 剛進來的樣子，1 = 最深處。 */
    public static double level33(long seed, int x, int z) { return Thirties.L33.decay(seed, x, z); }

    /** Level 92 的輻射，0 = 沒有，1 = 正中心。 */
    public static double level92(long seed, int x, int z) {
        int cx = G.fd(x, Nineties.L92.P), cz = G.fd(z, Nineties.L92.P);
        if (!Nineties.L92.hot(seed, cx, cz)) return 0;
        double half = Nineties.L92.P / 2.0;
        return Math.max(0, 1 - Math.max(Math.abs(G.fm(x, Nineties.L92.P) - half), Math.abs(G.fm(z, Nineties.L92.P) - half)) / half);
    }

    /** Level 5：這裡是貝弗莉室（第五層的野獸的地盤）嗎？ */
    public static boolean beverly(long seed, int x, int z) { return new Level5Layout().kind(seed, x, z) == Level5Layout.Kind.BEVERLY; }

    /** Level 77：林子裡（Nguithr'xurh 的地盤）。 */
    public static boolean nest(int x, int z) { return Seventies.L77.mid(x, z) > Seventies.L77.MID + 30; }

    /** Level 29：離島中心多遠；海裡的漩渦在這個大區的哪裡。 */
    public static double[] whirl(long seed, int x, int z) {
        int R = Twenties.L29.R, cx = G.fd(x, R), cz = G.fd(z, R);
        double a = G.u(seed, cx, cz, 299) * Math.PI * 2;
        return new double[] {cx * R + R / 2.0 + Math.cos(a) * 520, cz * R + R / 2.0 + Math.sin(a) * 520};
    }

    private Rot() {}
}
