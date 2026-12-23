package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Level 61–70：照 wikidot 的描述與圖片重做。 */
final class Sixties {
    /** 後室鄉村俱樂部：無盡的高爾夫球場。沒有出口。 */
    static final class L61 extends Kit2 {
        static final int P = 128;
        final BlockState green = v(Blocks.LIME_CONCRETE_POWDER), fair = v(Blocks.MOSS_BLOCK), log = v(Blocks.STRIPPED_SPRUCE_WOOD);
        final House cabin = new House(20, 16, 2, 5, v(Blocks.SPRUCE_WOOD), v(Blocks.SPRUCE_PLANKS), GRASS, v(Blocks.GLASS), LANTERN, "living", "kitchen", "store", "bed", "bed", "bath");

        L61() { super("level_61"); }

        static int ground(long seed, int x, int z) { return F + 20 + (int) (nn(seed, x, z, 74, 701) * 20) - 8; }

        /** 這一格最近的球洞（果嶺中心）。 */
        static int[] hole(long seed, int x, int z) {
            int cx = fd(x, P), cz = fd(z, P);
            return new int[]{cx * P + 34 + ri(seed, cx, cz, 702, 60), cz * P + 30 + ri(seed, cx, cz, 703, 30)};
        }

        static int flat(long seed, int x, int z) {
            int[] h = hole(seed, x, z); double d = Math.hypot(x - h[0], z - h[1]), t = Math.min(1, Math.max(0, (d - 12) / 14));
            return (int) Math.round(ground(seed, h[0], h[1]) * (1 - t) + ground(seed, x, z) * t);
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int[] h = hole(seed, x, z); return at(h[0] + 6, flat(seed, h[0] + 6, h[1]) + 1, h[1]); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, P), cz = fd(z, P), g = flat(seed, x, z);
            int[] h = hole(seed, x, z);
            double d = Math.hypot(x - h[0], z - h[1]) + nn(seed, x, z, 9, 704) * 4, zone = nn(seed, x, z, 420, 705);
            boolean snow = zone > 0.74, white = zone < 0.24, wood = nn(seed, x, z, 52, 706) > 0.56;
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 6, g - 1, z, DIRT);
            int fz = z - h[1]; boolean fairway = fz > 0 && fz < 80 && Math.abs(x - h[0] - Math.sin(fz / 22.0) * 9) < 12;
            w.set(x, g, z, snow ? SNOW : d < 11 ? green : fairway ? fair : GRASS);
            if (x == h[0] && z == h[1]) { w.set(x, g, z, v(Blocks.CAULDRON)); w.fill(x, g + 1, g + 5, z, v(Blocks.IRON_BARS)); w.set(x, g + 5, z, v(Blocks.RED_WOOL)); w.set(x, g + 6, z, v(Blocks.RED_WOOL)); return; }
            if (x == h[0] + 1 && z == h[1]) w.fill(x, g + 5, g + 6, z, v(Blocks.RED_WOOL));
            int kx = h[0] + 14, kz = h[1] + 10;                                         // 花俏的資訊亭：「成為會員？」
            if (x == kx && z == kz) { w.fill(x, g + 1, g + 1, z, v(Blocks.MAGENTA_CONCRETE)); w.fill(x, g + 2, g + 3, z, m("member_kiosk")); w.set(x, g + 4, z, v(Blocks.YELLOW_CONCRETE)); return; }
            double bk = Math.hypot(x - h[0] + 17, (z - h[1] - 6) * 1.5), pd = Math.hypot(x - cx * P - 96, (z - cz * P - 92) * 1.4) + nn(seed, x, z, 11, 707) * 9;
            if (bk < 6) { w.set(x, g, z, AIR); w.set(x, g - 1, z, v(Blocks.SANDSTONE)); w.set(x, g, z, bk < 5 ? SAND : GRASS); return; }
            if (pd < 24) {                                                              // 水障礙：水面壓低一格，四周圍起來
                int[] c = {cx * P + 96, cz * P + 92}; int lv = Math.min(g, lowest(seed, c[0], c[1]));
                if (g > lv) { w.fill(x, lv + 1, g, z, AIR); }
                w.fill(x, lv - 8, lv, z, DIRT); if (pd < 21) { int dep = (int) Math.min(5, (21 - pd) * 0.6) + 1; w.fill(x, lv - dep, lv - 1, z, WATER); w.set(x, lv, z, AIR); w.set(x, lv - dep - 1, z, SAND); } else w.set(x, lv, z, snow ? SNOW : GRASS);
                if (pd < 21 && pd > 18 && u(seed, x, z, 708) < 0.2) w.set(x, lv, z, v(Blocks.LILY_PAD));
                return;
            }
            int hx = cx * P + 8, hz = cz * P + 84;
            if (u(seed, cx, cz, 709) < 0.3 && x >= hx - 2 && x < hx + 22 && z >= hz - 2 && z < hz + 18) {     // 草皮屋頂的挪威木屋
                int y = ground(seed, hx + 10, hz + 8);
                w.fill(x, y - 8, y, z, log); w.fill(x, y + 1, y + 26, z, AIR); w.set(x, y, z, GRASS);
                house(w, x, z, x - hx, z - hz, y, cabin, null, seed);
                return;
            }
            if (wood && !fairway && d > 22) Outdoor2.tree(w, x, z, g, 9, 9, 0.55, white ? Blocks.BIRCH_LOG : Blocks.SPRUCE_LOG, white ? v(Blocks.WHITE_WOOL) : leaf(fm(cx, 2) == 0 ? Blocks.OAK_LEAVES : Blocks.SPRUCE_LEAVES), seed, 710, (p, q) -> flat(seed, p, q));
            else if (!fairway && d > 14 && !snow && u(seed, x, z, 711) < 0.05) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS));
            if (u(seed, x, z, 712) < 0.00008) w.chest(x, g + 1, z, S, h(seed, x, z, 713));
        }

        static int lowest(long seed, int x, int z) { int m = 999; for (int i = -26; i <= 26; i += 13) for (int j = -20; j <= 20; j += 10) m = Math.min(m, flat(seed, x + i, z + j)); return m; }
    }

    /** 雜草叢生的後院，磚牆之外是無盡的密林；林子裡有一間生鏽的白色棚屋。 */
    static final class L62 extends Kit2 {
        static final int P = 160;
        final BlockState brick = v(Blocks.BRICKS), shed = m("shed_wall");
        final House ruin = new House(18, 14, 2, 5, v(Blocks.MOSSY_COBBLESTONE), v(Blocks.OAK_PLANKS), v(Blocks.DARK_OAK_PLANKS), AIR, DEAD, "living", "kitchen", "store", "bed", "bed", "bath");

        L62() { super("level_62"); }

        static int ground(long seed, int x, int z) {
            double d = Math.max(Math.abs(fm(x, P) - 40), Math.abs(fm(z, P) - 40)), t = Math.min(1, Math.max(0, (d - 30) / 14));
            return F + 16 + (int) (nn(seed, x, z, 46, 721) * 12 * t);
        }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 40, F + 17, fd(z, P) * P + 52); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), g = ground(seed, x, z), dx = a - 40, dz = b - 40;
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 5, g - 1, z, DIRT); w.set(x, g, z, GRASS);
            if (Math.abs(dx) <= 26 && Math.abs(dz) <= 26) {
                if (Math.abs(dx) == 26 || Math.abs(dz) == 26) {
                    boolean hole = dx > 18 && dz > 18;
                    int top = hole && (dx == 23 || dz == 23) ? 0 : 9 + ri(seed, x, z, 722, 2); for (int i = 1; i <= top; i++) w.set(x, g + i, z, nn(seed, x + z, i, 5, 723) > 0.62 ? v(Blocks.MOSS_BLOCK) : brick);
                    return;
                }
                if (dx >= -9 && dx <= 10 && dz >= -23 && dz <= -8) { house(w, x, z, dx + 9, dz + 23, g, ruin, null, seed); if (nn(seed, x, z, 8, 724) > 0.55) w.fill(x, g + 7, g + 24, z, AIR); return; }
                if (dx >= -20 && dx <= -17 && dz >= 6 && dz <= 9) { boolean e = dx == -20 || dx == -17 || dz == 6; if (e) w.fill(x, g + 1, g + 2, z, v(Blocks.RED_CONCRETE)); w.set(x, g + 3, z, half(Blocks.DARK_OAK_SLAB, false)); if (dx == -18 && dz == 8) w.set(x, g + 1, z, v(Blocks.HAY_BLOCK)); return; }     // 保養得很好的狗屋
                w.set(x, g + 1, z, u(seed, x, z, 725) < 0.5 ? v(Blocks.SHORT_GRASS) : u(seed, x, z, 726) < 0.4 ? v(Blocks.FERN) : AIR);
                return;
            }
            int sx = a - 110, sz = b - 104;                                             // 棚屋
            if (Math.abs(sx) <= 6 && Math.abs(sz) <= 5) {
                int y = ground(seed, x - sx, z - sz);
                boolean e = Math.abs(sx) == 6 || Math.abs(sz) == 5;
                w.fill(x, y - 6, y, z, DIRT); w.set(x, y, z, v(Blocks.COARSE_DIRT)); w.fill(x, y + 1, y + 14, z, AIR);
                if (e && !(sz == 5 && Math.abs(sx) <= 1)) w.fill(x, y + 1, y + 6, z, shed);
                w.set(x, y + 7, z, e ? v(Blocks.LIGHT_BLUE_CONCRETE) : v(Blocks.IRON_BLOCK));
                if (!e && sx == 4 && Math.abs(sz) < 3) w.set(x, y + 1, z, v(Blocks.BARREL));
                if (sx == -4 && sz == -3) w.chest(x, y + 1, z, S, h(seed, x, z, 727));
                return;
            }
            if (a == 130 && b >= 60 && b <= 61) { w.fill(x, g + 1, g + 2, z, m("bush_hole")); w.set(x, g + 3, z, leaf(Blocks.OAK_LEAVES)); return; }
            if (Math.abs(a - 130) <= 2 && b >= 57 && b <= 64) { if (a > 129) w.fill(x, g + 1, g + 3, z, leaf(Blocks.OAK_LEAVES)); return; }
            boolean near = Math.abs(sx) < 11 && Math.abs(sz) < 11;
            if (!near && Outdoor2.tree(w, x, z, g, 8, 16, 0.72, Blocks.JUNGLE_LOG, leaf(Blocks.JUNGLE_LEAVES), seed, 728, (p, q) -> ground(seed, p, q))) return;
            double q = u(seed, x, z, 729);
            if (q < 0.10) w.fill(x, g + 1, g + 1 + ri(seed, x, z, 730, 2), z, leaf(Blocks.OAK_LEAVES));
            else if (q < 0.6) w.set(x, g + 1, z, v(q < 0.45 ? Blocks.SHORT_GRASS : Blocks.FERN));
        }
    }

    /** 寧靜：無邊的藍天，懸空的橡木步道、平台、繩梯；遠處有巨大的藤牆。 */
    static final class L63 extends Kit2 {
        static final int P = 64;

        L63() { super("level_63"); }

        static int deck(long seed, int cx, int cz) { return 90 + ri(seed, cx, cz, 741, 5) * 12; }

        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, P), cz = fd(z, P); return at(cx * P + 32, deck(seed, cx, cz) + 1, cz * P + 28); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, P), cz = fd(z, P), dx = fm(x, P) - 32, dz = fm(z, P) - 32, y = deck(seed, cx, cz);
            boolean plat = Math.abs(dx) <= 7 && Math.abs(dz) <= 7;
            if (plat) {
                w.set(x, y, z, OAK);
                boolean e = Math.abs(dx) == 7 || Math.abs(dz) == 7, gate = Math.abs(dx) <= 1 || Math.abs(dz) <= 1;
                if (e && !gate) w.set(x, y + 1, z, v(Blocks.OAK_FENCE));
                if (Math.abs(dx) == 7 && Math.abs(dz) == 7) { w.fill(x, y - 5, y + 5, z, v(Blocks.STRIPPED_OAK_LOG)); w.set(x, y + 6, z, LANTERN); }
                if (dx == 0 && dz == 0 && u(seed, cx, cz, 742) < 0.15) w.chest(x, y + 1, z, S, h(seed, x, z, 743));
                return;
            }
            // 冥想點：半徑一公尺的小圓台與長椅
            if (Math.abs(dx - 20) <= 1 && Math.abs(dz - 20) <= 1) { w.set(x, y + 6, z, v(Blocks.STRIPPED_OAK_WOOD)); if (dx == 20 && dz == 20) w.set(x, y + 7, z, seat("seat_wood", N)); }
            if (dx > 7 && dx <= 19 && dz > 7 && dz <= 19 && dx == dz || dx > 7 && dx <= 19 && dz > 7 && dz <= 19 && dx == dz + 1) w.set(x, y + (dx - 7) / 2, z, half(Blocks.OAK_SLAB, fm(dx - 7, 2) == 1));
            boolean ex = Math.abs(dz) <= 1, ez = Math.abs(dx) <= 1;
            if (ex || ez) {                                                             // 往相鄰平台的橋；中央用繩梯接高低差
                int s = ex ? dx : dz, t = ex ? dz : dx;
                int ny = s > 0 ? deck(seed, cx + (ex ? 1 : 0), cz + (ez ? 1 : 0)) : deck(seed, cx - (ex ? 1 : 0), cz - (ez ? 1 : 0));
                int mode = s > 0 ? ri(seed, cx * 2L + (ex ? 1 : 0), cz, 744, 3) : ri(seed, (cx - (ex ? 1 : 0)) * 2L + (ex ? 1 : 0), cz - (ez ? 1 : 0), 744, 3);
                boolean end = s == 31 || s == -32;
                if (end) {                                                             // 兩塊平台的接縫：一根柱子、兩面都是梯子
                    int lo = Math.min(y, ny), hi = Math.max(y, ny);
                    w.set(x, y, z, OAK);
                    if (t == 0 && lo != hi) { if (y == lo) { w.fill(x, lo + 1, hi, z, ladder(ex ? (s > 0 ? WEST : EAST) : (s > 0 ? N : S))); } else w.fill(x, lo, hi, z, v(Blocks.STRIPPED_OAK_LOG)); }
                    return;
                }
                if (mode == 1 && fm(s, 4) == 0 && Math.abs(s) > 9 && Math.abs(s) < 29) { w.set(x, y, z, half(Blocks.OAK_SLAB, true)); return; }        // 缺板的吊橋
                w.set(x, y, z, mode == 2 ? v(Blocks.SPRUCE_PLANKS) : OAK);
                if (t != 0) w.set(x, y + 1, z, v(Blocks.OAK_FENCE));
                if (mode == 2 && t == 0 && Math.abs(s) > 9 && Math.abs(s) < 29) w.set(x, y + 4, z, v(Blocks.SPRUCE_FENCE));                                          // 猴架
                return;
            }
            // 遠方緩緩移動的巨大藤牆
            int vx = fm(x, 512), vz = fm(z, 512);
            double wave = Math.sin(z / 40.0) * 16;
            if (Math.abs(vx - 256 - wave) < 3 && vz > 60 && vz < 452 && u(seed, fd(x, 512), fd(z, 512), 745) < 0.8) { int hgt = (int) (nn(seed, x, z, 40, 746) * 70); w.fill(x, 40 + hgt / 2, 150 + hgt, z, nn(seed, x, z, 5, 747) > 0.5 ? leaf(Blocks.JUNGLE_LEAVES) : v(Blocks.MOSS_BLOCK)); }
        }
    }

    /** 潛伏的黑暗：無盡的屋子，燈光照不亮。有什麼東西潛伏在裡面。 */
    static final class L64 extends Kit2 {
        static final int C = 18;
        final BlockState wall = v(Blocks.STRIPPED_DARK_OAK_WOOD), paper = v(Blocks.GREEN_TERRACOTTA), up = v(Blocks.DARK_OAK_PLANKS);

        L64() { super("level_64"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C * 8) * C * 8 + 10, F + 1, fd(z, C * 8) * C * 8 + 10); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C), b = fm(z, C), kind = ri(seed, cx, cz, 751, 12);
            int H = 5 + ri(seed, fd(cx, 2), fd(cz, 2), 752, 4) * 4;
            boolean spawn = fm(cx, 8) == 0 && fm(cz, 8) == 0;
            w.set(x, F - 1, z, BLACK); w.set(x, F, z, up); w.fill(x, F + 18, F + 19, z, BLACK);
            boolean wall_ = wall(x, z, C, 1, 3, 0.85, seed, 753);
            if (a == 0 || b == 0) {
                if (wall_) { w.fill(x, F + 1, F + 17, z, nn(seed, x, z, 9, 754) > 0.6 ? m("moldy_wall") : paper); w.fill(x, F + 1, F + 2, z, wall);
                    int t = a == 0 ? b : a;
                    if (t == 5 && u(seed, x, z, 755) < 0.05) w.fill(x, F + 1, F + 2, z, m("wall_hole"));
                    if (t == 13 && u(seed, x, z, 756) < 0.05) w.set(x, F + 3, z, m("art_field"));
                    if (t == 9 && u(seed, x, z, 757) < 0.06) { BlockState d = door("glass"); if (d != null) putDoor(w, x, F + 1, z, d); }
                } else w.fill(x, F + 5, F + 17, z, paper);
                return;
            }
            w.fill(x, F + H, F + 17, z, up);
            if (spawn) return;
            if (kind == 0 && u(seed, cx, cz, 758) < 0.25) { w.set(x, F, z, ModBlocks.st(ModBlocks.VOID_WHITE)); if (fm(a, 6) == 3 && fm(b, 6) == 3) w.set(x, F + H, z, LAMP); return; }     // 充滿光亮的房間
            double q = u(seed, x, z, 759);
            switch (kind) {
                case 1, 2 -> { if (a <= 1 || a == C - 1) w.fill(x, F + 1, F + Math.min(H - 1, 9), z, m("wall_clock")); if (a == 9 && b == 9) { w.fill(x, F + 1, F + 4, z, DOAK); w.set(x, F + 4, z, m("wall_clock")); } }
                case 3, 4 -> { int hgt = (int) (nn(seed, x, z, 5, 760) * (H + 4)) - 3; if (hgt > 0 && Math.abs(a - 9) > 1 && Math.abs(b - 9) > 1) for (int y = 1; y <= Math.min(hgt, H - 1); y++) w.set(x, F + y, z, new BlockState[]{v(Blocks.BARREL), v(Blocks.BOOKSHELF), m("table_wood"), v(Blocks.HAY_BLOCK), v(Blocks.BROWN_WOOL), v(Blocks.NOTE_BLOCK)}[ri(seed, x * 7L + y, z, 761, 6)]); }     // 不可能的雜物堆
                case 5 -> {                                                           // 上下顛倒的房間：家具長在天花板上
                    if (a > 3 && a < 15 && b > 3 && b < 15) w.set(x, F + H, z, v(Blocks.RED_WOOL));
                    if (fm(a, 6) == 3 && fm(b, 6) == 3) { w.set(x, F + H - 1, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, F + H - 2, z, half(Blocks.DARK_OAK_SLAB, true)); }
                }
                case 6, 7 -> { if (fm(b, 5) == 2 && a > 2 && a < 15 && a != 8 && a != 9) w.fill(x, F + 1, F + Math.min(5, H - 1), z, v(Blocks.BOOKSHELF)); }
                case 8 -> { int s = b - 4; if (a > 6 && a < 11 && s >= 0 && s < Math.min(10, H - 1)) w.fill(x, F + 1, F + 1 + s, z, DOAK); }                   // 通往天花板的樓梯
                default -> { if (q < 0.03) w.set(x, F + 1, z, v(Blocks.COBWEB)); else if (q < 0.04) w.set(x, F + 1, z, seat("seat_wood", Direction.from2DDataValue(ri(seed, x, z, 762, 4)))); else if (q < 0.05) w.set(x, F + 1, z, m("table_wood")); else if (q < 0.0515) w.chest(x, F + 1, z, S, h(seed, x, z, 763)); }
            }
            if (q > 0.96 && kind > 4) w.set(x, F, z, m("moldy_tile"));
        }
    }

    /** 血跡花園：血紅的樹葉、黑色的樹、每隔五公尺一棵血蘋果樹；地上有會咬人的「嘴」。 */
    static final class L65 extends Kit2 {
        final BlockState leaves = m("blood_leaves"), flesh = m("flesh"), soil = v(Blocks.PODZOL), black = v(Blocks.BLACK_CONCRETE_POWDER);

        L65() { super("level_65"); }

        static int ground(long seed, int x, int z) { return F + 14 + (int) (nn(seed, x, z, 48, 771) * 14); }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, 160) * 160 + 80, sz = fd(z, 160) * 160 + 80; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, 160) - 80, b = fm(z, 160) - 80;
            boolean garden = nn(seed, x, z, 110, 772) > 0.55, spawn = Math.abs(a) < 4 && Math.abs(b) < 4;
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 7, g - 1, z, DIRT); w.set(x, g, z, u(seed, x, z, 773) < 0.35 ? leaves : soil);
            if (spawn) return;
            int mx = fd(x, 26), mz = fd(z, 26), px = fm(x, 26) - 13, pz = fm(z, 26) - 13; double r = Math.hypot(px, pz);
            if (r < 4 && u(seed, mx, mz, 774) < 0.14) {                                 // 「嘴」：肉做的坑，邊上一圈牙
                int y = ground(seed, x - px, z - pz);
                w.fill(x, y - 7, Math.max(y, g), z, flesh); if (g > y) w.fill(x, y + 1, g, z, AIR);
                if (r < 1.7) w.fill(x, y - 5, y, z, AIR); else if (r < 2.7) { w.set(x, y, z, AIR); w.set(x, y - 1, z, flesh); w.set(x, y, z, u(seed, x, z, 775) < 0.6 ? v(Blocks.POINTED_DRIPSTONE) : AIR); }
                return;
            }
            if (a == 20 && Math.abs(b) < 14 || b == -20 && Math.abs(a) < 20) {          // 木圍籬與門
                w.set(x, g + 1, z, v(Blocks.DARK_OAK_FENCE));
                if (a == 20 && b >= -1 && b <= 1) { w.fill(x, g + 1, g + 4, z, v(Blocks.DARK_OAK_LOG)); if (b == 0) { BlockState d = door("wooden"); if (d != null) putDoor(w, x, ground(seed, x, z) + 1, z, d); } }
                return;
            }
            if (garden) {                                                               // 血蘋果園
                int p = fm(x, 5) - 2, q = fm(z, 5) - 2, d = Math.abs(p) + Math.abs(q), y = ground(seed, x - p, z - q);
                if (d == 0) { w.fill(x, g + 1, y + 4, z, v(Blocks.CRIMSON_STEM)); w.set(x, y + 5, z, leaves); }
                else if (d <= 2) { w.fill(x, Math.max(g + 2, y + 4), y + 5, z, leaves); if (u(seed, x, z, 776) < 0.2 && y + 3 > g) w.set(x, y + 3, z, v(Blocks.NETHER_WART_BLOCK)); }
            } else {
                boolean bare = nn(seed, x, z, 60, 777) > 0.5;
                if (Outdoor2.tree(w, x, z, g, 9, 13, 0.62, Blocks.DARK_OAK_LOG, bare ? AIR : leaves, seed, 778, (p, q) -> ground(seed, p, q))) return;
                if (u(seed, x, z, 779) < 0.04) w.set(x, g + 1, z, v(Blocks.CRIMSON_ROOTS));
            }
            if (a == -30 && b == 30) { w.set(x, g + 1, z, v(Blocks.DARK_OAK_LOG)); w.set(x, g + 2, z, v(Blocks.CAMPFIRE)); }       // 燃燒、會說話的樹樁
            if (u(seed, x, z, 780) < 0.0002) w.chest(x, g + 1, z, S, h(seed, x, z, 781));
        }
    }

    /** 展露無遺：無盡的水族館隧道。水槽都是空的……應該是空的。 */
    static final class L66 extends Kit2 {
        static final int P = 72, H = 30;
        final BlockState rubber = v(Blocks.BLACK_CONCRETE_POWDER), rock = v(Blocks.TUFF), glass = v(Blocks.LIGHT_BLUE_STAINED_GLASS), black = BLACK;

        L66() { super("level_66"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 36, F + 1, fd(z, P) * P + 36); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, P), cz = fd(z, P), dx = fm(x, P) - 36, dz = fm(z, P) - 36, ax = Math.abs(dx), az = Math.abs(dz);
            w.set(x, F - 7, z, black); w.set(x, F + H, z, black);
            int t = Math.min(ax, az), s = Math.max(ax, az);
            boolean room = s <= 11;
            if (room) {                                                                 // 交會處的大觀景廳
                w.fill(x, F - 1, F, z, rubber);
                if (s == 11) { w.fill(x, F + 1, F + 14, z, t <= 3 ? AIR : glass); if (t <= 3) w.fill(x, F + 6, F + 14, z, black); if (t == 11) w.fill(x, F + 1, F + 14, z, black); }
                w.fill(x, F + 14, F + 15, z, black);
                if (t == 11 || s < 11) { if (ax == 9 && az == 9) w.fill(x, F + 1, F + 2, z, rock); }
                boolean tunnel = u(seed, cx, cz, 791) < 0.35;
                if (dx == 0 && dz == 0 && tunnel) w.set(x, F + 13, z, v(Blocks.SEA_LANTERN));
                if (s == 11 && t == 7 && u(seed, x, z, 792) < 0.5 && dz == -11) { boolean ok = u(seed, cx, cz, 793) < 0.30; BlockState d = ok ? door("metal") : null; w.fill(x, F + 1, F + 4, z, black); if (d != null) putDoor(w, x, F + 1, z, d); else w.fill(x, F + 1, F + 2, z, u(seed, cx, cz, 794) < 0.5 ? v(Blocks.BRICKS) : v(Blocks.IRON_BLOCK)); w.set(x, F + 3, z, SIGN); }
                if (ax == 6 && az == 6) w.set(x, F + 1, z, seat("seat_black", dz > 0 ? S : N));
                if (u(seed, x, z, 795) < 0.0006) w.chest(x, F + 1, z, S, h(seed, x, z, 796));
                return;
            }
            if (t <= 4) {                                                               // 圓拱玻璃隧道
                w.fill(x, F - 1, F, z, rubber);
                int arch = F + (int) Math.round(Math.sqrt(Math.max(0, 25 - t * t)) * 1.5);
                if (t == 4) w.fill(x, F + 1, arch, z, glass); else w.fill(x, arch, arch + 1, z, glass);
                water(w, x, z, arch + (t == 4 ? 1 : 2), dx, dz, cx, cz, seed);
                return;
            }
            int bed = F - 5 + (int) (nn(seed, x, z, 11, 797) * 9);
            w.fill(x, F - 6, bed, z, nn(seed, x, z, 6, 798) > 0.7 ? SAND : rock);
            water(w, x, z, bed + 1, dx, dz, cx, cz, seed);
            if (u(seed, x, z, 799) < 0.05) w.fill(x, bed + 1, bed + 2 + ri(seed, x, z, 800, 6), z, v(Blocks.GREEN_WOOL));                                // 假水草
        }

        void water(Writer w, int x, int z, int from, int dx, int dz, int cx, int cz, long seed) {
            boolean lit = u(seed, cx + (Math.abs(dx) > 11 && dx > 0 ? 1 : 0), cz + (Math.abs(dz) > 11 && dz > 0 ? 1 : 0), 791) < 0.35;
            w.fill(x, from, F + H - 3, z, WATER);
            if (lit && fm(x, 9) == 4 && fm(z, 9) == 4) { w.set(x, F + H - 3, z, v(Blocks.SEA_LANTERN)); if (from < F + 12) w.set(x, F + 13, z, v(Blocks.SEA_LANTERN)); }
        }
    }

    /** 慾望烘焙坊：一間八〇年代的麵包店，無臉靈在排隊。牆上掛著面具，別靠近。 */
    static final class L67 extends Kit2 {
        static final int P = 64, W = 40, D = 32, H = 10;
        final BlockState wall = m("cream_wall"), wood = v(Blocks.STRIPPED_SPRUCE_WOOD), brick = v(Blocks.BRICKS);

        L67() { super("level_67"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 32, F + 1, fd(z, P) * P + 38); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 12, b = fm(z, P) - 12;
            if (a < 0 || b < 0 || a >= W || b >= D) { w.fill(x, F - 1, F, z, ModBlocks.st(ModBlocks.SIDEWALK)); w.fill(x, F + 24, F + 25, z, BLACK); if (a == -6 || b == D + 6) w.fill(x, F + 1, F + 23, z, brick); return; }
            w.set(x, F - 1, z, STONE); w.set(x, F, z, fm(a / 2 + b / 2, 2) == 0 ? v(Blocks.WHITE_TERRACOTTA) : v(Blocks.ORANGE_TERRACOTTA));
            w.fill(x, F + H, F + H + 1, z, wood);
            boolean edge = a == 0 || b == 0 || a == W - 1 || b == D - 1;
            if (edge) {
                w.fill(x, F + 1, F + H, z, wall); w.fill(x, F + 1, F + 3, z, wood);
                if (b == D - 1 && a != 20 && fm(a, 8) > 1) w.fill(x, F + 3, F + 7, z, m("false_window"));
                if (b == D - 1 && a == 20) { BlockState d = door("glass"); if (d != null) putDoor(w, x, F + 1, z, d); }
                if (a == 0 && b > 13 && b < 24) w.fill(x, F + 3, F + 6, z, m("mask_wall"));
                return;
            }
            if (fm(a, 8) == 4 && fm(b, 8) == 4) { w.set(x, F + H - 1, z, LANTERN.setValue(BlockStateProperties.HANGING, true)); w.set(x, F + 4, z, glow(11)); }
            if (b == 7) {                                                               // 員工後台的隔牆
                w.fill(x, F + 1, F + H - 1, z, wall);
                if (a >= 3 && a <= 28) w.fill(x, F + 2, F + 5, z, u(seed, x, z, 811) < 0.06 ? m("pastry_odd") : m("pastry_shelf"));
                if (a == 34) { BlockState d = door("white"); if (d != null) putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, m("staff_sign")); }
                return;
            }
            if (b < 7) { if (b == 1 && a < 30) w.set(x, F + 1, z, v(fm(a, 3) == 0 ? Blocks.SMOKER : fm(a, 3) == 1 ? Blocks.BARREL : Blocks.SMOOTH_STONE)); return; }
            if (b == 12 && a >= 3 && a <= 30) { w.set(x, F + 1, z, a == 16 ? m("pastry_odd") : m("pastry_shelf")); w.set(x, F + 2, z, half(Blocks.SMOOTH_QUARTZ_SLAB, false)); }
            if (a == W - 2 && b >= 14 && b <= 26) w.fill(x, F + 1, F + 5, z, b == 20 ? (m("origin_book")) : fm(b, 3) == 0 ? wood : v(Blocks.BOOKSHELF));
            if (b == 26 && fm(a, 9) >= 3 && fm(a, 9) <= 6 && Math.abs(a - 20) > 2) w.set(x, F + 1, z, seat(fm(a, 9) == 3 || fm(a, 9) == 6 ? "seat_red" : "seat_wood", N));
            if (a >= 8 && a <= 24 && fm(a, 4) == 0 && (b == 15 || b == 18)) w.set(x, F + 1, z, v(Blocks.CHAIN));                               // 排隊的紅龍柱
        }
    }

    /** 電影院：很長的走廊、紅色門，兩側是巨大的影廳。別坐下。 */
    static final class L68 extends Kit2 {
        static final int W = 88, D = 80, H = 30;
        final BlockState carpet = v(Blocks.RED_TERRACOTTA), wall = m("maroon_wall"), beam = v(Blocks.STRIPPED_DARK_OAK_WOOD), planks = v(Blocks.SPRUCE_PLANKS);

        L68() { super("level_68"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, W) * W + 6, F + 1, fd(z, D) * D + 40); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, W), b = fm(z, D), cx = fd(x, W), cz = fd(z, D);
            w.fill(x, F - 1, F, z, STONE);
            if (a < 12 || b < 10) {                                                     // 走廊
                int H2 = 13; w.set(x, F, z, carpet); w.fill(x, F + H2, F + H2 + 1, z, wall);
                boolean e = a < 12 && b >= 10 && (a == 0 || a == 11) || b < 10 && a >= 12 && (b == 0 || b == 9);
                if (e) {
                    w.fill(x, F + 1, F + H2, z, wall); w.set(x, F + 1, z, beam);
                    if (a == 11 && (b == 24 || b == 25 || b == 64 || b == 65)) w.fill(x, F + 1, F + 4, z, AIR);
                    if (a == 11 && (b == 12 || b == 13) && b == 12 && u(seed, cx, cz, 821) < 0.4) { BlockState d = door("dark_wood"); w.fill(x, F + 1, F + 4, z, v(Blocks.RED_CONCRETE)); if (d != null) putDoor(w, x, F + 1, z, d); }
                    if (a == 0 && fm(b, 10) >= 4 && fm(b, 10) <= 6) w.fill(x, F + 2, F + 5, z, m("party_poster"));
                }
                boolean mid = a < 12 && b >= 10 ? (a == 6) : b < 10 && a >= 12 ? b == 5 : a == 6 && b == 5;
                if (mid && fm(x + z, 11) == 0) { w.set(x, F + H2 - 1, z, u(seed, x, z, 822) < 0.6 ? BULB : DEAD); w.set(x, F + 4, z, glow(6)); }
                return;
            }
            int p = a - 12, q = b - 10, pw = W - 12, qd = D - 10;                       // 影廳：q 小 = 銀幕
            boolean edge = p == pw - 1 || q == qd - 1;
            int slope = q > 16 ? F + (q - 16) / 6 : F, ridge = F + H - Math.abs(p - pw / 2) / 4;
            w.fill(x, F, slope, z, STONE); w.set(x, slope, z, planks);
            w.fill(x, ridge, ridge + 1, z, planks);
            if (fm(q, 9) == 4) { w.set(x, F + 19, z, beam); int k = Math.abs(p - pw / 2); if (fm(k, 10) == 0 || k / 4 + (ridge - F - 19) * 2 == fm(k, 20)) w.fill(x, F + 20, ridge - 1, z, beam); }    // 木桁架
            if (edge) { w.fill(x, slope + 1, ridge, z, wall); return; }
            if (q == 1 && p >= 12 && p <= pw - 14) { w.fill(x, F + 4, F + 17, z, p == 12 || p == pw - 14 ? beam : m("cinema_screen")); if (p > 12 && p < pw - 14) { w.set(x, F + 4, z, beam); w.set(x, F + 17, z, beam); w.fill(x, F + 1, F + 3, z, m("cinema_screen")); } return; }
            if (q < 6 && (p == 8 || p == pw - 10)) w.fill(x, F + 1, F + 20, z, v(Blocks.RED_WOOL));
            if (q > 16 && fm(q, 3) == 2 && Math.abs(p - pw / 2) > 2 && p > 4 && p < pw - 6 && u(seed, x, z, 823) < 0.95) w.set(x, slope + 1, z, seat("seat_red", N));
        }
    }

    /** 苦難之路：無盡、起霧的黑夜公路，兩側是高聳風化的水泥牆。待在車旁邊。 */
    static final class L69 extends Kit2 {
        static final int P = 128, T = 640;
        final BlockState asphalt = ModBlocks.st(ModBlocks.ASPHALT), conc = ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE), wet = ModBlocks.st(ModBlocks.WET_CONCRETE);

        L69() { super("level_69"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 30, F + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), t = fm(z, T) - 320;
            w.fill(x, F - 3, F - 1, z, STONE);
            boolean tun = Math.abs(t) <= 4;                                             // 垂直的單線道隧道
            if (a >= 64) {
                if (!tun) { int top = F + 22 + (int) (nn(seed, fd(x, 2), fd(z, 7), 9, 831) * 5); if (a <= 67 || a >= P - 4) w.fill(x, F, top, z, nn(seed, x, z, 12, 832) > 0.6 ? wet : conc); else { w.fill(x, F, F + 18, z, a == 68 || a == P - 5 || Math.abs(t) < 8 ? conc : AIR); w.fill(x, F + 18, F + 20, z, conc); } return; }
                w.set(x, F, z, t == 0 && fm(x, 6) < 3 ? v(Blocks.WHITE_CONCRETE) : m("tunnel_road"));
                if (Math.abs(t) == 4) w.fill(x, F + 1, F + 9, z, m("glazed_brick")); w.fill(x, F + 9, F + 24, z, conc);
                if (t == 0 && fm(a, 8) == 4 && a > 74) w.set(x, F + 8, z, v(Blocks.OCHRE_FROGLIGHT));
                return;
            }
            boolean line = a == 2 || a == 61 || a == 31 || a == 32 || (a == 16 || a == 46) && fm(z, 12) < 6;
            w.set(x, F, z, a <= 1 || a >= 62 ? conc : line ? (a == 31 || a == 32 ? v(Blocks.YELLOW_CONCRETE) : v(Blocks.WHITE_CONCRETE)) : asphalt);
            // 散落的車，有些翻了過來
            int s = fd(z, 23), lane = ri(seed, fd(x, P), s, 833, 4), lx = new int[]{7, 21, 37, 52}[lane], zz = fm(z, 23) - 8, xx = a - lx;
            double q = u(seed, fd(x, P), s, 834);
            if (q < 0.55 && xx >= 0 && xx <= 2 && zz >= 0 && zz <= 5) {
                BlockState paint = v(PAINT[ri(seed, fd(x, P), s, 835, PAINT.length)]);
                if (q < 0.14) { w.fill(x, F + 1, F + 2, z, zz == 0 || zz == 5 ? paint : v(Blocks.BLACK_STAINED_GLASS)); w.set(x, F + 2, z, paint); if (xx != 1 && (zz == 1 || zz == 4)) w.set(x, F + 3, z, m("tire")); }
                else car(w, x, F + 1, z, xx, zz, paint, q < 0.24, q > 0.4, seed);
            }
            if (q < 0.24 && q >= 0.14 && xx == 1 && zz == -3) w.set(x, F + 2, z, glow(10));
            if (q > 0.97 && xx == 4 && zz == 3) w.chest(x, F + 1, z, EAST, h(seed, x, z, 836));
        }
    }

    /** 霜凍城鎮：零下幾十度、空無一人的小鎮，街道、商店、加油站、辦公大樓。 */
    static final class L70 extends Kit2 {
        static final int B = 64;
        final BlockState road = ModBlocks.st(ModBlocks.ASPHALT), side = ModBlocks.st(ModBlocks.SIDEWALK), brick = v(Blocks.BRICKS), grey = ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE);
        final House[] homes = {new House(26, 22, 2, 5, ModBlocks.st(ModBlocks.VINYL_SIDING), OAK, SNOW, GLASS, BULB, "living", "kitchen", "store", "bed", "bed", "bath"),
                new House(26, 22, 2, 6, brick, OAK, SNOW, GLASS, BULB, "living", "kitchen", "bath", "bed", "office", "store")};

        L70() { super("level_70"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, B) * B + 6, F + 1, fd(z, B) * B + 6); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, B), b = fm(z, B), cx = fd(x, B), cz = fd(z, B);
            w.fill(x, F - 4, F - 1, z, DIRT); w.set(x, F, z, SNOW);
            if (a < 12 || b < 12) {
                boolean r = a < 12 && a > 1 && a < 10 || b > 1 && b < 10;
                w.set(x, F, z, r ? (nn(seed, x, z, 9, 841) > 0.55 ? SNOW : (a == 5 && fm(b, 6) < 3 && b > 12 || b == 5 && fm(a, 6) < 3 && a > 12) ? v(Blocks.WHITE_CONCRETE) : road) : side);
                if (!r && u(seed, x, z, 842) < 0.7) w.set(x, F + 1, z, v(Blocks.SNOW));
                if (a == 1 && fm(b, 32) == 20) { w.fill(x, F + 1, F + 8, z, v(Blocks.IRON_BARS)); w.set(x, F + 9, z, u(seed, x, z, 843) < 0.4 ? v(Blocks.PEARLESCENT_FROGLIGHT) : v(Blocks.GRAY_STAINED_GLASS)); }
                int zz = b - 20; if (a >= 7 && a <= 9 && u(seed, cx, cz, 844) < 0.6) car(w, x, F + 1, z, a - 7, zz, v(PAINT[ri(seed, cx, cz, 845, PAINT.length)]), false, false, seed);
                if (a >= 7 && a <= 9 && zz >= 2 && zz <= 4 && u(seed, cx, cz, 844) < 0.6) w.set(x, F + 4, z, v(Blocks.SNOW));
                return;
            }
            int p = a - 12, q = b - 12, S0 = B - 12, kind = ri(seed, cx, cz, 846, 10);
            if (nn(seed, cx * 64, cz * 64, 300, 847) > 0.68) kind = 9;
            switch (kind) {
                case 0, 1, 2 -> {
                    House h = homes[kind & 1];
                    w.set(x, F + 1, z, u(seed, x, z, 848) < 0.6 ? v(Blocks.SNOW) : AIR);
                    if (house(w, x, z, p - 12, q - 14, F, h, u(seed, cx, cz, 849) < 0.35 ? (u(seed, cx, cz, 850) < 0.5 ? door("white") : door("wooden")) : null, seed)) return;
                    double ig = Math.hypot(p - 6, q - 44); if (kind == 1 && ig <= 5) { int y = (int) Math.sqrt(25 - ig * ig); if (ig > 3.6) w.fill(x, F + 1, F + Math.max(1, y), z, SNOW); else w.set(x, F + y, z, SNOW); if (p == 6 && q < 44 && ig > 3) w.fill(x, F + 1, F + 2, z, AIR); }      // 冰屋
                }
                case 3, 4 -> office(w, x, z, p, q, S0, cx, cz, seed);
                case 5 -> gas(w, x, z, p, q, seed);
                case 6, 7 -> mall(w, x, z, p, q, S0, cx, cz, kind, seed);
                case 8 -> {                                                           // 遊樂場
                    if (Math.abs(p - 12) <= 5 && q == 14 && (Math.abs(p - 12) == 5)) w.fill(x, F + 1, F + 7, z, v(Blocks.RED_CONCRETE)); if (Math.abs(p - 12) <= 5 && q == 14) w.set(x, F + 7, z, v(Blocks.RED_CONCRETE));
                    if ((p == 10 || p == 14) && q == 14) { w.fill(x, F + 3, F + 6, z, v(Blocks.CHAIN)); w.set(x, F + 2, z, half(Blocks.DARK_OAK_SLAB, false)); }
                    int s = q - 26; if (p >= 34 && p <= 36 && s >= 0 && s <= 12) { w.set(x, F + 1 + s / 2, z, v(Blocks.YELLOW_CONCRETE)); if (s == 12 && p == 35) w.fill(x, F + 1, F + 6, z, v(Blocks.IRON_BLOCK)); }
                }
                default -> { if (!Outdoor2.tree(w, x, z, F, 7, 10, 0.6, Blocks.STRIPPED_SPRUCE_LOG, u(seed, cx, cz, 851) < 0.5 ? SNOW : leaf(Blocks.SPRUCE_LEAVES), seed, 852, (i, j) -> F) && u(seed, x, z, 853) < 0.5) w.set(x, F + 1, z, v(Blocks.SNOW)); }
            }
        }

        void office(Writer w, int x, int z, int p, int q, int s, int cx, int cz, long seed) {
            int a = p - 4, b = q - 4, L = s - 8, fl = 6 + ri(seed, cx, cz, 854, 10), FH = 8;
            if (a < 0 || b < 0 || a >= L || b >= L) return;
            boolean e = a == 0 || b == 0 || a == L - 1 || b == L - 1, core = a >= 17 && a <= 26 && b >= 17 && b <= 26, hall = Math.abs(a - 21) <= 7 && Math.abs(b - 21) <= 7;
            for (int k = 0; k <= fl; k++) {
                int y = F + k * FH;
                w.set(x, y, z, k == fl ? SNOW : k == 0 ? QUARTZ : hall && !core ? v(Blocks.YELLOW_TERRACOTTA) : ModBlocks.st(ModBlocks.OFFICE_CARPET));
                if (k == fl) break;
                if (e) { w.fill(x, y + 1, y + FH - 1, z, fm(a + b, 6) == 0 ? grey : v(Blocks.GRAY_STAINED_GLASS)); if (k == 0 && b == L - 1 && Math.abs(a - 21) <= 1) { if (a == 21 && u(seed, cx, cz, 855) < 0.3 && door("glass") != null) putDoor(w, x, y + 1, z, door("glass")); else if (a != 21 || true) w.fill(x, y + 1, y + 3, z, AIR); } continue; }
                w.set(x, y + FH - 1, z, ModBlocks.st(ModBlocks.CEILING_TILE));
                if (core) {                                                            // 黃色台階的樓梯間
                    boolean ce = a == 17 || a == 26 || b == 17 || b == 26;
                    if (ce) { w.fill(x, y + 1, y + FH, z, grey); if (b == 26 && a == 19) w.fill(x, y + 1, y + 3, z, AIR); continue; }
                    w.set(x, y + FH - 1, z, AIR);
                    boolean last = k == fl - 1;                                        // 兩段折返的樓梯，各升 4 格
                    if (k > 0 && b < 24) w.set(x, y, z, AIR);
                    if (k > 0 && b < 24 && b >= 20 && a >= 22) w.set(x, y - 8 + 4 + b - 19, z, v(Blocks.YELLOW_CONCRETE));
                    if (!last) w.set(x, b >= 24 ? y : b <= 19 ? y + 4 : a < 22 ? y + 24 - b : y + 4 + b - 19, z, b >= 20 && b < 24 ? v(Blocks.YELLOW_CONCRETE) : grey);
                    if (a == 21 && b == 18) w.set(x, y + 7, z, BULB);
                    continue;
                }
                if (fm(a, 7) == 3 && fm(b, 7) == 3) w.set(x, y + FH - 1, z, u(seed, x + k, z, 856) < 0.45 ? LAMP : DEAD);
                if (hall) { if (Math.max(Math.abs(a - 21), Math.abs(b - 21)) == 7) { w.fill(x, y + 1, y + FH - 2, z, v(Blocks.YELLOW_TERRACOTTA)); int t = Math.abs(a - 21) == 7 ? b : a; if (Math.abs(t - 21) <= 1) w.fill(x, y + 1, y + 3, z, AIR); else if (Math.abs(t - 21) == 4 && u(seed, x + 9L * k, z, 857) < 0.3) { BlockState d = door(u(seed, x, z + k, 858) < 0.5 ? "white" : "wooden"); if (d != null) putDoor(w, x, y + 1, z, d); } } continue; }
                if (a < 14 && b < 14 && k > 0 && u(seed, cx * 31L + k, cz, 859) < 0.12) { w.set(x, y, z, GRASS); w.set(x, y + 1, z, v(Blocks.SHORT_GRASS)); continue; }     // 地板長滿草的房間
                furnish(w, x, z, a, b, L, L, y, "office", seed);
                if (u(seed, x + k * 3L, z, 860) < 0.0004) w.chest(x, y + 1, z, S, h(seed, x, z, 861 + k));
            }
        }

        void gas(Writer w, int x, int z, int p, int q, long seed) {
            w.set(x, F, z, nn(seed, x, z, 9, 862) > 0.5 ? SNOW : road);
            if (p >= 6 && p <= 44 && q >= 26 && q <= 46) { w.fill(x, F + 9, F + 10, z, p == 6 || p == 44 || q == 26 || q == 46 ? v(Blocks.RED_CONCRETE) : v(Blocks.WHITE_CONCRETE)); w.set(x, F + 11, z, SNOW); if (fm(p - 6, 8) == 4 && fm(q - 26, 10) == 5) w.set(x, F + 9, z, LAMP); if (fm(p, 14) == 11 && q == 36) w.fill(x, F + 1, F + 8, z, v(Blocks.WHITE_CONCRETE)); if (fm(p, 14) == 12 && q == 36) w.fill(x, F + 1, F + 2, z, v(Blocks.RED_CONCRETE)); }
            int a = p - 10, b = q - 4;
            if (a >= 0 && a < 30 && b >= 0 && b < 14) { boolean e = a == 0 || b == 0 || a == 29 || b == 13; w.set(x, F, z, ModBlocks.st(ModBlocks.LINOLEUM)); w.fill(x, F + 7, F + 8, z, SNOW); if (e) { w.fill(x, F + 1, F + 6, z, b == 13 && fm(a, 7) != 0 ? GLASS : v(Blocks.WHITE_CONCRETE)); w.set(x, F + 6, z, v(Blocks.RED_CONCRETE)); if (b == 13 && (a == 14 || a == 15)) w.fill(x, F + 1, F + 3, z, AIR); if (b == 0 && a == 22) { BlockState d = door("metal"); if (d != null) putDoor(w, x, F + 1, z, d); } } else if (fm(a, 5) == 3 && b < 10) w.fill(x, F + 1, F + 2, z, v(Blocks.BARREL)); else if (a == 2 && b == 2) w.chest(x, F + 1, z, S, h(seed, x, z, 863)); if (a == 14 && b == 6) w.set(x, F + 6, z, LAMP); }
        }

        void mall(Writer w, int x, int z, int p, int q, int s, int cx, int cz, int kind, long seed) {     // 圓形天窗的復古大廳＋商店
            int a = p - 2, b = q - 2, L = s - 4, H = 22; if (a < 0 || b < 0 || a >= L || b >= L) return;
            boolean e = a == 0 || b == 0 || a == L - 1 || b == L - 1; double r = Math.hypot(a - L / 2.0, b - L / 2.0);
            w.set(x, F, z, r < 10 && r > 8 ? v(Blocks.BROWN_TERRACOTTA) : v(Blocks.ORANGE_TERRACOTTA)); w.set(x, F + H, z, r < 9 ? v(Blocks.WHITE_STAINED_GLASS) : grey); if (r >= 9) w.set(x, F + H + 1, z, SNOW);
            if (e) { w.fill(x, F + 1, F + H, z, brick); if (b == L - 1 && Math.abs(a - L / 2) <= 2) w.fill(x, F + 1, F + 4, z, AIR); return; }
            boolean gal = r > 14;
            if (gal) { w.set(x, F + 10, z, planks()); if (r < 15.2) w.set(x, F + 11, z, IRON); if (fm(a, 8) == 4 && fm(b, 8) == 4) { w.set(x, F + 9, z, u(seed, x, z, 864) < 0.6 ? LAMP : DEAD); w.set(x, F + 21, z, u(seed, x, z, 865) < 0.6 ? LAMP : DEAD); } }
            if (a >= 22 && a <= 24 && b >= 2 && b <= 12) { int y = F + b - 2; w.fill(x, F + 1, F + 11, z, AIR); if (b > 2) w.set(x, y, z, v(Blocks.IRON_BLOCK)); }                                                              // 停住的手扶梯
            else if (gal && (b <= 8 || b >= L - 9) && fm(a, 11) == 0) { w.fill(x, F + 1, F + 9, z, grey); w.fill(x, F + 11, F + 21, z, grey); }
            else if (gal && (b == 8 || b == L - 9)) { w.fill(x, F + 1, F + 9, z, fm(a, 11) >= 4 && fm(a, 11) <= 6 ? AIR : v(Blocks.GRAY_STAINED_GLASS)); }
            else if (gal && u(seed, x, z, 866) < 0.02) w.set(x, F + 1, z, v(Blocks.BARREL));
        }

        static BlockState planks() { return Blocks.SMOOTH_STONE.defaultBlockState(); }
    }

    private Sixties() {}
}
