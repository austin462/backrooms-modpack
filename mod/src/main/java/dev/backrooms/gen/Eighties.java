package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Level 81–90：照 wikidot 的描述與圖片重做。 */
final class Eighties {
    /** 賦閒結局：雨打在窗上的老客廳，毯子、橙色的燈、牆上的風景畫。 */
    static final class L81 extends Kit2 {
        static final int P = 72, W = 38, D = 34, H = 11;
        final BlockState wall = m("lace_wall"), wood = v(Blocks.STRIPPED_DARK_OAK_WOOD);

        L81() { super("level_81"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 36, F + 1, fd(z, P) * P + 44); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 17, b = fm(z, P) - 19;
            if (a < 0 || b < 0 || a >= W || b >= D) return;
            w.set(x, F - 1, z, DOAK); w.fill(x, F + H, F + H + 1, z, wood);
            boolean edge = a == 0 || b == 0 || a == W - 1 || b == D - 1, rug = Math.abs(a - 19) <= 11 && Math.abs(b - 17) <= 9;
            w.set(x, F, z, rug ? (Math.abs(a - 19) == 11 || Math.abs(b - 17) == 9 ? v(Blocks.ORANGE_WOOL) : v(Blocks.BROWN_WOOL)) : DOAK);
            if (edge) {
                w.fill(x, F + 1, F + H, z, wall); w.fill(x, F + 1, F + 3, z, wood);
                if (a == 0 && b >= 10 && b <= 24) w.fill(x, F + 3, F + 8, z, b == 10 || b == 24 ? v(Blocks.ORANGE_WOOL) : v(Blocks.BLUE_STAINED_GLASS));                    // 下雨的窗
                int[] at = {5, 12, 19, 26, 33}; for (int i = 0; i < 5; i++) if (b == 0 && Math.abs(a - at[i]) <= 2) for (int q = 0; q < 4; q++) w.set(x, F + 4 + q, z, canvas(new int[]{3, 0, 4, 7, 6}[i], a - at[i] + 2, q, 5, 4));   // 柳樹、牧羊、河、山、城市
                return;
            }
            if (Math.abs(a - 19) <= 4 && Math.abs(b - 17) <= 3 && nn(seed, x, z, 3, 1101) > 0.35) w.set(x, F + 1, z, v(new net.minecraft.world.level.block.Block[]{Blocks.WHITE_CARPET, Blocks.ORANGE_CARPET, Blocks.RED_CARPET, Blocks.YELLOW_CARPET}[ri(seed, x / 2, z / 2, 1102, 4)]));   // 中央的毯子
            if (b == 11 && a >= 17 && a <= 21 || (a == 12 || a == 26) && b >= 16 && b <= 18) w.set(x, F + 1, z, seat("seat_orange", b == 11 ? S : a == 12 ? EAST : WEST));
            if ((a == 10 || a == 28) && (b == 10 || b == 24)) { w.set(x, F + 1, z, m("table_wood")); w.set(x, F + 2, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, F + 3, z, v(Blocks.SHROOMLIGHT)); }     // 橙色流蘇燈
            if (a >= 32 && b >= 28) w.fill(x, F + 1, F + 6, z, v(Blocks.BOOKSHELF));
            if (a == 34 && b == 8) { w.set(x, F + 1, z, v(Blocks.WHITE_WOOL)); w.set(x, F + 2, z, v(Blocks.SKELETON_SKULL)); }                                                // 褪色的蕾絲娃娃
            if (a == 3 && b == 27) { w.fill(x, F + 1, F + 3, z, wood); w.set(x, F + 4, z, v(Blocks.CARVED_PUMPKIN)); }                                                          // 貓頭鷹
        }
    }

    /** 自選交易集市：無盡的維多利亞式室內商場，毛玻璃天窗、綠色鑄鐵、鐵捲門與攤位。 */
    static final class L82 extends Kit2 {
        static final int W = 72, D = 56, H = 38;
        final BlockState slab = v(Blocks.SMOOTH_STONE), iron = m("market_iron"), glass = v(Blocks.WHITE_STAINED_GLASS), cream = m("cream_wall"), shutter = m("mall_shutter");

        L82() { super("level_82"); }

