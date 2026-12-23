package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 3「發電站」（依 Wiki 文字與四張照片）：
 * - 長而黑暗的曲折走廊，結構像 Level 0：又窄又封閉。這裡是三格寬、兩側磚牆直上 18 格的「磚谷」，頭頂只看得到金屬天花板的反光
 * - 布滿灰塵的棕磚牆、灰色地磚、金屬天花板，牆角走著銅管；有鏽蝕的監獄鐵欄、漆黑的電力房
 * - 照片裡的長走廊：釉面磚牆、一段亮一段暗，白漆剝落的監獄柵門有的敞開、有的封死；電力房只有發電機的橘光
 * - 巨構：發電機大廳，144 格見方、70 格高，一台台六十格高的發電機；兩層高架走道
 */
public class Level3Layout implements Layout {
    static final int F = FLOOR, CEIL = F + 19, CELL = 6, REGION = 192, HALL_CEIL = F + 70, H0 = 24, HN = 144;
    static final String ID = "level_3";
    enum Kind { MAZE, ROOMS, PRISON, HALL, CORRIDOR }
    final BlockState glazed = ModBlocks.more("glazed_brick"), lamp = ModBlocks.st(ModBlocks.FLUORESCENT_LIGHT), green = Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState();

    final BlockState brick = ModBlocks.st(ModBlocks.GRIMY_BRICK);
    final BlockState brick2 = Blocks.PACKED_MUD.defaultBlockState();
    final BlockState floor = ModBlocks.st(ModBlocks.CONCRETE_FLOOR);
    final BlockState metal = Blocks.IRON_BLOCK.defaultBlockState();
    final BlockState dark = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    final BlockState bars = Blocks.IRON_BARS.defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState copper = Blocks.WAXED_CUT_COPPER.defaultBlockState();
    final BlockState rod = Blocks.WAXED_EXPOSED_COPPER.defaultBlockState();
    final BlockState grate = ModBlocks.st(ModBlocks.METAL_GRATING);
    final BlockState chain = Blocks.CHAIN.defaultBlockState();
    final BlockState furnace = Blocks.BLAST_FURNACE.defaultBlockState().setValue(FurnaceBlock.LIT, true);
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    boolean hallRegion(long seed, int rx, int rz) { return u(seed, rx, rz, 1) < 0.4; }

    /** 大廳以外的分區：每 96 格換一種。 */
    /** 醒在有燈的長走廊裡（照片一），不要一來就是全黑。 */
    @Override public net.minecraft.core.BlockPos spawn(int x, int z, long seed) {
        for (int i = 0; i < 400; i++) {
            int a = fd(x + (i % 20) * 32, 32) * 32 + 12, b = fd(z + (i / 20) * 16, 16) * 16 + 12;
            if (fm(a, 48) <= 5 || kind(seed, a, b) != Kind.CORRIDOR || inHall(seed, a, b) || u(seed, fd(a, 32), fd(b, 16), 60) >= 0.6) continue;
            return new net.minecraft.core.BlockPos(a, F + 1, b);
        }
        return null;
    }

    Kind kind(long seed, int x, int z) {
        double r = u(seed, fd(x, 96), fd(z, 96), 2);
        return r < 0.3 ? Kind.CORRIDOR : r < 0.42 ? Kind.PRISON : r < 0.7 ? Kind.MAZE : Kind.ROOMS;
    }

    boolean inHall(long seed, int x, int z) {
        int lx = fm(x, REGION) - H0, lz = fm(z, REGION) - H0;
        return lx >= 0 && lx < HN && lz >= 0 && lz < HN && hallRegion(seed, fd(x, REGION), fd(z, REGION));
    }

