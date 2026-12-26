package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Level 0「大廳」，照 Wiki 的文字與照片（見 docs/reference/level_0）。
 * 比例照照片，整個放大：天花板 10 格高，牆是散在巨大空間裡的一片片隔板，不是格子迷宮。
 * 256 格一個大區，大區的邊界是扭曲的，走著走著就換了樣子：
 *   HALLS    隔板、短走廊；裡面零星有拱廊（Arches）和樓梯
 *   PILLARS  格狀的柱廳。另外有些 1024 格的超大區域整片都是柱子
 *   HOLES    地上格狀排列的黑洞
 *   BLACKOUT 停電區：沒有燈、牆面粗糙、地板下陷積水
 *   RED      紅房間：極少見。花紋每 32 格重複一次，所以 Lobby 可以把人無縫地繞回去（走不出去）
 * 每 2048 格有一間馬尼拉房間。
 * variant：「周邊位移」用。0 是原本的樣子；其他值會換一套隔板與燈，區域種類不變。
 */
public class Level0Layout implements Layout {
    public enum Zone { HALLS, ARCHES, PILLARS, HOLES, BLACKOUT, RED, MANILA }

    static final int F = FLOOR, H = 10, CEIL = F + H + 1, MACRO = 256;
    /** 紅房間：中心往外 RED_R 格是紅的，再往外到大區邊界是壁紙剝落的警告帶；走進中心 RED_CORE 格就被困住。 */
    public static final int RED_R = 104, RED_CORE = 16;

    private static BlockState b(DeferredBlock<? extends Block> d) { return d.get().defaultBlockState(); }

    final BlockState wall = b(ModBlocks.YELLOW_WALLPAPER), wallRail = b(ModBlocks.YELLOW_WALLPAPER_RAIL), outlet = b(ModBlocks.WALLPAPER_OUTLET),
            dots = b(ModBlocks.DOTTED_WALLPAPER), dotsRail = b(ModBlocks.DOTTED_WALLPAPER_RAIL), pale = b(ModBlocks.PALE_WALLPAPER),
            rough = b(ModBlocks.ROUGH_WALLPAPER), peel = b(ModBlocks.PEELING_WALLPAPER), red = b(ModBlocks.RED_WALLPAPER), manila = b(ModBlocks.MANILA_WALLPAPER),
            carpet = b(ModBlocks.DAMP_CARPET), deep = b(ModBlocks.DEEP_CARPET), sticky = b(ModBlocks.STICKY_CARPET), fluid = b(ModBlocks.STAGNANT_FLUID),
            tile = b(ModBlocks.CEILING_TILE), vent = b(ModBlocks.CEILING_VENT), lamp = b(ModBlocks.FLUORESCENT_LIGHT),
            flicker = b(ModBlocks.FLICKERING_LIGHT), dead = b(ModBlocks.DEAD_LIGHT), black = b(ModBlocks.BLACK_PLASTER),
            sub = Blocks.SMOOTH_SANDSTONE.defaultBlockState(), glow = Blocks.LIGHT.defaultBlockState(), air = Blocks.AIR.defaultBlockState();

    // ---------- 區域 ----------

    /** 平滑的雜訊，-1..1 */
    private static double noise(long seed, double x, double z, long salt) {
        int ix = (int) Math.floor(x), iz = (int) Math.floor(z);
        double fx = x - ix, fz = z - iz;
        fx = fx * fx * (3 - 2 * fx); fz = fz * fz * (3 - 2 * fz);
        double a = u(seed, ix, iz, salt), c = u(seed, ix + 1, iz, salt), d = u(seed, ix, iz + 1, salt), e = u(seed, ix + 1, iz + 1, salt);
        return ((a + (c - a) * fx) * (1 - fz) + (d + (e - d) * fx) * fz) * 2 - 1;
    }

    private static Zone macro(long seed, int mx, int mz) {
        if (mx == 0 && mz == 0) return Zone.HALLS;
        double r = u(seed, mx, mz, 1);
        if (r < 0.02) return Zone.RED;
        if (u(seed, fd(mx, 4), fd(mz, 4), 2) < 0.06) return Zone.PILLARS;
        return r < 0.64 ? Zone.HALLS : r < 0.76 ? Zone.PILLARS : r < 0.86 ? Zone.HOLES : r < 0.98 ? Zone.BLACKOUT : Zone.HALLS;
    }

