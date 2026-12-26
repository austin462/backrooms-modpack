package dev.backrooms.entity;

import dev.backrooms.ModEffects;
import dev.backrooms.Noclip;
import dev.backrooms.Sanity;
import dev.backrooms.item.ObjectItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 所有後室實體共用的生物。外觀、數值、行為都看 EntityDef（tools/entities_def.py）。
 * 敵對的才會在和平難度消失；友善、中立的也屬於這個類別，只是不會主動找人。
 */
public class BackroomsEntity extends Monster {
    private int fuse;
    private int talkCooldown;
    // 被物品影響：害怕（遠離某一點）、溫順（不攻擊）、時停時續
    private Vec3 fear;
    private int fearTicks, calmTicks, lagTicks;
    private boolean frozenFully;
    private ServerPlayer guided;

    // 習性（Traits）用的狀態
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> LOOK =
            net.minecraft.network.syncher.SynchedEntityData.defineId(BackroomsEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    /** 會存檔的記憶：朋友、吃飽到什麼時候、偷來的東西… */
    public net.minecraft.nbt.CompoundTag mem = new net.minecraft.nbt.CompoundTag();
    int busy, waited, dash, up, heardTicks;
    Vec3 heard;
    java.util.UUID heardWho, leadWho;
    BlockPos leadTo;
    LivingEntity had;

    /** 現在看起來是什麼："" 自己｜under 在地底下｜p:編號 披著人皮｜i:物品 裝成一樣東西 */
    public String getLook() { return entityData.get(LOOK); }
    public void setLook(String s) { entityData.set(LOOK, s); }
    public boolean has(String trait) { return def().tr().containsKey(trait); }
    double num(String trait, double d) { return Traits.num(def().tr().getOrDefault(trait, ""), d); }
    boolean isFriend(Player p) { return mem.hasUUID("friend") && mem.getUUID("friend").equals(p.getUUID()); }
    boolean isCalm() { return calmTicks > 0; }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(LOOK, ""); }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.put("Mem", mem);
        t.putString("Look", getLook());
        if (calmTicks > 0) t.putInt("Calm", calmTicks);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag t) {
        super.readAdditionalSaveData(t);
        mem = t.getCompound("Mem");
        setLook(t.getString("Look"));
        calmTicks = t.getInt("Calm");
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor l, net.minecraft.world.DifficultyInstance d,
                                                                   net.minecraft.world.entity.MobSpawnType why, net.minecraft.world.entity.SpawnGroupData g) {
        Traits.born(this);
        return super.finalizeSpawn(l, d, why, g);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || this instanceof BossEntity) return super.hurt(src, amount);
        float a = Traits.hurt(this, src, amount);
        return a >= 0 && super.hurt(src, a);
    }

    @Override
    public void awardKillScore(Entity dead, int score, DamageSource src) { super.awardKillScore(dead, score, src); Traits.killed(this, dead); }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource src, boolean byPlayer) { super.dropCustomDeathLoot(l, src, byPlayer); Traits.died(this, l); }

    @Override
    public boolean isPickable() { return !getLook().equals("under") && super.isPickable(); }

    /** 會爬牆的。 */
    @Override
    public boolean onClimbable() { return has("climb") && horizontalCollision && !level().isClientSide || super.onClimbable(); }

    // 輪族：可以坐上去，自己開
    @Override
    public LivingEntity getControllingPassenger() { return has("ride") && getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger(); }

    @Override
    protected Vec3 getRiddenInput(Player p, Vec3 v) { return new Vec3(p.xxa * 0.4, 0, p.zza > 0 ? p.zza : p.zza * 0.4); }

    @Override
    protected float getRiddenSpeed(Player p) { return (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * 0.95f; }

    @Override
    protected void tickRidden(Player p, Vec3 v) { super.tickRidden(p, v); setRot(p.getYRot(), 0); yRotO = yBodyRot = yHeadRot = getYRot(); }

    /** 遠離 from 一段時間，期間不攻擊。 */
    public void scare(Vec3 from, int ticks) { fear = from; fearTicks = Math.max(fearTicks, ticks); setTarget(null); }

    /** 變得溫順。 */
    public void calm(int ticks) { calmTicks = Math.max(calmTicks, ticks); setTarget(null); getNavigation().stop(); }

    /** 時停時續（負數：完全停住）。 */
    public void stutter(int ticks) { frozenFully = ticks < 0; lagTicks = Math.max(lagTicks, Math.abs(ticks)); }

    /** 微光嚮導：帶這個人去找補給。 */
    public void guideFor(ServerPlayer p) { guided = p; setPersistenceRequired(); setGlowingTag(true); }

    @Override
    public void setTarget(LivingEntity t) { if (t == null || (fearTicks <= 0 && calmTicks <= 0)) super.setTarget(t); }

    @Override
    protected boolean isImmobile() { return super.isImmobile() || Traits.frozen(this) || has("ride") && isVehicle() || (lagTicks > 0 && (frozenFully || lagTicks / 8 % 2 == 0)); }

    private void influences() {
        if (!(this instanceof BossEntity)) Traits.tick(this);
        if (lagTicks > 0) { lagTicks--; if (isImmobile()) { getNavigation().stop(); setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0); } }
        if (calmTicks > 0) calmTicks--;
        if (fearTicks > 0) {
            fearTicks--;
            if (fear != null && tickCount % 10 == 0 && !def().still() && position().distanceTo(fear) < 12) {
                Vec3 away = DefaultRandomPos.getPosAway(this, 12, 5, fear);
                if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.4);
            }
        }
        if (guided != null && tickCount % 40 == 0) {
            if (guided.isRemoved() || guided.level() != level() || tickCount > 20 * 60 * 5) { guided = null; setGlowingTag(false); return; }
            BlockPos chest = dev.backrooms.obj.Obj.nearestBlock((ServerLevel) level(), guided.blockPosition(), 6, s -> s.is(net.minecraft.world.level.block.Blocks.CHEST) || s.is(dev.backrooms.ModBlocks.LOOSE_ITEM.get()));
            if (chest == null) { getNavigation().moveTo(guided, 1); return; }
            dev.backrooms.obj.Obj.bar(guided, "guide.follow", dev.backrooms.obj.Obj.arrow(guided, chest));
            if (distanceTo(guided) > 12) getNavigation().moveTo(guided, 1.2); else getNavigation().moveTo(chest.getX() + 0.5, chest.getY() + 1, chest.getZ() + 0.5, 1);
        }
    }

    public BackroomsEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        EntityDef d = def();
        if (d.fly()) {
            this.moveControl = new FlyingMoveControl(this, 20, true);
            setNoGravity(true);
        }
        this.xpReward = d.hostile() ? 5 + (int) (d.hp() / 10) : 1;
    }

    public EntityDef def() { return EntityDef.of(getType()); }

    // ---------------- 行為 ----------------

    @Override
    protected PathNavigation createNavigation(Level level) {
        if (EntityDef.of(getType()).fly()) {
            FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
            nav.setCanOpenDoors(false);
            nav.setCanFloat(true);
            return nav;
        }
        return super.createNavigation(level);
    }

    @Override
    protected void registerGoals() {
        EntityDef d = EntityDef.of(getType());
        goalSelector.addGoal(0, new FloatGoal(this));
        if (d.n() == 3)
            goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 12, 1.0, 1.4, p -> ((Player) p).hasEffect(ModEffects.REPELLENT)));
        switch (d.ai()) {
            case "hunter", "swarm", "burst" -> attack(d, 2);
            case "stare" -> { goalSelector.addGoal(1, new RetreatWhenWatchedGoal(this)); attack(d, 2); }
            case "smiler", "angel" -> { goalSelector.addGoal(1, new FreezeWhenWatchedGoal(this)); attack(d, 2); }
            case "ambush" -> attack(d, 2);
            case "stalker" -> { goalSelector.addGoal(1, new FreezeWhenWatchedGoal(this)); goalSelector.addGoal(2, new StalkGoal(this)); }
            case "neutral" -> {
                goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
                targetSelector.addGoal(1, Traits.revenge(this, d));
            }
            case "passive", "friendly" -> goalSelector.addGoal(1, new PanicGoal(this, 1.4));
            case "flee" -> {
                goalSelector.addGoal(1, new PanicGoal(this, 1.5));
                goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 10, 1.0, 1.5));
            }
            default -> { }
        }
        Traits.goals(this, d, goalSelector, targetSelector);
        if (!d.still() && (!"ambush".equals(d.ai()) || d.tr().containsKey("burrow")) && d.spd() > 0) {
            float wander = "friendly".equals(d.ai()) || "passive".equals(d.ai()) ? 0.7f : 0.85f;
            if (d.fly()) goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, wander));
            else goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, wander));
        }
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10));
        if (!d.still()) goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    private void attack(EntityDef d, int prio) {
        goalSelector.addGoal(prio, new MeleeAttackGoal(this, "swarm".equals(d.ai()) ? 1.3 : 1.15, false));
        double range = d.tr().containsKey("sound") ? 24 : d.tr().containsKey("web") ? 12 : "ambush".equals(d.ai()) ? 5 : 32;
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                p -> canHunt((Player) p, range)));
        targetSelector.addGoal(1, Traits.revenge(this, d));
    }

    private boolean canHunt(Player p, double range) {
        // Wiki「第 11 效應」：Level 11 的無面靈和獵犬像普通的行人和狗，不會主動攻擊
        if ((def().n() == 8 || def().n() == 9) && level().dimension().location().getPath().equals("level_11")) return false;
        if ((p.hasEffect(ModEffects.REPELLENT) && def().n() == 3) || distanceTo(p) > range) return false;
        if (ObjectItem.wears(p, net.minecraft.world.entity.EquipmentSlot.FEET, "silent_boots") && !p.isSprinting() && distanceTo(p) > range * 0.3) return false; // 無聲鞋：聽不到腳步
        if (!Traits.mayHunt(this, p)) return false;
        if ("smiler".equals(def().ai())) // 笑魘：被光和奔跑吸引；靠太近也會出手
            return p.isSprinting() || ObjectItem.holdsLight(p) || distanceTo(p) < 3.5;
        return true;
    }

    /** 有沒有玩家正看著我（視線方向對準、中間沒有牆）。 */
    public boolean watched() {
        for (Player p : level().players()) {
            if (p.isSpectator() || p.distanceTo(this) > 40) continue;
            Vec3 look = p.getViewVector(1).normalize();
            Vec3 to = new Vec3(getX() - p.getX(), getEyeY() - p.getEyeY(), getZ() - p.getZ());
            double len = to.length();
            if (len < 0.01) return true;
            if (look.dot(to.scale(1 / len)) > 1 - 0.6 / Math.max(len, 1.5) - 0.04 && p.hasLineOfSight(this)) return true;
        }
        return false;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (calmTicks > 0 || fearTicks > 0 || isImmobile()) return false;
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity le) { applyFx(le); Traits.hit(this, le); }
        return hit;
    }

    private void applyFx(LivingEntity le) {
        switch (def().fx()) {
            case "poison" -> le.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this);
            case "wither" -> le.addEffect(new MobEffectInstance(MobEffects.WITHER, 80), this);
            case "slow" -> le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
            case "blind" -> le.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80), this);
            case "darkness" -> le.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140), this);
            case "hunger" -> le.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 1), this);
            case "hypnosis" -> {
                le.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160), this);
                le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), this);
            }
            case "fire" -> le.igniteForSeconds(4);
            case "shock" -> {
                le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3), this);
                level().playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.5f, 1.8f);
            }
            case "teleport" -> {
                if (le instanceof ServerPlayer sp && random.nextFloat() < 0.4f) Noclip.randomJump(sp);
            }
            default -> { }
        }
        if (le instanceof ServerPlayer sp) Sanity.add(sp, "sanity".equals(def().fx()) ? -10 : -2);
    }

    // ---------------- 每 tick ----------------

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        EntityDef d = def();
        if (d.still()) setDeltaMovement(0, Math.min(getDeltaMovement().y, 0), 0);
        influences();
        if (talkCooldown > 0) talkCooldown--;
        if (tickCount % 20 == 0) {
            if (d.aura() > 0) for (Player p : level().players())
                if (p instanceof ServerPlayer sp && p.distanceTo(this) < 10 && p.hasLineOfSight(this)) Sanity.add(sp, -d.aura());
            if ("trap".equals(d.ai())) trapTick(d);
        }
        if ("burst".equals(d.ai())) burstTick();
    }

    /** 陷阱型：不會動，靠太近會被攻擊（八卦標燈這種沒傷害的只會掉理智）。 */
    private void trapTick(EntityDef d) {
        Player p = level().getNearestPlayer(this, getBbWidth() / 2 + 1.6);
        if (p == null || p.isCreative() || p.isSpectator() || isCalm() || isFriend(p) || (p.hasEffect(ModEffects.REPELLENT) && d.n() == 3)) return;
        lookAt(p, 90, 90);
        swing(InteractionHand.MAIN_HAND);
        if ("spores".equals(d.fx())) {
            AreaEffectCloud cloud = new AreaEffectCloud(level(), getX(), getY() + 0.5, getZ());
            cloud.setRadius(2.5f);
            cloud.setDuration(80);
            cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            level().addFreshEntity(cloud);
        } else if (d.dmg() > 0) {
            doHurtTarget(p);
        }
    }

    /** 爆酸者：貼近後鼓脹，一秒半後爆開灑出酸霧。 */
    private void burstTick() {
        LivingEntity t = getTarget();
        if (t != null && distanceTo(t) < 2.6) {
            if (fuse++ == 0) playSound(SoundEvents.CREEPER_PRIMED, 1, 0.6f);
            if (fuse > 30) {
                level().explode(this, getX(), getY(), getZ(), 1.6f, Level.ExplosionInteraction.NONE);
                AreaEffectCloud cloud = new AreaEffectCloud(level(), getX(), getY(), getZ());
                cloud.setRadius(3);
                cloud.setDuration(100);
                cloud.setRadiusPerTick(-0.02f);
                cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1));
                level().addFreshEntity(cloud);
                discard();
            }
        } else if (fuse > 0) fuse--;
    }

    public float swell(float partial) { return Math.min(1, fuse / 30f); }

    // ---------------- 互動 ----------------

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        EntityDef d = def();
        if (player instanceof ServerPlayer sp0 && hand == InteractionHand.MAIN_HAND && dev.backrooms.obj.ObjectLife.talk(sp0, this)) return InteractionResult.CONSUME;
        if ("elevator".equals(d.ai())) {
            if (player instanceof ServerPlayer sp && !d.levels().isEmpty()) {
                String to = d.levels().get(random.nextInt(d.levels().size()));
                sp.displayClientMessage(Component.translatable("backrooms.elevator"), true);
                level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 1, 1.4f);
                Noclip.travel(sp, ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("backrooms", to)), Noclip.Mode.DOOR);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (hand == InteractionHand.MAIN_HAND && !(this instanceof BossEntity) && isAlive()) {
            if (player instanceof ServerPlayer sp1) { if (Traits.use(this, sp1, player.getItemInHand(hand))) return InteractionResult.CONSUME; }
            else if (!d.tr().isEmpty() && !d.hostile() && !d.talk()) return InteractionResult.SUCCESS;
        }
        if ((d.talk() || getLook().startsWith("p:")) && getTarget() == null) {
            if (!level().isClientSide && talkCooldown == 0) {
                talkCooldown = 40;
                Traits.speak(this, player, Traits.line(this));
                lookAt(player, 180, 180);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    // ---------------- 雜項 ----------------

    /** 披著人皮時報的是假名字。 */
    @Override
    protected Component getTypeName() { return getLook().startsWith("p:") ? Component.translatable("backrooms.e.wanderer") : super.getTypeName(); }

    @Override
    public boolean shouldDespawnInPeaceful() { return def().hostile(); }

    @Override
    public boolean causeFallDamage(float dist, float mult, DamageSource src) { return !def().fly() && super.causeFallDamage(dist, mult, src); }

    @Override
    protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, BlockPos pos) {
        if (!def().fly()) super.checkFallDamage(y, onGround, state, pos);
    }

    @Override
    public boolean isPushable() { return !def().still() && super.isPushable(); }

    @Override
    public float getVoicePitch() { return super.getVoicePitch() * (mem.contains("pace") ? mem.getFloat("pace") : 1) / (float) Math.sqrt(Math.max(0.3f, def().scale())); }

    @Override
    protected SoundEvent getAmbientSound() { return Sounds.of(def().snd())[0]; }

    /** 實體不該一直叫：平均二十秒以上才出一次聲。 */
    @Override
    public int getAmbientSoundInterval() { return 400; }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) { return Sounds.of(def().snd())[1]; }

    @Override
    protected SoundEvent getDeathSound() { return Sounds.of(def().snd())[2]; }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        if (!def().fly() && !def().still()) super.playStepSound(pos, state);
    }

    // ---------------- 自訂目標 ----------------

    /** 被看著就完全不動（鈍人、龍石像、稻草人、笑魘）。 */
    static class FreezeWhenWatchedGoal extends Goal {
        private final BackroomsEntity mob;

        FreezeWhenWatchedGoal(BackroomsEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() { return !mob.mem.getBoolean("rage") && mob.watched(); }

        @Override
        public boolean canContinueToUse() { return canUse(); }

        @Override
        public void start() { mob.getNavigation().stop(); }

        @Override
        public void tick() {
            mob.getNavigation().stop();
            mob.setDeltaMovement(0, Math.min(0, mob.getDeltaMovement().y), 0);
        }

        @Override
        public boolean requiresUpdateEveryTick() { return true; }
    }

    /** 獵犬：被目標盯著會往後退一段，之後再繞回來。 */
    static class RetreatWhenWatchedGoal extends Goal {
        private final BackroomsEntity mob;
        private int time;

        RetreatWhenWatchedGoal(BackroomsEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() { return mob.getTarget() instanceof Player && mob.distanceTo(mob.getTarget()) < 14 && mob.watched(); }

        @Override
        public void start() {
            time = 40;
            Vec3 away = DefaultRandomPos.getPosAway(mob, 10, 4, mob.getTarget().position());
            if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, 1.2);
        }

        @Override
        public boolean canContinueToUse() { return --time > 0 && !mob.getNavigation().isDone(); }
    }

    /** 潛行者、鬼伴：保持一段距離跟著，你停它也停，從不攻擊。 */
    static class StalkGoal extends Goal {
        private final BackroomsEntity mob;
        private Player prey;

        StalkGoal(BackroomsEntity mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            prey = mob.level().getNearestPlayer(mob, 40);
            return prey != null && !mob.mem.getBoolean("rage") && !prey.isSpectator() && !prey.hasEffect(ModEffects.REPELLENT);
        }

        @Override
        public void tick() {
            mob.getLookControl().setLookAt(prey, 30, 30);
            if (mob.tickCount % 10 != 0) return;
            double d = mob.distanceTo(prey);
            if (d > 14) mob.getNavigation().moveTo(prey, 1.0);
            else if (d < 6) {
                Vec3 away = DefaultRandomPos.getPosAway(mob, 8, 3, prey.position());
                if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, 1.1);
            } else mob.getNavigation().stop();
        }
    }

    /** 原版音效組：{平常, 受傷, 死亡} */
    static final class Sounds {
        private static final java.util.Map<String, SoundEvent[]> MAP = new java.util.HashMap<>();

        static SoundEvent[] of(String k) {
            return MAP.computeIfAbsent(k, key -> switch (key) {
                // 後室的人形實體不是殭屍：只有很輕的呼吸聲
                case "zombie", "husk", "drowned" -> new SoundEvent[]{dev.backrooms.ModSounds.BREATH.get(), SoundEvents.GENERIC_HURT, SoundEvents.GENERIC_DEATH};
                case "wolf" -> new SoundEvent[]{SoundEvents.WOLF_GROWL, SoundEvents.WOLF_HURT, SoundEvents.WOLF_DEATH};
                case "spider" -> new SoundEvent[]{SoundEvents.SPIDER_AMBIENT, SoundEvents.SPIDER_HURT, SoundEvents.SPIDER_DEATH};
                case "silverfish" -> new SoundEvent[]{SoundEvents.SILVERFISH_AMBIENT, SoundEvents.SILVERFISH_HURT, SoundEvents.SILVERFISH_DEATH};
                case "slime" -> new SoundEvent[]{SoundEvents.SLIME_SQUISH, SoundEvents.SLIME_HURT, SoundEvents.SLIME_DEATH};
                case "phantom" -> new SoundEvent[]{SoundEvents.PHANTOM_AMBIENT, SoundEvents.PHANTOM_HURT, SoundEvents.PHANTOM_DEATH};
                case "bee" -> new SoundEvent[]{null, SoundEvents.BEE_HURT, SoundEvents.BEE_DEATH};
                case "vex" -> new SoundEvent[]{SoundEvents.VEX_AMBIENT, SoundEvents.VEX_HURT, SoundEvents.VEX_DEATH};
                case "allay" -> new SoundEvent[]{SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundEvents.ALLAY_HURT, SoundEvents.ALLAY_DEATH};
                case "blaze" -> new SoundEvent[]{SoundEvents.BLAZE_AMBIENT, SoundEvents.BLAZE_HURT, SoundEvents.BLAZE_DEATH};
                case "guardian" -> new SoundEvent[]{SoundEvents.GUARDIAN_AMBIENT_LAND, SoundEvents.GUARDIAN_HURT_LAND, SoundEvents.GUARDIAN_DEATH_LAND};
                case "golem" -> new SoundEvent[]{null, SoundEvents.IRON_GOLEM_HURT, SoundEvents.IRON_GOLEM_DEATH};
                case "warden" -> new SoundEvent[]{SoundEvents.WARDEN_AMBIENT, SoundEvents.WARDEN_HURT, SoundEvents.WARDEN_DEATH};
                case "cat" -> new SoundEvent[]{SoundEvents.CAT_AMBIENT, SoundEvents.CAT_HURT, SoundEvents.CAT_DEATH};
                case "parrot" -> new SoundEvent[]{SoundEvents.PARROT_AMBIENT, SoundEvents.PARROT_HURT, SoundEvents.PARROT_DEATH};
                case "chicken" -> new SoundEvent[]{SoundEvents.CHICKEN_AMBIENT, SoundEvents.CHICKEN_HURT, SoundEvents.CHICKEN_DEATH};
                case "horse" -> new SoundEvent[]{SoundEvents.HORSE_AMBIENT, SoundEvents.HORSE_HURT, SoundEvents.HORSE_DEATH};
                case "frog" -> new SoundEvent[]{SoundEvents.FROG_AMBIENT, SoundEvents.FROG_HURT, SoundEvents.FROG_DEATH};
                case "fox" -> new SoundEvent[]{SoundEvents.FOX_AMBIENT, SoundEvents.FOX_HURT, SoundEvents.FOX_DEATH};
                case "goat" -> new SoundEvent[]{SoundEvents.GOAT_AMBIENT, SoundEvents.GOAT_HURT, SoundEvents.GOAT_DEATH};
                case "rabbit" -> new SoundEvent[]{SoundEvents.RABBIT_AMBIENT, SoundEvents.RABBIT_HURT, SoundEvents.RABBIT_DEATH};
                case "hoglin" -> new SoundEvent[]{SoundEvents.HOGLIN_AMBIENT, SoundEvents.HOGLIN_HURT, SoundEvents.HOGLIN_DEATH};
                default -> new SoundEvent[]{null, SoundEvents.GENERIC_HURT, SoundEvents.GENERIC_DEATH};
            });
        }
    }

}
