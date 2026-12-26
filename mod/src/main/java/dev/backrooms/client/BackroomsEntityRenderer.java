package dev.backrooms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.backrooms.BackroomsMod;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.entity.EntityDef;
import dev.backrooms.obj.Obj;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.UUID;

/** 每種實體一個：自己的身體和貼圖；會發光的部分另外用一層「眼睛」貼圖畫（黑暗裡也看得到）。披著人皮、裝成東西時換別的畫法。 */
public class BackroomsEntityRenderer extends MobRenderer<BackroomsEntity, ArchModel> {
    public static ModelLayerLocation layer(String arch) { return new ModelLayerLocation(BackroomsMod.id("arch_" + arch), "main"); }

    private final EntityDef def;
    private final ResourceLocation tex;
    private final Skin wide, slim;

    public BackroomsEntityRenderer(EntityRendererProvider.Context ctx, EntityDef def) {
        super(ctx, new ArchModel(ctx.bakeLayer(layer(def.arch())), def.arch()), def.w() * 0.5f);
        this.def = def;
        this.tex = BackroomsMod.id("textures/entity/e_" + def.n() + ".png");
        boolean human = def.tr().containsKey("disguise");
        this.wide = human ? new Skin(ctx, false) : null;
        this.slim = human ? new Skin(ctx, true) : null;
        if (def.glow()) {
            RenderType glow = RenderType.eyes(BackroomsMod.id("textures/entity/e_" + def.n() + "_glow.png"));
            addLayer(new EyesLayer<>(this) {
                @Override
                public RenderType renderType() { return glow; }
            });
        }
    }

    @Override
    public boolean shouldRender(BackroomsEntity e, Frustum f, double x, double y, double z) { return !e.getLook().equals("under") && super.shouldRender(e, f, x, y, z); }

    @Override
    public void render(BackroomsEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        String look = e.getLook();
        if (look.startsWith("p:") && wide != null) {
            PlayerSkin s = skin(UUID.fromString(look.substring(2)));
            (s.model() == PlayerSkin.Model.SLIM ? slim : wide).with(s).render(e, yaw, partial, pose, buf, light);
        } else if (look.startsWith("i:")) {
            pose.pushPose();
            float t = e.tickCount + partial;
            pose.translate(0, 0.12 + Mth.sin(t * 0.1f) * 0.08, 0);
            pose.mulPose(Axis.YP.rotation(t * 0.05f));
            Minecraft.getInstance().getItemRenderer().renderStatic(Obj.stack(look.substring(2), 1), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buf, e.level(), e.getId());
            pose.popPose();
        } else super.render(e, yaw, partial, pose, buf, light);
    }

    /** 在場的人就用他現在的皮膚，否則用預設的。 */
    private static PlayerSkin skin(UUID id) {
        var net = Minecraft.getInstance().getConnection();
        var info = net == null ? null : net.getPlayerInfo(id);
        return info != null ? info.getSkin() : DefaultPlayerSkin.get(id);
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

    /** 人皮。 */
    private static final class Skin extends LivingEntityRenderer<BackroomsEntity, PlayerModel<BackroomsEntity>> {
        private ResourceLocation tex;

        Skin(EntityRendererProvider.Context ctx, boolean slim) { super(ctx, new PlayerModel<>(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), 0.5f); }

        Skin with(PlayerSkin s) { tex = s.texture(); return this; }

        @Override
        public ResourceLocation getTextureLocation(BackroomsEntity e) { return tex; }

        @Override
        protected void scale(BackroomsEntity e, PoseStack pose, float partial) { pose.scale(0.9375f, 0.9375f, 0.9375f); }

        @Override
        protected boolean shouldShowName(BackroomsEntity e) { return e.hasCustomName() && super.shouldShowName(e); }
    }
}
