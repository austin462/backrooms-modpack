package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 37「泳池房」，照 Wiki 的四張照片：弧形的磁磚牆、墨綠色的水、一圈套一圈的圓形隧道、圓頂水池，光從高處的縫斜斜照進來。
 * 每 96 格一個大廳，大廳之間是直徑 22 格的圓拱：
 * - 柱廳：34 格高，粗細不一的圓柱，有些柱子上是直條的光
 * - 圓頂：半徑 42、頂高 52，中間是十幾格深的圓池，頂上只有一個天窗
 * - 隧道：直徑 32，每 16 格一道內縮的圓環，往前看不到底
 * - 深池：56 格高，池子深 24 格，中間只有一條三格寬的路
 * 整層的水面都在同一個高度，底下是實心磁磚，水不會流掉。
 */
public class Level37Layout implements Layout {
    static final int F = FLOOR, R = 96, MID = R / 2, TOP = F + 60, BASE = 28;
    static final String ID = "level_37";
    enum Kind { PILLARS, ROTUNDA, TUNNEL, DEEP }
    final BlockState tile = ModBlocks.POOL_TILE.get().defaultBlockState();
    final BlockState light = ModBlocks.POOL_LIGHT.get().defaultBlockState();
    final BlockState water = Blocks.WATER.defaultBlockState();
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    Kind kind(long seed, int cx, int cz) {
        double r = u(seed, cx, cz, 102);
        return r < 0.32 ? Kind.PILLARS : r < 0.57 ? Kind.ROTUNDA : r < 0.8 ? Kind.TUNNEL : Kind.DEEP;
    }

    /** 圓拱：這個高度是不是在洞裡（across＝離拱心的水平距離）。 */
    static boolean arch(int across, int y, int radius) {
        int dy = y - (F + 5);
        return across * across + dy * dy <= radius * radius + radius;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int cx = fd(x, R), cz = fd(z, R), ox = fm(x, R), oz = fm(z, R);
        int ax = ox - MID, az = oz - MID;
        w.fill(x, F - BASE, F - 1, z, tile);
        boolean wx = ox < 2 || ox >= R - 2, wz = oz < 2 || oz >= R - 2;
        if (wx || wz) { border(w, x, z, ox, oz, wx, wz, seed); return; }
        switch (kind(seed, cx, cz)) {
            case PILLARS -> pillars(w, x, z, ax, az, seed);
            case ROTUNDA -> rotunda(w, x, z, ax, az, seed);
            case TUNNEL -> tunnel(w, x, z, ax, az, u(seed, cx, cz, 103) < 0.5, seed);
            case DEEP -> deep(w, x, z, ax, az, seed);
        }
    }

    void wet(Writer w, int x, int z, int depth) {
        if (depth <= 0) w.set(x, F, z, tile);
        else w.fill(x, F - depth + 1, F, z, water);
    }

    void border(Writer w, int x, int z, int ox, int oz, boolean wx, boolean wz, long seed) {
        int across = wx ? oz - MID : ox - MID;
        boolean corner = wx && wz;
        boolean open = !corner && arch(across, F + 1, 11);
        wet(w, x, z, open ? (Math.abs(across) <= 2 ? 0 : 1) : 0);
        for (int y = F + 1; y <= TOP + 1; y++) if (corner || !arch(across, y, 11)) w.set(x, y, z, tile);
        // 牆腳偶爾有一扇門
        boolean face = wx ? (ox == 1 || ox == R - 2) : (oz == 1 || oz == R - 2);
        if (!corner && face && Math.abs(across) == 24 && u(seed, x, z, 107) < 0.12) {
            BlockState door = Exits.door(ID, h(seed, x, z, 110));
            if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
        }
    }

    void pillars(Writer w, int x, int z, int ax, int az, long seed) {
        int ceil = F + 34, gx = fd(x, 24), gz = fd(z, 24), px = fm(x, 24) - 12, pz = fm(z, 24) - 12;
        int rad = 3 + ri(seed, gx, gz, 111, 7);
        double d = Math.sqrt(px * px + pz * pz);
        boolean path = Math.abs(ax) <= 1 || Math.abs(az) <= 1;
        wet(w, x, z, path ? 0 : 1);
        w.fill(x, ceil, ceil + 1, z, tile);
        if (d <= rad + 0.3) {
            boolean slot = rad >= 7 && d > rad - 0.8 && fm((int) Math.floor((Math.atan2(pz, px) + Math.PI) * rad / 2.2), 3) == 0;
            for (int y = F; y < ceil; y++) w.set(x, y, z, slot && y > F + 5 && y < F + 17 ? light : tile);
            return;
        }
        if (fm(x, 24) == 0 && fm(z, 24) == 0 && u(seed, x, z, 112) < 0.55) w.set(x, ceil, z, light);
    }

