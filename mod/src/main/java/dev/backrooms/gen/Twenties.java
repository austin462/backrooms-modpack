package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 21–30 的地形。每一層開頭寫著它照 Wiki 的哪些描述。 */
final class Twenties {

    /** 21 編號門：四條極長的走廊在中央的小廣場交會；兩側都是門；某條走廊中段有巨大的紅色霓虹「出口」，通往三條黑暗的走廊。 */
    static final class L21 extends Kit {
        static final int P = 160, H = 10;
        static final int[] NUMBERS = {105, 356, 34, 1000, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20};
        final BlockState wall = ModBlocks.st(ModBlocks.DRYWALL), carpet = m("striped_carpet"), tile = ModBlocks.st(ModBlocks.CEILING_TILE), dark = ModBlocks.st(ModBlocks.BLACK_PLASTER);

        L21() { super("level_21"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + P / 2 + 12, F + 1, fd(z, P) * P + P / 2 + 14); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int lx = fm(x, P) - P / 2, lz = fm(z, P) - P / 2, cx = fd(x, P), cz = fd(z, P), ax = Math.abs(lx), az = Math.abs(lz);
            if (ax <= 21 && az <= 21) {                                        // 中央廣場
                boolean edge = ax == 21 || az == 21, gap = ax <= 3 || az <= 3;
                room(w, x, z, 18, edge && !gap, fm(x, 5) == 0 && fm(z, 5) == 0 ? LAMP : tile, carpet, wall);
                if (edge && gap) w.fill(x, F + H, F + 17, z, wall);
                if (lx == 0 && lz == 0) w.set(x, F + 1, z, m("table_white"));
                if (ax + az == 1) w.set(x, F + 1, z, seat("seat_black", lx == 1 ? Direction.WEST : lx == -1 ? Direction.EAST : lz == 1 ? Direction.NORTH : Direction.SOUTH));
                if (ax == 14 && az == 14) w.fill(x, F + 1, F + 17, z, wall);
                return;
            }
            boolean exitWing = u(seed, cx, cz, 21) < 0.6 || (cx == 0 && cz == 0);
            if (az <= 5) { corridor(w, x, z, lx, lz, true, exitWing, seed); return; }
            if (ax <= 5) { corridor(w, x, z, lz, lx, false, false, seed); return; }
            if (exitWing && lz > 5 && lz <= 76 && lx >= 34 && lx <= 66) wing(w, x, z, lx - 50, lz, seed);
        }

        void room(Writer w, int x, int z, int h, boolean solid, BlockState ceiling, BlockState floor, BlockState side) {
            w.set(x, F - 1, z, side);
            w.set(x, F, z, floor);
            if (solid) w.fill(x, F + 1, F + h, z, side);
            w.set(x, F + h, z, ceiling);
            w.set(x, F + h + 1, z, side);
        }

        void corridor(Writer w, int x, int z, int a, int b, boolean alongX, boolean wing, long seed) {
            int ab = Math.abs(b);
            boolean gate = wing && b > 0 && Math.abs(a - 50) <= 3;              // 霓虹出口的門洞
            room(w, x, z, H, ab >= 4 && !gate, b == 0 && fm(a, 6) < 2 ? (u(seed, x, z, 22) < 0.08 ? FLICKER : LAMP) : tile, ab >= 4 && !gate ? wall : carpet, wall);
            if (gate && ab >= 4) { w.fill(x, F + 7, F + 9, z, wall); if (ab == 4) w.fill(x, F + 5, F + 6, z, SIGN); }
            if (ab != 4 || gate || (wing && b > 0 && Math.abs(a - 50) <= 5)) return;
            int slot = fd(a, 8), o = fm(a, 8) - 4, s = (alongX ? 1 : 2) * (b > 0 ? 1 : 3);
            int gx = x - a, gz = z - b;     // 這條走廊的中心（世界座標）→ 每扇門獨立的亂數
            double r = u(seed, alongX ? gx + slot * 8L : gx, alongX ? gz : gz + slot * 8L, 23 + s);
            Direction face = alongX ? (b > 0 ? Direction.NORTH : Direction.SOUTH) : (b > 0 ? Direction.WEST : Direction.EAST);
            boolean gradient = r > 0.97, rusty = !gradient && r > 0.94;
            if (o == 0) {
                BlockState d = door(gradient ? "wooden" : rusty ? "rusty" : "white");
                if (d != null) putDoor(w, x, F + 1, z, d);
            }
            if (gradient && Math.abs(o) <= 1) {                                // 紅黃漸層的門 → Level 48
                if (o != 0) for (int y = 1; y <= 3; y++) w.set(x, F + y, z, v(y == 1 ? Blocks.RED_CONCRETE : y == 2 ? Blocks.ORANGE_CONCRETE : Blocks.YELLOW_CONCRETE));
                else w.set(x, F + 3, z, v(Blocks.YELLOW_CONCRETE));
            } else if (!rusty && r < 0.62) {
                BlockState n = digit(NUMBERS[(int) (r / 0.62 * NUMBERS.length)], right(face, alongX ? o : 0, alongX ? 0 : o));
                if (n != null) w.set(x, F + 3, z, n);
            }
        }

        /** 「出口」後面：三條黑暗的走廊，一模一樣的門，箱子裡有好東西。 */
        void wing(Writer w, int x, int z, int a, int b, long seed) {
            int aa = Math.abs(a);
            boolean hall = b <= 18 && aa <= 15, mouth = b <= 6 && aa <= 3;
            int c = a < -5 ? a + 11 : a > 5 ? a - 11 : a;                       // 三條走廊各自的中心
            boolean lane = b > 18 && Math.abs(c) <= 4;
            if (!hall && !lane) return;
            boolean solid = hall ? !mouth && (b == 6 || aa == 15 || (b == 18 && Math.abs(c) > 2)) : Math.abs(c) >= 3 || b == 76;
            room(w, x, z, H, solid, dark, dark, dark);
            if (lane && Math.abs(c) == 3 && fm(b, 9) == 0 && b < 74) {
                BlockState d = door("dark_wood");
                if (d != null) putDoor(w, x, F + 1, z, d);
            }
            if (lane && c == 2 && fm(b, 9) == 4 && u(seed, x, z, 24) < 0.5) w.chest(x, F + 1, z, Direction.WEST, h(seed, x, z, 25));
        }
    }

    /** 22 頹垣：垮掉的多層停車場。碎石、鏽車、帳篷、深不見底的坑（掉下去是 Level 23 的樹冠）。 */
    static final class L22 extends Kit {
        static final int S = 11, N = 8;
        final BlockState slab = ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE), floor = ModBlocks.st(ModBlocks.CONCRETE_FLOOR), grate = v(Blocks.IRON_BARS);

        L22() { super("level_22"); }

