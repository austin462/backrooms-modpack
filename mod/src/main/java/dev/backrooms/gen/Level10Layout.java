package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;
import static dev.backrooms.gen.Outdoor.*;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 10「豐裕」：陰天下無邊無際的麥田，小徑蜿蜒穿過，偶爾有穀倉、湖泊和一片黃色的花田。
 * 沿著小徑走很久會走到 Level 11（平滑閾界）。（暫時版本）
 */
public class Level10Layout implements Layout {
    final BlockState farmland = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7);
    final BlockState wheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
    final BlockState path = Blocks.DIRT_PATH.defaultBlockState();
    final BlockState water = Blocks.WATER.defaultBlockState();
    final BlockState sand = Blocks.SAND.defaultBlockState();
    final BlockState flower = Blocks.DANDELION.defaultBlockState();
    final BlockState barnWall = Blocks.RED_TERRACOTTA.defaultBlockState();
    final BlockState barnRoof = Blocks.GRAY_CONCRETE.defaultBlockState();

    boolean onPath(int x, int z) {
        double cz = fd(z + 40, 80) * 80 + 6 * Math.sin(x / 23.0);
        double cx = fd(x + 56, 112) * 112 + 5 * Math.sin(z / 19.0);
        return Math.abs(z - cz) < 1.5 || Math.abs(x - cx) < 1.5;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {

        // 湖
        int lx = fd(x, 128), lz = fd(z, 128);
        if (u(seed, lx, lz, 1) < 0.2) {
            int cx = lx * 128 + 40 + ri(seed, lx, lz, 2, 48), cz = lz * 128 + 40 + ri(seed, lx, lz, 3, 48);
            int r = 10 + ri(seed, lx, lz, 4, 10);
            double d = Math.sqrt((x - cx) * (double) (x - cx) + (z - cz) * (double) (z - cz));
            if (d < r) { ground(w, x, z, water); w.fill(x, F - 3, F - 1, z, water); w.set(x, F - 4, z, sand); return; }
            if (d < r + 2) { ground(w, x, z, sand); return; }
        }
        // 穀倉
        int gx = fd(x, 224), gz = fd(z, 224);
        if (u(seed, gx, gz, 5) < 0.4) {
            int bx = gx * 224 + 60 + ri(seed, gx, gz, 6, 80), bz = gz * 224 + 60 + ri(seed, gx, gz, 7, 80);
            int dx = x - bx, dz = z - bz;
            if (dx >= 0 && dx <= 29 && dz >= 0 && dz <= 51) {
                ground(w, x, z, Blocks.SPRUCE_PLANKS.defaultBlockState());
                boolean edge = dx == 0 || dx == 29 || dz == 0 || dz == 51;
                boolean doorway = dz == 0 && dx >= 11 && dx <= 18;
                if (edge && !doorway) w.fill(x, F + 1, F + 14, z, barnWall);
                else if (edge) w.fill(x, F + 11, F + 14, z, barnWall);
                int k = Math.min(dx, 29 - dx);
                w.set(x, F + 15 + k, z, barnRoof);
                if (dz == 0 || dz == 51) w.fill(x, F + 14, F + 14 + k, z, barnWall);       // 山牆
                // 裡面幾乎什麼都沒有（Wiki）：一排排樑柱，一架通往閣樓的梯子
                if (!edge && fm(dz, 10) == 5) { w.set(x, F + 14, z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()); if (dx == 8 || dx == 21) w.fill(x, F + 1, F + 13, z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()); }
                return;
            }
        }
        if (onPath(x, z)) { ground(w, x, z, path); return; }
        // 黃色花田（Wiki：芥花籽田通往 Level 184，尚未開放）
        int fx = fd(x, 64), fz = fd(z, 64);
        if (u(seed, fx, fz, 8) < 0.08) {
            int cx = fx * 64 + 32, cz = fz * 64 + 32;
            if (Math.abs(x - cx) + Math.abs(z - cz) < 9) { ground(w, x, z, GRASS); w.set(x, F + 1, z, flower); return; }
        }
        // 一排排的樹與灌木叢，把麥田切成小塊（Wiki）
        int hx = fm(x + (int) (5 * Math.sin(z / 31.0)), 150), hz = fm(z + (int) (5 * Math.sin(x / 37.0)), 118);
        if (hx < 2 || hz < 2) {
            ground(w, x, z, GRASS);
            if (u(seed, fd(x, 3), fd(z, 3), 12) < 0.85) w.fill(x, F + 1, F + 3 + ri(seed, fd(x, 2), fd(z, 2), 13, 2), z, LEAVES);
            return;
        }
        if (hx < 14 || hz < 14) {
            int tx = fd(x, 17) * 17 + 8, tz = fd(z, 17) * 17 + 8;
            if (u(seed, tx, tz, 14) < 0.5 && giant(w, x, z, tx, tz, 12 + ri(seed, tx, tz, 15, 8), 6, LOG, LEAVES, seed) == 2) { ground(w, x, z, GRASS); return; }
        }
        ground(w, x, z, farmland);
        w.set(x, F + 1, z, wheat);
    }
}
