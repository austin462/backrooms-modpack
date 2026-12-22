package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 通用的「房間網格」層級（Level 3/4/5/6 共用）。
 * 每 cell 格一個房間，房間之間的牆隨機開門洞或整面消失；牆上偶爾有出口門。
 * 子類別只要改材質、尺寸，和 decorate() 擺設。
 */
public abstract class RoomsLayout implements Layout {
    protected static final int F = FLOOR;
    protected final String id;
    protected final int cell, height;
    protected final BlockState floor, wall, ceiling, light;
    protected double openChance = 0.7, missingChance = 0.15, doorChance = 0.05, lightChance = 0.8, chestChance = 0.03;
    protected int lightStep = 4;
    /** 巨構：256 格的大區中間有多少機率是中庭（96 格寬），storeys 層空陽台。 */
    static final int REGION = 256, A0 = 80, N = 96;
    protected double atriumChance = 0;
    protected int storeys = 5;
    protected BlockState railing = Blocks.IRON_BARS.defaultBlockState();
    protected final BlockState air = Blocks.AIR.defaultBlockState();
    protected final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    protected RoomsLayout(String id, int cell, int height, BlockState floor, BlockState wall, BlockState ceiling, BlockState light) {
        this.id = id; this.cell = cell; this.height = height;
        this.floor = floor; this.wall = wall; this.ceiling = ceiling; this.light = light;
    }

    /** 牆的材質（可以依高度或牆段變化）。 */
    protected BlockState wallAt(int x, int y, int z, long seed, long segment) { return wall; }

    /** 房間內部的擺設。ox/oz 是房間內座標（1..cell-1）。 */
    protected void decorate(Writer w, int x, int z, int ox, int oz, int cx, int cz, long seed) {}

    int top() { return F + height * storeys + height + 4; }

    final boolean atrium(long seed, int x, int z) {
        if (atriumChance <= 0) return false;
        int lx = fm(x, REGION) - A0, lz = fm(z, REGION) - A0;
        return lx >= 0 && lx < N && lz >= 0 && lz < N && u(seed, fd(x, REGION), fd(z, REGION), 60) < atriumChance;
    }

    void atriumColumn(Writer w, int x, int z, long seed) {
        int lx = fm(x, REGION) - A0, lz = fm(z, REGION) - A0, e = N - 1;
        int dx = Math.min(lx, e - lx), dz = Math.min(lz, e - lz), d = Math.min(dx, dz);
        w.set(x, F - 1, z, wall);
        w.set(x, F, z, floor);
        w.set(x, top(), z, fm(lx, 12) == 6 && fm(lz, 12) == 6 ? light : ceiling);
        w.set(x, top() + 1, z, wall);
        int along = dx == 0 ? lz : lx, top = F + height * storeys;
        if (d == 0 && fm(along, 48) == 20) {   // 牆邊的梯子，貫穿所有陽台
            Direction face = lx == 0 ? Direction.EAST : lx == e ? Direction.WEST : lz == 0 ? Direction.SOUTH : Direction.NORTH;
            w.fill(x, F + 1, top + 1, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, face));
            return;
        }
        if (d < 9) {   // 六層空陽台
            for (int y = F + height; y <= top; y += height) {
                long lv = h(seed, fd(x, REGION) * 31L + y, fd(z, REGION), 67);
                w.set(x, y, z, d == 4 && fm(lx + lz, 8) == 0 && (lv & 3) != 0 && lightChance > 0 ? light : floor);
                w.set(x, y - 1, z, d == 4 && fm(lx + lz, 8) == 0 && (lv & 3) != 0 && lightChance > 0 ? light : ceiling);
                if (d == 8) w.set(x, y + 1, z, railing);
            }
            return;
        }
        // 跨過中庭的空橋，只有兩層有
        boolean bx = Math.abs(lz * 2 - e) <= 5, bz = Math.abs(lx * 2 - e) <= 5;
        if (bx || bz) {
            int y = F + height * (bx ? 2 : storeys - 2);
            w.set(x, y, z, floor);
            int off = Math.abs((bx ? lz : lx) * 2 - e);
            if (off == 5) w.set(x, y + 1, z, railing);
            if (bx && bz) { w.set(x, F + height * 2, z, floor); w.set(x, F + height * (storeys - 2), z, floor); }
        }
        if (d == 9 && fm(dx == 9 ? lz : lx, 32) == 9 && u(seed, x, z, 63) < 0.4) {   // 電梯（出口）
            BlockState door = Exits.door(id, h(seed, x, z, 64));
            if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, sign); }
        }
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        if (atrium(seed, x, z)) { atriumColumn(w, x, z, seed); return; }
        rooms(w, x, z, seed);
        boolean ring = atrium(seed, x + 1, z) || atrium(seed, x - 1, z) || atrium(seed, x, z + 1) || atrium(seed, x, z - 1);
        if (ring) w.fill(x, F + height, top() + 1, z, wall);
    }

    void rooms(Writer w, int x, int z, long seed) {
        int cx = fd(x, cell), cz = fd(z, cell), ox = fm(x, cell), oz = fm(z, cell);
        w.set(x, F - 1, z, wall);
        w.set(x, F, z, floor);
        w.set(x, F + height, z, ceiling);
        w.set(x, F + height + 1, z, wall);

        if (ox == 0 && oz == 0) { // 柱子
            for (int y = F + 1; y < F + height; y++) w.set(x, y, z, wallAt(x, y, z, seed, h(seed, cx, cz, 9)));
            return;
        }
        if (ox == 0 || oz == 0) {
            boolean alongZ = ox == 0;           // 這段牆沿著 z 走
            int a = alongZ ? oz : ox;           // 在牆段上的位置
            long seg = alongZ ? h(seed, cx, cz, 11) : h(seed, cx, cz, 12);
            double r = (seg >>> 11) * 0x1.0p-53;
            if (r < missingChance) { decorate(w, x, z, ox, oz, cx, cz, seed); return; } // 整面牆不見了
            boolean open = r < missingChance + openChance;
            // 門洞跟著房間一起放大
            int width = 2 + cell / 8 + (int) Math.floorMod(seg >>> 7, 2L);
            int d0 = cell / 2 - width / 2, openH = height < 7 ? 3 : height * 2 / 3;
            if (open && a >= d0 && a < d0 + width) {
                for (int y = F + openH; y < F + height; y++) w.set(x, y, z, wallAt(x, y, z, seed, seg)); // 門洞上方
                return;
            }
            for (int y = F + 1; y < F + height; y++) w.set(x, y, z, wallAt(x, y, z, seed, seg));
            if (!open && a == cell / 2 && u(seed, seg, 0, 13) < doorChance) {
                BlockState door = Exits.door(id, h(seed, seg, 0, 14));
                if (door != null) {
                    w.fill(x, F + 1, F + 2, z, door);
                    if (height > 3) w.set(x, F + 3, z, sign);
                }
            }
            return;
        }
        int half = lightStep / 2;
        if (fm(ox, lightStep) == half && fm(oz, lightStep) == half && u(seed, x, z, 16) < lightChance) {
            w.set(x, F + height, z, light);
            if (height > 9 && light.getLightEmission() > 0) w.set(x, F + 6, z, glow(Math.min(12, light.getLightEmission())));
        }
        if (ox == 1 && oz == 1 && u(seed, cx, cz, 17) < chestChance) {
            w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 18));
            return;
        }
        decorate(w, x, z, ox, oz, cx, cz, seed);
    }
}
