package dev.backrooms.gen;

import dev.backrooms.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 每一層的基本材質，用來做平滑閾界的漸變。 */
public record Palette(BlockState floor, BlockState wall, BlockState ceiling, BlockState light) {
    public static Palette of(String id) {
        return switch (id) {
            case "level_1" -> new Palette(Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.GRAY_CONCRETE.defaultBlockState(),
                    Blocks.GRAY_CONCRETE.defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
            case "level_2" -> new Palette(Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                    ModBlocks.RUSTY_PIPES.get().defaultBlockState(), ModBlocks.DIM_BULB.get().defaultBlockState());
            case "level_37" -> new Palette(ModBlocks.POOL_TILE.get().defaultBlockState(), ModBlocks.POOL_TILE.get().defaultBlockState(),
                    ModBlocks.POOL_TILE.get().defaultBlockState(), ModBlocks.POOL_LIGHT.get().defaultBlockState());
            default -> new Palette(ModBlocks.DAMP_CARPET.get().defaultBlockState(), ModBlocks.YELLOW_WALLPAPER.get().defaultBlockState(),
                    ModBlocks.CEILING_TILE.get().defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
        };
    }
}
