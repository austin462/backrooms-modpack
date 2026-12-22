package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 20「倉庫…等候廳與霓虹區」（依 Wiki 文字與照片）：
 * - 等候廳：白牆上一道藍線、棕灰條紋地毯、灰色天花板；走廊 9 格寬 12 格高；大廳裡一排排朝同一個方向的空椅子
 * - 窗外是群星點綴的黑色虛空，窗邊比冰庫還冷
 * - 霓虹區：黑色天花板、灰色地毯、牆上的紅藍折線與紫外線燈管；地板緩緩往下沉，坡度小到幾乎感覺不出來，
 *   走到中央時你已經比入口低了 14 格，而天花板還在原來的高度
 */
public class Level20Layout implements Layout {
    static final int F = FLOOR, REGION = 240, GRID = 60, HALLW = 9, CEIL = F + 12, HALL_CEIL = F + 24, NEON_CEIL = F + 30, DROP = 14;
    static final String ID = "level_20";
    static final Block[] NEON = { ModBlocks.NEON_PINK.get(), ModBlocks.NEON_CYAN.get(), ModBlocks.NEON_ORANGE.get(), ModBlocks.NEON_GREEN.get() };

    final BlockState concrete = ModBlocks.st(ModBlocks.DRYWALL);
    final BlockState blue = Blocks.BLUE_CONCRETE.defaultBlockState();
    final BlockState carpet = ModBlocks.st(ModBlocks.WAITING_CARPET);
    final BlockState tiles = ModBlocks.st(ModBlocks.CEILING_TILE);
    final BlockState lamp = ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState();
    final BlockState black = ModBlocks.st(ModBlocks.BLACK_PLASTER);
    final BlockState gray = ModBlocks.st(ModBlocks.OFFICE_CARPET);
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    boolean neon(long seed, int x, int z) { return u(seed, fd(x, REGION), fd(z, REGION), 1) < 0.38; }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        if (neon(seed, x, z)) neonZone(w, x, z, seed); else waitingHall(w, x, z, seed);
    }

    // ---------- 等候廳 ----------
    void waitingHall(Writer w, int x, int z, long seed) {
        int ox = fm(x, GRID), oz = fm(z, GRID);
        w.set(x, F - 1, z, concrete);
        w.set(x, F, z, carpet);
        if (ox < HALLW || oz < HALLW) {
            int across = ox < HALLW && oz < HALLW ? 4 : ox < HALLW ? ox : oz, along = ox < HALLW ? z : x;
            boolean dead = u(seed, fd(x, 120), fd(z, 120), 11) < 0.25;
            w.set(x, CEIL, z, across == 4 && fm(along, 10) < 3 && !dead ? lamp : tiles);
            if (across == 4 && fm(along, 10) == 1 && !dead) w.set(x, F + 6, z, glow(11));
            w.fill(x, CEIL + 1, HALL_CEIL + 1, z, concrete);
            if (u(seed, x, z, 2) < 0.0004) w.set(x, F + 1, z, Blocks.HONEY_BLOCK.defaultBlockState());   // 從天花板掉下來的橙色果凍
            return;
        }
        int a = ox - HALLW, c = oz - HALLW, n = GRID - HALLW;   // 0..50
        long room = h(seed, fd(x, GRID), fd(z, GRID), 3);
        w.set(x, HALL_CEIL, z, tiles);
        w.set(x, HALL_CEIL + 1, z, concrete);
        if (a == 0 || c == 0 || a == n - 1 || c == n - 1) {
            int along = (a == 0 || a == n - 1) ? c : a;
            w.fill(x, F + 1, HALL_CEIL - 1, z, concrete);
            w.fill(x, F + 4, F + 5, z, blue);                    // 照片裡牆上的藍線
            if (Math.abs(along - n / 2) <= 2) { w.fill(x, F + 1, F + 7, z, air); return; }
            if (a == 0 && along == 8 && (room & 0x3) == 0) {   // 員工專用門
                BlockState staff = Exits.styled(ID, "metal");
                if (staff != null) { w.fill(x, F + 1, F + 2, z, staff); w.set(x, F + 3, z, sign); }
                return;
            }
            // 落地窗：外面是星空一樣的虛空
            if ((a == n - 1 || c == n - 1) && fm(along, 6) != 0 && Math.abs(along - n / 2) > 4 && along > 3 && along < n - 4)
                w.fill(x, F + 2, F + 19, z, u(seed, x * 7L, z * 3L, 12) < 0.02 ? Blocks.WHITE_STAINED_GLASS.defaultBlockState() : Blocks.BLACK_STAINED_GLASS.defaultBlockState());
            return;
        }
        boolean dark = (room >>> 20 & 7) < 2;
        if (!dark && fm(a, 16) >= 8 && fm(a, 16) <= 9 && fm(c, 12) == 6) { w.set(x, HALL_CEIL, z, lamp); if (fm(a, 16) == 8) w.set(x, F + 8, z, glow(12)); }
        boolean aisle = Math.abs(a - n / 2) <= 2 || Math.abs(c - n / 2) <= 2;
        if (aisle) return;
        switch ((int) Math.floorMod(room >>> 8, 5L)) {
            case 0, 1 -> {   // 幾百張朝同一個方向的空椅子
                if (fm(c, 4) == 2 && a > 3 && a < n - 4) w.set(x, F + 1, z, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
            }
            case 2 -> {      // 空的接待台，孤零零在盡頭
                if (c == 8 && a >= 10 && a <= 40) w.set(x, F + 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                if ((a == 10 || a == 40) && c >= 5 && c <= 8) w.set(x, F + 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
            }
            case 3 -> {      // 一排排編號儲物櫃
                if (fm(c, 10) == 5 && a > 5 && a < n - 6) {
                    if (fm(a, 12) == 2 && u(seed, room, a * 60L + c, 5) < 0.12) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 6));
                    else w.fill(x, F + 1, F + 3, z, fm(a, 6) == 0 ? blue : Blocks.IRON_BLOCK.defaultBlockState());
                } else if (a == 1 && c == n - 6) w.set(x, F + 1, z, Blocks.CAULDRON.defaultBlockState());
            }
            default -> {     // 幾乎什麼都沒有：一台販賣機、一座杏仁水噴泉
                if (a == n - 3 && c == 6) { w.set(x, F + 1, z, Blocks.RED_CONCRETE.defaultBlockState()); w.set(x, F + 2, z, Blocks.GLASS.defaultBlockState()); w.set(x, F + 3, z, Blocks.RED_CONCRETE.defaultBlockState()); }
                else if (a == n - 3 && c == 9) w.set(x, F + 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
            }
        }
    }

    // ---------- 霓虹區 ----------
    void neonZone(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION), lz = fm(z, REGION), d = Math.min(Math.min(lx, REGION - 1 - lx), Math.min(lz, REGION - 1 - lz));
        // 每 4 格降半格：走起來感覺不出來
        int half = Math.min(DROP * 2, Math.max(0, (d - 4) / 4));
        int y0 = F - (half + 1) / 2;
        boolean slab = (half & 1) == 1;
        w.fill(x, F - DROP - 1, y0 - 1, z, black);
        w.set(x, y0, z, gray);
        if (slab) w.set(x, y0 + 1, z, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
        w.fill(x, NEON_CEIL, NEON_CEIL + 1, z, black);
        int ground = slab ? y0 + 1 : y0;
        if (d == 0) {      // 跟外面之間的牆：只留走廊的開口，看出去是黑的
            int gx = fm(x, GRID), gz = fm(z, GRID);
            boolean passage = (lx == 0 || lx == REGION - 1) ? gz < HALLW : gx < HALLW;
            w.fill(x, passage ? CEIL : F + 1, NEON_CEIL - 1, z, black);
            return;
        }
        // 大柱牆：60 格一塊的黑盒子，外面爬著折線霓虹；裡面是遊戲房
        int ox = fm(x, GRID), oz = fm(z, GRID), a = ox - 21, c = oz - 21, n = 27;
        int color = (int) Math.floorMod(h(seed, fd(x, GRID), fd(z, GRID), 7), (long) NEON.length);
        boolean on = u(seed, fd(x, GRID), fd(z, GRID), 13) < 0.7;
        if (a >= 0 && a < n && c >= 0 && c < n) {
            boolean wall = a == 0 || c == 0 || a == n - 1 || c == n - 1;
            if (!wall) { w.set(x, F + 13, z, black); game(w, x, z, a, c, n, ground, seed); return; }
            w.fill(x, y0 + 1, NEON_CEIL - 1, z, black);
            int along = a == 0 || a == n - 1 ? c : a, zig = Math.abs(fm(along, 8) - 4);
            if (on) for (int j = 0; j < 2; j++) w.set(x, F + 4 + zig + j * 3, z, j == 0 ? NEON[0].defaultBlockState() : NEON[1].defaultBlockState());
            if (c == 0 && Math.abs(a - n / 2) <= 1) {
                long game = h(seed, fd(x, GRID), fd(z, GRID), 8);
                BlockState door = u(seed, game, 0, 9) < 0.25 ? Exits.styled(ID, "wooden") : null;
                if (door != null) { if (a == n / 2) { w.fill(x, ground + 1, ground + 2, z, door); w.set(x, ground + 3, z, sign); } }
                else w.fill(x, ground + 1, ground + 4, z, air);
                if (on) w.set(x, F + 13, z, NEON[color].defaultBlockState());
            }
            return;
        }
        // 天花板上的紫外線燈管：很遠才一條
        if (oz == 4 && fm(x, 20) < 6 && u(seed, fd(x, 20), fd(z, GRID), 14) < 0.5) w.set(x, NEON_CEIL - 1, z, ModBlocks.st(ModBlocks.NEON_PINK));
        if (ox == 4 && fm(z, 20) < 6 && u(seed, fd(x, GRID), fd(z, 20), 15) < 0.4) w.set(x, NEON_CEIL - 1, z, ModBlocks.st(ModBlocks.NEON_CYAN));
        if (u(seed, x, z, 10) < 0.0004) w.set(x, ground + 1, z, Blocks.HONEY_BLOCK.defaultBlockState());
    }

    /** 遊戲房：六邊形螢幕牆、發綠光的攀岩落腳點。 */
    void game(Writer w, int x, int z, int a, int c, int n, int ground, long seed) {
        if (a == n - 2 && c > 2 && c < n - 3) w.fill(x, ground + 1, F + 12, z, ((c / 3 + a) & 1) == 0 ? Blocks.LIME_STAINED_GLASS.defaultBlockState() : Blocks.RED_STAINED_GLASS.defaultBlockState());
        else if (c == n - 2 && u(seed, x, z, 16) < 0.25) w.set(x, F + 1 + ri(seed, x, z, 17, 10), z, ModBlocks.st(ModBlocks.NEON_GREEN));
        else if (a == n / 2 && c == n / 2) w.set(x, F + 12, z, ModBlocks.st(ModBlocks.NEON_GREEN));
    }
}
