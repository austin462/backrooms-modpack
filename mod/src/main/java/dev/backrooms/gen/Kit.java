package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import dev.backrooms.block.ArcadeBlock;
import dev.backrooms.block.ExitDoorBlock;
import dev.backrooms.block.SeatBlock;
import dev.backrooms.block.Shaped;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Level 21–50 各層共用的零件：雜訊、門牌、街機、車、椅子、有門洞的隔間牆。 */
abstract class Kit implements Layout {
    static final int F = FLOOR;
    static final BlockState AIR = Blocks.AIR.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState(), BEDROCK = Blocks.BEDROCK.defaultBlockState(),
            STONE = Blocks.STONE.defaultBlockState(), DIRT = Blocks.DIRT.defaultBlockState(), GRASS = Blocks.GRASS_BLOCK.defaultBlockState(), BLACK = Blocks.BLACK_CONCRETE.defaultBlockState();
    static final BlockState SIGN = ModBlocks.st(ModBlocks.EXIT_SIGN), LAMP = ModBlocks.st(ModBlocks.FLUORESCENT_LIGHT), BULB = ModBlocks.st(ModBlocks.DIM_BULB),
            DEAD = ModBlocks.st(ModBlocks.DEAD_LIGHT), FLICKER = ModBlocks.st(ModBlocks.FLICKERING_LIGHT);

    final String id;

    Kit(String id) { this.id = id; }

    static BlockState m(String b) { return ModBlocks.more(b); }
    static BlockState v(Block b) { return b.defaultBlockState(); }
    static BlockState leaf(Block b) { return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true); }
    static BlockState seat(String kind, Direction d) { return m(kind).setValue(SeatBlock.FACING, d); }
    static BlockState half(Block slab, boolean top) { return slab.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM); }

    /** 平滑雜訊 0..1；scale = 起伏的寬度。 */
    static double n(long seed, int x, int z, int scale, int salt) {
        int x0 = fd(x, scale), z0 = fd(z, scale);
        double a = fm(x, scale) / (double) scale, b = fm(z, scale) / (double) scale;
        a = a * a * (3 - 2 * a);
        b = b * b * (3 - 2 * b);
        double p = u(seed, x0, z0, salt), q = u(seed, x0 + 1, z0, salt), r = u(seed, x0, z0 + 1, salt), s = u(seed, x0 + 1, z0 + 1, salt);
        return (p * (1 - a) + q * a) * (1 - b) + (r * (1 - a) + s * a) * b;
    }

    /** 兩層雜訊疊起來，比較自然。 */
    static double nn(long seed, int x, int z, int scale, int salt) { return n(seed, x, z, scale, salt) * 0.7 + n(seed, x, z, Math.max(2, scale / 3), salt + 1) * 0.3; }

    BlockState door(String style) {
        var b = ModBlocks.DOORS_BY_STYLE.get(style);
        return Exits.styled(id, style) == null ? null : b.get().defaultBlockState();
    }

    static void putDoor(Writer w, int x, int y, int z, BlockState door) { w.fill(x, y, y + 1, z, door); }

    /** 門牌第 o 格（站在門前看，往右是 +）；沒有字 → null。 */
    static BlockState digit(int number, int o) {
        if (number == 1000) return o == 0 ? m("door_digit").setValue(Shaped.Digit.N, 10) : null;
        String s = Integer.toString(number);
        int i = s.length() >= 3 ? o + 1 : o;
        return i < 0 || i >= s.length() ? null : m("door_digit").setValue(Shaped.Digit.N, s.charAt(i) - '0');
    }

    /** 站在 face 那一側看門時，這一格在門的右邊幾格。 */
    static int right(Direction face, int dx, int dz) {
        return switch (face) { case SOUTH -> dx; case NORTH -> -dx; case EAST -> -dz; default -> dz; };
    }

    static final String[] CABINETS = {"arcade_red", "arcade_blue", "arcade_yellow"};

    static void arcade(Writer w, int x, int y, int z, String kind, Direction face, boolean lit) {
        BlockState s = m(kind).setValue(ArcadeBlock.FACING, face).setValue(ArcadeBlock.LIT, lit);
        w.set(x, y, z, s);
        w.set(x, y + 1, z, s.setValue(ArcadeBlock.UPPER, true));
    }

    static final Block[] PAINT = {Blocks.BLACK_CONCRETE, Blocks.WHITE_CONCRETE, Blocks.RED_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.CYAN_TERRACOTTA, Blocks.BROWN_TERRACOTTA};

    /** 小客車：a 0..2（寬）、b 0..5（長）。lights = 車燈還亮著。 */
    static void car(Writer w, int x, int y, int z, int a, int b, BlockState paint, boolean lights, boolean wreck, long seed) {
        if (a < 0 || a > 2 || b < 0 || b > 5) return;
        if (wreck && u(seed, x, z, 881) < 0.3) return;
        boolean wheel = a != 1 && (b == 1 || b == 4);
        w.set(x, y, z, wheel ? m("tire") : (b == 0 && a != 1) ? (lights ? v(Blocks.OCHRE_FROGLIGHT) : v(Blocks.WHITE_CONCRETE)) : (b == 5 && a != 1) ? v(Blocks.RED_CONCRETE) : paint);
        if (b >= 1 && b <= 4 && !(wreck && u(seed, x, z, 882) < 0.5)) {
            w.set(x, y + 1, z, v(Blocks.BLACK_STAINED_GLASS));
            if (b >= 2) w.set(x, y + 2, z, half(paint.is(Blocks.WHITE_CONCRETE) ? Blocks.SMOOTH_QUARTZ_SLAB : Blocks.POLISHED_BLACKSTONE_SLAB, false));
        }
    }

    /** 隔間牆：格子 C、厚 t。回傳 true = 這一格是牆的位置（門洞會是 false）。 */
    static boolean wall(int x, int z, int c, int t, int open, double chance, long seed, int salt) {
        int ox = fm(x, c), oz = fm(z, c), cx = fd(x, c), cz = fd(z, c), mid = c / 2;
        boolean wx = ox < t, wz = oz < t;
        if (wx && wz) return true;
        if (wx) return !(Math.abs(oz - mid) <= open / 2 && u(seed, cx, cz, salt) < chance);
        if (wz) return !(Math.abs(ox - mid) <= open / 2 && u(seed, cx, cz, salt + 1) < chance);
        return false;
    }

    static BlockState ladder(Direction face) { return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, face); }

    static BlockPos at(int x, int y, int z) { return new BlockPos(x, y, z); }
}
