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
    }

    @SubscribeEvent
    public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(dev.backrooms.ModItems.FLASHLIGHT.get(),
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BackroomsMod.MODID, "on"),
                (stack, level, entity, seed) -> dev.backrooms.item.FlashlightItem.isOn(stack) ? 1f : 0f));
    }

    private ClientModEvents() {}
}
