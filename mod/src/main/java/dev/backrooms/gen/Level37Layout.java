package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 37「泳池房」：明亮、安靜、潮濕的白色磁磚空間。
 * - 16 格一間房，天花板高度不一（6 / 10），房間之間有門楣
 * - 房間可能是：乾的、淺水泳池、深水池、整間淹水
 * - 約 18% 的 64x64 區域是「大泳池廳」：28 格高、巨大泳池、柱林 ← 巨構
 */
public class Level37Layout implements Layout {
    static final int F = FLOOR, R = 16;

    final BlockState tile = ModBlocks.POOL_TILE.get().defaultBlockState();
    final BlockState light = ModBlocks.POOL_LIGHT.get().defaultBlockState();
    final BlockState water = Blocks.WATER.defaultBlockState();
    final BlockState noclip = ModBlocks.NOCLIP_BLOCK.get().defaultBlockState();
    static final String ID = "level_37";
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    boolean grand(long seed, int rx, int rz) {
        int gx = fd(rx, 4), gz = fd(rz, 4);
        return !(gx == 0 && gz == 0) && u(seed, gx, gz, 100) < 0.18;
    }

    /** 房間的天花板高度（地板到天花板的空氣格數） */
    int height(long seed, int rx, int rz) {
        if (grand(seed, rx, rz)) return 28;
        return u(seed, rx, rz, 101) < 0.35 ? 10 : 6;
    }

    /** 0 乾 1 淺池 2 深池 3 淹水 */
    int kind(long seed, int rx, int rz) {
        double r = u(seed, rx, rz, 102);
        return r < 0.35 ? 0 : r < 0.65 ? 1 : r < 0.8 ? 2 : 3;
    }

    boolean wallX(long seed, int rx, int rz) {
        if (grand(seed, rx, rz) && grand(seed, rx - 1, rz)) return false;
        return u(seed, rx, rz, 103) < 0.7;
    }

    boolean wallZ(long seed, int rx, int rz) {
        if (grand(seed, rx, rz) && grand(seed, rx, rz - 1)) return false;
        return u(seed, rx, rz, 104) < 0.7;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int rx = fd(x, R), rz = fd(z, R), ox = fm(x, R), oz = fm(z, R);
        int H = height(seed, rx, rz);
        boolean isGrand = H == 28;

        boolean lineX = ox == 0 && !(isGrand && grand(seed, rx - 1, rz));
        boolean lineZ = oz == 0 && !(isGrand && grand(seed, rx, rz - 1));

        if (lineX && lineZ) {
            int hmax = Math.max(Math.max(H, height(seed, rx - 1, rz)), Math.max(height(seed, rx, rz - 1), height(seed, rx - 1, rz - 1)));
            boolean anyWall = wallX(seed, rx, rz) || wallZ(seed, rx, rz) || wallX(seed, rx, rz - 1) || wallZ(seed, rx - 1, rz);
            w.set(x, F, z, tile);
            w.fill(x, anyWall || hmax != H ? F + 1 : F + H + 1, F + hmax + 1, z, tile);
            return;
        }
        if (lineX || lineZ) {
            boolean onX = lineX;
            int other = onX ? height(seed, rx - 1, rz) : height(seed, rx, rz - 1);
            boolean wallHere = onX ? wallX(seed, rx, rz) : wallZ(seed, rx, rz);
            int hi = Math.max(H, other), lo = Math.min(H, other);
            int o = onX ? oz : ox;
            int doorAt = 4 + ri(seed, rx, rz, onX ? 105 : 106, 7);
            boolean doorway = o >= doorAt && o <= doorAt + 2;
            w.set(x, F, z, tile);
            int from;
            if (wallHere) from = doorway ? F + 5 : F + 1;
            else from = F + lo + 1;
            w.fill(x, from, F + hi + 1, z, tile);
            BlockState door = wallHere && !doorway && o == 12 && u(seed, rx, rz, onX ? 107 : 108) < 0.04
                    ? Exits.door(ID, h(seed, rx, rz, onX ? 110 : 111)) : null;
            if (door != null) {
                w.fill(x, F + 1, F + 2, z, door);
                w.set(x, F + 3, z, sign);
            }
            return;
        }

        // 房間內部
        int k = isGrand ? 2 : kind(seed, rx, rz);
        int lx = fm(x, 64), lz = fm(z, 64);
        boolean poolArea = isGrand ? (lx >= 8 && lx <= 55 && lz >= 8 && lz <= 55)
                : (ox >= 4 && ox <= 12 && oz >= 4 && oz <= 12);
        int depth = 0;
        if (k == 1 && poolArea) depth = 2;
        if (k == 2 && poolArea) depth = isGrand ? 5 : 4;
        int floorY = F - depth;
        w.set(x, floorY - 1, z, tile);
        boolean nc = depth >= 4 && Exits.noclip(ID) && u(seed, x, z, 109) < 0.003;
        w.set(x, floorY, z, nc ? noclip : tile);
        if (depth > 0) w.fill(x, floorY + 1, F, z, water);
        if (k == 3) w.set(x, F + 1, z, water);

        // 大泳池廳的柱林
        if (isGrand && fm(x, 8) < 2 && fm(z, 8) < 2) {
            w.fill(x, floorY + 1, F + H, z, tile);
        }

        // 天花板
        boolean lamp = fm(x, 4) == 2 && fm(z, 4) == 2;
        w.set(x, F + H + 1, z, lamp ? light : tile);
        // 高天花板的房間，牆面中段多一排燈
        if (H >= 10 && (ox == 1 || ox == 15 || oz == 1 || oz == 15) && fm(x + z, 4) == 0 && !isGrand) {
            w.set(x, F + 6, z, light);
        }
    }
}
