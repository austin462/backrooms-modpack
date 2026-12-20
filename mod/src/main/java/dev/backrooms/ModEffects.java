package dev.backrooms;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 物品帶來的狀態效果。 */
public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, BackroomsMod.MODID);

    /** 驅笑劑：笑魘與同類實體不敢靠近（實體會檢查這個效果）。 */
    public static final DeferredHolder<MobEffect, MobEffect> REPELLENT = EFFECTS.register("repellent",
            () -> new Plain(MobEffectCategory.BENEFICIAL, 0xE8F4FF));
    /** 巴別潤唇膏：聽得懂、也說得出任何語言（會說話的實體會用你的語言回答）。 */
    public static final DeferredHolder<MobEffect, MobEffect> BABEL = EFFECTS.register("babel",
            () -> new Plain(MobEffectCategory.BENEFICIAL, 0xD04040));
    /** 知茶等：看得見牆後面的生物。 */
    public static final DeferredHolder<MobEffect, MobEffect> SIGHT = EFFECTS.register("sight",
            () -> new Sight(MobEffectCategory.NEUTRAL, 0x9A6A3A));

    static class Plain extends MobEffect {
        Plain(MobEffectCategory c, int color) { super(c, color); }
    }

    static class Sight extends MobEffect {
        Sight(MobEffectCategory c, int color) { super(c, color); }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return duration % 20 == 0; }

        @Override
        public boolean applyEffectTick(LivingEntity self, int amplifier) {
            glowAround(self, 24);
            return true;
        }
    }

    /** 讓附近的生物發光（透過牆也看得到）。 */
    public static void glowAround(LivingEntity self, double r) {
        if (self.level().isClientSide) return;
        AABB box = self.getBoundingBox().inflate(r);
        for (LivingEntity e : self.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != self))
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
    }

    private ModEffects() {}
}
