package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

/**
 * Level 2「管道夢境」，照 Wiki 的文字與照片：
 * - 維修通道：能走的地方只有三格寬，兩側的管線架一路疊到 26 格高（Wiki：機械與管線自上而下占滿整面牆）；直線走幾百格都是同一條
 * - 整段的燈都可能壞掉：一條線路斷了，那一片就全黑
 * - 鐵軌大廳：44 格寬、32 格高的混凝土拱頂隧道，地上只有幾條鐵軌
 */
public class Level2Layout implements Layout {
    static final int F = FLOOR, CEIL = F + 26, GRID = 48, WIDE = 9, MIDDLE = 4, HR = 192, HALL_TOP = F + 34;
    static final String ID = "level_2";
    final BlockState floor = ModBlocks.st(ModBlocks.METAL_GRATING);
    final BlockState wall = ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE);
    final BlockState panel = ModBlocks.st(ModBlocks.INDUSTRIAL_PANEL);
    final BlockState pipes = ModBlocks.RUSTY_PIPES.get().defaultBlockState();
    final BlockState paint = Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState();
    final BlockState bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
    final BlockState chain = Blocks.CHAIN.defaultBlockState();
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    boolean xSeg(long seed, int cx, int cz) { return u(seed, cx, cz, 70) < 0.8; }
    boolean zSeg(long seed, int cx, int cz) { return u(seed, cx, cz, 71) < 0.62; }

    /** 鐵軌大廳：沿 x 走，192 格的大區裡佔 160 x 45，中線對準走廊。 */
    boolean hall(long seed, int x, int z) {
        int lx = fm(x, HR), lz = fm(z, HR);
        return lx >= 16 && lx < 176 && Math.abs(lz - 100) <= 22 && u(seed, fd(x, HR), fd(z, HR), 72) < 0.45;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int cx = fd(x, GRID), cz = fd(z, GRID), ox = fm(x, GRID), oz = fm(z, GRID);
        w.set(x, F - 1, z, wall);
        w.set(x, F, z, floor);
        if (hall(seed, x, z)) { hallColumn(w, x, z, seed); return; }
        boolean inX = oz < WIDE, inZ = ox < WIDE;
        boolean hallSide = hall(seed, x + 1, z) || hall(seed, x - 1, z) || hall(seed, x, z + 1) || hall(seed, x, z - 1);
        boolean openX = inX && (xSeg(seed, cx, cz) || (inZ && xSeg(seed, cx - 1, cz)));
        boolean openZ = inZ && (zSeg(seed, cx, cz) || (inX && zSeg(seed, cx, cz - 1)));
        if (!openX && !openZ) {
            boolean near = oz == WIDE || oz == GRID - 1 || ox == WIDE || ox == GRID - 1 || (inX && (ox == WIDE || ox == GRID - 1)) || (inZ && (oz == WIDE || oz == GRID - 1));
            if (near || hallSide || inX || inZ) w.fill(x, F + 1, hallSide ? HALL_TOP : CEIL, z, wall);
            else { w.fill(x, F + 1, F + 3, z, wall); w.fill(x, CEIL - 2, CEIL, z, wall); w.fill(x, F + 4, CEIL - 3, z, wall); }
            return;
        }
        w.fill(x, CEIL, hallSide ? HALL_TOP : CEIL + 1, z, panel);
        boolean crossing = inX && inZ;
        int o = openX && !(openZ && crossing && Math.abs(ox - MIDDLE) > Math.abs(oz - MIDDLE)) ? oz : ox;
        boolean alongX = o == oz && openX;
        int along = alongX ? x : z, s = o - MIDDLE, side = Math.abs(s);
        if (crossing) side = Math.min(openX ? Math.abs(oz - MIDDLE) : 9, openZ ? Math.abs(ox - MIDDLE) : 9);
        long line = h(seed, alongX ? cz : cx, alongX ? 1 : 2, 73);
        boolean dead = u(seed, fd(x, 96), fd(z, 96), 74) < 0.3;      // 這一片的線路斷了
        if (side <= 1) {
            if (side == 0 && fm(along, 9) == 4 && !dead && u(seed, x, z, 75) > 0.15) {
                w.fill(x, F + 8, CEIL - 1, z, chain);
                w.set(x, F + 7, z, bulb);
                w.set(x, F + 5, z, glow(12));
            }
            // 頭頂遠處橫過去的大管
            if (fm(along, 24) < 3 && u(seed, fd(along, 24), line, 76) < 0.6) w.fill(x, F + 16, F + 18, z, pipes);
            if (side == 1 && fm(along, 97) == 5 && u(seed, x, z, 77) < 0.2) w.chest(x, F + 1, z, alongX ? Direction.SOUTH : Direction.EAST, h(seed, x, z, 78));
            return;
        }
        // 兩側的管線架：最外側是連續的管子，內側是一層層的托架
        for (int y = F + 1; y < CEIL; y++) {
            int k = fm(y - F, 6);
            long pipe = h(seed, line + (s > 0 ? 7 : 3), fd(y - F, 6), 79);
            boolean big = (pipe & 3) != 0;
            if (side == 4) w.set(x, y, z, big && k >= 1 && k <= 3 ? ((pipe >> 4 & 7) == 0 ? paint : pipes) : k == 0 || fm(along, 8) == 0 ? panel : wall);
            else if (side == 3) { if (big && k >= 1 && k <= 3) w.set(x, y, z, (pipe >> 4 & 7) == 0 ? paint : pipes); else if (k == 0 || fm(along, 8) == 0) w.set(x, y, z, panel); }
            else if (y > F + 5 && (k == 0 || (big && k == 2 && (pipe & 8) == 0))) w.set(x, y, z, k == 0 ? floor : pipes);
        }
        // 管子中間的門
        if (side == 2 && !crossing && fm(along, 24) == 12 && u(seed, x, z, 90) < 0.12) {
            BlockState door = Exits.door(ID, h(seed, x, z, 92));
            if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
        }
    }

    void hallColumn(Writer w, int x, int z, long seed) {
        int lx = fm(x, HR) - 16, a = Math.abs(fm(z, HR) - 100);
        int vault = F + 10 + (int) Math.sqrt(Math.max(0, 22.5 * 22.5 - a * a));
        w.set(x, F, z, wall);
        w.fill(x, vault, HALL_TOP, z, wall);
        boolean rib = fm(lx, 16) == 0;
        if (a >= 21) {
            // 端牆與側牆：走廊接進來的地方留空
            int ox = fm(x, GRID);
            if (ox >= WIDE) w.fill(x, F + 1, vault - 1, z, wall);
            return;
        }
        if ((lx == 0 || lx == 159) && a > MIDDLE) { w.fill(x, F + 1, vault - 1, z, wall); return; }
        if (rib) w.set(x, vault - 1, z, panel);
        if (rib && a == 18) { w.fill(x, F + 1, F + 14, z, panel); w.set(x, F + 9, z, u(seed, x, z, 80) < 0.6 ? bulb : panel); return; }
        if (a == 0) w.set(x, vault - 2, z, pipes);
        int t = fm(z, HR) - 100;
        if (t == -8 || t == 0 || t == 8) w.set(x, F + 1, z, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST));
        else if (Math.abs(t) == 8 || fm(lx, 80) > 74 && Math.abs(t - 8) <= 1) return;
        // 停在鐵軌上、再也沒開走的車
        if (Math.abs(t - 8) <= 1 && fm(lx, 80) >= 40 && fm(lx, 80) < 47 && u(seed, fd(x, 80), fd(z, HR), 82) < 0.5)
            w.fill(x, F + 1, F + 3, z, Blocks.YELLOW_CONCRETE.defaultBlockState());
        if (a == 16 && u(seed, x, z, 83) < 0.01) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 84));
    }
}
