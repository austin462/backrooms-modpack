package dev.backrooms;

import dev.backrooms.block.ExitDoorBlock;
import dev.backrooms.block.Shaped;
import dev.backrooms.graph.LevelGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** 門牌號碼：Level 21 的編號門、Level 36 的登機門。號碼寫在門的正上方，從左讀到右都算同一個號碼。 */
public final class DoorNumber {
    /** 門上方的號碼；沒有門牌 → -1；笑臉 → 1000。 */
    public static int read(Level level, BlockPos door) {
        BlockPos top = door;
        while (level.getBlockState(top).getBlock() instanceof ExitDoorBlock) top = top.above();
        if (!(level.getBlockState(top).getBlock() instanceof Shaped.Digit)) return -1;
        boolean alongX = digit(level, top.east()) >= 0 || digit(level, top.west()) >= 0;
        Direction next = alongX ? Direction.EAST : Direction.SOUTH;
        BlockPos p = top;
        while (digit(level, p.relative(next.getOpposite())) >= 0) p = p.relative(next.getOpposite());
        StringBuilder a = new StringBuilder();
        for (; digit(level, p) >= 0; p = p.relative(next)) { int d = digit(level, p); if (d == 10) return 1000; if (d < 10) a.append(d); }
        if (a.isEmpty()) return -1;
        // 面向哪一邊決定要從哪頭讀：牆的南面（往 +x 是右手邊）、東面（往 -z 是右手邊）
        Direction face = null;
        for (Direction d : alongX ? new Direction[] {Direction.SOUTH, Direction.NORTH} : new Direction[] {Direction.EAST, Direction.WEST})
            if (level.getBlockState(door.relative(d)).isAir()) { face = d; break; }
        if (face == Direction.NORTH || face == Direction.EAST) a.reverse();
        return Integer.parseInt(a.toString());
    }

    private static int digit(Level level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.getBlock() instanceof Shaped.Digit ? s.getValue(Shaped.Digit.N) : -1;
    }

    /** 有門牌的門通往哪裡（連結圖裡 trigger 寫 label:號碼；label:* = 號碼就是層級）。 */
    public static LevelGraph.Exit exit(Level level, BlockPos door) {
        var special = LevelGraph.get(level.dimension()).special();
        if (special.stream().noneMatch(e -> e.trigger().startsWith("label:"))) return null;
        int n = read(level, door);
        if (n < 0) return null;
        for (var e : special) if (e.trigger().equals("label:" + n)) return e;
        for (var e : special) if (e.trigger().equals("label:*") && Levels.isBuilt(Levels.numbered(n)))
            return new LevelGraph.Exit(e.how(), e.trigger(), e.style(), Levels.numbered(n), 1, e.desc(), e.index());
        return null;
    }

    /** Level 36：航班要等廣播才能登機。每班每 40 秒開放 12 秒。回傳 true = 還不能走。 */
    public static boolean flight(ServerPlayer p, BlockPos door) {
        if (!p.level().dimension().location().getPath().equals("level_36")) return false;
        int n = read(p.level(), door);
        if (n < 0) return false;
        long t = Math.floorMod(p.level().getGameTime() + n * 137L, 800L);
        if (t < 240) return false;
        if (p.level().getGameTime() % 20 == 0) p.displayClientMessage(Component.translatable("backrooms.flight.wait", n, (800 - t) / 20), true);
        return true;
    }

    private DoorNumber() {}
}
