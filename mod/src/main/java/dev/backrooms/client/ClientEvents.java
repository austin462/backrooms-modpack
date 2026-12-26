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

    /** 持續推著牆走：每推滿一秒告訴伺服器一次（切出的機率由伺服器決定）。 */
    @SubscribeEvent
    public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        LobbyHum.clientTick(mc);
        lobbyMood(mc);
        var p = mc.player;
        if (p == null || mc.level == null || (mc.level.dimension() != net.minecraft.world.level.Level.OVERWORLD && current() == null) || p.isSpectator()) { pushTicks = 0; return; }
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
        float r = ((c >> 16) & 0xFF) / 255f, g = ((c >> 8) & 0xFF) / 255f, b = (c & 0xFF) / 255f;
        if (info == Levels.LEVEL_0) {
            // 霧跟著身邊的環境走：停電區是黑的，紅房間是紅的
            r += (0.42f - r) * lobbyRed; g += (0.02f - g) * lobbyRed; b += (0.02f - b) * lobbyRed;
            r *= lobbyLit; g *= lobbyLit; b *= lobbyLit;
        }
        event.setRed(r);
        event.setGreen(g);
        event.setBlue(b);
    }

    private static float lobbyLit = 1f, lobbyRed = 0f;

    private static void lobbyMood(Minecraft mc) {
        if (mc.level == null || mc.player == null || current() != Levels.LEVEL_0) { lobbyLit = 1f; lobbyRed = 0f; return; }
        var at = net.minecraft.core.BlockPos.containing(mc.player.getEyePosition());
        int light = 0;
        for (int dx = -6; dx <= 6; dx += 6) for (int dz = -6; dz <= 6; dz += 6)
            light = Math.max(light, mc.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at.offset(dx, 1, dz)));
        boolean red = mc.level.getBlockState(at.atY(dev.backrooms.gen.Layout.FLOOR + 11)).is(dev.backrooms.ModBlocks.RED_WALLPAPER.get());
        lobbyLit += (Mth.clamp(light / 9f, 0.02f, 1f) - lobbyLit) * 0.06f;
        lobbyRed += ((red ? 1f : 0f) - lobbyRed) * 0.06f;
    }

    @EventBusSubscriber(modid = BackroomsMod.MODID, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void registerLayers(RegisterGuiLayersEvent event) {
            // 暗影墊在所有介面最底下，而且不寫深度；不然會把同一塊的東西（Jade 的提示框）擋掉
            event.registerBelowAll(BackroomsMod.id("vignette"), (g, delta) -> {
                g.flush();
                com.mojang.blaze3d.systems.RenderSystem.depthMask(false);
                drawVignette(g);
                g.flush();
                com.mojang.blaze3d.systems.RenderSystem.depthMask(true);
            });
            event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, BackroomsMod.id("sanity"), (g, delta) -> drawSanity(g));
        }
    }

    /** 注視：警告時上下眼皮微微合起；真的在看時畫面四周是紅的；被看見閃一下。 */
    private static void drawGaze(GuiGraphics g, Minecraft mc) {
        if (mc.level == null || ClientSanity.gaze == 0) return;
        int w = g.guiWidth(), h = g.guiHeight();
        long t = net.minecraft.Util.getMillis() - ClientSanity.gazeAt;
        float beat = 0.6f + 0.4f * Mth.sin(t * 0.0125f), in = Math.min(1, t / 500f);
        if (ClientSanity.gaze == 3 && t > 700 || t > 20000) { ClientSanity.gaze = 0; return; }
        if (ClientSanity.gaze == 3) { g.fill(0, 0, w, h, (int) (150 * (1 - t / 700f)) << 24 | 0x700000); return; }
        int rgb = ClientSanity.gaze == 2 ? 0x6A0000 : 0x000000, a = (int) ((ClientSanity.gaze == 2 ? 190 : 150) * in * beat), band = h / (ClientSanity.gaze == 2 ? 3 : 4);
        g.fillGradient(0, 0, w, band, a << 24 | rgb, rgb);
        g.fillGradient(0, h - band, w, h, rgb, a << 24 | rgb);
        for (int i = 0; i < 12; i++) { int c = a * (12 - i) / 16 << 24 | rgb, s = w / 60 + 1; g.fill(i * s, 0, i * s + s, h, c); g.fill(w - i * s - s, 0, w - i * s, h, c); }
    }

    private static void drawVignette(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        drawGaze(g, mc);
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
    }

    private static void drawSanity(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.player.isCreative() || mc.player.isSpectator()) return;
        float s = ClientSanity.value;
        if (current() == null && s >= 100f) return;

        int w = g.guiWidth(), h = g.guiHeight();
        int x = w / 2 + 10, y = h - 49 - 10;
        int barW = 81;
        int filled = Math.round(barW * s / 100f);
        int color = s > 60 ? 0xFFD9C86A : s > 30 ? 0xFFD98A3A : 0xFFB02828;
        g.fill(x - 1, y - 1, x + barW + 1, y + 4, 0xAA000000);
        g.fill(x, y, x + filled, y + 3, color);
        g.drawString(mc.font, Component.translatable("backrooms.hud.sanity", Math.round(s)), x + barW + 5, y - 3, 0xE0E0E0, true);
    }

    private ClientEvents() {}
}
