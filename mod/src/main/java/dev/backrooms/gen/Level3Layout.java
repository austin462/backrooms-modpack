package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Level 3「發電站」：磚牆與混凝土走廊，天花板沿牆塞滿管線，偶爾是機房。（暫時版本） */
public class Level3Layout extends RoomsLayout {
    final BlockState pipes = ModBlocks.RUSTY_PIPES.get().defaultBlockState();
    final BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();

    public Level3Layout() {
        super("level_3", 10, 5, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.BRICKS.defaultBlockState(),
                Blocks.POLISHED_ANDESITE.defaultBlockState(), ModBlocks.DIM_BULB.get().defaultBlockState());
        openChance = 0.6; missingChance = 0.1; lightStep = 5; lightChance = 0.6; doorChance = 0.06;
    }

    @Override
    protected BlockState wallAt(int x, int y, int z, long seed, long segment) {
        if (y == F + 1) return Blocks.GRAY_CONCRETE.defaultBlockState();
        return (segment & 1) == 0 ? wall : stone;
    }

    @Override
    protected void decorate(Writer w, int x, int z, int ox, int oz, int cx, int cz, long seed) {
        if (ox == 1 || oz == 1 || ox == cell - 1 || oz == cell - 1) w.set(x, F + 4, z, pipes); // 沿牆的管線
        if (u(seed, cx, cz, 30) < 0.25 && ox >= 4 && ox <= 6 && oz >= 4 && oz <= 6) {   // 機房：發電機
            boolean core = ox == 5 && oz == 5;
            w.fill(x, F + 1, F + 2, z, core ? Blocks.BLAST_FURNACE.defaultBlockState()
                    .setValue(FurnaceBlock.LIT, true).setValue(FurnaceBlock.FACING, Direction.NORTH) : Blocks.IRON_BLOCK.defaultBlockState());
            w.set(x, F + 3, z, pipes);
        }
    }
}
