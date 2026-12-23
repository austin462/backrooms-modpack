package dev.backrooms.block;

import dev.backrooms.Home;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** 歸途錨：右鍵把這裡設成家。 */
public class HomeAnchorBlock extends Block {
    public HomeAnchorBlock(Properties p) { super(p); }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (p instanceof ServerPlayer sp) Home.set(sp, pos);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
