package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 17（依 Wiki 文字與照片）：一艘沒有外面的船。
 * - 217 條標準橫向通道，每條 42 個隔間：通道筆直，每 14 格一道橢圓形的水密門，一道套一道看不到底；頭頂是電纜，地板反光發黃
 * - 甲板一層疊一層：這裡是七層，每層 12 格高
 * - 巨構：貨艙，跨過整艘船的高度，96 格長、80 格高的空鋼殼，四周只有一圈圈窄走道；引擎早就停了
 */
public class Level17Layout implements Layout {
    static final int F = FLOOR, STORY = 12, DECKS = 7, ROOF = F + STORY * DECKS, PZ = 30, RIB = 14, REGION = 210;
    static final String ID = "level_17";
    enum Room { BERTH, GALLEY, RADIO, ENGINEERING, STORE, EMPTY }

    final BlockState deck = ModBlocks.st(ModBlocks.DECK_PLATE);
    final BlockState bulkhead = ModBlocks.st(ModBlocks.BULKHEAD_STEEL);
    final BlockState yellow = Blocks.YELLOW_TERRACOTTA.defaultBlockState();
    final BlockState steel = Blocks.IRON_BLOCK.defaultBlockState();
    final BlockState gray = Blocks.GRAY_CONCRETE.defaultBlockState();
    final BlockState pipes = ModBlocks.RUSTY_PIPES.get().defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState bars = Blocks.IRON_BARS.defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    /** 貨艙：x 方向 98 格，z 方向兩條通道之間（60 格 - 通道）。 */
    boolean hold(long seed, int x, int z) {
        int lx = fm(x, REGION), lz = fm(z, PZ * 4);
        return lx >= 56 && lx < 154 && lz >= PZ && lz < PZ * 3 && u(seed, fd(x, REGION), fd(z, PZ * 4), 30) < 0.5;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        w.set(x, F - 1, z, steel);
        w.set(x, F, z, deck);
        w.fill(x, ROOF, ROOF + 1, z, gray);
        if (hold(seed, x, z)) { holdColumn(w, x, z, seed); return; }
        boolean rim = hold(seed, x + 1, z) || hold(seed, x - 1, z) || hold(seed, x, z + 1) || hold(seed, x, z - 1);
        int oz = fm(z, PZ), pz = fd(z, PZ);
        for (int k = 0; k < DECKS; k++) {
            int b = F + k * STORY;
            if (k > 0) { w.set(x, b - 1, z, gray); w.set(x, b, z, deck); }
            if (oz < 7) passage(w, x, z, oz - 3, pz, b, k, seed);
            else {
                boolean north = oz < 19;                     // 每條通道兩側各一排隔間
                int c = north ? oz - 7 : 29 - oz;            // 0..11 / 0..10
                compartment(w, x, z, fm(x, RIB), c, north ? 11 : 10, north, b, h(seed, fd(x, RIB), pz * 2 + (north ? 0 : 1), 40 + k), seed);
            }
            if (rim && !(oz < 7 && Math.abs(oz - 3) <= 1)) w.fill(x, hatch(x) ? b + 6 : b + 1, b + STORY - 1, z, bulkhead);
        }
        // 甲板之間的直梯：每 70 格一座，貼著通道邊
        if (oz == 6 && fm(x, 70) == 6) w.fill(x, F + 1, ROOF - STORY + 1, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
    }

    /** 貨艙兩側的艙房：門直接開在環艙走道上。 */
    static boolean hatch(int x) { int a = fm(x, RIB); return a == 7 || a == 8; }

    /** 通道：7 格寬，中線 s = 0。 */
    void passage(Writer w, int x, int z, int s, int pz, int b, int k, long seed) {
        int ox = fm(x, RIB), top = b + STORY - 1, a = Math.abs(s);
        long sector = h(seed, fd(x, RIB), pz, 1 + k);
        if (a <= 1) w.set(x, b, z, yellow);
        if (ox == 0 || ox == 1) {     // 水密門：厚鋼艙壁上一個橢圓形的洞
            for (int y = b + 1; y < top; y++) {
                double ey = (y - b - 4) / 4.2, ex = s / 2.3;
                boolean hole = ex * ex + ey * ey <= 1 || (a <= 1 && y <= b + 3);
                if (!hole) w.set(x, y, z, ox == 0 ? steel : bulkhead);
            }
            if (ox == 0 && a <= 1 && u(seed, sector, 0, 3) < 0.02) {
                BlockState exit = Exits.styled(ID, "metal");
                if (exit != null && s == 0) { w.fill(x, b + 1, b + 2, z, exit); w.fill(x, b + 3, b + 8, z, steel); }
                else if (exit != null) w.fill(x, b + 1, b + 8, z, steel);
            }
            return;
        }
        boolean dead = u(seed, fd(x, 84), pz, 50 + k) < 0.4;
        if (a == 2) w.fill(x, top - 2, top - 1, z, pipes);               // 電纜與管線
        else if (a == 3) w.set(x, top - 1, z, pipes);
        if (s == 0 && ox == 7 && !dead) { w.set(x, top - 1, z, bulb); w.set(x, b + 6, z, glow(11)); }
        double r = u(seed, sector, 0, 4);
        if (r < 0.05 && u(seed, x, z, 5) < 0.25) w.set(x, b, z, Blocks.BLACKSTONE.defaultBlockState());               // 深水炸彈的損壞
        else if (r < 0.1 && u(seed, x, z, 6) < 0.15) w.set(x, b + 1, z, Blocks.BLACK_CARPET.defaultBlockState());     // 凝固的油
        else if (r < 0.14) w.set(x, b, z, Blocks.PACKED_ICE.defaultBlockState());                                      // 溫度明顯下降
    }

    void compartment(Writer w, int x, int z, int a, int c, int back, boolean north, int b, long unit, long seed) {
        Room kind = Room.values()[(int) Math.floorMod(unit, (long) Room.values().length)];
        int top = b + STORY - 1;
        if (a == 0 || c == 0 || c == back) {
            w.fill(x, b + 1, top - 1, z, (unit >>> 8 & 0xF) == 3 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : bulkhead);  // 刻滿字的艙壁
            if (c == 0 && (a == 7 || a == 8)) w.fill(x, b + 1, b + 5, z, air);
            else if (c == 0 && (a == 3 || a == 12)) w.set(x, b + 6, z, Blocks.BLACK_STAINED_GLASS.defaultBlockState());   // 舷窗
            return;
        }
        if (a == 7 && c == 5 && (unit >>> 12 & 3) == 0) w.set(x, top - 1, z, bulb);
        Direction toBack = north ? Direction.SOUTH : Direction.NORTH;
        switch (kind) {
            case BERTH -> {     // 營房：四層的吊床架，全空
                if (fm(a, 4) == 2 && c >= 3 && c <= 8) for (int y = b + 2; y <= b + 8; y += 2)
                    w.set(x, y, z, Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
                else if (fm(a, 4) == 2 && (c == 2 || c == 9)) w.fill(x, b + 1, b + 8, z, bars);
                else if (a == 12 && c == 9 && (unit >>> 16 & 3) == 0) w.chest(x, b + 1, z, Direction.WEST, h(seed, x, z, 7));
            }
            case GALLEY -> {
                if (c == back - 1 && a > 2) w.set(x, b + 1, z, fm(a, 4) == 0 ? Blocks.SMOKER.defaultBlockState().setValue(FurnaceBlock.FACING, toBack.getOpposite())
                        : fm(a, 4) == 2 ? Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3) : steel);
                else if ((c == 4 || c == 6) && a > 2 && a < 12) w.set(x, b + 1, z, Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
            }
            case RADIO -> {
                if (c == back - 1 && a > 2) { w.set(x, b + 1, z, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    w.set(x, b + 2, z, a % 2 == 0 ? Blocks.NOTE_BLOCK.defaultBlockState() : Blocks.DAYLIGHT_DETECTOR.defaultBlockState()); }
            }
            case ENGINEERING -> {
                if (c >= 4 && c <= 8 && a >= 3 && a <= 11 && a != 7) w.fill(x, b + 1, b + 5, z, (a + c) % 4 == 0 ? Blocks.BLAST_FURNACE.defaultBlockState() : steel);
                if (a == 5 || a == 9) w.set(x, top - 2, z, pipes);
            }
            case STORE -> {
                if (c == back - 1 && a > 2) w.fill(x, b + 1, b + 1 + (int) (u(seed, x, z, 9) * 6), z, Blocks.BARREL.defaultBlockState());
                else if (c == back - 2 && a == 12 && (unit >>> 16 & 3) == 0) w.chest(x, b + 1, z, Direction.WEST, h(seed, x, z, 8));
            }
            case EMPTY -> { }
        }
    }

    void holdColumn(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION) - 56, lz = fm(z, PZ * 4) - PZ, nx = 98, nz = PZ * 2;
        int dx = Math.min(lx, nx - 1 - lx), dz = Math.min(lz, nz - 1 - lz), d = Math.min(dx, dz);
        if (d == 0) {
            w.fill(x, F + 1, ROOF - 1, z, bulkhead);
            for (int k = 0; k < DECKS; k++) if (dz == 0 && dx > 0 && hatch(x)) w.fill(x, F + k * STORY + 1, F + k * STORY + 5, z, air);
            for (int k = 0; k < DECKS; k++) if (dx == 0 && Math.abs(fm(z, PZ) - 3) <= 1) w.fill(x, F + k * STORY + 1, F + k * STORY + 5, z, air);
            return;
        }
        for (int k = 1; k < DECKS; k++) {
            int y = F + k * STORY;
            if (d <= 7) { w.set(x, y, z, ModBlocks.st(ModBlocks.METAL_GRATING)); if (d == 7) w.set(x, y + 1, z, bars); }
            // 只有兩層有跨過去的橋：和通道同一條線
            else if ((k == 2 || k == 5) && Math.abs(fm(z, PZ) - 3) <= 1) w.set(x, y, z, ModBlocks.st(ModBlocks.METAL_GRATING));
        }
        if (fm(lx, 14) == 0 && d <= 1) w.fill(x, F + 1, ROOF - 1, z, steel);     // 船肋
        if (d == 1 && dz == 1 && fm(lx, 28) == 14) w.fill(x, F + 1, ROOF - STORY + 1, z, Blocks.LADDER.defaultBlockState()
                .setValue(LadderBlock.FACING, lz == 1 ? Direction.SOUTH : Direction.NORTH));
        // 每一層環艙走道的壁燈：遠處一點一點的，才看得出艙有多大
        if (d == 1) for (int k = 0; k < DECKS; k++) if (fm(lx + lz, 14) == 7 && u(seed, x * 7L + k, z, 32) < 0.45) w.set(x, F + k * STORY + 6, z, bulb);
        if (fm(lx, 28) == 14 && fm(lz, 28) == 14 && u(seed, x, z, 31) < 0.7) { w.fill(x, ROOF - 14, ROOF - 1, z, Blocks.CHAIN.defaultBlockState()); w.set(x, ROOF - 15, z, bulb); }
    }
}
