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

    static {
        ModBlocks.BLOCKS.getEntries().forEach(b -> { if (b != ModBlocks.FLASHLIGHT_BEAM) ITEMS.registerSimpleBlockItem(b); });
    }

    /** 後室 Wiki 的物品：Object N → backrooms:object_N */
    public static final java.util.Map<Integer, DeferredItem<dev.backrooms.item.ObjectItem>> OBJECTS = new java.util.LinkedHashMap<>();

    static {
        dev.backrooms.item.ObjectDef.ALL.values().forEach(d -> OBJECTS.put(d.n(), ITEMS.registerItem("object_" + d.n(), props -> {
            props.stacksTo(d.stack()).rarity(switch (d.rarity()) {
                case "u" -> net.minecraft.world.item.Rarity.UNCOMMON;
                case "r" -> net.minecraft.world.item.Rarity.RARE;
                case "e" -> net.minecraft.world.item.Rarity.EPIC;
                default -> net.minecraft.world.item.Rarity.COMMON;
            });
            if (d.weapon() > 0) props.attributes(net.minecraft.world.item.SwordItem.createAttributes(
                    net.minecraft.world.item.Tiers.IRON, Math.round(d.weapon()) - 3, -2.4f));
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
