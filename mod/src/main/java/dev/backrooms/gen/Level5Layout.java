package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 5「恐怖旅館」：深紅壁紙、深色木牆裙、昏暗走廊與房間。（暫時版本） */
public class Level5Layout extends RoomsLayout {
    public Level5Layout() {
        super("level_5", 8, 4, ModBlocks.HOTEL_CARPET.get().defaultBlockState(), ModBlocks.HOTEL_WALLPAPER.get().defaultBlockState(),
                Blocks.DARK_OAK_PLANKS.defaultBlockState(), ModBlocks.DIM_BULB.get().defaultBlockState());
        openChance = 0.55; missingChance = 0.12; lightStep = 4; lightChance = 0.55; doorChance = 0.07;
    }

    @Override
    protected BlockState wallAt(int x, int y, int z, long seed, long segment) {
        return y == F + 1 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : wall; // 木牆裙
    }

    @Override
    protected void decorate(Writer w, int x, int z, int ox, int oz, int cx, int cz, long seed) {
        if (ox == 6 && oz == 6 && u(seed, cx, cz, 50) < 0.15) w.set(x, F + 1, z, Blocks.POTTED_DEAD_BUSH.defaultBlockState());
        if (ox == 2 && oz == 6 && u(seed, cx, cz, 51) < 0.1) w.set(x, F + 1, z, Blocks.BOOKSHELF.defaultBlockState());
    }
}
