package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** Level 101–200 共用的零件：分段的柱子、護牆板、吊燈、拱、起伏地形。 */
abstract class Kit3 extends Kit2 {
    static final BlockState CHAIN = v(Blocks.CHAIN), GRAVEL = v(Blocks.GRAVEL), MUD = v(Blocks.MUD), WHITE = v(Blocks.WHITE_CONCRETE), GRAY = v(Blocks.GRAY_CONCRETE), COBBLE = v(Blocks.COBBLESTONE), BRICK = v(Blocks.STONE_BRICKS), PANE = v(Blocks.GLASS_PANE);

    Kit3(String id) { super(id); }

    /** 一柱地形：基岩、石頭、三格表土、地表。 */
    static void terr(Writer w, int x, int z, int g, BlockState top, BlockState sub) {
        w.set(x, 0, z, BEDROCK);
        w.fill(x, Math.max(1, g - 28), g - 4, z, STONE);
        w.fill(x, Math.max(1, g - 3), g - 1, z, sub);
        if (g > 0) w.set(x, g, z, top);
    }

    /** 分段的柱子：十字芯＋內凹角塞牆方塊，每 6 格一道環，環的上下兩段斷面互換。r = 1（3 格）或 2（5 格）。回傳 true = 柱子的範圍。 */
    static boolean pillar(Writer w, int x, int z, int dx, int dz, int r, int y0, int y1, BlockState core, Block wall, BlockState ring) {
        int a = Math.abs(dx), b = Math.abs(dz), m = Math.max(a, b);
        if (m > r + 1) return false;
        if (m == r + 1) {                                                     // 柱腳與柱頭往外凸一格
            boolean corner = a == b;
            w.fill(x, y0, y0 + 1, z, corner ? v(wall) : ring);
            if (!corner) w.set(x, y1, z, ring);
            if (a == 0 || b == 0) w.fill(x, y1 - 2, y1 - 1, z, v(wall));
            return true;
        }
        for (int y = y0; y <= y1; y++) {
            int k = y - y0, s = k / 6;
            if (k < 2 || k % 6 == 5 || y == y1) { w.set(x, y, z, ring); continue; }
            boolean groove = r == 1 ? (s % 2 == 0 ? a == 1 && b == 1 : a + b == 1) : (a == r && b == r) || (s % 2 == 0 ? a + b == r * 2 - 1 && m == r : (a == 0 || b == 0) && m == r);
            w.set(x, y, z, groove ? v(wall) : core);
        }
        return true;
    }

    /** 打開貼牆的地板門（護牆板、百葉）；out = 離開牆的方向。 */
    static BlockState trap(Block b, Direction out) { return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, out).setValue(BlockStateProperties.OPEN, true); }
    static BlockState step(Block b, Direction up, boolean top) { return stairs(b, up).setValue(BlockStateProperties.HALF, top ? Half.TOP : Half.BOTTOM); }
    static BlockState button(Block b, Direction out) { return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, out).setValue(BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.WALL); }
    static final BlockState HUNG = Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), SOUL = Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true);

    /** 從天花板 y1 往下吊 len 格鏈子，底下掛燈。 */
    static void hang(Writer w, int x, int z, int y1, int len, BlockState lamp) { w.fill(x, y1 - len + 1, y1, z, CHAIN); w.set(x, y1 - len, z, lamp); }

    /** 尖拱：離中線 d、半寬 hw、起拱高 s 時，拱腹的高度；超出半寬 → -1。 */
    static int gothic(double d, double hw, int s) { d = Math.abs(d); return d > hw ? -1 : s + (int) (Math.sqrt(Math.max(0, 4 * hw * hw - (d + hw) * (d + hw))) * 0.95); }
    static int round(double d, double hw, int s) { d = Math.abs(d); return d > hw ? -1 : s + (int) Math.sqrt(Math.max(0, hw * hw - d * d)); }

    static BlockState pick(long seed, int x, int z, int salt, Block... b) { return v(b[ri(seed, x, z, salt, b.length)]); }

    /** 走廊網格：每 p 格一條寬 cw 的走廊。0 = 走廊；其餘是房間裡的座標（從 1 起），負數 = 牆。 */
    static int grid(int t, int p, int cw) { int a = fm(t, p); return a < cw ? 0 : a == cw || a == p - 1 ? -1 : a - cw; }

    /** 掛一扇這一層的出口門；沒有這種樣式就留空門洞。 */
    void exit(Writer w, int x, int y, int z, String style) { BlockState d = door(style); if (d != null) putDoor(w, x, y, z, d); else w.fill(x, y, y + 1, z, AIR); }

    static BlockState lamp(String id) { return m(id); }
    static BlockState mod(net.neoforged.neoforge.registries.DeferredBlock<? extends Block> b) { return ModBlocks.st(b); }
}
