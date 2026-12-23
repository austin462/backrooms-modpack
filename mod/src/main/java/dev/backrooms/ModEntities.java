package dev.backrooms;

import dev.backrooms.item.ObjectProjectile;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, BackroomsMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ObjectProjectile>> OBJECT_PROJECTILE = ENTITIES.register("object_projectile",
            () -> EntityType.Builder.<ObjectProjectile>of(ObjectProjectile::new, MobCategory.MISC).sized(0.25f, 0.25f)
                    .clientTrackingRange(4).updateInterval(10).build("object_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<dev.backrooms.entity.CompanionEntity>> COMPANION = ENTITIES.register("companion",
            () -> EntityType.Builder.<dev.backrooms.entity.CompanionEntity>of(dev.backrooms.entity.CompanionEntity::new, MobCategory.MISC).sized(0.5f, 0.6f)
                    .clientTrackingRange(10).build("companion"));

    /** 後室 Wiki 的實體：Entity N → backrooms:e_N（設定見 EntityDef） */
    public static final java.util.Map<Integer, DeferredHolder<EntityType<?>, EntityType<dev.backrooms.entity.BackroomsEntity>>> MOBS =
            new java.util.LinkedHashMap<>();

    static {
        for (dev.backrooms.entity.EntityDef d : dev.backrooms.entity.EntityDef.ALL) {
            String id = "e_" + d.n();
            MOBS.put(d.n(), ENTITIES.register(id, () -> EntityType.Builder.<dev.backrooms.entity.BackroomsEntity>of(
                    dev.backrooms.entity.Bosses.IDS.contains(d.n()) ? dev.backrooms.entity.BossEntity::new : dev.backrooms.entity.BackroomsEntity::new, MobCategory.MONSTER).sized(d.w(), d.h())
                    .eyeHeight(d.h() * 0.85f).clientTrackingRange(10).build(id)));
        }
    }

    public static void attributes(net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) {
        event.put(COMPANION.get(), dev.backrooms.entity.CompanionEntity.attributes().build());
        for (dev.backrooms.entity.EntityDef d : dev.backrooms.entity.EntityDef.ALL) {
            event.put(MOBS.get(d.n()).get(), net.minecraft.world.entity.monster.Monster.createMonsterAttributes()
                    .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, d.hp())
                    .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, Math.max(1, d.dmg() * 0.75))
                    .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, d.spd())
                    .add(net.minecraft.world.entity.ai.attributes.Attributes.FLYING_SPEED, d.spd() * 1.6)
                    .add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, dev.backrooms.entity.Bosses.IDS.contains(d.n()) ? 64 : 32)
                    .add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, d.still() ? 1 : 0)
                    .add(net.minecraft.world.entity.ai.attributes.Attributes.SCALE, 1)
                    .build());
        }
    }

    private ModEntities() {}
}
