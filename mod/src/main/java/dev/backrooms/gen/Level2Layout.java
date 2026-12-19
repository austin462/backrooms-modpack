package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction.Axis;

/**
 * Level 2「管道夢境」：又窄又長、又暗又熱的維修走廊網。
 * - 每 12 格一條 3 寬走廊，段落隨機斷開 → 死路、繞路
 * - 天花板兩側塞滿管線，昏黃燈泡常常壞掉
 * - 約 20% 的 48x48 區域是「鍋爐大廳」：14 格高、垂直管線森林 ← 巨構
 */
public class Level2Layout implements Layout {
    static final int F = FLOOR, CEIL = F + 5, HALL_CEIL = F + 16, GRID = 12;

    final BlockState floor = Blocks.DEEPSLATE_TILES.defaultBlockState();
    final BlockState wall = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    final BlockState ceiling = Blocks.POLISHED_BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Y);
    final BlockState pipes = ModBlocks.RUSTY_PIPES.get().defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState grate = Blocks.IRON_BARS.defaultBlockState();
    final BlockState noclip = ModBlocks.NOCLIP_BLOCK.get().defaultBlockState();
    static final String ID = "level_2";
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    boolean xSeg(long seed, int cx, int cz) { return u(seed, cx, cz, 70) < 0.66; }
    boolean zSeg(long seed, int cx, int cz) { return u(seed, cx, cz, 71) < 0.66; }

    boolean hall(long seed, int x, int z) {
        int hx = fd(x, 48), hz = fd(z, 48), lx = fm(x, 48), lz = fm(z, 48);
        return u(seed, hx, hz, 72) < 0.2 && lx >= 6 && lx <= 41 && lz >= 6 && lz <= 41;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int cx = fd(x, GRID), cz = fd(z, GRID), ox = fm(x, GRID), oz = fm(z, GRID);
        w.set(x, F - 1, z, wall);
        w.set(x, F, z, floor);

        if (hall(seed, x, z)) { hallColumn(w, x, z, seed); return; }
        boolean edgeOfHall = hall(seed, x + 1, z) || hall(seed, x - 1, z) || hall(seed, x, z + 1) || hall(seed, x, z - 1);

        boolean open;
        boolean alongX = false, alongZ = false;
        if (ox < 3 && oz < 3) {
            open = xSeg(seed, cx, cz) || xSeg(seed, cx - 1, cz) || zSeg(seed, cx, cz) || zSeg(seed, cx, cz - 1);
        } else if (oz < 3) {
            open = xSeg(seed, cx, cz); alongX = true;
        } else if (ox < 3) {
            open = zSeg(seed, cx, cz); alongZ = true;
        } else {
            open = false;
        }

        if (edgeOfHall) w.fill(x, CEIL, HALL_CEIL, z, wall);
        w.set(x, CEIL, z, ceiling);
        if (!open) {
            w.fill(x, F + 1, F + 4, z, wall);
            // 走廊旁的牆：偶爾有出口門或切出裂縫
            BlockState door = oz == 3 && ox == 7 && xSeg(seed, cx, cz) && u(seed, cx, cz, 90) < 0.03
                    ? Exits.door(ID, h(seed, cx, cz, 92)) : null;
            if (door != null) {
                w.fill(x, F + 1, F + 2, z, door);
                w.set(x, F + 3, z, sign);
            } else if ((oz == 3 || ox == 3) && Exits.noclip(ID) && u(seed, x, z, 91) < 0.004) {
                w.fill(x, F + 1, F + 2, z, noclip);
            }
            return;
        }

        int side = alongX ? oz : alongZ ? ox : 1;
        int along = alongX ? x : z;
        if (side != 1) {
            // 天花板兩側的管線
            w.set(x, F + 4, z, pipes);
            boolean lowPipe = u(seed, alongX ? cx : cz, alongX ? cz * 3 + side : cx * 3 + side, 73) < 0.35;
            if (lowPipe) w.set(x, F + 1, z, pipes);
        } else {
            if (fm(along, 5) == 2) {
                if (u(seed, x, z, 74) > 0.3) w.set(x, CEIL, z, bulb);
            }
            if (fm(along, 9) == 0 && u(seed, x, z, 75) < 0.3) w.set(x, F, z, grate); // 地板排水格柵
        }
        if (ox < 3 && oz < 3 && ox == 1 && oz == 1 && u(seed, cx, cz, 76) < 0.04) {
            w.chest(x, F + 1, z, Direction.NORTH, h(seed, x, z, 77));
        }
    }

    void hallColumn(Writer w, int x, int z, long seed) {
        int px = fm(x, 6), pz = fm(z, 6);
        w.set(x, HALL_CEIL, z, ceiling);
        if (px == 0 && pz == 0) {
            w.fill(x, F + 1, HALL_CEIL - 1, z, pipes); // 垂直管線森林
        } else if (px == 3 && pz == 3) {
            w.set(x, HALL_CEIL - 1, z, bulb);
            if (fm(x + z, 12) == 6) { // 用鐵鍊吊下來的燈
                int by = F + 5 + ri(seed, x, z, 81, 6);
                w.fill(x, by + 1, HALL_CEIL - 2, z, Blocks.CHAIN.defaultBlockState());
                w.set(x, by, z, bulb);
            }
        } else if (pz == 0 || px == 0) {
            if (u(seed, x / 6, z / 6, 80) < 0.25) w.set(x, F + 11, z, pipes); // 橫向管線
        }
        // 樓上一圈貓道
        int lx = fm(x, 48), lz = fm(z, 48);
        int edge = Math.min(Math.min(lx - 6, 41 - lx), Math.min(lz - 6, 41 - lz));
        if (edge >= 0 && edge <= 1 && !(px == 0 && pz == 0)) w.set(x, F + 7, z, grate);
    }
}
