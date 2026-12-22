package dev.backrooms.block;

import com.mojang.serialization.MapCodec;
import dev.backrooms.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** 會閃爍的日光燈：隨機熄滅一下再亮回來。 */
public class FlickerLightBlock extends Block {
    public static final MapCodec<FlickerLightBlock> CODEC = simpleCodec(FlickerLightBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public FlickerLightBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(LIT, true));
    }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, 2 + random.nextInt(random.nextInt(8) == 0 ? 200 : 12));
            level.playSound(null, pos, ModSounds.LIGHT_BUZZ.get(), SoundSource.BLOCKS, 0.12f, 0.9f + random.nextFloat() * 0.2f);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_CLIENTS);
    }
}
