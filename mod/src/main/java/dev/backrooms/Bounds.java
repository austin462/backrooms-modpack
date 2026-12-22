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

    public static void clear() { CACHE.clear(); }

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
        return at.getY() > top(level, at.getX(), at.getZ()) || buried(level, at);
    }

    /** 這個方塊是這一層原本的結構嗎？（玩家自己放的不算） */
    public static boolean isOriginal(ServerLevel level, BlockPos pos, BlockState now) {
        BlockState[] c = original(level, pos.getX(), pos.getZ());
        return c != null && pos.getY() >= 0 && pos.getY() < c.length && c[pos.getY()] != null && c[pos.getY()].is(now.getBlock());
    }

    private Bounds() {}
}
