package dev.backrooms.gen;

import dev.backrooms.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 每一層的基本材質，用來做平滑閾界的漸變（越走越像目標層）。 */
public record Palette(BlockState floor, BlockState wall, BlockState ceiling, BlockState light) {
    private static Palette p(BlockState f, BlockState w, BlockState c, BlockState l) { return new Palette(f, w, c, l); }

    public static Palette of(String id) {
        Palette ph = Placeholders.palette(id);
        if (ph != null) return ph;
        return switch (id) {
            case "level_1" -> p(Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.GRAY_CONCRETE.defaultBlockState(),
                    Blocks.GRAY_CONCRETE.defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
            case "level_2" -> p(Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                    ModBlocks.RUSTY_PIPES.get().defaultBlockState(), ModBlocks.DIM_BULB.get().defaultBlockState());
            case "level_3" -> p(Blocks.STONE_BRICKS.defaultBlockState(), Blocks.BRICKS.defaultBlockState(),
                    ModBlocks.RUSTY_PIPES.get().defaultBlockState(), ModBlocks.DIM_BULB.get().defaultBlockState());
            case "level_4" -> p(ModBlocks.OFFICE_CARPET.get().defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(),
                    ModBlocks.CEILING_TILE.get().defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
            case "level_5" -> p(ModBlocks.HOTEL_CARPET.get().defaultBlockState(), ModBlocks.HOTEL_WALLPAPER.get().defaultBlockState(),
                    Blocks.DARK_OAK_PLANKS.defaultBlockState(), ModBlocks.DIM_BULB.get().defaultBlockState());
            case "level_6" -> p(Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(),
                    Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState());
            case "level_7" -> p(Blocks.PRISMARINE_BRICKS.defaultBlockState(), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(),
                    Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState());
            case "level_8" -> p(Blocks.TUFF.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState(),
                    Blocks.STONE.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState());
            case "level_9" -> p(Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.SPRUCE_PLANKS.defaultBlockState(),
                    Blocks.DARK_OAK_PLANKS.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState());
            case "level_10" -> p(Blocks.HAY_BLOCK.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(),
                    Blocks.HAY_BLOCK.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState());
            case "level_11" -> p(Blocks.GRAY_CONCRETE.defaultBlockState(), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(),
                    Blocks.GLASS.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState());
            case "level_37" -> p(ModBlocks.POOL_TILE.get().defaultBlockState(), ModBlocks.POOL_TILE.get().defaultBlockState(),
                    ModBlocks.POOL_TILE.get().defaultBlockState(), ModBlocks.POOL_LIGHT.get().defaultBlockState());
            default -> p(ModBlocks.DAMP_CARPET.get().defaultBlockState(), ModBlocks.YELLOW_WALLPAPER.get().defaultBlockState(),
                    ModBlocks.CEILING_TILE.get().defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
        };
    }
}
