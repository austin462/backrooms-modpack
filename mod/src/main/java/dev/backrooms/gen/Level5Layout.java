package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 5「恐怖旅館」，照 Wiki 的文字與照片：
 * - 客房走廊：7 格寬、12 格高，紅木牆裙、金紅色壁紙，門一扇接一扇，直到看不見
 * - 主廳：橙色藻井天花板配深色樑、紅色大理石柱、吊燈、花紋地毯，牆邊有沙發與電梯
 * - 永恆的舞廳（貝弗莉室）：非常寬敞，牆上、地板、天花板上都是門
 * - 鍋爐房：巨大的鍋爐、交錯的工業管道、貓道，很熱
 * - 天井：電梯按鈕寫著 1–382 樓；十二層一模一樣的房門往上疊，頂端看不清楚
 */
public class Level5Layout implements Layout {
    static final int F = FLOOR, CEIL = F + 12, BLOCK = 32, HALL = 7, REGION = 192, N = 121, M0 = 39, WELL_TOP = F + 110;
    static final String ID = "level_5";
    enum Kind { HOTEL, MAIN_HALL, BEVERLY, BOILER, WELL }

    final BlockState paper = ModBlocks.HOTEL_WALLPAPER.get().defaultBlockState();
    final BlockState carpet = ModBlocks.HOTEL_CARPET.get().defaultBlockState();
    final BlockState wood = ModBlocks.st(ModBlocks.HOTEL_WAINSCOT);
    final BlockState walnut = Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState();
    final BlockState beam = Blocks.DARK_OAK_PLANKS.defaultBlockState();
    final BlockState coffer = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
    final BlockState red = Blocks.RED_TERRACOTTA.defaultBlockState();
    final BlockState marble = Blocks.SMOOTH_QUARTZ.defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
    final BlockState chain = Blocks.CHAIN.defaultBlockState();
    final BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
    final BlockState pipes = ModBlocks.RUSTY_PIPES.get().defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    /** 特殊大廳是 121 x 121，外牆剛好貼著客房走廊（39 = 32 + 7，159 = 160 - 1）。 */
    Kind kind(long seed, int x, int z) {
        int lx = fm(x, REGION) - M0, lz = fm(z, REGION) - M0;
        if (lx < 0 || lx >= N || lz < 0 || lz >= N) return Kind.HOTEL;
        double r = u(seed, fd(x, REGION), fd(z, REGION), 1);
        return r < 0.24 ? Kind.MAIN_HALL : r < 0.40 ? Kind.BEVERLY : r < 0.56 ? Kind.BOILER : r < 0.8 ? Kind.WELL : Kind.HOTEL;
    }

