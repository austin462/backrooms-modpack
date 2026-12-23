package dev.backrooms.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.backrooms.BackroomsMod;
import dev.backrooms.gen.Nineties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Level 97：掛滿半邊天的彎月，還有燈塔那道會傷人的光束（跟伺服器判定用同一個角度）。 */
@EventBusSubscriber(modid = BackroomsMod.MODID, value = Dist.CLIENT)
public final class LighthouseSky {
    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        boolean sky = e.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY, beam = e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS;
        if (!sky && !beam) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !mc.level.dimension().location().getPath().equals("level_97")) return;
        var mv = RenderSystem.getModelViewStack();
        mv.pushMatrix(); mv.identity(); RenderSystem.applyModelViewMatrix();
        RenderSystem.enableBlend(); RenderSystem.disableCull(); RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        Matrix4f m = new Matrix4f(e.getModelViewMatrix());
        if (sky) moon(m); else beam(m, e.getCamera().getPosition(), mc.level.getGameTime() + e.getPartialTick().getGameTimeDeltaPartialTick(false));
        RenderSystem.defaultBlendFunc(); RenderSystem.depthMask(true); RenderSystem.enableCull(); RenderSystem.disableBlend(); RenderSystem.enableDepthTest();
        mv.popMatrix(); RenderSystem.applyModelViewMatrix();
    }

    /** 固定掛在燈塔後方（北邊）的巨大彎月。 */
    private static void moon(Matrix4f m) {
        RenderSystem.defaultBlendFunc(); RenderSystem.disableDepthTest();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        float cx = -46, cy = 58, cz = -80, r = 38;
        for (int i = 0; i <= 40; i++) {
            double t = -Math.PI / 2 + Math.PI * i / 40, tilt = 0.5;
            float ox = (float) (Math.cos(t) * r), y = (float) (Math.sin(t) * r), ix = ox * 0.52f;                  // 外弧與內弧
            for (float x : new float[] {ox, ix}) {
                float px = (float) (x * Math.cos(tilt) - y * Math.sin(tilt)), py = (float) (x * Math.sin(tilt) + y * Math.cos(tilt));
                b.addVertex(m, cx + px, cy + py, cz).setColor(228, 226, 206, x == ox ? 255 : 170);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    private static void beam(Matrix4f m, Vec3 cam, double time) {
        int P = Nineties.L97.P;
        double cx = Math.floorDiv((int) Math.floor(cam.x), P) * P + P / 2.0 - cam.x, cz = Math.floorDiv((int) Math.floor(cam.z), P) * P + P / 2.0 - cam.z, cy = Nineties.L97.LIGHT + 6 - cam.y;
        double an = Nineties.L97.beam(1) * time;
        RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        // 從燈室往外張開、掃到地面的一片光；疊幾層讓中間比較亮
        for (int k = -4; k <= 4; k++) {
            double a = an + Math.toRadians(k * 0.4), c = Math.cos(a), s = Math.sin(a);
            int al = 34 - Math.abs(k) * 6;
            b.addVertex(m, (float) cx, (float) cy, (float) cz).setColor(255, 250, 225, al);
            b.addVertex(m, (float) (cx + c * 235), (float) cy - 6, (float) (cz + s * 235)).setColor(255, 250, 225, 2);
            b.addVertex(m, (float) (cx + c * 235), (float) cy - 118, (float) (cz + s * 235)).setColor(255, 250, 225, 5);
            b.addVertex(m, (float) cx, (float) cy, (float) cz).setColor(255, 250, 225, al);
            b.addVertex(m, (float) (cx + c * 235), (float) cy - 118, (float) (cz + s * 235)).setColor(255, 250, 225, 5);
            b.addVertex(m, (float) (cx + c * 30), (float) cy - 100, (float) (cz + s * 30)).setColor(255, 250, 225, 3);
        }
        // 燈室本身的亮光
        for (int k = 0; k < 12; k++) {
            double a = k * Math.PI / 6, a2 = a + Math.PI / 6;
            for (int up = -1; up <= 1; up += 2) {
                b.addVertex(m, (float) cx, (float) cy + up * 5, (float) cz).setColor(255, 248, 215, 0);
                b.addVertex(m, (float) (cx + Math.cos(a) * 6), (float) cy, (float) (cz + Math.sin(a) * 6)).setColor(255, 248, 215, 170);
                b.addVertex(m, (float) (cx + Math.cos(a2) * 6), (float) cy, (float) (cz + Math.sin(a2) * 6)).setColor(255, 248, 215, 170);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    private LighthouseSky() {}
}
