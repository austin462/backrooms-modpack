package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 101–113。文字與圖片都照 wikidot 中文分部。 */
final class Hundreds1 {
    /** 完美的地球：綠色丘陵、農舍、海。只是路燈高得不像話，太陽有點太偏左邊。 */
    static final class L101 extends Kit3 {
        static final int P = 420;
        final House farm = new House(18, 16, 2, 5, v(Blocks.WHITE_TERRACOTTA), OAK, v(Blocks.DARK_OAK_PLANKS), PANE, LANTERN, "living", "kitchen", "store", "bed", "bed", "bath");
        L101() { super("level_101"); }

        static int ground(long seed, int x, int z) {
            int a = fm(x, P), b = fm(z, P);
            double flat = Math.min(1, Math.max(0, (Math.hypot(a - 210, b - 210) - 26) / 30));                   // 屋子四周是平的
            double sea = Math.min(1, Math.max(0, (nn(seed, x, z, 260, 1401) - 0.3) / 0.12));
            sea = 1 - (1 - sea) * flat;
            return (int) (F + 14 + (nn(seed, x, z, 74, 1402) * 26 - 8) * sea * flat - 14 * (1 - sea));
        }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 210, sz = fd(z, P) * P + 232; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), sea = F + 7, a = fm(x, P) - 210, b = fm(z, P) - 210, cx = fd(x, P), cz = fd(z, P);
            boolean wrong = u(seed, cx, cz, 1403) < 0.45, beach = g <= sea + 2;
            terr(w, x, z, g, beach ? SAND : GRASS, beach ? SAND : DIRT);
            if (g < sea) { w.fill(x, g + 1, sea, z, WATER); return; }
            if (house(w, x, z, a + 9, b + 8, F + 14, farm, null, seed)) return;
            if (wrong) {                                                                                         // 同一棟屋子，上下顛倒，飄在它自己的正上方
                Writer up = new Writer((X, Y, Z, s) -> { if (!s.isAir()) w.set(X, F + 128 - Y, Z, s); }, 0, 256);
                house(up, x, z, a + 9, b + 8, F + 14, farm, null, seed);
            }
            if (Math.abs(a) <= 13 && Math.abs(b) <= 12) return;
            int lx = fm(x + 17, 46), lz = fm(z + 5, 46);
            if (lx == 0 && lz == 0) { int top = g + 34 + ri(seed, x, z, 1404, 30); w.fill(x, g + 1, g + 3, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.fill(x, g + 4, top, z, IRON); w.set(x, top + 1, z, v(Blocks.PEARLESCENT_FROGLIGHT)); return; }
            if (Math.abs(a - Math.sin(b / 21.0) * 9) < 2 && b > 9) { w.set(x, g, z, v(Blocks.DIRT_PATH)); return; }
            if (Outdoor2.tree(w, x, z, g, 17, 7, 0.32, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 1405, (p, q) -> ground(seed, p, q))) return;
            if (fm(x, 70) == 0 && !beach) { w.set(x, g + 1, z, v(Blocks.SPRUCE_FENCE)); return; }
            double q = u(seed, x, z, 1406);
            if (!beach && q < 0.4) w.set(x, g + 1, z, q < 0.02 ? v(Blocks.OXEYE_DAISY) : v(Blocks.SHORT_GRASS));
        }
    }

    /** 哀境：悲傷的五個階段。黃色雙開門一扇接一扇，不能回頭。 */
    static final class L102 extends Kit3 {
        static final int LEN = 64, WID = 48, P = LEN * 6;
        final BlockState spot = m("spotted_wall"), yel = m("yellow_door");
        L102() { super("level_102"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 8, F + 1, fd(z, WID) * WID + WID / 2); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int room = fd(fm(x, P), LEN), a = fm(x, LEN), b = fm(z, WID), mid = b - WID / 2, am = Math.abs(mid), H = new int[]{18, 18, 34, 40, 44, 18}[room];
            BlockState wall = new BlockState[]{spot, v(Blocks.RED_CONCRETE), v(Blocks.GREEN_TERRACOTTA), BLACK, m("home_sky"), WHITE}[room];
            w.fill(x, F - 6, F - 1, z, wall);
            w.set(x, F, z, room == 2 ? v(Blocks.DEEPSLATE_TILES) : room == 4 ? GRASS : wall);
            w.set(x, F + H, z, room == 4 ? m("home_cloud") : wall);
            if (a == 0 || a == LEN - 1) {                                                                         // 兩個房間之間：高得誇張的黃色雙開門，開著一半
                w.fill(x, F + 1, F + H - 1, z, wall);
                if (am <= 4) w.fill(x, F + 1, F + 13, z, am == 4 ? v(Blocks.ORANGE_TERRACOTTA) : yel);
                if (mid == 1 || mid == 2) w.fill(x, F + 1, F + 11, z, a == 0 && room == 0 ? yel : AIR);
                return;
            }
            if (b == 0) { w.fill(x, F + 1, F + H - 1, z, wall); return; }
            switch (room) {
                case 0 -> { if (b == WID - 1 && a > 26 && a < 38) w.fill(x, F + 2, F + 9, z, a == 27 || a == 37 ? v(Blocks.DARK_OAK_PLANKS) : v(Blocks.LIGHT_GRAY_STAINED_GLASS)); if (fm(a, 12) == 6 && fm(b, 12) == 6) { w.set(x, F + H, z, LAMP); w.set(x, F + 7, z, glow(13)); } }        // 鏡子：照不出你
                case 1 -> { if (a == LEN / 2 && mid == 0) w.set(x, F + 1, z, seat("seat_black", WEST)); if (fm(a, 12) == 6 && fm(b, 12) == 6) { w.set(x, F + H, z, v(Blocks.SHROOMLIGHT)); w.set(x, F + 7, z, glow(13)); } }
                case 2 -> alley(w, x, z, a, mid, am, H, seed);
                case 3 -> { if (Math.abs(a - 40) < 1 && am < 23) w.fill(x, F + 1, F + 3, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); if (a > 40 && a < 56 && am > 3) w.fill(x, F - 5, F, z, AIR); if (a == 20 && mid == 0) w.set(x, F + 12, z, glow(5)); }                     // 什麼都沒有的黑色大廳、一排欄杆、後面是空的
                case 4 -> {
                    double river = Math.abs(a - 32 - Math.sin(b / 9.0) * 3);
                    if (river < 6) { w.fill(x, F - 2, F, z, WATER); w.set(x, F - 3, z, GRAVEL); } else if (river < 8) w.set(x, F, z, v(Blocks.PODZOL)); else if (u(seed, x, z, 1412) < 0.35) w.set(x, F + 1, z, u(seed, x, z, 1413) < 0.6 ? v(Blocks.PINK_PETALS) : v(Blocks.SHORT_GRASS));
                    if (am <= 2 && river < 10) { w.set(x, F + 3 - (int) (river / 4), z, half(Blocks.MANGROVE_SLAB, false)); if (am == 2) w.set(x, F + 4 - (int) (river / 4), z, v(Blocks.MANGROVE_FENCE)); }
                    if (river > 9 && am > 4) Outdoor2.tree(w, x, z, F, 11, 9, 0.9, Blocks.CHERRY_LOG, leaf(Blocks.CHERRY_LEAVES), seed, 1414, (p, q) -> F);
                    if (fm(a, 12) == 6 && fm(b, 12) == 6) w.set(x, F + 16, z, glow(13));
                }
                default -> { if (fm(a, 8) == 4 && am % 8 == 4) { w.set(x, F + H, z, LAMP); w.set(x, F + 7, z, glow(14)); } if (Math.abs(a - 48) < 3 && am < 3) w.fill(x, F + 1, F + 1, z, half(Blocks.QUARTZ_SLAB, false)); }
            }
        }

        /** 討價還價：綠色調的小巷，招牌、冷氣、鐵捲門，兩側的樓往上看不到頂。 */
        void alley(Writer w, int x, int z, int a, int mid, int am, int H, long seed) {
            boolean cross = fm(a, 22) >= 9 && fm(a, 22) <= 12;
            if (am > 4 && !(cross && am < 20)) {
                boolean face = am == 5 || cross;
                w.fill(x, F + 1, F + H - 1, z, v(Blocks.GREEN_TERRACOTTA));
                if (am == 5) {
                    int f = fm(a, 6);
                    w.fill(x, F + 1, F + 4, z, f == 0 ? v(Blocks.DARK_PRISMARINE) : u(seed, fd(x, 6), mid > 0 ? 1 : 0, 1415) < 0.5 ? m("mall_shutter") : m("pastry_shelf"));
                    for (int y = F + 8; y < F + H - 3; y += 5) if (f == 2 || f == 3) w.fill(x, y, y + 1, z, u(seed, fd(x, 6), y, 1416) < 0.2 ? v(Blocks.VERDANT_FROGLIGHT) : v(Blocks.BLACK_STAINED_GLASS));
                }
                if (face) w.set(x, F + 6, z, v(Blocks.OXIDIZED_CUT_COPPER));
                return;
            }
            if (am == 4) {
                int f = fm(a, 6); Direction out = mid > 0 ? N : S;
                w.set(x, F + 5, z, half(Blocks.OXIDIZED_CUT_COPPER_SLAB, true));
                if (f == 1) for (int y = F + 7; y < F + H - 4; y += 9) w.fill(x, y, y + 3, z, m("alley_sign"));
                if (f == 4) for (int y = F + 9; y < F + H - 4; y += 6) w.set(x, y, z, trap(Blocks.IRON_TRAPDOOR, out));
                if (f == 5 && u(seed, x, z, 1417) < 0.5) w.fill(x, F + 1, F + 2, z, v(Blocks.BARREL));
            }
            if (fm(a, 9) == 4 && am < 5) w.set(x, F + 14, z, mid == 0 ? HUNG : CHAIN.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, Direction.Axis.Z));
            if (fm(a, 9) == 4 && mid == 0) w.set(x, F + 15, z, v(Blocks.WARPED_PLANKS));
        }
    }

    /** 粉紅的花長滿整個室內：方柱、嵌燈、開放的房間，腳下的根嘎吱作響。 */
    static final class L103 extends Kit3 {
        static final int P = 56;
        final BlockState red = m("flower_wall"), pink = m("flower_wall_pink");
        L103() { super("level_103"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 12, F + 1, fd(z, P) * P + 12); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), H = 14 + ri(seed, cx, cz, 1421, 3) * 8;
            double lush = nn(seed, x, z, 22, 1422); BlockState fl = lush > 0.5 ? pink : red;
            w.fill(x, F - 3, F - 1, z, v(Blocks.BONE_BLOCK));
            w.set(x, F, z, u(seed, x, z, 1423) < 0.25 ? v(Blocks.CRIMSON_NYLIUM) : u(seed, x, z, 1424) < 0.5 ? v(Blocks.ROOTED_DIRT) : v(Blocks.MANGROVE_ROOTS));
            boolean wall = wall(x, z, P, 3, 13, 0.92, seed, 1425);
            w.fill(x, F + H, F + 32, z, fl);
            int fuzz = (int) (nn(seed, x, z, 5, 1426) * 5);
            w.fill(x, F + H - fuzz, F + H, z, fl);
            if (wall) {
                w.fill(x, F + 1, F + H, z, fl);
                if (a == 1 && b == 20) exit(w, x, F + 1, z, "wooden");
                return;
            }
            int px = fm(a - 3, 13) - 6, pz = fm(b - 3, 13) - 6, r = Math.max(Math.abs(px), Math.abs(pz));      // 方柱：花把它越裹越胖
            double grown = 1.6 + nn(seed, x, z, 4, 1427) * 2.2;
            if (r <= grown && a > 8 && b > 8 && a < P - 5 && b < P - 5) {
                for (int y = F + 1; y < F + H; y++) if (r <= 1 || r <= grown + (y < F + 4 || y > F + H - 4 ? 0.8 : -0.4) + Math.sin(y * 0.9 + x) * 0.5) w.set(x, y, z, fl);
                return;
            }
            if (px == 6 && pz == 6 && fuzz < 4) { w.set(x, F + H - fuzz - 1, z, v(Blocks.PEARLESCENT_FROGLIGHT)); w.set(x, F + 5, z, glow(12)); }
            double q = u(seed, x, z, 1428);
            if (q < 0.10) w.set(x, F + 1, z, v(Blocks.PINK_PETALS)); else if (q < 0.13) w.set(x, F + 1, z, v(Blocks.CRIMSON_ROOTS)); else if (q < 0.137) w.set(x, F + 1, z, v(u(seed, x, z, 1429) < 0.5 ? Blocks.SKELETON_SKULL : Blocks.BONE_BLOCK));
            if (nn(seed, x, z, 9, 1430) > 0.78) w.fill(x, F + 1, F + 1 + (int) ((nn(seed, x, z, 9, 1430) - 0.78) * 22), z, v(Blocks.BONE_BLOCK));
        }
    }

    /** 綠色結晶的沼澤、酸雨，和一座十五世紀的石頭避世所。 */
    static final class L104 extends Kit3 {
        static final int P = 260;
        L104() { super("level_104"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 130, F + 13, fd(z, P) * P + 46); }
        static int ground(long seed, int x, int z) { return F + 6 + (int) (nn(seed, x, z, 30, 1441) * 9 - 3); }

        static BlockState stone(long seed, int x, int y, int z) { double q = u(seed, x * 31L + y, z, 1442); return v(y < F + 13 ? (q < 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE) : q < 0.14 ? Blocks.CRACKED_STONE_BRICKS : q < 0.24 ? Blocks.MOSSY_STONE_BRICKS : q < 0.5 ? Blocks.ANDESITE : Blocks.STONE_BRICKS); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 130, b = fm(z, P) - 130, aa = Math.abs(a), ab = Math.abs(b), r = Math.max(aa, ab), t = Math.min(aa, ab);
            if (r <= 78) { fort(w, x, z, a, b, aa, ab, r, t, seed); return; }
            boolean road = aa <= 3 && b < 0 || ab <= 3 && a > 0;
            int g = ground(seed, x, z), sea = F + 8;
            terr(w, x, z, g, MUD, MUD);
            if (road) { w.fill(x, g, F + 12, z, stone(seed, x, 0, z)); if ((aa == 3 && b < 0 || ab == 3 && a > 0) && fm(x + z, 7) != 0) w.set(x, F + 13, z, v(Blocks.COBBLESTONE_WALL)); return; }
            if (g < sea) w.fill(x, g + 1, sea, z, WATER);
            double c = nn(seed, x, z, 8, 1443);
            if (c > 0.76) w.fill(x, g + 1, g + 2 + (int) ((c - 0.76) * 60 * u(seed, x, z, 1444)), z, pick(seed, x, z, 1445, Blocks.EMERALD_BLOCK, Blocks.LIME_STAINED_GLASS, Blocks.GREEN_STAINED_GLASS, Blocks.VERDANT_FROGLIGHT));
            else if (Outdoor2.tree(w, x, z, g, 19, 12, 0.35, Blocks.MANGROVE_LOG, AIR, seed, 1446, (p, q) -> ground(seed, p, q))) return;
            else if (g >= sea && u(seed, x, z, 1447) < 0.2) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }

        void fort(Writer w, int x, int z, int a, int b, int aa, int ab, int r, int t, long seed) {
            int y0 = F + 12;
            w.set(x, 0, z, BEDROCK); w.fill(x, F - 6, y0, z, stone(seed, x, 0, z));
            boolean gate = aa <= 4 && b < 0 || ab <= 4 && a > 0;
            if (r >= 74) {                                                                                     // 城牆：馬道、垛口、城門
                int top = y0 + 26; int arch = gate ? round(aa <= 4 ? a : b, 4.5, 5) : 0;
                for (int y = y0 + 1; y <= top; y++) if (y > y0 + arch) w.set(x, y, z, stone(seed, x, y, z));
                if (r == 78) { w.set(x, top + 1, z, BRICK); if (fm(x + z, 4) < 2) w.fill(x, top + 2, top + 3, z, BRICK); w.set(x, top - 2, z, v(Blocks.POLISHED_ANDESITE)); }
                if (gate && r == 77 && arch > 0) w.fill(x, y0 + 5, y0 + arch, z, IRON);
                return;
            }
            int tx = Math.abs(aa - 66), tz = Math.abs(ab - 66); double d = Math.hypot(tx, tz);                 // 四角的圓塔
            if (d <= 9.5) {
                if (d > 7.5) { for (int y = y0 + 1; y <= y0 + 52; y++) w.set(x, y, z, stone(seed, x, y, z)); if (tx == 0 || tz == 0) for (int y = y0 + 1; y < y0 + 48; y += 12) w.fill(x, y, y + 3, z, y == y0 + 1 ? AIR : IRON); if (fm(x + z, 3) != 0) w.set(x, y0 + 53, z, BRICK); return; }
                for (int k = 1; k <= 4; k++) if (!(tx <= 1 && tz >= 5)) w.set(x, y0 + k * 12, z, v(Blocks.SPRUCE_PLANKS));
                if (tx == 0 && tz == 7) w.fill(x, y0 + 1, y0 + 49, z, ladder(b > 0 == ab > 66 ? N : S)); if (tx == 0 && tz == 0) for (int k = 1; k <= 4; k++) hang(w, x, z, y0 + k * 12 - 1, 3, HUNG);
                return;
            }
            boolean canal = aa >= 30 && aa <= 38 || ab >= 30 && ab <= 38;                                       // 城裡的水道，頭上是拱
            if (canal) {
                int s = aa >= 30 && aa <= 38 ? b : a; boolean bridge = Math.abs(fm(s, 24) - 12) <= 2;
                w.fill(x, y0 - 5, y0, z, AIR); w.fill(x, y0 - 5, y0 - 2, z, WATER);
                if (bridge) { int o = aa >= 30 && aa <= 38 ? aa - 34 : ab - 34; w.fill(x, y0 + 1 - Math.max(0, Math.abs(o) - 1), y0 + 1, z, BRICK); if (Math.abs(fm(s, 24) - 12) == 2) w.set(x, y0 + 2, z, v(Blocks.STONE_BRICK_WALL)); }
                if (fm(s, 24) == 0 || fm(s, 24) == 1) { int o = Math.abs((aa >= 30 && aa <= 38 ? aa : ab) - 34); w.fill(x, y0 + 9 - (o >= 4 ? 4 : o >= 3 ? 2 : 0), y0 + 14, z, BRICK); if (o == 0 && fm(s, 24) == 0) hang(w, x, z, y0 + 8, 2, SOUL); }
                return;
            }
            if (r > 58) { if (u(seed, x, z, 1448) < 0.02) w.set(x, y0 + 1, z, v(Blocks.HAY_BLOCK)); return; }
            // 靠水道的樓：一排排拱窗；正中央是主堡
            boolean keep = r < 30; int H = keep ? 58 : 24, in = keep ? 29 - r : Math.min(58 - r, Math.min(aa > 38 ? aa - 39 : 99, ab > 38 ? ab - 39 : 99));
            int s = aa > ab ? b : a;
            if (in <= 1) {
                for (int y = y0 + 1; y <= y0 + H; y++) w.set(x, y, z, stone(seed, x, y, z));
                int f = fm(s, 9) - 4;
                for (int y = y0 + 6; y < y0 + H - 6; y += 11) { int o = round(f, 1.6, 4); if (o > 0) w.fill(x, y, y + o, z, in == 0 ? AIR : v(Blocks.IRON_BARS)); }
                if (Math.abs(s) <= 2 || !keep && Math.abs(Math.abs(s) - 48) <= 1) w.fill(x, y0 + 1, y0 + 5, z, AIR);
                if (in == 0 && fm(s, 9) == 0) w.fill(x, y0 + 1, y0 + H - 3, z, v(Blocks.STONE_BRICK_WALL));
                if (in == 1 && keep && s == 9) exit(w, x, y0 + 1, z, "dark_wood");
                return;
            }
            for (int k = 1; k * 11 <= H; k++) if (!(keep && aa <= 9 && ab <= 9) && !(aa % 24 == 4 && ab % 24 == 14)) w.set(x, y0 + k * 11, z, fm(x, 5) == 0 ? v(Blocks.STRIPPED_DARK_OAK_WOOD) : v(Blocks.SPRUCE_PLANKS));
            if (aa % 24 == 4 && ab % 24 == 14) w.fill(x, y0 + 1, y0 + H - 2, z, ladder(N));
            if (keep && aa <= 9 && ab <= 9) { w.set(x, y0 + H, z, v(Blocks.TINTED_GLASS)); if (r == 9) { w.fill(x, y0 + 12, y0 + 12, z, v(Blocks.STONE_BRICK_WALL)); w.set(x, y0 + 23, z, v(Blocks.STONE_BRICK_WALL)); } if (r == 0) hang(w, x, z, y0 + H - 1, 30, SOUL); }
            if (pillar(w, x, z, fm(a, 20) - 10, fm(b, 20) - 10, 1, y0 + 1, y0 + 10, v(Blocks.ANDESITE), Blocks.COBBLESTONE_WALL, BRICK)) return;
            if (fm(a, 10) == 5 && fm(b, 10) == 5) { hang(w, x, z, y0 + 10, 2, u(seed, x, z, 1449) < 0.6 ? HUNG : CHAIN); }
            double q = u(seed, x, z, 1450); if (q < 0.012) w.fill(x, y0 + 1, y0 + 2, z, v(Blocks.BARREL)); else if (q < 0.016) w.chest(x, y0 + 1, z, N, h(seed, x, z, 1451)); else if (q < 0.05) w.set(x, y0 + 1, z, v(Blocks.COBWEB));
        }
    }

    /** 五座柏拉圖立體懸在淺色磚砌的教堂裡。二百張長椅，全都空著。 */
    static final class L105 extends Kit3 {
        static final int PX = 104, PZ = 320;
        final BlockState pale = m("pale_brick"), rib = v(Blocks.SMOOTH_SANDSTONE);
        L105() { super("level_105"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 52, F + 1, fd(z, PZ) * PZ + 24); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX) - 52, b = fm(z, PZ), aa = Math.abs(a), bay = fm(b, 12);
            w.fill(x, F - 2, F - 1, z, pale); w.set(x, F, z, aa <= 3 ? v(Blocks.POLISHED_DIORITE) : fm(x + z, 2) == 0 ? v(Blocks.SMOOTH_SANDSTONE) : v(Blocks.CUT_SANDSTONE));
            if (b < 8 || b >= PZ - 8) {                                                                          // 兩端：主門、盡頭的高窗
                w.fill(x, F + 1, F + 118, z, pale);
                if (b == 7 && aa <= 5) { w.fill(x, F + 1, F + gothic(a, 5.5, 8), z, v(Blocks.SMOOTH_SANDSTONE)); if (aa <= 1) exit(w, x, F + 1, z, "dark_wood"); }
                if (b == PZ - 8) for (int k = -1; k <= 1; k++) { int o = gothic(a - k * 11, 3.5, k == 0 ? 76 : 58); if (o > 0) w.fill(x, F + 14, F + o, z, Math.abs(a - k * 11) == 0 ? rib : v(Blocks.PEARLESCENT_FROGLIGHT)); }
                return;
            }
            int[] step = {24, 23, 22, 21, 20, 20, 20, 20, 21, 22, 23, 24};                                      // 牆面一層層往內收，每跨都是同心的尖拱
            int hw = step[bay];
            if (aa > hw) {
                w.fill(x, F + 1, F + 118, z, aa == hw + 1 && fm(bay, 2) == 0 ? rib : pale);
                boolean aisle = bay >= 4 && bay <= 7 && aa <= 34 || aa >= 28 && aa <= 40;                         // 側廊：接到隔壁那座一模一樣的教堂
                if (aisle) { w.fill(x, F + 1, F + 11, z, AIR); if (aa == 34 && bay == 5) w.set(x, F + 11, z, HUNG); if (aa == 40 && bay == 2) { w.set(x, F + 1, z, v(Blocks.POLISHED_DIORITE_SLAB)); w.set(x, F + 2, z, v(Blocks.CANDLE)); } }
                if (aa > 40 && aa <= 52 && Math.abs(b - 160) <= 2) w.fill(x, F + 1, F + 8, z, AIR);
                if (aa == hw + 1 && bay >= 4 && bay <= 7) w.fill(x, F + 30, F + 78, z, bay == 4 || bay == 7 ? rib : v(Blocks.OCHRE_FROGLIGHT));
                return;
            }
            int v = gothic(a, hw + 0.5, 72);
            w.fill(x, F + Math.max(v, 20), F + 118, z, fm(bay, 6) == 0 ? rib : pale);
            solids(w, x, z, a, b);
            if (fm(a, 8) == 0 && (bay == 6 || bay == 0)) { w.set(x, F + 5, z, glow(13)); w.set(x, F + 26, z, glow(12)); w.set(x, F + 50, z, glow(12)); }
            if (b > 40 && b < 240 && aa >= 4 && aa <= 18 && fm(b, 4) == 0 && Math.abs(b - 160) > 4) { w.set(x, F + 1, z, step(Blocks.OAK_STAIRS, N, false)); if (aa == 4 || aa == 18) w.set(x, F + 2, z, trap(Blocks.OAK_TRAPDOOR, N)); }    // 二百張長椅
            if (b >= 270) { int s = Math.min(4, (b - 270) / 3 + 1); w.fill(x, F + 1, F + s, z, v(Blocks.POLISHED_DIORITE)); if (aa <= 5 && b >= 292 && b <= 294) w.fill(x, F + s + 1, F + s + 2, z, aa == 5 ? v(Blocks.DIORITE_WALL) : QUARTZ); if (aa == 5 && b == 293) w.set(x, F + s + 3, z, v(Blocks.CANDLE)); }
            int fx = aa - 13, fz = b - 252;                                                                     // 小型噴泉：手別伸太深
            if (Math.abs(fx) <= 2 && Math.abs(fz) <= 2) { boolean e = Math.max(Math.abs(fx), Math.abs(fz)) == 2; w.set(x, F + 1, z, e ? v(Blocks.POLISHED_DIORITE) : fx == 0 && fz == 0 ? v(Blocks.CHISELED_QUARTZ_BLOCK) : m("font_water")); if (fx == 0 && fz == 0) w.set(x, F + 2, z, v(Blocks.DIORITE_WALL)); }
        }

        /** 懸浮的正多面體：四、六、八、十二、二十面體。 */
        static void solids(Writer w, int x, int z, int a, int b) {
            int k = Math.floorDiv(b - 40, 46); if (k < 0 || k > 4) return;
            int c = 40 + k * 46 + 23, dz = b - c, dx = a, R = 9;
            if (Math.abs(dx) > R + 2 || Math.abs(dz) > R + 2) return;
            BlockState s = v(new Block[]{Blocks.GOLD_BLOCK, Blocks.LAPIS_BLOCK, Blocks.QUARTZ_BLOCK, Blocks.EMERALD_BLOCK, Blocks.AMETHYST_BLOCK}[k]);
            for (int y = -R - 2; y <= R + 2; y++) {
                double X = Math.abs(dx), Y = Math.abs(y), Z = Math.abs(dz), p = 1.618, q;
                q = switch (k) {
                    case 0 -> Math.max(Math.max(dx + y + dz, dx - y - dz), Math.max(-dx + y - dz, -dx - y + dz)) / 1.0;
                    case 1 -> Math.max(X, Math.max(Y, Z)) * 1.35;
                    case 2 -> X + Y + Z - 2;
                    case 3 -> Math.max(X + p * Y, Math.max(Y + p * Z, Z + p * X)) / 1.9;
                    default -> Math.max(Math.max((X + Y + Z) / 1.732, (Y / p + Z * p) / 1.9), Math.max((X / p + Y * p) / 1.9, (Z / p + X * p) / 1.9));
                };
                if (q <= R && q > R - 2.2) w.set(x, F + 44 + y, z, s);
            }
            if (dx == 0 && dz == 0) w.set(x, F + 44, z, v(Blocks.SEA_LANTERN));
        }
    }

    /** 塌掉的據點：一層又一層的樓板，中間全是幾百公尺深的坑。天花板破洞照進來的光白得刺眼。 */
    static final class L106 extends Kit3 {
        final BlockState slab = mod(ModBlocks.WET_CONCRETE), rust = m("corrugated_rust");
        L106() { super("level_106"); }
        static boolean pit(long seed, int x, int z, int k) { return nn(seed, x + k * 5, z - k * 3, 34, 1461) + (nn(seed, x, z, 7, 1462 + k) - 0.5) * 0.12 > 0.6; }
        @Override public BlockPos spawn(int x, int z, long seed) {
            for (int i = 0; i < 400; i++) { int sx = x + ri(seed, x, i, 1463, 160), sz = z + ri(seed, z, i, 1464, 160); if (nn(seed, sx, sz, 34, 1461) < 0.42) return at(sx, 201, sz); }
            return null;
        }

        @Override public void column(Writer w, int x, int z, long seed) {
            int px = fm(x, 24), pz = fm(z, 24); boolean post = px <= 2 && pz <= 2;
            w.set(x, 0, z, BEDROCK); w.fill(x, 1, 3 + (int) (nn(seed, x, z, 9, 1465) * 7), z, pick(seed, x, z, 1466, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.ANDESITE));
            double hole = nn(seed, x, z, 26, 1467);
            w.fill(x, 226, 230, z, slab);
            if (hole > 0.7) { w.fill(x, 226, 230, z, hole > 0.73 ? mod(ModBlocks.VOID_WHITE) : AIR); if (hole > 0.75 && fm(x, 5) == 0 && fm(z, 5) == 0) for (int y = 40; y < 226; y += 12) w.set(x, y, z, glow(12)); }
            else if (px == 1) w.set(x, 225, z, fm(z, 7) == 0 ? CHAIN : v(Blocks.DARK_OAK_PLANKS));
            for (int k = 0; k < 6; k++) {
                int y = 200 - k * 32; if (y < 30) break;
                boolean p = pit(seed, x, z, k), edge = !p && (pit(seed, x + 2, z, k) || pit(seed, x - 2, z, k) || pit(seed, x, z + 2, k) || pit(seed, x, z - 2, k));
                if (post && !(p && u(seed, fd(x, 24), fd(z, 24), 1468 + k) < 0.6)) { w.fill(x, y + 1, y + (k == 0 ? 25 : 28), z, px == 1 || pz == 1 ? slab : v(Blocks.COBBLESTONE_WALL)); }
                if (p) { if (px == 1 && u(seed, x, fd(z, 9), 1470) < 0.35) w.set(x, y - 1, z, IRON); continue; }
                w.fill(x, y - 3, y, z, slab); w.set(x, y, z, u(seed, x, z, 1471 + k) < 0.3 ? COBBLE : nn(seed, x, z, 12, 1472) > 0.55 ? v(Blocks.SPRUCE_PLANKS) : slab);
                if (edge) { if (u(seed, x, z, 1473) < 0.4) w.fill(x, y - 3 - ri(seed, x, z, 1474, 6), y - 4, z, IRON); if (u(seed, x, z, 1475) < 0.35) w.set(x, y, z, AIR); continue; }
                if (px >= 3 && pz == 1 && u(seed, fd(x, 24), fd(z, 24), 1476 + k) < 0.4) {                      // 還立著的隔間牆
                    int hh = 6 + (int) (nn(seed, x, z, 5, 1477) * 14); w.fill(x, y + 1, y + hh, z, u(seed, x, z, 1478) < 0.3 ? rust : v(Blocks.LIGHT_GRAY_TERRACOTTA));
                    if (px >= 11 && px <= 13) w.fill(x, y + 1, y + 4, z, AIR); if (px == 7) exit(w, x, y + 1, z, "metal");
                }
                double q = u(seed, x, z, 1479 + k); if (q < 0.03) w.fill(x, y + 1, y + 1 + ri(seed, x, z, 1480, 3), z, COBBLE); else if (q < 0.036) w.set(x, y + 1, z, v(Blocks.CRAFTING_TABLE)); else if (q < 0.0375) w.chest(x, y + 1, z, N, h(seed, x, z, 1481));
            }
        }
    }

    /** 髒掉的黃褐色瓷磚房間，天花板被撕開；每一間牆上都有一個電箱。 */
    static final class L107 extends Kit3 {
        static final int C = 20;
        final BlockState tile = m("grimy_tile"), box = m("electric_box");
        L107() { super("level_107"); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C), b = fm(z, C), H = 11; long k = h(seed, cx, cz, 1491);
            boolean big = u(seed, fd(cx, 3), fd(cz, 3), 1492) < 0.35;                                            // 三乘三間的隔牆全倒了：一個巨大的空間
            boolean inner = big && (a == 0 && fm(cx, 3) != 0 || b == 0 && fm(cz, 3) != 0) && !(a == 0 && b == 0);
            double rot = nn(seed, x, z, 9, 1493), rip = nn(seed, x, z, 6, 1494);
            w.fill(x, F - 2, F - 1, z, slabb()); w.set(x, F, z, rot > 0.62 ? v(Blocks.COARSE_DIRT) : v(Blocks.BROWN_TERRACOTTA));
            int top = big ? F + 34 : F + 34;
            w.fill(x, top, top + 2, z, slabb());
            // 撕開的天花板：露出木樑、電線，再往上是黑的
            if (!big) { if (rip < 0.44) w.set(x, F + H, z, tile); else if (fm(x, 4) == 0) w.set(x, F + H, z, u(seed, fd(x, 4), cz, 1495) < 0.7 ? v(Blocks.DARK_OAK_PLANKS) : AIR); else if (u(seed, x, z, 1496) < 0.1) w.fill(x, F + H - 1 - ri(seed, x, z, 1497, 5), F + H - 1, z, CHAIN); if (rip >= 0.44) w.set(x, F + H + 5, z, fm(z, 5) == 0 ? v(Blocks.STRIPPED_DARK_OAK_WOOD) : AIR); }
            else if (fm(x, 10) == 0 || fm(z, 20) == 0) w.set(x, F + 24 + fm(x + z, 3), z, v(Blocks.DARK_OAK_PLANKS));
            boolean wall = (a == 0 || b == 0) && !inner;
            if (wall) {
                boolean open = (a == 0 ? Math.abs(b - 10) : Math.abs(a - 10)) <= 1 && u(seed, a == 0 ? cx * 2 : cx * 2 + 1, cz, 1498) < 0.8;
                w.fill(x, F + 1, top - 1, z, big || rip < 0.5 ? tile : v(Blocks.PACKED_MUD));
                if (rot > 0.7) w.fill(x, F + 1, F + 3 + (int) ((rot - 0.7) * 40), z, v(Blocks.MUD_BRICKS));
                if (open && !(a == 0 && b == 0)) { w.fill(x, F + 1, F + 4, z, AIR); return; }
                if (b == 0 && a == 5) w.fill(x, F + 2, F + 3, z, box);
                if (a == 0 && (b == 15 || b == 16) && (k & 3) == 0) w.fill(x, F + 3, F + 6, z, mod(ModBlocks.VOID_WHITE));                         // 發光的窗，窗外什麼也沒有
                return;
            }
            if (inner && u(seed, x, z, 1499) < 0.6) { w.fill(x, F + 1, F + 1 + ri(seed, x, z, 1500, 3), z, tile); return; }
            if (a == 10 && b == 10) { if (fm(k, 35) == 0) { w.fill(x, F + 1, F + H, z, ladder(N)); w.fill(x, F + H - 1, F + H, z, m("wall_hole")); } else { w.set(x, F + 6, z, glow((k & 3) == 0 ? 13 : 8)); } }
            if (a == 10 && b == 11 && fm(k, 35) == 0) w.fill(x, F + 1, F + H, z, v(Blocks.DARK_OAK_PLANKS));
            double q = u(seed, x, z, 1501); if (q < 0.05) w.set(x, F + 1, z, half(Blocks.DARK_OAK_SLAB, false)); else if (q < 0.08) w.set(x, F + 1, z, v(Blocks.BROWN_CARPET)); else if (q < 0.085) w.fill(x, F + 1, F + 4, z, v(Blocks.DARK_OAK_FENCE));
            if (b > 3 && b < 8 && a == (int) (b - 1) && (k & 7) == 5) w.fill(x, F + 1 + (b - 4) * 2, F + 3 + (b - 4) * 2, z, v(Blocks.SPRUCE_PLANKS));     // 斜靠著的門板
        }
        static long fm(long a, int b) { return Math.floorMod(a, (long) b); }
        static int fm(int a, int b) { return Math.floorMod(a, b); }
        private BlockState slabb() { return mod(ModBlocks.WET_CONCRETE); }
    }

    /** 森床：高得看不見頂的巨木，中央的深坑冒出會讓東西變形的霧。紫色的踪跡指向出口。 */
    static final class L108 extends Kit3 {
        static final int P = 512;
        L108() { super("level_108"); }
        static int ground(long seed, int x, int z) {
            double d = Math.hypot(fm(x, P) - 256, fm(z, P) - 256), rim = 62 + nn(seed, x, z, 20, 1511) * 16;
            int g = F + 26 + (int) (nn(seed, x, z, 40, 1512) * 16);
            if (d < rim) return Math.max(3, g - (int) (Math.min(1, (rim - d) / 14) * 58));
            return Math.abs(nn(seed, x, z, 90, 1513) - 0.5) < 0.012 ? g - 22 : g;                                  // 地面的裂縫
        }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 100, sz = fd(z, P) * P + 100; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P), b = fm(z, P); double d = Math.hypot(a - 256, b - 256);
            boolean pit = d < 60;
            terr(w, x, z, g, pit ? v(Blocks.WARPED_NYLIUM) : nn(seed, x, z, 12, 1514) > 0.55 ? v(Blocks.MOSS_BLOCK) : v(Blocks.PODZOL), pit ? v(Blocks.BLACKSTONE) : DIRT);
            if (pit) { if (u(seed, x, z, 1515) < 0.05) w.set(x, g + 1, z, m("glow_shroom")); if (fm(a, 6) == 0 && fm(b, 6) == 0) w.set(x, g + 3, z, glow(10)); if (d < 9) w.fill(x, g + 1, g + 3 + (int) (9 - d) * 3, z, v(Blocks.WARPED_WART_BLOCK)); return; }
            double trail = Math.abs(b - 100 - Math.sin(a / 24.0) * 16);
            if (trail < 1.5) { w.set(x, g, z, a > 470 && a < 476 ? v(Blocks.PURPLE_GLAZED_TERRACOTTA) : v(u(seed, x, z, 1516) < 0.5 ? Blocks.PURPLE_CONCRETE_POWDER : Blocks.PURPLE_TERRACOTTA)); if (fm(a, 14) == 0) w.set(x, g + 1, z, v(Blocks.PURPLE_CANDLE)); return; }
            boolean bark = false; int C = 30;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                int tx0 = fd(x, C) + i, tz0 = fd(z, C) + j, tx = tx0 * C + 6 + ri(seed, tx0, tz0, 1517, 18), tz = tz0 * C + 6 + ri(seed, tx0, tz0, 1518, 18), r = 2 + ri(seed, tx0, tz0, 1519, 4);
                int dx = x - tx, dz = z - tz; double e = Math.hypot(dx, dz), ang = Math.atan2(dz, dx);
                int top = 150 + ri(seed, tx0, tz0, 1520, 70);
                if (Math.hypot(fm(tx, P) - 256, fm(tz, P) - 256) < 90) continue;
                if (e > 17) continue;
                double root = r + 1 + Math.max(0, Math.sin(ang * 5 + tx) * 5);                                    // 板根
                if (e <= r) { w.fill(x, g + 1, top, z, v(Blocks.DARK_OAK_WOOD)); bark = true; }
                else if (e <= root) { w.fill(x, g + 1, g + 1 + (int) ((root - e) * 3.2), z, v(Blocks.DARK_OAK_WOOD)); bark = true; }
                double cr = 16 * (1 - e * e / 290.0);
                if (cr > 1 && nn(seed, x, z, 5, 1521) > 0.25) w.fill(x, top - (int) (cr * 0.4), top + (int) (cr * 0.6), z, leaf(Blocks.DARK_OAK_LEAVES));
                for (int k = 0; k < 3; k++) { int y = g + 34 + k * 26 + ri(seed, tx0, k, 1522, 14); if (Math.abs(Math.sin(ang - k * 2.1 - tx)) * e < 1.2 && Math.cos(ang - k * 2.1 - tx) > 0 && e < 13) { w.set(x, y + (int) (e / 3), z, v(Blocks.DARK_OAK_WOOD)); if (e > 5) w.fill(x, y + (int) (e / 3) + 1, y + (int) (e / 3) + 2, z, leaf(Blocks.DARK_OAK_LEAVES)); if (e > 8 && u(seed, x, z, 1523) < 0.12) w.fill(x, y - 14, y - 1, z, v(Blocks.CHAIN)); } }
            }
            if (bark) return;
            double q = u(seed, x, z, 1524); w.set(x, g + 1, z, q < 0.16 ? v(Blocks.FERN) : q < 0.2 ? v(Blocks.BROWN_MUSHROOM) : q < 0.204 ? m("glow_shroom") : AIR);
        }
    }

    /** 醫院般的米色走廊，長到以英里計。沒有標示的門後面是整座演講廳。 */
    static final class L109 extends Kit3 {
        static final int PX = 96, PZ = 60, CW = 9;
        final BlockState wall = m("cream_wall"), rug = v(Blocks.BROWN_TERRACOTTA);
        L109() { super("level_109"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 1, fd(z, PZ) * PZ + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, PZ), a = fm(x, PX), cx = fd(x, PX), cz = fd(z, PZ); boolean link = a < CW && u(seed, cx, cz, 1531) < 0.4;
            w.set(x, F - 1, z, wall); w.set(x, F, z, rug);
            if (b < CW) {
                int H = 10, m = Math.abs(b - 4); w.fill(x, F + H, F + H + 1, z, wall); if (m == 4) { w.fill(x, F + 1, F + H, z, wall); w.set(x, F + 3, z, v(Blocks.STRIPPED_SPRUCE_WOOD)); w.set(x, F + 1, z, v(Blocks.SPRUCE_PLANKS)); }
                if (fm(x, 8) == 4 && m <= 2) { w.set(x, F + H, z, LAMP); if (m == 0) w.set(x, F + 5, z, glow(8)); }
                if (m == 4 && link) w.fill(x, F + 1, F + 7, z, AIR);
                int d = fm(x, 16); if (m == 4 && d == 8 && !link) { boolean ex = u(seed, x, z, 1532) < 0.08; w.fill(x, F + 1, F + 3, z, AIR); w.set(x, F + 3, z, v(Blocks.STRIPPED_SPRUCE_WOOD)); if (ex) { exit(w, x, F + 1, z, "metal"); w.set(x, F + 4, z, SIGN); } }
                if (m == 4 && (d == 7 || d == 9) && !link) w.fill(x, F + 1, F + 3, z, v(Blocks.STRIPPED_SPRUCE_WOOD));
                if (m == 4 && d == 11) w.set(x, F + 3, z, v(Blocks.WHITE_GLAZED_TERRACOTTA));
                return;
            }
            // 演講廳：往下斜的座位，一片空白的銀幕
            int p = a - CW, q = b - CW, W = PX - CW, D = PZ - CW, H = 24;
            w.fill(x, F + H, F + H + 1, z, wall);
            if (a < CW && link) { boolean e = a == 0 || a == CW - 1; w.fill(x, F + 10, F + H, z, wall); if (e) w.fill(x, F + 1, F + 10, z, wall); if (a == 4 && fm(b, 8) == 4) w.set(x, F + 10, z, LAMP); return; }
            if (a < CW || p == 0 || p == W - 1 || q == D - 1 || Math.abs(p - W / 2) == 1 && Math.abs(fm(p - W / 2, 3)) != 9 && p == W / 2 + 1) { w.fill(x, F + 1, F + H, z, wall); if (p == W / 2 + 1 && Math.abs(q - 4) <= 1) w.fill(x, F + 1, F + 4, z, AIR); return; }
            boolean left = p <= W / 2; int s = left ? p : p - W / 2 - 1, sw = W / 2, drop = Math.min(18, Math.max(0, q - 6) / 2 );
            for (int y = F - drop; y <= F; y++) w.set(x, y, z, AIR); w.fill(x, F - 20, F - drop - 1, z, wall); w.set(x, F - drop - 1, z, rug);
            if (q == D - 2 && s > 5 && s < sw - 5) w.fill(x, F - drop + 4, F + 8, z, m("cinema_screen"));
            else if (q > 8 && q < D - 12 && fm(q, 2) == 0 && fm(s, 10) > 1 && u(seed, x, z, 1533) < 0.96) w.set(x, F - drop, z, step(Blocks.SPRUCE_STAIRS, N, false));
            if (fm(s, 9) == 4 && fm(q, 9) == 4) { hang(w, x, z, F + H - 1, 4, u(seed, x, z, 1534) < 0.5 ? HUNG : v(Blocks.CHAIN)); w.set(x, F + 4 - drop, z, glow(6)); }
            if (q == D - 6 && s == sw / 2) w.set(x, F - drop, z, v(Blocks.LECTERN));
        }
    }

    /** 永恒的終末：繞著黑洞的環形管道。藍色的光、沒有聲音、絕對的冷。 */
    static final class L110 extends Kit3 {
        static final int P = 720, C = 360, Y = 128, R = 250;
        final BlockState hull = m("station_wall"), glass = v(Blocks.LIGHT_BLUE_STAINED_GLASS), con = m("station_console");
        L110() { super("level_110"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + C + R - 1, Y - 5, fd(z, P) * P + C + 22); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, P) - C, dz = fm(z, P) - C; double d = Math.hypot(dx, dz), ang = Math.atan2(dz, dx) * R; int s = (int) Math.floor(ang);
            if (d <= 62) { int h = (int) Math.sqrt(62 * 62 - d * d); w.fill(x, Y - h, Y - h + 2, z, BLACK); w.fill(x, Y + h - 2, Y + h, z, BLACK); if (d > 54) w.fill(x, Y - h, Y + h, z, BLACK); }
            if (d > 70 && d < 150) {                                                                             // 吸積盤：越靠近越亮、越藍
                double t = (d - 70) / 80, sp = Math.sin(d * 0.55 + Math.atan2(dz, dx) * 3);
                if (sp > t * 1.6 - 0.7) w.set(x, Y + (int) (dx * 0.12), z, v(t < 0.18 ? Blocks.SEA_LANTERN : t < 0.45 ? Blocks.LIGHT_BLUE_STAINED_GLASS : t < 0.7 ? Blocks.BLUE_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS));
            }
            if (Math.abs(dx) <= 1 && dz > 0 && d > 62 && d < R - 9 && fm(dz, 3) != 0) w.set(x, Y, z, v(Blocks.CHAIN));
            double t = d - R; if (Math.abs(t) > 10) return;
            int h = (int) Math.sqrt(100 - t * t), hi = Math.abs(t) > 8.5 ? -99 : (int) Math.sqrt(72.25 - t * t); boolean rib = fm(s, 14) <= 1;
            BlockState skin = rib ? hull : t < -4 ? glass : hull;
            for (int y = -h; y <= h; y++) { if (Math.abs(y) > hi) w.set(x, Y + y, z, rib ? v(Blocks.IRON_BLOCK) : y > 5 || t < -3 && y > -4 ? (y > 7 && Math.abs(t) < 3 ? hull : skin) : hull); }
            if (hi < 0) return;
            w.fill(x, Y - hi, Y - 6, z, hull); if (Math.abs(t) < 7) w.set(x, Y - 6, z, fm(s, 7) == 3 && Math.abs(t) < 1 ? LAMP : mod(ModBlocks.LAB_FLOOR));
            if (Math.abs(t) < 1 && fm(s, 9) == 4) w.set(x, Y, z, glow(7));
            if (t > 5.4 && t < 6.6 && fm(s, 9) > 2) { w.set(x, Y - 5, z, con); if (fm(s, 9) == 5) w.set(x, Y - 4, z, half(Blocks.SMOOTH_STONE_SLAB, false)); }
            if (fm(s, 98) <= 1 && Math.abs(t) > 1.6) w.fill(x, Y - 5, Y + hi, z, m("oily_steel"));                      // 隔艙門
            if (fm(s, 98) == 0 && Math.abs(t) >= 1.6 && Math.abs(t) < 2.6) exit(w, x, Y - 5, z, "metal");
        }
    }

    /** 鐵路模型鋪滿整個體育館的地板。別碰火車。 */
    static final class L111 extends Kit3 {
        static final int P = 110;
        L111() { super("level_111"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 8, F + 2, fd(z, P) * P + 8); }
        static final String[][] A = {{"0110", "1001", "1111", "1001", "1001"}, {"1111", "1000", "1110", "0001", "1110"}, {"1001", "1010", "1100", "1010", "1001"}, {"1111", "1000", "1110", "1000", "1111"}, {"1001", "1101", "1011", "1001", "1001"}};

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), H = 38;
            w.set(x, F - 1, z, WHITE); w.set(x, F, z, m("rink_wood")); w.fill(x, F + H, F + H + 1, z, WHITE);
            if (a < 2 || b < 2) {
                w.fill(x, F + 1, F + H, z, WHITE); int o = a < 2 ? b : a; if (b < 2 && a < 2) return;
                if (o >= 6 && o <= 9) { w.fill(x, F + 1, F + 5, z, AIR); return; }
                if (b == 1) {                                                                                    // 牆上三個橘色的大字
                    for (int k = 0; k < 3; k++) { int gx = (a - 26 - k * 22) ; if (gx >= 0 && gx < 16) for (int y = 0; y < 20; y++) if (A[ri(seed, cx * 3L + k, cz, 1541, 5)][4 - y / 4].charAt(gx / 4) == '1') w.set(x, F + 13 + y, z, v(Blocks.ORANGE_CONCRETE)); }
                }
                if (a == 1 && b == 60) exit(w, x, F + 1, z, "wooden");
                if (a == 1 && b >= 78 && b <= 84) { w.fill(x, F + 1, F + 14, z, v(b == 78 || b == 84 ? Blocks.DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS)); if (b == 81) exit(w, x, F + 1, z, "dark_wood"); }
                return;
            }
            if (fm(a, 11) == 5 && fm(b, 11) == 5) { w.fill(x, F + H - 3, F + H - 1, z, CHAIN); w.set(x, F + H - 4, z, LAMP); w.set(x, F + 5, z, glow(14)); w.set(x, F + 16, z, glow(14)); w.set(x, F + 28, z, glow(14)); }
            int d = Math.min(Math.min(a - 2, P - 1 - a), Math.min(b - 2, P - 1 - b)); if (d < 4) return;
            // 模型的地形：山、河、小鎮；兩圈環狀鐵道加一條穿山的
            double hill = Math.max(0, nn(seed, x, z, 26, 1542) - 0.5) * 34 * Math.min(1, (d - 4) / 14.0); int g = F + 1 + (d >= 14 && d <= 17 || d >= 30 && d <= 33 ? 0 : (int) hill);
            boolean river = Math.abs(nn(seed, x, z, 40, 1543) - 0.42) < 0.018 && hill < 1;
            w.fill(x, F + 1, g, z, DIRT); w.set(x, g, z, river ? v(Blocks.BLUE_STAINED_GLASS) : g > F + 7 ? STONE : m("plastic_grass"));
            boolean on1 = d == 15, on2 = d == 31 && a > 33 && b > 33 && a < P - 30 && b < P - 30 || d == 31;
            if (on1 || on2) {
                int e = on1 ? 15 : 31; boolean alongX = Math.min(b - 2, P - 1 - b) == e && Math.min(a - 2, P - 1 - a) != e, corner = Math.min(b - 2, P - 1 - b) == e && Math.min(a - 2, P - 1 - a) == e;
                boolean left = a - 2 == e, up = b - 2 == e;
                var shape = corner ? (left ? up ? net.minecraft.world.level.block.state.properties.RailShape.SOUTH_EAST : net.minecraft.world.level.block.state.properties.RailShape.NORTH_EAST : up ? net.minecraft.world.level.block.state.properties.RailShape.SOUTH_WEST : net.minecraft.world.level.block.state.properties.RailShape.NORTH_WEST)
                        : alongX ? net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST : net.minecraft.world.level.block.state.properties.RailShape.NORTH_SOUTH;
                w.set(x, g, z, GRAVEL);
                int o = alongX ? a : b, tr = o - (24 + ri(seed, cx, cz + e, 1544, 20));
                if (tr >= 0 && tr < 14 && !corner && up) w.set(x, g + 1, z, tr == 0 ? m("toy_engine") : fm(tr, 4) == 0 ? v(Blocks.IRON_BARS) : m("toy_wagon"));
                else w.set(x, g + 1, z, Blocks.RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.RailBlock.SHAPE, shape));
                return;
            }
            if (river || d >= 13 && d <= 17) return;
            int hx = fm(x, 7), hz = fm(z, 7); if (hill < 1 && d > 18 && u(seed, fd(x, 7), fd(z, 7), 1545) < 0.45 && hx >= 1 && hx <= 3 && hz >= 1 && hz <= 3) { w.fill(x, g + 1, g + 2, z, pick(seed, fd(x, 7), fd(z, 7), 1546, Blocks.BRICKS, Blocks.WHITE_TERRACOTTA, Blocks.YELLOW_TERRACOTTA)); w.set(x, g + 3, z, hx == 2 ? v(Blocks.DARK_OAK_PLANKS) : half(Blocks.DARK_OAK_SLAB, false)); }
            else if (u(seed, x, z, 1547) < 0.06) w.set(x, g + 1, z, u(seed, x, z, 1548) < 0.8 ? v(Blocks.SPRUCE_SAPLING) : v(Blocks.LANTERN));
        }
    }

    /** 八百乘八百的霧室，地板全是捕蠅草；正中央一口井，裡面是腰果水。 */
    static final class L112 extends Kit3 {
        static final int P = 806;
        L112() { super("level_112"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 330, F + 1, fd(z, P) * P + 330); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), dx = a - 403, dz = b - 403; double d = Math.hypot(dx, dz); int H = 46;
            w.fill(x, F - 9, F - 1, z, v(Blocks.DEEPSLATE)); w.set(x, F, z, m("flytrap")); w.fill(x, F + H, F + H + 1, z, v(Blocks.WHITE_TERRACOTTA));
            if (a < 3 || b < 3) { w.fill(x, F + 1, F + H, z, a == 2 || b == 2 ? v(Blocks.WHITE_TERRACOTTA) : STONE); if (Math.abs(a - 403) < 5 || Math.abs(b - 403) < 5) w.fill(x, F + 1, F + 10, z, AIR); return; }
            if (d < 7) {
                if (d < 4) { w.fill(x, F - 8, F, z, AIR); w.fill(x, F - 8, F - 1, z, WATER); w.set(x, F - 9, z, v(Blocks.OCHRE_FROGLIGHT)); } else if (d < 5.4) { w.set(x, F, z, BRICK); w.set(x, F + 1, z, v(Blocks.MOSSY_STONE_BRICKS)); w.set(x, F + 2, z, half(Blocks.STONE_BRICK_SLAB, false)); }
                if (Math.abs(dx) == 5 && dz == 0) w.fill(x, F + 1, F + 7, z, v(Blocks.DARK_OAK_FENCE)); if (Math.abs(dx) <= 6 && Math.abs(dz) <= 3) w.set(x, F + 9 - Math.abs(dz) / 2, z, half(Blocks.DARK_OAK_SLAB, Math.abs(dz) % 2 == 0)); if (dx == 0 && dz == 0) hang(w, x, z, F + 8, 3, v(Blocks.OAK_FENCE)); return;
            }
            double q = u(seed, x, z, 1551), lump = nn(seed, x, z, 7, 1552);
            if (lump > 0.74) w.fill(x, F + 1, F + 1 + (int) ((lump - 0.74) * 14), z, m("flytrap")); else if (q < 0.05) w.set(x, F + 1, z, v(Blocks.SWEET_BERRY_BUSH).setValue(net.minecraft.world.level.block.SweetBerryBushBlock.AGE, 0)); else if (q < 0.09) w.set(x, F + 1, z, v(Blocks.BIG_DRIPLEAF)); 
            if (u(seed, x, z, 1553) < 0.0016) { w.fill(x, F + 1, F + 3, z, v(Blocks.OAK_FENCE)); w.set(x, F + 3, z, v(Blocks.HAY_BLOCK)); w.set(x, F + 4, z, v(Blocks.CARVED_PUMPKIN)); }     // 稻草人
            if (fm(a, 12) == 6 && fm(b, 12) == 6) w.set(x, F + 7, z, glow(9));
        }
    }

    /** 真正的機器之地：區域 א 的電廠、區域 ב 的金屬城、區域 ג 只有骨架。永夜。 */
    static final class L113 extends Kit3 {
        static final int P = 900, B = 48;
        final BlockState steel = mod(ModBlocks.INDUSTRIAL_PANEL), grate = mod(ModBlocks.METAL_GRATING), pipe = mod(ModBlocks.RUSTY_PIPES), conc = mod(ModBlocks.WAREHOUSE_CONCRETE);
        L113() { super("level_113"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 26, F + 1, fd(z, B) * B + 2); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), zone = a < 340 ? 0 : a < 640 ? 1 : 2, bx = fm(x, B), bz = fm(z, B), cx = fd(x, B), cz = fd(z, B);
            boolean edge = zone == 1 && a > 612;                                                                  // 區域 ב 的邊緣：斷掉，底下是虛空
            if (edge) { if (a < 616) { w.fill(x, F - 14, F, z, steel); w.set(x, F + 1, z, fm(z, 9) < 2 ? AIR : IRON); } else if (bz <= 5 && a >= 616) w.set(x, F, z, grate); return; }
            boolean road = bx < 11 || bz < 11;
            if (zone < 2) { w.set(x, 0, z, BEDROCK); w.fill(x, F - 8, F - 1, z, conc); w.set(x, F, z, zone == 0 ? conc : steel); }
            if (road) {
                if (zone == 2) w.set(x, F, z, fm(x, 11) == 0 || fm(z, 11) == 0 ? steel : grate);
                if ((bx == 1 && bz > 11 || bz == 1 && bx > 11) && fm(bx + bz, 16) == 0) { w.fill(x, F + 1, F + 11, z, v(Blocks.POLISHED_DEEPSLATE_WALL)); w.set(x, F + 12, z, v(zone == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.SEA_LANTERN)); }
                if (zone == 0 && (bx == 9 && bz >= 11 || bz == 9 && bx >= 11)) { w.fill(x, F + 5, F + 6, z, pipe); if (fm(bx + bz, 8) == 0) w.fill(x, F + 1, F + 4, z, v(Blocks.IRON_BARS)); }
                return;
            }
            int p = bx - 11, q = bz - 11, W = B - 11, rim = Math.min(Math.min(p, W - 1 - p), Math.min(q, W - 1 - q)), kind = ri(seed, cx, cz, 1561, 4); double d = Math.hypot(p - 18, q - 18);
            if (zone == 0) {
                if (kind == 0) {                                                                                  // 煙囪：一百多格高，頂上紅燈
                    double r = 10.5; int top = F + 128;
                    if (d <= r) { for (int y = F + 1; y <= top; y++) { double rr = r - (y - F) * 0.035; if (d <= rr && d > rr - 1.8) w.set(x, y, z, y > top - 22 && (top - y) / 6 % 2 == 0 ? v(Blocks.RED_CONCRETE) : conc); } if (d > 8 && fm(p + q, 9) == 0) w.set(x, top - 8, z, v(Blocks.REDSTONE_BLOCK)); if (d < 6) w.set(x, F + 1, z, v(Blocks.MAGMA_BLOCK)); }
                    if (p == 18 && q <= 9) w.fill(x, F + 1, F + 4, z, AIR);
                    return;
                }
                int H = 26 + kind * 9;                                                                            // 廠房：窗一整排亮著橘光，裡面是鍋爐
                if (rim == 0) { w.fill(x, F + 1, F + H, z, conc); int f = fm(p + q, 6); if (f != 0) { w.fill(x, F + 8, F + 13, z, f == 3 ? steel : v(Blocks.ORANGE_STAINED_GLASS)); if (H > 36) w.fill(x, F + 20, F + 24, z, v(Blocks.ORANGE_STAINED_GLASS)); } else w.fill(x, F + 1, F + H - 1, z, steel); if (Math.abs(p - 18) <= 2 || Math.abs(q - 18) <= 2) w.fill(x, F + 1, F + 5, z, AIR); w.set(x, F + H + 1, z, IRON); if (p == 6 && q == 0) exit(w, x, F + 1, z, "metal"); return; }
                w.set(x, F + H, z, steel);
                if (rim == 2 || rim == 3) { w.set(x, F + 15, z, grate); if (rim == 3) w.set(x, F + 16, z, IRON); }
                if (rim > 5) { double c = Math.hypot(fm(p, 12) - 6, 0); int cyl = round(fm(p, 12) - 6, 4, 6); if (cyl > 0 && q > 7 && q < 29) { w.fill(x, F + 1, F + 1 + cyl, z, fm(q, 7) == 0 ? v(Blocks.IRON_BLOCK) : v(Blocks.GREEN_TERRACOTTA)); if (q == 18 && fm(p, 12) == 6) w.fill(x, F + 12, F + H, z, pipe); } }
                if (fm(p, 9) == 4 && fm(q, 9) == 4) { hang(w, x, z, F + H - 1, 5, HUNG); w.set(x, F + 16, z, glow(9)); }
                return;
            }
            int H = 40 + ri(seed, cx, cz, 1562, 5) * 26, H2 = H - 18;
            if (zone == 2) {                                                                                      // 只有骨架，沒有牆
                boolean col = fm(p, 9) == 0 && fm(q, 9) == 0; if (col) w.fill(x, 1, F + H, z, v(Blocks.IRON_BLOCK));
                for (int y = F; y <= F + H; y += 13) { if (fm(p, 9) == 0 || fm(q, 9) == 0) w.set(x, y, z, steel); else if (y == F || u(seed, fd(p, 9) * 9L + cx * 97, fd(q, 9) + cz * 31L + y, 1563) < 0.35) w.set(x, y, z, grate); }
                if (p == 1 && q == 0) w.fill(x, F + 1, F + H, z, ladder(EAST)); return;
            }
            boolean in = rim >= 0, core = rim >= 7;                                                                // 金屬與玻璃的高樓，兩段收分
            for (int y = F + 1; y <= F + H; y++) {
                boolean up = y > F + H2; int e = up ? rim - 7 : rim; if (e < 0) continue; int fl = fm(y - F, 8);
                if (e == 0) w.set(x, y, z, fl == 0 ? steel : fm(p + q, 5) == 0 ? v(Blocks.IRON_BLOCK) : u(seed, fd(p + q, 5) + cx * 61L, y / 8 + cz * 17L, 1564) < 0.25 ? v(Blocks.WHITE_STAINED_GLASS) : v(Blocks.LIGHT_BLUE_STAINED_GLASS));
                else if (fl == 0 && !(Math.abs(p - 18) < 6 && Math.abs(q - 18) < 6)) w.set(x, y, z, steel); else if (fl == 7 && fm(p, 8) == 2 && fm(q, 8) == 2 && !(Math.abs(p - 18) < 7 && Math.abs(q - 18) < 7)) w.set(x, y, z, LAMP);
            }
            if (rim == 0 && Math.abs(p - 18) <= 2) w.fill(x, F + 1, F + 5, z, AIR); if (rim == 7) w.set(x, F + H2 + 1, z, steel);
            if (p == 12 && q == 18) w.fill(x, F + 1, F + H - 8, z, ladder(WEST)); if (p == 13 && q == 18) w.fill(x, F + 1, F + H - 8, z, v(Blocks.IRON_BLOCK));
            if (rim > 1 && fm(p, 6) == 3 && fm(q, 6) == 3 && !core) { w.set(x, F + 1, z, m("station_console")); }
        }
    }

    private Hundreds1() {}
}
