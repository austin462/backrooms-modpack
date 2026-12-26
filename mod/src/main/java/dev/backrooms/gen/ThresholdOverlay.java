package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import dev.backrooms.graph.LevelGraph;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 平滑閾界走廊：疊加在任何層上的一條 44 格長走廊。
 * 越往裡走，牆、地板、天花板越多地被替換成目標層的材質（「故障逐漸加劇」），
 * 走到盡頭穿過看不見的閾界方塊，就無縫進入目標層。
 * 每 160x160 的大區塊一條，所以走到哪裡附近都有。
 */
public final class ThresholdOverlay {
    static final int MACRO = 160, LEN = 44, H = 11, F = Layout.FLOOR;

    /** 決定這個大區塊的閾界通往哪裡。不用世界種子 → 方塊被踩到時也能算出同樣的答案。 */
    public static LevelGraph.Exit targetAt(ResourceKey<Level> dim, int x, int z) {
        return LevelGraph.pick(LevelGraph.get(dim).thresholds(), h(0, fd(x, MACRO), fd(z, MACRO), 501));
    }

    /** 回傳入口 {x0, z0}。 */
    public static int[] start(long seed, int mx, int mz) {
        return new int[] {mx * MACRO + 24 + ri(seed, mx, mz, 502, MACRO - LEN - 48), mz * MACRO + 24 + ri(seed, mx, mz, 503, MACRO - 48)};
    }

    /** 離這裡最近的閾界入口；這一層沒有 → null。 */
    public static net.minecraft.core.BlockPos nearest(net.minecraft.server.level.ServerLevel l, net.minecraft.core.BlockPos at) {
        if (LevelGraph.get(l.dimension()).thresholds().isEmpty() || !(l.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator gen)) return null;
        long seed = gen.seed(l.getChunkSource().randomState());
        int cx = fd(at.getX(), MACRO), cz = fd(at.getZ(), MACRO);
        net.minecraft.core.BlockPos best = null;
        for (int mx = cx - 1; mx <= cx + 1; mx++) for (int mz = cz - 1; mz <= cz + 1; mz++) {
            int[] s = start(seed, mx, mz);
            var b = new net.minecraft.core.BlockPos(s[0], F + 1, s[1] + 1);
            if (best == null || b.distSqr(at) < best.distSqr(at)) best = b;
        }
        return best;
    }

    public static void apply(Writer w, String levelId, int chunkX, int chunkZ, long seed) {
        var thresholds = LevelGraph.get(levelId).thresholds();
        if (thresholds.isEmpty()) return;
        int mx = fd(chunkX << 4, MACRO), mz = fd(chunkZ << 4, MACRO);
        LevelGraph.Exit exit = LevelGraph.pick(thresholds, h(0, mx, mz, 501));
        Palette from = Palette.of(levelId), to = Palette.of(exit.to().location().getPath());

        int x0 = mx * MACRO + 24 + ri(seed, mx, mz, 502, MACRO - LEN - 48);
        int z0 = mz * MACRO + 24 + ri(seed, mx, mz, 503, MACRO - 48);
        int bx = chunkX << 4, bz = chunkZ << 4;
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState threshold = ModBlocks.THRESHOLD.get().defaultBlockState();

        for (int x = Math.max(bx, x0 - 14); x <= Math.min(bx + 15, x0 + LEN); x++) {
            for (int z = Math.max(bz, z0 - 2); z <= Math.min(bz + 15, z0 + 4); z++) {
                if (z == z0 - 2 || z == z0 + 4) {      // 外皮：從外面看，就是這一層自己的牆
                    if (x >= x0) w.fill(x, F, F + H + 2, z, from.wall());
                    continue;
                }
                boolean side = z == z0 - 1 || z == z0 + 3;
                if (x < x0) {
                    // 入口前方挖一條短通道，保證走得到
                    if (!side) {
                        w.set(x, F, z, from.floor());
                        w.fill(x, F + 1, F + H - 2, z, air);
                    }
                    continue;
                }
                double t = Math.min(1.0, (x - x0) / (double) (LEN - 6));
                boolean end = x == x0 + LEN;
                w.set(x, F + H + 2, z, from.wall());
                for (int y = F - 1; y <= F + H + 1; y++) {
                    Palette p = u(seed, x, z, y * 31L + 504) < t * t ? to : from;
                    BlockState s;
                    if (y == F - 1 || y == F + H + 1) s = p.wall();
                    else if (y == F) s = p.floor();
                    else if (y == F + H) s = (z == z0 + 1 && fm(x, 4) == 0) ? p.light() : p.ceiling();
                    else if (side || end) s = p.wall();
                    else if (x >= x0 + LEN - 2) s = threshold;
                    else s = air;
                    w.set(x, y, z, s);
                }
            }
        }
    }

    private ThresholdOverlay() {}
}
