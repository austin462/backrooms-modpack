package dev.backrooms;

import dev.backrooms.block.SeatBlock;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.gen.BackroomsChunkGenerator;
import dev.backrooms.gen.Level12Layout;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * 溫水煮青蛙：有些層待得越久、或走得越遠，情況就越糟。
 * 這裡只決定「現在糟到第幾級」並掛上狀態效果；效果本身做什麼寫在 {@link #ail}，離開那一層之後也照樣生效。
 * 時間大約是 Wiki 的十分之一到十五分之一（兩小時 → 八分鐘）。
 * <pre>
 *  12 離桌椅越遠越糟        13 住得越久越不想走      19 幻覺越來越強
 *  20 霓虹區越深越冷        28 活體深淵的侵染        31 待太久，教練會來勸你
 *  33、38 越深入越腐化      52 牆上的眼睛           64 在黑暗裡待太久
 *  74 觀眾會突然全部消失    79 那台機器定時敲擊      92 輻射區
 *  93 待得越久，山越可能爆發
 * </pre>
 */
public final class Stages {
    private static final String KEY = "backrooms_stay", INF = "backrooms_infection", DOSE = "backrooms_dose", SICK = "backrooms_sick";

    /** 這一次待在這一層的紀錄；換層就重來。 */
    private static CompoundTag tag(ServerPlayer p) {
        CompoundTag t = p.getPersistentData().getCompound(KEY);
        String lv = path(p);
        if (!t.getString("lv").equals(lv)) {
            int quiet = t.getInt("quiet");      // 多久沒遇到東西：換層不歸零，不然一直往前走的人永遠遇不到
            t = new CompoundTag();
            t.putInt("quiet", quiet);
            t.putString("lv", lv);
            t.putInt("x", p.getBlockX());
            t.putInt("z", p.getBlockZ());
        }
        p.getPersistentData().put(KEY, t);
        return t;
    }

    private static String path(ServerPlayer p) { return p.level().dimension().location().getPath(); }

    /** 在這一層待了幾秒。 */
    public static int secs(ServerPlayer p) { return tag(p).getInt("secs"); }

    /** 測試用。 */
    public static void skip(ServerPlayer p, int s) { p.getPersistentData().remove("backrooms_boss_cd"); CompoundTag t = tag(p); t.putInt("secs", t.getInt("secs") + s); t.putInt("dark", t.getInt("dark") + s); }

    /** 現在這一層有多糟，0–1（幻聽幻視的頻率、實體的數量看這個）。 */
    public static float intensity(ServerPlayer p) { return tag(p).getFloat("bad"); }

    /** 已經多久沒遇到敵對的東西（秒）。 */
    public static int quiet(ServerPlayer p) { return tag(p).getInt("quiet"); }

    public static void met(ServerPlayer p) { tag(p).putInt("quiet", 0); }

    // ---------------- 每一層 ----------------

    static void second(ServerPlayer p) {
        CompoundTag t = tag(p);
        int s = t.getInt("secs") + 1;
        t.putInt("secs", s);
        t.putInt("quiet", t.getInt("quiet") + 1);
        double far = Math.hypot(p.getX() - t.getInt("x"), p.getZ() - t.getInt("z"));
        switch (path(p)) {
            case "level_12" -> {
                BlockPos d = Level12Layout.roomDoor(p.getBlockX(), p.getBlockZ());
                stage(p, t, ModEffects.UNREALITY, Math.hypot(p.getX() - d.getX(), p.getZ() - d.getZ() - 4), 30, 60, 90, 130);
            }
            case "level_13" -> stage(p, t, ModEffects.ATTACHMENT, s, 240, 480, 780, 1200);
            case "level_19" -> stage(p, t, ModEffects.UNREALITY, s, 180, 360, 600, 900);
            case "level_20" -> {
                double deep = dev.backrooms.gen.Layout.FLOOR - p.getY();
                if (deep > 4) { if (p.getTicksFrozen() < 100) p.setTicksFrozen(130); if (t.getInt("said") == 0) { t.putInt("said", 1); say(p, "20"); } }
                if (deep > 10) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
            }
            case "level_28" -> {
                if (p.level().getBlockStates(p.getBoundingBox()).anyMatch(b -> b.is(ModBlocks.more("tar").getBlock()))) add(p, INF, 8);
            }
            case "level_31" -> { if (s == 480 || s == 620 || s == 780 || s > 780 && s % 240 == 0) coach(p, s == 480 ? 0 : s == 620 ? 1 : 2); }
            case "level_33" -> {
                if (p.serverLevel().getChunkSource().getGenerator() instanceof BackroomsChunkGenerator gen)
                    stage(p, t, ModEffects.CORRUPTION, dev.backrooms.gen.Rot.level33(gen.seed(p.serverLevel().getChunkSource().randomState()), p.getBlockX(), p.getBlockZ()) * 100, 25, 45, 65, 85);
            }
            case "level_38" -> stage(p, t, ModEffects.CORRUPTION, far, 250, 550, 950, 1500);
            case "level_52" -> stage(p, t, ModEffects.WATCHED, s, 240, 480, 780, 1200);
            case "level_64" -> {
                boolean dark = p.level().getBrightness(LightLayer.BLOCK, p.blockPosition().above()) < 4 && !dev.backrooms.item.ObjectItem.holdsLight(p);
                int d = Math.max(0, Math.min(400, t.getInt("dark") + (dark ? 1 : -3)));
                t.putInt("dark", d);
                stage(p, t, ModEffects.WATCHED, d, 40, 100, 190, 300);
            }
            case "level_74" -> {
                if (s == 480) { say(p, "74.hush"); p.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(null, null)); }
                Audience.second(p, s < 480);
                stage(p, t, ModEffects.WATCHED, s, 510, 640, 800, 1000);
            }
            case "level_79" -> { if (s % 360 == 0) knock(p); }
            case "level_92" -> {
                if (p.serverLevel().getChunkSource().getGenerator() instanceof BackroomsChunkGenerator gen) {
                    double r = dev.backrooms.gen.Rot.level92(gen.seed(p.serverLevel().getChunkSource().randomState()), p.getBlockX(), p.getBlockZ());
                    if (r > 0) { add(p, DOSE, (float) (0.25 + 1.6 * r)); geiger(p, r); }
                }
            }
            case "level_93" -> eruption(p, t, s);
            default -> t.putFloat("bad", 0);
        }
    }

    /** 依數值決定級數（at 是四級的門檻），掛上狀態效果；每升一級講一句話。 */
    private static void stage(ServerPlayer p, CompoundTag t, Holder<MobEffect> effect, double v, int... at) {
        int n = -1;
        for (int i = 0; i < at.length; i++) if (v >= at[i]) n = i;
        t.putFloat("bad", (float) Math.max(0, Math.min(1, v / at[at.length - 1])));
        put(p, effect, n);
        if (n > t.getInt("said") - 1) {
            t.putInt("said", n + 1);
            say(p, path(p).substring(6) + "." + n);
            if (n >= 1) p.playNotifySound(SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 0.5f, 0.6f);
        }
    }

    private static void put(ServerPlayer p, Holder<MobEffect> effect, int amp) {
        if (amp < 0) return;                   // 效果自己會慢慢退掉
        MobEffectInstance now = p.getEffect(effect);
        if (now != null && now.getAmplifier() > amp) p.removeEffect(effect);
        if (now == null || now.getAmplifier() != amp || now.getDuration() < 300) p.addEffect(new MobEffectInstance(effect, 500, amp, true, false, true));
    }

    private static void say(ServerPlayer p, String key) { p.displayClientMessage(Component.translatable("backrooms.stage." + key).withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC), false); }

    private static void coach(ServerPlayer p, int n) {
        p.sendSystemMessage(Component.literal("<").append(Component.translatable("entity.backrooms.e_9031")).append("> ").append(Component.translatable("backrooms.stage.31." + n)));
        p.playNotifySound(SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.NEUTRAL, 0.4f, 1.2f);
    }

    /** Level 79：每隔約三十分鐘（這裡六分鐘），整層跟著那台機器震一下。 */
    private static void knock(ServerPlayer p) {
        say(p, "79");
        p.playNotifySound(SoundEvents.ANVIL_LAND, SoundSource.AMBIENT, 1f, 0.5f);
        p.playNotifySound(SoundEvents.WARDEN_SONIC_BOOM, SoundSource.AMBIENT, 0.7f, 0.5f);
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 25, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0, false, false));
        Sanity.add(p, -5);
    }

    private static void geiger(ServerPlayer p, double r) {
        int clicks = 1 + (int) (r * 4);
        for (int i = 0; i < clicks; i++) p.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.AMBIENT, 0.12f, 1.7f + p.getRandom().nextFloat() * 0.3f);
        if (p.tickCount % 400 < 20) p.displayClientMessage(Component.translatable("backrooms.stage.92"), true);
    }

    /** Level 93：每秒 1/30000 的機率爆發，每多待一分鐘就翻倍。五十秒後碎片落下，三分鐘後平息。不會破壞地形。 */
    private static void eruption(ServerPlayer p, CompoundTag t, int s) {
        int e = t.getInt("erupt");
        RandomSource r = p.getRandom();
        if (e == 0) {
            if (r.nextDouble() >= Math.pow(2, (s - t.getInt("calm")) / 60.0) / 30000) return;
            t.putInt("erupt", 1);
            say(p, "93.0");
            p.playNotifySound(SoundEvents.GENERIC_EXPLODE.value(), SoundSource.AMBIENT, 1f, 0.5f);
            p.playNotifySound(SoundEvents.WARDEN_SONIC_BOOM, SoundSource.AMBIENT, 1f, 0.5f);
            return;
        }
        t.putInt("erupt", ++e);
        if (e == 50) say(p, "93.1");
        if (e >= 190) { t.putInt("erupt", 0); t.putInt("calm", s); say(p, "93.2"); return; }
        ServerLevel l = p.serverLevel();
        if (t.contains("dx")) {
            BlockPos at = new BlockPos(t.getInt("dx"), t.getInt("dy"), t.getInt("dz"));
            t.remove("dx");
            l.explode(null, Hurt.of(p, "eruption"), null, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 2.2f, false, Level.ExplosionInteraction.NONE);
            l.sendParticles(ParticleTypes.LAVA, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 25, 1, 0.4, 1, 0.1);
        }
        if (e < 50 || r.nextInt(3) == 0) return;
        double a = r.nextDouble() * Math.PI * 2, d = r.nextInt(12);
        BlockPos at = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(p.getX() + Math.cos(a) * d, 0, p.getZ() + Math.sin(a) * d)).below();
        if (at.getY() < p.getY() - 12) return;
        t.putInt("dx", at.getX()); t.putInt("dy", at.getY()); t.putInt("dz", at.getZ());
        for (int i = 0; i < 10; i++) l.sendParticles(ParticleTypes.FLAME, at.getX() + 0.5, at.getY() + 1.5 + i * 1.6, at.getZ() + 0.5, 4, 0.2, 0.3, 0.2, 0);
        l.playSound(null, at, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 1f, 0.5f);
    }

    // ---------------- 狀態效果做什麼（不管在哪裡） ----------------

    private static void add(ServerPlayer p, String key, float v) {
        CompoundTag d = p.getPersistentData();
        d.putFloat(key, Math.max(0, Math.min(100, d.getFloat(key) + v)));
    }

    /** 杏仁水沖淡侵染與輻射。 */
    public static void almond(ServerPlayer p) { add(p, INF, -30); add(p, DOSE, -30); add(p, SICK, -20); p.removeEffect(ModEffects.UNREALITY); }

    /** 死過一次就乾淨了。 */
    static void reset(ServerPlayer p) { for (String k : new String[]{INF, DOSE, SICK, KEY}) p.getPersistentData().remove(k); }

    private static int amp(ServerPlayer p, Holder<MobEffect> e) { var i = p.getEffect(e); return i == null ? -1 : i.getAmplifier(); }

    /** 每秒一次，包括主世界。 */
    static void ail(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        RandomSource r = p.getRandom();
        float inf = d.getFloat(INF);
        if (inf > 0) {                                  // 第一階段會自己好，之後就不會了
            if (inf < 34) add(p, INF, -0.06f);
            if (inf >= 8) put(p, ModEffects.INFECTION, inf >= 70 ? 2 : inf >= 34 ? 1 : 0);
        }
        float dose = d.getFloat(DOSE), sick = d.getFloat(SICK);
        if (dose > 0 || sick > 0) {                     // 症狀比劑量晚來
            d.putFloat(SICK, sick + (dose - sick) * 0.012f);
            add(p, DOSE, -0.05f);
            if (sick >= 12) put(p, ModEffects.RADIATION, sick >= 65 ? 2 : sick >= 35 ? 1 : 0);
        }
        int a;
        if ((a = amp(p, ModEffects.ATTACHMENT)) >= 0) {        // 很舒服，問題就在這裡
            Sanity.add(p, 0.15f);
            if (a >= 2 && r.nextInt(100) == 0) { p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 70, 0, false, false)); say(p, "nap"); }
        }
        if ((a = amp(p, ModEffects.CORRUPTION)) >= 0) {
            Sanity.add(p, -(0.04f + 0.09f * a * a / 2f + 0.06f * a));
            if (r.nextInt(70 / (a + 1)) == 0) Dread.fire(p, Dread.any(r));
            if (a >= 1 && r.nextInt(45) == 0) p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0, false, false));
            if (a >= 2 && r.nextInt(35) == 0) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
            if (a >= 3 && r.nextInt(20) == 0) { p.playNotifySound(SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1f, 0.6f); Hurt.hit(p, "madness", 2); }
        }
        if ((a = amp(p, ModEffects.WATCHED)) >= 0) {
            Sanity.add(p, -0.08f * (a + 1));
            if (r.nextInt(60 / (a + 1)) == 0) Dread.fire(p, r.nextInt(3) == 0 ? Dread.any(r) : Dread.Event.WATCHER);
            if (a >= 3 && r.nextInt(30) == 0) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
        }
        if ((a = amp(p, ModEffects.UNREALITY)) >= 0) {
            Sanity.add(p, -0.1f * (a + 1));
            if (r.nextInt(50 / (a + 1)) == 0) p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140, 0, false, false));
            if (a >= 2 && r.nextInt(40) == 0) p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
        }
        if ((a = amp(p, ModEffects.INFECTION)) >= 0) {
            Sanity.add(p, -0.1f * (a + 1));
            if (r.nextInt(50 / (a + 1)) == 0) forget(p);
            if (a >= 1) p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
            if (a >= 2 && p.tickCount % 100 < 20) Hurt.hit(p, "infection", 1);
        }
        if ((a = amp(p, ModEffects.RADIATION)) >= 0) {
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, true, false));
            if (a >= 1) { p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false)); if (r.nextInt(50) == 0) p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0, false, false)); }
            if (a >= 2 && p.tickCount % 160 < 20) Hurt.hit(p, "radiation", 1);
        }
    }

    /** 侵染的第一個症狀：記不得東西放在哪裡。 */
    private static void forget(ServerPlayer p) {
        int a = p.getRandom().nextInt(9), b = p.getRandom().nextInt(9);
        var inv = p.getInventory();
        if (a == b || inv.getItem(a).isEmpty() && inv.getItem(b).isEmpty()) return;
        var x = inv.getItem(a).copy();
        inv.setItem(a, inv.getItem(b).copy());
        inv.setItem(b, x);
        p.displayClientMessage(Component.translatable("backrooms.stage.forget"), true);
    }

    /**
     * Level 13：手放在門把上，卻不想出去。級數越高越常發生；連續試四次一定走得掉。
     * 回傳 true = 這次沒走成。
     */
    public static boolean holdsBack(ServerPlayer p) {
        int a = amp(p, ModEffects.ATTACHMENT);
        if (a < 1 || !path(p).equals("level_13")) return false;
        CompoundTag t = tag(p);
        int n = t.getInt("tries");
        if (n >= 4 || p.getRandom().nextFloat() > 0.3f * a) { t.putInt("tries", 0); return false; }
        t.putInt("tries", n + 1);
        p.setPortalCooldown(50);
        p.displayClientMessage(Component.translatable("backrooms.stage.13.stay" + p.getRandom().nextInt(4)), true);
        return true;
    }

    // ---------------- Level 74 的觀眾 ----------------

    /** 每個座位上都坐著一個似曾相識的人，看著舞台。只存在客戶端；走到旁邊就不見了。 */
    static final class Audience {
        private static final Map<UUID, Map<BlockPos, Integer>> SEATED = new HashMap<>();

        static void clear(ServerPlayer p) {
            var m = SEATED.remove(p.getUUID());
            if (m != null && !m.isEmpty()) p.connection.send(new ClientboundRemoveEntitiesPacket(m.values().stream().mapToInt(i -> i).toArray()));
        }

        static void second(ServerPlayer p, boolean show) {
            if (!show) { clear(p); return; }
            if (p.tickCount % 40 >= 20) return;
            var m = SEATED.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
            BlockPos c = p.blockPosition();
            m.entrySet().removeIf(e -> {
                double d = e.getKey().distSqr(c);
                if (d > 9 && d < 40 * 40) return false;
                p.connection.send(new ClientboundRemoveEntitiesPacket(e.getValue()));
                return true;
            });
            ServerLevel l = p.serverLevel();
            var type = ModEntities.MOBS.get(9).get();
            for (BlockPos q : BlockPos.betweenClosed(c.offset(-22, -8, -22), c.offset(22, 12, 22))) {
                if (m.size() >= 90) break;
                if (q.distSqr(c) < 20 || m.containsKey(q) || dev.backrooms.gen.G.u(74, q.getX(), q.getZ(), 1) > 0.35 || !(l.getBlockState(q).getBlock() instanceof SeatBlock)) continue;
                BackroomsEntity e = type.create(l);
                if (e == null) return;
                var seat = l.getBlockState(q);
                float yaw = seat.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                        ? seat.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot() : 180;
                e.moveTo(q.getX() + 0.5, q.getY() - 0.6, q.getZ() + 0.5, yaw, 0);
                e.setYHeadRot(yaw);
                e.setYBodyRot(yaw);
                p.connection.send(new ClientboundAddEntityPacket(e, 0, q.immutable()));
                p.connection.send(new ClientboundRotateHeadPacket(e, (byte) net.minecraft.util.Mth.floor(yaw * 256 / 360)));
                m.put(q.immutable(), e.getId());
            }
        }
    }

    static void forgetPlayer(ServerPlayer p) { Audience.SEATED.remove(p.getUUID()); }

    private Stages() {}
}
