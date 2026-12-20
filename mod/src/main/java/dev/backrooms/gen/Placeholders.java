package dev.backrooms.gen;

import dev.backrooms.ModBlocks;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 佔位層級：還沒有專屬巨構的層，先用設定好材質的「房間網格」或簡單室外地形。
 * 之後做專屬地形時，在 BackroomsChunkGenerator 換成自己的 Layout 即可，連結圖不用改。
 */
public final class Placeholders {
    /** 房間網格的設定。 */
    public record Rooms(int cell, int height, Supplier<BlockState> floor, Supplier<BlockState> wall, Supplier<BlockState> ceiling,
                        Supplier<BlockState> light, double open, double missing, int lightStep, double lightChance, double doorChance) {
        Palette palette() { return new Palette(floor.get(), wall.get(), ceiling.get(), light.get()); }
    }

    public static final Map<String, Rooms> ROOMS = Map.of(
            // Level 12「矩陣」：黑色空間、綠色的光
            "level_12", new Rooms(10, 5, Blocks.BLACK_CONCRETE::defaultBlockState, Blocks.BLACK_CONCRETE::defaultBlockState,
                    Blocks.BLACK_CONCRETE::defaultBlockState, Blocks.VERDANT_FROGLIGHT::defaultBlockState, 0.6, 0.25, 5, 0.7, 0.06),
            // Level 13「溫水煮青蛙」：舒適、無盡的公寓
            "level_13", new Rooms(7, 4, Blocks.OAK_PLANKS::defaultBlockState, Blocks.SMOOTH_SANDSTONE::defaultBlockState,
                    Blocks.WHITE_CONCRETE::defaultBlockState, () -> ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState(), 0.75, 0.1, 3, 0.8, 0.06),
            // Level 15「未來走廊」：純白的科幻走廊
            "level_15", new Rooms(12, 6, Blocks.SMOOTH_QUARTZ::defaultBlockState, Blocks.WHITE_CONCRETE::defaultBlockState,
                    Blocks.QUARTZ_BLOCK::defaultBlockState, Blocks.SEA_LANTERN::defaultBlockState, 0.5, 0.1, 4, 0.9, 0.04),
            // Level 17「平面 #17」：海軍艦艇的走廊與隔間
            "level_17", new Rooms(8, 4, Blocks.GRAY_CONCRETE::defaultBlockState, Blocks.POLISHED_ANDESITE::defaultBlockState,
                    Blocks.IRON_BLOCK::defaultBlockState, () -> ModBlocks.DIM_BULB.get().defaultBlockState(), 0.65, 0.05, 4, 0.6, 0.03),
            // Level 18「回憶」：童年時的房子
            "level_18", new Rooms(9, 4, Blocks.OAK_PLANKS::defaultBlockState, Blocks.BIRCH_PLANKS::defaultBlockState,
                    Blocks.STRIPPED_BIRCH_LOG::defaultBlockState, Blocks.GLOWSTONE::defaultBlockState, 0.7, 0.15, 3, 0.6, 0.05),
            // Level 19「閣樓」：骯髒低矮的閣樓，橙色的光
            "level_19", new Rooms(7, 3, Blocks.SPRUCE_PLANKS::defaultBlockState, Blocks.SPRUCE_PLANKS::defaultBlockState,
                    Blocks.DARK_OAK_PLANKS::defaultBlockState, Blocks.SHROOMLIGHT::defaultBlockState, 0.65, 0.2, 7, 0.4, 0.015),
            // Level 20「玻瑞阿斯的建築」：等待廳與霓虹區
            "level_20", new Rooms(12, 6, Blocks.BLACK_CONCRETE::defaultBlockState, Blocks.PURPLE_CONCRETE::defaultBlockState,
                    Blocks.BLACK_CONCRETE::defaultBlockState, Blocks.PEARLESCENT_FROGLIGHT::defaultBlockState, 0.6, 0.2, 4, 0.8, 0.06));

    public static Layout rooms(String id) {
        Rooms r = ROOMS.get(id);
        return new RoomsLayout(id, r.cell(), r.height(), r.floor().get(), r.wall().get(), r.ceiling().get(), r.light().get()) {
            {
                openChance = r.open(); missingChance = r.missing(); lightStep = r.lightStep();
                lightChance = r.lightChance(); doorChance = r.doorChance();
            }
        };
    }

    public static Palette palette(String id) {
        Rooms r = ROOMS.get(id);
        if (r != null) return r.palette();
        return switch (id) {
            case "level_14" -> new Palette(Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.DARK_OAK_LOG.defaultBlockState(),
                    Blocks.DARK_OAK_LEAVES.defaultBlockState(), Blocks.OCHRE_FROGLIGHT.defaultBlockState());
            case "level_16" -> new Palette(Blocks.SAND.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(),
                    Blocks.PACKED_ICE.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState());
            default -> null;
        };
    }

    private Placeholders() {}
}
