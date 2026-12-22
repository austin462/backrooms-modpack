package dev.backrooms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.backrooms.block.LooseItemBlock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;

/** 躺平在地上（每個位置角度不同），或貼在牆上。 */
public class LooseItemRenderer implements BlockEntityRenderer<LooseItemBlock.Entity> {
    private final ItemRenderer items;

    public LooseItemRenderer(BlockEntityRendererProvider.Context c) { items = c.getItemRenderer(); }

    @Override
    public void render(LooseItemBlock.Entity be, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        if (be.item.isEmpty() || !be.getBlockState().hasProperty(LooseItemBlock.FACING)) return;
        Direction f = be.getBlockState().getValue(LooseItemBlock.FACING);
        pose.pushPose();
        if (f == Direction.UP) {
            pose.translate(0.5, 0.03, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(Math.floorMod(be.getBlockPos().hashCode() * 47, 360)));
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.scale(0.6f, 0.6f, 0.6f);
        } else {
            pose.translate(0.5, 0.5, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(-f.toYRot()));
            pose.translate(0, 0, -0.46);
            pose.scale(0.7f, 0.7f, 0.7f);
        }
        items.renderStatic(be.item, ItemDisplayContext.FIXED, light, overlay, pose, buf, be.getLevel(), 0);
        pose.popPose();
    }
}
