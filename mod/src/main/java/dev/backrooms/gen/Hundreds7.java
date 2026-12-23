package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 176–188。176 只有英文 Wiki 有（Canaan's Canyons）。 */
final class Hundreds7 {
    /** 迦南峽谷：往每個方向都沒有盡頭的乾燥砂岩迷宮。 */
    static final class L176 extends Kit3 {
        static final Block[] STRATA = {Blocks.RED_SANDSTONE, Blocks.TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.SMOOTH_RED_SANDSTONE, Blocks.SANDSTONE, Blocks.YELLOW_TERRACOTTA, Blocks.RED_TERRACOTTA, Blocks.TERRACOTTA, Blocks.CUT_RED_SANDSTONE};
        L176() { super("level_176"); }
        /** 離峽谷中線多遠（0 = 谷底正中）。 */
        static double gap(long seed, int x, int z) { return Math.min(Math.abs(nn(seed, x, z, 74, 2601) - 0.5), Math.abs(nn(seed, x, z, 120, 2602) - 0.5) * 0.8); }
        static int ground(long seed, int x, int z) { double g = gap(seed, x, z); int fl = F + 4 + (int) (nn(seed, x, z, 30, 2603) * 7); return g < 0.032 ? fl : (int) Math.min(F + 88 + nn(seed, x, z, 60, 2604) * 50, fl + Math.pow((g - 0.032) / 0.03, 0.55) * 74); }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 500; i++) if (gap(seed, x + i, z) < 0.012) return at(x + i, ground(seed, x + i, z) + 1, z); return null; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double d = gap(seed, x, z); int warp = (int) (nn(seed, x, z, 50, 2605) * 9); w.fill(x, 0, 4, z, STONE); for (int y = 5; y <= g; y++) w.set(x, y, z, v(STRATA[Math.floorMod((y + warp) / 3, STRATA.length)])); if (d < 0.032) { w.fill(x, g - 2, g, z, SAND); if (u(seed, x, z, 2606) < 0.012) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH)); if (d < 0.004) w.set(x, g, z, v(Blocks.RED_SAND)); }
            int cx = fd(x, 40), cz = fd(z, 40), X = cx * 40 + 20, Z = cz * 40 + 20, a = x - X, b = z - Z; double q = u(seed, cx, cz, 2607);
            // 崖壁裡鑿出來的房間；木梯與布棚。最裡面偶爾有一條窄窄的洞穴通往錫安
            if (q < 0.4 && Math.abs(a) <= 7 && Math.abs(b) <= 5 && gap(seed, X, Z) > 0.036) { for (int f = 0; f < 3; f++) { int y = F + 14 + f * 13; if (g < y + 11) continue; boolean e = Math.abs(a) == 7 || Math.abs(b) == 5; if (!e) { w.fill(x, y + 1, y + 7, z, AIR); w.set(x, y, z, v(Blocks.STRIPPED_ACACIA_WOOD)); if (a == 5 && b == 0) w.set(x, y + 7, z, LANTERN); if (a == -5 && b == 3) w.set(x, y + 1, z, v(Blocks.DECORATED_POT)); if (a == 0 && b == -4) w.fill(x, f == 0 ? y + 1 : y - 6, f < 2 ? y + 13 : y + 1, z, ladder(S)); if (a == 3 && b == -3) w.set(x, y + 1, z, v(Blocks.ORANGE_CARPET)); } else if (Math.abs(a) == 7 && b == 0) { w.fill(x, y + 1, y + 3, z, AIR); } } if (q < 0.1 && a == -6 && b == 0) w.fill(x, F + 15, F + 17, z, m("narrow_cave")); }
            else if (q < 0.4 && Math.abs(b) <= 1 && a > 6 && a < 34 && gap(seed, X, Z) > 0.036 && g > F + 26) w.fill(x, F + 15, F + 18, z, AIR);
            int br = fm(z, 64); if (br >= 30 && br <= 32 && d < 0.034 && u(seed, fd(x, 60), fd(z, 64), 2608) < 0.7) { w.set(x, F + 46, z, v(Blocks.SPRUCE_PLANKS)); if (br != 31) w.set(x, F + 47, z, v(Blocks.SPRUCE_FENCE)); }                                             // 跨過峽谷的木橋
        }
    }

    /** 沒有後牆的豪華劇院。走了一千公里，舞台還是在那裡。 */
    static final class L177 extends Kit3 {
        static final int PX = 200, PZ = 300;
        final BlockState red = v(Blocks.RED_NETHER_BRICKS), gold = v(Blocks.GOLD_BLOCK), aisle = v(Blocks.RED_WOOL);
        L177() { super("level_177"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 100, F + 1, fd(z, PZ) * PZ + 200); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX) - 100, aa = Math.abs(a), row = fm(z, 3), H = 96; w.fill(x, F - 8, F - 1, z, STONE); w.set(x, F, z, v(Blocks.DARK_OAK_PLANKS)); int bay = fm(z, 30), b = Math.abs(bay - 15);
            int side = 76 + (int) (u(seed, fd(x, PX), fd(z, 30), 2611) * 8);
            if (aa >= side) {                                                                                      // 側牆：三層包廂，金色的框
                w.fill(x, F + 1, F + H, z, red); int in = aa - side; for (int k = 0; k < 4; k++) { int y = F + 14 + k * 19; if (b <= 11 && in < 9) { int t = round(bay - 15, 11.5, 13); w.fill(x, y + 1, y + Math.max(1, t), z, in == 0 && t < 3 ? gold : AIR); w.set(x, y, z, aisle); if (in == 0) { w.set(x, y + 1, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, y, z, gold); } if (in == 3 && row == 1) w.set(x, y + 1, z, seat("seat_red", S)); if (in == 5 && b == 0) w.set(x, y + 7, z, glow(8)); } }
                if (in == 0 && b >= 12) w.fill(x, F + 1, F + H, z, b == 15 ? gold : v(Blocks.DARK_OAK_LOG)); if (in < 9 && b == 0 && in == 8) w.fill(x, F + 1, F + 14, z, red); return;
            }
            double t = aa / (double) side; int ceil = (int) (H - t * t * 26); w.fill(x, F + ceil, F + H, z, red); if (fm(z, 30) == 0 || fm(a, 25) == 0) w.set(x, F + ceil - 1, z, gold); w.fill(x, F + H, F + H + 3, z, STONE);
            boolean lane = aa <= 2 || Math.abs(aa - 38) <= 1 || aa >= side - 3; if (lane) { w.set(x, F, z, aisle); if (row == 1 && (aa == 2)) w.set(x, F, z, v(Blocks.YELLOW_TERRACOTTA)); } else if (row == 1 && u(seed, x, z, 2612) > 0.004) { w.set(x, F + 1, z, seat("seat_red", S)); }
            if (fm(z, PZ) == 0 && (lane || row == 0)) { w.set(x, F, z, gold); if (aa == side - 2) { exit(w, x, F + 1, z, "dark_wood"); w.set(x, F + 5, z, SIGN); } }                       // 每一千排，就有一處明確標記的出口
            if (row == 2 && aa > 20 && aa < 24 && fm(z, 150) == 74) w.set(x, F, z, m("seat_gap"));
            double c = Math.hypot(a, bay - 15); if (c < 8 && ceil > 80) { if (c < 1) w.fill(x, F + 66, F + ceil - 1, z, CHAIN); int y = F + 64 - (int) (8 - c) / 2; if (fm((int) c, 3) == 0) w.set(x, y, z, v(Blocks.OCHRE_FROGLIGHT)); else if (c > 1) w.set(x, y + 1, z, gold); if (c < 1) w.set(x, F + 7, z, glow(10)); } if (aa == 40 && b == 0) w.set(x, F + 7, z, glow(9));
            // 永遠亮著的舞台：紅幕、金框、腳燈。走道從台下穿過去，另一頭還是一樣的座位、一樣的舞台
            int st = fm(z, PZ) - 140; if (st >= 0 && st <= 22) {
                w.fill(x, F + 1, F + ceil - 1, z, AIR); boolean under = aa <= 2; w.fill(x, F + 1, F + 5, z, v(Blocks.DARK_OAK_PLANKS)); if (under) w.fill(x, F + 1, F + 4, z, AIR); w.set(x, F + 5, z, m("stage_floor"));
                int o = round(a, 46, 62); if (st == 22) { if (fm(a, 4) == 0 && aa < 46) w.set(x, F + 6, z, LAMP); if (o < 0) w.fill(x, F + 6, F + ceil, z, red); else { w.fill(x, F + 6 + o, F + ceil, z, red); w.set(x, F + 6 + o, z, gold); } if (aa == 46) w.fill(x, F + 6, F + 20, z, gold); }
                else if (st == 20 && o > 0) { int drop = 14 + (int) (Math.abs(Math.sin(a / 7.0)) * 6); w.fill(x, F + 6 + Math.max(0, o - drop), F + 6 + o, z, fm(a, 3) == 0 ? v(Blocks.RED_CONCRETE) : aisle); if (aa > 36) w.fill(x, F + 6, F + 6 + o, z, fm(a, 3) == 0 ? v(Blocks.RED_CONCRETE) : aisle); }
                else if (st == 0) w.fill(x, F + 6, F + ceil, z, fm(a, 3) == 0 ? v(Blocks.RED_CONCRETE) : aisle);
                if (st == 12 && fm(a, 12) == 0 && aa < 44) { w.set(x, F + 44 - aa / 2, z, LAMP); w.set(x, F + 12, z, glow(15)); w.set(x, F + 26, z, glow(15)); }
            }
        }
    }

    /** 沒有盡頭的日式町屋。庭院裡有溫泉，遠處有水聲和笛音。 */
    static final class L178 extends Kit3 {
        static final int P = 48;
        final BlockState wood = v(Blocks.DARK_OAK_LOG), tat = m("tatami"), shoji = m("shoji"), floor = v(Blocks.SPRUCE_PLANKS);
        L178() { super("level_178"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 24, F + 2, fd(z, P) * P + 5); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), dx = a - 24, dz = b - 24, r = Math.max(Math.abs(dx), Math.abs(dz)); boolean yard = u(seed, cx, cz, 2621) < 0.45, tall = !yard && u(seed, cx, cz, 2622) < 0.35; w.fill(x, F - 6, F - 1, z, STONE); w.set(x, F, z, v(Blocks.COARSE_DIRT));
            if (yard && r <= 14) {                                                                                 // 中庭溫泉
                double d = Math.hypot(dx * 0.85, dz) + (nn(seed, x, z, 5, 2623) - 0.5) * 3; w.set(x, F, z, nn(seed, x, z, 6, 2624) > 0.5 ? v(Blocks.MOSS_BLOCK) : GRAVEL); if (d < 6) { w.fill(x, F - 2, F - 1, z, STONE); w.set(x, F, z, m("onsen_water")); w.set(x, F - 1, z, m("onsen_water")); } else if (d < 7.2) w.set(x, F + 1, z, u(seed, x, z, 2625) < 0.5 ? v(Blocks.ANDESITE) : v(Blocks.MOSSY_COBBLESTONE)); if (dx == 10 && dz == -10) { w.fill(x, F + 1, F + 3, z, v(Blocks.STONE_BRICK_WALL)); w.set(x, F + 4, z, LANTERN); } double t = Math.hypot(dx + 10, dz + 10); if (t < 1) w.fill(x, F + 1, F + 9, z, v(Blocks.CHERRY_LOG)); if (t < 6) { int h = (int) Math.sqrt(36 - t * t) / 2; w.fill(x, F + 11 - h / 2, F + 10 + h, z, leaf(Blocks.CHERRY_LEAVES)); } if (u(seed, x, z, 2626) < 0.12 && d > 8 && r > 9) w.fill(x, F + 1, F + 8 + ri(seed, x, z, 2627, 6), z, v(Blocks.BAMBOO)); return;
            }
            int H = tall ? 26 : 13; w.set(x, F + 1, z, floor); boolean corr = a < 4 || b < 4, eng = yard && r <= 17; w.fill(x, F + H, F + 32, z, v(Blocks.DARK_OAK_PLANKS)); if (fm(a, 6) == 0 || fm(b, 6) == 0) w.set(x, F + H - 1, z, wood);
            if (corr || eng) { if (eng && r == 15 && (fm(dx + 15, 10) == 0 || fm(dz + 15, 10) == 0) && Math.abs(dx) + Math.abs(dz) != 0) { if (Math.abs(dx) == 15 && fm(dz + 15, 10) == 0 || Math.abs(dz) == 15 && fm(dx + 15, 10) == 0) w.fill(x, F + 2, F + H, z, wood); } if (corr && fm(a + b, 12) == 6 && (a == 1 || b == 1)) { w.set(x, F + H - 2, z, m("paper_lantern")); w.set(x, F + 6, z, glow(10)); } if (eng && fm(a + b, 16) == 0 && r == 17) w.set(x, F + H - 2, z, m("paper_lantern")); return; }
            // 房間：半疊一格的榻榻米、紙門，有些推得開
            int ra = fm(a - 4, 22), rb = fm(b - 4, 22), rx = fd(a - 4, 22), rz = fd(b - 4, 22), k = yard ? 1 : ri(seed, cx * 5L + rx, cz * 5L + rz, 2628, 5); boolean ea = ra == 0 || a == P - 1, eb = rb == 0 || b == P - 1; w.set(x, F + 1, z, k == 0 || k == 3 ? floor : tat); if (ea || eb) { int s = ea ? rb : ra; boolean post = fm(s, 5) == 0; boolean open = !post && fm(s, 11) >= 6 && fm(s, 11) <= 9; if (!open) { w.fill(x, F + 2, F + 8, z, post ? wood : u(seed, x, z, 2629) < 0.03 ? m("dark_wall_spot") : shoji); } w.set(x, F + 9, z, wood); w.fill(x, F + 10, F + H - 1, z, post ? wood : v(Blocks.WHITE_TERRACOTTA)); return; }
            if (ra == 11 && rb == 11) { w.set(x, F + H - 2, z, m("paper_lantern")); w.set(x, F + 6, z, glow(11)); } if (k == 0) { if (rb == 1 && ra > 3 && ra < 16) w.set(x, F + 2, z, ra == 6 ? v(Blocks.FURNACE) : ra == 9 ? v(Blocks.WATER_CAULDRON) : v(Blocks.STRIPPED_SPRUCE_LOG)); if (rb == 1 && ra == 18) w.fill(x, F + 2, F + 4, z, WHITE); } else if (k == 1) { if (Math.abs(ra - 11) <= 1 && rb == 11 && ra != 11) w.set(x, F + 2, z, half(Blocks.DARK_OAK_SLAB, false)); if (rb == 1 && ra == 4) w.fill(x, F + 2, F + 6, z, m("kimono")); } else if (k == 2) { if (ra > 6 && ra < 9 && rb > 4 && rb < 9) w.set(x, F + 2, z, v(rb < 6 ? Blocks.WHITE_CARPET : Blocks.LIGHT_BLUE_CARPET)); } else if (k == 3) { if (rb == 1 && ra > 4 && ra < 17 && ra % 3 == 0) w.fill(x, F + 2, F + 3, z, m("katana_rack")); } else if (tall) { if (ra == 19 && rb == 3) w.set(x, F + 2, z, v(Blocks.DECORATED_POT)); }
        }
    }

    /** 一間接一間的慈善二手店，衣架排到看不見的地方。 */
    static final class L179 extends Kit3 {
        static final int R = 56;
        L179() { super("level_179"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + 28, F + 1, fd(z, R) * R + 28); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, R), b = fm(z, R), cx = fd(x, R), cz = fd(z, R), k = ri(seed, cx, cz, 2631, 5), H = 11 + ri(seed, cx, cz, 2632, 3) * 7; w.fill(x, F - 5, F - 1, z, STONE); w.set(x, F, z, k == 3 ? v(Blocks.BROWN_WOOL) : fm(x / 2 + z / 2, 2) == 0 ? v(Blocks.SMOOTH_STONE) : v(Blocks.POLISHED_ANDESITE)); w.fill(x, F + H, F + 34, z, mod(ModBlocks.CEILING_TILE));
            BlockState wall = new BlockState[]{m("almond_plaster"), v(Blocks.WHITE_TERRACOTTA), m("cream_wall"), v(Blocks.DARK_OAK_PLANKS), v(Blocks.CALCITE)}[k]; if (a == 0 || b == 0) { int s = a == 0 ? b : a; w.fill(x, F + 1, F + 34, z, wall); double q = u(seed, a == 0 ? cx * 2L : fd(x, R) * 2L + 1, cz, 2633); if (Math.abs(s - 28) <= (q < 0.4 ? 14 : 3) && a + b != 0) w.fill(x, F + 1, F + (q < 0.4 ? 9 : 5), z, AIR); else if (s == 8 && b == 0 && fm(cx + cz, 2) == 0) exit(w, x, F + 1, z, "wooden"); return; }
            int e = Math.min(Math.min(a, R - a), Math.min(b, R - b)); if (fm(a, 14) == 0 && fm(b, 14) == 0 && H > 11) { w.fill(x, F + 1, F + H, z, WHITE); return; } if (fm(b, 7) == 3 && fm(a, 7) > 0) { w.set(x, F + H, z, fm(a, 7) == 3 ? LAMP : mod(ModBlocks.FLUORESCENT_LIGHT)); if (fm(a, 14) == 6) w.set(x, F + 6, z, glow(k == 3 ? 8 : 13)); }
            if (e < 3 || Math.abs(a - 28) < 3 || Math.abs(b - 28) < 3) return; int p = fm(a, 14), q = fm(b, 5);
            if (k == 2 || k == 3 && b > 28) { if (q == 2 && p > 1 && p < 12) for (int y = 1; y < 8; y++) w.set(x, F + y, z, y % 3 == 0 ? v(Blocks.OAK_PLANKS) : u(seed, x + y * 5L, z, 2634) < 0.6 ? v(Blocks.BOOKSHELF) : u(seed, x + y * 7L, z, 2635) < 0.4 ? v(Blocks.BARREL) : AIR); return; }                    // 書、碗盤、唱片
            if (q == 2 && p > 1 && p < 12) { if (u(seed, fd(x, 14), fd(z, 5), 2637) < 0.8) { w.set(x, F + 2, z, m("clothes_" + ri(seed, x, z, 2638, 4))); w.set(x, F + 1, z, p == 2 || p == 11 ? v(Blocks.IRON_BARS) : AIR); w.set(x, F + 3, z, v(Blocks.IRON_BARS)); } else { w.set(x, F + 1, z, v(Blocks.OAK_PLANKS)); w.set(x, F + 2, z, CLOTHC[ri(seed, x, z, 2639, CLOTHC.length)].defaultBlockState()); } } else if (q == 4 && p == 7 && u(seed, x, z, 2640) < 0.15) w.set(x, F + 1, z, m("mannequin_doll"));
        }
        static final Block[] CLOTHC = {Blocks.RED_CARPET, Blocks.BLUE_CARPET, Blocks.WHITE_CARPET, Blocks.GREEN_CARPET};
    }

    /** 旅者之海：海面會像山坡一樣傾斜。莫提港、灰海、和一艘十七世紀的大帆船。 */
    static final class L180 extends Kit3 {
        static final int P = 480;
        L180() { super("level_180"); }
        /** 每 96 格一塊海，水面高度各自不同；接縫處是用「洋流」（玻璃一樣的牆）隔開的。 */
        static int sea(long seed, int x, int z) { int cx = fd(x, 160), cz = fd(z, 160); return fm(cx, 3) == 1 && fm(cz, 3) == 1 ? F + 40 : F + 24 + ri(seed, cx, cz, 2641, 5) * 9; }
        static double port(int x, int z) { return Math.hypot(fm(x, P) - 240, fm(z, P) - 240); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 240, F + 46, fd(z, P) * P + 240); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int s = sea(seed, x, z), edge = Math.max(Math.max(sea(seed, x + 1, z), sea(seed, x - 1, z)), Math.max(sea(seed, x, z + 1), sea(seed, x, z - 1))), cx = fd(x, 160), cz = fd(z, 160); boolean grey = u(seed, cx, cz, 2642) < 0.18 && !(fm(cx, 3) == 1 && fm(cz, 3) == 1); double r = port(x, z) + (nn(seed, x, z, 16, 2643) - 0.5) * 12; int bed = 6 + (int) (nn(seed, x, z, 40, 2644) * 14), a = fm(x, P) - 240, b = fm(z, P) - 240;
            if (r < 62) { int g = r < 46 ? F + 45 : F + 45 - (int) (r - 46); terr(w, x, z, g, r < 44 ? a > -24 && a < 24 && Math.abs(b) < 24 ? COBBLE : GRASS : STONE, STONE); if (g < s) w.fill(x, g + 1, s, z, WATER); if (r < 46) town(w, x, z, a, b, g, seed); return; }
            w.fill(x, 0, bed, z, STONE); w.set(x, bed, z, grey ? v(Blocks.LIGHT_GRAY_CONCRETE_POWDER) : SAND); if (edge > s) { w.fill(x, bed, edge, z, m("sea_current")); return; } w.fill(x, bed + 1, s, z, grey ? m("grey_sea") : WATER); if (grey) w.fill(x, bed + 1, s - 1, z, WATER);
            if (Math.abs(b) <= 2 && a > 46 && a < 74) { w.set(x, F + 43, z, v(Blocks.SPRUCE_PLANKS)); if (Math.abs(b) == 2 && fm(a, 6) == 0) w.fill(x, bed, F + 45, z, v(Blocks.STRIPPED_SPRUCE_LOG)); return; } if (Math.abs(a - 68) <= 26 && b > 2 && b < 16) ship(w, x, z, a - 68, b - 9, F + 40, seed);
            int ix = fm(x, 160) - 80, iz = fm(z, 160) - 80; if (!(fm(cx, 3) == 1 && fm(cz, 3) == 1)) { double q = u(seed, cx, cz, 2645); if (q < 0.4) { double d = Math.hypot(ix, iz) + nn(seed, x, z, 10, 2646) * 8; if (d < 26) { int g = s + (int) ((26 - d) * 0.35); w.fill(x, bed, g, z, g > s + 3 ? DIRT : SAND); w.set(x, g, z, g > s + 3 ? GRASS : SAND); Hundreds4.palm(w, x, z, seed, 13, 2647, (m, n) -> { double e = Math.hypot(fm(m, 160) - 80, fm(n, 160) - 80); return e < 12 ? s + (int) ((26 - e - nn(seed, m, n, 10, 2646) * 8) * 0.35) : -1; }); } } else if (q < 0.7 && Math.abs(ix) <= 26 && Math.abs(iz) < 8) ship(w, x, z, ix, iz, s, seed); }
        }

        /** 三桅大帆船：船身 p −26..26、寬 q。 */
        void ship(Writer w, int x, int z, int p, int q, int s, long seed) {
            double t = Math.abs(p) / 26.0, hw = p > 0 ? 5.6 * Math.sqrt(Math.max(0, 1 - t * t * t)) : 5.6 * (1 - t * t * 0.25); int aq = Math.abs(q); if (aq > hw) { if (q == 0 && p > 20) w.set(x, s + 8 + (p - 20) / 2, z, v(Blocks.SPRUCE_LOG)); return; } int deck = s + 5 + (p < -16 ? 6 : p > 18 ? 2 : 0), keel = s - 4 + (int) (aq * aq / 9.0); boolean hull = aq + 1 > hw || Math.abs(p) == 26; w.fill(x, keel, deck + (hull ? 1 : 0), z, hull ? v(Blocks.DARK_OAK_PLANKS) : AIR); w.set(x, keel, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, deck, z, v(Blocks.SPRUCE_PLANKS)); if (hull) { w.set(x, s + 2, z, v(Blocks.SPRUCE_PLANKS)); if (fm(p, 5) == 0 && p > -16) w.set(x, s + 3, z, v(Blocks.BLACK_CONCRETE)); if (p < -16 && fm(p, 3) == 0) w.set(x, s + 8, z, v(Blocks.YELLOW_STAINED_GLASS)); }
            int mast = p == -14 ? 34 : p == 0 ? 44 : p == 14 ? 38 : 0; if (mast > 0 && q == 0) { w.fill(x, keel + 1, deck + mast, z, v(Blocks.STRIPPED_SPRUCE_LOG)); } if ((p == -13 || p == 1 || p == 15) && aq <= 5) { int mm = p == 1 ? 40 : 32; for (int k = 0; k < 3; k++) { int y = deck + 10 + k * 10; if (y < deck + mm) { w.set(x, y + 8, z, v(Blocks.SPRUCE_FENCE)); if (u(seed, fd(x, 60), k * 7L + p, 2648) < 0.5) w.fill(x, y + 1, y + 7, z, u(seed, x, y + z, 2649) < 0.06 ? AIR : WHITE); } } } if (p == -5 && q == 0) w.fill(x, keel + 1, deck, z, AIR); if (p == -4 && q == 0) w.fill(x, keel + 1, deck, z, ladder(WEST)); if (p == -9 && q == 2) w.chest(x, keel + 2, z, EAST, h(seed, x, z, 2650));
        }

        void town(Writer w, int x, int z, int a, int b, int g, long seed) {
            int hx = fm(a + 45, 18) - 3, hz = fm(b + 45, 20) - 3, ix = fd(a + 45, 18), iz = fd(b + 45, 20); if (Math.abs(a) < 11 && Math.abs(b) < 11) { double d = Math.hypot(a, b); if (d < 5) { w.fill(x, g, g, z, d > 3.8 ? STONE : WATER); w.fill(x, g - 1, g - 1, z, STONE); if (d > 3.8) w.set(x, g + 1, z, v(Blocks.STONE_BRICKS)); if (d < 0.8) w.fill(x, g, g + 8, z, v(Blocks.CHISELED_STONE_BRICKS)); } return; } double r = Math.hypot(ix * 18 - 45 + 9, iz * 20 - 45 + 10); if (r > 36 || Math.abs(ix * 18 - 36) < 16 && Math.abs(iz * 20 - 35) < 16) return;
            if (house(w, x, z, hx, hz, g, HUT, null, h(seed, ix, iz, 2651))) { if (ix == 1 && hx == 6 && hz == 0) exit(w, x, g + 1, z, "wooden"); }
        }
        static final House HUT = new House(12, 13, 2, 5, v(Blocks.STRIPPED_OAK_WOOD), v(Blocks.DARK_OAK_LOG), v(Blocks.BRICKS), PANE, LANTERN, "kitchen", "store", "bed", "study");
    }

    /** 冷得要穿外套的寶石礦區。洞口上的字母，決定你會老多少歲。 */
    static final class L181 extends Kit3 {
        static final int P = 72;
        L181() { super("level_181"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 36, F + 1, fd(z, P) * P + 36); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 36, b = fm(z, P) - 36, cx = fd(x, P), cz = fd(z, P), k = ri(seed, cx, cz, 2661, 7); double d = Math.hypot(a, b) + (nn(seed, x, z, 9, 2662) - 0.5) * 9, ns = Math.abs(a + Math.sin(z / 9.0) * 3 * Math.min(1, (36 - Math.abs(b)) / 12.0)) + nn(seed, x, z, 5, 2663) * 1.6, ew = Math.abs(b + Math.sin(x / 9.0) * 3 * Math.min(1, (36 - Math.abs(a)) / 12.0)) + nn(seed, x, z, 5, 2664) * 1.6; w.fill(x, 0, F + 70, z, STONE);
            int up = d < 22 ? (int) (10 + Math.sqrt(Math.max(0, 484 - d * d)) * (k == 2 ? 2 : 1.1)) : ns < 3.4 || ew < 3.4 ? 8 : 0; double o = u(seed, x, z, 2665); if (up == 0) return; w.fill(x, F + 1, F + up, z, AIR); w.set(x, F, z, o < 0.3 ? GRAVEL : o < 0.6 ? v(Blocks.ANDESITE) : STONE);
            for (int y = up + 1; y < up + 4; y++) if (nn(seed, x + y, z - y, 6, 2666) > 0.72) w.set(x, F + y, z, m("telepath_gem")); if (d > 18 && d < 24 && nn(seed, x, z, 5, 2667) > 0.6) w.fill(x, F + 1, F + 1 + (int) (o * 4), z, k == 1 ? STONE : m("telepath_gem"));
            if (d < 22) { if (Math.abs(a) < 2 && Math.abs(b) < 2) { w.fill(x, F + 1, F + 3, z, a == 0 && b == 0 ? v(Blocks.STRIPPED_OAK_LOG) : AIR); if (a == 0 && b == 0) w.set(x, F + 4, z, m("mine_sign_" + (k < 3 ? "s" : k == 3 ? "a" : k == 4 ? "w" : k == 5 ? "d" : "c"))); } double pool = Math.hypot(a - 10, b + 9); if (pool < 4) { w.set(x, F, z, WATER); w.fill(x, F - 2, F - 1, z, WATER); } if (k == 2 && fm(a, 11) == 0 && Math.abs(b) < 17) { w.fill(x, F + 1, F + up, z, fm(b, 11) == 0 ? v(Blocks.STRIPPED_OAK_LOG) : AIR); } if (fm(a + 30, 15) == 0 && fm(b + 30, 15) == 0) { w.set(x, F + 1, z, LANTERN); w.set(x, F + 7, z, glow(9)); } } else { int s = ns < 3.4 ? b : a; if (fm(s, 9) == 0) { if (Math.min(ns, ew) > 2) w.fill(x, F + 1, F + 8, z, v(Blocks.STRIPPED_OAK_LOG)); w.set(x, F + 8, z, v(Blocks.STRIPPED_OAK_LOG)); } if (fm(s, 18) == 4 && Math.min(ns, ew) < 1.2) w.set(x, F + 6, z, glow(8)); }
        }
    }

    /** 玻璃與鋼的巨大溫室。花海、藍色蘑菇、河，和圍著它的無盡森林。 */
    static final class L182 extends Kit3 {
        static final int P = 460, R = 96;
        L182() { super("level_182"); }
        static double river(int x, int z) { return fm(x, P) - 230 - 126 - Math.sin(z / 30.0) * 12; }
        static int ground(long seed, int x, int z) { double r = Math.hypot(fm(x, P) - 230, fm(z, P) - 230), d = Math.abs(river(x, z)); int g = F + 10 + (int) (nn(seed, x, z, 40, 2671) * 9 * Math.min(1, Math.max(0, r - R - 6) / 20)); return d < 12 ? Math.min(g, (int) (F + 5 + d * 0.45)) : g; }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 230, F + 11, fd(z, P) * P + 230 + 74); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 230, b = fm(z, P) - 230, g = ground(seed, x, z); double r = Math.hypot(a, b), an = Math.toDegrees(Math.atan2(b, a)); BlockState steel = v(Blocks.IRON_BLOCK), gl = GLASS;
            if (r > R + 1) { terr(w, x, z, g, GRASS, DIRT); if (g < F + 9) w.fill(x, g + 1, F + 9, z, WATER); if (Math.abs(a) <= 3 && b > 0 && r < R + 40) { w.set(x, g, z, v(Blocks.DIRT_PATH)); return; } if (Outdoor2.tree(w, x, z, g, 10, 20, 0.85, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 2672, (p, q) -> { int y = ground(seed, p, q); double t = Math.hypot(fm(p, P) - 230, fm(q, P) - 230); return t > R + 9 && y > F + 9 && !(Math.abs(fm(p, P) - 230) < 6 && fm(q, P) > 230 && t < R + 44) ? y : -40; })) return; if (g > F + 9 && u(seed, x, z, 2673) < 0.35) w.set(x, g + 1, z, v(Blocks.FERN)); return; }
            int Y = F + 10; terr(w, x, z, Y, GRASS, DIRT); double hh = Math.sqrt(Math.max(0, (R + 1.0) * (R + 1.0) - r * r)) * 0.98; int top = (int) hh, next = (int) (Math.sqrt(Math.max(0, (R + 1.0) * (R + 1.0) - (r + 1) * (r + 1))) * 0.98); boolean rib = fm((int) Math.round(an), 15) == 0 && r > 12, hoop = false; for (int y = next; y <= top; y++) { hoop = y % 14 == 0; w.set(x, Y + 1 + y, z, rib || hoop ? steel : gl); } if (r > R - 1) { if (Math.abs(a) <= 3) { w.fill(x, Y + 1, Y + 7, z, AIR); if (b < 0 && a == 0) exit(w, x, Y + 1, z, "glass"); else if (b < 0) w.fill(x, Y + 1, Y + 7, z, steel); } return; }
            if (Math.abs(a) <= 3 || r > 30 && r < 35) { w.set(x, Y, z, v(Blocks.SMOOTH_SANDSTONE)); return; } if (r < 14) { w.set(x, Y, z, r < 12 ? WATER : v(Blocks.STONE_BRICKS)); if (r < 12) w.set(x, Y - 1, z, STONE); if (r >= 12) w.set(x, Y + 1, z, v(Blocks.STONE_BRICKS)); if (r < 1.5) w.fill(x, Y - 1, Y + 11, z, v(Blocks.QUARTZ_PILLAR)); return; }
            if (r > 70 && b > 0 && Math.abs(a - 9) <= 3 && Math.abs(b - 70) <= 3) return;
            int zone = a > 0 ? b > 0 ? 0 : 1 : b > 0 ? 2 : 3; double q = u(seed, x, z, 2674);
            switch (zone) {
                case 0 -> { if (q < 0.75) w.set(x, Y + 1, z, pick(seed, x, z, 2675, Blocks.RED_TULIP, Blocks.POPPY, Blocks.ALLIUM, Blocks.CORNFLOWER, Blocks.ORANGE_TULIP, Blocks.OXEYE_DAISY, Blocks.PINK_TULIP)); }                                              // 花海
                case 1 -> { if (Outdoor2.tree(w, x, z, Y, 15, 24, 0.8, Blocks.JUNGLE_LOG, leaf(Blocks.JUNGLE_LEAVES), seed, 2676, (s, t) -> inside(s, t, 1) ? Y : -40)) return; if (q < 0.5) w.set(x, Y + 1, z, v(Blocks.FERN)); }
                case 2 -> { w.set(x, Y, z, q < 0.5 ? v(Blocks.PODZOL) : v(Blocks.MYCELIUM)); shroom(w, x, z, Y, seed, m("blue_cap"), 17, 2677, 2); if (q < 0.06) w.set(x, Y + 1, z, m("yellow_cup")); }             // 藍色的蘑菇，暗的時候會亮
                default -> { w.set(x, Y, z, q < 0.6 ? v(Blocks.MOSS_BLOCK) : v(Blocks.ROOTED_DIRT)); if (q < 0.09) w.set(x, Y + 1, z, m("scarlet_cup")); shroom(w, x, z, Y, seed, v(Blocks.RED_MUSHROOM_BLOCK), 25, 2678, 3); }
            }
        }
        static boolean inside(int x, int z, int zone) { int a = fm(x, P) - 230, b = fm(z, P) - 230; double r = Math.hypot(a, b); return r > 42 && r < 78 && (a > 9) == (zone < 2) && Math.abs(a) > 9 && (b > 8) == (zone % 2 == 0) && Math.abs(b) > 8; }
        static void shroom(Writer w, int x, int z, int y, long seed, BlockState cap, int c, int salt, int zone) { int cx = fd(x, c), cz = fd(z, c), X = cx * c + c / 2, Z = cz * c + c / 2; if (u(seed, cx, cz, salt) > 0.75 || !inside(X, Z, zone)) return; int hh = 9 + ri(seed, cx, cz, salt + 50, 14); double d = Math.hypot(x - X, z - Z), R = 4 + hh / 4.0; if (d < 1.2) w.fill(x, y + 1, y + hh, z, v(Blocks.MUSHROOM_STEM)); if (d <= Math.min(R, c / 2.0 - 0.5)) w.set(x, y + hh + 1 - (int) (d * d / R / 2.2), z, cap); }
    }

    /** 潔淨下水道：全部貼著泳池磁磚，水乾淨得不對勁。 */
    static final class L183 extends Kit3 {
        static final int P = 64, LH = 42;
        final BlockState tile = mod(ModBlocks.POOL_TILE), white = v(Blocks.WHITE_GLAZED_TERRACOTTA);
        L183() { super("level_183"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 32 + 5, F + LH + 1, fd(z, P) * P + 6); }

        @Override public void column(Writer w, int x, int z, long seed) {
            w.fill(x, F - 8, F + LH * 3 + 34, z, tile); int a = fm(x, P) - 32, b = fm(z, P) - 32, cx = fd(x, P), cz = fd(z, P);
            for (int f = 0; f < 3; f++) {
                int y = F + f * LH, k = ri(seed, cx * 5L + f, cz, 2681, 4), rad = 15 + ri(seed, cx * 5L + f, cz, 2682, 8); double d = Math.hypot(a, b); int up = 0; boolean canal = Math.abs(a) <= 2 || Math.abs(b) <= 2;
                if (d < rad) { up = (int) Math.min(30, 12 + Math.sqrt(rad * rad - d * d) * 0.9); } else { int o = Math.abs(a) <= 8 ? Math.abs(a) : Math.abs(b) <= 8 ? Math.abs(b) : 99; if (Math.abs(a) <= 8 && Math.abs(b) <= 8) o = Math.min(Math.abs(a), Math.abs(b)); up = o == 99 ? 0 : Math.max(0, round(o, 8.6, 5)); }                 // 圓形的水平隧道
                if (up == 0) continue; w.fill(x, y + 1, y + up, z, AIR); boolean pool = d < rad - 4 && d > 6 && k == 1; if (canal && !(d < 6) || pool) { w.fill(x, y - (pool ? 4 : 2), y, z, m("not_water")); w.set(x, y, z, m("not_water")); if (canal && !pool && fm(canal && Math.abs(a) <= 2 ? b : a, 16) == 0) w.set(x, y + 1, z, half(Blocks.SMOOTH_QUARTZ_SLAB, false)); }
                if (d >= rad && (Math.abs(a) == 3 && Math.abs(b) > 8 || Math.abs(b) == 3 && Math.abs(a) > 8)) w.set(x, y + 1, z, v(Blocks.IRON_BARS)); int s = Math.abs(a) <= 8 ? b : a; if (fm(s, 12) == 6 && (a == 5 || b == 5)) w.set(x, y + 6, z, glow(12)); if (d < 1.2) { w.fill(x, y, y + up, z, tile); }
                // 混凝土螺旋樓梯：往上通到天花板之後的下一層
                if (f < 2 && d < 5.2 && d >= 1.2) { w.fill(x, y + 1, y + LH, z, AIR); int st = (int) Math.floor((Math.atan2(b, a) + Math.PI) / 6.28319 * 20); for (int t = st; t < LH * 2; t += 20) if (t < LH) w.set(x, y + 1 + t, z, v(Blocks.SMOOTH_STONE)); } else if (f < 2 && d < 6.2 && d >= 5.2 && up > 0) { w.fill(x, y + up, y + LH, z, tile); if (f == 0) w.fill(x, y + up, y + up + 4, z, m("clean_ceiling")); } if (d < 1.2 && f < 2) w.fill(x, y, y + LH, z, v(Blocks.SMOOTH_STONE));
                if (d < rad && d > 8 && fm(a, 9) == 0 && fm(b, 9) == 0) w.set(x, y + 9, z, glow(13)); if (d > rad - 2 && d < rad && fm((int) Math.toDegrees(Math.atan2(b, a)), 30) < 2 && k != 1) w.set(x, y + 1, z, m("spotless_toilet"));
            }
        }
    }

    /** 油菜花田與麥田，廢棄的農舍慢慢倒下來。 */
    static final class L184 extends Kit3 {
        static final int C = 150;
        L184() { super("level_184"); }
        static int ground(long seed, int x, int z) { return F + 10 + (int) (nn(seed, x, z, 130, 2691) * 14); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, C) * C + 3; return at(sx, ground(seed, sx, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), k = ri(seed, cx, cz, 2692, 4); terr(w, x, z, g, GRASS, DIRT);
            if (a < 7) { w.set(x, g, z, a == 0 || a == 6 ? GRASS : a == 3 ? v(Blocks.COARSE_DIRT) : v(Blocks.DIRT_PATH)); if (a == 0 && b == 75) { w.fill(x, g + 1, g + 2, z, v(Blocks.OAK_FENCE)); w.set(x, g + 3, z, m("field_signpost")); } return; }
            int p = a - 50, q = b - 50, gy = ground(seed, x - p + 9, z - q + 7); boolean yard = p > -8 && p < 60 && q > -8 && q < 34;
            if (yard) {                                                                                            // 倒塌中的木屋：往一邊歪
                ruin(w, x, z, p, q, gy, 18, 14, 13, seed, cx, cz, 0); ruin(w, x, z, p - 28, q - 6, gy, 26, 17, 17, seed, cx, cz, 1); if (p >= 6 && p < 9 && q >= 22 && q < 28) car(w, x, g + 1, z, p - 6, q - 22, v(Blocks.EXPOSED_CUT_COPPER), false, true, seed); if (u(seed, x, z, 2693) < 0.4) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS)); return;
            }
            if (Math.max(Math.abs(a - 75), Math.abs(b - 75)) > 70) { if (Outdoor2.tree(w, x, z, g, 13, 14, 0.4, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 2694, (s, t) -> Math.max(Math.abs(fm(s, C) - 75), Math.abs(fm(t, C) - 75)) > 72 && fm(s, C) > 14 ? ground(seed, s, t) : -40)) return; if (u(seed, x, z, 2695) < 0.4) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS)); return; }
            w.set(x, g, z, v(Blocks.FARMLAND).setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7)); if (k < 2) w.set(x, g + 1, z, m("rapeseed")); else w.set(x, g + 1, z, k == 2 ? v(Blocks.WHEAT).setValue(net.minecraft.world.level.block.CropBlock.AGE, 7) : v(Blocks.WHEAT).setValue(net.minecraft.world.level.block.CropBlock.AGE, 4));
        }
        void ruin(Writer w, int x, int z, int p, int q, int y, int W, int D, int H, long seed, int cx, int cz, int id) {
            if (p < 0 || p > W || q < 0 || q > D) return; double fall = u(seed, cx * 2L + id, cz, 2696) * 0.8; int e = Math.min(Math.min(p, W - p), Math.min(q, D - q)), rh = (int) (Math.min(p, W - p) * 0.9), cut = (int) (H - fall * H * q / D); w.set(x, y, z, v(Blocks.COARSE_DIRT)); w.fill(x, y + 1, y + H + 14, z, AIR); BlockState pl = u(seed, x, z, 2697) < 0.3 ? m("rotten_planks") : m("grey_boards");
            if (e == 0) { w.fill(x, y + 1, y + cut + (q == 0 || q == D ? rh : 0), z, pl); if (fm(p + q, 6) == 3 && (p != W / 2)) w.fill(x, y + 4, y + 6, z, AIR); if (q == 0 && Math.abs(p - W / 2) <= 1) w.fill(x, y + 1, y + 4, z, AIR); if (q == 0 && p == W / 2) exit(w, x, y + 1, z, "wooden"); } int ry = y + 1 + cut + rh; if (u(seed, x, z, 2698) > 0.12 + fall * 0.3) w.set(x, Math.max(y + 1, ry), z, v(Blocks.DARK_OAK_PLANKS)); if (e > 0 && u(seed, x, z, 2699) < 0.12) w.set(x, y + 1, z, v(u(seed, x, z, 2700) < 0.5 ? Blocks.FERN : Blocks.SHORT_GRASS));
        }
    }

    /** 沒有盡頭的車站。每四個月台一道拱門，光從天窗落下來。 */
    static final class L185 extends Kit3 {
        static final int PX = 96, BAY = 14;
        final BlockState brick = m("sooty_brick"), iron = v(Blocks.POLISHED_DEEPSLATE);
        L185() { super("level_185"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 31, F + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX), cx = fd(x, PX), zb = fm(z, BAY), hall = fd(z, 420), zz = fm(z, 420); w.fill(x, F - 6, F - 3, z, STONE); double t = Math.abs(a - 50) / 46.0; if (a < 5) {                                  // 隔牆：連續的磚拱
                w.fill(x, F - 2, F + 58, z, brick); int o = round(zb - 7, 5.2, 11); if (o > 0) w.fill(x, F + 1, F + o, z, AIR); w.set(x, F, z, v(Blocks.SMOOTH_STONE)); if (zb == 7 && a == 2) w.set(x, F + 7, z, glow(9)); int o2 = round(zb - 7, 4, 9); if (o2 > 0 && a != 2) w.fill(x, F + 24, F + 23 + o2, z, AIR); return; }
            int roof = F + 24 + (int) (34 * Math.sqrt(Math.max(0, 1 - t * t))); boolean rib = zb == 0, sky = Math.abs(a - 50) < 22; w.set(x, roof, z, rib ? iron : sky ? fm(a, 4) == 0 ? iron : GLASS : v(Blocks.DEEPSLATE_TILES)); if (rib) { w.set(x, roof - 1, z, iron); if (fm(a, 5) == 0) w.set(x, roof - 2, z, iron); } w.fill(x, roof + 1, F + 60, z, sky ? AIR : v(Blocks.DEEPSLATE_TILES));
            if (zz < 6 && fm(hall, 3) == 0) { w.fill(x, F - 2, roof - 1, z, brick); int o = round(a - 50, 34, 46); if (o > 0) w.fill(x, F + 14, F + o, z, fm(a, 6) == 0 || fm(o, 7) == 0 ? iron : GLASS); if (Math.abs(a - 31) <= 2 || Math.abs(a - 69) <= 2) w.fill(x, F + 1, F + 6, z, AIR); w.set(x, F, z, v(Blocks.SMOOTH_STONE)); if (zz == 3 && (a == 31 || a == 69)) exit(w, x, F + 1, z, a == 31 ? "wooden" : "glass"); return; }
            // 四個月台、四條軌道
            int s = fm(a - 5, 23), tr = fd(a - 5, 23); if (s >= 8 && s <= 18) { int c = s - 13; w.fill(x, F - 2, F, z, AIR); w.set(x, F - 3, z, GRAVEL); if (Math.abs(c) == 2) w.set(x, F - 2, z, m("rail_iron")); else if (fm(z, 3) == 0 && Math.abs(c) < 4) w.set(x, F - 2, z, half(Blocks.DARK_OAK_SLAB, false)); if (Math.abs(c) == 5) w.fill(x, F - 2, F, z, STONE); train(w, x, z, c, tr, cx, seed); return; }
            w.fill(x, F - 2, F, z, v(Blocks.SMOOTH_STONE)); if (s == 7 || s == 19) w.set(x, F, z, WHITE); if (s == 2 && zb == 7) { w.fill(x, F + 1, F + 12, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 12, z, LANTERN); w.set(x, F + 6, z, glow(11)); } if (s == 2 && fm(z, 42) == 18) w.set(x, F + 1, z, seat("seat_wood", EAST)); if (s == 4 && fm(z, 84) == 30) { w.fill(x, F + 1, F + 8, z, v(Blocks.IRON_BARS)); w.set(x, F + 9, z, m("departure_board")); }
        }

        void train(Writer w, int x, int z, int c, int tr, int cx, long seed) {
            int L = 210, i = fm(z, L), id = fd(z, L); if (i > 120 || Math.abs(c) > 4 || u(seed, cx * 5L + tr, id, 2711) > 0.55) return; int kind = ri(seed, cx * 5L + tr, id, 2712, 3), car = fm(i, 40); if (car > 37) { if (c == 0) w.set(x, F, z, IRON); return; } BlockState body = kind == 0 ? v(Blocks.YELLOW_TERRACOTTA) : kind == 1 ? v(Blocks.BLUE_TERRACOTTA) : v(Blocks.LIGHT_GRAY_CONCRETE), trim = kind == 0 ? v(Blocks.WHITE_CONCRETE) : v(Blocks.YELLOW_CONCRETE); boolean nose = i <= 2 || i >= 118, side = Math.abs(c) == 4, end = car == 0 || car == 37;
            w.set(x, F, z, v(Blocks.DARK_OAK_PLANKS)); if (Math.abs(c) < 4) w.set(x, F + 9, z, v(Blocks.GRAY_CONCRETE)); if (side || end) { w.fill(x, F, F + 8, z, body); w.set(x, F + 2, z, trim); if (!end) { int d = fm(car, 12); if (d >= 5 && d <= 6) w.fill(x, F + 1, F + 4, z, AIR); else if (d != 0) w.fill(x, F + 4, F + 6, z, GLASS); } else if (nose && Math.abs(c) < 4) { w.fill(x, F + 5, F + 7, z, v(Blocks.BLACK_STAINED_GLASS)); w.fill(x, F, F + 4, z, v(Blocks.YELLOW_CONCRETE)); if (Math.abs(c) == 3) w.set(x, F + 2, z, LAMP); } else if (Math.abs(c) <= 1) w.fill(x, F + 1, F + 4, z, AIR); if (i == 119 && Math.abs(c) < 4) w.set(x, F + 3, z, trim); return; }
            if (Math.abs(c) == 2 || Math.abs(c) == 3) { if (fm(car, 4) == 2 && fm(car, 12) != 6 && fm(car, 12) != 5) w.set(x, F + 1, z, seat("seat_blue", S)); } if (c == 0 && fm(car, 9) == 4) { w.set(x, F + 8, z, LAMP); w.set(x, F + 5, z, glow(9)); } if (c == 0 && car == 20 && fm(i, 80) == 20) w.set(x, F, z, m("train_seat"));
        }
    }

    /** 無限山谷：八千公尺的高牆夾著一條河，中間是一個文明。 */
    static final class L186 extends Kit3 {
        static final int P = 640;
        final House home = new House(15, 12, 2, 5, v(Blocks.CALCITE), v(Blocks.DARK_OAK_LOG), v(Blocks.TERRACOTTA), PANE, LANTERN, "kitchen", "living", "bed", "study");
        L186() { super("level_186"); }
        static double off(int x, int z) { return fm(x, P) - 320; }
        static double river(int x, int z) { return off(x, z) - Math.sin(z / 70.0) * 40 - Math.sin(z / 27.0) * 9; }
        static int ground(long seed, int x, int z) { double d = Math.abs(off(x, z)), rv = Math.abs(river(x, z)); double g = F + 8 + nn(seed, x, z, 70, 2721) * 13; if (d > 128) { double t = Math.min(1, (d - 128) / 95); g += Math.pow(t, 1.35) * 205 * (0.7 + nn(seed, x, z, 60, 2722) * 0.6); } if (rv < 34) g = Math.min(g, F + 4 + Math.max(0, rv - 13) * 0.5 + Math.max(0, rv - 28)); if (rv < 13) g = F + 1 - (13 - rv) * 0.3; return (int) Math.min(246, g); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 320 + 80; return at(sx, ground(seed, sx, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double d = Math.abs(off(x, z)), rv = Math.abs(river(x, z)); boolean snow = g > F + 128, rock = !snow && g > F + 74; terr(w, x, z, g, snow ? SNOW : rock ? pick(seed, x, z, 2723, Blocks.STONE, Blocks.ANDESITE, Blocks.TUFF) : rv < 18 ? GRAVEL : GRASS, rock || snow ? STONE : DIRT); if (d > 300) { w.fill(x, 0, 250, z, d > 306 ? AIR : STONE); return; } if (g < F + 3) w.fill(x, g + 1, F + 3, z, WATER);
            int bz = fm(z, 300) - 150; if (Math.abs(bz) <= 3 && rv < 40) {                                          // 石拱橋
                int y = F + 14, o = round(fm((int) Math.floor(river(x, z)), 16) - 8, 6.5, 9); w.set(x, y, z, v(Blocks.STONE_BRICKS)); w.set(x, y - 1, z, v(Blocks.STONE_BRICKS)); if (Math.abs(bz) == 3) w.set(x, y + 1, z, v(Blocks.STONE_BRICK_WALL)); w.fill(x, Math.min(y, o < 0 ? g : F + 3 + o), y - 1, z, v(Blocks.STONE_BRICKS)); if (o >= 0) w.fill(x, g + 1, Math.min(y - 2, F + 2 + o), z, AIR); if (o >= 0 && g < F + 3) w.fill(x, g + 1, F + 3, z, WATER); return; }
            double tx = off(x, z) - 96; if (Math.abs(tx) <= 14) { boolean st = Math.abs(bz) < 40; int y = F + 18; double k = Math.abs(tx); if (k <= 3 || st) { w.fill(x, Math.min(g, y), y, z, STONE); if (g > y) w.fill(x, y + 1, Math.max(g + 24, y + 12), z, AIR); if (k <= 3) { w.set(x, y, z, GRAVEL); if (Math.abs(tx) == 2) w.set(x, y + 1, z, m("rail_iron")); if (st && Math.abs(bz) < 30 && k <= 3) { w.fill(x, y + 1, y + 7, z, k == 3 ? fm(bz, 6) > 1 ? v(Blocks.GREEN_CONCRETE) : GLASS : k < 3 && Math.abs(bz) == 29 ? v(Blocks.GREEN_CONCRETE) : AIR); w.set(x, y + 8, z, v(Blocks.DARK_OAK_PLANKS)); if (k == 3 && fm(bz, 15) < 2) w.fill(x, y + 1, y + 4, z, AIR); if (tx == 0 && bz == 0) w.set(x, y, z, m("valley_express")); } return; } w.set(x, y, z, v(Blocks.SMOOTH_STONE)); if (k > 5 && k < 13 && fm(bz, 14) == 0 && k == 9) w.fill(x, y + 1, y + 11, z, v(Blocks.DARK_OAK_LOG)); if (k > 4 && Math.abs(bz) < 36) w.set(x, y + 12, z, v(Blocks.DARK_OAK_PLANKS)); return; } }
            int hx = fm(x, 27) - 6, hz = fm(z, 25) - 6, cx = fd(x, 27), cz = fd(z, 25), mx = cx * 27 + 13, mz = cz * 25 + 12; double md = Math.abs(off(mx, mz)), mr = Math.abs(river(mx, mz)); double tw = nn(seed, mx, mz, 180, 2724); if (md < 122 && mr > 50 && Math.abs(off(mx, mz) - 96) > 32 && tw > 0.6 && u(seed, cx, cz, 2725) < 0.75) { int y = ground(seed, mx, mz) + 1; if (hx >= -1 && hx <= 15 && hz >= -1 && hz <= 12) { w.fill(x, Math.min(g, y) - 1, y, z, COBBLE); if (g > y) w.fill(x, y + 1, g, z, AIR); house(w, x, z, hx, hz, y, home, null, h(seed, cx, cz, 2726)); return; } if (hx < -3 || hz < -3) { w.set(x, g, z, v(Blocks.DIRT_PATH)); return; } }
            double wood = nn(seed, x, z, 90, 2727); if (!snow && !rock && rv > 22) { if (Outdoor2.tree(w, x, z, g, 9, 14, wood > 0.55 ? 0.8 : 0.08, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 2728, (p, q) -> { int y = ground(seed, p, q); return y < F + 70 && Math.abs(river(p, q)) > 26 && Math.abs(off(p, q) - 96) > 19 && nn(seed, p, q, 180, 2724) < 0.56 ? y : -40; })) return; if (u(seed, x, z, 2729) < 0.4) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS)); }
        }
    }

    /** 永夏。金黃的田、草捲，林木線永遠走不到。 */
    static final class L187 extends Kit3 {
        static final int C = 170;
        final House house = new House(16, 13, 2, 5, WHITE, v(Blocks.LIGHT_GRAY_TERRACOTTA), v(Blocks.DEEPSLATE_TILES), PANE, LANTERN, "empty", "empty", "empty", "empty");
        L187() { super("level_187"); }
        static int ground(long seed, int x, int z) { return F + 8 + (int) (nn(seed, x, z, 120, 2731) * 40); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, C) - 85, b = fm(z, C) - 85, cx = fd(x, C), cz = fd(z, C), k = ri(seed, cx, cz, 2732, 5), y = ground(seed, x - a, z - b); boolean strip = nn(seed, x, z, 140, 2733) > 0.66; terr(w, x, z, g, strip ? GRASS : fm(x + z / 3, 6) < 1 ? v(Blocks.COARSE_DIRT) : m("stubble"), DIRT); double d = Math.hypot(a, b);
            if (k < 2 && Math.abs(a) < 11 && Math.abs(b) < 10) { w.fill(x, Math.min(g, y), y, z, DIRT); if (g > y) w.fill(x, y + 1, g, z, AIR); w.set(x, y, z, SAND); if (house(w, x, z, a + 8, b + 6, y, house, null, h(seed, cx, cz, 2734))) { if (Math.abs(a) == 3 && b == 0) w.set(x, y + 1, z, v(Blocks.FURNACE).setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT, true)); } return; }
            if (k == 2 && d < 16) {                                                                                // 異常建築：不知道是哪種風格的廟，可以「吃」
                w.fill(x, Math.min(g, y), y, z, STONE); if (g > y) w.fill(x, y + 1, g, z, AIR); int r = Math.max(Math.abs(a), Math.abs(b)); for (int f = 0; f < 3; f++) { int R = 13 - f * 4, by = y + f * 13; if (r == R - 2 && (fm(a, 4) == 0 && fm(b, 4) == 0 || r == Math.abs(a) && r == Math.abs(b))) w.fill(x, by + 1, by + 8, z, m("edible_temple")); if (r <= R) w.set(x, by + 9 + (r == R ? 1 : 0), z, m("edible_temple")); if (r <= R - 2) w.set(x, by + 10, z, m("edible_temple")); if (r <= R - 4) w.fill(x, by + 11, by + 12, z, m("edible_temple")); } if (a == 0 && b == 0) { w.fill(x, y + 1, y + 6, z, v(Blocks.CHISELED_SANDSTONE)); } return; }
            int hx = fm(x, 23) - 11, hz = fm(z, 23) - 11, ix = fd(x, 23), iz = fd(z, 23); if (!strip && u(seed, ix, iz, 2735) < 0.45 && Math.abs(hx) <= 2 && Math.abs(hz) <= 2) { int by = ground(seed, x - hx, z - hz); w.fill(x, Math.min(g, by), by + (Math.abs(hz) == 2 ? 3 : 4), z, v(Blocks.HAY_BLOCK).setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X)); return; } if (strip && u(seed, x, z, 2736) < 0.5) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS)); else if (!strip && u(seed, x, z, 2737) < 0.16) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
            if (Outdoor2.tree(w, x, z, g, 60, 13, 0.25, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 2738, (p, q) -> nn(seed, p, q, 140, 2733) > 0.68 ? ground(seed, p, q) : -40)) return;
        }
    }

    /** 百窗庭。每扇窗後面都有人，全部都在看你。 */
    static final class L188 extends Kit3 {
        static final int P = 108;
        final BlockState wall = v(Blocks.WHITE_CONCRETE);
        L188() { super("level_188"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P * 3) * P * 3 + 54, F + 1, fd(z, P * 3) * P * 3 + 66); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 54, b = fm(z, P) - 54, cx = fd(x, P), cz = fd(z, P), H = 62; int hx = 38 + ri(seed, cx, cz, 2741, 9) - (b > 8 ? 9 : 0), hz = 38 + ri(seed, cx, cz, 2742, 9) - (a < -6 ? 11 : 0), e = Math.min(hx - Math.abs(a), hz - Math.abs(b)); w.fill(x, F - 6, F - 1, z, STONE); w.set(x, F, z, wall);
            if (e <= 0) {                                                                                          // 牆：窗子間距完美相等
                w.fill(x, F + 1, F + H + 8, z, wall); if (e > -5) { int s = hx - Math.abs(a) <= hz - Math.abs(b) ? b : a; for (int k = 0; k < 6; k++) { int y = F + 5 + k * 10; boolean win = Math.abs(fm(s, 9) - 4) <= 2; if (!win) continue; if (e == 0) { w.fill(x, y, y + 4, z, u(seed, fd(s, 9) + k * 31L + (Math.abs(a) > Math.abs(b) ? a > 0 ? 100 : 200 : b > 0 ? 300 : 400), cx * 7L + cz, 2743) < 0.12 ? v(Blocks.YELLOW_STAINED_GLASS) : k == 0 && fm(s, 45) == 4 ? m("vacant_window") : v(Blocks.BLACK_STAINED_GLASS)); } else if (e >= -3) { w.fill(x, y, y + 4, z, AIR); if (e == -2 && fm(s, 9) == 4 && u(seed, x + k * 7L, z, 2744) < 0.55) { w.fill(x, y, y + 2, z, v(Blocks.BLACK_WOOL)); w.set(x, y + 3, z, v(Blocks.WITHER_SKELETON_SKULL)); } if (e == -3 && fm(s, 9) == 4) w.set(x, y + 4, z, glow(3)); } } } return; }
            w.fill(x, F + H, F + H + 8, z, wall); boolean dia = Math.abs(Math.abs(a) - Math.abs(b)) <= 2 || Math.abs(a) <= 2 || Math.abs(b) <= 2 || e < 5; if (!dia) w.set(x, F, z, m("plastic_grass")); else w.set(x, F, z, v(Blocks.SMOOTH_STONE)); if (fm(a, 18) == 9 && fm(b, 18) == 9) { w.set(x, F + H, z, LAMP); w.set(x, F + 12, z, glow(13)); w.set(x, F + 36, z, glow(12)); } if (Math.abs(a) == hx - 7 && Math.abs(b) == hz - 7) w.set(x, F + 1, z, m("table_white")); if (Math.abs(a) == hx - 7 && Math.abs(b) == hz - 8) w.set(x, F + 1, z, seat("seat_black", b > 0 ? S : N));
        }
    }

    private Hundreds7() {}
}
