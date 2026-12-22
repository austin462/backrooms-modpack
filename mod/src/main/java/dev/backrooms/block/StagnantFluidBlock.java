package dev.backrooms.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 腳踝深的不明積水。不是流體，所以永遠待在原地。 */
public class StagnantFluidBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 5, 16);

    public StagnantFluidBlock(Properties p) { super(p); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
        if (!(e instanceof LivingEntity) || !e.onGround()) return;
        Vec3 v = e.getDeltaMovement();
        e.setDeltaMovement(v.x * 0.8, v.y, v.z * 0.8);
        if (!level.isClientSide && v.horizontalDistanceSqr() > 0.0004 && e.tickCount % 9 == 0)
            level.playSound(null, pos, SoundEvents.PLAYER_SWIM, SoundSource.BLOCKS, 0.12f, 1.1f + level.random.nextFloat() * 0.3f);
    }
}
