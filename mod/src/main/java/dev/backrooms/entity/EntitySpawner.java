package dev.backrooms.entity;

import dev.backrooms.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 自己的生成器（不用原版的自然生成）：節奏放慢，大部分時間是空的，偶爾才會遇到東西。
 * 每位玩家每 10 秒擲一次（機率照這一層的 Wiki 生存難度，見 backrooms_spawn.json），從這一層的實體裡依權重挑一種，生在 16–36 格外、你沒在看的地方。
 */
public final class EntitySpawner {
    private static final int HOSTILE_CAP = 2, TOTAL_CAP = 4;
    private static final java.util.Map<String, Float> CHANCE = load();

    private static java.util.Map<String, Float> load() {
        var in = EntitySpawner.class.getResourceAsStream("/backrooms_spawn.json");
        return in == null ? java.util.Map.of() : new com.google.gson.Gson().fromJson(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8),
                new com.google.gson.reflect.TypeToken<java.util.Map<String, Float>>() {}.getType());
    }

    public static void tick(ServerPlayer p) {
        if (p.tickCount % 200 != 37 || p.isSpectator() || !(p.level() instanceof ServerLevel level)) return;
        List<EntityDef> pool = EntityDef.BY_LEVEL.get(level.dimension().location().getPath());
        if (pool != null) pool = pool.stream().filter(d -> !Bosses.IDS.contains(d.n())).toList();
        if (pool == null || pool.isEmpty() || !level.dimension().location().getNamespace().equals("backrooms")) return;
        RandomSource r = p.getRandom();
        float chance = CHANCE.getOrDefault(level.dimension().location().getPath(), 0.04f);
        // 太久沒遇到東西，機率就慢慢往上爬；那一層惡化得越厲害也越高
        float rate = chance <= 0.01f ? chance : chance * 1.6f * (1 + Math.min(4, dev.backrooms.Stages.quiet(p) / 240f)) * (1 + dev.backrooms.Stages.intensity(p));
        if (r.nextFloat() > rate) return;
        List<BackroomsEntity> near = level.getEntitiesOfClass(BackroomsEntity.class, p.getBoundingBox().inflate(64));
        if (near.size() >= TOTAL_CAP) return;
        EntityDef d = pick(pool, r);
        if (d == null) return;
        boolean peaceful = level.getDifficulty() == Difficulty.PEACEFUL;
        if (d.hostile() && (peaceful || near.stream().filter(e -> e.def().hostile()).count() >= (chance <= 0.02f ? 1 : HOSTILE_CAP))) return;
        EntityType<BackroomsEntity> type = ModEntities.MOBS.get(d.n()).get();
        if (d.uniq() && !level.getEntities(type, e -> true).isEmpty()) return;
        BlockPos at = findSpot(level, p, d, type, r);
        if (at == null) return;
        int count = chance <= 0.02f ? 1 : d.grp()[0] + r.nextInt(Math.max(1, d.grp()[1] - d.grp()[0] + 1));
        for (int i = 0; i < count; i++) {
            BackroomsEntity e = type.create(level);
            if (e == null) return;
            e.moveTo(at.getX() + 0.5 + (i == 0 ? 0 : r.nextGaussian() * 0.8), at.getY(), at.getZ() + 0.5 + (i == 0 ? 0 : r.nextGaussian() * 0.8),
                    r.nextFloat() * 360, 0);
            e.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.NATURAL, null);
            level.addFreshEntity(e);
            if (d.hostile()) dev.backrooms.Stages.met(p);
        }
    }

    private static EntityDef pick(List<EntityDef> pool, RandomSource r) {
        int total = pool.stream().mapToInt(EntityDef::weight).sum();
        int x = r.nextInt(Math.max(1, total));
        for (EntityDef d : pool) if ((x -= d.weight()) < 0) return d;
        return null;
    }

    private static BlockPos findSpot(ServerLevel level, ServerPlayer p, EntityDef d, EntityType<?> type, RandomSource r) {
        Vec3 look = p.getViewVector(1);
        for (int attempt = 0; attempt < 16; attempt++) {
            double ang = r.nextDouble() * Math.PI * 2, dist = 16 + r.nextDouble() * 20;
            int x = (int) Math.floor(p.getX() + Math.cos(ang) * dist), z = (int) Math.floor(p.getZ() + Math.sin(ang) * dist);
            for (int y = (int) p.getY() + 4; y >= (int) p.getY() - 8; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!level.isLoaded(pos)) break;
                boolean floor = level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP);
                if (!floor && !d.fly()) continue;
                AABB box = type.getSpawnAABB(x + 0.5, y, z + 0.5);
                if (!level.noCollision(box) || level.containsAnyLiquid(box)) continue;
                if (d.dark() && level.getBrightness(LightLayer.BLOCK, pos) > 3) break;
                Vec3 to = Vec3.atCenterOf(pos).subtract(p.getEyePosition()).normalize();
                Vec3 c = Vec3.atCenterOf(pos);
                boolean seen = look.dot(to) > 0.35 && level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), c,
                        net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, p))
                        .getType() == net.minecraft.world.phys.HitResult.Type.MISS;
                if (seen) break;
                return pos;
            }
        }
        return null;
    }

    private EntitySpawner() {}
}
