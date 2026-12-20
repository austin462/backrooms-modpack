package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 3「發電站」（依 Wiki 描述）：
 * - 又長又暗、曲折狹窄的走廊，結構像 Level 0：隨機分割的房間，沒有規律
 * - 牆是佈滿灰塵的棕色磚，角落有銅管；地板是灰色地磚；天花板全是金屬
 * - 監獄鐵欄區（看得到、過不去）、黑暗的電力房（裡面有發電機）
 * - 巨構：約 15% 的 80x80 區域是「發電機大廳」：32 格高、巨大的圓柱發電機、高架格柵走道
 */
public class Level3Layout implements Layout {
    static final int F = FLOOR, CEIL = F + 5, CELL = 4, REGION = 80, HALL_CEIL = F + 32;
    static final String ID = "level_3";
    enum Kind { MAZE, ROOMS, PRISON, HALL }

    final BlockState brick = Blocks.MUD_BRICKS.defaultBlockState();
    final BlockState brick2 = Blocks.PACKED_MUD.defaultBlockState();
    final BlockState floor = Blocks.POLISHED_ANDESITE.defaultBlockState();
    final BlockState metal = Blocks.IRON_BLOCK.defaultBlockState();
    final BlockState bars = Blocks.IRON_BARS.defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState copper = Blocks.WAXED_CUT_COPPER.defaultBlockState();
    final BlockState grate = Blocks.WAXED_COPPER_GRATE.defaultBlockState();
    final BlockState chain = Blocks.CHAIN.defaultBlockState();
    final BlockState furnace = Blocks.BLAST_FURNACE.defaultBlockState().setValue(FurnaceBlock.LIT, true);
    final BlockState air = Blocks.AIR.defaultBlockState();
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    Kind kind(long seed, int rx, int rz) {
        double r = u(seed, rx, rz, 1);
        return r < 0.15 ? Kind.HALL : r < 0.25 ? Kind.PRISON : r < 0.6 ? Kind.MAZE : Kind.ROOMS;
    }

    boolean inHall(long seed, int x, int z) {
        int lx = fm(x, REGION), lz = fm(z, REGION);
        return kind(seed, fd(x, REGION), fd(z, REGION)) == Kind.HALL && lx >= 8 && lx <= 71 && lz >= 8 && lz <= 71;
    }

    /** 格子邊上有沒有牆。axis 0 = x 方向的邊（ox==0 那條線） */
    boolean edge(long seed, int cx, int cz, int axis) {
        int x = cx * CELL, z = cz * CELL;
        Kind k = kind(seed, fd(x, REGION), fd(z, REGION));
        double p = switch (k) { case MAZE -> 0.42; case ROOMS -> 0.28; case PRISON -> 0.4; case HALL -> 0.3; };
        return u(seed, cx, cz, 10 + axis) < p;
    }

    BlockState wallMat(long seed, int cx, int cz, int axis, int y) {
        Kind k = kind(seed, fd(cx * CELL, REGION), fd(cz * CELL, REGION));
        if (k == Kind.PRISON && u(seed, cx, cz, 20 + axis) < 0.55 && y <= F + 4) return bars; // 鏽蝕的監獄鐵欄
        return u(seed, cx, cz, 22 + axis) < 0.3 ? brick2 : brick;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        w.set(x, F - 1, z, brick);
        w.set(x, F, z, floor);
        if (inHall(seed, x, z)) { hall(w, x, z, seed); return; }
        boolean hallEdge = inHall(seed, x + 1, z) || inHall(seed, x - 1, z) || inHall(seed, x, z + 1) || inHall(seed, x, z - 1);
        w.set(x, CEIL, z, metal);
        if (hallEdge) w.fill(x, CEIL + 1, HALL_CEIL, z, brick);

        int cx = fd(x, CELL), cz = fd(z, CELL), ox = fm(x, CELL), oz = fm(z, CELL);
        if (ox == 0 && oz == 0) { w.fill(x, F + 1, CEIL - 1, z, brick); return; }
        if (ox == 0 || oz == 0) {
            int axis = ox == 0 ? 0 : 1;
            if (!edge(seed, cx, cz, axis)) { interior(w, x, z, cx, cz, ox, oz, seed); return; }
            for (int y = F + 1; y < CEIL; y++) w.set(x, y, z, wallMat(seed, cx, cz, axis, y));
            int a = axis == 0 ? oz : ox;
            if (a == 2 && u(seed, cx, cz, 30 + axis) < 0.012) {
                BlockState door = Exits.door(ID, h(seed, cx, cz, 32 + axis));
                if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
            }
            return;
        }
        interior(w, x, z, cx, cz, ox, oz, seed);
    }

