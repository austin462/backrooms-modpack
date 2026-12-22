package dev.backrooms.client;

import dev.backrooms.BackroomsMod;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;

/** 室內層級沒有天空、沒有雲、沒有地平線：看得比視距更遠的地方，就只有霧的顏色。 */
@EventBusSubscriber(modid = BackroomsMod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class IndoorSky {
    @SubscribeEvent
    public static void register(RegisterDimensionSpecialEffectsEvent event) {
        event.register(BackroomsMod.id("indoor"), new DimensionSpecialEffects(Float.NaN, false, DimensionSpecialEffects.SkyType.NONE, false, false) {
            @Override
            public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) { return color; }

            @Override
            public boolean isFoggyAt(int x, int z) { return false; }
        });
    }

    private IndoorSky() {}
}
