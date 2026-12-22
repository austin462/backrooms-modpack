package dev.backrooms.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.backrooms.BackroomsMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** 放大鏡：按住 C 拉近視野，滾輪調整倍率。 */
@EventBusSubscriber(modid = BackroomsMod.MODID, value = Dist.CLIENT)
public final class Zoom {
    static final KeyMapping KEY = new KeyMapping("key.backrooms.zoom", InputConstants.KEY_C, "key.categories.backrooms");
    private static final double DEFAULT = 4;
    private static double wanted = DEFAULT, scrolled = DEFAULT, current = 1, progress, from = 1;
    private static boolean wasHeld;
    private static long last;

    private static boolean held() {
        var mc = Minecraft.getInstance();
        return mc.player != null && mc.screen == null && KEY.isDown();
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov()) return; // 手持物品的視角不變
        boolean held = held();
        long now = net.minecraft.Util.getMillis();
        float dt = Math.min((now - last) / 1000f, 0.1f);
        last = now;
        // 和 Zoomify 預設一樣：拉近 1 秒、放開 0.5 秒，指數緩出；滾輪另外平滑
        progress = Mth.clamp(progress + (held ? dt / 1.0 : -dt / 0.5), 0, 1);
        if (progress == 0) { wanted = DEFAULT; scrolled = DEFAULT; }
        scrolled += (wanted - scrolled) * (1 - Math.exp(-dt * 12));
        double ease = held ? 1 - Math.pow(2, -10 * progress) : Math.pow(2, 10 * (progress - 1));
        if (progress == 0) ease = 0;
        if (held != wasHeld) { from = current; wasHeld = held; progress = held ? 0 : 1; ease = held ? 0 : 1; }
        current = held ? from + (scrolled - from) * ease : 1 + (from - 1) * ease;
        if (current < 1.005) current = 1;
        if (current != 1) event.setFOV(event.getFOV() / current);
    }

    @SubscribeEvent
    public static void turn(CalculatePlayerTurnEvent event) {
        // 靈敏度的公式是 (s*0.6+0.2)^3，反推出「慢 current 倍」的 s
        if (current > 1) event.setMouseSensitivity(((event.getMouseSensitivity() * 0.6 + 0.2) / Math.cbrt(current) - 0.2) / 0.6);
    }

    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        if (!held() || event.getScrollDeltaY() == 0) return;
        wanted = Mth.clamp(wanted * (event.getScrollDeltaY() > 0 ? 1.25 : 0.8), 1.5, 20);
        event.setCanceled(true);
    }

    @EventBusSubscriber(modid = BackroomsMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Keys {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent event) { event.register(KEY); }
    }

    private Zoom() {}
}
