package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 長在起伏地形上的樹：每棵樹用自己樹根那一柱的高度，樹冠才不會跟著地形歪掉。 */
final class Outdoor2 {
    interface Ground { int y(int x, int z); }

    /** 回傳 true = 這一柱是樹幹。conifer：針葉樹的尖塔形；否則是圓樹冠。 */
    static boolean tree(Writer w, int x, int z, int y, int cell, int height, double p, Block log, BlockState leaves, long seed, int salt, Ground g) {
        boolean conifer = leaves.is(net.minecraft.world.level.block.Blocks.SPRUCE_LEAVES), trunk = false;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            int cx = fd(x, cell) + i, cz = fd(z, cell) + j;
            if (u(seed, cx, cz, salt) > p) continue;
            int tx = cx * cell + 1 + ri(seed, cx, cz, salt + 1, Math.max(1, cell - 2)), tz = cz * cell + 1 + ri(seed, cx, cz, salt + 2, Math.max(1, cell - 2)), dx = x - tx, dz = z - tz, d = dx * dx + dz * dz;
            if (d > 16) continue;
            int base = g.y(tx, tz), top = base + height * 2 / 3 + ri(seed, tx, tz, salt, Math.max(1, height * 2 / 3));
            if (d == 0) { w.fill(x, y + 1, top, z, log.defaultBlockState()); w.fill(x, top + 1, top + (conifer ? 2 : 1), z, leaves); trunk = true; continue; }
            if (leaves.isAir()) continue;
            if (conifer) {
                for (int k = top; k > Math.max(y + 1, base + height / 4); k--) { double r = Math.max(1, Math.min(3.6, (top - k) * 0.32 + 0.6) * (fm(top - k, 3) == 2 ? 0.6 : 1)); if (d <= r * r) w.set(x, k, z, leaves); }
            } else { int k = d / 5; w.fill(x, Math.max(y + 2, top - 3 + k), top + 2 - k, z, leaves); }
        }
        return trunk;
    }

    private Outdoor2() {}
}
