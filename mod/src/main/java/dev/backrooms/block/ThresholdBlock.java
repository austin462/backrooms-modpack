package dev.backrooms.block;

import com.mojang.serialization.MapCodec;
import dev.backrooms.Noclip;
import dev.backrooms.gen.ThresholdOverlay;
import dev.backrooms.graph.LevelGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 平滑閾界：看不見、摸不到，走過去就無縫進入目標層（沒有失明、沒有音效）。 */
public class ThresholdBlock extends Block {
    public static final MapCodec<ThresholdBlock> CODEC = simpleCodec(ThresholdBlock::new);

    public ThresholdBlock(Properties props) { super(props); }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return ctx.isHoldingItem(asItem()) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer player && !player.isOnPortalCooldown()) {
            LevelGraph.Exit exit = ThresholdOverlay.targetAt(level.dimension(), pos.getX(), pos.getZ());
            if (exit != null) Noclip.travel(player, exit.to(), Noclip.Mode.THRESHOLD);
        }
    }
}
