package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 41–50 的地形。 */
final class Forties {

    /** 41 焦油湖：灰霧下無邊的焦油，黑沙小島、破碼頭、半沉的桅杆與屋頂；少數獨特的殘骸是出口。 */
    static final class L41 extends Kit {
        static final int C = 84, D = 420;
        final BlockState tar = m("tar"), sand = m("black_sand"), wood = v(Blocks.DARK_OAK_PLANKS), rust = m("corrugated_rust"), white = v(Blocks.WHITE_CONCRETE), hull = m("ship_hull");

        L41() { super("level_41"); }

        static double[] isle(long seed, int cx, int cz) { return new double[] {cx * C + 30 + 24 * u(seed, cx, cz, 501), cz * C + 30 + 24 * u(seed, cx, cz, 502), 9 + 13 * u(seed, cx, cz, 503)}; }

        @Override public BlockPos spawn(int x, int z, long seed) { double[] i = isle(seed, fd(x, C), fd(z, C)); int px = (int) i[0], pz = (int) i[1]; return at(px, height(seed, px, pz) + 1, pz); }

        static int height(long seed, int x, int z) {
            double best = -9;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                double[] s = isle(seed, fd(x, C) + i, fd(z, C) + j);
                double d = Math.sqrt(Math.pow(x - s[0], 2) + Math.pow(z - s[1], 2)) + (nn(seed, x, z, 12, 504) - 0.5) * 8;
                best = Math.max(best, (s[2] - d) * 0.35);
            }
            return F + (int) Math.floor(Math.min(3, best));
        }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int y = Math.max(F - 5, height(seed, x, z));
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y, z, sand);
            if (y < F) w.fill(x, y + 1, F, z, tar);
            int cx = fd(x, D), cz = fd(z, D), a = fm(x, D) - D / 2, b = fm(z, D) - D / 2;
            if (Math.abs(a) <= 34 && Math.abs(b) <= 20) { wreck(w, x, z, a, b, ri(seed, cx, cz, 505, 4), seed); return; }
            // 棧道：每座島往東接一段，走在焦油上面
            int ix = fd(x, C), iz = fd(z, C);
            for (int k = -1; k <= 0; k++) {
                double[] p = isle(seed, ix + k, iz), q = isle(seed, ix + k + 1, iz);
                if (x < p[0] || x > q[0]) continue;
                double t = (x - p[0]) / (q[0] - p[0]), zc = p[1] + (q[1] - p[1]) * t;
                if (Math.abs(z - zc) <= 1.6 && y <= F) { if (u(seed, x, z, 506) > 0.08) w.set(x, F + 1, z, wood); if (Math.abs(z - zc) > 0.9 && fm(x, 7) == 0) w.fill(x, F - 5, F + 2, z, v(Blocks.DARK_OAK_LOG)); return; }
            }
            for (int k = -1; k <= 0; k++) {
                double[] p = isle(seed, ix, iz + k), q = isle(seed, ix, iz + k + 1);
                if (z < p[1] || z > q[1] || u(seed, ix, iz + k, 507) < 0.4) continue;
                double t = (z - p[1]) / (q[1] - p[1]), xc = p[0] + (q[0] - p[0]) * t;
                if (Math.abs(x - xc) <= 1.6 && y <= F) { if (u(seed, x, z, 506) > 0.08) w.set(x, F + 1, z, wood); return; }
            }
            if (y < F) {                                                        // 沉在湖裡的桿子與屋頂
                int hx = fd(x, 26), hz = fd(z, 26), oa = fm(x, 26) - 9, ob = fm(z, 26) - 9;
                double r = u(seed, hx, hz, 508);
                if (r < 0.07 && oa >= 0 && oa <= 8 && ob >= 0 && ob <= 6) w.fill(x, F, F + 1 + Math.min(ob, 6 - ob), z, r < 0.04 ? rust : v(Blocks.BRICKS));
                else if (r > 0.72 && oa == 3 && ob == 3) w.fill(x, F, F + 4 + ri(seed, x, z, 509, 9), z, r < 0.86 ? v(Blocks.DARK_OAK_LOG) : v(Blocks.IRON_BARS));
            } else if (u(seed, x, z, 510) < 0.0015) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 511));
        }

        void wreck(Writer w, int x, int z, int a, int b, int kind, long seed) {
            w.fill(x, F - 5, F, z, Math.abs(b) <= 18 && Math.abs(a) <= 32 && (Math.abs(b) >= 14 || Math.abs(a) >= 28) ? sand : sand);
            int ab = Math.abs(b), aa = Math.abs(a);
            if (kind == 0) {                                                    // 海軍軍艦：只有艦橋露出來
                BlockState grey = v(Blocks.GRAY_CONCRETE);
                if (aa <= 30 && ab <= 7 - Math.max(0, aa - 20) / 2) { w.fill(x, F + 1, F + 3, z, grey); }
                if (aa <= 9 && ab <= 5) for (int y = F + 4; y <= F + 16; y++) if (aa == 9 || ab == 5 || y == F + 10 || y == F + 16) w.set(x, y, z, (y == F + 13 || y == F + 14) ? v(Blocks.BLACK_STAINED_GLASS) : grey);
                if (a == 0 && b == 8) { for (int y = F + 1; y <= F + 10; y++) w.set(x, y, z, ladder(Direction.SOUTH)); }
                if (a == 0 && ab <= 7 && b > 5) w.fill(x, F + 1, F + 10, z, grey);
                if (a == 0 && b == 5) { w.fill(x, F + 11, F + 12, z, AIR); w.fill(x, F + 1, F + 10, z, grey); }
                if (a == 9 && b == 0) { BlockState d = door("glass"); if (d != null) putDoor(w, x, F + 11, z, d); w.set(x, F + 13, z, SIGN); }
                if (aa <= 1 && ab <= 1) w.fill(x, F + 17, F + 28, z, aa + ab == 0 ? grey : AIR);
            } else if (kind == 1) {                                             // 倒置的太空梭
                double r = a < -10 ? 6 - (-10 - a) * 0.3 : 6;
                if (a >= -28 && a <= 14) for (int dy = 0; dy <= 9; dy++) { double q = Math.sqrt(b * b + (dy - 3) * (dy - 3)); if (q <= r && q > r - 1.4) w.set(x, F + dy, z, dy > 5 ? BLACK : white); }
                if (a >= 0 && a <= 14 && ab > 5 && ab <= 5 + a) w.set(x, F + 5, z, BLACK);
                if (a == 14 && ab <= 5) { w.fill(x, F + 1, F + 8, z, v(Blocks.GRAY_CONCRETE)); if (ab == 3) w.fill(x, F + 1, F + 2, z, AIR); if (b == 0) { BlockState d = door("vent"); if (d != null) putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, SIGN); } }
            } else if (kind == 2) {                                             // 石頭底座上的穀倉門
                if (aa <= 5 && ab <= 4) w.fill(x, F + 1, F + 2, z, v(Blocks.STONE_BRICKS));
                if (aa <= 6 && ab <= 5 && (aa == 6 || ab == 5)) w.set(x, F + 1, z, half(Blocks.STONE_BRICK_SLAB, false));
                if (aa <= 5 && ab <= 4 && (aa == 5 || ab == 4)) w.set(x, F + 2, z, half(Blocks.STONE_BRICK_SLAB, false));
                if (b == 0 && aa <= 3) { w.fill(x, F + 3, F + 7, z, v(Blocks.RED_TERRACOTTA)); if (aa == 3 || aa == 0) w.set(x, F + 7, z, white); if (a == 0) { BlockState d = door("wooden"); if (d != null) putDoor(w, x, F + 3, z, d); } }
            } else {                                                            // 被淹沒的燈塔
                double d = Math.sqrt(a * a + b * b);
                if (d <= 5.4) {
                    boolean shell = d > 4.2;
                    for (int y = F + 1; y <= F + 22; y++) if (shell) w.set(x, y, z, fm(y / 4, 2) == 0 ? white : v(Blocks.RED_CONCRETE));
                    if (b >= 4 && aa <= 1) w.fill(x, F + 1, F + 3, z, AIR);
                    w.set(x, F + 18, z, white);
                    if (shell) w.fill(x, F + 19, F + 21, z, v(Blocks.GLASS));
                    if (a == -4 && b == 0) w.fill(x, F + 1, F + 18, z, white);
                    if (a == -3 && b == 0) for (int y = F + 1; y <= F + 18; y++) w.set(x, y, z, ladder(Direction.EAST));
                    if (a == 0 && b == 0) { w.set(x, F + 19, z, v(Blocks.IRON_BLOCK)); w.set(x, F + 20, z, v(Blocks.BEACON)); }
                }
            }
        }
    }

    /** 42 枯草平原：暗紫色的天，向著遠方白光傾斜飄浮的石柱與電塔、玄武岩尖塔、深淵、泛著虹彩的黑海。 */
    static final class L42 extends Kit {
        final BlockState sea = m("iris_black"), bas = v(Blocks.BASALT), smooth = v(Blocks.SMOOTH_BASALT);

        L42() { super("level_42"); }

        static double low(long seed, int x, int z) { return nn(seed, x, z, 170, 521); }

        static int top(long seed, int x, int z) { double l = low(seed, x, z); return F + 8 + (int) (nn(seed, x, z, 44, 523) * 9 - Math.max(0, 0.36 - l) * 120); }

        @Override public BlockPos spawn(int x, int z, long seed) {
            for (int i = 0; i < 60; i++) { int px = x + i * 16; if (low(seed, px, z) > 0.4 && rift(seed, px, z) > 0.04) return at(px, top(seed, px, z) + 1, z); }
            return null;
        }

        static double rift(long seed, int x, int z) { return low(seed, x, z) < 0.42 ? 1 : Math.abs(nn(seed, x, z, 120, 525) - 0.5) + Math.max(0, 0.62 - n(seed, x, z, 200, 527)); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int y = Math.max(F - 8, top(seed, x, z));
            w.set(x, 0, z, BEDROCK);
            double r = rift(seed, x, z);
            if (r < 0.022) { w.fill(x, 1, 3, z, BLACK); return; }                 // 深淵
            w.fill(x, 1, y - 2, z, r < 0.05 ? bas : STONE);
            w.set(x, y - 1, z, DIRT);
            w.set(x, y, z, y <= F + 1 ? bas : u(seed, x, z, 528) < 0.3 ? v(Blocks.COARSE_DIRT) : GRASS);
            if (y < F) { w.set(x, F, z, sea); if (y < F - 1) w.fill(x, y + 1, F - 1, z, WATER); return; }
            // 玄武岩尖塔
            int cx = fd(x, 70), cz = fd(z, 70);
            double d = Math.sqrt(Math.pow(fm(x, 70) - 20 - 30 * u(seed, cx, cz, 529), 2) + Math.pow(fm(z, 70) - 20 - 30 * u(seed, cx, cz, 530), 2));
            if (u(seed, cx, cz, 531) < 0.4 && d < 6) { int hh = (int) ((6 - d) * (6 + 8 * u(seed, cx, cz, 532)) + u(seed, x, z, 533) * 5); w.fill(x, y + 1, y + hh, z, u(seed, x, z, 534) < 0.5 ? bas : smooth); return; }
            if (u(seed, x, z, 535) < 0.45) w.set(x, y + 1, z, v(u(seed, x, z, 536) < 0.12 ? Blocks.DEAD_BUSH : Blocks.SHORT_GRASS));
            else if (u(seed, x, z, 535) > 0.9996) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 537));
            // 飄浮的石柱與電塔：全都往 +x（白光）傾斜
            int px = fd(x, 58), pz = fd(z, 58);
            for (int i = -1; i <= 0; i++) {
                int qx = px + i;
                double k = u(seed, qx, pz, 538);
                if (k > 0.55) continue;
                int bx = qx * 58 + 12 + ri(seed, qx, pz, 539, 24), bz = pz * 58 + 14 + ri(seed, qx, pz, 540, 28), y0 = y > F + 24 ? 90 : 62 + ri(seed, qx, pz, 541, 26), len = 26 + ri(seed, qx, pz, 542, 26);
                int dz = z - bz, wd = k < 0.38 ? 2 : 3;
                if (Math.abs(dz) > wd) continue;
                for (int t = 0; t < len; t++) {
                    int off = x - bx - t * 2 / 3;
                    if (Math.abs(off) > wd) continue;
                    if (k < 0.38) { if (Math.abs(off) + Math.abs(dz) < 4) w.set(x, y0 + t, z, t < 2 || t > len - 3 ? v(Blocks.CHISELED_STONE_BRICKS) : v(Blocks.STONE_BRICKS)); }
                    else if (Math.abs(off) == wd && Math.abs(dz) == wd || t % 6 == 0 && (Math.abs(off) == wd || Math.abs(dz) == wd)) w.set(x, y0 + t, z, v(Blocks.IRON_BARS));
                }
            }
        }
    }

    /** 43 廢棄的水上主題公園：巨大玻璃穹頂的主樓（水族館、美食廣場、街機）、磚造的橘光員工走廊、戶外的滑水道與停擺的設施。 */
    static final class L43 extends Kit {
        static final int R = 512, RAD = 74;
        final BlockState brick = v(Blocks.BRICKS), tile = ModBlocks.st(ModBlocks.WAITING_TILE), white = v(Blocks.WHITE_CONCRETE), glass = v(Blocks.LIGHT_BLUE_STAINED_GLASS), orange = v(Blocks.OCHRE_FROGLIGHT);

        L43() { super("level_43"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + R / 2 - RAD - 14, F + 1, fd(z, R) * R + R / 2 + 2); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, R) - R / 2, b = fm(z, R) - R / 2;
            double d = Math.sqrt(a * a + b * b);
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, F - 13, z, STONE);
            if (d < RAD + 1) { dome(w, x, z, a, b, d, seed); return; }
            w.fill(x, F - 12, F - 1, z, DIRT);
            boolean path = d < RAD + 10 || fm(a, 64) < 5 || fm(b, 64) < 5;
            w.set(x, F, z, path ? (u(seed, x, z, 551) < 0.2 ? GRASS : ModBlocks.st(ModBlocks.CONCRETE_FLOOR)) : GRASS);
            if (path) { if (fm(a, 64) == 0 && fm(b, 32) == 16) { w.fill(x, F + 1, F + 5, z, v(Blocks.IRON_BARS)); w.set(x, F + 6, z, v(Blocks.SMOOTH_STONE)); } return; }
            int cx = fd(a, 64), cz = fd(b, 64), i = fm(a, 64) - 34, j = fm(b, 64) - 34;
            double k = u(seed, cx + fd(x, R) * 64L, cz + fd(z, R) * 64L, 552), q = Math.sqrt(i * i + j * j);
            if (k < 0.22) slide(w, x, z, i, j, q);
            else if (k < 0.38) wheel(w, x, z, i, j);
            else if (k < 0.5) carousel(w, x, z, i, j, q);
            else if (k < 0.58) ship(w, x, z, i, j, q, seed);
            else {                                                              // 灌木叢
                double r = nn(seed, x, z, 9, 553);
                if (r > 0.6) w.fill(x, F + 1, F + 1 + (int) ((r - 0.6) * 12), z, leaf(Blocks.OAK_LEAVES));
                else if (u(seed, x, z, 554) < 0.4) w.set(x, F + 1, z, v(Blocks.SHORT_GRASS));
                Outdoor2.tree(w, x, z, F, 13, 9, 0.4, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 555, (tx, tz) -> F);
            }
        }

        void slide(Writer w, int x, int z, int i, int j, double q) {
            if (q < 26 && q > 17) { w.set(x, F - 2, z, white); w.fill(x, F - 1, F, z, WATER); }
            else if (q < 28 && q >= 26) w.set(x, F, z, white);
            if (Math.abs(i) <= 2 && Math.abs(j) <= 2) { w.set(x, F + 28, z, white); if (Math.abs(i) == 2 && Math.abs(j) == 2) w.fill(x, F + 1, F + 32, z, v(Blocks.LIGHT_BLUE_CONCRETE)); if (j == 0 && i == 0) w.fill(x, F + 1, F + 28, z, white); if (j == 1 && i == 0) for (int y = F + 1; y <= F + 28; y++) w.set(x, y, z, ladder(Direction.SOUTH)); return; }
            if (q < 6 || q > 13) return;                                        // 螺旋滑水道
            double t = (Math.atan2(j, i) + Math.PI) / (2 * Math.PI);
            for (int lap = 0; lap < 3; lap++) { int y = F + 28 - (int) ((t + lap) * 9); if (y <= F) continue; w.set(x, y, z, v(q > 11.6 || q < 7.4 ? Blocks.YELLOW_CONCRETE : Blocks.ORANGE_CONCRETE)); if (q > 11.6 || q < 7.4) w.set(x, y + 1, z, v(Blocks.YELLOW_CONCRETE)); }
        }

        void wheel(Writer w, int x, int z, int i, int j) {
            if (Math.abs(i) <= 24 && Math.abs(j) <= 2) for (int y = F + 1; y <= F + 48; y++) {
                double q = Math.sqrt(i * i + Math.pow(y - F - 25, 2));
                double g = Math.atan2(y - F - 25, i) * 8 / Math.PI;
                if (Math.abs(j) == 1 && Math.abs(q - 22) < 0.8) w.set(x, y, z, v(Blocks.RED_CONCRETE));
                else if (j == 0 && q < 21 && Math.abs(g - Math.round(g)) * q < 1.3 && Math.round(g) % 2 == 0) w.set(x, y, z, v(Blocks.IRON_BARS));
                else if (q < 1.5) w.set(x, y, z, v(Blocks.IRON_BLOCK));
            }
            if (Math.abs(j) == 2 && Math.abs(i) <= 14) w.set(x, F + 25 - Math.min(24, Math.abs(i) * 25 / 14), z, white);
            if (Math.abs(i) <= 4 && Math.abs(j) <= 4) w.set(x, F, z, v(Blocks.PURPLE_CONCRETE));     // 踏上設施 → Level 58
        }

        void carousel(Writer w, int x, int z, int i, int j, double q) {
            if (q > 14) return;
            w.set(x, F, z, v(Blocks.PURPLE_CONCRETE));
            w.set(x, F + 8 + (int) ((14 - q) / 3), z, v(fm((int) (Math.atan2(j, i) * 5 + 40), 2) == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL));
            if (q < 2) w.fill(x, F + 1, F + 8, z, v(Blocks.GOLD_BLOCK));
            else if (Math.abs(q - 9) < 0.6 && fm(i * 3 + j, 5) == 0) { w.fill(x, F + 1, F + 8, z, v(Blocks.LIGHTNING_ROD)); w.set(x, F + 2, z, v(Blocks.QUARTZ_BLOCK)); }
        }

        void ship(Writer w, int x, int z, int i, int j, double q, long seed) {
            if (q < 28) { w.set(x, F - 6, z, v(Blocks.SAND)); w.fill(x, F - 5, F, z, WATER); }
            int half = 6 - Math.max(0, Math.abs(i) - 9) / 2;
            if (Math.abs(i) <= 19 && Math.abs(j) <= half) { boolean e = Math.abs(j) == half || Math.abs(i) == 19; w.fill(x, F - 2, F + (e ? 4 : 2), z, m("ship_hull")); if (i == 2 && j == 0) w.fill(x, F + 3, F + 20, z, v(Blocks.SPRUCE_LOG)); if (Math.abs(i - 2) <= 7 && j == 1) w.fill(x, F + 8, F + 18, z, v(Blocks.WHITE_WOOL)); }
        }

        void dome(Writer w, int x, int z, int a, int b, double d, long seed) {
            int roof = F + 12 + (int) (Math.sqrt(Math.max(0, (RAD + 1) * (RAD + 1) - d * d)) * 0.62);
            int next = F + 12 + (int) (Math.sqrt(Math.max(0, (RAD + 1) * (RAD + 1) - (d + 1.2) * (d + 1.2))) * 0.62);
            boolean rib = fm(a, 12) == 0 || fm(b, 12) == 0;
            w.fill(x, Math.min(next, roof), roof, z, rib ? white : glass);
            if (d >= RAD) { boolean gate = Math.abs(b) <= 4 || Math.abs(a) <= 4; w.fill(x, gate ? F + 7 : F + 1, F + 13, z, rib ? white : glass); }
            w.set(x, F, z, u(seed, x, z, 556) < 0.15 ? m("moldy_tile") : tile);
            staff(w, x, z, a, b, d, seed);
            if (d >= RAD) return;
            if (fm(a, 12) == 6 && fm(b, 12) == 6) w.set(x, F + 7, z, glow(9));
            int aa = Math.abs(a), ab = Math.abs(b);
            if (d < 17) {                                                       // 中央的圓柱水族箱
                if (d < 15) w.fill(x, F + 1, F + 24, z, WATER); else w.fill(x, F + 1, F + 25, z, d < 16.2 ? glass : AIR);
                if (d < 16.2) w.set(x, F + 25, z, white);
                if (d < 15) { w.set(x, F + 1, z, v(Blocks.SAND)); if (u(seed, x, z, 557) < 0.1) w.fill(x, F + 2, F + 3, z, v(Blocks.TUBE_CORAL_BLOCK)); if (u(seed, x, z, 558) < 0.02) w.set(x, F + 1, z, v(Blocks.SEA_LANTERN)); }
                return;
            }
            if (aa <= 5 || ab <= 5) return;
            if (a > 0 && b > 0) {                                               // 美食廣場
                int i = fm(a, 7), j = fm(b, 6);
                if (d < 62) { if (i == 3 && j == 2) w.set(x, F + 1, z, m("table_white")); else if (j == 2 && (i == 2 || i == 4)) w.set(x, F + 1, z, seat("seat_red", i == 2 ? Direction.EAST : Direction.WEST)); }
                else if (d < 64) w.set(x, F + 1, z, v(Blocks.SMOOTH_QUARTZ));
            } else if (a > 0) {                                                 // 街機廳
                int row = fm(ab, 8);
                double r = u(seed, x, z, 559);
                if (d < 66 && row < 2 && fm(aa, 11) > 2 && r < 0.8) arcade(w, x, F + 1, z, CABINETS[ri(seed, fd(x, 3), z, 560, 3)], row == 0 ? Direction.SOUTH : Direction.NORTH, r < 0.12);
            } else {                                                            // 靠牆的展示缸與門
                int i = fm(aa, 20), j = fm(ab, 20);
                boolean tank = i >= 8 && i <= 17 && j >= 8 && j <= 17 && aa < 48 && ab < 48;
                if (tank) { boolean e = i == 8 || i == 17 || j == 8 || j == 17; w.fill(x, F + 1, F + 8, z, e ? glass : WATER); w.set(x, F + 9, z, white); if (!e && i == 12 && j == 12) w.set(x, F + 1, z, v(Blocks.SEA_LANTERN)); }
                if (aa == 50 && ab >= 8 && ab <= 44) {                           // 主樓深處的一面牆：玻璃門與電梯
                    w.fill(x, F + 1, F + 9, z, white);
                    int t = fm(ab, 9);
                    if (t == 4) { BlockState k = door(ab > 24 && ab < 32 ? "elevator" : ab < 16 ? "metal" : "glass"); if (k != null) { putDoor(w, x, F + 1, z, k); w.set(x, F + 3, z, SIGN); } }
                }
            }
            if (u(seed, x, z, 561) < 0.0006) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 562));
        }

        /** 主樓底下：磚牆、橘色燈的員工走廊；從東側的樓梯下去。 */
        void staff(Writer w, int x, int z, int a, int b, double d, long seed) {
            int y = F - 12;
            w.set(x, y, z, ModBlocks.st(ModBlocks.CONCRETE_FLOOR));
            w.fill(x, y + 1, F - 1, z, brick);
            if (d > 68) return;
            boolean la = Math.abs(fm(a, 20) - 10) <= 1, lb = Math.abs(fm(b, 20) - 10) <= 1;
            if (la || lb) {
                w.fill(x, y + 1, y + 6, z, AIR);
                if (la && lb && fm(a, 20) == 10 && fm(b, 20) == 10) w.set(x, y + 7, z, orange);
            } else {
                // 照片：昏暗的觀景廳，一整面一整面透著青光的大玻璃窗
                int ga = fm(a, 20) - 10, gb = fm(b, 20) - 10;
                if (d < 60 && Math.abs(b) > 4 && u(seed, fd(a - 10, 20), fd(b - 10, 20), 564) < 0.6) {
                    boolean e = Math.abs(ga) == 2 || Math.abs(gb) == 2;
                    if (e && fm(a + b, 6) != 0) { w.fill(x, y + 2, y + 6, z, glass); return; }
                    if (!e) { w.fill(x, y + 2, y + 7, z, WATER); w.set(x, y + 1, z, u(seed, x, z, 565) < 0.12 ? v(Blocks.SEA_LANTERN) : v(Blocks.SAND)); if (u(seed, x, z, 566) < 0.05) w.fill(x, y + 2, y + 3, z, v(Blocks.TUBE_CORAL_BLOCK)); return; }
                    if (e) return;
                }
                boolean near = Math.abs(fm(a, 20) - 10) == 2 && fm(b, 20) == 0;
                double r = u(seed, x, z, 563);
                if (near && r < 0.5) { BlockState k = door(r < 0.38 ? "metal" : "vent"); if (k != null) { putDoor(w, x, y + 1, z, k); w.set(x, y + 3, z, SIGN); } }
            }
            // 樓梯：從 (30..41, 0) 往下
            if (Math.abs(b) <= 1 && a >= 26 && a <= 50) {
                int t = a - 26, yy = F - Math.min(12, t / 2);
                w.fill(x, yy + 1, F, z, AIR);
                if (yy > y) w.fill(x, y + 1, yy, z, brick);
                if (t % 2 == 0 && t > 0 && yy < F && yy > y) w.set(x, yy + 1, z, half(Blocks.BRICK_SLAB, false));
                if (t > 22) w.fill(x, y + 1, y + 6, z, AIR);
            } else if (Math.abs(b) == 2 && a >= 26 && a <= 50) w.set(x, F + 1, z, v(Blocks.IRON_BARS));
        }
    }

    /** 44 腐蝕的零售店：無盡貨架、窗外一片灰、地上一灘灘黑色的酸；東西正慢慢被吃掉。 */
    static final class L44 extends Kit {
        static final int C = 64, H = 12;
        final BlockState acid = m("black_acid"), tile = ModBlocks.st(ModBlocks.WAITING_TILE), wall = m("cream_wall"), roof = ModBlocks.st(ModBlocks.CEILING_TILE), ruin = m("moldy_wall");

        L44() { super("level_44"); }

        static double eat(long seed, int x, int z) { return nn(seed, x, z, 38, 571); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int ox = fm(x, C), oz = fm(z, C), cx = fd(x, C), cz = fd(z, C);
            double e = eat(seed, x, z);
            w.fill(x, F - 4, F - 3, z, BLACK);
            w.fill(x, F - 2, F - 1, z, STONE);
            boolean pool = e > 0.68;
            w.set(x, F, z, pool ? acid : e > 0.6 && u(seed, x, z, 573) < 0.5 ? m("moldy_tile") : tile);
            w.set(x, F + H, z, e > 0.72 && u(seed, x, z, 574) < 0.6 ? BLACK : fm(x, 8) == 4 && fm(z, 8) < 3 ? (n(seed, x, z, 46, 584) < 0.42 ? DEAD : u(seed, x, z, 576) < 0.1 ? FLICKER : LAMP) : roof);
            w.set(x, F + H + 1, z, BLACK);
            if (wall(x, z, C, 2, 13, 0.92, seed, 577)) {
                if (e > 0.7 && u(seed, fd(x, 2), fd(z, 2), 578) < 0.5) { w.fill(x, F + 8, F + H - 1, z, ruin); return; }
                int l = ox < 2 ? oz : ox;
                boolean win = fm(l, 10) >= 3 && fm(l, 10) <= 8;
                for (int y = F + 1; y < F + H; y++) w.set(x, y, z, win && y > F + 2 && y < F + 8 ? v(Blocks.LIGHT_GRAY_STAINED_GLASS) : e > 0.55 ? ruin : wall);
                if (l == 12 && (ox == 1 || oz == 1) && u(seed, cx * 2L + (ox < 2 ? 0 : 1), cz, 579) < 0.35) { BlockState d = door("metal"); if (d != null) { putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, SIGN); } }
                return;
            }
            if (ox < 2 || oz < 2) { w.fill(x, F + 8, F + H - 1, z, wall); return; }
            if (fm(ox, 21) >= 10 && fm(ox, 21) <= 12 && fm(oz, 21) >= 10 && fm(oz, 21) <= 12 && !(fm(ox, 21) != 11 && fm(oz, 21) != 11)) { w.set(x, F + 1, z, BLACK); w.fill(x, F + 2, F + H - 1, z, e > 0.72 ? ruin : wall); return; }     // 圓柱，踢腳是黑的
            if (pool) return;
            if (u(seed, cx, cz, 585) > 0.25) return;                            // Wiki：荒涼且空曠。大多數房間什麼都沒有
            if (fm(oz, 6) == 0 && ox > 8 && ox < 58 && fm(ox, 17) > 3) {        // 貨架
                double r = u(seed, x, z, 580);
                int top = e > 0.55 ? 1 + ri(seed, x, z, 581, 4) : 5;
                for (int y = 1; y <= top; y++) w.set(x, F + y, z, y % 2 == 1 ? v(Blocks.IRON_BARS) : u(seed, x, z * 5L + y, 582) < 0.35 ? v(Blocks.BARREL) : v(Blocks.LIGHT_GRAY_CONCRETE));
                if (r < 0.01) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 583));
            } else if (oz > 58 && fm(ox, 9) < 2 && oz < 62) w.set(x, F + 1, z, v(Blocks.LIGHT_GRAY_CONCRETE));     // 收銀台
        }
    }

    /** 45 漂浮在黑色虛空裡的三十三棟樓，圍著「帝國大廈」；消防梯與天橋把它們連起來；裡面的東西都是塑膠做的。 */
    static final class L45 extends Kit {
        static final int R = 1100, G = 88, BASE = 40;
        final BlockState stone = v(Blocks.SMOOTH_STONE), deco = v(Blocks.CUT_SANDSTONE), glass = v(Blocks.GRAY_STAINED_GLASS), lit = v(Blocks.YELLOW_STAINED_GLASS), plastic = m("plastic_white"), iron = ModBlocks.st(ModBlocks.METAL_GRATING);
        static final Block[] SKIN = {Blocks.BRICKS, Blocks.LIGHT_GRAY_CONCRETE, Blocks.BROWN_TERRACOTTA, Blocks.CUT_SANDSTONE, Blocks.GRAY_CONCRETE, Blocks.CYAN_TERRACOTTA};

        L45() { super("level_45"); }

        /** 7×7 格裡挑出離中心最近的 34 格（中央一格是帝國大廈）。 */
        static boolean has(int i, int j) { int q = i * i + j * j; return q <= 9 && !(q == 9) || q == 9 || (q == 10 && (i + j == 4)) || (q == 10 && i == -3 && j == -1); }

        static int half(long seed, int i, int j) { return i == 0 && j == 0 ? 24 : 11 + ri(seed, i, j, 591, 8); }

        static int top(long seed, int i, int j) { return BASE + 7 * (i == 0 && j == 0 ? 22 : 5 + ri(seed, i, j, 592, 12)); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + R / 2 + G + 5, BASE + 1, fd(z, R) * R + R / 2); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, R) - R / 2, dz = fm(z, R) - R / 2, i = Math.floorDiv(dx + G / 2, G), j = Math.floorDiv(dz + G / 2, G);
            if (Math.abs(i) > 4 || Math.abs(j) > 4) return;
            int a = dx - i * G, b = dz - j * G;
            if (has(i, j)) {
                int hw = half(seed, i, j), m = Math.max(Math.abs(a), Math.abs(b));
                if (m <= hw) { tower(w, x, z, a, b, m, hw, i, j, seed); return; }
                if (m <= hw + 2) { w.set(x, BASE, z, ModBlocks.st(ModBlocks.CONCRETE_FLOOR)); w.fill(x, BASE - 3, BASE - 1, z, STONE); if (Math.abs(b) <= 1 || Math.abs(a) <= 1) { } else return; }
            }
            // 天橋：同一條街上相鄰的樓之間
            boolean ex = Math.abs(b) <= 1, ez = Math.abs(a) <= 1;
            if (ex) { int n = a > 0 ? i + 1 : i - 1; if (has(i, j) && has(n, j)) bridge(w, x, z, b, a, seed); }
            else if (ez) { int n = b > 0 ? j + 1 : j - 1; if (has(i, j) && has(i, n)) bridge(w, x, z, a, b, seed); }
        }

        void bridge(Writer w, int x, int z, int off, int along, long seed) {
            for (int y : new int[] {BASE, BASE + 21}) { w.set(x, y, z, y == BASE ? iron : v(Blocks.DARK_OAK_PLANKS)); if (Math.abs(off) == 1) w.set(x, y + 1, z, v(Blocks.IRON_BARS)); }
        }

        void tower(Writer w, int x, int z, int a, int b, int m, int hw, int i, int j, long seed) {
            boolean empire = i == 0 && j == 0;
            int top = top(seed, i, j), aa = Math.abs(a), ab = Math.abs(b);
            BlockState skin = empire ? deco : v(SKIN[ri(seed, i, j, 593, SKIN.length)]);
            int under = 6 + (hw - m) / 2 + ri(seed, x, z, 594, 3);               // 底下帶著一塊被扯下來的地基
            w.fill(x, BASE - under, BASE - 1, z, STONE);
            for (int y = BASE; y <= top; y += 7) {
                int f = (y - BASE) / 7, in = empire ? (f >= 18 ? 12 : f >= 13 ? 6 : 0) : 0, w2 = hw - in;
                if (m > w2) break;
                w.set(x, y, z, y == top ? stone : f == 0 ? ModBlocks.st(ModBlocks.WAITING_TILE) : ModBlocks.st(ModBlocks.OFFICE_CARPET));
                if (y == top) { if (m == w2) w.set(x, y + 1, z, skin); break; }
                boolean nextIn = empire && (f + 1 == 13 && m > hw - 6 || f + 1 == 18 && m > hw - 12);
                if (nextIn) { w.set(x, y + 7, z, stone); }
                if (m == w2) {
                    int l = aa == w2 ? b : a;
                    boolean win = fm(l, 4) != 0;
                    double on = u(seed, fd(l, 4) + a * 0L + i * 97L, f * 31L + j, 595 + (aa == w2 ? 1 : 0));
                    for (int k = 1; k < 7; k++) w.set(x, y + k, z, win && k >= 2 && k <= 5 ? (on < 0.2 ? v(Blocks.OCHRE_FROGLIGHT) : on < 0.35 ? lit : glass) : skin);
                    if ((ab <= 1 || aa <= 1) && (f == 0 || f == 3)) {
                        w.fill(x, y + 1, y + 3, z, AIR);
                        if (empire && f == 0 && Math.min(aa, ab) == 0 && a > 0) { BlockState d = door("glass"); if (d != null) { putDoor(w, x, y + 1, z, d); w.set(x, y + 3, z, SIGN); } }
                    }
                    continue;
                }
                // 樓梯井：每層一段
                int sx = a + 6, sz = b - 4;
                if (sx >= 0 && sx <= 6 && (sz == fm(f, 2) * 2 || sz == fm(f, 2) * 2 + 1)) { if (y + 7 <= top) { w.fill(x, y + 1, y + 1 + sx, z, sx == 0 ? stone : stone); w.fill(x, y + 2 + sx, y + 7 + 3, z, AIR); } continue; }
                if (sx >= -1 && sx <= 7 && sz >= -1 && sz <= 4) { continue; }
                if (aa <= 1 || ab <= 1) { if (fm(a + b, 8) == 0) w.set(x, y + 6, z, LAMP); continue; }
                room(w, x, y, z, a, b, w2, f, i, j, seed);
            }
            if (empire && m <= 3) w.fill(x, top + 1, top + 14 - m * 2, z, deco);
            if (empire && m == 0) w.fill(x, top + 15, top + 34, z, v(Blocks.IRON_BARS));
        }

        void room(Writer w, int x, int y, int z, int a, int b, int hw, int f, int i, int j, long seed) {
            boolean e = Math.abs(a) == 2 || Math.abs(b) == 2;
            int l = Math.abs(a) == 2 ? Math.abs(b) : Math.abs(a);
            if (e) { if (l != 6) w.fill(x, y + 1, y + 6, z, plastic); else w.fill(x, y + 4, y + 6, z, plastic); return; }
            if (Math.abs(a) == 7 && Math.abs(b) == 7) w.set(x, y + 6, z, u(seed, x, z * 9L + f, 598) < 0.5 ? BULB : DEAD);
            int p = fm(a, 5), q = fm(b, 5);
            double r = u(seed, fd(a, 5) + i * 71L, fd(b, 5) * 37L + f * 1009L + j, 599);
            // 看起來像食物、書、電腦的塑膠道具
            if (r < 0.4 && q == 2 && (p == 2 || p == 3)) w.set(x, y + 1, z, m("table_white"));
            else if (r < 0.4 && q == 3 && p == 2) w.set(x, y + 1, z, seat("seat_black", Direction.NORTH));
            else if (r > 0.75 && q == 4 && p > 0) w.fill(x, y + 1, y + 3, z, v(Blocks.CHISELED_BOOKSHELF));
            else if (r > 0.7 && r < 0.72 && p == 2 && q == 2) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 600 + f));
        }
    }

    /** 46 沙漠：有晝夜、沙暴；半埋的廢墟與綠洲。 */
    static final class L46 extends Kit {
        final BlockState sand = v(Blocks.SAND), stone = v(Blocks.SANDSTONE), cut = v(Blocks.CUT_SANDSTONE), palm = v(Blocks.JUNGLE_LOG), frond = leaf(Blocks.JUNGLE_LEAVES);

        L46() { super("level_46"); }

        static int dune(long seed, int x, int z) { double a = nn(seed, x, z, 74, 611), b = 1 - Math.abs(2 * n(seed, x + z / 3, z, 40, 613) - 1); return F + 4 + (int) (a * 18 + b * b * 9); }

        static double[] oasis(long seed, int x, int z) {
            int cx = fd(x, 260), cz = fd(z, 260), ox = cx * 260 + 70 + ri(seed, cx, cz, 614, 120), oz = cz * 260 + 70 + ri(seed, cx, cz, 615, 120);
            return new double[] {Math.sqrt(Math.pow(x - ox, 2) + Math.pow(z - oz, 2)), 14 + ri(seed, cx, cz, 616, 8)};
        }

        static int top(long seed, int x, int z) {
            double[] o = oasis(seed, x, z);
            int y = dune(seed, x, z);
            if (o[0] < o[1] + 26) { double k = Math.max(0, (o[0] - o[1] - 6) / 20); y = (int) ((F + 5) * (1 - k) + y * k); if (o[0] < o[1]) y = F + 4 - (int) Math.min(5, (o[1] - o[0]) * 0.6); }
            return y;
        }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, top(seed, x, z) + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int y = top(seed, x, z);
            double[] o = oasis(seed, x, z);
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y - 5, z, stone);
            w.fill(x, y - 4, y, z, sand);
            if (o[0] < o[1] + 7) {
                if (o[0] < o[1]) { if (y < F + 4) w.fill(x, y + 1, F + 4, z, WATER); return; }
                w.set(x, y, z, GRASS);
                if (u(seed, x, z, 617) < 0.35) w.set(x, y + 1, z, v(Blocks.SHORT_GRASS));
            }
            palms(w, x, z, y, o, seed);
            // 廢墟：半埋的牆，偶爾還站著一道辦公室門
            int cx = fd(x, 120), cz = fd(z, 120), a = fm(x, 120) - 44, b = fm(z, 120) - 44;
            if (o[0] < o[1] + 30 || u(seed, cx, cz, 618) > 0.5 || a < 0 || b < 0 || a > 30 || b > 24) return;
            int base = dune(seed, cx * 120 + 59, cz * 120 + 56) - 3;
            boolean wl = fm(a, 10) == 0 || fm(b, 8) == 0 || fm(a, 30) == 1 || fm(b, 24) == 1, col = fm(a, 10) == 0 && fm(b, 8) == 0;
            int hh = base + (col ? 24 : 21) - (int) (n(seed, x, z, 15, 619) * 18);
            BlockState clay = v(u(seed, x, z, 620) < 0.75 ? Blocks.TERRACOTTA : Blocks.RED_SANDSTONE);
            if (hh > y) w.set(x, y, z, v(Blocks.RED_SAND));
            int da = Math.abs(fm(a, 10) - 5), db = Math.abs(fm(b, 8) - 4);
            if (wl && hh > y) { int arch = fm(a, 30) == 1 ? (db <= 1 ? 7 - db : 0) : fm(b, 24) == 1 ? (da <= 1 ? 7 - da : 0) : fm(a, 10) == 0 ? (db <= 1 ? 7 - db : 0) : (da <= 1 ? 7 - da : 0); w.fill(x, y - 2, hh, z, clay); if (arch > 0 && !col) w.fill(x, y + 1, y + arch, z, AIR); }     // 蛋形的拱門
            if (a == 15 && b >= 7 && b <= 9) { w.fill(x, y - 1, y + 4, z, clay); if (b == 8) { BlockState d = door("wooden"); if (d != null) putDoor(w, x, y + 1, z, d); } }
            if (a == 24 && b == 12) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 621));
        }

        void palms(Writer w, int x, int z, int y, double[] o, long seed) {
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                int cx = fd(x, 9) + i, cz = fd(z, 9) + j, px = cx * 9 + 1 + ri(seed, cx, cz, 622, 7), pz = cz * 9 + 1 + ri(seed, cx, cz, 623, 7), dx = x - px, dz = z - pz;
                if (dx * dx + dz * dz > 17) continue;
                double[] q = oasis(seed, px, pz);
                boolean by = q[0] > q[1] + 1 && q[0] < q[1] + 9;
                if (u(seed, cx, cz, 624) > (by ? 0.6 : 0.006)) continue;
                palm(w, x, z, y, top(seed, px, pz), dx, dz, 8 + ri(seed, px, pz, 625, 5));
            }
        }

        void palm(Writer w, int x, int z, int y, int base, int dx, int dz, int hgt) {
            int aa = Math.abs(dx), ab = Math.abs(dz), t = base + hgt;
            if (aa + ab == 0) { w.fill(x, y + 1, t, z, palm); w.set(x, t + 1, z, frond); }
            else if (aa == 0 || ab == 0 || aa == ab) { int r = Math.max(aa, ab); if (r <= 3 || aa != ab) w.set(x, t + (r <= 2 ? 1 : r == 3 ? 0 : -1), z, frond); }
        }
    }

    /** 47 苔蘚覆蓋的溫帶森林：巨樹、倒木、溪流；白天有霧、夜晚清澈。空心樹幹能通往別處。 */
    static final class L47 extends Kit {
        final BlockState moss = v(Blocks.MOSS_BLOCK), carpet = v(Blocks.MOSS_CARPET);

        L47() { super("level_47"); }

        static int top(long seed, int x, int z) {
            int y = F + 6 + (int) (nn(seed, x, z, 46, 631) * 20);
            double s = stream(seed, x, z);
            return s < 0.03 ? Math.max(F + 2, y - 3) : y;
        }

        static double stream(long seed, int x, int z) { return Math.abs(nn(seed, x, z, 90, 633) - 0.5); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, top(seed, x, z) + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int y = top(seed, x, z);
            double s = stream(seed, x, z);
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y - 4, z, STONE);
            w.fill(x, y - 3, y - 1, z, DIRT);
            w.set(x, y, z, u(seed, x, z, 635) < 0.6 ? moss : u(seed, x, z, 636) < 0.4 ? v(Blocks.PODZOL) : GRASS);
            if (s < 0.018) { w.set(x, y, z, WATER); w.set(x, y - 1, z, v(Blocks.GRAVEL)); return; }
            if (s < 0.03) { if (u(seed, x, z, 637) < 0.2) w.set(x, y + 1, z, v(Blocks.MOSSY_COBBLESTONE)); return; }
            // 空心巨樹：站進去
            int cx = fd(x, 96), cz = fd(z, 96), px = cx * 96 + 20 + ri(seed, cx, cz, 638, 56), pz = cz * 96 + 20 + ri(seed, cx, cz, 639, 56), dx = x - px, dz = z - pz;
            double q = Math.sqrt(dx * dx + dz * dz), k = u(seed, cx, cz, 640);
            if (k < 0.7 && q < 12) {
                boolean green = k < 0.12;
                int base = top(seed, px, pz), t = base + (green ? 60 : 16);
                BlockState bark = green ? v(Blocks.WARPED_WART_BLOCK) : v(Blocks.STRIPPED_SPRUCE_WOOD);
                if (q < 4.6) {
                    w.fill(x, Math.min(y, base), base, z, bark);
                    w.fill(x, base + 1, y + 1, z, AIR);
                    if (q > 3.2 && !(dz > 0 && Math.abs(dx) <= 1)) w.fill(x, base + 1, t - (green ? 0 : ri(seed, x, z, 641, 6)), z, bark);
                    else if (q > 3.2) { w.fill(x, base + 5, t - 4, z, bark); w.set(x, base, z, moss); }
                    else if (q > 1.5) w.set(x, base, z, moss);
                    if (green && q <= 3.2) w.set(x, t, z, bark);
                } else if (green) w.fill(x, t - 6 + (int) (q / 3), t + 5 - (int) (q / 2), z, leaf(Blocks.AZALEA_LEAVES));
                if (q < 4.6) return;
            }
            if (Outdoor2.tree(w, x, z, y, 9, 30, 0.8, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 642, (a, b) -> stream(seed, a, b) < 0.035 ? -60 : top(seed, a, b))) return;
            // 倒木
            int lx = fd(x, 34), lz = fd(z, 34);
            if (u(seed, lx, lz, 646) < 0.5 && fm(z, 34) == 17 && fm(x, 34) > 8 && fm(x, 34) < 24) { w.set(x, y + 1, z, v(Blocks.MOSSY_COBBLESTONE).is(Blocks.AIR) ? moss : Blocks.SPRUCE_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X)); w.set(x, y + 2, z, carpet); return; }
            double r = u(seed, x, z, 647);
            if (r < 0.3) w.set(x, y + 1, z, r < 0.14 ? v(Blocks.FERN) : r < 0.28 ? carpet : v(Blocks.RED_MUSHROOM));
            else if (r > 0.9997) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 648));
        }
    }

    /** 48 日落海灘：永遠停在日落的沙灘；一邊是溫暖的海，一邊是棕櫚林、別墅與酒店。 */
    static final class L48 extends Kit {
        static final int P = 420;
        final L46 palms = new L46();
        final BlockState sand = v(Blocks.SAND), white = v(Blocks.SMOOTH_QUARTZ), wood = v(Blocks.JUNGLE_PLANKS);

        L48() { super("level_48"); }

        static double shore(long seed, int x, int z) { return (fm(x, P) - 150) + (nn(seed, 0, z, 70, 651) - 0.5) * 60; }

        static int top(long seed, int x, int z) {
            int ax = fm(x, P);
            double s = Math.min(shore(seed, x, z), (P - ax) * 1.0 - 30 + (nn(seed, 9, z, 60, 653) - 0.5) * 30);
            if (s < 0) return F + Math.max(-24, (int) (s * 0.3));
            return F + (int) Math.min(5, 1 + s * 0.1);
        }

        @Override public BlockPos spawn(int x, int z, long seed) {
            int px = fd(x, P) * P + 150;
            for (int i = 0; i < 80; i++) if (top(seed, px + i, z) == F + 2) return at(px + i, F + 3, z);
            return null;
        }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int y = top(seed, x, z);
            double s = shore(seed, x, z);
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y - 4, z, v(Blocks.SANDSTONE));
            boolean land = y >= F + 5;
            w.fill(x, y - 3, y, z, sand);
            if (y < F) { w.fill(x, y + 1, F, z, WATER); return; }
            if (!land) { if (s > 14 && s < 24 && fm(z, 14) == 5 && fm((int) s, 4) == 0) w.set(x, y + 1, z, v(Blocks.WHITE_WOOL)); return; }
            w.set(x, y, z, GRASS);
            // 森林裡的小湖：湖底通往 121
            int kx = fd(x, P), kz = fd(z, 230), lx = x - kx * P - 300, lz = fm(z, 230) - 180;
            double q = Math.sqrt(lx * lx + lz * lz);
            if (q < 11) { int depth = (int) ((11 - q) * 2.6); w.set(x, y - depth - 1, z, sand); w.fill(x, y - depth, y, z, WATER); return; }
            int a = fm(x, P) - 205, b = fm(z, 230) - 40;
            if (a >= 0 && a <= 40 && b >= 0 && b <= 30) { hotel(w, x, y, z, a, b, seed); return; }
            int va = fm(x, P) - 205, vb = fm(z, 46) - 8;
            if (fm(z, 230) > 96 && fm(z, 230) < 160 && va >= 0 && va <= 14 && vb >= 0 && vb <= 12) { villa(w, x, y, z, va, vb, seed); return; }
            int fa = fm(x, P) - 330, fb = fm(z, 230) - 60;
            if (fa >= 0 && fa <= 12 && fb >= 0 && fb <= 9) {                     // 農舍
                boolean e = fa == 0 || fa == 12 || fb == 0 || fb == 9;
                int roof = y + 6 + Math.min(fb, 9 - fb);
                w.set(x, roof, z, v(Blocks.DARK_OAK_PLANKS));
                if (e) { w.fill(x, y + 1, roof - 1, z, v(Blocks.RED_TERRACOTTA)); if (fb == 0 && fa == 6) { BlockState d = door("wooden"); if (d != null) putDoor(w, x, y + 1, z, d); } }
                return;
            }
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                int cx = fd(x, 8) + i, cz = fd(z, 8) + j, px = cx * 8 + 1 + ri(seed, cx, cz, 654, 6), pz = cz * 8 + 1 + ri(seed, cx, cz, 655, 6);
                if (u(seed, cx, cz, 656) < 0.55 && top(seed, px, pz) >= F + 5) palms.palm(w, x, z, y, F + 5, x - px, z - pz, 9 + ri(seed, px, pz, 657, 6));
            }
            if (u(seed, x, z, 658) < 0.25 && u(seed, x, z, 659) < 0.9) w.set(x, y + 1, z, v(u(seed, x, z, 660) < 0.3 ? Blocks.FERN : Blocks.SHORT_GRASS));
        }

        void hotel(Writer w, int x, int y, int z, int a, int b, long seed) {
            boolean e = a == 0 || a == 40 || b == 0 || b == 30;
            for (int s = 0; s <= 6; s++) {
                int yy = y + s * 8;
                w.set(x, yy, z, s == 6 ? white : s == 0 ? v(Blocks.POLISHED_GRANITE) : wood);
                if (s == 6) break;
                if (e) { int l = a == 0 || a == 40 ? b : a; for (int k = 1; k < 8; k++) w.set(x, yy + k, z, fm(l, 5) != 0 && k > 1 && k < 6 ? v(Blocks.ORANGE_STAINED_GLASS) : white); if (s == 0 && a == 0 && Math.abs(b - 15) <= 2) w.fill(x, yy + 1, yy + 4, z, AIR); continue; }
                if (a >= 34 && b >= 2 && b <= 9) { stair(w, x, yy, z, a, b, s); continue; }
                if (s == 0) {                                                    // 大廳
                    if (a == 36 && b >= 11) { w.fill(x, yy + 1, yy + 7, z, white); if (b == 20) { BlockState d = door("glass"); if (d != null) { putDoor(w, x, yy + 1, z, d); w.set(x, yy + 3, z, SIGN); } } }
                    else if (a == 24 && b > 12 && b < 20) w.set(x, yy + 1, z, v(Blocks.DARK_OAK_PLANKS));
                    else if (fm(a, 9) == 4 && fm(b, 8) == 4) w.set(x, yy + 7, z, v(Blocks.SHROOMLIGHT));
                    else if (a < 20 && fm(a, 6) == 2 && fm(b, 6) == 2) w.set(x, yy + 1, z, seat("seat_red", Direction.WEST));
                } else {
                    boolean hall = Math.abs(b - 15) <= 2;
                    if (hall) { if (fm(a, 8) == 4 && b == 15) w.set(x, yy + 7, z, v(Blocks.SHROOMLIGHT)); }
                    else if (Math.abs(b - 15) == 3 || fm(a, 10) == 0) { if (!(Math.abs(b - 15) == 3 && fm(a, 10) == 5)) w.fill(x, yy + 1, yy + 7, z, white); }
                    else if (fm(a, 10) == 3 && (b == 4 || b == 26)) w.set(x, yy + 1, z, v(Blocks.WHITE_WOOL));
                    else if (fm(a, 10) == 8 && (b == 3 || b == 27) && u(seed, x, z, 661 + s) < 0.12) w.chest(x, yy + 1, z, Direction.SOUTH, h(seed, x, z, 668 + s));
                }
            }
        }

        void stair(Writer w, int x, int yy, int z, int a, int b, int s) {
            boolean one = s % 2 == 0;
            if ((a < 37) != one) return;
            int k = (one ? b - 2 : 9 - b) + 1;
            w.fill(x, yy + 1, yy + k, z, white);
            w.fill(x, yy + k + 1, yy + 11, z, AIR);
        }

        void villa(Writer w, int x, int y, int z, int a, int b, long seed) {
            boolean e = a == 0 || a == 14 || b == 0 || b == 12;
            w.set(x, y, z, wood);
            w.set(x, y + 7, z, white);
            if (e) { w.fill(x, y + 1, y + 6, z, a == 0 && b > 1 && b < 11 ? v(Blocks.GLASS) : white); if (b == 6 && (a == 0 || a == 14)) w.fill(x, y + 1, y + 3, z, AIR); }
            else if (a == 7 && b == 6) w.set(x, y + 6, z, v(Blocks.SHROOMLIGHT));
            else if (a == 11 && b == 10) w.chest(x, y + 1, z, Direction.NORTH, h(seed, x, z, 675));
            else if (a == 4 && b == 6) w.set(x, y + 1, z, m("table_wood"));
            else if (a == 5 && b == 6) w.set(x, y + 1, z, seat("seat_wood", Direction.WEST));
        }
    }

    /** 49 一戰戰壕：無盡的壕溝與地堡，鐵絲網、沙包、砲坑。爬出戰壕＝被看不見的步槍打死。 */
    static final class L49 extends Kit {
        static final int C = 48, UP = F + 5;
        final BlockState mud = v(Blocks.MUD), plank = m("trench_planks"), bag = m("sandbag"), wire = m("barbed_wire"), con = ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE);

        L49() { super("level_49"); }

        /** 到最近戰壕中線的距離（鋸齒形，走線在格子交點相接）。 */
        static int trench(int x, int z) {
            int zig = Math.abs(fm(x, 12) - 6) - 3, zag = Math.abs(fm(z, 12) - 6) - 3;
            return Math.min(Math.abs(fm(z + zig, C) - C / 2), Math.abs(fm(x + zag, C) - C / 2));
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int px = fd(x, C) * C + C / 2, pz = fd(z, C) * C + C / 2; for (int i = 0; i < 12; i++) if (trench(px + i, pz) == 0) return at(px + i, F + 1, pz); return at(px, F + 1, pz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int t = trench(x, z), cx = fd(x, C), cz = fd(z, C), ox = fm(x, C), oz = fm(z, C);
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, F - 1, z, DIRT);
            boolean bunker = u(seed, cx, cz, 681) < 0.45 && ox >= 30 && oz >= 30 || u(seed, cx, cz, 681) < 0.45 && ox >= 30 && oz >= 28 && t > 2;
            boolean flood = nn(seed, x, z, 60, 682) > 0.7;
            if (t <= 2) {
                if (t < 2) { w.set(x, F, z, u(seed, x, z, 683) < 0.8 ? plank : mud); if (flood) { w.fill(x, F - 2, F, z, WATER); w.set(x, F - 3, z, mud); } }
                else { w.set(x, F, z, mud); w.fill(x, F + 1, UP, z, fm(x + z, 5) == 0 ? v(Blocks.DARK_OAK_LOG) : plank); w.set(x, UP + 1, z, bag); }
                if (t == 1 && u(seed, x, z, 684) < 0.02) w.set(x, F + 1, z, bag);
                if (t == 1 && !flood && u(seed, x, z, 685) < 0.002) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 686));
                if (t < 2 && nn(seed, x, z, 34, 687) > 0.68) { w.fill(x, UP, UP + 1, z, con); if (u(seed, x, z, 688) < 0.03) w.set(x, UP - 1, z, v(Blocks.LANTERN).setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true)); }   // 有頂的隧洞
                return;
            }
            double crater = Math.sqrt(Math.pow(fm(x, 23) - 11, 2) + Math.pow(fm(z, 23) - 11, 2)) - 3 - 5 * u(seed, fd(x, 23), fd(z, 23), 689);
            int y = UP + (int) (nn(seed, x, z, 20, 690) * 2) + (crater < 0 && t > 4 ? (int) Math.max(-3, crater / 2) : 0);
            if (bunker) {                                                       // 地堡：半埋的混凝土室
                int a = ox - 30, b = oz - 28;
                boolean e = a == 0 || a == 17 || b == 0 || b == 19;
                w.set(x, F, z, con);
                w.fill(x, UP + 2, UP + 3, z, con);
                if (e) { w.fill(x, F + 1, UP + 1, z, con); }
                else {
                    w.fill(x, F + 1, UP + 1, z, AIR);
                    if (a == 8 && b == 10) w.set(x, UP + 1, z, v(Blocks.LANTERN).setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
                    if (a == 9 && b >= 14 && b <= 16) { w.fill(x, F + 1, UP + 1, z, con); if (b == 15) { BlockState d = door("rusty"); if (d != null) { putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, SIGN); } } }
                    if (a == 4 && b == 12) w.set(x, F + 1, z, m("table_wood"));
                    if (a == 5 && b == 12) w.set(x, F + 1, z, seat("seat_wood", Direction.WEST));
                    if (a == 15 && b == 4) w.chest(x, F + 1, z, Direction.WEST, h(seed, x, z, 691));
                }
                // 通往戰壕的門洞
                if ((a == 8 || a == 9) && b == 0 || (b == 9 || b == 10) && a == 0) w.fill(x, F + 1, F + 3, z, AIR);
                return;
            }
            // 戰壕到地堡之間的短通道
            if (u(seed, cx, cz, 681) < 0.45 && ((ox == 38 || ox == 39) && oz > 22 && oz < 30 || (oz == 37 || oz == 38) && ox > 22 && ox < 32)) { w.set(x, F, z, plank); w.fill(x, UP, y, z, DIRT); return; }
            w.fill(x, F, y, z, DIRT);
            w.set(x, y, z, u(seed, x, z, 692) < 0.6 ? mud : v(Blocks.COARSE_DIRT));
            if (t == 3) w.set(x, y + 1, z, bag);
            else if ((t == 6 || t == 7) && u(seed, x, z, 693) < 0.5) w.set(x, y + 1, z, wire);
            else if (u(seed, x, z, 694) < 0.004) w.fill(x, y + 1, y + 3 + ri(seed, x, z, 695, 5), z, v(Blocks.DARK_OAK_LOG));    // 炸剩的樹樁
        }
    }

    /** 50 垂死之路：一條筆直的沙漠公路，兩側停著一輛輛拋錨的車；遠處只有電線杆與熱氣。 */
    static final class L50 extends Kit {
        static final int P = 2048;
        final BlockState asphalt = ModBlocks.st(ModBlocks.ASPHALT), sand = v(Blocks.SAND), red = v(Blocks.RED_SAND);

        L50() { super("level_50"); }

        static int top(long seed, int x, int z) { int a = Math.abs(fm(x, P) - P / 2); double k = Math.min(1, Math.max(0, (a - 12) / 50.0)); return F + 1 + (int) (k * nn(seed, x, z, 80, 701) * 14); }

        /** 遠處的平頂山與石柱（照片）。 */
        static int mesa(long seed, int x, int z) {
            int a = Math.abs(fm(x, P) - P / 2);
            if (a < 60) return 0;
            int cx = fd(x, 170), cz = fd(z, 170), dx = x - cx * 170 - 85, dz = z - cz * 170 - 85;
            double k = u(seed, cx, cz, 711);
            if (k > 0.55) return 0;
            double r = 18 + 44 * u(seed, cx, cz, 712), d = Math.sqrt(dx * dx + dz * dz * 1.6) + n(seed, x, z, 14, 713) * 14;
            int hgt = 36 + ri(seed, cx, cz, 714, 44);
            return d < r ? hgt : d < r + 26 ? (int) ((r + 26 - d) * 0.7) : 0;
        }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + P / 2 + 1, F + 2, fd(z, 40) * 40 + 20); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - P / 2, aa = Math.abs(a), y = top(seed, x, z);
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y - 1, z, v(Blocks.SANDSTONE));
            w.set(x, y, z, u(seed, x, z, 703) < 0.2 ? red : sand);
            w.set(x, y - 1, z, v(Blocks.SANDSTONE));
            if (aa <= 6) {
                w.set(x, y, z, aa == 6 ? v(Blocks.WHITE_CONCRETE) : a == 0 && fm(z, 12) < 6 ? v(Blocks.YELLOW_CONCRETE) : u(seed, x, z, 704) < 0.05 ? sand : asphalt);
                boolean right = a > 0;
                int lane = right ? a - 2 : -a - 2, cell = fd(z, 18);
                if (u(seed, cell * 2L + (right ? 1 : 0), fd(x, P), 705) < 0.42) car(w, x, y + 1, z, lane, right ? fm(z, 18) - 5 : 10 - fm(z, 18), v(PAINT[ri(seed, cell * 2L + (right ? 1 : 0), 7, 706, PAINT.length)]), false, u(seed, cell, 3, 707) < 0.4, seed);
                return;
            }
            if (a == 11 && fm(z, 46) == 0) { w.fill(x, y + 1, y + 13, z, v(Blocks.SPRUCE_LOG)); return; }
            if (aa <= 14 && aa >= 8 && Math.abs(a - 11) <= 2 && a > 0) { if (fm(z, 46) == 0) w.set(x, y + 11, z, v(Blocks.SPRUCE_FENCE)); else if (a == 9 || a == 13) w.set(x, y + 12, z, m("barbed_wire").is(Blocks.AIR) ? AIR : v(Blocks.IRON_BARS)); return; }
            int mesa = mesa(seed, x, z);
            if (mesa > 0) { for (int k = y; k <= y + mesa; k++) w.set(x, k, z, v(fm(k, 9) < 5 ? Blocks.TERRACOTTA : fm(k, 9) < 7 ? Blocks.RED_SANDSTONE : Blocks.BROWN_TERRACOTTA)); return; }
            if (n(seed, x, z, 24, 715) > 0.55 && u(seed, x, z, 716) < 0.5) { w.set(x, y, z, v(Blocks.COARSE_DIRT)); w.set(x, y + 1, z, v(u(seed, x, z, 717) < 0.5 ? Blocks.SHORT_GRASS : Blocks.DEAD_BUSH)); return; }
            double r = u(seed, x, z, 708);
            if (r < 0.006) w.set(x, y + 1, z, v(Blocks.DEAD_BUSH)); else if (r < 0.0075 && aa > 20) w.fill(x, y + 1, y + 2 + ri(seed, x, z, 709, 2), z, v(Blocks.CACTUS));
            // 路邊加油站：很久才有一座
            int g = fm(z, 700) - 340, ga = -a - 14;
            if (ga >= 0 && ga <= 18 && g >= 0 && g <= 22) station(w, x, F + 1, z, ga, g, seed);
        }

        void station(Writer w, int x, int y, int z, int a, int b, long seed) {
            w.fill(x, y + 1, y + 12, z, AIR);
            w.set(x, y, z, ModBlocks.st(ModBlocks.CONCRETE_FLOOR));
            if (a < 8) { w.set(x, y + 8, z, v(a == 0 || b == 0 || b == 22 ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE)); if (a == 4 && (b == 4 || b == 18)) w.fill(x, y + 1, y + 7, z, v(Blocks.WHITE_CONCRETE)); if (a == 4 && (b == 9 || b == 13)) w.fill(x, y + 1, y + 2, z, v(Blocks.RED_CONCRETE)); return; }
            boolean e = a == 9 || a == 18 || b == 1 || b == 21;
            if (a < 9 || b < 1 || b > 21) return;
            w.set(x, y + 7, z, v(Blocks.WHITE_CONCRETE));
            if (e) { w.fill(x, y + 1, y + 6, z, a == 9 && fm(b, 5) != 0 ? v(Blocks.GLASS) : v(Blocks.WHITE_CONCRETE)); if (a == 9 && (b == 11 || b == 12)) w.fill(x, y + 1, y + 3, z, AIR); }
            else if (fm(b, 4) == 0 && a > 11 && a < 16) w.fill(x, y + 1, y + 3, z, v(Blocks.BARREL));
            else if (a == 17 && b == 18) w.chest(x, y + 1, z, Direction.WEST, h(seed, x, z, 710));
        }
    }

    private Forties() {}
}
