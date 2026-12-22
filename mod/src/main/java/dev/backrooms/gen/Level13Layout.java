package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Level 13「溫水煮青蛙」（依 Wiki 描述）：
 * - 像一座 20 世紀的公寓大樓，但房間與走廊的布局雜亂無章；走廊極其單調，漆著暗淡的白色或米色
 * - 石膏、膠合板或油氈做的走廊綿延數英里；樓梯很多（這裡做成四層樓，用折返樓梯井連接）
 * - 每間公寓幾乎一模一樣：一個有廚房和客廳的主房間，加上臥室與浴室兩間側室
 * - 冰箱、爐子、電視、沙發、床……勉強達到舒適的程度
 * 出口：單調、不顯眼的木門（Level 0 等）；在底層透過樓梯往下（樓梯井門）；切入壁紙顏色比較深黃的牆
 */
public class Level13Layout implements Layout {
    static final int F = FLOOR, STORY = 5, FLOORS = 4, BLOCK = 16, ROOF = F + STORY * FLOORS;
    static final String ID = "level_13";

    final BlockState plaster = ModBlocks.st(ModBlocks.DRYWALL);
    final BlockState beige = ModBlocks.st(ModBlocks.APARTMENT_WALLPAPER);
    final BlockState dado = Blocks.BIRCH_PLANKS.defaultBlockState();
    final BlockState lino = ModBlocks.st(ModBlocks.LINOLEUM);
    final BlockState hallCarpet = ModBlocks.st(ModBlocks.HALLWAY_CARPET);
    final BlockState plywood = Blocks.STRIPPED_BIRCH_WOOD.defaultBlockState();
    final BlockState tile = Blocks.WHITE_TERRACOTTA.defaultBlockState();
    final BlockState lamp = ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    static int base(int k) { return F + STORY * k; }