    /** 這個位置所在的紅房間中心 {x, z}；不是紅房間的大區 → null */
    public static int[] redCenter(long seed, int x, int z) {
        int mx = fd(x, MACRO), mz = fd(z, MACRO);
        return macro(seed, mx, mz) == Zone.RED ? new int[] {mx * MACRO + MACRO / 2, mz * MACRO + MACRO / 2} : null;
    }

    /** 這個 2048 大格裡馬尼拉房間的西北角 */
    static int[] manilaAt(long seed, int x, int z) {
        int gx = fd(x, 2048), gz = fd(z, 2048);
        return new int[] {gx * 2048 + 200 + ri(seed, gx, gz, 3, 1600), gz * 2048 + 200 + ri(seed, gx, gz, 4, 1600)};
    }

    public static Zone zone(long seed, int x, int z) {
        int[] m = manilaAt(seed, x, z);
        if (x >= m[0] && x <= m[0] + 14 && z >= m[1] && z <= m[1] + 11) return Zone.MANILA;
        if (redCenter(seed, x, z) != null) return Zone.RED;
        double wx = x + 30 * noise(seed, x / 44.0, z / 44.0, 5), wz = z + 30 * noise(seed, x / 44.0, z / 44.0, 6);
        Zone t = macro(seed, fd((int) Math.floor(wx), MACRO), fd((int) Math.floor(wz), MACRO));
        if (t == Zone.RED) t = Zone.HALLS;
        if (t == Zone.HALLS && u(seed, fd(x, 96), fd(z, 96), 7) < 0.09) return Zone.ARCHES;
        return t;
    }

    // ---------- 落點 ----------

    /** 頭上那盞燈亮著的空地。 */
    private static boolean lit(long seed, int x, int z) {
        return zone(seed, x, z) == Zone.HALLS && partition(seed, x, z) == 0 && u(seed, fd(x, 9), fd(z, 7), 30) >= 0.24;
    }

    /** 掉進來的地方：開著燈的大廳，附近幾盞也亮著，離停電區、洞區、紅房間都有一段路。找不到就往旁邊挪。 */
    @Override
    public net.minecraft.core.BlockPos spawn(int x, int z, long seed) {
        for (int t = 0; t < 400; t++) {
            // 燈格的正中間
            int px = fd(x, 9) * 9 + 4 + (t % 20) * 27, pz = fd(z, 7) * 7 + 3 + (t / 20) * 28, on = 0;
            if (!lit(seed, px, pz)) continue;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (lit(seed, px + i * 9, pz + j * 7)) on++;
            if (on < 6) continue;
            boolean calm = true;
            for (int i = -2; i <= 2 && calm; i++) for (int j = -2; j <= 2 && calm; j++) {
                Zone n = zone(seed, px + i * 24, pz + j * 24);
                calm = n == Zone.HALLS || n == Zone.ARCHES || n == Zone.PILLARS;
            }
            if (calm) return new net.minecraft.core.BlockPos(px, F + 1, pz);
        }
        return null;
    }

    // ---------- 生成 ----------

    @Override
    public void column(Writer w, int x, int z, long seed) { column(w, x, z, seed, 0); }

    public void column(Writer w, int x, int z, long seed, long variant) {
        long v = variant == 0 ? seed : mix(seed ^ variant);
        w.set(x, F - 1, z, sub);
        w.set(x, F, z, carpet);
        w.set(x, CEIL, z, tile);
        w.set(x, CEIL + 1, z, sub);
        switch (zone(seed, x, z)) {
            case HALLS -> halls(w, x, z, seed, v);
            case ARCHES -> arches(w, x, z, v);
            case PILLARS -> pillars(w, x, z, v, variant != 0);
            case HOLES -> holes(w, x, z, seed, v);
            case BLACKOUT -> blackout(w, x, z, seed, v);
            case RED -> red(w, x, z, seed);
            case MANILA -> manila(w, x, z, seed);
        }
    }

