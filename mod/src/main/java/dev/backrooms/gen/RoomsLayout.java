package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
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

    @Override
    public void column(Writer w, int x, int z, long seed) {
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
            int width = 2 + (int) Math.floorMod(seg >>> 7, 2L);
            int d0 = cell / 2 - 1;
            if (open && a >= d0 && a < d0 + width) {
                for (int y = F + 3; y < F + height; y++) w.set(x, y, z, wallAt(x, y, z, seed, seg)); // 門洞上方
                return;
            }
            for (int y = F + 1; y < F + height; y++) w.set(x, y, z, wallAt(x, y, z, seed, seg));
            if (!open && a == cell / 2 && u(seed, seg, 0, 13) < doorChance) {
                BlockState door = Exits.door(id, h(seed, seg, 0, 14));
                if (door != null) {
                    w.fill(x, F + 1, F + 2, z, door);
                    if (height > 3) w.set(x, F + 3, z, sign);
                }
            } else if (!open && Exits.noclip(id) && u(seed, x, z, 15) < 0.003) {
                w.fill(x, F + 1, F + 2, z, ModBlocks.NOCLIP_BLOCK.get().defaultBlockState());
            }
            return;
        }
        int half = lightStep / 2;
        if (fm(ox, lightStep) == half && fm(oz, lightStep) == half && u(seed, x, z, 16) < lightChance) {
            w.set(x, F + height, z, light);
        }
        if (ox == 1 && oz == 1 && u(seed, cx, cz, 17) < chestChance) {
            w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 18));
            return;
        }
        decorate(w, x, z, ox, oz, cx, cz, seed);
    }
}
