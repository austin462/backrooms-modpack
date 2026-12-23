package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Level 71–80：照 wikidot 的描述與圖片重做。 */
final class Seventies {
    /** 地下虛空：身後那道石頭門洞關上之後，就只剩黑暗。 */
    static final class L71 extends Kit2 {
        static final int P = 256;

        L71() { super("level_71"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 128, F + 1, fd(z, P) * P + 128); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, P) - 128, dz = fm(z, P) - 128;
            w.fill(x, F - 1, F, z, BLACK); w.fill(x, 200, 201, z, BLACK);                // 看不到的頂（少了它，整層都會被當成「結構外面」）
            if (dz >= 4 && dz <= 7 && Math.abs(dx) <= 6) {                               // 剪影背後的石門：已經封死
                boolean open = Math.abs(dx) <= 1 && dz == 4;
                w.fill(x, F + 1, F + (open ? 5 : 11), z, open ? AIR : v(Blocks.STONE_BRICKS)); if (open) w.fill(x, F + 6, F + 11, z, v(Blocks.STONE_BRICKS));
                if (dx == 0 && dz == 5) w.fill(x, F + 1, F + 4, z, v(Blocks.GRAY_CONCRETE));
                if (open && dx == 0) w.set(x, F + 5, z, glow(5));
            }
            // 塌在黑暗裡的東西：柱子、階梯、沒有通往任何地方的門框
            int cx = fd(x, 40), cz = fd(z, 40), a = fm(x, 40) - 20, b = fm(z, 40) - 20, k = ri(seed, cx, cz, 901, 9);
            if (Math.abs(dx) < 24 && Math.abs(dz) < 24) return;
            if (k == 0 && Math.abs(a) <= 3 && Math.abs(b) <= 3) w.fill(x, F + 1, F + 60, z, BLACK);
            if (k == 1 && Math.abs(a) <= 2 && b >= 0 && b < 14) w.fill(x, F + 1, F + 1 + b, z, v(Blocks.GRAY_CONCRETE));
            if (k == 2 && b == 0 && Math.abs(a) <= 2) { if (Math.abs(a) == 2) w.fill(x, F + 1, F + 6, z, v(Blocks.STONE_BRICKS)); w.set(x, F + 6, z, v(Blocks.STONE_BRICKS)); }
            if (k == 3 && Math.hypot(a, b) < 9 && Math.hypot(a, b) > 3) w.set(x, F, z, v(Blocks.GRAY_CONCRETE_POWDER));
        }
    }

    /** 落阱：冰冷鹹水池、長滿螢光蘑菇的裂縫、窄到只能擠過去的岩縫。 */
    static final class L72 extends Kit2 {
        final BlockState rock = v(Blocks.DEEPSLATE), tuff = v(Blocks.TUFF), mud = v(Blocks.MUD);

        L72() { super("level_72"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, CC) * CC + 48, F + 1, fd(z, CC) * CC + 40); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, CC) - 48, b = fm(z, CC) - 48; double c = Math.hypot(a, b);
            BlockState st = nn(seed, x, z, 11, 911) > 0.5 ? rock : tuff;
            w.fill(x, 10, F - 6, z, st);
            boolean mire = nn(seed, x, z, 150, 912) > 0.6;
            double o = cave(seed, x, z, 17, 913);                                       // 細碎、狹窄
            if (c < 7) {                                                                // 從上面掉進來的鹹水池
                w.fill(x, F - 5, F, z, st);
                if (c < 5) { w.fill(x, F - 4, F, z, WATER); }
                w.fill(x, F + 60, F + 62, z, st); if (a == 0 && b == 0) w.set(x, F + 12, z, glow(9)); return;
            }
            w.fill(x, F - 5, F - 1, z, st); w.set(x, F, z, mire ? mud : st);
            int hgt = o <= 0 ? 0 : o < 0.05 ? 2 : 3 + (int) (nn(seed, x, z, 9, 914) * 30);
            // 「擠壓」：兩格寬以下、很高的裂縫；盡頭的懸崖上有寺院的平台
            if (b >= -30 && b <= -27 && a > 8 && a < 44) hgt = Math.max(hgt, Math.abs(b + 28 + Math.sin(a / 4.0)) < 0.9 ? 24 : 0);
            if (a >= 38 && a <= 46 && b >= -34 && b <= -22) { hgt = 30; if (a >= 44) { w.fill(x, F + 1, F + 13, z, m("temple_stone")); hgt = 30; } if (a == 43) w.fill(x, F + 1, F + 13, z, ladder(WEST)); if (a == 41 && b == -28) w.set(x, F + 7, z, glow(9)); }
            if (hgt == 0) { w.fill(x, F + 1, F + 62, z, st); return; }
            w.fill(x, F + hgt + 1, F + 62, z, st);
            if (mire && o > 0.03 && nn(seed, x, z, 13, 915) > 0.5) { w.fill(x, 14, F, z, WATER); w.set(x, 13, z, mud); return; }                  // 泥沼：底下有隧道
            if (hgt > 4 && a < 38) {
                double q = u(seed, x, z, 916);
                if (q < 0.10) { w.set(x, F + 1, z, m("glow_shroom")); } else if (q < 0.112) w.set(x, F + 1, z, v(Blocks.COBBLED_DEEPSLATE)); else if (q < 0.1135) w.chest(x, F + 1, z, S, h(seed, x, z, 917));
                if (u(seed, x, z, 918) < 0.03) w.set(x, F + hgt, z, v(Blocks.SHROOMLIGHT));
            }
        }
    }

    /** 紅壤：永恆滿月下的紅土孤島，最高處是一座巨大的哥德式銀色城堡。 */
    static final class L73 extends Kit2 {
        static final int P = 1024, R = 330;
        final BlockState soil = m("red_soil"), silver = m("silver_brick"), banner = m("heart_banner"), roof = v(Blocks.DEEPSLATE_TILES), slab = v(Blocks.POLISHED_DEEPSLATE), win = v(Blocks.ORANGE_STAINED_GLASS);

        L73() { super("level_73"); }

        static int ground(long seed, int x, int z) {
            double dx = fm(x, P) - P / 2.0, dz = fm(z, P) - P / 2.0, d = Math.hypot(dx, dz) + (nn(seed, x, z, 90, 921) - 0.5) * 110;
            if (Math.hypot(dx, dz) < 74) return F + 58;
            double t = Math.max(-0.12, 1 - d / R);
            return F + 14 + (int) (t * 42 + Math.max(0, t) * nn(seed, x, z, 40, 922) * 16) - (Math.hypot(dx, dz) < 74 ? 0 : 1);
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + P / 2, sz = fd(z, P) * P + P / 2 + 240; return at(sx, Math.max(ground(seed, sx, sz), F + 14) + 1, sz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), sea = F + 13, dx = fm(x, P) - P / 2, dz = fm(z, P) - P / 2;
            double d = Math.hypot(dx, dz);
            boolean road = Math.abs(dx - Math.sin(dz / 40.0) * (dz > 90 ? 10 : 0)) <= 3 && dz > 60 && dz < 250;
            if (dx == 0 && dz == 240) g = Math.max(g, F + 14);
            w.set(x, 0, z, BEDROCK); w.fill(x, Math.max(1, g - 9), g - 1, z, soil); w.set(x, g, z, road && g > sea ? v(Blocks.COBBLED_DEEPSLATE) : soil);
            if (g < sea) { w.fill(x, g + 1, sea, z, WATER); return; }
            if (d < 76) { castle(w, x, z, dx, dz, d, F + 58, seed); return; }
            if (!road && Outdoor2.tree(w, x, z, g, 11, 10, d < 100 ? 0 : 0.4, Blocks.DARK_OAK_LOG, AIR, seed, 923, (p, q) -> ground(seed, p, q))) return;
            if (road && fm(dz, 26) == 0 && Math.abs(dx) == 3) { w.fill(x, g + 1, g + 3, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, g + 4, z, v(Blocks.SOUL_LANTERN)); }
        }

        void castle(Writer w, int x, int z, int dx, int dz, double d, int y, long seed) {
            int ax = Math.abs(dx), az = Math.abs(dz);
            w.fill(x, y - 14, y, z, slab);
            int r = Math.max(ax, az);
            if (r > 58) return;
            if (r >= 54) {                                                              // 又薄又高的外牆與敞開的門樓
                boolean tower = ax >= 48 && az >= 48;
                w.fill(x, y + 1, y + (tower ? 58 : 34 + (fm(dx + dz, 4) < 2 ? 2 : 0)), z, silver);
                if (dz > 0 && ax <= 5) { int arch = 12 - ax * ax / 5; w.fill(x, y + 1, y + arch, z, AIR); if (ax <= 5 && r == 58) w.set(x, y + 20, z, banner); }
                return;
            }
            if (ax >= 48 && az >= 48) { spire(w, x, z, ax - 53, az - 53, y, 58, seed); return; }
            // 主堡：三段拱廊的大廳
            if (ax <= 34 && az <= 40) {
                boolean e = ax == 34 || az == 40; int hTop = 46 - (int) (Math.pow(ax / 34.0, 2) * 14);
                int nave = ax <= 14 ? 34 - ax * ax / 14 : 20 - Math.abs(ax - 24) * Math.abs(ax - 24) / 10;
                w.set(x, y, z, ax <= 2 ? v(Blocks.RED_CONCRETE) : fm(dx, 6) == 0 || fm(dz, 6) == 0 ? v(Blocks.POLISHED_DEEPSLATE) : v(Blocks.POLISHED_DIORITE));
                w.fill(x, y + hTop, y + hTop + 8 - (int) (ax * 0.22), z, roof);
                if (e) {
                    w.fill(x, y + 1, y + hTop, z, silver);
                    int t = ax == 34 ? dz : dx;
                    if (fm(t, 9) >= 3 && fm(t, 9) <= 5 && !(az == 40 && ax < 6)) w.fill(x, y + 7, y + (fm(t, 9) == 4 ? 22 : 20), z, win);       // 橙色燈光的長窗
                    if (fm(t, 9) == 4 && !(az == 40 && ax < 6)) w.set(x, y + 12, z, v(Blocks.SHROOMLIGHT));
                    if (dz == 40 && ax <= 3) w.fill(x, y + 1, y + 9 - ax, z, AIR);
                    return;
                }
                w.fill(x, y + nave, y + hTop, z, silver);
                if (ax >= 14 && ax <= 15 && fm(dz, 13) <= 1) { w.fill(x, y + 1, y + nave, z, silver); if (ax == 14) w.fill(x, y + 9, y + 13, z, banner); }
                if (dx == 0 && fm(dz, 13) == 6) { w.fill(x, y + 18, y + nave - 1, z, v(Blocks.CHAIN)); w.set(x, y + 17, z, v(Blocks.SHROOMLIGHT)); }
                if (ax == 24 && fm(dz, 13) == 6) { w.set(x, y + 8, z, glow(12)); }
                if (dz < -30 && ax <= 6) { w.set(x, y + 1, z, v(Blocks.POLISHED_DEEPSLATE)); if (dz == -36 && ax <= 1) { w.set(x, y + 2, z, silver); if (dz == -36 && ax == 0) w.set(x, y + 2, z, seat("seat_red", S)); } if (dz == -38 && ax <= 3) w.fill(x, y + 2, y + 9, z, banner); }
                if (ax >= 4 && ax <= 10 && dz > -20 && dz < 30 && fm(dz, 7) == 2) w.set(x, y + 1, z, m("table_wood"));
                if (ax >= 4 && ax <= 10 && dz > -20 && dz < 30 && (fm(dz, 7) == 1 || fm(dz, 7) == 3) && fm(dx, 2) == 0) w.set(x, y + 1, z, seat("seat_wood", fm(dz, 7) == 1 ? S : N));
                if (ax >= 28 && ax <= 30 && fm(dz, 6) <= 1 && ax < 30) w.set(x, y + 1, z, bed(Blocks.RED_BED, ax == 0 ? EAST : dx > 0 ? EAST : WEST, ax == 29));      // 他的「孩子們」睡的地方
                if (ax == 32 && fm(dz, 12) == 5) w.chest(x, y + 1, z, dx > 0 ? WEST : EAST, h(seed, x, z, 924));
                return;
            }
            if (az >= 41 && az <= 47 && ax >= 26 && ax <= 34) { spire(w, x, z, ax - 30, az - 44, y, 72, seed); return; }
            if (fm(dx, 15) == 0 && fm(dz, 15) == 0) { w.fill(x, y + 1, y + 3, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, y + 4, z, LANTERN); }
        }

        void spire(Writer w, int x, int z, int a, int b, int y, int top, long seed) {
            double r = Math.hypot(a, b); if (r > 5.4) return;
            if (r > 3.8) { w.fill(x, y + 1, y + top, z, silver); if (fm(a + b, 5) == 0) for (int k = 12; k < top; k += 12) w.fill(x, y + k, y + k + 3, z, win); }
            for (int k = 0; k < 22; k++) if (r <= 5.4 * (1 - k / 22.0)) w.set(x, y + top + 1 + k, z, roof);
        }
    }

    /** 舞台驚魂：二十排座位的劇院，每五排一扇門通往繞不出去的走廊。唯一的出口是舞台上的活板門。 */
    static final class L74 extends Kit2 {
        static final int W = 120, D = 112, H = 34;
        final BlockState wall = m("maroon_wall"), brick = v(Blocks.BRICKS), tile = v(Blocks.WHITE_TERRACOTTA), wood = v(Blocks.STRIPPED_DARK_OAK_WOOD), red = v(Blocks.RED_WOOL);

        L74() { super("level_74"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, W) * W + 60, F + 1, fd(z, D) * D + 42); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, W), b = fm(z, D), cx = fd(x, W), cz = fd(z, D);
            w.fill(x, F - 6, F - 1, z, STONE); w.set(x, F, z, red);
            boolean theatre = a >= 20 && a <= 100 && b >= 8 && b <= 104;
            if (!theatre) { hallway(w, x, z, a, b, seed); return; }
            int p = a - 60, ap = Math.abs(p), q = b - 8;
            int slope = q >= 34 ? F + (q - 34) / 3 / 2 : F;                              // 每排 3 格
            int ceil = F + H - (int) (Math.pow(ap / 40.0, 2) * 8);
            w.fill(x, ceil, ceil + 2, z, wall); w.fill(x, F, slope, z, STONE); w.set(x, slope, z, fm(ap, 40) > 36 || ap <= 1 ? red : v(Blocks.RED_TERRACOTTA));
            if (ap == 40 || q == 0 || q == 96) {
                w.fill(x, slope + 1, ceil, z, wall); if (fm(q, 12) == 3) w.fill(x, slope + 1, ceil, z, wood);
                if (ap == 40 && q >= 36 && fm(q - 36, 15) == 6) w.fill(x, slope + 1, slope + 3, z, AIR);                                        // 每五排一扇門
                if (ap == 40 && q >= 36 && fm(q - 36, 15) == 6) w.set(x, slope + 4, z, SIGN);
                return;
            }
            if (q < 26) {                                                               // 舞台、紅色布幕、凳子、活板門
                w.fill(x, F, F + 3, z, wood);
                if (q == 25 && ap > 24 || q == 2) w.fill(x, F + 4, ceil - 1, z, fm(p, 3) == 0 ? v(Blocks.RED_CONCRETE) : red);
                if (q == 25 && ap <= 24) w.fill(x, F + 22, ceil - 1, z, red);
                if (p == 0 && q == 14) w.set(x, F + 4, z, seat("seat_wood", S));
                if (ap == 9 && q == 12) w.set(x, F + 3, z, m("stage_trap"));
                if (p == 0 && q == 16) { w.set(x, F + 20, z, v(Blocks.PEARLESCENT_FROGLIGHT)); w.set(x, F + 9, z, glow(15)); }
                return;
            }
            if (q < 30) { if (ap <= 2) w.fill(x, F + 1, F + (30 - q) > F + 3 ? F + 3 : F + 30 - q, z, wood); return; }
            if (fm(p, 16) == 8 && fm(q, 16) == 8) { w.set(x, ceil - 1, z, BULB); w.set(x, slope + 9, z, glow(8)); }
            if (q >= 34 && fm(q - 34, 3) == 1 && ap > 2 && ap < 36) w.set(x, slope + 1, z, seat("seat_red", N));
        }

        /** 迴圈的走廊：爆米花機、海報、樓梯、電梯。 */
        void hallway(Writer w, int x, int z, int a, int b, long seed) {
            int H2 = 11; boolean br = u(seed, fd(x, W), fd(z, D), 931) < 0.5;
            w.set(x, F, z, fm(x + z, 2) == 0 ? v(Blocks.RED_TERRACOTTA) : v(Blocks.BLACK_TERRACOTTA)); w.fill(x, F + H2, F + H2 + 1, z, STONE);
            int ra = Math.min(a >= 101 ? a - 101 : a + 19, 38), rb = b < 8 ? b : b - 105 + 8;      // 南北向走廊 39 寬、東西向 15 寬
            boolean ns = a < 20 || a > 100, ew = b < 8 || b > 104;
            if (ns && !ew) {
                boolean wl = ra == 9 || ra == 29;
                if (wl) { w.fill(x, F + 1, F + H2 - 1, z, br ? brick : tile); if (fm(b, 18) >= 8 && fm(b, 18) <= 10) w.fill(x, F + 1, F + 4, z, AIR); else if (fm(b, 9) == 2) w.fill(x, F + 2, F + 3, z, m("party_poster")); return; }
                if (ra > 9 && ra < 29) {
                    int rm = fd(b, 18), k = ri(seed, fd(x, W), rm + 9 * fd(z, D), 932, 4), t = fm(b, 18);
                    if (t == 0) { w.fill(x, F + 1, F + H2 - 1, z, br ? tile : brick); return; }
                    if (k == 0 && ra >= 14 && ra <= 24 && t == 5) { w.set(x, F + 1, z, v(Blocks.RED_CONCRETE)); w.set(x, F + 2, z, fm(ra, 2) == 0 ? v(Blocks.YELLOW_WOOL) : GLASS); w.set(x, F + 3, z, v(Blocks.RED_CONCRETE)); }   // 爆米花機
                    if (k == 1 && t >= 6 && t <= 9 && ra >= 16 && ra <= 26) w.fill(x, F + 1, F + ra - 15, z, wood);
                    if (k == 2 && t == 14 && (ra == 15 || ra == 23)) { w.fill(x, F + 1, F + 2, z, v(Blocks.IRON_BLOCK)); }
                    if (u(seed, x, z, 933) < 0.001) w.chest(x, F + 1, z, S, h(seed, x, z, 934));
                }
            }
            if ((ns && (ra == 4 || ra == 19 || ra == 34) && fm(b, 14) == 7) || (ew && rb == 7 && fm(a, 14) == 7)) { w.set(x, F + H2 - 1, z, u(seed, x, z, 935) < 0.65 ? BULB : FLICKER); w.set(x, F + 4, z, glow(6)); }
        }
    }

    /** 閾限（沙室）：灌滿黃沙的房間，牆面上白下青，光像陽光一樣從窗戶斜照進來。 */
    static final class L75 extends Kit2 {
        static final int C = 26, H = 13;
        final BlockState teal = m("teal_plaster"), pale = m("pale_plaster"), door = v(Blocks.WHITE_TERRACOTTA), sand = SAND;

        L75() { super("level_75"); }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, C) * C + 13, sz = fd(z, C) * C + 13; return at(sx, sand(seed, sx, sz) + 1, sz); }

        static boolean play(int cx, int cz, long seed) { return u(seed, fd(cx, 5), fd(cz, 5), 941) < 0.16; }
        static boolean clean(int cx, int cz, long seed) { return u(seed, cx, cz, 942) < 0.07; }

        static int sand(long seed, int x, int z) {
            int cx = fd(x, C), cz = fd(z, C); if (clean(cx, cz, seed)) return F;
            int a = fm(x, C), b = fm(z, C), e = Math.min(Math.min(a, C - a), Math.min(b, C - b));
            boolean gate = Math.abs(a - 13) <= 3 || Math.abs(b - 13) <= 3;
            return F + (gate && e < 6 ? 1 : (int) (1 + nn(seed, x, z, 9, 943) * (e < 6 ? 6 : 3)));
        }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C), b = fm(z, C);
            boolean clean = clean(cx, cz, seed), play = play(cx, cz, seed);
            int s = sand(seed, x, z);
            w.fill(x, F - 2, F - 1, z, STONE); w.set(x, F, z, v(Blocks.SPRUCE_PLANKS)); if (!clean) w.fill(x, F, s, z, play ? SNOW : sand);
            boolean wl = a <= 1 || b <= 1, corr = u(seed, cx, 7, 944) < 0.3;
            if (play) {                                                                 // 夜裡下雪的遊樂場
                w.fill(x, F + 40, F + 41, z, v(Blocks.ORANGE_TERRACOTTA));
                if (a == 13 && b == 13) { w.fill(x, F + 1, F + 8, z, v(Blocks.IRON_BARS)); w.set(x, F + 9, z, v(Blocks.OCHRE_FROGLIGHT)); }
                if (Math.abs(a - 6) <= 1 && b >= 4 && b <= 12) w.set(x, s + 1 + (b - 4) / 2, z, v(Blocks.RED_CONCRETE));
                if (b == 20 && (a == 5 || a == 11 || a == 17)) w.fill(x, s + 1, s + 6, z, v(Blocks.BLUE_CONCRETE)); if (b == 20 && a >= 5 && a <= 17) w.set(x, s + 6, z, v(Blocks.BLUE_CONCRETE));
                boolean border = wl && !(play(fd(x - 2, C), fd(z - 2, C), seed)); if (border) { w.fill(x, F + 1, F + 40, z, v(Blocks.BLACK_TERRACOTTA)); if (Math.abs((a <= 1 ? b : a) - 13) <= 2) w.fill(x, s + 1, s + 6, z, AIR); }
                return;
            }
            w.fill(x, F + H, F + H + 1, z, v(Blocks.SPRUCE_PLANKS));
            if (wl) {
                int t = a <= 1 ? b : a;
                BlockState low = u(seed, fd(cx, 3), fd(cz, 3), 945) < 0.12 ? v(Blocks.RED_TERRACOTTA) : teal;
                w.fill(x, F + 1, F + 6, z, low); w.fill(x, F + 7, F + H - 1, z, pale);
                if (a <= 1 && b <= 1) return;
                int o = Math.abs(t - 13);
                if (o <= 3) { w.fill(x, s + 1, F + 8, z, o == 3 ? door : AIR); w.set(x, F + 9, z, door);
                    if (clean && o <= 3 && (a == 1 || b == 1)) { w.fill(x, F + 1, F + 8, z, door); if (o == 0) { BlockState d = door("white"); if (d != null) putDoor(w, x, F + 1, z, d); } if (o == 2) w.fill(x, F + 1, F + 3, z, AIR); }
                } else if (t >= 19 && t <= 22 && (a == 1 || b == 1) && u(seed, cx * 2L + (a <= 1 ? 1 : 0), cz, 946) < 0.22) w.fill(x, F + 5, F + 10, z, m("false_window"));
                return;
            }
            if (a == 13 && b == 13) w.set(x, F + H - 1, z, DEAD);
            if (fm(a, 9) == 4 && fm(b, 9) == 4) w.set(x, F + 7, z, glow(u(seed, cx, cz, 947) < 0.7 ? 13 : 8));
            if (clean) { furnish(w, x, z, a - 2, b - 2, C - 2, C - 2, F, "living", seed); return; }
            int k = ri(seed, cx, cz, 948, 8);
            if (k == 0 && a >= 9 && a <= 12 && b >= 16 && b <= 18) w.set(x, s + 1, z, a == 9 || a == 12 || b == 16 || b == 18 ? half(Blocks.SMOOTH_QUARTZ_SLAB, false) : AIR);                                                  // 陷在沙裡的浴缸
            if (k == 1 && u(seed, x, z, 949) < 0.02) w.set(x, s + 1, z, v(new net.minecraft.world.level.block.Block[]{Blocks.RED_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.JACK_O_LANTERN}[ri(seed, x, z, 950, 4)]));   // 玩具
            if (u(seed, x, z, 951) < 0.0008) w.chest(x, s + 1, z, S, h(seed, x, z, 952));
        }
    }

    /** 查伍德丘陵：亞熱帶的梯田茶園與雲霧，立著中南大羚的石像。 */
    static final class L76 extends Kit2 {
        static final int P = 256;
        final BlockState tea = leaf(Blocks.AZALEA_LEAVES), stone = v(Blocks.STONE_BRICKS);
        final House cabin = new House(16, 14, 1, 6, v(Blocks.STRIPPED_SPRUCE_WOOD), v(Blocks.SPRUCE_PLANKS), v(Blocks.DARK_OAK_PLANKS), GLASS, LANTERN, "kitchen", "bed", "store");

        L76() { super("level_76"); }

        static double raw(long seed, int x, int z) { return nn(seed, x, z, 130, 961) * 92; }
        static int ground(long seed, int x, int z) { return F + 6 + (int) (raw(seed, x, z) / 4) * 4; }     // 四格一階的梯田

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 60, sz = fd(z, P) * P + 60; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P);
            double fr = raw(seed, x, z) / 4 - Math.floor(raw(seed, x, z) / 4);
            boolean edge = Math.min(Math.min(ground(seed, x + 1, z), ground(seed, x - 1, z)), Math.min(ground(seed, x, z + 1), ground(seed, x, z - 1))) < g;
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 8, g - 1, z, DIRT); w.set(x, g, z, GRASS);
            // 木屋：先整平地基
            if (a >= 78 && a < 94 && b >= 70 && b < 84) { int y = ground(seed, cx * P + 86, cz * P + 85); w.fill(x, y - 10, y, z, v(Blocks.COBBLESTONE)); w.fill(x, y + 1, y + 30, z, AIR); house(w, x, z, a - 78, b - 70, y, cabin, null, seed); return; }
            if (a == 100 && b == 80) { w.set(x, g, z, WATER); return; }
            if (Math.abs(a - 100) <= 1 && Math.abs(b - 80) <= 1) { w.set(x, g + 1, z, v(Blocks.COBBLESTONE_WALL)); return; }
            // 泥土路（可以推車）與丘陵深處的礫石小徑
            int rx = (int) (Math.sin(b / 256.0 * Math.PI * 2) * 22) + 60, gz = (int) (Math.sin(a / 256.0 * Math.PI * 4) * 12) + 190;
            boolean dirt = Math.abs(a - rx) <= 2, grav = Math.abs(b - gz) <= 1 && u(seed, cx, cz, 962) < 0.4;
            if (dirt || grav) {
                w.set(x, g, z, dirt ? v(Blocks.DIRT_PATH) : v(Blocks.GRAVEL));
                if (edge) w.set(x, g, z, dirt ? v(Blocks.COARSE_DIRT) : v(Blocks.GRAVEL));
                int lo = fr < 0.12 ? 0 : fr > 0.40 ? 0 : 0; int up = Math.max(Math.max(ground(seed, x + 3, z), ground(seed, x - 3, z)), Math.max(ground(seed, x, z + 3), ground(seed, x, z - 3)));
                if (up > g) { int dist = 4; for (int i = 1; i <= 3; i++) if (Math.max(Math.max(ground(seed, x + i, z), ground(seed, x - i, z)), Math.max(ground(seed, x, z + i), ground(seed, x, z - i))) > g) { dist = i; break; } w.fill(x, g + 1, g + 4 - dist, z, dirt ? v(Blocks.COARSE_DIRT) : DIRT); w.set(x, g + 4 - dist, z, dirt ? v(Blocks.COARSE_DIRT) : v(Blocks.GRAVEL)); }     // 階梯之間的坡
                if (dirt && a == rx && fm(b, 64) == 40) { w.set(x, g + 1, z, v(Blocks.COMPOSTER)); }
                return;
            }
            boolean grove = nn(seed, x, z, 70, 963) > 0.66;
            if (grove) {
                int sx = cx * P + 170, sz = cz * P + 60;
                saola(w, x, z, x - fd(x, 48) * 48 - 24, z - fd(z, 48) * 48 - 24, ground(seed, fd(x, 48) * 48 + 24, fd(z, 48) * 48 + 24), g, seed);
                Outdoor2.tree(w, x, z, g, 9, 11, Math.hypot(fm(x, 48) - 24, fm(z, 48) - 24) < 8 ? 0 : 0.6, Blocks.JUNGLE_LOG, leaf(Blocks.JUNGLE_LEAVES), seed, 964, (p, q) -> ground(seed, p, q));
                return;
            }
            if (Math.hypot(a - 210, b - 120) < 7 && u(seed, cx, cz, 965) < 0.4) { if (b == 120 && (Math.abs(a - 210) == 3)) w.fill(x, g + 1, g + 6, z, v(Blocks.WEATHERED_COPPER)); if (b == 120 && Math.abs(a - 210) < 3) w.set(x, g + 7 - (Math.abs(a - 210) == 2 ? 1 : 0), z, v(Blocks.WEATHERED_COPPER)); if (b == 120 && Math.abs(a - 210) <= 2) w.set(x, g, z, v(Blocks.WEATHERED_COPPER)); return; }
            if (g < F + 26) { if (!edge) { w.fill(x, g - 1, g, z, WATER); w.set(x, g - 2, z, DIRT); if (u(seed, x, z, 966) < 0.06) w.set(x, g + 1, z, v(Blocks.LILY_PAD)); } return; }                                                                  // 谷底的水池
            if (edge) w.fill(x, g - 3, g, z, u(seed, x, z, 967) < 0.5 ? v(Blocks.MOSS_BLOCK) : GRASS);
            else if (fm((int) (raw(seed, x, z) * 1.0), 2) == 0 || fr > 0.5 && fm(x + z, 3) != 0) w.set(x, g + 1, z, tea);                                               // 一排排的茶樹
        }

        void saola(Writer w, int x, int z, int a, int b, int y, int g, long seed) {
            if (Math.abs(a) > 3 || Math.abs(b) > 5) return;
            w.fill(x, Math.min(g, y) - 2, y, z, stone); w.fill(x, y + 1, y + 14, z, AIR);
            boolean leg = Math.abs(a) == 1 && (b == -2 || b == 3);
            if (leg) w.fill(x, y + 1, y + 4, z, STONE);
            if (Math.abs(a) <= 1 && b >= -3 && b <= 4) w.fill(x, y + 5, y + 7, z, STONE);
            if (Math.abs(a) <= 1 && (b == -4 || b == -5)) w.fill(x, y + 7, y + 9, z, STONE);
            if (Math.abs(a) == 1 && b == -4) w.fill(x, y + 1, y + 13, z, b == -4 ? m("saola_horn") : STONE);       // 角一路垂到手碰得到的地方
        }
    }

    /** 哦，謝南多厄：又高又陡的青翠丘陵，谷裡全是霧；外圍是永夜的闊葉林。 */
    static final class L77 extends Kit2 {
        static final int P = 1600, MID = 300;
        final BlockState fallen = v(Blocks.PODZOL);
        final House manor = new House(40, 28, 3, 6, v(Blocks.BRICKS), DOAK, v(Blocks.DEEPSLATE_TILES), GLASS, LANTERN, "living", "kitchen", "store", "bed", "office", "bath", "bed", "bed", "store");

        L77() { super("level_77"); }

        static double mid(int x, int z) { return Math.hypot(fm(x, P) - P / 2.0, fm(z, P) - P / 2.0); }
        static int ground(long seed, int x, int z) {
            double m = mid(x, z), hills = Math.pow(nn(seed, x, z, 80, 971), 1.3) * 84, t = Math.min(1, Math.max(0, (m - 40) / 50));
            return F + 6 + (int) ((m < MID ? hills : hills * Math.max(0.35, 1 - (m - MID) / 200)) * t + 24 * (1 - t));
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + P / 2, sz = fd(z, P) * P + P / 2 + 30; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), dx = fm(x, P) - P / 2, dz = fm(z, P) - P / 2; double m = mid(x, z);
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 7, g - 1, z, DIRT);
            boolean forest = m + nn(seed, x, z, 30, 972) * 40 > MID;
            w.set(x, g, z, forest ? fallen : GRASS);
            if (Math.abs(dx) < 20 && dz >= -20 && dz < 8 || Math.abs(dx) <= 21 && dz >= -21 && dz <= 8) { house(w, x, z, dx + 20, dz + 20, g, manor, null, seed); return; }
            if (forest) {                                                               // 樹冠上再蓋一層：林子裡永遠是夜晚
                w.fill(x, F + 118, F + 119, z, BLACK);
                if (Outdoor2.tree(w, x, z, g, 7, 16, 0.75, Blocks.DARK_OAK_LOG, leaf(Blocks.DARK_OAK_LEAVES), seed, 973, (p, q) -> ground(seed, p, q))) return;
                double q = u(seed, x, z, 974);
                if (nn(seed, x, z, 22, 975) > 0.68 && q < 0.35) w.fill(x, g + 1, g + 1 + ri(seed, x, z, 976, 7), z, v(Blocks.COBWEB));       // 某種東西結的網
                else if (q < 0.03) w.set(x, g + 1, z, v(Blocks.FERN)); else if (q < 0.0302) w.chest(x, g + 1, z, S, h(seed, x, z, 977));
            } else if (u(seed, x, z, 978) < 0.12) w.set(x, g + 1, z, v(u(seed, x, z, 979) < 0.9 ? Blocks.SHORT_GRASS : Blocks.OXEYE_DAISY));
            else if (u(seed, fd(x, 40), fd(z, 40), 980) < 0.3 && (fm(x, 40) == 20) && m > 60) w.set(x, g + 1, z, v(Blocks.OAK_FENCE));
        }
    }

    /** 太空站：四向延伸的艙段，沒有重力；某些艙板底下露出黃色的壁紙。 */
    static final class L78 extends Kit2 {
        static final int P = 56, CY = F + 6;
        final BlockState wall = m("station_wall"), panel = m("station_console"), star = v(Blocks.BLACK_CONCRETE), pad = v(Blocks.YELLOW_CONCRETE), yellow = ModBlocks.st(ModBlocks.YELLOW_WALLPAPER);

        L78() { super("level_78"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 28, CY - 6, fd(z, P) * P + 28); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, P), cz = fd(z, P), dx = fm(x, P) - 28, dz = fm(z, P) - 28, ax = Math.abs(dx), az = Math.abs(dz);
            // 外面是真空與星星
            for (int y : new int[]{F - 24, F + 40}) w.set(x, y, z, star);
            if (u(seed, x, z, 991) < 0.006) w.set(x, u(seed, x, z, 992) < 0.5 ? F - 24 : F + 40, z, v(Blocks.SEA_LANTERN));
            double r = Math.hypot(dx, dz);
            if (r <= 12) { node(w, x, z, dx, dz, r, cx, cz, seed); return; }
            boolean ew = az <= 5, ns = ax <= 5; if (!ew && !ns) return;
            int t = ew ? dz : dx, s = ew ? dx : dz;                                      // 圓筒艙段，半徑 5
            int k = ri(seed, ew ? (dx > 0 ? cx : cx - 1) * 2L : cx * 2L + 1, ew ? cz : (dz > 0 ? cz : cz - 1), 993, 6);
            for (int dy = -6; dy <= 6; dy++) {
                double d = Math.hypot(t, dy); if (d > 5.9) continue;
                int y = CY + dy;
                if (d > 4.7) { boolean peel = nn(seed, x + z, y, 6, 994) > 0.74; w.set(x, y, z, peel ? yellow : fm(s, 9) == 0 ? v(Blocks.LIGHT_GRAY_CONCRETE) : dy == 0 && fm(s, 9) == 4 ? v(Blocks.BLACK_STAINED_GLASS) : u(seed, x * 31L + y, z, 995) < 0.24 ? panel : wall); continue; }
                if (d > 3.7 && dy == -4 && t == 0) { w.set(x, y, z, v(Blocks.LIGHT_GRAY_CONCRETE)); continue; }
                if (dy == 3 && t == 0 && fm(s, 8) == 4) w.set(x, y, z, u(seed, x, z, 996) < 0.7 ? LAMP : DEAD);
                if (k == 1 && Math.abs(t) == 3 && dy == -2 && fm(s, 3) != 0) w.set(x, y, z, v(Blocks.FARMLAND)); if (k == 1 && Math.abs(t) == 3 && dy == -1 && fm(s, 3) != 0) w.set(x, y, z, v(Blocks.WHEAT).setValue(BlockStateProperties.AGE_7, 7));      // 水耕
                if (k == 2 && Math.abs(t) == 4 && Math.abs(dy) <= 1 && fm(s, 4) == 1) w.set(x, y, z, v(Blocks.BLUE_WOOL));                                                                                                                                          // 掛在牆上的睡袋
                if (k == 3 && t == 4 && dy == -1 && fm(s, 7) == 3) w.set(x, y, z, v(Blocks.CAULDRON));
            }
            if (fm(s, 28) == 27) for (int dy = -4; dy <= 4; dy++) if (Math.hypot(t, dy) > 2.6 && Math.hypot(t, dy) <= 4.7) w.set(x, CY + dy, z, v(Blocks.LIGHT_GRAY_CONCRETE));                                                                                  // 艙口
        }

        void node(Writer w, int x, int z, int dx, int dz, double r, int cx, int cz, long seed) {
            int k = ri(seed, cx, cz, 997, 5), ax = Math.abs(dx), az = Math.abs(dz);
            for (int dy = -9; dy <= 9; dy++) {
                double d = Math.sqrt(r * r + dy * dy * 1.4);
                int y = CY + dy;
                if (d > 12 || dy < -7 || dy > 7) continue;
                boolean shell = d > 10.7 || dy == -7 || dy == 7, gate = Math.min(ax, az) <= 3 && Math.abs(dy) <= 3 && r > 9;
                if (shell && !(gate && Math.hypot(Math.min(ax, az), dy) < 3.6)) w.set(x, y, z, u(seed, x * 7L + y, z, 998) < 0.3 ? panel : wall);
            }
            if (ax == 5 && az == 5) { w.set(x, CY + 6, z, LAMP); w.set(x, CY, z, glow(12)); }
            if (k == 0 && ax >= 6 && ax <= 8 && az >= 4 && az <= 6) w.fill(x, CY - 6, CY - 4, z, pad);                                                                                                                                                                 // 分離艙的黃色軟墊
            if (k == 0 && ax == 7 && az == 5) w.set(x, CY - 1, z, SIGN);
            if (k == 1 && dx == -7 && Math.abs(dz) == 5) { w.fill(x, CY - 6, CY - 3, z, v(Blocks.WHITE_CONCRETE)); w.set(x, CY - 3, z, v(Blocks.ORANGE_STAINED_GLASS)); }                                                                                               // 艙外衣
            if (Math.abs(dx - 7) <= 1 && Math.abs(dz - 6) <= 1) { boolean street = u(seed, cx, cz, 999) < 0.12; if (dx == 7 && dz == 6) w.fill(x, CY - 6, CY - 4, z, street ? m("airlock_street") : v(Blocks.IRON_BLOCK)); else if (street) w.set(x, CY - 6, z, v(Blocks.LIGHT_GRAY_CONCRETE)); }
            if (dx == -6 && dz == 6 && u(seed, cx, cz, 1000) < 0.4) w.chest(x, CY - 6, z, N, h(seed, x, z, 1001));
        }
    }

    /** 機中幽冥：一條主廊與七間房的舊醫療機構。 */
    static final class L79 extends Kit2 {
        static final int P = 128, H = 10;
        final BlockState tile = m("green_tile"), olive = v(Blocks.GREEN_TERRACOTTA), white = ModBlocks.st(ModBlocks.WAITING_TILE), dark = v(Blocks.STRIPPED_DARK_OAK_WOOD);

        L79() { super("level_79"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 64, F + 1, fd(z, P) * P + 112); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 64, b = fm(z, P);
            if (Math.abs(a) > 34 || b < 8 || b > 116) return;
            int aa = Math.abs(a);
            w.fill(x, F - 1, F, z, STONE); w.fill(x, F + H, F + H + 1, z, STONE);
            if (b <= 34) { machine(w, x, z, a, b - 8, seed); return; }                    // 最深處：那台機器
            if (aa <= 4) {
                w.set(x, F, z, fm(x / 2 + z / 2, 2) == 0 ? v(Blocks.BLACK_CONCRETE) : v(Blocks.WHITE_CONCRETE)); w.set(x, F + H - 1, z, ModBlocks.st(ModBlocks.CEILING_TILE));
                if (aa == 4) { w.fill(x, F + 1, F + H, z, olive); w.fill(x, F + 1, F + 3, z, dark); if (fm(b - 35, 27) >= 12 && fm(b - 35, 27) <= 14) w.fill(x, F + 1, F + 4, z, AIR); }
                if (b == 116) { w.fill(x, F + 1, F + H, z, olive); if (a == 0) putDoor(w, x, F + 1, z, ModBlocks.st(ModBlocks.WOODEN_DOOR)); }
                if (a == 0 && fm(b, 14) == 6) w.set(x, F + H - 2, z, u(seed, x, z, 1011) < 0.6 ? BULB : FLICKER);
                return;
            }
            int room = Math.min(2, (b - 35) / 27) + (a > 0 ? 3 : 0), p = aa - 5, q = Math.min(26, b - 35 - Math.min(2, (b - 35) / 27) * 27);
            if (aa > 30) return;
            boolean edge = aa == 30 || q == 0 || q == 26 || b == 116;
            BlockState wl = new BlockState[]{v(Blocks.GRAY_TERRACOTTA), tile, v(Blocks.YELLOW_TERRACOTTA), v(Blocks.CYAN_TERRACOTTA), olive, v(Blocks.LIGHT_BLUE_TERRACOTTA)}[room];
            w.set(x, F, z, new BlockState[]{v(Blocks.COAL_BLOCK), tile, fm(x + z, 2) == 0 ? BLACK : v(Blocks.WHITE_CONCRETE), ModBlocks.st(ModBlocks.LINOLEUM), ModBlocks.st(ModBlocks.LINOLEUM), nn(seed, x, z, 6, 1012) > 0.6 ? v(Blocks.RED_TERRACOTTA) : white}[room]);
            if (edge) { w.fill(x, F + 1, F + H, z, wl); return; }
            if (p == 12 && q == 13) { w.set(x, F + H - 1, z, room == 0 ? DEAD : BULB); w.set(x, F + 5, z, glow(room == 0 ? 4 : 9)); }
            switch (room) {
                case 0 -> { if (p == 23 && q >= 8 && q <= 18) w.fill(x, F + 2, F + 5, z, v(Blocks.BLACK_TERRACOTTA)); if (fm(p, 6) == 3 && fm(q, 6) == 3 && u(seed, x, z, 1013) < 0.7) w.set(x, F + 1, z, v(Blocks.COAL_BLOCK)); if (u(seed, x, z, 1014) < 0.1) w.set(x, F + 1, z, v(Blocks.GRAY_CARPET)); }
                case 1 -> { if (fm(q, 6) >= 3 && fm(q, 6) <= 3 && p > 3 && p < 22) { w.set(x, F + 1, z, v(Blocks.IRON_BLOCK)); w.set(x, F + 2, z, u(seed, x, z, 1015) < 0.5 ? v(Blocks.BREWING_STAND) : AIR); w.set(x, F + 4, z, half(Blocks.SMOOTH_STONE_SLAB, false)); } if (p == 2 && q == 2) w.chest(x, F + 1, z, S, h(seed, x, z, 1016)); }
                case 2 -> { if (p == 23) w.fill(x, F + 1, F + 4, z, v(Blocks.YELLOW_CONCRETE)); if (p == 11 && q == 12) w.set(x, F + 1, z, seat("seat_blue", N)); if (p == 11 && q == 9) w.set(x, F + 1, z, m("table_white")); }
                case 3 -> { if (p >= 10 && p <= 14 && q == 14) w.set(x, F + 1, z, QUARTZ); if (p == 12 && q == 12) { w.fill(x, F + 1, F + 5, z, v(Blocks.IRON_BLOCK)); } if (p == 12 && q == 13) w.fill(x, F + 5, F + 6, z, v(Blocks.IRON_BLOCK)); if (p == 23 && q > 6 && q < 20) w.fill(x, F + 3, F + 5, z, fm(q, 4) == 0 ? BLACK : v(Blocks.LIGHT_GRAY_STAINED_GLASS)); }
                case 4 -> { if (p >= 3 && p < 22 && fm(p, 5) <= 1 && (fm(q, 8) == 2 || fm(q, 8) == 3)) { w.set(x, F + 1, z, bed(Blocks.WHITE_BED, N, fm(q, 8) == 2)); w.set(x, F + 3, z, bed(Blocks.WHITE_BED, N, fm(q, 8) == 2)); } if (p == 23 && q == 13) w.fill(x, F + 1, F + 3, z, v(Blocks.LIME_TERRACOTTA)); }
                default -> { if (p >= 20 && fm(q, 3) != 0) for (int i = 0; i < 3; i++) w.set(x, F + 1 + i * 2, z, v(Blocks.IRON_BLOCK)); if (p >= 20 && fm(q, 3) == 0) w.fill(x, F + 1, F + 6, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if ((p == 7 || p == 8) && q >= 10 && q <= 15) w.set(x, F + 1, z, half(Blocks.SMOOTH_STONE_SLAB, false)); }
            }
        }

        void machine(Writer w, int x, int z, int a, int b, long seed) {
            int aa = Math.abs(a); if (aa > 26) return;
            boolean edge = aa == 26 || b == 0 || b == 26;
            w.set(x, F, z, v(Blocks.POLISHED_DEEPSLATE)); w.fill(x, F + H, F + 17, z, AIR); w.fill(x, F + 18, F + 19, z, STONE);
            if (edge) { w.fill(x, F + 1, F + 18, z, tile); if (b == 26 && aa <= 1) w.fill(x, F + 1, F + 4, z, AIR); return; }
            if (b <= 4 && aa <= 18) { w.fill(x, F + 1, F + 13, z, b == 4 ? (fm(a, 5) == 0 ? v(Blocks.IRON_BLOCK) : m("oily_steel")) : v(Blocks.IRON_BLOCK)); if (b == 4 && fm(aa, 9) >= 3 && fm(aa, 9) <= 4) { w.fill(x, F + 6, F + 7, z, m("clock_machine")); w.fill(x, F + 10, F + 11, z, m("clock_machine")); } }        // 十六座鐘
            if (b == 11 && aa <= 10) { w.set(x, F + 1, z, v(Blocks.IRON_BLOCK)); w.set(x, F + 2, z, m("station_console")); }
            if (b == 13 && fm(aa, 6) == 2) w.set(x, F + 1, z, seat("seat_black", N));
            if (aa == 14 && b == 14) w.set(x, F + 6, z, glow(10));
        }
    }

    /** 遺思：濁水裡陷著各種被遺忘的房間，枯樹林立。整個層級是一個巨大的立方體。 */
    static final class L80 extends Kit2 {
        static final int P = 512;
        final BlockState mud = v(Blocks.MUD), wall = ModBlocks.st(ModBlocks.WET_CONCRETE);
        final House home = new House(20, 18, 1, 6, ModBlocks.st(ModBlocks.VINYL_SIDING), DOAK, v(Blocks.DARK_OAK_PLANKS), GLASS, DEAD, "living", "kitchen", "store");

        L80() { super("level_80"); }

        static int bed(long seed, int x, int z) { return F + 7 + (int) (nn(seed, x, z, 26, 1021) * 6); }     // 水面 F+10

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 256, F + 12, fd(z, P) * P + 256); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), g = bed(seed, x, z), sea = F + 10;
            if (Math.abs(a - 256) <= 2 && Math.abs(b - 256) <= 2) g = sea + 1;
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 6, g, z, mud); if (g < sea) w.fill(x, g + 1, sea, z, WATER); w.fill(x, 250, 251, z, BLACK);
            if (a <= 3 || b <= 3) {                                                      // 立方體的牆，往上下左右望不到頭
                w.fill(x, 1, 249, z, wall);
                int t = a <= 3 ? b : a;
                if (Math.abs(t - 256) <= 4) { w.fill(x, sea + 31, sea + 38, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (t == 256 && (a == 3 && a <= b || b == 3 && b < a)) { putDoor(w, x, sea + 31, z, ModBlocks.st(ModBlocks.RUSTY_DOOR)); w.set(x, sea + 34, z, SIGN); w.set(x, sea + 35, z, v(Blocks.OCHRE_FROGLIGHT)); } }
                return;
            }
            boolean sx = a > 3 && a <= 34 && Math.abs(b - 256) <= 2, sz = b > 3 && b <= 34 && Math.abs(a - 256) <= 2;
            if (sx || sz) { int s = sx ? a : b, y = sea + 30 - (s - 4); w.fill(x, g, y, z, v(Blocks.STONE_BRICKS)); w.set(x, y, z, u(seed, x, z, 1022) < 0.4 ? v(Blocks.MOSSY_STONE_BRICKS) : v(Blocks.STONE_BRICKS)); return; }     // 骯髒破舊的樓梯
            // 陷在泥裡、歪掉的房間
            int cx = fd(x, 44), cz = fd(z, 44), p = fm(x, 44) - 12, q = fm(z, 44) - 12, k = ri(seed, cx, cz, 1023, 8);
            boolean far = a > 40 && b > 40 && Math.hypot(a - 256, b - 256) > 30;
            if (far && k <= 3 && p >= 0 && p < 14 && q >= 0 && q < 14) {
                BlockState c = v(new net.minecraft.world.level.block.Block[]{Blocks.LIME_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.CYAN_CONCRETE}[k]);
                int y = sea - 4 + p / 4, top = y + 13; boolean e = p == 0 || p == 13 || q == 0 || q == 13;
                w.fill(x, y, y, z, c); w.set(x, top, z, c);
                if (e) { w.fill(x, y + 1, top - 1, z, fm(p + q, 5) == 0 && k == 2 ? v(Blocks.GRAY_CONCRETE) : c); if (q == 13 && p >= 3 && p <= 10) w.fill(x, Math.min(sea + 1, y + 1), top - 2, z, AIR); }
                if (p >= 5 && p <= 8 && q >= 5 && q <= 8) w.set(x, top - 1, z, LAMP);
                if (!e && p == 7 && q == 3) w.set(x, sea + 1, z, k == 0 ? v(Blocks.CARVED_PUMPKIN) : AIR);
                return;
            }
            if (far && k == 4) {                                                        // 陷了一半的房子與白色信箱
                if (house(w, x, z, p, q, sea - 1, home, null, seed)) return;
                if (p == 6 && q == 23) { w.fill(x, g + 1, sea + 1, z, v(Blocks.OAK_FENCE)); w.set(x, sea + 2, z, v(Blocks.WHITE_CONCRETE)); return; }
            }
            if (far && k == 5 && p >= 0 && p < 26 && q >= 0 && q < 20) {                // 研究設施的殘骸：螢紫的電腦與轉盤
                boolean e = p == 0 || q == 0 || p == 25 || q == 19; w.set(x, sea, z, ModBlocks.st(ModBlocks.LAB_FLOOR)); w.fill(x, g, sea - 1, z, STONE);
                if (nn(seed, x, z, 6, 1024) > 0.4) w.set(x, sea + 9, z, ModBlocks.st(ModBlocks.LAB_PANEL));
                if (e && nn(seed, x, z, 5, 1025) > 0.35) w.fill(x, sea + 1, sea + 8, z, ModBlocks.st(ModBlocks.LAB_PANEL)); else if (q == 2 && fm(p, 4) != 0) { w.fill(x, sea + 1, sea + 2, z, v(Blocks.IRON_BLOCK)); w.set(x, sea + 3, z, m("station_console")); }
                if (p == 12 && q == 9) w.set(x, sea + 5, z, glow(12)); if (p == 13 && q == 9) w.set(x, sea + 8, z, ModBlocks.st(ModBlocks.NEON_PINK)); if (p == 4 && q == 6) w.chest(x, sea + 1, z, S, h(seed, x, z, 1026));
                return;
            }
            if (Outdoor2.tree(w, x, z, g, 9, 22, 0.55, Blocks.MANGROVE_LOG, AIR, seed, 1027, (i, j) -> bed(seed, i, j))) return;
            if (g < sea && u(seed, x, z, 1028) < 0.02 + (nn(seed, x, z, 12, 1029) > 0.62 ? 0.35 : 0)) w.set(x, sea + 1, z, v(Blocks.LILY_PAD));
            if (g > sea && u(seed, x, z, 1030) < 0.15) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    private Seventies() {}
}
