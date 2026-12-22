package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 18「回憶」（依 Wiki 文字）：
 * - 像 2–5 歲時的記憶：幼兒園、日托所、兒童臥室、遊樂場；極少數是空的
 * - Wiki 沒寫尺寸。這裡照「兩三歲的眼睛」去蓋：房間 43 格見方、18 格高，桌子比人高、床像一座平台、積木一塊三格——
 *   所有東西都太大了，而且一個小孩都沒有
 * 出口：轉身離開（閾界）→ Level 19
 */
public class Level18Layout extends RoomsLayout {
    enum Kind { CLASSROOM, NAP_ROOM, BEDROOM, PLAYGROUND, EMPTY }
    static final Block[] WALLS = { Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.PINK_TERRACOTTA, Blocks.YELLOW_TERRACOTTA, Blocks.LIME_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA };
    static final Block[] TOYS = { Blocks.RED_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.LIME_CONCRETE, Blocks.ORANGE_CONCRETE, Blocks.PURPLE_CONCRETE };
    static final Block[] RUGS = { Blocks.RED_CARPET, Blocks.BLUE_CARPET, Blocks.YELLOW_CARPET, Blocks.LIME_CARPET };
    final BlockState birch = Blocks.BIRCH_PLANKS.defaultBlockState(), log = Blocks.STRIPPED_BIRCH_WOOD.defaultBlockState();

    public Level18Layout() {
        super("level_18", 44, 18, ModBlocks.st(ModBlocks.FOAM_MAT), Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(),
                ModBlocks.st(ModBlocks.CEILING_TILE), ModBlocks.st(ModBlocks.FLUORESCENT_LIGHT));
        openChance = 0.85; missingChance = 0.08; lightStep = 11; lightChance = 0.55; doorChance = 0; chestChance = 0.2;
        atriumChance = 0.35; storeys = 4;   // 挑空：四層一模一樣的空教室走廊
    }

    Kind kind(long seed, int cx, int cz) {
        double r = u(seed, cx, cz, 40);
        return r < 0.28 ? Kind.CLASSROOM : r < 0.48 ? Kind.NAP_ROOM : r < 0.66 ? Kind.BEDROOM : r < 0.9 ? Kind.PLAYGROUND : Kind.EMPTY;
    }

    @Override
    protected BlockState wallAt(int x, int y, int z, long seed, long segment) {
        if (y <= F + 2) return Blocks.WHITE_TERRACOTTA.defaultBlockState();
        if ((segment & 1) == 0) return ModBlocks.st(ModBlocks.NURSERY_WALLPAPER);
        return WALLS[(int) Math.floorMod(segment, (long) WALLS.length)].defaultBlockState();
    }

