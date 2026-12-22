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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 出口門。門的「樣式」決定它通往哪裡（由層級連結圖設定）。
 * 這一層的連結圖裡沒有這種樣式的門 → 門是鎖著的。
 */
public class ExitDoorBlock extends Block {
    public static final MapCodec<ExitDoorBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("style").forGetter(b -> b.style),
            propertiesCodec()).apply(i, ExitDoorBlock::new));

    private static final VoxelShape PUSH = Block.box(1, 0, 1, 15, 16, 15);
    private final String style;

    public ExitDoorBlock(String style, Properties props) {
        super(props);
        this.style = style;
    }

    public String style() { return style; }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    /** 門板比牆面內縮一格像素，玩家推著門走時身體才會「碰進」門裡（見 entityInside）。外觀不變。 */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return PUSH; }

    /** 面對著門走過去就會進去；只是貼著牆擦過不會。 */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof ServerPlayer sp) || sp.isSpectator() || sp.isOnPortalCooldown()) return;
        double dx = pos.getX() + 0.5 - sp.getX(), dz = pos.getZ() + 0.5 - sp.getZ(), d = Math.sqrt(dx * dx + dz * dz);
        double yaw = Math.toRadians(sp.getYRot());
        if (d > 1e-3 && (-Math.sin(yaw) * dx + Math.cos(yaw) * dz) / d < 0.7) return;
        if (exit(level, pos) == null) {
            // 鎖著：每兩秒才提示一次
            if (level.getGameTime() % 40 == 0) enter(level, pos, sp);
        } else enter(level, pos, sp);
    }

    private LevelGraph.Exit exit(Level level, BlockPos pos) {
        // 同一扇門永遠通往同一個地方
        return LevelGraph.pick(LevelGraph.withStyle(LevelGraph.get(level.dimension()).doors(), style), G.h(0, pos.getX(), pos.getZ(), pos.getY()));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer sp && !sp.isOnPortalCooldown()) enter(level, pos, sp);
        return InteractionResult.CONSUME;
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
