package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 7「深海恐懼症」：混凝土天花板下一望無際的海，散落著荒涼的岩石小島。
 * 海沒有底：潛到最深處（y &lt; 2）就會被「切出」到 Level 8 的岩洞。
 * 有些島的水下側面嵌著一扇木門（通往 Level 9）。（暫時版本）
 */
public class Level7Layout implements Layout {
    static final int F = FLOOR, CEIL = F + 48, CELL = 60;
    final BlockState water = Blocks.WATER.defaultBlockState();
    final BlockState concrete = ModBlocks.st(ModBlocks.WET_CONCRETE);
    final BlockState rock = Blocks.TUFF.defaultBlockState();
    final BlockState top = Blocks.SMOOTH_STONE.defaultBlockState();
    final BlockState lamp = Blocks.SEA_LANTERN.defaultBlockState();

    @Override
    public void column(Writer w, int x, int z, long seed) {
        w.fill(x, 0, F, z, water);
        w.set(x, CEIL, z, fm(x, 24) < 2 && fm(z, 24) < 2 && u(seed, fd(x, 24), fd(z, 24), 1) < 0.3 ? lamp : concrete);
        w.set(x, CEIL + 1, z, concrete);

        int cx = fd(x, CELL), cz = fd(z, CELL);
        if (u(seed, cx, cz, 2) > 0.8) return;
        int icx = cx * CELL + 12 + ri(seed, cx, cz, 3, 36), icz = cz * CELL + 12 + ri(seed, cx, cz, 4, 36);
        int r = 2 + ri(seed, cx, cz, 5, 4);
        int dx = x - icx, dz = z - icz;
        if (Math.max(Math.abs(dx), Math.abs(dz)) > r) return;
        w.fill(x, 1, F, z, rock);
        w.set(x, F + 1, z, top);
        if (dx == 0 && dz == 0 && u(seed, cx, cz, 6) < 0.35) w.chest(x, F + 2, z, Direction.NORTH, h(seed, x, z, 7));
        // 水下的木門
        if (dx == r && dz == 0 && u(seed, cx, cz, 8) < 0.6) {
            BlockState door = Exits.door("level_7", h(seed, cx, cz, 9));
            if (door != null) {
                w.fill(x, F - 12, F - 11, z, door);
                w.set(x, F - 10, z, lamp);
            }
        }
    }
}
