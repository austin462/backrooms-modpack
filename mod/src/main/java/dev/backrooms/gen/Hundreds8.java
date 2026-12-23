package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 189–200。 */
final class Hundreds8 {
    /** 「後市」便利店：大得離譜的貨架走道、一塵不染的儲存點、最裡面的伺服器機房。 */
    static final class L189 extends Kit3 {
        static final int PX = 160, PZ = 300;
        L189() { super("level_189"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 80, F + 1, fd(z, PZ) * PZ + 14); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX), b = fm(z, PZ), H = b < 28 ? 13 : b < 170 ? 24 : b < 240 ? 30 : 15; w.fill(x, F - 5, F - 1, z, STONE); w.fill(x, F + H, F + 40, z, b < 170 ? WHITE : v(Blocks.LIGHT_GRAY_CONCRETE)); w.set(x, F, z, b < 170 ? mod(ModBlocks.LINOLEUM) : v(Blocks.LIGHT_GRAY_CONCRETE));
            boolean wall = b == 0 || b == 28 || b == 170 || b == 240 || a == 0 && (b < 28 || b > 170);
            if (wall) { w.fill(x, F + 1, F + H, z, WHITE); if (b == 0) { if (Math.abs(a - 80) == 1) exit(w, x, F + 1, z, "glass"); else if (fm(a, 8) > 1) w.fill(x, F + 2, F + 7, z, GLASS); } else if (b == 28) { if (fm(a, 40) > 12 && fm(a, 40) < 28) w.fill(x, F + 1, F + 9, z, AIR); } else if (b == 170) { if (fm(a, 80) >= 38 && fm(a, 80) <= 41) w.fill(x, F + 1, F + 5, z, AIR); } else if (b == 240) { if (Math.abs(a - 120) <= 1) w.fill(x, F + 1, F + 4, z, AIR); } else if (b > 170 && Math.abs(fm(b, 35) - 17) <= 5) w.fill(x, F + 1, F + 12, z, AIR); return; }
            if (b < 28) { if (b > 14 && b < 19 && fm(a, 20) >= 4 && fm(a, 20) <= 12) w.set(x, F + 1, z, b == 16 && fm(a, 20) == 6 ? m("till") : v(Blocks.POLISHED_ANDESITE)); if (b == 1 && fm(a, 40) == 6) w.fill(x, F + 1, F + 3, z, m("vending_machine_old")); if (fm(a, 10) == 5 && fm(b, 9) == 4) { w.set(x, F + H, z, LAMP); w.set(x, F + 6, z, glow(14)); } return; }
            if (b < 170) {                                                                                         // 過道
                int s = fm(a, 10), g = b - 29; boolean cross = fm(g, 46) < 6; if (fm(b, 6) == 0 && s == 6) { w.set(x, F + H, z, LAMP); w.set(x, F + 6, z, glow(13)); w.set(x, F + 15, z, glow(12)); } if (s == 6 || s == 5) if (fm(b, 6) != 0) w.set(x, F + H, z, mod(ModBlocks.FLUORESCENT_LIGHT)); if (s <= 1 && !cross) { boolean wreck = nn(seed, x, z, 22, 2801) > 0.74; for (int y = 1; y <= 15; y++) { if (wreck && u(seed, x + y * 9L, z, 2802) < 0.45) continue; w.set(x, F + y, z, y % 4 == 0 || y == 15 ? v(Blocks.SMOOTH_STONE) : u(seed, x + y * 5L, z, 2803) < 0.06 ? AIR : m("goods_" + ri(seed, fd(x, 10) * 9L + fd(z, 7), fd(y, 4), 2804, 5))); } } if (s <= 1 && fm(g, 46) == 6) w.set(x, F + 17, z, m("shop_sign")); if (s > 1 && nn(seed, x, z, 9, 2805) > 0.86) w.set(x, F + 1, z, v(Blocks.BROWN_MUSHROOM)); return;
            }
            if (b < 240) {                                                                                         // 儲存點
                if (fm(a, 16) == 8 && fm(b, 14) == 6) { w.set(x, F + H, z, LAMP); w.set(x, F + 7, z, glow(13)); } int p = fm(a, 16), q = fm(b, 14); if (p < 5 && q < 5 && u(seed, fd(x, 16), fd(z, 14), 2806) < 0.8) w.fill(x, F + 1, F + 3 + ri(seed, fd(x, 3), fd(z, 3), 2807, 6), z, u(seed, fd(x, 3), fd(z, 3), 2808) < 0.7 ? m("cardboard") : v(Blocks.BLACK_WOOL)); if (b == 239 && fm(a, 40) == 10) { w.set(x, F + 5, z, SIGN); exit(w, x, F + 1, z, "metal"); } return;
            }
            boolean rackRow = fm(a, 7) <= 1; if (rackRow && fm(b, 20) > 2) w.fill(x, F + 1, F + 9, z, u(seed, x, z, 2809) < 0.8 ? m("server_rack") : m("server_rack_off")); if (fm(a, 7) == 4) w.set(x, F + 13, z, mod(ModBlocks.RUSTY_PIPES)); if (fm(a, 14) == 4 && fm(b, 12) == 6) { w.set(x, F + 6, z, glow(6)); }
        }
    }

    /** 沒有人的高中。鈴聲之後，窗外的光會突然熄掉。 */
    static final class L190 extends Kit3 {
        static final int P = 96, FH = 13;
        final BlockState wall = m("painted_cmu"), stripe = m("school_stripe");
        L190() { super("level_190"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 10, F + 1, fd(z, P) * P + 6); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P); boolean yard = a > 40 && a < 88 && b > 42 && b < 86; w.fill(x, F - 5, F - 1, z, STONE); if (yard) { w.set(x, F, z, mod(ModBlocks.ASPHALT)); if (fm(a, 12) == 0) w.set(x, F, z, WHITE); if (a == 41 || b == 43 || a == 87 || b == 85) w.set(x, F, z, GRASS); return; }
            for (int f = 0; f < 2; f++) {
                int y = F + f * FH, top = y + FH - 1; w.set(x, y, z, m("school_floor")); w.set(x, top, z, mod(ModBlocks.CEILING_TILE)); boolean ca = a >= 6 && a <= 13, cb = b >= 2 && b <= 9;
                if (ca || cb) {                                                                                    // 走廊：米白的磚牆、一條紅褐色的飾線
                    int c = cb ? b - 2 : a - 6, s = cb ? a : b; if (fm(s, 9) == 4 && (c == 3 || c == 4)) { w.set(x, top, z, LAMP); if (c == 3) w.set(x, y + 5, z, glow(12)); } if (ca && cb && a == 7 && b == 8) w.fill(x, y + 1, f == 0 ? y + FH : y, z, ladder(N)); if (ca && cb && a == 7 && b == 9) w.fill(x, y + 1, y + FH - 1, z, f == 0 ? wall : AIR); continue; }
                boolean near = b == 1 || b == 10 || a == 5 || a == 14, vert = a == 5 || a == 14; int s = vert ? b : a, room = fm(s, 24);
                if (near) { w.fill(x, y + 1, top - 1, z, wall); w.set(x, y + 3, z, stripe); w.set(x, y + 8, z, stripe); if (room == 6 || room == 7) { boolean lock = u(seed, fd(vert ? z : x, 24) + f * 9L, vert ? a + cx * 99L : b + cz * 99L, 2811) < 0.35; w.fill(x, y + 1, y + 4, z, lock ? v(Blocks.DARK_OAK_WOOD) : AIR); } else if (room > 11 && room < 20) w.fill(x, y + 1, y + 3, z, m("school_locker")); if (f == 0 && room == 22 && s == 22 && a == 22 && b == 10) { exit(w, x, y + 1, z, "metal"); w.set(x, y + 5, z, SIGN); } continue; }
                boolean edge = a == 40 && b > 42 || b == 42 && a > 40 || a == 88 && b > 42 || b == 86 && a > 40, div = fm(b > 10 && a > 14 && b < 42 ? a : b, 24) == 0; if (edge) { w.fill(x, y + 1, top, z, v(Blocks.BRICKS)); if (fm(a + b, 6) > 1) w.fill(x, y + 3, y + 8, z, GLASS); continue; } if (div || a == 0 || b == 0) { w.fill(x, y + 1, top - 1, z, wall); continue; }
                int p = fm(a, 4), q = fm(b, 4); if (p == 1 && q == 1 && fm(b, 24) > 4) { w.set(x, y + 1, z, m("table_wood")); if (u(seed, x + f, z, 2812) < 0.3) w.set(x, y + 2, z, m("old_computer")); } else if (p == 1 && q == 2 && fm(b, 24) > 4) w.set(x, y + 1, z, seat("seat_blue", N)); if (fm(a, 12) == 8 && fm(b, 12) == 6) { w.set(x, top, z, LAMP); w.set(x, y + 5, z, glow(11)); } if (fm(b, 24) == 1 && fm(a, 24) > 8 && fm(a, 24) < 17) w.fill(x, y + 3, y + 6, z, v(Blocks.GREEN_TERRACOTTA));
            }
            w.set(x, F + 2 * FH, z, v(Blocks.LIGHT_GRAY_CONCRETE));
        }
    }

    /** 沒有水的地下水電站。綠色的巨管、黃黑的警示塊，武器飄在半空慢慢地轉。 */
    static final class L191 extends Kit3 {
        static final int P = 120;
        final BlockState con = mod(ModBlocks.WAREHOUSE_CONCRETE), green = v(Blocks.LIME_CONCRETE), grate = mod(ModBlocks.METAL_GRATING);
        L191() { super("level_191"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 60, F + 31, fd(z, P) * P + 60); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 60, b = fm(z, P) - 60, aa = Math.abs(a), ab = Math.abs(b), T = F + 74; w.fill(x, 0, T + 10, z, STONE); boolean hall = aa < 48 && ab < 44;
            if (!hall) { boolean k1 = ab <= 5, k2 = aa <= 5; if (k1 || k2) { int c = k1 ? ab : aa, y = F + 30; w.fill(x, y + 1, y + 11, z, c == 5 ? WHITE : AIR); w.set(x, y, z, con); w.set(x, y + 12, z, WHITE); int o = k1 ? x : z; if (c == 0 && fm(o, 10) == 5) { w.set(x, y + 12, z, LAMP); w.set(x, y + 5, z, glow(12)); } if (c == 4 && fm(o, 16) == 3) w.fill(x, y + 1, y + 2, z, v(Blocks.BARREL)); } return; }
            w.fill(x, F + 1, T, z, AIR); w.set(x, F, z, con); if (aa == 47 || ab == 43) { w.fill(x, F + 1, T, z, fm(a + b, 12) == 0 ? v(Blocks.IRON_BLOCK) : WHITE); if (ab <= 4 && aa == 47 || aa <= 4 && ab == 43) w.fill(x, F + 31, F + 41, z, AIR); if (aa == 47 && b == 20) exit(w, x, F + 1, z, "metal"); return; }
            for (int k = -1; k <= 1; k++) { int zc = b - k * 26; if (Math.abs(zc) <= 9) { for (int y = 1; y <= 19; y++) { double d = Math.hypot(zc, y - 10); boolean fl = fm(a, 16) <= 1; if (d <= (fl ? 9 : 7.6) && d > 6) w.set(x, F + y, z, fl && fm((int) Math.floor(Math.atan2(y - 10, zc) * 5), 2) == 0 ? v(Blocks.GREEN_TERRACOTTA) : green); } if (Math.abs(a - k * 20) <= 1 && zc == 0) w.fill(x, F + 2, F + 3, z, AIR); } }        // 走得進去的水管
            double turb = Math.hypot(aa - 24, b); if (turb < 9) { w.fill(x, F + 18, F + 24, z, turb > 7 ? green : v(Blocks.IRON_BLOCK)); if (turb < 2) w.fill(x, F + 24, F + 52, z, v(Blocks.IRON_BLOCK)); if (turb > 7 && turb < 8.2) w.set(x, F + 25, z, mod(ModBlocks.HAZARD_STRIPE)); }
            boolean walk = aa <= 4 || ab <= 4 || aa > 42 || ab > 38; if (walk && turb >= 9.5) { w.set(x, F + 30, z, grate); boolean rim = aa == 4 && ab > 4 && ab < 39 || ab == 4 && aa > 4 && aa < 43 || aa == 43 && ab > 4 && ab < 39 || ab == 39 && aa > 4 && aa < 43; if (rim) w.set(x, F + 31, z, IRON); if (a == 45 && b == 41) w.fill(x, F + 1, F + 30, z, ladder(N)); if (a == 45 && b == 42) w.fill(x, F + 1, F + 30, z, v(Blocks.IRON_BLOCK)); }
            if (Math.abs(aa - 20) <= 3 && Math.abs(ab - 22) <= 3) { w.fill(x, F + 54, F + 58, z, mod(ModBlocks.HAZARD_STRIPE)); if (aa == 20 && ab == 22) w.fill(x, F + 59, T, z, CHAIN); } if (fm(a, 15) == 0 && fm(b, 15) == 0) { w.set(x, T + 1, z, LAMP); w.set(x, F + 24, z, glow(9)); w.set(x, F + 40, z, glow(11)); w.set(x, F + 3, z, glow(7)); } if (u(seed, x, z, 2821) < 0.0014) w.set(x, F + 2, z, m("floating_arms")); if (walk && u(seed, x, z, 2822) < 0.004) w.set(x, F + 32, z, m("floating_arms"));
        }
    }

    /** 紅杉林。樹瘤長成了臉。低著頭，走直線，千萬別移開視線。 */
    static final class L192 extends Kit3 {
        static final int C = 26;
        L192() { super("level_192"); }
        static int ground(long seed, int x, int z) { return F + 6 + (int) (nn(seed, x, z, 60, 2831) * 14); }
        static double[] tree(long seed, int cx, int cz) { if (u(seed, cx, cz, 2832) > 0.86) return null; double r = 3 + u(seed, cx, cz, 2833) * 3.6; return new double[]{cx * C + 8 + u(seed, cx, cz, 2834) * 10, cz * C + 8 + u(seed, cx, cz, 2835) * 10, r}; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, C) * C + 1, sz = fd(z, C) * C + 1; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), cx = fd(x, C), cz = fd(z, C); terr(w, x, z, g, nn(seed, x, z, 9, 2836) > 0.55 ? v(Blocks.PODZOL) : v(Blocks.ROOTED_DIRT), DIRT); double best = 99, br = 0; int bx = 0, bz = 0; double[] bt = null;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { double[] t = tree(seed, cx + i, cz + j); if (t == null) continue; double d = Math.hypot(x - t[0], z - t[1]) - t[2]; if (d < best) { best = d; bt = t; bx = cx + i; bz = cz + j; } }
            if (bt != null) { double d = Math.hypot(x - bt[0], z - bt[1]), an = Math.atan2(z - bt[1], x - bt[0]); int hh = 150 + ri(seed, bx, bz, 2837, 50); int solid = 0; for (int y = 1; g + y < hh; y++) { double r = bt[2] * (1 + 0.9 * Math.exp(-y / 5.0) * (0.8 + 0.4 * Math.cos(an * 6)) - y / 420.0); if (d > r) break; solid = y; } if (solid > 0) { w.fill(x, g, g + solid, z, v(Blocks.MANGROVE_LOG));
                    int side = ri(seed, bx, bz, 2838, 4); double sx = (x - bt[0]) * (side == 0 ? 1 : side == 1 ? -1 : 0) + (z - bt[1]) * (side == 2 ? 1 : side == 3 ? -1 : 0), across = side < 2 ? z - bt[1] : x - bt[0]; if (u(seed, bx, bz, 2839) < 0.6 && sx > 0) { int fy = 6 + ri(seed, bx, bz, 2840, 7), ac = (int) Math.round(across); if (Math.abs(d - bt[2] * (1 + 0.8 * Math.exp(-fy / 5.0))) > 0.9) ac = 9; if (Math.abs(ac) == 1) w.set(x, g + fy + 2, z, m("burl_eye")); if (Math.abs(ac) <= 1) w.fill(x, g + fy - 1, g + fy - (ac == 0 ? 0 : 1), z, m("burl_mouth")); if (Math.abs(ac) == 2) w.fill(x, g + fy - 1, g + fy + 3, z, v(Blocks.MANGROVE_LOG)); } } if (solid > 60) return; }
            int cano = 150; double k = nn(seed, x, z, 9, 2841); if (k > 0.34) w.fill(x, cano + (int) (k * 22), cano + (int) (k * 34), z, leaf(Blocks.SPRUCE_LEAVES)); double k2 = nn(seed, x, z, 7, 2842); if (bt != null && best < 6 && k2 > 0.5) w.fill(x, 112 + (int) (k2 * 14), 114 + (int) (k2 * 16), z, leaf(Blocks.SPRUCE_LEAVES)); if (u(seed, x, z, 2843) < 0.0015) w.set(x, g + 1, z, v(Blocks.BROWN_MUSHROOM));
        }
    }

    /** 沒有刻字的墳墓，兩公尺一座。有些是從裡面挖開的。 */
    static final class L193 extends Kit3 {
        static final int C = 7;
        L193() { super("level_193"); }
        static int ground(long seed, int x, int z) { return F + 8 + (int) (nn(seed, x, z, 80, 2851) * 9); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, 70) * 70 + 1; return at(sx, ground(seed, sx, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, C) - 3, b = fm(z, C) - 3, cx = fd(x, C), cz = fd(z, C), lane = fm(x, 70); terr(w, x, z, g, GRASS, DIRT); if (lane < 5) { w.set(x, g, z, lane == 0 || lane == 4 ? GRASS : GRAVEL); return; }
            if (fm(x, 420) > 210 && fm(x, 420) < 245 && fm(z, 420) > 200 && fm(z, 420) < 250) { chapel(w, x, z, fm(x, 420) - 228, fm(z, 420) - 225, ground(seed, fd(x, 420) * 420 + 228, fd(z, 420) * 420 + 225), seed); return; }
            if (fm(x, 350) > 305 && fm(z, 350) > 240 && Outdoor2.tree(w, x, z, g, 8, 19, 0.9, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 2852, (p, q) -> fm(p, 350) > 309 && fm(q, 350) > 244 && fm(p, 70) > 5 ? ground(seed, p, q) : -40)) return;
            double q = u(seed, cx, cz, 2853); int gy = ground(seed, cx * C + 3, cz * C + 3); if (q < 0.035) { if (Math.abs(a) <= 1 && b >= 0 && b <= 3) { w.fill(x, g - 4, g, z, AIR); w.set(x, g - 5, z, v(Blocks.COARSE_DIRT)); if (b == 1 && a == 0) w.set(x, g - 4, z, v(Blocks.DARK_OAK_TRAPDOOR)); } else if (a == 2 || a == -2) w.set(x, g + 1, z, v(Blocks.COARSE_DIRT)); }                                        // 空墳：泥土是往外翻的
            if (q < 0.95 && b == -1) { if (a == 0) w.fill(x, gy + 1, gy + 5, z, STONE); else if (Math.abs(a) == 1) w.set(x, gy + 4, z, STONE); if (a == 0) w.set(x, gy + 3, z, m("blank_epitaph")); } else if (u(seed, x, z, 2854) < 0.18) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS));
        }
        void chapel(Writer w, int x, int z, int a, int b, int y, long seed) {
            int aa = Math.abs(a); if (aa > 11 || Math.abs(b) > 19) return; w.set(x, y, z, STONE); w.fill(x, y - 4, y, z, STONE); int rh = 16 + (11 - aa) * 3 / 2; w.fill(x, y + 1, y + 40, z, AIR); w.fill(x, y + rh, y + rh + 1, z, v(Blocks.DEEPSLATE_TILES)); if (aa == 11 || Math.abs(b) == 19) { w.fill(x, y + 1, y + rh, z, v(Blocks.STONE_BRICKS)); int s = aa == 11 ? fm(b, 9) - 4 : a, o = gothic(s, aa == 11 ? 2.4 : 3.4, aa == 11 ? 9 : 14); if (o > 0) w.fill(x, y + (b == 19 ? 1 : 4), y + 3 + o, z, b == 19 ? o < 8 ? AIR : v(Blocks.GRAY_STAINED_GLASS) : v(Blocks.GRAY_STAINED_GLASS)); return; } if (aa > 2 && aa < 9 && fm(b, 4) == 0 && b > -10) w.set(x, y + 1, z, seat("seat_wood", N)); if (b == -14 && a == 0) { w.fill(x, y - 14, y, z, ladder(S)); } if (b == -15 && a == 0) w.fill(x, y - 14, y, z, STONE); if (aa < 5 && b > -14 && b < 4) { w.fill(x, y - 14, y - 7, z, AIR); w.set(x, y - 15, z, STONE); if (aa == 4 && fm(b, 3) == 0) w.set(x, y - 14, z, m("empty_place")); } if (a == 0 && b == -14) w.fill(x, y - 14, y - 1, z, ladder(S)); if (a == 0 && b == 0) w.set(x, y + 6, z, glow(6)); }
    }

    /** 雨林裡的瀑布、泳池，和不該存在的白色建築。 */
    static final class L194 extends Kit3 {
        static final int P = 300;
        L194() { super("level_194"); }
        static int raw(long seed, int x, int z) { double d = Math.abs(fm(x, P) - 150) / 150.0; return F + 10 + (int) (nn(seed, x, z, 60, 2861) * 16 + Math.pow(1 - d, 2.4) * 120 * (0.7 + nn(seed, x, z, 40, 2862) * 0.5)); }
        static int ground(long seed, int x, int z) { return raw(seed, x, z); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 43, sz = fd(z, P) * P + 96; return at(sx, F + 13, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P), b = fm(z, P), Y = F + 12; double r = Math.hypot(Math.min(a, P - a), b - 90), f = Math.hypot(a - 92, b - 210); boolean site = r < 46; if (site) g = Y;
            terr(w, x, z, g, GRASS, DIRT); if (f < 15) {                                                            // 瀑布與深潭
                int pool = F + 22; double wall = a - 92; w.fill(x, pool - 6, Math.max(g, pool + 40), z, AIR); if (wall > 6) { w.fill(x, pool - 6, Math.max(g, pool + 40), z, m("wet_stone")); return; } w.fill(x, 0, pool - 6, z, STONE); if (f > 12.6) { w.fill(x, pool - 6, pool, z, m("wet_stone")); if (g > pool + 2 && wall > -4) w.fill(x, pool, g, z, STONE); } else w.fill(x, pool - 5, pool, z, WATER); if (wall == 6 && Math.abs(b - 210) <= 5) w.fill(x, pool + 1, pool + 38, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); return; }
            if (site) { int p = a > 150 ? a - P : a; calatrava(w, x, z, p, b - 90, Y, seed); return; }
            if (Outdoor2.tree(w, x, z, g, 9, 19, 0.75, Blocks.JUNGLE_LOG, leaf(Blocks.JUNGLE_LEAVES), seed, 2863, (s, t) -> { int m = fm(s, P); return Math.hypot(Math.min(m, P - m), fm(t, P) - 90) > 52 && Math.hypot(m - 92, fm(t, P) - 210) > 21 ? ground(seed, s, t) : -40; })) return; if (u(seed, x, z, 2864) < 0.45) w.set(x, g + 1, z, v(u(seed, x, z, 2865) < 0.12 ? Blocks.BLUE_ORCHID : Blocks.FERN));
        }
        /** 訪問節點「Calatrava.」：一根一根白色肋骨張開成翅膀。 */
        void calatrava(Writer w, int x, int z, int p, int q, int y, long seed) {
            double t = Math.abs(p) / 34.0, sp = Math.sqrt(Math.max(0, 1 - t * t)); int hw = (int) (15 * sp); int aq = Math.abs(q); w.set(x, y, z, Math.hypot(p, q) < 40 ? v(Blocks.SMOOTH_QUARTZ) : GRASS); if (t <= 1 && aq <= hw + 12) { double k = hw == 0 ? 0 : aq / (double) Math.max(1, hw); int roof = (int) (9 + sp * 30 * Math.max(0, 1 - k * k)); boolean rib = fm(p, 4) == 0; if (aq <= hw) { w.fill(x, y + roof, y + roof + (rib ? 1 : 0), z, rib ? QUARTZ : GLASS); if (aq == hw) w.fill(x, y + 1, y + roof, z, rib ? QUARTZ : GLASS); if (aq == hw && Math.abs(p) <= 1) w.fill(x, y + 1, y + 6, z, AIR); } if (rib && aq > hw * 0.4 && sp > 0.15) { int up = (int) (y + roof + (aq - hw * 0.4) * 1.7 * sp); if (up < 250 && aq <= hw + 12) w.fill(x, up, up + 1, z, QUARTZ); } }
            if (q > 20 && q < 34 && Math.abs(p) < 24) { boolean e = q == 21 || q == 33 || Math.abs(p) == 23; if (!e) { w.fill(x, y - 3, y, z, WATER); w.set(x, y - 4, z, mod(ModBlocks.POOL_TILE)); } else w.fill(x, y - 4, y, z, mod(ModBlocks.POOL_TILE)); } if (Math.hypot(p, q) < 5 && Math.hypot(p, q) > 4) w.set(x, y + 1, z, seat("seat_wood", N)); if (p == 0 && q == 0) { w.set(x, y + 7, z, glow(11)); w.set(x, y, z, LAMP); }
        }
    }

    /** 金屬長成的森林：鎳的樹皮、鋁的葉子、金的鳥巢。只下汞雨。 */
    static final class L195 extends Kit3 {
        static final Block[] ORE = {Blocks.IRON_BLOCK, Blocks.RAW_IRON_BLOCK, Blocks.CUT_COPPER, Blocks.EXPOSED_COPPER, Blocks.NETHERITE_BLOCK, Blocks.LIGHT_GRAY_CONCRETE};
        L195() { super("level_195"); }
        static int ground(long seed, int x, int z) { return F + 6 + (int) (nn(seed, x, z, 70, 2871) * 32); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), patch = (int) (nn(seed, x, z, 26, 2872) * 9); terr(w, x, z, g, m("metal_turf"), v(ORE[Math.min(5, Math.max(0, patch - 1))])); int cx = fd(x, 150), cz = fd(z, 150), a = fm(x, 150) - 75, b = fm(z, 150) - 75; double pd = Math.hypot(a - 30, b + 20) + nn(seed, x, z, 8, 2873) * 6;
            if (pd < 17) { int s = ground(seed, cx * 150 + 105, cz * 150 + 55) - 2; w.fill(x, Math.min(s, g), g + 6, z, AIR); w.fill(x, s - 3, s, z, pd < 14 ? m("mercury") : v(Blocks.IRON_BLOCK)); w.fill(x, 0, s - 4, z, STONE); if (pd >= 14 && g > s) w.fill(x, s, g, z, v(Blocks.IRON_BLOCK)); return; }                     // 汞湖
            double cd = Math.hypot(a + 34, b - 30); if (cd < 13) { int s = ground(seed, cx * 150 + 41, cz * 150 + 105); double hh = Math.sqrt(169 - cd * cd); w.fill(x, Math.min(s, g), s + (int) hh, z, m("gallium")); if (cd < 10) { w.fill(x, s + 1, s + (int) (hh * 0.7), z, AIR); } if (Math.abs(b - 30) <= 2 && a + 34 > 0) w.fill(x, s + 1, s + 5, z, AIR); if (cd < 1.5) w.fill(x, s + 1, s + 3, z, m("gallium_cave")); return; }                    // 鎵洞
            int tx = fd(x, 17), tz = fd(z, 17); int X = tx * 17 + 8, Z = tz * 17 + 8; double td = Math.hypot(x - X, z - Z); boolean nest = u(seed, tx, tz, 2874) < 0.05 && td < 1; if (Outdoor2.tree(w, x, z, g, 11, 17, 0.7, Blocks.POLISHED_DEEPSLATE, m("aluminium_leaves"), seed, 2875, (p, q) -> { int A = fm(p, 150) - 75, B = fm(q, 150) - 75; return Math.hypot(A - 30, B + 20) > 26 && Math.hypot(A + 34, B - 30) > 20 ? ground(seed, p, q) : -40; })) return; if (nest) { w.fill(x, g + 1, g + 3, z, v(Blocks.CUT_COPPER)); w.set(x, g + 4, z, m("golden_nest")); return; } if (u(seed, x, z, 2876) < 0.3) w.set(x, g + 1, z, m("metal_grass"));
        }
    }

    /** 窄得只容兩個人擦身而過的長廊。每扇門後面，都是一整個只由那個標誌構成的世界。 */
    static final class L196 extends Kit3 {
        static final int P = 72, W = 5;
        L196() { super("level_196"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 1, fd(z, P) * P + 2); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, P), cz = fd(z, P); w.fill(x, F - 14, F + 58, z, STONE); if (b < W) {                         // 長廊
                w.fill(x, F + 1, F + 8, z, AIR); w.set(x, F, z, b == 0 || b == W - 1 ? v(Blocks.BLACK_WOOL) : m("tan_carpet")); if (b == 2 && fm(x, 13) == 6) w.set(x, F, z, m("oval_emblem")); w.set(x, F + 9, z, fm(x, 11) == 5 && b == 2 ? u(seed, x, z, 2881) < 0.5 ? LAMP : mod(ModBlocks.DIM_BULB) : m("pvc_wall")); if (b == 2 && fm(x, 11) == 5) w.set(x, F + 5, z, glow(u(seed, x, z, 2881) < 0.5 ? 12 : 5)); if (b == W - 1 && nn(seed, x, cz, 40, 2882) > 0.4) w.set(x, F + 2, z, half(Blocks.OAK_SLAB, false)); return; }
            if (b == W || b == P - 1) { w.fill(x, F + 1, F + 9, z, m("pvc_wall")); int c = fm(x, 60), id = fd(x, 60); if (b == W && c == 30) { w.fill(x, F + 1, F + 3, z, AIR); w.set(x, F + 4, z, m("world_sign_" + kind(seed, id, cz))); } else if (b == P - 1 && fm(x, 9) == 4) { double q = u(seed, x, cz, 2883); if (q < 0.1) exit(w, x, F + 1, z, "dark_wood"); else w.fill(x, F + 1, F + 3, z, v(Blocks.DARK_OAK_WOOD)); } return; }
            int c = fm(x, 60) - 30, id = fd(x, 60), k = kind(seed, id, cz), q = b - W; if (Math.abs(c) >= 29 || q > P - W - 4) return; w.fill(x, F + 1, F + 50, z, AIR); double hh = nn(seed, x, z, 12, 2884) * 26 * Math.min(1, Math.max(0, (Math.hypot(c, q) - 5) / 14));            // 世界：只有一種東西
            switch (k) {
                case 0 -> { w.fill(x, F, F + (int) hh, z, pick(seed, x, z, 2885, Blocks.RAW_IRON_BLOCK, Blocks.CUT_COPPER, Blocks.EXPOSED_COPPER, Blocks.IRON_BLOCK, Blocks.RAW_COPPER_BLOCK, Blocks.BROWN_TERRACOTTA)); }
                case 1 -> { w.fill(x, F, F + (int) hh, z, u(seed, x, z, 2886) < 0.8 ? v(Blocks.BRICKS) : v(Blocks.GRANITE)); if (u(seed, x, z, 2887) < 0.2) w.set(x, F + 1 + (int) hh, z, half(Blocks.BRICK_SLAB, false)); }
                case 2 -> { w.set(x, F, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (q > 5 && fm(c, 4) < 2 && fm(q, 4) < 2) w.fill(x, F + 1, F + 6 + ri(seed, fd(x, 4), fd(z, 4), 2888, 16), z, u(seed, fd(x, 4), fd(z, 4), 2889) < 0.8 ? m("plastic_chairs") : v(Blocks.RED_CONCRETE)); }
                case 3 -> { w.fill(x, F - 12, F - 11, z, SAND); if (q < 6 || Math.abs(c) == 28) w.fill(x, F - 11, F, z, STONE); else w.fill(x, F - 10, F - 1, z, WATER); if (q >= P - W - 5) w.fill(x, F - 11, F, z, STONE); }
                default -> { w.set(x, F, z, GRAVEL); int i = fm(c + 30, 7), j = fm(q, 9); if (q > 6) for (int f = 0; f < 4; f++) if (u(seed, fd(c + 30, 7) + f * 9L + id * 77L, fd(q, 9) + cz * 13L, 2890) < 0.8 - f * 0.15) car(w, x, F + 1 + f * 3, z, i - 1, j - 1, PAINT[ri(seed, fd(c + 30, 7) + f * 5L + id * 77L, fd(q, 9) + cz * 13L, 2891, PAINT.length)].defaultBlockState(), false, true, seed + f); }
            }
            if (fm(c, 14) == 0 && fm(q, 14) == 4) w.set(x, F + 36, z, glow(12)); if (c == 0 && q == 4) w.set(x, F + 6, z, glow(10)); w.set(x, F + 50, z, mod(ModBlocks.VOID_WHITE));
        }
        static int kind(long seed, int id, int cz) { return ri(seed, id, cz, 2892, 5); }
    }

    /** 水晶洞：綠松石、紫水晶、紅瑪瑙、縞瑪瑙，四個區域各有各的脾氣。 */
    static final class L197 extends Kit3 {
        static final int P = 420;
        L197() { super("level_197"); }
        static int zone(int x) { return fd(fm(x, P), 105); }
        static int flo(long seed, int x, int z) { return F + 2 + (int) (nn(seed, x, z, 34, 2901) * 22); }
        static int roof(long seed, int x, int z) { return F + 20 + (int) (nn(seed, x, z, 56, 2902) * 96); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 40; for (int i = 0; i < 300; i++) if (roof(seed, sx, z + i) - flo(seed, sx, z + i) > 26 && Math.abs(path(sx, z + i)) < 2) return at(sx, flo(seed, sx, z + i) + 1, z + i); return at(sx, flo(seed, sx, z) + 1, z); }
        static double path(int x, int z) { return fm(z, 60) - 30 - Math.sin(x / 22.0) * 12; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = flo(seed, x, z), r = roof(seed, x, z), k = zone(x + (int) (nn(seed, x, z, 20, 2903) * 14)); if (Math.abs(path(x, z)) < 4) r = Math.max(r, g + 14); BlockState base = k == 0 ? v(Blocks.CALCITE) : k == 1 ? v(Blocks.SMOOTH_BASALT) : k == 2 ? v(Blocks.RED_TERRACOTTA) : v(Blocks.BLACKSTONE), cry = m(new String[]{"turquoise_crystal", "amethyst_crystal", "carnelian_crystal", "onyx_crystal"}[k]); w.fill(x, 0, Math.min(g, r), z, base); w.fill(x, Math.max(r, g + 1), 200, z, base); if (r - g < 4) { w.fill(x, g, Math.max(r, g + 1), z, base); return; }
            if (Math.abs(path(x, z)) < 2.5) { w.set(x, g, z, half(Blocks.SMOOTH_STONE_SLAB, true)); if (fm(x, 14) == 3 && path(x, z) >= 0 && path(x, z) < 1) w.set(x, g + 5, z, glow(8)); return; } w.set(x, g, z, nn(seed, x, z, 5, 2904) > 0.6 ? cry : base);
            int c = 11, cx = fd(x, c), cz = fd(z, c); for (int up = 0; up < 2; up++) { if (u(seed, cx, cz, 2905 + up) > 0.6) continue; int X = cx * c + 5, Z = cz * c + 5; double L = 8 + u(seed, cx, cz, 2907 + up) * Math.min(26, (r - g) * 0.6), lx = u(seed, cx, cz, 2909 + up) - 0.5, lz = u(seed, cx, cz, 2911 + up) - 0.5, R = 1.4 + u(seed, cx, cz, 2913 + up) * 1.5; for (int y = 0; y < L; y++) { double rr = y > L - 5 ? R * (L - y) / 5 : R; if (Math.abs(x - X - lx * y) + Math.abs(z - Z - lz * y) <= rr * 1.3) { int yy = up == 0 ? g + y : r - y; if (yy > g - 1 && yy < r + 1) w.set(x, yy, z, cry); } } }
        }
    }

    /** 暴風眼裡的家。外面是一堵風牆，屋裡有歌聲。 */
    static final class L198 extends Kit3 {
        static final int P = 420;
        final House home = new House(18, 14, 2, 6, v(Blocks.YELLOW_TERRACOTTA), v(Blocks.WHITE_CONCRETE), v(Blocks.DARK_OAK_PLANKS), PANE, LANTERN, "living", "kitchen", "study", "bed", "bed", "bath");
        L198() { super("level_198"); }
        static int ground(long seed, int x, int z) { double d = Math.min(1, Math.max(0, (Math.hypot(fm(x, P) - 210, fm(z, P) - 210) - 24) / 50)); return F + 8 + (int) (nn(seed, x, z, 70, 2921) * 9 * d); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 210, F + 9, fd(z, P) * P + 226); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 210, b = fm(z, P) - 210; double r = Math.hypot(a, b), an = Math.atan2(b, a); terr(w, x, z, g, nn(seed, x, z, 9, 2922) > 0.62 ? v(Blocks.MUD) : GRASS, DIRT); if (house(w, x, z, a + 9, b + 7, F + 8, home, null, seed)) return; if (Math.abs(a) < 11 && Math.abs(b) < 10) return;
            for (int y = g + 1; y < 250; y++) { double R = 92 + (y - F) * 0.42 + 6 * Math.sin(an * 5 + y / 9.0), k = r - R; if (k >= 0 && k < 3) { double q = nn(seed, (int) (an * 120) + y, y * 2, 7, 2923); if (q > 0.36) w.set(x, y, z, q > 0.7 ? v(Blocks.BROWN_TERRACOTTA) : q > 0.55 ? v(Blocks.GRAY_CONCRETE_POWDER) : m("wind_wall")); } }
            if (r > 90 && r < 100) w.fill(x, g + 1, g + 3, z, m("wind_wall")); if (Math.abs(a) <= 1 && b > 7 && b < 90) { w.set(x, g, z, v(Blocks.DIRT_PATH)); return; } if (r < 90 && r > 26 && Math.abs(a) > 3) { w.set(x, g, z, v(Blocks.FARMLAND).setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7)); if (u(seed, x, z, 2924) < 0.85) w.set(x, g + 1, z, v(Blocks.WHEAT).setValue(net.minecraft.world.level.block.CropBlock.AGE, 6 + ri(seed, x, z, 2925, 2))); } else if (r > 100 && u(seed, x, z, 2926) < 0.02) w.fill(x, g + 1, g + 2, z, v(Blocks.STRIPPED_OAK_LOG));
        }
    }

    /** 夢之森：發光的花、浮在樹梢的山，被遺忘的拱門。 */
    static final class L199 extends Kit3 {
        static final int P = 380;
        L199() { super("level_199"); }
        static double river(long seed, int x, int z) { return Math.abs(nn(seed, x, z, 120, 2931) - 0.5); }
        static int ground(long seed, int x, int z) { double k = river(seed, x, z), m = nn(seed, x, z, 150, 2932); int g = F + 12 + (int) (nn(seed, x, z, 50, 2933) * 14 + Math.pow(Math.max(0, m - 0.55) * 2.2, 1.5) * 150); if (k < 0.05) g = Math.min(g, (int) (F + 6 + k * 220)); return g; }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 300; i++) { int g = ground(seed, x + i, z); if (g > F + 15 && g < F + 40) return at(x + i, g + 1, z); } return null; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 11, a = fm(x, P) - 190, b = fm(z, P) - 190; terr(w, x, z, g, g < WL + 1 ? v(Blocks.MOSS_BLOCK) : g > F + 110 ? v(Blocks.CALCITE) : GRASS, g > F + 90 ? v(Blocks.CALCITE) : DIRT); if (g < WL) w.fill(x, g + 1, WL, z, WATER);
            int cx = fd(x, 130), cz = fd(z, 130); double X = cx * 130 + 65, Z = cz * 130 + 65, d = Math.hypot(x - X, z - Z), R = 14 + u(seed, cx, cz, 2934) * 24; if (u(seed, cx, cz, 2935) < 0.6 && d < R) { int y = F + 120 + ri(seed, cx, cz, 2936, 50); double t = 1 - d / R; int dn = (int) (Math.pow(t, 0.7) * R * 1.1 + nn(seed, x, z, 6, 2937) * 6); w.fill(x, y - dn, y - 2, z, STONE); w.fill(x, y - 1, y, z, DIRT); w.set(x, y, z, GRASS); if (d < 3 || Math.abs(x - X) <= 1 && z - Z > 0) { w.set(x, y, z, WATER); if (d > R - 1.6 && z > Z) w.fill(x, g + 1, y, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); } else if (u(seed, x, z, 2938) < 0.2) w.set(x, y + 1, z, m("dream_bloom")); }
            if (Math.abs(a) < 30 && Math.abs(b) < 30 && g >= WL) { int gy = Math.max(WL, ground(seed, x - a, z - b)); double q = Math.hypot(a, b); if (q > 19 && q < 23) { int o = round(fm((int) Math.floor((Math.atan2(b, a) + Math.PI) * 21), 13) - 6, 4.5, 13), hh = (int) (10 + nn(seed, x, z, 13, 2939) * 16); w.fill(x, g, gy + hh, z, Hundreds4.L144.st(seed, x, 1, z)); if (o > 0 && o < hh) w.fill(x, Math.max(g, gy) + 1, gy + o, z, AIR); return; } if (q <= 19) { w.set(x, g, z, fm(a, 3) == 0 || fm(b, 3) == 0 ? v(Blocks.MOSS_BLOCK) : v(Blocks.MOSSY_STONE_BRICKS)); if (q < 2) w.set(x, g + 1, z, m("dream_pillow")); return; } }
            if (Outdoor2.tree(w, x, z, g, 12, 24, 0.6, Blocks.CHERRY_LOG, u(seed, fd(x, 60), fd(z, 60), 2940) < 0.5 ? leaf(Blocks.CHERRY_LEAVES) : leaf(Blocks.AZALEA_LEAVES), seed, 2941, (p, q) -> { int y = ground(seed, p, q); return y > WL + 1 && y < F + 90 && Math.hypot(fm(p, P) - 190, fm(q, P) - 190) > 36 ? y : -40; })) return; if (g > WL) { double q = u(seed, x, z, 2942); if (q < 0.5) w.set(x, g + 1, z, q < 0.08 ? m("dream_bloom") : v(q < 0.12 ? Blocks.ALLIUM : q < 0.16 ? Blocks.BLUE_ORCHID : Blocks.FERN)); }
        }
    }

    /** 你遇過最棒的小鎮。大概四千人。你終會認識他們每一個人。 */
    static final class L200 extends Kit3 {
        static final int B = 74;
        final House home = new House(17, 13, 2, 5, WHITE, OAK, v(Blocks.DARK_PRISMARINE), PANE, LANTERN, "living", "kitchen", "bed", "bath", "study", "bed");
        L200() { super("level_200"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, B) * B + 5, F + 1, fd(z, B) * B + 30); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, B), b = fm(z, B), cx = fd(x, B), cz = fd(z, B), k = fm(cx + 2 * cz, 6); w.set(x, 0, z, BEDROCK); w.fill(x, F - 6, F - 1, z, m("town_flesh")); w.fill(x, F - 2, F - 1, z, DIRT); w.set(x, F, z, GRASS); boolean ra = a < 12, rb = b < 12;
            if (ra || rb) { int c = ra && !rb ? a : rb && !ra ? b : 6, o = ra ? b : a; w.set(x, F, z, c < 2 || c > 9 ? mod(ModBlocks.SIDEWALK) : c == 6 && fm(o, 6) < 3 && !(ra && rb) ? v(Blocks.YELLOW_CONCRETE) : mod(ModBlocks.ASPHALT)); if (c == 1 && fm(o, 24) == 18 && !(ra && rb)) { w.fill(x, F + 1, F + 8, z, v(Blocks.SPRUCE_FENCE)); w.set(x, F + 9, z, LANTERN); } if (c == 10 && fm(o, 12) == 7 && !(ra && rb)) w.set(x, F + 1, z, m("neighbour")); return; }
            int p = a - 12, q = b - 12; if (k == 0) {                                                              // Joe Vee 的早餐攤
                if (q >= 6 && q <= 24 && p >= 6 && p <= 46) { boolean e = p == 6 || p == 46 || q == 6 || q == 24; w.set(x, F, z, fm(p + q, 2) == 0 ? WHITE : v(Blocks.RED_CONCRETE)); w.set(x, F + 11, z, v(Blocks.SMOOTH_STONE)); if (e) { w.fill(x, F + 1, F + 11, z, m("diner_wall")); if (q == 6 && fm(p, 8) > 1) w.fill(x, F + 3, F + 7, z, GLASS); if (q == 6 && Math.abs(p - 26) <= 1) w.fill(x, F + 1, F + 4, z, AIR); if (q == 6 && Math.abs(p - 26) < 8) w.fill(x, F + 12, F + 14, z, m("diner_neon")); } else { if (q == 17 && p > 9 && p < 43) w.set(x, F + 1, z, v(Blocks.SMOOTH_QUARTZ)); if (q == 15 && p > 9 && p < 43 && fm(p, 3) == 0) w.set(x, F + 1, z, seat("seat_red", S)); if (q == 19 && p == 26) w.set(x, F + 1, z, m("neighbour")); if (q == 17 && p == 26) w.set(x, F + 2, z, m("cracked_bowl")); if (fm(p, 9) == 0 && q == 13) { w.set(x, F + 11, z, LAMP); w.set(x, F + 6, z, glow(11)); } } } return; }
            if (k == 1) { if (q >= 6 && q <= 38 && p >= 3 && p <= 58) { int H = 23; boolean e = p == 3 || p == 58 || q == 6 || q == 38; w.set(x, F, z, m("school_floor")); w.set(x, F + 12, z, WHITE); w.set(x, F + H, z, v(Blocks.SMOOTH_STONE)); if (e) { w.fill(x, F + 1, F + H, z, v(Blocks.BRICKS)); if (fm(p + q, 6) > 1) { w.fill(x, F + 3, F + 7, z, GLASS); w.fill(x, F + 15, F + 19, z, GLASS); } if (q == 6 && Math.abs(p - 30) <= 2) w.fill(x, F + 1, F + 5, z, AIR); } else { if (fm(p, 14) == 3) { w.fill(x, F + 1, F + 11, z, m("painted_cmu")); if (q > 8 && q < 13) w.fill(x, F + 1, F + 4, z, AIR); } if (fm(p, 4) == 1 && fm(q, 4) == 1 && q > 14) w.set(x, F + 1, z, m("table_wood")); if (fm(p, 14) == 10 && fm(q, 12) == 8) { w.set(x, F + 12, z, LAMP); w.set(x, F + 5, z, glow(11)); } if (p == 30 && q == 34) { w.fill(x, F - 5, F, z, AIR); w.fill(x, F - 5, F, z, ladder(N)); } if (p == 30 && q == 35) w.fill(x, F - 5, F, z, STONE); if (Math.abs(p - 30) < 6 && q > 24 && q < 34) { w.fill(x, F - 5, F - 1, z, AIR); w.set(x, F - 6, z, m("town_flesh")); if (p == 27 && q == 26) w.fill(x, F - 5, F - 4, z, m("basement_door")); } } } return; }         // 你記得的那所學校；地下室別去
            if (k == 2 && Math.hypot(p - 31, q - 31) < 26) { double d = Math.hypot(p - 31, q - 31); if (d < 6) { w.set(x, F, z, d < 5 ? WATER : v(Blocks.STONE_BRICKS)); if (d >= 5) w.set(x, F + 1, z, v(Blocks.STONE_BRICKS)); if (d < 1) w.fill(x, F, F + 5, z, QUARTZ); } else if (Math.abs(p - 31) <= 1 || Math.abs(q - 31) <= 1) w.set(x, F, z, GRAVEL); else if (Outdoor2.tree(w, x, z, F, 15, 12, 0.7, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 2951, (s, t) -> Math.hypot(fm(s, B) - 43, fm(t, B) - 43) > 10 && Math.hypot(fm(s, B) - 43, fm(t, B) - 43) < 24 && Math.abs(fm(s, B) - 43) > 3 && Math.abs(fm(t, B) - 43) > 3 ? F : -40)) return; else if (fm(p, 11) == 0 && fm(q, 11) == 0) w.set(x, F + 1, z, m("neighbour")); return; }
            int hx = fm(p, 31) - 6, hz = fm(q, 31) - 8; if (hx > -4 && hx < 21 && hz >= 13 && hz <= 20 && hx == 8) { w.set(x, F, z, v(Blocks.SMOOTH_STONE)); return; } if (house(w, x, z, hx, hz, F, home, null, h(seed, fd(p, 31) + cx * 4L, fd(q, 31) + cz * 4L, 2952))) return; if (hx < -4 && fm(b, 2) == 0) w.set(x, F + 1, z, v(Blocks.BIRCH_FENCE)); else if (hz > 16 && u(seed, x, z, 2953) < 0.12) w.set(x, F + 1, z, v(Blocks.RED_TULIP));
        }
    }

    private Hundreds8() {}
}
