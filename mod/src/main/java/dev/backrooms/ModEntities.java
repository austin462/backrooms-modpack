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

    private ModEntities() {}
}
