package dev.backrooms;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** 後室自己的死法（data/backrooms/damage_type/*.json，死亡訊息在語言檔）。 */
public final class Hurt {
    public static DamageSource of(Entity at, String key) {
        return at.damageSources().source(ResourceKey.create(Registries.DAMAGE_TYPE, BackroomsMod.id(key)));
    }

    public static void hit(LivingEntity e, String key, float amount) { e.hurt(of(e, key), amount); }

    private Hurt() {}
}
