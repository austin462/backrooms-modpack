package dev.backrooms.gen;

import dev.backrooms.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 每一層的基本材質，用來做平滑閾界的漸變（越走越像目標層）。 */
public record Palette(BlockState floor, BlockState wall, BlockState ceiling, BlockState light) {
    private static Palette p(BlockState f, BlockState w, BlockState c, BlockState l) { return new Palette(f, w, c, l); }

    private static BlockState m(net.neoforged.neoforge.registries.DeferredBlock<? extends net.minecraft.world.level.block.Block> b) { return b.get().defaultBlockState(); }

    public static Palette of(String id) {
        Palette ph = Placeholders.palette(id);
        if (ph != null) return ph;
        var placeholder = dev.backrooms.Levels.PLACEHOLDERS.get(id);
        if (placeholder != null) return PlaceholderLayout.palette(placeholder.kind(), placeholder.variant());
        return switch (id) {
            case "level_1" -> p(m(ModBlocks.CONCRETE_FLOOR), m(ModBlocks.WAREHOUSE_CONCRETE), m(ModBlocks.WAREHOUSE_CONCRETE), m(ModBlocks.FLUORESCENT_LIGHT));
            case "level_2" -> p(m(ModBlocks.METAL_GRATING), m(ModBlocks.INDUSTRIAL_PANEL), m(ModBlocks.RUSTY_PIPES), m(ModBlocks.DIM_BULB));
            case "level_3" -> p(m(ModBlocks.CONCRETE_FLOOR), m(ModBlocks.GRIMY_BRICK), m(ModBlocks.RUSTY_PIPES), m(ModBlocks.DIM_BULB));
            case "level_4" -> p(m(ModBlocks.OFFICE_CARPET), m(ModBlocks.DRYWALL), m(ModBlocks.CEILING_TILE), m(ModBlocks.FLUORESCENT_LIGHT));
            case "level_5" -> p(m(ModBlocks.HOTEL_CARPET), m(ModBlocks.HOTEL_WALLPAPER), m(ModBlocks.HOTEL_WAINSCOT), m(ModBlocks.DIM_BULB));
            case "level_6" -> p(m(ModBlocks.BLACK_PLASTER), m(ModBlocks.BLACK_PLASTER), m(ModBlocks.BLACK_PLASTER), m(ModBlocks.BLACK_PLASTER));
            case "level_7" -> p(m(ModBlocks.WET_CONCRETE), m(ModBlocks.WET_CONCRETE), m(ModBlocks.WET_CONCRETE), Blocks.SEA_LANTERN.defaultBlockState());
            case "level_8" -> p(Blocks.TUFF.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState(),
                    Blocks.STONE.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState());
            case "level_9" -> p(m(ModBlocks.ASPHALT), m(ModBlocks.VINYL_SIDING), Blocks.DARK_OAK_PLANKS.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState());
            case "level_10" -> p(Blocks.HAY_BLOCK.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(),
                    Blocks.HAY_BLOCK.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState());
            case "level_11" -> p(m(ModBlocks.SIDEWALK), m(ModBlocks.CURTAIN_WALL), m(ModBlocks.WAREHOUSE_CONCRETE), Blocks.SEA_LANTERN.defaultBlockState());
            case "level_12" -> p(m(ModBlocks.VOID_WHITE), m(ModBlocks.VOID_WHITE), m(ModBlocks.VOID_WHITE), m(ModBlocks.VOID_WHITE));
            case "level_13" -> p(m(ModBlocks.HALLWAY_CARPET), m(ModBlocks.APARTMENT_WALLPAPER), m(ModBlocks.DRYWALL), m(ModBlocks.FLUORESCENT_LIGHT));
            case "level_15" -> p(m(ModBlocks.LAB_FLOOR), m(ModBlocks.LAB_PANEL), m(ModBlocks.LAB_PANEL), Blocks.SEA_LANTERN.defaultBlockState());
            case "level_17" -> p(m(ModBlocks.DECK_PLATE), m(ModBlocks.BULKHEAD_STEEL), m(ModBlocks.BULKHEAD_STEEL), m(ModBlocks.DIM_BULB));
            case "level_18" -> p(m(ModBlocks.FOAM_MAT), m(ModBlocks.NURSERY_WALLPAPER), m(ModBlocks.CEILING_TILE), m(ModBlocks.FLUORESCENT_LIGHT));
            case "level_19" -> p(m(ModBlocks.ATTIC_PLANKS), m(ModBlocks.ATTIC_PLANKS), m(ModBlocks.INSULATION), Blocks.SHROOMLIGHT.defaultBlockState());
            case "level_20" -> p(m(ModBlocks.WAITING_CARPET), m(ModBlocks.DRYWALL), m(ModBlocks.CEILING_TILE), m(ModBlocks.FLUORESCENT_LIGHT));
            case "level_37" -> p(ModBlocks.POOL_TILE.get().defaultBlockState(), ModBlocks.POOL_TILE.get().defaultBlockState(),
                    ModBlocks.POOL_TILE.get().defaultBlockState(), ModBlocks.POOL_LIGHT.get().defaultBlockState());
            default -> p(ModBlocks.DAMP_CARPET.get().defaultBlockState(), ModBlocks.YELLOW_WALLPAPER.get().defaultBlockState(),
                    ModBlocks.CEILING_TILE.get().defaultBlockState(), ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
        };
    }
}
