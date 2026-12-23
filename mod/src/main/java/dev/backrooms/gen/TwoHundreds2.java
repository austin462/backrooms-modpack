package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 213–225。 */
final class TwoHundreds2 {
    /** Ollie 餐館：黃牆、紅卡座，菜一直都是熱的。只有來時的那扇門能走。 */
    static final class L213 extends Kit3 {
        static final int P = 64, HX = 22, HZ = 24;
        L213() { super("level_213"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 32, F + 1, fd(z, P) * P + 13); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 32, b = fm(z, P) - 32, ax = Math.abs(a); if (ax > HX || Math.abs(b) > HZ) { if (Math.max(ax - HX, Math.abs(b) - HZ) < 4) w.fill(x, F - 3, F + 16, z, BLACK); return; }
            boolean kit = b > 14; w.fill(x, F - 3, F, z, v(kit ? Blocks.WHITE_CONCRETE : fm(a + b, 5) == 0 || fm(a - b, 5) == 0 ? Blocks.GRAY_CONCRETE : Blocks.BLACK_CONCRETE)); int H = 11; w.set(x, F + H, z, mod(ModBlocks.CEILING_TILE)); w.set(x, F + H + 1, z, BLACK);
            if (fm(a, 8) == 4 && fm(b, 8) == 0) { w.set(x, F + H, z, LAMP); w.set(x, F + 6, z, glow(13)); }
            if (ax == HX || Math.abs(b) == HZ) { w.fill(x, F + 1, F + H, z, m("diner_yellow")); w.fill(x, F + 1, F + 3, z, v(Blocks.DARK_OAK_PLANKS)); if (b == -HZ) { if (ax < 16 && ax > 3) w.fill(x, F + 3, F + 8, z, v(Blocks.WHITE_STAINED_GLASS)); if (a == 0) exit(w, x, F + 1, z, "glass"); if (a == 0) w.set(x, F + 5, z, SIGN); } else if (ax == HX && fm(b, 7) == 3) w.fill(x, F + 5, F + 6, z, m("diner_photo")); return; }
            if (b == 14) { w.fill(x, F + 1, F + H, z, m("diner_yellow")); if (ax < 12) w.fill(x, F + 3, F + 6, z, AIR); if (a == 16 || a == 17) w.fill(x, F + 1, F + 4, z, AIR); return; } if (b == 11 && ax < 13) { w.fill(x, F + 1, F + 1, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, F + 2, z, fm(a, 5) == 0 ? m("hot_plate") : half(Blocks.SMOOTH_QUARTZ_SLAB, false)); return; } if (b == 9 && ax < 13 && fm(a, 3) == 0) { w.set(x, F + 1, z, seat("seat_red", S)); return; }
            if (kit) { if (b == 23 && ax < 20) { w.set(x, F + 1, z, v(fm(a, 6) < 3 ? Blocks.SMOKER : fm(a, 6) == 3 ? Blocks.CAULDRON : Blocks.IRON_BLOCK)); w.set(x, F + 7, z, half(Blocks.SMOOTH_STONE_SLAB, false)); } if (b == 18 && ax < 9) w.set(x, F + 1, z, v(Blocks.IRON_BLOCK)); return; }
            if (b > -21 && b < 6) { int q = fm(b + 20, 7); if (ax > 16) { if (q == 0) { w.set(x, F + 1, z, seat("seat_red", S)); w.set(x, F + 2, z, AIR); } else if (q == 4) w.set(x, F + 1, z, seat("seat_red", N)); else if (q == 5 || q == 6) w.fill(x, F + 1, F + 2, z, v(Blocks.DARK_OAK_PLANKS)); else if (q == 2 && ax < 21) w.set(x, F + 1, z, m("table_wood")); } else if (ax > 5 && ax < 12) { if (q == 2 && (ax == 8 || ax == 9)) w.set(x, F + 1, z, m("table_wood")); else if (q == 1 && ax == 8) w.set(x, F + 1, z, seat("seat_black", S)); else if (q == 3 && ax == 9) w.set(x, F + 1, z, seat("seat_black", N)); } }
        }
    }

