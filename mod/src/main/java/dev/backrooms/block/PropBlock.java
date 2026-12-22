package dev.backrooms.block;

import com.mojang.serialization.MapCodec;
import dev.backrooms.obj.Props;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 不能帶走的物品與設施（鏡子、幽鬼燈光、留聲機、扭蛋機、攤位……）。
 * 朝向 FACING；USED = 已經拿過／壞掉／熄滅。互動寫在 {@link Props}。
 */
public class PropBlock extends HorizontalDirectionalBlock {
    /** w/h/d：碰撞箱大小（1/16 格）；wall：貼在牆上；shop：攤位（Shops 的編號）；base：算不算「基地」。 */
    public record Kind(String id, int w, int h, int d, boolean wall, String shop, boolean base, int light) {}

    public static final BooleanProperty USED = BooleanProperty.create("used");
    public final Kind kind;
    private final Map<Direction, VoxelShape> shapes = new java.util.EnumMap<>(Direction.class);

    public PropBlock(Kind kind, Properties p) {
        super(p);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(USED, false));
        for (Direction d : Direction.Plane.HORIZONTAL) shapes.put(d, shape(d));
    }

    public boolean isBase() { return kind.base; }

    private VoxelShape shape(Direction f) {
        double a = (16 - kind.w) / 2.0, b = 16 - a, h = kind.h, z0 = kind.wall ? 16 - kind.d : (16 - kind.d) / 2.0, z1 = z0 + kind.d;
        return switch (f) {   // 模型朝北（z 小的那面是正面）
            case SOUTH -> Block.box(a, 0, 16 - z1, b, h, 16 - z0);
            case WEST -> Block.box(z0, 0, a, z1, h, b);
            case EAST -> Block.box(16 - z1, 0, a, 16 - z0, h, b);
            default -> Block.box(a, 0, z0, b, h, z1);
        };
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new PropBlock(kind, p)); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, USED); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shapes.get(s.getValue(FACING)); }

    @Override
    protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return kind.h <= 3 || kind.wall && kind.d <= 3 ? Shapes.empty() : getShape(s, l, p, c); }

    @Override
    protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }

    @Override
    protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1; }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState s, Level l, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (l.isClientSide) return ItemInteractionResult.SUCCESS;
        if (hand == InteractionHand.MAIN_HAND) Props.use((ServerPlayer) p, (ServerLevel) l, pos, s, this, stack);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!l.isClientSide) Props.use((ServerPlayer) p, (ServerLevel) l, pos, s, this, ItemStack.EMPTY);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected void attack(BlockState s, Level l, BlockPos pos, Player p) { if (p instanceof ServerPlayer sp) Props.hit(sp, (ServerLevel) l, pos, s, this); }
}
