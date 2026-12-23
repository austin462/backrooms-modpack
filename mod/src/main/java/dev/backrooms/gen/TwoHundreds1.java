package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 201–212。 */
final class TwoHundreds1 {
    /** 美學：黃與紫羅蘭色的沙漠，一邊是海，一邊是沒有人的霓虹城。太陽被水平線切成一塊一塊。 */
    static final class L201 extends Kit3 {
        static final int P = 960, SZ = 420;
        L201() { super("level_201"); }
        static double shore(long seed, int x, int z) { return fm(x, P) + (nn(seed, 0, z, 60, 3001) - 0.5) * 50; }
        static int ground(long seed, int x, int z) {
            double s = shore(seed, x, z); if (s < 300) return (int) (F + 8 - Math.min(26, (300 - s) * 0.22)); double t = Math.min(1, (s - 300) / 60);
            if (s > 640) return F + 12; double end = Math.min(1, (640 - s) / 30); return (int) (F + 8 + 4 * t + t * end * (Math.pow(nn(seed, x, z, 46, 3002), 1.6) * 34 + nn(seed, x, z, 14, 3003) * 3));
        }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 326, sz = fd(z, SZ) * SZ + 210; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            double s = shore(seed, x, z); int g = ground(seed, x, z), a = fm(x, P); BlockState sand = nn(seed, x, z, 40, 3004) > 0.5 ? m("violet_sand") : v(Blocks.SAND); if (fm(x, 32) == 0 || fm(z, 32) == 0) w.set(x, 246, z, m("sky_grid"));           // 整片天空都是白線織成的網格
            if (a >= 930) { int hh = (int) (F + 90 + nn(seed, x, z, 24, 3005) * 90 - Math.abs(a - 945) * 4); w.fill(x, 0, Math.max(F + 12, hh), z, v(Blocks.PURPLE_TERRACOTTA)); return; }
            if (a < 6) { w.fill(x, 0, 244, z, v(Blocks.PURPLE_TERRACOTTA)); return; }
            // 太陽：比我們熟知的大六倍，被水平線切開，釘死在海平面上
            if (a >= 222 && a < 225) { int q = fm(z, SZ) - 210; int R = 92; if (Math.abs(q) <= R) { int hh = (int) Math.sqrt(R * R - q * q); for (int y = F + 8; y <= F + 40 + hh && y < 244; y++) { int up = y - F - 8; if (up < 60 && fm(up, 12) < 5 - up / 14) continue; w.set(x, y, z, up > 78 ? m("sun_gold") : up > 34 ? m("sun_orange") : m("sun_pink")); } } }
            if (s <= 640) { terr(w, x, z, g, sand, v(Blocks.SANDSTONE)); if (g < F + 8) w.fill(x, g + 1, F + 8, z, WATER); else if (s < 330 && u(seed, x, z, 3006) < 0.002) w.set(x, g + 1, z, seat("seat_red", WEST)); if (s > 296 && s < 560) Hundreds4.palm(w, x, z, seed, 29, 3007, (p, q) -> { double e = shore(seed, p, q); return e > 306 && e < 545 ? ground(seed, p, q) : -1; }); return; }
            int i = fm(x, 44), j = fm(z, 44), cx = fd(x, 44), cz = fd(z, 44), Y = F + 12; w.fill(x, 0, Y, z, STONE); boolean road = i < 12 || j < 12;
            if (road) { int c = i < 12 && j >= 12 ? i : j < 12 && i >= 12 ? j : 6; w.set(x, Y, z, c < 2 || c > 9 ? v(Blocks.PURPLE_CONCRETE) : c == 5 ? mod(ModBlocks.NEON_PINK) : v(Blocks.BLACK_CONCRETE)); return; }
            int H = 40 + ri(seed, cx, cz, 3008, 110), k = ri(seed, cx, cz, 3009, 5), p = i - 12, q = j - 12; if (a > 915) return; boolean e = p == 0 || p == 31 || q == 0 || q == 31; int o = p == 0 || p == 31 ? q : p; w.set(x, Y, z, fm(p / 2 + q / 2, 2) == 0 ? WHITE : BLACK);
            if (k == 0) { if (e) { w.fill(x, Y + 1, Y + 14, z, fm(o, 8) == 0 ? mod(ri(seed, cx, cz, 3010, 2) == 0 ? ModBlocks.NEON_PINK : ModBlocks.NEON_CYAN) : GLASS); if (Math.abs(o - 16) < 3) w.fill(x, Y + 1, Y + 5, z, AIR); } w.set(x, Y + 15, z, v(Blocks.BLACK_CONCRETE)); if (!e) { if (fm(p, 5) == 2 && fm(q, 3) == 0 && q > 3) arcade(w, x, Y + 1, z, CABINETS[ri(seed, x, z, 3011, CABINETS.length)], S, u(seed, x, z, 3012) < 0.4); if (fm(p, 8) == 4 && fm(q, 8) == 4) { w.set(x, Y + 15, z, mod(ModBlocks.NEON_CYAN)); w.set(x, Y + 6, z, glow(9)); } if (p == 28 && q > 5 && q < 9) w.set(x, Y + 1, z, m("static_tv")); } return; }     // 遊戲廳，角落有電視櫃
            if (e) { for (int y = Y + 1; y <= Y + H; y++) w.set(x, y, z, fm(y - Y, 7) == 0 || fm(o, 6) == 0 ? BLACK : u(seed, fd(o, 6) + cx * 31L + (p == 0 ? 7 : p == 31 ? 8 : q == 0 ? 9 : 10), fd(y, 7) + cz * 17L, 3013) < 0.45 ? v(k == 1 ? Blocks.MAGENTA_STAINED_GLASS : k == 2 ? Blocks.CYAN_STAINED_GLASS : Blocks.PINK_STAINED_GLASS) : v(Blocks.BLACK_STAINED_GLASS)); if (o == 0 || o == 31) w.fill(x, Y + 1, Y + H + 2, z, mod(k == 1 ? ModBlocks.NEON_PINK : k == 2 ? ModBlocks.NEON_CYAN : ModBlocks.NEON_ORANGE)); }
            else { w.fill(x, Y + 1, Y + H - 1, z, fm(p, 31) > 4 && p < 27 && q > 4 && q < 27 ? v(Blocks.BLACK_CONCRETE) : AIR); } w.set(x, Y + H, z, v(Blocks.BLACK_CONCRETE));
        }
    }

    /** 粉筆長廊：黑板砌成的迷宮，抬頭看不到頂。別相信牆上的字。 */
    static final class L202 extends Kit3 {
        static final int C = 7;
        final BlockState bd = m("chalkboard");
        L202() { super("level_202"); }
        static boolean open(long seed, int cx, int cz, boolean east) { return Math.floorMod(h(seed, cx, cz, 3021), 2) == (east ? 0 : 1) || u(seed, cx, cz, east ? 3022 : 3023) < 0.16; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, C) * C + 3, sz = fd(z, C) * C + 3; for (int i = 0; i < 60; i++) if (!loose(seed, sx + i * C, sz)) return at(sx + i * C, F + 1, sz); return at(sx, F + 1, sz); }
        static boolean loose(long seed, int x, int z) { return nn(seed, x, z, 11, 3024) > 0.73; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); w.fill(x, F - 12, F - 8, z, STONE); boolean ia = a > 1 && a < 5, ib = b > 1 && b < 5; boolean air = ia && ib || ib && (a >= 5 ? open(seed, cx, cz, true) : a <= 1 && open(seed, cx - 1, cz, true)) || ia && (b >= 5 ? open(seed, cx, cz, false) : b <= 1 && open(seed, cx, cz - 1, false));
            if (air) { boolean l = loose(seed, x, z); w.fill(x, F - 7, F - 1, z, l ? v(Blocks.POWDER_SNOW) : v(Blocks.CALCITE)); w.set(x, F, z, l ? v(Blocks.POWDER_SNOW) : u(seed, x, z, 3025) < 0.4 ? WHITE : v(Blocks.CALCITE)); if (a == 3 && b == 3 && u(seed, cx, cz, 3026) < 0.7) w.set(x, F + 5, z, glow(12)); return; }
            w.fill(x, F - 7, 230, z, bd); double q = u(seed, x, z, 3027); int fr = fd(x, 5) * 3; if (q < 0.10) w.set(x, F + 2, z, m("chalk_text_" + ri(seed, x, z, 3028, 4))); if (u(seed, x, z, 3031) < 0.014 && (ib && (a == 1 || a == 5) || ia && (b == 1 || b == 5))) w.fill(x, F + 1, F + 3, z, m("chalk_frame")); if (q > 0.2 && q < 0.23) w.set(x, F + 3 + ri(seed, x, z, 3029, 5), z, m("chalk_text_" + ri(seed, x, z, 3030, 4)));
        }
    }

    /** 此路不通。烤乾的裂石，永遠的白天，沒有別的了。 */
    static final class L203 extends Kit3 {
        L203() { super("level_203"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 1, z); }
        @Override public void column(Writer w, int x, int z, long seed) { w.fill(x, 0, F - 3, z, STONE); w.fill(x, F - 2, F - 1, z, v(Blocks.PACKED_MUD)); w.set(x, F, z, m("cracked_earth")); }
    }

    /** 大叢林：像亞馬遜，卻一滴雨也不下。河流匯進一座湖，湖上漂著冰山。 */
    static final class L204 extends Kit3 {
        static final int P = 760;
        L204() { super("level_204"); }
        static double lake(int x, int z) { return Math.hypot(fm(x, P) - 380, fm(z, P) - 380); }
        static double river(long seed, int x, int z) { return Math.abs(nn(seed, x, z, 110, 3041) - 0.5); }
        static int ground(long seed, int x, int z) { double r = lake(x, z), k = river(seed, x, z); double g = F + 12 + nn(seed, x, z, 34, 3042) * 14 + Math.pow(Math.max(0, nn(seed, x, z, 130, 3043) - 0.5) * 2, 1.4) * 150 * Math.min(1, Math.max(0, r - 130) / 90); if (k < 0.04) g = Math.min(g, F + 5 + k * 260); if (r < 125) g = Math.min(g, F + 9 - (125 - r) * 0.28); return (int) g; }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 400; i++) { int g = ground(seed, x + i, z); if (g > F + 14 && g < F + 34) return at(x + i, g + 1, z); } return null; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 9; boolean cliff = g > F + 90; terr(w, x, z, g, g < WL ? v(Blocks.MUD) : cliff ? v(Blocks.MOSSY_COBBLESTONE) : GRASS, cliff ? STONE : DIRT); if (g < WL) w.fill(x, g + 1, WL, z, WATER);
            double ib = Math.hypot(fm(x, P) - 380, (fm(z, P) - 350) * 1.5) + nn(seed, x, z, 12, 3044) * 14; if (ib < 46) { int top = WL + (int) (30 * Math.min(1, (46 - ib) / 5) * (0.75 + nn(seed, x, z, 20, 3045) * 0.4)); w.fill(x, Math.max(g, WL - 14), top, z, v(Blocks.PACKED_ICE)); w.set(x, top, z, SNOW); return; }
            int cx = fd(x, 190), cz = fd(z, 190); double cd = Math.hypot(fm(x, 190) - 95, fm(z, 190) - 95) + nn(seed, x, z, 9, 3046) * 5; int cy = ground(seed, cx * 190 + 95, cz * 190 + 95); if (cd < 13 && cy > F + 36) { int fl = F + 16; double hh = Math.sqrt(169 - cd * cd); w.fill(x, fl + 1, fl + (int) hh + 2, z, AIR); w.set(x, fl, z, STONE); if (cd < 5) w.set(x, fl, z, m("mercury")); if (cd < 1) w.set(x, fl + 4, z, glow(7)); }                                        // 洞穴溫度高的地方，鎵是液體
            if (cy > F + 36 && Math.abs(fm(z, 190) - 95) <= 2 && fm(x, 190) > 95 && cd > 10) { int fl = F + 16; if (g > fl + 1) w.fill(x, fl + 1, Math.min(g, fl + 5), z, AIR); }
            if (g >= WL && !cliff) { if (Outdoor2.tree(w, x, z, g, 11, 30, 0.85, Blocks.JUNGLE_LOG, leaf(Blocks.JUNGLE_LEAVES), seed, 3047, (p, q) -> { int y = ground(seed, p, q); return y > WL + 1 && y < F + 88 ? y : -40; })) return; if (Outdoor2.tree(w, x, z, g, 7, 9, 0.6, Blocks.MANGROVE_LOG, leaf(Blocks.AZALEA_LEAVES), seed, 3048, (p, q) -> { int y = ground(seed, p, q); return y > WL + 1 && y < F + 88 ? y : -40; })) return; double q = u(seed, x, z, 3049); if (q < 0.6) w.set(x, g + 1, z, v(q < 0.42 ? Blocks.FERN : q < 0.5 ? Blocks.JUNGLE_SAPLING : q < 0.52 ? Blocks.BLUE_ORCHID : Blocks.SHORT_GRASS)); } else if (g < WL && g > WL - 6 && u(seed, x, z, 3050) < 0.05) w.set(x, WL + 1, z, v(Blocks.LILY_PAD));
        }
    }

    /** 克隆林：永夜裡只有一盞燈。你會在這裡遇見另一個你。 */
    static final class L205 extends Kit3 {
        static final int P = 320;
        L205() { super("level_205"); }
        static int ground(long seed, int x, int z) { double r = Math.hypot(fm(x, P) - 160, fm(z, P) - 160); return F + 6 + (int) (nn(seed, x, z, 44, 3061) * 9 * Math.min(1, Math.max(0, r - 20) / 40)); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 160, sz = fd(z, P) * P + 214; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 160, b = fm(z, P) - 160; double r = Math.hypot(a, b); terr(w, x, z, g, nn(seed, x, z, 8, 3062) > 0.5 ? v(Blocks.COARSE_DIRT) : v(Blocks.PODZOL), DIRT);
            if (r < 24) { if (r < 13) w.set(x, g, z, GRAVEL); if (a == 0 && b == 0) { w.fill(x, g + 1, g + 15, z, IRON); w.set(x, g + 3, z, m("electric_box")); w.set(x, g + 4, z, m("electric_box")); w.set(x, g + 16, z, v(Blocks.SEA_LANTERN)); } if (Math.abs(a) == 1 && b == 0) { w.set(x, g + 16, z, v(Blocks.SEA_LANTERN)); w.set(x, g + 6, z, glow(15)); } if (a == 0 && b == 5) w.set(x, g + 7, z, glow(14)); return; }           // 「紐帶」
            double wd = Math.hypot(a - 90, b - 100); if (wd < 5) { w.fill(x, g - 14, g, z, wd > 3 ? COBBLE : AIR); if (wd <= 3) { w.fill(x, g - 14, g - 13, z, m("bone_well")); w.set(x, g - 15, z, STONE); } else w.set(x, g + 1, z, COBBLE); return; }
            int e = Math.min(Math.min(fm(x, P), P - 1 - fm(x, P)), Math.min(fm(z, P), P - 1 - fm(z, P))); if (e == 0 && Math.min(Math.abs(a), Math.abs(b)) > 5) { w.fill(x, g + 1, g + 5, z, IRON); return; }
            if (Outdoor2.tree(w, x, z, g, 8, 21, 0.85, Blocks.SPRUCE_LOG, u(seed, fd(x, 24), fd(z, 24), 3063) < 0.6 ? AIR : leaf(Blocks.SPRUCE_LEAVES), seed, 3064, (p, q) -> { int A = fm(p, P) - 160, B = fm(q, P) - 160; return Math.hypot(A, B) > 27 && Math.hypot(A - 90, B - 100) > 9 && Math.max(Math.abs(A), Math.abs(B)) < 156 ? ground(seed, p, q) : -40; })) return; if (u(seed, x, z, 3065) < 0.08) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    /** 白骨森森：把骨頭磨碎再砌起來的地道。沒有人說得清楚墳裡的人去了哪。 */
    static final class L206 extends Kit3 {
        static final int P = 160, D = 30;
        final BlockState bone = m("bone_mortar");
        L206() { super("level_206"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 80, F + D + 1, fd(z, P) * P + 80); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 80, b = fm(z, P) - 80; w.fill(x, 0, F + D + 40, z, bone); int n1 = (int) (nn(seed, x, z, 7, 3071) * 3);
            // 上端：一條單獨的長走廊；十字路口往左往右各有放著井的房間
            int o = round(b, 7.4 - n1 * 0.6, 14), y = F + D; if (o > 0) { w.fill(x, y + 1, y + o, z, AIR); if (u(seed, x, z, 3072) < 0.05) w.set(x, y + 1, z, v(Blocks.BONE_BLOCK)); else if (u(seed, x, z, 3073) < 0.03) w.set(x, y + 1, z, v(Blocks.SKELETON_SKULL)); if (b == 0 && fm(a, 20) == 0) { w.set(x, y + o, z, CHAIN); w.set(x, y + o - 1, z, fm(fd(x, 20), 3) == 0 ? DEAD : BULB); w.set(x, y + 6, z, glow(13)); } }
            int cc = round(a, 5, 9); if (cc > 0 && o <= 0) { w.fill(x, y + 1, y + cc, z, AIR); if (a == 0 && fm(b, 14) == 7) w.set(x, y + 6, z, glow(11)); }
            double rm = Math.hypot(a, Math.abs(b) - 44); if (rm < 16) { int up = (int) (6 + Math.sqrt(256 - rm * rm)); w.fill(x, y + 1, y + up, z, AIR); boolean well = b < 0; if (well) { if (rm < 5 && rm >= 3.4) w.fill(x, y + 1, y + 2, z, v(Blocks.BONE_BLOCK)); if (rm < 3.4) { w.fill(x, y - 10, y, z, AIR); w.fill(x, y - 11, y - 10, z, m("bone_well")); } } else if (rm < 13) { w.fill(x, y - 6, y, z, WATER); } if (rm > 14 && fm(a + b, 7) == 0) w.set(x, y + 4, z, v(Blocks.SKELETON_SKULL)); if (Math.abs(a) == 7 && Math.abs(b) == 44) w.set(x, y + 6, z, glow(13)); }
            // 牆上的巨大開口，看出去是一圈圈往下的藍色
            if (Math.abs(a - 40) <= 6 && b >= 7 && b < 24) { int r2 = round(a - 40, 6, 13); if (r2 > 0) w.fill(x, y + 2, y + r2, z, b < 9 ? AIR : b == 23 ? mod(ModBlocks.NEON_CYAN) : b > 12 && Math.hypot(a - 40, 0) > 3 ? v(Blocks.BLUE_CONCRETE) : AIR); if (b == 9 && r2 > 0) w.fill(x, y + 2, y + r2, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); }
            // 下端：沒有人探索完的蜂巢，用梯子下去
            int i = fm(x, 26) - 13, j = fm(z, 26) - 13; double c = Math.hypot(i, j); boolean link = Math.abs(i) <= 2 && u(seed, fd(x, 26), fd(z + 13, 26), 3074) < 0.7 || Math.abs(j) <= 2 && u(seed, fd(x + 13, 26), fd(z, 26), 3075) < 0.7; int up = c < 9 ? 5 + (int) Math.sqrt(81 - c * c) : link ? 5 : 0; if (up > 0) { w.fill(x, F + 1, F + up, z, AIR); if (u(seed, x, z, 3076) < 0.07) w.set(x, F + 1, z, v(Blocks.BONE_BLOCK)); if (c < 1 && u(seed, x, z, 3077) < 0.3) w.set(x, F + 5, z, glow(5)); }
            if (a == 12 && b == 6) w.fill(x, F + 1, y + 3, z, AIR); if (a == 12 && b == 6) w.fill(x, F + 1, y, z, ladder(N)); if (a == 12 && b == 5) w.fill(x, F + 1, F + 6, z, AIR); if (a >= 11 && a <= 13 && b >= 3 && b <= 5) w.fill(x, F + 1, F + 5, z, AIR);
        }
    }

    /** 葬身碎墟：四十八州被撕碎，再胡亂拼在一起。 */
    static final class L207 extends Kit3 {
        static final int C = 96;
        L207() { super("level_207"); }
        static int[] plate(long seed, int x, int z) { int wx = x + (int) ((nn(seed, x, z, 30, 3081) - 0.5) * 34), wz = z + (int) ((nn(seed, x, z, 30, 3082) - 0.5) * 34); return new int[]{fd(wx, C), fd(wz, C), fm(wx, C), fm(wz, C)}; }
        static int ground(long seed, int x, int z) { int[] p = plate(seed, x, z); int k = ri(seed, p[0], p[1], 3083, 6); double tilt = (p[2] - 48) * (u(seed, p[0], p[1], 3084) - 0.5) * 0.32 + (p[3] - 48) * (u(seed, p[0], p[1], 3085) - 0.5) * 0.32; return (int) (F + 14 + ri(seed, p[0], p[1], 3086, 22) + tilt + nn(seed, x, z, 30, 3087) * (k == 4 ? 34 : 7)); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, ground(seed, x, z) + 1, z); }
        static final House BRICKH = new House(16, 13, 2, 5, v(Blocks.BRICKS), WHITE, v(Blocks.DARK_OAK_PLANKS), PANE, LANTERN, "living", "kitchen", "bed", "bath");

        @Override public void column(Writer w, int x, int z, long seed) {
            int[] p = plate(seed, x, z); int g = ground(seed, x, z), k = ri(seed, p[0], p[1], 3083, 6); terr(w, x, z, g, switch (k) { case 0 -> GRASS; case 1 -> v(Blocks.RED_SAND); case 2 -> SNOW; case 3 -> v(Blocks.COARSE_DIRT); case 4 -> STONE; default -> u(seed, x, z, 3088) < 0.6 ? SAND : v(Blocks.COARSE_DIRT); }, k == 1 ? v(Blocks.RED_SANDSTONE) : k == 4 ? STONE : DIRT); int cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 40, b = fm(z, C) - 40, gy = ground(seed, cx * C + 48, cz * C + 46); double q = u(seed, cx, cz, 3089);
            if (a >= -4 && a <= 20 && b >= -4 && b <= 17) { w.fill(x, Math.min(g, gy), gy, z, DIRT); if (g > gy) w.fill(x, gy + 1, g, z, AIR); if (q < 0.10) { house(w, x, z, a, b, gy, BRICKH, null, seed + cx); if (a == 8 && b == 0) exit(w, x, gy + 1, z, "wooden"); return; } if (q < 0.16) { house(w, x, z, a, b, gy, BRICKH, null, seed + cx); if (a == 8 && b == 0) exit(w, x, gy + 1, z, "rusty"); if ((a == -1 || a == 17 || b == -1 || b == 14) && a >= -1 && a <= 17 && b >= -1 && b <= 14 && Math.abs(a - 8) > 1) w.fill(x, gy + 1, gy + 3 + ri(seed, x, z, 3090, 9), z, leaf(Blocks.OAK_LEAVES)); return; }
                boolean in = a >= 0 && a <= 16 && b >= 0 && b <= 13, e = a == 0 || a == 16 || b == 0 || b == 13; if (in) { w.set(x, gy, z, v(Blocks.OAK_PLANKS)); double st = nn(seed, x, z, 6, 3091); if (e) w.fill(x, gy + 1, gy + 1 + (int) (st * 11), z, k == 1 ? v(Blocks.WHITE_TERRACOTTA) : v(Blocks.BRICKS)); else if (st > 0.55) w.fill(x, gy + 1, gy + (int) ((st - 0.45) * 9), z, pick(seed, x, z, 3092, Blocks.OAK_PLANKS, Blocks.BRICKS, Blocks.COBBLESTONE, Blocks.DARK_OAK_PLANKS)); if (b == 13 && a == 8 && q < 0.6) exit(w, x, gy + 1, z, "metal"); } return; }
            if (k == 5 && fm(x, 24) == 0 && fm(z, 48) == 0) { int hh = 9; w.fill(x, g + 1, g + hh, z, v(Blocks.STRIPPED_SPRUCE_LOG)); return; } double r = u(seed, x, z, 3093); if (r < 0.006) w.fill(x, g + 1, g + 1 + ri(seed, x, z, 3094, 3), z, pick(seed, x, z, 3095, Blocks.BRICKS, Blocks.OAK_PLANKS, Blocks.IRON_BLOCK, Blocks.WHITE_CONCRETE)); else if (k == 0 || k == 3) { if (Outdoor2.tree(w, x, z, g, 17, 12, 0.35, Blocks.OAK_LOG, k == 3 ? AIR : leaf(Blocks.OAK_LEAVES), seed, 3096, (s, t) -> { int A = fm(s, C) - 40, B = fm(t, C) - 40; return A > -10 && A < 26 && B > -10 && B < 23 ? -40 : ground(seed, s, t); })) return; if (r < 0.4) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS)); }
        }
    }

    /** 樓頂奔跑：密到擠在一起的大樓。底下的路越來越窄，最後消失。 */
    static final class L208 extends Kit3 {
        static final int W = 40;
        static final Block[] FACE = {Blocks.BRICKS, Blocks.BROWN_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.LIGHT_GRAY_CONCRETE, Blocks.RED_TERRACOTTA, Blocks.GRAY_CONCRETE, Blocks.TERRACOTTA};
        static final String[] DOORS = {"elevator", "wooden", "metal", "glass", "white", "blue", "rusty", "dark_wood"};
        L208() { super("level_208"); }
        static int height(long seed, int cx, int cz) { double c = nn(seed, cx * W, cz * W, 300, 3101); return 7 * (7 + ri(seed, cx, cz, 3102, 6) + (int) (Math.max(0, c - 0.4) * 26)); }
        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, W), cz = fd(z, W), bx = cx, bz = cz; for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) if (height(seed, cx + i, cz + j) < height(seed, bx, bz)) { bx = cx + i; bz = cz + j; } cx = bx; cz = bz; return at(cx * W + 9, F + height(seed, cx, cz) + 1, cz * W + 9); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, W), cz = fd(z, W), a = fm(x, W), b = fm(z, W), gx = 2 + ri(seed, cx, 0, 3103, 4), gz = 2 + ri(seed, cz, 1, 3104, 4), D = W - 1 - gx, E = W - 1 - gz, H = height(seed, cx, cz); w.fill(x, 0, F, z, STONE); if (a > D || b > E) { w.set(x, F, z, mod(ModBlocks.ASPHALT)); if (a > D && b == 12 && height(seed, cx + 1, cz) == H) { w.set(x, F + H, z, v(Blocks.SPRUCE_PLANKS)); } int ho = Math.min(H, height(seed, cx, cz + 1)); if (b > E && a == 14 && Math.abs(H - height(seed, cx, cz + 1)) <= 7) w.set(x, F + ho, z, v(Blocks.SPRUCE_PLANKS)); return; }
            boolean e = a == 0 || b == 0 || a == D || b == E; int o = a == 0 || a == D ? b : a, k = ri(seed, cx, cz, 3105, FACE.length); BlockState f = v(FACE[k]);
            for (int fl = 0; fl * 7 < H; fl++) {
                int y = F + fl * 7; if (e) { w.fill(x, y, y + 6, z, f); if (fm(o, 5) >= 2 && fm(o, 5) <= 3 && o > 1) w.fill(x, y + 2, y + 4, z, GLASS); else if (fm(o, 5) == 0) w.set(x, y, z, v(Blocks.SMOOTH_STONE)); continue; }
                long s = h(seed, cx * 31L + fl, cz, 3106); int t = Math.floorMod(s, 8), p = a - D / 2, q = b - E / 2; BlockState fr = switch (t) { case 0 -> mod(ModBlocks.OFFICE_CARPET); case 5 -> mod(ModBlocks.POOL_TILE); case 7 -> v(Blocks.MOSS_BLOCK); case 2 -> mod(ModBlocks.ASPHALT); default -> v(Blocks.LIGHT_GRAY_CONCRETE); }; w.set(x, y, z, fr); w.set(x, y + 6, z, mod(ModBlocks.CEILING_TILE)); boolean core = Math.abs(p) <= 3 && Math.abs(q) <= 3;
                if (core) { boolean ce = Math.abs(p) == 3 || Math.abs(q) == 3; if (ce) { w.fill(x, y + 1, y + 6, z, WHITE); if (q == 3 && p == 0) w.fill(x, y + 1, y + 3, z, AIR); if (q == -3 && p == 0) exit(w, x, y + 1, z, DOORS[t]); } else { if (p == 0 && q == -1) w.fill(x, y, y + 6, z, ladder(S)); if (p == 0 && q == -2) w.fill(x, y, y + 6, z, WHITE); if (p == 2 && q == 0) w.set(x, y + 4, z, glow(8)); } continue; }
                if (fm(a, 9) == 4 && fm(b, 9) == 4 && Math.floorMod(s >> 5, 3) > 0) { w.set(x, y + 6, z, LAMP); w.set(x, y + 3, z, glow(11)); }
                if (t == 0) { if ((fm(a, 6) == 0 || fm(b, 6) == 0) && !(fm(a, 6) == 3 || fm(b, 6) == 3)) w.fill(x, y + 1, y + 2, z, v(Blocks.BROWN_TERRACOTTA)); } else if (t == 5) w.set(x, y + 1, z, WATER); else if (t == 7) { if (u(seed, x + y, z, 3107) < 0.35) w.set(x, y + 1, z, v(Blocks.FERN)); } else if (t == 2) { int i = fm(a, 11), j = fm(b, 13); if (i < 3 && j < 6 && a < D - 3 && b < E - 6 && a > 1 && b > 1 && (a - i) / 11 * 11 + 3 < D && !(Math.abs(p) < 6 && Math.abs(q) < 9) && u(seed, fd(a, 11) + cx * 9L + y, fd(b, 13) + cz * 9L, 3108) < 0.5) car(w, x, y + 1, z, i, j, v(FACE[fm(a / 11 + y, 7)]), false, true, seed); } else if (t == 4) { if (fm(a, 4) == 0 && b % 9 != 4) w.fill(x, y + 1, y + 5, z, WHITE); } else if (t == 6 && u(seed, x + y, z, 3109) < 0.12) w.set(x, y + 1, z, pick(seed, x, z + y, 3110, Blocks.CRAFTING_TABLE, Blocks.BARREL, Blocks.WHITE_WOOL, Blocks.OAK_PLANKS));
            }
            int y = F + H, p = a - D / 2, q = b - E / 2; w.set(x, y, z, k < 3 ? v(Blocks.LIGHT_GRAY_CONCRETE_POWDER) : v(Blocks.GRAY_CONCRETE)); if (e) { w.set(x, y + 1, z, f); return; }
            if (Math.abs(p) <= 3 && Math.abs(q) <= 3) { boolean ce = Math.abs(p) == 3 || Math.abs(q) == 3; w.set(x, y + 6, z, v(Blocks.SMOOTH_STONE)); if (ce) { w.fill(x, y + 1, y + 5, z, f); if (q == 3 && p == 0) w.fill(x, y + 1, y + 3, z, AIR); } else { if (p == 0 && q == -1) w.fill(x, y, y + 1, z, ladder(S)); if (p == 0 && q == -2) w.fill(x, y, y + 1, z, WHITE); } return; }
            double t = Math.hypot(a - 8, b - E + 8); if (k % 2 == 0 && t < 4.2) { if (t > 3 && fm(a, 4) == 0 && fm(b, 3) == 0) w.fill(x, y + 1, y + 6, z, v(Blocks.DARK_OAK_FENCE)); w.fill(x, y + 7, y + 14, z, t > 3 ? v(Blocks.SPRUCE_PLANKS) : AIR); w.set(x, y + 7, z, v(Blocks.SPRUCE_PLANKS)); if (t < 4.2) w.set(x, y + 15 + (int) (4 - t) / 2, z, v(Blocks.DARK_OAK_PLANKS)); } else if (b == E - 1 && a > 14 && a < D - 1 && k == 3) w.fill(x, y + 1, y + 7, z, m("graffiti_wall")); else if (fm(a, 10) < 3 && fm(b, 12) < 3 && u(seed, fd(x, 10), fd(z, 12), 3111) < 0.25 && a > 12) w.fill(x, y + 1, y + 2, z, v(Blocks.LIGHT_GRAY_CONCRETE));
        }
    }

    /** 哦嘿，炸魚薯條：午夜的街角，霧裡只有店舖亮著。 */
    static final class L209 extends Kit3 {
        static final int P = 200, L = 60;
        L209() { super("level_209"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 100, F + 1, fd(z, L) * L + 30); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 100, aa = Math.abs(a), b = fm(z, L), cz = fd(z, L) * 2 + (a > 0 ? 1 : 0); w.fill(x, F - 6, F - 1, z, STONE); if (aa <= 10) { w.set(x, F, z, aa > 7 ? v(Blocks.SMOOTH_STONE) : u(seed, x, z, 3121) < 0.6 ? COBBLE : v(Blocks.STONE_BRICKS)); if (aa <= 1 && fm(z, 180) > 100 && fm(z, 180) < 160 && fm(z, 5) < 3) w.set(x, F, z, m("anti_slip")); if (a == 5 && fm(z, 240) == 120) w.set(x, F, z, m("manhole")); if (a == 9 && fm(z, 24) == 0) { w.fill(x, F + 1, F + 7, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 8, z, LANTERN); } return; }
            int d = aa - 11, H = 18 + ri(seed, cz, fd(x, P), 3122, 3) * 5; boolean shop = Math.floorMod(h(seed, cz, fd(x, P), 3123), 3) != 0; if (d > 30) { w.fill(x, F, F + 12, z, d < 34 ? v(Blocks.BRICKS) : STONE); return; } w.set(x, F, z, fm(d + b, 2) == 0 ? WHITE : v(Blocks.LIGHT_BLUE_TERRACOTTA)); boolean e = d == 0 || d == 30 || b == 0; BlockState br = v(fm(cz, 3) == 0 ? Blocks.WHITE_TERRACOTTA : Blocks.BRICKS); w.set(x, F + H, z, v(Blocks.DEEPSLATE_TILES)); w.set(x, F + 9, z, v(Blocks.SMOOTH_STONE));
            if (e || !shop) { w.fill(x, F + 1, F + H, z, br); if (d == 0 && b != 0) { if (fm(b, 8) > 4 && b > 4) w.fill(x, F + 12, F + 15, z, v(Blocks.BLACK_STAINED_GLASS)); if (shop) { w.fill(x, F + 7, F + 9, z, b > 14 && b < 46 && fm(b, 8) < 4 ? m("chippy_sign") : v(Blocks.BLUE_CONCRETE)); if (b > 5 && b < 55) w.fill(x, F + 2, F + 6, z, GLASS); if (Math.abs(b - 30) <= 1) w.fill(x, F + 1, F + 4, z, AIR); } } return; }
            if (d == 18) { w.fill(x, F + 1, F + 8, z, v(Blocks.WHITE_GLAZED_TERRACOTTA)); if (Math.abs(b - 44) <= 1) w.fill(x, F + 1, F + 4, z, AIR); return; } if (d < 18) { if (d == 11 && b > 4 && b < 50) { w.set(x, F + 1, z, v(Blocks.IRON_BLOCK)); if (fm(b, 4) > 0) w.set(x, F + 2, z, GLASS); } if (d == 15 && b > 8 && b < 40) w.set(x, F + 1, z, fm(b, 6) < 3 ? v(Blocks.CAULDRON) : v(Blocks.SMOKER)); if (d < 8 && fm(b, 9) == 4 && fm(d, 4) == 2) w.set(x, F + 1, z, m("table_white")); if (d < 8 && fm(b, 9) == 5 && fm(d, 4) == 2) w.set(x, F + 1, z, seat("seat_blue", N)); if (fm(b, 10) == 5 && fm(d, 8) == 4) { w.set(x, F + 9, z, LAMP); w.set(x, F + 5, z, glow(13)); } return; }
            if (fm(d, 4) == 0 && b > 4 && b < 40) w.fill(x, F + 1, F + 6, z, fm(b, 5) == 0 ? v(Blocks.IRON_BLOCK) : u(seed, x, z, 3124) < 0.6 ? v(Blocks.BARREL) : m("cardboard")); if (d == 29 && b == 41) w.fill(x, F + 1, F + 6, z, ladder(a > 0 ? WEST : EAST)); if (d == 29 && b == 42) exit(w, x, F + 5, z, "vent"); if (d == 29 && b == 42) w.fill(x, F + 1, F + 4, z, v(Blocks.IRON_BLOCK)); if (d == 24 && fm(b, 16) == 8) w.set(x, F + 6, z, glow(6));
        }
    }

    /** 公寓：晚上九點，二十五度，三十六棟白房子。外面什麼都沒有。 */
    static final class L210 extends Kit3 {
        static final int P = 256, R = 92;
        static final House VILLA = new House(17, 15, 2, 6, WHITE, v(Blocks.WHITE_TERRACOTTA), v(Blocks.WHITE_CONCRETE), PANE, LANTERN, "empty", "empty", "empty", "empty");
        L210() { super("level_210"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 128, F + 1, fd(z, P) * P + 150); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 128, b = fm(z, P) - 128, r = Math.max(Math.abs(a), Math.abs(b)); if (r > R + 1) return; w.fill(x, F - 6, F - 1, z, DIRT); if (r == R + 1) { w.fill(x, F - 6, 240, z, v(Blocks.BARRIER)); return; } w.set(x, F, z, GRASS);
            if (r > 44) { int i = fm(a + R, 23) - 3, j = fm(b + R, 23) - 4; if (i < -1 || j < -2) { w.set(x, F, z, v(Blocks.SMOOTH_STONE)); return; } int hx = fd(a + R, 23) * 23 - R, hz = fd(b + R, 23) * 23 - R; if (hx + 23 > R + 1 || hz + 23 > R + 1 || Math.max(Math.abs(hx + 11), Math.abs(hz + 11)) < 46) return; if (house(w, x, z, i, j, F, VILLA, null, h(seed, hx, hz, 3131))) return; if (j == -1 && i > 11 && i < 15) w.set(x, F + 1, z, i == 13 ? m("table_white") : seat("seat_black", i < 13 ? EAST : WEST)); else if (u(seed, x, z, 3132) < 0.08) w.set(x, F + 1, z, v(Blocks.WHITE_TULIP)); return; }
            // 中庭：泳池、網球場、投籃框歪掉的籃球場
            if (a > -40 && a < -6 && b > -36 && b < -16) { boolean e = a == -39 || a == -7 || b == -35 || b == -17; if (e) w.set(x, F, z, v(Blocks.SMOOTH_QUARTZ)); else { w.fill(x, F - 4, F, z, WATER); w.set(x, F - 5, z, a == -23 && fm(b, 8) == 0 ? v(Blocks.SEA_LANTERN) : mod(ModBlocks.POOL_TILE)); } return; }
            boolean ten = a > 8 && a < 38 && b > -38 && b < -14, bas = a > 8 && a < 38 && b > 12 && b < 38; if (ten || bas) { w.set(x, F, z, u(seed, x, z, 3133) < 0.06 ? v(Blocks.MOSS_BLOCK) : nn(seed, x, z, 4, 3134) > 0.75 ? v(Blocks.CRACKED_STONE_BRICKS) : a == 9 || a == 37 || a == 23 || b == -37 || b == -15 || b == 13 || b == 37 ? WHITE : v(ten ? Blocks.GREEN_TERRACOTTA : Blocks.ORANGE_TERRACOTTA)); if (bas && b == 25 && (a == 10 || a == 36)) { w.fill(x, F + 1, F + 5, z, IRON); w.set(x, F + (a == 36 ? 4 : 5), z, WHITE); } if (ten && a == 23 && b < -30) w.set(x, F + 1, z, IRON); return; }
            if (Math.abs(a) <= 2 || Math.abs(b) <= 2 || Math.abs(Math.hypot(a, b) - 9) < 1.4) { w.set(x, F, z, v(Blocks.SMOOTH_STONE)); if (Math.abs(a) == 2 && fm(b, 18) == 9 || Math.abs(b) == 2 && fm(a, 18) == 9) { w.fill(x, F + 1, F + 6, z, IRON); w.set(x, F + 7, z, v(Blocks.PEARLESCENT_FROGLIGHT)); } if (a == 0 && b == 9) w.set(x, F + 1, z, m("dinner_table")); if (Math.abs(a) == 1 && b == 9) w.set(x, F + 1, z, seat("seat_wood", a > 0 ? WEST : EAST)); return; }
            if (Outdoor2.tree(w, x, z, F, 15, 11, 0.6, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 3135, (s, t) -> { int A = fm(s, P) - 128, B = fm(t, P) - 128; return A < -6 && A > -40 && B > 8 && B < 40 ? F : -40; })) return; if (u(seed, x, z, 3136) < 0.12) w.set(x, F + 1, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 胃黏膜：一座島，裡面的洞會趁你碰它的時候換位置。 */
    static final class L211 extends Kit3 {
        static final int P = 420;
        L211() { super("level_211"); }
        static double rad(long seed, int x, int z) { return Math.hypot(fm(x, P) - 210, fm(z, P) - 210) + (nn(seed, x, z, 40, 3141) - 0.5) * 44; }
        static int ground(long seed, int x, int z) { double r = rad(seed, x, z); return r > 170 ? (int) (F + 20 - Math.min(16, (r - 170) * 0.5)) : (int) (F + 20 + Math.min(1, (170 - r) / 18) * 4 + (r < 128 ? Math.min(1, (128 - r) / 46) * (52 + nn(seed, x, z, 30, 3142) * 34) : 0)); }
        static int lo(long seed, int x, int z) { return F + 4 + (int) (nn(seed, x, z, 30, 3143) * 18); }
        static int hi(long seed, int x, int z) { return F + 14 + (int) (nn(seed, x, z, 44, 3144) * 58); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 210, sz = fd(z, P) * P + 210; for (int i = 0; i < 90; i++) if (hi(seed, sx + i, sz) - lo(seed, sx + i, sz) > 12) return at(sx + i, lo(seed, sx + i, sz) + 1, sz); return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double r = rad(seed, x, z); BlockState fl = nn(seed, x, z, 9, 3145) > 0.5 ? m("mucosa") : v(Blocks.DRIPSTONE_BLOCK); if (r > 128) { boolean beach = r > 158; terr(w, x, z, g, beach ? SAND : v(Blocks.PODZOL), beach ? SAND : DIRT); if (g < F + 18) w.fill(x, g + 1, F + 18, z, WATER); tunnel(w, x, z, g, r, seed); if (!beach && Outdoor2.tree(w, x, z, g, 9, 17, 0.8, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 3146, (p, q) -> { double d = rad(seed, p, q); return d > 134 && d < 156 && Math.abs(fm(q, P) - 210) > 7 ? ground(seed, p, q) : -40; })) return; return; }
            w.fill(x, 0, g, z, STONE); w.fill(x, F, g - 4, z, fl); int a = lo(seed, x, z), b = Math.min(hi(seed, x, z), g - 8); if (r < 118 && b - a > 2) { w.fill(x, a + 1, b, z, AIR); double sp = u(seed, fd(x, 3), fd(z, 3), 3147); if (sp < 0.16 && b - a > 9) { int len = (int) ((b - a) * (0.2 + u(seed, x, z, 3148) * 0.45)); w.fill(x, b - len, b, z, m("mucosa")); if (sp < 0.05) w.fill(x, a, a + len / 2, z, v(Blocks.DRIPSTONE_BLOCK)); } if (a < F + 9) w.fill(x, a + 1, F + 9, z, WATER); if (fm(x, 19) == 0 && fm(z, 19) == 0) w.set(x, a + 4, z, glow(7)); if (u(seed, x, z, 3149) < 0.02) w.set(x, a + 1, z, m("glow_shroom")); } tunnel(w, x, z, g, r, seed);
        }
        /** 從海邊一直通到洞穴深處的四個洞口。 */
        void tunnel(Writer w, int x, int z, int g, double r, long seed) { int c = Math.min(Math.abs(fm(z, P) - 210), Math.abs(fm(x, P) - 210)), o = round(c, 4.6, 7); if (o > 0 && r > 8 && r < 150 && g > F + 25) { w.fill(x, F + 24, F + 23 + o, z, AIR); w.set(x, F + 23, z, v(Blocks.DRIPSTONE_BLOCK)); if (c == 0 && fm(x + z, 16) == 0) w.set(x, F + 27, z, glow(6)); } }
    }

    /** 航班永無休止：炸爛的航廈。天花板裂開的地方，看得見另一層。 */
    static final class L212 extends Kit3 {
        static final int PX = 200, PZ = 260;
        L212() { super("level_212"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 60, F + 1, fd(z, PZ) * PZ + 60); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX), b = fm(z, PZ), H = 30; w.fill(x, F - 8, F - 1, z, STONE); double wear = nn(seed, x, z, 16, 3151), dust = nn(seed, x, z, 7, 3152); if (a >= 128) {                           // 停機坪；盡頭是懸崖
                if (a > 186) { w.fill(x, 0, F, z, AIR); w.fill(x, 0, 3, z, mod(ModBlocks.NEON_CYAN)); return; } w.set(x, F, z, a == 157 && fm(b, 9) < 5 ? v(Blocks.YELLOW_CONCRETE) : dust > 0.7 ? GRAVEL : v(Blocks.GRAY_CONCRETE)); plane(w, x, z, b - 130, a - 157, seed); return; }
            boolean edge = a == 127 || a == 0; w.set(x, F, z, dust > 0.66 ? v(Blocks.GRAVEL) : dust > 0.6 ? v(Blocks.CRACKED_STONE_BRICKS) : v(Blocks.POLISHED_ANDESITE)); boolean hole = wear > 0.66; if (!hole) { w.fill(x, F + H, F + H + 1, z, wear > 0.55 ? v(Blocks.LIGHT_GRAY_CONCRETE) : mod(ModBlocks.CEILING_TILE)); } if (hole && (fm(a, 6) == 0)) w.set(x, F + H, z, v(Blocks.IRON_BLOCK)); w.fill(x, F + H + 16, F + H + 18, z, STONE); if (hole && fm(x, 24) == 3 && fm(z, 24) == 3) { w.set(x, F + H + 15, z, LAMP); w.set(x, F + H + 6, z, glow(10)); w.set(x, F + 8, z, glow(8)); }
            if (edge) { w.fill(x, F + 1, F + H + 16, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (a == 127) { if (fm(b, 10) > 1) w.fill(x, F + 3, F + 20, z, u(seed, x, z, 3153) < 0.35 ? AIR : GLASS); if (fm(b, 65) == 30 || fm(b, 65) == 31) w.fill(x, F + 1, F + 5, z, AIR); } else if (fm(b, 52) == 26) { exit(w, x, F + 1, z, "white"); w.set(x, F + 5, z, SIGN); } return; }
            if (fm(a, 13) == 5 && fm(b, 13) == 6) w.set(x, F + 6, z, glow(wear > 0.42 ? 13 : 8));
            if (fm(a - 14, 25) <= 2 && fm(b, 26) <= 2 && a > 10 && a < 120) { w.fill(x, F + 1, F + H, z, u(seed, x + z, fd(x, 9), 3154) < 0.3 ? v(Blocks.LIGHT_GRAY_CONCRETE) : m("peeling_yellow")); return; } if (dust > 0.78) w.fill(x, F + 1, F + 1 + (int) ((dust - 0.78) * 26), z, pick(seed, x, z, 3155, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.LIGHT_GRAY_CONCRETE, Blocks.ANDESITE)); else if (u(seed, x, z, 3156) < 0.006) w.set(x, F + 1, z, pick(seed, x, z, 3157, Blocks.IRON_BARS, Blocks.IRON_TRAPDOOR, Blocks.CAULDRON));
            if (a > 100 && a < 122 && fm(b, 65) > 6 && fm(b, 65) < 24 && fm(a, 5) == 0 && dust < 0.7) w.set(x, F + 1, z, seat("seat_black", EAST)); double c = Math.max(Math.abs(a - 40) / 2.2, Math.abs(b - 200)); if (c < 9 && c > 5) { w.set(x, F + 1, z, v(Blocks.BLACK_CONCRETE)); if (u(seed, x, z, 3158) < 0.08) w.chest(x, F + 2, z, S, h(seed, x, z, 3159)); } if (a > 30 && a < 80 && b == 20) { w.fill(x, F + 1, F + 2, z, v(Blocks.BLUE_TERRACOTTA)); if (fm(a, 7) == 3) w.set(x, F + 3, z, m("departure_board")); } if (b > 100 && b < 104 && a > 20 && a < 100 && fm(a, 13) < 9) w.set(x, F + 1, z, v(Blocks.POLISHED_DEEPSLATE)); if (hole && dust < 0.6 && u(seed, x, z, 3160) < 0.04) w.fill(x, F + 24, F + H, z, CHAIN);
        }
        /** 客機：機身沿 p、寬 q。艙門開著，走道底是空的座位。 */
        void plane(Writer w, int x, int z, int p, int q, long seed) {
            int ap = Math.abs(p), aq = Math.abs(q); if (p >= -20 && p <= -19 && aq >= 7 && aq <= 12) { w.fill(x, F + 1, F + 13 - aq, z, v(Blocks.IRON_BLOCK)); return; }                    // 登機梯
            if (ap <= 9 && aq > 6 && aq <= 28 - ap / 2) { if (Math.abs(p - aq / 3) < 6) w.fill(x, F + 5, F + 6, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (aq == 15 && ap < 5) w.fill(x, F + 2, F + 4, z, v(Blocks.IRON_BLOCK)); return; } if (ap > 48 || aq > 6) return; double t = p < -36 ? (48 + p) / 12.0 : p > 30 ? (48 - p) / 18.0 : 1; double R = 6 * Math.sqrt(Math.max(0, t)); if (aq > R) return; int up = (int) Math.sqrt(R * R - q * q), lo = F + 9 - up, hi = F + 9 + up; w.fill(x, lo, hi, z, WHITE); boolean cab = ap < 30 && aq < 5; if (cab) { w.fill(x, F + 7, F + 12, z, AIR); w.set(x, F + 6, z, m("plane_floor")); if (aq > 0 && fm(p, 4) == 0) w.set(x, F + 7, z, seat("seat_blue", S)); if (aq == 0 && fm(p, 12) == 0) { w.set(x, F + 13, z, LAMP); w.set(x, F + 10, z, glow(9)); } } else if (aq == 5 && ap < 30) { w.fill(x, F + 6, F + 12, z, v(Blocks.LIGHT_BLUE_CONCRETE)); if (fm(p, 4) == 1) w.set(x, F + 9, z, GLASS); if (p >= -20 && p <= -19) w.fill(x, F + 7, F + 10, z, AIR); } if (p > 34 && q == 0) w.fill(x, hi, F + 12 + (p - 34) * 2, z, v(Blocks.BLUE_CONCRETE)); if (aq == 6 && p >= -20 && p <= -19) w.fill(x, F + 7, F + 10, z, AIR); if (ap == 20 && aq == 1) w.fill(x, F + 1, lo, z, v(Blocks.IRON_BLOCK));
        }
    }

    private TwoHundreds1() {}
}
