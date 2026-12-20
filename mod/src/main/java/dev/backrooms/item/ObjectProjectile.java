package dev.backrooms.item;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 丟出去的物品（火鹽、壓縮立方、氙彈珠、瓶裝閃電……）。效果由物品的 ObjectDef.Throw 決定。 */
public class ObjectProjectile extends ThrowableItemProjectile {
    public ObjectProjectile(EntityType<? extends ObjectProjectile> type, Level level) { super(type, level); }

    public ObjectProjectile(EntityType<? extends ObjectProjectile> type, LivingEntity owner, Level level) { super(type, owner, level); }

    @Override
    protected Item getDefaultItem() { return Items.SNOWBALL; }

    private ObjectDef.Throw spec() {
        return getItem().getItem() instanceof ObjectItem o ? o.def.thrown() : null;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        var t = spec();
        if (t == null) return;
        float dmg = t.dmg();
        if (t.pixie()) dmg = random.nextInt(3) == 0 ? 6 : 0;
        if (dmg > 0) hit.getEntity().hurt(damageSources().thrown(this, getOwner()), dmg);
        if (t.water()) {
            Vec3 push = getDeltaMovement().normalize().scale(1.2);
            hit.getEntity().push(push.x, 0.3, push.z);
            hit.getEntity().clearFire();
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level().isClientSide) return;
        var t = spec();
        ServerLevel level = (ServerLevel) level();
        Vec3 at = hit.getLocation();
        if (t != null) {
            boolean lightning = t.lightning(), cloud = t.cloud(), flash = t.flash();
            float explode = t.explode();
            if (t.pixie()) {   // 精靈槍：每一發都不一樣
                switch (random.nextInt(5)) {
                    case 0 -> explode = 1.2f;
                    case 1 -> flash = true;
                    case 2 -> cloud = true;
                    case 3 -> level.sendParticles(ParticleTypes.HEART, at.x, at.y + 0.5, at.z, 8, 0.4, 0.4, 0.4, 0);
                    default -> level.sendParticles(ParticleTypes.FIREWORK, at.x, at.y + 0.5, at.z, 30, 0.3, 0.3, 0.3, 0.1);
                }
            }
            if (explode > 0) level.explode(this, at.x, at.y, at.z, explode, t.fire(), Level.ExplosionInteraction.NONE);
            if (lightning) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) { bolt.moveTo(at); bolt.setVisualOnly(false); level.addFreshEntity(bolt); }
                level.sendParticles(ParticleTypes.ITEM_SNOWBALL, at.x, at.y, at.z, 10, 0.2, 0.2, 0.2, 0.1);
            }
            if (cloud) {
                AreaEffectCloud c = new AreaEffectCloud(level, at.x, at.y, at.z);
                c.setRadius(3.5f); c.setDuration(200); c.setRadiusPerTick(-0.01f);
                c.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                c.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
                if (getOwner() instanceof LivingEntity o) c.setOwner(o);
                level.addFreshEntity(c);
            }
            if (flash) {
                level.sendParticles(ParticleTypes.FLASH, at.x, at.y, at.z, 1, 0, 0, 0, 0);
                List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(7));
                for (LivingEntity e : near) {
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2));
                }
                level.playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.PLAYERS, 1f, 1.6f);
            }
            if (t.water()) level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 20, 0.3, 0.2, 0.3, 0.1);
        }
        discard();
    }
}
