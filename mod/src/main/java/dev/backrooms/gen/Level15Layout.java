package dev.backrooms.gen;

import dev.backrooms.ModBlocks;

import static dev.backrooms.gen.G.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

/**
 * Level 15「未來走廊」（依 Wiki 描述）：
 * - 未來主義風格的走廊，加上一些沒有照明的漆黑房間
 * - 走廊裡可以聽到遠處發動機的聲音，來自有金屬加固門、部分牆壁是厚玻璃的大房間裡的機器
 * - 機器小至筆電大小，大到無法測量；有些在生產鋼棒，大部分沒有明確的任務
 * - 白色或灰色混凝土建成，牆壁和天花板上有白色鋼管；牆壁、天花板和地板上的大燈讓走廊散發詭異的光
 * - 房間類型：引擎室、實驗室、宿舍、廚房、控制室、儲藏室（沒有杏仁水）
 */
public class Level15Layout implements Layout {
    static final int F = FLOOR, BLOCK = 24, HALL = 5, CEIL = F + 6, ROOM_TOP = F + 5;
    static final String ID = "level_15";
    enum Room { DARK, ENGINE, LAB, DORM, KITCHEN, CONTROL, STORAGE }

    final BlockState white = ModBlocks.st(ModBlocks.LAB_PANEL);
    final BlockState gray = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
    final BlockState quartz = ModBlocks.st(ModBlocks.LAB_FLOOR);
    final BlockState pipe = Blocks.QUARTZ_PILLAR.defaultBlockState();
    final BlockState light = Blocks.SEA_LANTERN.defaultBlockState();
    final BlockState glass = Blocks.TINTED_GLASS.defaultBlockState();
    final BlockState steel = Blocks.IRON_BLOCK.defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    Room room(long seed, int bx, int bz) {
        double r = u(seed, bx, bz, 1);
        return r < 0.30 ? Room.DARK : r < 0.50 ? Room.ENGINE : r < 0.60 ? Room.LAB : r < 0.70 ? Room.DORM
                : r < 0.78 ? Room.KITCHEN : r < 0.88 ? Room.CONTROL : Room.STORAGE;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int ox = fm(x, BLOCK), oz = fm(z, BLOCK), bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        w.set(x, F - 1, z, gray);
        w.fill(x, CEIL, CEIL + 1, z, white);
        if (ox < HALL || oz < HALL) { hall(w, x, z, ox, oz, seed); return; }
        room(w, x, z, ox - HALL, oz - HALL, room(seed, bx, bz), h(seed, bx, bz, 2), seed);
    }

    /** 走廊：5 格寬、5 格高；地板、牆角、天花板都有大燈，天花板兩側走著白色鋼管。 */
    void hall(Writer w, int x, int z, int ox, int oz, long seed) {
        int across = ox < HALL && oz < HALL ? Math.min(ox, oz) : ox < HALL ? ox : oz;
        int along = ox < HALL && oz < HALL ? 0 : ox < HALL ? z : x;
        w.set(x, F, z, fm(along, 8) == 0 && across == 2 ? light : quartz);
        if (across == 0 || across == 4) {
            w.set(x, CEIL - 1, z, pipe);                       // 白色鋼管
            if (fm(along, 6) == 3) w.set(x, F + 1, z, light);  // 牆腳的燈
        }
        if (across == 2 && fm(along, 4) == 0) w.set(x, CEIL, z, light);
    }

