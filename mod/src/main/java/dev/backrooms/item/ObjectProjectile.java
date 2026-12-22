package dev.backrooms.item;

import dev.backrooms.ModEntities;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.obj.Obj;
import dev.backrooms.obj.ObjectLife;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 丟出去、射出去的物品。打中之後發生什麼，依物品而定（照 Wiki）。 */
public class ObjectProjectile extends ThrowableItemProjectile {
    private int cloud;   // 瑞撒毒氣：落地後變成會追熱源的氣體

    public ObjectProjectile(EntityType<? extends ObjectProjectile> type, Level level) { super(type, level); }

    public ObjectProjectile(EntityType<? extends ObjectProjectile> type, LivingEntity owner, Level level) { super(type, owner, level); }

    @Override
    protected Item getDefaultItem() { return Items.SNOWBALL; }

    private String id() { return getItem().getItem() instanceof ObjectItem o ? o.def.id() : ""; }

    @Override
    protected double getDefaultGravity() { return switch (id()) { case "shotgun", "object_23", "object_80", "tarot_gun", "candy_gun" -> 0.005; default -> 0.03; }; }

    @Override
    public void tick() {
        if (cloud > 0 && !level().isClientSide) { gas((ServerLevel) level()); return; }
        super.tick();
        if (level() instanceof ServerLevel l && !isRemoved()) {
            if (id().equals("object_80")) l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0);
            if (id().equals("object_19")) l.sendParticles(ParticleTypes.SPLASH, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0);
            if (id().equals("object_15") && isInWater()) boil(l, blockPosition());   // 火鹽丟進水裡：發熱、煮沸
            if (tickCount > 200) discard();
        }
    }

    private void hurtBy(LivingEntity e, float dmg) { e.invulnerableTime = 0; e.hurt(damageSources().thrown(this, getOwner()), dmg); }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (level().isClientSide || !(hit.getEntity() instanceof LivingEntity e)) return;
        ServerPlayer owner = getOwner() instanceof ServerPlayer p ? p : null;
        switch (id()) {
            case "candy_gun" -> hurtBy(e, 1);
            case "tarot_gun" -> hurtBy(e, 16);
            case "object_15" -> { hurtBy(e, 3); e.igniteForSeconds(6); }
            case "object_23" -> { hurtBy(e, Obj.isEntity(e, 5) ? 9 : 3.5f); if (Obj.isEntity(e, 5)) level().explode(this, e.getX(), e.getY() + 0.7, e.getZ(), 0.5f, Level.ExplosionInteraction.NONE); }   // 穿透後在體內起爆
            case "object_80" -> {   // 對方有多痛，你就感覺到幾分
                float d = Obj.tag(getItem()).getFloat("dmg");
                hurtBy(e, d);
                if (owner != null) { owner.hurt(damageSources().magic(), d / 8); if (random.nextInt(4) == 0) Obj.say(owner, "retributor.pain"); }
            }
            case "object_44" -> { e.heal(40); Obj.fx(e, MobEffects.DAMAGE_BOOST, 300, 2); Obj.fx(e, MobEffects.MOVEMENT_SPEED, 300, 1); }
            case "object_48" -> Obj.fx(e, MobEffects.WITHER, 30, 3);
            case "object_100" -> { if (Obj.hostile(e)) e.hurt(damageSources().magic(), 60); }
            case "object_19" -> squirt(e, Obj.tag(getItem()).getString("liquid"), owner);
            default -> { }
        }
    }

    private void squirt(LivingEntity e, String liquid, ServerPlayer owner) {
        switch (liquid) {
            case "almond" -> { if (e instanceof BackroomsEntity b && b.def().hostile()) hurtBy(e, b.def().hp() <= 40 ? 6 : 2); }   // 傷得了較弱的實體
            case "cashew" -> { e.heal(10); Obj.fx(e, MobEffects.DAMAGE_BOOST, 60, 1); }
            case "repellent" -> { if (Obj.isEntity(e, 3)) dissolve(e); }
            case "fire_oil" -> { e.igniteForSeconds(8); hurtBy(e, 2); }
            case "pain" -> { hurtBy(e, 5); Obj.fx(e, MobEffects.WITHER, 8, 1); }
            default -> { if (liquid.equals("water")) e.clearFire(); }
        }
    }

    /** 直接接觸到驅笑劑的笑魘會永遠消失。 */
    private void dissolve(LivingEntity e) {
        ((ServerLevel) level()).sendParticles(ParticleTypes.SMOKE, e.getX(), e.getY() + 1, e.getZ(), 40, 0.3, 0.6, 0.3, 0.02);
        level().playSound(null, e.blockPosition(), SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.HOSTILE, 1, 0.6f);
        e.discard();
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel l)) return;
        Vec3 at = hit.getLocation();
        RandomSource r = random;
        String id = id();
        if (java.util.Set.of("object_42", "object_4", "object_99").contains(id) && ObjectLife.calmed(l, at)) { drop(at); discard(); return; }
        switch (id) {
            case "object_15" -> {   // 火鹽：碎裂燃燒，不會破壞結構
                l.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.1, at.z, 40, 0.6, 0.3, 0.6, 0.04);
                Obj.sound(l, at, SoundEvents.GLASS_BREAK, 0.8f, 1.6f);
                Obj.sound(l, at, SoundEvents.FIRECHARGE_USE, 0.8f, 1f);
                for (LivingEntity e : Obj.near(l, at, 2.2, e -> true)) { e.igniteForSeconds(4); e.hurt(damageSources().inFire(), 3); }
                fire(l, at, 1);
                boil(l, BlockPos.containing(at));
            }
            case "fire_oil" -> { l.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.1, at.z, 80, 1.6, 0.3, 1.6, 0.03); for (LivingEntity e : Obj.near(l, at, 3.5, e -> true)) e.igniteForSeconds(8); fire(l, at, 2); }
            case "great_salt" -> l.explode(this, at.x, at.y, at.z, 4, true, Level.ExplosionInteraction.NONE);
            case "object_20" -> {   // 噴成氣體
                cloud = 400;
                setDeltaMovement(Vec3.ZERO);
                setNoGravity(true);
                setPos(at.x, at.y + 0.6, at.z);
                setInvisible(true);
                Obj.sound(l, at, SoundEvents.FIRE_EXTINGUISH, 1, 0.7f);
                return;
            }
            case "object_42" -> lightning(l, at, Obj.variant(getItem()));
            case "object_49" -> cube(l, at);
            case "object_69" -> {   // 氙彈珠：裡面是一隻微光嚮導
                Obj.sound(l, at, SoundEvents.GLASS_BREAK, 0.8f, 1.8f);
                var e = ModEntities.MOBS.get(35).get().create(l);
                if (e != null) { e.moveTo(at.x, at.y + 1, at.z); e.guideFor(getOwner() instanceof ServerPlayer p ? p : null); l.addFreshEntity(e); }
            }
            case "object_71" -> { l.explode(this, at.x, at.y, at.z, 6, false, Level.ExplosionInteraction.NONE); l.sendParticles(ParticleTypes.FIREWORK, at.x, at.y + 0.5, at.z, 120, 1, 1, 1, 0.3); }
            case "object_3" -> { }
            case "object_44" -> { for (LivingEntity e : Obj.near(l, at, 32, Obj::hostile)) if (e instanceof BackroomsEntity b) b.getNavigation().moveTo(at.x, at.y, at.z, 1.2); splash(l, at); }   // 誘餌
            case "object_48" -> { for (LivingEntity e : Obj.near(l, at, 2.5, e -> e != getOwner())) Obj.fx(e, MobEffects.WITHER, 20, 2); splash(l, at); }
            case "object_17" -> { for (LivingEntity e : Obj.near(l, at, 30, e -> e instanceof BackroomsEntity)) ((BackroomsEntity) e).scare(at, 30 * 20); splash(l, at); }
            case "object_100" -> { for (LivingEntity e : Obj.near(l, at, 2.5, Obj::hostile)) e.hurt(damageSources().magic(), 40); splash(l, at); }
            default -> { }
        }
        discard();
    }

    private void drop(Vec3 at) { var i = new net.minecraft.world.entity.item.ItemEntity(level(), at.x, at.y + 0.2, at.z, getItem().copy()); level().addFreshEntity(i); }

    private void splash(ServerLevel l, Vec3 at) { l.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.1, at.z, 30, 0.6, 0.2, 0.6, 0.1); Obj.sound(l, at, SoundEvents.SPLASH_POTION_BREAK, 0.8f, 1); }

    private static void fire(ServerLevel l, Vec3 at, int r) {
        BlockPos c = BlockPos.containing(at);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -1, -r), c.offset(r, 1, r)))
            if (l.random.nextInt(2) == 0 && l.getBlockState(p).isAir() && l.getBlockState(p.below()).isSolid()) l.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState());
    }

    /** 火鹽碰到水：把附近掉在水裡的杏仁水煮沸消毒。 */
    private void boil(ServerLevel l, BlockPos at) {
        if (!l.getFluidState(at).is(FluidTags.WATER) && !l.getFluidState(at.below()).is(FluidTags.WATER)) return;
        l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 20, 0.6, 0.3, 0.6, 0.02);
        Obj.sound(l, Vec3.atCenterOf(at), SoundEvents.LAVA_EXTINGUISH, 0.8f, 1.2f);
        for (var i : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(3)))
            if (Obj.is(i.getItem(), "almond_water")) i.setItem(Obj.stack("boiled_almond", i.getItem().getCount()));
        for (LivingEntity e : Obj.near(l, Vec3.atCenterOf(at), 2.5, e -> e.isInWater())) e.hurt(damageSources().hotFloor(), 4);
        discard();
    }

    /** 藍：致命；人造：走金屬；黑：十倍，先找生物。 */
    private void lightning(ServerLevel l, Vec3 at, int v) {
        LivingEntity near = Obj.near(l, at, v == 2 ? 16 : 6, e -> e != getOwner() || v == 2).stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(at))).orElse(null);
        BlockPos metal = Obj.nearestBlock(l, BlockPos.containing(at), 0, s -> s.is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD) || s.is(net.minecraft.world.level.block.Blocks.IRON_BLOCK) || s.is(net.minecraft.world.level.block.Blocks.IRON_BARS));
        Vec3 to = v == 1 && metal != null ? Vec3.atCenterOf(metal) : near != null ? near.position() : at;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(l);
        if (bolt != null) { bolt.moveTo(to); bolt.setVisualOnly(v != 0); l.addFreshEntity(bolt); }
        for (LivingEntity e : Obj.near(l, to, 3, e -> true)) e.hurt(damageSources().lightningBolt(), v == 0 ? 30 : v == 1 ? 8 : 300);
        Obj.sound(l, at, SoundEvents.GLASS_BREAK, 1, 1.4f);
    }

    /** 壓縮立方：四米見方內的東西被壓成一個方塊再摺回去。對沒有實體的笑魘和太大的東西無效。 */
    private void cube(ServerLevel l, Vec3 at) {
        boolean full = false;
        for (LivingEntity e : Obj.near(l, at, 2.8, e -> true)) {
            if (Obj.isEntity(e, 3) || e.getBbHeight() > 4 || e.getBbWidth() > 4) continue;
            e.hurt(damageSources().inWall(), 1000);
            full = true;
        }
        for (var i : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(2))) { i.discard(); full = true; }
        for (double a = -2; a <= 2; a += 0.5) for (double b = -2; b <= 2; b += 4) {
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x + a, at.y + 2 + b, at.z + 2, 1, 0, 0, 0, 0); l.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x + a, at.y + 2 + b, at.z - 2, 1, 0, 0, 0, 0);
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x + 2, at.y + 2 + b, at.z + a, 1, 0, 0, 0, 0); l.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x - 2, at.y + 2 + b, at.z + a, 1, 0, 0, 0, 0);
        }
        Obj.sound(l, at, SoundEvents.PISTON_EXTEND, 1.5f, 0.5f);
        Obj.sound(l, at, SoundEvents.ANVIL_LAND, 0.7f, 0.6f);
        boolean f = full;
        ItemStack back = getItem().copy();
        Obj.edit(back, t -> { t.remove("armed"); if (f) t.putBoolean("full", true); });
        var i = new net.minecraft.world.entity.item.ItemEntity(l, at.x, at.y + 0.3, at.z, back);
        i.setDeltaMovement(0, 0.1, 0);
        l.addFreshEntity(i);
    }

    /** 感熱的氣體：朝最近的活物飄過去。 */
    private void gas(ServerLevel l) {
        if (--cloud <= 0) { discard(); return; }
        LivingEntity t = Obj.near(l, position(), 14, e -> !e.isSpectator()).stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(this))).orElse(null);
        if (t != null) { Vec3 d = t.position().add(0, 0.8, 0).subtract(position()); if (d.length() > 0.3) { Vec3 to = position().add(d.normalize().scale(0.11)); if (!l.getBlockState(BlockPos.containing(to)).isSolid()) setPos(to); } }
        l.sendParticles(ParticleTypes.SNEEZE, getX(), getY(), getZ(), 12, 1, 0.6, 1, 0.005);
        if (cloud % 10 == 0) for (LivingEntity e : Obj.near(l, position(), 2.2, e -> true)) { Obj.fx(e, MobEffects.WITHER, 10, 3); Obj.fx(e, MobEffects.CONFUSION, 10, 0); e.hurt(damageSources().magic(), 2); }
    }
}
