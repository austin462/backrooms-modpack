package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * Level 5「恐怖旅館」（依 Wiki 描述）：近乎無限的 1930 年代旅館。
 * - 客房走廊：紅金色壁紙、深色木牆裙、壁燈；兩側是客房門，有些房間有完整的家具
 * - 主廳（The Main Hall）：12 格高，大理石棋盤地板、吊燈、沙發與書架、各式電梯
 * - 貝弗莉室（Beverly Room）：巨大的舞廳，牆、地板和天花板上有數百扇門；中間一張小桌子，一盞巨大的吊燈
 * - 鍋爐房（The Boiler Room）：雜亂的舊機器、交錯的工業管線、熔爐
 */
public class Level5Layout implements Layout {
    static final int F = FLOOR, CEIL = F + 4, BLOCK = 16, REGION = 64;
    static final String ID = "level_5";
    enum Kind { HOTEL, MAIN_HALL, BEVERLY, BOILER }

    final BlockState paper = ModBlocks.HOTEL_WALLPAPER.get().defaultBlockState();
    final BlockState carpet = ModBlocks.HOTEL_CARPET.get().defaultBlockState();
    final BlockState wood = Blocks.DARK_OAK_PLANKS.defaultBlockState();
    final BlockState walnut = Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState();
    final BlockState marble = Blocks.SMOOTH_QUARTZ.defaultBlockState();
    final BlockState marbleDark = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
    final BlockState chain = Blocks.CHAIN.defaultBlockState();
    final BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
    final BlockState pipes = ModBlocks.RUSTY_PIPES.get().defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    Kind kind(long seed, int x, int z) {
        int rx = fd(x, REGION), rz = fd(z, REGION), lx = fm(x, REGION), lz = fm(z, REGION);
        if (lx < 8 || lx > 55 || lz < 8 || lz > 55) return Kind.HOTEL;
        double r = u(seed, rx, rz, 1);
        return r < 0.14 ? Kind.MAIN_HALL : r < 0.20 ? Kind.BEVERLY : r < 0.28 ? Kind.BOILER : Kind.HOTEL;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        Kind k = kind(seed, x, z);
        boolean edge = false;
        if (k == Kind.HOTEL) for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}})
            if (kind(seed, x + d[0], z + d[1]) != Kind.HOTEL) edge = true;
        w.set(x, F - 1, z, wood);
        switch (k) {
            case MAIN_HALL -> mainHall(w, x, z, seed);
            case BEVERLY -> beverly(w, x, z, seed);
            case BOILER -> boiler(w, x, z, seed);
            default -> {
                hotel(w, x, z, seed);
                if (edge) w.fill(x, CEIL + 1, F + 26, z, paper);
            }
        }
    }

    // ---------- 客房走廊 ----------
    void hotel(Writer w, int x, int z, long seed) {
        int ox = fm(x, BLOCK), oz = fm(z, BLOCK), bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        w.set(x, CEIL, z, wood);
        w.set(x, CEIL + 1, z, wood);
        boolean corridor = ox < 3 || oz < 3;
        if (corridor) {
            w.set(x, F, z, carpet);
            if (ox == 1 && oz == 1) w.set(x, CEIL, z, bulb);
            else if ((ox == 1 && fm(z, 6) == 3) || (oz == 1 && fm(x, 6) == 3)) w.set(x, CEIL, z, bulb);
            return;
        }
        // 走廊兩側：每格 16 的區塊裡分成 2x2 間客房（各約 6x6）
        int rx = ox - 3, rz = oz - 3;                  // 0..12
        int qx = rx < 7 ? 0 : 1, qz = rz < 7 ? 0 : 1;
        int ix = qx == 0 ? rx : rx - 7, iz = qz == 0 ? rz : rz - 7;   // 房內座標 0..6 / 0..5
        long room = h(seed, bx * 2L + qx, bz * 2L + qz, 2);
        boolean wallX = (qx == 0 && ix == 0) || (qx == 1 && ix == 5) || rx == 6;
        boolean wallZ = (qz == 0 && iz == 0) || (qz == 1 && iz == 5) || rz == 6;
        w.set(x, F, z, (room & 1) == 0 ? carpet : walnut);
        if (wallX || wallZ) {
            w.set(x, F + 1, z, wood);
            w.fill(x, F + 2, CEIL - 1, z, paper);
            // 房門：開在朝走廊的那一面
            boolean front = qz == 0 ? (iz == 0 && ix == 3 && !wallX) : false;
            boolean frontX = qx == 0 ? (ix == 0 && iz == 3 && !wallZ) : false;
            if (front || frontX) {
                double r = u(seed, room, 0, 3);
                BlockState exit = r < 0.05 ? Exits.door(ID, h(seed, room, 0, 4)) : null;
                if (exit != null) { w.fill(x, F + 1, F + 2, z, exit); w.set(x, F + 3, z, sign); return; }
                Direction facing = front ? Direction.NORTH : Direction.WEST;
                w.set(x, F + 1, z, Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
                w.set(x, F + 2, z, Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
                w.set(x, F + 3, z, gold); // 金色門牌
            } else if (fm(x + z, 5) == 0) {
                w.set(x, F + 3, z, bulb); // 燭台模樣的壁燈
            }
            return;
        }
        // 房間裡面：大多是空的，有些有完整的家具
        if (u(seed, room, 0, 5) < 0.4) {
            int fx = qx == 0 ? ix : ix, fz = qz == 0 ? iz : iz;
            if (fx == 1 && fz == 2) w.set(x, F + 1, z, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
            else if (fx == 1 && fz == 3) w.set(x, F + 1, z, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));
            else if (fx == 4 && (fz == 1 || fz == 4)) w.fill(x, F + 1, F + 2, z, Blocks.BOOKSHELF.defaultBlockState());
            else if (fx == 3 && fz == 2 && u(seed, room, 0, 6) < 0.3) w.chest(x, F + 1, z, Direction.WEST, h(seed, x, z, 7));
        }
        if (ix == 3 && iz == 3) w.set(x, CEIL, z, bulb);
    }

    // ---------- 主廳 ----------
    void mainHall(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION) - 8, lz = fm(z, REGION) - 8; // 0..47
        int top = F + 12;
        w.set(x, F, z, ((fd(lx, 2) + fd(lz, 2)) & 1) == 0 ? marble : marbleDark);
        w.set(x, top, z, wood);
        w.set(x, top + 1, z, wood);
        boolean border = lx == 0 || lx == 47 || lz == 0 || lz == 47;
        if (border) { // 牆：木牆裙、壁紙、往外的開口
            boolean opening = fm(lx == 0 || lx == 47 ? lz : lx, 16) < 3;
            if (!opening) { w.set(x, F + 1, z, wood); w.fill(x, F + 2, top - 1, z, paper); }
            else w.fill(x, CEIL, top - 1, z, paper);
            return;
        }
        // 牆邊：書架、沙發、電梯
        int d = Math.min(Math.min(lx, 47 - lx), Math.min(lz, 47 - lz));
        if (d == 1) {
            int along = lx == 1 || lx == 46 ? lz : lx;
            int m = fm(along, 12);
            Direction in = lx == 1 ? Direction.EAST : lx == 46 ? Direction.WEST : lz == 1 ? Direction.SOUTH : Direction.NORTH;
            if (m >= 4 && m <= 7) w.fill(x, F + 1, F + 3, z, Blocks.BOOKSHELF.defaultBlockState());
            else if (m == 9 || m == 10) w.set(x, F + 1, z, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, in.getOpposite())); // 古董沙發
            else if (m == 0 && u(seed, x, z, 8) < 0.5) {
                BlockState door = Exits.door(ID, h(seed, x, z, 9));
                if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
            }
            return;
        }
        // 柱子與吊燈
        if (fm(lx, 12) == 6 && fm(lz, 12) == 6) { w.fill(x, F + 1, top - 1, z, walnut); return; }
        if (fm(lx, 12) == 0 && fm(lz, 12) == 0) chandelier(w, x, z, top, 3);
        else if (Math.abs(fm(lx, 12) - (fm(lx, 12) > 6 ? 12 : 0)) <= 1 && Math.abs(fm(lz, 12) - (fm(lz, 12) > 6 ? 12 : 0)) <= 1)
            w.set(x, top - 4, z, lantern);
    }

    void chandelier(Writer w, int x, int z, int top, int drop) {
        w.fill(x, top - drop, top - 1, z, chain);
        w.set(x, top - drop - 1, z, Blocks.GLOWSTONE.defaultBlockState());
    }

    // ---------- 貝弗莉室 ----------
    void beverly(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION) - 8, lz = fm(z, REGION) - 8; // 0..47
        int top = F + 24;
        int dx = lx - 23, dz = lz - 23;
        double d = Math.sqrt((dx + 0.5) * (dx + 0.5) + (dz + 0.5) * (dz + 0.5));
        w.set(x, F, z, fm(x + z, 2) == 0 ? marble : walnut);
        w.set(x, top + 1, z, wood);
        boolean border = lx == 0 || lx == 47 || lz == 0 || lz == 47;
        // 地板和天花板上的門（活板門）
        BlockState trap = Blocks.DARK_OAK_TRAPDOOR.defaultBlockState();
        w.set(x, top, z, fm(lx, 3) == 1 && fm(lz, 4) == 1 && d > 6 ? trap.setValue(TrapDoorBlock.HALF, Half.TOP) : wood);
        if (!border && fm(lx, 5) == 2 && fm(lz, 6) == 2 && d > 8 && u(seed, x, z, 10) < 0.5) w.set(x, F + 1, z, trap);
        if (border) {
            // 牆上數百扇門：一格一格錯落排列
            Direction facing = lx == 0 ? Direction.EAST : lx == 47 ? Direction.WEST : lz == 0 ? Direction.SOUTH : Direction.NORTH;
            int along = lx == 0 || lx == 47 ? lz : lx;
            w.fill(x, F + 1, top - 1, z, paper);
            boolean opening = fm(along, 16) == 8 || fm(along, 16) == 9;
            if (opening) { w.fill(x, F + 1, F + 2, z, air); return; }
            for (int y = F + 1; y + 1 < top; y += 4) {
                if (fm(along + (y - F) / 4 * 2, 4) != 0) continue;
                w.set(x, y, z, Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
                w.set(x, y + 1, z, Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
            }
            if (fm(along, 24) == 4 && u(seed, x, z, 11) < 0.6) {
                BlockState door = Exits.door(ID, h(seed, x, z, 12));
                if (door != null) w.fill(x, F + 1, F + 2, z, door);
            }
            return;
        }
        // 中間的小桌子（未打完的麻將）
        if (dx == 0 && dz == 0) { w.set(x, F + 1, z, Blocks.DARK_OAK_FENCE.defaultBlockState()); w.set(x, F + 2, z, Blocks.GREEN_CARPET.defaultBlockState()); }
        if ((Math.abs(dx) == 1 && dz == 0) || (dx == 0 && Math.abs(dz) == 1))
            w.set(x, F + 1, z, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,
                    dx == 1 ? Direction.EAST : dx == -1 ? Direction.WEST : dz == 1 ? Direction.SOUTH : Direction.NORTH));
        // 巨大的吊燈：中央一條長鏈，三圈燈
        if (dx == 0 && dz == 0) w.fill(x, F + 12, top - 1, z, chain);
        int ring = (int) Math.round(d);
        if (ring == 3 || ring == 6 || ring == 9) {
            int y = F + 14 - ring / 3;
            w.set(x, y, z, gold);
            if ((dx + dz) % 2 == 0) w.set(x, y - 1, z, lantern);
            if (ring == 9 && (dx == 0 || dz == 0)) w.fill(x, y + 1, top - 1, z, chain);
        } else if (ring < 9 && (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz))) {
            w.set(x, F + 14 - ring / 3, z, chain);
        }
    }

    // ---------- 鍋爐房 ----------
    void boiler(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION) - 8, lz = fm(z, REGION) - 8;
        int top = F + 14;
        w.set(x, F, z, Blocks.STONE_BRICKS.defaultBlockState());
        w.set(x, top, z, Blocks.POLISHED_ANDESITE.defaultBlockState());
        w.set(x, top + 1, z, wood);
        boolean border = lx == 0 || lx == 47 || lz == 0 || lz == 47;
        if (border) {
            boolean opening = fm(lx == 0 || lx == 47 ? lz : lx, 16) < 3;
            w.fill(x, opening ? CEIL : F + 1, top - 1, z, Blocks.BRICKS.defaultBlockState());
            return;
        }
        int px = fm(lx, 8), pz = fm(lz, 8);
        if (px <= 2 && pz <= 2) { // 鍋爐：3x3 的鐵塊，底部有燒著的熔爐
            for (int y = F + 1; y <= F + 5; y++) w.set(x, y, z, y == F + 1 && px == 1 && pz == 0
                    ? Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.LIT, true).setValue(FurnaceBlock.FACING, Direction.NORTH)
                    : Blocks.IRON_BLOCK.defaultBlockState());
            if (px == 1 && pz == 1) w.fill(x, F + 6, top - 1, z, pipes);
            return;
        }
        // 交錯的管線
        if (pz == 5 && u(seed, lx / 8, lz / 8, 13) < 0.7) w.set(x, F + 3 + (lx / 8) % 3 * 3, z, pipes);
        if (px == 5 && u(seed, lx / 8, lz / 8, 14) < 0.7) w.set(x, F + 4 + (lz / 8) % 3 * 3, z, pipes);
        if (px == 5 && pz == 5) w.set(x, top - 1, z, bulb);
    }
}
