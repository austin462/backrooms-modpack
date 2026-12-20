package dev.backrooms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.backrooms.BackroomsMod;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.entity.EntityDef;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/** 每種實體一個：同一個身體樣板，換貼圖、換大小；會發光的部分另外用一層「眼睛」貼圖畫（黑暗裡也看得到）。 */
public class BackroomsEntityRenderer extends MobRenderer<BackroomsEntity, ArchModel> {
    public static ModelLayerLocation layer(String arch) { return new ModelLayerLocation(BackroomsMod.id("arch_" + arch), "main"); }

    private final EntityDef def;
    private final ResourceLocation tex;

    public BackroomsEntityRenderer(EntityRendererProvider.Context ctx, EntityDef def) {
        super(ctx, new ArchModel(ctx.bakeLayer(layer(def.arch())), def.arch()), def.w() * 0.5f);
        this.def = def;
        this.tex = BackroomsMod.id("textures/entity/e_" + def.n() + ".png");
        if (def.glow()) {
            RenderType glow = RenderType.eyes(BackroomsMod.id("textures/entity/e_" + def.n() + "_glow.png"));
            addLayer(new EyesLayer<>(this) {
                @Override
                public RenderType renderType() { return glow; }
            });
        }
    }

    @Override
    public ResourceLocation getTextureLocation(BackroomsEntity e) { return tex; }

    @Override
    protected void scale(BackroomsEntity e, PoseStack pose, float partial) {
        float s = def.scale();
        if ("burst".equals(def.ai())) { // 爆開前鼓起來
            float f = e.swell(partial);
            s *= 1 + f * 0.25f + (f > 0 ? (float) Math.sin(e.tickCount * 2.0) * 0.03f : 0);
        }
        pose.scale(s, s, s);
    }
}
