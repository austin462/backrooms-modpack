package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 後室意志的肚子裡：一個圓形的空洞，像把 Level 0 捲起來做成的房間。中央是塔，兩圈柱子是掩護也是燈。每個玩家一個。 */
public final class WillLayout implements Layout {
    public static final int CELL = 512, MID = 256, R = 55, HIGH = 44;
    public static final Supplier<BlockState> FLOOR_BLOCK = () -> ModBlocks.DAMP_CARPET.get().defaultBlockState();
    /** 柱子中心（相對塔心）。四條根的正前方刻意沒有柱子。 */
    public static final List<int[]> PILLARS = new ArrayList<>();
    /** 每根柱子上的燈（相對柱心）。 */
    public static final int[][] LAMPS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static {
        ring(20, 8, 22.5);
        ring(38, 16, 11.25);
    }

    private static void ring(int r, int n, double off) {
        for (int i = 0; i < n; i++) { double a = Math.toRadians(off + i * 360.0 / n); PILLARS.add(new int[]{(int) Math.round(r * Math.cos(a)), (int) Math.round(r * Math.sin(a))}); }
    }

    public static boolean floor(int x, int z) { return x * x + z * z <= R * R && (Math.abs(x) > 7 || Math.abs(z) > 7); }

    @Override
    public void column(Writer w, int wx, int wz, long seed) {
        int x = fm(wx, CELL) - MID, z = fm(wz, CELL) - MID;
        double r = Math.sqrt(x * x + z * z);
        if (r > R + 4) return;
        BlockState wall = ModBlocks.YELLOW_WALLPAPER.get().defaultBlockState(), old = ModBlocks.PEELING_WALLPAPER.get().defaultBlockState(), red = ModBlocks.RED_WALLPAPER.get().defaultBlockState();
        w.fill(wx, FLOOR + HIGH, FLOOR + HIGH + 1, wz, ModBlocks.CEILING_TILE.get().defaultBlockState());
        if (r > R) {                                     // 外牆：越高越舊，高處有亮著的小窗，下面走不上去
            for (int y = 0; y < HIGH; y++) w.set(wx, FLOOR + y, wz, u(seed, wx / 3, wz / 3, y / 4) < y / 60.0 ? old : wall);
            double a = Math.toDegrees(Math.atan2(z, x)) + 360;
            if (r <= R + 1 && a % 15 < 2.2) for (int y : new int[]{14, 26}) { w.fill(wx, FLOOR + y, FLOOR + y + 2, wz, ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState()); }
            return;
        }
        if (Math.abs(x) <= 7 && Math.abs(z) <= 7) { w.fill(wx, FLOOR, FLOOR + HIGH - 1, wz, red); return; }
        w.set(wx, FLOOR, wz, FLOOR_BLOCK.get());
        for (int[] p : PILLARS) {
            int dx = x - p[0], dz = z - p[1];
            if (Math.abs(dx) > 1 || Math.abs(dz) > 1) continue;
            w.fill(wx, FLOOR + 1, FLOOR + HIGH - 1, wz, wall);
            w.set(wx, FLOOR + 1, wz, ModBlocks.YELLOW_WALLPAPER_RAIL.get().defaultBlockState());
            if (dx == 0 ^ dz == 0) w.set(wx, FLOOR + 5, wz, ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState());
        }
    }
}
