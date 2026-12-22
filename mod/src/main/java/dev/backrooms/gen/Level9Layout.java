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
        ground(w, x, z, GRASS);
        int bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        int ix = ox - (ROAD + 2), iz = oz - (ROAD + 2);       // 0..69
        int lotX = Math.min(ix / LOT, 1), lotZ = Math.min(iz / LOT, 1);
        int lx = ix - lotX * LOT, lz = iz - lotZ * LOT;       // 0..34
        long lot = h(seed, bx * 2L + lotX, bz * 2L + lotZ, 1);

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
    }
}