    /** 隔板：每 32 格一組，每組 1–5 片。回傳這一柱是哪片隔板（雜湊），0 = 空地。 */
    private static long partition(long v, int x, int z) {
        int cx = fd(x, 32), cz = fd(z, 32);
        for (int ax = cx - 1; ax <= cx + 1; ax++) for (int az = cz - 1; az <= cz + 1; az++) {
            int n = 1 + (int) (4.99 * u(v, fd(ax, 3), fd(az, 3), 20) * (0.5 + 0.5 * u(v, ax, az, 21)));
            for (int i = 0; i < n; i++) {
                long id = h(v, ax, az, 22 + i);
                int px = ax * 32 + ri(id, 0, 0, 1, 32), pz = az * 32 + ri(id, 0, 0, 2, 32);
                int len = 8 + ri(id, 0, 0, 3, 22);
                boolean alongX = ri(id, 0, 0, 4, 2) == 0;
                double kind = u(id, 0, 0, 5);
                int a = alongX ? x - px : z - pz, c = alongX ? z - pz : x - px;
                if (kind < 0.12) {                       // 一整塊方方的牆體
                    int s = 4 + ri(id, 0, 0, 6, 5);
                    if (a >= 0 && a < s && c >= 0 && c < s) return id | 1;
                } else if (kind < 0.27) {                // 走廊：兩片平行的牆
                    if (a >= 0 && a < len && (c == 0 || c == 5)) return id | 1;
                } else if (kind < 0.5) {                 // L 形
                    int l2 = 5 + ri(id, 0, 0, 7, 10);
                    if (a >= 0 && a < len && c == 0 || a == 0 && c >= 0 && c < l2) return id | 1;
                } else if (a >= 0 && a < len && c == 0) return id | 1;
            }
        }
        return 0;
    }

    private void wallpaper(Writer w, int x, int z, long id) {
        boolean dotted = u(id, 0, 0, 8) < 0.4, rail = u(id, 0, 0, 9) < 0.75;
        w.fill(x, F + 1, CEIL - 1, z, dotted ? dots : wall);
        if (rail) w.set(x, F + 1, z, dotted ? dotsRail : u(id, x, z, 10) < 0.05 ? outlet : wallRail);
    }

    /** 天花板的燈：長條、成列，但安裝得很隨便——有的壞、有的閃、有的方向不對。 */
    private void lights(Writer w, int x, int z, long v, boolean open) {
        int cx = fd(x, 9), cz = fd(z, 7), ox = fm(x, 9), oz = fm(z, 7);
        double r = u(v, cx, cz, 30);
        // 天花板很高，燈下面補看不見的光，地板才不會太暗；壞掉的燈下面就是暗的
        if (r >= 0.24 && open && (ox == 2 || ox == 6) && (oz == 1 || oz == 5)) w.set(x, F + 3, z, glow);
        boolean turned = u(v, fd(cx, 5), fd(cz, 5), 31) < 0.2;
        boolean slot = turned ? ox == 4 && oz >= 2 && oz <= 4 : oz == 3 && ox >= 3 && ox <= 5;
        if (!slot) {
            if (ox == 0 && oz == 0 && u(v, cx, cz, 32) < 0.07) w.set(x, CEIL, z, vent);
            return;
        }
        if (r < 0.10) return;
        w.set(x, CEIL, z, r < 0.17 ? dead : r < 0.24 ? flicker : lamp);
        if (r >= 0.24 && open && ox == 4 && oz == 3) w.set(x, F + 8, z, glow);
    }

    private void halls(Writer w, int x, int z, long seed, long v) {
        if (stairs(w, x, z, seed)) { lights(w, x, z, v, false); return; }
        long id = partition(v, x, z);
        if (id != 0) { wallpaper(w, x, z, id); return; }
        lights(w, x, z, v, true);
    }

