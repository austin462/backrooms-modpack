package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 13「溫水煮青蛙」（依 Wiki 文字與照片）：
 * - 20 世紀的公寓大樓，走廊極其單調，米白色的牆、深色踢腳線，一排日光燈一直退到黑暗裡，綿延數英里
 * - 巨構：八層樓、每層 12 格高；東西向的走廊幾百格都沒有轉角
 * - 天井：一整塊從一樓空到頂的空洞，四面全是一模一樣的門和陽台；有些燈亮著
 * - 樓梯井：繞著空洞往上爬
 * - 每間公寓幾乎一模一樣：廚房、客廳、臥室、浴室
 * 出口：單調、不顯眼的木門；底層的樓梯井門；切入壁紙顏色比較深黃的牆
 */
public class Level13Layout implements Layout {
    static final int F = FLOOR, STORY = 12, FLOORS = 8, BLOCK = 34, HALL = 5, N = BLOCK - HALL, ROOF = F + STORY * FLOORS;
    static final String ID = "level_13";
    enum Kind { FLATS, WELL, STAIRS }

    final BlockState plaster = ModBlocks.st(ModBlocks.DRYWALL);
    final BlockState beige = ModBlocks.st(ModBlocks.APARTMENT_WALLPAPER);
    final BlockState skirting = Blocks.DARK_OAK_PLANKS.defaultBlockState();
    final BlockState lino = ModBlocks.st(ModBlocks.LINOLEUM);
    final BlockState hallCarpet = ModBlocks.st(ModBlocks.HALLWAY_CARPET);
    final BlockState concrete = Blocks.GRAY_CONCRETE.defaultBlockState();
    final BlockState tile = Blocks.WHITE_TERRACOTTA.defaultBlockState();
    final BlockState lamp = ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    static int base(int k) { return F + STORY * k; }

    Kind kind(long seed, int bx, int bz) {
        // 相鄰兩塊合成一個大天井；每 3x3 塊固定有一座樓梯
        if (fm(bx, 3) == 1 && fm(bz, 3) == 1) return Kind.STAIRS;
        return u(seed, fd(bx, 2), fd(bz, 2), 1) < 0.28 ? Kind.WELL : Kind.FLATS;
    }

