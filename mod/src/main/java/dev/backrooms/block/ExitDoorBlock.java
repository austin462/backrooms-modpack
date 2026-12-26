package dev.backrooms.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.backrooms.Noclip;
import dev.backrooms.gen.G;
import dev.backrooms.graph.LevelGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 出口門。門的「樣式」決定它通往哪裡（由層級連結圖設定）。
 * 這一層的連結圖裡沒有這種樣式的門 → 門是鎖著的。
 */
public class ExitDoorBlock extends Block {
    public static final MapCodec<ExitDoorBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("style").forGetter(b -> b.style),
            propertiesCodec()).apply(i, ExitDoorBlock::new));

    private static final VoxelShape PUSH = Block.box(2, 0, 2, 14, 16, 14);
    /** 門的上半部。生成時由 Writer 自動設定（下面那格是同一種門 → 這格是上半）。 */
    public static final BooleanProperty UPPER = BooleanProperty.create("upper");
    private final String style;

    public ExitDoorBlock(String style, Properties props) {
        super(props);
        this.style = style;
        registerDefaultState(stateDefinition.any().setValue(UPPER, false));
    }

    public String style() { return style; }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(UPPER); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return Shapes.block(); }

    /** 門板比牆面內縮，玩家往門走時身體才會「碰進」門裡（見 entityInside）。 */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return PUSH; }

    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }

    /** 碰到門就進去，不用按任何鍵。 */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof ServerPlayer sp) || sp.isSpectator() || sp.isOnPortalCooldown()) return;
        if (dev.backrooms.story.Will.door(sp) || dev.backrooms.story.Frontrooms.door(sp)) return;
        if (style.equals("return")) {
            level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.9f);
            if (dev.backrooms.Home.inside(level)) { dev.backrooms.Home.leave(sp); return; }
            Noclip.travel(sp, Noclip.lastBuilt(sp), Noclip.Mode.DOOR);
            return;
        }
        if (dev.backrooms.Stages.holdsBack(sp)) return;
        if (dev.backrooms.Matrix.door(sp, pos) || dev.backrooms.DoorNumber.flight(sp, pos)) return;
        // 留聲機還在響的時候，門打不開
        boolean jammed = dev.backrooms.obj.Props.doorsLocked(sp);
        if ((jammed || exit(level, pos) == null) && level.getGameTime() % 40 != 0) return;   // 鎖著：每兩秒才提示一次
        if (jammed) dev.backrooms.obj.Obj.say(sp, "phonograph.door");
        else enter(level, pos, sp);
    }

    private LevelGraph.Exit exit(Level level, BlockPos pos) {
        var numbered = dev.backrooms.DoorNumber.exit(level, pos);
        if (numbered != null) return numbered;
        // 同一扇門永遠通往同一個地方
        return LevelGraph.pick(LevelGraph.withStyle(LevelGraph.get(level.dimension()).doors(), style), G.h(0, pos.getX(), pos.getZ(), pos.getY()));
    }

    private void enter(Level level, BlockPos pos, ServerPlayer sp) {
        LevelGraph.Exit exit = exit(level, pos);
        if (exit == null) {
            level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1f, 0.8f);
            sp.displayClientMessage(Component.translatable("backrooms.door.locked"), true);
        } else {
            level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.9f);
            Noclip.travel(sp, exit.to(), Noclip.Mode.DOOR);
        }
    }
}
