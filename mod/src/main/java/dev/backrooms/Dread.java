package dev.backrooms;

import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.entity.EntityDef;
import dev.backrooms.gen.BackroomsChunkGenerator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 空無一人的地方，偶爾發生一點點事。不攻擊、不追人、什麼都不留下：
 * - 很遠的地方傳來一聲（金屬、門、拖東西、水滴）
 * - 你停下來之後，後面多了兩步腳步聲
 * - 背後的燈從遠到近一盞一盞熄掉，停在十幾格外；過一陣子又亮了
 * - 視線盡頭站著一個東西（只會是 Wiki 說會在這一層出現的實體），走近或過幾秒就不見
 * 全部只送給這個玩家看，世界本身沒有改變。間隔 1–4 分鐘，理智越低越密。
 */
public final class Dread {
    public enum Event { SOUND, STEPS, LIGHTS, WATCHER, KNOCK, BREATH, RUN }

    /** 隨便一種。 */
    public static Event any(net.minecraft.util.RandomSource r) { return Event.values()[r.nextInt(Event.values().length)]; }

    private static final class State {
        int wait = 1200, still, walked;
        final List<BlockPos> toDark = new ArrayList<>(), dark = new ArrayList<>();
        int restoreAt, stepsLeft, stepAt, runLeft, knocks, knockAt;
        Vec3 knockPos;
        Vec3 stepFrom;
        int watcher, watcherUntil;
        Vec3 watcherAt;
        ServerLevel level;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    public static void forget(ServerPlayer p) { STATES.remove(p.getUUID()); }

    public static void tick(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        if (s.level != level) {          // 換層：客戶端整個重載了，舊的假象跟著消失
            s.level = level;
            s.toDark.clear(); s.dark.clear(); s.watcher = 0; s.stepsLeft = 0; s.runLeft = 0; s.knocks = 0;
            s.wait = 900 + p.getRandom().nextInt(1200);
        }
        if (!(level.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator)) return;
        run(p, s);
        if (p.isCreative() || p.isSpectator()) return;

        // 走了一陣子之後停下來
        Vec3 v = p.getKnownMovement();
        if (v.horizontalDistanceSqr() > 0.004) { s.walked = Math.min(s.walked + 1, 400); s.still = 0; }
        else if (++s.still == 7) {
            if (s.walked > 100 && s.wait > 200 && p.getRandom().nextFloat() < 0.10f) fire(p, Event.STEPS);
            s.walked = 0;
        }
        if (--s.wait > 0) return;
        float sanity = Sanity.get(p) / 100f;
        // 理智越低、這一層惡化得越厲害、安靜得越久，來得越密
        s.wait = (int) ((900 + p.getRandom().nextInt(2400)) * (0.35f + 0.65f * sanity) * (1 - 0.5f * Stages.intensity(p)) * (Stages.quiet(p) > 600 ? 0.7f : 1) * (lonely(level) ? 0.7f : 1));
        float r = p.getRandom().nextFloat();
        Event e = r < 0.36f ? Event.SOUND : r < 0.54f ? Event.LIGHTS : r < 0.68f ? Event.WATCHER : r < 0.78f ? Event.STEPS : r < 0.88f ? Event.KNOCK : r < 0.96f ? Event.BREATH : Event.RUN;
        if (!fire(p, e)) fire(p, Event.SOUND);
    }

    /** 指令和測試也走這裡。回傳有沒有真的發生。 */
    public static boolean fire(ServerPlayer p, Event e) {
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        return switch (e) {
            case SOUND -> distant(p);
            case STEPS -> {
                Vec3 back = flatLook(p).scale(-7);
                s.stepFrom = p.position().add(back);
                s.stepsLeft = 2 + p.getRandom().nextInt(2);
                s.stepAt = p.tickCount + 4;
                yield true;
            }
            case LIGHTS -> lights(p, s);
            case WATCHER -> watcher(p, s);
            case KNOCK -> knock(p, s);
            case BREATH -> {                       // 就在耳朵後面
                play(p, ModSounds.BREATH, p.getEyePosition().add(flatLook(p).scale(-1.2)), 0.8f, 0.75f + p.getRandom().nextFloat() * 0.15f);
                yield true;
            }
            case RUN -> {                          // 從背後跑過來，到你身後停住
                s.stepFrom = p.position().add(flatLook(p).yRot((p.getRandom().nextFloat() - 0.5f) * 0.8f).scale(-24));
                s.runLeft = 16;
                yield true;
            }
        };
    }

