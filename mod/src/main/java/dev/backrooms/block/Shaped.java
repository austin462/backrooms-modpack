package dev.backrooms.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 不是整塊的小方塊們。 */
public final class Shaped {
    /** 桌子 */
    public static class Table extends Block {
        private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 13, 0, 16, 16, 16), Block.box(6, 0, 6, 10, 13, 10));
        public Table(Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }
    }

    /** 交叉的兩片（掛著的骷髏）：碰得到但走得過去。 */
    public static class Cross extends Block {
        private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);
        public Cross(Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter g, BlockPos p) { return true; }
        @Override protected float getShadeBrightness(BlockState s, BlockGetter g, BlockPos p) { return 1; }
    }

    /** 貼在地上的薄片（紙張、木屑、積水）。 */
    public static class Flat extends Cross {
        private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);
        public Flat(Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }
    }

    /** 矮盒子（輪床、床墊、泳圈）：踩得上去。 */
    public static class Low extends Block {
        private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 9, 15);
        public Low(Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }
    }

    /** 帶刺鐵絲網：勾住你、會流血。 */
    public static class Wire extends Cross {
        public Wire(Properties p) { super(p); }
        @Override protected void entityInside(BlockState s, Level l, BlockPos pos, Entity e) {
            if (!(e instanceof LivingEntity)) return;
            e.makeStuckInBlock(s, new Vec3(0.35, 0.5, 0.35));
            if (!l.isClientSide && e.tickCount % 20 == 0) e.hurt(l.damageSources().cactus(), 1.5f);
        }
    }

    /** 沸騰的瀝青／黑色酸液：黏、燙，慢慢往下沉。 */
    public static class Tar extends Block {
        private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 14, 16);
        public Tar(Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override protected void entityInside(BlockState s, Level l, BlockPos pos, Entity e) {
            if (!(e instanceof LivingEntity)) return;
            e.makeStuckInBlock(s, new Vec3(0.4, 0.25, 0.4));
            if (!l.isClientSide && e.tickCount % 30 == 0) e.hurt(l.damageSources().source(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, dev.backrooms.BackroomsMod.id("acid"))), 1f);
        }
    }

    /** 工作燈：一碰就拆得下來，拿在手上也會亮。 */
    public static class HandLamp extends Block {
        private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 11, 12);
        public HandLamp(Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }
    }

    /** 門牌：0–9；10 = 笑臉；11 = 飛機。 */
    public static class Digit extends Block {
        public static final IntegerProperty N = IntegerProperty.create("n", 0, 11);
        public Digit(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(N, 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(N); }
    }

    private Shaped() {}
}
