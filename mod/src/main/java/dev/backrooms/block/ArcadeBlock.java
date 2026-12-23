package dev.backrooms.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.serialization.MapCodec;

/** 街機：兩格高。LIT = 還能玩（能玩的那幾台，玩了可能會把你帶到別的層，見 SpecialExits 的 use）。 */
public class ArcadeBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty UPPER = BooleanProperty.create("upper"), LIT = BooleanProperty.create("lit");

    public ArcadeBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(UPPER, false).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(ArcadeBlock::new); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, UPPER, LIT); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockState below = c.getLevel().getBlockState(c.getClickedPos().below());
        if (below.is(this) && !below.getValue(UPPER)) return below.setValue(UPPER, true);
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!l.isClientSide) {
            boolean on = s.getValue(LIT);
            l.playSound(null, pos, on ? SoundEvents.NOTE_BLOCK_BIT.value() : SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 0.6f, on ? 1.2f : 0.7f);
            if (!on && p instanceof ServerPlayer sp) sp.displayClientMessage(net.minecraft.network.chat.Component.translatable("backrooms.arcade.dead"), true);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
