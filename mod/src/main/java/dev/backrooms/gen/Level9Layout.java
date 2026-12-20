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
    static final int BLOCK = 48, ROAD = 7, LOT = 20;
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
            if (ox == 3 && oz >= ROAD && fm(z, 6) < 3) s = LINE;
            if (oz == 3 && ox >= ROAD && fm(x, 6) < 3) s = LINE;
            ground(w, x, z, s);
            return;
        }
        if (ox < ROAD + 2 || oz < ROAD + 2) {
            ground(w, x, z, SIDEWALK);
            if ((ox == ROAD + 1 && fm(z, 24) == 12) || (oz == ROAD + 1 && fm(x, 24) == 12)) lamp(w, x, z);
            return;
        }
        ground(w, x, z, GRASS);
        int bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        int ix = ox - (ROAD + 2), iz = oz - (ROAD + 2);       // 0..38
        int lotX = Math.min(ix / LOT, 1), lotZ = Math.min(iz / LOT, 1);
        int lx = ix - lotX * LOT, lz = iz - lotZ * LOT;       // 0..19（第二排 0..18）
        long lot = h(seed, bx * 2L + lotX, bz * 2L + lotZ, 1);

        if (lx == 0 && u(seed, lot, lz, 2) < 0.8 && lz > 2) w.set(x, F + 1, z, FENCE);   // 圍籬
        if (tree(w, x, z, bx * BLOCK + ROAD + 2 + lotX * LOT + 16, bz * BLOCK + ROAD + 2 + lotZ * LOT + 2, 4)) return;

        // 房子：12x10，四面坡屋頂
        int x0 = 3, x1 = 14, z0 = 6, z1 = 15;
        if (lx < x0 || lx > x1 || lz < z0 || lz > z1) {
            if (lx == 8 || lx == 9) if (lz < z0) w.set(x, F, z, SIDEWALK); // 走道
            return;
        }
        BlockState wall = WALLS[(int) Math.floorMod(lot, (long) WALLS.length)];
        boolean edge = lx == x0 || lx == x1 || lz == z0 || lz == z1;
        w.set(x, F, z, planks);
        w.set(x, F + 5, z, roof);
        int k = Math.min(Math.min(lx - x0, x1 - lx), Math.min(lz - z0, z1 - lz));
        w.set(x, F + 6 + Math.min(k, 3), z, roof);
        if (k < 3) for (int y = F + 6; y < F + 6 + k; y++) w.set(x, y, z, roof);
        if (!edge) {
            if (lx == x0 + 1 && lz == z1 - 1 && u(seed, lot, 0, 3) < 0.25) w.chest(x, F + 1, z, Direction.NORTH, h(seed, x, z, 4));
            return;
        }
        boolean corner = (lx == x0 || lx == x1) && (lz == z0 || lz == z1);
        for (int y = F + 1; y <= F + 4; y++) {
            BlockState s = wall;
            int along = (lx == x0 || lx == x1) ? lz : lx;
            if (!corner && (y == F + 2 || y == F + 3) && fm(along, 3) == 1)
                s = u(seed, lot, along * 7L + y / 3, 5) < 0.3 ? window : darkWindow;
            if (lz == z0 && (lx == 8 || lx == 9) && y <= F + 2) s = air; // 前門
            w.set(x, y, z, s);
        }
    }
}
