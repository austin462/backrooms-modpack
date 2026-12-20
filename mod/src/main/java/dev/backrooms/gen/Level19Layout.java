package dev.backrooms.gen;

import dev.backrooms.ModBlocks;

import static dev.backrooms.gen.G.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.core.Direction.Axis;

/**
 * Level 19「閣樓」（依 Wiki 描述）：
 * - 一個骯髒的舊閣樓，地板嘎嘎作響；無窮無盡、狹小
 * - 蜘蛛網和箱子十分常見，箱子裡幾乎什麼都沒有
 * - 沒有任何「自然」的光源，只被極其微弱的光照亮：地板下面發出美麗、溫暖的橙色光芒
 * - 有一些家具：桌子、箱式凳、書架、沙發，都有種療養院的感覺，積了很多灰塵
 * 出口：「溫暖的光芒將會是你的出口」；破損或被毀壞的門有極小機率通往 Level 20
 *
 * 結構：一排排人字形屋頂的閣樓，沿 x 延伸；每 16 格有一個老虎窗開口，可以穿到隔壁的閣樓。
 */
public class Level19Layout implements Layout {
    static final int F = FLOOR, BAY = 9;
    static final String ID = "level_19";
    final BlockState boards = ModBlocks.st(ModBlocks.ATTIC_PLANKS);
    final BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();
    final BlockState glow = Blocks.SHROOMLIGHT.defaultBlockState();
    final BlockState dust = Blocks.WHITE_CARPET.defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int oz = fm(z, BAY), ox = fm(x, 16), bay = fd(z, BAY);
        int slope = Math.min(oz, BAY - 1 - oz);                 // 0 在屋簷，4 在屋脊
        boolean dormer = ox >= 6 && ox <= 8;                     // 老虎窗：屋頂抬高，穿到隔壁的閣樓
        int top = F + 2 + slope;                                 // 屋頂下緣
        if (dormer) top = Math.max(top, F + 4);
        w.set(x, F - 2, z, roof);
        // 地板：大部分是木板；有些縫隙下面透出溫暖的橙光
        boolean gap = u(seed, x, z, 1) < 0.05 || (fm(x, 23) == 11 && oz == 4 && u(seed, fd(x, 23), bay, 2) < 0.6);
        w.set(x, F - 1, z, gap ? glow : boards);
        w.set(x, F, z, gap ? Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP) : boards);
        // 屋頂：斜面用樓梯，屋脊用木板
        if (slope == BAY / 2 && !dormer) w.set(x, top, z, roof);
        else if (!dormer) w.set(x, top, z, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, oz < BAY / 2 ? Direction.NORTH : Direction.SOUTH).setValue(StairBlock.HALF, Half.TOP));
        else w.set(x, top, z, roof);
        w.fill(x, top + 1, top + 2, z, roof);
        for (int y = top + 3; y <= F + 9; y++) w.set(x, y, z, roof);
        // 每 4 格一根屋椽
        if (fm(x, 4) == 0 && !dormer && slope > 0) w.set(x, top - 1, z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Z));
        if (slope == 0 && !dormer) { w.set(x, F + 1, z, boards); return; }   // 屋簷下的矮牆

        // 蜘蛛網：屋頂下、角落
        if (top - 1 > F + 1 && u(seed, x, z, 3) < 0.06) w.set(x, top - 1, z, Blocks.COBWEB.defaultBlockState());
        if (gap) return;
        double r = u(seed, x, z, 4);
        if (slope == 1 && r < 0.18) {          // 沿著屋簷堆著的箱子
            w.set(x, F + 1, z, r < 0.06 ? Blocks.BARREL.defaultBlockState() : Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState());
            if (r < 0.01) w.chest(x, F + 1, z, oz < BAY / 2 ? Direction.SOUTH : Direction.NORTH, h(seed, x, z, 5));
        } else if (slope >= 2 && !dormer && fm(x, 16) == 12 && oz == 3) {
            furniture(w, x, z, seed);
        } else if (dormer && slope == 0 && ox == 7 && u(seed, x, bay, 6) < 0.01) {
            BlockState door = Exits.styled(ID, "wooden");   // 破損或被毀壞的門（極小機率通往 Level 20）
            if (door != null) w.fill(x, F + 1, F + 2, z, door);
        }
    }

    /** 蓋著灰塵布的療養院家具。 */
    void furniture(Writer w, int x, int z, long seed) {
        switch (ri(seed, x, z, 7, 5)) {
            case 0 -> { w.set(x, F + 1, z, Blocks.SPRUCE_FENCE.defaultBlockState()); w.set(x, F + 2, z, dust); }       // 桌子
            case 1 -> { w.set(x, F + 1, z, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH)); } // 沙發
            case 2 -> { w.set(x, F + 1, z, Blocks.BOOKSHELF.defaultBlockState()); w.set(x, F + 2, z, Blocks.BOOKSHELF.defaultBlockState()); }
            case 3 -> { w.set(x, F + 1, z, Blocks.BARREL.defaultBlockState()); w.set(x, F + 2, z, dust); }              // 箱式凳
            default -> { w.set(x, F + 1, z, Blocks.WHITE_WOOL.defaultBlockState()); w.set(x, F + 2, z, dust); }         // 蓋著白布的東西
        }
    }
}
