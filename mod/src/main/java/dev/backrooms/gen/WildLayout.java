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
            // Level 14（Wiki）：無垠閃耀的星空、猩紅的草葉、轟鳴的瀑布；安安靜靜躺在土裡的其他客人，骨頭在月光下閃著
            if (falls(w, x, z, seed)) return;
            ground(w, x, z, u(seed, x, z, 11) < 0.8 ? Blocks.CRIMSON_NYLIUM.defaultBlockState() : Blocks.NETHER_WART_BLOCK.defaultBlockState());
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                int cx = fd(x, 19) + dx, cz = fd(z, 19) + dz;
                if (u(seed, cx, cz, 1) > 0.72) continue;
                int hit = giant(w, x, z, cx * 19 + 5 + ri(seed, cx, cz, 2, 9), cz * 19 + 5 + ri(seed, cx, cz, 3, 9), 24 + ri(seed, cx, cz, 4, 26), 9 + ri(seed, cx, cz, 5, 4),
                        Blocks.DARK_OAK_LOG.defaultBlockState(), Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), seed);
                if (hit == 2) return;
            }
            double r = u(seed, x, z, 6);
            if (r < 0.34) w.set(x, F + 1, z, Blocks.CRIMSON_ROOTS.defaultBlockState());
            else if (r < 0.3412) w.set(x, F + 1, z, Blocks.SKELETON_SKULL.defaultBlockState().setValue(net.minecraft.world.level.block.SkullBlock.ROTATION, ri(seed, x, z, 7, 16)));
            else if (r < 0.343) w.set(x, F, z, Blocks.BONE_BLOCK.defaultBlockState());
        } else {
            ground(w, x, z, sand);
            int cx = fd(x, 26), cz = fd(z, 26);
            int tx = cx * 26 + 9 + ri(seed, cx, cz, 6, 8), tz = cz * 26 + 9 + ri(seed, cx, cz, 7, 8), tall = 18 + ri(seed, cx, cz, 9, 34);
            boolean near = Math.abs(x - tx) <= 9 && Math.abs(z - tz) <= 9 && u(seed, cx, cz, 8) < 0.7;
            if (near && giant(w, x, z, tx, tz, tall, 8, deadLog, null, seed) == 2) {      // 覆沙的枯樹（Wiki：爬上去通往 Level 46）
                w.set(x, F + tall + 1, z, Blocks.SUSPICIOUS_SAND.defaultBlockState());
            } else if (near && x == tx + 2 && z == tz) {       // 樹皮上可以抓著爬的裂縫
                w.fill(x, F + 1, F + tall + 1, z, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, net.minecraft.core.Direction.EAST));
            } else if (u(seed, x, z, 10) < 0.25) {
                w.set(x, F + 1, z, snow);
            }
        }
    }

    /** 瀑布：從黑色的岩台上筆直落下，落進腳邊的潭裡。岩台 30–55 格高。 */
    boolean falls(Writer w, int x, int z, long seed) {
        int R = 160, cx = fd(x, R), cz = fd(z, R);
        if (u(seed, cx, cz, 20) > 0.6) return false;
        int mx = cx * R + 60 + ri(seed, cx, cz, 21, 40), mz = cz * R + 60 + ri(seed, cx, cz, 22, 40), tall = 30 + ri(seed, cx, cz, 23, 26);
        int dx = x - mx, dz = z - mz;
        double a = Math.atan2(dz, dx), edge = 30 + 5 * Math.sin(a * 3 + cx) + 3 * Math.sin(a * 8 + cz), d = Math.sqrt(dx * dx + dz * dz);
        if (dz > 0 && Math.abs(dx) <= 6) edge = 30;      // 瀑布這一面切齊，水一定落進潭裡
        BlockState rock = Blocks.BLACKSTONE.defaultBlockState(), water = Blocks.WATER.defaultBlockState();
        if (d < edge) {
            int top = F + tall + (int) (u(seed, fd(x, 4), fd(z, 4), 24) * 3);
            boolean stream = Math.abs(dx) <= 3 && dz > 0;
            ground(w, x, z, rock);
            w.fill(x, F + 1, stream ? F + tall - 2 : top, z, rock);
            if (stream) w.fill(x, F + tall - 1, F + tall, z, water);
            return true;
        }
        if (dz > 0 && Math.abs(dx) <= 3 && d < edge + 1.6) {      // 水簾
            ground(w, x, z, rock);
            w.fill(x, F - 3, F, z, water);
            w.fill(x, F + 1, F + tall, z, water.setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 8));
            return true;
        }
        double p = Math.sqrt(dx * dx + (dz - 41) * (dz - 41));
        if (p < 13 && dz > 0) { ground(w, x, z, water); w.fill(x, F - 3, F - 1, z, water); return true; }
        return false;
    }
}