    /** 房間：19x19，四周是牆；機器房有一面厚玻璃牆和金屬加固門。 */
    void room(Writer w, int x, int z, int a, int c, Room kind, long unit, long seed) {
        int n = BLOCK - HALL;   // 19
        w.set(x, F, z, kind == Room.DARK ? gray : quartz);
        w.set(x, ROOM_TOP, z, white);
        boolean wall = a == 0 || c == 0 || a == n - 1 || c == n - 1;
        if (wall) {
            boolean machine = kind == Room.ENGINE || kind == Room.CONTROL;
            BlockState mat = machine && c == 0 && a > 2 && a < n - 3 ? glass : white;   // 面向走廊的厚玻璃
            w.fill(x, F + 1, ROOM_TOP - 1, z, mat);
            if (c == 0 && (a == n / 2 - 1 || a == n / 2 + 1) && (kind == Room.ENGINE || kind == Room.CONTROL)) w.fill(x, F + 1, F + 3, z, steel);
            if (c == 0 && a == n / 2) {    // 門
                w.fill(x, F + 1, F + 2, z, air);
                if (machine) w.set(x, F + 3, z, steel);   // 金屬加固的門框
            }
            // 引擎室後方：散發白光、裡面像夜空的門框（出口未知）
            if (kind == Room.ENGINE && c == n - 1 && a == n / 2 && u(seed, unit, 0, 3) < 0.15) {
                w.fill(x, F + 1, F + 3, z, Blocks.BLACK_STAINED_GLASS.defaultBlockState());
            }
            if (kind == Room.ENGINE && c == n - 1 && (a == n / 2 - 1 || a == n / 2 + 1) && u(seed, unit, 0, 3) < 0.15) {
                w.fill(x, F + 1, F + 3, z, Blocks.END_ROD.defaultBlockState());
            }
            return;
        }
        int ca = a - n / 2, cc = c - n / 2;
        switch (kind) {
            case DARK -> { }   // 沒有照明的漆黑房間
            case ENGINE -> {
                w.set(x, ROOM_TOP, z, (fm(a, 6) == 3 && fm(c, 6) == 3) ? light : white);
                // 大小不一的機器
                int r2 = ca * ca + cc * cc;
                if (r2 <= 16) {
                    int hgt = 3 - (int) Math.sqrt(r2) / 2;
                    w.fill(x, F + 1, F + hgt, z, r2 <= 4 ? Blocks.BLAST_FURNACE.defaultBlockState() : steel);
                    if (r2 == 0) w.fill(x, F + 1, ROOM_TOP - 1, z, Blocks.IRON_BARS.defaultBlockState());
                } else if (fm(a, 4) == 1 && fm(c, 5) == 2) {
                    w.set(x, F + 1, z, Blocks.PISTON.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.UP));
                    w.set(x, F + 2, z, Blocks.OBSERVER.defaultBlockState());
                } else if (c == 2 && a > 2 && a < n - 3) {
                    w.set(x, F + 1, z, Blocks.DISPENSER.defaultBlockState());   // 生產鋼棒的機器
                    w.set(x, F + 2, z, Blocks.IRON_BARS.defaultBlockState());
                }
            }
            case LAB -> {
                w.set(x, ROOM_TOP, z, fm(a, 4) == 2 && fm(c, 4) == 2 ? light : white);
                if ((c == 4 || c == 9 || c == 14) && a > 2 && a < n - 3) {
                    w.set(x, F + 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                    if (fm(a, 3) == 0) w.set(x, F + 2, z, Blocks.BREWING_STAND.defaultBlockState());
                }
            }
            case DORM -> {
                w.set(x, ROOM_TOP, z, fm(a, 5) == 2 && c == 9 ? light : white);
                if ((a == 2 || a == n - 3) && fm(c, 3) != 0 && c > 1 && c < n - 2) {
                    boolean head = fm(c, 3) == 1;
                    w.set(x, F + 1, z, Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH)
                            .setValue(BedBlock.PART, head ? BedPart.HEAD : BedPart.FOOT));
                }
            }
            case KITCHEN -> {
                w.set(x, ROOM_TOP, z, fm(a, 5) == 2 && fm(c, 5) == 2 ? light : white);
                if (c == n - 2 && a > 1 && a < n - 2) w.set(x, F + 1, z, fm(a, 3) == 0 ? Blocks.SMOKER.defaultBlockState() : steel);
                if (Math.abs(ca) <= 3 && cc == 0) w.set(x, F + 1, z, Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState());
            }
            case CONTROL -> {
                w.set(x, ROOM_TOP, z, fm(a, 6) == 3 && fm(c, 6) == 3 ? light : white);
                // 一排排的電腦（I.L.N. 連得上）
                if (fm(c, 4) == 3 && a > 2 && a < n - 3) {
                    w.set(x, F + 1, z, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    w.set(x, F + 2, z, fm(a, 2) == 0 ? Blocks.DAYLIGHT_DETECTOR.defaultBlockState() : Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState());
                }
            }
            case STORAGE -> {
                w.set(x, ROOM_TOP, z, ca == 0 && cc == 0 ? light : white);
                if (fm(a, 3) == 1 && c > 2 && c < n - 3) {
                    if (fm(c, 7) == 3 && u(seed, x, z, 4) < 0.5) w.chest(x, F + 1, z, Direction.EAST, h(seed, x, z, 5));
                    else w.fill(x, F + 1, F + 2, z, Blocks.BARREL.defaultBlockState());
                }
            }
        }
    }
}