    @Override
    protected void decorate(Writer w, int x, int z, int ox, int oz, int cx, int cz, long seed) {
        long room = h(seed, cx, cz, 41);
        switch (kind(seed, cx, cz)) {
            case CLASSROOM -> {
                w.set(x, F, z, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
                if (oz == 1 && ox >= 6 && ox <= 14) w.fill(x, F + 5, F + 11, z, Blocks.BLACK_CONCRETE.defaultBlockState());      // 黑板
                else if (oz >= 14 && ox >= 6 && ox < 38 && oz < 40) {                     // 比你還高的桌子，椅子也是
                    int a = fm(ox - 6, 16), c = fm(oz - 14, 13);
                    boolean table = a < 9 && c < 6, leg = (a == 0 || a == 8) && (c == 0 || c == 5);
                    if (leg) w.fill(x, F + 1, F + 4, z, log);
                    if (table) w.set(x, F + 5, z, birch);
                    int ca = a - 3, cc = c - 7;
                    if (ca >= 0 && ca < 3 && cc >= 0 && cc < 3) {
                        if ((ca != 1 && cc != 1)) w.fill(x, F + 1, F + 2, z, log);
                        w.set(x, F + 3, z, birch);
                        if (cc == 2) w.fill(x, F + 4, F + 6, z, birch);
                    }
                } else toys(w, x, z, seed, 0.02);
            }
            case NAP_ROOM -> {   // 午睡室：幾十張小床墊，每一張都鋪得好好的
                if (fm(ox, 6) >= 2 && fm(ox, 6) <= 3 && fm(oz, 8) >= 2 && fm(oz, 8) <= 5 && ox > 3 && ox < 40 && oz > 3 && oz < 40)
                    w.set(x, F + 1, z, RUGS[(int) Math.floorMod(room + fd(ox, 6) + fd(oz, 8), (long) RUGS.length)].defaultBlockState());
            }
            case BEDROOM -> {    // 兒童臥室：床是一座平台
                w.set(x, F, z, Blocks.OAK_PLANKS.defaultBlockState());
                if (ox >= 4 && ox <= 14 && oz >= 3 && oz <= 23) {
                    if (oz == 3) { w.fill(x, F + 1, F + 9, z, birch); return; }
                    if ((ox == 4 || ox == 14) && oz == 23) { w.fill(x, F + 1, F + 5, z, log); return; }
                    w.set(x, F + 3, z, birch);
                    w.set(x, F + 4, z, (oz < 9 ? Blocks.WHITE_WOOL : Blocks.LIGHT_BLUE_WOOL).defaultBlockState());
                    if (oz >= 5 && oz <= 7 && ox >= 6 && ox <= 12) w.set(x, F + 5, z, Blocks.WHITE_WOOL.defaultBlockState());
                } else if (ox >= 20 && ox <= 36 && oz >= 16 && oz <= 32) {
                    w.set(x, F + 1, z, Blocks.YELLOW_CARPET.defaultBlockState());
                    if (ox == 28 && oz == 24 && (room & 3) == 0) { w.set(x, F + 1, z, Blocks.LIME_WOOL.defaultBlockState()); w.set(x, F + 2, z, Blocks.GREEN_WOOL.defaultBlockState()); }  // 毛絨恐龍玩偶
                } else toys(w, x, z, seed, 0.12);
            }
            case PLAYGROUND -> {   // 室內遊樂場：天花板畫成天空
                w.set(x, F, z, ox >= 24 && oz >= 24 ? Blocks.SAND.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
                w.set(x, F + 18, z, ox == 22 && oz == 22 ? Blocks.GLOWSTONE.defaultBlockState()
                        : u(seed, fd(x, 4), fd(z, 3), 48) < 0.2 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
                if (ox >= 6 && ox <= 9 && oz >= 5 && oz <= 22) {   // 巨大的溜滑梯
                    int s = oz - 8;
                    boolean side = ox == 6 || ox == 9;
                    if (s < 0) {
                        if (ox == 7 && oz == 5) { w.fill(x, F + 1, F + 12, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH)); return; }
                        w.set(x, F + 12, z, TOYS[0].defaultBlockState());
                        if (oz == 6) w.fill(x, F + 1, F + 11, z, TOYS[0].defaultBlockState());
                    } else if (s < 12) {
                        w.set(x, F + 12 - s, z, side ? TOYS[2].defaultBlockState() : Blocks.QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                        if (side) w.set(x, F + 13 - s, z, TOYS[2].defaultBlockState());
                    }
                } else if (oz == 12 && ox >= 18 && ox <= 38) {     // 一整排鞦韆
                    int a = fm(ox - 18, 5);
                    if (ox == 18 || ox == 38) w.fill(x, F + 1, F + 11, z, TOYS[1].defaultBlockState()); else w.set(x, F + 11, z, TOYS[1].defaultBlockState());
                    if (a == 2 || a == 3) { if (a == 2) w.fill(x, F + 3, F + 10, z, Blocks.CHAIN.defaultBlockState()); w.set(x, F + 2, z, Blocks.OAK_SLAB.defaultBlockState()); }
                }
            }
            case EMPTY -> w.set(x, F, z, Blocks.WHITE_CONCRETE.defaultBlockState());   // 沒有這種記憶的人看到的空房間
        }
    }

    /** 三格見方的積木，有的疊起來。 */
    void toys(Writer w, int x, int z, long seed, double p) {
        int bx = fd(x, 4), bz = fd(z, 4);
        if (fm(x, 4) == 3 || fm(z, 4) == 3 || u(seed, bx, bz, 46) >= p) return;
        for (int i = 0; i <= ri(seed, bx, bz, 49, 3); i++) w.fill(x, F + 1 + i * 3, F + 3 + i * 3, z, TOYS[ri(seed, bx, bz, 47 + i * 5, TOYS.length)].defaultBlockState());
    }
}
