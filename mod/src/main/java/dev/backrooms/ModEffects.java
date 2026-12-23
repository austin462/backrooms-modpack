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
    /** 巴別潤唇膏：和說任何語言的人都能溝通（對實體無效）。 */
    public static final DeferredHolder<MobEffect, MobEffect> BABEL = EFFECTS.register("babel",
            () -> new Plain(MobEffectCategory.BENEFICIAL, 0xD04040));
    /** 知茶等：看得見牆後面的生物。 */
    public static final DeferredHolder<MobEffect, MobEffect> SIGHT = EFFECTS.register("sight",
            () -> new Sight(MobEffectCategory.NEUTRAL, 0x9A6A3A));

    /** 銀舌頭：說服力上升，攤販會算便宜一點。 */
    public static final DeferredHolder<MobEffect, MobEffect> PERSUASION = EFFECTS.register("persuasion", () -> new Plain(MobEffectCategory.BENEFICIAL, 0xD0D8E0));
    /** 咀嚼子彈：失去觸覺，不會痛，也不知道自己受傷了。 */
    public static final DeferredHolder<MobEffect, MobEffect> NUMB = EFFECTS.register("numb", () -> new Plain(MobEffectCategory.NEUTRAL, 0x808080));
    /** 危害廢料：唾液變成強酸。 */
    public static final DeferredHolder<MobEffect, MobEffect> ACID = EFFECTS.register("acid", () -> new Plain(MobEffectCategory.NEUTRAL, 0x9AD030));
    /** 頭腦清醒：理智慢慢回升，不受催眠與暈眩影響。 */
    public static final DeferredHolder<MobEffect, MobEffect> CLARITY = EFFECTS.register("clarity", () -> new Plain(MobEffectCategory.BENEFICIAL, 0xBFE8FF));
    /** 奧塔瓦靜謐燈：五米內沒有任何聲音。 */
    public static final DeferredHolder<MobEffect, MobEffect> HUSH = EFFECTS.register("hush", () -> new Plain(MobEffectCategory.BENEFICIAL, 0x7060A0));

    // 待得越久、走得越遠越糟（見 Stages.java）
    /** 依戀：很舒服，不想走。 */
    public static final DeferredHolder<MobEffect, MobEffect> ATTACHMENT = EFFECTS.register("attachment", () -> new Plain(MobEffectCategory.NEUTRAL, 0xE8B070));
    /** 腐化：這個地方開始進到你腦子裡。 */
    public static final DeferredHolder<MobEffect, MobEffect> CORRUPTION = EFFECTS.register("corruption", () -> new Plain(MobEffectCategory.HARMFUL, 0x4A6A30));
    /** 被注視。 */
    public static final DeferredHolder<MobEffect, MobEffect> WATCHED = EFFECTS.register("watched", () -> new Plain(MobEffectCategory.HARMFUL, 0xB03030));
    /** 失真：分不清楚哪個是真的。 */
    public static final DeferredHolder<MobEffect, MobEffect> UNREALITY = EFFECTS.register("unreality", () -> new Plain(MobEffectCategory.HARMFUL, 0xC0C8E0));
    /** 活體深淵的侵染。 */
    public static final DeferredHolder<MobEffect, MobEffect> INFECTION = EFFECTS.register("infection", () -> new Plain(MobEffectCategory.HARMFUL, 0x18141C));
    /** 輻射病。 */
    public static final DeferredHolder<MobEffect, MobEffect> RADIATION = EFFECTS.register("radiation", () -> new Plain(MobEffectCategory.HARMFUL, 0x9AE040));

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
