package dev.backrooms;

import dev.backrooms.item.AlmondWaterItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BackroomsMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BackroomsMod.MODID);

    public static final DeferredItem<AlmondWaterItem> ALMOND_WATER = ITEMS.registerItem("almond_water", AlmondWaterItem::new,
            new Item.Properties().stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).alwaysEdible().build()));

    /** 手電筒：直線光源，耐久就是電量（秒）。電池充電。 */
    public static final DeferredItem<dev.backrooms.item.FlashlightItem> FLASHLIGHT = ITEMS.registerItem("flashlight",
            dev.backrooms.item.FlashlightItem::new, new Item.Properties().stacksTo(1).durability(dev.backrooms.item.FlashlightItem.CAPACITY));
    public static final DeferredItem<Item> BATTERY = ITEMS.registerSimpleItem("battery", new Item.Properties().stacksTo(16));

    /** 回家（見 Home.java）。 */
    public static final DeferredItem<dev.backrooms.item.FieldLogItem> FIELD_LOG = ITEMS.registerItem("field_log", dev.backrooms.item.FieldLogItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.backrooms.item.HomeKeyItem> HOME_KEY = ITEMS.registerItem("home_key", dev.backrooms.item.HomeKeyItem::new, new Item.Properties().stacksTo(1));

    /** 主線的裝置與紙頁（story/DeviceItem.java）。耐久＝電量。 */
    public static final DeferredItem<dev.backrooms.story.DeviceItem> LOCATOR = device("locator", dev.backrooms.story.DeviceItem.Kind.LOCATOR, 40);
    public static final DeferredItem<dev.backrooms.story.DeviceItem> FLASH_UNIT = device("flash_unit", dev.backrooms.story.DeviceItem.Kind.FLASH, 8);
    public static final DeferredItem<dev.backrooms.story.DeviceItem> REALITY_ANCHOR = device("reality_anchor", dev.backrooms.story.DeviceItem.Kind.ANCHOR, 3);
    public static final DeferredItem<dev.backrooms.story.DeviceItem> DOOR_FRAME = device("door_frame", dev.backrooms.story.DeviceItem.Kind.FRAME, 0);
    public static final DeferredItem<Item> TORN_PAGE = ITEMS.registerItem("torn_page", dev.backrooms.story.DeviceItem.Page::new, new Item.Properties().stacksTo(1));

    private static DeferredItem<dev.backrooms.story.DeviceItem> device(String id, dev.backrooms.story.DeviceItem.Kind k, int charges) {
        return ITEMS.registerItem(id, p -> new dev.backrooms.story.DeviceItem(k, charges > 0 ? p.durability(charges) : p.stacksTo(1)));
    }

    static {
        ModBlocks.BLOCKS.getEntries().forEach(b -> { if (b != ModBlocks.FLASHLIGHT_BEAM && b != ModBlocks.LOOSE_ITEM && b != ModBlocks.WARPBERRY_BUSH) ITEMS.registerSimpleBlockItem(b); });
    }

    /** 後室 Wiki 的物品（object_N）與相關材料；設定見 backrooms_objects.json */
    public static final java.util.Map<String, DeferredItem<Item>> OBJECTS = new java.util.LinkedHashMap<>();

    static {
        dev.backrooms.item.ObjectDef.ALL.values().forEach(d -> OBJECTS.put(d.id(), ITEMS.registerItem(d.id(), props -> {
            props.stacksTo(d.stack()).rarity(switch (d.rarity()) {
                case "u" -> net.minecraft.world.item.Rarity.UNCOMMON;
                case "r" -> net.minecraft.world.item.Rarity.RARE;
                case "e" -> net.minecraft.world.item.Rarity.EPIC;
                default -> net.minecraft.world.item.Rarity.COMMON;
            });
            if (d.dur() > 0) props.durability(d.dur());
            if (d.id().equals("object_57")) return new dev.backrooms.item.CrimsonMapItem(props);
            return new dev.backrooms.item.ObjectItem(d, props);
        })));
    }

    /** 實體的生怪蛋 */
    static {
        for (dev.backrooms.entity.EntityDef d : dev.backrooms.entity.EntityDef.ALL)
            ITEMS.registerItem("e_" + d.n() + "_spawn_egg", props -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.MOBS.get(d.n()), 0xFF000000 | d.c1(), 0xFF000000 | d.c2(), props));
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.backrooms"))
            .icon(() -> new ItemStack(ModBlocks.YELLOW_WALLPAPER.get()))
            .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
            .build());

    private ModItems() {}
}
