package dev.backrooms;

import dev.backrooms.gen.BackroomsChunkGenerator;
import dev.backrooms.gen.G;
import dev.backrooms.gen.Layout;
import dev.backrooms.gen.Level0Layout;
import dev.backrooms.gen.Writer;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * Level 0 會自己發生的事（Wiki）：
 * - 周邊位移：你沒在看的遠處，走廊會自己重排。
 * - 紅房間：走進深處就是封閉的迴圈，往哪走都會繞回來。
 * - 幻覺：遠處出現一扇門，走近就沒了；耳語、牆後的抓刮、蟲鳴。
 */
public final class Lobby {
    private static final String RED = "backrooms_red";

    /** 只有這個玩家看得到的假門。 */
    private record Mirage(BlockPos pos, long until) {}
    private static final Map<UUID, Mirage> MIRAGES = new HashMap<>();

    private static long seed(ServerLevel l) {
        return ((BackroomsChunkGenerator) l.getChunkSource().getGenerator()).seed(l.getChunkSource().randomState());
    }

    public static void tick(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (!(level.getChunkSource().getGenerator() instanceof BackroomsChunkGenerator gen) || !(gen.layoutFor() instanceof Level0Layout layout)) return;
        if (p.isSpectator()) return;
        long seed = seed(level);
        redLoop(p, seed);
        if (p.tickCount % 40 == 0) shift(p, level, layout, seed);
        if (p.tickCount % 10 == 0) mirage(p, level);
        if (p.tickCount % 20 == 0) noises(p, level, seed);
    }

    private static void redLoop(ServerPlayer p, long seed) {
        CompoundTag tag = p.getPersistentData();
        int[] c = Level0Layout.redCenter(seed, p.getBlockX(), p.getBlockZ());
        if (c == null) { tag.remove(RED); return; }
        double dx = p.getX() - c[0], dz = p.getZ() - c[1];
        double d = Math.max(Math.abs(dx), Math.abs(dz));
        if (p.tickCount % 20 == 0 && !p.isCreative()) {
            // 光是靠近就會覺得牆在逼近
            if (d < Level0Layout.RED_R + 16) Sanity.add(p, -0.4f);
            if (d < Level0Layout.RED_R && p.tickCount % 200 == 0) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
        }
        int core = Level0Layout.RED_CORE;
        if (d < core - 2) tag.putBoolean(RED, true);
        else if (d > core + 8) tag.remove(RED);
        if (!tag.getBoolean(RED) || d <= core) return;
        // 挪動 32 格（花紋的週期）；前方的景象和剛剛一模一樣，所以看不出來
        double nx = p.getX() + (Math.abs(dx) > core ? -Math.signum(dx) * core * 2 : 0);
        double nz = p.getZ() + (Math.abs(dz) > core ? -Math.signum(dz) * core * 2 : 0);
        p.connection.teleport(nx, p.getY(), nz, p.getYRot(), p.getXRot(), EnumSet.allOf(RelativeMovement.class));
    }

