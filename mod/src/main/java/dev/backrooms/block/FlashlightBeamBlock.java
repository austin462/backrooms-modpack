package dev.backrooms.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashMap;
import java.util.Map;

/**
 * 手電筒照到的地方：看不見、摸不到的暫時光源。手電筒每 tick 重新「點亮」它，
 * 沒被點亮超過幾 tick 就自己消失（排程 tick 跟著區塊存檔，所以重開世界也會清掉）。
 */
public class FlashlightBeamBlock extends Block {
    public static final MapCodec<FlashlightBeamBlock> CODEC = simpleCodec(FlashlightBeamBlock::new);
    public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL;
    private static final int LIFE = 4;
    private static final Map<ResourceKey<Level>, Map<Long, Long>> FRESH = new HashMap<>();

    public FlashlightBeamBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 15));
    }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LEVEL); }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }

    @Override
    protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }

    @Override
    protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }

    /** 在 pos 點亮（只放在空氣或舊的光束上）。 */
    public void light(ServerLevel level, BlockPos pos, int lvl) {
        BlockState cur = level.getBlockState(pos);
        if (cur.is(this)) {
            if (cur.getValue(LEVEL) < lvl) level.setBlock(pos, cur.setValue(LEVEL, lvl), Block.UPDATE_CLIENTS);
        } else if (cur.isAir()) {
            level.setBlock(pos, defaultBlockState().setValue(LEVEL, lvl), Block.UPDATE_CLIENTS);
        } else return;
        FRESH.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(pos.asLong(), level.getGameTime());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!old.is(this)) level.scheduleTick(pos, this, LIFE);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Map<Long, Long> m = FRESH.get(level.dimension());
        Long t = m == null ? null : m.get(pos.asLong());
        if (t != null && level.getGameTime() - t < LIFE) {
            level.scheduleTick(pos, this, LIFE);
        } else {
            if (m != null) m.remove(pos.asLong());
            level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