        static boolean pit(long seed, int x, int z) {
            int cx = fd(x, 88), cz = fd(z, 88);
            if (u(seed, cx, cz, 31) > 0.5) return false;
            int dx = x - cx * 88 - 24 - ri(seed, cx, cz, 32, 40), dz = z - cz * 88 - 24 - ri(seed, cx, cz, 33, 40), r = 7 + ri(seed, cx, cz, 34, 9);
            return dx * dx + dz * dz < r * r * (0.7 + 0.5 * u(seed, fd(x, 3), fd(z, 3), 35));
        }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            boolean pit = pit(seed, x, z);
            int px = fm(x, 14), pz = fm(z, 14);
            boolean pillar = px < 2 && pz < 2;
            if (!pit) w.set(x, F - 1, z, slab);
            int rx = fm(x, 112), rz = fm(z, 112);           // 坡道：每 112 格一座，連通所有樓層
            boolean ramp = rx >= 40 && rx < 48 && rz >= 40 && rz < 62;
            for (int s = 0; s <= N; s++) {
                int y = F + s * S;
                boolean broken = !ramp && nn(seed ^ s * 7919L, x, z, 26, 36) > 0.68;
                boolean top = s == N;
                if (top || !pit && !(broken && s > 0)) { w.set(x, y, z, ramp && s > 0 && !top ? AIR : top ? slab : floor); if (top) w.set(x, y + 1, z, slab); }
                if (top) break;
                if (pit) { if (u(seed, x, y, z) < 0.02) w.fill(x, y + 2, y + 7, z, grate); continue; }
                if (pillar) {
                    boolean snapped = u(seed, fd(x, 14), fd(z, 14) * 31L + s, 37) < 0.18;
                    w.fill(x, y + 1, y + (snapped ? 3 + ri(seed, x, z, 38, 3) : S - 1), z, slab);
                    w.set(x, y + 2, z, v(Blocks.YELLOW_CONCRETE));
                    continue;
                }
                if (ramp) {                                 // 半磚的緩坡，走得上去
                    int t = rz - 40;
                    if (s < N - 1) { w.fill(x, y + 1, y + t / 2, z, slab); if (t % 2 == 1) w.set(x, y + t / 2 + 1, z, half(Blocks.SMOOTH_STONE_SLAB, false)); }
                    continue;
                }
                if (broken && s > 0) continue;
                // 天花板的燈大多死了
                if (fm(x, 14) == 7 && fm(z, 14) == 7 && u(seed, x, z * 31L + s, 39) < 0.45) w.set(x, y + S - 1, z, u(seed, x, z * 31L + s, 40) < 0.4 ? BULB : DEAD);
                // 碎石堆：靠近破洞的地方多
                double rub = nn(seed ^ s * 104729L, x, z, 18, 41);
                if (rub > 0.6) { int k = (int) ((rub - 0.6) * 22 + u(seed, x, z, 42) * 1.6); if (k > 0) { w.fill(x, y + 1, y + Math.min(k, 5), z, u(seed, x, z, 43) < 0.6 ? slab : v(Blocks.COBBLESTONE)); continue; } }
                // 停車格：鏽車與帳篷
                int cx = fd(x, 7), cz = fd(z, 14);
                long k = cz * 57L + s;
                double r = u(seed, cx, k, 44);
                int a = fm(x, 7) - 2, b = fm(z, 14) - 5;
                if (r < 0.16) car(w, x, y + 1, z, a, b, u(seed, cx, k, 45) < 0.7 ? m("corrugated_rust") : v(PAINT[ri(seed, cx, k, 46, PAINT.length)]), false, true, seed);
                else if (r < 0.21 && a >= 0 && a <= 4 && b >= 0 && b <= 4) {      // 帳篷
                    int hgt = 3 - Math.abs(a - 2);
                    w.set(x, y + hgt, z, v(ri(seed, cx, k, 47, 2) == 0 ? Blocks.GREEN_WOOL : Blocks.RED_WOOL));
                    if (a == 2 && b == 3 && u(seed, cx, k, 48) < 0.4) w.chest(x, y + 1, z, Direction.NORTH, h(seed, x, z, 49 + s));
                } else if (fm(z, 14) == 0 && px == 8 && s >= N - 2 && u(seed, cx, k, 50) < 0.1) {
                    BlockState d = door("stairwell");
                    if (d != null) { putDoor(w, x, y + 1, z, d); w.set(x, y + 3, z, SIGN); }
                } else if (r > 0.97 && a == 1) w.set(x, y + 1, z, grate);
            }
        }
    }

    /** 23 石化花園：地表是幾乎不透光的密林；底下是發著光的巨大「光穴」與古老遺跡；最深處是被巨樹根環繞的水庫「水之心」。 */
    static final class L23 extends Kit {
        static final int TOP = 170;
        final BlockState moss = v(Blocks.MOSS_BLOCK), wood = v(Blocks.DARK_OAK_WOOD), jungle = v(Blocks.JUNGLE_WOOD), leaves = leaf(Blocks.DARK_OAK_LEAVES), leaves2 = leaf(Blocks.JUNGLE_LEAVES),
                ruin = v(Blocks.MOSSY_STONE_BRICKS);

        L23() { super("level_23"); }

        static int surface(long seed, int x, int z) { return TOP + (int) (nn(seed, x, z, 48, 51) * 14); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, surface(seed, x, z) + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int top = surface(seed, x, z);
            int coreCeil = 74 + (int) (nn(seed, x, z, 30, 53) * 10), coreFloor = 8 + (int) (nn(seed, x, z, 22, 54) * 14);
            double open = nn(seed, x, z, 56, 55);
            int caveFloor = 98 + (int) (nn(seed, x, z, 26, 57) * 9), caveCeil = caveFloor + (int) ((open - 0.36) * 130);
            caveCeil = Math.min(caveCeil, 156);
            boolean cave = caveCeil > caveFloor + 3;
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, coreFloor, z, moss);
            w.fill(x, coreFloor + 1, 40, z, WATER);
            w.fill(x, coreCeil, cave ? caveFloor : top - 1, z, u(seed, x, z, 58) < 0.5 ? wood : jungle);
            if (cave) { w.set(x, caveFloor, z, moss); w.fill(x, caveCeil, top - 1, z, wood); }
            w.set(x, top, z, v(Blocks.PODZOL));
            // 深綠巨人：從水之心一路長到地表的巨樹；樹幹外側有可以爬的藤梯
            int gx = fd(x, 72) * 72 + 36, gz = fd(z, 72) * 72 + 36, dx = x - gx, dz = z - gz, d2 = dx * dx + dz * dz;
            if (d2 <= 25) { w.fill(x, 1, top + 46, z, wood); if (d2 <= 1) w.fill(x, top + 47, top + 50, z, leaves); return; }
            if (d2 <= 60) {                                                   // 樹幹旁的豎井
                if (dx == 0 && dz == 6 || dz == 0 && Math.abs(dx) == 6 || dx == 0 && dz == -6) {
                    for (int y = 41; y <= top; y++) w.set(x, y, z, ladder(dz == 6 ? Direction.SOUTH : dz == -6 ? Direction.NORTH : dx > 0 ? Direction.EAST : Direction.WEST));
                    return;
                }
                w.fill(x, 41, top, z, AIR);
                if (fm(top, 1) == 0 && d2 > 40) for (int y : new int[] {cave ? caveFloor : 98, top}) w.set(x, y, z, wood);   // 井口的木平台
                return;
            }
            if (d2 < 900 && u(seed, x, z, 59) < 0.85) w.fill(x, top + 34 + (int) (d2 / 90), top + 44 - (int) (d2 / 130), z, leaves);
            // 核心頂上垂下來的根與光
            if (u(seed, x, z, 60) < 0.02) w.fill(x, coreCeil - 3 - ri(seed, x, z, 61, 22), coreCeil - 1, z, u(seed, x, z, 62) < 0.3 ? v(Blocks.PEARLESCENT_FROGLIGHT) : v(Blocks.MANGROVE_ROOTS));
            if (u(seed, x, z, 63) < 0.004) w.set(x, coreFloor + 1, z, v(Blocks.SEA_LANTERN));
            if (cave) caves(w, x, z, caveFloor, caveCeil, seed);
            // 樹冠穹頂：密到幾乎沒有光線穿得過來
            if (nn(seed, x, z, 20, 75) < 0.8) w.fill(x, top + 34 - (int) (nn(seed, x, z, 11, 76) * 6), top + 37 + (int) (n(seed, x, z, 7, 77) * 3), z, u(seed, fd(x, 9), fd(z, 9), 78) < 0.5 ? leaves : leaves2);
            forest(w, x, z, top, seed);
        }

        void caves(Writer w, int x, int z, int lo, int hi, long seed) {
            double r = u(seed, x, z, 64);
            // 園丁之歉：像螢火蟲一樣、顏色各異的光
            if (r < 0.012) w.set(x, lo + 3 + ri(seed, x, z, 65, Math.max(1, hi - lo - 4)), z, v(r < 0.004 ? Blocks.OCHRE_FROGLIGHT : r < 0.008 ? Blocks.VERDANT_FROGLIGHT : Blocks.PEARLESCENT_FROGLIGHT));
            else if (r < 0.05) w.set(x, lo + 1, z, v(r < 0.03 ? Blocks.FERN : Blocks.BROWN_MUSHROOM));
            else if (r < 0.055) w.set(x, lo, z, v(Blocks.SHROOMLIGHT));
            if (lit(w, x, z, lo, hi, seed)) return;
            // 遺跡：古怪的金字塔，長滿苔
            int px = fd(x, 144) * 144 + 60, pz = fd(z, 144) * 144 + 100, m = Math.max(Math.abs(x - px), Math.abs(z - pz)), base = 100;
            if (m <= 15) {
                int peak = base + (15 - m) * 2 + 3;
                w.fill(x, lo, base, z, ruin);
                if (m >= 13 || m <= 1 && false) w.fill(x, base + 1, Math.min(peak, hi), z, ruin); else { w.fill(x, base + 1, Math.min(peak - 4, hi), z, AIR); w.fill(x, Math.min(peak - 3, hi), Math.min(peak, hi), z, ruin); }
                if (z < pz && Math.abs(x - px) <= 1 && m >= 13) w.fill(x, base + 1, base + 4, z, AIR);
                else if (m >= 13 && u(seed, x, z, 79) < 0.35) w.fill(x, Math.max(lo + 1, base - 1), Math.min(peak + 2, hi), z, v(u(seed, x, z, 80) < 0.7 ? Blocks.MANGROVE_ROOTS : Blocks.MUDDY_MANGROVE_ROOTS));     // 樹根纏著的門面
                if (m == 12 && u(seed, x, z, 66) < 0.4) w.fill(x, base + 1, base + 3, z, m("glyph_stone"));
                if (x == px && z == pz + 6) w.chest(x, base + 1, z, Direction.NORTH, h(seed, x, z, 67));
                if (m == 6 && Math.abs(x - px) == 6 && Math.abs(z - pz) == 6) w.set(x, base + 1, z, v(Blocks.VERDANT_FROGLIGHT));
                return;
            }
            tree(w, x, z, lo, 11, 12, 0.45, seed, 68, hi - 1);
        }

        /** 光穴裡自己發光的大樹與蘑菇（照片）。回傳 true = 這一柱被樹幹、菌柄佔了。 */
        boolean lit(Writer w, int x, int z, int lo, int hi, long seed) {
            int cx = fd(x, 40), cz = fd(z, 40), tx = cx * 40 + 12 + ri(seed, cx, cz, 91, 16), tz = cz * 40 + 12 + ri(seed, cx, cz, 92, 16), dx = x - tx, dz = z - tz;
            double d = Math.sqrt(dx * dx + dz * dz), k = u(seed, cx, cz, 93);
            if (k < 0.4) {
                int tip = Math.min(hi - 9, 98 + 26);
                if (tip < lo + 12) return false;
                if (d <= 1.5) { w.fill(x, lo + 1, tip + 2, z, v(Blocks.STRIPPED_BIRCH_WOOD)); if (d == 0) for (int y = lo + 4; y < tip; y += 5) w.set(x + 0, y, z, v(Blocks.OCHRE_FROGLIGHT)); return true; }
                double a = Math.atan2(dz, dx) * 5 / Math.PI;
                if (d < 9 && Math.abs(a - Math.round(a)) * d < 1.1) w.set(x, tip - 7 + (int) d, z, v(Blocks.STRIPPED_BIRCH_WOOD));
                if (d > 2.5 && d < 11) { double q = n(seed, x, z, 4, 94); int y = tip + 1 + (int) (3 - Math.abs(d - 6) * 0.6); if (q > 0.42) w.fill(x, y, y + 2, z, u(seed, x, z, 95) < 0.16 ? v(Blocks.OCHRE_FROGLIGHT) : leaf(Blocks.OAK_LEAVES)); }
            } else if (k < 0.85) {
                int t = 5 + ri(seed, cx, cz, 96, 9), r = 3 + t / 4;
                if (lo + t + 3 >= hi) return false;
                if (d < 0.5 || d < 1.5 && t > 9) { w.fill(x, lo + 1, lo + t, z, v(Blocks.MUSHROOM_STEM)); return true; }
                if (d <= r + 0.4) { int y = lo + t + 1 + (int) ((r - d) * 0.55); w.fill(x, y - 1, y, z, u(seed, x, z, 97) < 0.22 ? v(Blocks.VERDANT_FROGLIGHT) : v(Blocks.BROWN_MUSHROOM_BLOCK)); }
            }
            return false;
        }

        void forest(Writer w, int x, int z, int top, long seed) {
            if (tree(w, x, z, top, 7, 26, 0.85, seed, 71, 255)) return;
            double r = u(seed, x, z, 74);
            if (r < 0.12) w.set(x, top + 1, z, v(r < 0.08 ? Blocks.FERN : Blocks.SHORT_GRASS));
        }

        boolean tree(Writer w, int x, int z, int base, int cell, int height, double p, long seed, int salt, int cap) {
            boolean trunk = false;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                int cx = fd(x, cell) + i, cz = fd(z, cell) + j;
                if (u(seed, cx, cz, salt) > p) continue;
                int tx = cx * cell + 1 + ri(seed, cx, cz, salt + 1, cell - 2), tz = cz * cell + 1 + ri(seed, cx, cz, salt + 2, cell - 2), dx = x - tx, dz = z - tz, d = dx * dx + dz * dz;
                int hh = height * 2 / 3 + ri(seed, tx, tz, salt, height / 2), kind = ri(seed, tx, tz, salt + 1, 4);
                if (d == 0) { w.fill(x, base + 1, Math.min(cap, base + hh), z, v(kind == 0 && ri(seed, tx, tz, salt + 9, 3) == 0 ? Blocks.BIRCH_LOG : kind == 0 ? Blocks.DARK_OAK_LOG : kind == 1 ? Blocks.SPRUCE_LOG : kind == 2 ? Blocks.MANGROVE_LOG : Blocks.OAK_LOG)); trunk = true; }
                else if (d <= 14) { int k = d / 5; if (base + hh - 3 < cap) w.fill(x, base + hh - 3 + k, Math.min(cap, base + hh + 2 - k), z, kind == 1 ? leaf(Blocks.SPRUCE_LEAVES) : kind == 3 ? leaf(Blocks.OAK_LEAVES) : leaves2); }
            }
            return trunk;
        }
    }

    /** 24 月球：塑膠比例模型，表面是三十公尺厚的鉛灰色油漆；環形山；B.N.T.G. 的「藍洞」塑膠礦場是唯一的出口。 */
    static final class L24 extends Kit {
        static final int R = 320;
        final BlockState paint = m("moon_paint"), plastic = m("moon_plastic");

        L24() { super("level_24"); }

        static int top(long seed, int x, int z) {
            double y = F + 34 + nn(seed, x, z, 90, 81) * 14 + n(seed, x, z, 9, 83) * 1.6;
            for (int k = 0; k < 2; k++) {
                int c = k == 0 ? 34 : 120, cx = fd(x, c), cz = fd(z, c);
                for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                    long s = seed + k * 77;
                    if (u(s, cx + i, cz + j, 84) > 0.6) continue;
                    double r = c * (0.12 + 0.24 * u(s, cx + i, cz + j, 85)), dx = x - (cx + i) * c - c * u(s, cx + i, cz + j, 86), dz = z - (cz + j) * c - c * u(s, cx + i, cz + j, 87), d = Math.sqrt(dx * dx + dz * dz) / r;
                    if (d < 1) y -= r * 0.42 * (1 - d * d); else if (d < 1.35) y += r * 0.14 * (1.35 - d) / 0.35;
                }
            }
            return (int) y;
        }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, top(seed, x, z) + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int y = top(seed, x, z), mx = fd(x, R) * R + R / 2, mz = fd(z, R) * R + R / 2, dx = x - mx, dz = z - mz;
            double d = Math.sqrt(dx * dx + dz * dz);
            int pad = F + 40;
            if (d < 46) y = d < 34 ? pad : (int) (pad + (y - pad) * (d - 34) / 12);
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y - 12, z, plastic);
            w.fill(x, Math.max(1, y - 11), y, z, paint);
            if (Math.abs(dz) <= 2 && dx > 22 && dx < R / 2 || Math.abs(dz) <= 2 && dx < -R / 2 + 1) w.set(x, y, z, ModBlocks.st(ModBlocks.CONCRETE_FLOOR));   // 通往礦場正門的路
            if (dx > 34 && Math.abs(dz) == 3 && fm(x, 16) == 0) { w.fill(x, y + 1, y + 4, z, v(Blocks.IRON_BARS)); w.set(x, y + 5, z, v(Blocks.SEA_LANTERN)); }
            if (d < 23) hole(w, x, z, dx, dz, d, pad, seed);
            else if (u(seed, x, z, 88) < 0.0007) w.set(x, y + 1, z, paint);
        }

        /** 藍洞：一圈往下的坑道，坑底是 B.N.T.G. 塑膠工場的門。 */
        void hole(Writer w, int x, int z, int dx, int dz, double d, int pad, long seed) {
            int bottom = pad - 30;
            double ang = (Math.atan2(dz, dx) + Math.PI) / (2 * Math.PI);
            if (d > 15.5) {                                                    // 螺旋坡道，兩圈到底
                for (int lap = 0; lap < 2; lap++) { int ry = pad - (int) ((ang + lap) * 15); w.fill(x, ry + 1, ry + 5, z, AIR); if (lap == 1 || ry < pad) w.set(x, ry, z, v(Blocks.LIGHT_BLUE_TERRACOTTA)); }
                if (d < 16.6 && fm((int) (ang * 48), 4) == 0) w.set(x, pad - (int) (ang * 15) + 1, z, v(Blocks.SOUL_LANTERN));
                return;
            }
            w.fill(x, bottom + 1, pad, z, AIR);
            w.set(x, bottom, z, v(Blocks.LIGHT_BLUE_CONCRETE));
            if (d > 14.5) w.fill(x, bottom + 1, pad, z, u(seed, x, z, 89) < 0.8 ? v(Blocks.AIR) : v(Blocks.BLUE_ICE));
            if (Math.abs(dx) <= 5 && dz >= -13 && dz <= -9) {                  // 工場正門
                boolean front = dz == -9;
                w.fill(x, bottom + 1, bottom + 7, z, ModBlocks.st(ModBlocks.INDUSTRIAL_PANEL));
                if (front && Math.abs(dx) <= 4) w.set(x, bottom + 6, z, ModBlocks.st(ModBlocks.NEON_CYAN));
                if (front && Math.abs(dx) == 2) { BlockState k = door("metal"); if (k != null) putDoor(w, x, bottom + 1, z, k); w.set(x, bottom + 3, z, SIGN); }
            }
            if (dx == 7 && dz == 3) w.chest(x, bottom + 1, z, Direction.WEST, h(seed, x, z, 90));
            if (dx == 0 && dz == 8) w.set(x, bottom, z, v(Blocks.SEA_LANTERN));
        }
    }

    /** 25 四分之一樞紐：栗色高牆、有回音的大房間，塞滿積灰的街機，絕大多數都被砸壞；還亮著的能把你送到別層。 */
    static final class L25 extends Kit {
        static final int C = 52, H = 15;
        final BlockState wall = m("maroon_wall"), carpet = m("arcade_carpet"), black = ModBlocks.st(ModBlocks.BLACK_PLASTER);

        L25() { super("level_25"); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int ox = fm(x, C), oz = fm(z, C), cx = fd(x, C), cz = fd(z, C);
            double kind = u(seed, cx, cz, 101);
            boolean side = kind < 0.22;                                       // 不起眼的次要區域：矮一點、空蕩蕩、有箱子和舊鍋爐
            int hh = side ? 10 : H;
            w.set(x, F - 1, z, black);
            w.set(x, F, z, side ? ModBlocks.st(ModBlocks.CONCRETE_FLOOR) : carpet);
            w.fill(x, F + hh, F + H + 1, z, black);
            if (wall(x, z, C, 2, 10, 0.86, seed, 102)) {
                w.fill(x, F + 1, F + hh - 1, z, wall);
                if (!side) w.set(x, F + 9, z, fm(x + z, 26) < 13 ? ModBlocks.st(ModBlocks.NEON_PINK) : ModBlocks.st(ModBlocks.NEON_CYAN));
                return;
            }
            if (ox < 2 || oz < 2) { w.fill(x, F + 8, F + hh - 1, z, wall); return; }
            if (side) {
                if (fm(x, 13) == 6 && fm(z, 13) == 6 && u(seed, x, z, 104) < 0.5) w.set(x, F + hh, z, BULB);
                if (oz >= 40 && oz <= 45 && fm(ox, 16) >= 6 && fm(ox, 16) <= 9) { w.fill(x, F + 1, F + 5, z, fm(ox, 16) == 6 || oz == 40 ? v(Blocks.WAXED_CUT_COPPER) : v(Blocks.IRON_BLOCK)); return; }
                if (u(seed, x, z, 105) < 0.002) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 106));
                return;
            }
            if (fm(x, 11) == 5 && fm(z, 11) == 5) { double l = u(seed, x, z, 107); if (l < 0.45) { w.set(x, F + H - 1, z, l < 0.1 ? FLICKER : BULB); w.set(x, F + 6, z, glow(9)); } }
            // 一排排背對背的街機
            int row = fm(oz - 5, 7);
            if (ox < 6 || ox > 46 || oz < 5 || oz > 46 || row > 1 || fm(ox, 13) < 3) return;
            double r = u(seed, x, z, 108);
            if (r < 0.14) return;
            Direction face = row == 0 ? Direction.NORTH : Direction.SOUTH;
            boolean on = r > 0.985;
            if (r < 0.2) { w.set(x, F + 1, z, m(CABINETS[ri(seed, x, z, 109, 3)]).setValue(dev.backrooms.block.ArcadeBlock.FACING, Direction.from2DDataValue(ri(seed, x, z, 110, 4)))); return; }
            arcade(w, x, F + 1, z, CABINETS[ri(seed, fd(x, 4), z, 109, 3)], face, on);
            if (on) w.set(x, F + 3, z, ModBlocks.st(ModBlocks.NEON_GREEN));       // M.E.G. 的標記
        }
    }

    /** 26 享樂號汽船 =)：綠霧裡的大洋遊輪。甲板上一片狼藉；船艙往下是無邊無際的派對房迷宮。 */
    static final class L26 extends Kit {
        static final int R = 448, LEN = 76, SEA = 54, DECK = 64, LOW = 18, H = 11;
        final BlockState hull = m("ship_hull"), deck = m("bloody_deck"), orange = m("party_wall"), carpet = m("party_carpet");

        L26() { super("level_26"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + R / 2 - 58, DECK + 1, fd(z, R) * R + R / 2); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = x - fd(x, R) * R - R / 2, dz = z - fd(z, R) * R - R / 2;
            maze(w, x, z, seed);
            w.fill(x, LOW + H + 1, LOW + H + 5, z, hull);
            w.fill(x, LOW + H + 6, SEA, z, WATER);
            int half = dx > 45 ? 12 - (dx - 45) * (dx - 45) / 80 : dx < -66 ? 12 - (-66 - dx) / 2 : 12;
            if (Math.abs(dx) <= LEN && half >= 0 && Math.abs(dz) <= half) ship(w, x, z, dx, dz, half, seed);
        }

        void ship(Writer w, int x, int z, int dx, int dz, int half, long seed) {
            int az = Math.abs(dz);
            boolean side = az == half || Math.abs(dx) == LEN;
            w.fill(x, 44, DECK - 1, z, AIR);
            w.set(x, 44, z, hull);
            w.set(x, DECK - 9, z, carpet);
            w.set(x, DECK, z, deck);
            if (side) {
                for (int y = 44; y <= DECK; y++) w.set(x, y, z, y == SEA - 1 || y == SEA ? v(Blocks.RED_CONCRETE) : y == DECK - 5 && fm(dx, 5) == 0 ? v(Blocks.LIGHT_BLUE_STAINED_GLASS) : hull);
                w.set(x, DECK + 1, z, v(Blocks.IRON_BARS));
            } else {
                w.fill(x, 45, DECK - 10, z, AIR);
                // 內部大廳：派對過後
                if (fm(dx, 9) == 0 && az <= 6) w.set(x, DECK - 1, z, v(Blocks.OCHRE_FROGLIGHT));
                if (fm(dx, 12) >= 4 && fm(dx, 12) <= 7 && az >= 4 && az <= 5 && az < half - 2) w.set(x, DECK - 8, z, m("table_party"));
                if (fm(dx, 12) >= 4 && fm(dx, 12) <= 7 && az == 6 && az < half - 1) w.set(x, DECK - 8, z, seat("seat_party", dz > 0 ? Direction.NORTH : Direction.SOUTH));
            }
            // 上層建築：兩層船艙 + 駕駛台 + 煙囪
            for (int t = 0; t < 3; t++) {
                int x0 = -44 + t * 8, x1 = 30 - t * 9, hw = 9 - t * 2, y = DECK + 1 + t * 6;
                if (dx < x0 || dx > x1 || az > hw) continue;
                boolean e = dx == x0 || dx == x1 || az == hw;
                w.set(x, y + 5, z, hull);
                if (e) { for (int i = 0; i < 5; i++) w.set(x, y + i, z, (i == 2 || i == 3) && fm(dx, 4) != 0 ? v(Blocks.GRAY_STAINED_GLASS) : hull); if (fm(dx, 14) == 0 && az == hw || dz == 0) w.fill(x, y, y + 2, z, AIR); }
                else {
                    if (fm(dx, 7) == 0 && az > 3) w.fill(x, y, y + 4, z, orange);
                    else if (u(seed, x, z, 121 + t) < 0.04) w.set(x, y, z, u(seed, x, z, 124) < 0.5 ? m("table_party") : seat("seat_party", Direction.from2DDataValue(ri(seed, x, z, 125, 4))));
                    else if (u(seed, x, z, 126 + t) < 0.004) w.chest(x, y, z, Direction.NORTH, h(seed, x, z, 129 + t));
                    if (fm(dx, 7) == 3 && dz == 0) w.set(x, y + 4, z, v(Blocks.OCHRE_FROGLIGHT));
                }
            }
            if ((dx + 8) * (dx + 8) + dz * dz <= 14 && true) w.fill(x, DECK + 19, DECK + 32, z, v((dx + 8) * (dx + 8) + dz * dz <= 5 ? Blocks.AIR : Blocks.RED_CONCRETE));
            // 上層甲板的腥紅色水池
            if (dx > 36 && dx < 54 && az < Math.min(6, half - 3)) { w.set(x, DECK, z, half(Blocks.RED_NETHER_BRICK_SLAB, false)); if (u(seed, x, z, 131) < 0.1) w.set(x, DECK + 1, z, v(Blocks.BONE_BLOCK)); }
            // 電梯井：從甲板直達底下的派對迷宮
            for (int k : new int[] {-52, 34, 60}) {
                int ex = dx - k;
                if (Math.abs(ex) > 2 || az > 2) continue;
                boolean shell = Math.abs(ex) == 2 || az == 2;
                w.fill(x, LOW + H, DECK - 1, z, shell ? hull : AIR);
                if (shell && dz == 2 && ex == 0) { w.fill(x, DECK - 8, DECK - 7, z, AIR); }
                if (!shell) { w.set(x, DECK, z, ex == 0 && dz == -1 ? AIR : deck); w.fill(x, LOW + 1, LOW + H, z, AIR); }
                if (ex == 0 && dz == -1) for (int y = LOW + 1; y <= DECK; y++) w.set(x, y, z, ladder(Direction.SOUTH));
                if (ex == 0 && dz == -2) w.fill(x, LOW + 1, DECK - 1, z, hull);
                if (shell && dz == -2 && ex != 0) w.set(x, DECK + 1, z, v(Blocks.IRON_BARS));
            }
        }

        /** 下層甲板：無數的派對室與走廊。 */
        void maze(Writer w, int x, int z, long seed) {
            int c = 22, ox = fm(x, c), oz = fm(z, c), cx = fd(x, c), cz = fd(z, c), top = LOW + H;
            w.set(x, 0, z, BEDROCK);
            w.set(x, LOW - 1, z, hull);
            w.set(x, LOW, z, carpet);
            w.set(x, top, z, fm(ox, 7) == 4 && fm(oz, 7) == 4 ? (u(seed, x, z, 132) < 0.3 ? FLICKER : LAMP) : ModBlocks.st(ModBlocks.CEILING_TILE));
            if (wall(x, z, c, 1, 4, 0.82, seed, 133)) {
                w.fill(x, LOW + 1, top - 1, z, orange);
                double p = u(seed, x, z, 135);
                if (p < 0.05) w.set(x, LOW + 2, z, m(p < 0.012 ? "party_poster_reversed" : "party_poster"));
                return;
            }
            if (ox == 0 || oz == 0) { w.fill(x, LOW + 5, top - 1, z, orange); return; }
            double r = u(seed, cx, cz, 136);
            if (r < 0.5 && oz >= 6 && oz <= 15) {                               // 長桌
                int a = fm(ox, 10);
                if (a >= 4 && a <= 5) w.set(x, LOW + 1, z, m("table_party"));
                else if ((a == 3 || a == 6) && fm(oz, 2) == 0) w.set(x, LOW + 1, z, seat("seat_party", a == 3 ? Direction.EAST : Direction.WEST));
            } else if (r < 0.62) { double q = u(seed, x, z, 137); if (q < 0.25) w.fill(x, LOW + 1, LOW + 1 + ri(seed, x, z, 138, 3), z, v(q < 0.12 ? Blocks.BONE_BLOCK : Blocks.BROWN_WOOL)); }  // 「垃圾」
            // 氣球
            if (u(seed, x, z, 139) < 0.012) w.set(x, top - 1, z, v(new net.minecraft.world.level.block.Block[] {Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.LIME_WOOL}[ri(seed, x, z, 140, 4)]));
            if (u(seed, x, z, 141) < 0.0012) w.chest(x, LOW + 1, z, Direction.NORTH, h(seed, x, z, 142));
        }
    }

    /** 27 岩體泉：小小的石灰岩溫泉洞穴。角落的瀑布旁有樓梯，沿著流出的隧道走就會回到你來的地方。 */
    static final class L27 extends Kit {
        static final int R = 160;
        final BlockState rock = m("limestone");

        L27() { super("level_27"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + 80, F + 1, fd(z, R) * R + 80 + 17); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, R) - 80, dz = fm(z, R) - 80;
            double d = Math.sqrt(dx * dx + dz * dz) + n(seed, x, z, 7, 151) * 4;
            boolean tunnel = Math.abs(dz) <= 2 && dx > 18 && dx <= 74;
            if (d > 28 && !(Math.abs(dz) <= 4 && dx > 0 && dx <= 76)) return;
            w.fill(x, F - 6, F + 26, z, rock);
            if (d < 24) {
                int roof = F + 6 + (int) ((24 - d) * 0.75);
                w.fill(x, F + 1, roof, z, AIR);
                double stal = u(seed, x, z, 152);
                if (stal < 0.05) w.fill(x, roof - (int) (stal * 60), roof, z, rock);
                if (d < 14) { int deep = d < 8 ? 3 : 1; w.fill(x, F - deep + 1, F, z, WATER); if (u(seed, x, z, 153) < 0.09) w.set(x, F - deep, z, v(Blocks.SEA_LANTERN)); }
                // 照片：石壁一半被打成藍色、一半是溫暖的黃光，全映在水裡
                double hue = n(seed, x, z, 13, 154);
                if (d > 21.5 && u(seed, x, z, 155) < 0.09) { int hy = F + 2 + ri(seed, x, z, 156, 4); w.set(x, hy, z, hue > 0.5 ? v(Blocks.SEA_LANTERN) : v(Blocks.OCHRE_FROGLIGHT)); w.fill(x, F + 1, hy - 1, z, rock); }
                if (d > 14 && d < 21 && fm(x, 5) == 2 && fm(z, 5) == 2) w.set(x, F + 4, z, glow(11));
                // 流石：從洞頂披掛下來的方解石
                if (d > 15 && n(seed, x, z, 5, 157) > 0.68) w.fill(x, F + 4 + (int) ((n(seed, x, z, 3, 158)) * 5), roof, z, v(hue > 0.5 ? Blocks.CALCITE : Blocks.DRIPSTONE_BLOCK));
                // 兩道微型瀑布
                int az = Math.abs(dz);
                if (dx <= -10 && dx >= -15 && az >= 6 && az <= 10) { if (dx == -10) { if (az == 8) w.fill(x, F + 1, F + 8, z, WATER.setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 8)); } else if (dx < -11 || az != 8) w.fill(x, F + 1, F + 9 - Math.abs(az - 8), z, rock); else { w.fill(x, F + 1, F + 7, z, rock); w.set(x, F + 8, z, WATER); w.set(x, F + 9, z, rock); } }
                if (fm(x, 7) == 3 && fm(z, 7) == 3 && d < 22) { w.set(x, roof + 1, z, v(Blocks.SHROOMLIGHT)); if (d > 15) w.set(x, F + 5, z, glow(9)); }
            }
            if (tunnel) {
                int up = Math.min(5, Math.max(0, (dx - 16) / 2));              // 瀑布旁的樓梯
                w.fill(x, F + up + 1, F + up + 6, z, AIR);
                w.set(x, F + up, z, dz == 0 ? (dx < 28 ? rock : WATER) : rock);
                if (dz == 0 && dx >= 28) w.set(x, F + up - 1, z, rock);
                if (dx == 74) w.fill(x, F + up + 1, F + up + 6, z, BLACK);
                if (Math.abs(dz) == 2 && fm(dx, 14) == 0) w.set(x, F + up + 1, z, v(Blocks.LANTERN));
            }
        }
    }

    /** 28 終末美德：陰天下的藍色草原。外圍群山、柏油般的活體深淵；中央有嵐石要塞，遠處六塊立石圍成圓環；沒有雨，只有閃電。 */
    static final class L28 extends Kit {
        static final int R = 640;
        final BlockState brick = v(Blocks.POLISHED_BLACKSTONE_BRICKS), slate = v(Blocks.DEEPSLATE_TILES), tar = m("tar");

        L28() { super("level_28"); }

        static double ring(int dx, int dz) { return Math.max(Math.abs(dx), Math.abs(dz)) * 0.5 + Math.sqrt(dx * dx + dz * dz) * 0.5; }

        static int top(long seed, int x, int z) {
            int dx = fm(x, R) - R / 2, dz = fm(z, R) - R / 2;
            double d = ring(dx, dz), y = F + 6 + nn(seed, x, z, 60, 161) * 8;
            if (d > 200) y += Math.min(1, (d - 200) / 60) * (18 + nn(seed, x, z, 44, 163) * 70);
            int[] flat = {90, 0, 34, -80, 60, 18};
            for (int i = 0; i < 6; i += 3) { double q = Math.sqrt(Math.pow(dx - flat[i], 2) + Math.pow(dz - flat[i + 1], 2)); if (q < flat[i + 2] + 14) { double k = Math.max(0, (q - flat[i + 2]) / 14); y = (F + 10) * (1 - k) + y * k; } }
            return (int) y;
        }

        static double pool(long seed, int x, int z) {
            int cx = fd(x, 104), cz = fd(z, 104);
            if (u(seed, cx, cz, 165) > 0.55) return 9;
            double r = 5 + 9 * u(seed, cx, cz, 166), dx = x - cx * 104 - 52, dz = z - cz * 104 - 52;
            return Math.sqrt(dx * dx + dz * dz) / r;
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int px = fd(x, R) * R + R / 2 - 30 + fm(x, 40), pz = fd(z, R) * R + R / 2 - 50 + fm(z, 40); return at(px, top(seed, px, pz) + 1, pz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int y = top(seed, x, z), dx = fm(x, R) - R / 2, dz = fm(z, R) - R / 2;
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y - 3, z, STONE);
            w.fill(x, y - 2, y - 1, z, DIRT);
            w.set(x, y, z, y > F + 44 ? STONE : GRASS);
            int fx = dx - 90, fz = dz, fm = Math.max(Math.abs(fx), Math.abs(fz));
            if (fm <= 26) { fortress(w, x, z, fx, fz, fm, F + 10, seed); return; }
            int sx = dx + 80, sz = dz - 60;
            for (int k = 0; k < 6; k++) {                                     // 嵐石環陣
                int px = (int) Math.round(Math.cos(k * Math.PI / 3) * 13), pz = (int) Math.round(Math.sin(k * Math.PI / 3) * 13);
                if (Math.abs(sx - px) <= 1 && Math.abs(sz - pz) <= 1) { w.fill(x, y + 1, y + 9 + ri(seed, x, z, 167, 3), z, slate); if (sx == px || sz == pz) w.set(x, y + 4, z, v(Blocks.CRYING_OBSIDIAN)); return; }
            }
            double p = pool(seed, x, z);
            if (p < 1 && ring(dx, dz) > 120) { w.set(x, y - 2, z, BLACK); w.fill(x, y - 1, y, z, tar); w.fill(x, y + 1, y + 1, z, AIR); return; }
            if (p < 1.25 && ring(dx, dz) > 120) { w.set(x, y, z, BLACK); return; }
            double r = u(seed, x, z, 168);
            if (y <= F + 44 && r < 0.4) w.set(x, y + 1, z, v(r < 0.32 ? Blocks.SHORT_GRASS : Blocks.FERN));
            else if (r < 0.4004 && r > 0.4) w.chest(x, y + 1, z, Direction.SOUTH, h(seed, x, z, 169));
        }

        void fortress(Writer w, int x, int z, int fx, int fz, int fm, int y, long seed) {
            w.set(x, y, z, brick);
            boolean tower = Math.abs(fx) >= 20 && Math.abs(fz) >= 20;
            if (tower) {
                boolean e = fm == 26 || Math.abs(fx) == 20 || Math.abs(fz) == 20;
                if (e) w.fill(x, y + 1, y + 26 + (fm(fx + fz, 2) == 0 ? 1 : 0), z, brick); else { w.set(x, y + 12, z, slate); w.set(x, y + 24, z, slate); }
                if ((Math.abs(fx) == 20 && Math.abs(fz) == 23) ) w.fill(x, y + 1, y + 3, z, AIR);
                if (Math.abs(fx) == 23 && Math.abs(fz) == 23) w.set(x, y + 11, z, v(Blocks.SOUL_LANTERN).setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
                return;
            }
            if (fm >= 24) { boolean gate = fx < 0 && Math.abs(fz) <= 2; w.fill(x, gate ? y + 7 : y + 1, y + 14 + (fm == 26 && fm(fx + fz, 2) == 0 ? 1 : 0), z, brick); return; }
            // 主堡
            if (fx >= 0 && fx <= 20 && Math.abs(fz) <= 14) {
                boolean e = fx == 0 || fx == 20 || Math.abs(fz) == 14;
                w.set(x, y + 20, z, slate);
                if (e) {
                    w.fill(x, y + 1, y + 19, z, brick);
                    if (fx == 0 && Math.abs(fz) <= 1) w.fill(x, y + 1, y + 5, z, AIR);
                    if (Math.abs(fz) == 14 && fm(fx, 5) == 2) w.fill(x, y + 8, y + 14, z, v(Blocks.PURPLE_STAINED_GLASS));
                    if (fx == 20 && Math.abs(fz) == 6) { BlockState d = door("dark_wood"); if (d != null) putDoor(w, x, y + 1, z, d); }
                } else {
                    w.set(x, y, z, Math.abs(fz) <= 1 ? v(Blocks.PURPLE_WOOL) : slate);
                    if (fm(fx, 6) == 3 && Math.abs(fz) == 9) w.fill(x, y + 1, y + 19, z, brick);
                    if (fm(fx, 6) == 3 && Math.abs(fz) == 7) w.set(x, y + 1, z, v(Blocks.SOUL_LANTERN));     // 檯燈
                    if (fx == 17 && fz == 11) w.chest(x, y + 1, z, Direction.WEST, h(seed, x, z, 170));
                }
                return;
            }
            // 鐵匠鋪
            if (fx >= -18 && fx <= -9 && fz >= 10 && fz <= 19) {
                boolean e = fx == -18 || fx == -9 || fz == 10 || fz == 19;
                w.set(x, y + 7, z, v(Blocks.DARK_OAK_PLANKS));
                if (e) { if (!(fz == 10 && fx >= -15 && fx <= -12)) w.fill(x, y + 1, y + 6, z, slate); }
                else if (fz == 18 && fx >= -15 && fx <= -12) { w.set(x, y + 1, z, v(Blocks.BLAST_FURNACE).setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT, true)); w.fill(x, y + 2, y + 6, z, v(Blocks.BRICKS)); }
                else if (fx == -11 && fz == 14) w.set(x, y + 1, z, v(Blocks.ANVIL));
            }
        }
    }

    /** 29 海波利亞：汪洋中的島國。懸崖海岸、碼頭與瞭望塔（外圈），一圈高山，山裡是河流、農田與小鎮（內圈）。 */
    static final class L29 extends Kit {
        static final int R = 1536;

        L29() { super("level_29"); }

        static double[] land(long seed, int x, int z) {
            int dx = x - fd(x, R) * R - R / 2, dz = z - fd(z, R) * R - R / 2;
            double d = Math.sqrt(dx * dx + dz * dz) + (nn(seed, x, z, 70, 181) - 0.5) * 60, y;
            if (d > 300) y = F - 14 + Math.max(0, 14 - (d - 300) * 1.4);
            else if (d > 200) y = F + 6 + nn(seed, x, z, 40, 183) * 12 * Math.min(1, (d - 200) / 40 + 0.4);
            else if (d > 130) y = F + 6 + Math.sin((d - 130) / 70 * Math.PI) * (46 + nn(seed, x, z, 34, 185) * 40);
            else y = F + 6;
            double river = Math.abs(dz - Math.sin(dx / 38.0) * 26);
            if (d < 300 && dx > -20 && river < 7 + dx * 0.012) { y = Math.min(y, river < 5 + dx * 0.012 ? F - 3 : F + 1 + (river - 5) ); d = Math.min(d, 129); return new double[] {y, 128, dx, dz}; }
            return new double[] {y, d, dx, dz};
        }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + R / 2 - 318, F + 2, fd(z, R) * R + R / 2); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            double[] l = land(seed, x, z);
            int y = (int) l[0], dx = (int) l[2], dz = (int) l[3];
            double d = l[1];
            w.set(x, 0, z, BEDROCK);
            w.fill(x, 1, y - 3, z, STONE);
            w.fill(x, Math.max(1, y - 2), y, z, d > 290 ? v(Blocks.SAND) : y > F + 34 ? STONE : DIRT);
            if (y < F) w.fill(x, y + 1, F, z, WATER);
            if (dx > -336 && dx < -270 && Math.abs(dz) <= 4) {                 // 流浪者上岸的船塢
                if (dx < -290) { w.set(x, F + 1, z, v(Blocks.DARK_OAK_PLANKS)); if (Math.abs(dz) == 4 && fm(x, 6) == 0) { w.fill(x, F - 13, F + 3, z, v(Blocks.DARK_OAK_LOG)); w.set(x, F + 4, z, v(Blocks.LANTERN)); } if (dx == -300 && dz == 3) w.chest(x, F + 2, z, Direction.NORTH, h(seed, x, z, 187)); return; }
                for (int k = F + 2; k < F + 10; k++) w.set(x, k, z, AIR);
                int step = F + 1 + (dx + 290) / 3; w.fill(x, F + 1, Math.min(step, y), z, v(Blocks.DARK_OAK_PLANKS));
                return;
            }
            if (y < F || d > 290) return;
            if (y <= F + 34) w.set(x, y, z, GRASS);
            if (d > 200) {                                                     // 外圈：小棚屋、瞭望塔、樹
                int cx = fd(x, 56), cz = fd(z, 56), a = fm(x, 56) - 20, b = fm(z, 56) - 20;
                if (u(seed, cx, cz, 188) < 0.35 && a >= 0 && a <= 6 && b >= 0 && b <= 6) { tower(w, x, z, a, b, y, F + 18, seed); return; }
            } else if (d < 118 && Math.abs(dx) + Math.abs(dz) < 150) { valley(w, x, z, y, seed); return; }
            if (y < F + 40) Outdoor2.tree(w, x, z, y, 9, 11, d > 200 ? 0.3 : 0.5, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 190, (px, pz) -> (int) land(seed, px, pz)[0]);
        }

        void tower(Writer w, int x, int z, int a, int b, int y, int deck, long seed) {
            boolean leg = (a == 0 || a == 6) && (b == 0 || b == 6), e = a == 0 || a == 6 || b == 0 || b == 6;
            if (leg) w.fill(x, y + 1, deck + 5, z, v(Blocks.DARK_OAK_LOG));
            else if (a == 3 && b == 1) { for (int k = y + 1; k <= deck; k++) w.set(x, k, z, ladder(Direction.SOUTH)); return; }
            else if (a == 3 && b == 0) w.fill(x, y + 1, deck, z, v(Blocks.DARK_OAK_PLANKS));
            w.set(x, deck, z, v(Blocks.DARK_OAK_PLANKS));
            if (e && !leg) w.set(x, deck + 1, z, v(Blocks.DARK_OAK_FENCE));
            w.set(x, deck + 6, z, v(Blocks.DARK_OAK_PLANKS));
            if (a == 5 && b == 5) w.set(x, deck + 1, z, v(Blocks.LANTERN));
        }

        /** 內圈：農田與木造小鎮。 */
        void valley(Writer w, int x, int z, int y, long seed) {
            int cx = fd(x, 18), cz = fd(z, 18), a = fm(x, 18), b = fm(z, 18);
            if (y != F + 6) return;
            if (a < 3 || b < 3) { w.set(x, y, z, v(Blocks.DIRT_PATH)); if (a == 0 && b == 0) { w.fill(x, y + 1, y + 3, z, v(Blocks.SPRUCE_FENCE)); w.set(x, y + 4, z, v(Blocks.LANTERN)); } return; }
            double k = u(seed, cx, cz, 193);
            if (k < 0.45) {                                                    // 田
                if (a == 10) { w.set(x, y, z, WATER); return; }
                w.set(x, y, z, v(Blocks.FARMLAND).setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7));
                w.set(x, y + 1, z, (k < 0.2 ? v(Blocks.WHEAT) : k < 0.33 ? v(Blocks.CARROTS) : v(Blocks.POTATOES)).setValue(net.minecraft.world.level.block.CropBlock.AGE, 3 + ri(seed, x, z, 194, 5)));
            } else if (k < 0.85 && a >= 5 && a <= 15 && b >= 5 && b <= 14) {   // 屋子
                boolean e = a == 5 || a == 15 || b == 5 || b == 14;
                int roof = y + 6 + Math.min(b - 4, 15 - b);
                w.set(x, y, z, v(Blocks.SPRUCE_PLANKS));
                w.set(x, roof, z, v(Blocks.DARK_OAK_PLANKS));
                if (e) {
                    w.fill(x, y + 1, roof - 1, z, (a == 5 || a == 15) && (b == 5 || b == 14) ? v(Blocks.SPRUCE_LOG) : v(Blocks.SPRUCE_PLANKS));
                    if (fm(a + b, 4) == 1) w.fill(x, y + 2, y + 3, z, v(Blocks.GLASS));
                    if (b == 5 && a == 10) w.fill(x, y + 1, y + 2, z, AIR);
                } else if (a == 7 && b == 12) w.set(x, y + 1, z, v(Blocks.CRAFTING_TABLE));
                else if (a == 8 && b == 12) w.set(x, y + 1, z, v(Blocks.FURNACE));
                else if (a == 13 && b == 12 && u(seed, cx, cz, 195) < 0.5) w.chest(x, y + 1, z, Direction.NORTH, h(seed, x, z, 196));
                else if (a == 10 && b == 10) w.set(x, y + 1, z, m("table_wood"));
                else if (a == 11 && b == 10) w.set(x, y + 1, z, seat("seat_wood", Direction.WEST));
                else if (a == 10 && b == 9) w.set(x, roof - 1, z, v(Blocks.LANTERN).setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
            }
        }
    }

    /** 30 抽離現實：巨大的白天天空盒，漂著成群平坦的草島（草皮下是礫石與岩塊）；島與島之間有細細的橋。 */
    static final class L30 extends Kit {
        static final int C = 176, Y = 110;

        L30() { super("level_30"); }

        static int[] isle(long seed, int cx, int cz) { return new int[] {cx * C + 60 + ri(seed, cx, cz, 201, 56), cz * C + 60 + ri(seed, cx, cz, 202, 56), 26 + ri(seed, cx, cz, 203, 30), Y + ri(seed, cx, cz, 204, 9)}; }

        @Override public BlockPos spawn(int x, int z, long seed) { int[] i = isle(seed, fd(x, C), fd(z, C)); return at(i[0], i[3] + 1, i[1]); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C);
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                int[] s = isle(seed, cx + i, cz + j);
                double d = Math.sqrt(Math.pow(x - s[0], 2) + Math.pow(z - s[1], 2)) + (nn(seed, x, z, 16, 205) - 0.5) * 16;
                if (d < s[2]) {
                    int thick = 3 + (int) (Math.sqrt(1 - d / s[2]) * s[2] * 0.7 + n(seed, x, z, 5, 207) * 6);
                    w.fill(x, s[3] - thick, s[3] - 2, z, u(seed, x, z, 208) < 0.5 ? STONE : v(Blocks.COBBLESTONE));
                    w.set(x, s[3] - 1, z, v(Blocks.GRAVEL));
                    w.set(x, s[3], z, GRASS);
                    double r = u(seed, x, z, 209);
                    if (r < 0.25) w.set(x, s[3] + 1, z, v(Blocks.SHORT_GRASS));
                    else if (r > 0.9995) w.chest(x, s[3] + 1, z, Direction.SOUTH, h(seed, x, z, 210));
                    return;
                }
            }
            // 橋：每座島往東、往南各一條
            for (int i = -1; i <= 0; i++) for (int k = 0; k < 2; k++) {
                int ax = cx + (k == 0 ? i : 0), az = cz + (k == 1 ? i : 0);
                for (int side = -1; side <= 1; side++) {
                    int[] a = isle(seed, ax + (k == 1 ? side : 0), az + (k == 0 ? side : 0)), b = isle(seed, ax + (k == 1 ? side : 0) + (k == 0 ? 1 : 0), az + (k == 0 ? side : 0) + (k == 1 ? 1 : 0));
                    int p = k == 0 ? x : z, q = k == 0 ? z : x, p0 = a[k], p1 = b[k];
                    if (p < p0 || p > p1) continue;
                    double t = (p - p0) / (double) (p1 - p0), qc = a[1 - k] + (b[1 - k] - a[1 - k]) * t, yc = a[3] + (b[3] - a[3]) * t - Math.sin(t * Math.PI) * 4;
                    double off = Math.abs(q - qc);
                    if (off > 1.6) continue;
                    if (u(seed, x, z, 211) < 0.05) return;                     // 缺了幾塊板
                    w.set(x, (int) yc, z, half(Blocks.DARK_OAK_SLAB, yc - (int) yc >= 0.5));
                    if (off > 0.9 && fm(p, 5) == 0) w.set(x, (int) yc + 1, z, v(Blocks.DARK_OAK_FENCE));
                    return;
                }
            }
        }
    }

    private Twenties() {}
}