    boolean stairwell(long seed, int bx, int bz) { return u(seed, bx, bz, 1) < 0.12; }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int ox = fm(x, BLOCK), oz = fm(z, BLOCK), bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        w.set(x, F - 1, z, plaster);
        w.set(x, ROOF, z, plaster);
        boolean corridor = ox < 3 || oz < 3;
        boolean stairs = !corridor && stairwell(seed, bx, bz);
        for (int k = 0; k < FLOORS; k++) {
            int b = base(k);
            if (corridor) corridor(w, x, z, ox, oz, b, k, seed);
            else if (stairs) stairColumn(w, x, z, ox - 3, oz - 3, b, k, seed);
            else apartment(w, x, z, ox - 3, oz - 3, b, k, h(seed, bx, bz * 31 + k, 2), seed);
        }
        // 樓梯最後才放：會打穿上一層的地板
        if (stairs) for (int k = 0; k < FLOORS - 1; k++) flight(w, x, z, ox - 3, oz - 3, base(k), k);
    }

    void corridor(Writer w, int x, int z, int ox, int oz, int b, int k, long seed) {
        w.set(x, b, z, u(seed, fd(x, 48), fd(z, 48), 3 + k) < 0.5 ? hallCarpet : lino);
        boolean lit = (ox == 1 && fm(z, 7) == 3) || (oz == 1 && fm(x, 7) == 3);
        w.set(x, b + STORY - 1, z, lit ? lamp : plaster);
    }

    /** 一間公寓：a,b 是公寓內座標 0..12（0 與 12 是外牆）。 */
    void apartment(Writer w, int x, int z, int a, int c, int b, int k, long unit, long seed) {
        int top = b + STORY - 1;
        w.set(x, top, z, plaster);
        boolean outer = a == 0 || c == 0 || a == 12 || c == 12;
        boolean inner = (c == 6 && a > 0 && a < 12) || (a == 6 && c > 6 && c < 12);
        if (outer || inner) {
            w.set(x, b, z, lino);
            w.set(x, b + 1, z, outer ? dado : beige);
            w.fill(x, b + 2, top - 1, z, beige);
            if (c == 0 && a == 3) {   // 大門（面向走廊）
                BlockState exit = u(seed, unit, 0, 4) < 0.05 ? Exits.styled(ID, "wooden") : null;
                if (exit != null) { w.fill(x, b + 1, b + 2, z, exit); return; }
                BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
                w.set(x, b + 1, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
                w.set(x, b + 2, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
                return;
            }
            // 壁紙顏色比較深黃的牆：貼著走就會切出到 Level 289（見 ThinWalls）
            if (outer && c == 0 && a == 9 && u(seed, unit, 0, 5) < 0.02) {
                w.fill(x, b + 1, b + 2, z, ModBlocks.YELLOW_WALLPAPER.get().defaultBlockState());
                return;
            }
            if (c == 6 && (a == 3 || a == 9)) w.fill(x, b + 1, b + 2, z, air);   // 臥室、浴室的門口
            return;
        }
        boolean bath = c > 6 && a > 6, bed = c > 6 && a < 6;
        w.set(x, b, z, bath ? tile : bed ? Blocks.SPRUCE_PLANKS.defaultBlockState() : lino);
        if ((a == 3 && c == 3) || (a == 9 && c == 3) || (a == 3 && c == 9) || (a == 9 && c == 9)) w.set(x, top, z, bulb);
        Direction west = Direction.WEST, east = Direction.EAST;
        if (c < 6) {   // 主房間：右邊是廚房，左邊是客廳
            if (a == 11) {
                switch (c) {
                    case 1 -> { w.set(x, b + 1, z, Blocks.IRON_BLOCK.defaultBlockState()); w.set(x, b + 2, z, Blocks.IRON_BLOCK.defaultBlockState()); } // 冰箱
                    case 2 -> w.set(x, b + 1, z, Blocks.SMOKER.defaultBlockState().setValue(FurnaceBlock.FACING, west));      // 爐子
                    case 3 -> w.set(x, b + 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3)); // 水槽
                    case 4 -> w.set(x, b + 1, z, Blocks.CRAFTING_TABLE.defaultBlockState());
                    default -> w.set(x, b + 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                }
            } else if (a == 1 && c >= 2 && c <= 4) {
                w.set(x, b + 1, z, Blocks.BIRCH_STAIRS.defaultBlockState().setValue(StairBlock.FACING, west)); // 沙發
            } else if (a == 5 && c == 3) {
                w.set(x, b + 1, z, Blocks.DARK_OAK_SLAB.defaultBlockState());
                w.set(x, b + 2, z, Blocks.BLACK_STAINED_GLASS.defaultBlockState());   // 電視
            } else if (a >= 2 && a <= 4 && c >= 2 && c <= 4) {
                w.set(x, b + 1, z, Blocks.LIGHT_GRAY_CARPET.defaultBlockState());
            } else if (a == 8 && c == 3 && u(seed, unit, 0, 6) < 0.5) {
                w.set(x, b + 1, z, Blocks.OAK_FENCE.defaultBlockState()); w.set(x, b + 2, z, Blocks.OAK_PRESSURE_PLATE.defaultBlockState());
            }
        } else if (bed) {
            if (a == 2 && (c == 9 || c == 10)) {
                w.set(x, b + 1, z, Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH)
                        .setValue(BedBlock.PART, c == 9 ? BedPart.HEAD : BedPart.FOOT));
            } else if (a == 5 && c == 11) {
                if (u(seed, unit, 0, 7) < 0.25) w.chest(x, b + 1, z, west, h(seed, x, z, b));
                else w.set(x, b + 1, z, Blocks.BARREL.defaultBlockState());   // 衣櫃
            } else if (a == 1 && c == 11) w.set(x, b + 1, z, Blocks.BOOKSHELF.defaultBlockState());
        } else if (bath) {
            if (a == 11 && c >= 8 && c <= 10) w.set(x, b + 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 2)); // 浴缸
            else if (a == 7 && c == 11) w.set(x, b + 1, z, Blocks.CAULDRON.defaultBlockState());          // 馬桶
            else if (a == 9 && c == 11) w.set(x, b + 1, z, Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState()); // 洗手台
        }
    }

    /** 樓梯井：偶數層在 a=1..2 往南爬，奇數層在 a=3..4 往北爬（折返樓梯）。 */
    void stairColumn(Writer w, int x, int z, int a, int c, int b, int k, long seed) {
        int top = b + STORY - 1;
        boolean outer = a == 0 || c == 0 || a == 12 || c == 12;
        if (outer) {
            w.set(x, b, z, lino);
            w.fill(x, b + 1, top - 1, z, Blocks.GRAY_CONCRETE.defaultBlockState());
            w.set(x, top, z, plaster);
            if (c == 0 && (a == 1 || a == 2) && k == 0) w.fill(x, b + 1, b + 2, z, air);        // 底層入口
            if (c == 0 && a == 8 && k == 0) {                                                // 底層往下的樓梯井門
                BlockState door = Exits.styled(ID, "stairwell");
                if (door != null) w.fill(x, b + 1, b + 2, z, door);
            }
            return;
        }
        // 預設：混凝土地板與天花板
        w.set(x, b, z, Blocks.GRAY_CONCRETE.defaultBlockState());
        w.set(x, top, z, a == 6 && c == 6 ? lamp : plaster);
        boolean even = (k & 1) == 0;
        if (k < FLOORS - 1 && (a == 3 || a == 4) == even && c >= 2 && c <= 6) w.set(x, b + 1, z, Blocks.IRON_BARS.defaultBlockState()); // 欄杆
    }

    void flight(Writer w, int x, int z, int a, int c, int b, int k) {
        if (a == 0 || c == 0 || a == 12 || c == 12) return;
        boolean even = (k & 1) == 0;
        boolean inLane = even ? (a == 1 || a == 2) : (a == 3 || a == 4);
        if (!inLane) return;
        // 這一段樓梯：第 i 階（1..5）在 c = even ? 1+i : 7-i，高度 b+i
        int i = even ? c - 1 : 7 - c;
        if (i < 1 || i > 5) return;
        Direction up = even ? Direction.SOUTH : Direction.NORTH;
        int y = b + i;
        w.set(x, y, z, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, up));
        for (int yy = y + 1; yy <= y + 3; yy++) w.set(x, yy, z, air);   // 頭頂淨空（打穿上一層的地板）
    }
}
