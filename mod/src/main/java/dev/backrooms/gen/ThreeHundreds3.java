package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 330–353。 */
final class ThreeHundreds3 {
    /** 一抹色彩：小孩畫的世界。樹和房子都是紙板，走遠一點就只剩黑色。 */
    static final class L330 extends Kit4 {
        static final int C = 40, P = 480;
        static final String[] STYLE = {"blue", "wooden", "white", "metal"};
        L330() { super("level_330"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + P / 2 + 4, F + 1, fd(z, P) * P + P / 2 + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int px = fm(x, P) - P / 2, pz = fm(z, P) - P / 2; double r = Math.hypot(px, pz) + (nn(seed, x, z, 22, 5301) - 0.5) * 30; boolean lit = r < 170; w.fill(x, F - 3, F - 1, z, m("cardboard"));
            if (!lit) { w.set(x, F, z, m("crayon_black")); if (r < 178) w.fill(x, F + 1, F + 90, z, u(seed, x, z, 5302) < (r - 168) / 10 ? m("crayon_black") : AIR); else if (r < 181) w.fill(x, F + 1, F + 90, z, Math.abs(px) < 3 || Math.abs(pz) < 3 ? AIR : m("crayon_black")); return; }
            w.set(x, F + 90, z, m("crayon_sky")); boolean sun = Math.hypot(px + 60, pz + 60) < 20; if (sun) w.set(x, F + 89, z, m("crayon_sun")); else if (nn(seed, x, z, 17, 5303) > 0.68) w.set(x, F + 88, z, m("cardboard_white")); if (fm(x, 8) == 4 && fm(z, 8) == 4) w.set(x, F + 7, z, glow(14));
            boolean lake = nn(seed, x, z, 40, 5304) > 0.66 && r > 30, path = Math.abs(px) < 2 || Math.abs(pz) < 2; w.set(x, F, z, lake && !path ? m("blue_paint") : path ? m("crayon_path") : m("crayon_grass")); if (lake) return;
            int a = fm(x, C) - 20, b = fm(z, C) - 20, cx = fd(x, C), cz = fd(z, C); double t = u(seed, cx, cz, 5305); if (Math.hypot(cx * C + 20 - (x - px), cz * C + 20 - (z - pz)) > 150) return;
            if (t < 0.55) { if (a >= -6 && a <= 6 && b >= -5 && b <= 5) { boolean e = Math.abs(a) == 6 || Math.abs(b) == 5; w.set(x, F, z, m("cardboard")); int up = 6 - Math.abs(a); if (e) { w.fill(x, F + 1, F + 7, z, m("cardboard_white")); if (Math.abs(b) == 5) { w.fill(x, F + 8, F + 8 + up, z, m("cardboard_pink")); if (Math.abs(Math.abs(a) - 3) < 2 && b == 5) w.fill(x, F + 3, F + 5, z, Math.abs(a) == 3 ? m("crayon_black") : m("crayon_sky")); if (b == 5 && a == 0) { int k = ri(seed, cx, cz, 5306, 4); exit(w, x, F + 1, z, STYLE[k]); } } } else w.set(x, F + 8 + up, z, m("cardboard_pink")); if (e && Math.abs(a) == 6) w.set(x, F + 8, z, m("cardboard_pink")); if (a == 0 && b == 0) w.set(x, F + 5, z, glow(12)); return; } }
            else if (t < 0.62) { if (a == 0 && b == 0) exit(w, x, F + 1, z, "dark_wood"); else if (Math.abs(a) == 1 && b == 0) w.fill(x, F + 1, F + 3, z, m("cardboard_white")); }
            int i = fm(x, 13), j = fm(z, 13), ex = fd(x, 13), ez = fd(z, 13); double s = u(seed, ex, ez, 5307); if (j == 6 && !path) { int d = Math.abs(i - 6); if (s < 0.45) { int h1 = 7 + ri(seed, ex, ez, 5308, 7); if (d == 0) w.fill(x, F + 1, F + 4, z, m("cardboard")); for (int y = 4; y < 4 + h1; y++) if (Math.hypot(d * 1.3, y - 4 - h1 / 2.0) < h1 / 2.0 + 0.4) w.set(x, F + y, z, m("crayon_leaf")); } else if (s < 0.55 && d == 0) w.set(x, F + 1, z, m("paper_person")); }
            if (u(seed, x, z, 5309) < 0.01 && j != 6) w.set(x, F + 1, z, v(u(seed, x, z, 5310) < 0.5 ? Blocks.POPPY : Blocks.DANDELION));
        }
    }

    /** 房中房：一間白房間，中間擺著它自己的模型。別去想模型裡有沒有你。 */
    static final class L333 extends Kit4 {
        static final int P = 96;
        L333() { super("level_333"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 48, F + 1, fd(z, P) * P + 56); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 48, b = fm(z, P) - 48, k = Math.max(Math.abs(a), Math.abs(b)); w.fill(x, F - 12, F + 40, z, m("pure_wall")); if (k > 13) return; w.fill(x, F + 1, F + 17, z, AIR); w.set(x, F, z, m("void_white")); if (k == 0 || Math.abs(a) <= 1 && Math.abs(b) <= 1) w.set(x, F + 18, z, LAMP); if (Math.abs(a) == 8 && Math.abs(b) == 8) w.set(x, F + 7, z, glow(14));
if (k == 0) { w.set(x, F + 1, z, v(Blocks.ANDESITE_WALL)); w.set(x, F + 3, z, m("tiny_room")); w.set(x, F + 7, z, glow(15)); } if (k <= 2) { w.set(x, F + 2, z, QUARTZ); if (k == 2 && !(a == 2 && Math.abs(b) < 2)) w.set(x, F + 3, z, a == 2 ? v(Blocks.WHITE_STAINED_GLASS_PANE) : v(Blocks.QUARTZ_BRICKS)); }       // 一根柱子撐著敞開的盒子
        }
    }

