package dev.backrooms.gen;

/** 決定性雜湊：同一個種子＋座標永遠得到同一個結果，所以無限地形跨區塊也能接得上。 */
public final class G {
    public static long mix(long z) {
        z = (z ^ (z >>> 33)) * 0xff51afd7ed558ccdL;
        z = (z ^ (z >>> 33)) * 0xc4ceb9fe1a85ec53L;
        return z ^ (z >>> 33);
    }

    public static long h(long seed, long a, long b, long salt) {
        return mix(seed ^ mix(a * 0x9E3779B97F4A7C15L + b * 0xC2B2AE3D27D4EB4FL + salt * 0x165667B19E3779F9L));
    }

    /** [0,1) 的均勻亂數 */
    public static double u(long seed, long a, long b, long salt) {
        return (h(seed, a, b, salt) >>> 11) * 0x1.0p-53;
    }

    public static int ri(long seed, long a, long b, long salt, int bound) {
        return (int) Math.floorMod(h(seed, a, b, salt), (long) bound);
    }

    public static int fd(int a, int b) { return Math.floorDiv(a, b); }
    public static int fm(int a, int b) { return Math.floorMod(a, b); }

    /** 看不見的補光：天花板很高的地方，燈照不到地板，在燈的正下方半空中補一點。 */
    public static net.minecraft.world.level.block.state.BlockState glow(int level) {
        return net.minecraft.world.level.block.Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, level);
    }

    private G() {}
}