    void interior(Writer w, int x, int z, int cx, int cz, int ox, int oz, long seed) {
        boolean electrical = u(seed, cx, cz, 40) < 0.03;
        // 沿牆角的銅管
        if (ox == 1 && edge(seed, cx, cz, 0) && u(seed, cx, cz, 41) < 0.6)
            w.set(x, F + 4, z, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(LightningRodBlock.FACING, Direction.NORTH));
        else if (oz == 1 && edge(seed, cx, cz, 1) && u(seed, cx, cz, 42) < 0.6)
            w.set(x, F + 4, z, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(LightningRodBlock.FACING, Direction.EAST));
        if (electrical) { // 黑暗的電力房：中間一台發電機，沒有燈
            if (ox == 2 && oz == 2) { w.set(x, F + 1, z, furnace.setValue(FurnaceBlock.FACING, Direction.NORTH)); w.set(x, F + 2, z, metal); w.set(x, F + 3, z, copper); }
            return;
        }
        if (ox == 2 && oz == 2) {
            if (u(seed, cx, cz, 43) < 0.35) w.set(x, CEIL, z, bulb);
            else if (u(seed, cx, cz, 44) < 0.02) w.chest(x, F + 1, z, Direction.NORTH, h(seed, x, z, 45));
        }
    }

    void hall(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION) - 8, lz = fm(z, REGION) - 8;   // 0..63
        w.set(x, HALL_CEIL, z, metal);
        w.set(x, HALL_CEIL + 1, z, brick);
        // 和外面走廊接起來的入口：大廳邊上，走廊格子內部的位置打開
        int gx = fm(lx + 16, 16), gz = fm(lz + 16, 16);
        // 發電機：每 16 格一台，半徑 5 的圓柱
        int dx = gx - 8, dz = gz - 8;
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d <= 5) {
            int top = F + 18;
            for (int y = F + 1; y <= top; y++) w.set(x, y, z, fm(y - F, 5) == 0 ? copper : metal);
            if (d <= 3) w.fill(x, top + 1, top + 2, z, copper);
            return;
        }
        if (d <= 6.2 && (dx == 0 || dz == 0)) { w.set(x, F + 1, z, furnace.setValue(FurnaceBlock.FACING,
                dx == 0 ? (dz > 0 ? Direction.SOUTH : Direction.NORTH) : (dx > 0 ? Direction.EAST : Direction.WEST))); }
        // 高架格柵走道（F+12），沿著每 16 格的線
        boolean walkX = gz <= 1 || gz >= 15, walkZ = gx <= 1 || gx >= 15;
        if (walkX || walkZ) {
            w.set(x, F + 12, z, grate);
            boolean railX = walkX && !walkZ && (gz == 2 || gz == 14), railZ = walkZ && !walkX && (gx == 2 || gx == 14);
            if (railX || railZ) w.set(x, F + 13, z, bars);
        }
        // 走道交叉口：鐵柱＋梯子
        if (gx == 0 && gz == 0) { w.fill(x, F + 1, HALL_CEIL - 1, z, metal); return; }
        if (gx == 0 && gz == 1) {
            w.fill(x, F + 1, F + 13, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
            return;
        }
        // 懸吊燈與天花板管線
        if (gx == 8 && (gz == 1 || gz == 15)) {
            w.fill(x, F + 20, HALL_CEIL - 1, z, chain);
            w.set(x, F + 19, z, bulb);
        }
        if (gz == 8 && fm(lx, 2) == 0 && d > 7) w.set(x, F + 27, z, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(LightningRodBlock.FACING, Direction.EAST));
    }
}
