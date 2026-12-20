package dev.backrooms.gen;

import dev.backrooms.ModBlocks;

import static dev.backrooms.gen.G.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;

/**
 * Level 6「熄燈之時」（依 Wiki 描述）：
 * - 完全的黑暗與寂靜；看不見任何光源，帶進來的光源也會失去作用（CommonEvents.onPlace）
 * - 在黑暗中摸索得知：由一系列似乎無窮無盡的「狹窄走廊」構成，材料光滑且冰涼（很可能是混凝土）
 * - 轉錯一個彎就可能再也找不到出口：走廊是一張隨機連通的迷宮網，有死路
 * - 深處偶爾有往下的樓梯井（Level 7）、極冷的巨大鐵門（Level 129）；地上偶爾有電線（Level 6.1）
 * - 傳說中的「世界靜極之屋」：極少數牆上有一個電燈開關（Wiki：不建議按下）
 */
public class Level6Layout implements Layout {
    static final int F = FLOOR, CELL = 5, H = 3;
    static final String ID = "level_6";
    final BlockState concrete = ModBlocks.st(ModBlocks.BLACK_PLASTER);
    final BlockState cold = Blocks.POLISHED_BASALT.defaultBlockState();
    final BlockState air = Blocks.AIR.defaultBlockState();

    /** (x,z) 這一格是走廊嗎？每個 5x5 格子的左上 2x2 是路口，往東／往南的走廊隨機接通。 */
    static boolean open(long seed, int x, int z) {
        int cx = fd(x, CELL), cz = fd(z, CELL), ox = fm(x, CELL), oz = fm(z, CELL);
        if (ox < 2 && oz < 2) return true;
        if (oz < 2) return u(seed, cx, cz, 1) < 0.62;   // 往東
        if (ox < 2) return u(seed, cx, cz, 2) < 0.62;   // 往南
        return false;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        w.set(x, F - 1, z, concrete);
        w.set(x, F, z, concrete);
        w.fill(x, F + H, F + H + 1, z, concrete);
        if (open(seed, x, z)) {
            // 偶爾有一條電線橫在地上（Wiki：意外被電線絆倒會去 Level 6.1）
            if (u(seed, x, z, 3) < 0.0015) w.set(x, F + 1, z, Blocks.TRIPWIRE.defaultBlockState());
            if (fm(x, CELL) == 0 && fm(z, CELL) == 0 && u(seed, x, z, 4) < 0.004) w.chest(x, F + 1, z, Direction.SOUTH, h(seed, x, z, 5));
            // 世界靜極之屋：極少數牆上有一個電燈開關（掛在西邊的牆上）
            else if (!open(seed, x - 1, z) && u(seed, x, z, 9) < 0.0004)
                w.set(x, F + 2, z, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.WALL).setValue(LeverBlock.FACING, Direction.EAST));
            return;
        }
        w.fill(x, F + 1, F + H - 1, z, u(seed, fd(x, 3), fd(z, 3), 6) < 0.2 ? cold : concrete);

        // 牆邊的特殊東西：只放在面向走廊的牆上
        Direction face = null;
        if (open(seed, x - 1, z)) face = Direction.WEST;
        else if (open(seed, x + 1, z)) face = Direction.EAST;
        else if (open(seed, x, z - 1)) face = Direction.NORTH;
        else if (open(seed, x, z + 1)) face = Direction.SOUTH;
        if (face == null) return;
        if (u(seed, x, z, 7) < 0.0035) {
            BlockState door = Exits.door(ID, h(seed, x, z, 8));
            if (door != null) w.fill(x, F + 1, F + 2, z, door);
        }
    }
}
