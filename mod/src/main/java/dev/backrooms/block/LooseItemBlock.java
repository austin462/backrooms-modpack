package dev.backrooms.block;

import com.mojang.serialization.MapCodec;
import dev.backrooms.ModBlocks;
import dev.backrooms.obj.Obj;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 躺在地上（或掛在牆上）的一件物品。右鍵撿起來。它不會消失，也不會被踢走。 */
public class LooseItemBlock extends BaseEntityBlock {
    public static final MapCodec<LooseItemBlock> CODEC = simpleCodec(LooseItemBlock::new);
    /** UP = 躺在地上；水平方向 = 掛在牆上，面朝那個方向。 */
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public LooseItemBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }

    @Override
    protected RenderShape getRenderShape(BlockState s) { return RenderShape.ENTITYBLOCK_ANIMATED; }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return switch (s.getValue(FACING)) {
            case NORTH -> Block.box(3, 3, 13, 13, 13, 16);
            case SOUTH -> Block.box(3, 3, 0, 13, 13, 3);
            case WEST -> Block.box(13, 3, 3, 16, 13, 13);
            case EAST -> Block.box(0, 3, 3, 3, 13, 13);
            default -> Block.box(3, 0, 3, 13, 3, 13);
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!l.isClientSide) take((ServerLevel) l, pos, p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected void attack(BlockState s, Level l, BlockPos pos, Player p) { if (!l.isClientSide) take((ServerLevel) l, pos, p); }

    private void take(ServerLevel l, BlockPos pos, Player p) {
        if (!(l.getBlockEntity(pos) instanceof Entity be) || be.item.isEmpty()) return;
        if (be.locked && !(p.getMainHandItem().is(net.minecraft.tags.ItemTags.PICKAXES) || p.getMainHandItem().is(net.minecraft.tags.ItemTags.AXES) || p.isCreative())) {
            Obj.bar(p, "loose.bolted");   // 牆面具是用螺絲拴在牆上的
            return;
        }
        ItemStack s = be.item;
        be.item = ItemStack.EMPTY;
        l.removeBlock(pos, false);
        l.playSound(null, pos, be.locked ? SoundEvents.CHAIN_BREAK : SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5f, 1f);
        dev.backrooms.obj.Props.picked((net.minecraft.server.level.ServerPlayer) p, s);
        if (s.is(dev.backrooms.ModItems.TORN_PAGE.get())) return;      // 夾進手冊了
        Obj.give(p, s);
    }

    @Override
    protected void onRemove(BlockState s, Level l, BlockPos pos, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(pos) instanceof Entity be && !be.item.isEmpty() && !Obj.is(be.item, "object_77")) Block.popResource(l, pos, be.item);
        super.onRemove(s, l, pos, now, moving);
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader l, BlockPos pos, BlockState s) { return l.getBlockEntity(pos) instanceof Entity be ? be.item.copy() : ItemStack.EMPTY; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new Entity(pos, s); }

    public static void place(ServerLevel l, BlockPos pos, ItemStack item, boolean locked) {
        l.setBlockAndUpdate(pos, ModBlocks.LOOSE_ITEM.get().defaultBlockState());
        if (l.getBlockEntity(pos) instanceof Entity be) { be.item = item; be.locked = locked; be.setChanged(); l.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), 3); }
    }

    public static class Entity extends BlockEntity {
        public ItemStack item = ItemStack.EMPTY;
        public boolean locked;

        public Entity(BlockPos pos, BlockState s) { super(ModBlocks.LOOSE_ITEM_ENTITY.get(), pos, s); }

        @Override
        protected void saveAdditional(CompoundTag t, HolderLookup.Provider reg) {
            super.saveAdditional(t, reg);
            if (!item.isEmpty()) t.put("item", item.save(reg));
            t.putBoolean("locked", locked);
        }

        @Override
        protected void loadAdditional(CompoundTag t, HolderLookup.Provider reg) {
            super.loadAdditional(t, reg);
            item = ItemStack.parseOptional(reg, t.getCompound("item"));
            locked = t.getBoolean("locked");
        }

        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider reg) { return saveWithoutMetadata(reg); }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    }
}