    boolean edge(long seed, int cx, int cz, int axis) {
        double p = switch (kind(seed, cx * CELL, cz * CELL)) { case MAZE -> 0.46; case ROOMS -> 0.26; default -> 0.4; };
        return u(seed, cx, cz, 10 + axis) < p;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        w.set(x, F - 1, z, brick);
        w.set(x, F, z, floor);
        if (inHall(seed, x, z)) { hall(w, x, z, seed); return; }
        boolean hallEdge = inHall(seed, x + 1, z) || inHall(seed, x - 1, z) || inHall(seed, x, z + 1) || inHall(seed, x, z - 1);
        w.fill(x, CEIL, CEIL + 1, z, metal);
        if (hallEdge) w.fill(x, CEIL + 1, HALL_CEIL, z, brick);

        if (!hallEdge && kind(seed, x, z) == Kind.CORRIDOR) { corridor(w, x, z, seed); return; }
        int cx = fd(x, CELL), cz = fd(z, CELL), ox = fm(x, CELL), oz = fm(z, CELL);
        if (ox == 0 && oz == 0) {
            w.fill(x, F + 1, CEIL - 1, z, brick);
            return;
        }
        if (ox == 0 || oz == 0) {
            int axis = ox == 0 ? 0 : 1, a = axis == 0 ? oz : ox;
            if (!edge(seed, cx, cz, axis)) {
                if (hallEdge) return;
                // 門楣：遠看像一道道拱門
                if (u(seed, cx, cz, 24 + axis) < 0.5) w.fill(x, F + 11, CEIL - 1, z, brick);
                return;
            }
            boolean cell = kind(seed, x, z) == Kind.PRISON && u(seed, cx, cz, 20 + axis) < 0.6;
            BlockState mat = u(seed, cx, cz, 22 + axis) < 0.3 ? brick2 : brick;
            for (int y = F + 1; y < CEIL; y++) w.set(x, y, z, cell && fm(y - F, 7) != 0 ? bars : mat);   // 鏽蝕的監獄鐵欄，一層疊一層
            if (a == 3 && !cell && u(seed, cx, cz, 30 + axis) < 0.02) {
                BlockState door = Exits.door(ID, h(seed, cx, cz, 32 + axis));
                if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
            }
            return;
        }
        // 沿牆角往上、再沿牆走的銅管
        boolean wx = ox == 1 && edge(seed, cx, cz, 0), wz = oz == 1 && edge(seed, cx, cz, 1);
        if (wx && u(seed, cx, 0, 41) < 0.4) w.set(x, F + 8, z, rod);
        if (wz && u(seed, 0, cz, 42) < 0.4) w.set(x, F + 10, z, rod);
        if (wx && wz && u(seed, cx, cz, 43) < 0.25) w.fill(x, F + 1, CEIL - 1, z, rod);
        if (ox == 3 && oz == 3) {
            if (u(seed, cx, cz, 40) < 0.03) {     // 黑暗的電力房：一台發電機，沒有燈
                w.set(x, F + 1, z, furnace.setValue(FurnaceBlock.FACING, Direction.NORTH)); w.fill(x, F + 2, F + 3, z, metal); w.fill(x, F + 4, CEIL - 1, z, copper);
            } else if (u(seed, cx, cz, 44) < 0.16 && u(seed, fd(x, 96), fd(z, 96), 45) > 0.3) {
                w.fill(x, F + 9, CEIL - 1, z, chain); w.set(x, F + 8, z, bulb); w.set(x, F + 5, z, glow(10));
            } else if (u(seed, cx, cz, 46) < 0.02) w.chest(x, F + 1, z, Direction.NORTH, h(seed, x, z, 47));
        }
    }

