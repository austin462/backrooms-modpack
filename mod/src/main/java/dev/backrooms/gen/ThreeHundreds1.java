package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 301–314（306 沒有頁面）。 */
final class ThreeHundreds1 {
    /** 希望之窗：被酸蝕穿的大廳，最裡面那間小房間的窗外是艾菲爾鐵塔。 */
    static final class L301 extends Kit4 {
        static final int C = 96;
        L301() { super("level_301"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 50, F + 1, fd(z, C) * C + 20); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), H = 34;
            BlockState wall = nn(seed, x, z, 6, 5001) > 0.6 ? m("soot") : mod(ModBlocks.WET_CONCRETE);
            w.fill(x, F - 4, F - 1, z, STONE);
            w.set(x, F, z, a < 28 ? BRICK : nn(seed, x, z, 9, 5002) > 0.62 ? m("tar") : m("charred_floor"));
            w.fill(x, F + H, F + H + 2, z, wall);
            // 左邊：調製室。右邊：窗戶間。中間：大廳
            if (a == 0 || b == 0) { int o = a == 0 ? b : a; w.fill(x, F + 1, F + H, z, wall); if (b == 0 && o > 40 && o < 62 || a == 0 && o > 8 && o < 14) w.fill(x, F + 1, F + (b == 0 ? 20 : 5), z, AIR); if (b == 0 && o == 70) exit(w, x, F + 1, z, "wooden"); return; }
            if (a == 28) { w.fill(x, F + 1, F + H, z, wall); if (Math.abs(b - 48) < 4) w.fill(x, F + 1, F + 8, z, AIR); return; }
            if (a < 28) { if (fm(b, 12) < 3 && a > 4 && a < 24 && fm(a, 7) < 5) { w.fill(x, F + 1, F + 2 + ri(seed, x, z, 5003, 4), z, m(u(seed, x, z, 5004) < 0.4 ? "gauge_panel" : u(seed, x, z, 5005) < 0.5 ? "server_rack_off" : "corrugated_rust")); } if (a == 14 && fm(b, 24) == 9) { hang(w, x, z, F + H - 1, 14, BULB); w.set(x, F + 7, z, glow(9)); } return; }
            int p = a - 82, q = b - 42;                                                   // 十平方公尺的小房間，兩公尺見方的窗
            if (p >= 0 && q >= 0 && p <= 6 && q <= 6) { boolean e = p == 0 || q == 0 || p == 6 || q == 6; w.fill(x, F + 1, F + 7, z, e ? BRICK : AIR); w.set(x, F, z, BRICK); w.set(x, F + 7, z, BRICK); if (p == 0 && q == 3) w.fill(x, F + 1, F + 2, z, AIR); if (p == 6 && (q == 3 || q == 4)) { w.set(x, F + 3, z, m(q == 3 ? "eiffel_0" : "eiffel_1")); w.set(x, F + 2, z, m(q == 3 ? "eiffel_2" : "eiffel_3")); } if (p == 4 && q == 3) w.set(x, F + 3, z, glow(8)); return; }
            if (p == -1 && q >= 0 && q <= 6) return;
            int i = fm(a - 28, 34) - 17, j = fm(b, 48) - 24; double d = Math.hypot(i, j);              // 掉在地上的水晶燈
            if (d < 7 && d > 4.6 || d < 6 && (i == 0 || j == 0)) w.fill(x, F + 1, F + 1 + ri(seed, x, z, 5006, 3), z, u(seed, x, z, 5007) < 0.6 ? IRON : m("mirror_shard"));
            if (d < 0.5) { w.fill(x, F + 12, F + H - 1, z, CHAIN); w.set(x, F + 3, z, m("dim_bulb")); }
            else if (nn(seed, x, z, 11, 5008) > 0.66 && u(seed, x, z, 5009) < 0.4) w.fill(x, F + 1, F + 1 + ri(seed, x, z, 5010, 2), z, u(seed, x, z, 5011) < 0.5 ? m("corrugated_rust") : m("rotten_planks"));
            if (fm(a, 24) == 4 && fm(b, 24) == 12) w.fill(x, F + 1, F + H, z, wall);
        }
    }

    /** 虛緲蔚觀：環形山裡的針葉林與溫泉湖。山頂通往另一座頂峰。 */
    static final class L302 extends Kit4 {
        static final int P = 860;
        L302() { super("level_302"); }
        static double rad(long s, int x, int z) { return Math.hypot(fm(x, P) - P / 2, fm(z, P) - P / 2) + (nn(s, x, z, 60, 5021) - 0.5) * 70; }
        static double lake(long s, int x, int z) { return Math.max(nn(s, x, z, 62, 5022) - 0.63, 0.22 - Math.hypot(fm(x, P) - P / 2, fm(z, P) - P / 2) / 500); }
        static int ground(long s, int x, int z) {
            double r = rad(s, x, z), k = lake(s, x, z); int y = F + 14 + (int) (nn(s, x, z, 38, 5023) * 5);
            if (r > 300) { double t = r - 300; return Math.min(214, y + (int) (Math.min(150, t * 1.15) * (0.55 + nn(s, x, z, 28, 5024) * 0.75))); }
            return k > 0 ? (int) Math.max(F - 10, F + 13 - k * 130) : y;
        }
        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, P) * P + P / 2, cz = fd(z, P) * P + P / 2; for (int t = 0; t < 200; t++) { int px = cx + 150 + t, pz = cz + fm(z, 80); if (ground(seed, px, pz) > F + 14) return at(px, ground(seed, px, pz) + 1, pz); } return null; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 13; double r = rad(seed, x, z); boolean mt = r > 300;
            terr(w, x, z, g, g > 150 ? SNOW : mt && nn(seed, x, z, 9, 5025) > 0.45 || g > 100 ? STONE : g < WL ? m("mucosa") : GRASS, g > 90 ? STONE : DIRT);
            if (g < WL) { w.set(x, g, z, u(seed, x, z, 5026) < 0.02 ? SEA : v(Blocks.CLAY)); w.fill(x, g + 1, WL, z, WATER); if (g > WL - 4 && u(seed, x, z, 5027) < 0.02) w.fill(x, WL + 1, WL + 3 + ri(seed, x, z, 5028, 12), z, m("geyser_steam")); return; }
            int a = fm(x, P) - P / 2, b = fm(z, P) - P / 2, k = Math.max(Math.abs(a), Math.abs(b));
            if (Math.abs(b) <= 3 && a > 300 && a < 372) {                                  // 山壁裡的隧道：左邊岩洞、盡頭一扇金屬門
                int y = F + 16; w.fill(x, y, y + 5, z, Math.abs(b) == 3 || a == 371 ? STONE : AIR); w.set(x, y, z, v(Blocks.COBBLED_DEEPSLATE)); if (Math.abs(b) < 3) { w.set(x, y + 5, z, STONE); if (a == 340 || a == 360) w.set(x, y + 4, z, HUNG); }
                if (a == 371 && b == 0) exit(w, x, y + 1, z, "elevator"); if (a > 350 && a < 354 && b == 3) w.fill(x, y + 1, y + 3, z, m("cave_mouth")); return; }
            if (mt && g > 120) return;
            if (Outdoor2.tree(w, x, z, g, 8, 13, 0.8, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 5031, (s, t) -> { int y = ground(seed, s, t); return y < WL || y > 118 || Math.abs(fm(t, P) - P / 2) < 6 && fm(s, P) - P / 2 > 290 ? -40 : y; })) return;
            if (u(seed, x, z, 5032) < 0.12) w.set(x, g + 1, z, v(Blocks.FERN));
        }
    }

    /** 浮夢浪卷：踩得住的海。陽光照著的地方才是水，潛下去是一座倒扣在海底的綠洲。 */
    static final class L303 extends Kit4 {
        static final int P = 230, SURF = 150, Q = P * 4;
        L303() { super("level_303"); }
        static int floor(long s, int x, int z, double d) { return d < 15 ? F + 6 : d < 19 ? F + 12 : F + 13 + (int) (nn(s, x, z, 24, 5041) * 9); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + P / 2 + 30, SURF + 1, fd(z, P) * P + P / 2); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - P / 2, b = fm(z, P) - P / 2; double d = Math.hypot(a, b); BlockState sea = m("solid_sea"); boolean swell = nn(seed, x, z, 17, 5042) > 0.7;
            w.set(x, 0, z, BEDROCK); w.fill(x, 1, SURF, z, sea); if (swell && d > 9) w.set(x, SURF + 1, z, sea);
            if (d < 102) {
                int g = floor(seed, x, z, d), WL = F + 12, top = Math.min(SURF - 8, g + 4 + (int) (Math.sqrt(1 - (d / 102) * (d / 102)) * 96)); if (top > g) {
                    w.fill(x, g + 1, top, z, AIR); w.fill(x, g - 4, g, z, d < 24 ? SAND : DIRT); w.set(x, g, z, d < 24 ? SAND : GRASS); if (fm(a, 11) == 5 && fm(b, 11) == 5) { w.set(x, g + 6, z, glow(15)); w.set(x, g + 22, z, glow(14)); if (top > g + 50) w.set(x, g + 42, z, glow(13)); } if (fm(a, 11) == 5 && fm(b, 11) == 5 && top > g + 12) w.set(x, top + 1, z, SEA);
                    if (d < 15.5) w.fill(x, F + 7, WL, z, WATER);
                    if (d < 6) { w.fill(x, d >= 4.5 ? F + 10 : F + 7, SURF, z, d >= 4.5 ? GLASS : WATER); return; }           // 一根玻璃圍住的水柱，直通海面
                    if (a == 22 && Math.abs(b) < 1) { w.fill(x, g + 1, g + 2, z, v(Blocks.STRIPPED_BIRCH_LOG)); w.set(x, g + 3, z, m("lifeguard_chair")); return; }
                    if (d > 20 && d < 90) { if (palm(w, x, z, 11, 0.55, seed, 5043, (s, t) -> { double e = Math.hypot(fm(s, P) - P / 2, fm(t, P) - P / 2); return e < 21 || e > 84 ? -1 : floor(seed, s, t, e); })) return; double q = u(seed, x, z, 5044); if (q < 0.35) w.set(x, g + 1, z, v(q < 0.02 ? Blocks.BLUE_ORCHID : q < 0.03 ? Blocks.MELON : q < 0.14 ? Blocks.FERN : Blocks.SHORT_GRASS)); }
                } }
            else if (d < 6) w.fill(x, F, SURF, z, WATER);
            int i = fm(x, Q) - 340, j = fm(z, Q) - 460;                                    // 很遠才有一艘的航空母艦
            if (Math.abs(j) <= 125 && Math.abs(i) <= 21) { double t = Math.abs(j) / 125.0, hw = 21 * (j < 0 ? Math.sqrt(1 - t * t * t) : 1); if (Math.abs(i) < hw) { w.fill(x, SURF + 1, SURF + 13, z, Math.abs(i) > hw - 2 ? m("ship_hull") : AIR); w.fill(x, SURF + 14, SURF + 15, z, m("deck_plate")); w.set(x, SURF + 15, z, i == 0 && fm(j, 6) < 3 ? WHITE : m("carrier_deck")); if (i > 11 && i < 19 && j > 10 && j < 34) w.fill(x, SURF + 16, SURF + 34 - Math.abs(j - 22), z, fm(j, 3) == 0 ? m("ship_hull") : m("bulkhead_steel")); } }
            if (Math.abs(j) < 125 && i == 22) w.fill(x, SURF + 1, SURF + 15, z, fm(j, 40) == 0 ? ladder(EAST) : AIR);
            if (Math.abs(j) < 125 && i == 21 && fm(j, 40) == 0) w.fill(x, SURF + 1, SURF + 15, z, m("ship_hull"));
        }
    }

    /** 麵包店：彩色的那間歡迎你。木廊盡頭的另一間很大、很暗，只有一座點著蠟燭的展示櫃。 */
    static final class L304 extends Kit4 {
        static final int C = 104, D = 84;
        static final Block[] FLAG = {Blocks.PINK_WOOL, Blocks.ORANGE_WOOL, Blocks.PURPLE_WOOL, Blocks.LIME_WOOL, Blocks.CYAN_WOOL};
        L304() { super("level_304"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 10, F + 1, fd(z, D) * D + 42); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, D), deep = Math.abs(fd(x, C)) + Math.abs(fd(z, D)), H = 26; w.fill(x, F - 4, F + H + 2, z, v(Blocks.DARK_OAK_PLANKS)); int o = b - 42;
            if (a >= 1 && a < 21 && Math.abs(o) < 13) {                                    // 宜居麵包店
                w.set(x, F, z, fm(a + b, 2) == 0 ? v(Blocks.ORANGE_TERRACOTTA) : v(Blocks.YELLOW_TERRACOTTA)); w.fill(x, F + 1, F + 8, z, AIR); w.set(x, F + 9, z, v(Blocks.WHITE_TERRACOTTA));
                if (Math.abs(o) == 12 || a == 1 || a == 20) { w.fill(x, F + 1, F + 8, z, BLACK); if (nn(seed, x, z, 5, 5051) > 0.4) w.fill(x, F + 3, F + 7, z, v(Blocks.YELLOW_TERRACOTTA)); if (Math.abs(o) < 2 && a == 20) w.fill(x, F + 1, F + 4, z, AIR); if (Math.abs(o) < 2 && a == 1) w.fill(x, F + 1, F + 4, z, AIR); return; }
                if (fm(o, 5) == 2) w.set(x, F + 7, z, m("papel_picado")); if (Math.abs(o) == 10 && a > 3 && a < 18) { w.set(x, F + 1, z, m("pastry_shelf")); w.set(x, F + 2, z, u(seed, x, z, 5052) < 0.5 ? m("pan_dulce") : PANE); }
                if (fm(a, 6) == 4 && Math.abs(o) == 5) { w.set(x, F + 1, z, m("table_party")); if (a == 10) w.set(x, F + 2, z, v(Blocks.CANDLE)); } if (fm(a, 6) == 5 && Math.abs(o) == 5) w.set(x, F + 1, z, seat("seat_orange", WEST));
                if (a == 3 && o == 8) w.chest(x, F + 1, z, EAST, h(seed, x, z, 5053)); if (fm(a, 7) == 3 && fm(o, 7) == 0) w.set(x, F + 8, z, v(Blocks.OCHRE_FROGLIGHT)); return; }
            if (Math.abs(o) < 3 && (a >= 20 && a < 40 || a == 0 || a > 100)) { w.fill(x, F + 1, F + 5, z, Math.abs(o) == 2 ? v(Blocks.STRIPPED_SPRUCE_LOG) : AIR); w.set(x, F, z, PLANK); if (o == 0 && a == 30) w.set(x, F + 5, z, glow(7)); return; }
            if (a >= 40 && a <= 100) {                                                    // 超自然麵包店
                w.set(x, F, z, nn(seed, x, z, 6, 5054) > 0.6 && deep > 3 ? m("rotten_planks") : PLANK); w.fill(x, F + 1, F + H, z, AIR); if (a == 40 || a == 100 || b == 0) { w.fill(x, F + 1, F + H, z, m("rotten_planks")); if (Math.abs(o) < 2 && b != 0) w.fill(x, F + 1, F + 4, z, AIR); if (b == 0 && Math.abs(a - 70) < 3) w.fill(x, F + 1, F + 6, z, AIR); if (b == 0 && a == 90) exit(w, x, F + 1, z, "metal"); return; }
                int p = a - 70; if (Math.abs(p) <= 3 && Math.abs(o) <= 1) { w.set(x, F + 1, z, m("pastry_shelf")); w.set(x, F + 2, z, o == 0 && p == 0 ? v(Blocks.CANDLE).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true) : Math.abs(o) == 1 && p == -2 ? m("cursed_pan_a") : Math.abs(o) == 1 && p == 0 ? m("cursed_pan_b") : Math.abs(o) == 1 && p == 2 ? m("cursed_pan_c") : PANE); }
                if (p == 0 && o == 0) w.set(x, F + 4, z, glow(9)); if (Math.abs(p) == 18 && Math.abs(o) == 20) w.fill(x, F + 1, F + H, z, v(Blocks.STRIPPED_SPRUCE_LOG)); if (u(seed, x, z, 5055) < 0.012 && (Math.abs(p) > 24 || Math.abs(o) > 36)) w.fill(x, F + 8, F + H, z, v(Blocks.COBWEB)); }
        }
    }

    /** 墮入黑暗：永夜的枯林。樹會先警告你兩次。那條河流得太順了。 */
    static final class L305 extends Kit4 {
        static final int R = 210;
        L305() { super("level_305"); }
        static double river(int x, int z) { return fm(z, R) - 120 + Math.sin(x / 31.0) * 12; }
        static int ground(long s, int x, int z) { double r = Math.abs(river(x, z)); return F + 6 + (int) (nn(s, x, z, 30, 5061) * 6 * Math.min(1, Math.max(0, r - 12) / 24)) - (r < 9 ? 4 : r < 12 ? 1 : 0); }
        static boolean hut(long s, int x, int z) { return u(s, fd(x, 58), fd(z, 58), 5062) < 0.6; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sz = fd(z, R) * R + 20; return at(x, ground(seed, x, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double r = river(x, z); terr(w, x, z, g, nn(seed, x, z, 7, 5063) > 0.5 ? v(Blocks.PODZOL) : COARSE, DIRT);
            if (Math.abs(r) < 9) { w.set(x, g, z, m("black_sand")); w.fill(x, g + 1, g + 4, z, m("dissolve_river")); } int br = fm(x, 130);
            if (br < 5 && Math.abs(r) < 15) { if (u(seed, x, z, 5064) > 0.1) w.set(x, F + 8, z, br == 0 || br == 4 ? v(Blocks.STRIPPED_DARK_OAK_LOG) : m("rotten_planks")); if ((br == 0 || br == 4) && fm((int) r, 4) == 0) w.fill(x, F + 9, F + 10, z, v(Blocks.DARK_OAK_FENCE)); return; } if (Math.abs(r) < 13) return;
            int a = fm(x, 58) - 20, b = fm(z, 58) - 20, y = ground(seed, fd(x, 58) * 58 + 24, fd(z, 58) * 58 + 24);
            if (hut(seed, x, z) && a >= -1 && a <= 9 && b >= -1 && b <= 9 && Math.abs(river(fd(x, 58) * 58 + 24, fd(z, 58) * 58 + 24)) > 26) {
                w.fill(x, Math.min(g, y), y, z, DIRT); w.fill(x, y + 1, Math.max(g, y + 9), z, AIR); if (a < 0 || b < 0 || a > 8 || b > 8) return; w.set(x, y, z, m("rotten_planks")); boolean e = a == 0 || b == 0 || a == 8 || b == 8; if (e && u(seed, x, z, 5065) > 0.07) w.fill(x, y + 1, y + 4, z, fm(a + b, 3) == 0 ? m("grey_boards") : m("rotten_planks")); if (b == 8 && (a == 4 || a == 5)) w.fill(x, y + 1, y + 3, z, AIR); int up = Math.min(a, 8 - a); w.set(x, y + 5 + up, z, m("rotten_planks")); if (b == 0 || b == 8) w.fill(x, y + 5, y + 4 + up, z, m("grey_boards")); if (a == 4 && b == 1 && u(seed, fd(x, 58), fd(z, 58), 5066) < 0.5) w.set(x, y + 1, z, m("hut_oven")); if (a == 4 && b == 4) w.set(x, y + 5, z, glow(6)); return; }
            for (int i = 0; i <= 1; i++) for (int j = 0; j <= 1; j++) { int cx = fd(x + 4, 9) + i - 1, cz = fd(z + 4, 9) + j - 1; int tx = cx * 9 + 4 + ri(seed, cx, cz, 5067, 4), tz = cz * 9 + 4 + ri(seed, cx, cz, 5068, 4), dx = x - tx, dz = z - tz; if (u(seed, cx, cz, 5069) > 0.8 || Math.abs(dx) > 3 || Math.abs(dz) > 3 || Math.abs(river(tx, tz)) < 16) continue; int gy = ground(seed, tx, tz), top = gy + 14 + ri(seed, cx, cz, 5070, 16); if (dx == 0 && dz == 0) w.fill(x, g + 1, top, z, m(u(seed, cx, cz, 5071) < 0.07 ? "vein_bark" : "ash_bark")); else if (dx == 0 || dz == 0) { int k = Math.abs(dx + dz), y2 = top - 2 - fm(dx * 3 + dz * 5, 7) + k; w.set(x, y2, z, m("ash_bark")); if (k == 3) w.fill(x, y2 - 3 - fm(tx, 5), y2 - 1, z, m("black_vine")); } }
        }
    }

    /** 蛇怪巢室：六公里長的爬蟲館。潮濕，發綠，最後一間展廳裡有個東西一直醒著。 */
    static final class L307 extends Kit4 {
        static final int P = 128, Z = 420;
        L307() { super("level_307"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 64, F + 1, fd(z, Z) * Z + 150); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 64, aa = Math.abs(a), b = fm(z, Z), H = 30; w.fill(x, F - 6, F + H + 4, z, mod(ModBlocks.WET_CONCRETE)); boolean hall = b > 330 && b < 410; BlockState fl = nn(seed, x, z, 5, 5081) > 0.66 ? m("green_puddle") : m("moldy_tile");
            if (hall) {
                if (aa > 46) return; w.set(x, F, z, fl); w.fill(x, F + 1, F + H, z, AIR); if (aa == 46 || b == 331 || b == 409) { w.fill(x, F + 1, F + H, z, m("moldy_wall")); if (aa < 4) w.fill(x, F + 1, F + 8, z, b == 409 ? m("strip_curtain") : AIR); return; }
                int i = fm(a + 46, 23) - 11, j = fm(b, 26) - 13; double d = Math.hypot(i, j); if (d < 7 && d >= 6) { w.fill(x, F + 1, F + 14, z, GLASS); w.set(x, F + 15, z, m("rail_iron")); if (i == 0) w.set(x, F + 14, z, SEA); } else if (d < 6) { w.set(x, F, z, v(Blocks.MOSS_BLOCK)); if (d < 1) w.fill(x, F + 1, F + 9, z, v(Blocks.JUNGLE_LOG)); else if (d < 4) w.fill(x, F + 8, F + 10, z, leaf(Blocks.JUNGLE_LEAVES)); if (u(seed, x, z, 5082) < 0.08) w.set(x, F + 1, z, m("skeleton_low")); }
                if (a > 36 && Math.abs(b - 370) < 9) { w.fill(x, F + 1, F + 14, z, a == 37 ? Math.abs(b - 370) < 3 ? m("glyph_stone") : m("moldy_wall") : AIR); if (a > 37 && u(seed, x, z, 5083) < 0.2) w.set(x, F + 1, z, m("bone_mortar")); } if (fm(a, 23) == 0 && fm(b, 26) == 0) { hang(w, x, z, F + H, 10, m("work_lamp")); w.set(x, F + 7, z, glow(14)); } return; }
            if (aa <= 5) { w.set(x, F, z, fl); w.fill(x, F + 1, F + 12, z, AIR); if (a == 0 && fm(b, 14) == 7) { w.set(x, F + 13, z, FLICKER); w.set(x, F + 5, z, glow(12)); } if (aa == 5 && fm(b, 28) == 0) w.fill(x, F + 1, F + 12, z, v(Blocks.GREEN_TERRACOTTA)); return; }
            if (aa < 26) { int c = fm(b, 28), t = Math.floorMod(h(seed, fd(z, 28), a > 0 ? 1 : 0, 5084), 4), top = F + 9 + 6 * t; if (c == 0 || aa == 25) return; if (aa == 6) { w.fill(x, F + 1, F + 2, z, v(Blocks.GREEN_TERRACOTTA)); w.fill(x, F + 3, F + 12, z, GLASS); return; }
                int gy = F + 2 + (int) (nn(seed, x, z, 9, 5085) * (aa - 5) * 0.5); w.fill(x, F, gy, z, t == 0 ? SAND : t == 1 ? v(Blocks.MOSS_BLOCK) : t == 2 ? v(Blocks.RED_SAND) : MUD); w.fill(x, gy + 1, top, z, AIR); if (t == 1 && fm(c, 9) == 4 && fm(aa, 7) == 3) w.fill(x, gy + 1, top - 2, z, v(Blocks.JUNGLE_LOG)); else if (t == 1 && u(seed, x, z, 5086) < 0.4) w.set(x, gy + 1, z, v(Blocks.FERN)); if (t == 0 && u(seed, x, z, 5087) < 0.02) w.fill(x, gy + 1, gy + 3, z, v(Blocks.CACTUS)); if (t == 3 && gy < F + 4) w.set(x, gy + 1, z, m("green_puddle")); if (c == 14 && aa == 12) { w.set(x, top, z, v(Blocks.REDSTONE_LAMP).setValue(net.minecraft.world.level.block.RedstoneTorchBlock.LIT, true)); } if (fm(c, 14) == 7 && fm(aa, 7) == 5) w.set(x, F + 9, z, glow(14)); }
        }
    }

    /** 生命之力：黃沙裡只有一片綠洲。旱得要命，但那些種子還是活下來了。 */
    static final class L308 extends Kit4 {
        static final int P = 1300;
        L308() { super("level_308"); }
        static double rad(int x, int z) { return Math.hypot(fm(x, P) - P / 2, fm(z, P) - P / 2); }
        static int ground(long s, int x, int z) { double k = Math.min(1, Math.max(0, rad(x, z) - 66) / 90), dune = Math.abs(nn(s, x + (int) (z * 0.4), z, 74, 5091) * 2 - 1); return F + 8 + (int) (k * ((1 - dune) * 34 + Math.pow(nn(s, x, z, 230, 5092), 3) * 150) + nn(s, x, z, 20, 5093) * 3); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + P / 2 + 8, sz = fd(z, P) * P + P / 2 + 8; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double r = rad(x, z) + nn(seed, x, z, 12, 5094) * 14; boolean oasis = r < 72; terr(w, x, z, g, oasis && r < 62 ? GRASS : SAND, g > 90 ? v(Blocks.SANDSTONE) : SAND); w.fill(x, 6, 12, z, WATER); w.fill(x, 13, 15, z, v(Blocks.SANDSTONE)); if (oasis) {
                if (palm(w, x, z, 9, 0.6, seed, 5095, (s, t) -> rad(s, t) > 56 || rad(s, t) < 6 ? -1 : ground(seed, s, t))) return; double q = u(seed, x, z, 5096); if (q < 0.03) w.fill(x, g + 1, g + 2 + ri(seed, x, z, 5097, 3), z, m("water_stem")); else if (q < 0.4) w.set(x, g + 1, z, v(q < 0.06 ? Blocks.FLOWERING_AZALEA : q < 0.12 ? Blocks.FERN : Blocks.SHORT_GRASS)); return; }
            if (u(seed, x, z, 5098) < 0.0009) w.fill(x, g + 1, g + 2, z, m("water_stem")); else if (u(seed, x, z, 5099) < 0.0012) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    /** 行途：白樺林裡的一條木板路。離路越遠，霧越濃，蘑菇越亮。 */
    static final class L309 extends Kit4 {
        static final int R = 440;
        L309() { super("level_309"); }
        static int off(int z) { return fm(z, R) - R / 2; }
        static int ground(long s, int x, int z) { return F + 6 + (int) (nn(s, x, z, 44, 5101) * 7 * Math.min(1, Math.max(0, Math.abs(off(z)) - 4) / 20.0)); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 7, fd(z, R) * R + R / 2); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), o = off(z), oo = Math.abs(o); terr(w, x, z, g, nn(seed, x, z, 8, 5102) > 0.62 ? v(Blocks.PODZOL) : GRASS, DIRT);
            if (oo <= 1) { w.set(x, g, z, u(seed, x, z, 5103) < 0.06 ? m("rotten_planks") : m("path_plank")); if (oo == 1 && fm(x, 24) == 0) { w.fill(x, g + 1, g + 2, z, v(Blocks.BIRCH_FENCE)); w.set(x, g + 3, z, LANTERN); } return; }
            if (o == 5 && fm(x, 300) == 150) { w.fill(x, g + 1, g + 26, z, v(Blocks.OAK_LOG)); w.set(x, g + 27, z, m("tree_nest")); return; } int i = fm(x, 300) - 150, j = o - 5; double dt = Math.hypot(i, j); if (i == 0 && j == -1) { w.fill(x, g + 1, g + 27, z, ladder(N)); return; } if (dt < 6 && !(i == 0 && j == -1)) { w.fill(x, g + 24 - (int) dt / 2, g + 26, z, leaf(Blocks.OAK_LEAVES)); if (dt < 2.5) w.set(x, g + 27, z, m("tree_nest")); if (i == 1 && j == -1) w.set(x, g + 2, z, m("chevron_sign")); }
            if (oo > 150) {                                                              // 菌體人的城：石砌的屋身，巨大的菇傘
                int cx = fd(x, 46), cz = fd(z, 46); double d = Math.hypot(fm(x, 46) - 23, fm(z, 46) - 23), rr = 7 + ri(seed, cx, cz, 5104, 4), hh = 10 + ri(seed, cx, cz, 5105, 26); int y = ground(seed, cx * 46 + 23, cz * 46 + 23); if (u(seed, cx, cz, 5106) < 0.75 && Math.abs(off(cz * 46 + 23)) > 160) { double cap = rr * 2; if (d < cap) { int up = (int) (Math.sqrt(cap * cap - d * d) * 0.55); w.fill(x, y + (int) hh + 1, y + (int) hh + up, z, u(seed, x, z, 5107) < 0.1 ? SEA : v(fm(cx, 3) == 0 ? Blocks.BLUE_CONCRETE : fm(cx, 3) == 1 ? Blocks.CYAN_CONCRETE : Blocks.YELLOW_TERRACOTTA)); if (up > 3 && d < cap - 2) w.set(x, y + (int) hh + 1, z, v(Blocks.MUSHROOM_STEM)); } if (d < rr) { w.fill(x, Math.min(g, y) - 2, y, z, BRICK); w.fill(x, y + 1, y + (int) hh, z, d > rr - 1.6 ? v(fm((int) hh, 2) == 0 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS) : AIR); if (d > rr - 1.6 && Math.abs(fm(x, 46) - 23) < 2) w.fill(x, y + 1, y + 4, z, AIR); if (d < 1) w.set(x, y + 5, z, SEA); return; } } }
            if (Outdoor2.tree(w, x, z, g, 7, 13, 0.75, Blocks.BIRCH_LOG, AIR, seed, 5108, (s, t) -> Math.abs(off(t)) < 4 || Math.abs(off(t)) > 150 && u(seed, fd(s, 46), fd(t, 46), 5106) < 0.75 ? -60 : ground(seed, s, t))) return;
            double q = u(seed, x, z, 5109), k = Math.min(1, oo / 160.0); if (q < 0.004 + 0.02 * k) w.set(x, g + 1, z, m("blue_cap")); else if (q < 0.03) w.set(x, g + 1, z, m("frenzy_fungus")); else if (q < 0.3) w.set(x, g + 1, z, v(q < 0.12 ? Blocks.FERN : Blocks.SHORT_GRASS));
        }
    }

    /** 反常之城：頭頂三公里外是另一座倒過來的城。中間那顆裂開的燈泡，每天都暗一點。 */
    static final class L310 extends Kit4 {
        static final int C = 48, RD = 13, P = C * 10, TOP = 250;
        L310() { super("level_310"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 6, F + 1, fd(z, C) * C + 6); }

        static void city(Writer w, int x, int z, long s, int y0, int dir) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); double dust = nn(s, x, z, 13, 5111); boolean road = a < RD || b < RD;
            int pile = (int) ((dust - 0.55) * 26 * (a < 9 && a > 2 || b < 9 && b > 2 ? 0.45 : 1)); set(w, x, z, y0, dir, 0, 0, road ? a > 1 && a < RD - 2 || b > 1 && b < RD - 2 ? m("asphalt") : m("sidewalk") : CONC);
            if (road && a == 6 && b == 6 && fm(cx + cz, 2) == 0 && dir > 0) { set(w, x, z, y0, dir, 0, 0, m("manhole")); return; }
            if (!road) { int p = a - RD, q = b - RD, S = C - RD, H = 14 + ri(s, cx, cz, 5112, 46), hh = H - (int) (nn(s, x, z, 9, 5113) * 22); boolean e = p == 0 || q == 0 || p == S - 1 || q == S - 1; int o = p == 0 || p == S - 1 ? q : p; BlockState wall = v(new Block[]{Blocks.BRICKS, Blocks.LIGHT_GRAY_CONCRETE, Blocks.MUD_BRICKS, Blocks.STONE_BRICKS}[ri(s, cx, cz, 5114, 4)]);
                for (int k = 1; k <= hh; k++) { if (e) { boolean win = fm(o, 5) > 1 && fm(k, 5) > 1 && fm(k, 5) < 4; if (!win && u(s, x * 31L + k, z, 5115) > 0.06) set(w, x, z, y0, dir, k, k, wall); } else if (fm(k, 5) == 0 && nn(s, x + k * 7, z, 8, 5116) < 0.6) set(w, x, z, y0, dir, k, k, CONC); else if (fm(p, 11) == 5 && fm(q, 11) == 5) set(w, x, z, y0, dir, k, k, CONC); } if (e && Math.abs(o - S / 2) < 3) set(w, x, z, y0, dir, 1, 4, AIR); }
            if (pile > 0) set(w, x, z, y0, dir, 1, pile, pick(s, x, z, 5118, Blocks.COBBLESTONE, Blocks.BRICKS, Blocks.OAK_PLANKS, Blocks.TUFF)); if (road && fm(x, 12) == 6 && fm(z, 12) == 6) set(w, x, z, y0, dir, Math.max(5, pile + 3), Math.max(5, pile + 3), glow(11));
        }
        private static void set(Writer w, int x, int z, int y0, int dir, int k0, int k1, BlockState s) { for (int k = k0; k <= k1; k++) w.set(x, y0 + dir * k, z, s); }

        @Override public void column(Writer w, int x, int z, long seed) {
            w.set(x, 0, z, BEDROCK); w.fill(x, F - 8, F - 1, z, STONE); w.fill(x, TOP + 1, 255, z, STONE); city(w, x, z, seed, F, 1); city(w, x + 24, z + 24, seed ^ 77L, TOP, -1, x, z);
            int a = fm(x, P) - P / 2, b = fm(z, P) - P / 2; double d = Math.hypot(a, b); if (d < 17) { ball(w, x, z, d, 17, 141, u(seed, x, z, 5119) < 0.05 || Math.abs(a - Math.sin(b * 0.9) * 2) < 0.7 ? BLACK : v(Blocks.OCHRE_FROGLIGHT)); if (d < 8) w.fill(x, 156, 170, z, fm(a + b, 2) == 0 ? v(Blocks.GRAY_CONCRETE) : v(Blocks.LIGHT_GRAY_CONCRETE)); if (d < 1.5) w.fill(x, 171, TOP - 1, z, BLACK); }
        }
        /** 天花板那座城錯開半格街區，看起來才不像鏡子。 */
        private static void city(Writer w, int sx, int sz, long s, int y0, int dir, int x, int z) { city(new Writer((px, y, pz, st) -> w.set(x, y, z, st), 0, 256), sx, sz, s, y0, dir); }
    }

    /** 黃室：跟 Level 0 一模一樣，只是更黃了一點點。還有一塊大得離譜的標誌。 */
    static final class L311 extends Kit4 {
        static final int P = 176;
        final Level0Layout zero = new Level0Layout();
        L311() { super("level_311"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 66, F + 1, fd(z, P) * P + 112); }

        @Override public void column(Writer w, int x, int z, long seed) {
            zero.column(new Writer((px, y, pz, s) -> { var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); w.set(px, y, pz, s.getBlock() instanceof dev.backrooms.block.ExitDoorBlock || id.equals("chest") || id.equals("return_door") ? AIR : id.equals("yellow_wallpaper") || id.equals("noclip_block") ? m("yellower_wallpaper") : id.equals("damp_carpet") ? m("yellower_carpet") : s); }, 0, 256), x, z, seed);
            int a = fm(x, P) - 60, b = fm(z, P) - 100;                                    // 標誌前面清出一條助跑道
            if (a >= -2 && a < 42 && b >= -2 && b < 26) { w.set(x, F, z, m("yellower_carpet")); w.fill(x, F + 1, F + 10, z, AIR); w.set(x, F + 11, z, fm(x, 9) == 4 && fm(z, 7) == 3 ? LAMP : mod(ModBlocks.CEILING_TILE)); if (fm(x, 9) == 4 && fm(z, 7) == 3) w.set(x, F + 5, z, glow(12)); if (b == 0 && a >= 0 && a < 39) for (int y = 1; y <= 9; y++) w.set(x, F + y, z, text("LEVEL 311", a - 2, 7 - y) ? v(Blocks.RED_CONCRETE) : m("level311_sign")); if (b < 0) w.fill(x, F + 1, F + 10, z, m("yellower_wallpaper")); }
        }
    }

    /** 永別了，人類：三十平方公尺的小實驗室。橫幅上寫著人類必將勝利。 */
    static final class L312 extends Kit4 {
        static final int P = 64;
        L312() { super("level_312"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 32, F + 1, fd(z, P) * P + 27); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 27, b = fm(z, P) - 26; w.fill(x, F - 6, F + 10, z, mod(ModBlocks.WET_CONCRETE)); if (a >= -1 && a <= 11 && b >= -1 && b <= 6) {
                boolean e = a == -1 || b == -1 || a == 11 || b == 6; w.fill(x, F, F + 3, z, m("lab_panel")); w.set(x, F, z, m("lab_floor")); if (e) { if (b == -1 && a == 5) exit(w, x, F + 1, z, "metal"); if (b == 6 && a >= 2 && a <= 8) w.set(x, F + 2, z, m("human_banner_" + (a < 4 ? 0 : a < 7 ? 1 : 2))); if (a == 11) w.fill(x, F + 1, F + 2, z, m("glassware_shelf")); return; }
                w.fill(x, F + 1, F + 2, z, AIR); if (a == 0) w.set(x, F + 1, z, m("glassware_shelf")); if (b == 5 && a > 1 && a < 9) w.set(x, F + 1, z, a == 5 ? m("crumpled_note") : m("table_white")); if (b == 3 && (a == 2 || a == 8)) w.set(x, F + 1, z, m("lost_corpse")); if (a == 10 && b == 2) w.set(x, F + 1, z, m("server_rack")); if (a == 10 && b == 4) w.chest(x, F + 1, z, WEST, h(seed, x, z, 5121)); if ((a == 3 || a == 7) && b == 2) w.set(x, F + 3, z, LAMP); }
        }
    }

    /** 溫室：漂在霧裡的玻璃長廊。椅子擺好了，花是新鮮的，沒有客人。 */
    static final class L313 extends Kit4 {
        static final int P = 88, W = 17;
        L313() { super("level_313"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 8, F + 41, fd(z, P) * P + 8); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), Y = F + 40; boolean ax = a < W, bz = b < W; int s = ax && bz ? 0 : ax ? Math.abs(a - 8) : Math.abs(b - 8), run = ax ? b : a;
            int p = a - 34, q = b - 17, cx = fd(x, P), cz = fd(z, P); boolean shop = u(seed, cx, cz, 5131) < 0.5 && p >= 0 && p < 26 && q >= 0 && q < 26; if (!ax && !bz && !shop) return;
            if (shop) { boolean e = p == 0 || q == 0 || p == 25 || q == 25; w.fill(x, Y - 2, Y, z, BRICK); int up = Math.min(Math.min(p, 25 - p), 12); w.set(x, Y + 9 + up, z, fm(q, 5) == 0 ? WHITE : GLASS); if (e) { w.fill(x, Y + 1, Y + 8 + up, z, fm(p + q, 5) == 0 ? WHITE : GLASS); if (q == 0 && p > 10 && p < 15) w.fill(x, Y + 1, Y + 4, z, AIR); return; } if (fm(q, 4) == 2 && p > 3 && p < 22) { w.set(x, Y + 1, z, m("table_white")); w.set(x, Y + 2, z, v(u(seed, x, z, 5132) < 0.5 ? Blocks.POTTED_ALLIUM : Blocks.POTTED_RED_TULIP)); } if (p == 12 && q == 23) w.fill(x, Y + 2, Y + 4, z, m("blurred_sign")); if (p == 13 && fm(q, 8) == 4) { w.set(x, Y + 9, z, HUNG); w.set(x, Y + 5, z, glow(12)); } return; }
            w.fill(x, Y - 2, Y - 1, z, v(Blocks.STONE_BRICKS)); w.set(x, Y, z, s <= 2 ? v(Blocks.POLISHED_ANDESITE) : s <= 3 ? GRAVEL : v(Blocks.MOSS_BLOCK)); int roof = Y + 20 - s; boolean rib = fm(run, 6) == 0; if (!(ax && bz)) { w.set(x, roof, z, rib ? WHITE : GLASS); if (s == 8) { w.fill(x, Y + 1, roof, z, rib || shopDoor(run) ? WHITE : GLASS); if (!ax && b == 16 && u(seed, cx, cz, 5131) < 0.5 && a > 44 && a < 49) w.fill(x, Y + 1, Y + 4, z, AIR); return; } if (rib && s < 8) w.set(x, Y + 12, z, v(Blocks.WHITE_CONCRETE)); if (rib && s == 0) { w.fill(x, Y + 9, Y + 11, z, CHAIN); w.set(x, Y + 8, z, HUNG); } if (fm(run, 34) == 25 && s > 2 && u(seed, x >> 4, z >> 4, 5133) < 0.5) w.fill(x, Y + 1, Y + 6, z, u(seed, run, cx, 5134) < 0.5 ? GLASS : v(Blocks.BIRCH_PLANKS)); }
            else { w.set(x, Y + 20, z, fm(a, 4) == 0 || fm(b, 4) == 0 ? WHITE : GLASS); if ((a == 0 || a == 16) && (b == 0 || b == 16)) w.fill(x, Y + 1, Y + 20, z, WHITE); if (a == 8 && b == 8) w.set(x, Y + 7, z, glow(12)); return; }
            if (s == 4 && fm(run, 4) == 1) w.set(x, Y + 1, z, seat("seat_blue", ax ? a < 8 ? EAST : WEST : b < 8 ? S : N)); else if (s >= 5) { double r = u(seed, x, z, 5135); w.set(x, Y + 1, z, v(r < 0.2 ? Blocks.ALLIUM : r < 0.35 ? Blocks.PINK_TULIP : r < 0.5 ? Blocks.WHITE_TULIP : r < 0.8 ? Blocks.FERN : Blocks.FLOWERING_AZALEA)); if (s == 7 && fm(run, 11) == 5) w.fill(x, Y + 1, Y + 9, z, leaf(Blocks.FLOWERING_AZALEA_LEAVES)); }
        }
        private static boolean shopDoor(int run) { return run == 16 || run == 87; }
    }

    /** 「伊甸園」計畫：什麼都沒有。連黑暗都不算是東西。 */
    static final class L314 extends Kit4 {
        L314() { super("level_314"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 1, z); }
        @Override public void column(Writer w, int x, int z, long seed) { w.fill(x, F - 2, F, z, m("vacuum")); }
    }
}
