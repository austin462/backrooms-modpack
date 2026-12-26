package dev.backrooms.entity;

import dev.backrooms.Dread;
import dev.backrooms.ModEntities;
import dev.backrooms.Stages;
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
 * 敵對的和無害的分開算：
 * - 敵對：每一層有自己的節奏（backrooms_spawn.json，多少分鐘遇到一次，照 Wiki 寫的實體數量）。剛到一層、或剛遇過一次之後有一段喘息時間；
 *   太久沒遇到、或這一層正在惡化，會變快。出現前先從那個方向傳來一點聲音。
 * - 無害的：大約三分鐘一次。
 * 都生在 16–36 格外、你沒在看的地方。
 */
public final class EntitySpawner {
    private static final int PEACEFUL_CAP = 2;
    private static final java.util.Map<String, Float> PACE = load();

    private static java.util.Map<String, Float> load() {
        var in = EntitySpawner.class.getResourceAsStream("/backrooms_spawn.json");
        return in == null ? java.util.Map.of() : new com.google.gson.Gson().fromJson(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8),
                new com.google.gson.reflect.TypeToken<java.util.Map<String, Float>>() {}.getType());
    }

    public static void tick(ServerPlayer p) {
        if (p.tickCount % 200 != 37 || p.isSpectator() || !(p.level() instanceof ServerLevel level) || !level.dimension().location().getNamespace().equals("backrooms")) return;
        RandomSource r = p.getRandom();
        if (r.nextFloat() < 0.038f) spawn(p, level, false);
        float pace = pace(level);
        // 「實體橫行」的層（例如 Level 26 的派對）：剛到半分鐘就會遇到第一次
        int secs = Stages.secs(p), quiet = Stages.quiet(p);
        if (pace <= 1 && secs >= 25 && quiet >= secs && spawn(p, level, true) != null) return;
        // 喘息：節奏的三分之一。之後每 10 秒擲一次，讓中位數剛好落在 pace 分鐘
        if (quiet < Math.min(pace * 20, 90)) return;
        double rate = 1 - Math.pow(2, -10 / (40 * pace));
        rate *= (quiet > pace * 150 ? 1.5 : 1) * (1 + Stages.intensity(p));
        if (r.nextDouble() < rate) spawn(p, level, true);
    }

    private static float pace(ServerLevel level) { return PACE.getOrDefault(level.dimension().location().getPath(), 4.5f); }

    /** 試著生一次。回傳生出來的是什麼；條件不合或找不到位置就是 null。 */
    public static EntityDef spawn(ServerPlayer p, ServerLevel level, boolean hostile) {
        if (hostile && level.getDifficulty() == Difficulty.PEACEFUL) return null;
        List<EntityDef> pool = EntityDef.BY_LEVEL.getOrDefault(level.dimension().location().getPath(), List.of()).stream()
                .filter(d -> d.hostile() == hostile && !Bosses.IDS.contains(d.n())).toList();
        if (pool.isEmpty()) return null;
        RandomSource r = p.getRandom();
        float pace = pace(level);
        int cap = !hostile ? PEACEFUL_CAP : pace <= 1f ? 3 : pace <= 2.5f ? 2 : 1;
        if (level.getEntitiesOfClass(BackroomsEntity.class, p.getBoundingBox().inflate(64), e -> e.isAlive() && e.def().hostile() == hostile).size() >= cap) return null;
        // 有的只在暗處、有的太大站不下：換一種再試
        for (int attempt = 0; attempt < 4; attempt++) {
            EntityDef d = pick(pool, r);
            if (d == null) return null;
            EntityType<BackroomsEntity> type = ModEntities.MOBS.get(d.n()).get();
            if (d.uniq() && !level.getEntities(type, e -> true).isEmpty()) continue;
            BlockPos at = findSpot(level, p, d, type, r);
            if (at == null) continue;
            int count = hostile && pace >= 4 ? 1 : d.grp()[0] + r.nextInt(Math.max(1, d.grp()[1] - d.grp()[0] + 1));
            for (int i = 0; i < count; i++) {
                BackroomsEntity e = type.create(level);
                if (e == null) return null;
                e.moveTo(at.getX() + 0.5 + (i == 0 ? 0 : r.nextGaussian() * 0.8), at.getY(), at.getZ() + 0.5 + (i == 0 ? 0 : r.nextGaussian() * 0.8),
                        r.nextFloat() * 360, 0);
                e.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.NATURAL, null);
                level.addFreshEntity(e);
            }
            if (hostile) {
                Stages.met(p);
                if (r.nextInt(3) > 0) Dread.omen(p, Vec3.atCenterOf(at));
            }
            return d;
        }
        return null;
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
