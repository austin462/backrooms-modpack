package dev.backrooms.entity;

import dev.backrooms.Hurt;
import dev.backrooms.ModEntities;
import dev.backrooms.Sanity;
import dev.backrooms.Stages;
import dev.backrooms.gen.BackroomsChunkGenerator;
import dev.backrooms.gen.Rot;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 什麼時候、在哪裡會遇到 {@link BossEntity}。遇過一次之後，十分鐘內不會再遇到。 */
public final class Bosses {
    /** 這些不走一般的生成器。 */
    public static final Set<Integer> IDS = Set.of(18, 299, 900, 9007, 9107, 9032, 9132, 9077);
    private static final String CD = "backrooms_boss_cd", WET = "backrooms_wet";

    public static boolean hunted(ServerPlayer p) {
        return !p.level().getEntitiesOfClass(BossEntity.class, p.getBoundingBox().inflate(72), b -> b.hunting(p)).isEmpty();
    }

    public static BossEntity spawn(ServerPlayer p, int n, Vec3 at, boolean now) {
        if (!(ModEntities.MOBS.get(n).get().create(p.level()) instanceof BossEntity b)) return null;
        b.moveTo(at.x, at.y, at.z, p.getYRot() + 180, 0);
        b.hunt(p, now);
        p.level().addFreshEntity(b);
        p.getPersistentData().putLong(CD, p.level().getGameTime() + 20 * 60 * 10);
        Stages.met(p);
        return b;
    }

    /** 活過女皇的追逐也有獎賞。 */
    static void reward(ServerPlayer p, BossEntity b) {
        p.giveExperiencePoints(60);
        for (var s : BossEntity.loot(p.serverLevel(), p, 2)) if (!p.getInventory().add(s)) p.drop(s, false);
    }

    public static void tidy(ServerPlayer p) { BossEntity.tidy(p); }

    /** 每秒一次。 */
    public static void second(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        String lv = l.dimension().location().getPath();
        if (!(l.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator gen)) return;
        long seed = gen.seed(l.getChunkSource().randomState());
        if (lv.equals("level_29")) whirl(p, l, seed);
        var d = p.getPersistentData();
        int wet = p.isInWater() ? Math.min(200, d.getInt(WET) + 1) : Math.max(0, d.getInt(WET) - 4);
        d.putInt(WET, wet);
        if (l.getDifficulty() == Difficulty.PEACEFUL || l.getGameTime() < d.getLong(CD) || p.isOnPortalCooldown()) return;
        int s = Stages.secs(p);
        float r = p.getRandom().nextFloat();
        switch (lv) {
            case "level_5" -> { if (s > 20 && r < 0.05f && Rot.beverly(seed, p.getBlockX(), p.getBlockZ())) near(p, 18, 9, 12, false); }
            case "level_7" -> {
                boolean deep = p.getY() < 17;
                if (wet < (deep ? 6 : 20) || r > (deep ? 0.12f : 0.05f)) return;
                double a = p.getRandom().nextDouble() * Math.PI * 2;
                spawn(p, deep ? 9007 : 9107, new Vec3(p.getX() + Math.cos(a) * 26, deep ? 8 : 20, p.getZ() + Math.sin(a) * 26), true);
                p.playNotifySound(SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 1f, 0.3f);
                hint(p, deep ? "deep" : "shallow");
            }
            case "level_9" -> {
                if (s < 150 || r > 0.02f || l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) > p.getBlockY() + 1) return;
                if (near(p, 900, 26, 36, true)) { p.playNotifySound(SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 1f, 0.5f); hint(p, "hooves"); }
            }
            case "level_32" -> { if (s > 50 && r < 0.03f) near(p, 9132, 12, 18, false); }
            case "level_77" -> {
                if (r < 0.01f && Rot.nest(p.getBlockX(), p.getBlockZ()) && near(p, 9077, 14, 22, true)) { p.playNotifySound(SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 1f, 0.4f); hint(p, "queen"); }
            }
            default -> { }
        }
    }

    private static void hint(ServerPlayer p, String key) { p.displayClientMessage(Component.translatable("backrooms.boss.hint." + key), true); }

    /** 在 min–max 格外找得到地方才生。 */
    public static boolean near(ServerPlayer p, int n, int min, int max, boolean now) {
        var type = ModEntities.MOBS.get(n).get();
        for (int t = 0; t < 70; t++) {
            double a = p.getRandom().nextDouble() * Math.PI * 2, dist = min + p.getRandom().nextDouble() * (max - min);
            int x = (int) Math.floor(p.getX() + Math.cos(a) * dist), z = (int) Math.floor(p.getZ() + Math.sin(a) * dist);
            for (int y = p.getBlockY() + 6; y > p.getBlockY() - 8; y--) {
                BlockPos q = new BlockPos(x, y, z);
                if (!p.level().isLoaded(q)) break;
                AABB box = type.getSpawnAABB(x + 0.5, y, z + 0.5);
                if (!p.level().getBlockState(q.below()).isSolid() || !p.level().noCollision(box) || p.level().containsAnyLiquid(box)) continue;
                if ((t < 45 || n != 9077) && p.level().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), Vec3.atBottomCenterOf(q).add(0, 1.6, 0),
                        net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) break;
                return spawn(p, n, Vec3.atBottomCenterOf(q), now) != null;
            }
        }
        return false;
    }

    /** Level 29 外海的漩渦：越靠近中心，拉力指數上升。牠在底下睡覺。 */
    private static void whirl(ServerPlayer p, ServerLevel l, long seed) {
        double[] c = Rot.whirl(seed, p.getBlockX(), p.getBlockZ());
        double dx = c[0] - p.getX(), dz = c[1] - p.getZ(), d = Math.hypot(dx, dz);
        if (d > 95) return;
        int sea = dev.backrooms.gen.Layout.FLOOR;
        double t = p.tickCount / 20.0;
        for (int i = 0; i < 26; i++) {
            double a = i * 0.55 + t, q = 3 + i * 1.7;
            l.sendParticles(p, ParticleTypes.BUBBLE_POP, true, c[0] + Math.cos(a) * q, sea + 0.9, c[1] + Math.sin(a) * q, 3, 0.4, 0, 0.4, 0);
        }
        if (l.getEntitiesOfClass(BossEntity.class, new AABB(c[0] - 20, 0, c[1] - 20, c[0] + 20, 60, c[1] + 20)).isEmpty() && l.isLoaded(BlockPos.containing(c[0], sea, c[1])))
            spawn(p, 299, new Vec3(c[0], sea - 12, c[1]), true);
        if (p.isCreative() || !p.isInWater() && !(p.getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat b && b.isInWater())) return;
        double pull = Math.min(0.9, 0.05 * Math.exp((70 - d) / 26));
        Vec3 v = new Vec3(dx / d * pull - dz / d * pull * 0.8, d < 14 ? -0.35 : -0.02, dz / d * pull + dx / d * pull * 0.8);
        var body = p.getVehicle() != null ? p.getVehicle() : p;
        body.setDeltaMovement(body.getDeltaMovement().add(v));
        body.hurtMarked = true;
        if (p.tickCount % 100 < 20) hint(p, "whirl");
        if (d < 9) { p.stopRiding(); Hurt.hit(p, "kraken", 5); Sanity.add(p, -4); }
    }

    /** 巨大的聲響。 */
    public static void noise(ServerLevel l, Vec3 at) {
        for (BossEntity b : l.getEntitiesOfClass(BossEntity.class, new AABB(at, at).inflate(48))) b.deafen();
    }

    private Bosses() {}
}
