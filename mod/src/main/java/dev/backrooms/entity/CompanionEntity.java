package dev.backrooms.entity;

import dev.backrooms.ModEntities;
import dev.backrooms.ModBlocks;
import dev.backrooms.obj.Obj;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 跟著主人走的東西：小檯燈（Object 8）與機械寵物（Object 33）。外觀就是那件物品本身。
 * 空手右鍵：機械寵物打開腹部的儲物格；蹲著右鍵：收回手上。
 */
public class CompanionEntity extends PathfinderMob {
    /** 順序 = 機械寵物的款式編號 */
    public static final String[] PETS = {"bird", "cat", "dog", "gecko", "hamster", "rabbit"};
    private static final int BATTERY = 3 * Obj.DAY / 20;   // 每三天要充一次電（秒）
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> PLAIN = SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID owner;
    private String kind = "lamp";
    private SimpleContainer belly = new SimpleContainer(9);

    public CompanionEntity(EntityType<? extends CompanionEntity> t, Level l) { super(t, l); setPersistenceRequired(); }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1.1);
    }

    /** 從手上放出來。 */
    public static void release(ServerPlayer p, ItemStack s, String kind) {
        CompanionEntity e = ModEntities.COMPANION.get().create(p.level());
        if (e == null) return;
        e.owner = p.getUUID();
        e.kind = kind;
        ItemStack one = s.copyWithCount(1);
        CompoundTag t = Obj.tag(one);
        var list = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(t.getCompound("belly"), list, p.registryAccess());
        for (int i = 0; i < 9; i++) e.belly.setItem(i, list.get(i));
        e.entityData.set(ITEM, one);
        e.moveTo(p.getX() + p.getLookAngle().x, p.getY() + 0.1, p.getZ() + p.getLookAngle().z, p.getYRot(), 0);
        p.level().addFreshEntity(e);
        if (!p.getAbilities().instabuild) s.shrink(1);
        Obj.sound(p, kind.equals("lamp") ? SoundEvents.LEVER_CLICK : SoundEvents.BEACON_ACTIVATE, 0.6f, 1.8f);
        Obj.bar(p, kind.equals("lamp") ? "lamp.follow" : "pet.follow." + kind);
    }

    public ItemStack shown() { return entityData.get(ITEM); }
    /** 小檯燈察覺到實體時，假裝自己只是一盞普通的檯燈。 */
    public boolean playingDead() { return entityData.get(PLAIN); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ITEM, ItemStack.EMPTY); b.define(PLAIN, false); }

    @Override
    protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        ServerLevel l = (ServerLevel) level();
        ServerPlayer p = owner == null ? null : (ServerPlayer) l.getPlayerByUUID(owner);
        boolean lamp = kind.equals("lamp");
        boolean flat = !lamp && Obj.tag(shown()).getInt("power") >= BATTERY;
        if (kind.equals("vacuum")) { vacuum(l); return; }
        if (lamp && !playingDead() && tickCount % 2 == 0) for (int y = 0; y < 2; y++) ModBlocks.FLASHLIGHT_BEAM.get().light(l, blockPosition().above(y), 14);
        if (p == null || flat) { getNavigation().stop(); return; }
        if (tickCount % 10 == 0) {
            double d = distanceTo(p);
            if (lamp && playingDead()) getNavigation().stop();
            else if (d > 24) teleportTo(p.getX(), p.getY(), p.getZ());
            else if (d > 3.5) getNavigation().moveTo(p, 1.25);
            else getNavigation().stop();
        }
        if (tickCount % 20 != 0) return;
        if (!lamp) { ItemStack s = shown().copy(); Obj.edit(s, t -> t.putInt("power", t.getInt("power") + 1)); entityData.set(ITEM, s); if (Obj.tag(s).getInt("power") == BATTERY) Obj.say(p, "pet.flat"); }
        var foes = Obj.near(l, position(), kind.equals("dog") ? 64 : kind.equals("bird") ? 40 : 16, e -> e != this && Obj.hostile(e));
        if (lamp) { entityData.set(PLAIN, !foes.isEmpty() && foes.stream().anyMatch(e -> e.distanceTo(this) < 12)); return; }
        long now = Obj.now(l);
        switch (kind) {
            case "bird" -> {   // 偵查：在高處看見遠處的實體，標出來
                for (LivingEntity e : foes) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
                if (!foes.isEmpty() && now % 300 < 20) Obj.bar(p, "pet.bird", foes.size());
            }
            case "cat" -> {   // 夜視；跑去分散實體的注意力
                Obj.fx(p, MobEffects.NIGHT_VISION, 12, 0);
                for (LivingEntity e : foes) if (e instanceof BackroomsEntity b && b.getTarget() == p && random.nextInt(4) == 0) { b.setTarget(this); playSound(SoundEvents.CAT_HISS, 1, 1.4f); }
            }
            case "dog" -> {   // 聞得出一英里內的實體與物資
                if (now % 200 >= 20) break;
                if (!foes.isEmpty()) { LivingEntity e = foes.stream().min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(this))).get(); Obj.bar(p, "pet.dog.foe", Obj.arrow(p, e.blockPosition())); playSound(SoundEvents.WOLF_GROWL, 0.6f, 1.6f); }
                else { BlockPos c = Obj.nearestBlock(l, blockPosition(), 5, s -> s.is(net.minecraft.world.level.block.Blocks.CHEST) || s.is(ModBlocks.LOOSE_ITEM.get())); if (c != null) Obj.bar(p, "pet.dog.item", Obj.arrow(p, c)); }
            }
            case "gecko" -> { if (p.horizontalCollision && p.isShiftKeyDown()) Obj.fx(p, MobEffects.LEVITATION, 1, 1); }   // 爬牆
            case "hamster" -> { if (now % 100 < 20) Obj.sanity(p, 1.2f); }
            default -> { if (now % 100 < 20) Obj.fx(p, MobEffects.JUMP, 8, 1); }
        }
    }

    // ---------- Object 83 移動式真空吸塵器 ----------
    private int fleeing;

    /** 自己在走廊上亂跑，看到地上掉的東西就過去吸走。 */
    private void vacuum(ServerLevel l) {
        if (shown().isEmpty()) entityData.set(ITEM, Obj.stack("dust_bin", 1));
        if (fleeing > 0) fleeing--;
        if (tickCount % 10 != 0) return;
        if (fleeing == 0) for (var i : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, getBoundingBox().inflate(12, 3, 12))) {
            if (i.hasPickUpDelay() || Obj.is(i.getItem(), "dust_bin")) continue;
            if (distanceTo(i) < 1.3) { ItemStack left = belly.addItem(i.getItem()); playSound(SoundEvents.ITEM_PICKUP, 0.6f, 0.5f); if (left.isEmpty()) i.discard(); else i.setItem(left); }
            else getNavigation().moveTo(i, 1.1);
            return;
        }
        if (getNavigation().isDone() && random.nextInt(4) == 0) {
            var to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPos(this, 14, 3);
            if (to != null) getNavigation().moveTo(to.x, to.y, to.z, fleeing > 0 ? 1.8 : 0.8);
        }
        if (random.nextInt(8) == 0) playSound(SoundEvents.BEEHIVE_WORK, 0.35f, 0.7f);
    }

    private void vacuumHurt(LivingEntity by) {
        fleeing = 200;
        var to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(this, 14, 4, by.position());
        if (to != null) { getNavigation().moveTo(to.x, to.y, to.z, 1.9); return; }
        Obj.fx(by, MobEffects.BLINDNESS, 3, 0);   // 逃不掉：把垃圾噴過去
        by.hurt(damageSources().mobAttack(this), 2);
        if (by instanceof ServerPlayer p) Obj.bar(p, "vacuum.spit");
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (!(p instanceof ServerPlayer sp) || hand != InteractionHand.MAIN_HAND) return InteractionResult.sidedSuccess(level().isClientSide);
        if (!p.getUUID().equals(owner)) return InteractionResult.PASS;
        ItemStack held = p.getItemInHand(hand);
        if (Obj.is(held, "battery") && !kind.equals("lamp")) {
            held.shrink(1);
            ItemStack s = shown().copy(); Obj.edit(s, t -> t.putInt("power", 0)); entityData.set(ITEM, s);
            Obj.bar(p, "charged");
        } else if (p.isShiftKeyDown() || kind.equals("lamp")) { Obj.give(p, pack()); discard(); }
        else sp.openMenu(new SimpleMenuProvider((id, inv, x) -> new ChestMenu(MenuType.GENERIC_9x1, id, inv, belly, 1), getDisplayName()));
        return InteractionResult.CONSUME;
    }

    private ItemStack pack() {
        ItemStack s = shown().copy();
        CompoundTag t = new CompoundTag();
        ContainerHelper.saveAllItems(t, belly.getItems(), registryAccess());
        if (!belly.isEmpty()) Obj.edit(s, x -> x.put("belly", t)); else Obj.edit(s, x -> x.remove("belly"));
        return s;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide && kind.equals("lamp") && src.getEntity() instanceof LivingEntity e && !e.getUUID().equals(owner)) {   // 被攻擊會致盲對方
            Obj.fx(e, MobEffects.BLINDNESS, 8, 0);
            if (e instanceof BackroomsEntity b) b.stutter(5 * 20);
            ((ServerLevel) level()).sendParticles(net.minecraft.core.particles.ParticleTypes.FLASH, getX(), getY() + 0.6, getZ(), 1, 0, 0, 0, 0);
        }
        if (!level().isClientSide && kind.equals("vacuum") && src.getEntity() instanceof LivingEntity e) vacuumHurt(e);
        return super.hurt(src, amount);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource src, boolean recent) { if (kind.equals("vacuum")) spawnAtLocation(Obj.stack("dust_bin", 1)); for (ItemStack s : belly.getItems()) if (!s.isEmpty()) spawnAtLocation(s); }

    @Override
    public net.minecraft.network.chat.Component getName() { if (Obj.is(shown(), "dust_bin")) return net.minecraft.network.chat.Component.translatable("backrooms.o.vacuum"); return shown().isEmpty() ? super.getName() : shown().getHoverName(); }

    @Override
    public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (owner != null) t.putUUID("owner", owner);
        t.putString("kind", kind);
        if (kind.equals("vacuum")) t.put("bin", belly.createTag(registryAccess()));
        if (!shown().isEmpty()) t.put("item", pack().save(registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.hasUUID("owner")) owner = t.getUUID("owner");
        kind = t.getString("kind");
        ItemStack s = ItemStack.parseOptional(registryAccess(), t.getCompound("item"));
        entityData.set(ITEM, s);
        var list = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(Obj.tag(s).getCompound("belly"), list, registryAccess());
        for (int i = 0; i < 9; i++) belly.setItem(i, list.get(i));
        if (t.contains("bin")) belly.fromTag(t.getList("bin", net.minecraft.nbt.Tag.TAG_COMPOUND), registryAccess());
    }
}
