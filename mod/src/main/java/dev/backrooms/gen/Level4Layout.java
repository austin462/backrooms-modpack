package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Level 4「廢棄辦公室」：空蕩的開放式辦公室，灰地毯、吸音板、一排排辦公桌。（暫時版本） */
public class Level4Layout extends RoomsLayout {
    public Level4Layout() {
        super("level_4", 14, 4, ModBlocks.OFFICE_CARPET.get().defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(),
                ModBlocks.CEILING_TILE.get().defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
        openChance = 0.6; missingChance = 0.3; lightStep = 4; lightChance = 0.9; doorChance = 0.08;
    }

    @Override
    protected BlockState wallAt(int x, int y, int z, long seed, long segment) {
        return y == F + 1 ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : wall;
    }

    @Override
    protected void decorate(Writer w, int x, int z, int ox, int oz, int cx, int cz, long seed) {
        if (u(seed, cx, cz, 40) > 0.6 || ox < 3 || ox > 11 || oz < 3 || oz > 11) return;
        int row = (ox - 3) % 4;
        if (row == 0 && oz != 7) w.set(x, F + 1, z, Blocks.SPRUCE_SLAB.defaultBlockState());        // 桌子
        else if (row == 1 && oz % 2 == 0 && oz != 7 && u(seed, x, z, 41) < 0.7)
            w.set(x, F + 1, z, Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST)); // 椅子
        else if (row == 3 && oz != 7) w.fill(x, F + 1, F + 2, z, Blocks.LIGHT_GRAY_WOOL.defaultBlockState());   // 隔板
    }
}
