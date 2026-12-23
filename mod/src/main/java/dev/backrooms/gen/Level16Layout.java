package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 16「地形轉變」。Wiki 有兩份檔案（第二份要點開才看得到）：
 * - 檔案一：霧氣濛濛、永遠是黎明的茂密雨林，重力很弱；爬上一棵覆著沙子的樹 → Level 46（圖：藍色晨霧淹過一片片樹海）
 * - 檔案二：同一層變成了冰河期，冰面像鏡子，冰川拔地而起、高聳入雲，河水從巨石裡噴出來；站上覆著沙的冰 → Level 46
 * 「我們走進了雨林，走出來時卻變成了一片凍土。」這裡讓兩種地形大片大片地交錯，走著走著就變了。
 */
public class Level16Layout extends Kit {
    static final int SAND = 150;
    final BlockState jungle = v(Blocks.JUNGLE_LOG), dark = v(Blocks.MANGROVE_LOG), leavesA = leaf(Blocks.JUNGLE_LEAVES), leavesB = leaf(Blocks.DARK_OAK_LEAVES),
            packed = v(Blocks.PACKED_ICE), blue = v(Blocks.BLUE_ICE), snow = v(Blocks.SNOW_BLOCK), sand = v(Blocks.SUSPICIOUS_SAND);

    public Level16Layout() { super("level_16"); }

    /** 大於 0.5 = 冰河期。 */
    static double cold(long seed, int x, int z) { return n(seed, x, z, 300, 801) * 0.94 + n(seed, x, z, 12, 802) * 0.06; }

    public static boolean ice(long seed, int x, int z) { return cold(seed, x, z) > 0.5; }

    /** 一道道山脊與谷地：站在高處看得到霧蓋住底下的樹海。 */
    static int top(long seed, int x, int z) {
        double a = nn(seed, x, z, 110, 803), b = 1 - Math.abs(2 * n(seed, x, z, 170, 805) - 1);
        return F + 2 + (int) (a * a * 44 + b * b * 26);
    }

    @Override public BlockPos spawn(int x, int z, long seed) {
        for (int i = 0; i < 40; i++) if (!ice(seed, x + i * 24, z) && !trunkNear(seed, x + i * 24, z)) return at(x + i * 24, top(seed, x + i * 24, z) + 1, z);
        return at(x, top(seed, x, z) + 1, z);
    }

    private static boolean trunkNear(long seed, int x, int z) {
        int[] t = giantAt(seed, fd(x, 21), fd(z, 21));
        return t != null && Math.abs(x - t[0]) <= 4 && Math.abs(z - t[1]) <= 4;
    }

    /** 巨樹：{x, z, 高, 種類}，沒有 → null。 */
    private static int[] giantAt(long seed, int cx, int cz) {
        if (u(seed, cx, cz, 810) > 0.8) return null;
        int tx = cx * 21 + 3 + ri(seed, cx, cz, 811, 15), tz = cz * 21 + 3 + ri(seed, cx, cz, 812, 15);
        if (ice(seed, tx, tz)) return null;
        return new int[] {tx, tz, 26 + ri(seed, cx, cz, 813, 30), ri(seed, cx, cz, 814, 3)};
    }

