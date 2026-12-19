package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 0「大廳」：無限延伸的黃色房間。
 * 世界被切成 64x64 的「區域」，每個區域是一種風格：
 *   ROOMS  一般房間（8 格一間，牆隨機、門口隨機）
 *   DENSE  密集迷宮（4 格一間，很容易迷路）
 *   PILLARS 柱廳（沒有牆，只有一望無際的柱子）
 *   GRAND  巨廳（挑高 24 格、巨柱、環形夾層、吊燈）← 巨構
 * 約 22% 的區域中央有一根「出口柱」，四面都有出口門。
 */
public class Level0Layout implements Layout {
    enum Region { ROOMS, DENSE, PILLARS, GRAND }

    static final int F = FLOOR;
    static final int CEIL = F + 5;      // 一般天花板（空間高 4 格）
    static final int GRAND_CEIL = F + 24;

    final BlockState wall = ModBlocks.YELLOW_WALLPAPER.get().defaultBlockState();
    final BlockState carpet = ModBlocks.DAMP_CARPET.get().defaultBlockState();
    final BlockState tile = ModBlocks.CEILING_TILE.get().defaultBlockState();
    final BlockState light = ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState();
    final BlockState flicker = ModBlocks.FLICKERING_LIGHT.get().defaultBlockState();
    final BlockState noclip = ModBlocks.NOCLIP_BLOCK.get().defaultBlockState();
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();
    final BlockState sub = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
    final BlockState chain = Blocks.CHAIN.defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    Region region(long seed, int rx, int rz) {
        if (rx == 0 && rz == 0) return Region.ROOMS;
        double r = u(seed, rx, rz, 1);
        if (r < 0.52) return Region.ROOMS;
        if (r < 0.72) return Region.PILLARS;
        if (r < 0.86) return Region.DENSE;
        return Region.GRAND;
    }

    static final String ID = "level_0";

    /** 這個區域中央的出口柱用哪種門；沒有出口柱 → null */
    BlockState exitDoor(long seed, int rx, int rz) {
        return u(seed, rx, rz, 5) < 0.22 ? Exits.door(ID, h(seed, rx, rz, 6)) : null;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int rx = fd(x, 64), rz = fd(z, 64), lx = fm(x, 64), lz = fm(z, 64);
        Region type = region(seed, rx, rz);

        // 地板
        w.set(x, F - 1, z, sub);
        boolean nc = Exits.noclip(ID);
        w.set(x, F, z, nc && u(seed, x, z, 78) < 0.0004 ? noclip : carpet);

        if (type == Region.GRAND) { grand(w, x, z, lx, lz, rx, rz, seed); return; }

        // 出口柱附近清空
        BlockState exitDoor = exitDoor(seed, rx, rz);
        if (exitDoor != null && lx >= 28 && lx <= 36 && lz >= 28 && lz <= 36) {
            exitPillar(w, x, z, lx, lz, CEIL, exitDoor);
            ceiling(w, x, z, CEIL, seed);
            return;
        }

        int wallBottom = wallBottom(type, x, z, lx, lz, rx, rz, seed);
        if (wallBottom > 0) {
            w.fill(x, wallBottom, CEIL - 1, z, wall);
            if (nc && wallBottom == F + 1 && u(seed, x, z, 77) < 0.002) w.fill(x, F + 1, F + 2, z, noclip);
        }
        ceiling(w, x, z, CEIL, seed);
    }

    /** 回傳牆從哪一格開始往上蓋；0 表示這柱沒有牆。門口上方有門楣。 */
    int wallBottom(Region type, int x, int z, int lx, int lz, int rx, int rz, long seed) {
        if (type == Region.PILLARS) {
            return (fm(x, 10) < 2 && fm(z, 10) < 2) ? F + 1 : 0;
        }
        int c = type == Region.DENSE ? 4 : 8;
        double p = type == Region.DENSE ? 0.55 : 0.5;
        int cx = fd(x, c), cz = fd(z, c), ox = fm(x, c), oz = fm(z, c);

        // 隔壁是巨廳時，邊界的門口要打開
        if (lx == 0 && lz >= 30 && lz <= 33 && region(seed, rx - 1, rz) == Region.GRAND) return F + 4;
        if (lz == 0 && lx >= 30 && lx <= 33 && region(seed, rx, rz - 1) == Region.GRAND) return F + 4;

        if (ox == 0 && oz == 0) {
            boolean any = wallX(seed, c, cx, cz, p) || wallX(seed, c, cx, cz - 1, p)
                    || wallZ(seed, c, cx, cz, p) || wallZ(seed, c, cx - 1, cz, p) || u(seed, cx, cz, 12) < 0.25;
            return any ? F + 1 : 0;
        }
        if (ox == 0 && wallX(seed, c, cx, cz, p)) return inDoor(seed, c, cx, cz, 13, oz) ? F + 4 : F + 1;
        if (oz == 0 && wallZ(seed, c, cx, cz, p)) return inDoor(seed, c, cx, cz, 14, ox) ? F + 4 : F + 1;
        return 0;
    }

