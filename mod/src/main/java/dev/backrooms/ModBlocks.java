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

    /** 組成層級的牆、地板、天花板：比照強化深板岩——打得壞，但要非常久，而且不掉東西。 */
    private static BlockBehaviour.Properties solid(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(55f, 1200f).noLootTable().sound(sound);
    }

    /** 燈具這類可以拆下來的東西。 */
    private static BlockBehaviour.Properties fixture(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(1.5f, 6f).sound(sound);
    }

    // Level 0
    public static final DeferredBlock<Block> YELLOW_WALLPAPER = BLOCKS.registerSimpleBlock("yellow_wallpaper", solid(MapColor.COLOR_YELLOW, SoundType.WOOL));
    public static final DeferredBlock<Block> DAMP_CARPET = BLOCKS.registerSimpleBlock("damp_carpet", solid(MapColor.TERRACOTTA_YELLOW, SoundType.WOOL));
    public static final DeferredBlock<Block> CEILING_TILE = BLOCKS.registerSimpleBlock("ceiling_tile", solid(MapColor.SAND, SoundType.STONE));
    public static final DeferredBlock<Block> FLUORESCENT_LIGHT = BLOCKS.registerSimpleBlock("fluorescent_light",
            fixture(MapColor.SNOW, SoundType.GLASS).lightLevel(s -> 15));
    public static final DeferredBlock<FlickerLightBlock> FLICKERING_LIGHT = BLOCKS.registerBlock("flickering_light", FlickerLightBlock::new,
            fixture(MapColor.SNOW, SoundType.GLASS).randomTicks().lightLevel(s -> s.getValue(FlickerLightBlock.LIT) ? 13 : 0));
    public static final DeferredBlock<Block> DEAD_LIGHT = BLOCKS.registerSimpleBlock("dead_light", fixture(MapColor.STONE, SoundType.GLASS));
    public static final DeferredBlock<Block> YELLOW_WALLPAPER_RAIL = BLOCKS.registerSimpleBlock("yellow_wallpaper_rail", solid(MapColor.COLOR_YELLOW, SoundType.WOOL));
    public static final DeferredBlock<Block> DOTTED_WALLPAPER = BLOCKS.registerSimpleBlock("dotted_wallpaper", solid(MapColor.COLOR_YELLOW, SoundType.WOOL));
    public static final DeferredBlock<Block> DOTTED_WALLPAPER_RAIL = BLOCKS.registerSimpleBlock("dotted_wallpaper_rail", solid(MapColor.COLOR_YELLOW, SoundType.WOOL));
    public static final DeferredBlock<Block> WALLPAPER_OUTLET = BLOCKS.registerSimpleBlock("wallpaper_outlet", solid(MapColor.COLOR_YELLOW, SoundType.WOOL));
    public static final DeferredBlock<Block> PALE_WALLPAPER = BLOCKS.registerSimpleBlock("pale_wallpaper", solid(MapColor.QUARTZ, SoundType.STONE));
    public static final DeferredBlock<Block> ROUGH_WALLPAPER = BLOCKS.registerSimpleBlock("rough_wallpaper", solid(MapColor.TERRACOTTA_YELLOW, SoundType.STONE));
    public static final DeferredBlock<Block> PEELING_WALLPAPER = BLOCKS.registerSimpleBlock("peeling_wallpaper", solid(MapColor.COLOR_ORANGE, SoundType.WOOL));
    public static final DeferredBlock<Block> RED_WALLPAPER = BLOCKS.registerSimpleBlock("red_wallpaper", solid(MapColor.COLOR_RED, SoundType.WOOL));
    public static final DeferredBlock<Block> MANILA_WALLPAPER = BLOCKS.registerSimpleBlock("manila_wallpaper", solid(MapColor.SAND, SoundType.STONE));
    public static final DeferredBlock<Block> CEILING_VENT = BLOCKS.registerSimpleBlock("ceiling_vent", solid(MapColor.SAND, SoundType.METAL));
    public static final DeferredBlock<Block> DEEP_CARPET = BLOCKS.registerSimpleBlock("deep_carpet", solid(MapColor.TERRACOTTA_BROWN, SoundType.WOOL).speedFactor(0.7f));
    public static final DeferredBlock<Block> STICKY_CARPET = BLOCKS.registerSimpleBlock("sticky_carpet", solid(MapColor.CRIMSON_HYPHAE, SoundType.HONEY_BLOCK).speedFactor(0.55f).jumpFactor(0.8f));
    public static final DeferredBlock<net.minecraft.world.level.block.StairBlock> DAMP_CARPET_STAIRS = BLOCKS.registerBlock("damp_carpet_stairs",
            p -> new net.minecraft.world.level.block.StairBlock(DAMP_CARPET.get().defaultBlockState(), p), solid(MapColor.TERRACOTTA_YELLOW, SoundType.WOOL));
    /** 停電區的積水：到腳踝，走起來會慢，不會流動。 */
    public static final DeferredBlock<dev.backrooms.block.StagnantFluidBlock> STAGNANT_FLUID = BLOCKS.registerBlock("stagnant_fluid",
            dev.backrooms.block.StagnantFluidBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().noOcclusion().noLootTable().strength(0.2f).sound(SoundType.SLIME_BLOCK));
    // Level 2
    public static final DeferredBlock<Block> RUSTY_PIPES = BLOCKS.registerSimpleBlock("rusty_pipes", solid(MapColor.TERRACOTTA_BROWN, SoundType.COPPER));
    public static final DeferredBlock<Block> DIM_BULB = BLOCKS.registerSimpleBlock("dim_bulb",
            fixture(MapColor.COLOR_ORANGE, SoundType.GLASS).lightLevel(s -> 11));
    // Level 37
    public static final DeferredBlock<Block> POOL_TILE = BLOCKS.registerSimpleBlock("pool_tile", solid(MapColor.SNOW, SoundType.STONE));
    public static final DeferredBlock<Block> POOL_LIGHT = BLOCKS.registerSimpleBlock("pool_light",
            fixture(MapColor.SNOW, SoundType.GLASS).lightLevel(s -> 15));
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
    public static final java.util.Map<String, DeferredBlock<ExitDoorBlock>> DOORS_BY_STYLE = new java.util.HashMap<>(java.util.Map.of(
            "metal", EXIT_DOOR, "wooden", WOODEN_DOOR, "white", WHITE_DOOR, "glass", GLASS_DOOR, "elevator", ELEVATOR_DOOR,
            "stairwell", STAIRWELL_DOOR, "dark_wood", DARK_WOOD_DOOR, "vent", VENT_GRATE, "blue", BLUE_DOOR));
    public static final DeferredBlock<ExitDoorBlock> RUSTY_DOOR = door("rusty_door", "rusty", MapColor.TERRACOTTA_ORANGE, SoundType.METAL);
    static { DOORS_BY_STYLE.put("rusty", RUSTY_DOOR); }
    /** 未記錄的層（101 以後）才有：回到上一個做好的層。 */
    public static final DeferredBlock<ExitDoorBlock> RETURN_DOOR = door("return_door", "return", MapColor.COLOR_GREEN, SoundType.METAL);

    public static final DeferredBlock<dev.backrooms.block.ThresholdBlock> THRESHOLD = BLOCKS.registerBlock("threshold",
            dev.backrooms.block.ThresholdBlock::new,
            BlockBehaviour.Properties.of().strength(-1f, 3600000f).noCollission().noOcclusion().noLootTable());

    private static DeferredBlock<ExitDoorBlock> door(String name, String style, MapColor color, SoundType sound) {
        return BLOCKS.registerBlock(name, p -> new ExitDoorBlock(style, p),
                BlockBehaviour.Properties.of().mapColor(color).strength(-1f, 3600000f).noOcclusion().isViewBlocking((s, l, b) -> true).sound(sound));
    }
    /** 主線：研究桌（見 story/Story.java）。 */
    public static final DeferredBlock<dev.backrooms.block.ResearchDeskBlock> RESEARCH_DESK = BLOCKS.registerBlock("research_desk", dev.backrooms.block.ResearchDeskBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f, 6f).noOcclusion().sound(SoundType.WOOD));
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
    public static final DeferredBlock<Block> NEON_PINK = BLOCKS.registerSimpleBlock("neon_pink", fixture(MapColor.COLOR_PINK, SoundType.GLASS).lightLevel(s -> 15));
    public static final DeferredBlock<Block> NEON_CYAN = BLOCKS.registerSimpleBlock("neon_cyan", fixture(MapColor.COLOR_CYAN, SoundType.GLASS).lightLevel(s -> 15));
    public static final DeferredBlock<Block> NEON_GREEN = BLOCKS.registerSimpleBlock("neon_green", fixture(MapColor.COLOR_LIGHT_GREEN, SoundType.GLASS).lightLevel(s -> 15));
    public static final DeferredBlock<Block> NEON_ORANGE = BLOCKS.registerSimpleBlock("neon_orange", fixture(MapColor.COLOR_ORANGE, SoundType.GLASS).lightLevel(s -> 15));

    // 物品（Object）相關的方塊
    /** 躺在地上／掛在牆上的一件物品 */
    public static final DeferredBlock<dev.backrooms.block.LooseItemBlock> LOOSE_ITEM = BLOCKS.registerBlock("loose_item", dev.backrooms.block.LooseItemBlock::new,
            BlockBehaviour.Properties.of().noCollission().noOcclusion().noLootTable().instabreak().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));
    public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, BackroomsMod.MODID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,
            net.minecraft.world.level.block.entity.BlockEntityType<dev.backrooms.block.LooseItemBlock.Entity>> LOOSE_ITEM_ENTITY = BLOCK_ENTITIES.register("loose_item",
            () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(dev.backrooms.block.LooseItemBlock.Entity::new, LOOSE_ITEM.get()).build(null));
    public static final DeferredBlock<dev.backrooms.block.WarpberryBushBlock> WARPBERRY_BUSH = BLOCKS.registerBlock("warpberry_bush", dev.backrooms.block.WarpberryBushBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().noOcclusion().randomTicks().strength(0.3f).sound(SoundType.SWEET_BERRY_BUSH));
    /** Object 50 虛空石：純黑、打不破、站不住 */
    public static final DeferredBlock<Block> VOID_STONE = BLOCKS.registerSimpleBlock("object_50",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(-1f, 3600000f).noLootTable().friction(1.02f).sound(SoundType.GLASS));
    public static final DeferredBlock<Block> SAGE_ORE = BLOCKS.registerSimpleBlock("sage_ore",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3f, 6f).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(s -> 1));
    public static final DeferredBlock<Block> JADE_ORE = BLOCKS.registerSimpleBlock("jade_ore",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(4f, 6f).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(s -> 2));

    /** 不能帶走的物品與設施（設定與模型：tools/props_def.py → backrooms_props.json） */
    public static final java.util.Map<String, DeferredBlock<dev.backrooms.block.PropBlock>> PROPS = new java.util.LinkedHashMap<>();

    private record PropSpec(dev.backrooms.block.PropBlock.Kind kind, float hard) {}

    static {
        var in = ModBlocks.class.getResourceAsStream("/backrooms_props.json");
        java.util.List<PropSpec> specs = in == null ? java.util.List.of() : new com.google.gson.Gson().fromJson(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8),
                new com.google.gson.reflect.TypeToken<java.util.List<PropSpec>>() {}.getType());
        for (PropSpec s : specs)
            PROPS.put(s.kind().id(), BLOCKS.registerBlock(s.kind().id(), p -> new dev.backrooms.block.PropBlock(s.kind(), p),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(s.hard(), s.hard() < 0 ? 3600000f : 3f).noOcclusion()
                            .lightLevel(st -> st.getValue(dev.backrooms.block.PropBlock.USED) ? 0 : s.kind().light()).sound(SoundType.METAL)));
    }

    /** Level 21–50 的方塊（tools/blocks3.py → backrooms_blocks3.json）。 */
    private static final java.util.Map<String, DeferredBlock<? extends Block>> MORE = new java.util.LinkedHashMap<>();

    private record MoreSpec(String id, String kind, int light) {}

    static {
        var in = ModBlocks.class.getResourceAsStream("/backrooms_blocks3.json");
        java.util.List<MoreSpec> specs = in == null ? java.util.List.of() : new com.google.gson.Gson().fromJson(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8),
                new com.google.gson.reflect.TypeToken<java.util.List<MoreSpec>>() {}.getType());
        for (MoreSpec s : specs) {
            var hard = solid(MapColor.STONE, SoundType.STONE).lightLevel(b -> s.light());
            var soft = fixture(MapColor.STONE, SoundType.WOOD).noOcclusion().lightLevel(b -> s.light());
            DeferredBlock<? extends Block> b = switch (s.kind()) {
                case "slip" -> BLOCKS.registerSimpleBlock(s.id(), solid(MapColor.WOOD, SoundType.WOOD).friction(0.985f));
                case "lamp" -> BLOCKS.registerSimpleBlock(s.id(), fixture(MapColor.STONE, SoundType.GLASS).lightLevel(x -> s.light()));
                case "seat" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.SeatBlock::new, soft);
                case "table" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.Shaped.Table::new, soft);
                case "cross" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.Shaped.Cross::new, soft.noCollission());
                case "flat" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.Shaped.Flat::new, soft.noCollission());
                case "low" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.Shaped.Low::new, soft);
                case "wade" -> BLOCKS.registerSimpleBlock(s.id(), soft.noCollission().lightLevel(x -> s.light()));      // 看起來是實心的，其實走得進去
                case "gel" -> BLOCKS.registerBlock(s.id(), net.minecraft.world.level.block.TransparentBlock::new, solid(MapColor.COLOR_LIGHT_GREEN, SoundType.HONEY_BLOCK).noOcclusion());
                case "bounce" -> BLOCKS.registerBlock(s.id(), net.minecraft.world.level.block.SlimeBlock::new, solid(MapColor.COLOR_BLACK, SoundType.WOOL));
                case "wire" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.Shaped.Wire::new, soft.noCollission());
                case "liquid" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.Shaped.Tar::new, solid(MapColor.COLOR_BLACK, SoundType.HONEY_BLOCK).noCollission().noOcclusion());
                case "handlamp" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.Shaped.HandLamp::new,
                        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instabreak().noOcclusion().sound(SoundType.LANTERN).lightLevel(x -> s.light()).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));
                case "shell" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.HomeWallBlock::new,
                        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(-1f, 3600000f).noLootTable().sound(SoundType.STONE).isValidSpawn((a, c, d, e) -> false)
                                .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));
                case "digit" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.Shaped.Digit::new, hard);
                case "arcade" -> BLOCKS.registerBlock(s.id(), dev.backrooms.block.ArcadeBlock::new,
                        fixture(MapColor.STONE, SoundType.METAL).strength(4f, 6f).lightLevel(x -> x.getValue(dev.backrooms.block.ArcadeBlock.LIT) && x.getValue(dev.backrooms.block.ArcadeBlock.UPPER) ? 9 : 0));
                default -> BLOCKS.registerSimpleBlock(s.id(), hard);
            };
            MORE.put(s.id(), b);
        }
    }

    public static net.minecraft.world.level.block.state.BlockState more(String id) {
        var b = MORE.get(id);
        if (b == null) {   // 可以互動的擺設（拉霸機之類）是另外註冊的
            return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(BackroomsMod.id(id))
                    .orElseThrow(() -> new IllegalArgumentException("Unknown block " + id)).defaultBlockState();
        }
        return b.get().defaultBlockState();
    }

    /** 方塊的預設狀態，給生成器用。 */
    public static net.minecraft.world.level.block.state.BlockState st(DeferredBlock<? extends Block> b) {
        return b.get().defaultBlockState();
    }

    private ModBlocks() {}
}
