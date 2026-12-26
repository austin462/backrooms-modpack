package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 317–327（318、319、324 沒有頁面）。 */
final class ThreeHundreds2 {
    /** 霓虹沙壺球：黑色的設施，藍色的霓虹邊。窗外那個巨大的遊戲盤還在等人出手。 */
    static final class L317 extends Kit4 {
        static final int P = 224;
        L317() { super("level_317"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 30, F + 1, fd(z, P) * P + 60); }

        static boolean rim(int p, int q, int sx, int sz) { return (p == 0 || p == sx - 1) || (q == 0 || q == sz - 1); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), H = 9; BlockState blue = m("neon_edge"), blk = m("black_plaster"); w.fill(x, F - 6, F + 90, z, blk);
            if (a >= 60 && a < 164 && b >= 20 && b < 180) {                              // 遊戲盤：13 × 8 格，每格 8 × 16
                int p = a - 60, q = b - 20, gx = fd(p - 4, 12), gz = fd(q - 2, 12); w.fill(x, F - 5, F + 80, z, AIR); boolean on = p >= 4 && p < 100 && q >= 2 && q < 158; if (!on) { if (rim(p, q, 104, 160)) w.fill(x, F - 5, F + 80, z, fm(p + q, 13) == 0 ? blue : blk); return; }
                boolean line = fm(p - 4, 12) == 0 || fm(q - 2, 12) == 0; w.set(x, F - 6, z, line ? blue : blk); double t = u(seed ^ fd(x, P) * 31L ^ fd(z, P), gx, gz, 5201); int i = fm(p - 4, 12), j = fm(q - 2, 12);
                if (gz > 1 && t < 0.42 && i > 0 && j > 0) { int hh = t < 0.1 ? 22 : 11; boolean e = i == 1 || j == 1 || i == 11 || j == 11; BlockState c = m(t < 0.21 ? "neon_pink" : "neon_green"); boolean ed = (i == 1 || i == 11) && (j == 1 || j == 11); for (int y = 0; y <= hh; y++) if (e || y == hh) w.set(x, F - 5 + y, z, ed || (y % 11 == 0) && e ? c : blk); }
                if (gz == 0 && gx == 4 && Math.hypot(i - 6, j - 6) < 4.5) w.fill(x, F - 5, F - 3, z, blue); return; }
            boolean ctl = a >= 90 && a < 134 && b > 180 && b < 200;                       // 控制室
            if (ctl || a > 96 && a < 128 && b == 180) { int p = a - 90, q = b - 181; w.set(x, F, z, fm(p, 8) == 0 || fm(q, 6) == 5 ? blue : blk); w.fill(x, F + 1, F + H, z, AIR); if (b == 180) { w.fill(x, F + 1, F + H, z, fm(a, 10) == 0 ? blue : GLASS); return; } if (p == 0 || p == 43 || q == 18) { w.fill(x, F + 1, F + H, z, fm(p + q, 9) == 0 ? blue : blk); if (q == 18 && p > 19 && p < 24) w.fill(x, F + 1, F + 4, z, AIR); return; } if (q == 3 && p > 12 && p < 32) { w.set(x, F + 1, z, m("station_console")); if (p == 22) w.set(x, F + 2, z, m("neon_dpad")); } if (q == 5 && fm(p, 6) == 4) w.set(x, F + 1, z, seat("seat_blue", N)); if (fm(p, 11) == 5 && fm(q, 8) == 4) w.set(x, F + H + 1, z, SEA); return; }
            // 其餘：走廊網格、大廳、員工餐廳、洗手間
            int g = 40, i = fm(a, g), j = fm(b, g), sx = fd(a, g), sz = fd(b, g); boolean lobby = a < 60 && b >= 40 && b < 80, hallx = i < 6, hallz = j < 6; int hh = lobby ? 16 : 6;
            if (b > 179 && a > 88 && a < 136 && b < 201 || a > 58 && a < 166 && b > 18 && b < 182) return; if (a > 109 && a < 114 && b >= 200 && b < 206) { w.fill(x, F + 1, F + 5, z, AIR); return; }
            if (lobby) { w.set(x, F, z, fm(a, 10) == 0 || fm(b, 10) == 0 ? blue : m("iris_black")); w.fill(x, F + 1, F + hh, z, AIR); if (a == 59 || b == 79) { w.fill(x, F + 1, F + hh, z, fm(a + b, 9) == 0 ? blue : blk); if (b == 79 && (a == 20 || a == 40)) exit(w, x, F + 1, z, "elevator"); return; } if (a > 36 && a < 54 && fm(a, 6) < 2 && fm(b, 9) == 3) w.set(x, F + 1, z, m("table_white")); else if (a > 36 && a < 54 && fm(a, 6) < 2 && fm(b, 9) == 4) w.set(x, F + 1, z, seat("seat_black", N)); if (b == 76 && a > 44 && a < 56) { w.set(x, F + 1, z, WHITE); if (a == 48) w.set(x, F + 2, z, v(Blocks.CAULDRON)); if (a == 52) w.fill(x, F + 1, F + 2, z, m("vending_machine_old")); } if (fm(a, 12) == 6 && fm(b, 12) == 6) w.set(x, F + hh + 1, z, SEA); if (fm(a, 12) == 6 && fm(b, 12) == 6) w.set(x, F + 6, z, glow(11)); return; }
            boolean open = hallx || hallz; boolean wc = sx == 4 && sz == 1 || sx == 0 && sz == 3; if (!open && !(i > 6 && i < 26 && j > 6 && j < 22)) return; w.set(x, F, z, open ? (hallx ? i == 0 || i == 5 : j == 0 || j == 5) ? blue : m("iris_black") : wc ? v(Blocks.WHITE_GLAZED_TERRACOTTA) : m("iris_black")); w.fill(x, F + 1, F + hh, z, AIR);
            if (open) { if ((hallx ? fm(b, 12) == 6 && i == 3 : fm(a, 12) == 6 && j == 3)) w.set(x, F + hh + 1, z, SEA); return; }
            if (j == 7 && i == 14) return; if (i == 7 || j == 7 || i == 25 || j == 21) { w.fill(x, F + 1, F + hh, z, i == 7 || i == 25 ? fm(j, 7) == 0 ? blue : blk : fm(i, 9) == 0 ? blue : blk); if (j == 7 && (i == 14 || i == 15)) w.fill(x, F + 1, F + 3, z, AIR); if (wc && j == 21 && fm(i, 3) == 1) { w.set(x, F + 2, z, i == 13 ? m("pentagram_mirror") : m("washroom_mirror")); } return; } if (wc && j == 20) w.set(x, F + 1, z, QUARTZ); if (!wc && fm(i, 5) == 1 && j > 10 && j < 19) w.fill(x, F + 1, F + 3, z, m(u(seed, x, z, 5202) < 0.3 ? "server_rack_off" : "server_rack")); if (i == 16 && j == 14) w.set(x, F + hh + 1, z, SEA); if (i == 16 && j == 7) w.fill(x, F + 1, F + 2, z, AIR);
        }
    }

    /** 娛樂天地：海灘上的老遊樂園。大門的字還亮著，纜椅還掛著，雲霄飛車從最高點斷成兩截。 */
    static final class L320 extends Kit4 {
        static final int P = 420;
        L320() { super("level_320"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 200, F + 5, fd(z, P) * P + 60); }

        /** 雲霄飛車的軌道高度（t = 0..1 繞一圈）；最高的地方是斷的。 */
        static double track(double t) { return 10 + 26 * Math.pow(Math.sin(t * Math.PI * 3), 2) + 10 * Math.sin(t * Math.PI); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), p = a - 100, q = b - 90; boolean park = p >= 0 && p < 200 && q >= 0 && q < 200; int g = F + 4 + (park || b < 100 && a > 60 && a < 330 ? 0 : (int) (nn(seed, x, z, 26, 5211) * 5)) - (b > 330 ? Math.min(9, (b - 330) / 3) : 0);
            terr(w, x, z, g, park && (Math.abs(p - 100) < 6 || Math.abs(q - 90) < 5) ? m("rink_wood") : SAND, SAND); if (g < F + 2) w.fill(x, g + 1, F + 2, z, WATER); if (b > 412) w.fill(x, Math.min(g, F + 2) + 1, F + 2, z, WATER);
            int lift = fm(b, 40) - 20, la = a - 340;                                       // 沙灘上一整排的纜椅塔
            if (Math.abs(la) <= 6 && b < 330) { if (la == 0 && Math.abs(lift) < 1) w.fill(x, g + 1, F + 26, z, v(Blocks.RED_CONCRETE)); if (lift == 0) w.set(x, F + 26, z, v(Blocks.RED_CONCRETE)); if (Math.abs(la) == 5) { w.set(x, F + 25, z, v(Blocks.IRON_BLOCK)); if (fm(b, 13) == 4) { w.fill(x, F + 17, F + 24, z, CHAIN); w.set(x, F + 16, z, seat(fm(b, 2) == 0 ? "seat_blue" : "seat_red", la < 0 ? N : S)); } } return; }
            if (!park) { if (b < 88 && b > 20 && (a == 194 || a == 206) && fm(b, 15) == 0) { w.fill(x + 0, g + 1, g + 5, z, m("rail_iron")); w.set(x, g + 6, z, v(Blocks.OCHRE_FROGLIGHT)); } if (palm(w, x, z, 27, 0.28, seed, 5212, (s, t) -> { int i = fm(s, P), j = fm(t, P); return i > 80 && i < 350 || j > 320 ? -1 : F + 4 + (int) (nn(seed, s, t, 26, 5211) * 5); })) return; return; }
            // 大門
            if (q < 4) { int d = p - 100, ad = Math.abs(d), arch = round(d, 24, 12); if (q == 0 && ad >= 26) { w.fill(x, g + 1, g + 5, z, fm(p, 6) == 0 ? v(Blocks.RED_CONCRETE) : WHITE); return; } if (ad >= 24 && ad < 28) { w.fill(x, g + 1, g + 34, z, fm(p + q, 2) == 0 ? v(Blocks.RED_CONCRETE) : WHITE); return; } if (arch >= 0 && ad < 24) { w.fill(x, g + arch - 3, g + arch, z, v(Blocks.RED_CONCRETE)); if (q == 1) for (int y = 0; y < 5; y++) if (text("FUNLAND", 13 - d, y)) { w.set(x, g + 28 - y, z, v(Blocks.OCHRE_FROGLIGHT)); } if (q == 2 && ad < 16) w.fill(x, g + 23, g + 29, z, BLACK); } return; }
            if (p > 108 && p < 114 && q > 5 && q < 11) { boolean e = p == 109 || p == 113 || q == 6 || q == 10; w.fill(x, g + 1, g + 4, z, e ? fm(p, 2) == 0 ? v(Blocks.YELLOW_CONCRETE) : v(Blocks.RED_CONCRETE) : AIR); if (q == 6 && p == 111) w.fill(x, g + 2, g + 3, z, AIR); w.set(x, g + 5, z, v(Blocks.RED_WOOL)); return; }
            double dw = Math.hypot(p - 45, 0); int fz = q - 60;                            // 摩天輪
            if (Math.abs(fz) <= 3 && p >= 8 && p <= 82) { int cy = g + 42; if (Math.abs(fz) == 3 && Math.abs(Math.abs(p - 45) - 0) < 20) for (int y = g + 1; y <= cy; y++) if (Math.abs(Math.abs(p - 45) - (cy - y) * 0.42) < 1) w.set(x, y, z, m("rail_iron")); if (Math.abs(fz) == 2) for (int y = g + 4; y < cy + 38; y++) { double d = Math.hypot(p - 45, y - cy), an = Math.atan2(y - cy, p - 45); if (d > 34.6 && d < 36.2 || d < 34 && Math.abs(Math.sin(an * 6)) * d < 0.8 || d < 3) w.set(x, y, z, d > 34 && fm(y + p, 4) == 0 ? v(Blocks.OCHRE_FROGLIGHT) : d < 3 ? v(Blocks.RED_CONCRETE) : WHITE); } else if (Math.abs(fz) < 2) for (int k = 0; k < 12; k++) { double an = k * Math.PI / 6 + 0.26; int ux = 45 + (int) Math.round(Math.cos(an) * 35), uy = cy + (int) Math.round(Math.sin(an) * 35); if (Math.abs(p - ux) <= 1) { w.set(x, uy, z, fm(k, 3) == 0 ? v(Blocks.RED_CONCRETE) : fm(k, 3) == 1 ? v(Blocks.YELLOW_CONCRETE) : v(Blocks.LIGHT_BLUE_CONCRETE)); w.set(x, uy - 3, z, v(Blocks.WHITE_CONCRETE)); if (p == ux && fz == 0) w.set(x, uy - 2, z, seat("seat_red", EAST)); } } if (dw < 1 && fz == 0) w.fill(x, cy - 1, cy + 1, z, v(Blocks.IRON_BLOCK)); return; }
            double cx = 150, cz = 130, d = Math.hypot(p - cx, (q - cz) * 0.8), t = (Math.atan2(q - cz, p - cx) + Math.PI) / (2 * Math.PI);       // Bone 先生的狂野之旅
            if (d > 34 && d < 40) { int y = g + (int) track(t); boolean gone = t > 0.44 && t < 0.56; if (!gone) { if (d > 35 && d < 39) w.set(x, y, z, fm((int) (t * 220), 3) == 0 ? m("rotten_planks") : d < 36 || d > 38 ? m("corrugated_rust") : AIR); if ((d < 35.5 || d > 38.5) && fm((int) (t * 220), 7) == 0) w.fill(x, g + 1, y - 1, z, WHITE); } else if (u(seed, x, z, 5213) < 0.25) w.fill(x, g + 1, g + 1 + ri(seed, x, z, 5214, 4), z, u(seed, x, z, 5215) < 0.5 ? m("corrugated_rust") : m("rotten_planks")); return; }
            int s1 = p - 142, s2 = q - 86; if (s2 >= 0 && s2 < 3 && s1 >= 0 && s1 < 17) { for (int y = 0; y < 15; y++) { double e = Math.hypot(s1 - 8, (y - 7) * 1.05); boolean eye = Math.hypot(Math.abs(s1 - 8) - 3, y - 8) < 2, jaw = y < 3 && Math.abs(s1 - 8) < 6, hat = false; if (e < 8 && !eye || jaw && fm(s1, 2) == 0) w.set(x, g + 1 + y, z, v(Blocks.BONE_BLOCK)); if (eye && s2 == 1) w.set(x, g + 1 + y, z, v(Blocks.RED_CONCRETE)); } if (Math.abs(s1 - 8) < 8) w.set(x, g + 15, z, BLACK); if (Math.abs(s1 - 8) < 5) w.fill(x, g + 16, g + 23, z, BLACK); return; }
            if (Math.abs(q - 90) >= 5 && Math.abs(q - 90) <= 10 && p > 8 && p < 192 && Math.abs(p - 100) > 8) { int k = fm(p, 14), c = fm(fd(p, 14), 4); if (k > 1 && k < 11) { boolean bk = Math.abs(q - 90) == 10; w.set(x, g + 5, z, fm(p, 2) == 0 ? WHITE : v(new Block[]{Blocks.RED_WOOL, Blocks.BLUE_WOOL, Blocks.YELLOW_WOOL, Blocks.GREEN_WOOL}[c])); if (bk || k == 2 || k == 10) w.fill(x, g + 1, g + 4, z, bk ? v(Blocks.BIRCH_PLANKS) : v(Blocks.BIRCH_FENCE)); else if (Math.abs(q - 90) == 6) w.set(x, g + 1, z, v(Blocks.BIRCH_PLANKS)); else if (Math.abs(q - 90) == 9) w.fill(x, g + 1, g + 1 + fm(k, 3), z, dye(seed, x, z, 5216, Blocks.PINK_WOOL, Blocks.LIME_WOOL, Blocks.CYAN_WOOL, Blocks.ORANGE_WOOL)); if (k == 6 && Math.abs(q - 90) == 8) w.set(x, g + 4, z, HUNG); return; } }
            if (Math.abs(p - 100) == 7 && fm(q, 16) == 8) { w.fill(x, g + 1, g + 5, z, m("rail_iron")); w.set(x, g + 6, z, v(Blocks.OCHRE_FROGLIGHT)); } if (p == 60 && q == 130) w.chest(x, g + 1, z, S, h(seed, x, z, 5217)); if (u(seed, x, z, 5218) < 0.004) w.set(x, g + 1, z, m("spilled_popcorn"));
        }
    }

    /** 無垠藝術工作室：一排一排彩色的走廊，畫室、臥室、廁所。牆上貼的全是三〇年代的卡通。 */
    static final class L321 extends Kit4 {
        static final int C = 28;
        static final Block[][] COL = {{Blocks.RED_CONCRETE, Blocks.WHITE_CONCRETE}, {Blocks.LIGHT_BLUE_CONCRETE, Blocks.YELLOW_CONCRETE}, {Blocks.YELLOW_CONCRETE, Blocks.RED_CONCRETE}, {Blocks.BLUE_CONCRETE, Blocks.WHITE_CONCRETE}};
        L321() { super("level_321"); }
        static int bend(int t) { return (int) Math.round(Math.sin(t / 19.0) * 4); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sz = fd(z, C) * C + 14; return at(fd(x, C) * C + 3 + bend(sz), F + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x - bend(z), C), b = fm(z, C), cx = fd(x - bend(z), C), cz = fd(z, C), H = 6; Block[] c = COL[fm(cx * 3 + cz, 4)]; boolean cor = a < 6 || b < 5; w.fill(x, F - 3, F - 1, z, STONE); w.fill(x, F + H + 1, F + H + 3, z, STONE); w.set(x, F + H + 1, z, m("clean_ceiling"));
            if (cor) { boolean st = fm(a < 6 ? z : x, 4) < 2; w.set(x, F, z, fm(x + z, 2) == 0 ? v(c[0]) : v(c[1])); if (a == 3 && fm(b, 6) == 2 || b == 2 && fm(a, 6) == 3) { w.set(x, F + H + 1, z, LAMP); w.set(x, F + 4, z, glow(14)); } if (a < 6 && b >= 5 && (a == 0 || a == 5) || a >= 6 && (b == 0 || b == 4)) { int o = a < 6 ? b : a; w.fill(x, F + 1, F + H, z, st ? v(c[0]) : v(c[1])); w.set(x, F + 1, z, v(Blocks.BLACK_CONCRETE)); if (o == 14 || o == 15) w.fill(x, F + 1, F + 3, z, AIR); else if (fm(o, 6) == 3) w.set(x, F + 3, z, m("toon_poster_" + ri(seed, x, z, 5221, 3))); if (o == 22 && u(seed, cx, cz, 5222) < 0.12) exit(w, x, F + 1, z, "wooden"); } return; }
            int p = a - 6, q = b - 5, W = C - 6, D = C - 5, kind = ri(seed, cx, cz, 5223, 5); w.set(x, F, z, kind == 2 ? v(Blocks.OAK_PLANKS) : kind == 3 ? m("bath_tile") : m("stage_floor")); if (p == 11 && q == 11) { w.set(x, F + H + 1, z, LAMP); } if (p == 11 && q == 11 || p == 4 && q == 4) w.set(x, F + 5, z, glow(12));
            if (q == 11 && p != 10 && p != 11 && kind >= 2) { w.fill(x, F + 1, F + H, z, v(c[1])); return; }
            switch (kind) {
                case 0, 1 -> { if (fm(p, 6) == 3 && fm(q, 6) == 3) w.set(x, F + 1, z, m("anim_desk")); if (fm(p, 6) == 3 && fm(q, 6) == 4) w.set(x, F + 1, z, seat("seat_wood", N)); if (p == W - 2 && fm(q, 6) == 1) w.set(x, F + 1, z, m("art_easel")); if (p == 1 && q > 4 && q < 18) w.fill(x, F + 1, F + 4, z, q == 8 || q == 14 ? v(Blocks.BOOKSHELF) : v(Blocks.STRIPPED_OAK_LOG)); if (kind == 1 && Math.hypot(p - 16, q - 16) < 2) w.fill(x, F + 1, F + 2 + ri(seed, x, z, 5224, 2), z, WHITE); }
                case 2 -> { int k = fm(p, 7); if (q > 11 && k == 0 || k == 0 && q < 11) w.fill(x, F + 1, F + H, z, q == 9 || q == 13 ? AIR : v(c[0])); else if ((q == 1 || q == 2) && k == 2) w.set(x, F + 1, z, bed(Blocks.RED_BED, N, q == 1)); else if (q == D - 2 && k == 4) w.set(x, F + 1, z, m("sage_cabinet")); }
                case 3 -> { if (q == 1 && fm(p, 3) == 1) { w.set(x, F + 1, z, QUARTZ); w.set(x, F + 2, z, m("washroom_mirror")); } if (q > 14 && fm(p, 3) == 0) w.fill(x, F + 1, F + 3, z, v(c[0])); else if (q == D - 2) w.set(x, F + 1, z, v(Blocks.CAULDRON)); }
                default -> { if (q < 11) furnish(w, x, z, p, q, 10, 9, F, "kitchen", h(seed, cx, cz, 5225)); if (p == 20 && q == 18) w.chest(x, F + 1, z, WEST, h(seed, x, z, 5226)); if (q > 12 && fm(p, 5) == 2 && fm(q, 4) == 3) w.set(x, F + 1, z, m("art_easel")); }
            }
        }
    }

    /** 不可辨認的圖案：十三公尺半高的故障牆。盯著看會癲癇，摸到綠色會離開。 */
    static final class L322 extends Kit4 {
        static final int C = 7;
        L322() { super("level_322"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, 28) * 28 + 4, F + 1, fd(z, 28) * 28 + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int H = 13; w.fill(x, F - 3, F - 1, z, BLACK); w.set(x, F, z, v(Blocks.POLISHED_BLACKSTONE)); w.set(x, F + H + 1, z, BLACK); int i = fm(x, 28) - 4, j = fm(z, 28) - 4;
            int bx = fd(x, C), bz = fd(z, C), a = fm(x, C), b = fm(z, C); boolean wall = a < 2 && b < 2 || a < 2 && u(seed, bx, bz, 5231) < 0.46 && !(u(seed, bx, bz, 5232) < 0.25 && b == 4) || b < 2 && u(seed, bx, bz, 5233) < 0.46; if (Math.abs(i) < 3 && Math.abs(j) < 3) wall = false;
            if (wall) { for (int y = 1; y <= H; y++) { double t = u(seed, x * 7L + y, z * 13L + y / 2, 5234), k = nn(seed, x + y * 3, z - y * 2, 5, 5235); w.set(x, F + y, z, m(k > 0.6 ? "led_blue" : k > 0.5 ? "led_pink" : t < 0.08 ? "led_green" : t < 0.4 ? "led_white" : "led_dark")); } }
            else if (fm(x, 5) == 2 && fm(z, 5) == 2) w.set(x, F + 6, z, glow(5));
        }
    }

    /** 島嶼使用政策：熱帶的海、上百座玄武岩島。其中一座蓋了工廠，水是綠的。 */
    static final class L323 extends Kit4 {
        static final int C = 190, SEAL = 58;
        L323() { super("level_323"); }
        static int[] isle(long s, int cx, int cz) { return new int[]{cx * C + 70 + ri(s, cx, cz, 5241, 50), cz * C + 70 + ri(s, cx, cz, 5242, 50), 34 + ri(s, cx, cz, 5243, 24), fm(cx + cz * 3, 7) == 0 ? 1 : fm(cx * 2 + cz, 7) == 3 ? 2 : 0}; }
        static int ground(long s, int x, int z) { int best = 26 + (int) (nn(s, x, z, 60, 5244) * 12); for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { int[] c = isle(s, fd(x, C) + i, fd(z, C) + j); double d = Math.hypot(x - c[0], z - c[1]) / (c[2] * (0.75 + nn(s, x, z, 18, 5245) * 0.6)); if (d < 1.7) { int y = c[3] > 0 ? d < 0.85 ? SEAL + 3 : SEAL + 3 - (int) ((d - 0.85) * 34) : (int) (SEAL + 4 - (d - 0.75) * 24 + (d < 0.75 ? Math.pow(0.75 - d, 1.1) * 58 : 0)); best = Math.max(best, y); } } return best; }
        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, C), cz = fd(z, C); for (int t = 0; t < 8; t++) { int[] c = isle(seed, cx + t, cz); if (c[3] == 0) { for (int k = 5; k < 60; k++) { int y = ground(seed, c[0] + k, c[1]); if (y <= SEAL + 4 && y > SEAL) return at(c[0] + k, y + 1, c[1]); } } } return at(x, SEAL + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), cx = fd(x, C), cz = fd(z, C); int[] c = isle(seed, cx, cz); int p = x - c[0], q = z - c[1]; double d = Math.hypot(p, q); boolean fac = c[3] == 1, res = c[3] == 2; BlockState top = g <= SEAL + 2 ? SAND : fac && d < 40 ? CONC : g > SEAL + 14 && nn(seed, x, z, 5, 5246) > 0.5 ? v(Blocks.BASALT) : GRASS; terr(w, x, z, g, g < SEAL - 8 ? v(Blocks.BASALT) : top, g > SEAL + 6 ? v(Blocks.SMOOTH_BASALT) : SAND);
            if (g < SEAL) { w.fill(x, g + 1, SEAL, z, WATER); if (fac && d < 62 && u(seed, x, z, 5247) < 0.6) w.set(x, SEAL, z, m("green_slick")); if (Math.abs(p) < 2 && q > 0 && q < c[2] + 26 && c[3] > 0) { w.set(x, SEAL + 1, z, PLANK); if (fm(q, 6) == 0 && Math.abs(p) == 1) w.fill(x, g + 1, SEAL, z, v(Blocks.SPRUCE_LOG)); } return; }
            if (fac) { int i = p + 16, j = q + 14; if (i >= 0 && j >= 0 && i < 32 && j < 22) { boolean e = i == 0 || j == 0 || i == 31 || j == 21; int saw = SEAL + 14 + fm(i, 8) / 2; w.set(x, SEAL + 3, z, m("warehouse_concrete")); w.fill(x, SEAL + 4, saw, z, e ? fm(i + j, 8) == 3 ? GLASS : m("corrugated_rust") : AIR); w.set(x, saw + 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (e && j == 21 && i > 13 && i < 18) w.fill(x, SEAL + 4, SEAL + 8, z, AIR); if (!e && fm(i, 8) == 4 && j > 3 && j < 17) w.fill(x, SEAL + 4, SEAL + 6 + fm(j, 3), z, m(fm(j, 4) == 0 ? "gauge_panel" : "industrial_panel")); if (fm(i, 8) == 1 && fm(j, 8) == 4) w.set(x, saw, z, LAMP); if (i == 8 && j == 18) w.chest(x, SEAL + 4, z, S, h(seed, x, z, 5248)); return; } if (Math.hypot(p + 10, q + 19) < 2.6 || Math.hypot(p - 8, q + 19) < 2.6) w.fill(x, SEAL + 4, SEAL + 40, z, m("grimy_brick")); return; }
            if (res) { int i = fm(p + 7, 15), j = fm(q + 7, 15); if (d < c[2] * 0.7 && Math.abs(p) > 3 && i > 2 && i < 12 && j > 2 && j < 12) { int k = i - 3, l = j - 3; boolean e = k == 0 || l == 0 || k == 8 || l == 8; int y = SEAL + 3; w.set(x, y, z, v(Blocks.JUNGLE_PLANKS)); int up = 4 - Math.max(Math.abs(k - 4), Math.abs(l - 4)); w.fill(x, y + 5 + up, y + 6 + up, z, v(Blocks.HAY_BLOCK)); if (e) { w.fill(x, y + 1, y + 4, z, v(Blocks.STRIPPED_BAMBOO_BLOCK)); if (l == 8 && k == 4) w.fill(x, y + 1, y + 2, z, AIR); else if ((k == 4 || l == 4)) w.set(x, y + 2, z, PANE); } else { if (k == 1 && l < 3) w.set(x, y + 1, z, l == 0 ? AIR : bed(Blocks.CYAN_BED, N, l == 1)); if (k == 4 && l == 4) w.set(x, y + 5, z, HUNG); if (k == 7 && l == 1) w.set(x, y + 1, z, v(Blocks.BARREL)); } return; } if (Math.abs(p) < 2) w.set(x, g, z, PLANK); }
            if (d < c[2] * 1.3 && palm(w, x, z, 10, res ? 0.3 : 0.6, seed, 5249, (s, t) -> { int y = ground(seed, s, t); return y <= SEAL || y > SEAL + 18 || res && fm(s - c[0] + 7, 15) > 1 && fm(s - c[0] + 7, 15) < 13 ? -1 : y; })) return; if (top == GRASS && u(seed, x, z, 5250) < 0.3) w.set(x, g + 1, z, v(Blocks.FERN)); else if (top == SAND && u(seed, x, z, 5251) < 0.006) w.set(x, g + 1, z, m("coconut")); if (u(seed, x, z, 5252) < 0.0002) w.chest(x, g + 1, z, S, h(seed, x, z, 5253));
        }
    }

    /** 繁榮城：一整座城都包在竹棚和綠網裡。施工一直沒有停，也一直沒有人。 */
    static final class L325 extends Kit4 {
        static final int C = 52, R = 14;
        L325() { super("level_325"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 7, F + 1, fd(z, C) * C + 30); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); w.set(x, 0, z, BEDROCK); w.fill(x, F - 12, F - 1, z, STONE); boolean road = a < R || b < R;
            if (road) { int o = a < R && b < R ? 7 : a < R ? a : b, t = a < R ? z : x; w.set(x, F, z, o < 2 || o > 11 ? m("sidewalk") : o == 7 && fm(t, 6) < 3 && !(a < R && b < R) ? v(Blocks.YELLOW_CONCRETE) : m("asphalt")); if (o == 1 && fm(t, 26) == 20 && !(a < R && b < R)) { w.fill(x, F + 1, F + 6, z, m("rail_iron")); w.set(x, F + 7, z, m("flickering_light")); }
                int s = fm(b, C), k = ri(seed, cx, cz, 5261, 5); if (a >= 9 && a < 12 && b > 20 && b < 32 && k < 3) { int i = a - 9, j = b - 21; if (k == 0) { if (j < 7) { w.fill(x, F + 1, F + 3, z, j == 6 ? m("icecream_truck") : i == 1 && j > 0 ? m("icecream_truck") : WHITE); w.set(x, F + 4, z, v(Blocks.PINK_CONCRETE)); if (i != 1 && (j == 1 || j == 5)) w.set(x, F + 1, z, BLACK); if (i == 1 && j == 3) w.set(x, F + 5, z, v(Blocks.OCHRE_FROGLIGHT)); } } else if (j < 5) car(w, x, F + 1, z, i, j, v(k == 1 ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE), false, true, seed); if (k != 0 && j == 2) w.set(x, F + 2, z, m("car_cabin")); } return; }
            int p = a - R, q = b - R, S = C - R, m0 = 2; int H = 60 + ri(seed, cx, cz, 5262, 130); BlockState net = v(new Block[]{Blocks.GREEN_STAINED_GLASS, Blocks.LIME_STAINED_GLASS, Blocks.PINK_STAINED_GLASS, Blocks.GREEN_STAINED_GLASS}[ri(seed, cx, cz, 5263, 4)]); int ed = Math.min(Math.min(p, S - 1 - p), Math.min(q, S - 1 - q)); int o = p == 0 || p == S - 1 ? q : p; w.set(x, F, z, CONC);
            if (ed == 0) { for (int y = 1; y < H + 4; y++) { boolean pole = fm(o, 4) == 0, bar = fm(y, 4) == 0; if (pole || bar) w.set(x, F + y, z, v(Blocks.BAMBOO_BLOCK)); else if (y > 6 && nn(seed, o * 3 + cx * 91, y + cz * 57, 9, 5264) > 0.32) w.set(x, F + y, z, net); } if (Math.abs(o - S / 2) < 2) w.fill(x, F + 1, F + 3, z, AIR); return; }
            if (ed == 1) { for (int y = 8; y < H; y += 8) if (u(seed, x, z * 3L + y, 5265) < 0.85) w.set(x, F + y, z, v(Blocks.BAMBOO_MOSAIC)); return; }
            int i = p - 2, j = q - 2, W = S - 4; tower(w, x, z, i, j, W, W, F, H / 5, 5, v(new Block[]{Blocks.LIGHT_GRAY_CONCRETE, Blocks.WHITE_TERRACOTTA, Blocks.GRAY_CONCRETE}[ri(seed, cx, cz, 5266, 3)]), CONC, v(Blocks.GRAY_STAINED_GLASS)); if (Math.abs(i - W / 2) < 2 && (j == 0 || j == W - 1)) w.fill(x, F + 1, F + 3, z, AIR);
            if (H > 170 && ed > 12 && ed < 16) w.set(x, F + H / 5 * 5 + 1, z, v(Blocks.LIGHT_BLUE_CONCRETE)); if (i == 8 && j == 8) w.fill(x, F + 1, F + H, z, CONC); if (fm(i, 11) == 5 && fm(j, 11) == 5) for (int y = 0; y < H / 5; y++) if (u(seed, x + y * 17L, z, 5267) < (y == 0 ? 1 : 0.12)) w.set(x, F + y * 5 + 4, z, y == 0 ? LAMP : m("dim_bulb"));
            if (i >= 14 && i < 18 && j >= 20 && j < 31) { int t = j - 20; if (t < 9) { w.fill(x, F - t, F, z, AIR); w.set(x, F - 1 - t, z, step(Blocks.STONE_BRICK_STAIRS, N, false)); } else { w.fill(x, F - 9, F - 6, z, t == 10 ? CONC : AIR); w.set(x, F - 10, z, CONC); if (t == 10 && i == 15) exit(w, x, F - 9, z, "metal"); } if (t == 9 && i == 15) w.set(x, F - 7, z, glow(9)); } else if (i > 4 && i < 30 && fm(i, 7) == 3 && fm(j, 9) == 3) w.fill(x, F + 1, F + 1 + ri(seed, x, z, 5268, 3), z, pick(seed, x, z, 5269, Blocks.BRICKS, Blocks.BAMBOO_BLOCK, Blocks.LIGHT_GRAY_CONCRETE_POWDER)); if (i == 4 && j == 24) w.chest(x, F + 1, z, EAST, h(seed, x, z, 5270));
        }
    }

    /** 焦土前線：深綠色的老病房和設計圖。紙上全是同一座塔。 */
    static final class L326 extends Kit4 {
        static final int C = 34;
        L326() { super("level_326"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 3, F + 1, fd(z, C) * C + 20); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = a < 6 || b < 6 ? 7 : 11; boolean cor = a < 6 || b < 6, rot = nn(seed, x, z, 6, 5281) > 0.62; BlockState lo = v(Blocks.GREEN_CONCRETE), hi = rot ? m("rotten_plaster") : m("sage_wall"); w.fill(x, F - 3, F - 1, z, STONE); w.fill(x, F + H + 1, F + 14, z, mod(ModBlocks.WET_CONCRETE)); w.set(x, F, z, rot ? m("grimy_tile") : fm(x + z, 2) == 0 ? m("green_tile") : m("moldy_tile"));
            boolean wx = a == 6 && b >= 6 || a == C - 1 && b >= 6, wz = b == 6 && a >= 6 || b == C - 1 && a >= 6; if (wx || wz) { int o = wx ? b : a; w.fill(x, F + 1, F + 13, z, hi); w.fill(x, F + 1, F + 3, z, lo); w.set(x, F + 4, z, v(Blocks.DARK_OAK_PLANKS)); if (Math.abs(o - 20) < 2 || u(seed, x, z, 5282) < 0.02) w.fill(x, F + 1, F + 4, z, AIR); return; }
            if (cor) { if (fm(x + z, 17) == 4 && (a == 3 || b == 3)) { boolean on = u(seed, x, z, 5283) < 0.6; w.set(x, F + H + 1, z, on ? FLICKER : DEAD); w.set(x, F + 4, z, glow(on ? 12 : 7)); } if (u(seed, x, z, 5284) < 0.03) w.set(x, F + 1, z, m("scattered_paper")); if ((a == 5 || b == 5) && fm(a + b, 23) == 11) w.set(x, F + 1, z, m("gurney")); return; }
            int p = a - 7, q = b - 7, k = ri(seed, cx, cz, 5285, 4); if (fm(p, 12) == 6 && fm(q, 12) == 6) { hang(w, x, z, F + H, 4, BULB); w.set(x, F + 5, z, glow(11)); }
            switch (k) {
                case 0 -> { if (p > 1 && fm(q, 5) == 2 && (fm(p, 9) == 2)) w.set(x, F + 1, z, m("gurney")); if (fm(p, 9) == 5 && q > 2 && q < 22 && fm(q, 5) != 0) w.fill(x, F + 1, F + 3, z, v(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE)); }
                case 1 -> { if (p > 4 && p < 20 && (q == 8 || q == 16)) { w.set(x, F + 1, z, m("table_wood")); if (u(seed, x, z, 5286) < 0.5) w.set(x, F + 2, z, m("scattered_paper")); } if (q == 24) w.fill(x, F + 2, F + 4, z, m("blueprint")); if (p == 2 && fm(q, 4) == 1) w.fill(x, F + 1, F + 2, z, v(Blocks.LIGHT_GRAY_TERRACOTTA)); }
                case 2 -> { double d = Math.hypot(p - 12, q - 12); if (d < 4) { w.fill(x, F + 1, F + 8 - (int) d, z, d < 1.5 ? m("rail_iron") : u(seed, x, z, 5287) < 0.5 ? m("corrugated_rust") : AIR); } if (d > 8 && fm(p, 6) == 1 && fm(q, 6) == 1) w.fill(x, F + 1, F + 2, z, m("server_rack_off")); }
                default -> { if (fm(p, 8) == 3 && q > 3 && q < 21) { w.set(x, F + 1, z, m("lab_panel")); if (u(seed, x, z, 5288) < 0.35) w.set(x, F + 2, z, v(Blocks.BREWING_STAND)); } if (p == 21 && q == 4) w.chest(x, F + 1, z, S, h(seed, x, z, 5289)); }
            } if (u(seed, x, z, 5290) < 0.02) w.set(x, F + 1, z, m("scattered_paper"));
        }
    }

    /** 聯合行動：一棟沒有盡頭的房子的二樓。房間都很普通，監視器全是壞的，床底下特別深。 */
    static final class L327 extends Kit4 {
        static final int C = 26;
        L327() { super("level_327"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 2, F + 1, fd(z, C) * C + 13); }

        static void floor(Writer w, int x, int z, long seed, int Y, int lv) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), cw = lv == 0 ? 4 : 8, H = lv == 0 ? 4 : 6; BlockState wall = m("clean_plaster"); w.set(x, Y, z, WHITE); w.set(x, Y + H + 1, z, m("clean_ceiling")); boolean ca = a > 0 && a < cw, cb = b > 0 && b < cw;
            if (ca || cb) { if (fm(x, 9) == 2 && fm(z, 9) == 2) { w.set(x, Y + H + 1, z, m("pool_light")); w.set(x, Y + 3, z, glow(10)); } return; }
            boolean wa = a == 0 || a == cw || a == C - 1, wb = b == 0 || b == cw || b == C - 1; if (wa || wb) { w.fill(x, Y + 1, Y + H, z, wall); w.set(x, Y + 2, z, v(Blocks.QUARTZ_BRICKS)); int o = wa ? b : a; if (!(wa && wb)) { if (o == 13) w.fill(x, Y + 1, Y + 2, z, AIR); if (lv == 1 && fm(o, 5) < 3) w.fill(x, Y + 2, Y + 4, z, GLASS); if (o == 16 && lv == 0) w.set(x, Y + H, z, m("dead_camera")); } return; }
            int p = a - cw - 1, q = b - cw - 1, S = C - cw - 3, h1 = S / 2; int k = ri(seed, cx * 2 + (p > h1 ? 1 : 0), cz * 2 + (q > h1 ? 1 : 0), 5291 + lv, 4); if (p == h1 && q != 3 && q != S - 3 || q == h1 && p != 3 && p != S - 3) { w.fill(x, Y + 1, Y + H, z, wall); w.set(x, Y + 2, z, v(Blocks.QUARTZ_BRICKS)); return; } int i = p > h1 ? p - h1 - 1 : p, j = q > h1 ? q - h1 - 1 : q; w.set(x, Y, z, m("rink_wood"));
            if (k < 2) { if (i == 5 && (j == 0 || j == 1)) w.set(x, Y + 1, z, bed(k == 0 ? Blocks.WHITE_BED : Blocks.LIGHT_GRAY_BED, N, j == 0)); if (i == 6 && j <= 1) w.set(x, Y + 1, z, m("underbed")); if (i == 7 && j == 0) w.set(x, Y + 1, z, m("sage_cabinet")); if (i == 1 && j > 5) w.fill(x, Y + 1, Y + 2, z, v(Blocks.BIRCH_PLANKS)); } else furnish(w, x, z, i, j, Math.min(9, h1), Math.min(8, h1), Y, k == 2 ? "bath" : "office", h(seed, cx, cz, 5292)); if (i == 3 && j == 3) { w.set(x, Y + H + 1, z, m("pool_light")); w.set(x, Y + 3, z, glow(9)); } if (k == 0 && i == 7 && j == 6 && u(seed, cx, cz, 5293) < 0.4) w.chest(x, Y + 1, z, WEST, h(seed, x, z, 5294));
        }

        @Override public void column(Writer w, int x, int z, long seed) {
            for (int t = 0; t < 5; t++) floor(w, x, z, seed + t * 7, F + t * 8, t == 2 || t == 4 ? 1 : 0); w.fill(x, F - 3, F - 1, z, STONE); w.fill(x, F + 5, F + 7, z, m("clean_plaster")); w.set(x, F + 5, z, m("clean_ceiling"));
            int a = fm(x, C * 2) - C, b = fm(z, C * 2);                                   // 樓梯（每隔一間）
            for (int t = 0; t < 4; t++) { int Y = F + t * 8, k = b - (fm(t, 2) == 0 ? 9 : 30); if (a < 1 || a > 2 || k < 0 || k > 7) continue; w.set(x, Y + k + 1, z, step(Blocks.SMOOTH_QUARTZ_STAIRS, S, false)); if (k > 0) w.set(x, Y + k, z, WHITE); w.fill(x, Y + k + 2, Math.min(Y + k + 5, Y + 12), z, AIR); }
        }
    }
}