    /** 最近的一面牆，從另一邊敲三下。 */
    private static boolean knock(ServerPlayer p, State s) {
        double a0 = p.getRandom().nextDouble() * Math.PI * 2;
        for (int i = 0; i < 8; i++) {
            Vec3 to = p.getEyePosition().add(Math.cos(a0 + i * Math.PI / 4) * 9, 0, Math.sin(a0 + i * Math.PI / 4) * 9);
            var hit = p.level().clip(new ClipContext(p.getEyePosition(), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            if (hit.getType() != HitResult.Type.BLOCK) continue;
            s.knockPos = hit.getLocation();
            s.knocks = 3;
            s.knockAt = p.tickCount + 5;
            return true;
        }
        return false;
    }

    private static Vec3 flatLook(ServerPlayer p) {
        Vec3 l = p.getViewVector(1).multiply(1, 0, 1);
        return l.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : l.normalize();
    }

    private static void play(ServerPlayer p, Holder<SoundEvent> s, Vec3 at, float vol, float pitch) {
        p.connection.send(new ClientboundSoundPacket(s, SoundSource.AMBIENT, at.x, at.y, at.z, vol, pitch, p.getRandom().nextLong()));
    }

    /** 這一層沒有會傷人的東西：保持安全，但多一點「好像有人」的動靜。 */
    private static boolean lonely(ServerLevel l) {
        return EntityDef.BY_LEVEL.getOrDefault(l.dimension().location().getPath(), List.of()).stream().noneMatch(EntityDef::hostile);
    }

    /** 有東西剛出現在那個方向。 */
    public static void omen(ServerPlayer p, Vec3 from) {
        Vec3 dir = from.subtract(p.getEyePosition()).normalize();
        play(p, p.getRandom().nextBoolean() ? ModSounds.DREAD_DRAG : ModSounds.DREAD_DOOR, p.getEyePosition().add(dir.scale(11)), 0.6f, 0.75f + p.getRandom().nextFloat() * 0.15f);
    }

    private static boolean distant(ServerPlayer p) {
        var r = p.getRandom();
        String id = p.serverLevel().dimension().location().getPath();
        Holder<SoundEvent> s = switch (id) {
            case "level_7", "level_8", "level_37" -> ModSounds.DREAD_DRIP;
            case "level_1", "level_2", "level_3", "level_15", "level_17" -> r.nextInt(3) == 0 ? ModSounds.DREAD_DRAG : ModSounds.DREAD_CLANG;
            case "level_4", "level_5", "level_13", "level_18", "level_19", "level_20" -> r.nextInt(3) == 0 ? ModSounds.DREAD_DRAG : ModSounds.DREAD_DOOR;
            default -> switch (r.nextInt(3)) { case 0 -> ModSounds.DREAD_CLANG; case 1 -> ModSounds.DREAD_DOOR; default -> ModSounds.DREAD_DRAG; };
        };
        // 多半在背後
        Vec3 dir = flatLook(p).yRot((float) (Math.PI + (r.nextDouble() - 0.5) * 2.4));
        play(p, s, p.getEyePosition().add(dir.scale(10)), 0.55f + r.nextFloat() * 0.3f, 0.85f + r.nextFloat() * 0.25f);
        return true;
    }

    /** 背後的燈，由遠到近排好。 */
    private static boolean lights(ServerPlayer p, State s) {
        if (!s.dark.isEmpty() || !s.toDark.isEmpty() || Levels.NO_LIGHT.contains(p.level().dimension())) return false;
        ServerLevel level = p.serverLevel();
        Vec3 look = flatLook(p), eye = p.getEyePosition();
        List<BlockPos> found = new ArrayList<>();
        int py = p.getBlockY();
        for (int cx = (p.getBlockX() - 56) >> 4; cx <= (p.getBlockX() + 56) >> 4; cx++) for (int cz = (p.getBlockZ() - 56) >> 4; cz <= (p.getBlockZ() + 56) >> 4; cz++) {
            LevelChunk c = level.getChunkSource().getChunkNow(cx, cz);
            if (c == null) continue;
            for (int sy = Math.max(0, (py - 10) >> 4); sy <= Math.min(15, (py + 34) >> 4); sy++) {
                LevelChunkSection sec = c.getSection(sy);
                if (sec.hasOnlyAir() || !sec.maybeHas(Dread::lamp)) continue;
                for (int i = 0; i < 4096; i++) {
                    int x = i & 15, z = (i >> 4) & 15, y = i >> 8;
                    if (!lamp(sec.getBlockState(x, y, z))) continue;
                    BlockPos b = new BlockPos((cx << 4) + x, (sy << 4) + y, (cz << 4) + z);
                    Vec3 to = Vec3.atCenterOf(b).subtract(eye).multiply(1, 0, 1);
                    double d = to.length();
                    if (d > 13 && d < 56 && to.dot(look) < -0.25 * d) found.add(b);
                }
            }
        }
        if (found.size() < 6) return false;
        found.sort(Comparator.comparingDouble((BlockPos b) -> -b.distToCenterSqr(eye.x, b.getY(), eye.z)));
        s.toDark.addAll(found);
        s.restoreAt = p.tickCount + 700 + p.getRandom().nextInt(500);
        return true;
    }

    private static boolean lamp(BlockState s) {
        return s.getLightEmission() >= 7 && s.getFluidState().isEmpty() && !(s.getBlock() instanceof net.minecraft.world.level.block.AbstractFurnaceBlock);
    }

    /** 視線盡頭的東西：假實體，伺服器的世界裡沒有它。 */
    private static boolean watcher(ServerPlayer p, State s) {
        if (s.watcher != 0) return false;
        ServerLevel level = p.serverLevel();
        List<EntityDef> pool = EntityDef.BY_LEVEL.getOrDefault(level.dimension().location().getPath(), List.of()).stream()
                .filter(d -> !d.fly() && !d.still() && d.h() > 1.5f && d.h() < 4f).toList();
        if (pool.isEmpty()) return false;
        var r = p.getRandom();
        Vec3 eye = p.getEyePosition();
        for (int t = 0; t < 40; t++) {
            Vec3 at = p.position().add(flatLook(p).yRot((r.nextFloat() - 0.5f) * 0.9f).scale(30 + r.nextInt(28)));
            for (int y = p.getBlockY() + 3; y >= p.getBlockY() - 6; y--) {
                BlockPos b = BlockPos.containing(at.x, y, at.z);
                if (!level.isLoaded(b)) break;
                if (!level.getBlockState(b.below()).isSolid() || !level.getBlockState(b).isAir() || !level.getBlockState(b.above()).isAir()) continue;
                Vec3 feet = Vec3.atBottomCenterOf(b);
                if (level.clip(new ClipContext(eye, feet.add(0, 1.6, 0), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS) break;
                BackroomsEntity e = ModEntities.MOBS.get(pool.get(r.nextInt(pool.size())).n()).get().create(level);
                if (e == null) return false;
                float yaw = (float) (Mth.atan2(eye.z - feet.z, eye.x - feet.x) * 180 / Math.PI) - 90;
                e.moveTo(feet.x, feet.y, feet.z, yaw, 0);
                e.setYHeadRot(yaw);
                e.setYBodyRot(yaw);
                p.connection.send(new ClientboundAddEntityPacket(e, 0, b));
                p.connection.send(new ClientboundRotateHeadPacket(e, (byte) Mth.floor(yaw * 256 / 360)));
                s.watcher = e.getId();
                s.watcherAt = feet;
                s.watcherUntil = p.tickCount + 50 + r.nextInt(90);
                return true;
            }
        }
        return false;
    }

    private static void run(ServerPlayer p, State s) {
        if (s.knocks > 0 && p.tickCount >= s.knockAt) {
            play(p, Holder.direct(net.minecraft.sounds.SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR), s.knockPos, 0.35f, 0.55f);
            s.knocks--;
            s.knockAt = p.tickCount + 13;
        }
        if (s.runLeft > 0 && p.tickCount % 5 == 0) {
            s.runLeft--;
            Vec3 at = p.position().add(s.stepFrom.subtract(p.position()).scale((s.runLeft + 1) / 17.0));
            play(p, Holder.direct(p.level().getBlockState(p.getOnPos()).getSoundType().getStepSound()), at, 0.9f, 0.8f);
        }
        if (s.stepsLeft > 0 && p.tickCount >= s.stepAt) {
            BlockPos under = BlockPos.containing(p.getX(), p.getY() - 0.2, p.getZ());
            SoundEvent step = p.level().getBlockState(under).getSoundType().getStepSound();
            play(p, Holder.direct(step), s.stepFrom.add(flatLook(p).scale(s.stepsLeft * -0.6)), 0.5f, 0.85f);
            s.stepsLeft--;
            s.stepAt = p.tickCount + 11;
        }
        if (!s.toDark.isEmpty() && p.tickCount % 9 == 0) {
            // 一次熄掉同一段距離的燈
            double d0 = -1;
            Vec3 at = null;
            while (!s.toDark.isEmpty()) {
                BlockPos b = s.toDark.get(0);
                double d = Math.sqrt(b.distToCenterSqr(p.getX(), b.getY(), p.getZ()));
                if (d0 >= 0 && d < d0 - 5) break;
                if (d0 < 0) d0 = d;
                s.toDark.remove(0);
                if (d < 9) continue;                       // 頭頂上的永遠留著
                BlockState now = p.level().getBlockState(b);
                if (!lamp(now)) continue;
                BlockState off = now.isCollisionShapeFullBlock(p.level(), b) ? ModBlocks.DEAD_LIGHT.get().defaultBlockState() : Blocks.AIR.defaultBlockState();
                p.connection.send(new ClientboundBlockUpdatePacket(b, off));
                s.dark.add(b);
                at = Vec3.atCenterOf(b);
            }
            if (at != null) {
                Vec3 dir = at.subtract(p.getEyePosition()).normalize();
                play(p, ModSounds.DREAD_SWITCH, p.getEyePosition().add(dir.scale(Math.min(12, d0 * 0.35))), 0.7f, 0.9f + p.getRandom().nextFloat() * 0.1f);
            }
        }
        if (!s.dark.isEmpty() && s.toDark.isEmpty() && p.tickCount >= s.restoreAt) {
            for (BlockPos b : s.dark) if (p.level().isLoaded(b)) p.connection.send(new ClientboundBlockUpdatePacket(p.level(), b));
            s.dark.clear();
        }
        if (s.watcher != 0 && (p.tickCount >= s.watcherUntil || p.position().distanceToSqr(s.watcherAt) < 20 * 20)) {
            p.connection.send(new ClientboundRemoveEntitiesPacket(s.watcher));
            s.watcher = 0;
        }
    }

    private Dread() {}
}