    /** 醒醒。：早晨的郊區。你小時候的家在左邊第三棟。樓梯是不是換邊了？ */
    static final class L335 extends Kit4 {
        static final int CX = 42, CZ = 64;
        L335() { super("level_335"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, CX) * CX + 21, F + 1, fd(z, CZ) * CZ + 5); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, CZ), cz = fd(z, CZ), side = b < 37 ? 0 : 1, cx = fd(x, CX), a = fm(x, CX); long s = h(seed, cx, cz * 2 + side, 5321); boolean cross = fm(x, CX * 6) < 9; boolean road = b < 9; terr(w, x, z, F, road || cross ? m("asphalt") : b < 11 || b > 61 ? m("sidewalk") : GRASS, DIRT);
            if ((road && b == 4 && fm(x, 7) < 3 && !cross)) w.set(x, F, z, v(Blocks.YELLOW_CONCRETE)); if (road || cross) return; if ((b == 11 || b == 60) && fm(x, 42) == 34) { w.fill(x, F + 1, F + 7, z, v(Blocks.DARK_OAK_LOG)); w.set(x, F + 6, z, m("dim_bulb")); } int d = side == 0 ? b - 11 : 61 - b;       // 離人行道幾格
            if (cx * CX - fd(x, CX * 6) * CX * 6 == 0) return; int off = ri(s, 1, 1, 5322, 5), hx = a - 8 - off, hz = d - 7, W = 17 + ri(s, 2, 2, 5323, 5), D = 14; int fl = 1 + ri(s, 3, 3, 5324, 2);
            Block wal = new Block[]{Blocks.WHITE_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.YELLOW_TERRACOTTA, Blocks.LIGHT_BLUE_TERRACOTTA}[ri(s, 4, 4, 5325, 4)]; House h = new House(W, D, fl, 5, u(s, 5, 5, 5326) < 0.5 ? m("vinyl_siding") : v(wal), m("rink_wood"), v(u(s, 6, 6, 5327) < 0.5 ? Blocks.DEEPSLATE_TILES : Blocks.BROWN_TERRACOTTA), PANE, m("dim_bulb"), "living", "kitchen", "bath", "bed", "bed", "bath");
            boolean in = house(w, x, z, hx, D - 1 - hz, F, h, null, s); int bp = D - 1 - hz; if (in) { if (u(s, 7, 7, 5328) < 0.4 && hx > 0 && bp > 0 && hx < W / 2 && bp < D / 2 - 1) { w.set(x, F, z, m("bath_tile")); if (hx > 0 && u(s, hx, bp, 5329) < 0.9) w.set(x, F + 1, z, m("floor_puddle")); } return; }
            if (hx == W / 2 && hz < 0) { w.set(x, F, z, m("sidewalk")); return; } if (hx > W && hx < W + 5 && d < 14 && d >= 0) { w.set(x, F, z, CONC); if (u(s, 8, 8, 5330) < 0.5 && hx > W && hx < W + 4 && d > 5 && d < 11) car(w, x, F + 1, z, hx - W - 1, d - 6, v(u(s, 9, 9, 5331) < 0.5 ? Blocks.BLUE_CONCRETE : Blocks.GRAY_CONCRETE), false, false, s); return; }
            int tx = 3, tz = 5; if (Math.abs(a - tx) < 5 && Math.abs(d - tz) < 5) { double e = Math.hypot(a - tx, d - tz); if (a == tx && d == tz) w.fill(x, F + 1, F + 9, z, v(Blocks.OAK_LOG)); ball(w, x, z, e, 4.2, F + 10, leaf(Blocks.OAK_LEAVES)); if (a == tx && d == tz) w.fill(x, F + 1, F + 11, z, v(Blocks.OAK_LOG)); return; } if (hz > D + 4 && a == 0) w.fill(x, F + 1, F + 2, z, v(Blocks.BIRCH_FENCE)); if (hx == W / 2 + 3 && d == 1) { w.set(x, F + 1, z, v(Blocks.OAK_FENCE)); w.set(x, F + 2, z, v(Blocks.BLUE_CONCRETE)); } if (u(seed, x, z, 5332) < 0.03) w.set(x, F + 1, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 狹室：不到一公尺寬的走廊。白門後面是一公尺寬的房間。別下那道樓梯。 */
    static final class L337 extends Kit4 {
        static final int C = 26, LOW = 14;
        L337() { super("level_337"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C, F + 1, fd(z, C) * C + 6); }

        static void floor(Writer w, int x, int z, long seed, int Y, boolean deep) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = deep ? 3 : 2; BlockState wall = deep ? m("deep_red_wall") : m("cream_wall"), fl = deep ? v(Blocks.RED_TERRACOTTA) : m("tan_carpet"); w.fill(x, Y, Y + H + 1, z, wall); boolean c1 = a == 0 || b == 0 || a == 13 && u(seed, cx, cz, 5342) < 0.7 || b == 13 && a < 13;
            if (c1) { w.set(x, Y, z, fl); w.fill(x, Y + 1, Y + H, z, AIR); if (fm(x + z, deep ? 11 : 5) == 3 && (a == 0) != (b == 0)) { w.set(x, Y + H + 1, z, deep ? m("red_bulb") : m("tiny_lamp")); } return; }
            // 一公尺寬、五公尺長的小房間：門在走廊邊
            if (a > 1 && a < 7 && fm(b, 3) == 2 && b > 1 && b != 14) { w.set(x, Y, z, fl); w.fill(x, Y + 1, Y + H, z, AIR); if (a == 6 && u(seed, cx, z, 5343) < 0.4) w.set(x, Y + 1, z, v(Blocks.LIGHT_GRAY_TERRACOTTA)); return; } if (a == 1 && fm(b, 3) == 2 && b > 1 && b != 14) { w.set(x, Y, z, fl); w.fill(x, Y + 1, Y + 2, z, u(seed, cx, z, 5344) < 0.5 ? AIR : Blocks.BIRCH_DOOR.defaultBlockState()); if (u(seed, cx, z, 5344) >= 0.5) for (int k = 0; k < 2; k++) w.set(x, Y + 1 + k, z, facing(Blocks.BIRCH_DOOR, EAST).setValue(net.minecraft.world.level.block.DoorBlock.HALF, k == 0 ? net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER : net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)); return; }
            if (a > 14 && a < 25 && b > 14 && b < 25 && u(seed, cx, cz, 5345) < 0.6) { boolean e = a == 15 || b == 15 || a == 24 || b == 24; if (e) { if (a == 24 && b == 19) w.fill(x, Y + 1, Y + 2, z, AIR); return; } w.set(x, Y, z, fl); w.fill(x, Y + 1, Y + H, z, AIR); if (a == 16 && b < 18) w.set(x, Y + 1, z, m("old_mattress")); if (a == 22 && b == 16) w.set(x, Y + 1, z, m("sage_cabinet")); if (a == 18 && b == 22) w.set(x, Y + 1, z, m("table_wood")); if (a == 19 && b == 22) w.set(x, Y + 1, z, seat("seat_wood", WEST)); if (a == 20 && b == 20) w.set(x, Y + H + 1, z, deep ? m("red_bulb") : m("tiny_lamp")); if (a == 23 && b == 23 && u(seed, cx, cz, 5346) < 0.4) w.chest(x, Y + 1, z, N, h(seed, x, z, 5347)); return; }
            if (a == 25 && b == 19) { w.set(x, Y, z, fl); w.fill(x, Y + 1, Y + 2, z, AIR); }
        }

        @Override public void column(Writer w, int x, int z, long seed) {
            w.fill(x, LOW - 3, F - 1, z, mod(ModBlocks.WET_CONCRETE)); w.fill(x, F + 4, F + 6, z, STONE); floor(w, x, z, seed, F, false); floor(w, x, z, seed ^ 5L, LOW, true); int a = fm(x, C * 3), b = fm(z, C * 3) - 1;       // 綠色「出口」牌下的樓梯
            if (a == 0 && b >= 0 && b < 21) { int t = b; if (t < 18) { w.fill(x, F - t + 1, F + 2 - (t > 1 ? t - 1 : 0), z, AIR); w.set(x, F - t, z, step(Blocks.SMOOTH_SANDSTONE_STAIRS, N, false)); w.fill(x, F - t + 1, F - t + 3, z, AIR); if (t > 2) { w.fill(x, F - 1, F, z, m("cream_wall")); w.set(x, F, z, m("tan_carpet")); if (t < 5) { w.fill(x, F - t + 1, F + 2, z, AIR); } } } } if (a == 1 && b == 0) w.set(x, F + 2, z, SIGN);
        }
    }

