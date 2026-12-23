package dev.backrooms.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 家的外牆：挖不動、炸不開、推不走。看起來是畫的天空，但天光照得進來（天花板才會是亮的，菜才長得起來）。 */
public class HomeWallBlock extends Block {
    public HomeWallBlock(Properties p) { super(p); }

    @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos pos) { return true; }
    @Override protected int getLightBlock(BlockState s, BlockGetter l, BlockPos pos) { return 0; }
}