    /** 懺悔花園：十三格見方的花園，浮在一個不會動的天空裡。 */
    static final class L214 extends Kit3 {
        static final int P = 256;
        L214() { super("level_214"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 128, 101, fd(z, P) * P + 132); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 128, b = fm(z, P) - 128, r = Math.max(Math.abs(a), Math.abs(b)), Y = 100; if (r > 9) return; double und = Math.hypot(a, b); if (und < 9.5) w.fill(x, Y - 3 - (int) ((9.5 - und) * 0.8), Y - 1, z, DIRT); if (r > 6) { return; }
            w.fill(x, Y - 3, Y - 1, z, DIRT); boolean path = Math.abs(a) <= 1 && b > -2 || Math.abs(und - 3.4) < 0.7; w.set(x, Y, z, path ? pick(seed, x, z, 3201, Blocks.GRAVEL, Blocks.GRAVEL, Blocks.COBBLESTONE) : GRASS); if (r == 6) { if (b == 6 && a == 0) { exit(w, x, Y + 1, z, "metal"); return; } boolean post = fm(a, 3) == 0 && fm(b, 3) == 0; w.fill(x, Y + 1, Y + (post ? 4 : 3), z, post ? v(Blocks.POLISHED_BLACKSTONE_WALL) : IRON); return; }
            if (a == 0 && b == 0) { w.fill(x, Y + 1, Y + 2, z, v(Blocks.CHISELED_STONE_BRICKS)); w.fill(x, Y + 3, Y + 5, z, v(Blocks.ANDESITE_WALL)); w.set(x, Y + 6, z, v(Blocks.CHISELED_STONE_BRICKS)); return; }          // 花園中央的石像
            double t = Math.hypot(a + 4, b + 4); if (a == -4 && b == -4) { w.fill(x, Y + 1, Y + 7, z, v(Blocks.OAK_LOG)); w.fill(x, Y + 8, Y + 10, z, leaf(Blocks.OAK_LEAVES)); return; } if (t < 3.6) { int k = (int) (3.6 - t); w.fill(x, Y + 6 - k / 2, Y + 7 + k, z, leaf(Blocks.OAK_LEAVES)); }
            if (!path) { double q = u(seed, x, z, 3202); if (r == 5 && q < 0.75) w.set(x, Y + 1, z, v(Blocks.ROSE_BUSH)); if (r == 5 && q < 0.75) w.set(x, Y + 2, z, v(Blocks.ROSE_BUSH).setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)); else if (r < 5 && q < 0.7) w.set(x, Y + 1, z, v(q < 0.45 ? Blocks.OXEYE_DAISY : q < 0.55 ? Blocks.AZURE_BLUET : Blocks.SHORT_GRASS)); }
        }
    }

    /** 港畔景觀：窗戶是假的，門是鎖的，紅綠燈還在跟沒有人的街道打招呼。 */
    static final class L215 extends Kit3 {
        static final int P = 640, BX = 64, BZ = 56;
        L215() { super("level_215"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 198, F + 1, fd(z, BZ) * BZ + 5); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P); w.fill(x, 0, F - 12, z, STONE);
            if (a < 120) { boolean pier = fm(z, 70) < 9 && a > 24; w.fill(x, F - 11, F - 10, z, v(Blocks.CLAY)); if (pier) { boolean edge = fm(z, 70) == 0 || fm(z, 70) == 8; if (edge && fm(a, 8) == 0) w.fill(x, F - 10, F + 2, z, v(Blocks.STRIPPED_DARK_OAK_LOG)); else w.fill(x, F - 9, F - 3, z, WATER); w.set(x, F, z, u(seed, x, z, 3211) < 0.09 ? AIR : nn(seed, x, z, 9, 3212) > 0.5 ? v(Blocks.CRACKED_STONE_BRICKS) : m("rotten_planks")); if (fm(z, 70) == 4 && fm(a, 26) == 0) w.fill(x, F + 1, F + 2, z, v(Blocks.IRON_BLOCK)); } else w.fill(x, F - 9, F - 3, z, WATER); return; }
            if (a < 126) { w.fill(x, F - 11, F, z, v(Blocks.CRACKED_STONE_BRICKS)); if (a == 120 && fm(z, 5) > 0 && fm(z, 70) > 9) w.set(x, F + 1, z, IRON); if (a == 121 && fm(z, 8) == 0 && fm(z, 70) > 9) w.fill(x, F - 5, F, z, ladder(WEST)); return; }
            w.fill(x, F - 11, F - 1, z, STONE); int i = fm(a - 128, BX), j = fm(z, BZ), cx = fd(x, P) * 31 + fd(a - 128, BX), cz = fd(z, BZ); boolean rx = i > 47, rz = j < 13; int c = rx ? i - 48 : j;
            if (rx || rz) { boolean walk = rx && rz ? false : rx ? c < 2 || c > 13 : c < 2 || c > 10; w.set(x, F, z, walk ? mod(ModBlocks.SIDEWALK) : !(rx && rz) && (rx ? c == 7 || c == 9 : c == 5 || c == 7) ? v(Blocks.YELLOW_TERRACOTTA) : mod(ModBlocks.ASPHALT)); if (rx && rz && c == 2 && j == 2) { w.fill(x, F + 1, F + 9, z, IRON); } if (rx && j == 2 && c > 2 && c < 8) { w.set(x, F + 9, z, IRON); if (c == 7) { w.set(x, F + 8, z, v(Blocks.RED_CONCRETE)); w.set(x, F + 7, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, F + 6, z, v(Blocks.GREEN_TERRACOTTA)); } } if (rx && !rz && c == 1 && fm(z, 28) == 20) { w.fill(x, F + 1, F + 8, z, IRON); w.set(x, F + 9, z, v(Blocks.OCHRE_FROGLIGHT)); } if (rz && !rx) { int k = fm(i, 9); if ((c == 2 || c == 3 || c == 4) && i < 45 && u(seed, cx * 9L + i / 9, cz, 3213) < 0.6 && k < 6) car(w, x, F + 1, z, c - 2, k, pick(seed, cx * 9 + i / 9, cz, 3214, Blocks.BLACK_CONCRETE, Blocks.GRAY_CONCRETE, Blocks.WHITE_CONCRETE), false, false, seed); if (c == 11 && fm(i, 24) == 12) w.fill(x, F + 1, F + 13, z, v(Blocks.STRIPPED_SPRUCE_LOG)); } return; }
            int p = i, q = j - 13, W = 48, D = 43; long s = h(seed, cx, cz, 3215); int k = Math.floorMod(s, 6); w.set(x, F, z, k == 0 ? v(Blocks.SMOOTH_STONE) : GRASS); BlockState win = m("stone_window");
            if (k == 0) { hotel(w, x, z, p, q, seed); return; } if (k == 1) { double d = Math.hypot(p - 5, q - 5); if (d < 46 && p >= 5 && q >= 5) { boolean track = p + q < 14 || Math.abs(p - q) < 1 && p < 24 || p < 7 && q < 24 || q < 7 && p < 24; w.set(x, F, z, track || d < 22 && p < 24 && q < 24 && (p > 21 || q > 21) ? v(Blocks.COARSE_DIRT) : v(Blocks.MOSS_BLOCK)); } if (p == 0 || q == 0 || p == W - 1 || q == D - 1) { if (q == 0 && p == 24) { exit(w, x, F + 1, z, "metal"); w.fill(x, F + 4, F + 9, z, IRON); } else w.fill(x, F + 1, F + 9, z, IRON); } return; }                                                 // 港畔球場
            int lot = p / 16, lp = p % 16; long t = h(seed, cx * 3L + lot, cz, 3216); int fl = 2 + Math.floorMod(t, k == 2 ? 6 : 2), H = fl * 5 + 1; BlockState wall = v(new Block[]{Blocks.BRICKS, Blocks.WHITE_TERRACOTTA, Blocks.BROWN_TERRACOTTA, Blocks.LIGHT_GRAY_TERRACOTTA}[Math.floorMod(t >> 8, 4)]); if (q < 3 || q > 30) { if (q == 1 && u(seed, x, z, 3217) < 0.2) w.set(x, F + 1, z, leaf(Blocks.OAK_LEAVES)); return; }
            boolean e = lp == 0 || lp == 15 || q == 3 || q == 30; int y0 = F + 1; if (e) { w.fill(x, y0, F + H, z, wall); int o = lp == 0 || lp == 15 ? q : lp; if (fm(o, 5) >= 2 && fm(o, 5) < 4) for (int f = 0; f < fl; f++) w.fill(x, F + 3 + f * 5, F + 4 + f * 5, z, win); if (q == 3 && lp == 7) { w.fill(x, F + 1, F + 5, z, wall); exit(w, x, F + 1, z, new String[]{"white", "wooden", "dark_wood", "glass", "blue"}[Math.floorMod(t >> 12, 5)]); } w.set(x, F + H + 1, z, v(Blocks.SMOOTH_STONE)); } else { w.fill(x, y0, F + H, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (Math.floorMod(t >> 16, 3) == 0 && q > 8 && q < 12 && lp > 4 && lp < 8) w.fill(x, F + H, F + H + 4, z, BRICK); }
        }
        void hotel(Writer w, int x, int z, int p, int q, long seed) {
            if (p < 3 || p > 44 || q < 3 || q > 39) return; boolean e = p == 3 || p == 44 || q == 3 || q == 39; int H = 150; w.set(x, F, z, v(Blocks.POLISHED_DIORITE)); int o = p == 3 || p == 44 ? q : p; if (e) { for (int y = F + 1; y <= F + H; y++) w.set(x, y, z, y < F + 14 ? fm(o, 7) == 3 ? v(Blocks.DARK_OAK_PLANKS) : GLASS : fm(y - F, 5) < 2 || fm(o, 4) == 0 ? v(Blocks.BLUE_TERRACOTTA) : v(Blocks.LIGHT_BLUE_STAINED_GLASS)); if (q == 3 && Math.abs(p - 24) < 3) w.fill(x, F + 1, F + 5, z, AIR); return; }
            boolean core = p > 14 && p < 34 && q > 16 && q < 30; w.set(x, F + 14, z, QUARTZ); if (core) { boolean ce = p == 15 || p == 33 || q == 17 || q == 29; w.fill(x, F + 1, F + H, z, ce ? v(Blocks.DARK_OAK_PLANKS) : BLACK); if (q == 17 && (p == 20 || p == 28)) exit(w, x, F + 1, z, p == 20 ? "elevator" : "stairwell"); } else { if (fm(p, 9) == 6 && fm(q, 9) == 1) { w.set(x, F + 13, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, F + 6, z, glow(13)); } if (q == 11 && p > 16 && p < 32) w.set(x, F + 1, z, v(Blocks.DARK_OAK_PLANKS)); if ((p == 8 || p == 40) && fm(q, 6) == 0) w.set(x, F + 1, z, seat("seat_red", p == 8 ? EAST : WEST)); for (int y = F + 19; y < F + H; y += 5) w.set(x, y, z, v(Blocks.LIGHT_GRAY_CONCRETE)); } w.set(x, F + H, z, v(Blocks.GRAY_CONCRETE));
        }
    }

    /** 宏偉博覽館：窗外永遠是夕陽，走廊每次都不一樣長。 */
    static final class L216 extends Kit3 {
        static final int C = 72, H = 44;
        static final String[] SHOW = {"exhibit_pots", "exhibit_bust", "exhibit_bones", "exhibit_mask"};
        L216() { super("level_216"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 36, F + 1, fd(z, C) * C + 22); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C) - 36, b = fm(z, C) - 36, cx = fd(x, C), cz = fd(z, C), aa = Math.abs(a), ab = Math.abs(b), k = Math.floorMod(h(seed, cx, cz, 3221), 3); BlockState tr = v(Blocks.SMOOTH_SANDSTONE), wal = v(Blocks.DARK_OAK_PLANKS), mar = v(Blocks.QUARTZ_BLOCK); w.fill(x, F - 14, F - 13, z, STONE);
            // 地下樓層：低矮的走廊，機械鐘的滴答聲都從這裡來
            boolean cel = fm(x, 24) < 6 || fm(z, 24) < 6; w.fill(x, F - 12, F - 1, z, cel ? AIR : v(Blocks.DARK_OAK_PLANKS)); w.set(x, F - 12, z, v(Blocks.POLISHED_ANDESITE)); w.set(x, F - 2, z, tr); w.set(x, F - 1, z, tr); if (cel && fm(x, 24) == 3 && fm(z, 24) == 3) w.set(x, F - 5, z, glow(9)); if (!cel && (fm(x, 24) == 6 || fm(z, 24) == 6) && fm(x + z, 6) == 0) w.set(x, F - 9, z, m("wall_clock"));
            boolean wall = aa >= 34 || ab >= 34, door = aa >= 34 ? round(b, 7, 14) > 0 : round(a, 7, 14) > 0; w.set(x, F, z, fm(a / 3 + b / 3, 2) == 0 ? WHITE : v(Blocks.CALCITE));
            if (wall) { w.fill(x, F + 1, F + H, z, tr); w.fill(x, F + 1, F + 8, z, wal); w.set(x, F + 9, z, mar); int d = aa >= 34 ? round(b, 7, 14) : round(a, 7, 14); if (door && !(aa >= 34 && ab >= 34)) w.fill(x, F + 1, F + d, z, AIR); else { int o = aa >= 34 ? b : a, r = round(fm(o + 36, 12) - 6, 3, 34); if (r > 0 && (aa == 34 || ab == 34) && !(aa >= 34 && ab >= 34)) w.fill(x, F + 24, F + r, z, m("dusk_window")); } return; }
            int vault = round(b, 33, H - 14); w.fill(x, F + vault, F + H + 24, z, tr); if (fm(a, 11) == 0) w.fill(x, F + vault - 1, F + vault, z, v(Blocks.IRON_BLOCK)); if (Math.abs(b) > 9 && Math.abs(b) < 15 && fm(a, 11) != 0) w.fill(x, F + vault, F + vault + 1, z, m("dusk_window")); if (fm(a, 10) == 3 && fm(b, 10) == 5) w.set(x, F + 6, z, glow(13));
            // 兩側的列柱與二樓迴廊
            boolean gal = ab > 22; if (gal) { w.fill(x, F + 16, F + 17, z, tr); if (ab == 23) { w.set(x, F + 18, z, v(Blocks.SANDSTONE_WALL)); } } if (pillar(w, x, z, fm(a + 5, 11) - 5, ab - 25, 1, F + 1, F + 15, mar, Blocks.SANDSTONE_WALL, mar)) return; if (gal && ab > 28 && aa >= 9 && aa <= 24) { int st = aa - 8; if (ab < 32) { w.fill(x, F + 1, F + st, z, tr); w.set(x, F + 16, z, st > 11 ? AIR : tr); w.set(x, F + 17, z, st > 11 ? AIR : tr); if (st >= 16) { w.fill(x, F + 1, F + 17, z, tr); } } }
            if (cx == 0 && cz == 0 || k == 0) { if (ab == 4 && aa < 8 || ab < 4 && aa == 8) w.set(x, F + 1, z, wal); if (a == -30 && b == 0) { exit(w, x, F + 1, z, "dark_wood"); } }
            else if (k == 1) { if (fm(a, 9) == 4 && fm(b, 9) == 4 && ab < 20 && aa > 3) { w.set(x, F + 1, z, mar); w.set(x, F + 2, z, m(SHOW[ri(seed, x, z, 3222, 4)])); w.set(x, F + 3, z, GLASS); } }
            else { boolean cs = fm(a, 14) > 3 && fm(a, 14) < 12 && fm(b, 9) < 3 && ab < 21; if (cs) { w.set(x, F + 1, z, wal); w.set(x, F + 2, z, u(seed, x, z, 3223) < 0.5 ? m(SHOW[ri(seed, x, z, 3224, 4)]) : AIR); w.set(x, F + 3, z, GLASS); } }
            if (a == 20 && b >= -14 && b <= -3) { int st = b + 14; w.fill(x, F - st, F, z, AIR); w.set(x, F - st - 1, z, stairs(Blocks.SANDSTONE_STAIRS, N)); } if ((a == 19 || a == 21) && b >= -14 && b <= -3) w.set(x, F + 1, z, v(Blocks.SANDSTONE_WALL)); if (a == 20 && b == -2) w.fill(x, F - 11, F - 3, z, AIR);
        }
    }

    /** 太空垃圾場：沒有空氣，沒有聲音，只有太空站的碎片繞著一顆不能降落的行星。 */
    static final class L217 extends Kit3 {
        static final int C = 84;
        L217() { super("level_217"); }
        static int cy(long seed, int cx, int cz) { return 90 + ri(seed, cx, cz, 3231, 60); }
        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, C), cz = fd(z, C); return at(cx * C + 42, cy(seed, cx, cz) - 3, cz * C + 42); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 42, b = fm(z, C) - 42, y = cy(seed, cx, cz); BlockState hull = m("station_hull"); double dep = nn(seed, x, z, 90, 3232); w.fill(x, 0, 4 + (int) (dep * 9), z, m("planet_haze"));                                    // 行星的大氣
            int[] n = {y, cy(seed, cx + 1, cz), cy(seed, cx, cz + 1), cy(seed, cx - 1, cz), cy(seed, cx, cz - 1)}; boolean alongX = Math.abs(a) >= Math.abs(b); int o = alongX ? b : a, l = alongX ? a : b, yy = y; if (Math.abs(l) > 22) { int ny = alongX ? l > 0 ? n[1] : n[3] : l > 0 ? n[2] : n[4]; yy = y + (int) ((ny - y) * (Math.abs(l) - 22) / 40.0); }
            boolean torn = Math.abs(l) > 22 && u(seed, alongX ? Math.min(cx, cx + (l > 0 ? 1 : -1)) : cx, alongX ? cz + 500 : Math.min(cz, cz + (l > 0 ? 1 : -1)), 3233) < 0.4 && Math.abs(l) > 27 + 5 * nn(seed, x, z, 5, 3234);
            int R = Math.abs(l) <= 12 ? 8 : 5; if (Math.abs(l) <= 12) { double d = Math.hypot(a, b); if (d < 11) { int up = 8; w.fill(x, y - 5, y + 6, z, hull); if (d < 9.5) w.fill(x, y - 3, y + 4, z, AIR); if (d < 9.5) w.set(x, y - 4, z, mod(ModBlocks.METAL_GRATING)); if (d >= 9.5 && Math.abs(o) <= 2) w.fill(x, y - 3, y, z, AIR); if (a == 0 && b == 0) w.set(x, y + 5, z, v(Blocks.REDSTONE_BLOCK)); if (a == 3 && b == 3) w.set(x, y + 1, z, glow(9)); if (d > 8 && d < 9.5 && Math.abs(Math.abs(a) - Math.abs(b)) < 2) w.set(x, y - 3, z, m("station_console")); if (a == 5 && b == -5 && Math.floorMod(h(seed, cx, cz, 3235), 3) == 0) { w.fill(x, y - 3, y + 4, z, hull); exit(w, x, y - 3, z, "metal"); } if (Math.abs(a) == 4 && b == 0) w.set(x, y - 4, z, m("station_red")); } }
            if (Math.abs(l) > 9 && Math.abs(o) <= 4 && !torn) { int h2 = (int) Math.sqrt(20 - o * o); if (o * o <= 20) { w.fill(x, yy - h2, yy + h2, z, Math.abs(o) >= 3 && fm(l, 7) == 3 ? GLASS : hull); int i2 = o * o <= 9 ? (int) Math.sqrt(9.5 - o * o) : -1; if (i2 >= 0) { w.fill(x, yy - Math.min(i2, 3), yy + i2, z, AIR); if (i2 > 1) w.set(x, yy - 3, z, mod(ModBlocks.METAL_GRATING)); if (o == 0 && fm(l, 6) == 0) { w.set(x, yy + 3, z, m("station_red")); w.set(x, yy + 1, z, glow(8)); } } } if (fm(l, 12) == 0 && Math.abs(o) == 4) w.set(x, yy, z, hull); }
            // 太陽能板與漂著的碎片
            if (Math.abs(l) > 25 && Math.abs(l) < 34 && Math.abs(o) > 5 && Math.abs(o) < 24 && u(seed, cx, cz * 4L + (alongX ? 1 : 0) + (l > 0 ? 2 : 0), 3236) < 0.6 && !torn) w.set(x, yy, z, Math.abs(l) == 29 ? v(Blocks.IRON_BLOCK) : m("solar_panel"));
            int gx = fd(x, 13), gz = fd(z, 13), dy = 40 + ri(seed, gx, gz, 3237, 170); double rr = 1 + u(seed, gx, gz, 3238) * 4, d = Math.hypot(fm(x, 13) - 6, (fm(z, 13) - 6) * (1 + u(seed, gx, gz, 3239))); if (d < rr && Math.abs(dy - y) > 14) { int t = (int) (rr - d) / 2; w.fill(x, dy - t, dy + t + ri(seed, x, z, 3240, 2), z, switch (ri(seed, gx, gz, 3241, 6)) { case 0 -> m("solar_panel"); case 1 -> v(Blocks.IRON_BLOCK); case 2 -> v(Blocks.VERDANT_FROGLIGHT); case 3 -> mod(ModBlocks.INDUSTRIAL_PANEL); default -> hull; }); }
        }
    }

    /** 亡人里：地面上是長滿藤蔓的碉堡，地底下是好幾哩的塗鴉。 */
    static final class L218 extends Kit3 {
        static final int C = 48;
        L218() { super("level_218"); }
        static int ground(long seed, int x, int z) { return F + 34 + (int) (nn(seed, x, z, 44, 3251) * 14); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 24, F + 1, fd(z, C) * C + 10); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, C) - 24, b = fm(z, C) - 24, cx = fd(x, C), cz = fd(z, C), aa = Math.abs(a), ab = Math.abs(b); BlockState con = nn(seed, x, z, 6, 3252) > 0.6 ? mod(ModBlocks.WET_CONCRETE) : v(Blocks.LIGHT_GRAY_CONCRETE); w.fill(x, 0, g - 5, z, STONE); w.fill(x, g - 4, g, z, DIRT); w.set(x, g, z, GRASS);
            boolean rm = Math.floorMod(h(seed, cx, cz, 3253), 3) != 0; int t1 = round(a, 5, 6), t2 = round(b, 5, 6), h1 = Math.max(t1, t2); boolean room = rm && aa < 16 && ab < 16; boolean shell = rm && aa < 18 && ab < 18 || aa < 8 || ab < 8; if (shell) w.fill(x, F - 2, F + 16, z, u(seed, x, fd(z, 3), 3254) < 0.35 ? m("graffiti_wall") : con); int up = room ? 13 : h1; if (up > 0) { w.fill(x, F + 1, F + up, z, AIR); boolean gut = !room && (t2 > t1 ? ab == 0 : aa == 0); w.set(x, F, z, gut ? v(Blocks.MUD) : con); if (u(seed, x, z, 3255) < 0.02) w.set(x, F + 1, z, pick(seed, x, z, 3256, Blocks.BARREL, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.IRON_TRAPDOOR)); if (fm(a, 12) == 0 && b == 0 || fm(b, 12) == 0 && a == 0 || room && aa == 10 && ab == 10) { w.set(x, F + up, z, u(seed, x, z, 3257) < 0.4 ? DEAD : BULB); if (u(seed, x, z, 3257) >= 0.4) w.set(x, F + 5, z, glow(13)); } if (room && fm(a, 10) == 5 && fm(b, 10) == 5) w.fill(x, F + 1, F + 13, z, con); if (room && a == -12 && b == 9 && Math.floorMod(h(seed, cx, cz, 3258), 3) == 0) w.chest(x, F + 1, z, S, h(seed, cx, cz, 3259)); }
            // 梯井：從房間一路爬到地面的碉堡
            int gc = ground(seed, cx * C + 38, cz * C + 38), p = a - 14, q = b - 14; if (rm && p == 0 && q == 0) { w.fill(x, F + 1, gc + 1, z, ladder(N)); w.fill(x, gc + 2, gc + 5, z, AIR); } else if (rm && p == 0 && q == -1) w.fill(x, F + 1, gc + 5, z, AIR); else if (rm && Math.abs(p) <= 1 && q >= -2 && q <= 1) w.fill(x, F + 14, gc, z, con);
            if (rm && Math.abs(p) <= 8 && Math.abs(q) <= 6) { boolean e = Math.abs(p) == 8 || Math.abs(q) == 6; if (!(p == 0 && (q == 0 || q == -1))) w.fill(x, Math.min(g, gc) - 1, gc, z, con); w.fill(x, gc + 1, gc + 7, z, e ? u(seed, x, z, 3260) < 0.5 ? m("graffiti_wall") : con : AIR); if (p == 0 && q == 0) w.set(x, gc + 1, z, ladder(N)); if (p == 1 && q == 1 || p == 0 && q == 1) w.fill(x, gc + 1, gc + 2, z, con); if (e && fm(p + q, 5) != 0) w.set(x, gc + 4, z, AIR); if (q == -6 && Math.abs(p) <= 1) w.fill(x, gc + 1, gc + 4, z, AIR); w.fill(x, gc + 7, gc + 8, z, con); if (u(seed, x, z, 3261) < 0.4) w.set(x, gc + 9, z, leaf(Blocks.OAK_LEAVES)); return; }
            if (Outdoor2.tree(w, x, z, g, 8, 15, 0.8, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 3262, (s, t) -> { int A = fm(s, C) - 38, B = fm(t, C) - 38; return Math.abs(A) < 13 && Math.abs(B) < 13 ? -40 : ground(seed, s, t); })) return; double r = u(seed, x, z, 3263); if (r < 0.5) w.set(x, g + 1, z, r < 0.08 ? leaf(Blocks.OAK_LEAVES) : v(r < 0.25 ? Blocks.FERN : Blocks.SHORT_GRASS));
        }
    }

    /** 美好昔日：起床、收書包、走過起霧的馬路、上學。然後再來一次。 */
    static final class L219 extends Kit3 {
        static final int P = 420, Q = 96;
        static final House HOME = new House(18, 14, 1, 6, m0("pale_plaster"), WHITE, v(Blocks.DEEPSLATE_TILES), PANE, LANTERN, "bed", "kitchen", "living", "bath");
        static BlockState m0(String s) { return v(Blocks.YELLOW_TERRACOTTA); }
        L219() { super("level_219"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 26, F + 1, fd(z, Q) * Q + 48); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, Q) - 48, ab = Math.abs(b); w.fill(x, F - 6, F - 1, z, DIRT); w.set(x, F, z, GRASS);
            if (a < 60) { if (house(w, x, z, a - 24, b - 4, F, HOME, null, seed)) return; if (ab <= 1 || a > 57) w.set(x, F, z, v(Blocks.SMOOTH_STONE)); else if (u(seed, x, z, 3271) < 0.1) w.set(x, F + 1, z, v(u(seed, x, z, 3272) < 0.3 ? Blocks.WHITE_TULIP : Blocks.SHORT_GRASS)); if (ab == 20) w.fill(x, F + 1, F + 3, z, WHITE); return; }
            if (a < 280) { if (ab <= 8) { w.set(x, F, z, ab > 5 ? mod(ModBlocks.SIDEWALK) : b == 0 && fm(a, 6) < 3 ? v(Blocks.YELLOW_CONCRETE) : fm(a, 44) < 6 && fm(b, 2) == 0 ? WHITE : mod(ModBlocks.ASPHALT)); if (ab == 7 && fm(a, 44) == 0) { w.fill(x, F + 1, F + 8, z, IRON); w.set(x, F + 9, z, v(Blocks.OCHRE_FROGLIGHT)); } return; } int bi = fd(a, 32), bp = fm(a, 32), s = b > 0 ? 1 : 0; if (bp < 2 || ab > 44) { w.set(x, F, z, v(Blocks.GRAVEL)); return; } int H = 45 + ri(seed, bi + fd(x, P) * 9, s + fd(z, Q) * 2, 3273, 100); boolean e = bp == 2 || bp == 31 || ab == 9 || ab == 44; int o = bp == 2 || bp == 31 ? ab : bp; BlockState wl = v(new Block[]{Blocks.BRICKS, Blocks.LIGHT_GRAY_CONCRETE, Blocks.BROWN_TERRACOTTA, Blocks.STONE_BRICKS}[ri(seed, bi, s, 3274, 4)]); if (e) { w.fill(x, F + 1, F + H, z, wl); for (int y = F + 9; y < F + H - 3; y += 6) if (fm(o, 4) > 1) w.fill(x, y, y + 3, z, v(Blocks.GRAY_STAINED_GLASS)); if (ab == 9 && o > 4 && o < 29) { w.fill(x, F + 2, F + 5, z, GLASS); w.fill(x, F + 6, F + 7, z, m("shop_sign")); } if (ab == 9 && (o == 16 || o == 17)) w.fill(x, F + 1, F + 4, z, AIR); } else { w.set(x, F, z, v(Blocks.POLISHED_ANDESITE)); w.set(x, F + 8, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (fm(bp, 5) == 0 && ab > 18 && ab < 40) w.fill(x, F + 1, F + 2, z, v(Blocks.OAK_PLANKS)); if (fm(bp, 10) == 6 && fm(ab, 10) == 5) w.set(x, F + 5, z, glow(6)); } w.set(x, F + H, z, wl); return; }
            // 學校：一條長走廊，兩邊都是教室，走到底就是你家的門前
            int c = fm(a - 280, 22), H = 12; w.set(x, F, z, ab <= 5 ? mod(ModBlocks.LINOLEUM) : v(Blocks.OAK_PLANKS)); if (ab > 30) return; w.set(x, F + H, z, mod(ModBlocks.CEILING_TILE)); w.set(x, F + H + 1, z, BRICK); boolean end = a == 280 || a == P - 1; if (end || ab == 30) { w.fill(x, F + 1, F + H, z, BRICK); if (end && ab <= 2) w.fill(x, F + 1, F + 5, z, AIR); if (ab == 30 && c > 4 && c < 18 && fm(c, 5) != 0) w.fill(x, F + 3, F + 8, z, GLASS); return; }
            if (ab == 6) { w.fill(x, F + 1, F + H, z, v(Blocks.WHITE_TERRACOTTA)); if (c == 3 || c == 4) w.fill(x, F + 1, F + 4, z, AIR); else if (c > 6 && c < 20) w.fill(x, F + 1, F + 2, z, m("school_locker")); return; } if (ab < 6) { if (fm(a, 9) == 0 && b == 0) { w.set(x, F + H, z, LAMP); w.set(x, F + 6, z, glow(11)); } return; }
            if (c == 0) { w.fill(x, F + 1, F + H, z, v(Blocks.WHITE_TERRACOTTA)); if (ab > 14 && ab < 24) w.fill(x, F + 3, F + 5, z, m("chalkboard")); return; } if (c == 11 && ab == 18) { w.set(x, F + H, z, LAMP); w.set(x, F + 6, z, glow(13)); } if (fm(c, 5) == 1 && c > 5 && fm(ab, 5) >= 1 && fm(ab, 5) <= 2 && ab > 9) w.set(x, F + 1, z, m("table_wood")); if (fm(c, 5) == 2 && c > 5 && fm(ab, 5) == 1 && ab > 9) w.set(x, F + 1, z, seat("seat_black", WEST)); if (ab == 29 && c > 3) w.fill(x, F + 1, F + 2, z, fm(c, 4) == 0 ? v(Blocks.BOOKSHELF) : v(Blocks.OAK_PLANKS));
        }
    }

    /** 泥土實驗室：會塌的泥隧道，直上直下。挖牆的聲音，牠們聽得見。 */
    static final class L220 extends Kit3 {
        static final int C = 34;
        L220() { super("level_220"); }
        static int cy(long seed, int cx, int cz) { return F + 8 + ri(seed, cx, cz, 3281, 6) * 14; }
        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, C), cz = fd(z, C); return at(cx * C + 17, cy(seed, cx, cz) + 1, cz * C + 17); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 17, b = fm(z, C) - 17, y = cy(seed, cx, cz); double n = nn(seed, x, z, 7, 3282); BlockState d = m("lab_dirt"), s = v(Blocks.PACKED_MUD); for (int q = 0; q < 170; q += 4) w.fill(x, q, q + 3, z, nn(seed, x + q * 3, z - q, 11, 3283) > 0.6 ? v(Blocks.DRIPSTONE_BLOCK) : n > 0.6 ? s : d);
            boolean ax = Math.abs(a) >= Math.abs(b); int l = ax ? a : b, o = ax ? b : a; int ny = ax ? cy(seed, cx + (l > 0 ? 1 : -1), cz) : cy(seed, cx, cz + (l > 0 ? 1 : -1)); boolean hub = Math.hypot(a, b) < 7 + n * 5; if (hub) { int up = (int) (6 + Math.sqrt(Math.max(0, 140 - a * a - b * b)) + n * 5); w.fill(x, y + 1, y + up, z, AIR); if (u(seed, x, z, 3284) < 0.05) w.set(x, y + 1, z, v(Blocks.ROOTED_DIRT)); }
            // 每一對洞穴之間：平的、陡的，或整條垂直的豎井
            int mid = 17, dist = Math.abs(l); double wob = (nn(seed, x, z, 9, 3285) - 0.5) * 3; if (Math.abs(o + wob) < 2.4 && dist > 4) { if (dist < mid - 1) w.fill(x, y + 1, y + 4 + (int) (n * 3), z, AIR); } if (dist >= mid - 2 && Math.abs(o) <= 2) { int lo = Math.min(y, ny), hi = Math.max(y, ny); w.fill(x, lo + 1, hi + 6, z, AIR); if (o == 0) w.fill(x, lo + 1, hi + 1, z, dist == mid || l == -mid + 0 ? AIR : AIR); if (Math.abs(o) == 2) w.fill(x, lo + 1, hi, z, o == 2 ? ladderWall(ax) : AIR); }
            if (Math.abs(o) == 3 && dist >= mid - 2) w.fill(x, Math.min(y, ny), Math.max(y, ny) + 1, z, s); if (a == 4 && b == 4 && Math.floorMod(h(seed, cx, cz, 3286), 4) == 0) { for (int q = y + 1; q < y + 20; q++) w.set(x, q, z, AIR); w.set(x, y, z, m("dirt_hatch")); w.set(x, y + 1, z, AIR); } if (a == 0 && b == 3 && Math.floorMod(h(seed, cx, cz, 3287), 4) == 0) w.set(x, y + 4, z, glow(6));
        }
        static BlockState ladderWall(boolean ax) { return ladder(ax ? N : WEST); }
    }

    /** 夢幻景象：從一間大到不像話的學生餐廳，走進別人作過的夢，最後走進虛空。 */
    static final class L221 extends Kit3 {
        static final int P = 720;
        L221() { super("level_221"); }
        static double rad(int x, int z) { return Math.hypot(fm(x, P) - 360, fm(z, P) - 360); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 360, F + 1, fd(z, P) * P + 360); }
        static int ground(long seed, int x, int z) { double r = rad(x, z); return (int) (F + Math.min(1, Math.max(0, r - 92) / 40) * (nn(seed, x, z, 40, 3291) - 0.3) * 40 * (r > 270 ? Math.max(0, 1 - (r - 270) / 30) : 1)); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 360, b = fm(z, P) - 360, aa = Math.abs(a), ab = Math.abs(b), H = 26; double r = rad(x, z);
            if (aa <= 66 && ab <= 50) { w.fill(x, F - 6, F - 1, z, STONE); w.set(x, F, z, v(Blocks.POLISHED_ANDESITE)); boolean e = aa == 66 || ab == 50; w.fill(x, F + H, F + H + 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (e) { int o = aa == 66 ? b : a; w.fill(x, F + 1, F + H, z, fm(o, 12) < 2 ? v(Blocks.LIGHT_GRAY_CONCRETE) : fm(o, 4) == 0 ? v(Blocks.GRAY_CONCRETE) : GLASS); w.fill(x, F + 1, F + 2, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (Math.abs(o) <= 2) w.fill(x, F + 1, F + 5, z, AIR); return; } if (fm(a, 12) == 0 && fm(b, 14) < 7) { w.set(x, F + H, z, LAMP); if (fm(b, 14) == 3) w.set(x, F + 6, z, glow(15)); } if (ab > 44 && aa > 8) { if (ab == 45) w.set(x, F + 1, z, fm(a, 3) == 0 ? m("hot_plate") : v(Blocks.IRON_BLOCK)); if (ab == 46) w.fill(x, F + 6, F + 7, z, v(new Block[]{Blocks.ORANGE_CONCRETE, Blocks.GREEN_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.RED_CONCRETE}[fm(a / 16, 4)])); return; } int i = fm(a, 11) - 5, j = fm(b, 11) - 5; double d = Math.hypot(i, j); if (aa < 60 && ab < 40 && (aa > 5 || ab > 5)) { if (d < 1.9) w.set(x, F + 1, z, m("table_white")); else if ((Math.abs(i) == 3 && j == 0 || Math.abs(j) == 3 && i == 0) && u(seed, x, z, 3292) < 0.85) w.set(x, F + 1, z, seat("seat_black", i > 0 ? WEST : i < 0 ? EAST : j > 0 ? N : S)); } return; }
            if (r > 335) { return; }
            if (r > 285) { w.fill(x, F - 3, F - 1, z, BLACK); if (nn(seed, x, z, 8, 3293) > (330 - r) / 50 + 0.15) { w.fill(x, F - 3, F, z, AIR); return; } w.set(x, F, z, fm(a, 12) == 0 && fm(b, 40) < 24 ? WHITE : mod(ModBlocks.ASPHALT)); if (fm(a, 24) == 3 && fm(b, 24) == 8) { w.fill(x, F + 1, F + 9, z, v(Blocks.GRAY_CONCRETE)); } if (r < 325) w.fill(x, F + 10, F + 11, z, v(Blocks.GRAY_CONCRETE)); int i = fm(a, 12), j = fm(b, 40); if (i > 3 && i < 7 && j > 10 && j < 17 && u(seed, fd(x, 12), fd(z, 40), 3294) < 0.15) car(w, x, F + 1, z, i - 4, j - 11, v(Blocks.BLACK_CONCRETE), true, false, seed); if (a == 0 && b > 300) { w.fill(x, F + 1, F + 8, z, IRON); } if (a == 6 && b == 300) { w.fill(x, F + 1, F + 9, z, v(Blocks.IRON_BLOCK)); exit(w, x, F + 1, z, "metal"); } return; }                                  // 虛空邊緣的停車場
            // 風景畫：每一塊都是別人夢裡重要的東西
            int g = ground(seed, x, z), cx = fd(x, 60), cz = fd(z, 60), k = ri(seed, cx, cz, 3295, 8), p = fm(x, 60) - 30, q = fm(z, 60) - 30, gy = ground(seed, cx * 60 + 30, cz * 60 + 30); boolean far = Math.hypot(fm(cx * 60 + 30, P) - 360, fm(cz * 60 + 30, P) - 360) > 112; terr(w, x, z, g, switch (fm(cx + cz * 2, 4)) { case 0 -> GRASS; case 1 -> v(Blocks.PINK_CONCRETE_POWDER); case 2 -> v(Blocks.MOSS_BLOCK); default -> v(Blocks.LIGHT_BLUE_CONCRETE_POWDER); }, DIRT); if (!far) return; double d = Math.hypot(p, q);
            if (k == 0 && Math.abs(p) <= 9 && Math.abs(q) <= 1) { w.fill(x, gy + 1, gy + 34, z, Math.abs(p) == 9 ? WHITE : v(Blocks.LIGHT_BLUE_STAINED_GLASS)); } else if (k == 1 && d < 14) { int up = (int) Math.sqrt(196 - d * d); w.fill(x, gy + 34 - up, gy + 34 + up, z, v(new Block[]{Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.WHITE_WOOL}[fm((int) (Math.atan2(q, p) * 3), 3)])); if (d < 1) w.fill(x, gy, gy + 20, z, CHAIN); } else if (k == 2 && d < 11 && d > 8.6) w.fill(x, gy, gy + 6 + fm((int) (Math.atan2(q, p) * 8), 5) * 4, z, v(Blocks.QUARTZ_PILLAR)); else if (k == 3 && Math.abs(p) < 8 && Math.abs(q) < 8) { int st = Math.max(Math.abs(p), Math.abs(q)); w.fill(x, gy, gy + 36 - st * 4, z, v(fm(st, 2) == 0 ? Blocks.PURPLE_WOOL : Blocks.MAGENTA_WOOL)); } else if (k == 4 && Math.abs(p) <= 2) { int st = q + 30; w.set(x, gy + 1 + st * 3 / 4, z, v(Blocks.OAK_PLANKS)); if (Math.abs(p) == 2) w.set(x, gy + 2 + st * 3 / 4, z, v(Blocks.OAK_FENCE)); } else if (k == 5 && d < 3) w.fill(x, gy, gy + 40, z, d < 2 ? v(Blocks.STRIPPED_CHERRY_LOG) : v(Blocks.CHERRY_LOG)); else if (k == 5 && d < 18) { int up = (int) Math.sqrt(324 - d * d) / 2; w.fill(x, gy + 38 - up / 3, gy + 38 + up, z, leaf(Blocks.CHERRY_LEAVES)); } else if (k == 6 && d < 4 && d > 2.8) w.fill(x, gy + 1, gy + 14, z, v(Blocks.PEARLESCENT_FROGLIGHT)); if (u(seed, x, z, 3296) < 0.03) w.set(x, g + 1, z, v(Blocks.PINK_TULIP));
        }
    }

    /** 原始資料：李奧的博物館。三層樓的圓廳，翼廊會自己交叉。 */
    static final class L222 extends Kit3 {
        static final int P = 180;
        static final String[] SHOW = {"exhibit_mask", "exhibit_bust", "exhibit_pots", "exhibit_bones"};
        L222() { super("level_222"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 90, F + 1, fd(z, P) * P + 104); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 90, b = fm(z, P) - 90, aa = Math.abs(a), ab = Math.abs(b); double r = Math.hypot(a, b); int FH = 16, T = FH * 3; w.fill(x, F - 3, F, z, STONE); BlockState wh = v(Blocks.WHITE_CONCRETE), tile = fm(x, 5) == 0 || fm(z, 5) == 0 ? v(Blocks.LIGHT_GRAY_CONCRETE) : v(Blocks.CALCITE);
            if (r < 44) { boolean wall = r > 42; w.set(x, F, z, tile); if (wall) { w.fill(x, F + 1, F + T + 6, z, wh); if (Math.min(aa, ab) <= 7) for (int f = 0; f < 3; f++) w.fill(x, F + f * FH + 1, F + f * FH + 11, z, AIR); return; } for (int f = 1; f < 3; f++) if (r > 30) { w.fill(x, F + f * FH - 1, F + f * FH, z, r < 31.2 ? wh : tile); if (r < 31.2) w.set(x, F + f * FH + 1, z, v(Blocks.CYAN_STAINED_GLASS)); } int d = (int) Math.round(Math.toDegrees(Math.atan2(b, a)) / 30); double ca = 33 * Math.cos(Math.toRadians(d * 30)), sa = 33 * Math.sin(Math.toRadians(d * 30)); if (Math.hypot(a - ca, b - sa) < 1.8) w.fill(x, F + 1, F + T + 6, z, wh); w.fill(x, F + T + 6, F + T + 7, z, r < 24 && r > 21 ? wh : r < 24 ? v(Blocks.WHITE_STAINED_GLASS) : wh); if (fm(a, 11) == 5 && fm(b, 11) == 5) { w.set(x, F + 8, z, glow(13)); w.set(x, F + FH + 8, z, glow(13)); w.set(x, F + FH * 2 + 8, z, glow(13)); }
                if (r < 5) { w.fill(x, F + 1, F + (r < 3 ? 2 : 1), z, wh); if (r < 1) w.set(x, F + 3, z, m("exhibit_mask")); } if (a == 0 && b == 9) w.set(x, F + 1, z, m("museum_map"));
                // 沿著牆的弧形樓梯，兩層各半圈
                double an = Math.toDegrees(Math.atan2(b, a)); if (r > 37.5 && r <= 42) for (int f = 0; f < 2; f++) { double s0 = f == 0 ? -77 : 103, t = fmD(an - s0, 360); if (t < 64) { int st = (int) (t / 4) + 1; w.fill(x, F + (f + 1) * FH - 1, F + (f + 1) * FH, z, t > 26 ? AIR : tile); w.set(x, F + f * FH + Math.min(FH, st), z, wh); } } return; }
            boolean wx = ab <= 14, wz = aa <= 14; if (wx || wz) { int o = wx ? b : a, l = wx ? aa : ab, ao = Math.abs(o); for (int f = 0; f < 3; f++) { int y = F + f * FH; w.fill(x, y - 1, y, z, tile); if (ao == 14) { w.fill(x, y + 1, y + FH - 1, z, wh); continue; } if (fm(l, 12) == 0 && ao == 9) w.fill(x, y + 1, y + FH - 2, z, wh); if (fm(l, 6) == 3 && ao == 11) { w.set(x, y + 1, z, v(Blocks.CALCITE)); w.set(x, y + 2, z, m(SHOW[ri(seed, x + f, z, 3301, 4)])); w.set(x, y + 3, z, f == 0 ? GLASS : AIR); } if (fm(l, 12) == 6 && ao < 3 && f != 1) { w.set(x, y + 1, z, v(Blocks.POLISHED_BLACKSTONE)); if (ao == 0) w.set(x, y + 2, z, m(SHOW[ri(seed, x, z + f, 3302, 4)])); } if (f == 1 && fm(l, 10) == 5 && ao == 13) w.fill(x, y + 3, y + 7, z, v(Blocks.STRIPPED_OAK_WOOD)); if (fm(l, 12) == 5 && o == 0) { w.set(x, y + FH - 2, z, LAMP); w.set(x, y + 6, z, glow(13)); } } w.fill(x, F + T - 1, F + T, z, wh); }
        }
        static double fmD(double a, double m) { double r = a % m; return r < 0 ? r + m : r; }
    }

    /** 凝膠：六百公尺寬的果凍方塊，漂在綠色的雲裡。能待的只有裡面的氣泡。 */
    static final class L223 extends Kit3 {
        static final int P = 420, R = 170, C = 34;
        L223() { super("level_223"); }
        static int cy(long seed, int cx, int cz) { return 60 + ri(seed, cx, cz, 3311, 8) * 14; }
        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(fd(x, P) * P + 210, C), cz = fd(fd(z, P) * P + 210, C); return at(cx * C + 17, cy(seed, cx, cz) - 5, cz * C + 17); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 210, b = fm(z, P) - 210; if (Math.max(Math.abs(a), Math.abs(b)) > R) return; int cx = fd(x, C), cz = fd(z, C), p = fm(x, C) - 17, q = fm(z, C) - 17, y = cy(seed, cx, cz), wx = 8 + ri(seed, cx, cz, 3312, 7), wz = 7 + ri(seed, cx, cz, 3313, 7), hh = 6 + ri(seed, cx, cz, 3314, 9); w.fill(x, 24, 232, z, m("gel"));
            if (Math.max(Math.abs(a), Math.abs(b)) > R - 3) return; if (Math.abs(p) <= wx && Math.abs(q) <= wz) { w.fill(x, y - 6, y + hh, z, AIR); w.set(x, y - 7, z, m("gel_skin")); if (p == 0 && q == 0) w.set(x, y, z, glow(12)); double t = u(seed, x, z, 3315); if (t < 0.012) w.set(x, y - 6, z, pick(seed, x, z, 3316, Blocks.FLOWER_POT, Blocks.CHISELED_BOOKSHELF, Blocks.BARREL, Blocks.BREWING_STAND)); }
            // 氣泡之間的通道，由最低的一路走到最高的
            boolean ax = Math.abs(p) >= Math.abs(q); int l = ax ? p : q, o = ax ? q : p, n = ax ? cy(seed, cx + (l > 0 ? 1 : -1), cz) : cy(seed, cx, cz + (l > 0 ? 1 : -1)); if (Math.abs(o) <= 1 && Math.abs(l) > 5) { w.fill(x, y - 6, y - 3, z, AIR); w.set(x, y - 7, z, m("gel_skin")); } if (Math.abs(l) >= 15 && Math.abs(o) <= 1) w.fill(x, Math.min(y, n) - 6, Math.max(y, n) - 3, z, o == 0 && y != n ? m("gel_climb") : AIR);
            if (p == wx && q == 0 && Math.floorMod(h(seed, cx, cz, 3317), 3) == 0) { w.fill(x, y - 6, 24, z, AIR); } if (Math.abs(p - 5) <= 1 && Math.abs(q - 4) <= 1 && Math.floorMod(h(seed, cx, cz, 3318), 3) == 0) w.fill(x, 20, y - 7, z, AIR);                     // 一直通到方塊底下的洞
        }
    }

    /** 阿瓦隆：沒有店名、沒有電的購物中心。鳥在二樓看著你。 */
    static final class L224 extends Kit3 {
        static final int P = 132;
        L224() { super("level_224"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 66, F + 1, fd(z, P) * P + 80); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 66, b = fm(z, P) - 66, aa = Math.abs(a), ab = Math.abs(b), F2 = F + 14, H = 34; double r = Math.hypot(a, b); w.fill(x, F - 4, F - 1, z, STONE); boolean plaza = r < 30, hall = aa <= 13 || ab <= 13; w.set(x, F, z, fm(x, 6) == 0 || fm(z, 6) == 0 ? v(Blocks.LIGHT_GRAY_TERRACOTTA) : v(plaza ? Blocks.SMOOTH_SANDSTONE : Blocks.POLISHED_GRANITE)); int m = Math.min(aa, ab);
            if (plaza || hall) { boolean sky = plaza ? r < 26 : m <= 7; w.fill(x, F + H, F + H + 1, z, sky ? fm(a, 6) == 0 || fm(b, 6) == 0 ? v(Blocks.IRON_BLOCK) : GLASS : v(Blocks.CYAN_TERRACOTTA)); boolean walk = plaza ? r > 21 : m > 7; if (walk) { w.fill(x, F2 - 1, F2, z, v(Blocks.CYAN_TERRACOTTA)); boolean rail = plaza ? r < 22 && m > 7 : m == 8 && r > 22; if (rail) w.set(x, F2 + 1, z, v(Blocks.CYAN_STAINED_GLASS)); } if (!plaza && fm(aa <= 13 ? b : a, 44) == 22 && m <= 7) { w.fill(x, F2 - 1, F2, z, v(Blocks.CYAN_TERRACOTTA)); } if (m <= 13 && !plaza && m == 11 && fm(aa > ab ? a : b, 11) == 0) w.fill(x, F + 1, F + H, z, v(Blocks.YELLOW_TERRACOTTA)); if (u(seed, x, z, 3321) < 0.012 && walk) w.set(x, F2 + 1, z, u(seed, x, z, 3322) < 0.5 ? m("bird_nest") : v(Blocks.HAY_BLOCK));
                int st = b - 20; if (a >= 3 && a <= 7 && st >= 0 && st < 28 && b > 0) { int y = F + 1 + st / 2; if (st < 28) { w.fill(x, F + 1, y - 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); w.set(x, y, z, st % 2 == 0 ? half(Blocks.SMOOTH_STONE_SLAB, false) : v(Blocks.SMOOTH_STONE)); w.fill(x, y + 1, y + 5, z, AIR); } } if (a >= 3 && a <= 8 && b >= 48 && b <= 50) w.fill(x, F2 - 1, F2, z, v(Blocks.CYAN_TERRACOTTA));
                if (plaza) { if (r < 7.5 && r > 6 && fm((int) Math.round(Math.toDegrees(Math.atan2(b, a)) + 360), 45) < 10) w.fill(x, F + 1, F + 9, z, WHITE); if (r < 8.5) { int up = (int) Math.sqrt(72 - r * r); if (r > 6.5 || Math.abs(fm((int) (Math.toDegrees(Math.atan2(b, a)) + 360), 45) - 5) < 6) w.fill(x, F + 10 + up - (r > 6 ? 1 : 0), F + 10 + up, z, v(r > 7 ? Blocks.ORANGE_TERRACOTTA : Blocks.BLUE_CONCRETE)); } double f = Math.hypot(a + 17, b + 6); if (f < 5.5) { w.set(x, F + 1, z, f > 4.4 ? v(Blocks.STONE_BRICKS) : WATER); } } if (ab == 65 && aa <= 13) { w.fill(x, F + 1, F + H, z, WHITE); if (aa == 0) { w.fill(x, F + 1, F + 3, z, AIR); exit(w, x, F + 1, z, "glass"); } } return; }
            // 沒有店名的店面，上下兩層
            int o = aa < ab ? a : b, dep = m - 14, sl = fm(aa < ab ? b : a, 22); for (int f = 0; f < 2; f++) { int y = f == 0 ? F : F2; w.set(x, y, z, v(Blocks.GRAY_CONCRETE)); BlockState wl = v(f == 0 ? Blocks.TERRACOTTA : Blocks.LIGHT_BLUE_TERRACOTTA); if (sl == 0 || dep == 20 || dep == 0) { w.fill(x, y + 1, y + 12, z, wl); if (dep == 0 && sl > 3 && sl < 19) { w.fill(x, y + 1, y + 7, z, u(seed, fd(x, 22), fd(z, 22) + f, 3323) < 0.35 ? m("mall_shutter") : AIR); w.fill(x, y + 9, y + 10, z, v(Blocks.WHITE_TERRACOTTA)); } } else if (dep > 20) w.fill(x, y + 1, y + 13, z, STONE); w.set(x, y + 13, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (dep > 0 && dep < 20 && u(seed, x + f, z, 3324) < 0.01) w.set(x, y + 1, z, m("bird_nest")); if (dep == 6 && sl == 11) w.set(x, y + 5, z, glow(6)); } w.fill(x, F + H, F + H + 1, z, v(Blocks.CYAN_TERRACOTTA));
            if (aa == 16 && ab == 36 && dep > 0) { w.fill(x, F + 1, F + 13, z, v(Blocks.IRON_BLOCK)); exit(w, x, F + 1, z, "elevator"); }
        }
    }

    /** 耀眼純淨：白得刺眼的長廊。每十五分鐘，它會再治好你一點。 */
    static final class L225 extends Kit3 {
        static final int C = 26;
        static final String[] DOORS = {"metal", "metal", "metal", "metal", "white", "blue", "wooden"};
        L225() { super("level_225"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 4, F + 1, fd(z, C) * C + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = 16; w.fill(x, F - 3, F - 1, z, STONE); boolean ia = a < 9, ib = b < 9; w.fill(x, F + H, F + H + 1, z, WHITE); w.set(x, F, z, fm(a, 2) == 0 && fm(b, 2) == 0 ? v(Blocks.LIGHT_GRAY_CONCRETE) : QUARTZ);
            if (ia || ib) { if (ia && b == 17 || ib && !ia && a == 17) { long s = h(seed, cx * 2L + (ia ? 1 : 0), cz, 3331); int o = ia ? a : b; w.fill(x, F + 1, F + H, z, m("pure_wall")); if (o >= 3 && o <= 5) w.fill(x, F + 1, F + 6, z, AIR); if (o == 4) w.set(x, F + 8, z, SIGN); if (Math.floorMod(s, 5) == 0 && o >= 3 && o <= 5) w.fill(x, F + 1, F + 6, z, m("pure_wall")); } if (ia && ib && a == 4 && b == 4 || ia && !ib && a == 4 && fm(b, 6) == 0 || ib && !ia && b == 4 && fm(a, 6) == 0) { w.set(x, F + H, z, LAMP); w.set(x, F + 8, z, glow(15)); } if (ia && ib && (a == 4 && b == 5)) { w.fill(x, F + H - 3, F + H - 1, z, CHAIN); w.set(x, F + H - 4, z, SIGN); } return; }
            w.fill(x, F + 1, F + H, z, m("pure_wall")); if ((a == 9 && fm(b, 7) == 5 || b == 9 && fm(a, 7) == 5)) { int k = ri(seed, x, z, 3332, 40); if (k < 3) { exit(w, x, F + 1, z, k == 0 ? "stairwell" : k == 1 ? "white" : "metal"); w.set(x, F + 4, z, k == 0 ? v(Blocks.LIME_CONCRETE) : k == 1 ? v(Blocks.SANDSTONE) : m("pure_wall")); } else w.fill(x, F + 1, F + 2, z, m("sealed_door")); }
        }
    }

    private TwoHundreds2() {}
}
