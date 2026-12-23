package dev.backrooms.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 可以坐的椅子。FACING = 坐著的人面對的方向。 */
public class SeatBlock extends HorizontalDirectionalBlock {
    public static final String TAG = "backrooms_seat";
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 9, 14);

    public SeatBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(SeatBlock::new); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (l.isClientSide) return InteractionResult.SUCCESS;
        if (p.isPassenger() || p.isShiftKeyDown()) return InteractionResult.PASS;
        if (!l.getEntitiesOfClass(ArmorStand.class, new net.minecraft.world.phys.AABB(pos), e -> e.getTags().contains(TAG)).isEmpty()) return InteractionResult.PASS;
        ArmorStand seat = EntityType.ARMOR_STAND.create(l);
        if (seat == null) return InteractionResult.PASS;
        // 標記型盔甲座沒有體積：看不見、點不到，只是讓人坐著
        var nbt = new net.minecraft.nbt.CompoundTag();
        nbt.putBoolean("Marker", true);
        nbt.putBoolean("Invisible", true);
        nbt.putBoolean("NoGravity", true);
        seat.readAdditionalSaveData(nbt);
        seat.setInvisible(true);
        seat.setNoGravity(true);
        seat.addTag(TAG);
        seat.moveTo(pos.getX() + 0.5, pos.getY() + 0.42, pos.getZ() + 0.5, s.getValue(FACING).toYRot(), 0);
        l.addFreshEntity(seat);
        p.startRiding(seat, true);
        return InteractionResult.CONSUME;
    }
}
