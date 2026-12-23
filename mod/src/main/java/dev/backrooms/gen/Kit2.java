package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Level 51–100 共用的零件：洞穴、有家具的房間、整棟的屋子、畫。 */
abstract class Kit2 extends Kit {
    static final Direction N = Direction.NORTH, S = Direction.SOUTH, EAST = Direction.EAST, WEST = Direction.WEST;
    static final BlockState QUARTZ = Blocks.SMOOTH_QUARTZ.defaultBlockState(), GLASS = Blocks.GLASS.defaultBlockState(), IRON = Blocks.IRON_BARS.defaultBlockState(), LANTERN = Blocks.LANTERN.defaultBlockState(),
            SNOW = Blocks.SNOW_BLOCK.defaultBlockState(), SAND = Blocks.SAND.defaultBlockState(), OAK = Blocks.OAK_PLANKS.defaultBlockState(), DOAK = Blocks.DARK_OAK_PLANKS.defaultBlockState(), CONC = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();

    Kit2(String id) { super(id); }

    static final int CC = 96;

    /** 洞穴有多開闊：> 0 是空的。每 96 格有一條一定相通的蜿蜒主道，交會處是落點。 */
    static double cave(long seed, int x, int z, int scale, int salt) {
        double open = 0.56 - nn(seed, x, z, scale, salt);
        double a = Math.abs(fm(x, CC) - CC / 2 + Math.sin(z / 15.0) * 9 * lane(z)), b = Math.abs(fm(z, CC) - CC / 2 + Math.sin(x / 15.0) * 9 * lane(x));
        double d = Math.min(a, b), c = Math.hypot(fm(x, CC) - CC / 2.0, fm(z, CC) - CC / 2.0);
        return Math.max(open, Math.max(0.16 * (1 - d / 5), 0.3 * (1 - c / 11)));
    }

    /** 靠近落點時主道拉直。 */
    private static double lane(int t) { return Math.min(1, Math.abs(fm(t, CC) - CC / 2) / 20.0); }

