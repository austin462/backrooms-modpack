package dev.backrooms;

import dev.backrooms.gen.BackroomsChunkGenerator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 結構的「裡面」和「外面」。
 * 高度不寫死：直接問生成器這一柱原本蓋了什麼，所以多層樓、樓梯、挑空、夾層、地下室都算裡面。
 * 外面 = 這附近最高的屋頂之上，或挖進了原本就是實心的厚牆／樓板中間。
 */
public final class Bounds {
    public static final TagKey<Block> STRUCTURE = TagKey.create(Registries.BLOCK, BackroomsMod.id("structure"));

    private record Key(net.minecraft.resources.ResourceKey<Level> dim, long xz) {}

    private static final Map<Key, BlockState[]> CACHE = new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, BlockState[]> e) { return size() > 2048; }
    };

    public static void clear() { CACHE.clear(); ROOF.clear(); }

    private static final Map<net.minecraft.resources.ResourceKey<Level>, Boolean> ROOF = new java.util.HashMap<>();
    private static final int REACH = 30;

    /**
     * 這一層真的有屋頂嗎。設定是室內、實際上露天的層不能用「爬到屋頂上」判定切出，不然走一走就被送走。
     * 從正常抵達的地方往外灌水：沒破壞任何東西就碰得到天空 → 露天。每層只算一次。
     */
    public static boolean roofed(ServerLevel level) {
        return ROOF.computeIfAbsent(level.dimension(), k -> !open(level));
    }

    private static boolean open(ServerLevel level) {
        if (!(level.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator gen)) return false;
        var rs = level.getChunkSource().randomState();
        for (int t = 0; t < 2; t++) {
            BlockPos s = gen.layoutFor().spawn(t * 1300, t * 900, gen.seed(rs));
            if (s == null) s = Noclip.findSafe(level, t * 1300, t * 900, level.getRandom());
            if (escapes(gen, rs, s)) return true;
        }
        // 出生點在屋裡、但整層大半是露天的：抽查分散的柱子（前 20 層是手工迷宮，不需要）
        String id = level.dimension().location().getPath();
        if (!id.matches("level_\\d+") || Integer.parseInt(id.substring(6)) <= 20) return false;
        int bare = 0;
        for (int i = 0; i < 12; i++) for (int j = 0; j < 12; j++) if (bare(gen.probe(rs, i * 53 + j * 7, j * 59 + i * 5))) bare++;
        return bare > 58;
    }

    /** 這一柱的最高點底下沒有「地板＋空間」：那最高點就是地面。 */
    private static boolean bare(BlockState[] c) {
        int y = c.length - 1, air = 0;
        while (y >= 0 && c[y] == null) y--;
        for (int k = y - 1; k >= 0; k--) {
            if (c[k] == null) air++;
            else if (air >= 2) return false;
            else air = 0;
        }
        return true;
    }

    private static boolean escapes(BackroomsChunkGenerator gen, net.minecraft.world.level.levelgen.RandomState rs, BlockPos s) {
        Map<Long, BlockState[]> cols = new java.util.HashMap<>();
        java.util.Set<Long> seen = new java.util.HashSet<>();
        java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>();
        q.add(s.above());
        seen.add(s.above().asLong());
        while (!q.isEmpty()) {
            BlockPos at = q.poll();
            if (Math.abs(at.getX() - s.getX()) > REACH || Math.abs(at.getZ() - s.getZ()) > REACH || at.getY() < Math.max(1, s.getY() - 40) || at.getY() > 254) continue;
            BlockState[] c = cols.computeIfAbsent(BlockPos.asLong(at.getX(), 0, at.getZ()), k -> gen.probe(rs, at.getX(), at.getZ()));
            BlockState here = c[at.getY()];
            if (here != null && (here.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) || here.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock
                    || here.getBlock() instanceof dev.backrooms.block.ExitDoorBlock)) continue;
            boolean sky = true;
            for (int y = at.getY() + 1; y < c.length && sky; y++) sky = c[y] == null;
            if (sky) return true;
            for (var d : net.minecraft.core.Direction.values()) {
                BlockPos n = at.relative(d);
                if (seen.add(n.asLong())) q.add(n);
            }
        }
        return false;
    }

    /** 這一柱生成時的樣子（null = 空氣）。不是後室的層 → null。 */
    public static BlockState[] original(ServerLevel level, int x, int z) {
        if (!(level.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator gen)) return null;
        return CACHE.computeIfAbsent(new Key(level.dimension(), BlockPos.asLong(x, 0, z)),
                k -> gen.probe(level.getChunkSource().randomState(), x, z));
    }

    /** 這附近（3x3 柱）原本最高的方塊。 */
    public static int top(ServerLevel level, int x, int z) {
        int top = -1;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            BlockState[] c = original(level, x + dx, z + dz);
            if (c == null) return Integer.MAX_VALUE;
            for (int y = c.length - 1; y > top; y--) if (c[y] != null) { top = y; break; }
        }
        return top;
    }

    private static boolean solid(ServerLevel level, int x, int y, int z) {
        BlockState[] c = original(level, x, z);
        return c != null && y >= 0 && y < c.length && c[y] != null
                && (c[y].getBlock() instanceof dev.backrooms.block.ExitDoorBlock || c[y].isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
    }

    /** 整個人都在原本實心的地方，而且四周至少三面也是實心：是厚牆裡面，不是薄薄的隔間牆。 */
    private static boolean buried(ServerLevel level, BlockPos p) {
        int x = p.getX(), y = p.getY(), z = p.getZ();
        if (!solid(level, x, y, z) || !solid(level, x, y + 1, z)) return false;
        int n = 0;
        if (solid(level, x + 1, y, z)) n++;
        if (solid(level, x - 1, y, z)) n++;
        if (solid(level, x, y, z + 1)) n++;
        if (solid(level, x, y, z - 1)) n++;
        return n >= 3;
    }

    public static boolean outside(ServerPlayer p, Levels.Info info) {
        if (!info.indoor()) return false; // 室外層沒有屋頂；掉出地底在 CommonEvents 處理
        ServerLevel level = p.serverLevel();
        BlockPos at = p.blockPosition();
        return at.getY() > top(level, at.getX(), at.getZ()) && roofed(level) || buried(level, at);
    }

    /** 這個方塊是這一層原本的結構嗎？（玩家自己放的不算） */
    public static boolean isOriginal(ServerLevel level, BlockPos pos, BlockState now) {
        BlockState[] c = original(level, pos.getX(), pos.getZ());
        return c != null && pos.getY() >= 0 && pos.getY() < c.length && c[pos.getY()] != null && c[pos.getY()].is(now.getBlock());
    }

    private Bounds() {}
}
