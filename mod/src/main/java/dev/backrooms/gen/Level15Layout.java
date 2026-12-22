package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 15「未來主義走廊」，照 Wiki 的兩張照片：
 * - 灰色的筒形拱頂長廊（27 格寬、24 格高），拱頂正中走著白色鋼管，兩側牆腳是一格一格發亮的方窗，地板會反光；直線沒有盡頭
 * - 長廊之間的房間：沒有照明的漆黑大廳、牆上寫著巨大數字的白色空房間、機器廳——
 *   Wiki：機器最小像筆電，最大能大到無法測量；這裡的機器往上往下都看不到底，走道是懸空的
 * - 沒有任何實體，沒有杏仁水；只有遠處的發動機聲
 */
public class Level15Layout implements Layout {
    static final int F = FLOOR, PZ = 96, W = 13, CROSS = 192, TOP = F + 28, ROOM_TOP = F + 90, PIT = 0;
    static final String ID = "level_15";
    enum Room { DARK, NUMBER, ENGINE, LAB, DORM, CONTROL, STORAGE }

    final BlockState white = ModBlocks.st(ModBlocks.LAB_PANEL);
    final BlockState gray = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
    final BlockState shiny = ModBlocks.st(ModBlocks.LAB_FLOOR);
    final BlockState pipe = Blocks.QUARTZ_PILLAR.defaultBlockState();
    final BlockState light = Blocks.SEA_LANTERN.defaultBlockState();
    final BlockState glass = Blocks.TINTED_GLASS.defaultBlockState();
    final BlockState steel = Blocks.IRON_BLOCK.defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();
    static final String[][] DIGITS = {
            {"111", "101", "101", "101", "111"}, {"010", "110", "010", "010", "111"}, {"111", "001", "111", "100", "111"},
            {"111", "001", "111", "001", "111"}, {"101", "101", "111", "001", "001"}, {"111", "100", "111", "001", "111"},
            {"111", "100", "111", "101", "111"}, {"111", "001", "001", "001", "001"}, {"111", "101", "111", "101", "111"}, {"111", "101", "111", "001", "111"}};

    Room room(long seed, int bx, int bz) {
        double r = u(seed, bx, bz, 1);
        return r < 0.24 ? Room.DARK : r < 0.44 ? Room.NUMBER : r < 0.72 ? Room.ENGINE : r < 0.79 ? Room.LAB : r < 0.86 ? Room.DORM : r < 0.93 ? Room.CONTROL : Room.STORAGE;
    }

