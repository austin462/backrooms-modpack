package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 8「岩洞系統」：無盡的天然溶洞，寒冷、黑暗。只有零星的發光地衣。
 * 洞頂偶爾有通風口格柵（通往 Level 2）。（暫時版本）
 */
public class Level8Layout implements Layout {
    static final int F = FLOOR, TOP = F + 40;
    final BlockState stone = Blocks.STONE.defaultBlockState();
    final BlockState deep = Blocks.DEEPSLATE.defaultBlockState();
    final BlockState tuff = Blocks.TUFF.defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();
    final BlockState lichen = Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(Direction.DOWN), true);

    /** 三線性插值的值雜訊，[0,1) */
    static double noise(long seed, int x, int y, int z, int s, long salt) {
        int x0 = fd(x, s), y0 = fd(y, s), z0 = fd(z, s);
        double fx = fm(x, s) / (double) s, fy = fm(y, s) / (double) s, fz = fm(z, s) / (double) s;
        fx = fx * fx * (3 - 2 * fx); fy = fy * fy * (3 - 2 * fy); fz = fz * fz * (3 - 2 * fz);
        double v = 0;
        for (int i = 0; i < 8; i++) {
            int ax = x0 + (i & 1), ay = y0 + ((i >> 1) & 1), az = z0 + ((i >> 2) & 1);
            double wgt = ((i & 1) == 1 ? fx : 1 - fx) * (((i >> 1) & 1) == 1 ? fy : 1 - fy) * (((i >> 2) & 1) == 1 ? fz : 1 - fz);
            v += wgt * u(seed, ax * 31L + az, ay, salt);
        }
        return v;
    }

    boolean open(long seed, int x, int y, int z) {
        double n = noise(seed, x, y, z, 16, 1) * 0.65 + noise(seed, x, y, z, 6, 2) * 0.35;
        double bias = Math.abs(y - (F + 6)) / 22.0; // 洞穴集中在玩家高度附近
        if (n - bias * 0.35 > 0.6) return true;      // 大洞窟
        double t = noise(seed, x, y * 2, z, 14, 3);  // 蜿蜒隧道
        return Math.abs(t - 0.5) < 0.035 - bias * 0.02;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        boolean[] air = new boolean[TOP + 2];
        for (int y = 1; y <= TOP; y++) air[y] = y > 4 && y < TOP - 2 && open(seed, x, y, z);
        for (int y = 0; y <= TOP; y++) {
            BlockState s = air[y] ? this.air : y < F - 10 ? deep : (fm(y + ri(seed, x, z, 4, 3), 9) == 0 ? tuff : stone);
            w.set(x, y, z, s);
        }
        for (int y = 2; y < TOP; y++) {
            if (!air[y]) continue;
            if (!air[y - 1] && u(seed, x * 7L + y, z, 5) < 0.012) w.set(x, y, z, lichen);
            // 洞頂的通風口：要離地面近，才搆得到
            if (!air[y + 1] && air[y - 1] && air[y - 2] && !air[y - 3] && u(seed, x, z, 6 + y) < 0.002) {
                BlockState vent = Exits.door("level_8", h(seed, x, z, 7));
                if (vent != null) w.set(x, y + 1, z, vent);
            }
            if (!air[y - 1] && air[y + 1] && u(seed, x, z, 8 + y) < 0.0004) w.chest(x, y, z, Direction.NORTH, h(seed, x, z, 9));
        }
    }
}
