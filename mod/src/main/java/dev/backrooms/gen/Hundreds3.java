package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 126–138。 */
final class Hundreds3 {
    /** 「用眼睛去看。」畫廊：一間比一間大，牆上全是畫，永遠只有你一個人。 */
    static final class L126 extends Kit3 {
        static final int P = 72;
        static final Block[][] OLD = {{Blocks.BROWN_TERRACOTTA, Blocks.GREEN_TERRACOTTA, Blocks.LIGHT_BLUE_TERRACOTTA}, {Blocks.BLACK_TERRACOTTA, Blocks.RED_TERRACOTTA, Blocks.ORANGE_TERRACOTTA}, {Blocks.PODZOL, Blocks.YELLOW_TERRACOTTA, Blocks.CYAN_TERRACOTTA}, {Blocks.MUD, Blocks.GRAY_TERRACOTTA, Blocks.WHITE_TERRACOTTA}, {Blocks.CRIMSON_NYLIUM, Blocks.BLACK_TERRACOTTA, Blocks.RED_NETHER_BRICKS}};
        final BlockState red = m("maroon_wall"), wood = m("herringbone"), gilt = m("gold_zigzag");
        L126() { super("level_126"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 9, F + 1, fd(z, P) * P + 9); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), H = 20 + ri(seed, cx, cz, 1801, 3) * 8; boolean green = u(seed, cx, cz, 1802) < 0.35;
            BlockState wall = green ? v(Blocks.GREEN_TERRACOTTA) : red;
            w.set(x, F - 1, z, STONE); w.set(x, F, z, wood); w.fill(x, F + 38, F + 39, z, WHITE);
            if (a >= 3 && a < 16 && b >= 3 && b < 16) {                                                            // 白色的小房間：雙開門、一張總是不準的平面圖
                boolean e = a == 3 || b == 3 || a == 15 || b == 15; w.set(x, F, z, WHITE); w.set(x, F + 8, z, a == 9 && b == 9 ? LAMP : WHITE); if (e) { w.fill(x, F + 1, F + 8, z, WHITE); if (b == 15 && a >= 7 && a <= 11) w.fill(x, F + 1, F + 5, z, a == 7 || a == 11 ? OAK : AIR); if (b == 15 && a >= 7 && a <= 11) w.set(x, F + 5, z, v(Blocks.BLUE_TERRACOTTA)); if (a == 15 && b >= 11 && b <= 13) w.fill(x, F + 2, F + 4, z, m("sticky_notes")); if (a == 3 && b == 9) exit(w, x, F + 1, z, "white"); } return;
            }
            if (a < 2 || b < 2) {
                int o = a < 2 ? b : a; w.fill(x, F + 1, F + 38, z, wall); boolean cr = a < 2 && b < 2;
                if (!cr) { int g = round(o - 37, 4, 7); if (g > 0) { w.fill(x, F + 1, F + g, z, AIR); return; } if (Math.abs(o - 37) == 5) { w.fill(x, F + 1, F + 11, z, v(Blocks.STRIPPED_DARK_OAK_WOOD)); return; }
                    w.set(x, F + 1, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, F + 4, z, v(Blocks.STRIPPED_DARK_OAK_WOOD)); int seg = fd(o - 5, 15), p = fm(o - 5, 15), W = 12, HH = 9 + ri(seed, cx * 7L + seg, cz + (a < 2 ? 1 : 0), 1803, 4);
                    if (p < W && seg >= 0 && seg != 2 && o < P - 3) for (int q = 0; q < HH; q++) { boolean fr = p == 0 || q == 0 || p == W - 1 || q == HH - 1; int art = ri(seed, cx * 5L + seg, cz * 3L + (a < 2 ? 1 : 0), 1804, 5); double n = nn(seed + art, o, q, 4, 1805) * 0.8 + q * 1.0 / HH * 0.6; w.set(x, F + 6 + q, z, fr ? gilt : v(OLD[art][n < 0.4 ? 0 : n < 0.75 ? 1 : 2])); if (!fr && n > 0.32 && n < 0.42 && u(seed, o, q, 1806) < 0.2) w.set(x, F + 6 + q, z, v(Blocks.BONE_BLOCK)); } }
                return;
            }
            int edge = Math.min(Math.min(a - 2, P - 1 - a), Math.min(b - 2, P - 1 - b)); if (edge == 0 && H < 38) w.set(x, F + H, z, half(Blocks.QUARTZ_SLAB, true));
            w.fill(x, F + H + Math.min(edge / 2, 6), F + 38, z, edge > 13 && fm(a, 9) > 0 && fm(b, 9) > 0 ? v(Blocks.WHITE_STAINED_GLASS) : WHITE); if (edge > 13 && fm(a, 9) == 4 && fm(b, 9) == 4) { w.set(x, F + H + 5, z, LAMP); w.set(x, F + 9, z, glow(11)); }
            if (pillar(w, x, z, Math.abs(a - 37) - 18, Math.abs(b - 37) - 18, 1, F + 1, F + H + 6, v(Blocks.QUARTZ_PILLAR), Blocks.DIORITE_WALL, QUARTZ)) return;
            if (Math.abs(a - 37) <= 3 && Math.abs(b - 37) <= 1 && u(seed, cx, cz, 1807) < 0.7) w.set(x, F + 1, z, seat("seat_red", b > 37 ? S : N));
            if (Math.abs(a - 37) <= 6 && edge < 6 && edge > 3 && fm(a, 3) == 1) w.set(x, F + 1, z, v(Blocks.POLISHED_BLACKSTONE_WALL));
        }
    }

    /** 白漆磚走廊，米黃色的燈讓你頭痛；另一層的燈是紅的。每扇門上都亮著出口標誌，幾乎沒有一扇是真的。 */
    static final class L127 extends Kit3 {
        static final int P = 38, CW = 5;
        final BlockState cmu = m("painted_cmu");
        L127() { super("level_127"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 1, fd(z, P) * P + 2); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P);
            for (int k = 0; k < 2; k++) {
                boolean red = k == 0; int y = red ? F - 16 : F, H = 9; BlockState wall = red ? v(Blocks.RED_TERRACOTTA) : cmu, lamp = red ? v(Blocks.SHROOMLIGHT) : v(Blocks.OCHRE_FROGLIGHT);
                boolean ns = a < CW && u(seed, cx, cz * 3L + k, 1811) < 0.6, ew = b < CW; int cr = ns ? a : b, al = ns && !ew ? b : a;
                w.set(x, y - 1, z, STONE); w.set(x, y, z, v(u(seed, x, z, 1812) < 0.55 ? Blocks.POLISHED_DIORITE : u(seed, x, z, 1813) < 0.5 ? Blocks.WHITE_CONCRETE : Blocks.GRAY_CONCRETE)); if (red) w.set(x, y, z, v(Blocks.POLISHED_GRANITE));
                if (!ns && !ew) {
                    boolean room = a > CW && a < P - 1 && b > CW + 1 && b < P - 2 && u(seed, cx, cz * 5L + k, 1814) < 0.55;
                    if (room) { if (fm(a, 10) == 2 && fm(b, 10) == 2) w.set(x, y + H, z, u(seed, x, z, 1815) < 0.5 ? lamp : DEAD); else w.set(x, y + H, z, mod(ModBlocks.CEILING_TILE)); w.set(x, y + H + 1, z, STONE); if (fm(a, 10) == 2 && fm(b, 10) == 2) w.set(x, y + 5, z, glow(5)); }
                    else {
                        w.fill(x, y + 1, y + H + 4, z, wall); boolean face = b == CW || b == P - 1; int d = fm(a, 13);
                        if (face && !red && d >= 6 && d <= 7) { w.fill(x, y + 1, y + 4, z, v(Blocks.IRON_BLOCK)); boolean real = u(seed, fd(x, 13), z, 1816) < 0.10; if (real && d == 6) exit(w, x, y + 1, z, "metal"); w.set(x, y + 5, z, SIGN); if (b == CW && u(seed, cx, cz * 5L + k, 1814) < 0.55 && a > CW && !real) w.fill(x, y + 1, y + 4, z, AIR); }
                        if (b == CW + 1 && u(seed, cx, cz * 5L + k, 1814) < 0.55 && a > CW && a < P - 1 && d >= 6 && d <= 7) w.fill(x, y + 1, y + 4, z, AIR);
                        if (face && d == 11) w.set(x, y + 1, z, mod(ModBlocks.WALLPAPER_OUTLET));
                    }
                    continue;
                }
                boolean lit = fm(al, 7) >= 3 && fm(al, 7) <= 4 && cr == 2; w.set(x, y + H, z, lit ? lamp : mod(ModBlocks.CEILING_TILE)); w.set(x, y + H + 1, z, STONE); if (lit && fm(al, 7) == 3) w.set(x, y + 4, z, glow(red ? 8 : 12)); if (fm(al, 14) == 9 && cr == 1) w.set(x, y + H - 1, z, v(Blocks.LIGHTNING_ROD));
                if (red && cr == 2 && fm(al, 41) == 20) w.set(x, y + H, z, m("wall_hole"));
            }
            if (b >= 0 && b < CW && a >= 20 && a <= 22 && b == 1 && u(seed, cx, cz, 1817) < 0.4) { if (a == 21) w.fill(x, F - 15, F + 1, z, ladder(N)); }
            if (a == 21 && b == 2 && u(seed, cx, cz, 1817) < 0.4) w.fill(x, F - 15, F - 1, z, v(Blocks.IRON_BLOCK));
        }
    }

    /** 永遠暗藍色的草原。別的層級的房間，牆是透明的，一間間浮在你頭上。 */
    static final class L128 extends Kit3 {
        static final int C = 72;
        L128() { super("level_128"); }
        static int ground(long seed, int x, int z) { return F + 4 + (int) (nn(seed, x, z, 80, 1821) * 7); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), cx = fd(x, C), cz = fd(z, C), a = fm(x, C), b = fm(z, C); terr(w, x, z, g, GRASS, DIRT);
            double q = u(seed, x, z, 1822); if (q < 0.75) w.set(x, g + 1, z, v(q < 0.35 ? Blocks.TALL_GRASS : Blocks.SHORT_GRASS)); if (q < 0.35) w.set(x, g + 2, z, Blocks.TALL_GRASS.defaultBlockState().setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
            if (u(seed, cx, cz, 1823) < 0.2) return;
            int W = 16 + ri(seed, cx, cz, 1824, 5) * 8, D = u(seed, cx, cz, 1825) < 0.4 ? 8 : 14 + ri(seed, cx, cz, 1826, 4) * 8, x0 = 6 + ri(seed, cx, cz, 1827, C - W - 8), z0 = 6 + ri(seed, cx, cz, 1828, C - D - 8), y = g - (g - F - 4) + 26 + ri(seed, cx, cz, 1829, 45), H = 6 + ri(seed, cx, cz, 1830, 3) * 3;
            int p = a - x0, r = b - z0, kind = ri(seed, cx, cz, 1831, 6);
            int lx = p - W / 2, lz = r - D / 2; if (Math.abs(lx) <= 1 && Math.abs(lz) <= 1 && u(seed, cx, cz, 1832) < 0.45) { if (lx == 0 && lz == 0) w.fill(x, g, y + H, z, v(Blocks.QUARTZ_PILLAR)); if (lx == 0 && lz == 1) w.fill(x, g + 1, y + 1, z, ladder(S)); if (lx == 0 && lz == 1) { w.set(x, y + H, z, GLASS); return; } }     // 立柱：有的爬得上去
            if (p < 0 || r < 0 || p >= W || r >= D) return;
            BlockState[][] M = {{mod(ModBlocks.YELLOW_WALLPAPER), mod(ModBlocks.DAMP_CARPET), LAMP}, {mod(ModBlocks.OFFICE_CARPET), mod(ModBlocks.OFFICE_CARPET), LAMP}, {mod(ModBlocks.POOL_TILE), mod(ModBlocks.POOL_TILE), LAMP}, {mod(ModBlocks.HOTEL_WALLPAPER), mod(ModBlocks.HOTEL_CARPET), v(Blocks.SHROOMLIGHT)}, {v(Blocks.BRICKS), mod(ModBlocks.CONCRETE_FLOOR), BULB}, {m("green_tile"), mod(ModBlocks.LINOLEUM), LAMP}};
            boolean e = p == 0 || r == 0 || p == W - 1 || r == D - 1; w.set(x, y, z, M[kind][1]); w.set(x, y + H, z, fm(p, 6) == 3 && fm(r, 6) == 3 ? M[kind][2] : v(Blocks.WHITE_STAINED_GLASS));
            if (e) { w.fill(x, y + 1, y + H - 1, z, GLASS); if (p == W / 2 && r == 0) { w.set(x, y + 1, z, m("wall_hole")); w.set(x, y + 2, z, m("wall_hole")); } } else if (p == W / 2 + 5 && r > 2 && r < D - 3) w.fill(x, y + 1, y + H - 1, z, M[kind][0]); else if (u(seed, x, z, 1833) < 0.03) w.set(x, y + 1, z, pick(seed, x, z, 1834, Blocks.BARREL, Blocks.CRAFTING_TABLE, Blocks.BOOKSHELF)); else if (p == 2 && r == 2) w.chest(x, y + 1, z, S, h(seed, x, z, 1835));
        }
    }

    /** 黑色的樹、沒有底的白雪。走得越深，樹打起結來，雪變黑，樹變白。 */
    static final class L129 extends Kit3 {
        L129() { super("level_129"); }
        static double deep(long seed, int x, int z) { return Math.min(1, Math.max(0, (nn(seed, x, z, 420, 1841) - 0.42) * 3.2)); }
        static int ground(long seed, int x, int z) { double d = deep(seed, x, z); return F + 14 + (int) (nn(seed, x, z, 60, 1842) * (5 + d * 80)); }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 300; i++) { int sx = x + ri(seed, x, i, 1843, 900) - 450, sz = z + ri(seed, z, i, 1844, 900) - 450; if (deep(seed, sx, sz) < 0.05 && clear(seed, sx, sz)) return at(sx, ground(seed, sx, sz) + 1, sz); } return at(x, ground(seed, x, z) + 1, z); }
        static boolean clear(long seed, int x, int z) { int C = 22, cx = fd(x, C), cz = fd(z, C); for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (Math.hypot(x - tx(seed, cx + i, cz + j), z - tz(seed, cx + i, cz + j)) < 8) return false; return true; }
        static int tx(long seed, int cx, int cz) { return cx * 22 + 4 + ri(seed, cx, cz, 1845, 14); }
        static int tz(long seed, int cx, int cz) { return cz * 22 + 4 + ri(seed, cx, cz, 1846, 14); }

        @Override public void column(Writer w, int x, int z, long seed) {
            double d = deep(seed, x, z); int g = ground(seed, x, z); boolean dark = d > 0.35 && nn(seed, x, z, 24, 1847) < d * 0.8;
            BlockState snow = dark ? v(Blocks.BLACK_CONCRETE_POWDER) : SNOW; w.set(x, 0, z, BEDROCK); w.fill(x, 1, g, z, snow); boolean softS = !dark && nn(seed, x, z, 13, 1848) > 0.82, exitS = dark && nn(seed, x, z, 9, 1849) > 0.8;
            if (softS) w.fill(x, g - 5, g, z, v(Blocks.POWDER_SNOW)); if (exitS) w.set(x, g, z, m("soft_black_snow"));
            int C = 22, cx = fd(x, C), cz = fd(z, C);
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                int X = tx(seed, cx + i, cz + j), Z = tz(seed, cx + i, cz + j), r = 1 + ri(seed, cx + i, cz + j, 1850, 3), top = Math.min(250, g + 130 + ri(seed, cx + i, cz + j, 1851, 80)); double dd = deep(seed, X, Z); boolean white = u(seed, cx + i, cz + j, 1852) < dd * 0.8; BlockState log = white ? v(Blocks.BONE_BLOCK) : v(Blocks.BLACK_CONCRETE);
                double e0 = Math.hypot(x - X, z - Z); if (e0 > 12) continue;
                if (dd < 0.2) { if (e0 <= r) w.fill(x, g + 1, top, z, log); }
                else for (int y = g + 1; y <= top; y++) { double t = (y - g) / 17.0, k = Math.min(8, (y - g) / 12.0) * dd; if (Math.hypot(x - X - Math.sin(t + X) * k, z - Z - Math.cos(t * 1.3 + Z) * k) <= r) w.set(x, y, z, log); }                        // 打結的樹
                for (int k = 0; k < 9; k++) { int y = g + 24 + k * 14 + ri(seed, cx + i, k + cz * 7 + j, 1853, 8); double an = u(seed, cx + i, k * 13L + cz + j, 1854) * 6.283, al = (x - X) * Math.cos(an) + (z - Z) * Math.sin(an), pe = Math.abs(-(x - X) * Math.sin(an) + (z - Z) * Math.cos(an)); if (al > r && al < 11 && pe < 0.75) { w.set(x, y + (int) (al / 2.5), z, log); if (al > 4) w.set(x, y + (int) (al / 2.5) + 1, z, Blocks.SNOW.defaultBlockState()); } }
            }
            int kx = fm(x, 230), kz = fm(z, 230); if (kx < 9 && kz < 9) {                                             // 被遺棄的前哨：半埋的小屋
                int y = ground(seed, x - kx + 4, z - kz + 4); boolean e = kx == 0 || kz == 0 || kx == 8 || kz == 8; w.fill(x, Math.min(g, y), y, z, snow); w.fill(x, y + 1, y + 9, z, AIR); w.set(x, y, z, v(Blocks.SPRUCE_PLANKS)); if (e) w.fill(x, y + 1, y + 5, z, v(Blocks.STRIPPED_SPRUCE_LOG)); w.set(x, y + 6, z, v(Blocks.SPRUCE_PLANKS)); w.set(x, y + 7, z, Blocks.SNOW.defaultBlockState()); if (kz == 0 && (kx == 4)) w.fill(x, y + 1, y + 3, z, AIR); if (kx == 6 && kz == 6) w.chest(x, y + 1, z, N, h(seed, x, z, 1855)); if (kx == 2 && kz == 8) exit(w, x, y + 1, z, "metal"); if (kx == 4 && kz == 4) w.set(x, y + 5, z, SOUL); return; }
        }
    }

    /** 康育醫院：你躺在病床上醒來，手上戴著腕帶。整座醫院只有你一個病人。 */
    static final class L130 extends Kit3 {
        static final int PX = 90, PZ = 72;
        final BlockState wall = m("cream_wall"), green = m("sage_cabinet");
        L130() { super("level_130"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 13 + 5, F + 1, fd(z, PZ) * PZ + 16 + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX), b = fm(z, PZ), cx = fd(x, PX), cz = fd(z, PZ); boolean raw = u(seed, fd(cx, 3), fd(cz, 3), 1861) < 0.18;                           // 施工中的區域：防水布、裸線
            BlockState W = raw ? v(Blocks.LIGHT_GRAY_CONCRETE) : wall, FL = raw ? mod(ModBlocks.WET_CONCRETE) : mod(ModBlocks.LINOLEUM);
            w.set(x, F - 1, z, STONE);
            boolean hall = b >= 3 && b < 13, cross = a < 10;
            w.set(x, F, z, FL); w.fill(x, F + 16, F + 17, z, W);
            boolean atr = fm(cx, 2) == 0 && a < 34 && b >= 40 && b < 70 && a >= 0;                                   // 大理石的候診大廳
            if (atr) { int e = Math.min(Math.min(a, 33 - a), Math.min(b - 40, 69 - b)); w.set(x, F, z, e == 0 ? W : m("lobby_marble")); if (e == 0) { w.fill(x, F + 1, F + 16, z, W); if (b == 40 && a > 1 && a < 9) w.fill(x, F + 1, F + 8, z, AIR); if (a == 33 && b > 44 && b < 66 && fm(b, 4) != 0) w.fill(x, F + 3, F + 12, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); return; } if (pillar(w, x, z, fm(a, 17) - 8, fm(b - 40, 15) - 7, 1, F + 1, F + 15, QUARTZ, Blocks.DIORITE_WALL, v(Blocks.SMOOTH_QUARTZ))) return; if (fm(a, 8) == 4 && fm(b, 8) == 4) { w.set(x, F + 16, z, LAMP); w.set(x, F + 7, z, glow(9)); } if (b > 58 && b < 66 && fm(b, 3) == 0 && a > 10 && a < 28) w.set(x, F + 1, z, seat("seat_blue", N)); return; }
            if (hall || cross) {
                boolean both = hall && cross; int c = hall ? b - 3 : a; boolean side = c == 0 || c == 9; int al = hall ? a : b; int H = 9; w.fill(x, F + H, F + 16, z, W); if (raw && u(seed, x, z, 1863) < 0.3) w.set(x, F + H, z, AIR);
                if (side && !both) {
                    w.fill(x, F + 1, F + H, z, W); if (!raw) { w.fill(x, F + 1, F + 2, z, v(Blocks.BROWN_TERRACOTTA)); w.set(x, F + 3, z, v(Blocks.STRIPPED_OAK_WOOD)); }
                    int d = hall ? fm(al - 10, 20) : fm(al, 24); if (hall && c == 9 && d >= 8 && d <= 10 && al >= 10) w.fill(x, F + 1, F + 4, z, AIR); if (hall && c == 9 && (d == 7 || d == 11) && al >= 10) w.fill(x, F + 1, F + 5, z, v(Blocks.STRIPPED_OAK_WOOD)); if (hall && c == 0 && d == 9 && al >= 10) w.fill(x, F + 1, F + 4, z, v(Blocks.WHITE_TERRACOTTA)); if (hall && c == 9 && d == 13) w.set(x, F + 5, z, m("cross_sign")); if (!hall && a == 9 && fm(cx, 2) == 0 && b > 40 && b < 69) w.fill(x, F + 1, F + 8, z, AIR);
                    return;
                }
                if (fm(al, 9) == 4 && c >= 4 && c <= 5) { w.set(x, F + H, z, raw ? BULB : LAMP); if (c == 4) w.set(x, F + 5, z, glow(8)); }
                if (hall && !both && Math.abs(a - 50) < 7 && c > 1 && c < 5 && fm(cx + cz, 2) == 0) { boolean e = Math.abs(a - 50) == 6 || c == 4; if (e) { w.set(x, F + 1, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, F + 2, z, half(Blocks.DARK_OAK_SLAB, false)); } }                                       // 護理站
                if (raw && u(seed, x, z, 1864) < 0.04) w.fill(x, F + 1, F + 1 + ri(seed, x, z, 1865, 6), z, v(Blocks.WHITE_WOOL));
                return;
            }
            // 病室與手術室、病案區
            int ra = fm(a - 10, 20), rb = b >= 13 ? b - 13 : b + PZ - 13; int rows = 26; boolean archive = b >= 40 || b < 3; if (!archive) {
                w.fill(x, F + 9, F + 16, z, W); if (ra == 0 || b == 39) { w.fill(x, F + 1, F + 9, z, W); if (b == 39 && ra > 4 && ra < 15) w.fill(x, F + 3, F + 7, z, v(Blocks.WHITE_STAINED_GLASS)); return; }
                boolean or = u(seed, fd(a - 10, 20) + cx * 7L, cz, 1866) < 0.25; int beds = rb; if (ra == 10 && fm(rb, 9) == 5) { w.set(x, F + 9, z, LAMP); w.set(x, F + 5, z, glow(or ? 12 : 8)); }
                if (or) { w.set(x, F, z, m("green_tile")); if (Math.abs(ra - 10) <= 1 && rb >= 11 && rb <= 15) { w.set(x, F + 1, z, v(Blocks.IRON_BLOCK)); w.set(x, F + 2, z, v(Blocks.GREEN_CARPET)); } if (Math.abs(ra - 10) <= 2 && Math.abs(rb - 13) <= 2 && Math.abs(ra - 10) + Math.abs(rb - 13) <= 3) w.set(x, F + 8, z, v(Blocks.SEA_LANTERN)); return; }
                int bz = fm(rb, 7); boolean left = ra < 8; int k = left ? ra : 20 - ra; if (rb > 2 && rb < 24) { if (k >= 1 && k <= 2 && bz == 3) { w.set(x, F + 1, z, bed(Blocks.WHITE_BED, left ? WEST : EAST, k == 1)); } else if (k == 1 && bz == 5) w.set(x, F + 1, z, green); else if (k == 1 && bz == 1) { w.fill(x, F + 1, F + 2, z, v(Blocks.IRON_BARS)); w.set(x, F + 3, z, v(Blocks.LIGHTNING_ROD)); } if (k >= 1 && k <= 4 && bz == 0) w.fill(x, F + 2, F + 6, z, v(Blocks.WHITE_STAINED_GLASS_PANE)); if (k == 1 && bz == 5 && rb < 7 && left && ra == 1) w.chest(x, F + 2, z, EAST, h(seed, x, z, 1867)); }
                return;
            }
            int q = b >= 40 ? b - 40 : b + PZ - 40; if (q == 0 || a == 10 || a == 34 && fm(cx, 2) == 0 || a == PX - 1 || q == 34) { w.fill(x, F + 1, F + 16, z, W); if (a == PX - 1 && Math.abs(q - 16) < 3) w.fill(x, F + 1, F + 6, z, AIR); if (a == 10 && Math.abs(q - 5) < 2) w.fill(x, F + 1, F + 4, z, AIR); return; }
            w.set(x, F, z, v(Blocks.SPRUCE_PLANKS)); if (fm(a, 5) == 0 && fm(q, 11) > 2) w.fill(x, F + 1, F + 11, z, v(Blocks.BOOKSHELF)); if (fm(a, 10) == 3 && fm(q, 11) == 1) { hang(w, x, z, F + 15, 6, HUNG); w.set(x, F + 5, z, glow(8)); }                                                    // 病案區：整層唯一看得懂字的地方
        }
    }

    /** 一間空房，一扇窗，藍色的窗簾。僅此而已。 */
    static final class L131 extends Kit3 {
        static final int P = 160;
        L131() { super("level_131"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 80, F + 1, fd(z, P) * P + 88); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 80, b = fm(z, P) - 80, aa = Math.abs(a); BlockState wall = v(Blocks.GRAY_TERRACOTTA);
            if (b < -10) { double hill = nn(seed, x, z, 50, 1871) * 44 - 12 + Math.max(0, -b - 40) * 0.4; int g = (int) (F - 20 + hill); terr(w, x, z, g, GRASS, DIRT); if (Outdoor2.tree(w, x, z, g, 13, 12, 0.5, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 1872, (p, q) -> (int) (F - 20 + nn(seed, p, q, 50, 1871) * 44 - 12 + Math.max(0, -(fm(q, P) - 80) - 40) * 0.4))) return; return; }                              // 你從未登過的山
            if (aa > 16 || b > 15) return;
            w.fill(x, F - 2, F, z, v(Blocks.DARK_OAK_PLANKS)); w.fill(x, F + 18, F + 19, z, wall);
            if (aa == 16 || b == -10 || b == 15) { w.fill(x, F + 1, F + 18, z, wall); if (b == -10 && aa <= 8) w.fill(x, F + 4, F + 14, z, aa == 8 || aa == 0 ? WHITE : v(Blocks.LIGHT_GRAY_STAINED_GLASS)); if (b == -10 && aa < 8 && aa > 0) w.set(x, F + 9, z, WHITE); if (b == 15 && a == 6) exit(w, x, F + 1, z, "white"); return; }
            if (b == -9 && aa >= 6 && aa <= 11) w.fill(x, F + 1, F + 16, z, m("blue_curtain")); if (b == -9 && aa <= 12) w.set(x, F + 17, z, v(Blocks.DARK_OAK_FENCE)); if (b == -9 && aa == 5) w.fill(x, F + 12, F + 16, z, m("blue_curtain"));
            if (a == 0 && b == -4) w.set(x, F + 5, z, glow(8)); if (fm(a, 10) == 0 && b == 6) w.set(x, F + 7, z, glow(7));
        }
    }

    /** 莫里貢特公國：懸崖圍著的一小塊人間，鎮中心的店亮得不合理。 */
    static final class L132 extends Kit3 {
        static final int P = 640;
        static final Block[] CREST = {Blocks.RED_WOOL, Blocks.GREEN_WOOL, Blocks.LIME_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.PURPLE_WOOL};
        final House cot = new House(12, 12, 2, 4, v(Blocks.WHITE_TERRACOTTA), v(Blocks.SPRUCE_PLANKS), v(Blocks.DARK_OAK_PLANKS), PANE, LANTERN, "kitchen", "store", "living", "bed"), shop = new House(16, 13, 2, 5, v(Blocks.BRICKS), m("lobby_marble"), v(Blocks.DEEPSLATE_TILES), GLASS, LAMP, "store", "store", "store");
        L132() { super("level_132"); }
        static double rim(long seed, int x, int z) { return 292 - Math.hypot(fm(x, P) - 320, fm(z, P) - 320) + (nn(seed, x, z, 28, 1881) - 0.5) * 34; }
        static int ground(long seed, int x, int z) { return F + 60 + (int) (nn(seed, x, z, 80, 1882) * 18); }
        static final int[][] V = {{320, 320}, {180, 200}, {470, 210}, {190, 450}, {460, 460}};
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 320, sz = fd(z, P) * P + 290; return at(sx, ground(seed, sx + 0, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            double r = rim(seed, x, z); if (r < 0) return; int a = fm(x, P), b = fm(z, P), g = ground(seed, x, z), X0 = fd(x, P) * P, Z0 = fd(z, P) * P; int bot = (int) Math.max(4, g - 14 - r * 1.8);
            w.fill(x, bot, g - 4, z, STONE); w.fill(x, Math.max(bot, g - 3), g - 1, z, DIRT); w.set(x, g, z, GRASS);
            for (int k = 0; k < 5; k++) {
                int dx = a - V[k][0], dz = b - V[k][1]; double d = Math.hypot(dx, dz); if (d > 78) continue; int gy = ground(seed, X0 + V[k][0], Z0 + V[k][1]);
                boolean plaza = d < 20, road = Math.abs(dx) < 3 || Math.abs(dz) < 3;
                if (plaza || road) { w.set(x, g, z, u(seed, x, z, 1883) < 0.6 ? COBBLE : v(Blocks.ANDESITE)); if (d < 7 && k == 0) { double e = d; if (e < 5.5) { w.fill(x, g + 1, g + (e < 3.6 ? 0 : 16), z, v(Blocks.STRIPPED_DARK_OAK_WOOD)); if (e > 3.6 && dz > 2 && Math.abs(dx) < 2) w.fill(x, g + 1, g + 3, z, AIR); if (e < 1) w.fill(x, g + 1, g + 2, z, m("bush_hole")); } if (e < 7 && e > 5) w.set(x, g + 1, z, v(Blocks.MOSS_CARPET)); }                        // 魯米利亞廣場的空心樹幹
                    else if (d < 2 && k > 0) w.fill(x, g + 1, g + 12, z, d < 1 ? v(Blocks.SPRUCE_LOG) : AIR); if (k > 0 && Math.abs(dz) < 1 && dx > 0 && dx < 5) w.fill(x, g + 6, g + 11, z, v(CREST[k])); if (Math.abs(Math.abs(dx) - 14) < 1 && Math.abs(Math.abs(dz) - 6) < 1) { w.fill(x, g + 1, g + 4, z, v(Blocks.SPRUCE_FENCE)); w.set(x, g + 5, z, LANTERN); } if (fm(dx, 6) == 0 && Math.abs(Math.abs(dz) - 12) < 3 && plaza) w.fill(x, g + 1, g + (Math.abs(Math.abs(dz) - 12) > 1 ? 3 : 0), z, v(Blocks.SPRUCE_FENCE)); if (plaza && Math.abs(Math.abs(dz) - 12) < 4 && fm(dx, 12) <= 6) w.set(x, g + 4, z, v(fm(dx, 2) == 0 ? CREST[k] : Blocks.WHITE_WOOL)); return; }
                int hx = fm(Math.abs(dx) - 4, 22), hz = fm(Math.abs(dz) - 4, 20); int cx = fd(Math.abs(dx) - 4, 22), cz = fd(Math.abs(dz) - 4, 20); double hd = Math.hypot((cx * 22 + 15), (cz * 20 + 13)); if (hd < 26 || hd > 66) continue; House H = hd < 40 ? shop : cot;
                int px = dx < 0 ? 15 - hx : hx, pz = dz < 0 ? 12 - hz : hz, hy = ground(seed, X0 + V[k][0] + (dx < 0 ? -1 : 1) * (cx * 22 + 12), Z0 + V[k][1] + (dz < 0 ? -1 : 1) * (cz * 20 + 10)); if (px >= -1 && px <= H.w() && pz >= -1 && pz <= H.d()) { w.fill(x, Math.min(g, hy) - 2, hy, z, COBBLE); if (g > hy) w.fill(x, hy + 1, g, z, AIR); if (house(w, x, z, px, pz, hy, H, null, seed)) return; }
                return;
            }
            // 公爵府：坐在南邊山坡上，門是暗色的
            int px = a - 320, pz = b - 480, ap = Math.abs(px); int y = ground(seed, X0 + 320, Z0 + 480); if (ap <= 34 && Math.abs(pz) <= 20) { int e = Math.min(34 - ap, 20 - Math.abs(pz)); w.fill(x, Math.min(g, y) - 4, y, z, BRICK); if (g > y) w.fill(x, y + 1, g, z, AIR); boolean wing = ap > 14; int H = wing ? 18 : 30; int in = wing ? e : Math.min(14 - ap, 20 - Math.abs(pz)); boolean edge = e == 0 || ap == 14 && Math.abs(pz) < 20; if (edge) { w.fill(x, y + 1, y + H, z, v(Blocks.DEEPSLATE_BRICKS)); int s = ap == 34 || ap == 14 ? pz : px; if (e == 0 && fm(s, 7) >= 3 && fm(s, 7) <= 4) for (int k = 0; k < (wing ? 2 : 3); k++) w.fill(x, y + 4 + k * 9, y + 8 + k * 9, z, v(Blocks.PURPLE_STAINED_GLASS)); if (e == 0 && pz < 0 && ap <= 2) w.fill(x, y + 1, y + 6, z, AIR); if (ap == 14 && Math.abs(pz) < 20 && Math.abs(pz) < 3) w.fill(x, y + 1, y + 5, z, AIR); if (pz == 20 && px == 6) exit(w, x, y + 1, z, "dark_wood"); } else { w.set(x, y, z, v(ap < 3 ? Blocks.PURPLE_WOOL : Blocks.POLISHED_DEEPSLATE)); if (px == 0 && fm(pz, 10) == 0) hang(w, x, z, y + H - 1, 12, SOUL); if (pz == 16 && ap <= 1) w.fill(x, y + 1, y + (ap == 0 ? 2 : 6), z, v(Blocks.CRYING_OBSIDIAN)); } int rh = Math.min(in, 9); w.fill(x, y + H + rh, y + H + rh + 1, z, v(Blocks.DARK_PRISMARINE)); return; }
            if (nn(seed, x, z, 60, 1884) > 0.55 && r > 12) { if (Outdoor2.tree(w, x, z, g, 11, 11, 0.6, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 1885, (p, q) -> ground(seed, p, q))) return; } else if (nn(seed, x, z, 50, 1886) > 0.62) { w.set(x, g, z, v(Blocks.FARMLAND)); w.set(x, g + 1, z, v(Blocks.WHEAT).setValue(net.minecraft.world.level.block.CropBlock.AGE, 7)); return; }
            if (u(seed, x, z, 1887) < 0.25) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 一直往前的地鐵隧道。走幾里就回到原點；連影子也不想跟著你。 */
    static final class L133 extends Kit3 {
        static final int PZ = 58, PX = 420;
        final BlockState tile = mod(ModBlocks.GRIMY_BRICK), dirt = mod(ModBlocks.WET_CONCRETE);
        L133() { super("level_133"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, 14) * 14 + 7, F + 1, fd(z, PZ) * PZ + 29); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, PZ) - 29, ab = Math.abs(b), a = fm(x, 14), cz = fd(z, PZ), H = 13, lx = fm(x, PX); boolean cross = lx < 8;                              // 每隔很遠有一條橫向的岔路，通往一條一模一樣的隧道
            w.fill(x, F - 6, F - 5, z, STONE); w.fill(x, F + H, F + H + 8, z, dirt); w.fill(x, F - 4, F + H - 1, z, tile);
            if (ab <= 8) {                                                                                         // 中央的月台
                w.fill(x, F - 4, F, z, dirt); w.fill(x, F + 1, F + H - 1, z, AIR); if (ab == 8) w.set(x, F, z, v(Blocks.YELLOW_TERRACOTTA));
                if (fm(x, 28) == 0) w.set(x, F + H - 1, z, v(Blocks.DARK_OAK_PLANKS)); boolean broken = u(seed, fd(x, 14), cz * 2L + (b > 0 ? 1 : 0), 1891) < 0.18; int px = a - 7, pz = ab - 5; if (Math.abs(px) <= 1 && Math.abs(pz) <= 1 && a < 14) { int top = broken ? 3 + ri(seed, x, z, 1892, 4) : H - 1; w.fill(x, F + 1, F + top, z, px == 0 || pz == 0 ? dirt : v(Blocks.COBBLESTONE_WALL)); if (px == 0 && pz == 1) w.set(x, F + Math.min(top, 5), z, m("clock_machine")); return; }
                if (ab == 0 && a == 0) { boolean on = u(seed, fd(x, 14), cz, 1893) < 0.35; w.set(x, F + H - 1, z, CHAIN); w.set(x, F + H - 2, z, on ? FLICKER : DEAD); if (on) w.set(x, F + 5, z, glow(5)); }
                if (ab <= 1 && a == 3 && u(seed, fd(x, 14), cz, 1894) < 0.25) w.set(x, F + 1, z, seat("seat_wood", b > 0 ? S : N)); double t = u(seed, x, z, 1895); if (t < 0.03) w.set(x, F + 1, z, half(Blocks.COBBLESTONE_SLAB, false)); return;
            }
            if (ab <= 17) { w.fill(x, F - 3, F + H - 1 - Math.max(0, ab - 14), z, AIR); w.set(x, F - 4, z, GRAVEL); int t = ab - 13; if (Math.abs(t) == 1) { w.set(x, F - 3, z, Blocks.RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.RailBlock.SHAPE, net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST)); } if (nn(seed, x, z, 12, 1896) > 0.72) w.set(x, F - 4, z, v(Blocks.MUD)); if (ab == 9 && fm(x, 30) == 5) w.fill(x, F - 3, F, z, ladder(b > 0 ? S : N)); return; }
            if (cross) { w.fill(x, F - 3, F + 4, z, lx == 0 || lx == 7 ? tile : AIR); if (lx > 0 && lx < 7) w.set(x, F - 4, z, dirt); return; }
        }
    }

    /** 及膝的藍色淺海，沙丘上擱著一艘艘老船。水從來不漲也不退。 */
    static final class L134 extends Kit3 {
        static final int C = 96;
        final BlockState hull = m("corrugated_rust"), deck = m("rotten_planks");
        L134() { super("level_134"); }
        static int ground(long seed, int x, int z) { double d = nn(seed, x, z, 44, 1901); return d > 0.6 ? F + 9 + (int) ((d - 0.6) * 34) : nn(seed, x, z, 90, 1902) > 0.8 ? F - 6 : F + 8; }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 300; i++) { int sx = x + ri(seed, x, i, 1903, 200), sz = z + ri(seed, z, i, 1904, 200); if (ground(seed, sx, sz) > F + 10) return at(sx, ground(seed, sx, sz) + 1, sz); } return null; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), sea = F + 9; terr(w, x, z, g, SAND, SAND); if (g < sea) w.fill(x, g + 1, sea, z, WATER);
            if (g < F) { if (nn(seed, x, z, 90, 1902) > 0.87) w.set(x, g, z, m("wall_hole")); return; }
            int cx = fd(x, C), cz = fd(z, C); if (u(seed, cx, cz, 1905) < 0.3) { int ex = fm(x, C) - 48, ez = fm(z, C) - 48; if (u(seed, cx, cz, 1906) < 0.14 && ex >= 0 && ex <= 3 && ez >= 0 && ez < 16) { int s = Math.min(ez, 14); w.fill(x, g, sea + 1 + s, z, ex == 0 || ex == 3 ? v(Blocks.IRON_BLOCK) : STONE); if (ex == 1 || ex == 2) { w.set(x, sea + 2 + s, z, ez >= 14 ? v(Blocks.LIGHT_GRAY_GLAZED_TERRACOTTA) : step(Blocks.POLISHED_DEEPSLATE_STAIRS, S, false)); } else w.set(x, sea + 3 + s, z, BLACK); } return; }                       // 水裡一座還在的手扶梯
            // 船：斜斜地坐在沙裡
            boolean turn = u(seed, cx, cz, 1907) < 0.5; double sc = 0.6 + u(seed, cx, cz, 1908) * 0.9, tilt = (u(seed, cx, cz, 1909) - 0.5) * 0.7; int p = (turn ? fm(z, C) : fm(x, C)) - 48, q = (turn ? fm(x, C) : fm(z, C)) - 48; double L = 34 * sc, B = 9 * sc, t = p / L; if (Math.abs(t) > 1) return; double beam = B * Math.sqrt(1 - Math.pow(Math.max(0, t), 2.4)) * (t < -0.85 ? 0.8 : 1); int keel = F + 5; double D = 14 * sc, sheer = Math.max(0, t - 0.3) * 9 * sc; if (Math.abs(q) > B + D * Math.abs(tilt) + 2) return;
            boolean moss = u(seed, cx, cz, 1910) < 0.4;
            for (int y = keel; y < keel + (int) (D + sheer + 18 * sc); y++) {
                double h = y - keel, qq = q - (h - 3) * tilt, hw = beam * Math.min(1, Math.sqrt(Math.max(0.02, h / (D * 0.55)))); double aq = Math.abs(qq);
                if (h <= D + sheer) { if (aq <= hw) { boolean skin = aq > hw - 1.4 || h < 1.2 || Math.abs(t) > 0.965; boolean hole = nn(seed, p, y, 5, 1911) > 0.8; BlockState sk = moss && nn(seed, x, y + z, 6, 1912) > 0.45 ? v(Blocks.MOSS_BLOCK) : h > D * 0.7 && u(seed, x, y * 7L + z, 1913) < 0.7 ? v(Blocks.LIGHT_GRAY_TERRACOTTA) : hull; if (skin) { if (!hole) w.set(x, y, z, sk); else w.set(x, y, z, AIR); } else w.set(x, y, z, (int) h == (int) (D - 1.5) ? deck : (int) h == (int) (D * 0.4) && u(seed, x, z, 1914) < 0.8 ? deck : AIR); } }
                else if (t > -0.8 && t < -0.25 && aq < beam * 0.62 && h < D + 9 * sc) { boolean e = aq > beam * 0.62 - 1.1 || t < -0.8 + 1.3 / L || t > -0.25 - 1.3 / L; w.set(x, y, z, h > D + 9 * sc - 1.2 ? WHITE : e ? fm(p, 4) > 1 && h > D + 3 && h < D + 7 ? AIR : WHITE : AIR); }
                else if (p == (int) (L * 0.25) && Math.abs(qq) < 0.6) w.set(x, y, z, v(Blocks.SPRUCE_LOG));
            }
            if (p == -4 && q == 0) w.chest(x, keel + (int) (D * 0.4) + 1, z, N, h(seed, x, z, 1915));
        }
    }

    /** 粉紅色的雲海，上面漂著一座座玻璃穹頂：別人做到一半的夢。 */
    static final class L135 extends Kit3 {
        static final int C = 150;
        static final Block[] MARBLE = {Blocks.PINK_CONCRETE, Blocks.PINK_TERRACOTTA, Blocks.WHITE_CONCRETE, Blocks.PEARLESCENT_FROGLIGHT};
        L135() { super("level_135"); }
        static final int CL = F + 24;
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 75, CL + 12, fd(z, C) * C + 75 + 40); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C) - 75, b = fm(z, C) - 75, cx = fd(x, C), cz = fd(z, C); double d = Math.hypot(a, b); double puff = nn(seed, x, z, 30, 1921) * 0.7 + nn(seed, x, z, 11, 1922) * 0.3; int top = CL + (int) (puff * 16), y0 = CL + 11;
            if (d < 62) top = Math.min(top, y0 - 1);
            w.fill(x, CL - 6 - (int) (puff * 7), top, z, v(puff > 0.58 ? Blocks.WHITE_WOOL : Blocks.PINK_WOOL));
            boolean path = Math.abs(a) <= 2 || Math.abs(b) <= 2; if (path && d > 34) { w.fill(x, y0 - 1, y0 + 6, z, AIR); w.set(x, y0, z, v(Blocks.SMOOTH_QUARTZ)); w.set(x, y0 - 1, z, v(Blocks.QUARTZ_BLOCK)); if (Math.abs(a) == 2 && Math.abs(b) > 2 || Math.abs(b) == 2 && Math.abs(a) > 2) { w.set(x, y0 + 1, z, fm(a + b, 9) == 0 ? v(Blocks.QUARTZ_PILLAR) : half(Blocks.QUARTZ_SLAB, false)); if (fm(a + b, 9) == 0) w.set(x, y0 + 2, z, v(Blocks.PEARLESCENT_FROGLIGHT)); } return; }
            if (d > 34) return;
            int R = 32, kind = ri(seed, cx, cz, 1923, 5); double hr = Math.sqrt(Math.max(0, R * R - d * d));
            w.fill(x, y0 - 5 + (int) (d / 8), y0 - 1, z, v(Blocks.CALCITE)); w.set(x, y0, z, d > 30 ? QUARTZ : new BlockState[]{GRASS, v(Blocks.CHERRY_PLANKS), SAND, v(Blocks.PINK_CONCRETE), SNOW}[kind]);
            if (d > 32) return;
            for (int y = 1; y <= hr; y++) { double s = Math.sqrt(d * d + y * y); if (s > R - 1.3) { boolean rib = y % 8 == 0 || Math.abs(a) < 1 || Math.abs(b) < 1 || Math.abs(Math.abs(a) - Math.abs(b)) < 1; w.set(x, y0 + y, z, path && y < 6 ? AIR : rib ? v(Blocks.QUARTZ_BLOCK) : v(Blocks.PINK_STAINED_GLASS)); } }
            if (d > 30) return;
            if (d < 2.2) { int hh = d < 1 ? 7 : 2; w.fill(x, y0 + 1, y0 + hh, z, v(Blocks.QUARTZ_BLOCK)); if (d < 1) w.set(x, y0 + 8, z, m("heartstone")); return; }                       // 心石
            int p = Math.abs(a) - 14, q = Math.abs(b) - 14; if (Math.abs(p) <= 1 && q == 0) { int n = (a > 0 ? 1 : 0) + (b > 0 ? 2 : 0); w.fill(x, y0 + 1, y0 + 4, z, v(Blocks.CHERRY_PLANKS)); if (p == 0) exit(w, x, y0 + 1, z, n == 0 ? "white" : n == 1 ? "blue" : n == 2 ? "glass" : "wooden"); return; }     // 四扇門，各通向一個夢
            if (kind == 0 && Outdoor2.tree(w, x, z, y0, 9, 8, 0.4, Blocks.CHERRY_LOG, leaf(Blocks.CHERRY_LEAVES), seed, 1924, (s, t) -> y0)) return; double u = u(seed, x, z, 1925);
            if (kind == 1 && fm(a, 8) == 3 && fm(b, 8) == 3) w.set(x, y0 + 1, z, seat("seat_red", N)); if (kind == 2 && d > 18) { w.set(x, y0, z, d > 28 ? SAND : WATER); w.set(x, y0 - 1, z, SAND); } if (kind == 3 && u < 0.03) w.fill(x, y0 + 1, y0 + 1 + ri(seed, x, z, 1926, 9), z, v(Blocks.AMETHYST_BLOCK)); if (kind == 4 && u < 0.1) w.set(x, y0 + 1, z, Blocks.SNOW.defaultBlockState()); if (kind == 0 && u < 0.3) w.set(x, y0 + 1, z, v(u < 0.15 ? Blocks.PINK_PETALS : Blocks.SHORT_GRASS));
        }
    }

    /** 一扇門，一個衣櫃大小的黑。關上門之後，你什麼都不能做，只能思考。 */
    static final class L136 extends Kit3 {
        static final int P = 64;
        L136() { super("level_136"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 32, F + 1, fd(z, P) * P + 34); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 32, b = fm(z, P) - 32, aa = Math.abs(a); w.fill(x, F - 4, F + 40, z, m("iris_black"));
            if (aa <= 2 && b >= 0 && b <= 26) { w.fill(x, F + 1, F + 34, z, AIR); w.set(x, F, z, m("iris_black")); if (b > 16 && u(seed, x, z, 1931) < 0.2) w.set(x, F + 1, z, v(u(seed, x, z, 1932) < 0.4 ? Blocks.SKELETON_SKULL : Blocks.BONE_BLOCK)); if (b == 0 && a == 0) { exit(w, x, F + 1, z, "dark_wood"); w.fill(x, F + 3, F + 34, z, m("iris_black")); } else if (b == 0) w.fill(x, F + 1, F + 34, z, m("iris_black")); }
        }
    }

    /** 飛蛾研究室：每一間都一樣。桌子、煤油燈、四扇門、一整面的標本櫃。 */
    static final class L137 extends Kit3 {
        static final int C = 26;
        final BlockState wood = v(Blocks.DARK_OAK_PLANKS), old = m("rotten_planks"), moth = m("moth_case");
        L137() { super("level_137"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 13, F + 1, fd(z, C) * C + 18); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = 14; w.set(x, F - 1, z, STONE); w.set(x, F, z, nn(seed, x, z, 8, 1941) > 0.6 ? old : v(Blocks.SPRUCE_PLANKS)); w.set(x, F + H, z, fm(a, 6) == 1 ? v(Blocks.STRIPPED_DARK_OAK_WOOD) : wood); w.set(x, F + H + 1, z, STONE); if (fm(a, 6) == 1) w.set(x, F + H - 1, z, v(Blocks.STRIPPED_DARK_OAK_WOOD));
            if (a == 0 || b == 0) {
                int o = a == 0 ? b : a; boolean open = Math.abs(o - 13) <= 1 && !(a == 0 && b == 0); w.fill(x, F + 1, F + H, z, wood); if (open) { w.fill(x, F + 1, F + 4, z, AIR); if (o == 13 && a == 0 && u(seed, cx, cz, 1942) < 0.07) exit(w, x, F + 1, z, "wooden"); return; } if (o == 11 || o == 15) w.fill(x, F + 1, F + 5, z, v(Blocks.STRIPPED_DARK_OAK_WOOD)); return;
            }
            boolean wx = a == 1 || a == C - 1, wz = b == 1 || b == C - 1; int o = wx ? b : a;
            if ((wx || wz) && !(wx && wz) && Math.abs(o - 13) > 3 && o > 2 && o < C - 2) { double k = u(seed, cx * 9L + (wx ? a : 50 + b), cz * 5L + o / 13, 1943); w.set(x, F + 1, z, v(Blocks.DARK_OAK_PLANKS)); w.fill(x, F + 2, F + 8, z, k < 0.2 ? v(Blocks.CHISELED_BOOKSHELF) : k < 0.3 && u(seed, x, z, 1944) < 0.6 ? v(Blocks.GLASS) : moth); w.set(x, F + 9, z, half(Blocks.DARK_OAK_SLAB, false)); return; }
            if (a >= 11 && a <= 15 && b >= 12 && b <= 14) { w.set(x, F + 1, z, b == 13 || a == 11 || a == 15 ? v(Blocks.MANGROVE_PLANKS) : AIR); w.set(x, F + 2, z, half(Blocks.MANGROVE_SLAB, false)); if (a == 14 && b == 13) w.set(x, F + 3, z, LANTERN); else if (u(seed, x, z, 1945) < 0.4) w.set(x, F + 3, z, v(Blocks.WHITE_CARPET)); return; }
            if (a == 13 && b == 15) w.set(x, F + 1, z, seat("seat_wood", N)); if (a == 13 && b == 13) hang(w, x, z, F + H - 1, 4, HUNG);
            if (nn(seed, x, z, 5, 1946) > 0.55) w.set(x, F + 1, z, Blocks.SNOW.defaultBlockState()); if ((a == 4 || a == 22) && (b == 4 || b == 22) && u(seed, x, z, 1947) < 0.5) { w.set(x, F + 1, z, v(Blocks.BARREL)); w.set(x, F + 2, z, v(Blocks.CANDLE).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true)); }        // 一層蛾的鱗粉
        }
    }

    /** 「我可以是錯的，但我也可以與眾不同。」白色的畫布森林，只有一幅有顏色。 */
    static final class L138 extends Kit3 {
        static final int C = 26;
        L138() { super("level_138"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 1, F + 1, fd(z, C) * C + 1); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 13, b = fm(z, C) - 13; w.set(x, F - 1, z, WHITE); w.set(x, F, z, WHITE); w.fill(x, F + 60, F + 61, z, WHITE); if (fm(x, 13) == 6 && fm(z, 13) == 6) w.set(x, F + 20, z, glow(14));
            boolean right = fm(cx, 5) == 2 && fm(cz, 5) == 2; int aa = Math.abs(a), kind = right ? 9 : ri(seed, cx, cz, 1951, 6); BlockState k = BLACK;
            if (b == 0 && aa <= 8) for (int y = 0; y <= 20; y++) { boolean fr = aa == 8 || y == 0 || y == 20; BlockState s = WHITE; if (fr) s = k; else if (kind == 9) s = y > 12 ? v(Blocks.ORANGE_CONCRETE) : y > 8 && aa < 5 - Math.abs(y - 8) + 1 ? v(Blocks.YELLOW_CONCRETE) : y > 8 ? v(Blocks.ORANGE_TERRACOTTA) : y < 8 ? v(Blocks.BLUE_CONCRETE) : v(Blocks.LIGHT_BLUE_CONCRETE);
                else if (kind == 1) { double e = Math.hypot(a * 0.7, (y - 10) * 1.3); s = e < 2 ? k : e < 3.6 ? v(Blocks.GRAY_CONCRETE) : e > 5 && e < 6.2 ? k : WHITE; } else if (kind == 2) s = Math.hypot(a, y - 14) < 2.6 || y < 11 && aa < 4 - Math.abs(y - 5) / 3 ? v(Blocks.GRAY_CONCRETE) : WHITE; else if (kind == 3) s = y < 9 && Math.abs(a - 3) < 2 || y >= 9 && y < 15 && fm(a, 2) == 0 && a > 0 && a < 7 ? k : WHITE;
                w.set(x, F + 7 + y, z, s); }
            if (b == 0 && aa <= 9 && aa >= 0) { w.set(x, F + 6, z, k); } if (b == 1 && aa <= 9) w.set(x, F + 6, z, k);
            if (b == 0 && (aa == 7)) w.fill(x, F + 1, F + 5, z, k); if (b == -3 && aa == 0) w.fill(x, F + 1, F + 12, z, k); if (b == -2 && a == 0) w.fill(x, F + 13, F + 27, z, k); if (aa <= 2 && b == 0) w.fill(x, F + 28, F + 31 - aa, z, k);
            if (right && b == 1 && aa <= 2) w.fill(x, F + 1, F + 5, z, aa == 2 ? k : m("sunset_canvas")); if (kind == 2 && b == 6 && aa <= 1) { w.fill(x, F + 1, F + 3, z, k); } if (kind == 2 && b == 6 && a == 0) w.fill(x, F + 4, F + 10, z, v(Blocks.GRAY_CONCRETE));                          // 有人坐在畫前
        }
    }

    private Hundreds3() {}
}