    boolean wallX(long seed, int c, int cx, int cz, double p) { return u(seed, cx, cz, c * 100 + 10) < p; }
    boolean wallZ(long seed, int c, int cx, int cz, double p) { return u(seed, cx, cz, c * 100 + 11) < p; }

    boolean inDoor(long seed, int c, int cx, int cz, int salt, int o) {
        if (c == 4) return o == 1 + ri(seed, cx, cz, salt, 3);
        if (u(seed, cx, cz, salt + 50) < 0.15) return false; // 有些牆完全沒有門
        int d = 1 + ri(seed, cx, cz, salt, 5);
        return o == d || o == d + 1;
    }

    void ceiling(Writer w, int x, int z, int ceil, long seed) {
        int cx = fd(x, 8), cz = fd(z, 8);
        boolean slot = (fm(x, 8) == 3 || fm(x, 8) == 4) && fm(z, 8) == 4;
        BlockState s = tile;
        if (slot) {
            double r = u(seed, cx, cz, 20);
            if (r >= 0.15) s = r < 0.27 ? flicker : light;   // 15% 壞掉 → 黑暗房間
        }
        w.set(x, ceil, z, s);
        w.set(x, ceil + 1, z, sub);
    }

    void exitPillar(Writer w, int x, int z, int lx, int lz, int ceil, BlockState door) {
        if (lx < 31 || lx > 33 || lz < 31 || lz > 33) return;
        boolean face = (lx == 32) != (lz == 32);
        if (face) {
            w.fill(x, F + 1, F + 2, z, door);
            w.set(x, F + 3, z, sign);
            w.fill(x, F + 4, ceil - 1, z, wall);
        } else {
            w.fill(x, F + 1, ceil - 1, z, wall);
        }
    }

    /** 巨廳：挑高、巨柱、環形夾層、吊燈。 */
    void grand(Writer w, int x, int z, int lx, int lz, int rx, int rz, long seed) {
        boolean border = lx == 0 || lx == 63 || lz == 0 || lz == 63;
        if (border) {
            boolean doorway = ((lx == 0 || lx == 63) && lz >= 30 && lz <= 33) || ((lz == 0 || lz == 63) && lx >= 30 && lx <= 33);
            w.fill(x, doorway ? F + 4 : F + 1, GRAND_CEIL - 1, z, wall);
            w.set(x, GRAND_CEIL, z, tile);
            w.set(x, GRAND_CEIL + 1, z, sub);
            return;
        }
        // 巨柱 4x4，每 16 格一根
        int px = fm(lx, 16), pz = fm(lz, 16);
        boolean pillar = px >= 6 && px <= 9 && pz >= 6 && pz <= 9;
        if (pillar) {
            w.fill(x, F + 1, GRAND_CEIL - 1, z, wall);
            // 柱子中段的燈帶
            if ((px == 6 || px == 9 || pz == 6 || pz == 9) && fm(lx + lz, 2) == 0) w.set(x, F + 8, z, light);
        }
        // 環形夾層（離牆 1~5 格，高 F+12）
        int edge = Math.min(Math.min(lx, 63 - lx), Math.min(lz, 63 - lz));
        if (!pillar && edge >= 1 && edge <= 5) {
            w.set(x, F + 12, z, carpet);
            w.set(x, F + 11, z, tile);
            if (edge == 5) w.set(x, F + 13, z, wall); // 欄杆
            if (fm(lx + lz, 6) == 0 && edge == 3) w.set(x, F + 11, z, light);
        }
        // 出口柱
        BlockState exitDoor = exitDoor(seed, rx, rz);
        if (exitDoor != null && lx >= 31 && lx <= 33 && lz >= 31 && lz <= 33) {
            exitPillar(w, x, z, lx, lz, GRAND_CEIL, exitDoor);
        }
        // 天花板 + 吊燈
        boolean lamp = px == 0 && pz == 0 && edge > 6;
        w.set(x, GRAND_CEIL, z, (fm(lx, 8) == 4 && fm(lz, 8) == 4) ? light : tile);
        w.set(x, GRAND_CEIL + 1, z, sub);
        if (lamp) {
            int bottom = F + 7 + ri(seed, x, z, 21, 6);
            w.fill(x, bottom + 1, GRAND_CEIL - 1, z, chain);
            w.set(x, bottom, z, u(seed, x, z, 22) < 0.2 ? flicker : light);
        }
    }
}