    /** 南北向的走廊：四條裡只有一條是通的，其他是牆，所以東西向的走廊看起來沒有盡頭。 */
    static boolean crossOpen(int bx) { return fm(bx, 2) == 0; }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int ox = fm(x, BLOCK), oz = fm(z, BLOCK), bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        w.set(x, F - 1, z, plaster);
        w.fill(x, ROOF, ROOF + 1, z, plaster);
        if (oz < HALL || ox < HALL) {
            boolean closed = oz >= HALL && !crossOpen(bx);
            for (int k = 0; k < FLOORS; k++) {
                int b = base(k);
                boolean dead = u(seed, fd(x, 170), fd(z, 170), 20 + k) < 0.3;        // 這一段的燈都壞了
                boolean carpeted = u(seed, fd(x, 136), fd(z, 136), 3 + k) < 0.5;
                w.set(x, b, z, carpeted ? hallCarpet : lino);
                if (closed) { w.set(x, b + 1, z, skirting); w.fill(x, b + 2, b + STORY - 1, z, plaster); continue; }
                boolean lit = (oz == 2 && fm(x, 9) < 3) || (oz >= HALL && ox == 2 && fm(z, 9) < 3);
                w.set(x, b + STORY - 1, z, lit && !dead ? lamp : plaster);
                if (lit && !dead && fm(oz == 2 ? x : z, 9) == 1) w.set(x, b + 6, z, glow(11));
            }
            return;
        }
        int a = ox - HALL, c = oz - HALL;
        switch (kind(seed, bx, bz)) {
            case STAIRS -> stairs(w, x, z, a, c, bx, bz);
            case WELL -> well(w, x, z, a, c, bx, bz, seed);
            default -> {
                for (int k = 0; k < FLOORS; k++) {
                    int qa = a < 14 ? 0 : 1, qc = c < 14 ? 0 : 1;
                    // 2x2 戶，南邊兩戶鏡射，門都開在東西向走廊
                    int ia = a - qa * 14, ic = qc == 0 ? c : N - 1 - c;
                    long unit = h(seed, bx * 2L + qa, (bz * 2L + qc) * 31 + k, 2);
                    apartment(w, x, z, Math.min(ia, 14), Math.min(ic, 14), qc == 1, base(k), k, unit, seed);
                }
            }
        }
    }

    void stairs(Writer w, int x, int z, int a, int c, int bx, int bz) {
        boolean wall = a == 0 || c == 0 || a == N - 1 || c == N - 1;
        w.set(x, F, z, concrete);
        if (!wall) {
            Stairwell.column(w, x, z, a, c, N, F, STORY, FLOORS, Blocks.STONE_BRICK_STAIRS.defaultBlockState(), concrete, lamp);
            return;
        }
        w.fill(x, F + 1, ROOF - 1, z, concrete);
        for (int k = 0; k < FLOORS; k++) if (Stairwell.doorway(a, c, N, k) && (c == 0 || c == N - 1)) w.fill(x, base(k) + 1, base(k) + 4, z, air);
        if (a == N / 2 && c == 0) {      // 底層往下的樓梯井門
            BlockState door = Exits.styled(ID, "stairwell");
            if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, ModBlocks.EXIT_SIGN.get().defaultBlockState()); }
        }
    }

    /** 天井：四面是一層層的陽台走道和一模一樣的門，中間什麼都沒有。 */
    void well(Writer w, int x, int z, int a, int c, int bx, int bz, long seed) {
        int d = Math.min(Math.min(a, N - 1 - a), Math.min(c, N - 1 - c));
        w.set(x, F, z, concrete);
        for (int k = 0; k < FLOORS; k++) {
            int b = base(k), along = a == 0 || a == N - 1 ? c : a;
            if (d == 0) {
                if (k > 0) w.set(x, b, z, plaster);
                w.fill(x, b + 1, b + STORY - 1, z, plaster);
                if (fm(along, 7) == 3) {
                    boolean real = c == 0 || c == N - 1;
                    if (real && along == 17) w.fill(x, b + 1, b + 3, z, air);          // 從走廊走進來的口
                    else door(w, x, z, b, c == 0 ? Direction.SOUTH : c == N - 1 ? Direction.NORTH : a == 0 ? Direction.EAST : Direction.WEST);
                } else if (fm(along, 7) == 5 || fm(along, 7) == 6) {
                    boolean on = u(seed, x * 31L + k, z, 21) < 0.06;                    // 極少數窗戶裡有燈
                    w.fill(x, b + 5, b + 7, z, on ? lamp : Blocks.BLACK_STAINED_GLASS.defaultBlockState());
                }
            } else if (d <= 2 && k > 0) {
                w.set(x, b, z, lino);
                if (d == 2) w.set(x, b + 1, z, Blocks.IRON_BARS.defaultBlockState());
            }
        }
    }

    void door(Writer w, int x, int z, int b, Direction facing) {
        BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing);
        w.set(x, b + 1, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        w.set(x, b + 2, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /** 一間公寓：a,c 是公寓內座標 0..14（0 與 14 是外牆）。flip = 南北鏡射。 */
    void apartment(Writer w, int x, int z, int a, int c, boolean flip, int b, int k, long unit, long seed) {
        int top = b + STORY - 1;
        w.set(x, top, z, plaster);
        boolean outer = a == 0 || c == 0 || a == 14 || c == 14;
        boolean inner = (c == 7 && !outer) || (a == 7 && c > 7 && !outer);
        Direction in = flip ? Direction.NORTH : Direction.SOUTH, out = in.getOpposite();
        if (outer || inner) {
            w.set(x, b, z, lino);
            w.set(x, b + 1, z, skirting);
            w.fill(x, b + 2, top - 1, z, outer ? plaster : beige);
            if (c == 0 && a == 4) {   // 大門（面向走廊）
                double pick = u(seed, unit, 0, 4);
                BlockState exit = pick < 0.03 ? Exits.styled(ID, "wooden") : pick < 0.045 ? Exits.styled(ID, "metal") : null;
                if (exit != null) w.fill(x, b + 1, b + 2, z, exit); else door(w, x, z, b, in);
            } else if (c == 0 && a == 10 && u(seed, unit, 0, 5) < 0.02) {
                // 壁紙顏色比較深黃的牆：貼著走就會切出到 Level 289（見 ThinWalls）
                w.fill(x, b + 1, b + 2, z, ModBlocks.YELLOW_WALLPAPER.get().defaultBlockState());
            } else if (c == 7 && (a == 4 || a == 10)) w.fill(x, b + 1, b + 5, z, air);
            return;
        }
        boolean bath = c > 7 && a > 7, bed = c > 7 && a < 7;
        w.set(x, b, z, bath ? tile : bed ? Blocks.SPRUCE_PLANKS.defaultBlockState() : lino);
        if ((a == 4 || a == 10) && (c == 4 || c == 10) && u(seed, unit, a + c, 8) < 0.45) { w.set(x, top, z, bulb); w.set(x, b + 5, z, glow(8)); }
        if (u(seed, unit, 0, 9) < 0.3) return;   // 搬空了的
        Direction west = Direction.WEST;
        if (c < 7) {   // 主房間：一邊是廚房，一邊是客廳
            if (a == 13) switch (c) {
                case 1 -> w.fill(x, b + 1, b + 2, z, Blocks.IRON_BLOCK.defaultBlockState());                       // 冰箱
                case 2 -> w.set(x, b + 1, z, Blocks.SMOKER.defaultBlockState().setValue(FurnaceBlock.FACING, west)); // 爐子
                case 3 -> w.set(x, b + 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
                case 4 -> w.set(x, b + 1, z, Blocks.CRAFTING_TABLE.defaultBlockState());
                default -> w.set(x, b + 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
            }
            else if (a == 1 && c >= 2 && c <= 4) w.set(x, b + 1, z, Blocks.BIRCH_STAIRS.defaultBlockState().setValue(StairBlock.FACING, west)); // 沙發
            else if (a == 5 && c == 3) { w.set(x, b + 1, z, Blocks.DARK_OAK_SLAB.defaultBlockState()); w.set(x, b + 2, z, Blocks.BLACK_STAINED_GLASS.defaultBlockState()); } // 電視
            else if (a >= 2 && a <= 4 && c >= 2 && c <= 4) w.set(x, b + 1, z, Blocks.LIGHT_GRAY_CARPET.defaultBlockState());
            else if (a == 9 && c == 4 && u(seed, unit, 0, 21) < 0.05) w.set(x, b + 1, z, ModBlocks.more("table_chess"));   // 自然出現的西洋棋盤（Level 157）
        } else if (bed) {
            if (a == 2 && (c == 10 || c == 11)) w.set(x, b + 1, z, Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, out)
                    .setValue(BedBlock.PART, c == 10 ? BedPart.HEAD : BedPart.FOOT));
            else if (a == 6 && c == 13) {
                if (u(seed, unit, 0, 7) < 0.25) w.chest(x, b + 1, z, west, h(seed, x, z, b)); else w.set(x, b + 1, z, Blocks.BARREL.defaultBlockState());
            } else if (a == 1 && c == 13) w.set(x, b + 1, z, Blocks.BOOKSHELF.defaultBlockState());
        } else if (bath) {
            if (a == 13 && c >= 9 && c <= 11) w.set(x, b + 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 2)); // 浴缸
            else if (a == 8 && c == 13) w.set(x, b + 1, z, Blocks.CAULDRON.defaultBlockState());
            else if (a == 10 && c == 13) w.set(x, b + 1, z, Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState());
        }
    }
}
