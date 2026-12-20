package dev.backrooms.gen;

import dev.backrooms.ModBlocks;

import static dev.backrooms.gen.G.*;
import static dev.backrooms.gen.Outdoor.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 11「無垠城市」：無限延伸的城市街區與高樓。
 * 有些大樓的玻璃門通往 Level 0~4；城市裡也有通往 Level 10、Level 37 的平滑閾界。（暫時版本）
 */
public class Level11Layout implements Layout {
    static final int BLOCK = 64, ROAD = 10, WALK = 3, LOT = 26;
    static final BlockState[] WALLS = {Blocks.WHITE_CONCRETE.defaultBlockState(), ModBlocks.st(ModBlocks.CURTAIN_WALL),
            Blocks.CYAN_TERRACOTTA.defaultBlockState(), Blocks.BRICKS.defaultBlockState(), Blocks.SMOOTH_SANDSTONE.defaultBlockState(),
            ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE)};
    final BlockState glass = ModBlocks.st(ModBlocks.CURTAIN_WALL);
    final BlockState lobby = Blocks.GLASS.defaultBlockState();
    final BlockState slab = ModBlocks.st(ModBlocks.CONCRETE_FLOOR);
    final BlockState air = Blocks.AIR.defaultBlockState();
    final BlockState sign = dev.backrooms.ModBlocks.EXIT_SIGN.get().defaultBlockState();

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int ox = fm(x, BLOCK), oz = fm(z, BLOCK);
        if (ox < ROAD || oz < ROAD) {
            BlockState s = ASPHALT;
            if ((ox == 4 || ox == 5) && oz >= ROAD && fm(z, 8) < 4) s = WHITE_LINE;
            if ((oz == 4 || oz == 5) && ox >= ROAD && fm(x, 8) < 4) s = WHITE_LINE;
            ground(w, x, z, s);
            return;
        }
        if (ox < ROAD + WALK || oz < ROAD + WALK) {
            ground(w, x, z, SIDEWALK);
            if ((ox == ROAD + 1 && fm(z, 16) == 8) || (oz == ROAD + 1 && fm(x, 16) == 8)) lamp(w, x, z);
            return;
        }
        int bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        int ix = ox - (ROAD + WALK), iz = oz - (ROAD + WALK);   // 0..50
        int lotX = Math.min(ix / LOT, 1), lotZ = Math.min(iz / LOT, 1);
        int lx = ix - lotX * LOT, lz = iz - lotZ * LOT;          // 0..25（第二排 0..24）
        int size = lotX == 1 ? 24 : 25, sizeZ = lotZ == 1 ? 24 : 25;
        long lot = h(seed, bx * 2L + lotX, bz * 2L + lotZ, 1);

        if (u(seed, lot, 0, 2) < 0.12) { // 公園
            ground(w, x, z, GRASS);
            tree(w, x, z, x - fm(lx, 8) + 4, z - fm(lz, 8) + 4, 5);
            return;
        }
        ground(w, x, z, SIDEWALK);
        int x0 = 1, x1 = size - 1, z0 = 1, z1 = sizeZ - 1;
        if (lx < x0 || lx > x1 || lz < z0 || lz > z1) return;

        double r = u(seed, lot, 0, 3);
        int height = 12 + (int) (r * r * 90);                   // 多數矮、少數非常高
        BlockState wall = WALLS[(int) Math.floorMod(lot >>> 3, (long) WALLS.length)];
        boolean edgeX = lx == x0 || lx == x1, edgeZ = lz == z0 || lz == z1;
        int top = F + height;
        w.set(x, top + 1, z, wall);
        if (!edgeX && !edgeZ) {
            for (int y = F + 4; y <= top; y += 4) w.set(x, y, z, slab);   // 樓板
            if (lx == x0 + 1 && lz == z0 + 1 && u(seed, lot, 0, 4) < 0.15) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 5));
            return;
        }
        boolean corner = edgeX && edgeZ;
        // 正門那一面：朝外面的路
        boolean frontZ = lotZ == 0 ? lz == z0 : lz == z1;
        int mid = size / 2;
        for (int y = F + 1; y <= top; y++) {
            BlockState s;
            int along = edgeX ? lz : lx;
            if (corner || fm(y - F, 4) == 0) s = wall;
            else if (y <= F + 3) {                                         // 一樓玻璃店面
                s = frontZ && !edgeX ? lobby : wall;
                // Wiki：Level 11 的窗戶可以當作導向標，安全地切入 Level 12
                if (s == lobby && y <= F + 2 && Exits.noclip("level_11") && u(seed, x, z, 8) < 0.02)
                    s = dev.backrooms.ModBlocks.NOCLIP_BLOCK.get().defaultBlockState();
            }
            else s = fm(along, 3) == 0 ? wall : glass;
            w.set(x, y, z, s);
        }
        if (frontZ && !edgeX && (lx == mid || lx == mid + 1)) {
            BlockState door = u(seed, lot, 0, 6) < 0.35 ? Exits.door("level_11", h(seed, lot, 0, 7)) : null;
            w.fill(x, F + 1, F + 2, z, door != null ? door : air);
            if (door != null) w.set(x, F + 3, z, sign);
        }
    }
}
