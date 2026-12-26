package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 301–400 共用的零件：方塊字、棕櫚樹、球、窗洞牆。 */
abstract class Kit4 extends Kit3 {
    static final BlockState SEA = v(Blocks.SEA_LANTERN), COARSE = v(Blocks.COARSE_DIRT), PLANK = v(Blocks.SPRUCE_PLANKS);

    Kit4(String id) { super(id); }

    private static final Map<Character, String> FONT = Map.ofEntries(
            Map.entry('A', "###,#.#,###,#.#,#.#"), Map.entry('B', "##.,#.#,##.,#.#,##."), Map.entry('C', "###,#..,#..,#..,###"), Map.entry('D', "##.,#.#,#.#,#.#,##."),
            Map.entry('E', "###,#..,##.,#..,###"), Map.entry('F', "###,#..,##.,#..,#.."), Map.entry('G', "###,#..,#.#,#.#,###"), Map.entry('H', "#.#,#.#,###,#.#,#.#"), Map.entry('I', "###,.#.,.#.,.#.,###"),
            Map.entry('K', "#.#,#.#,##.,#.#,#.#"), Map.entry('L', "#..,#..,#..,#..,###"), Map.entry('M', "#.#,###,###,#.#,#.#"), Map.entry('N', "##.,#.#,#.#,#.#,#.#"), Map.entry('O', "###,#.#,#.#,#.#,###"),
            Map.entry('P', "###,#.#,###,#..,#.."), Map.entry('R', "##.,#.#,##.,#.#,#.#"), Map.entry('S', "###,#..,###,..#,###"), Map.entry('T', "###,.#.,.#.,.#.,.#."), Map.entry('U', "#.#,#.#,#.#,#.#,###"),
            Map.entry('V', "#.#,#.#,#.#,#.#,.#."), Map.entry('W', "#.#,#.#,###,###,#.#"), Map.entry('Y', "#.#,#.#,.#.,.#.,.#."), Map.entry('0', "###,#.#,#.#,#.#,###"), Map.entry('1', ".#.,##.,.#.,.#.,###"),
            Map.entry('3', "###,..#,.##,..#,###"), Map.entry('4', "#.#,#.#,###,..#,..#"), Map.entry('7', "###,..#,..#,.#.,.#."), Map.entry('9', "###,#.#,###,..#,###"), Map.entry('?', "###,..#,.##,...,.#."), Map.entry('!', ".#.,.#.,.#.,...,.#."));

    /** 用方塊排字：p = 從左數第幾格、q = 從上數第幾格（0..4）。每個字寬 3、間隔 1。 */
    static boolean text(String s, int p, int q) {
        if (p < 0 || q < 0 || q > 4 || p / 4 >= s.length() || p % 4 == 3) return false;
        String g = FONT.get(s.charAt(p / 4));
        return g != null && g.charAt(q * 4 + p % 4) == '#';
    }

    /** 棕櫚樹：g 回傳負數 = 這裡不長。回傳 true = 這一柱是樹幹。 */
    static boolean palm(Writer w, int x, int z, int cell, double p, long seed, int salt, Outdoor2.Ground g) {
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            int cx = fd(x, cell) + i, cz = fd(z, cell) + j;
            if (u(seed, cx, cz, salt) > p) continue;
            int tx = cx * cell + ri(seed, cx, cz, salt + 1, cell), tz = cz * cell + ri(seed, cx, cz, salt + 2, cell), dx = Math.abs(x - tx), dz = Math.abs(z - tz), d = Math.max(dx, dz);
            if (d > 5) continue;
            int y = g.y(tx, tz);
            if (y < 0) continue;
            int top = y + 7 + ri(seed, tx, tz, salt, 6);
            if (d == 0) { w.fill(x, y + 1, top, z, v(Blocks.JUNGLE_LOG)); w.set(x, top + 1, z, leaf(Blocks.JUNGLE_LEAVES)); return true; }
            if (dx == 0 || dz == 0 || dx == dz && d < 5) w.set(x, top + 1 - d * d / 9, z, leaf(Blocks.JUNGLE_LEAVES));
        }
        return false;
    }

    /** 實心球在這一柱的部分。 */
    static void ball(Writer w, int x, int z, double d, double r, int cy, BlockState s) { if (d < r) { int u = (int) Math.sqrt(r * r - d * d); w.fill(x, cy - u, cy + u, z, s); } }

    /** 樓面：每 fh 格一層樓板，外牆有窗。p、q 從 0 起、寬 sx × sz。 */
    static void tower(Writer w, int x, int z, int p, int q, int sx, int sz, int y, int floors, int fh, BlockState wall, BlockState slab, BlockState glass) {
        if (p < 0 || q < 0 || p >= sx || q >= sz) return;
        boolean ex = p == 0 || p == sx - 1, ez = q == 0 || q == sz - 1;
        int o = ex ? q : p;
        for (int f = 0; f <= floors; f++) w.set(x, y + f * fh, z, slab);
        if (ex || ez) for (int f = 0; f < floors; f++) {
            w.fill(x, y + f * fh + 1, y + f * fh + fh - 1, z, wall);
            if (!(ex && ez) && fm(o, 4) != 0) w.fill(x, y + f * fh + 2, y + f * fh + fh - 2, z, glass);
        }
    }

    static BlockState dye(long seed, int a, int b, int salt, Block... c) { return v(c[ri(seed, a, b, salt, c.length)]); }
}
