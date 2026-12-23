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
    static final int BLOCK = 114, ROAD = 22, WALK = 6, LOT = 44;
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
            if ((ox == 10 || ox == 11 || (ox == 5 || ox == 16) && fm(z, 24) < 12) && oz >= ROAD && fm(z, 8) < 4) s = WHITE_LINE;
            if ((oz == 10 || oz == 11 || (oz == 5 || oz == 16) && fm(x, 24) < 12) && ox >= ROAD && fm(x, 8) < 4) s = WHITE_LINE;
            ground(w, x, z, s);
            long cell = h(seed, fd(x, BLOCK), fd(z, BLOCK), 30);
            if (oz >= ROAD && (ox == 1 || ox == 20) && fm(z, 57) == 40) w.set(x, F, z, ModBlocks.more("sewer_grate"));       // 排水口（Level 34）
            if (oz >= 40 && oz < 46 && ox >= 1 && ox <= 3 && u(seed, cell, 0, 32) < 0.3)                                    // 計程車（Level 43）
                Kit.car(w, x, F + 1, z, ox - 1, oz - 40, Blocks.YELLOW_CONCRETE.defaultBlockState(), true, false, seed);
            return;
        }
        if (ox < ROAD + WALK || oz < ROAD + WALK) {
            ground(w, x, z, SIDEWALK);
            long street = h(seed, fd(x, BLOCK), fd(z, BLOCK), 31);
            if (oz >= ROAD + WALK && subway(w, x, z, ox - ROAD - 1, oz - 60, street, seed)) return;
            if ((ox == ROAD + 1 && fm(z, 38) == 8) || (oz == ROAD + 1 && fm(x, 38) == 8)) lamp(w, x, z);
            return;
        }
        int bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        int ix = ox - (ROAD + WALK), iz = oz - (ROAD + WALK);   // 0..85
        int lotX = Math.min(ix / LOT, 1), lotZ = Math.min(iz / LOT, 1);
        int lx = ix - lotX * LOT, lz = iz - lotZ * LOT;          // 0..43（第二排 0..41）
        int size = lotX == 1 ? 41 : 43, sizeZ = lotZ == 1 ? 41 : 43;
        long lot = h(seed, bx * 2L + lotX, bz * 2L + lotZ, 1);

        if (u(seed, lot, 0, 2) < 0.12) { // 公園
            ground(w, x, z, GRASS);
            tree(w, x, z, x - fm(lx, 14) + 7, z - fm(lz, 14) + 7, 9);
            return;
        }
        if (u(seed, lot, 0, 2) < 0.16) {     // 鐵絲網圍起來的空地（Level 205）
            boolean fence = lx == 1 || lz == 1 || lx == size - 1 || lz == sizeZ - 1;
            ground(w, x, z, lx > 1 && lz > 1 && lx < size - 1 && lz < sizeZ - 1 ? Blocks.GRAVEL.defaultBlockState() : SIDEWALK);
            if (fence) w.fill(x, F + 1, F + 2, z, Blocks.IRON_BARS.defaultBlockState());
            if ((lx == 0 || lz == 0) && fm(lx + lz, 12) == 6) w.set(x, F + 1, z, Blocks.BARREL.defaultBlockState());      // 踩著翻過去
            return;
        }
        // 兩棟樓之間的小巷（Level 55）
        ground(w, x, z, (lx == 0 || lx == 43) && Math.abs(lz - 22) <= 1 && lotX == 1 && u(seed, lot, 0, 33) < 0.5 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : SIDEWALK);
        int x0 = 1, x1 = size - 1, z0 = 1, z1 = sizeZ - 1;
        if (lx < x0 || lx > x1 || lz < z0 || lz > z1) return;

        double r = u(seed, lot, 0, 3);
        int height = 28 + (int) (r * r * 180);                   // 最矮也有 28 格，少數超過 200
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
                // Wiki：Level 11 的窗戶可以當作導向標，安全地切入 Level 12（見 ThinWalls：玻璃特別容易穿過去）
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

    /** 地鐵站入口：人行道上往下的樓梯，底下是月台（Level 59）。 */
    boolean subway(Writer w, int x, int z, int a, int b, long street, long seed) {
        if (u(seed, street, 0, 34) > 0.3 || a < 0 || a > 4 || b < 0 || b > 22) return false;
        boolean side = a == 0 || a == 4 || b == 22;
        BlockState tile = Blocks.WHITE_CONCRETE.defaultBlockState();
        int y = F - Math.min(b / 2, 7);
        w.fill(x, F - 9, F, z, tile);
        if (side) { if (b < 14) w.set(x, F + 1, z, Blocks.IRON_BARS.defaultBlockState()); return true; }
        w.fill(x, y + 1, b < 14 ? F : F - 3, z, air);
        if (b < 14 && b % 2 == 0 && b > 0) w.set(x, y + 1, z, Kit.half(Blocks.SMOOTH_STONE_SLAB, false));
        if (b > 16) w.set(x, y, z, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        if (a == 2 && b == 18) w.set(x, F - 2, z, Blocks.SEA_LANTERN.defaultBlockState());
        if (b == 0 && a == 2) { w.set(x, F + 4, z, sign); }
        return true;
    }
}