    static int topOf(Kind k) { return switch (k) { case MAIN_HALL -> F + 26; case BEVERLY -> F + 56; case BOILER -> F + 44; case WELL -> WELL_TOP; default -> CEIL; }; }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        Kind k = kind(seed, x, z);
        w.set(x, F - 1, z, wood);
        if (k == Kind.HOTEL) {
            hotel(w, x, z, seed);
            // 挨著大廳的外牆：高樓層那些門打開，後面只有一道牆
            for (int i = 0; i < 4; i++) {
                Kind n = kind(seed, x + (i == 0 ? 1 : i == 1 ? -1 : 0), z + (i == 2 ? 1 : i == 3 ? -1 : 0));
                if (n != Kind.HOTEL) w.fill(x, CEIL + 2, topOf(n) + 1, z, wood);
            }
            return;
        }
        int lx = fm(x, REGION) - M0, lz = fm(z, REGION) - M0, top = topOf(k);
        w.set(x, top + 1, z, wood);
        boolean border = lx == 0 || lx == N - 1 || lz == 0 || lz == N - 1;
        int along = lx == 0 || lx == N - 1 ? lz : lx;
        if (border && Math.abs(along - N / 2) <= 3) {          // 四面正中間各一個大門洞
            w.set(x, F, z, carpet);
            w.fill(x, F + 9, top, z, k == Kind.BOILER ? Blocks.BRICKS.defaultBlockState() : paper);
            return;
        }
        Direction face = lx == 0 ? Direction.EAST : lx == N - 1 ? Direction.WEST : lz == 0 ? Direction.SOUTH : Direction.NORTH;
        switch (k) {
            case MAIN_HALL -> mainHall(w, x, z, lx, lz, border, along, seed);
            case BEVERLY -> beverly(w, x, z, lx, lz, border, along, face, seed);
            case BOILER -> boiler(w, x, z, lx, lz, border, seed);
            default -> well(w, x, z, lx, lz, border, along, face, seed);
        }
    }

    void door(Writer w, int x, int y, int z, Direction facing) {
        BlockState d = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing);
        w.set(x, y, z, d.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        w.set(x, y + 1, z, d.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    // ---------- 客房走廊 ----------
    void hotel(Writer w, int x, int z, long seed) {
        int ox = fm(x, BLOCK), oz = fm(z, BLOCK), bx = fd(x, BLOCK), bz = fd(z, BLOCK);
        w.fill(x, CEIL, CEIL + 1, z, wood);
        if (ox < HALL || oz < HALL) {
            boolean dead = u(seed, fd(x, 96), fd(z, 96), 15) < 0.28;
            w.set(x, F, z, carpet);
            boolean spot = (oz == 3 && fm(x, 16) == 3) || (ox == 3 && fm(z, 16) == 3);
            if (spot && !dead) { w.fill(x, CEIL - 3, CEIL - 1, z, chain); w.set(x, CEIL - 4, z, Blocks.GLOWSTONE.defaultBlockState()); w.set(x, F + 5, z, glow(12)); }
            else if (fm(ox < HALL && oz >= HALL ? z : x, 8) == 0) w.set(x, CEIL - 1, z, beam);
            return;
        }
        int rx = ox - HALL, rz = oz - HALL;                 // 0..24，2x2 間客房，中間共用一道牆
        int qx = rx < 12 ? 0 : 1, qz = rz < 12 ? 0 : 1;
        int ix = rx - qx * 12, iz = rz - qz * 12;           // 0..12
        long room = h(seed, bx * 2L + qx, bz * 2L + qz, 2);
        boolean wall = ix == 0 || iz == 0 || ix == 12 || iz == 12;
        w.set(x, F, z, (room & 1) == 0 ? carpet : walnut);
        if (wall) {
            w.fill(x, F + 1, F + 3, z, wood);
            w.fill(x, F + 4, CEIL - 1, z, paper);
            boolean front = (rz == 0 || rz == 24) && ix == 6, frontX = (rx == 0 || rx == 24) && iz == 6;
            if (front || frontX) {
                BlockState exit = u(seed, room, front ? 1 : 0, 3) < 0.05 ? Exits.door(ID, h(seed, room, 0, 4)) : null;
                if (exit != null) { w.fill(x, F + 1, F + 2, z, exit); w.set(x, F + 3, z, sign); return; }
                door(w, x, F + 1, z, front ? (rz == 0 ? Direction.SOUTH : Direction.NORTH) : rx == 0 ? Direction.EAST : Direction.WEST);
                w.set(x, F + 3, z, gold);   // 金色門牌
            } else if ((rz == 0 || rz == 24) && (ix == 3 || ix == 9) || (rx == 0 || rx == 24) && (iz == 3 || iz == 9)) {
                if (u(seed, x, z, 16) < 0.35) w.set(x, F + 5, z, bulb); // 燭台模樣的壁燈
            }
            return;
        }
        if (u(seed, room, 0, 5) < 0.4) {     // 大多數是空的，有些有完整的家具
            if (ix == 2 && (iz == 5 || iz == 6)) w.set(x, F + 1, z, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH)
                    .setValue(BedBlock.PART, iz == 5 ? BedPart.FOOT : BedPart.HEAD));
            else if (ix == 10 && (iz == 2 || iz == 3)) w.fill(x, F + 1, F + 3, z, Blocks.BOOKSHELF.defaultBlockState());
            else if (ix == 10 && iz == 9 && u(seed, room, 0, 6) < 0.4) w.chest(x, F + 1, z, Direction.WEST, h(seed, x, z, 7));
        }
        if (ix == 6 && iz == 6 && u(seed, room, 0, 17) < 0.5) w.set(x, CEIL, z, bulb);
    }

    // ---------- 主廳 ----------
    void mainHall(Writer w, int x, int z, int lx, int lz, boolean border, int along, long seed) {
        int top = F + 26, px = fm(lx - 60, 20), pz = fm(lz - 60, 20);
        w.set(x, F, z, carpet);
        w.set(x, top, z, coffer);
        boolean bigBeam = px == 10 || pz == 10 || px == 9 || pz == 9 || px == 11 || pz == 11;
        if (bigBeam) w.fill(x, top - 3, top, z, beam);
        else if (fm(lx, 5) == 0 || fm(lz, 5) == 0) w.set(x, top - 1, z, walnut);
        if (border) {
            w.fill(x, F + 1, F + 4, z, wood);
            w.fill(x, F + 5, top - 1, z, paper);
            if (fm(along, 20) == 5 && u(seed, x, z, 8) < 0.5) {
                BlockState d = Exits.door(ID, h(seed, x, z, 9));
                if (d != null) { w.fill(x, F + 1, F + 2, z, d); w.set(x, F + 3, z, sign); }
            } else if (fm(along, 20) == 15) w.fill(x, F + 5, F + 7, z, bulb);
            return;
        }
        int cdx = Math.abs(px - 10), cdz = Math.abs(pz - 10);
        if (cdx <= 1 && cdz <= 1) {   // 紅色大理石柱
            w.fill(x, F + 1, top - 4, z, red);
            w.fill(x, F + 1, F + 2, z, marble);
            w.fill(x, top - 5, top - 4, z, gold);
            return;
        }
        int ax = px > 10 ? 20 - px : px, az = pz > 10 ? 20 - pz : pz;
        boolean lit = u(seed, fd(lx - 50, 20), fd(lz - 50, 20) + fd(x, REGION) * 77L, 18) < 0.78;
        if (ax == 0 && az == 0) {
            w.fill(x, top - 8, top - 1, z, chain);
            w.set(x, top - 9, z, lit ? Blocks.GLOWSTONE.defaultBlockState() : gold);
            if (lit) { w.set(x, F + 6, z, glow(15)); w.set(x, top - 5, z, glow(12)); }
        } else if (ax + az == 2) { w.set(x, top - 9, z, gold); if (lit) w.set(x, top - 10, z, lantern); }
        int d = Math.min(Math.min(lx, N - 1 - lx), Math.min(lz, N - 1 - lz));
        if (d == 2 && Math.abs(along(lx, lz) - 60) > 6 && fm(along(lx, lz), 20) >= 8 && fm(along(lx, lz), 20) <= 12) {
            Direction in = lx == 2 ? Direction.EAST : lx == N - 3 ? Direction.WEST : lz == 2 ? Direction.SOUTH : Direction.NORTH;
            w.set(x, F + 1, z, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, in.getOpposite()));  // 古董沙發
        }
        // 正中央的圓桌
        int rx = lx - 60, rz = lz - 60;
        if (Math.abs(rx) + Math.abs(rz) <= 2) { w.set(x, F + 1, z, walnut); if (rx == 0 && rz == 0) w.set(x, F + 2, z, Blocks.POTTED_WITHER_ROSE.defaultBlockState()); }
    }

    static int along(int lx, int lz) { return lx == 2 || lx == N - 3 ? lz : lx; }

    // ---------- 永恆的舞廳 ----------
    void beverly(Writer w, int x, int z, int lx, int lz, boolean border, int along, Direction face, long seed) {
        int top = F + 56, dx = lx - 60, dz = lz - 60;
        double d = Math.sqrt(dx * dx + dz * dz);
        w.set(x, F, z, ((fd(lx, 3) + fd(lz, 3)) & 1) == 0 ? marble : walnut);
        BlockState trap = Blocks.DARK_OAK_TRAPDOOR.defaultBlockState();
        w.set(x, top, z, fm(lx, 6) == 1 && fm(lz, 8) == 1 ? trap.setValue(TrapDoorBlock.HALF, Half.TOP) : wood);
        if (border) {   // 牆上幾百扇門，一直疊到看不清楚的地方
            w.fill(x, F + 1, top - 1, z, paper);
            for (int y = F + 1; y + 2 < top; y += 5) {
                int m = fm(along + (y - F) / 5 * 2, 5);
                if (m == 0) door(w, x, y, z, face);
                w.set(x, y + 3, z, wood);
            }
            if (fm(along, 30) == 10 && u(seed, x, z, 11) < 0.6) {
                BlockState e = Exits.door(ID, h(seed, x, z, 12));
                if (e != null) w.fill(x, F + 1, F + 2, z, e);
            }
            return;
        }
        if (fm(lx, 10) == 2 && fm(lz, 12) == 2 && d > 14 && u(seed, x, z, 10) < 0.35) w.set(x, F + 1, z, trap);  // 地板上的門
        // 舞廳正中央一張小桌：沒打完的麻將
        if (dx == 0 && dz == 0) { w.set(x, F + 1, z, Blocks.DARK_OAK_FENCE.defaultBlockState()); w.set(x, F + 2, z, Blocks.GREEN_CARPET.defaultBlockState()); }
        else if (Math.abs(dx) + Math.abs(dz) == 1) w.set(x, F + 1, z, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,
                dx == 1 ? Direction.EAST : dx == -1 ? Direction.WEST : dz == 1 ? Direction.SOUTH : Direction.NORTH));
        // 全場只有這盞吊燈
        if (dx == 0 && dz == 0) w.fill(x, F + 26, top - 1, z, chain);
        int ring = (int) Math.round(d);
        if (ring == 5 || ring == 10 || ring == 15) {
            int y = F + 30 - ring / 5 * 3;
            w.set(x, y, z, gold);
            if (((dx + dz) & 1) == 0) w.set(x, y - 1, z, lantern);
            if (dx == 0 || dz == 0) w.fill(x, y + 1, top - 1, z, chain);
        }
    }

    // ---------- 鍋爐房 ----------
    void boiler(Writer w, int x, int z, int lx, int lz, boolean border, long seed) {
        int top = F + 44;
        BlockState brick = Blocks.BRICKS.defaultBlockState(), stone = Blocks.STONE_BRICKS.defaultBlockState(), grate = ModBlocks.st(ModBlocks.METAL_GRATING);
        BlockState shell = Blocks.GREEN_TERRACOTTA.defaultBlockState(), iron = Blocks.IRON_BLOCK.defaultBlockState();
        w.set(x, F, z, stone);
        w.set(x, top, z, Blocks.POLISHED_ANDESITE.defaultBlockState());
        if (border) { w.fill(x, F + 1, top - 1, z, brick); return; }
        int px = fm(lx - 60, 24) - 12, pz = fm(lz - 60, 24) - 12;   // 鍋爐中心；十字走道落在 px = ±12
        double d = Math.sqrt(px * px + pz * pz);
        if (d <= 7.3) {          // 三層樓高的鍋爐
            for (int y = F + 1; y <= F + 22; y++) {
                double r = y > F + 18 ? 7.3 - (y - F - 18) * 1.3 : 7.3;
                if (d <= r) w.set(x, y, z, fm(y - F, 6) == 0 ? iron : shell);
            }
            if (d > 6.2 && Math.abs(px) <= 1) w.fill(x, F + 1, F + 2, z, Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.LIT, u(seed, x, z, 19) < 0.6)
                    .setValue(FurnaceBlock.FACING, pz > 0 ? Direction.SOUTH : Direction.NORTH));
            if (d <= 2) w.fill(x, F + 22, top - 1, z, pipes);
            return;
        }
        if (px == 9 && pz == 9 && u(seed, x, z, 23) < 0.12) Kit.arcade(w, x, F + 1, z, "arcade_red", Direction.SOUTH, true);   // 鍋爐房的街機（Level 40）
        // 交錯的管道：兩個方向、不同高度
        for (int j = 0; j < 4; j++) {
            if (Math.abs(pz - (j * 5 - 8)) <= (j & 1) && u(seed, fd(lz, 24), j, 13) < 0.7) w.fill(x, F + 25 + j * 4, F + 25 + j * 4 + (j & 1), z, pipes);
            if (Math.abs(px - (j * 5 - 8)) <= (j & 1) && u(seed, fd(lx, 24), j, 14) < 0.7) w.fill(x, F + 27 + j * 4, F + 27 + j * 4 + (j & 1), z, pipes);
        }
        // 貓道（F+14）與上去的梯子
        boolean wx = Math.abs(pz) >= 11, wz = Math.abs(px) >= 11;
        if (wx || wz) {
            if (px == -11 && pz == -11) { w.fill(x, F + 1, top - 1, z, iron); return; }
            if (px == -10 && pz == -11) { w.fill(x, F + 1, F + 14, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST)); return; }
            w.set(x, F + 14, z, grate);
        } else if (Math.abs(pz) == 10 || Math.abs(px) == 10) w.set(x, F + 14, z, Blocks.IRON_BARS.defaultBlockState());
        if (Math.abs(px) == 12 && Math.abs(pz) == 12 && u(seed, x, z, 20) < 0.6) w.set(x, F + 13, z, bulb);
    }

    // ---------- 天井 ----------
    void well(Writer w, int x, int z, int lx, int lz, boolean border, int along, Direction face, long seed) {
        int d = Math.min(Math.min(lx, N - 1 - lx), Math.min(lz, N - 1 - lz)), story = 9, floors = 12;
        w.set(x, F, z, ((fd(lx, 4) + fd(lz, 4)) & 1) == 0 ? marble : Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        w.set(x, WELL_TOP, z, wood);
        // 上下的樓梯：西北角一座
        int n = 24;
        if (lx >= 9 && lx < 9 + n && lz >= 9 && lz < 9 + n) {
            int a = lx - 9, c = lz - 9;
            if (a == 0 || c == 0 || a == n - 1 || c == n - 1) {
                boolean open = false;
                for (int k = 0; k < floors; k++) if (Stairwell.doorway(a, c, n, k)) open = true;
                if (!open) for (int y = F + 1; y < WELL_TOP; y++) if (fm(y - F, story) == 0 || fm(a + c, 4) == 0) w.set(x, y, z, walnut);
            } else Stairwell.column(w, x, z, a, c, n, F, story, floors, Blocks.DARK_OAK_STAIRS.defaultBlockState(), beam, bulb);
            for (int k = 1; k < floors; k++) if (Stairwell.doorway(a, c, n, k)) w.set(x, F + k * story, z, carpet);
            return;
        }
        boolean link = lx < 9 + n + 6 && lz < 9 + n + 6;        // 樓梯四周的每一層都有地板可以走到陽台
        for (int k = 0; k < floors; k++) {
            int b = F + k * story;
            if (border) {
                if (k > 0) w.set(x, b, z, wood);
                w.fill(x, b + 1, b + 2, z, wood);
                w.fill(x, b + 3, b + story - 1, z, paper);
                if (fm(along, 6) == 3) {
                    door(w, x, b + 1, z, face);
                    if (k == 0 && u(seed, x, z, 21) < 0.08) { BlockState e = Exits.door(ID, h(seed, x, z, 22)); if (e != null) w.fill(x, b + 1, b + 2, z, e); }
                } else if (fm(along, 12) == 0 && u(seed, x * 31L + k, z, 23) < 0.55) { w.set(x, b + 4, z, bulb); }
            } else if (k > 0 && (d <= 6 || link)) {
                w.set(x, b, z, d <= 5 ? carpet : wood);
                boolean rail = !link && d == 6 || link && (lx == 9 + n + 5 || lz == 9 + n + 5) && d > 6;
                if (rail) w.set(x, b + 1, z, Blocks.DARK_OAK_FENCE.defaultBlockState());
            }
        }
        if (border) w.fill(x, F + floors * story, WELL_TOP - 1, z, paper);
        if (lx == 60 && lz == 60) {
            // 一條從頂端垂到底的鏈子，每隔三層一盞燈
            w.fill(x, F + 12, WELL_TOP - 1, z, chain);
            for (int y = F + 12; y < WELL_TOP - 8; y += 27) w.fill(x, y, y + 1, z, Blocks.GLOWSTONE.defaultBlockState());
        }
        if (Math.abs(lx - 60) == 4 && Math.abs(lz - 60) == 4) for (int y = F + 12; y < WELL_TOP - 8; y += 27) w.set(x, y, z, glow(14));
    }
}