    static BlockState bed(Block b, Direction toHead, boolean head) {
        return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, toHead).setValue(BlockStateProperties.BED_PART, head ? net.minecraft.world.level.block.state.properties.BedPart.HEAD : net.minecraft.world.level.block.state.properties.BedPart.FOOT);
    }

    static BlockState stairs(Block b, Direction up) { return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, up); }
    static BlockState facing(Block b, Direction d) { return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d); }

    /** 一間房的家具。a、b 從牆內側 0 算起；y = 地板那一格。 */
    static void furnish(Writer w, int x, int z, int a, int b, int rw, int rd, int y, String kind, long seed) {
        int f = y + 1;
        switch (kind) {
            case "living" -> {
                if (a >= 2 && a <= rw - 3 && b >= 2 && b <= rd - 3) w.set(x, y, z, v(Blocks.RED_WOOL));
                if (b == 1 && a >= 2 && a <= 4) w.set(x, f, z, seat("seat_blue", S));
                if (b == 3 && a == 3) w.set(x, f, z, m("table_wood"));
                if (b == rd - 1 && (a >= 2 && a <= 4)) { w.set(x, f, z, DOAK); if (a == 3) w.set(x, f + 1, z, BLACK); }
                if (a == rw - 1 && b >= 1 && b <= 4) w.fill(x, f, f + 2, z, v(Blocks.BOOKSHELF));
                if (a == 0 && b == 0) { w.set(x, f, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, f + 1, z, LANTERN); }
            }
            case "bed" -> {
                if ((a == 1 || a == 2) && b <= 1) w.set(x, f, z, bed(Blocks.WHITE_BED, N, b == 0));
                if (a == 0 && b == 0) { w.set(x, f, z, v(Blocks.BARREL)); w.set(x, f + 1, z, LANTERN); }
                if (a == rw - 1 && b >= 1 && b <= 3) w.fill(x, f, f + 2, z, v(Blocks.STRIPPED_OAK_WOOD));
                if (a == rw - 3 && b == rd - 1) w.set(x, f, z, m("table_wood"));
                if (a == rw - 3 && b == rd - 2) w.set(x, f, z, seat("seat_wood", S));
            }
            case "kitchen" -> {
                if (b == 0 && a < rw - 1) { w.set(x, f, z, a == 3 ? v(Blocks.SMOKER) : a == 1 ? v(Blocks.WATER_CAULDRON).setValue(BlockStateProperties.LEVEL_CAULDRON, 2) : m("sage_cabinet")); if (a != 1 && a != 3) w.set(x, f + 2, z, m("sage_cabinet")); }
                if (b == 0 && a == rw - 1) w.fill(x, f, f + 1, z, m("magnet_fridge"));
                if (a == rw / 2 && b == rd / 2 + 1) w.set(x, f, z, m("table_wood"));
                if (b == rd / 2 + 1 && Math.abs(a - rw / 2) == 1) w.set(x, f, z, seat("seat_wood", a < rw / 2 ? EAST : WEST));
            }
            case "bath" -> {
                w.set(x, y, z, ModBlocks.st(ModBlocks.WAITING_TILE));
                if (a <= 1 && b == 0) w.set(x, f, z, a == 0 ? v(Blocks.WATER_CAULDRON).setValue(BlockStateProperties.LEVEL_CAULDRON, 3) : v(Blocks.QUARTZ_BLOCK));
                if (a == rw - 1 && b == 1) { w.set(x, f, z, v(Blocks.CAULDRON)); w.set(x, f + 1, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE)); }
                if (a == rw - 1 && b == rd - 1) w.set(x, f, z, v(Blocks.QUARTZ_BLOCK));
            }
            case "store" -> {
                if ((b == 0 || a == rw - 1) && u(seed, x, z, 901) < 0.75) w.fill(x, f, f + ri(seed, x, z, 902, 3), z, v(u(seed, x, z, 903) < 0.5 ? Blocks.BARREL : Blocks.HAY_BLOCK));
                if (a == 1 && b == 1) w.chest(x, f, z, S, h(seed, x, z, 904));
            }
            case "office" -> {
                if (fm(a, 5) == 2 && fm(b, 5) == 2) w.set(x, f, z, m("table_white"));
                if (fm(a, 5) == 2 && fm(b, 5) == 3) w.set(x, f, z, seat("seat_black", N));
                if (b == 0 && fm(a, 4) != 1) w.fill(x, f, f + 1, z, v(Blocks.LIGHT_GRAY_TERRACOTTA));
            }
            default -> { }
        }
    }

    /** 一棟屋子。rooms = {前面的大房間, 左後, 右後}，每層一組。 */
    record House(int w, int d, int floors, int fh, BlockState wall, BlockState floor, BlockState roof, BlockState glass, BlockState lamp, String... rooms) {
        int top(int y) { return y + floors * (fh + 1); }
    }

    /** a、b 是屋角起算的座標；y = 一樓地板。正門在 b = d-1 那面的中央，door == null 就是敞開的門洞。回傳 true = 在屋子的佔地裡（不含屋簷）。 */
    static boolean house(Writer w, int x, int z, int a, int b, int y, House h, BlockState door, long seed) {
        if (a < -1 || a > h.w || b < -1 || b > h.d) return false;
        int top = h.top(y), rh = Math.min(b, h.d - 1 - b);
        if (a == -1 || a == h.w || b == -1 || b == h.d) { w.set(x, top + rh, z, h.roof); return false; }
        w.fill(x, top + rh, top + rh + 1, z, h.roof);
        if (a == 0 || a == h.w - 1) w.fill(x, top, top + rh - 1, z, h.wall);
        boolean edge = a == 0 || b == 0 || a == h.w - 1 || b == h.d - 1;
        int pb = h.d / 2 - 1, pa = h.w / 2;
        for (int k = 0; k < h.floors; k++) {
            int s = y + k * (h.fh + 1), c = s + h.fh;
            w.fill(x, s + 1, c, z, AIR);
            w.set(x, s, z, h.floor);
            if (edge) {
                int t = b == 0 || b == h.d - 1 ? a : b;
                boolean corner = (a == 0 || a == h.w - 1) && (b == 0 || b == h.d - 1);
                w.fill(x, s + 1, c, z, h.wall);
                if (k == 0 && b == h.d - 1 && (a == pa || door == null && a == pa - 1)) { if (door != null) putDoor(w, x, s + 1, z, door); else w.fill(x, s + 1, s + 3, z, AIR); }
                else if (!corner && fm(t, 5) >= 2 && fm(t, 5) <= 3 && !(b == h.d - 1 && Math.abs(a - pa) < 2)) w.fill(x, s + 2, c - 1, z, h.glass);
                continue;
            }
            boolean gap = a == h.w / 4 || a == h.w / 4 + 1 || a == h.w * 3 / 4 || a == h.w * 3 / 4 + 1;
            if (b == pb) { w.fill(x, gap ? s + 4 : s + 1, c, z, h.wall); continue; }
            if (b < pb && a == pa) { w.fill(x, s + 1, c, z, h.wall); continue; }
            boolean ladder = h.floors > 1 && a == 1 && b == h.d - 2;
            if (ladder) { w.fill(x, k == 0 ? s + 1 : s, k == h.floors - 1 ? s + 1 : c, z, ladder(EAST)); continue; }
            int rw = b > pb ? h.w - 2 : a < pa ? pa - 1 : h.w - pa - 2, rd = b > pb ? h.d - pb - 2 : pb - 1, ra = b > pb || a < pa ? a - 1 : a - pa - 1, rb = b > pb ? b - pb - 1 : b - 1;
            String kind = h.rooms[Math.min(h.rooms.length - 1, k * 3 + (b > pb ? 0 : a < pa ? 1 : 2))];
            if (!(b == pb + 1 && gap) && !(b == pb - 1 && gap)) furnish(w, x, z, ra, rb, rw, rd, s, kind, seed);
            if (ra == rw / 2 && rb == rd / 2) w.set(x, c, z, h.lamp);
        }
        w.set(x, top, z, h.floor);
        return true;
    }

    /** 畫布上 (p, q) 這一格：W×H，正中央是會把人吸進去的畫。 */
    static final String[] ARTS = {"art_yellow", "art_garage", "art_pool", "art_field", "art_ocean", "art_temple", "art_city", "art_island"};
    private static final Block[][] SCENE = {{Blocks.YELLOW_TERRACOTTA, Blocks.YELLOW_CONCRETE_POWDER, Blocks.BROWN_TERRACOTTA}, {Blocks.GRAY_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.GRAY_CONCRETE_POWDER}, {Blocks.WHITE_CONCRETE, Blocks.WHITE_CONCRETE, Blocks.CYAN_CONCRETE_POWDER},
            {Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.LIGHT_GRAY_CONCRETE, Blocks.YELLOW_TERRACOTTA}, {Blocks.CYAN_TERRACOTTA, Blocks.BLUE_CONCRETE, Blocks.BLUE_CONCRETE}, {Blocks.BROWN_CONCRETE, Blocks.ORANGE_TERRACOTTA, Blocks.SANDSTONE}, {Blocks.LIGHT_GRAY_CONCRETE, Blocks.CYAN_TERRACOTTA, Blocks.GRAY_CONCRETE}, {Blocks.LIGHT_BLUE_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.CYAN_CONCRETE}};

    static BlockState canvas(int art, int p, int q, int W, int H) {
        if (p == 0 || q == 0 || p == W - 1 || q == H - 1) return v(Blocks.STRIPPED_DARK_OAK_WOOD);
        if (p == W / 2 && q == Math.min(1, H / 2)) return m(ARTS[art]);
        return v(SCENE[art][q * 3 / H == 0 ? 2 : q * 3 / H == 1 ? 1 : 0]);
    }

    /** 補光：天花板很高時，在半空中放一點看不見的光。 */
    static void soft(Writer w, int x, int z, int cell, int y, int level) { if (fm(x, cell) == cell / 2 && fm(z, cell) == cell / 2) w.set(x, y, z, glow(level)); }
}