    /** 覆著沙的樹（每 150 格一棵）。 */
    private static int[] sandAt(long seed, int x, int z) {
        int cx = fd(x, SAND), cz = fd(z, SAND);
        return new int[] {cx * SAND + 30 + ri(seed, cx, cz, 815, 90), cz * SAND + 30 + ri(seed, cx, cz, 816, 90)};
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int y = top(seed, x, z);
        double c = cold(seed, x, z);
        boolean ice = c > 0.5;
        w.set(x, 0, z, BEDROCK);
        w.fill(x, 1, y - 4, z, STONE);
        int[] s = sandAt(seed, x, z);
        int sx = x - s[0], sz = z - s[1];
        boolean sandIce = ice(seed, s[0], s[1]);
        if (ice) { frozen(w, x, z, y, c, sandIce ? sx * sx + sz * sz : 999, seed); return; }
        w.fill(x, y - 3, y - 1, z, DIRT);
        double wet = n(seed, x, z, 26, 806);
        w.set(x, y, z, c > 0.47 && u(seed, x, z, 807) < (c - 0.47) * 30 ? snow : wet > 0.7 ? v(Blocks.MUD) : wet > 0.4 ? v(Blocks.MOSS_BLOCK) : GRASS);
        if (!sandIce && Math.abs(sx) <= 13 && Math.abs(sz) <= 13) {
            if (sandTree(w, x, z, y, top(seed, s[0], s[1]), sx, sz, seed)) return;
        }
        boolean trunk = false;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            int[] t = giantAt(seed, fd(x, 21) + i, fd(z, 21) + j);
            if (t == null || Math.abs(t[0] - s[0]) < 16 && Math.abs(t[1] - s[1]) < 16) continue;
            int dx = x - t[0], dz = z - t[1], base = top(seed, t[0], t[1]), tip = base + t[2];
            double d = Math.sqrt(dx * dx + dz * dz), wob = n(seed, x, z, 4, 808) * 3;
            if (d <= 1.5) { w.fill(x, y + 1, tip, z, t[3] == 0 ? dark : jungle); trunk = true; continue; }
            if (d <= 4.2 && (Math.abs(dx) <= 0 || Math.abs(dz) <= 0)) { w.fill(x, y + 1, base + (int) ((4.6 - d) * 3), z, t[3] == 0 ? dark : jungle); trunk = true; }        // 板根
            double r = 11.5 - wob;
            if (d < r) w.fill(x, Math.max(y + 5, tip - 1 + (int) (d * 0.35)), tip + 6 - (int) (d * 0.55), z, t[3] == 2 ? leavesB : leavesA);
            if (d < r && d > 3 && u(seed, x, z, 809) < 0.05) w.fill(x, Math.max(y + 3, tip - 14), tip - 1 + (int) (d * 0.35) - 1, z, v(Blocks.MANGROVE_ROOTS));
        }
        if (trunk) return;
        // 林下：矮樹、蕨、大葉子
        if (Outdoor2.tree(w, x, z, y, 9, 9, 0.7, Blocks.JUNGLE_LOG, leavesB, seed, 820, (tx, tz) -> ice(seed, tx, tz) ? -60 : top(seed, tx, tz))) return;
        double r = u(seed, x, z, 817);
        if (r < 0.42) w.set(x, y + 1, z, v(r < 0.22 ? Blocks.FERN : r < 0.36 ? Blocks.SHORT_GRASS : r < 0.4 ? Blocks.AZALEA : Blocks.MOSS_CARPET));
        else if (r < 0.4205) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 818));
    }

    /** 枯樹，枝上積滿沙。樹幹旁可以往上爬。 */
    private boolean sandTree(Writer w, int x, int z, int y, int base, int dx, int dz, long seed) {
        int tip = base + 24, d2 = dx * dx + dz * dz;
        w.set(x, y, z, u(seed, x, z, 821) < 0.75 - Math.sqrt(d2) * 0.04 ? v(Blocks.SANDSTONE) : v(Blocks.COARSE_DIRT));
        if (dx == 0 && dz == 0) { w.fill(x, y + 1, tip, z, v(Blocks.STRIPPED_SPRUCE_LOG)); w.set(x, tip + 1, z, sand); return true; }
        if (dx == 1 && dz == 0) { for (int k = y + 1; k <= tip; k++) w.set(x, k, z, ladder(Direction.EAST)); return true; }
        for (int k = 0; k < 5; k++) {       // 向外彎的粗枝
            double a = k * 1.2566 + 0.6, along = dx * Math.cos(a) + dz * Math.sin(a), off = Math.abs(-dx * Math.sin(a) + dz * Math.cos(a));
            int len = 6 + k;
            if (along < 1 || along > len || off > 0.75) continue;
            int by = tip - 9 + k * 2 + (int) (along * 0.4);
            w.set(x, by, z, v(Blocks.STRIPPED_SPRUCE_WOOD));
            w.set(x, by + 1, z, sand);
        }
        return d2 <= 60;
    }

    private void frozen(Writer w, int x, int z, int y, double c, int sand2, long seed) {
        double sheet = n(seed, x, z, 34, 830);
        boolean mirror = sheet > 0.62;                 // 反射率很高的冰面
        if (mirror) y = Math.max(F, y - (int) ((sheet - 0.62) * 22));
        w.fill(x, y - 4, y - 1, z, mirror ? blue : packed);
        w.set(x, y, z, mirror ? blue : u(seed, x, z, 831) < 0.12 ? packed : snow);
        if (sand2 <= 12) { w.fill(x, y - 2, y, z, packed); w.set(x, y, z, sand); return; }       // 覆著沙的冰層
        if (sand2 <= 40 && u(seed, x, z, 832) < 0.4) { w.set(x, y, z, v(Blocks.SANDSTONE)); return; }
        // 拔地而起的冰川：斜切的冰刃，高得進到霧裡
        double glacier = 0;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            int cx = fd(x, 74) + i, cz = fd(z, 74) + j;
            if (u(seed, cx, cz, 833) > 0.62) continue;
            int gx = cx * 74 + 10 + ri(seed, cx, cz, 834, 54), gz = cz * 74 + 10 + ri(seed, cx, cz, 835, 54);
            if (cold(seed, gx, gz) < 0.53) continue;
            double a = u(seed, cx, cz, 836) * Math.PI, p = (x - gx) * Math.cos(a) + (z - gz) * Math.sin(a), q = -(x - gx) * Math.sin(a) + (z - gz) * Math.cos(a);
            double hgt = 40 + 80 * u(seed, cx, cz, 837), k = 1 - Math.abs(p) / 26 - Math.abs(q + p * 0.2) / 9;
            if (k > 0) glacier = Math.max(glacier, hgt * Math.pow(k, 0.75) + n(seed, x, z, 5, 838) * 7 - 4);
        }
        if (glacier > 1) {
            int t = Math.min(225, y + (int) glacier);
            for (int k = y; k <= t; k++) w.set(x, k, z, fm(k + (int) (n(seed, x, z, 9, 839) * 8), 13) < 3 ? blue : packed);
            if (u(seed, x, z, 840) < 0.5) w.set(x, t + 1, z, v(Blocks.SNOW));
            return;
        }
        // 噴出河水、結了冰的巨石
        int bx = fd(x, 58), bz = fd(z, 58), ox = fm(x, 58) - 29, oz = fm(z, 58) - 29;
        if (u(seed, bx, bz, 841) < 0.35 && ice(seed, bx * 58 + 29, bz * 58 + 29)) {
            int by = top(seed, bx * 58 + 29, bz * 58 + 29);
            double d = Math.sqrt(ox * ox + oz * oz) + n(seed, x, z, 5, 842) * 2;
            if (oz > 3 && Math.abs(ox) <= 1 && oz <= 9) { w.fill(x, Math.min(y, by), by + (oz <= 7 ? 7 : 6 - (oz - 7) * 2), z, oz == 6 ? packed : blue); return; }
            if (d < 7) { w.fill(x, Math.min(y, by), by + (int) (Math.sqrt(49 - d * d) * 1.4), z, u(seed, x, z, 843) < 0.4 ? v(Blocks.COBBLESTONE) : STONE); return; }
        }
        if (mirror) return;
        double r = u(seed, x, z, 844);
        if (r < 0.3) w.set(x, y + 1, z, v(Blocks.SNOW));
        else if (r < 0.3006) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 845));
        // 凍死的雨林：偶爾一根枯掉的樹幹
        else if (r < 0.3035) w.fill(x, y + 1, y + 6 + ri(seed, x, z, 846, 12), z, jungle);
    }
}
