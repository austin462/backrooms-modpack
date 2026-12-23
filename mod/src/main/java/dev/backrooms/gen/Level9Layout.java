package dev.backrooms.gen;

import dev.backrooms.ModBlocks;

import static dev.backrooms.gen.G.*;
import static dev.backrooms.gen.Outdoor.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 9「郊區」：永夜下無盡的郊區街道，一模一樣的房子，路燈稀疏。
 * 出口都是平滑閾界（沿著路走到 Level 11 或 Level 10）。（暫時版本）
 */
public class Level9Layout implements Layout {
    static final int BLOCK = 84, ROAD = 12, LOT = 35;
    static final BlockState[] WALLS = {Blocks.SPRUCE_PLANKS.defaultBlockState(), ModBlocks.st(ModBlocks.VINYL_SIDING),
            Blocks.BIRCH_PLANKS.defaultBlockState(), ModBlocks.st(ModBlocks.VINYL_SIDING)};
    final BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();
    final BlockState window = Blocks.YELLOW_STAINED_GLASS.defaultBlockState();
    final BlockState darkWindow = Blocks.BLACK_STAINED_GLASS.defaultBlockState();
    final BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int ox = fm(x, BLOCK), oz = fm(z, BLOCK);
        if (ox < ROAD || oz < ROAD) {
            BlockState s = ASPHALT;
            // Wiki：潮濕、沒有塗漆的瀝青路面，有些地方蓋著落葉，有些地方是水窪
            double p = u(seed, fd(x, 5), fd(z, 4), 8);
            if (p < 0.05) s = Blocks.BLACK_CONCRETE.defaultBlockState();
            else if (p < 0.12 && u(seed, x, z, 9) < 0.5) s = Blocks.PODZOL.defaultBlockState();
            ground(w, x, z, s);
            return;
        }
        if (ox < ROAD + 2 || oz < ROAD + 2) {
            ground(w, x, z, SIDEWALK);
            if ((ox == ROAD + 1 && fm(z, 84) == 50) || (oz == ROAD + 1 && fm(x, 168) == 100)) {   // 很久才有一盞冷白的路燈
                w.fill(x, F + 1, F + 10, z, Blocks.IRON_BARS.defaultBlockState());
                w.set(x, F + 11, z, Blocks.SEA_LANTERN.defaultBlockState());
            }
            return;
        }
        if (oz == ROAD + 3 || oz == ROAD + 4) {     // 輸電線下踩出來的土路（Level 113）
            ground(w, x, z, Blocks.COARSE_DIRT.defaultBlockState());
            if (oz == ROAD + 3 && fm(x, 42) == 0) w.fill(x, F + 1, F + 14, z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
            w.set(x, F + 14, z, Blocks.IRON_BARS.defaultBlockState());
            return;
        }
        ground(w, x, z, GRASS);
        int bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        int ix = ox - (ROAD + 2), iz = oz - (ROAD + 2);       // 0..69
        int lotX = Math.min(ix / LOT, 1), lotZ = Math.min(iz / LOT, 1);
        int lx = ix - lotX * LOT, lz = iz - lotZ * LOT;       // 0..34
        long lot = h(seed, bx * 2L + lotX, bz * 2L + lotZ, 1);

        double odd = u(seed, lot, 0, 20);
        if (odd < 0.05) { playground(w, x, z, lx, lz); return; }
        if (odd < 0.08) { airport(w, x, z, lx, lz); return; }
        if (lx == 0 && u(seed, lot, lz, 2) < 0.8 && lz > 2) w.set(x, F + 1, z, FENCE);   // 圍籬
        // 枯死的大樹
        if (u(seed, lot, 0, 10) < 0.7 && giant(w, x, z, bx * BLOCK + ROAD + 2 + lotX * LOT + 29, bz * BLOCK + ROAD + 2 + lotZ * LOT + 6, 11 + ri(seed, lot, 0, 11, 8), 5, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), null, seed) == 2) return;

