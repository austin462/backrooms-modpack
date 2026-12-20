package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 20「玻瑞阿斯的建築／娛樂區」（依 Wiki 描述）：延伸至未知距離、用來舉辦活動的大型建築，分兩區。
 * 等候廳：白色混凝土走廊、棕色地毯、灰色瓷磚天花板；散落著儲物櫃、垃圾桶、沙發、桌椅、空的接待台、
 *        杏仁水噴泉、販賣機；窗戶隨處可見，窗外是群星點綴的黑色虛空（切入窗戶 → Level 24／78）；
 *        員工專用門通往 Level 2（最推薦的出口）
 * 霓虹區：黑色瓷磚天花板、灰色地毯、霓虹燈的大廳；有通往各種「遊戲」的門（極小機率通往 Level 4／21／36，附近總有出口標誌）
 * 天花板偶爾會掉下來源不明的橙色果凍狀物質。
 */
public class Level20Layout implements Layout {
    static final int F = FLOOR, REGION = 96, GRID = 20, HALLW = 5, CEIL = F + 5, NEON_CEIL = F + 9;
    static final String ID = "level_20";
    static final Block[] NEON = { ModBlocks.NEON_PINK.get(), ModBlocks.NEON_GREEN.get(), ModBlocks.NEON_ORANGE.get(), ModBlocks.NEON_CYAN.get() };
    static final Block[] NEON_GLASS = { Blocks.MAGENTA_STAINED_GLASS, Blocks.LIME_STAINED_GLASS, Blocks.ORANGE_STAINED_GLASS, Blocks.CYAN_STAINED_GLASS };

    final BlockState concrete = ModBlocks.st(ModBlocks.DRYWALL);
    final BlockState carpet = ModBlocks.st(ModBlocks.WAITING_CARPET);
    final BlockState tiles = ModBlocks.st(ModBlocks.CEILING_TILE);
    final BlockState lamp = ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState();
    final BlockState black = ModBlocks.st(ModBlocks.BLACK_PLASTER);
    final BlockState gray = ModBlocks.st(ModBlocks.OFFICE_CARPET);
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    boolean neon(long seed, int x, int z) {
        return u(seed, fd(x, REGION), fd(z, REGION), 1) < 0.35;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        if (neon(seed, x, z)) neonZone(w, x, z, seed);
        else waitingHall(w, x, z, seed);
    }

