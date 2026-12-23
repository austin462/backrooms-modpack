package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 31–40 的地形（37 另有 Level37Layout）。 */
final class Thirties {

    /** 31 旱冰場：昏暗的環狀木地板無盡地繞下去，彩色燈管與星形大燈；東邊是遊戲廳、南邊是美食廣場、北邊是溜冰鞋租借處。 */
    static final class L31 extends Kit {
        static final int W = 144, D = 112, H = 16;
        final BlockState carpet = m("arcade_carpet"), rink = m("rink_wood"), black = ModBlocks.st(ModBlocks.BLACK_PLASTER), purple = v(Blocks.PURPLE_TERRACOTTA);
        final BlockState[] neon = {ModBlocks.st(ModBlocks.NEON_PINK), ModBlocks.st(ModBlocks.NEON_CYAN), ModBlocks.st(ModBlocks.NEON_GREEN), ModBlocks.st(ModBlocks.NEON_ORANGE)};

        L31() { super("level_31"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, W) * W + 54, F + 1, fd(z, D) * D + 10); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int ox = fm(x, W), oz = fm(z, D), dx = ox - 54, dz = oz - 46;
            double out = Math.sqrt(dx * dx / (46.0 * 46) + dz * dz / (30.0 * 30)), in = Math.sqrt(dx * dx / (24.0 * 24) + dz * dz / (9.0 * 9));
            boolean floor = out < 1 && in > 1;
            w.set(x, F - 1, z, black);
            w.set(x, F, z, floor ? rink : carpet);
            w.set(x, F + H, z, black);
            w.set(x, F + H + 1, z, black);
            // 天花板的彩色燈管圖案：從中央的星燈往外放射
            double ang = Math.atan2(dz * 1.5, dx);
            if (out < 0.92) {
                int ray = (int) Math.floor((ang + Math.PI) / (2 * Math.PI) * 24);
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) w.fill(x, F + H - 2, F + H - 1, z, m("star_lamp"));
                else if (fm(ray, 2) == 0 && out > 0.12 && out < 0.8 && Math.abs(Math.sin((ang + Math.PI) * 12)) > 0.93) w.set(x, F + H, z, neon[fm(ray / 2, 4)]);
            }
            if (floor && fm(x, 9) == 4 && fm(z, 9) == 4) w.set(x, F + 7, z, glow(7));
            if (out >= 1 && out < 1.05 || in <= 1 && in > 0.9) {               // 場邊矮牆，留幾個帶翻板的出入口
                if (Math.abs(dx) > 3 && Math.abs(dz) > 2) w.set(x, F + 1, z, purple);
                return;
            }
            if (floor) return;
            if (out < 1.2) { if (fm((int) (ang * 20), 6) == 0) w.set(x, F + 1, z, seat("seat_red", Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH))); return; }
            if (ox >= 104) { arcadeHall(w, x, z, ox - 104, oz, seed); return; }
            if (oz >= 82) { food(w, x, z, ox, oz - 82, seed); return; }
            if (oz <= 4 && ox > 24 && ox < 84) {                                // 溜冰鞋租借處
                if (oz <= 1) w.fill(x, F + 1, F + 5, z, fm(ox, 6) == 0 ? purple : m("shoe_shelf"));
                else if (oz == 4 && fm(ox, 20) > 3) w.set(x, F + 1, z, v(Blocks.POLISHED_BLACKSTONE));
            }
            if (fm(x, 12) == 6 && fm(z, 12) == 6) { w.set(x, F + H - 1, z, neon[ri(seed, x, z, 301, 4)]); w.set(x, F + 6, z, glow(8)); }
        }

        void arcadeHall(Writer w, int x, int z, int a, int b, long seed) {
            if (a == 0) { if (fm(b, 28) >= 8) w.fill(x, F + 1, F + H - 1, z, purple); else w.fill(x, F + 9, F + H - 1, z, purple); if (fm(b, 28) >= 8) w.set(x, F + 7, z, neon[1]);
                if (b >= 95 && b <= 97) {                                       // 刻著 70 的白色門扉（站在西側看）
                    if (b == 96) putDoor(w, x, F + 1, z, ModBlocks.st(ModBlocks.WHITE_DOOR));
                    BlockState n = digit(70, right(Direction.WEST, 0, b - 96));
                    if (n != null) w.set(x, F + 3, z, n);
                }
                return; }
            if (a == 1 && b >= 94 && b <= 98) { w.fill(x, F + 1, F + 5, z, purple); return; }     // 門後面是實心的
            if (fm(x, 8) == 4 && fm(z, 8) == 4) { w.set(x, F + H - 1, z, neon[ri(seed, x, z, 302, 4)]); w.set(x, F + 6, z, glow(9)); }
            int row = fm(b, 8);
            if (a >= 5 && a <= 34 && fm(a, 11) > 2 && (row == 2 || row == 3)) {
                double r = u(seed, x, z, 303);
                if (r < 0.9) arcade(w, x, F + 1, z, CABINETS[ri(seed, fd(x, 3), z, 304, 3)], row == 2 ? Direction.NORTH : Direction.SOUTH, r < 0.72);
            }
        }

        void food(Writer w, int x, int z, int a, int b, long seed) {
            if (a >= 38 && a <= 66 && b >= 12 && b <= 24) {                     // 廚房櫃台；後面是「僅限員工！」
                boolean e = a == 38 || a == 66 || b == 12 || b == 24;
                w.fill(x, F + 8, F + H - 1, z, black);
                if (!e) return;
                boolean counter = b == 12 && a > 40 && a < 60;
                if (counter) { w.set(x, F + 1, z, v(Blocks.SMOOTH_QUARTZ)); w.fill(x, F + 5, F + 7, z, v(Blocks.RED_CONCRETE)); if (fm(a, 5) == 0) w.set(x, F + 6, z, neon[3]); return; }
                w.fill(x, F + 1, F + 7, z, v(Blocks.WHITE_CONCRETE));
                if (b == 12 && a == 63) { BlockState d = door("metal"); if (d != null) putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, m("staff_sign")); }
                return;
            }
            if (fm(x, 10) == 5 && fm(z, 10) == 5) { w.set(x, F + H - 1, z, BULB); w.set(x, F + 6, z, glow(9)); }
            int i = fm(a, 7), j = fm(b, 6);
            if (b < 10 || b > 25) { if (i == 3 && j == 2) w.set(x, F + 1, z, m("table_white")); else if (j == 2 && (i == 2 || i == 4)) w.set(x, F + 1, z, seat("seat_red", i == 2 ? Direction.EAST : Direction.WEST)); }
        }
    }

    /** 32 骷髏女皇之森：永夜、一彎新月；樹上掛滿骷髏。唯一的出路是找到女皇，對她保持敬意。 */
    static final class L32 extends Kit {
        static final int R = 256;
        final BlockState chain = v(Blocks.CHAIN), bone = v(Blocks.BONE_BLOCK);

        L32() { super("level_32"); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            Outdoor.ground(w, x, z, u(seed, x, z, 311) < 0.35 ? v(Blocks.COARSE_DIRT) : v(Blocks.PODZOL));
            int cx = fd(x, R), cz = fd(z, R), dx = x - cx * R - 70 - ri(seed, cx, cz, 312, 110), dz = z - cz * R - 70 - ri(seed, cx, cz, 313, 110);
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d < 20) {                                                      // 女皇的領地
                w.set(x, F, z, d < 17 ? v(Blocks.SOUL_SOIL) : v(Blocks.PODZOL));
                int step = dz > -3 && dz < 6 && Math.abs(dx) < 6 ? 0 : -1;
                if (dz <= 0 && dz >= -4 && Math.abs(dx) <= 3) w.fill(x, F + 1, F + 1 + Math.min(2, -dz / 2), z, bone);
                if (dz == -4 && Math.abs(dx) <= 2) w.fill(x, F + 4, F + 9 - Math.abs(dx) * 2, z, dx == 0 ? m("bone_throne") : bone);
                if (dz == -3 && dx == 0) { w.set(x, F + 3, z, m("bone_throne")); }
                if (dz == 0 && Math.abs(dx) == 1) w.set(x, F + 1, z, m("bone_throne"));
                if (Math.abs(d - 13) < 0.7 && fm((int) (Math.atan2(dz, dx) * 6), 3) == 0) { w.fill(x, F + 1, F + 3, z, v(Blocks.DARK_OAK_LOG)); w.set(x, F + 4, z, v(Blocks.SOUL_LANTERN)); }
                return;
            }
            boolean trunk = Outdoor2.tree(w, x, z, F, 7, 26, 0.82, Blocks.DARK_OAK_LOG, leaf(Blocks.DARK_OAK_LEAVES), seed, 314, (a, b) -> F);
            if (trunk) return;
            double r = u(seed, x, z, 318), near = d < 60 ? 0.05 : 0.018;
            if (r < near) {                                                     // 掛著的骷髏
                int y = F + 3 + ri(seed, x, z, 319, 7);
                w.set(x, y, z, m("skeleton_low"));
                w.set(x, y + 1, z, m("skeleton_mid"));
                w.set(x, y + 2, z, m("skeleton_top"));
                w.fill(x, y + 3, F + 16, z, chain);
            } else if (r > 0.94) w.set(x, F + 1, z, r > 0.985 ? v(Blocks.DEAD_BUSH) : v(Blocks.FERN));
            else if (r > 0.9395) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 320));
        }
    }

    /** 33 無盡購物體驗：空蕩蕩的購物中心。離入口越遠越腐化：發霉、斷電、積水、長草、牆壁剝落。 */
    static final class L33 extends Kit {
        static final int K = 2880, C = 72, S = 11, N = 3;
        final BlockState tile = ModBlocks.st(ModBlocks.WAITING_TILE), wallS = ModBlocks.st(ModBlocks.DRYWALL), ceil = ModBlocks.st(ModBlocks.CEILING_TILE), slab = ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE);

        L33() { super("level_33"); }

        static double decay(long seed, int x, int z) {
            double dx = fm(x, K) - K / 2.0, dz = fm(z, K) - K / 2.0;
            return Math.max(0, Math.min(1, Math.sqrt(dx * dx + dz * dz) / 1300 + (nn(seed, x, z, 40, 331) - 0.5) * 0.3 - 0.08));
        }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, K) * K + K / 2 / C * C + C + 5, F + 1, fd(z, K) * K + K / 2 / C * C + C + 30); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            double rot = decay(seed, x, z);
            int ox = fm(x, C), oz = fm(z, C), cx = fd(x, C), cz = fd(z, C);
            boolean alongZ = ox < 22, alongX = oz < 22, mall = alongX || alongZ, cross = alongX && alongZ;
            int across = alongZ && !alongX ? ox : oz;
            boolean open = cross ? ox >= 5 && ox <= 16 && oz >= 5 && oz <= 16 : mall && across >= 7 && across <= 14 && fm(alongZ ? oz : ox, 18) > 3;    // 中庭挑空
            int depth = rot > 0.78 ? 2 : rot > 0.55 && n(seed, x, z, 11, 333) > 0.3 ? 1 : 0;
            w.set(x, F - 3, z, slab);
            for (int s = 0; s < N; s++) {
                int y = F + s * S;
                BlockState fl = u(seed, x, z, 334 + s) < rot * 0.7 ? (rot > 0.7 && u(seed, x, z, 337) < 0.5 ? v(Blocks.MOSS_BLOCK) : m("moldy_tile")) : tile;
                if (s == 0) { w.set(x, F - 1, z, slab); w.set(x, F - 2, z, slab); if (depth > 0) { w.set(x, F - depth, z, fl); w.fill(x, F - depth + 1, F, z, WATER); } else w.set(x, F, z, fl); }
                else if (!open) { if (!(rot > 0.7 && u(seed, fd(x, 3), fd(z, 3) * 7L + s, 338) < 0.12)) { w.set(x, y - 1, z, ceil); w.set(x, y, z, fl); } }
                if (s > 0 && mall && !open && railing(ox, oz, alongX, alongZ, cross)) w.set(x, y + 1, z, v(Blocks.IRON_BARS));
                if (mall) { if (s == 0) walk(w, x, z, y, ox, oz, cross, rot, seed); lights(w, x, z, y, open, s, rot, seed); }
                else shop(w, x, z, y, s, ox - 22, oz - 22, cx, cz, rot, seed);
            }
            int top = F + N * S;
            w.set(x, top - 1, z, open ? (fm(x, 4) == 0 || fm(z, 4) == 0 ? slab : v(Blocks.LIGHT_GRAY_STAINED_GLASS)) : ceil);
            w.set(x, top, z, open && rot < 0.6 && fm(x, 4) == 2 && fm(z, 4) == 2 ? v(Blocks.SEA_LANTERN) : slab);
            if (rot > 0.6 && u(seed, x, z, 339) < 0.05) w.fill(x, top - 2 - ri(seed, x, z, 340, 5), top - 2, z, leaf(Blocks.OAK_LEAVES));    // 從天花板垂下的苔
            // 手扶梯（停住的）：十字路口連接三個樓層
            if (cross && ox >= 1 && ox <= 3 && oz >= 0 && oz < 22) stairs(w, x, z, oz, 0);
            if (cross && ox >= 18 && ox <= 20 && oz >= 0 && oz < 22) stairs(w, x, z, 21 - oz, 1);
        }

        boolean railing(int ox, int oz, boolean ax, boolean az, boolean cross) {
            if (cross) return (ox == 4 || ox == 17) && oz >= 4 && oz <= 17 || (oz == 4 || oz == 17) && ox >= 4 && ox <= 17;
            int a = az && !ax ? ox : oz, l = az && !ax ? oz : ox;
            return (a == 6 || a == 15) && fm(l, 18) > 2 || a >= 6 && a <= 15 && (fm(l, 18) == 3);
        }

        void stairs(Writer w, int x, int z, int t, int s) {
            int y = F + s * S;
            w.fill(x, y + 1, y + S + 4, z, AIR);
            int k = Math.min(S, t / 2 + 1);
            w.set(x, y + k, z, half(Blocks.POLISHED_ANDESITE_SLAB, t % 2 == 1));
            if (t == 21) { w.fill(x, y + k, y + k, z, tile); }
        }

        void walk(Writer w, int x, int z, int y, int ox, int oz, boolean cross, double rot, long seed) {
            double r = u(seed, x, z, 341);
            if (cross && ox >= 6 && ox <= 15 && oz >= 6 && oz <= 15) {          // 小吃街的桌椅
                int a = fm(ox, 5), b = fm(oz, 4);
                if (rot > 0.7 && r < 0.4) return;
                if (a == 2 && b == 1) w.set(x, y + 1, z, m("table_white")); else if (b == 1 && (a == 1 || a == 3)) w.set(x, y + 1, z, seat("seat_red", a == 1 ? Direction.EAST : Direction.WEST));
            } else if (rot > 0.92 && r < 0.05) { w.set(x, y, z, v(Blocks.NETHERRACK)); w.set(x, y + 1, z, v(Blocks.FIRE)); }                 // 最深處：還在燒
            else if (rot > 0.62 && r < 0.2) w.set(x, y + 1, z, v(Blocks.SHORT_GRASS));
            else if (r > 0.9993) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 342));
        }

        void lights(Writer w, int x, int z, int y, boolean open, int s, double rot, long seed) {
            if (open || fm(x, 9) != 2 || fm(z, 9) != 2) return;
            double l = u(seed, x, z * 3L + s, 343);
            w.set(x, y + S - 1, z, l < rot * 1.3 ? DEAD : l < rot * 1.3 + 0.08 ? FLICKER : LAMP);
        }

        void shop(Writer w, int x, int z, int y, int s, int a, int b, int cx, int cz, double rot, long seed) {
            int half = 25;                                                      // 四面都朝走道，每家 12 格寬，深 24
            boolean spine = a == half || b == half, front = a == 0 || b == 0 || a == 49 || b == 49;
            boolean ns = Math.min(b, 49 - b) <= Math.min(a, 49 - a);
            int along = ns ? a : b, unit = fd(along, 12), i = fm(along, 12);
            long key = unit * 11L + s * 131L + (ns ? b < half ? 1 : 2 : a < half ? 3 : 4) * 1009L;
            double kind = u(seed ^ key, cx, cz, 344);
            BlockState side = u(seed, x, z, 345 + s) < rot ? m("moldy_wall") : wallS;
            if (rot > 0.8 && u(seed, fd(x, 4), fd(z, 4) * 5L + s, 349) < 0.35) return;    // 炸開似的破牆
            if (front) {
                BlockState sign = v(new Block[] {Blocks.RED_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.LIME_CONCRETE, Blocks.ORANGE_CONCRETE, Blocks.BLACK_CONCRETE}[ri(seed ^ key, cx, cz, 346, 6)]);
                w.fill(x, y + 7, y + 8, z, i == 0 ? side : sign);
                w.fill(x, y + 9, y + S - 2, z, side);
                if (i == 0) { w.fill(x, y + 1, y + 6, z, side); return; }
                if (kind < 0.35) w.fill(x, y + 1, y + 6, z, m("mall_shutter"));
                else if (i < 4 || i > 8) w.fill(x, y + 1, y + 6, z, v(Blocks.GLASS));
                else if (kind > 0.93) {                                          // 真正的出口：入口玻璃門、樓梯間、辦公室
                    String st = kind > 0.98 ? "wooden" : kind > 0.955 ? "stairwell" : "glass";
                    if (i == 6) { BlockState d = door(st); if (d != null) putDoor(w, x, y + 1, z, d); w.set(x, y + 3, z, SIGN); w.fill(x, y + 4, y + 6, z, side); } else w.fill(x, y + 1, y + 6, z, side);
                }
                return;
            }
            if (spine || i == 0 || a == b || a == 49 - b) { w.fill(x, y + 1, y + S - 2, z, side); return; }
            if (kind < 0.35) return;
            if (i == 6 && fm(ns ? b : a, 9) == 4 && u(seed, x, z, 347) > rot * 0.8) w.set(x, y + S - 1, z, kind > 0.7 ? DEAD : BULB);
            if (kind > 0.55 && kind < 0.93 && (i == 3 || i == 9) && fm(ns ? b : a, 5) > 1) w.fill(x, y + 1, y + 3, z, u(seed, x, z, 348) < 0.06 ? v(Blocks.BARREL) : v(Blocks.BIRCH_PLANKS));   // 空貨架
        }
    }

    /** 34 下水道系統：只有一公尺多高的磚造隧道，兩邊窄窄的走道、中間是黃綠色的水；兩條隧道交會處是連結室。沒有任何燈。 */
    static final class L34 extends Kit {
        static final int C = 56;
        final BlockState brick = m("sewer_brick"), grate = m("sewer_grate");

        L34() { super("level_34"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + C / 2 + 7, F + 1, fd(z, C) * C + C / 2 + 7); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int ox = fm(x, C) - C / 2, oz = fm(z, C) - C / 2, cx = fd(x, C), cz = fd(z, C), ax = Math.abs(ox), az = Math.abs(oz);
            // 隧道彎彎曲曲，在格子邊界對齊
            int bendX = (int) Math.round(Math.sin(ox * Math.PI / 28.0) * 5 * (u(seed, cx, cz, 351) - 0.2)), bendZ = (int) Math.round(Math.sin(oz * Math.PI / 28.0) * 5 * (u(seed, cx, cz, 352) - 0.2));
            int tz = Math.abs(oz - bendX), tx = Math.abs(ox - bendZ), t = Math.min(tz, tx);
            boolean room = ax <= 10 && az <= 10, shell = ax <= 12 && az <= 12;
            if (!shell && t > 5) return;
            w.fill(x, F - 10, F + (shell ? 14 : 7), z, brick);
            if (room) {                                                        // 連結室：水很深
                int c = Math.max(ax, az);
                w.fill(x, F + 1, F + 11 - Math.max(0, c - 6), z, AIR);
                if (c <= 7) w.fill(x, F - 8, F, z, WATER);
                if (c == 9 && ax == 9 && az == 9) w.fill(x, F + 1, F + 8, z, brick);
                if (ox == 0 && oz == 10 || ox == 10 && oz == 0) w.set(x, F + 3, z, brick);
            }
            if (t <= 2 && !(room)) {
                w.fill(x, F + 1, F + (t == 2 ? 2 : 3), z, AIR);                 // 天花板只有 4 英尺上下
                if (t <= 1) { w.fill(x, F - 1, F, z, WATER); }
            } else if (t <= 2) w.fill(x, F + 1, F + 3, z, AIR);
            boolean run = !shell && t == 3;
            if (!run) { if (!shell && t == 2 && u(seed, x, z, 356) < 0.0015) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 357)); return; }
            double r = u(seed, x, z, 353);
            if (r < 0.014) {                                                   // 往上的豎井，頂端是透著光的下水道柵
                boolean lx = tz == 3 && tz <= tx;
                Direction face = lx ? (oz - bendX > 0 ? Direction.NORTH : Direction.SOUTH) : (ox - bendZ > 0 ? Direction.WEST : Direction.EAST);
                for (int y = F + 1; y <= F + 12; y++) w.set(x, y, z, ladder(face));
                w.set(x, F + 13, z, grate);
                w.set(x, F + 14, z, brick);
            } else if (r < 0.0155) { w.set(x, F + 2, z, m("false_window")); }
            else if (r < 0.018) { BlockState d = door("metal"); if (d != null) putDoor(w, x, F + 1, z, d); }
            // 豎井外的磚：每一根梯子背後要有東西貼
            if (t == 3 && r >= 0.018) for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (u(seed, x + d[0], z + d[1], 353) < 0.014) w.fill(x, F + 8, F + 13, z, brick);
        }
    }

    /** 35 一座空蕩蕩的停車場：六層樓、有邊界，被黑暗的深淵包圍。暖色燈光裡夾著微弱的綠燈和藍燈。有些車最好別碰。 */
    static final class L35 extends Kit {
        static final int R = 384, HX = 92, HZ = 62, S = 10, N = 6;
        final BlockState slab = ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE), floor = ModBlocks.st(ModBlocks.CONCRETE_FLOOR);

        L35() { super("level_35"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + R / 2 + 3, F + S * ri(seed, x, z, 361, N) + 1, fd(z, R) * R + R / 2 + 9); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, R) - R / 2, dz = fm(z, R) - R / 2, ax = Math.abs(dx), az = Math.abs(dz), rx = fd(x, R), rz = fd(z, R);
            if (ax > HX || az > HZ) return;
            boolean edge = ax >= HX - 1 || az >= HZ - 1;
            boolean ramp = ax >= 34 && ax <= 42 && az <= 20;
            w.set(x, F - 1, z, slab);
            for (int s = 0; s <= N; s++) {
                int y = F + s * S;
                boolean top = s == N, here = ramp && (dx > 0) == (s % 2 == 0), below = ramp && s > 0 && (dx > 0) == (s % 2 == 1);
                if (!below) w.set(x, y, z, top ? slab : floor);
                if (edge) {                                                     // 停車場的矮牆與通風的開口；四周是深淵
                    w.fill(x, y + 1, y + 2, z, slab);
                    if (!top) { w.set(x, y + 1, z, v(Blocks.WHITE_CONCRETE)); w.set(x, y + 2, z, fm(ax >= HX - 1 ? dz : dx, 16) >= 4 && fm(ax >= HX - 1 ? dz : dx, 16) <= 7 ? m("chevron_sign") : v(Blocks.ORANGE_TERRACOTTA)); }
                    if (!top) { boolean post = fm(dx, 16) < 2 || fm(dz, 16) < 2; w.fill(x, post ? y + 3 : y + 7, y + S - 1, z, slab); }
                    if (!top && az == HZ - 1 && ax < HX - 1 && (fm(dx, 46) == 0)) { w.fill(x, y + 1, y + 6, z, slab); BlockState d = door("stairwell"); if (d != null) { putDoor(w, x, y + 1, z, d); w.set(x, y + 3, z, SIGN); } }
                    else if (!top && az == HZ - 1 && Math.abs(fm(dx + 23, 46) - 23) <= 1) w.fill(x, y + 3, y + 6, z, slab);
                    continue;
                }
                if (here && !top) { int t = dz + 20; w.fill(x, y + 1, y + t / 4, z, slab); if (t % 4 >= 2) w.set(x, y + t / 4 + 1, z, half(Blocks.SMOOTH_STONE_SLAB, false)); continue; }
                if (top) { if (fm(dx, 30) == 0 && fm(dz, 30) == 0) { w.fill(x, y + 1, y + 6, z, v(Blocks.IRON_BARS)); w.set(x, y + 7, z, v(Blocks.OCHRE_FROGLIGHT)); } parked(w, x, y, z, dx, dz, s, rx, rz, seed); continue; }
                if (fm(dx, 16) < 2 && fm(dz, 16) < 2) { w.fill(x, y + 1, y + S - 1, z, slab); w.set(x, y + 2, z, u(seed, x >> 1, z + s, 366) < 0.3 ? m("chevron_sign") : v(Blocks.YELLOW_CONCRETE)); continue; }
                if (fm(dx, 16) == 9 && fm(dz, 16) == 9) {
                    double l = u(seed, x, z * 7L + s, 362);
                    w.set(x, y + S - 1, z, v(l < 0.42 ? Blocks.OCHRE_FROGLIGHT : l < 0.74 ? Blocks.VERDANT_FROGLIGHT : l < 0.88 ? Blocks.SEA_LANTERN : Blocks.SMOOTH_STONE));
                }
                if (!below && fm(dz, 16) == 5 || !below && fm(dz, 16) == 12) { if (fm(dx, 6) == 0) w.set(x, y, z, v(Blocks.WHITE_CONCRETE)); }
                if (!below && (fm(dz, 16) == 4 || fm(dz, 16) == 13) && fm(dx, 6) >= 2 && fm(dx, 6) <= 4) w.set(x, y + 1, z, half(Blocks.POLISHED_BLACKSTONE_SLAB, false));     // 擋輪桿
                else if (!below && u(seed, x, z * 5L + s, 367) < 0.0018) w.set(x, y + 1, z, m("traffic_cone"));
                parked(w, x, y, z, dx, dz, s, rx, rz, seed);
            }
        }

        void parked(Writer w, int x, int y, int z, int dx, int dz, int s, int rx, int rz, long seed) {
            if (Math.abs(dx) > HX - 6 || Math.abs(dz) > HZ - 10 || Math.abs(dx) >= 28 && Math.abs(dx) <= 48 && Math.abs(dz) <= 26) return;
            int i = fd(dx, 16), j = fd(dz, 32), a = fm(dx, 16), b = fm(dz, 32) - 3;
            long k = s * 97L + j * 13L + rz * 7919L;
            double big = u(seed, i + rx * 1009L, k, 363);
            if (big < 0.05 && s < N) { truck(w, x, y + 1, z, a - 5, b, (int) (big / 0.05 * 5)); return; }
            int slot = a < 9 ? 0 : 1, aa = a - (slot == 0 ? 3 : 10);
            if (u(seed, i * 2L + slot + rx * 1009L, k, 364) < 0.22) car(w, x, y + 1, z, aa, b, v(PAINT[ri(seed, i * 2L + slot, k, 365, PAINT.length)]), false, false, seed);
        }

        /** 0 救護車 1 軍用悍馬 2 靈車 3 校車 4 冰淇淋車。車尾（b=9）開著，可以走進去。 */
        void truck(Writer w, int x, int y, int z, int a, int b, int kind) {
            if (a < 0 || a > 4 || b < 0 || b > 9) return;
            Block body = new Block[] {Blocks.WHITE_CONCRETE, Blocks.GREEN_TERRACOTTA, Blocks.BLACK_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.PINK_CONCRETE}[kind];
            boolean side = a == 0 || a == 4;
            w.set(x, y, z, side && (b == 1 || b == 7) ? m("tire") : kind == 1 && !side ? v(Blocks.GREEN_TERRACOTTA) : kind == 2 && !side && b > 2 ? v(Blocks.BLACK_GLAZED_TERRACOTTA) : v(body));
            if (b == 0 && !side) { w.set(x, y + 1, z, v(body)); return; }
            if (b == 0) { w.set(x, y + 1, z, v(Blocks.OCHRE_FROGLIGHT)); return; }
            for (int i = 1; i <= 3; i++) if (side || b == 1) w.set(x, y + i, z, i == 2 && b < 9 ? v(Blocks.BLACK_STAINED_GLASS) : kind == 0 && i == 1 ? v(Blocks.RED_CONCRETE) : v(body));
            w.set(x, y + 4, z, v(body));
            if (kind == 0 && (a == 1 || a == 3) && b == 2) w.set(x, y + 5, z, m("siren"));
            if (kind == 0 && (a == 1 || a == 3) && b == 3) w.set(x, y + 1, z, m("siren"));
            if (kind == 3 && !side && a != 2 && b > 2 && b < 9 && b % 2 == 1) w.set(x, y + 1, z, seat("seat_black", Direction.NORTH));
            if (kind == 4 && a == 2 && b == 3) w.set(x, y + 1, z, v(Blocks.SMOOTH_QUARTZ));
        }
    }

    /** 36 永恆機場：迷宮般的航廈、無限編號的登機門。每個層級都只需要一趟航班。 */
    static final class L36 extends Kit {
        static final int PZ = 132, PX = 336, HALL = 48, H = 22, G = 28;
        final BlockState carpet = m("airport_carpet"), tile = ModBlocks.st(ModBlocks.WAITING_TILE), white = v(Blocks.WHITE_CONCRETE), steel = v(Blocks.LIGHT_GRAY_CONCRETE), roof = ModBlocks.st(ModBlocks.CEILING_TILE), glass = v(Blocks.LIGHT_BLUE_STAINED_GLASS);

        L36() { super("level_36"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, G) * G + 14, F + 1, fd(z, PZ) * PZ + 24); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int oz = fm(z, PZ), ox = fm(x, PX);
            w.set(x, F - 1, z, steel);
            if (oz < HALL) { hall(w, x, z, oz, seed); return; }
            if ((oz == HALL || oz == PZ - 1) && Math.abs(fm(x, G) - G / 2) <= 2) { w.fill(x, F, F + 6, z, white); if (ox < 26) w.set(x, F, z, tile); return; }   // 登機門後面的空橋
            if (ox < 26) { link(w, x, z, ox, oz - HALL, seed); return; }
            // 停機坪：隔著玻璃看得到的飛機
            w.set(x, F - 6, z, steel);
            w.set(x, F - 5, z, ModBlocks.st(ModBlocks.ASPHALT));
            w.set(x, F + H + 1, z, steel);
            if (fm(x, 10) == 5 && fm(z, 10) == 5) w.set(x, F + 10, z, glow(12));
            int c = fd(x, G * 2), a = fm(x, G * 2) - G, b = oz - HALL - 42;
            if (u(seed, c, fd(z, PZ), 371) < 0.6) plane(w, x, z, a, b);
        }

        void plane(Writer w, int x, int z, int a, int b) {
            int cy = F + 1;
            double r = b < -26 ? 3.6 - (-26 - b) * 0.45 : b > 14 ? 3.6 - (b - 14) * 0.16 : 3.6;
            if (b < -33 || b > 32) return;
            for (int dy = -4; dy <= 4; dy++) {
                double d = Math.sqrt(a * a + dy * dy);
                if (d <= r && d > r - 1.3) w.set(x, cy + dy, z, dy == 1 && fm(b, 3) == 0 && b > -24 ? v(Blocks.BLACK_CONCRETE) : dy == -1 ? v(Blocks.LIGHT_BLUE_CONCRETE) : white);
            }
            int aa = Math.abs(a);
            if (aa > 2 && aa <= 24 && b >= -6 + aa / 2 && b <= 4 + aa / 3) { w.set(x, cy - 2, z, steel); if ((aa == 10 || aa == 11) && b < 2) w.fill(x, cy - 4, cy - 3, z, white); }
            if (b > 24 && aa <= 9 && b >= 23 + aa / 2) w.set(x, cy + 1, z, steel);
            if (a == 0 && b > 22) w.fill(x, cy + 2, cy + 2 + (b - 22), z, v(Blocks.BLUE_CONCRETE));
        }

        void hall(Writer w, int x, int z, int b, long seed) {
            int slot = fd(x, G), a = fm(x, G) - G / 2, row = fd(z, PZ);
            boolean lounge = b < 14 || b >= HALL - 14;
            w.set(x, F, z, lounge ? carpet : fm(x, 8) == 0 || fm(b, 8) == 0 ? tile : v(Blocks.SMOOTH_QUARTZ));
            int arch = F + H - (int) (Math.pow((b - HALL / 2.0) / (HALL / 2.0), 2) * 7);
            w.set(x, arch, z, fm(x, 7) == 0 ? steel : fm(x, 7) == 3 && fm(b, 8) == 4 ? LAMP : roof);
            w.set(x, arch + 1, z, steel);
            if (fm(x, 7) == 3 && fm(b, 8) == 4) { w.set(x, F + 8, z, glow(14)); w.set(x, F + 3, z, glow(11)); }
            boolean north = b == 0, south = b == HALL - 1;
            if (north || south) {
                // 登機門：玻璃帷幕中間一扇門，上面是號碼（= 目的地層級）
                w.fill(x, F + 1, arch - 1, z, fm(x, 4) == 0 ? steel : glass);
                if (Math.abs(a) <= 4) {
                    w.fill(x, F + 1, F + 6, z, white);
                    long k = row * 2L + (north ? 0 : 1);
                    double r = u(seed, slot, k, 372);
                    int num = r < 0.45 ? ri(seed, slot, k, 373, 51) : ri(seed, slot, k, 374, 1000);
                    if (num == 36) num = 11;
                    BlockState n = digit(num, right(north ? Direction.SOUTH : Direction.NORTH, a, 0));
                    if (a == 0) putDoor(w, x, F + 1, z, ModBlocks.st(ModBlocks.GLASS_DOOR));
                    if (n != null) w.set(x, F + 3, z, n);
                    if (Math.abs(a) >= 2 && Math.abs(a) <= 4) w.fill(x, F + 3, F + 5, z, m("departure_board"));
                    if (Math.abs(a) <= 1) w.set(x, F + 5, z, m("plane_sign"));
                }
                return;
            }
            int e = Math.min(b, HALL - 1 - b);
            if (lounge && Math.abs(a) >= 5 && Math.abs(a) <= 12 && fm(e, 4) != 0 && fm(e, 4) != 3 && e >= 3 && e <= 12) { w.set(x, F + 1, z, seat("seat_black", fm(e, 4) == 1 ? (b < 24 ? Direction.NORTH : Direction.SOUTH) : (b < 24 ? Direction.SOUTH : Direction.NORTH))); return; }
            if (lounge && a == 3 && e == 3) { w.set(x, F + 1, z, white); w.set(x, F + 2, z, v(Blocks.IRON_TRAPDOOR)); return; }
            // 每隔一段是報到櫃檯：一長排灰色櫃子，上面吊著紫色的螢幕
            if (fm(fd(x, 168), 2) == 1) {
                if (b == 24 && fm(x, 7) < 5) w.set(x, F + 1, z, steel);
                if (b == 24 && fm(x, 7) == 2) { w.fill(x, F + 5, F + 6, z, v(Blocks.PURPLE_STAINED_GLASS)); w.set(x, F + 7, z, white); }
                if (b == 24 && fm(x, 7) != 2) w.set(x, F + 7, z, white);
                if (b == 26 && fm(x, 7) == 2) w.set(x, F + 1, z, seat("seat_black", Direction.NORTH));
                return;
            }
            // 中央：電動步道、航班資訊板、小店
            if ((b == 20 || b == 27) ) { w.set(x, F, z, ModBlocks.st(ModBlocks.METAL_GRATING)); }
            if ((b == 18 || b == 22 || b == 25 || b == 29) && fm(x, 56) > 8) w.set(x, F + 1, z, v(Blocks.GLASS_PANE));
            if (b == 24 && fm(x, 56) >= 24 && fm(x, 56) <= 32) { w.fill(x, F + 7, F + 10, z, m("departure_board")); if (fm(x, 56) == 24 || fm(x, 56) == 32) w.fill(x, F + 11, arch - 1, z, v(Blocks.IRON_BARS)); }
            if (lounge && u(seed, x, z, 375) < 0.0012) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 376));
        }

        /** 航廈之間的連通道：商店街。 */
        void link(Writer w, int x, int z, int a, int b, long seed) {
            int len = PZ - HALL;
            w.set(x, F, z, tile);
            w.set(x, F + 13, z, fm(z, 6) == 3 && fm(a, 6) == 4 ? LAMP : roof);
            w.set(x, F + 14, z, steel);
            if (a == 0 || a == 25) { w.fill(x, F + 1, F + 12, z, white); if (fm(b, 14) > 9) w.fill(x, F + 3, F + 6, z, m("plane_sign")); return; }
            if (a > 5 && a < 20 || b < 3 || b > len - 4) return;
            boolean front = a == 5 || a == 20;
            if (fm(b, 14) == 0) w.fill(x, F + 1, F + 12, z, white);
            else if (front) { w.fill(x, F + 6, F + 12, z, white); if (fm(b, 14) > 9 || fm(b, 14) < 4) w.fill(x, F + 1, F + 5, z, u(seed, a, fd(z, 14), 377) < 0.5 ? m("mall_shutter") : v(Blocks.GLASS)); }
            else if (fm(b, 14) == 13 && u(seed, x, z, 378) < 0.7) w.fill(x, F + 1, F + 3, z, u(seed, x, z, 379) < 0.1 ? v(Blocks.BARREL) : v(Blocks.BIRCH_PLANKS));
        }
    }

    /** 38 多疊交點：Level 0～37 互相重疊的地方。每一小塊都是別的層的一角，混亂地拼在一起。 */
    static final class L38 extends Kit {
        static final int C = 44;
        final Layout[] parts = {new Level0Layout(), new Level1Layout(), new Level2Layout(), new Level3Layout(), new Level4Layout(), new Level5Layout(), new Level6Layout(), new Level8Layout(), new Level13Layout(), new Level15Layout(),
                new Level17Layout(), new Level18Layout(), new Level19Layout(), new Level20Layout(), new Twenties.L21(), new Twenties.L22(), new Twenties.L25(), new Twenties.L27(), new Thirties.L31(), new Thirties.L33(), new Thirties.L36(), new Level37Layout()};

        L38() { super("level_38"); }

        @Override public BlockPos spawn(int x, int z, long seed) {
            for (int i = 0; i < C * 2; i++) if (fm(x + i + (int) ((nn(seed, x + i, z, 30, 381) - 0.5) * 26), C) == 2) return at(x + i, F + 1, z);
            return null;
        }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int qx = x + (int) ((nn(seed, x, z, 30, 381) - 0.5) * 26), qz = z + (int) ((nn(seed, x, z, 30, 383) - 0.5) * 26);
            int cx = fd(qx, C), cz = fd(qz, C), ox = fm(qx, C), oz = fm(qz, C), top = F + 24;
            Layout p = parts[ri(seed, cx, cz, 385, parts.length)];
            int[] high = {F};
            Writer cut = new Writer((bx, y, bz, st) -> {
                if (y > top || y < F - 12) return;
                if (st.getBlock() instanceof dev.backrooms.block.ExitDoorBlock || st.getBlock() instanceof dev.backrooms.block.NoclipBlock) st = ModBlocks.st(ModBlocks.BULKHEAD_STEEL);
                w.set(bx, y, bz, st);
            }, 0, 256);
            p.column(cut, x, z, seed ^ cx * 31L ^ cz);
            w.fill(x, F - 13, F - 12, z, BLACK);
            w.fill(x, top, top + 1, z, BLACK);
            // 交界處：各層互相折疊，留下走得過去的縫
            if (ox < 4 || oz < 4) { w.fill(x, F + 1, F + 7, z, AIR); w.set(x, F, z, u(seed, x, z, 386) < 0.5 ? ModBlocks.st(ModBlocks.DAMP_CARPET) : ModBlocks.st(ModBlocks.CONCRETE_FLOOR)); if (fm(x, 13) == 1 && fm(z, 13) == 1) w.set(x, F + 8, z, FLICKER); }
        }
    }

    /** 39 魔法森林：永恆黃昏下的橡樹林與蜿蜒泥路；遠處邊界寒冷、樹木光禿、會下雪。 */
    static final class L39 extends Kit {
        static final int R = 1600;

        L39() { super("level_39"); }

        static int top(long seed, int x, int z) { return F + 4 + (int) (nn(seed, x, z, 52, 391) * (Math.hypot(fm(x, R) - R / 2.0, fm(z, R) - R / 2.0) > 620 ? 4 : 15)); }

        static double path(long seed, int x, int z) { return Math.abs(n(seed, x + (int) (nn(seed, x, z, 20, 396) * 14), z, 64, 393) - 0.5) + 0.0; }

        @Override public BlockPos spawn(int x, int z, long seed) {
            int px = fd(x, R) * R + R / 2 + fm(x, 300) - 150, pz = fd(z, R) * R + R / 2 + fm(z, 300) - 150;
            for (int i = 0; i < 80; i++) if (path(seed, px + i, pz) < 0.02) return at(px + i, top(seed, px + i, pz) + 1, pz);
            return at(px, top(seed, px, pz) + 1, pz);
        }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int y = top(seed, x, z), dx = fm(x, R) - R / 2, dz = fm(z, R) - R / 2;
            double d = Math.sqrt(dx * dx + dz * dz), p = path(seed, x, z);
            boolean border = d > 620;
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y - 4, z, STONE);
            w.fill(x, y - 3, y - 1, z, DIRT);
            boolean way = p < 0.022;
            w.set(x, y, z, way ? (u(seed, x, z, 397) < 0.55 ? v(Blocks.GRAVEL) : v(Blocks.COARSE_DIRT)) : border && nn(seed, x, z, 40, 398) > 0.6 ? v(Blocks.SNOW_BLOCK) : u(seed, x, z, 399) < 0.12 ? v(Blocks.PODZOL) : GRASS);
            if (way) { int cx = fd(x, 40), cz = fd(z, 40); if (u(seed, cx, cz, 400) < 0.12 && fm(x, 40) >= 18 && fm(x, 40) <= 21 && fm(z, 40) >= 18 && fm(z, 40) <= 21) w.set(x, y, z, v(Blocks.OAK_PLANKS)); return; }
            // 小屋與水坑
            int hx = fd(x, 150), hz = fd(z, 150), a = fm(x, 150) - 70, b = fm(z, 150) - 70;
            if (u(seed, hx, hz, 401) < 0.6 && a >= 0 && a <= 8 && b >= 0 && b <= 7) { cabin(w, x, z, a, b, y, top(seed, hx * 150 + 74, hz * 150 + 73), seed); return; }
            int px = fd(x, 60), pz = fd(z, 60);
            double pd = Math.sqrt(Math.pow(fm(x, 60) - 30, 2) + Math.pow(fm(z, 60) - 14, 2));
            if (u(seed, px, pz, 402) < 0.3 && pd < 4) { int py = top(seed, px * 60 + 30, pz * 60 + 14) - 1; if (py < y) { w.fill(x, py + 1, y, z, pd < 3 ? AIR : v(Blocks.MOSS_BLOCK)); if (pd < 3) { w.set(x, py, z, WATER); w.set(x, py - 1, z, v(Blocks.GRAVEL)); } } else if (pd < 3) { w.set(x, y, z, WATER); w.set(x, y - 1, z, v(Blocks.GRAVEL)); } return; }
            Outdoor2.Ground g = (tx, tz) -> path(seed, tx, tz) < 0.04 ? -60 : top(seed, tx, tz);     // 路上不長樹
            if (p > 0.03 && Outdoor2.tree(w, x, z, y, border ? 34 : 7, 13, border ? 0.4 : n(seed, x, z, 60, 408) < 0.36 ? 0.1 : 0.85, Blocks.OAK_LOG, border ? AIR : leaf(Blocks.OAK_LEAVES), seed, 403, g)) return;
            double r = u(seed, x, z, 407);
            if (r < 0.2) w.set(x, y + 1, z, v(r < 0.02 ? Blocks.BROWN_MUSHROOM : r < 0.06 ? Blocks.FERN : Blocks.SHORT_GRASS));
        }

        void cabin(Writer w, int x, int z, int a, int b, int y, int base, long seed) {
            boolean e = a == 0 || a == 8 || b == 0 || b == 7;
            w.fill(x, Math.min(y, base), base, z, v(Blocks.COBBLESTONE));
            w.fill(x, base + 1, base + 12, z, AIR);
            int roof = base + 5 + Math.min(b, 7 - b);
            w.set(x, roof, z, v(Blocks.DARK_OAK_PLANKS));
            if (e) { w.fill(x, base + 1, roof - 1, z, v(Blocks.SPRUCE_LOG)); if (b == 7 && a == 4) { BlockState d = door("wooden"); if (d != null) putDoor(w, x, base + 1, z, d); } if (b == 0 && a == 4) w.set(x, base + 2, z, v(Blocks.YELLOW_STAINED_GLASS)); }
        }
    }

    /** 40 搖滾披薩！：八〇年代的太空主題披薩遊戲廳。星球圖案地毯、霓虹、街機、表演廳、儲藏室與員工區。 */
    static final class L40 extends Kit {
        static final int C = 40, H = 13;
        final BlockState carpet = m("arcade_carpet"), black = ModBlocks.st(ModBlocks.BLACK_PLASTER), blue = v(Blocks.BLUE_TERRACOTTA), check = v(Blocks.WHITE_CONCRETE);
        final BlockState[] neon = {ModBlocks.st(ModBlocks.NEON_PINK), ModBlocks.st(ModBlocks.NEON_CYAN), ModBlocks.st(ModBlocks.NEON_GREEN), ModBlocks.st(ModBlocks.NEON_ORANGE)};
        static final String[] DOORS = {"glass", "glass", "white", "stairwell", "rusty"};

        L40() { super("level_40"); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int ox = fm(x, C), oz = fm(z, C), cx = fd(x, C), cz = fd(z, C);
            double k = u(seed, cx, cz, 411);
            boolean dining = k < 0.3, show = k >= 0.3 && k < 0.42, store = k >= 0.42 && k < 0.5;
            w.set(x, F - 1, z, black);
            w.set(x, F, z, dining ? (fm(x + z, 2) == 0 ? check : v(Blocks.RED_CONCRETE)) : store ? ModBlocks.st(ModBlocks.CONCRETE_FLOOR) : carpet);
            w.set(x, F + H, z, u(seed, x, z, 412) < 0.012 ? v(Blocks.SEA_LANTERN) : black);     // 天花板的星星
            w.set(x, F + H + 1, z, black);
            if (wall(x, z, C, 2, 9, 0.85, seed, 413)) {
                w.fill(x, F + 1, F + H - 1, z, blue);
                w.set(x, F + 8, z, neon[ri(seed, cx, cz, 415, 4)]);
                boolean onZ = oz == 1 || oz == 0, corner = ox < 2 && oz < 2;
                int along = onZ ? ox : oz;
                if (!corner && along == 8 && u(seed, x * 1L, z * 1L, 416) < 0.5) {
                    BlockState d = door(DOORS[ri(seed, cx * 3L + (onZ ? 1 : 0), cz, 417, DOORS.length)]);
                    if (d != null) { putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, SIGN); }
                }
                return;
            }
            if (ox < 2 || oz < 2) { w.fill(x, F + 7, F + H - 1, z, blue); return; }
            if (fm(x, 9) == 4 && fm(z, 9) == 4) { w.set(x, F + H - 1, z, store ? BULB : neon[ri(seed, x, z, 418, 4)]); w.set(x, F + 6, z, glow(dining ? 11 : 8)); }
            double r = u(seed, x, z, 419);
            if (dining) {
                int a = fm(ox, 6), b = fm(oz, 6);
                if ((a == 2 || a == 3) && b == 3) w.set(x, F + 1, z, m("table_white")); else if ((a == 2 || a == 3) && (b == 2 || b == 4)) w.set(x, F + 1, z, seat("seat_red", b == 2 ? Direction.SOUTH : Direction.NORTH));
            } else if (show) {
                if (oz > 28 && ox > 5 && ox < 36) { w.set(x, F + 1, z, v(Blocks.DARK_OAK_PLANKS)); if (oz == 37) w.fill(x, F + 2, F + 9, z, v(Blocks.RED_WOOL)); }
                else if (oz > 6 && oz < 25 && fm(oz, 3) == 0 && fm(ox, 12) > 2) w.set(x, F + 1, z, seat("seat_red", Direction.SOUTH));
            } else if (store) {
                if (fm(oz, 7) > 4 && ox > 4 && ox < 36) w.fill(x, F + 1, F + 1 + ri(seed, x, z, 420, 4), z, r < 0.8 ? v(Blocks.BARREL) : v(Blocks.BROWN_WOOL));
                else if (r < 0.004) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 421));
            } else {
                int row = fm(oz - 5, 8);
                if (ox > 5 && ox < 36 && oz > 4 && oz < 36 && row < 2 && fm(ox, 12) > 2) {
                    String c = r < 0.02 ? "arcade_vine" : r < 0.045 ? "arcade_zoo" : r < 0.07 ? "arcade_blue" : r < 0.5 ? "arcade_red" : "arcade_yellow";
                    arcade(w, x, F + 1, z, c, row == 0 ? Direction.NORTH : Direction.SOUTH, u(seed, x, z, 422) < 0.8);
                } else if (r > 0.9985) w.set(x, F + 1, z, v(Blocks.COMPOSTER));    // 垃圾桶
                else if (fm(ox, 13) == 1 && oz == 3) { w.fill(x, F + 1, F + 2, z, u(seed, x, z, 423) < 0.5 ? v(Blocks.RED_CONCRETE) : v(Blocks.LIME_CONCRETE)); }    // 販賣機
            }
        }
    }

    private Thirties() {}
}
