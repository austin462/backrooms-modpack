package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 8「岩洞系統」，照 Wiki 的照片：
 * - 黑色的地底湖，倒掛的鐘乳石；高到手電筒照不到頂的大洞窟；兩側岩壁夾著的細長峽谷；洞頂像星空一樣的螢光
 * - 大洞窟最高 100 格，幾百格寬；連接它們的是 3–6 格寬、三四十格高的裂縫
 * 地面與洞頂都是連續的高度場，湖面全部在同一個高度，所以水不會流。
 */
public class Level8Layout implements Layout {
    static final int F = FLOOR, WATER = F - 3, TOP = F + 118;
    static final String ID = "level_8";
    final BlockState stone = Blocks.STONE.defaultBlockState(), deep = Blocks.DEEPSLATE.defaultBlockState(), tuff = Blocks.TUFF.defaultBlockState();
    final BlockState drip = Blocks.DRIPSTONE_BLOCK.defaultBlockState(), water = Blocks.WATER.defaultBlockState();
    final BlockState lichen = Blocks.GLOW_LICHEN.defaultBlockState();

    static double noise(long seed, int x, int z, int s, long salt) {
        int x0 = fd(x, s), z0 = fd(z, s);
        double fx = fm(x, s) / (double) s, fz = fm(z, s) / (double) s;
        fx = fx * fx * (3 - 2 * fx); fz = fz * fz * (3 - 2 * fz);
        double a = u(seed, x0, z0, salt), b = u(seed, x0 + 1, z0, salt), c = u(seed, x0, z0 + 1, salt), d = u(seed, x0 + 1, z0 + 1, salt);
        return (a * (1 - fx) + b * fx) * (1 - fz) + (c * (1 - fx) + d * fx) * fz;
    }

    static int ground(long seed, int x, int z) {
        double lake = Math.max(0, noise(seed, x, z, 72, 1) - 0.55) * 60;
        return (int) Math.round(F + 1 + noise(seed, x, z, 22, 2) * 5 + noise(seed, x, z, 7, 3) * 2 - 3 - lake);
    }

    /** 洞頂高度；回傳 0 = 這一柱是實心岩石。 */
    static int roof(long seed, int x, int z) {
        double big = noise(seed, x, z, 90, 4) * 0.75 + noise(seed, x, z, 28, 5) * 0.25;
        double hall = big - 0.47, r = 0;
        if (hall > 0) r = Math.sqrt(hall) * 210 * (0.75 + 0.25 * noise(seed, x, z, 11, 6));
        // 裂縫：兩組彎彎曲曲的線
        double k1 = Math.abs(noise(seed, x, z, 46, 7) - 0.5), k2 = Math.abs(noise(seed, x, z, 58, 8) - 0.5);
        double k = Math.min(k1, k2);
        if (k < 0.045) r = Math.max(r, 38 * (1 - k / 0.045) + 6 * noise(seed, x, z, 9, 9));
        return r < 1 ? 0 : (int) Math.min(TOP - 4, F + 2 + r);
    }

    /** 鐘乳石／石筍：每 9 格一根，圓錐形。回傳這一柱往下伸多長。 */
    static double cone(long seed, int x, int z, long salt, int len) {
        int cx = fd(x, 9), cz = fd(z, 9);
        if (u(seed, cx, cz, salt) > 0.4) return 0;
        double dx = x - (cx * 9 + 3 + ri(seed, cx, cz, salt + 1, 3)), dz = z - (cz * 9 + 3 + ri(seed, cx, cz, salt + 2, 3));
        double l = 4 + u(seed, cx, cz, salt + 3) * len, rad = 1.2 + l / 14;
        return Math.max(0, l * (1 - Math.sqrt(dx * dx + dz * dz) / rad));
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int g = ground(seed, x, z), r = roof(seed, x, z);
        w.set(x, 0, z, Blocks.BEDROCK.defaultBlockState());
        w.fill(x, 1, F - 12, z, deep);
        if (r == 0) {
            rock(w, x, z, F - 11, TOP, seed);
            int t = fm(z, 140) - 70, fl = WATER + 1;      // 銀色物質包裹的狹窄隧道（Level 75）
            if (Math.abs(t) <= 1) { w.fill(x, fl, fl + 3, z, Blocks.IRON_BLOCK.defaultBlockState()); if (t == 0) w.fill(x, fl + 1, fl + 2, z, Blocks.AIR.defaultBlockState()); }
            return;
        }
        double room = r - Math.max(g, WATER);
        int down = (int) Math.min(cone(seed, x, z, 20, 34), room * 0.7), up = (int) Math.min(cone(seed, x, z, 30, 12), room * 0.3);
        rock(w, x, z, F - 11, Math.max(g, F - 11), seed);
        if (up > 0 && r - g > 12) w.fill(x, g + 1, g + up, z, drip); else up = 0;
        int top = g + up;
        if (top < WATER) w.fill(x, top + 1, WATER, z, water);
        if (r <= Math.max(top, WATER) + 1) { rock(w, x, z, Math.max(top, WATER) + 1, r, seed); }
        int roofY = r;
        if (down > 0 && r - g > 12) { w.fill(x, r - down, r - 1, z, drip); roofY = r - down; }
        rock(w, x, z, r, TOP, seed);
        if (top >= WATER && up == 0 && G.u(seed, G.fd(x, 48), G.fd(z, 48), 12) < 0.25 && Math.hypot(fm(x, 48) - 24, fm(z, 48) - 24) < 4.5) { w.set(x, top, z, ModBlocks.more("tar")); return; }   // 焦油坑（Level 41）
        int air = roofY - Math.max(top, WATER) - 1;
        if (air < 2) return;
        // 洞頂的螢光：一片一片的，像星空
        if (down == 0 && noise(seed, x, z, 34, 10) > 0.5 && u(seed, x, z, 11) < 0.10)
            w.set(x, r - 1, z, lichen.setValue(MultifaceBlock.getFaceProperty(Direction.UP), true));
        else if (top >= WATER && u(seed, x, z, 5) < 0.003) w.set(x, top + 1, z, lichen.setValue(MultifaceBlock.getFaceProperty(Direction.DOWN), true));
        // 洞頂的通風口：只開在搆得到的矮處
        if (air <= 4 && air >= 2 && top >= WATER && down == 0 && u(seed, x, z, 6) < 0.006) {
            BlockState vent = Exits.door(ID, h(seed, x, z, 7));
            if (vent != null) w.set(x, r, z, vent);
        }
        if (top >= WATER && up == 0 && u(seed, x, z, 8) < 0.0003) w.chest(x, top + 1, z, Direction.NORTH, h(seed, x, z, 9));
    }

    void rock(Writer w, int x, int z, int y0, int y1, long seed) {
        int j = ri(seed, x, z, 4, 3);
        for (int y = y0; y <= y1; y++) w.set(x, y, z, y < F - 10 ? deep : fm(y + j, 9) == 0 ? tuff : stone);
    }
}
