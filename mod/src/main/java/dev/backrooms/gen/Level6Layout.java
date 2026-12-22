package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/**
 * Level 6「熄燈」（依 Wiki 文字與手繪地圖）：
 * - 徹頭徹尾的黑暗，帶進來的光源也會失效；寂靜得像隔音室；只能摸著牆往前走
 * - 地圖上是不斷分岔、充滿死路的窄走廊
 * - 看不見，但走道其實有 22 格高。而且有些地方——手底下的牆會突然沒了：那是 90 格見方、70 格高的空洞，
 *   裡面什麼都沒有。你不會知道自己站在多大的地方中間。
 */
public class Level6Layout implements Layout {
    static final int F = FLOOR, CELL = 9, W = 3, H = 22, REGION = 216, VOID_TOP = F + 72;
    static final String ID = "level_6";
    final BlockState concrete = ModBlocks.st(ModBlocks.BLACK_PLASTER);
    final BlockState cold = Blocks.POLISHED_BASALT.defaultBlockState();

    /** 空洞：每個大區一個，大小不一，形狀不規則（摸不出是方的還是圓的）。 */
    static boolean hollow(long seed, int x, int z) {
        int rx = fd(x, REGION), rz = fd(z, REGION);
        if (u(seed, rx, rz, 20) > 0.6) return false;
        int cx = 60 + ri(seed, rx, rz, 21, 96), cz = 60 + ri(seed, rx, rz, 22, 96), r = 24 + ri(seed, rx, rz, 23, 24);
        int dx = fm(x, REGION) - cx, dz = fm(z, REGION) - cz;
        double a = Math.atan2(dz, dx);
        double edge = r * (1 + 0.16 * Math.sin(a * 3 + rx) + 0.1 * Math.sin(a * 7 + rz));
        return dx * dx + dz * dz < edge * edge;
    }

    static boolean open(long seed, int x, int z) {
        int cx = fd(x, CELL), cz = fd(z, CELL), ox = fm(x, CELL), oz = fm(z, CELL);
        if (hollow(seed, x, z)) return true;
        if (ox < W && oz < W) return true;
        if (oz < W) return u(seed, cx, cz, 1) < 0.6;    // 往東
        if (ox < W) return u(seed, cx, cz, 2) < 0.6;    // 往南
        return false;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        boolean big = hollow(seed, x, z);
        boolean rim = !big && (hollow(seed, x + 1, z) || hollow(seed, x - 1, z) || hollow(seed, x, z + 1) || hollow(seed, x, z - 1));
        int top = big || rim ? VOID_TOP : F + H;
        w.fill(x, F - 1, F, z, concrete);
        w.fill(x, top, top + 1, z, concrete);
        if (rim) w.fill(x, F + H, top, z, concrete);
        if (open(seed, x, z)) {
            // 偶爾有一條電線橫在地上（Wiki：意外被電線絆倒會去 Level 6.1）
            if (u(seed, x, z, 3) < 0.0015) w.set(x, F + 1, z, Blocks.TRIPWIRE.defaultBlockState());
            else if (!big && fm(x, CELL) == 0 && fm(z, CELL) == 0 && u(seed, x, z, 4) < 0.012) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 5));
            // 世界靜極之屋：極少數牆上有一個電燈開關
            else if (!open(seed, x - 1, z) && u(seed, x, z, 9) < 0.0006)
                w.set(x, F + 2, z, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.WALL).setValue(LeverBlock.FACING, Direction.EAST));
            return;
        }
        w.fill(x, F + 1, F + H - 1, z, u(seed, fd(x, 3), fd(z, 3), 6) < 0.2 ? cold : concrete);
        boolean face = open(seed, x - 1, z) || open(seed, x + 1, z) || open(seed, x, z - 1) || open(seed, x, z + 1);
        if (face && u(seed, x, z, 7) < 0.004) {
            BlockState door = Exits.door(ID, h(seed, x, z, 8));
            if (door != null) w.fill(x, F + 1, F + 2, z, door);
        }
    }
}
