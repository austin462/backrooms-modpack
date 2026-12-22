package dev.backrooms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.backrooms.entity.CompanionEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

/** 小檯燈和機械寵物：物品本身站起來走路，走的時候一搖一晃。 */
public class CompanionRenderer extends EntityRenderer<CompanionEntity> {
    private final ItemRenderer items;

    public CompanionRenderer(EntityRendererProvider.Context c) { super(c); items = c.getItemRenderer(); shadowRadius = 0.25f; }

    @Override
    public void render(CompanionEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        float walk = e.walkAnimation.speed(partial), at = e.walkAnimation.position(partial);
        pose.translate(0, 0.36 + Math.abs(Mth.sin(at * 0.9f)) * walk * 0.12, 0);
        pose.mulPose(Axis.YP.rotationDegrees(90 - Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot)));
        pose.mulPose(Axis.ZP.rotationDegrees(e.playingDead() ? 0 : Mth.sin(at * 0.9f) * walk * 14));
        pose.scale(0.55f, 0.55f, 0.55f);
        items.renderStatic(e.shown(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buf, e.level(), e.getId());
        pose.popPose();
        super.render(e, yaw, partial, pose, buf, light);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(CompanionEntity e) { return TextureAtlas.LOCATION_BLOCKS; }
}
