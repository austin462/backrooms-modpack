package dev.backrooms.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.backrooms.Noclip;
import dev.backrooms.gen.G;
import dev.backrooms.graph.LevelGraph;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 出口門。門的「樣式」決定它通往哪裡（由層級連結圖設定）。
 * 這一層的連結圖裡沒有這種樣式的門 → 門是鎖著的。
 */
public class ExitDoorBlock extends Block {
    public static final MapCodec<ExitDoorBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("style").forGetter(b -> b.style),
            propertiesCodec()).apply(i, ExitDoorBlock::new));

    private final String style;

    public ExitDoorBlock(String style, Properties props) {
        super(props);
        this.style = style;
    }

    public String style() { return style; }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer sp && !sp.isOnPortalCooldown()) {
            List<LevelGraph.Exit> options = LevelGraph.withStyle(LevelGraph.get(level.dimension()).doors(), style);
            // 同一扇門永遠通往同一個地方
            LevelGraph.Exit exit = LevelGraph.pick(options, G.h(0, pos.getX(), pos.getZ(), pos.getY()));
            if (exit == null) {
                level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1f, 0.8f);
                sp.displayClientMessage(Component.translatable("backrooms.door.locked"), true);
            } else {
                level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.9f);
                Noclip.travel(sp, exit.to(), Noclip.Mode.DOOR);
            }
        }
        return InteractionResult.CONSUME;
    }
}