        // 房子：兩層樓，每一棟大小都不一樣（Wiki）
        int x0 = 3 + ri(seed, lot, 0, 12, 3), x1 = 21 + ri(seed, lot, 0, 13, 5), z0 = 10, z1 = 24 + ri(seed, lot, 0, 14, 7), door = x0 + 6;
        if (lx < x0 || lx > x1 || lz < z0 || lz > z1) {
            if (lx == door || lx == door + 1) if (lz < z0) w.set(x, F, z, SIDEWALK); // 走道
            return;
        }
        BlockState wall = WALLS[(int) Math.floorMod(lot, (long) WALLS.length)];
        boolean edge = lx == x0 || lx == x1 || lz == z0 || lz == z1;
        w.set(x, F, z, planks);
        w.set(x, F + 6, z, planks);
        w.set(x, F + 12, z, roof);
        int k = Math.min(Math.min(lx - x0, x1 - lx), Math.min(lz - z0, z1 - lz));
        w.fill(x, F + 13, F + 13 + Math.min(k, 7), z, roof);
        if (!edge) {
            if (lz == z1 - 1 && lx >= x0 + 3 && lx <= x0 + 8) {       // 上樓的樓梯
                w.set(x, F + 6, z, air);
                w.set(x, F + 1 + lx - x0 - 3, z, Blocks.OAK_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.EAST));
                return;
            }
            if (lx == x0 + 1 && lz == z1 - 1 && u(seed, lot, 0, 3) < 0.25) w.chest(x, F + 1, z, Direction.NORTH, h(seed, x, z, 4));
            return;
        }
        boolean corner = (lx == x0 || lx == x1) && (lz == z0 || lz == z1);
        for (int y = F + 1; y <= F + 11; y++) {
            BlockState s = y == F + 6 ? roof : wall;
            int along = (lx == x0 || lx == x1) ? lz : lx;
            if (!corner && (y == F + 2 || y == F + 3 || y == F + 8 || y == F + 9) && fm(along, 4) <= 1)
                s = u(seed, lot, fd(along, 4) * 7L + y / 6, 5) < 0.02 ? window : darkWindow;
            if (lz == z0 && (lx == door || lx == door + 1) && y <= F + 2) s = air; // 前門
            w.set(x, y, z, s);
        }
        if (lz == z0 && lx == door && u(seed, lot, 0, 21) < 0.08) {      // 走進房屋（隨機）→ Level 53
            BlockState d = Exits.styled("level_9", "metal");
            if (d != null) w.fill(x, F + 1, F + 2, z, d);
        }
    }

    /** 遊樂場：一條有白色發光窗戶的管道，爬進去就會到 Level 283。 */
    void playground(Writer w, int x, int z, int a, int b) {
        BlockState yellow = Blocks.YELLOW_CONCRETE.defaultBlockState(), red = Blocks.RED_CONCRETE.defaultBlockState();
        if (a > 2 && b > 4 && a < 32 && b < 32) w.set(x, F, z, Blocks.SAND.defaultBlockState());
        int s = b - 16;
        if (a >= 6 && a <= 26 && Math.abs(s) <= 1) {
            w.set(x, F + 1, z, s == 0 && a > 9 && a < 23 ? Blocks.YELLOW_WOOL.defaultBlockState() : a == 6 || a == 26 ? Blocks.SMOOTH_STONE_SLAB.defaultBlockState() : yellow);
            if (a == 6 || a == 26) return;
            if (s != 0) w.fill(x, F + 2, F + 3, z, fm(a, 4) == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : yellow);
            w.set(x, F + 4, z, yellow);
        } else if ((a == 10 || a == 20) && (b == 24 || b == 28)) w.fill(x, F + 1, F + 6, z, red);
        else if (b == 24 && a > 10 && a < 20 || b == 28 && a > 10 && a < 20) w.set(x, F + 6, z, red);
        else if (b == 26 && (a == 13 || a == 17)) w.set(x, F + 1, z, Blocks.DARK_OAK_SLAB.defaultBlockState());
    }

    /** 路牌途中找到的機場航廈：玻璃門通往 Level 36。 */
    void airport(Writer w, int x, int z, int a, int b) {
        if (a < 2 || a > 32 || b < 8 || b > 30) return;
        boolean e = a == 2 || a == 32 || b == 8 || b == 30;
        BlockState white = Blocks.WHITE_CONCRETE.defaultBlockState();
        w.set(x, F, z, ModBlocks.st(ModBlocks.WAITING_TILE));
        w.set(x, F + 10, z, white);
        if (e) {
            w.fill(x, F + 1, F + 9, z, fm(a + b, 4) == 0 || a == 17 ? white : Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
            if (b == 8 && a == 17) { BlockState d = Exits.styled("level_9", "glass"); if (d != null) w.fill(x, F + 1, F + 2, z, d); w.fill(x, F + 5, F + 7, z, ModBlocks.more("plane_sign")); }
        } else if (fm(a, 8) == 4 && fm(b, 8) == 4) w.set(x, F + 9, z, ModBlocks.st(ModBlocks.FLUORESCENT_LIGHT));
        else if (b == 20 && a > 6 && a < 28) w.fill(x, F + 5, F + 6, z, ModBlocks.more("departure_board"));
    }
}