        static int lvl(long seed, int cx, int cz) { return ri(seed, cx, cz, 1111, 3) * 3; }                       // 傾斜的地面，用階梯接起來

        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, W), cz = fd(z, D); return at(cx * W + 36, F + lvl(seed, cx, cz) + 1, cz * D + 28); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, W), cz = fd(z, D), a = fm(x, W), b = fm(z, D), y = F + lvl(seed, cx, cz);
            // 邊緣 6 格漸變到隔壁的高度
            if (a < 6) y = blend(F + lvl(seed, cx - 1, cz), y, a, 6); if (b < 6) y = blend(F + lvl(seed, cx, cz - 1), F + lvl(seed, cx, cz), b, 6);
            if (a < 6 && b < 6) y = Math.min(F + lvl(seed, cx, cz), Math.min(F + lvl(seed, cx - 1, cz), F + lvl(seed, cx, cz - 1)));
            w.fill(x, F - 1, y, z, slab); if (fm(x, 5) == 0 || fm(z, 5) == 0) w.set(x, y, z, v(Blocks.POLISHED_ANDESITE));
            int hump = Math.abs(a - 36), roof = F + H - hump / 3;
            w.set(x, roof, z, fm(z, 7) == 0 || fm(x, 9) == 0 ? iron : glass); w.fill(x, F + H + 3, F + H + 4, z, v(Blocks.WHITE_CONCRETE));
            if (fm(x, 10) == 5 && fm(z, 10) == 5) { w.set(x, F + 17, z, glow(15)); w.set(x, F + 27, z, glow(15)); }
            boolean col = (a == 12 || a == 60) && fm(b, 14) == 7;
            if (col) { w.fill(x, y + 1, roof, z, iron); return; }
            if ((a == 12 || a == 60) && fm(b, 14) != 7) { w.set(x, F + 25, z, iron); int o = Math.abs(fm(b, 14) - 7); w.set(x, F + 26 + (7 - o) / 2, z, iron); }
            boolean side = a < 12 || a > 60;
            if (side) {                                                                 // 兩側：鐵捲門商店，上面是陽台
                int s = a < 12 ? a : W - 1 - a;
                if (b < 8 || a < 6) { if (b < 8) return; }
                w.fill(x, F + 19, F + 20, z, cream); if (s == 11) { w.set(x, F + 21, z, IRON); }
                if (s <= 6 && b >= 8) {
                    int t = fm(b - 8, 12); boolean open = u(seed, cx * 2L + (a < 12 ? 0 : 1), cz * 9L + (b - 8) / 12, 1112) < 0.45;
                    if (s == 6) { if (t == 0) w.fill(x, y + 1, F + 18, z, cream); else { w.fill(x, y + 6, F + 18, z, cream); if (!open) w.fill(x, y + 1, y + 5, z, shutter); else if (t < 9) w.set(x, y + 1, z, OAK); } if (fm(t, 6) == 3) w.fill(x, F + 22, F + 26, z, cream); }
                    else if (t == 0 || s == 0) { w.fill(x, y + 1, F + 18, z, cream); if (s == 0 && t == 6 && u(seed, x, z, 1113) < 0.3) { BlockState d = door(new String[]{"glass", "wooden", "metal", "blue"}[ri(seed, x, z, 1114, 4)]); if (d != null) putDoor(w, x, y + 1, z, d); } }
                    else { w.set(x, y + 7, z, cream); if (t == 6 && s == 3) w.set(x, y + 6, z, LANTERN.setValue(BlockStateProperties.HANGING, true)); if (t == 1 || t == 11) w.fill(x, y + 1, y + 3, z, v(u(seed, x, z, 1115) < 0.5 ? Blocks.BARREL : Blocks.BOOKSHELF)); if (s == 1 && t == 3 && u(seed, x, z, 1116) < 0.15) w.chest(x, y + 1, z, a < 12 ? EAST : WEST, h(seed, x, z, 1117)); }
                }
                return;
            }
            if (b < 7) return;                                                          // 橫向走道
            // 中庭攤位：佔了大部分空間
            int sx = fm(a - 14, 11), sz = fm(b - 8, 12), si = fd(a - 14, 11), sj = fd(b - 8, 12), k = ri(seed, cx * 5L + si, cz * 5L + sj, 1118, 7);
            if (Math.abs(a - 36) <= 2 || sx > 7 || sz > 8 || a > 57) return;
            BlockState cloth = v(new net.minecraft.world.level.block.Block[]{Blocks.RED_WOOL, Blocks.GREEN_WOOL, Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, Blocks.BLUE_WOOL, Blocks.PINK_WOOL, Blocks.ORANGE_WOOL}[k]);
            boolean corner = (sx == 0 || sx == 7) && (sz == 0 || sz == 8), rim = sx == 0 || sx == 7 || sz == 0 || sz == 8;
            if (corner) w.fill(x, y + 1, y + 4, z, v(Blocks.DARK_OAK_FENCE));
            w.set(x, y + 5 + (Math.min(sz, 8 - sz) > 2 ? 1 : 0), z, fm(sx, 2) == 0 ? cloth : v(Blocks.WHITE_WOOL));
            if (rim && !corner && !(sz == 0 && sx > 2 && sx < 5)) { w.set(x, y + 1, z, v(Blocks.SPRUCE_PLANKS)); double q = u(seed, x, z, 1119); w.set(x, y + 2, z, k == 5 ? v(q < 0.3 ? Blocks.POTTED_POPPY : q < 0.6 ? Blocks.POTTED_BLUE_ORCHID : Blocks.POTTED_FERN) : q < 0.15 ? LANTERN : q < 0.3 ? v(Blocks.DECORATED_POT) : q < 0.4 ? v(Blocks.CANDLE) : AIR); }
        }

        static int blend(int from, int to, int s, int n) { return from + Integer.signum(to - from) * Math.min(Math.abs(to - from), s + 1); }
    }

    /** 沉沒的潛艇：黑桃 A 號擱在六百米深的海溝上。窗外有一隻巨大的眼睛。 */
    static final class L83 extends Kit2 {
        static final int P = 320, CY = 110;
        final BlockState hull = m("sub_hull"), out = v(Blocks.BLACK_CONCRETE), deck = ModBlocks.st(ModBlocks.DECK_PLATE), rock = v(Blocks.DEEPSLATE);

        L83() { super("level_83"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 160, CY - 3, fd(z, P) * P + 160); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, P) - 160, dz = fm(z, P) - 160;
            int trench = (int) (Math.min(1, Math.abs(dx + Math.sin(z / 30.0) * 12) / 60.0) * 70 + nn(seed, x, z, 24, 1121) * 14), bed = Math.min(18 + trench, CY - 14);
            w.set(x, 0, z, BEDROCK); w.fill(x, 1, bed, z, rock);
            double taper = Math.abs(dz) > 82 ? Math.sqrt(Math.max(0, 1 - Math.pow((Math.abs(dz) - 82) / 26.0, 2))) : 1, R = 10.5 * taper;
            boolean cable = Math.abs(dz) > 82;
            w.fill(x, bed + 1, 249, z, WATER);
            eye(w, x, z, dx - 62, dz + 10, seed);
            if (Math.abs(dz) <= 108 && Math.abs(dx) <= 12) {
                for (int dy = -11; dy <= 11; dy++) {
                    double d = Math.hypot(dx, dy); int y = CY + dy; if (d > R) continue;
                    if (d > R - 1.2) w.set(x, y, z, out); else if (d > R - 2.3 || Math.abs(dz) > 84) w.set(x, y, z, hull);
                    else inside(w, x, y, z, dx, dy, dz, seed);
                }
                if (dx == -9 && fm(dz, 12) == 6 && Math.abs(dz) < 80 || dx == 9 && fm(dz, 12) == 6 && Math.abs(dz) < 80) { w.fill(x, CY, CY + 1, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); }
                if (dx == -10 && fm(dz, 12) == 6 && Math.abs(dz) < 80 || dx == 10 && fm(dz, 12) == 6 && Math.abs(dz) < 80) w.fill(x, CY, CY + 1, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS));
                // 指揮塔與逃生艙門
                if (Math.abs(dx) <= 3 && dz >= 20 && dz <= 34) {
                    boolean e = Math.abs(dx) == 3 || dz == 20 || dz == 34;
                    w.fill(x, CY + 9, CY + 20, z, e ? out : AIR); w.set(x, CY + 21, z, out);
                    if (!e) { w.fill(x, CY + 4, CY + 20, z, AIR); w.set(x, CY + 4, z, deck); }
                    if (dx == 2 && dz == 27) { w.fill(x, CY - 3, CY + 21, z, ladder(WEST)); w.set(x, CY + 21, z, v(Blocks.IRON_TRAPDOOR)); w.set(x, CY + 22, z, v(Blocks.IRON_TRAPDOOR).setValue(BlockStateProperties.WATERLOGGED, true)); }
                    if (dx == 2 && dz == 27) w.set(x, CY + 21, z, v(Blocks.OAK_TRAPDOOR).setValue(BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM));
                    if (dx == 2 && dz == 27) w.set(x, CY + 22, z, WATER);
                    if (dx == 3 && dz == 27) w.fill(x, CY - 3, CY + 20, z, out);
                    if (dx == 0 && dz == 27) w.set(x, CY + 19, z, v(Blocks.RED_STAINED_GLASS)); if (dx == 0 && dz == 28) w.set(x, CY + 18, z, glow(8));
                }
            }
        }

        void inside(Writer w, int x, int y, int z, int dx, int dy, int dz, long seed) {
            w.set(x, y, z, AIR);
            int ax = Math.abs(dx);
            if (dy == -4 || dy == 4) { w.set(x, y, z, deck); if (dx == 0 && fm(dz, 24) == 12 && dy == 4) w.set(x, y, z, AIR); }
            if (dy < -4) { if (fm(dz, 7) == 0) w.set(x, y, z, v(Blocks.IRON_BLOCK)); return; }
            int sec = fd(dz + 84, 24), t = fm(dz + 84, 24);
            if (t == 0) { w.set(x, y, z, hull); double r = Math.hypot(dx, dy + 2 - (dy > 4 ? 8 : 0)); if (r < 1.9 && dy != -4 && dy != 4) w.set(x, y, z, AIR); else if (r < 2.8) w.set(x, y, z, v(Blocks.IRON_BLOCK)); return; }        // 圓形艙口
            if (dx == 0 && fm(dz, 24) == 11 && dy > -4 && dy <= 4) { w.set(x, y, z, v(Blocks.IRON_BLOCK)); return; }
            if (dx == 0 && fm(dz, 24) == 12 && dy > -4 && dy <= 4) { w.set(x, y, z, ladder(S)); return; }
            if (dy == 3 && dx == 0 && fm(dz, 8) == 1) { w.set(x, y, z, sec == 2 ? DEAD : BULB); return; }
            if (dy == 6 && dx == 0 && fm(dz, 12) == 1) { w.set(x, y, z, BULB); return; }
            if (dy > 4) { if (ax == 6 && fm(dz, 3) == 0) w.set(x, y, z, v(Blocks.IRON_BLOCK)); return; }
            switch (fm(sec, 4)) {
                case 0 -> { if (ax >= 5 && ax <= 6 && fm(t, 4) != 0 && (dy == -3 || dy == -1 || dy == 1)) w.set(x, y, z, half(Blocks.WARPED_SLAB, false)); if (ax == 5 && fm(t, 4) == 0) w.set(x, y, z, v(Blocks.CHAIN)); }              // 鏈子吊著的綠色床墊
                case 1 -> { if (ax == 4 && dy == -3 && fm(t, 5) == 2) w.set(x, y, z, m("table_white")); if (ax == 4 && dy == -3 && (fm(t, 5) == 1 || fm(t, 5) == 3)) w.set(x, y, z, seat("seat_red", fm(t, 5) == 1 ? S : N)); }
                case 2 -> { if (ax >= 5 && dy >= -3 && dy <= -2) w.set(x, y, z, dy == -3 ? v(Blocks.IRON_BLOCK) : m("station_console")); if (ax == 7 && dy == 0 && u(seed, x, z, 1122) < 0.3) w.set(x, y, z, m("sticky_notes")); }
                default -> { if (ax >= 4 && dy >= -3 && dy <= -2 && t > 2) w.set(x, y, z, m("magnet_fridge")); if (ax == 7 && dy == 1 && u(seed, x, z, 1123) < 0.4) w.set(x, y, z, m("sticky_notes")); if (dx == 3 && dy == -3 && t == 12) w.chest(x, y, z, WEST, h(seed, x, z, 1124)); }     // 無窮無盡的冰箱
            }
        }

        /** 大觀察家：懸在舷窗外的一隻眼睛。 */
        void eye(Writer w, int x, int z, int a, int b, long seed) {
            double r = Math.hypot(a, b); if (r > 24) return;
            for (int dy = -24; dy <= 24; dy++) {
                double d = Math.sqrt(r * r + dy * dy); if (d > 24 || d < 21.5) continue;
                double iris = Math.hypot(b, dy);
                w.set(x, CY + dy, z, a < 0 && iris < 4 ? BLACK : a < 0 && iris < 11 ? v(Blocks.SHROOMLIGHT) : a < 0 && iris < 17 ? v(Blocks.WHITE_CONCRETE) : m("flesh"));
            }
        }
    }

    /** 移動迷宮：深綠色的高樹籬與礫石路，幾步之外就是霧；公園是安全的。 */
    static final class L84 extends Kit2 {
        static final int C = 10, PARK = 240;
        final BlockState hedge = leaf(Blocks.DARK_OAK_LEAVES), hedge2 = leaf(Blocks.SPRUCE_LEAVES);

        L84() { super("level_84"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PARK) * PARK + 25, F + 1, fd(z, PARK) * PARK + 35); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int px = fd(x, PARK), pz = fd(z, PARK), a = fm(x, PARK), b = fm(z, PARK);
            w.set(x, 0, z, BEDROCK); w.fill(x, F - 4, F - 1, z, DIRT); w.set(x, F, z, GRASS);
            boolean inPark = a >= 10 && a < 60 && b >= 10 && b < 60;
            if (inPark) { park(w, x, z, a - 10, b - 10, ri(seed, px, pz, 1131, 6), seed); return; }
            // 房間區：像郊區住宅的小屋子
            boolean rooms = a >= 130 && a < 160 && b >= 130 && b < 160;
            if (rooms) {
                int p = a - 130, q = b - 130; w.set(x, F, z, OAK); w.set(x, F + 8, z, DOAK);
                boolean e = p == 0 || q == 0 || p == 29 || q == 29, mid = p == 15 || q == 15;
                if (e || mid) { w.fill(x, F + 1, F + 7, z, e ? ModBlocks.st(ModBlocks.VINYL_SIDING) : m("cream_wall")); int t = p == 0 || p == 29 || p == 15 ? q : p; if (fm(t, 15) >= 7 && fm(t, 15) <= 8) w.fill(x, F + 1, F + 3, z, AIR); if (p == 15 && q == 4) w.fill(x, F + 1, F + 2, z, m("party_poster")); return; }
                int k = (p > 15 ? 1 : 0) + (q > 15 ? 2 : 0); if (nn(seed, x, z, 5, 1132) > 0.4) furnish(w, x, z, fm(p - 1, 15), fm(q - 1, 15), 14, 14, F, new String[]{"living", "kitchen", "bed", "bath"}[k], seed);
                if (fm(p, 15) == 8 && fm(q, 15) == 8) w.set(x, F + 7, z, BULB); return;
            }
            boolean gate = (b == 9 || b == 60) && a >= 33 && a <= 37 || (a == 9 || a == 60) && b >= 33 && b <= 37;
            int ma = fm(x, C), mb = fm(z, C);
            boolean wl = wall(x, z, C, 5, 5, 0, seed, 1133);
            // 走道 5 格寬；牆 5 格厚。每個格子往東或往北開一個口，另外隨機多開一些
            int cx = fd(x, C), cz = fd(z, C); boolean east = u(seed, cx, cz, 1134) < 0.5, extra = u(seed, cx, cz, 1135) < 0.18;
            if (ma < 5 && mb >= 5) wl = !(east || extra); else if (mb < 5 && ma >= 5) wl = !(!east || extra);
            if (gate) wl = false;
            if (!wl) { w.set(x, F, z, v(Blocks.GRAVEL)); if (ma == 7 && mb == 7 && u(seed, cx, cz, 1136) < 0.02) w.chest(x, F + 1, z, S, h(seed, x, z, 1137)); return; }
            int top = 13 + ri(seed, fd(x, 3), fd(z, 3), 1138, 2);
            w.fill(x, F + 1, F + top, z, nn(seed, x, z, 7, 1139) > 0.6 ? hedge2 : hedge);
            if (ma == 4 && mb == 7 && u(seed, cx, cz, 1140) < 0.05) { String st = u(seed, cx, cz, 1141) < 0.6 ? "blue" : "wooden"; BlockState d = door(st); if (d != null) { putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, v(Blocks.STONE_BRICKS)); } }
        }

        void park(Writer w, int x, int z, int p, int q, int k, long seed) {
            boolean path = Math.abs(p - 25) <= 2 || Math.abs(q - 25) <= 2 || Math.abs(Math.hypot(p - 25, q - 25) - 14) < 1.5;
            if (path) { w.set(x, F, z, ModBlocks.st(ModBlocks.SIDEWALK)); if (p == 17 && q == 25 || p == 33 && q == 25) w.set(x, F + 1, z, v(Blocks.BARREL)); return; }
            if (k == 2) w.set(x, F, z, v(Blocks.PODZOL));                                // 死去的公園
            if (k == 3 && fm(p, 9) == 4 && fm(q, 9) == 4) { w.fill(x, F + 1, F + 1 + ri(seed, x, z, 1142, 4), z, v(Blocks.PURPLE_GLAZED_TERRACOTTA)); return; }                             // 切出公園：一切都在震動
            BlockState lv = k == 1 ? leaf(Blocks.CHERRY_LEAVES) : k == 2 ? AIR : leaf(Blocks.OAK_LEAVES);
            if (k != 3) Outdoor2.tree(w, x, z, F, 11, 8, 0.6, k == 1 ? Blocks.CHERRY_LOG : Blocks.OAK_LOG, lv, seed, 1143, (i, j) -> F);
            if (k == 1 && u(seed, x, z, 1144) < 0.3) w.set(x, F + 1, z, v(Blocks.ALLIUM));
            if (p == 20 && q == 12) w.set(x, F + 1, z, seat("seat_wood", S));
            if (p == 30 && q == 30) w.chest(x, F + 1, z, N, h(seed, x, z, 1145));
        }
    }

    /** 光芒永存：煙霧下的塑膠草平原、光禿的礦山、無盡的瀝青、堆滿垃圾的海灘。 */
    static final class L85 extends Kit2 {
        static final int B = 420;
        final BlockState grass = m("plastic_grass"), rock = v(Blocks.TERRACOTTA), asphalt = v(Blocks.BROWN_CONCRETE_POWDER);
        final House mansion = new House(34, 24, 2, 8, QUARTZ, v(Blocks.POLISHED_DIORITE), v(Blocks.SMOOTH_QUARTZ), v(Blocks.TINTED_GLASS), LAMP, "living", "kitchen", "store", "bed", "bath", "bed");

        L85() { super("level_85"); }

        /** 0 草原、1 礦山、2 瀝青、3 海灘；相鄰的格子在交界處用高度漸變。 */
        static double hill(long seed, int x, int z) { return nn(seed, x, z, 260, 1151); }
        static int zone(long seed, int x, int z) { double h = hill(seed, x, z); return h > 0.62 ? 1 : h < 0.30 ? 3 : nn(seed, x, z, 210, 1153) > 0.55 ? 2 : 0; }
        static int ground(long seed, int x, int z) {
            double h = hill(seed, x, z);
            if (h > 0.62) return F + 12 + (int) (Math.min(1, (h - 0.62) * 8) * (nn(seed, x, z, 34, 1155) * 56));
            if (h < 0.30) return F + 12 - (int) ((0.30 - h) * 70);
            double t = Math.min(1, Math.min(0.62 - h, h - 0.30) * 12); int cx = fd(x, 150), cz = fd(z, 150);
            if (u(seed, cx, cz, 1156) < 0.35) t *= Math.min(1, Math.max(0, Math.max(fm(x, 150) - 46, fm(z, 150) - 36)) / 24.0) * Math.min(1, Math.min(150 - fm(x, 150), 150 - fm(z, 150)) / 24.0);      // 建築附近是平的
            t *= Math.min(1, Math.max(0, 0.55 - nn(seed, x, z, 210, 1153)) * 14);
            return F + 12 + (int) (t * nn(seed, x, z, 62, 1157) * 26);
        }

        @Override public BlockPos spawn(int x, int z, long seed) {
            for (int i = 0; i < 60; i++) { int p = x + i * 37, q = z + i * 53; if (zone(seed, p, q) == 0 && zone(seed, p + 12, q) == 0 && !(fm(p, 20) == 10 && fm(q, 20) == 10) && !lot(seed, p, q)) return at(p, ground(seed, p, q) + 1, q); }
            return at(x, ground(seed, x, z) + 1, z);
        }

        static boolean lot(long seed, int x, int z) { int cx = fd(x, 150), cz = fd(z, 150); return u(seed, cx, cz, 1156) < 0.35 && fm(x, 150) < 44 && fm(z, 150) < 34; }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), k = zone(seed, x, z), cx = fd(x, 150), cz = fd(z, 150);
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 8, g - 1, z, v(Blocks.COARSE_DIRT));
            int lx = cx * 150 + 20, lz = cz * 150 + 16;
            boolean lot = lot(seed, x, z) && hill(seed, lx, lz) < 0.6 && hill(seed, lx, lz) > 0.33 && g == F + 12;
            if (lot) {
                w.set(x, g, z, ModBlocks.st(ModBlocks.SIDEWALK)); int a = fm(x, 150) - 4, b = fm(z, 150) - 4;
                if (u(seed, cx, cz, 1157) < 0.5) { house(w, x, z, a, b, g, mansion, null, seed); return; }
                if (a < 0 || b < 0 || a >= 36 || b >= 28) return;                        // 倉庫：防彈玻璃、堆到天花板的紙箱
                boolean e = a == 0 || b == 0 || a == 35 || b == 27; w.fill(x, g + 13, g + 14, z, v(Blocks.IRON_BLOCK));
                if (e) { w.fill(x, g + 1, g + 13, z, b == 27 && fm(a, 6) > 1 ? v(Blocks.TINTED_GLASS) : ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE)); if (b == 27 && Math.abs(a - 18) <= 1) w.fill(x, g + 1, g + 4, z, AIR); return; }
                if (fm(a, 7) >= 3 && fm(a, 7) <= 5 && b > 2 && b < 24 && fm(b, 8) != 0) w.fill(x, g + 1, g + 1 + ri(seed, fd(x, 2), fd(z, 2), 1158, 6), z, v(u(seed, x, z, 1159) < 0.6 ? Blocks.SMOOTH_SANDSTONE : Blocks.WHITE_CONCRETE));
                if (fm(a, 12) == 7 && fm(b, 9) == 0) w.set(x, g + 12, z, u(seed, x, z, 1160) < 0.6 ? LAMP : DEAD); if (a == 2 && b == 2) w.chest(x, g + 1, z, S, h(seed, x, z, 1161));
                return;
            }
            switch (k) {
                case 0 -> {
                    w.set(x, g, z, grass);
                    int a = fm(x, 20) - 10, b = fm(z, 20) - 10;                          // 灑水器噴的是黑水
                    if (a == 0 && b == 0) { w.set(x, g + 1, z, v(Blocks.LIGHTNING_ROD)); } else if (Math.abs(a) + Math.abs(b) == 1 && u(seed, fd(x, 20), fd(z, 20), 1162) < 0.4) w.set(x, g, z, m("black_acid"));
                }
                case 1 -> {
                    w.fill(x, g - 6, g, z, nn(seed, x, z, 12, 1163) > 0.55 ? v(Blocks.RED_SANDSTONE) : rock);
                    int a = fm(x, 60) - 30, b = fm(z, 60) - 30;                          // 礦井
                    if (Math.abs(a) <= 3 && Math.abs(b) <= 3 && u(seed, fd(x, 60), fd(z, 60), 1164) < 0.5) { if (Math.abs(a) == 3 || Math.abs(b) == 3) { w.fill(x, 8, g + 1, z, v(Blocks.SPRUCE_PLANKS)); } else { w.fill(x, 6, g + 1, z, AIR); w.set(x, 5, z, STONE); w.fill(x, 6, 8, z, WATER); if (a == 2 && b == 0) w.fill(x, 6, g + 1, z, ladder(WEST)); } }
                }
                case 2 -> {                                                              // 「公路」：一片平地，標線指向四面八方
                    w.set(x, g, z, asphalt); int a = fm(x, 48), b = fm(z, 62);
                    if (a == 0 && fm(z, 10) < 6 || b == 0 && fm(x, 10) < 6 || fm(x + z, 97) == 0 && nn(seed, x, z, 80, 1165) > 0.5) w.set(x, g, z, v(Blocks.WHITE_CONCRETE));
                    if (a == 24 && b == 31) w.set(x, g, z, m("sewer_grate"));
                    int p = fm(x, 144) - 40, q = fm(z, 186) - 70;                        // 圖裡那座空蕩蕩的看台
                    if (p >= 0 && p < 52 && q >= 0 && q < 16) { w.set(x, g, z, v(Blocks.SMOOTH_STONE)); if (q < 11) w.fill(x, g + 1, g + 4 + (10 - q), z, v(fm(q, 2) == 0 ? Blocks.SMOOTH_STONE : Blocks.LIGHT_GRAY_CONCRETE)); if (fm(p, 10) == 1 && (q == 1 || q == 9)) w.fill(x, g + 1, g + 21, z, v(Blocks.WHITE_CONCRETE)); w.set(x, g + 21 + q / 6, z, v(Blocks.WHITE_CONCRETE)); if (q > 11) w.set(x, g + 21 + q / 6, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (p == 0 && q < 11) w.fill(x, g + 1, g + 1 + (10 - q) + 3, z, v(Blocks.WHITE_CONCRETE)); }
                }
                default -> {
                    w.fill(x, g - 2, g, z, SAND); if (g < F + 11) w.fill(x, g + 1, F + 11, z, g < F + 9 ? WATER : m("black_acid"));
                    if (g < F + 9) w.set(x, F + 11, z, WATER);
                    if (g >= F + 11 && u(seed, x, z, 1166) < 0.12) w.set(x, g + 1, z, v(new net.minecraft.world.level.block.Block[]{Blocks.WHITE_CARPET, Blocks.LIGHT_BLUE_CARPET, Blocks.RED_CARPET, Blocks.GREEN_CARPET}[ri(seed, x, z, 1167, 4)]));
                    int a = fm(x, 120) - 60, b = fm(z, 120) - 60;                        // 霧裡的起重機
                    if (Math.abs(a) <= 1 && Math.abs(b) <= 1) w.fill(x, g, F + 60, z, v(Blocks.YELLOW_TERRACOTTA)); if (Math.abs(b) <= 1 && a >= -14 && a <= 40) w.set(x, F + 61, z, v(Blocks.YELLOW_TERRACOTTA)); if (b == 0 && a == 38) w.fill(x, F + 30, F + 60, z, v(Blocks.CHAIN));
                }
            }
        }
    }

    /** 水門塔：三十一層的圓柱形辦公大樓。低層的隔間小得奇怪，越高越寬敞，頂樓是老闆的辦公室。 */
    static final class L86 extends Kit2 {
        static final int P = 192, R = 46, FH = 7, FL = 31;
        final BlockState marble = m("lobby_marble"), blk = v(Blocks.POLISHED_BLACKSTONE), white = v(Blocks.WHITE_CONCRETE), carpet = ModBlocks.st(ModBlocks.OFFICE_CARPET), glass = v(Blocks.LIGHT_BLUE_STAINED_GLASS), wood = v(Blocks.STRIPPED_DARK_OAK_WOOD), cream = m("cream_wall");

        L86() { super("level_86"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 96, 6, fd(z, P) * P + 96 + 38); }

        static int fy(int k) { return k == 0 ? 5 : 5 + 14 + (k - 1) * FH; }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, P) - 96, dz = fm(z, P) - 96; double r = Math.hypot(dx, dz);
            w.set(x, 3, z, BEDROCK); w.set(x, 4, z, ModBlocks.st(ModBlocks.ASPHALT));
            if (r > R + 1) { if (r > R + 30 && (fm(x, P) == 0 || fm(z, P) == 0)) return; return; }
            int ax = Math.abs(dx), az = Math.abs(dz);
            boolean shell = r > R, core = ax <= 9 && az <= 9;
            for (int k = 0; k < FL; k++) {
                int y = fy(k), H = k == 0 ? 14 : FH;
                w.set(x, y, z, k == 0 ? (lobbyFloor(dx, dz, r)) : k == 5 ? OAK : k == 14 ? v(Blocks.STONE_BRICKS) : k >= 27 ? v(Blocks.RED_TERRACOTTA) : carpet);
                if (shell) { w.fill(x, y + 1, y + H - 1, z, fm((int) (Math.atan2(dz, dx) * R), 6) == 0 ? white : glass); if (k == 0 && dz > 0 && ax <= 3) { w.fill(x, y + 1, y + 5, z, blk); if (ax <= 1) w.fill(x, y + 1, y + 3, z, ax == 0 ? AIR : blk); if (dx == 0) putDoor(w, x, y + 1, z, ModBlocks.st(ModBlocks.GLASS_DOOR)); } continue; }
                w.set(x, y + H - 1, z, k == 0 ? cream : ModBlocks.st(ModBlocks.CEILING_TILE));
                if (core) { core(w, x, z, dx, dz, k, y, H, seed); continue; }
                if (k == 0) { lobby(w, x, z, dx, dz, r, y, seed); continue; }
                floor(w, x, z, dx, dz, r, k, y, seed);
            }
            w.set(x, fy(FL - 1) + FH, z, white);
        }

        BlockState lobbyFloor(int dx, int dz, double r) { int ax = Math.abs(dx); return ax == 6 || ax == 7 || ax == 14 || ax == 15 ? blk : ax == 5 || ax == 8 ? white : fm(dz, 12) <= 1 && ax > 8 ? blk : marble; }

        /** 電梯與樓梯：四邊各一段，每層走一圈。 */
        void core(Writer w, int x, int z, int dx, int dz, int k, int y, int H, long seed) {
            int ax = Math.abs(dx), az = Math.abs(dz); boolean e = ax == 9 || az == 9;
            if (e) { w.fill(x, y + 1, y + H, z, k == 0 ? marble : cream); if (dz == 9 && dx >= -8 && dx <= -7) w.fill(x, y + 1, y + 3, z, AIR); if (dz == 9 && (dx == 2 || dx == 5)) w.fill(x, y + 1, y + 2, z, v(Blocks.IRON_BLOCK)); return; }
            if (dx > -5) { w.fill(x, y + 1, y + H, z, STONE); return; }                    // 電梯井（沒有電）
            int st = 7 - dz;                                                              // 西側樓梯：來回兩段
            boolean first = dx <= -7; int hf = H / 2, run = first ? st : 14 - st;
            if (k > 0) w.set(x, y, z, dz >= 7 ? STONE : AIR);
            if (k > 0 && !first && dz < 7) { int ph = k == 1 ? 14 : FH; int yy = fy(k - 1) + Math.min(ph, Math.max(ph / 2, ph / 2 + (dz + 7) * (ph - ph / 2) / 13)); w.set(x, yy, z, STONE); }
            if (k < FL - 1) { if (first && dz < 7) w.set(x, y + Math.min(hf, Math.max(0, (6 - dz) * hf / 12 + 0)), z, STONE); if (dz <= -7) w.set(x, y + hf, z, STONE); }
            w.set(x, y + H - 1, z, k == 0 || true ? AIR : AIR); if (dx == -8 && dz == 8) w.set(x, y + H - 2, z, v(Blocks.PEARLESCENT_FROGLIGHT));
            if (k > 0 && !first && dz < 7 && dz >= 5) w.set(x, y, z, STONE);
        }

        void lobby(Writer w, int x, int z, int dx, int dz, double r, int y, long seed) {
            int ax = Math.abs(dx);
            if (r > 43 && dz < 30) w.fill(x, y + 1, y + 12, z, fm(dz, 9) < 2 ? marble : wood);
            if (ax == 4 && dz == 24 || ax == 0 && dz == 24) w.set(x, y + 12, z, glow(15));
            if (dx == 0 && fm(dz, 10) == 4) { w.set(x, y + 12, z, v(Blocks.CHAIN)); w.set(x, y + 11, z, v(Blocks.SHROOMLIGHT)); w.set(x, y + 5, z, glow(12)); }                   // 吊燈
            if (ax == 24 && fm(dz, 10) == 4) { w.set(x, y + 12, z, LAMP); w.set(x, y + 5, z, glow(11)); }
            if (dx == -18 && dz > 14 && dz < 34 && fm(dz, 5) != 0) w.set(x, y + 1, z, seat("seat_black", EAST));
            if (dx == -20 && dz > 14 && dz < 34) w.fill(x, y + 1, y + 11, z, wood); if (dx == -19 && dz == 24) for (int i = 0; i < 4; i++) w.set(x, y + 4 + i, z, v(Blocks.WHITE_TERRACOTTA));
            if (dx >= 18 && dx <= 24 && dz > 20 && dz < 32) { int s = Math.min(3, (dx - 17) / 2); w.fill(x, y, y + s, z, marble); if ((dz == 21 || dz == 31)) w.set(x, y + s + 1, z, IRON); }                                                           // 弧形台階與黑鐵欄杆
            if (dx == 26 && (dz == 22 || dz == 30)) { w.set(x, y + 1, z, blk); w.fill(x, y + 2, y + 4, z, leaf(Blocks.JUNGLE_LEAVES)); }
            if (dz <= -16 && dz >= -34 && ax < 26) { int p = dx + 26, q = dz + 34; w.set(x, y, z, v(Blocks.RED_TERRACOTTA)); if (fm(p, 7) == 3 && fm(q, 6) == 3) w.set(x, y + 1, z, m("table_wood")); if ((fm(p, 7) == 2 || fm(p, 7) == 4) && fm(q, 6) == 3) w.set(x, y + 1, z, seat("seat_red", fm(p, 7) == 2 ? EAST : WEST)); if (fm(p, 14) == 7 && fm(q, 12) == 6) { w.set(x, y + 12, z, LANTERN.setValue(BlockStateProperties.HANGING, true)); w.set(x, y + 5, z, glow(11)); } }     // 無臉靈餐廳 Malio's
        }

        void floor(Writer w, int x, int z, int dx, int dz, double r, int k, int y, long seed) {
            int g = k < 8 ? 6 : k < 17 ? 9 : k < 26 ? 14 : 22;                            // 隔間大小隨樓層長大
            if (fm(dx, 8) == 4 && fm(dz, 8) == 4) w.set(x, y + FH - 1, z, u(seed, x + k * 5L, z, 1171) < 0.8 ? LAMP : DEAD);
            boolean corr = Math.max(Math.abs(dx), Math.abs(dz)) <= 12 || r > 42;
            if (corr) return;
            if (k == 5) { if (fm(dx, 16) == 0 && Math.abs(fm(dz, 12) - 6) <= 3) for (int i = 0; i < 5; i++) w.set(x, y + 1 + i, z, canvas(ri(seed, x, fd(z, 12), 1172, 8), fm(dz, 12) - 3, i, 7, 5)); return; }                                            // 五樓的畫廊
            if (k == 14) { if (fm(dx, 12) == 0 && fm(dz, 12) == 0) w.fill(x, y + 1, y + 5, z, v(Blocks.STONE_BRICKS)); if (dz < -20 && Math.abs(dx) <= 3) { w.set(x, y + 1, z, v(Blocks.STONE_BRICKS)); if (dx == 0 && dz == -26) w.set(x, y + 2, z, seat("seat_red", S)); } if (fm(dx, 24) == 12 && fm(dz, 24) == 0) w.fill(x, y + 2, y + 5, z, v(Blocks.BLUE_WOOL)); return; }                         // 十四樓的王國
            int a = fm(dx, g), b = fm(dz, g);
            boolean wl = a == 0 || b == 0;
            if (k >= 30) { if (dz < -30 && Math.abs(dx) <= 3 && dz > -33) w.set(x, y + 1, z, wood); if (dx == 0 && dz == -34) w.set(x, y + 1, z, seat("seat_black", S)); if (r > 38 && dz < -20) w.fill(x, y + 1, y + 4, z, v(Blocks.BOOKSHELF)); return; }     // 老闆的辦公室
            if (wl) { int t = a == 0 ? b : a; if (Math.abs(t - g / 2) <= 0 || Math.abs(t - g / 2) == 1 && g > 6) return; w.fill(x, y + 1, y + (k < 17 ? 3 : FH - 2), z, k < 17 ? v(Blocks.LIGHT_GRAY_WOOL) : cream); if (a != 0 && t == g / 2 + 2 && u(seed, x + 3L * k, z, 1173) < 0.012) { BlockState d = door("wooden"); if (d != null) putDoor(w, x, y + 1, z, d); } return; }
            if (a == 1 && b == g - 1) w.set(x, y + 1, z, m("table_white")); if (a == 2 && b == g - 1) w.set(x, y + 1, z, m("table_white")); if (a == 1 && b == g - 2) w.set(x, y + 1, z, seat("seat_black", S));
            if (a == g - 1 && b == 1 && u(seed, x + k, z, 1174) < 0.03) w.chest(x, y + 1, z, S, h(seed, x, z, 1175 + k));
        }
    }

    /** 時間長廊：綿延數哩的橄欖色走廊，嵌在牆裡的空畫框，兩側的門都鎖著。 */
    static final class L87 extends Kit2 {
        static final int P = 48, L = 768;
        final BlockState wall = m("olive_wall"), carpet = v(Blocks.SMOOTH_SANDSTONE), ceil = v(Blocks.WHITE_TERRACOTTA), frame = m("empty_frame"), trim = v(Blocks.WHITE_CONCRETE);

        L87() { super("level_87"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 6, F + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), t = fm(z, L), i = fd(x, P);
            w.fill(x, F - 1, F, z, STONE); w.fill(x, F + 12, F + 13, z, STONE);
            boolean cross = t < 9;                                                      // 很久才有一條橫的
            if (a > 12 && !cross) { w.fill(x, F + 1, F + 11, z, a < 16 || a > P - 4 || t < 13 || t > L - 4 ? wall : AIR); return; }
            w.set(x, F, z, carpet); w.set(x, F + 11, z, ceil);
            boolean e = !cross && (a == 0 || a == 12) || cross && (t == 0 || t == 8) && a > 12;
            if (e) {
                w.fill(x, F + 1, F + 11, z, wall); w.set(x, F + 1, z, trim); w.set(x, F + 10, z, trim);
                int s = cross ? a : z, o = fm(s, 9);
                if (o <= 2) { w.fill(x, F + 1, F + 5, z, trim); if (o == 1) { double q = u(seed, x, z, 1181); BlockState d = q < 0.05 ? door("white") : null; if (d != null) putDoor(w, x, F + 1, z, d); else { w.fill(x, F + 1, F + 2, z, q > 0.985 ? m("party_poster") : v(Blocks.STRIPPED_OAK_WOOD)); w.set(x, F + 3, z, trim); } } }
                else if (o >= 4 && o <= 7) w.fill(x, F + 4, F + 7, z, frame);
                return;
            }
            if (fm(z, 9) == 4 && a == 6 || cross && fm(x, 9) == 4 && t == 4) { w.set(x, F + 10, z, u(seed, x, z, 1182) < 0.9 ? LAMP : FLICKER); w.set(x, F + 5, z, glow(11)); }
            if (a == 1 && fm(z, 190) == 60) { w.set(x, F + 1, z, m("table_wood")); w.set(x, F + 2, z, v(Blocks.CANDLE)); }                                                             // 每隔很遠一張放著鑰匙的桌子
            if (a == 11 && fm(z, 380) == 200) w.chest(x, F + 1, z, WEST, h(seed, x, z, 1183));
            if (fm(z, 570) > 300 && fm(z, 570) < 308 && u(seed, x, z, 1184) < 0.35) w.set(x, F + 1, z, v(new net.minecraft.world.level.block.Block[]{Blocks.RED_CARPET, Blocks.YELLOW_CARPET, Blocks.BLUE_CARPET, Blocks.LIME_CARPET}[ri(seed, x, z, 1185, 4)]));     // 派對門前的彩紙
        }
    }

    /** 默湖：沒有聲音的黑色湖泊，四周是黑壓壓的林山。 */
    static final class L88 extends Kit2 {
        static final int P = 1200, R = 260;

        L88() { super("level_88"); }

        static double dist(long seed, int x, int z) { return Math.hypot(fm(x, P) - P / 2.0, (fm(z, P) - P / 2.0) * 1.15) + (nn(seed, x, z, 80, 1191) - 0.5) * 70; }
        /** 從湖心往南走，第一塊離水不到十格的岸邊。 */
        static int shore(long seed, int x, int z) { for (int i = 120; i < 400; i++) if (dist(seed, x, z + i) - R > 6) return z + i; return z + 300; }
        static int ground(long seed, int x, int z) {
            double d = dist(seed, x, z) - R;
            return d < 0 ? F + 30 - (int) Math.min(54, -d * 0.45 + 1) : F + 30 + (int) (Math.min(1, d / 200) * 58 * (0.5 + nn(seed, x, z, 90, 1192)) + Math.min(1.5, d * 0.1));
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + P / 2, sz = shore(seed, sx, fd(z, P) * P + P / 2); return at(sx, Math.max(F + 30, ground(seed, sx, sz)) + 1, sz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), sea = F + 29; double d = dist(seed, x, z) - R;
            w.set(x, 0, z, BEDROCK); w.fill(x, Math.max(1, g - 6), g - 1, z, d < 0 ? v(Blocks.GRAVEL) : DIRT); w.set(x, g, z, d < 14 ? v(Blocks.COARSE_DIRT) : v(Blocks.PODZOL));
            if (g < sea) { w.fill(x, g + 1, sea, z, WATER); return; }
            if (d > 22) Outdoor2.tree(w, x, z, g, 7, 17, 0.8, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 1193, (p, q) -> ground(seed, p, q));
            else if (u(seed, x, z, 1194) < 0.03) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    /** 驚懼公園：秋天的黑夜，迷宮似的人行道與一塊塊樹林；帳篷、髒廁所、變質的杏仁水。 */
    static final class L89 extends Kit2 {
        static final int C = 72;
        final BlockState walk = ModBlocks.st(ModBlocks.SIDEWALK), leaves = v(Blocks.BROWN_TERRACOTTA);

        L89() { super("level_89"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 3, F + 1, fd(z, C) * C + 3); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C), b = fm(z, C), k = ri(seed, cx, cz, 1201, 9);
            w.set(x, 0, z, BEDROCK); w.fill(x, F - 4, F - 1, z, DIRT); w.set(x, F, z, GRASS);
            double bend = Math.sin(z / 11.0) * 3 * Math.min(1, Math.min(b, C - b) / 12.0), bend2 = Math.sin(x / 13.0) * 3 * Math.min(1, Math.min(a, C - a) / 12.0);
            boolean path = Math.abs(a - 3 - Math.max(0, bend)) <= 1.6 || Math.abs(b - 3 - Math.max(0, bend2)) <= 1.6 || k < 5 && Math.abs(a - b) <= 1;
            if (path) {
                w.set(x, F, z, nn(seed, x, z, 6, 1202) > 0.62 ? leaves : walk);
                return;
            }
            if (a == 8 && b == 8) { w.fill(x, F + 1, F + 7, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 8, z, u(seed, cx, cz, 1203) < 0.18 ? v(Blocks.OCHRE_FROGLIGHT) : v(Blocks.GRAY_STAINED_GLASS)); return; }
            int p = a - 40, q = b - 14;                                                  // 建築空地
            if (k == 5 && p >= 0 && p < 20 && q >= 0 && q < 14) {                        // 廁所
                boolean e = p == 0 || q == 0 || p == 19 || q == 13; w.set(x, F, z, m("moldy_tile")); w.fill(x, F + 9, F + 10, z, v(Blocks.DARK_OAK_PLANKS));
                if (e) { w.fill(x, F + 1, F + 8, z, ModBlocks.st(ModBlocks.GRIMY_BRICK)); if (q == 13 && (p == 5 || p == 14)) w.fill(x, F + 1, F + 3, z, AIR); if (q == 13 && p == 10) { BlockState d = u(seed, cx, cz, 1204) < 0.6 ? door("metal") : null; if (d != null) putDoor(w, x, F + 1, z, d); } }
                else if (fm(p, 4) == 0 && q < 5) w.fill(x, F + 1, F + 3, z, m("moldy_wall")); else if (fm(p, 4) == 2 && q == 1) w.set(x, F + 1, z, v(Blocks.CAULDRON)); else if (p == 10 && q == 8) w.set(x, F + 8, z, FLICKER);
                return;
            }
            if (k == 6 && Math.abs(p - 8) <= 4 && q >= 2 && q <= 10) {                   // 帳篷
                int o = Math.abs(p - 8); w.set(x, F + 5 - o, z, v(Blocks.GREEN_WOOL)); if (q == 2) w.fill(x, F + 1, F + 5 - o, z, v(Blocks.GREEN_WOOL)); if (o == 0 && q == 4) w.chest(x, F + 1, z, S, h(seed, x, z, 1205)); if (o == 2 && q == 6) w.set(x, F + 1, z, v(Blocks.BROWN_CARPET)); if (o == 1 && q == 9) w.set(x, F, z, v(Blocks.RED_TERRACOTTA)); return;
            }
            if (k == 7 && Math.hypot(p - 8, q - 14) < 9) { w.set(x, F, z, WATER); w.set(x, F - 1, z, v(Blocks.MUD)); return; }
            if (k == 8 && Math.hypot(p - 8, q - 12) < 9) { if (p == 4 && q == 12 || p == 12 && q == 12) w.fill(x, F + 1, F + 6, z, v(Blocks.IRON_BARS)); if (q == 12 && p >= 4 && p <= 12) w.set(x, F + 7, z, v(Blocks.IRON_BLOCK)); if ((p == 7 || p == 9) && q == 12) { w.fill(x, F + 3, F + 6, z, v(Blocks.CHAIN)); w.set(x, F + 2, z, half(Blocks.DARK_OAK_SLAB, false)); } return; }
            BlockState lv = u(seed, fd(x, 9), fd(z, 9), 1206) < 0.4 ? AIR : v(new net.minecraft.world.level.block.Block[]{Blocks.ORANGE_TERRACOTTA, Blocks.BROWN_TERRACOTTA, Blocks.YELLOW_TERRACOTTA}[ri(seed, cx, cz, 1207, 3)]);
            if (a > 8 && b > 8 && Outdoor2.tree(w, x, z, F, 8, 13, 0.72, Blocks.DARK_OAK_LOG, lv, seed, 1208, (i, j) -> F)) return;
            if (u(seed, x, z, 1209) < 0.16) w.set(x, F, z, leaves);
            if (u(seed, x, z, 1210) < 0.01) w.set(x, F + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    /** 新房：紅磚白柱的兩層大屋，後院有一棵老橡樹。房子底下還留著它以前的樣子。 */
    static final class L90 extends Kit2 {
        static final int P = 224;
        final BlockState brick = v(Blocks.BRICKS), cream = m("cream_wall");
        final House h = new House(44, 30, 2, 7, brick, OAK, v(Blocks.STONE_BRICKS), GLASS, LANTERN, "living", "kitchen", "bath", "bed", "bed", "office");

        L90() { super("level_90"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 112, F + 1, fd(z, P) * P + 170); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 90, b = fm(z, P) - 100;
            w.set(x, 0, z, BEDROCK); w.fill(x, F - 20, F - 1, z, DIRT); w.set(x, F, z, GRASS);
            boolean path = Math.abs(a - 22) <= 2 && b >= 30;
            int s = fm(z, P); boolean road = s >= 190 && s < 206;
            if (road) { w.set(x, F, z, ModBlocks.st(ModBlocks.ASPHALT)); return; }
            if (path) w.set(x, F, z, brick);
            jail(w, x, z, a, b, seed);
            if (a >= -1 && a <= 44 && b >= -1 && b <= 30) {
                boolean in = house(w, x, z, a, b, F, h, null, seed);
                int top = h.top(F);
                if (b >= 24 && b <= 29 && (fm(a, 14) >= 5 && fm(a, 14) <= 9) && a > 2 && a < 42) { int o = Math.abs(fm(a, 14) - 7); if (o <= 2) { w.fill(x, top + 1, top + 8 - o, z, b == 29 ? (o == 0 ? GLASS : v(Blocks.WHITE_CONCRETE)) : brick); w.set(x, top + 9 - o, z, v(Blocks.STONE_BRICKS)); } }    // 老虎窗
                if (a == 41 && b >= 2 && b <= 3 && in) { w.fill(x, F - 9, F, z, ladder(WEST)); }
                return;
            }
            if (b >= 30 && b <= 36 && a >= 8 && a <= 36) {                               // 白柱門廊
                w.set(x, F, z, v(Blocks.SMOOTH_STONE)); if (b == 36 && (a == 8 || a == 15 || a == 29 || a == 36)) w.fill(x, F + 1, F + 14, z, v(Blocks.QUARTZ_PILLAR)); w.set(x, F + 15, z, v(Blocks.WHITE_CONCRETE)); if (b == 33 && a == 22) w.set(x, F + 14, z, LANTERN.setValue(BlockStateProperties.HANGING, true));
                if (b == 32 && (a == 12 || a == 32)) w.set(x, F + 1, z, seat("seat_wood", S)); return;
            }
            int ox = a - 22, oz = b + 40; double r = Math.hypot(ox, oz);                 // 後院的老橡樹
            if (r < 2.3) w.fill(x, F + 1, F + 17, z, v(Blocks.STRIPPED_OAK_LOG));
            if (r < 17) { int dome = (int) Math.sqrt(289 - r * r); if (nn(seed, x, z, 4, 1211) > 0.2) w.fill(x, F + 13 + (int) (r * 0.25), F + 13 + dome, z, leaf(Blocks.OAK_LEAVES)); return; }
            if (Math.abs(a - 22) == 60 && b > -70 && b < 80 || b == -70 && Math.abs(a - 22) <= 60) { w.set(x, F + 1, z, v(Blocks.BIRCH_FENCE)); return; }
            if (Math.abs(a - 22) > 62) Outdoor2.tree(w, x, z, F, 12, 9, 0.5, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 1212, (p, q) -> F);
            else if (b > 28 && b < 40 && u(seed, x, z, 1213) < 0.4 && Math.abs(a - 22) > 16 && Math.abs(a - 22) < 26) w.set(x, F + 1, z, v(u(seed, x, z, 1214) < 0.5 ? Blocks.POPPY : Blocks.OXEYE_DAISY));
        }

        /** 舊監獄迷宮：翻修公司沒有清掉的地下層。 */
        void jail(Writer w, int x, int z, int a, int b, long seed) {
            if (a < -30 || a > 74 || b < -30 || b > 60) return;
            boolean e = a == -30 || a == 74 || b == -30 || b == 60; w.fill(x, F - 10, F - 10, z, ModBlocks.st(ModBlocks.WET_CONCRETE)); w.fill(x, F - 9, F - 2, z, e || wall(x, z, 9, 2, 3, 0.7, seed, 1215) ? ModBlocks.st(ModBlocks.WET_CONCRETE) : AIR);
            if (!e && !wall(x, z, 9, 2, 3, 0.7, seed, 1215)) { if (fm(x, 9) == 5 && fm(z, 9) == 5 && u(seed, x, z, 1216) < 0.12) w.set(x, F - 3, z, BULB); if (fm(x, 9) <= 2 && fm(z, 9) > 2 && u(seed, fd(x, 9), fd(z, 9), 1217) < 0.3) w.fill(x, F - 9, F - 2, z, IRON); if (a >= 39 && a <= 41 && b >= 1 && b <= 4) w.fill(x, F - 9, F - 2, z, AIR); }
            if (a >= 38 && a <= 43 && b >= 0 && b <= 5) w.fill(x, F - 9, F - 2, z, AIR);
            if (a == 42 && b >= 2 && b <= 3) w.fill(x, F - 9, F - 1, z, brick);
            if (a == 41 && b >= 2 && b <= 3) w.fill(x, F - 9, F - 1, z, ladder(WEST));
        }
    }

    private Eighties() {}
}