    static int vault(int s) { return F + 11 + (int) Math.sqrt(Math.max(0, 13.5 * 13.5 - s * s)); }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int sz = fm(z, PZ) - W, sx = fm(x, CROSS) - W;
        boolean inX = Math.abs(sz) <= W, inZ = Math.abs(sx) <= W;
        if (inX || inZ) { hall(w, x, z, sx, sz, inX, inZ, seed); return; }
        // 兩條長廊之間：每 82 x 69 一個房間（x 方向一段 165 切成兩間）
        int lx = fm(x, CROSS) - (2 * W + 1), half = (CROSS - 2 * W - 1) / 2;
        int i = lx < half ? 0 : 1, a = lx - i * half, nx = i == 0 ? half : CROSS - 2 * W - 1 - half;
        int c = fm(z, PZ) - (2 * W + 1), nz = PZ - 2 * W - 1;
        int bx = fd(x, CROSS) * 2 + i, bz = fd(z, PZ);
        room(w, x, z, a, c, nx, nz, room(seed, bx, bz), h(seed, bx, bz, 2), seed);
    }

    void hall(Writer w, int x, int z, int sx, int sz, boolean inX, boolean inZ, long seed) {
        int s = inX && inZ ? Math.min(Math.abs(sx), Math.abs(sz)) : inX ? Math.abs(sz) : Math.abs(sx);
        int along = inX ? x : z;
        boolean dead = u(seed, fd(x, 128), fd(z, 96), 4) < 0.25;
        w.set(x, F - 1, z, gray);
        w.set(x, F, z, shiny);
        int v = vault(s);
        w.fill(x, v, TOP, z, gray);
        if (fm(along, 12) == 0 && s < W) w.set(x, v - 1, z, white);     // 肋條
        if (s == 0 || s == 2) w.set(x, v - (s == 0 ? 2 : 1), z, pipe);
        if (s == W && !(inX && inZ)) {
            w.fill(x, F + 1, v, z, gray);
            int m = fm(along, 6);
            if (m < 3 && !dead) w.fill(x, F + 2, F + 4, z, light);          // 牆腳發亮的方窗
            else if (m < 3) w.fill(x, F + 2, F + 4, z, glass);
            // 房間的入口：每間正中間（沿 x 的長廊才有）
            if (inX && !inZ) {
                int lx = fm(x, CROSS) - (2 * W + 1), half = (CROSS - 2 * W - 1) / 2, a = lx % half;
                if (Math.abs(a - half / 2) <= 2) w.fill(x, F + 1, F + 6, z, air);
                if (a == 12 && u(seed, x, z, 6) < 0.25) {
                    BlockState door = Exits.door(ID, h(seed, x, z, 7));
                    if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, ModBlocks.EXIT_SIGN.get().defaultBlockState()); }
                }
            }
        }
    }

    void room(Writer w, int x, int z, int a, int c, int nx, int nz, Room kind, long unit, long seed) {
        boolean wall = a == 0 || c == 0 || a == nx - 1 || c == nz - 1;
        boolean machine = kind == Room.ENGINE;
        int top = machine ? ROOM_TOP : TOP + 8, ca = a - nx / 2, cc = c - nz / 2;
        w.set(x, F, z, kind == Room.DARK ? gray : shiny);
        w.set(x, F - 1, z, gray);
        w.fill(x, top, top + 1, z, kind == Room.DARK || machine ? gray : white);
        if (wall) {
            if (machine) w.fill(x, PIT, F, z, gray);
            w.fill(x, F + 1, top - 1, z, kind == Room.DARK || machine ? gray : white);
            boolean door = (c == 0 || c == nz - 1) && Math.abs(a - nx / 2) <= 2;
            if (door) w.fill(x, F + 1, F + 6, z, air);
            else if (c == 0 || c == nz - 1) {
                if (Math.abs(a - nx / 2) == 3 && (machine || kind == Room.CONTROL)) w.fill(x, F + 1, F + 7, z, steel);  // 金屬加固的門
                // 白色大廳：牆上一個巨大的數字
                if (kind == Room.NUMBER && c == nz - 1) {
                    int px = fd(a - 12, 4), py = fd(F + 27 - 0, 1);
                    String[] g = DIGITS[(int) Math.floorMod(unit, 10L)];
                    for (int y = F + 8; y < F + 28; y++) {
                        int row = 4 - (y - F - 8) / 4;
                        if (px >= 0 && px < 3 && g[row].charAt(2 - px) == '1') w.set(x, y, z, Blocks.BLACK_CONCRETE.defaultBlockState());
                    }
                }
            } else if (machine && a == 0 && Math.abs(cc) <= 3 && u(seed, unit, 0, 3) < 0.15) {
                // 引擎室深處：散發白光、裡面像夜空的門框（Wiki：唯一可能的出口，通往哪裡沒有人知道）
                w.fill(x, F + 1, F + 11, z, Math.abs(cc) == 3 ? light : Blocks.BLACK_STAINED_GLASS.defaultBlockState());
                w.set(x, F + 11, z, light);
            } else if (kind == Room.NUMBER && a == 0 && fm(c, 10) >= 3 && fm(c, 10) <= 7) w.fill(x, F + 4, top - 5, z, light);   // 窗光
            return;
        }
        switch (kind) {
            case DARK -> { if (a == nx / 2 && c == nz / 2 && (unit & 3) == 0) w.set(x, F + 1, z, Blocks.QUARTZ_STAIRS.defaultBlockState()); }
            case NUMBER -> { }                         // 什麼都沒有
            case ENGINE -> engine(w, x, z, a, c, ca, cc, nx, nz, unit, seed);
            case LAB -> {
                lights(w, x, z, a, c, top, 16);
                if (fm(c, 14) == 7 && a > 8 && a < nx - 9 && Math.abs(ca) > 3) {
                    w.set(x, F + 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                    if (fm(a, 6) == 0 && u(seed, x, z, 8) < 0.4) w.set(x, F + 2, z, Blocks.BREWING_STAND.defaultBlockState());
                }
            }
            case DORM -> {
                lights(w, x, z, a, c, top, 24);
                // 上百張一模一樣的床
                if (fm(a, 5) == 2 && Math.abs(ca) > 3 && fm(c, 6) >= 2 && fm(c, 6) <= 3) w.set(x, F + 1, z, Blocks.WHITE_BED.defaultBlockState()
                        .setValue(BedBlock.FACING, Direction.NORTH).setValue(BedBlock.PART, fm(c, 6) == 2 ? BedPart.HEAD : BedPart.FOOT));
            }
            case CONTROL -> {
                lights(w, x, z, a, c, top, 24);
                if (fm(c, 8) == 4 && a > 6 && a < nx - 7 && Math.abs(ca) > 3) {   // 一排排的電腦
                    w.set(x, F + 1, z, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    if (fm(a, 3) != 0) w.set(x, F + 2, z, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState());
                }
            }
            case STORAGE -> {
                lights(w, x, z, a, c, top, 24);
                if (fm(a, 9) < 2 && fm(c, 20) > 3 && Math.abs(ca) > 3) {
                    if (fm(a, 9) == 0 && fm(c, 20) == 10 && u(seed, x, z, 9) < 0.2) w.chest(x, F + 1, z, Direction.WEST, h(seed, x, z, 5));
                    else for (int y = F + 1; y <= F + 20; y++) w.set(x, y, z, (y - F) % 4 == 0 ? steel : Blocks.BARREL.defaultBlockState());
                }
            }
        }
    }

    void lights(Writer w, int x, int z, int a, int c, int top, int step) {
        if (fm(a, step) == step / 2 && fm(c, step) == step / 2) w.set(x, top, z, light);
    }

    /** 機器廳：地板是懸在半空的十字走道，三台圓柱形的機器從黑暗裡長出來、又長進黑暗裡。 */
    void engine(Writer w, int x, int z, int a, int c, int ca, int cc, int nx, int nz, long unit, long seed) {
        boolean ring = a <= 5 || c <= 5 || a >= nx - 6 || c >= nz - 6, walk = Math.abs(ca) <= 2;
        w.set(x, PIT, z, gray);          // 掉下去不會摔死：在黑暗裡切出（見 CommonEvents）
        if (!ring && !walk) { w.set(x, F, z, air); w.set(x, F - 1, z, air); }
        else {
            boolean edge = !ring && Math.abs(ca) == 2 || ring && !walk && (a == 5 || c == 5 || a == nx - 6 || c == nz - 6) && a >= 5 && c >= 5 && a <= nx - 6 && c <= nz - 6;
            w.set(x, F, z, ModBlocks.st(ModBlocks.METAL_GRATING));
            if (edge) w.set(x, F + 1, z, Blocks.IRON_BARS.defaultBlockState());
        }
        int mx = Math.abs(ca) - 19;
        double d = Math.sqrt(mx * mx + cc * cc);
        if (d <= 13.4) for (int y = PIT + 2; y < ROOM_TOP; y++) {
            int k = fm(y + (ca > 0 ? 7 : 0), 14);
            double r = k < 3 ? 13.4 : k == 7 ? 10 : 11.5;
            if (d <= r) w.set(x, y, z, k < 3 ? steel : d > 9 ? white : gray);
            if (k == 7 && d > 9 && d <= 10 && u(seed, x, z, y) < 0.12) w.set(x, y, z, light);
        }
        if (ring && (a == 1 || a == nx - 2) && fm(c, 16) == 8) w.set(x, F + 8, z, light);
    }
}
