package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * 繞著空井往上爬的樓梯：四面牆各一段，每段剛好一層樓高，中間是一路到底的空洞。
 * a、c 是井內座標 0..n-1（0 和 n-1 是牆），第 k 層的平台在第 k%4 個角落。
 */
final class Stairwell {
    static final int LANE = 3;

    /** 這一柱如果是第 k 層平台前的牆，可以開門洞嗎（從外面走廊進來）。 */
    static boolean doorway(int a, int c, int n, int k) {
        int s = k & 3;
        boolean west = s == 0 || s == 3, north = s <= 1;
        // 每個平台開兩個洞：左右兩面牆
        boolean xWall = a == (west ? 0 : n - 1) && (north ? c >= 1 && c <= LANE : c >= n - 1 - LANE && c <= n - 2);
        boolean zWall = c == (north ? 0 : n - 1) && (west ? a >= 1 && a <= LANE : a >= n - 1 - LANE && a <= n - 2);
        return xWall || zWall;
    }

    static void column(Writer w, int x, int z, int a, int c, int n, int base, int story, int floors, BlockState step, BlockState solid, BlockState light) {
        boolean n0 = c >= 1 && c <= LANE, s0 = c >= n - 1 - LANE && c <= n - 2, w0 = a >= 1 && a <= LANE, e0 = a >= n - 1 - LANE && a <= n - 2;
        if (!n0 && !s0 && !w0 && !e0) return;
        int corner = n0 && w0 ? 0 : n0 && e0 ? 1 : s0 && e0 ? 2 : s0 && w0 ? 3 : -1;
        if (corner >= 0) {
            boolean mid = (a == 2 || a == n - 3) && (c == 2 || c == n - 3);
            for (int k = corner; k < floors; k += 4) w.set(x, base + k * story, z, mid ? light : solid);
            return;
        }
        int side = n0 ? 0 : e0 ? 1 : s0 ? 2 : 3;
        int p = switch (side) { case 0 -> a - LANE - 1; case 1 -> c - LANE - 1; case 2 -> n - 2 - LANE - a; default -> n - 2 - LANE - c; };
        Direction dir = switch (side) { case 0 -> Direction.EAST; case 1 -> Direction.SOUTH; case 2 -> Direction.WEST; default -> Direction.NORTH; };
        boolean inner = side == 0 ? c == LANE : side == 1 ? a == n - 1 - LANE : side == 2 ? c == n - 1 - LANE : a == LANE;
        for (int k = side; k < floors - 1; k += 4) {
            int b = base + k * story;
            if (p < story) {
                w.set(x, b + p + 1, z, step.setValue(StairBlock.FACING, dir));
                w.set(x, b + p, z, solid);
                if (inner) w.set(x, b + p + 2, z, Blocks.IRON_BARS.defaultBlockState());
            } else {
                w.set(x, b + story, z, solid);
                if (inner) w.set(x, b + story + 1, z, Blocks.IRON_BARS.defaultBlockState());
            }
        }
    }

    private Stairwell() {}
}
