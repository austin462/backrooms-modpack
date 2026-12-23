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

    private static final net.minecraft.resources.ResourceLocation WEAK = BackroomsMod.id("weak_gravity");

    /** 正站在 Level 16 變成冰河期的地方？ */
    static boolean iceAge(ServerPlayer p) {
        return p.level().dimension().location().getPath().equals("level_16") && p.serverLevel().getChunkSource().getGenerator() instanceof dev.backrooms.gen.BackroomsChunkGenerator gen
                && dev.backrooms.gen.Level16Layout.ice(gen.seed(p.serverLevel().getChunkSource().randomState()), p.getBlockX(), p.getBlockZ());
    }

    /** Level 16 的雨林重力很弱；變成冰河期的地方就恢復正常。 */
    private static void gravity(ServerPlayer p) {
        boolean weak = p.level().dimension().location().getPath().equals("level_16") && !iceAge(p);
        var g = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
        var fall = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE);
        if (g == null || fall == null || weak == g.hasModifier(WEAK)) return;
        if (weak) {
            g.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(WEAK, -0.7, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            fall.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(WEAK, 9, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        } else { g.removeModifier(WEAK); fall.removeModifier(WEAK); }
    }

    static void second(ServerPlayer p) {
        gravity(p);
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
