package dev.backrooms.gen;

import dev.backrooms.ModBlocks;

import static dev.backrooms.gen.G.*;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** 室外層共用的小工具：地面、路燈、樹。地面高度一律是 FLOOR。 */
final class Outdoor {
    static final int F = Layout.FLOOR;
    static final BlockState DIRT = Blocks.DIRT.defaultBlockState(), STONE = Blocks.STONE.defaultBlockState(),
            BEDROCK = Blocks.BEDROCK.defaultBlockState(), GRASS = Blocks.GRASS_BLOCK.defaultBlockState(),
            ASPHALT = ModBlocks.st(ModBlocks.ASPHALT), LINE = Blocks.YELLOW_CONCRETE.defaultBlockState(),
            WHITE_LINE = Blocks.WHITE_CONCRETE.defaultBlockState(), SIDEWALK = ModBlocks.st(ModBlocks.SIDEWALK),
            FENCE = Blocks.SPRUCE_FENCE.defaultBlockState(), LAMP = Blocks.SHROOMLIGHT.defaultBlockState(),
            LOG = Blocks.OAK_LOG.defaultBlockState(),
            LEAVES = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);

    static void ground(Writer w, int x, int z, BlockState surface) {
        w.set(x, 0, z, BEDROCK);
        w.fill(x, 1, F - 4, z, STONE);
        w.fill(x, F - 3, F - 1, z, DIRT);
        w.set(x, F, z, surface);
    }

    /** 路燈：柱子 + 頂端燈 */
    static void lamp(Writer w, int x, int z) {
        w.fill(x, F + 1, F + 4, z, FENCE);
        w.set(x, F + 5, z, LAMP);
    }

    /** 以 (tx,tz) 為中心的樹；這一柱在樹的範圍內就畫出對應的部分。回傳有沒有畫。 */
    static boolean tree(Writer w, int x, int z, int tx, int tz, int height) {
        int dx = Math.abs(x - tx), dz = Math.abs(z - tz);
        if (dx > 2 || dz > 2) return false;
        int top = F + height;
        if (dx == 0 && dz == 0) {
            w.fill(x, F + 1, top, z, LOG);
            w.fill(x, top + 1, top + 2, z, LEAVES);
        } else if (dx <= 1 && dz <= 1) {
            w.fill(x, top - 2, top + 1, z, LEAVES);
        } else if (!(dx == 2 && dz == 2)) {
            w.fill(x, top - 2, top - 1, z, LEAVES);
        }
        return true;
    }

    /** 參天大樹：3 格粗的樹幹、半徑 r 的扁平樹冠；下緣有垂下來的枝葉。回傳：0 沒碰到、1 樹冠（地面還是空的）、2 樹幹。 */
    static int giant(Writer w, int x, int z, int tx, int tz, int height, int r, BlockState log, BlockState leaves, long seed) {
        int dx = x - tx, dz = z - tz, d2 = dx * dx + dz * dz;
        if (d2 > r * r) return 0;
        int top = F + height;
        boolean trunk = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
        if (leaves != null) {
            double k = 1 - d2 / (double) (r * r);
            int up = (int) (k * r * 0.5), down = (int) (k * 3);
            w.fill(x, top - down, top + up, z, leaves);
            // 垂下來的枝葉，有些低到快碰到你
            if (!trunk && G.u(seed, x, z, 77) < 0.03) w.fill(x, top - down - 1 - (int) (G.u(seed, x, z, 78) * (height - 8)), top - down - 1, z, leaves);
        } else if (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz)) {      // 枯枝
            int m = Math.max(Math.abs(dx), Math.abs(dz)), arm = (dx > 0 ? 1 : 0) + (dz > 0 ? 2 : 0) + (dx == 0 ? 4 : 0) + (dz == 0 ? 8 : 0);
            int y = top - 1 - (arm * 5) % Math.max(4, height / 2) + m / 2;
            if (!trunk) w.set(x, y, z, log);
        }
        if (trunk) w.fill(x, F + 1, top, z, log);
        return trunk ? 2 : 1;
    }

    private Outdoor() {}
}
