package dev.backrooms;

import dev.backrooms.block.ExitDoorBlock;
import dev.backrooms.block.FlickerLightBlock;
import dev.backrooms.block.NoclipBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BackroomsMod.MODID);

    private static BlockBehaviour.Properties solid(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(1.5f, 6f).sound(sound);
    }

    // Level 0
    public static final DeferredBlock<Block> YELLOW_WALLPAPER = BLOCKS.registerSimpleBlock("yellow_wallpaper", solid(MapColor.COLOR_YELLOW, SoundType.WOOL));
    public static final DeferredBlock<Block> DAMP_CARPET = BLOCKS.registerSimpleBlock("damp_carpet", solid(MapColor.TERRACOTTA_YELLOW, SoundType.WOOL));
    public static final DeferredBlock<Block> CEILING_TILE = BLOCKS.registerSimpleBlock("ceiling_tile", solid(MapColor.SAND, SoundType.STONE));
    public static final DeferredBlock<Block> FLUORESCENT_LIGHT = BLOCKS.registerSimpleBlock("fluorescent_light",
            solid(MapColor.SNOW, SoundType.GLASS).lightLevel(s -> 15));
    public static final DeferredBlock<FlickerLightBlock> FLICKERING_LIGHT = BLOCKS.registerBlock("flickering_light", FlickerLightBlock::new,
            solid(MapColor.SNOW, SoundType.GLASS).randomTicks().lightLevel(s -> s.getValue(FlickerLightBlock.LIT) ? 13 : 0));
    // Level 2
    public static final DeferredBlock<Block> RUSTY_PIPES = BLOCKS.registerSimpleBlock("rusty_pipes", solid(MapColor.TERRACOTTA_BROWN, SoundType.COPPER));
    public static final DeferredBlock<Block> DIM_BULB = BLOCKS.registerSimpleBlock("dim_bulb",
            solid(MapColor.COLOR_ORANGE, SoundType.GLASS).lightLevel(s -> 11));
    // Level 37
    public static final DeferredBlock<Block> POOL_TILE = BLOCKS.registerSimpleBlock("pool_tile", solid(MapColor.SNOW, SoundType.STONE));
    public static final DeferredBlock<Block> POOL_LIGHT = BLOCKS.registerSimpleBlock("pool_light",
            solid(MapColor.SNOW, SoundType.GLASS).lightLevel(s -> 15));
    // Level 4 / 5
    public static final DeferredBlock<Block> OFFICE_CARPET = BLOCKS.registerSimpleBlock("office_carpet", solid(MapColor.COLOR_GRAY, SoundType.WOOL));
    public static final DeferredBlock<Block> HOTEL_WALLPAPER = BLOCKS.registerSimpleBlock("hotel_wallpaper", solid(MapColor.COLOR_RED, SoundType.WOOL));
    public static final DeferredBlock<Block> HOTEL_CARPET = BLOCKS.registerSimpleBlock("hotel_carpet", solid(MapColor.CRIMSON_NYLIUM, SoundType.WOOL));
    // Special
    public static final DeferredBlock<NoclipBlock> NOCLIP_BLOCK = BLOCKS.registerBlock("noclip_block", NoclipBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(-1f, 3600000f)
                    .noCollission().noLootTable().lightLevel(s -> 4).sound(SoundType.AMETHYST));
    /** 手電筒照到的地方的暫時光源（沒有物品形式）。 */
    public static final DeferredBlock<dev.backrooms.block.FlashlightBeamBlock> FLASHLIGHT_BEAM = BLOCKS.registerBlock("flashlight_beam",
            dev.backrooms.block.FlashlightBeamBlock::new,
            BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().instabreak().noOcclusion()
                    .lightLevel(s -> s.getValue(dev.backrooms.block.FlashlightBeamBlock.LEVEL))
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));
    // 門：樣式決定目的地（見 data/backrooms/backrooms_levels/*.json）
    public static final DeferredBlock<ExitDoorBlock> EXIT_DOOR = door("exit_door", "metal", MapColor.COLOR_GRAY, SoundType.METAL);
    public static final DeferredBlock<ExitDoorBlock> WOODEN_DOOR = door("wooden_door", "wooden", MapColor.WOOD, SoundType.WOOD);
    public static final DeferredBlock<ExitDoorBlock> WHITE_DOOR = door("white_door", "white", MapColor.SNOW, SoundType.WOOD);
    public static final DeferredBlock<ExitDoorBlock> GLASS_DOOR = door("glass_door", "glass", MapColor.COLOR_LIGHT_BLUE, SoundType.GLASS);
    public static final DeferredBlock<ExitDoorBlock> ELEVATOR_DOOR = door("elevator_door", "elevator", MapColor.METAL, SoundType.METAL);
    public static final DeferredBlock<ExitDoorBlock> STAIRWELL_DOOR = door("stairwell_door", "stairwell", MapColor.COLOR_RED, SoundType.METAL);
    public static final DeferredBlock<ExitDoorBlock> DARK_WOOD_DOOR = door("dark_wood_door", "dark_wood", MapColor.COLOR_BROWN, SoundType.WOOD);
    public static final DeferredBlock<ExitDoorBlock> VENT_GRATE = door("vent_grate", "vent", MapColor.METAL, SoundType.METAL);
    public static final DeferredBlock<ExitDoorBlock> BLUE_DOOR = door("blue_door", "blue", MapColor.COLOR_BLUE, SoundType.WOOD);
    public static final java.util.Map<String, DeferredBlock<ExitDoorBlock>> DOORS_BY_STYLE = java.util.Map.of(
            "metal", EXIT_DOOR, "wooden", WOODEN_DOOR, "white", WHITE_DOOR, "glass", GLASS_DOOR, "elevator", ELEVATOR_DOOR,
            "stairwell", STAIRWELL_DOOR, "dark_wood", DARK_WOOD_DOOR, "vent", VENT_GRATE, "blue", BLUE_DOOR);

    public static final DeferredBlock<dev.backrooms.block.ThresholdBlock> THRESHOLD = BLOCKS.registerBlock("threshold",
            dev.backrooms.block.ThresholdBlock::new,
            BlockBehaviour.Properties.of().strength(-1f, 3600000f).noCollission().noOcclusion().noLootTable());

    private static DeferredBlock<ExitDoorBlock> door(String name, String style, MapColor color, SoundType sound) {
        return BLOCKS.registerBlock(name, p -> new ExitDoorBlock(style, p),
                BlockBehaviour.Properties.of().mapColor(color).strength(-1f, 3600000f).sound(sound));
    }
    public static final DeferredBlock<Block> EXIT_SIGN = BLOCKS.registerSimpleBlock("exit_sign",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(-1f, 3600000f).sound(SoundType.GLASS).lightLevel(s -> 10));

    // 第二批：各層級的牆／地／天花板（由 tools/blocks2.json 產生）
    public static final DeferredBlock<Block> DRYWALL = BLOCKS.registerSimpleBlock("drywall", solid(MapColor.SNOW, SoundType.STONE));
    public static final DeferredBlock<Block> STAINED_DRYWALL = BLOCKS.registerSimpleBlock("stained_drywall", solid(MapColor.SAND, SoundType.STONE));
    public static final DeferredBlock<Block> WAREHOUSE_CONCRETE = BLOCKS.registerSimpleBlock("warehouse_concrete", solid(MapColor.STONE, SoundType.STONE));
    public static final DeferredBlock<Block> CONCRETE_FLOOR = BLOCKS.registerSimpleBlock("concrete_floor", solid(MapColor.STONE, SoundType.STONE));
    public static final DeferredBlock<Block> HAZARD_STRIPE = BLOCKS.registerSimpleBlock("hazard_stripe", solid(MapColor.COLOR_YELLOW, SoundType.STONE));
    public static final DeferredBlock<Block> INDUSTRIAL_PANEL = BLOCKS.registerSimpleBlock("industrial_panel", solid(MapColor.COLOR_GRAY, SoundType.METAL));
    public static final DeferredBlock<Block> METAL_GRATING = BLOCKS.registerSimpleBlock("metal_grating", solid(MapColor.METAL, SoundType.METAL));
    public static final DeferredBlock<Block> GRIMY_BRICK = BLOCKS.registerSimpleBlock("grimy_brick", solid(MapColor.TERRACOTTA_BROWN, SoundType.STONE));
    public static final DeferredBlock<Block> BREAKER_PANEL = BLOCKS.registerSimpleBlock("breaker_panel", solid(MapColor.COLOR_LIGHT_GRAY, SoundType.METAL));
    public static final DeferredBlock<Block> HOTEL_WAINSCOT = BLOCKS.registerSimpleBlock("hotel_wainscot", solid(MapColor.COLOR_BROWN, SoundType.WOOD));
    public static final DeferredBlock<Block> BLACK_PLASTER = BLOCKS.registerSimpleBlock("black_plaster", solid(MapColor.COLOR_BLACK, SoundType.STONE));
    public static final DeferredBlock<Block> WET_CONCRETE = BLOCKS.registerSimpleBlock("wet_concrete", solid(MapColor.WATER, SoundType.STONE));
    public static final DeferredBlock<Block> VINYL_SIDING = BLOCKS.registerSimpleBlock("vinyl_siding", solid(MapColor.QUARTZ, SoundType.WOOD));
    public static final DeferredBlock<Block> ASPHALT = BLOCKS.registerSimpleBlock("asphalt", solid(MapColor.COLOR_BLACK, SoundType.STONE));
    public static final DeferredBlock<Block> SIDEWALK = BLOCKS.registerSimpleBlock("sidewalk", solid(MapColor.STONE, SoundType.STONE));
    public static final DeferredBlock<Block> CURTAIN_WALL = BLOCKS.registerSimpleBlock("curtain_wall", solid(MapColor.COLOR_LIGHT_BLUE, SoundType.GLASS));
    public static final DeferredBlock<Block> VOID_WHITE = BLOCKS.registerSimpleBlock("void_white", solid(MapColor.SNOW, SoundType.STONE));
    public static final DeferredBlock<Block> APARTMENT_WALLPAPER = BLOCKS.registerSimpleBlock("apartment_wallpaper", solid(MapColor.SAND, SoundType.WOOL));
    public static final DeferredBlock<Block> HALLWAY_CARPET = BLOCKS.registerSimpleBlock("hallway_carpet", solid(MapColor.COLOR_RED, SoundType.WOOL));
    public static final DeferredBlock<Block> LINOLEUM = BLOCKS.registerSimpleBlock("linoleum", solid(MapColor.QUARTZ, SoundType.STONE));
    public static final DeferredBlock<Block> LAB_PANEL = BLOCKS.registerSimpleBlock("lab_panel", solid(MapColor.SNOW, SoundType.METAL));
    public static final DeferredBlock<Block> LAB_FLOOR = BLOCKS.registerSimpleBlock("lab_floor", solid(MapColor.QUARTZ, SoundType.STONE));
    public static final DeferredBlock<Block> BULKHEAD_STEEL = BLOCKS.registerSimpleBlock("bulkhead_steel", solid(MapColor.COLOR_GRAY, SoundType.METAL));
    public static final DeferredBlock<Block> DECK_PLATE = BLOCKS.registerSimpleBlock("deck_plate", solid(MapColor.METAL, SoundType.METAL));
    public static final DeferredBlock<Block> FOAM_MAT = BLOCKS.registerSimpleBlock("foam_mat", solid(MapColor.COLOR_RED, SoundType.WOOL));
    public static final DeferredBlock<Block> NURSERY_WALLPAPER = BLOCKS.registerSimpleBlock("nursery_wallpaper", solid(MapColor.COLOR_PINK, SoundType.WOOL));
    public static final DeferredBlock<Block> ATTIC_PLANKS = BLOCKS.registerSimpleBlock("attic_planks", solid(MapColor.WOOD, SoundType.WOOD));
    public static final DeferredBlock<Block> INSULATION = BLOCKS.registerSimpleBlock("insulation", solid(MapColor.COLOR_PINK, SoundType.WOOL));
    public static final DeferredBlock<Block> WAITING_TILE = BLOCKS.registerSimpleBlock("waiting_tile", solid(MapColor.QUARTZ, SoundType.STONE));
    public static final DeferredBlock<Block> WAITING_CARPET = BLOCKS.registerSimpleBlock("waiting_carpet", solid(MapColor.COLOR_BROWN, SoundType.WOOL));
    public static final DeferredBlock<Block> NEON_PINK = BLOCKS.registerSimpleBlock("neon_pink", solid(MapColor.COLOR_PINK, SoundType.GLASS).lightLevel(s -> 15));
    public static final DeferredBlock<Block> NEON_CYAN = BLOCKS.registerSimpleBlock("neon_cyan", solid(MapColor.COLOR_CYAN, SoundType.GLASS).lightLevel(s -> 15));
    public static final DeferredBlock<Block> NEON_GREEN = BLOCKS.registerSimpleBlock("neon_green", solid(MapColor.COLOR_LIGHT_GREEN, SoundType.GLASS).lightLevel(s -> 15));
    public static final DeferredBlock<Block> NEON_ORANGE = BLOCKS.registerSimpleBlock("neon_orange", solid(MapColor.COLOR_ORANGE, SoundType.GLASS).lightLevel(s -> 15));

    /** 方塊的預設狀態，給生成器用。 */
    public static net.minecraft.world.level.block.state.BlockState st(DeferredBlock<? extends Block> b) {
        return b.get().defaultBlockState();
    }

    private ModBlocks() {}
}
