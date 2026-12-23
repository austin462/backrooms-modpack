package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 163–175（169 在任何語言的 Wiki 都沒有資料，維持佔位層）。 */
final class Hundreds6 {
    /** 霧裡的混凝土高樓屋頂。電梯已經墜下去了。 */
    static final class L163 extends Kit3 {
        static final int P = 96, TOP = 200;
        L163() { super("level_163"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P * 4) * P * 4 + 48, TOP + 1, fd(z, P * 4) * P * 4 + 54); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 48, b = fm(z, P) - 48, cx = fd(x, P), cz = fd(z, P); boolean main = fm(cx, 4) == 0 && fm(cz, 4) == 0; if (!main && u(seed, cx, cz, 2401) > 0.62) return;
            int hw = main ? 22 : 14 + ri(seed, cx, cz, 2402, 12), hd = main ? 22 : 14 + ri(seed, cx, cz, 2403, 12), top = main ? TOP : 120 + ri(seed, cx, cz, 2404, 95), e = Math.min(hw - Math.abs(a), hd - Math.abs(b)); if (e < 0) return;
            int s = hw - Math.abs(a) == e ? b : a; w.set(x, top, z, v(Blocks.SMOOTH_STONE)); w.fill(x, top - 3, top - 1, z, STONE); if (e == 0) { for (int y = 0; y < top; y++) { int f = fm(top - y, 7); w.set(x, y, z, f >= 2 && f <= 4 && fm(s, 6) >= 2 && fm(s, 6) <= 4 ? v(Blocks.BLACK_STAINED_GLASS) : fm(s, 6) == 0 ? v(Blocks.LIGHT_GRAY_CONCRETE) : m("concrete_face")); } w.set(x, top + 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); }
            if (Math.abs(a) <= 3 && Math.abs(b) <= 3) { boolean ee = Math.abs(a) == 3 || Math.abs(b) == 3; if (ee) { w.fill(x, top + 1, top + 7, z, m("concrete_face")); if (main && a == 0 && b == 3) w.fill(x, top + 1, top + 3, z, v(Blocks.IRON_BLOCK)); } w.set(x, top + 7, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (a == 0 && b == 3) w.set(x, top + 5, z, m("lift_lamp")); return; }
            if (fm(a + 40, 15) < 5 && fm(b + 40, 17) < 4 && e > 3 && u(seed, fd(a + 40, 15) + cx * 31L, fd(b + 40, 17) + cz * 31L, 2405) < 0.5) { w.fill(x, top + 1, top + 3, z, fm(a + 40, 15) == 0 || fm(a + 40, 15) == 4 ? v(Blocks.LIGHT_GRAY_CONCRETE) : v(Blocks.CUT_COPPER)); if (fm(a + 40, 15) == 2) w.set(x, top + 4, z, v(Blocks.IRON_TRAPDOOR)); }                                     // 空調機組
            if (a == hw - 4 && b == hd - 5) { w.fill(x, top + 1, top + 14, z, IRON); w.set(x, top + 15, z, v(Blocks.REDSTONE_BLOCK)); }
        }
    }