    /** 樓梯：通往一塊什麼都沒有的平台，或直接撞上天花板。 */
    private boolean stairs(Writer w, int x, int z, long seed) {
        int cx = fd(x, 96), cz = fd(z, 96);
        if (u(seed, cx, cz, 40) > 0.3) return false;
        int dx = x - (cx * 96 + 20 + ri(seed, cx, cz, 41, 50)), dz = z - (cz * 96 + 20 + ri(seed, cx, cz, 42, 50));
        boolean dead = u(seed, cx, cz, 43) < 0.4;
        int top = dead ? H : 5;
        if (dx < -3 || dx > top + (dead ? 1 : 12) || dz < -1 || dz > 5) return dx >= -6 && dx <= top + 14 && dz >= -3 && dz <= 7;
        if (dx < 0) return true;
        boolean side = dz == -1 || dz == 5;
        if (dx < top) {
            if (side) { w.fill(x, F + 1, CEIL - 1, z, dots); w.set(x, F + 1, z, dotsRail); return true; }
            w.fill(x, F + 1, F + dx, z, carpet);
            w.set(x, F + 1 + dx, z, ModBlocks.DAMP_CARPET_STAIRS.get().defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.EAST).setValue(StairBlock.HALF, Half.BOTTOM));
            return true;
        }
        if (dead) { w.fill(x, F + 1, CEIL - 1, z, wall); return true; }
        w.fill(x, F + 1, F + top - 1, z, wall);
        w.set(x, F + top, z, carpet);
        if (dx == top + 12) w.fill(x, F + top + 1, CEIL - 1, z, wall);
        return true;
    }

    /** 拱廊：淺色的矮牆上一排拱形的洞，地毯很深。這裡最穩定，不參與周邊位移。 */
    private void arches(Writer w, int x, int z, long v) {
        w.set(x, F, z, deep);
        int oz = fm(z, 18), row = fd(z, 18), bay = fd(x, 7), ox = fm(x, 7);
        if (oz == 0) {
            boolean gate = fm(bay + ri(v, row, 0, 50, 6), 6) == 0;       // 每六格拱有一個可以走過去
            boolean low = fm(bay + ri(v, row, 0, 51, 4), 4) == 1;        // 有些窗台夠低，坐得上去
            if (ox == 0) { w.fill(x, F + 1, CEIL - 1, z, pale); return; }
            int sill = gate ? 0 : low ? 1 : 3;
            int arch = F + 6 + (ox == 1 || ox == 6 ? 0 : ox == 2 || ox == 5 ? 1 : 2);
            w.fill(x, F + 1, F + sill, z, pale);
            w.fill(x, arch + 1, CEIL - 1, z, pale);
            return;
        }
        // 偶爾一面橫牆，讓拱廊變成一間一間的死路
        if (fm(x, 56) == 28 && u(v, fd(x, 56), row, 52) < 0.45 && (oz < 7 || oz > 10)) { w.fill(x, F + 1, CEIL - 1, z, pale); return; }
        if (oz == 2 && ox == 3 && u(v, bay, row, 53) < 0.06) w.set(x, F + 1, z, Blocks.CAULDRON.defaultBlockState());
        lights(w, x, z, v, true);
    }

    /** 柱廳：整齊的格狀柱子，一望無際。位移過的地方會少幾根。 */
    private void pillars(Writer w, int x, int z, long v, boolean shifted) {
        int cx = fd(x, 14), cz = fd(z, 14), ox = fm(x, 14), oz = fm(z, 14);
        int sx = shifted ? ri(v, cx, cz, 60, 5) : 5, sz = shifted ? ri(v, cx, cz, 61, 5) : 5;
        if (ox >= sx && ox < sx + 4 && oz >= sz && oz < sz + 4 && !(shifted && u(v, cx, cz, 62) < 0.15)) {
            wallpaper(w, x, z, h(v, fd(cx, 8), fd(cz, 8), 63));
            return;
        }
        // 柱子之間的走道補光（少數幾格是暗的）
        if (u(v, cx, cz, 65) > 0.12 && (ox == 2 && (oz == 2 || oz == 7 || oz == 12) || oz == 2 && (ox == 7 || ox == 12))) w.set(x, F + 3, z, glow);
        if (oz == 0 && (ox <= 1 || ox == 13)) {
            boolean off = u(v, cx, cz, 64) < 0.12;
            w.set(x, CEIL, z, off ? dead : lamp);
            if (ox == 0 && !off) { w.set(x, F + 4, z, glow); w.set(x, F + 8, z, glow); }
        }
    }

    /** 洞區：一格一格的黑洞，底下是虛空。 */
    private void holes(Writer w, int x, int z, long seed, long v) {
        w.fill(x, 0, F - 5, z, black);
        w.fill(x, F - 4, F - 1, z, sub);
        int cx = fd(x, 9), cz = fd(z, 8), ox = fm(x, 9), oz = fm(z, 8);
        boolean cluster = noise(seed, cx / 6.0, cz / 6.0, 70) > -0.25;
        // 洞的四邊都要還在洞區裡，不然洞壁會破
        boolean whole = zone(seed, cx * 9 + 1, cz * 8 + 1) == Zone.HOLES && zone(seed, cx * 9 + 7, cz * 8 + 1) == Zone.HOLES
                && zone(seed, cx * 9 + 1, cz * 8 + 6) == Zone.HOLES && zone(seed, cx * 9 + 7, cz * 8 + 6) == Zone.HOLES;
        if (cluster && whole) {
            if (ox >= 2 && ox <= 6 && oz >= 2 && oz <= 5) w.fill(x, 1, F, z, air);
        } else if (!cluster) {
            long id = partition(v, x, z);
            if (id != 0) { wallpaper(w, x, z, id); return; }
        }
        lights(w, x, z, v, true);
    }

    /** 停電區：沒有燈也沒有嗡鳴，牆很粗糙，低窪的地方積水到腳踝。 */
    private void blackout(Writer w, int x, int z, long seed, long v) {
        long id = partition(v, x, z);
        if (id != 0) { w.fill(x, F + 1, CEIL - 1, z, rough); return; }
        int cx = fd(x, 9), cz = fd(z, 7), ox = fm(x, 9), oz = fm(z, 7);
        if (oz == 3 && ox >= 3 && ox <= 5 && u(v, cx, cz, 30) > 0.3) w.set(x, CEIL, z, dead);
        if (noise(seed, x / 13.0, z / 13.0, 71) > 0.1) {
            w.set(x, F - 2, z, sub);
            w.set(x, F - 1, z, carpet);
            w.set(x, F, z, fluid);
        }
    }

    private void red(Writer w, int x, int z, long seed) {
        int[] c = redCenter(seed, x, z);
        int d = Math.max(Math.abs(x - c[0]), Math.abs(z - c[1]));
        if (d > RED_R) {
            // 警告帶：越靠近，剝落的壁紙越多、地毯越厚
            double near = 1 - (d - RED_R) / (double) (MACRO / 2 - RED_R);
            long id = partition(seed, x, z);
            if (u(seed, x, z, 80) < near * 0.8) w.set(x, F, z, near > 0.6 ? sticky : deep);
            if (id == 0) { lights(w, x, z, seed, true); return; }
            wallpaper(w, x, z, id);
            for (int y = F + 1; y < CEIL; y++) if (u(seed, x * 31L + y, z, 81) < near * 0.7) w.set(x, y, z, peel);
            return;
        }
        // 花紋以 32 為週期（從中心算），這樣把人挪 32 格也看不出來
        int ox = fm(x - c[0], 32), oz = fm(z - c[1], 32);
        w.set(x, F, z, sticky);
        w.set(x, CEIL, z, red);
        boolean solid = ox >= 4 && ox <= 9 && oz >= 5 && oz <= 10            // 粗柱
                || ox >= 20 && ox <= 24 && oz >= 20 && oz <= 24
                || oz == 16 && ox >= 6 && ox <= 17 || ox == 28 && oz >= 1 && oz <= 13;
        if (solid) { w.fill(x, F + 1, CEIL - 1, z, red); return; }
        if (fm(oz, 16) == 2 && ox >= 13 && ox <= 15) w.set(x, CEIL, z, lamp);
        if (fm(oz, 16) == 2 && (ox == 1 || ox == 14 || ox == 18 || ox == 26)) w.set(x, F + 4, z, glow.setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 14));
    }

    /** 馬尼拉房間：在無盡的走廊裡難得的一間「正常」的房間。是死路。 */
    private void manila(Writer w, int x, int z, long seed) {
        int[] m = manilaAt(seed, x, z);
        int ox = x - m[0], oz = z - m[1], ceil = F + 5;
        boolean edge = ox == 0 || ox == 14 || oz == 0 || oz == 11;
        w.fill(x, ceil, CEIL - 1, z, wall);
        if (edge) {
            boolean door = oz == 11 && (ox == 7 || ox == 8);
            w.fill(x, door ? F + 4 : F + 1, CEIL - 1, z, wall);
            return;
        }
        if (ox == 1 || ox == 13 || oz == 1 || (oz == 10 && ox != 7 && ox != 8)) { w.fill(x, F + 1, ceil, z, manila); return; }
        w.set(x, ceil, z, (ox == 4 || ox == 10) && oz >= 5 && oz <= 6 ? lamp : tile);
        if (ox == 7 && oz == 2) w.lectern(x, F + 1, z, Direction.SOUTH, "backrooms.manila.title",
                List.of("backrooms.manila.0", "backrooms.manila.1", "backrooms.manila.2"));
        boolean table = (ox == 4 || ox == 5 || ox == 9 || ox == 10) && oz == 6;
        if (table) { w.set(x, F + 1, z, Blocks.OAK_FENCE.defaultBlockState()); w.set(x, F + 2, z, Blocks.OAK_PRESSURE_PLATE.defaultBlockState()); }
        if ((ox == 4 || ox == 5 || ox == 9 || ox == 10) && (oz == 5 || oz == 7))
            w.set(x, F + 1, z, Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, oz == 5 ? Direction.NORTH : Direction.SOUTH));
    }
}
