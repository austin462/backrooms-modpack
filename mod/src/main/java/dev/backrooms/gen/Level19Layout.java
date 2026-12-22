package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 19「閣樓骨架」（依 Wiki 文字與照片）：
 * - 斜屋頂的木椽、椽與椽之間塞著粉紅色隔熱棉；沒有任何光源，只有地板縫隙裡透出溫暖的橙光
 * - 積滿灰塵的療養院家具
 * - 巨構：一條閣樓 46 格寬，屋脊離地 34 格，沿 x 方向沒有盡頭；每 64 格有一道老虎窗的缺口，通到隔壁同樣的閣樓
 * 出口：溫暖的光芒；破損的門有極小機率通往 Level 20
 */
public class Level19Layout implements Layout {
    static final int F = FLOOR, BAY = 47, RIDGE = F + 34, TOP = RIDGE + 3;
    static final String ID = "level_19";
    final BlockState boards = ModBlocks.st(ModBlocks.ATTIC_PLANKS);
    final BlockState pink = ModBlocks.st(ModBlocks.INSULATION);
    final BlockState beam = Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState();
    final BlockState glow = Blocks.SHROOMLIGHT.defaultBlockState();
    final BlockState dust = Blocks.WHITE_CARPET.defaultBlockState();

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int oz = fm(z, BAY), mid = BAY / 2, slope = Math.min(oz, BAY - 1 - oz), bay = fd(z, BAY);   // 0 屋簷 .. 23 屋脊
        int ox = fm(x, 64);
        boolean dormer = Math.abs(ox - 32) <= 3;
        int under = F + 5 + slope * 29 / mid;                       // 屋面下緣
        if (dormer) under = Math.max(under, F + 13);
        w.set(x, F - 2, z, boards);
        // 地板縫：一條一條的橙光，走了很久才會遇到一片
        boolean strip = slope >= 6 && u(seed, fd(x, 48), bay * 8 + fd(oz, 6), 2) < 0.22 && fm(oz, 6) == 3 && fm(x, 48) > 6 && fm(x, 48) < 30;
        boolean gap = strip && u(seed, x, z, 1) < 0.7;
        w.set(x, F - 1, z, gap ? glow : boards);
        w.set(x, F, z, gap ? Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP) : boards);
        w.fill(x, under, TOP, z, pink);
        boolean rafter = fm(x, 6) == 0;
        if (rafter && !dormer) w.fill(x, under - 1, under, z, beam);           // 屋椽
        if (slope == mid) w.fill(x, under - 1, under, z, beam);                 // 屋脊
        if (slope == 0 && !dormer) { w.fill(x, F + 1, under, z, boards); return; }
        // 每 24 格一組大桁架：橫樑加兩根柱子
        if (fm(x, 24) == 0 && !dormer) {
            if (F + 20 < under) w.fill(x, F + 19, F + 20, z, beam);
            if (slope == 12 || slope == mid && under > F + 20) w.fill(x, slope == mid ? F + 21 : F + 1, under - 1, z, beam);
        }
        if (slope == 1 && !dormer) {
            double r = u(seed, x, z, 4);
            if (r < 0.10) w.set(x, F + 1, z, Blocks.BARREL.defaultBlockState());
            else if (r < 0.16) w.fill(x, F + 1, F + 2, z, Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState());
            else if (r < 0.165) w.chest(x, F + 1, z, oz < mid ? Direction.SOUTH : Direction.NORTH, h(seed, x, z, 5));
            return;
        }
        if (dormer && slope == 0 && ox == 35 && u(seed, x, bay, 6) < 0.15) {
            BlockState door = Exits.styled(ID, "wooden");
            if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.fill(x, F + 3, under, z, boards); }
        }
        if (!gap && under - F > 6 && u(seed, x, z, 3) < 0.004) w.set(x, under - 1, z, Blocks.COBWEB.defaultBlockState());
        // 孤零零的家具
        if (!gap && fm(x, 32) == 16 && slope == 16 && u(seed, x, z, 8) < 0.6) furniture(w, x, z, seed);
    }

    void furniture(Writer w, int x, int z, long seed) {
        switch (ri(seed, x, z, 7, 5)) {
            case 0 -> { w.set(x, F + 1, z, Blocks.SPRUCE_FENCE.defaultBlockState()); w.set(x, F + 2, z, dust); }
            case 1 -> w.set(x, F + 1, z, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
            case 2 -> w.fill(x, F + 1, F + 2, z, Blocks.BOOKSHELF.defaultBlockState());
            case 3 -> { w.set(x, F + 1, z, Blocks.BARREL.defaultBlockState()); w.set(x, F + 2, z, dust); }
            default -> { w.fill(x, F + 1, F + 2, z, Blocks.WHITE_WOOL.defaultBlockState()); w.set(x, F + 3, z, dust); }   // 蓋著白布、跟人一樣高的東西
        }
    }
}
