package dev.backrooms.block;

import com.mojang.serialization.MapCodec;
import dev.backrooms.obj.Obj;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 遷躍漿果叢：從漿果取籽種下，慢慢成熟（Wiki：約五週＝35 個遊戲日）。不需要光。 */
public class WarpberryBushBlock extends BushBlock {
    public static final MapCodec<WarpberryBushBlock> CODEC = simpleCodec(WarpberryBushBlock::new);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    public WarpberryBushBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(AGE, 0)); }

    @Override
    protected MapCodec<? extends BushBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AGE); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Block.box(2, 0, 2, 14, 5 + s.getValue(AGE) * 3, 14); }

    @Override
    protected boolean isRandomlyTicking(BlockState s) { return s.getValue(AGE) < 3; }

    @Override
    protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { if (r.nextInt(200) == 0) l.setBlock(p, s.setValue(AGE, s.getValue(AGE) + 1), 2); }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (s.getValue(AGE) < 3) return InteractionResult.PASS;
        if (!l.isClientSide) {
            Block.popResource(l, p, Obj.stack("object_74", 3 + l.random.nextInt(5)));
            l.playSound(null, p, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1, 1);
            l.setBlock(p, s.setValue(AGE, 1), 2);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
