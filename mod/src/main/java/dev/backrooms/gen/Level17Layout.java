package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * Level 17「平面 #17／航空母艦」（依 Wiki 描述）：
 * - 由一條條二十世紀早期至中期的標準橫向通道組成，每條結構相同，只有衛生、維護、佔用不同
 * - 每段通道兩側是隔間，配備海軍艦艇該有的設施：營房、廚房、通訊中心、工程站
 * - 每段通道由一扇加固艙壁門隔開（極少數是通往 Level 18 的出口）
 * - 有些區段有爆炸損壞、凝固的油寫成的字跡、刻滿牆壁的數學公式、溫度明顯下降
 */
public class Level17Layout implements Layout {
    static final int F = FLOOR, CEIL = F + 4, PZ = 17, ROOMW = 8, SECTION = 48;
    static final String ID = "level_17";
    enum Room { BERTH, GALLEY, RADIO, ENGINEERING, STORE }

    final BlockState deck = ModBlocks.st(ModBlocks.DECK_PLATE);
    final BlockState bulkhead = ModBlocks.st(ModBlocks.BULKHEAD_STEEL);
    final BlockState steel = Blocks.IRON_BLOCK.defaultBlockState();
    final BlockState gray = Blocks.GRAY_CONCRETE.defaultBlockState();
    final BlockState pipes = ModBlocks.RUSTY_PIPES.get().defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int oz = fm(z, PZ), pz = fd(z, PZ), sx = fd(x, SECTION), ox = fm(x, SECTION);
        long sector = h(seed, sx, pz, 1);
        w.set(x, F - 1, z, steel);
        w.set(x, F, z, deck);
        w.fill(x, CEIL, CEIL + 1, z, gray);
        if (oz <= 2) { passage(w, x, z, oz, ox, sector, seed); return; }
        // 隔間：oz 3..9 屬於這條通道（北側），10..16 屬於下一條通道（南側）
        boolean north = oz <= 9;
        int c = north ? oz - 3 : 16 - oz;          // 0 = 靠通道的牆, 6 = 背牆
        int rx = fd(x, ROOMW), a = fm(x, ROOMW);
        long unit = h(seed, rx, pz * 2 + (north ? 0 : 1), 2);
        compartment(w, x, z, a, c, north, unit, seed);
    }

    void passage(Writer w, int x, int z, int oz, int ox, long sector, long seed) {
        if (oz != 1) w.set(x, CEIL - 1, z, pipes);                      // 天花板兩側的管線
        if (oz == 1 && fm(x, 6) == 0) w.set(x, CEIL - 1, z, bulb);
        // 加固艙壁門：每 48 格一道
        if (ox == 0) {
            w.fill(x, F + 1, CEIL - 1, z, steel);
            if (oz == 1) {
                BlockState exit = u(seed, sector, 0, 3) < 0.04 ? Exits.styled(ID, "metal") : null;
                if (exit != null) w.fill(x, F + 1, F + 2, z, exit);
                else w.fill(x, F + 1, F + 2, z, air);
            }
            return;
        }
        if (ox == 1 && oz != 1) w.fill(x, F + 1, CEIL - 1, z, steel);   // 門框
        double r = u(seed, sector, 0, 4);
        if (r < 0.06 && u(seed, x, z, 5) < 0.25) w.set(x, F, z, Blocks.BLACKSTONE.defaultBlockState());          // 爆炸損壞
        else if (r < 0.12 && u(seed, x, z, 6) < 0.15) w.set(x, F + 1, z, Blocks.BLACK_CARPET.defaultBlockState()); // 凝固的油
        else if (r < 0.16) w.set(x, F, z, Blocks.PACKED_ICE.defaultBlockState());                                   // 溫度明顯下降
    }

    /** 隔間：8 x 7，門開在靠通道那面牆的中間。 */
    void compartment(Writer w, int x, int z, int a, int c, boolean north, long unit, long seed) {
        Room kind = Room.values()[(int) Math.floorMod(unit, (long) Room.values().length)];
        boolean wall = a == 0 || c == 0 || c == 6;
        if (wall) {
            BlockState mat = (unit & 0xF) == 3 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : bulkhead;  // 刻滿公式的艙壁
            w.fill(x, F + 1, CEIL - 1, z, mat);
            if (c == 0 && a == 4) {
                Direction toPassage = north ? Direction.NORTH : Direction.SOUTH;
                w.set(x, F + 1, z, air);
                w.set(x, F + 2, z, air);
                // 艙門開著的鐵活板門
                w.set(x, F + 3, z, Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, toPassage)
                        .setValue(TrapDoorBlock.HALF, Half.TOP));
            }
            return;
        }
        if (a == 4 && c == 3) w.set(x, CEIL, z, bulb);
        Direction back = north ? Direction.SOUTH : Direction.NORTH;
        switch (kind) {
            case BERTH -> {   // 營房：上下舖
                if ((a == 2 || a == 6) && (c == 4 || c == 5)) {
                    BlockState bed = Blocks.GRAY_BED.defaultBlockState().setValue(BedBlock.FACING, back)
                            .setValue(BedBlock.PART, c == 5 ? BedPart.HEAD : BedPart.FOOT);
                    w.set(x, F + 1, z, bed);
                    w.set(x, F + 2, z, Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP));
                } else if (a == 7 && c == 5 && (unit & 0x30) == 0) w.chest(x, F + 1, z, Direction.WEST, h(seed, x, z, 7));
            }
            case GALLEY -> {
                if (c == 5 && a > 1) w.set(x, F + 1, z, switch (a) {
                    case 2 -> Blocks.SMOKER.defaultBlockState().setValue(FurnaceBlock.FACING, north ? Direction.NORTH : Direction.SOUTH);
                    case 3 -> Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
                    case 5 -> Blocks.BARREL.defaultBlockState();
                    default -> steel;
                });
                else if (c == 2 && a > 1 && a < 7) w.set(x, F + 1, z, Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
            }
            case RADIO -> {
                if (c == 5 && a > 1) {
                    w.set(x, F + 1, z, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    w.set(x, F + 2, z, a % 2 == 0 ? Blocks.NOTE_BLOCK.defaultBlockState() : Blocks.DAYLIGHT_DETECTOR.defaultBlockState());
                }
            }
            case ENGINEERING -> {
                if (c >= 3 && c <= 5 && a >= 2 && a <= 6) w.fill(x, F + 1, F + 2, z, (a + c) % 3 == 0 ? Blocks.BLAST_FURNACE.defaultBlockState() : steel);
                w.set(x, CEIL - 1, z, pipes);
            }
            case STORE -> {
                if (c == 5 && a > 1) w.fill(x, F + 1, F + 2, z, Blocks.BARREL.defaultBlockState());
                else if (c == 4 && a == 6 && (unit & 0x40) == 0) w.chest(x, F + 1, z, Direction.WEST, h(seed, x, z, 8));
            }
        }
    }
}