    // ---------- 等候廳 ----------
    void waitingHall(Writer w, int x, int z, long seed) {
        int ox = fm(x, GRID), oz = fm(z, GRID);
        w.set(x, F - 1, z, concrete);
        w.set(x, F, z, carpet);
        w.set(x, CEIL, z, tiles);
        w.fill(x, CEIL + 1, NEON_CEIL + 1, z, concrete);
        boolean hall = ox < HALLW || oz < HALLW;
        if (hall) {
            int across = ox < HALLW && oz < HALLW ? 2 : ox < HALLW ? ox : oz;
            int along = ox < HALLW ? z : x;
            if (across == 2 && fm(along, 5) == 0) w.set(x, CEIL, z, lamp);
            if (u(seed, x, z, 2) < 0.0006) w.set(x, F + 1, z, Blocks.HONEY_BLOCK.defaultBlockState());   // 從天花板掉下來的橙色果凍
            return;
        }
        // 房間（休息室）：外牆上有窗戶，窗外是黑色虛空
        int a = ox - HALLW, c = oz - HALLW, n = GRID - HALLW;   // 0..14
        long room = h(seed, fd(x, GRID), fd(z, GRID), 3);
        boolean wall = a == 0 || c == 0 || a == n - 1 || c == n - 1;
        if (wall) {
            w.fill(x, F + 1, CEIL - 1, z, concrete);
            int along = (a == 0 || a == n - 1) ? c : a;
            if (along == n / 2 || along == n / 2 + 1) { w.fill(x, F + 1, F + 2, z, air); return; }   // 門口
            // 員工專用門
            if (a == 0 && along == 3 && (room & 0x7) == 0) {
                BlockState staff = Exits.styled(ID, "metal");
                if (staff != null) { w.fill(x, F + 1, F + 2, z, staff); w.set(x, F + 3, z, sign); }
                return;
            }
            // 窗戶：外面是群星點綴的虛空。偶爾有一扇可以切入（Level 24／78）
            if ((a == n - 1 || c == n - 1) && fm(along, 4) != 0 && along > 1 && along < n - 2) {
                boolean clip = Exits.noclip(ID) && u(seed, x, z, 4) < 0.02;
                w.fill(x, F + 2, F + 3, z, clip ? ModBlocks.NOCLIP_BLOCK.get().defaultBlockState() : Blocks.BLACK_STAINED_GLASS.defaultBlockState());
            }
            return;
        }
        if (fm(a, 5) == 2 && fm(c, 5) == 2) w.set(x, CEIL, z, lamp);
        switch ((int) Math.floorMod(room >>> 8, 4L)) {
            case 0 -> {   // 一排排等候用的椅子
                if (c % 3 == 0 && a > 1 && a < n - 2) w.set(x, F + 1, z, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
            }
            case 1 -> {   // 空的接待台
                if (c == 4 && a >= 4 && a <= 10) w.set(x, F + 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                if (c == 3 && (a == 4 || a == 10)) w.set(x, F + 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
            }
            case 2 -> {   // 儲物櫃（巧克力棒、汽水）、垃圾桶
                if (c == 1 && a > 1 && a < n - 2) {
                    if (fm(a, 4) == 2 && u(seed, room, a, 5) < 0.4) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 6));
                    else w.fill(x, F + 1, F + 2, z, Blocks.IRON_BLOCK.defaultBlockState());
                } else if (a == 1 && c == n - 2) w.set(x, F + 1, z, Blocks.CAULDRON.defaultBlockState());
            }
            default -> {  // 沙發、桌子、販賣機、杏仁水噴泉
                if (c == 3 && a >= 3 && a <= 6) w.set(x, F + 1, z, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                else if (c == 5 && a == 4) { w.set(x, F + 1, z, Blocks.DARK_OAK_FENCE.defaultBlockState()); w.set(x, F + 2, z, Blocks.DARK_OAK_PRESSURE_PLATE.defaultBlockState()); }
                else if (a == n - 2 && c == 2) { w.set(x, F + 1, z, Blocks.RED_CONCRETE.defaultBlockState()); w.set(x, F + 2, z, Blocks.GLASS.defaultBlockState()); w.set(x, F + 3, z, Blocks.RED_CONCRETE.defaultBlockState()); }
                else if (a == n - 2 && c == 4) w.set(x, F + 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
            }
        }
    }

    // ---------- 霓虹區 ----------
    void neonZone(Writer w, int x, int z, long seed) {
        int ox = fm(x, 24), oz = fm(z, 24);
        w.set(x, F - 1, z, black);
        w.set(x, F, z, gray);
        w.set(x, NEON_CEIL, z, black);
        w.set(x, NEON_CEIL + 1, z, black);
        // 區域邊緣：跟等候廳之間的牆，只留走廊的開口
        boolean border = !neon(seed, x + 1, z) || !neon(seed, x - 1, z) || !neon(seed, x, z + 1) || !neon(seed, x, z - 1);
        if (border) {
            // 等候廳走廊正中間 3 格穿過邊界牆，其他地方是實牆
            int gx = fm(x, GRID), gz = fm(z, GRID);
            boolean passage = (gx >= 1 && gx <= 3) || (gz >= 1 && gz <= 3);
            w.fill(x, passage ? CEIL : F + 1, NEON_CEIL - 1, z, black);
            return;
        }
        int color = (int) Math.floorMod(h(seed, fd(x, 24), fd(z, 24), 7), (long) NEON.length);
        // 霓虹燈條：沿著每個大廳的邊
        if ((ox == 0 || oz == 0)) {
            w.set(x, NEON_CEIL - 1, z, NEON[color].defaultBlockState());
            w.set(x, NEON_CEIL - 2, z, NEON_GLASS[color].defaultBlockState());
        }
        // 遊戲房：每個大廳中間一個小房間，門上方有霓虹招牌
        int a = ox - 8, c = oz - 8;
        if (a >= 0 && a <= 7 && c >= 0 && c <= 7) {
            boolean wall = a == 0 || c == 0 || a == 7 || c == 7;
            if (wall) {
                w.fill(x, F + 1, F + 4, z, black);
                w.set(x, F + 5, z, NEON_GLASS[color].defaultBlockState());
                if (c == 0 && a == 3) {
                    long game = h(seed, fd(x, 24), fd(z, 24), 8);
                    BlockState door = u(seed, game, 0, 9) < 0.08 ? Exits.styled(ID, "wooden") : null;
                    if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
                    else w.fill(x, F + 1, F + 2, z, air);
                }
                if (c == 0 && a == 4) w.fill(x, F + 1, F + 2, z, air);
            } else {
                w.set(x, F + 5, z, black);
                // 遊戲：綠與紅（六邊形螢幕）、攀岩（發綠光的落腳點）
                if (a == 6 && c >= 1 && c <= 6) w.fill(x, F + 1, F + 4, z, ((c + a) & 1) == 0 ? Blocks.LIME_STAINED_GLASS.defaultBlockState() : Blocks.RED_STAINED_GLASS.defaultBlockState());
                if (a == 3 && c == 3) w.set(x, F + 4, z, ModBlocks.st(ModBlocks.NEON_GREEN));
            }
            return;
        }
        if (u(seed, x, z, 10) < 0.0006) w.set(x, F + 1, z, Blocks.HONEY_BLOCK.defaultBlockState());
    }
}
