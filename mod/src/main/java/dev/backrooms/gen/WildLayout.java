package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;
import static dev.backrooms.gen.Outdoor.*;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 佔位用的室外地形：FOREST（Level 14 陰暗的森林）、DUNES（Level 16 寒冷的沙地與覆沙的枯樹）。 */
public class WildLayout implements Layout {
    public enum Kind { FOREST, DUNES }

    final Kind kind;
    final BlockState sand = Blocks.SAND.defaultBlockState();
    final BlockState snow = Blocks.SNOW.defaultBlockState();
    final BlockState deadLog = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
    final BlockState fern = Blocks.FERN.defaultBlockState();

    public WildLayout(Kind kind) { this.kind = kind; }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        if (kind == Kind.FOREST) {
            ground(w, x, z, GRASS);
            // 每 6 格一棵樹，位置稍微錯開
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                int cx = fd(x, 6) + dx, cz = fd(z, 6) + dz;
                if (u(seed, cx, cz, 1) > 0.7) continue;
                int tx = cx * 6 + 1 + ri(seed, cx, cz, 2, 4), tz = cz * 6 + 1 + ri(seed, cx, cz, 3, 4);
                if (tree(w, x, z, tx, tz, 5 + ri(seed, cx, cz, 4, 3))) return;
            }
            if (u(seed, x, z, 5) < 0.2) w.set(x, F + 1, z, fern);
        } else {
            ground(w, x, z, sand);
            int cx = fd(x, 20), cz = fd(z, 20);
            int tx = cx * 20 + 4 + ri(seed, cx, cz, 6, 12), tz = cz * 20 + 4 + ri(seed, cx, cz, 7, 12);
            if (x == tx && z == tz && u(seed, cx, cz, 8) < 0.5) {      // 覆沙的枯樹（Wiki：爬上去通往 Level 46）
                int h = 3 + ri(seed, cx, cz, 9, 4);
                w.fill(x, F + 1, F + h, z, deadLog);
                w.set(x, F + h + 1, z, sand);
            } else if (u(seed, x, z, 10) < 0.25) {
                w.set(x, F + 1, z, snow);
            }
        }
    }
}