    void rotunda(Writer w, int x, int z, int ax, int az, long seed) {
        double d = Math.sqrt(ax * ax + az * az);
        int across = Math.min(Math.abs(ax), Math.abs(az));
        if (d > 42) {                                        // 圓頂外面的實心磁磚，只有四條圓形通道
            boolean open = arch(across, F + 1, 11);
            wet(w, x, z, open ? (across <= 2 ? 0 : 1) : 0);
            for (int y = F + 1; y <= TOP + 1; y++) if (!arch(across, y, 11)) w.set(x, y, z, tile);
            return;
        }
        int depth = d < 22 ? Math.min(16, 1 + (int) (22 - d)) : d < 30 ? 0 : across <= 2 ? 0 : 1;
        wet(w, x, z, depth);
        int dome = F + 10 + (int) Math.sqrt(42.5 * 42.5 - d * d);
        for (int y = dome; y <= Math.max(dome + 2, d > 39 ? TOP : 0); y++) w.set(x, y, z, d < 5 && y == dome ? light : tile);
        // 一圈拱形的亮窗
        if (d > 40.6 && across > 14) {
            int s = fm((int) Math.floor((Math.atan2(az, ax) + Math.PI) * 42), 12);
            if (s < 7) for (int y = F + 1; y < dome; y++) {
                int dy = y - (F + 8), da = s - 3;
                boolean win = da * da + Math.max(0, dy) * Math.max(0, dy) <= 12 && y >= F + 4;
                w.set(x, y, z, win ? light : tile);
            } else w.fill(x, F + 1, dome - 1, z, tile);
        }
    }

    void tunnel(Writer w, int x, int z, int ax, int az, boolean alongX, long seed) {
        int along = alongX ? ax : az, across = Math.abs(alongX ? az : ax);
        int rad = fm(along, 16) < 3 ? 11 : 16;
        boolean side = Math.abs(along) <= 11 && across > 10;    // 通往兩側大廳的橫向圓洞
        boolean open = arch(across, F + 1, rad) || (side && arch(along, F + 1, 11));
        boolean path = side ? Math.abs(along) <= 2 : false;
        wet(w, x, z, !open || path ? 0 : fm(along, 16) < 3 ? 1 : 2);
        if (path && across > 17 && u(seed, fd(x, 64), fd(z, 64), 115) < 0.35) w.set(x, F, z, net.minecraft.world.level.block.Blocks.DARK_PRISMARINE.defaultBlockState());     // 封閉、陰暗的隧道（Level 43）
        for (int y = F + 1; y <= F + 24; y++) {
            boolean hole = arch(across, y, rad) || (side && arch(along, y, 11));
            if (!hole) w.set(x, y, z, tile);
        }
        if (across == 0 && fm(along, 32) == 9 && u(seed, x, z, 113) < 0.6) w.set(x, F + 21, z, light);
    }

    void deep(Writer w, int x, int z, int ax, int az, long seed) {
        int ceil = F + 56, d = Math.max(Math.abs(ax), Math.abs(az));
        boolean bridge = Math.abs(ax) <= 1 || Math.abs(az) <= 1;
        w.fill(x, ceil, ceil + 1, z, tile);
        if (d <= 32) {
            int depth = d == 32 ? 1 : d == 31 ? 2 : 24;
            wet(w, x, z, depth);
            if (bridge) w.set(x, F, z, tile);
            // 池底深處有幾盞燈
            if (depth == 24 && fm(ax, 16) == 8 && fm(az, 16) == 8 && u(seed, x, z, 114) < 0.4) w.set(x, F - 24, z, light);
        } else wet(w, x, z, 0);
        // 光從很高的地方照進來
        if (d == MID - 3 && fm(ax + az, 9) < 3) w.fill(x, F + 34, F + 46, z, light);
    }
}