    /** 周邊位移：挑一個離所有人都夠遠、也不在視線方向的區塊，換成另一種排列。 */
    private static void shift(ServerPlayer p, ServerLevel level, Level0Layout layout, long seed) {
        var r = p.getRandom();
        if (r.nextInt(3) == 0) return;
        double ang = r.nextDouble() * Math.PI * 2, dist = 36 + r.nextDouble() * 44;
        int cx = (int) Math.floor(p.getX() + Math.cos(ang) * dist) >> 4, cz = (int) Math.floor(p.getZ() + Math.sin(ang) * dist) >> 4;
        Vec3 mid = new Vec3(cx * 16 + 8, 0, cz * 16 + 8);
        for (ServerPlayer o : level.players()) {
            Vec3 to = mid.subtract(o.getX(), 0, o.getZ());
            Vec3 look = o.getViewVector(1).multiply(1, 0, 1).normalize();
            if (to.length() < 30 || look.dot(to.normalize()) > 0.1) return;
        }
        if (!level.hasChunk(cx, cz)) return;
        LevelChunk chunk = level.getChunk(cx, cz);
        if (!chunk.getBlockEntities().isEmpty()) return;   // 有箱子、講台的地方不動
        // 拱廊最穩定、紅房間自成一格、洞區不動（洞壁要對得上）
        for (int i = 0; i < 4; i++) {
            var z = Level0Layout.zone(seed, cx * 16 + (i & 1) * 15, cz * 16 + (i >> 1) * 15);
            if (z != Level0Layout.Zone.HALLS && z != Level0Layout.Zone.PILLARS && z != Level0Layout.Zone.BLACKOUT) return;
        }
        // 後來有人放過東西的地方不動
        int lo = Layout.FLOOR - 2, hi = Layout.FLOOR + 13;
        long variant = r.nextLong() | 1;
        BlockState[] now = new BlockState[hi - lo + 1];
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int x = cx * 16; x < cx * 16 + 16; x++) for (int z = cz * 16; z < cz * 16 + 16; z++) for (int y = lo; y <= hi; y++) {
            BlockState s = chunk.getBlockState(m.set(x, y, z));
            if (!s.isAir() && !s.is(net.minecraft.world.level.block.Blocks.LIGHT) && !s.is(net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE)
                    && !net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getNamespace().equals(BackroomsMod.MODID)) return;
        }
        for (int x = cx * 16; x < cx * 16 + 16; x++) for (int z = cz * 16; z < cz * 16 + 16; z++) {
            java.util.Arrays.fill(now, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            layout.column(new Writer((bx, y, bz, st) -> { if (y >= lo && y <= hi) now[y - lo] = st; }, 0, 256), x, z, seed, variant);
            for (int y = lo; y <= hi; y++) {
                m.set(x, y, z);
                if (chunk.getBlockState(m) != now[y - lo]) level.setBlock(m, now[y - lo], Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /** 幻覺：遠處的牆上出現一扇門（只送給這個玩家看），走近或過一陣子就不見。 */
    /** 測試用：馬上在前方的牆上出現一扇假門。 */
    public static boolean mirageNow(ServerPlayer p) { MIRAGES.remove(p.getUUID()); for (int i = 0; i < 4000 && !MIRAGES.containsKey(p.getUUID()); i++) mirage(p, p.serverLevel()); return MIRAGES.containsKey(p.getUUID()); }

    private static void mirage(ServerPlayer p, ServerLevel level) {
        Mirage cur = MIRAGES.get(p.getUUID());
        long now = level.getGameTime();
        if (cur != null) {
            if (now < cur.until() && p.distanceToSqr(Vec3.atCenterOf(cur.pos())) > 64) return;
            for (int i = 0; i < 2; i++) p.connection.send(new ClientboundBlockUpdatePacket(level, cur.pos().above(i)));
            MIRAGES.remove(p.getUUID());
            return;
        }
        float chance = Sanity.get(p) < 50 ? 0.02f : 0.006f;
        if (p.getRandom().nextFloat() > chance) return;
        Vec3 eye = p.getEyePosition(), dir = p.getViewVector(1).multiply(1, 0, 1).normalize().yRot((p.getRandom().nextFloat() - 0.5f) * 1.2f);
        for (int d = 14; d < 40; d++) {
            BlockPos b = BlockPos.containing(eye.x + dir.x * d, Layout.FLOOR + 1, eye.z + dir.z * d);
            if (!level.isLoaded(b)) return;
            if (level.getBlockState(b).isAir()) continue;
            if (!level.getBlockState(b).is(Bounds.STRUCTURE) && !level.getBlockState(b).isCollisionShapeFullBlock(level, b)) return;
            BlockState door = ModBlocks.WOODEN_DOOR.get().defaultBlockState();
            for (int i = 0; i < 2; i++) p.connection.send(new ClientboundBlockUpdatePacket(b.above(i), door.setValue(dev.backrooms.block.ExitDoorBlock.UPPER, i == 1)));
            MIRAGES.put(p.getUUID(), new Mirage(b, now + 600));
            return;
        }
    }

    private static void noises(ServerPlayer p, ServerLevel level, long seed) {
        var r = p.getRandom();
        if (r.nextInt(Sanity.get(p) < 50 ? 90 : 200) != 0) return;
        var s = switch (r.nextInt(3)) { case 0 -> ModSounds.VOICES; case 1 -> ModSounds.SCRATCHING; default -> ModSounds.INSECTS; };
        double a = r.nextDouble() * Math.PI * 2;
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(s, SoundSource.AMBIENT,
                p.getX() + Math.cos(a) * 9, p.getEyeY(), p.getZ() + Math.sin(a) * 9, 0.7f, 0.9f + r.nextFloat() * 0.2f, r.nextLong()));
    }

    static void forget(ServerPlayer p) { MIRAGES.remove(p.getUUID()); }

    private Lobby() {}
}
