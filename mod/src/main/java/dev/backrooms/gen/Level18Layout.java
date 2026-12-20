package dev.backrooms.gen;

import dev.backrooms.ModBlocks;

import static dev.backrooms.gen.G.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.core.Direction.Axis;

/**
 * Level 18「回憶」（依 Wiki 描述）：
 * - 看起來和 2-5 歲時的童年記憶相似；最常見的是幼兒園或日托所
 * - 兩者都不存在時，像兒童臥室、教室或遊樂場；極少數時候只是空的空間
 * - 能重新喚醒被遺忘的記憶；有一隻毛絨恐龍在層級裡四處遊蕩（這裡是放在角落的毛絨恐龍玩偶）
 * 出口：轉身離開（閾界）→ Level 19
 */
public class Level18Layout extends RoomsLayout {
    enum Kind { CLASSROOM, NAP_ROOM, BEDROOM, PLAYGROUND, EMPTY }
    static final Block[] WALLS = { Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.PINK_TERRACOTTA, Blocks.YELLOW_TERRACOTTA,
            Blocks.LIME_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA };
    static final Block[] TOYS = { Blocks.RED_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.LIME_CONCRETE,
            Blocks.ORANGE_CONCRETE, Blocks.PURPLE_CONCRETE };
    static final Block[] RUGS = { Blocks.RED_CARPET, Blocks.BLUE_CARPET, Blocks.YELLOW_CARPET, Blocks.LIME_CARPET };

    public Level18Layout() {
        super("level_18", 11, 4, ModBlocks.st(ModBlocks.FOAM_MAT), Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(),
                ModBlocks.st(ModBlocks.CEILING_TILE), ModBlocks.st(ModBlocks.FLUORESCENT_LIGHT));
        openChance = 0.75; missingChance = 0.12; lightStep = 5; lightChance = 0.9; doorChance = 0; chestChance = 0.02;
    }

    Kind kind(long seed, int cx, int cz) {
        double r = u(seed, cx, cz, 40);
        return r < 0.32 ? Kind.CLASSROOM : r < 0.52 ? Kind.NAP_ROOM : r < 0.72 ? Kind.BEDROOM : r < 0.95 ? Kind.PLAYGROUND : Kind.EMPTY;
    }

    @Override
    protected BlockState wallAt(int x, int y, int z, long seed, long segment) {
        if (y == F + 1) return Blocks.WHITE_TERRACOTTA.defaultBlockState();
        if ((segment & 1) == 0) return ModBlocks.st(ModBlocks.NURSERY_WALLPAPER);
        return WALLS[(int) Math.floorMod(segment, (long) WALLS.length)].defaultBlockState();
    }

    @Override
    protected void decorate(Writer w, int x, int z, int ox, int oz, int cx, int cz, long seed) {
        Kind k = kind(seed, cx, cz);
        long room = h(seed, cx, cz, 41);
        switch (k) {
            case CLASSROOM -> {
                w.set(x, F, z, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
                if (oz == 1 && ox >= 3 && ox <= 7) w.fill(x, F + 2, F + 3, z, Blocks.BLACK_CONCRETE.defaultBlockState()); // 黑板
                else if ((ox == 3 || ox == 7) && (oz == 4 || oz == 7)) {               // 小桌子
                    w.set(x, F + 1, z, Blocks.BIRCH_FENCE.defaultBlockState());
                    w.set(x, F + 2, z, Blocks.BIRCH_PRESSURE_PLATE.defaultBlockState());
                } else if ((ox == 2 || ox == 4 || ox == 6 || ox == 8) && (oz == 4 || oz == 7)) {   // 小椅子
                    w.set(x, F + 1, z, Blocks.BIRCH_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                } else if (ox == 9 && oz == 9 && u(seed, x, z, 42) < 0.5) {
                    w.set(x, F + 1, z, TOYS[ri(seed, x, z, 43, TOYS.length)].defaultBlockState());  // 積木
                    w.set(x, F + 2, z, TOYS[ri(seed, x, z, 44, TOYS.length)].defaultBlockState());
                }
            }
            case NAP_ROOM -> {   // 日托所的午睡室：一排排小床墊
                w.set(x, F, z, ModBlocks.st(ModBlocks.FOAM_MAT));
                if (ox % 2 == 0 && oz >= 2 && oz <= 8 && oz % 3 != 1) w.set(x, F + 1, z, RUGS[(int) Math.floorMod(room + ox, (long) RUGS.length)].defaultBlockState());
            }
            case BEDROOM -> {    // 兒童臥室
                w.set(x, F, z, Blocks.OAK_PLANKS.defaultBlockState());
                if (ox == 2 && (oz == 2 || oz == 3)) {
                    w.set(x, F + 1, z, Blocks.LIGHT_BLUE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH)
                            .setValue(BedBlock.PART, oz == 2 ? BedPart.HEAD : BedPart.FOOT));
                } else if (ox >= 4 && ox <= 7 && oz >= 4 && oz <= 7) {
                    w.set(x, F + 1, z, Blocks.YELLOW_CARPET.defaultBlockState());
                } else if (ox == 9 && oz == 2) {
                    w.set(x, F + 1, z, Blocks.BOOKSHELF.defaultBlockState());
                } else if (ox == 8 && oz == 8 && u(seed, room, 0, 45) < 0.35) {
                    // 毛絨恐龍玩偶
                    w.set(x, F + 1, z, Blocks.LIME_WOOL.defaultBlockState());
                    w.set(x, F + 2, z, Blocks.GREEN_WOOL.defaultBlockState());
                } else if (u(seed, x, z, 46) < 0.03) {
                    w.set(x, F + 1, z, TOYS[ri(seed, x, z, 47, TOYS.length)].defaultBlockState());
                }
            }
            case PLAYGROUND -> {   // 室內遊樂場：草地、沙坑、溜滑梯、鞦韆，天花板畫成天空
                w.set(x, F, z, ox >= 6 && oz >= 6 ? Blocks.SAND.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
                w.set(x, F + 4, z, (ox == 5 && oz == 5) ? Blocks.GLOWSTONE.defaultBlockState() : Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
                if (ox == 2 && oz >= 2 && oz <= 5) {   // 溜滑梯
                    int step = oz - 2;
                    if (step < 3) w.set(x, F + 3 - step, z, Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                    else w.set(x, F + 1, z, Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState());
                    if (step == 0) { w.set(x, F + 1, z, Blocks.RED_CONCRETE.defaultBlockState()); w.set(x, F + 2, z, Blocks.RED_CONCRETE.defaultBlockState()); }
                } else if (ox == 8 && (oz == 2 || oz == 4)) {   // 鞦韆架
                    w.fill(x, F + 1, F + 3, z, Blocks.OAK_FENCE.defaultBlockState());
                } else if (ox == 8 && oz == 3) {
                    w.set(x, F + 3, z, Blocks.OAK_FENCE.defaultBlockState());
                    w.set(x, F + 2, z, Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Axis.Y));
                    w.set(x, F + 1, z, Blocks.OAK_PRESSURE_PLATE.defaultBlockState());
                }
            }
            case EMPTY -> w.set(x, F, z, Blocks.WHITE_CONCRETE.defaultBlockState());   // 沒有這種記憶的人看到的空房間
        }
    }
}
