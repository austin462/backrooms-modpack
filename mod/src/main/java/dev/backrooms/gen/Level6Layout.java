package dev.backrooms.gen;

import net.minecraft.world.level.block.Blocks;

/** Level 6「熄燈之時」：完全的黑暗。低矮、狹小、沒有任何光源。（暫時版本） */
public class Level6Layout extends RoomsLayout {
    public Level6Layout() {
        super("level_6", 6, 3, Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(),
                Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState());
        openChance = 0.7; missingChance = 0.1; lightChance = 0; doorChance = 0.05; chestChance = 0.01;
    }
}
