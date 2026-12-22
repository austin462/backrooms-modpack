package dev.backrooms.client;

import dev.backrooms.BackroomsMod;
import dev.backrooms.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = BackroomsMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.OBJECT_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.COMPANION.get(), CompanionRenderer::new);
        event.registerBlockEntityRenderer(dev.backrooms.ModBlocks.LOOSE_ITEM_ENTITY.get(), LooseItemRenderer::new);
        for (dev.backrooms.entity.EntityDef d : dev.backrooms.entity.EntityDef.ALL)
            event.registerEntityRenderer(ModEntities.MOBS.get(d.n()).get(), ctx -> new BackroomsEntityRenderer(ctx, d));
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (String arch : ArchModel.ARCH.keySet())
            event.registerLayerDefinition(BackroomsEntityRenderer.layer(arch), () -> ArchModel.layer(arch));
    }

    @SubscribeEvent
    public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(dev.backrooms.ModItems.FLASHLIGHT.get(),
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BackroomsMod.MODID, "on"),
                (stack, level, entity, seed) -> dev.backrooms.item.FlashlightItem.isOn(stack) ? 1f : 0f));
        event.enqueueWork(ObjectClient::models);
    }

    private ClientModEvents() {}
}
