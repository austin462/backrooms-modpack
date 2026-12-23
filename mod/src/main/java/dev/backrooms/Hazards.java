package dev.backrooms;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** 層級本身的危害（每秒檢查一次）。 */
final class Hazards {
    /** 戰壕口的高度：腳到這裡（或人在兩條戰壕之間）、頭頂又看得到天空，就等於離開了戰壕。 */
    private static final int PARAPET = 38;

    static void second(ServerPlayer p) {
        if (p.isCreative() || p.isSpectator()) return;
        BlockPos at = p.blockPosition();
        switch (p.level().dimension().location().getPath()) {
            case "level_49" -> {      // Wiki：試圖離開戰壕的人都瞬間死亡，防護裝備毫無效果
                var data = p.getPersistentData();
                if (p.getY() < PARAPET && dev.backrooms.gen.Trenches.inside(at.getX(), at.getZ()) || !p.level().canSeeSky(at.above())) { data.putInt("backrooms_sniper", 0); return; }
                int n = data.getInt("backrooms_sniper") + 1;
                data.putInt("backrooms_sniper", n);
                p.level().playSound(null, at, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.5f, 2f);
                if (n == 1) p.displayClientMessage(Component.translatable("backrooms.hazard.trench"), true);
                if (n >= 3) { data.putInt("backrooms_sniper", 0); p.hurt(p.damageSources().genericKill(), Float.MAX_VALUE); }
            }
            case "level_46" -> {      // 白天酷熱、夜晚酷寒；綠洲（水邊）與室內不受影響
                if (p.tickCount % 200 >= 20 || !p.level().canSeeSky(at.above()) || p.isInWater()) return;
                boolean day = p.level().getDayTime() % 24000 < 12500;
                p.addEffect(new MobEffectInstance(day ? MobEffects.HUNGER : MobEffects.MOVEMENT_SLOWDOWN, 120, 0, true, false));
            }
            default -> { }
        }
    }

    private Hazards() {}
}