    /** 史上最大最惡騙局：每個人說的都不一樣，所以每樣都在這裡。那座塔除外，那座塔一直都在。 */
    static final class L340 extends Kit4 {
        static final int C = 150;
        L340() { super("level_340"); }
        static int kind(long s, int cx, int cz) { return fm(cx, 4) == 0 && fm(cz, 4) == 0 ? 5 : ri(s, cx, cz, 5361, 5); }
        static int ground(long s, int x, int z) { int cx = fd(x, C), cz = fd(z, C), a = Math.abs(fm(x, C) - 75), b = Math.abs(fm(z, C) - 75); int k = kind(s, cx, cz); double e = Math.min(1, (75 - Math.max(a, b)) / 18.0); double y = k == 4 ? -13 * e : k == 2 ? (fm(x, C) - 75) * -0.12 * e : k == 0 ? 0 : k == 5 ? 6 * e : nn(s, x, z, 30, 5362) * 7 * e; return F + 12 + (int) y; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, C * 4) * C * 4 + 75, sz = fd(z, C * 4) * C * 4 + 118; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 75, b = fm(z, C) - 75, k = kind(seed, cx, cz), g = ground(seed, x, z), WL = F + 9; BlockState top = k == 2 ? nn(seed, x, z, 5, 5363) > 0.5 ? STONE : GRAVEL : k == 4 && g < WL + 1 ? SAND : GRASS; terr(w, x, z, g, top, DIRT); if (g < WL) w.fill(x, g + 1, WL, z, WATER);
            switch (k) {
                case 0 -> { int i = fm(a + 75, 30), j = fm(b + 75, 36); if (i < 6 || j < 6) { w.set(x, g, z, i == 0 || i == 5 || j == 0 || j == 5 ? COBBLE : m("cracked_earth")); if (i == 0 && j == 0) { w.fill(x, g + 1, g + 5, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, g + 6, z, LANTERN); } return; } house(w, x, z, i - 11, j - 12, g, new House(15, 13, 1, 4, v(new Block[]{Blocks.WHITE_TERRACOTTA, Blocks.BIRCH_PLANKS, Blocks.BRICKS}[ri(seed, fd(x, 30), fd(z, 36), 5364, 3)]), DOAK, v(Blocks.DARK_PRISMARINE), PANE, m("dim_bulb"), "living", "kitchen", "bed"), null, h(seed, fd(x, 30), fd(z, 36), 5365)); }
                case 1 -> { if (Outdoor2.tree(w, x, z, g, 11, 11, 0.7, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 5366, (s, t) -> kind(seed, fd(s, C), fd(t, C)) == 1 ? ground(seed, s, t) : -60)) return; double r = u(seed, x, z, 5367); if (r < 0.6) w.set(x, g + 1, z, pick(seed, x, z, 5368, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.POPPY, Blocks.CORNFLOWER, Blocks.ORANGE_TULIP)); }
                case 2 -> { if (nn(seed, x, z, 9, 5369) > 0.68) w.fill(x, g + 1, g + 1 + (int) ((nn(seed, x, z, 9, 5369) - 0.68) * 40), z, v(Blocks.ANDESITE)); }
                case 3 -> { boolean in = house(w, x, z, a + 13, b + 10, g, new House(27, 21, 1, 9, v(Blocks.RED_TERRACOTTA), DOAK, v(Blocks.DARK_OAK_PLANKS), v(Blocks.OAK_PLANKS), m("dim_bulb"), "store", "store", "store"), null, h(seed, cx, cz, 5370)); if (!in && Math.max(Math.abs(a), Math.abs(b)) > 14 && u(seed, x, z, 5371) < 0.5) w.set(x, g + 1, z, v(fd(z, 5) % 2 == 0 ? Blocks.DANDELION : Blocks.RED_TULIP)); }
                case 4 -> { int i = fm(a + 75, 50) - 25, j = fm(b + 75, 75) - 37; double t = Math.abs(j) / 24.0, hw = 6 * Math.sqrt(Math.max(0, 1 - t * t)); if (t < 1 && Math.abs(i) < hw + 0.5) { boolean e = Math.abs(i) > hw - 1; w.fill(x, WL - 2, WL + (e ? 4 : 1), z, v(Blocks.DARK_OAK_PLANKS)); if (i == 0 && fm(j, 14) == 0) w.fill(x, WL + 2, WL + 26, z, v(Blocks.STRIPPED_OAK_LOG)); } if (j >= -14 && j < 16 && fm(j, 14) == 0 && Math.abs(i) < 9 && i != 0 && t < 1) w.fill(x, WL + 9, WL + 23 - Math.abs(i) / 2, z, v(Blocks.WHITE_WOOL)); }
                default -> { double d = Math.hypot(a, b); if (d < 14) { boolean e = d > 11; for (int y = g - 3; y <= 214; y++) { int f = fm(y - g, 7); if (e) { if (!(f == 4 && fm((int) Math.round(Math.atan2(b, a) * 8), 6) == 0) && !(y > g && y < g + 5 && Math.abs(a) < 2 && b > 0)) w.set(x, y, z, u(seed, x * 7L + y, z, 5372) < 0.2 ? v(Blocks.ANDESITE) : v(Blocks.SMOOTH_STONE)); } else if (y >= g) { double an = (Math.atan2(b, a) + Math.PI) / (2 * Math.PI) * 28; int st = g + (int) an; if (d > 7 ? fm(y - st, 28) == 0 : f == 0 && fm(y - g, 28) == 0) w.set(x, y, z, BRICK); } } if (d < 1) for (int y = g + 9; y < 210; y += 14) w.set(x, y, z, HUNG); } else if (d < 16 && fm((int) Math.round(Math.atan2(b, a) * 8), 6) == 3) w.fill(x, g + 1, g + 40 - (int) (d - 14) * 9, z, v(Blocks.ANDESITE)); else if (u(seed, x, z, 5373) < 0.35) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS)); }
            }
        }
    }

    /** 灰色平原：擺著各種不可能姿勢的巨大骸骨，每一具都架滿了天線。它們在聽什麼？ */
    static final class L343 extends Kit4 {
        static final int C = 210, P = C * 5;
        L343() { super("level_343"); }
        static int ground(long s, int x, int z) { return F + 4 + (int) (nn(s, x, z, 80, 5381) * 5); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + C * 2 + 150, sz = fd(z, P) * P + C * 2 + 105; return at(sx, ground(seed, sx, sz) + 1, sz); }

        static void dish(Writer w, int x, int z, double dx, double dz, int y) { double d = Math.hypot(dx, dz); if (d < 7.5) { w.set(x, y + (int) (d * d / 9), z, WHITE); if (d < 0.8) { w.fill(x, y - 9, y - 1, z, m("rail_iron")); w.fill(x, y + 1, y + 6, z, IRON); } } }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), cx = fd(x, C), cz = fd(z, C); terr(w, x, z, g, u(seed, x, z, 5382) < 0.1 ? GRAVEL : v(Blocks.STONE), STONE); double a = fm(x, C) - 105, b = fm(z, C) - 105; BlockState bone = v(Blocks.BONE_BLOCK);
            if (fm(cx, 5) == 2 && fm(cz, 5) == 2) {                                       // 中央：跪著的巨人，脊椎上是一座塔
                double d = Math.hypot(a, b); if (d < 9) { for (int y = g; y < 206; y++) { double sw = Math.sin((y - g) / 38.0) * 5, e = Math.hypot(a - sw, b); int s = fm(y - g, 9); if (e < (s < 6 ? 6.2 : 4)) w.set(x, y, z, e < 2.4 && b >= -2 ? AIR : bone); } w.fill(x, g + 1, g + 5, z, Math.abs(a) < 2 && b > 0 ? AIR : bone); if (a == 0 && b == 0) for (int y = g + 1; y < 200; y++) w.set(x, y, z, ladder(S)); if (a == 0 && b == -1) w.fill(x, g + 1, 200, z, bone); }
                for (int k = 0; k < 9; k++) { int y0 = 92 + k * 9; double R = 30 + 15 * Math.sin(k / 8.0 * Math.PI), e = Math.hypot(a / R, (b - 14) / (R * 0.8)); if (Math.abs(e - 1) < 1.7 / R && b < R * 0.8 + 8) w.fill(x, y0 - (int) ((b + 20) * 0.35), y0 + 3 - (int) ((b + 20) * 0.35), z, bone); }
                for (int sd = -1; sd <= 1; sd += 2) { double p = a - sd * 26; if (Math.abs(p) < 5 && Math.abs(b - 26) < 34) { int y = g + 22 - (int) (Math.abs(b - 26) * 0.25); double e = Math.hypot(p, 0); if (e < 5) w.fill(x, y - (int) Math.sqrt(25 - e * e), y + (int) Math.sqrt(25 - e * e), z, bone); } }
                if (Math.abs(a) < 13 && Math.abs(b) < 13) { int up = Math.max((int) Math.abs(a), (int) Math.abs(b)); w.set(x, 206, z, v(Blocks.IRON_BLOCK)); if (up == 12) w.set(x, 207, z, IRON); if (up == 6 && (int) Math.abs(a) == (int) Math.abs(b)) w.fill(x, 207, 240, z, m("rail_iron")); else if (up == 6) for (int y = 212; y < 241; y += 7) w.set(x, y, z, m("rail_iron")); } dish(w, x, z, a - 9, b + 9, 220); return; }
            double an = u(seed, cx, cz, 5383) * 6.283, p = a * Math.cos(an) + b * Math.sin(an), q = -a * Math.sin(an) + b * Math.cos(an); int L = 60 + ri(seed, cx, cz, 5384, 26), pose = ri(seed, cx, cz, 5385, 3);
            double arch = pose == 0 ? 40 * Math.sin((p + L) / (2.0 * L) * Math.PI) : pose == 1 ? 16 + 60 * Math.max(0, p / L) : 14 + 8 * Math.sin(p / 14.0); int yc = g + 14 + (int) arch; if (Math.abs(p) < L) { int v1 = fm((int) (p + 1000), 8); double r = v1 < 5 ? 4.4 : 2.6, e = Math.abs(q); if (e < r) { int u = (int) Math.sqrt(r * r - e * e); w.fill(x, yc - u, yc + u + (v1 < 3 && e < 1.5 ? 7 : 0), z, bone); }
                if (p > -L * 0.5 && p < L * 0.6 && v1 < 3) { double R = 20 - Math.abs(p) * 0.12; if (e < R && e > 2) { double t = e / R; int hi = yc - (int) ((1 - Math.sqrt(1 - t * t)) * R * 1.4); w.fill(x, t > 0.93 ? Math.max(g, hi - 16) : hi - 2, hi, z, bone); } } if (fm((int) (p + 1000), 40) < 1 && e < 1) w.fill(x, yc + 5, yc + 24, z, m("rail_iron")); }
            double hd = Math.hypot(p - L - 8, q); if (hd < 15) { int y0 = yc, u = (int) Math.sqrt(225 - hd * hd); w.fill(x, y0 - u, y0 + u, z, bone); if (hd < 11) w.fill(x, y0 - u + 3, y0 + u - 4, z, AIR); if (Math.abs(Math.abs(q) - 6) < 3 && p - L - 8 > 6) w.fill(x, y0, y0 + 5, z, AIR); } dish(w, x, z, p - L * 0.3, q, yc + 14); dish(w, x, z, p + L * 0.5, q - 2, yc + 14);
            if (Math.abs(Math.abs(p) - L * 0.45) < 3 && Math.abs(q) < 3) w.fill(x, g + 1, yc, z, bone); if (u(seed, x, z, 5386) < 0.0004) w.fill(x, g + 1, g + 9, z, m("rail_iron"));
        }
    }

    /** 閾限森林：霧、樹，還有一座晚上也沒有人關燈的樂園。流動廁所不要亂開。 */
    static final class L345 extends Kit4 {
        static final int P = 400;
        L345() { super("level_345"); }
        static int ground(long s, int x, int z) { double d = Math.max(Math.abs(fm(x, P) - 200), Math.abs(fm(z, P) - 200)); return F + 6 + (int) (nn(s, x, z, 40, 5401) * 9 * Math.min(1, Math.max(0, d - 112) / 30)); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 200, F + 7, fd(z, P) * P + 322); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 200, b = fm(z, P) - 200; boolean park = Math.max(Math.abs(a), Math.abs(b)) < 110, path = Math.abs(a) < 5 && b > -100 || Math.abs(b) < 4 && Math.abs(a) < 105; terr(w, x, z, g, path && Math.max(Math.abs(a), Math.abs(b)) < 130 ? GRAVEL : nn(seed, x, z, 8, 5402) > 0.55 ? v(Blocks.PODZOL) : GRASS, DIRT);
            if (b == 98 && Math.abs(a) <= 24) { for (int y = 0; y < 5; y++) if (text("WELCOME", a + 13, y)) w.set(x, g + 16 - y, z, v(Blocks.OCHRE_FROGLIGHT)); else if (Math.abs(a) < 17) w.set(x, g + 16 - y, z, v(Blocks.PURPLE_CONCRETE)); if (Math.abs(a) < 17) { w.set(x, g + 17, z, v(Blocks.PURPLE_CONCRETE)); w.set(x, g + 11, z, v(Blocks.PURPLE_CONCRETE)); } if (Math.abs(a) == 16) w.fill(x, g + 1, g + 10, z, m("rail_iron")); return; }
            if (!park) { Outdoor2.tree(w, x, z, g, 8, 16, 0.85, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 5403, (s, t) -> { int i = Math.abs(fm(s, P) - 200), j = Math.abs(fm(t, P) - 200); return Math.max(i, j) < 116 || i < 8 && fm(t, P) > 200 ? -60 : ground(seed, s, t); }); return; }
            int i = a - 20, j = b - 60; if (i >= 0 && i < 40 && j >= 0 && j < 4) { int k = fm(i, 5); boolean out = i / 5 == 6; if (k < 3 && j < 3 && !out) { boolean e = k == 0 || k == 2 || j == 0; w.set(x, g, z, v(Blocks.LIGHT_BLUE_CONCRETE)); w.fill(x, g + 1, g + 3, z, e ? m("prank_toilet") : AIR); w.set(x, g + 4, z, v(Blocks.LIGHT_BLUE_CONCRETE)); if (k == 1 && j == 1) w.set(x, g + 1, z, m("launch_seat")); } if (out && k < 3 && j < 3) w.fill(x, g + 60, g + 63, z, m("prank_toilet")); return; }
            double cd = Math.hypot((a + 55) / 1.4, b + 45), th = Math.atan2(b + 45, a + 55); if (cd > 27 && cd < 31) { int y = g + 8 + (int) (Math.abs(Math.sin(th * 2)) * 30); if (fm((int) (th * 40 + 200), 9) == 0) w.fill(x, g + 1, y - 1, z, m("rail_iron")); if (Math.abs(th) < 0.12) { w.fill(x, y + 1, y + 2, z, v(Blocks.PURPLE_CONCRETE)); } return; }     // 沒有軌道的雲霄飛車：只有支架和一節車廂
            int p = a - 40, q = b + 80; if (p >= 0 && p < 50 && q >= 0 && q < 40) { boolean e = p == 0 || q == 0 || p == 49 || q == 39; w.set(x, g, z, v(Blocks.DARK_OAK_PLANKS)); w.fill(x, g + 13, g + 14, z, BLACK); w.fill(x, g + 1, g + 12, z, e || (fm(p, 7) == 0 && fm(q, 10) > 2) || fm(q, 10) == 0 && fm(p, 14) > 3 ? m("black_plaster") : AIR); if (q == 39 && Math.abs(p - 24) < 3) w.fill(x, g + 1, g + 5, z, AIR); if (e && q == 39) for (int y = 0; y < 5; y++) if (text("FUN", p - 19, y)) w.set(x, g + 12 - y, z, m("neon_pink")); if (!e && fm(p, 14) == 3 && fm(q, 10) == 5) w.set(x, g + 13, z, m("red_bulb")); if (!e && fm(p, 21) == 10 && fm(q, 20) == 6) w.fill(x, g + 1, g + 1, z, m("mannequin_doll")); return; }
            p = a + 95; q = b - 30; if (p >= 0 && p < 40 && q >= 0 && q < 24) { boolean e = p == 0 || q == 0 || p == 39 || q == 23; w.set(x, g, z, m("lobby_marble")); w.set(x, g + 9, z, BRICK); w.fill(x, g + 1, g + 8, z, e ? BRICK : AIR); if (q == 0 && Math.abs(p - 20) < 3) w.fill(x, g + 1, g + 5, z, AIR); if (!e && fm(p, 6) == 3 && (q == 1 || q == 22)) w.fill(x, g + 2, g + 4, z, m(fm(p, 12) == 3 ? "empty_frame" : "sepia_cinder")); if (!e && fm(p, 9) == 4 && q == 12) w.set(x, g + 8, z, HUNG); if (p == 36 && q == 12) w.chest(x, g + 1, z, WEST, h(seed, x, z, 5404)); return; }
            p = a - 60; q = b - 20; if (p >= 0 && p < 9 && q >= 0 && q < 7) { if (p == 0 || p == 8) w.fill(x, g + 1, g + 5, z, m("rail_iron")); w.set(x, g + 6, z, fm(p, 2) == 0 ? v(Blocks.YELLOW_WOOL) : v(Blocks.PURPLE_WOOL)); if (q == 3 && p > 0 && p < 8) { w.set(x, g + 1, z, m("table_party")); if (p == 4) w.set(x, g + 2, z, m("toy_engine")); } return; }
            if (fm(a, 26) == 6 && fm(b, 26) == 6 || path && fm(b, 14) == 0 && Math.abs(a) == 5) { w.fill(x, g + 1, g + 5, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, g + 6, z, LANTERN); }
        }
    }

    /** 黑白草地：沒有顏色的山坡上散著一個個黑盒子。那些盒子是屋子。 */
    static final class L350 extends Kit4 {
        static final int C = 74;
        L350() { super("level_350"); }
        static int raw(long s, int x, int z) { return F + 8 + (int) (nn(s, x, z, 64, 5421) * 30); }
        static int ground(long s, int x, int z) { int cx = fd(x, C), cz = fd(z, C), a = Math.abs(fm(x, C) - 37), b = Math.abs(fm(z, C) - 37); int y0 = raw(s, cx * C + 37, cz * C + 37), y = raw(s, x, z); double e = Math.min(1, Math.max(0, Math.max(a, b) - 13) / 14.0); return (int) (y0 + (y - y0) * e) - (trench(z) ? 5 : 0); }
        static boolean trench(int z) { return fm(z, C * 3) < 9; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, C) * C + 37, sz = fd(z, C) * C + 53; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 37, b = fm(z, C) - 37, k = ri(seed, cx, cz, 5422, 6); double qs = Math.hypot(a - 27, b - 27); boolean quick = qs < 4 && fm(cx + cz, 5) == 2; terr(w, x, z, g, nn(seed, x, z, 11, 5423) > 0.6 ? m("ash_grass_dark") : m("ash_grass"), GRAY);
            if (quick) { w.fill(x, g - 3, g, z, m("grey_quicksand")); return; } if (trench(z)) { w.fill(x, g + 1, g + 2, z, WATER); if (fm(x, C) == 60) w.fill(x, g, g + 8, z, m("pvc_wall")); }
            if (fm(x, C * 2) == 20 || fm(x, C * 2) == 21 || fm(x, C * 2) == 22) { int y = ground(seed, x, fd(z, 90) * 90 + 45) + 20; int t = fm(z, 90); if (t > 14 && t < 70 && y > g + 2) { w.set(x, y, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (fm(x, C * 2) != 21) w.set(x, y + 1, z, IRON); if (fm(t, 14) == 0) w.fill(x, g + 1, y - 1, z, GRAY); } }     // 不通往任何地方的橋
            if (k < 4) {
                int W = 9 + k, D = 8, H = k == 3 ? 12 : 6; int p = a + W, q = b + D; if (p >= 0 && q >= 0 && p <= W * 2 && q <= D * 2) { boolean e = p == 0 || q == 0 || p == W * 2 || q == D * 2; w.set(x, g, z, GRAY); w.set(x, g + H + 1, z, BLACK); if (e) { w.fill(x, g + 1, g + H, z, BLACK); if (q == D * 2 && Math.abs(a) < 1) w.fill(x, g + 1, g + 2, z, AIR); return; } w.fill(x, g + 1, g + H, z, AIR); if (H > 8) w.set(x, g + 6, z, p < 4 && q < 8 ? AIR : v(Blocks.LIGHT_GRAY_CONCRETE)); if (a == 0 && b == 0) { w.set(x, g + H + 1, z, m("dim_bulb")); w.set(x, g + 5 > g + H ? g + H : g + 5, z, H > 8 ? m("dim_bulb") : AIR); w.set(x, g + 4, z, glow(8)); }
                    if (k == 2) { if (fm(p, 4) == 2 && fm(q, 3) == 2 && q > 4) w.set(x, g + 1, z, m("table_white")); if (fm(p, 4) == 2 && fm(q, 3) == 0 && q > 5) w.set(x, g + 1, z, seat("seat_black", N)); if (q == 1 && p > 4 && p < 16) w.fill(x, g + 2, g + 4, z, m("chalkboard_grey")); } else { if (q == 1 && p > 10 && p < 13) w.set(x, g + 1, z, m("table_white")); if (q == 1 && p == 11 && k == 1) w.set(x, g + 2, z, m("old_computer")); if (q == 1 && p < 3 && k != 3) w.set(x, g + 1, z, bed(Blocks.WHITE_BED, WEST, p == 1)); if (p == W * 2 - 1 && q == 3) w.set(x, g + 1, z, m("dark_nap")); if (p == W * 2 - 1 && q == 8) w.chest(x, g + 1, z, WEST, h(seed, x, z, 5424)); if (H > 8 && p > 0 && p < 3 && q > 1 && q < 8) { w.set(x, g + q - 1, z, step(Blocks.POLISHED_ANDESITE_STAIRS, S, false)); if (q == 7) w.set(x, g + 6, z, v(Blocks.POLISHED_ANDESITE)); } } return; } }
            else if (k == 4) { int p = a + 12, q = b + 7; if (p >= 0 && q >= 0 && p <= 24 && q <= 14) { boolean e = p == 0 || q == 0 || p == 24 || q == 14; int up = 7 - Math.abs(q - 7); w.set(x, g, z, GRAVEL); w.set(x, g + 4 + up, z, fm(p, 4) == 0 ? WHITE : GLASS); if (e) { w.fill(x, g + 1, g + 3 + up, z, fm(p + q, 4) == 0 ? WHITE : GLASS); if (p == 24 && q == 7) w.fill(x, g + 1, g + 2, z, AIR); } else if (q == 3 || q == 11) { w.set(x, g + 1, z, GRAY); if (u(seed, x, z, 5425) < 0.6) w.set(x, g + 2, z, m("white_flower")); } return; } }
            else if (Math.hypot(a, b) < 6) { double d = Math.hypot(a, b); w.set(x, g, z, GRAY); if (d < 2.5) w.set(x, g + 1, z, m("glow_waste")); else if (d > 4.8 && fm(a + b, 3) == 0) w.fill(x, g + 1, g + 2, z, v(Blocks.IRON_BARS)); return; }
            if (Math.max(Math.abs(a), Math.abs(b)) > 14 && Outdoor2.tree(w, x, z, g, 17, 9, 0.4, dev.backrooms.ModBlocks.more("ash_bark").getBlock(), AIR, seed, 5426, (s, t) -> Math.max(Math.abs(fm(s, C) - 37), Math.abs(fm(t, C) - 37)) < 17 || trench(t) ? -60 : ground(seed, s, t))) return; if (u(seed, x, z, 5427) < 0.09) w.set(x, g + 1, z, u(seed, x, z, 5428) < 0.12 ? m("white_flower") : m("grey_blades"));
        }
    }

    /** 所言即咎：自助倉儲。每扇鐵門後面都是別人的東西。通風口是 38 × 29 公分。 */
    static final class L352 extends Kit4 {
        static final int CX = 24, CZ = 60;
        L352() { super("level_352"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, CX) * CX + 2, F + 1, fd(z, CZ) * CZ + 20); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, CX), b = fm(z, CZ), cx = fd(x, CX), cz = fd(z, CZ), H = 6; boolean orange = fm(fd(x, CX * 2) + cz, 2) == 0; w.fill(x, F - 3, F - 1, z, STONE); w.set(x, F, z, m("linoleum")); w.fill(x, F + H + 1, F + H + 3, z, STONE); w.set(x, F + H + 1, z, m("corrugated_white"));
            boolean ca = a < 5, cb = b < 5; if (ca || cb) { if (ca && a == 2 && fm(b, 8) == 4 || cb && !ca && b == 2 && fm(a, 8) == 4) { w.set(x, F + H + 1, z, u(seed, x, z, 5441) < 0.2 ? FLICKER : LAMP); w.set(x, F + 4, z, glow(10)); } if (cb && a == 6 && b == 0) w.set(x, F + 1, z, v(Blocks.CAULDRON)); return; }
            int side = a < 14 ? 0 : 1, p = side == 0 ? a - 5 : CX - 1 - a, k = fm(b - 5, 5), u = fd(b - 5, 5); long s = h(seed, cx * 2 + side, cz * 64L + u, 5442); if (b == CZ - 1 || a == 14 || a == 13) { w.fill(x, F + 1, F + H, z, m("corrugated_white")); return; }     // 門面、隔板、裡面的東西
            if (p == 0) { w.fill(x, F + 1, F + H, z, WHITE); boolean open = u(s, 1, 1, 5443) < 0.28; if (k > 0 && k < 4) { w.fill(x, F + 1, F + 4, z, open ? AIR : m(orange ? "storage_door_orange" : "storage_door_blue")); if (open) w.set(x, F + 4, z, m(orange ? "storage_door_orange" : "storage_door_blue")); } else if (k == 4) w.set(x, F + 3, z, digit(1 + fm(u * 7 + cx, 9), 0)); if (k == 0 && u(s, 2, 2, 5444) < 0.12) w.set(x, F + 1, z, m("small_vent")); return; }
            if (k == 0) { w.fill(x, F + 1, F + H, z, m("corrugated_white")); return; } double t = u(s, p, k, 5445); int hh = p < 2 ? 0 : t < 0.35 ? 0 : 1 + ri(s, p, k, 5446, Math.min(4, p)); for (int y = 1; y <= hh; y++) w.set(x, F + y, z, u(s, p * 7L + y, k, 5447) < 0.6 ? m("cardboard") : m("plastic_bin")); if (p == 7 && k == 2 && u(s, 3, 3, 5448) < 0.12) w.chest(x, F + 1, z, side == 0 ? WEST : EAST, s);
        }
    }

    /** 別墅：永遠是下午四點半。泳池是溫的，雜誌翻到一半，二樓鎖著。 */
    static final class L353 extends Kit4 {
        static final int P = 112;
        L353() { super("level_353"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 30, F + 1, fd(z, P) * P + 60); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), p = a - 16, q = b - 16; terr(w, x, z, F, GRASS, DIRT); boolean yard = p >= 0 && p < 80 && q >= 0 && q < 80; if (!yard) { w.fill(x, F + 1, F + 24, z, p >= -2 && q >= -2 && p < 82 && q < 82 ? AIR : m("home_sky")); if (p == -2 || q == -2 || p == 81 || q == 81) w.fill(x, F + 1, F + 5, z, leaf(Blocks.JUNGLE_LEAVES)); return; }
            boolean f = p == 0 || q == 0 || p == 79 || q == 79; if (f) { w.fill(x, F + 1, F + 3, z, m("villa_fence")); if (q == 79 && Math.abs(p - 20) < 2) w.fill(x, F + 1, F + 3, z, p == 20 ? m("rules_board") : m("villa_fence")); return; }
            int i = p - 24, j = q - 4; if (i >= 0 && i < 46 && j >= 0 && j < 26) {                             // 主屋
                boolean e = i == 0 || j == 0 || i == 45 || j == 25; w.set(x, F, z, m("lobby_marble")); w.set(x, F + 7, z, WHITE); w.set(x, F + 14, z, WHITE); if (e) { w.fill(x, F + 1, F + 13, z, WHITE); int o = i == 0 || i == 45 ? j : i; if (fm(o, 6) > 1 && j == 25) { w.fill(x, F + 1, F + 5, z, GLASS); } if (fm(o, 6) > 1) w.fill(x, F + 9, F + 12, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); if (j == 25 && i > 20 && i < 25) w.fill(x, F + 1, F + 4, z, AIR); if (j == 0 && i == 22) exit(w, x, F + 1, z, "dark_wood"); return; }
                w.fill(x, F + 8, F + 13, z, AIR); w.fill(x, F + 1, F + 6, z, AIR); if (i == 30 && j < 16 || j == 16 && i > 30) { w.fill(x, F + 1, F + 6, z, WHITE); if (i == 30 && (j == 8 || j == 9) || j == 16 && i == 38) w.fill(x, F + 1, F + 3, z, AIR); return; } if (i > 30 && j < 16) furnish(w, x, z, i - 31, j - 1, 14, 15, F, "kitchen", h(seed, 1, 1, 5461)); else if (i < 20 && j > 3 && j < 20) { if (i == 3 && fm(j, 4) == 0) w.set(x, F + 1, z, m("toy_box")); if (j == 6 && i > 7 && i < 13) w.set(x, F + 1, z, seat("seat_orange", S)); if (i == 10 && j == 9) w.set(x, F + 1, z, m("table_wood")); if (i > 5 && i < 15 && j > 6 && j < 14) w.set(x, F, z, v(Blocks.CYAN_WOOL)); if (i == 5 && j == 18) w.chest(x, F + 1, z, N, h(seed, x, z, 5462)); }
                if (i > 24 && i < 27 && j > 3 && j < 11) { w.set(x, F + j - 3, z, step(Blocks.QUARTZ_STAIRS, S, false)); if (j == 10) w.fill(x, F + 7, F + 7, z, WHITE); w.fill(x, F + j - 2, F + 6, z, AIR); if (j == 9 || j == 10) w.set(x, F + 6, z, j == 10 ? m("sealed_door") : AIR); } if (fm(i, 9) == 4 && fm(j, 8) == 4) w.set(x, F + 7, z, m("pool_light")); return; }
            if (j >= -1 && j <= 28 && i >= -2 && i < 48) { w.set(x, F, z, WHITE); if (j == 28 && fm(i, 9) == 0) w.fill(x, F + 1, F + 6, z, WHITE); if (j > 25) w.set(x, F + 7, z, WHITE); return; }
            int u = p - 26, t = q - 44; if (u >= 0 && u < 26 && t >= 0 && t < 14) { boolean e = u == 0 || t == 0 || u == 25 || t == 13; w.fill(x, F - 5, F, z, v(Blocks.POLISHED_GRANITE)); if (!e) { int dp = 2 + u / 9; w.fill(x, F - dp, F, z, WATER); if (fm(u, 6) == 3 && fm(t, 6) == 3) w.set(x, F - dp - 1, z, m("pool_light")); if (u == 18 && t == 8) w.set(x, F + 1, z, m("pool_ring")); } return; } if (u >= -6 && u < 32 && t >= -6 && t < 20) { w.set(x, F, z, v(Blocks.POLISHED_ANDESITE)); if (t == -3 && fm(u, 5) == 1) w.set(x, F + 1, z, m("deck_chair")); if (t == 17 && fm(u, 7) == 3) w.set(x, F + 1, z, m("table_white")); if (t == 17 && (fm(u, 7) == 2 || fm(u, 7) == 4)) w.set(x, F + 1, z, seat("seat_blue", fm(u, 7) == 2 ? EAST : WEST)); if (u == 2 && t == 17 || u == 24 && t == 16) w.set(x, F + 1, z, m("pool_ring")); return; }
            if (palm(w, x, z, 14, 0.7, seed, 5463, (s, y) -> { int k = fm(s, P) - 16, l = fm(y, P) - 16; return k < 3 || l < 3 || k > 76 || l > 76 || l < 36 && k > 18 && k < 74 || l > 34 && l < 68 && k > 17 && k < 62 ? -1 : F; })) return; if (u(seed, x, z) < 0.12) w.set(x, F + 1, z, v(u(seed, x, z) < 0.05 ? Blocks.FLOWERING_AZALEA : Blocks.FERN));
        }
        private static double u(long s, int x, int z) { return G.u(s, x, z, 5464); }
    }
}