    /** 筆直的長走廊，每 16 格一條；每 48 格有一條橫的。走廊之間的磚牆裡藏著電力房。 */
    void corridor(Writer w, int x, int z, long seed) {
        int H = 11, lane = fd(z, 16), oz = fm(z, 16), lx = fm(x, 48), seg = fd(x, 48);
        boolean cross = lx >= 0 && lx <= 4, main = oz >= 9 && oz <= 14;
        if (main || cross) {
            w.fill(x, F + H, CEIL - 1, z, brick);
            w.set(x, F + H, z, metal);
            boolean lit = u(seed, fd(x, 32), lane, 60) < 0.6;                    // 一段亮、一段全黑
            if (main && (oz == 11 || oz == 12) && fm(x, 8) == 4) { w.set(x, F + H, z, lit ? lamp : ModBlocks.st(ModBlocks.DEAD_LIGHT)); if (lit && oz == 11) w.set(x, F + 4, z, glow(12)); }
            if (main && !cross && (oz == 9 || oz == 14)) w.set(x, F + 8, z, rod);     // 管線
            // 監獄柵門：三分之一封死，其餘敞開一扇
            if (main && !cross && lx == 26 && u(seed, seg, lane, 61) < 0.55) {
                boolean shut = u(seed, seg, lane, 62) < 0.35;
                if (shut || oz <= 10 || oz == 14) w.fill(x, F + 1, F + H - 1, z, bars); else w.fill(x, F + 6, F + H - 1, z, bars);
            }
            if (main && !cross && lx >= 23 && lx <= 25 && oz == 10 && u(seed, seg, lane, 61) < 0.55 && u(seed, seg, lane, 62) >= 0.35) w.fill(x, F + 1, F + 5, z, bars);
            return;
        }
        BlockState face = u(seed, seg, lane, 63) < 0.6 ? glazed : brick;
        w.fill(x, F + 1, CEIL - 1, z, brick);
        if (oz == 8 || oz == 15 || lx == 5 || lx == 47) w.fill(x, F + 1, F + H, z, face);
        // 電力房：只有發電機的光，從門口漏進走廊
        if (oz >= 1 && oz <= 8 && lx >= 14 && lx <= 34 && u(seed, seg, lane, 64) < 0.5) {
            if (oz == 8) {
                if (lx >= 22 && lx <= 24) w.fill(x, F + 1, F + 5, z, Blocks.AIR.defaultBlockState());
                if (lx == 21 || lx == 25) w.fill(x, F + 1, F + 6, z, Blocks.RED_TERRACOTTA.defaultBlockState());
                if (lx >= 21 && lx <= 25) w.set(x, F + 6, z, Blocks.RED_TERRACOTTA.defaultBlockState());
                return;
            }
            if (oz == 1 || lx == 14 || lx == 34) { w.fill(x, F + 1, F + 9, z, fm(x + z, 4) == 0 ? green : dark); if (fm(x, 5) == 2 && oz == 1) w.set(x, F + 3, z, Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, false)); return; }
            w.fill(x, F + 1, F + 10, z, Blocks.AIR.defaultBlockState());
            if (oz == 2 && lx == 23) { w.set(x, F + 1, z, furnace.setValue(FurnaceBlock.FACING, Direction.SOUTH)); w.set(x, F + 2, z, Blocks.SHROOMLIGHT.defaultBlockState()); w.fill(x, F + 3, F + 8, z, copper); }
            else if (oz == 2 && (lx == 22 || lx == 24)) w.fill(x, F + 1, F + 6, z, metal);
            else if (oz == 2 || oz == 3 && fm(lx, 6) == 0) w.fill(x, F + 1, F + 4, z, green);
            if (fm(oz, 3) == 0) w.set(x, F + 9, z, fm(lx, 4) == 0 ? rod : bars);
            if (oz == 5 && lx == 32 && u(seed, seg, lane, 65) < 0.4) w.chest(x, F + 1, z, Direction.WEST, h(seed, x, z, 66));
            return;
        }
        if (oz == 8 && lx == 40 && u(seed, seg, lane, 67) < 0.08) {
            BlockState door = Exits.door(ID, h(seed, seg, lane, 68));
            if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
        }
    }

    void hall(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION) - H0, lz = fm(z, REGION) - H0, G = 48;
        w.fill(x, HALL_CEIL, HALL_CEIL + 1, z, metal);
        int gx = fm(lx, G) - 24, gz = fm(lz, G) - 24;       // 發電機中心；走道在格線上
        double d = Math.sqrt(gx * gx + gz * gz);
        boolean running = u(seed, fd(x, G), fd(z, G), 50) < 0.4;
        if (d <= 14.4) {
            for (int y = F + 1; y <= F + 62; y++) {
                int k = fm(y - F, 12);
                double r = k == 0 ? 14.4 : y > F + 50 ? 8 : k == 6 ? 11.5 : 13;
                if (d > r) continue;
                w.set(x, y, z, k == 0 ? copper : k == 6 && running && d > 10.4 && fm(gx + gz, 5) == 0 ? bulb : d > 9 || y > F + 50 ? metal : dark);
            }
            if (d > 13.4 && (gx == 0 || gz == 0)) w.set(x, F + 1, z, furnace.setValue(FurnaceBlock.LIT, running).setValue(FurnaceBlock.FACING,
                    gx == 0 ? (gz > 0 ? Direction.SOUTH : Direction.NORTH) : (gx > 0 ? Direction.EAST : Direction.WEST)));
            return;
        }
        int ax = Math.min(fm(lx, G), G - fm(lx, G)), az = Math.min(fm(lz, G), G - fm(lz, G));   // 離格線的距離
        if (ax == 0 && az == 0) {
            w.fill(x, F + 1, HALL_CEIL - 1, z, dark);
            for (int y = F + 5; y < HALL_CEIL; y += 20) if (u(seed, x + y, z, 52) < 0.75) w.set(x, y, z, bulb);
            return;
        }
        if (fm(lx, G) == 1 && az == 0) {
            w.fill(x, F + 1, F + 41, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
            return;
        }
        // 電力房裡的汽車：坐上前座就會失去知覺（Level 69）
        int ca = gx - 15, cb = gz - 15;
        if (u(seed, fd(lx, G), fd(lz, G), 53) < 0.2 && ca >= -1 && ca <= 3 && cb >= -1 && cb <= 7) {
            if (ca >= 0 && ca <= 2 && cb >= 0 && cb <= 5) { if (ca == 1 && cb == 3) { w.set(x, F + 1, z, Kit.seat("seat_black", Direction.NORTH)); } else Kit.car(w, x, F + 1, z, ca, cb, Blocks.GREEN_TERRACOTTA.defaultBlockState(), true, false, seed); if (ca == 1 && cb > 3) w.fill(x, F + 1, F + 3, z, Blocks.AIR.defaultBlockState()); }
            return;
        }
        boolean walk = ax <= 2 || az <= 2, rail = !walk && (ax == 3 || az == 3) && ax >= 3 && az >= 3;
        if (walk || rail) for (int y = F + 20; y <= F + 40; y += 20) { w.set(x, y, z, grate); if (rail) w.set(x, y + 1, z, bars); }
        if (ax == 0 && fm(lz, 24) == 12 && u(seed, x, z, 51) < 0.6) { w.fill(x, F + 56, HALL_CEIL - 1, z, chain); w.set(x, F + 55, z, bulb); w.set(x, F + 19, z, bulb); }
        if (Math.abs(gz) <= 1 && d > 14.4) w.fill(x, F + 44, F + 45, z, rod);     // 橫跨大廳的粗銅管
    }
}