    /** 後室的娛樂之都。賭場從不打烊；客房區的走廊，走著走著就回不來了。 */
    static final class L164 extends Kit3 {
        static final int P = 132;
        L164() { super("level_164"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 66, F + 1, fd(z, P) * P + 66); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P); w.fill(x, F - 6, F - 1, z, STONE); BlockState carpet = v(fm(x / 3 + z / 3, 3) == 0 ? Blocks.PURPLE_WOOL : fm(x - z, 7) == 0 ? Blocks.YELLOW_WOOL : Blocks.MAGENTA_WOOL);
            if (a < 8 || b < 8) { int H = 20, c = a < 8 && b >= 8 ? a : b < 8 && a >= 8 ? b : 4, o = a < 8 ? b : a; w.set(x, F, z, v(Blocks.WHITE_TERRACOTTA)); if (fm(x, 6) == fm(z, 6)) w.set(x, F, z, v(Blocks.PINK_TERRACOTTA)); w.fill(x, F + H, F + 78, z, STONE); w.set(x, F + H, z, WHITE); if ((c == 1 || c == 6) && fm(o, 9) == 4 && !(a < 8 && b < 8)) { w.set(x, F + 1, z, v(Blocks.BLACK_CONCRETE)); w.fill(x, F + 2, F + 4, z, leaf(Blocks.JUNGLE_LEAVES)); } if (c == 4 && fm(o, 8) == 4) { w.set(x, F + H, z, LAMP); w.set(x, F + 7, z, glow(14)); } return; }
            boolean gal = b > 86; int H = 46;
            if (!gal) {                                                                                            // 娛樂區：沒有窗、沒有時鐘的賭場
                int p = a - 8, q = b - 8; boolean e = p == 0 || q == 0 || p == P - 9 || q == 78; w.set(x, F, z, carpet); w.fill(x, F + H, F + 78, z, STONE); w.set(x, F + H, z, v(Blocks.BLACK_CONCRETE)); int o = p == 0 || p == P - 9 ? q : p;
                if (e) { w.fill(x, F + 1, F + H, z, v(Blocks.RED_NETHER_BRICKS)); if (fm(o, 13) == 0) w.fill(x, F + 1, F + H, z, v(Blocks.GOLD_BLOCK)); if (fm(o, 13) > 3 && fm(o, 13) < 10) { w.fill(x, F + 12, F + 15, z, mod(fm(o / 13, 2) == 0 ? ModBlocks.NEON_PINK : ModBlocks.NEON_CYAN)); } if (Math.abs(o - (p == 0 || p == P - 9 ? 39 : 61)) < 5) w.fill(x, F + 1, F + 9, z, AIR); if (q == 0 && o == 30) exit(w, x, F + 1, z, "glass"); return; }
                boolean bal = Math.min(Math.min(p, P - 9 - p), Math.min(q, 78 - q)) < 12; int ed = Math.min(Math.min(p, P - 9 - p), Math.min(q, 78 - q)); if (bal) { w.set(x, F + 18, z, carpet); w.set(x, F + 17, z, v(Blocks.GOLD_BLOCK)); if (ed == 11) { w.set(x, F + 19, z, v(Blocks.DARK_OAK_FENCE)); if (fm(o + p, 14) == 0) w.fill(x, F + 1, F + H, z, v(Blocks.POLISHED_BLACKSTONE)); } if (p == 3 && q == 3) w.fill(x, F + 1, F + 18, z, ladder(EAST)); if (p == 2 && q == 3) w.fill(x, F + 1, F + 18, z, v(Blocks.GOLD_BLOCK)); }
                double d = Math.hypot(p - 61, q - 39); if (d < 13) { w.set(x, F, z, v(Blocks.BLACK_CONCRETE)); if (d > 11.6) w.set(x, F + 1, z, v(Blocks.GOLD_BLOCK)); if (d < 11 && d > 4 && fm((int) Math.floor(Math.atan2(q - 39, p - 61) * 9), 3) == 0) w.set(x, F + 1, z, m("slot_machine")); if (d < 2) { w.fill(x, F + 1, F + 30, z, v(Blocks.SEA_LANTERN)); } if (d < 6 && d > 4.8) w.set(x, F + 30, z, v(Blocks.GOLD_BLOCK)); return; }
                int i = fm(p, 12), j = fm(q, 10); if (!bal || ed > 13) { if (i >= 3 && i <= 6 && j >= 4 && j <= 5) w.set(x, F + 1, z, v(Blocks.GREEN_WOOL)); else if ((i == 3 || i == 5) && j == 6) w.set(x, F + 1, z, seat("seat_black", N)); if (i == 9) { if (j < 8) w.set(x, F + 1, z, m("slot_machine")); } else if (i == 10 && j < 8 && j % 2 == 0) w.set(x, F + 1, z, seat("seat_red", WEST)); }
                if (fm(p, 9) == 4 && fm(q, 9) == 4) { w.set(x, F + H - 1, z, v(Blocks.PEARLESCENT_FROGLIGHT)); w.set(x, F + 7, z, glow(12)); if (bal) w.set(x, F + 23, z, glow(9)); w.set(x, F + 30, z, glow(9)); } return;
            }
            // 客房區：六層，彎來彎去、把人逼瘋的走廊
            int q = b - 87, p = a - 8; for (int f = 0; f < 6; f++) { int y = F + f * 12; w.set(x, y, z, v(Blocks.RED_TERRACOTTA)); int c = fm(q + (fm(fd(p, 24) + f, 2) == 0 ? 0 : 6), 15); boolean corr = c >= 5 && c <= 9, link = fm(p, 24) <= 3; if (corr || link) { if (corr) w.set(x, y, z, c == 7 ? v(Blocks.ORANGE_TERRACOTTA) : fm(x, 4) == 0 ? v(Blocks.WHITE_TERRACOTTA) : v(Blocks.RED_TERRACOTTA)); if (fm(p, 9) == 6 && c == 7) { w.set(x, y + 11, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, y + 5, z, glow(9)); } if (p == 2 && q == 2) w.fill(x, y + 1, y + 12, z, f < 5 ? ladder(EAST) : AIR); w.set(x, y + 11, z, fm(p, 9) == 6 && c == 7 ? v(Blocks.OCHRE_FROGLIGHT) : WHITE); if (p == 0) w.fill(x, y + 1, y + 11, z, f == 0 && Math.abs(q - 22) < 3 ? AIR : m("cream_wall")); }
                else { w.fill(x, y + 1, y + 11, z, m("cream_wall")); if ((c == 4 || c == 10) && fm(p, 8) == 5) w.fill(x, y + 1, y + 3, z, v(Blocks.DARK_OAK_WOOD)); if (c == 4 || c == 10) w.fill(x, y + 1, y + 1, z, v(Blocks.DARK_OAK_PLANKS)); } }
            if (p == 1 && q == 2) w.fill(x, F + 1, F + 72, z, m("cream_wall"));
        }
    }

    /** 假的綠草與藍天。戴上面具的人看見的，是一整片灰色的死草。 */
    static final class L165 extends Kit3 {
        static final int P = 420;
        L165() { super("level_165"); }
        static int ground(long seed, int x, int z) { return F + 8 + (int) (nn(seed, x, z, 110, 2421) * 56 + nn(seed, x, z, 40, 2422) * 7); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 210, b = fm(z, P) - 210, g = ground(seed, x, z), base = ground(seed, x - a, z - b); double d = Math.max(Math.abs(a) - 14, Math.abs(b) - 18); if (d < 30) { double t = Math.min(1, Math.max(0, d / 30.0)); g = (int) (base * (1 - t) + g * t); }
            boolean dead = nn(seed, x, z, 60, 2423) > 0.72; terr(w, x, z, g, dead ? v(Blocks.LIGHT_GRAY_CONCRETE_POWDER) : GRASS, dead ? v(Blocks.GRAY_CONCRETE_POWDER) : DIRT);
            int aa = Math.abs(a), ab = Math.abs(b); if (aa <= 11 && ab <= 16) {                                        // 地標：景象唯一沒騙過去的穀倉
                int roof = 12 + (int) ((11 - aa) * 0.9); w.set(x, g + roof, z, v(Blocks.GRAY_CONCRETE)); if (aa == 11 || ab == 16) { w.fill(x, g + 1, g + roof, z, fm(a + b, 5) == 0 ? WHITE : v(Blocks.RED_TERRACOTTA)); if (b == 16 && aa <= 3) w.fill(x, g + 1, g + 8, z, AIR); if (b == 16 && aa == 4) w.fill(x, g + 1, g + 9, z, WHITE); } else if (fm(b, 8) == 0 && aa == 7) w.fill(x, g + 1, g + roof, z, v(Blocks.SPRUCE_LOG)); else if (aa > 7 && fm(b, 3) == 0) w.fill(x, g + 1, g + 1 + ri(seed, x, z, 2424, 3), z, v(Blocks.HAY_BLOCK)); if (a == 0 && b == -15) exit(w, x, g + 1, z, "wooden"); return; }
            if (aa <= 3 && b > 17) { w.set(x, g, z, a == 0 && fm(b, 8) < 4 ? v(Blocks.YELLOW_TERRACOTTA) : mod(ModBlocks.ASPHALT)); return; }
            if (dead) { if (u(seed, x, z, 2425) < 0.3) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH)); if (u(seed, x, z, 2426) < 0.0012) w.set(x, g + 1, z, v(Blocks.SKELETON_SKULL)); } else { double q = u(seed, x, z, 2427); if (q < 0.55) w.set(x, g + 1, z, v(q < 0.03 ? Blocks.POPPY : q < 0.06 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS)); }
        }
    }

    /** 一圈圈郊區浮在虛空裡。橘色的路燈照不到的地方，人會消失。 */
    static final class L166 extends Kit3 {
        static final int P = 240;
        final House home = new House(17, 13, 2, 5, v(Blocks.LIGHT_GRAY_TERRACOTTA), OAK, v(Blocks.DEEPSLATE_TILES), PANE, mod(ModBlocks.DIM_BULB), "living", "kitchen", "bed", "bath", "empty", "study");
        L166() { super("level_166"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 120, F + 61, fd(z, P) * P + 120); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 120, b = fm(z, P) - 120, cx = fd(x, P), cz = fd(z, P), Y = F + 60; double r = Math.hypot(a, b) + (nn(seed, x, z, 14, 2431) - 0.5) * 9; boolean road = Math.abs(a) <= 6; if (r > 104 && !road) return;
            int g = Y; w.fill(x, Y - 3 - (r > 104 ? 1 : (int) ((104 - r) * 0.55 + nn(seed, x, z, 8, 2432) * 8)), Y - 1, z, r > 104 ? STONE : DIRT); w.set(x, Y, z, GRASS);
            if (road) { boolean broke = r > 104 && nn(seed, x, z, 9, 2433) > 0.72; w.set(x, Y, z, broke ? AIR : Math.abs(a) >= 5 ? mod(ModBlocks.SIDEWALK) : a == 0 && fm(b, 7) < 4 ? v(Blocks.YELLOW_CONCRETE) : mod(ModBlocks.ASPHALT)); if (a == 0 && b == 60) w.set(x, Y, z, m("manhole")); if (Math.abs(a) == 6 && fm(b, 20) == (a > 0 ? 0 : 10)) { w.fill(x, Y + 1, Y + 8, z, v(Blocks.SPRUCE_FENCE)); w.set(x, Y + 9, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, Y + 5, z, glow(12)); } return; }
            int side = a > 0 ? 1 : -1, ha = Math.abs(a) - 14, hb = fm(b + 100, 34) - 9, row = fd(b + 100, 34); int lot = ha / 38; if (ha >= 0 && lot < 2) { int X = side * (14 + lot * 38 + 9), Z = row * 34 - 100 + 16; if (Math.hypot(X, Z) < 82) { int k = ri(seed, cx * 63L + row * 3 + lot, cz * 2L + (side > 0 ? 1 : 0), 2434, 8); if (house(w, x, z, side * (Math.abs(a) - 14 - lot * 38) + (side > 0 ? 0 : 17), hb, Y, home, null, h(seed, cx * 63L + row * 3 + lot, cz * 2L + (side > 0 ? 1 : 0), 2435))) { if (k == 0 && fm(Math.abs(a) - 14, 38) == 8 && hb == 6) w.fill(x, Y + 1, Y + 2, z, m("static_tv")); return; } if (fm(Math.abs(a) - 14, 38) < 20 && hb > -3 && hb < 16) return; } }
            if (Outdoor2.tree(w, x, z, g, 16, 10, 0.3, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 2436, (p, q) -> { int aa = Math.abs(fm(p, P) - 120); return aa > 95 && Math.hypot(fm(p, P) - 120, fm(q, P) - 120) < 96 ? Y : -40; })) return; if (u(seed, x, z, 2437) < 0.2) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 比賽還在進行的棒球場，外面是一座沒有任何植物的破敗小城。 */
    static final class L167 extends Kit3 {
        static final int P = 560;
        L167() { super("level_167"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 280, F + 1, fd(z, P) * P + 310); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 280, b = fm(z, P) - 280; w.set(x, 0, z, BEDROCK); w.fill(x, F - 6, F - 1, z, DIRT); double r = Math.hypot(a, b);
            if (r < 128) {
                double hx = a, hz = b - 62, d = Math.hypot(hx, hz), an = Math.toDegrees(Math.atan2(-hz, hx)); boolean fair = an > 44 && an < 136; w.set(x, F, z, m("stadium_grass")); if (r > 84) {      // 橘色的看台，一階一階往上
                    boolean open = b < -40; int t = (int) (r - 84); if (open && r < 118) { w.set(x, F, z, m("stadium_grass")); if (t <= 1) w.fill(x, F + 1, F + 4, z, v(Blocks.GREEN_CONCRETE)); return; } int up = Math.min(24, 3 + t * 6 / 10); if (r < 124) { boolean aisle = fm((int) (Math.toDegrees(Math.atan2(b, a)) * 1.0), 15) == 0, mid = t >= 17 && t <= 19; if (Math.abs(a) <= 3 && b > 0) { w.set(x, F, z, v(Blocks.LIGHT_GRAY_CONCRETE)); w.fill(x, F + 7, F + up, z, v(Blocks.LIGHT_GRAY_CONCRETE)); return; } w.fill(x, F, F + up, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (!aisle && !mid && t > 1) { if (fm(t, 2) == 0) w.set(x, F + up + 1, z, seat("seat_orange", Math.abs(a) > Math.abs(b) ? a > 0 ? WEST : EAST : b > 0 ? N : S)); } if (r > 104 && !open) w.set(x, F + 42, z, v(Blocks.GREEN_CONCRETE)); if (r > 121 && fm((int) Math.toDegrees(Math.atan2(b, a)), 8) == 0) w.fill(x, F, F + 42, z, v(Blocks.LIGHT_GRAY_CONCRETE)); } else { w.fill(x, F, F + 26, z, Math.abs(a) <= 3 && b > 0 ? AIR : fm((int) Math.toDegrees(Math.atan2(b, a)), 6) < 2 ? WHITE : v(Blocks.BRICKS)); w.set(x, F, z, v(Blocks.LIGHT_GRAY_CONCRETE)); } return; }
                double sq = Math.abs(hx) + Math.abs(hz + 27); if (d < 9 || fair && d < 62 && !(sq < 24) || Math.hypot(hx, hz + 27) < 4) w.set(x, F, z, m("red_clay")); if (r > 76) w.set(x, F, z, m("red_clay")); if (Math.abs(Math.abs(hx) + hz) < 1 && hz < 0 && d < 125) w.set(x, F, z, WHITE); if (d < 1.2 || Math.abs(sq - 27) < 1 && (Math.abs(hx) < 1 || Math.abs(hz + 27) < 1)) w.set(x, F, z, WHITE); return;
            }
            // 燈架與城：褪色、剝落，連一棵草都沒有
            for (int i = 0; i < 4; i++) { int tx = i % 2 == 0 ? 100 : -100, tz = i < 2 ? 96 : -96; if (Math.abs(a - tx) <= 7 && Math.abs(b - tz) <= 1) { if (Math.abs(a - tx) <= 1) w.fill(x, F + 1, F + 70, z, v(Blocks.IRON_BLOCK)); if (b == tz) w.fill(x, F + 62, F + 72, z, fm(a, 2) == 0 ? v(Blocks.SEA_LANTERN) : v(Blocks.IRON_BLOCK)); return; } }
            int B = 46, p = fm(x, B), q = fm(z, B), cx = fd(x, B), cz = fd(z, B); boolean near = Math.hypot(fm(cx * B + 28, P) - 280, fm(cz * B + 28, P) - 280) < 158; if (p < 10 || q < 10 || near) { int c = p < 10 && q >= 10 ? p : q < 10 && p >= 10 ? q : 5; w.set(x, F, z, near && p >= 10 && q >= 10 ? mod(ModBlocks.CONCRETE_FLOOR) : c == 0 || c == 9 ? mod(ModBlocks.SIDEWALK) : c == 5 && fm(x + z, 8) < 4 ? WHITE : mod(ModBlocks.ASPHALT)); return; }
            int H = 14 + ri(seed, cx, cz, 2441, 6) * 9, e = Math.min(Math.min(p - 10, B - 1 - p), Math.min(q - 10, B - 1 - q)), s = Math.min(p - 10, B - 1 - p) == e ? q : p; w.set(x, F, z, mod(ModBlocks.CONCRETE_FLOOR)); BlockState skin = pick(seed, cx, cz, 2442, Blocks.LIGHT_GRAY_CONCRETE, Blocks.WHITE_TERRACOTTA, Blocks.BROWN_TERRACOTTA, Blocks.BRICKS, Blocks.CYAN_TERRACOTTA, Blocks.SMOOTH_STONE); if (e < 1) return;
            for (int y = 1; y <= H; y++) { int f = fm(y, 9); if (e == 1) w.set(x, F + y, z, f > 2 && f < 7 && fm(s, 6) > 1 && fm(s, 6) < 5 ? u(seed, x + y * 7L, z, 2443) < 0.2 ? AIR : v(Blocks.GRAY_STAINED_GLASS) : nn(seed, x + y, z - y, 9, 2444) > 0.7 ? v(Blocks.CRACKED_STONE_BRICKS) : skin); else if (f == 0 || y == H) w.set(x, F + y, z, v(Blocks.SMOOTH_STONE)); } if (e == 1 && fm(s, 18) == 12) w.fill(x, F + 1, F + 4, z, AIR); if (e == 5 && p == 15 && q == 20) w.fill(x, F + 1, F + H - 2, z, ladder(EAST)); if (p == 14 && q == 20) w.fill(x, F + 1, F + H - 2, z, v(Blocks.SMOOTH_STONE));
        }
    }

    /** 雪峰圍成的火山口，底下是一個村子。一年只有一個晚上。 */
    static final class L168 extends Kit3 {
        static final int P = 760;
        final House hut = new House(13, 11, 2, 5, v(Blocks.COBBLESTONE), v(Blocks.DARK_OAK_LOG), v(Blocks.DEEPSLATE_TILES), PANE, LANTERN, "kitchen", "store", "bed", "study");
        L168() { super("level_168"); }
        static int raw(long seed, int x, int z) { double r = Math.hypot(fm(x, P) - 380, fm(z, P) - 380); double t = Math.max(0, r - 110); double k = Math.min(1, t / 230); return F + 6 + (int) (nn(seed, x, z, 60, 2451) * 10 * Math.min(1, r / 120) + Math.pow(k, 1.6) * 165 * (0.55 + nn(seed, x, z, 70, 2452) * 0.75) + k * nn(seed, x, z, 16, 2453) * 22); }
        static double river(int x, int z) { return fm(x, P) - 380 + 34 + Math.sin(z / 40.0) * 22; }
        static int ground(long seed, int x, int z) { int g = Math.min(238, raw(seed, x, z)); double d = Math.abs(river(x, z)), r = Math.hypot(fm(x, P) - 380, fm(z, P) - 380); if (r < 250 && d < 12) g = Math.min(g, (int) (F + 4 + Math.max(0, d - 4) * 0.9 + (r > 110 ? (r - 110) * 0.2 : 0))); return g; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 400, sz = fd(z, P) * P + 470; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 380, b = fm(z, P) - 380; double r = Math.hypot(a, b), rv = Math.abs(river(x, z)); boolean snow = g > F + 118 + nn(seed, x, z, 12, 2454) * 24, rock = !snow && g > F + 74; terr(w, x, z, g, snow ? SNOW : rock ? pick(seed, x, z, 2455, Blocks.STONE, Blocks.ANDESITE, Blocks.STONE) : GRASS, snow || rock ? STONE : DIRT);
            if (r < 250 && rv <= 4.5) { w.set(x, g, z, GRAVEL); w.fill(x, g + 1, g + 2, z, WATER); return; } if (r < 250 && rv < 7) { w.set(x, g, z, COBBLE); return; }
            // 村子：北邊高、南邊矮，中間一座方形石堡
            int cx = fd(x, 24), cz = fd(z, 26), hx = fm(x, 24) - 5, hz = fm(z, 26) - 6, mx = cx * 24 + 12, mz = cz * 26 + 12; double mr = Math.hypot(fm(mx, P) - 380 - 20, fm(mz, P) - 380); boolean lot = mr < 88 && Math.abs(river(mx, mz)) > 22 && u(seed, cx, cz, 2456) < 0.7; int ta = a - 24, tb = b + 6;
            if (Math.abs(ta) <= 9 && Math.abs(tb) <= 9) { int y = F + 12; w.fill(x, Math.min(g, y), y, z, COBBLE); if (g > y) w.fill(x, y + 1, g, z, AIR); int e = 9 - Math.max(Math.abs(ta), Math.abs(tb)); if (e == 0) { w.fill(x, y + 1, y + 34, z, L144st(seed, x, z)); if (fm(ta + tb, 2) == 0) w.set(x, y + 35, z, v(Blocks.STONE_BRICKS)); if (ta == 0 || tb == 0) { w.fill(x, y + 14, y + 17, z, AIR); w.fill(x, y + 24, y + 27, z, AIR); } if (tb == 9 && Math.abs(ta) <= 1) w.fill(x, y + 1, y + 4, z, AIR); } else { if (e == 1 && ta == 8 && tb == 0) w.fill(x, y + 1, y + 32, z, ladder(WEST)); else for (int k = 11; k < 34; k += 11) w.set(x, y + k, z, OAK); if (ta == 0 && tb == 0) w.set(x, y + 9, z, LANTERN); } return; }
            if (lot) { int y = ground(seed, mx, mz) + 1; if (hx >= -1 && hx <= 13 && hz >= -1 && hz <= 11) { w.fill(x, Math.min(g, y) - 2, y, z, COBBLE); if (g > y) w.fill(x, y + 1, Math.max(g, y + 1), z, AIR); if (house(w, x, z, hx, hz, y, hut, null, h(seed, cx, cz, 2457))) return; return; } }
            if (r < 100 && (fm(x, 24) < 2 || fm(z, 26) < 2) && mr < 100) { w.set(x, g, z, COBBLE); return; }
            // 山腳四面各有一條鑿進山壁的洞，越走越暗，盡頭是別的地方
            int al = Math.abs(a) >= Math.abs(b) ? Math.abs(a) : Math.abs(b), ac = Math.abs(a) >= Math.abs(b) ? Math.abs(b) : Math.abs(a); if (ac <= 5 && al >= 128 && al <= 186) { int X = x - a, Z = z - b, gy = Math.abs(a) >= Math.abs(b) ? ground(seed, X + Integer.signum(a) * 134, Z) : ground(seed, X, Z + Integer.signum(b) * 134), o = round(ac, 4.6, 6); if (o > 0) { if (g > gy + 1) w.fill(x, gy + 1, gy + o, z, al >= 184 ? m("cave_mouth") : AIR); if (g <= gy + 10) w.fill(x, Math.min(g, gy), gy, z, STONE); if (al == 186) w.fill(x, gy + 1, gy + o, z, STONE); } }
            if (!snow && !rock && r > 90) { if (Outdoor2.tree(w, x, z, g, 10, 17, g > F + 30 ? 0.75 : 0.35, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 2458, (p, q) -> { int y = ground(seed, p, q); double t = Math.hypot(fm(p, P) - 380, fm(q, P) - 380); return y < F + 74 && t > 100 && Math.abs(river(p, q)) > 11 ? y : -40; })) return; } if (!snow && !rock && u(seed, x, z, 2459) < 0.35) w.set(x, g + 1, z, v(u(seed, x, z, 2460) < 0.1 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS)); if (snow && u(seed, x, z, 2461) < 0.4) w.set(x, g + 1, z, v(Blocks.SNOW));
        }
        static BlockState L144st(long seed, int x, int z) { return Hundreds4.L144.st(seed, x, 3, z); }
    }

    /** 乾草原上，一格一格的混凝土箱排到地平線。 */
    static final class L170 extends Kit3 {
        static final int P = 400;
        final BlockState con = m("concrete_face");
        L170() { super("level_170"); }
        static int ground(long seed, int x, int z) { double d = Math.min(1, Math.max(0, (Math.abs(fm(z, P) - 200) - 90) / 60.0)); return F + 8 + (int) (nn(seed, x, z, 90, 2471) * 10 * d); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 9, fd(z, P) * P + 200); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, P) - 200, g = ground(seed, x, z); terr(w, x, z, g, nn(seed, x, z, 12, 2472) > 0.62 ? v(Blocks.COARSE_DIRT) : GRASS, DIRT);
            for (int k = 0; k < 3; k++) { int zz = b + 50 - k * 50; if (Math.abs(zz) > 12) continue; int grp = fd(x, 90), p = fm(x, 90); if (p >= 72) continue; int i = fm(p, 12), j = zz + 12, type = ri(seed, grp, fd(z, P) * 3L + k, 2473, 3), s = ri(seed, grp, fd(z, P) * 3L + k, 2474, 2); if (i > 10 || type == 2 && fd(p, 12) % 2 == 1) continue;                    // 2.5×2.5×5 公尺，放大兩倍
                int L = type == 2 ? 11 : 22; if (j > L) continue; int H = 11; boolean shell = i == 0 || i == 10, end = j == 0 || j == L; w.set(x, g, z, con); w.set(x, g + 1, z, con); w.set(x, g + H, z, con); if (shell) w.fill(x, g + 1, g + H, z, con); if (end && type == 1 && (s == 0) == (j == 0)) w.fill(x, g + 1, g + H, z, con); if (type == 2 && end && j == 0) { w.fill(x, g + 1, g + H, z, con); } if (type == 2 && j == 1 && i == 5) w.fill(x, g + 2, g + 4, z, m("damp_concrete")); return; }
            if (Math.abs(b) > 100) { if (Outdoor2.tree(w, x, z, g, 13, 10, Math.min(0.8, (Math.abs(b) - 100) / 90.0), Blocks.OAK_LOG, Math.abs(b) > 150 ? leaf(Blocks.OAK_LEAVES) : AIR, seed, 2475, (p, q) -> Math.abs(fm(q, P) - 200) > 105 ? ground(seed, p, q) : -40)) return; } if (u(seed, x, z, 2476) < 0.35) w.set(x, g + 1, z, v(u(seed, x, z, 2477) < 0.1 ? Blocks.DEAD_BUSH : Blocks.SHORT_GRASS));
        }
    }

    /** 1930 年代的中庭，正一點一點爛掉。沒有出口。 */
    static final class L171 extends Kit3 {
        static final int P = 128;
        final BlockState stone = v(Blocks.SMOOTH_SANDSTONE), rot = m("rotten_plaster");
        L171() { super("level_171"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 64, F + 1, fd(z, P) * P + 84); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 64, b = fm(z, P) - 64, aa = Math.abs(a), ab = Math.abs(b), H = 74; double dk = nn(seed, x, z, 11, 2481); w.fill(x, F - 6, F - 1, z, STONE);
            if (aa > 34 || ab > 34) {                                                                              // 發綠的走廊，燈一盞一盞往黑裡暗下去
                int c1 = fm(z, 32) - 16, c2 = fm(x, 32) - 16; boolean k1 = Math.abs(c1) <= 2, k2 = Math.abs(c2) <= 2 && fm(fd(x, 32) + fd(z, 64), 2) == 0 || Math.abs(a) <= 2; w.fill(x, F + 1, F + H + 4, z, STONE); if (!k1 && !k2) { if (Math.abs(c1) == 3 || Math.abs(c2) == 3) w.fill(x, F + 1, F + 11, z, dk > 0.68 ? rot : m("green_damask")); if (Math.abs(c1) == 3 && fm(x, 9) == 4) w.fill(x, F + 1, F + 3, z, v(Blocks.DARK_OAK_WOOD)); return; } w.fill(x, F + 1, F + 10, z, AIR); w.set(x, F, z, fm(x, 3) == 0 && fm(z, 3) == 0 ? v(Blocks.GREEN_TERRACOTTA) : v(Blocks.BLACK_WOOL)); w.set(x, F + 11, z, WHITE); int o = k1 ? x : z; if (fm(o, 12) == 0 && (c1 == 0 && k1 || a == 0 && !k1)) { boolean on = u(seed, x, z, 2482) < 0.7; w.set(x, F + 10, z, on ? v(Blocks.VERDANT_FROGLIGHT) : v(Blocks.GRAY_STAINED_GLASS)); w.set(x, F + 5, z, glow(on ? 8 : 0)); } return;
            }
            w.set(x, F, z, fm(fd(x, 2) + fd(z, 2), 2) == 0 ? v(Blocks.LIGHT_BLUE_TERRACOTTA) : v(Blocks.WHITE_TERRACOTTA)); if (dk > 0.8) w.set(x, F, z, v(Blocks.PODZOL)); int m = Math.max(aa, ab), dome = (int) (H - Math.pow(m / 34.0, 4) * 16); w.fill(x, F + dome, F + H + 4, z, m < 13 ? v(dk > 0.6 ? Blocks.GRAY_STAINED_GLASS : Blocks.LIGHT_GRAY_STAINED_GLASS) : stone);
            if (m == 34) { w.fill(x, F + 1, F + H, z, dk > 0.7 ? rot : stone); int s = aa == 34 ? b : a, o = round(s, 12, 24); if (o > 0) { w.fill(x, F + 1, F + o, z, o < 14 ? fm(s, 6) == 0 ? v(Blocks.DARK_OAK_LOG) : v(Blocks.DARK_OAK_PLANKS) : fm(s, 3) == 0 || fm(o, 4) == 0 ? v(Blocks.DARK_OAK_WOOD) : v(Blocks.GRAY_STAINED_GLASS)); if (Math.abs(s) <= 2) w.fill(x, F + 1, F + 7, z, AIR); } int g2 = round(fm(s, 13) - 6, 4, 12); if (g2 > 0) w.fill(x, F + 38, F + 38 + g2, z, v(Blocks.BLACK_STAINED_GLASS)); return; }
            if (m >= 24) { w.set(x, F + 30, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, F + 29, z, stone); if (m == 24) { w.set(x, F + 31, z, v(Blocks.DARK_OAK_FENCE)); } } if (m >= 23 && m <= 25 && pillar(w, x, z, fm(a, 12) == 0 ? 0 : fm(a, 12) < 6 ? fm(a, 12) : fm(a, 12) - 12, fm(b, 12) == 0 ? 0 : fm(b, 12) < 6 ? fm(b, 12) : fm(b, 12) - 12, 2, F + 1, F + 28, stone, Blocks.SANDSTONE_WALL, v(Blocks.CUT_SANDSTONE))) return;
            if (Math.hypot(a, b) < 7) { double d = Math.hypot(a, b); if (d > 5.8) w.set(x, F + 1, z, IRON); else { w.fill(x, F - 6, F, z, AIR); w.set(x, F - 7, z, m("rotten_planks")); } if (a == 0 && b == 0) { hang(w, x, z, F + H - 1, 36, DEAD); } return; } if (dk > 0.76 && u(seed, x, z, 2483) < 0.5) w.set(x, F + 1, z, half(Blocks.SMOOTH_SANDSTONE_SLAB, false)); if (fm(a, 15) == 0 && fm(b, 15) == 0) { w.set(x, F + 8, z, glow(6)); w.set(x, F + 34, z, glow(5)); }
        }
    }

    /** 霧裡的纜椅，每十公尺一張，什麼時候坐上去的已經想不起來。 */
    static final class L172 extends Kit3 {
        static final int P = 120, Y = 140;
        L172() { super("level_172"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, 10) * 10 + 5, Y + 1, fd(z, P) * P + 60); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, P) - 60, i = fm(x, 10) - 5, t = fm(x, 80); if (Math.abs(b) > 12) return;
            boolean up = Math.abs(b) <= 1, down = Math.abs(b - 9) <= 1; int c = up ? b : b - 9;                       // 上行與下行兩條纜繩
            if ((up || down) && c == 0) w.set(x, Y + 12, z, v(Blocks.BLACK_CONCRETE)); if ((up || down) && i >= -1 && i <= 0) { w.set(x, Y, z, m("lift_slat")); if (i == 0) w.set(x, Y + 1, z, seat("seat_wood", WEST)); if (i == -1) w.set(x, Y, z, m("lift_slat")); if (c == 0 && i == 0) w.set(x, Y + 1, z, seat("seat_wood", WEST)); } if ((up || down) && c == 1 && i == 0) { w.fill(x, Y + 2, Y + 11, z, v(Blocks.IRON_BARS)); }
            if (t >= 40 && t <= 42 && b >= 4 && b <= 5) w.fill(x, 0, Y + 15, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (t == 41 && b >= -2 && b <= 11) w.set(x, Y + 14, z, v(Blocks.IRON_BLOCK)); if (t == 41 && (b == 0 || b == 9)) w.set(x, Y + 13, z, v(Blocks.IRON_BLOCK));                    // 支柱往下沒入霧裡，看不到底
        }
    }

    /** 半淹沒的混凝土洞窟，淺黃的燈，一道又一道瀑布。 */
    static final class L173 extends Kit3 {
        static final int P = 128, SEA = F + 4;
        L173() { super("level_173"); }
        static int floor(long seed, int x, int z) { return F - 14 + (int) (nn(seed, x, z, 44, 2491) * 44 + nn(seed, x, z, 11, 2492) * 5); }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 400; i++) { int g = floor(seed, x + i, z); if (g > SEA + 1 && roof(seed, x + i, z) - g > 14 && !fall(seed, x + i, z)) return at(x + i, g + 1, z); } return null; }
        static int roof(long seed, int x, int z) { return F + 14 + (int) (nn(seed, x, z, 60, 2493) * 90 - nn(seed, x, z, 9, 2494) * 9); }
        static boolean fall(long seed, int x, int z) { int cx = fd(x, P), cz = fd(z, P); return Math.hypot(fm(x, P) - 64, fm(z, P) - 64) < 17; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = floor(seed, x, z), r = Math.max(g + 3, roof(seed, x, z)), a = fm(x, P) - 64, b = fm(z, P) - 64, cx = fd(x, P), cz = fd(z, P); BlockState con = nn(seed, x, z, 7, 2495) > 0.6 ? v(Blocks.SMOOTH_STONE) : m("concrete_face"); double d = Math.hypot(a, b);
            if (d < 17) { g = d < 12 ? SEA - 9 : Math.max(g, SEA + 1); r = Math.max(r, F + 74); } w.fill(x, 0, g, z, con); w.fill(x, r, 255, z, con); if (g < SEA) w.fill(x, g + 1, SEA, z, WATER);
            if (d < 17) {                                                                                          // 瀑布：從頂上直直落進封起來的水潭
                int k = ri(seed, cx, cz, 2496, 6); if (b <= -9 && b > -12 && Math.abs(a) <= 6) { if (b == -9) w.fill(x, SEA + 1, r - 1, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); else if (b == -11) { w.fill(x, SEA - 1, r - 1, z, con); if (Math.abs(a) <= 1) w.fill(x, SEA + 1, SEA + 4, z, m("falls_" + (k < 4 ? "bright" : "deep"))); } else w.set(x, SEA, z, con); } if (d > 12) w.set(x, g, z, v(Blocks.SMOOTH_STONE)); if (a == 0 && b == 0) w.set(x, SEA + 8, z, glow(13)); return; }
            if (fm(x, 17) == 8 && fm(z, 17) == 8 && r - g > 6) { w.set(x, r - 1, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, Math.min(r - 2, Math.max(g, SEA) + 6), z, glow(12)); } if (g > SEA && nn(seed, x, z, 5, 2497) > 0.8) w.fill(x, g + 1, g + 1 + ri(seed, x, z, 2498, 3), z, con);
            if (fm(x, 190) == 95 && fm(z, 210) == 105) { w.fill(x, Math.max(g, SEA) + 1, Math.max(g, SEA) + 3, z, m("cave_end")); }
        }
    }

    /** 六百公尺高的蘑菇雲，停在爆炸的那一瞬間。 */
    static final class L174 extends Kit3 {
        static final int P = 1100;
        final BlockState fire = v(Blocks.MAGMA_BLOCK), glowb = v(Blocks.SHROOMLIGHT), ash = v(Blocks.ORANGE_TERRACOTTA), dark = v(Blocks.BROWN_TERRACOTTA);
        L174() { super("level_174"); }
        static int ground(long seed, int x, int z) { return F + 4 + (int) (nn(seed, x, z, 70, 2501) * 14); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 550, sz = fd(z, P) * P + 672; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double r = Math.hypot(fm(x, P) - 550, fm(z, P) - 550), nz = nn(seed, x, z, 18, 2502), n2 = nn(seed, x, z, 7, 2503); w.fill(x, 0, g - 4, z, STONE); w.fill(x, g - 3, g, z, r < 130 ? v(Blocks.BLACK_CONCRETE_POWDER) : r < 200 && nz > 0.5 ? v(Blocks.ORANGE_CONCRETE_POWDER) : v(Blocks.RED_SAND));
            if (r < 90) w.set(x, g, z, n2 > 0.55 ? fire : v(Blocks.BLACK_CONCRETE)); double ring = Math.abs(r - 74); if (ring < 15) { int hh = (int) (Math.sqrt(225 - ring * ring) * (0.9 + nz * 0.6)); w.fill(x, g + 1, g + hh, z, n2 > 0.62 ? glowb : n2 > 0.35 ? ash : dark); }                                           // 底部的塵環
            // 雲柱與傘：外殼是火與灰，裡面是空的
            double cap = 104 + nz * 14; for (int y = g + 1; y < 254; y++) { double t = (y - 176) / 58.0, R = y < 140 ? 23 + 16 * Math.pow(Math.max(0, (60 - y) / 60.0), 2) + 7 * Math.sin(y / 9.0 + nz * 5) : 0; double k = y >= 128 ? Math.sqrt(Math.max(0, 1 - t * t)) * cap * (y < 150 ? 0.9 : 1) : 0; double q = Math.max(R, k); if (r <= q && r > q - 5) { double c = nn(seed, x + y, z - y, 11, 2504); w.set(x, y, z, c > 0.64 ? glowb : c > 0.46 ? fire : c > 0.3 ? ash : dark); } else if (y >= 118 && y < 126 && Math.abs(r - 46) < 7 - Math.abs(y - 122)) w.set(x, y, z, n2 > 0.5 ? ash : glowb); }
            if (r > 140) { int cx = fd(x, 64), cz = fd(z, 64), a = fm(x, 64) - 32, b = fm(z, 64) - 32; double k = u(seed, cx, cz, 2505); if (k < 0.16) { int e = 7 - Math.max(Math.abs(a), Math.abs(b)); if (e == 0) w.fill(x, g + 1, g + 1 + (int) (n(seed, x, z, 5, 2506) * 12), z, mod(ModBlocks.WAREHOUSE_CONCRETE)); if (e > 0 && u(seed, x, z, 2507) < 0.02) w.set(x, g + 1, z, v(Blocks.BARREL)); } else if (k < 0.4 && a == 0 && b == 0) { w.fill(x, g + 1, g + 7 + ri(seed, cx, cz, 2508, 5), z, v(Blocks.STRIPPED_DARK_OAK_LOG)); } else if (u(seed, x, z, 2509) < 0.004) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH)); }
        }
    }

    /** 泛黃照片裡的城。街道、像前廳一樣的走廊、再往下是礦坑：三層都沒有一點聲音。 */
    static final class L175 extends Kit3 {
        static final int B = 56, ST = 96, CO = 62, MI = 30;
        static final Block[] SEPIA = {Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.YELLOW_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.STRIPPED_OAK_WOOD};
        final BlockState road = v(Blocks.BROWN_TERRACOTTA), walk = v(Blocks.SMOOTH_SANDSTONE), glass = v(Blocks.BROWN_STAINED_GLASS), block = m("sepia_cinder");
        L175() { super("level_175"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, B) * B + 7, ST + 1, fd(z, B) * B + 30); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, B), b = fm(z, B), cx = fd(x, B), cz = fd(z, B); w.fill(x, 0, ST - 1, z, v(Blocks.BROWN_TERRACOTTA)); boolean stairCell = fm(cx + 2 * cz, 5) == 0;
            // 礦坑：木架一格一格往前
            int ma = fm(x, 28) - 14, mb = fm(z, 28) - 14; boolean m1 = Math.abs(mb) <= 3 && u(seed, fd(x, 28), fd(z, 28), 2511) < 0.85, m2 = Math.abs(ma) <= 3 && u(seed, fd(x, 28), fd(z, 28), 2512) < 0.6; if (m1 || m2) { int c = m1 ? Math.abs(mb) : Math.abs(ma), o = m1 ? x : z; w.fill(x, MI + 1, MI + 10, z, AIR); w.set(x, MI, z, GRAVEL); if (fm(o, 5) == 0 && !(m1 && m2)) { if (c == 3) w.fill(x, MI + 1, MI + 9, z, v(Blocks.STRIPPED_DARK_OAK_LOG)); w.set(x, MI + 10, z, v(Blocks.STRIPPED_DARK_OAK_LOG)); if (c == 2) w.set(x, MI + 9, z, v(Blocks.DARK_OAK_WOOD)); } else if (c == 1 && !(m1 && m2)) w.set(x, MI + 1, z, m1 ? v(Blocks.RAIL).setValue(net.minecraft.world.level.block.RailBlock.SHAPE, net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST) : v(Blocks.RAIL)); if (fm(o, 20) == 10 && c == 0) { w.set(x, MI + 9, z, LANTERN); w.set(x, MI + 5, z, glow(5)); } if (ma == 0 && mb == 3 && fm(fd(x, 28), 5) == 2 && fm(fd(z, 28), 3) == 1) w.set(x, MI + 1, z, m("mine_dark")); }
            // 走廊層
            int ca = fm(x, 14), cb = fm(z, 14); boolean k1 = cb >= 5 && cb <= 9 && u(seed, fd(x, 14), fd(z, 14), 2513) < 0.8, k2 = ca >= 5 && ca <= 9 && u(seed, fd(x, 14), fd(z, 14), 2514) < 0.7; w.fill(x, CO, CO + 12, z, block); w.set(x, CO, z, fm(x + z, 2) == 0 ? v(Blocks.SMOOTH_SANDSTONE) : v(Blocks.CUT_SANDSTONE)); if (k1 || k2 || ca >= 5 && ca <= 9 && cb >= 5 && cb <= 9) { w.fill(x, CO + 1, CO + 11, z, AIR); if ((ca == 7 || cb == 7) && fm(x + z, 7) == 0) { w.set(x, CO + 12, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, CO + 5, z, glow(11)); } }
            boolean ra = a < 15, rb = b < 15;
            if (stairCell && a >= 5 && a <= 9 && b >= 5 && b <= 9) {                                                 // 好萊塢大道與藤街口：鐵鏈後面的樓梯井
                int e = 2 - Math.max(Math.abs(a - 7), Math.abs(b - 7)); w.set(x, ST, z, walk); if (e > 0) { w.fill(x, MI + 1, ST, z, AIR); if (a == 7 && b == 6) w.fill(x, MI + 1, ST, z, ladder(S)); if (a == 7 && b == 8) { w.set(x, CO, z, walk); } } if (a == 7 && b == 5) w.fill(x, MI + 1, ST, z, block); if (e == 0 && b != 9) w.set(x, ST + 1, z, IRON); if (b == 9 && a == 7) w.set(x, ST + 1, z, m("do_not_enter")); if (e == 0 && Math.abs(a - 7) + Math.abs(b - 7) == 4) w.fill(x, ST + 1, ST + 3, z, IRON); if (e == 0) { w.fill(x, CO + 1, CO + 4, z, AIR); w.fill(x, MI + 1, MI + 4, z, AIR); } return; }
            if (ra || rb) { int c = ra && !rb ? a : rb && !ra ? b : 7, o = ra ? b : a; w.set(x, ST, z, c <= 2 || c >= 12 ? walk : c == 7 && fm(o, 8) < 4 && !(ra && rb) ? v(Blocks.SMOOTH_SANDSTONE) : road); if (c == 2 && fm(o, 21) == 18 && !(ra && rb)) { w.fill(x, ST + 1, ST + 9, z, v(Blocks.SANDSTONE_WALL)); w.set(x, ST + 10, z, v(Blocks.YELLOW_STAINED_GLASS)); } return; }
            int W = B - 15, p = a - 15, q = b - 15, e = Math.min(Math.min(p, W - 1 - p), Math.min(q, W - 1 - q)), H = 18 + (int) (Math.pow(u(seed, cx, cz, 2515), 1.6) * 12) * 10, s = Math.min(p, W - 1 - p) == e ? q : p; H = Math.min(H, 150); int ty = ri(seed, cx, cz, 2516, 3); BlockState skin = v(SEPIA[ri(seed, cx, cz, 2517, 6)]); w.set(x, ST, z, walk);
            for (int y = 1; y <= H; y++) { int set = ty == 1 ? (y > H * 3 / 4 ? 9 : y > H / 2 ? 4 : 0) : ty == 2 && y > H - 14 ? 8 : 0, i = e - set, f = fm(y, 8); if (i < 0) continue; if (i == 0) w.set(x, ST + y, z, y < 8 ? fm(s, 9) > 1 && y < 6 ? glass : v(Blocks.CUT_SANDSTONE) : f > 2 && f < 7 && fm(s, 4) > 1 ? glass : skin); else if (f == 0 || y == H) w.set(x, ST + y, z, walk); } if (e == 0 && Math.abs(s - W / 2) <= 1) w.fill(x, ST + 1, ST + 4, z, AIR);
            if (e > 1 && fm(p, 9) == 4 && fm(q, 9) == 4) w.set(x, ST + 5, z, glow(9)); if (p == 6 && q == 6 && H > 10) w.fill(x, ST + 1, ST + (ty == 0 ? H - 1 : H / 2 - 2), z, ladder(EAST)); if (p == 5 && q == 6 && H > 10) w.fill(x, ST + 1, ST + (ty == 0 ? H - 1 : H / 2 - 2), z, walk); if (e > 1 && fm(p, 9) == 6 && fm(q, 9) == 6) w.set(x, ST + 1, z, m("table_wood"));
        }
    }

    private Hundreds6() {}
}
