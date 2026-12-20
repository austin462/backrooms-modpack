package dev.backrooms.client;

import dev.backrooms.BackroomsMod;
import dev.backrooms.Levels;
import dev.backrooms.net.ClientSanity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = BackroomsMod.MODID, value = Dist.CLIENT)
public final class ClientEvents {

    private static int pushTicks;

    /** 在現實中持續推著牆走：每推滿一秒告訴伺服器一次（切出的機率由伺服器決定）。 */
    @SubscribeEvent
    public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || mc.level == null || mc.level.dimension() != net.minecraft.world.level.Level.OVERWORLD || p.isSpectator()) { pushTicks = 0; return; }
        boolean pushing = p.horizontalCollision && (p.input.forwardImpulse != 0 || p.input.leftImpulse != 0);
        if (!pushing) { pushTicks = 0; return; }
        if (++pushTicks % 20 == 0)
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(dev.backrooms.net.WallPushPayload.INSTANCE);
    }

    private static Levels.Info current() {
        var level = Minecraft.getInstance().level;
        return level == null ? null : Levels.of(level.dimension());
    }

    /** 每一層有自己的霧；理智越低，霧越近。 */
    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        Levels.Info info = current();
        if (info == null) return;
        float sanityFactor = 0.45f + 0.55f * (ClientSanity.value / 100f);
        var player = Minecraft.getInstance().player;
        boolean torch = player != null && dev.backrooms.item.ObjectItem.holdsLight(player); // 手電筒開著時看得比較遠
        float far = Math.min(event.getFarPlaneDistance(), info.fogFar() * sanityFactor * (torch ? 1.6f : 1f));
        event.setNearPlaneDistance(far * 0.1f);
        event.setFarPlaneDistance(far);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        Levels.Info info = current();
        if (info == null) return;
        int c = info.fogColor();
        event.setRed(((c >> 16) & 0xFF) / 255f);
        event.setGreen(((c >> 8) & 0xFF) / 255f);
        event.setBlue((c & 0xFF) / 255f);
    }

    @EventBusSubscriber(modid = BackroomsMod.MODID, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void registerLayers(RegisterGuiLayersEvent event) {
            event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, BackroomsMod.id("sanity"), (g, delta) -> drawSanity(g));
        }
    }

    private static void drawSanity(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.player.isCreative() || mc.player.isSpectator()) return;
        float s = ClientSanity.value;
        if (current() == null && s >= 100f) return;

        int w = g.guiWidth(), h = g.guiHeight();
        // 理智低時畫面四周變暗、會「呼吸」
        if (s < 35) {
            float pulse = 0.5f + 0.5f * Mth.sin((mc.level.getGameTime() % 100000) * 0.08f);
            int alpha = (int) ((35 - s) / 35f * 110 * (0.6f + 0.4f * pulse));
            int col = alpha << 24;
            int band = h / 6;
            g.fillGradient(0, 0, w, band, col, 0);
            g.fillGradient(0, h - band, w, h, 0, col);
        }
        int x = w / 2 + 10, y = h - 49 - 10;
        int barW = 81;
        int filled = Math.round(barW * s / 100f);
        int color = s > 60 ? 0xFFD9C86A : s > 30 ? 0xFFD98A3A : 0xFFB02828;
        g.fill(x - 1, y - 1, x + barW + 1, y + 4, 0xAA000000);
        g.fill(x, y, x + filled, y + 3, color);
        g.drawString(mc.font, Component.translatable("backrooms.hud.sanity", Math.round(s)), x, y - 10, 0xE0E0E0, true);
    }

    private ClientEvents() {}
}
