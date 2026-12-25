package dev.backrooms;

import dev.backrooms.obj.Obj;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 沒有人是自願進後室的。在現實裡過著普通日子，某個普通的動作（落地、撞到牆、挖開一塊東西、睡醒）之後，地板就不在那裡了。
 * 前 {@link #CALM} 秒什麼都不會發生；之後每個動作的機率慢慢變高，最晚 {@link #LAST} 秒。陰暗、看不到天空的地方時間過得快一倍。
 * 快發生時會有徵兆：遠遠的日光燈嗡鳴、眼前暗一下。
 */
@EventBusSubscriber(modid = BackroomsMod.MODID)
public final class Slip {
    static final int CALM = 300, LAST = 900;
    private static final String SECS = "real_secs", SINK = "backrooms_sink", AIR = "backrooms_air";

    private static boolean ordinary(ServerPlayer p) {
        return p.level().dimension() == Level.OVERWORLD && !p.isCreative() && !p.isSpectator() && p.isAlive() && !p.isOnPortalCooldown();
    }

    /** 做了一個普通的動作。weight：這個動作有多容易出事。 */
    private static void moment(ServerPlayer p, double weight) {
        if (!ordinary(p)) return;
        int s = Obj.pd(p).getInt(SECS);
        if (s < CALM) return;
        if (p.getRandom().nextDouble() < weight * (0.02 + 0.2 * (s - CALM) / (LAST - CALM))) slip(p);
    }

    /** 沉進地板裡，然後不見。 */
    public static void slip(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        if (d.getInt(SINK) > 0) return;
        d.putInt(SINK, 12);
        Obj.pd(p).remove(SECS);
        p.stopRiding();
        p.stopSleeping();
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false));
        p.playNotifySound(ModSounds.LIGHT_BUZZ.get(), SoundSource.AMBIENT, 1f, 0.6f);
        p.teleportTo(p.getX(), p.getY() - 0.9, p.getZ());
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        CompoundTag d = p.getPersistentData();
        int sink = d.getInt(SINK);
        if (sink > 0) {
            d.putInt(SINK, sink - 1);
            if (sink == 1 && p.level().dimension() == Level.OVERWORLD && p.isAlive()) Noclip.randomJump(p);
            return;
        }
        // 離地再落地（跳、下台階、摔下來）
        int air = d.getInt(AIR);
        if (!p.onGround()) d.putInt(AIR, air + 1);
        else if (air > 0) { d.putInt(AIR, 0); if (air > 3 && !p.isInWater()) moment(p, air > 14 ? 1 : 0.4); }
        if (p.tickCount % 20 != 0 || !ordinary(p)) return;
        CompoundTag b = Obj.pd(p);
        boolean wrong = !p.level().canSeeSky(p.blockPosition()) && p.level().getBrightness(LightLayer.BLOCK, p.blockPosition()) < 8;
        int s = b.getInt(SECS) + (wrong ? 2 : 1);
        b.putInt(SECS, s);
        if (s >= LAST && p.onGround()) { slip(p); return; }
        if (s < CALM / 2) return;
        if (p.horizontalCollision) moment(p, 0.6);
        // 徵兆：越接近越常
        if (p.getRandom().nextInt(s < CALM ? 60 : 25) == 0) {
            p.playNotifySound(ModSounds.LIGHT_BUZZ.get(), SoundSource.AMBIENT, s < CALM ? 0.12f : 0.3f, 0.8f + p.getRandom().nextFloat() * 0.3f);
            if (s > CALM && p.getRandom().nextInt(3) == 0) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, false));
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) { if (e.getPlayer() instanceof ServerPlayer p) moment(p, 0.25); }

    @SubscribeEvent
    public static void onWake(PlayerWakeUpEvent e) { if (e.getEntity() instanceof ServerPlayer p) moment(p, 3); }

    /** 測試用：把現實裡過了幾秒設成這個數字。 */
    public static void set(ServerPlayer p, int secs) { Obj.pd(p).putInt(SECS, secs); }

    private Slip() {}
}
