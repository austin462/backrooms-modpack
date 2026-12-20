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

    private Outdoor() {}
}
