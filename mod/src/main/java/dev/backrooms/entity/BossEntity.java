package dev.backrooms.entity;

import dev.backrooms.BackroomsMod;
import dev.backrooms.Dread;
import dev.backrooms.Hurt;
import dev.backrooms.ModEffects;
import dev.backrooms.ModEntities;
import dev.backrooms.Sanity;
import dev.backrooms.item.ObjectItem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * 有自己打法的實體。牠們不必打贏：每一個都有照 Wiki 寫的應付方式，走遠了牠就算了。
 * <pre>
 *   18 第五層的野獸   先跟你談生意。握手＝成交（別信）；不答應或動手就開戰。你沒在看牠時，牠會到你背後
 *  900 九層之靈       無首的騎士：繞著你跑、舉劍、直線衝鋒。讓牠撞牆會昏三秒，受到的傷害加倍
 * 9007 七層之物       深處。對光極度敏感：拿著開著的光源照牠會退開
 * 9107 小小           淺處。聽覺極強：慢慢游牠聽不到你；巨響會讓牠昏頭
 *  299 克拉肯         一直在休眠。危險的是牠上方的漩渦（見 Bosses.whirl）
 * 9132 貝麗           引誘你跟著她走；她走出你的視線時，女皇就來了
 * 9032 骷髏女皇       對她恭敬（蹲下）她會放你走；不敬，樹會把你撕碎；然後她給你一個逃跑的機會
 * 9077 女王           Nguithr'xurh 女王：吐絲（看到絲線就離開原地）、叫幼體、撲擊
 * </pre>
 */
public class BossEntity extends BackroomsEntity {
    private enum Mode { WAIT, CIRCLE, WINDUP, CHARGE, STUNNED, RETREAT, CHASE }

    private final ServerBossEvent bar = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private Mode mode = Mode.WAIT;
    private int time, cool = 60, idle, talk, calls, bow, lonely;
    private boolean angry, leaving;
    private int stuck;
    /** 正在顯示血條的（換層之後要把血條收掉）。 */
    private static final Set<BossEntity> SHOWN = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    static void tidy(ServerPlayer p) {
        for (BossEntity b : SHOWN) if (b.level() != p.level() || b.isRemoved() || b.distanceTo(p) > 80) b.bar.removePlayer(p);
    }
    private Vec3 aim = Vec3.ZERO, mark;
    private int markAt;
    private UUID prey;
    private record Root(double x, double y, double z, int at) {}
    private final List<Root> roots = new ArrayList<>();
    private final Set<Integer> hit = new HashSet<>();

    public BossEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 80;
        noPhysics = swimmer() || def().n() == 299;
        setPersistenceRequired();
    }

    private int n() { return def().n(); }

    private boolean swimmer() { int n = EntityDef.of(getType()).n(); return n == 9007 || n == 9107; }

    /** 盯上這個人。 */
    public void hunt(ServerPlayer p, boolean now) { prey = p.getUUID(); if (now) anger(); }

    public boolean hunting(ServerPlayer p) { return angry && p.getUUID().equals(prey) && isAlive(); }

    private void anger() {
        if (angry) return;
        angry = true;
        mode = Mode.CIRCLE;
        time = 0;
        bar.setName(getDisplayName());
    }

    private ServerPlayer prey() {
        if (level() instanceof ServerLevel l && prey != null && l.getPlayerByUUID(prey) instanceof ServerPlayer p && p.isAlive() && !p.isSpectator()) return p;
        return null;
    }

    // ---------------- 目標與移動 ----------------

    @Override
    protected void registerGoals() {
        int n = EntityDef.of(getType()).n();
        if (n == 18 || n == 9077) goalSelector.addGoal(2, new MeleeAttackGoal(this, n == 18 ? 1.25 : 1.35, true));
    }

    @Override
    public void setTarget(LivingEntity t) { super.setTarget(angry ? t : null); }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean isPersistenceRequired() { return true; }

    @Override
    public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public void knockback(double s, double x, double z) { }

    @Override
    public float maxUpStep() { return n() == 900 ? 1.3f : 1.05f; }

    @Override
    public boolean isInvulnerableTo(DamageSource s) {
        return s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) || s.is(net.minecraft.tags.DamageTypeTags.IS_FALL)
                || s.is(net.minecraft.world.damagesource.DamageTypes.DROWN) || super.isInvulnerableTo(s);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (n() == 9132) { vanish(); return false; }
        if (n() == 299) amount *= 0.1f;                          // 傳感器都量不出牠有多大
        if (mode == Mode.STUNNED) amount *= 2;
        if (!level().isClientSide && src.getEntity() instanceof ServerPlayer p && !p.isCreative()) { if (prey == null) prey = p.getUUID(); anger(); }
        return super.hurt(src, amount);
    }

    // ---------------- 每 tick ----------------

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        ServerPlayer p = prey();
        if (p == null || p.level() != level() || distanceTo(p) > (n() == 299 ? 140 : 72)) {
            if (++lonely > 200) vanish();
            if (p == null) return;
        } else lonely = 0;
        time++;
        if (cool > 0) cool--;
        if (tickCount % 10 == 0) bar(p);
        tickRoots(p);
        if (!isAlive()) return;
        switch (n()) {
            case 18 -> beast(p);
            case 900 -> rider(p);
            case 9007, 9107 -> swimmer(p);
            case 299 -> setDeltaMovement(Vec3.ZERO);
            case 9132 -> belle(p);
            case 9032 -> queen(p);
            case 9077 -> spider(p);
            default -> { }
        }
    }

    private void bar(ServerPlayer p) {
        bar.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0, 1));
        if (angry && p.level() == level() && distanceTo(p) < 80) { SHOWN.add(this); bar.addPlayer(p); } else bar.removePlayer(p);
    }

    private void vanish() {
        if (level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.5), getZ(), 30, getBbWidth() / 2, getBbHeight() / 3, getBbWidth() / 2, 0.02);
        discard();
    }

    @Override
    public void remove(RemovalReason r) { bar.removeAllPlayers(); super.remove(r); }

    private void say(ServerPlayer p, String key) {
        p.sendSystemMessage(Component.literal("<").append(getDisplayName()).append("> ").append(Component.translatable("backrooms.boss." + n() + "." + key)));
    }

    private static void hint(ServerPlayer p, String key) { p.displayClientMessage(Component.translatable("backrooms.boss.hint." + key), true); }

    private void face(Vec3 at) {
        float yaw = (float) (Mth.atan2(at.z - getZ(), at.x - getX()) * 180 / Math.PI) - 90;
        setYRot(yaw); setYBodyRot(yaw); setYHeadRot(yaw);
    }

    private void bite(ServerPlayer p, float dmg) {
        if (p.hurt(damageSources().mobAttack(this), dmg)) { swing(InteractionHand.MAIN_HAND); Sanity.add(p, -3); }
    }

    private void particles(ParticleOptions o, Vec3 at, int count, double spread) { ((ServerLevel) level()).sendParticles(o, at.x, at.y, at.z, count, spread, spread, spread, 0.01); }

    private boolean sees(ServerPlayer p) {
        Vec3 to = getEyePosition().subtract(p.getEyePosition());
        return p.getViewVector(1).dot(to.normalize()) > 0.45 && p.hasLineOfSight(this);
    }

    /** p 附近站得住的一點。 */
    private Vec3 stand(Vec3 near) {
        BlockPos b = BlockPos.containing(near);
        for (int k = 0; k < 9; k++) {
            BlockPos q = b.above(k % 2 == 0 ? k / 2 : -(k + 1) / 2);
            if (level().getBlockState(q.below()).isSolid() && level().noCollision(getType().getSpawnAABB(q.getX() + 0.5, q.getY(), q.getZ() + 0.5))) return Vec3.atBottomCenterOf(q);
        }
        return null;
    }

    // ---------------- 18 第五層的野獸 ----------------

    private void beast(ServerPlayer p) {
        if (!angry) {
            getNavigation().stop();
            face(p.position());
            if (time % 100 == 20 && talk < 6) say(p, "talk" + talk++);
            if (time > 760) { say(p, "doubt"); anger(); }
            return;
        }
        if (getTarget() != p) setTarget(p);
        boolean half = getHealth() < getMaxHealth() / 2;
        if (time % 20 == 0) Sanity.add(p, -0.4f);
        if (cool == 0 && !sees(p)) {                             // 不是你發現牠，是牠發現你
            Vec3 at = stand(p.position().subtract(p.getViewVector(1).multiply(1, 0, 1).normalize().scale(4)));
            if (at != null) {
                particles(ParticleTypes.LARGE_SMOKE, getEyePosition(), 25, 0.5);
                teleportTo(at.x, at.y, at.z);
                p.playNotifySound(dev.backrooms.ModSounds.BREATH.get(), SoundSource.HOSTILE, 1f, 0.6f);
                cool = half ? 80 : 130;
            }
        }
        if (half && calls == 0) {
            calls = 1;
            say(p, "half");
            Dread.fire(p, Dread.Event.LIGHTS);
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0, false, false));
        }
        if (half && time % 260 == 0) Dread.fire(p, Dread.Event.WATCHER);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (n() != 18) return InteractionResult.PASS;
        if (angry || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p) {                  // 成交：再也不會感到恐懼。但牠會一直看著你，直到你崩潰
            say(p, "deal");
            Sanity.set(p, 100);
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
            p.addEffect(new MobEffectInstance(ModEffects.WATCHED, 20 * 60 * 12, 3, true, false, true));
            p.playNotifySound(SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.35f, 0.5f);
            vanish();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    // ---------------- 900 九層之靈 ----------------

    private void rider(ServerPlayer p) {
        if (tickCount % 3 == 0) particles(ParticleTypes.FLAME, position().add(0, 1.6, 0), 3, 0.45);
        switch (mode) {
            case CIRCLE -> {
                double a = Math.atan2(getZ() - p.getZ(), getX() - p.getX()) + 0.35;
                go(p.position().add(Math.cos(a) * 17, 0, Math.sin(a) * 17), 0.42);
                stuck = horizontalCollision || !p.hasLineOfSight(this) ? stuck + 1 : Math.max(0, stuck - 2);
                if (stuck > 30) {                                  // 卡在籬笆、房子後面：消失，從看得見你的地方再出來
                    for (int i = 0; i < 24; i++) {
                        Vec3 at = stand(p.position().add(new Vec3(13 + random.nextInt(9), 0, 0).yRot(random.nextFloat() * 6.28f)));
                        if (at == null || level().clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), at.add(0, 1.8, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                                net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) continue;
                        particles(ParticleTypes.LARGE_SMOKE, getEyePosition(), 30, 0.8);
                        teleportTo(at.x, at.y, at.z);
                        particles(ParticleTypes.FLAME, at.add(0, 1.5, 0), 40, 0.8);
                        break;
                    }
                    stuck = 0;
                }
                if (time % 7 == 0) playSound(SoundEvents.HORSE_GALLOP, 1.4f, 0.7f);
                if (time > 90 && p.hasLineOfSight(this)) { mode = Mode.WINDUP; time = 0; playSound(SoundEvents.SKELETON_HORSE_DEATH, 2f, 0.6f); hint(p, "charge"); }
            }
            case WINDUP -> {
                setDeltaMovement(0, getDeltaMovement().y, 0);
                face(p.position());
                if (time < 18) aim = p.position().subtract(position()).multiply(1, 0, 1).normalize();     // 最後三分之一秒方向就定了
                if (time > 26) { mode = Mode.CHARGE; time = 0; hit.clear(); playSound(SoundEvents.HORSE_ANGRY, 2f, 0.5f); }
            }
            case CHARGE -> {
                setDeltaMovement(aim.x * 1.05, getDeltaMovement().y, aim.z * 1.05);
                face(position().add(aim));
                particles(ParticleTypes.SOUL_FIRE_FLAME, position().add(0, 0.3, 0), 6, 0.4);
                if (hit.isEmpty() && getBoundingBox().inflate(0.7).intersects(p.getBoundingBox())) {
                    hit.add(p.getId());
                    bite(p, 10);
                    p.igniteForSeconds(3);
                    p.push(aim.x * 1.2, 0.45, aim.z * 1.2);
                    p.hurtMarked = true;
                }
                if (horizontalCollision && time > 3) { mode = Mode.STUNNED; time = 0; playSound(SoundEvents.ANVIL_LAND, 1f, 0.6f); hint(p, "stunned"); }
                else if (time > 40) { mode = Mode.CIRCLE; time = 0; }
            }
            case STUNNED -> {
                setDeltaMovement(0, getDeltaMovement().y, 0);
                if (time % 5 == 0) particles(ParticleTypes.CRIT, getEyePosition(), 6, 0.5);
                if (time > 60) { mode = Mode.CIRCLE; time = 0; }
            }
            default -> mode = Mode.CIRCLE;
        }
    }

    private void go(Vec3 to, double speed) {
        Vec3 d = to.subtract(position()).multiply(1, 0, 1);
        if (d.lengthSqr() < 1) return;
        d = d.normalize().scale(speed);
        setDeltaMovement(d.x, horizontalCollision && onGround() ? 0.5 : getDeltaMovement().y, d.z);
        face(position().add(d));
    }

    // ---------------- 9007 七層之物、9107 小小 ----------------

    private boolean wet(Vec3 at) { return level().getFluidState(BlockPos.containing(at)).is(net.minecraft.tags.FluidTags.WATER); }

    /** 巨響：小小會昏頭。 */
    public void deafen() {
        if (n() != 9107) return;
        mode = Mode.STUNNED;
        time = 0;
        if (prey() != null) hint(prey(), "deaf");
    }

    private void swimmer(ServerPlayer p) {
        boolean deep = n() == 9007;
        if (!angry) anger();
        // 各自的領域：七層之物在午夜帶以下，小小在上面；人上了岸就不追
        double top = deep ? 17 : 30, bottom = deep ? 3 : 13;
        boolean reach = p.isInWater() && p.getY() < top + 3 && p.getY() > bottom - 3;
        if (deep && mode != Mode.RETREAT && ObjectItem.holdsLight(p) && distanceTo(p) < 22 && sees(p)) { mode = Mode.RETREAT; time = 0; hint(p, "light"); playSound(SoundEvents.ELDER_GUARDIAN_HURT, 2f, 0.4f); }
        if (!deep && mode != Mode.STUNNED) {                      // 只聽得到游得快的人
            Vec3 v = p.getKnownMovement();
            if (reach && v.lengthSqr() > 0.012) talk = 80; else if (talk > 0) talk--;
            if (talk == 0) { reach = false; if (time % 100 == 0) hint(p, "quiet"); }
        }
        if (!reach && mode != Mode.STUNNED && mode != Mode.RETREAT) { if (mode != Mode.CIRCLE) time = 0; mode = Mode.CIRCLE; if (++idle > 900) { vanish(); return; } } else idle = 0;
        Vec3 want;
        double speed;
        switch (mode) {
            case WINDUP -> { want = p.position(); speed = 0.05; if (time > 20) { mode = Mode.CHARGE; time = 0; hit.clear(); playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 3f, 0.4f); } }
            case CHARGE -> {
                want = p.position(); speed = deep ? 0.62 : 0.5;
                if (hit.isEmpty() && getBoundingBox().inflate(0.4).intersects(p.getBoundingBox())) {
                    hit.add(p.getId());
                    bite(p, deep ? 11 : 7);
                    p.setDeltaMovement(p.getDeltaMovement().add(0, deep ? -0.9 : -0.4, 0));
                    p.hurtMarked = true;
                }
                if (!hit.isEmpty() || time > 70) { mode = Mode.RETREAT; time = 0; }
            }
            case RETREAT -> { want = position().add(position().subtract(p.position()).normalize().scale(10)); speed = 0.45; if (time > (deep ? 120 : 80)) { mode = Mode.CIRCLE; time = 0; } }
            case STUNNED -> { want = position().add(random.nextGaussian() * 4, 0, random.nextGaussian() * 4); speed = 0.1; if (time > 160) { mode = Mode.CIRCLE; time = 0; talk = 0; } }
            default -> {
                double a = Math.atan2(getZ() - p.getZ(), getX() - p.getX()) + 0.3;
                want = new Vec3(p.getX() + Math.cos(a) * 15, p.getY() - 1, p.getZ() + Math.sin(a) * 15);
                speed = 0.34;
                if (time > 110 && reach) { mode = Mode.WINDUP; time = 0; p.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2f, 0.7f); }
            }
        }
        want = new Vec3(want.x, Mth.clamp(want.y, bottom, top), want.z);
        Vec3 d = want.subtract(position()), v = d.lengthSqr() < 0.3 ? Vec3.ZERO : d.normalize().scale(speed);
        v = getDeltaMovement().lerp(v, 0.25);
        if (!wet(position().add(v.scale(2)).add(0, getBbHeight() / 2, 0))) v = new Vec3(-v.z, 0, v.x);          // 前面是岩石：繞過去
        setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 0.001) face(position().add(v));
    }

    // ---------------- 9132 貝麗 ----------------

    private void belle(ServerPlayer p) {
        double d = distanceTo(p);
        boolean look = sees(p);
        if (d < 16) {                                            // 走在前面，等你跟上
            Vec3 away = position().subtract(p.position()).multiply(1, 0, 1).normalize();
            go(position().add(away.scale(6)), 0.13);
        } else { setDeltaMovement(0, getDeltaMovement().y, 0); face(p.position()); }
        if (d < 22) bow++;                                       // 跟了多久
        if (time % 60 == 0 && look) p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.8f, 0.6f);
        if (bow > 500 && !look || bow > 1100) {                  // 她離開了你的視線
            Vec3 at = null;
            for (int i = 0; i < 12 && at == null; i++) at = stand(p.position().add(new Vec3(9, 0, 0).yRot(random.nextFloat() * 6.28f)));
            if (at == null) return;
            Bosses.spawn(p, 9032, at, false);
            vanish();
        } else if (time > 1800) vanish();                        // 沒跟她走：什麼事都沒有
    }

    // ---------------- 9032 骷髏女皇 ----------------

    private void root(double x, double z, int delay) {
        BlockPos b = BlockPos.containing(x, getY() + 4, z);
        for (int i = 0; i < 9; i++, b = b.below()) if (level().getBlockState(b.below()).isSolid() && !level().getBlockState(b).isSolid()) { roots.add(new Root(x, b.getY(), z, tickCount + delay)); return; }
    }

    /** 樹根：先看到地面冒出塵土，半秒後才刺出來。 */
    private void tickRoots(ServerPlayer p) {
        for (Iterator<Root> it = roots.iterator(); it.hasNext(); ) {
            Root r = it.next();
            int left = r.at - tickCount;
            if (left > 0) { if (left == 12) particles(ParticleTypes.SOUL, new Vec3(r.x, r.y + 0.1, r.z), 5, 0.25); continue; }
            it.remove();
            level().addFreshEntity(new EvokerFangs(level(), r.x, r.y, r.z, random.nextFloat() * 6, 0, this));
        }
    }

    private void queen(ServerPlayer p) {
        setDeltaMovement(0, getDeltaMovement().y, 0);
        face(p.position());
        if (leaving) { if (time > 50) {
                if (bow > 70 && !p.isOnPortalCooldown()) {       // 在另一片森林裡醒來，像做了一場夢
                    int[] woods = {14, 39, 47};
                    dev.backrooms.Noclip.travel(p, dev.backrooms.Levels.numbered(woods[random.nextInt(3)]), dev.backrooms.Noclip.Mode.NOCLIP);
                }
                vanish();
            }
            return;
        }
        if (!angry) {
            if (time == 10) { say(p, "arrive"); hint(p, "bow"); p.playNotifySound(SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 0.7f, 0.5f); }
            bow = p.isShiftKeyDown() ? bow + 1 : Math.max(0, bow - 2);
            if (bow > 70) { say(p, "mercy"); leaving = true; time = 0; }
            else if (time > 240) { say(p, "insolent"); anger(); }
            return;
        }
        if (mode == Mode.CHASE) {                                // 給你逃跑的機會：別停下來
            if (time % 9 == 0) { mark = p.position(); root(mark.x, mark.z, 13); root(mark.x + random.nextGaussian() * 1.6, mark.z + random.nextGaussian() * 1.6, 15); }
            if (time % 40 == 0) {
                if (aim.distanceTo(p.position()) < 2.5) {        // 跑不動了 → 大地把你吞下去
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3, false, false));
                    p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
                    p.hurt(Hurt.of(p, "swallowed"), 5);
                }
                aim = p.position();
            }
            if (time > 600 || distanceTo(p) > 60) { say(p, "bored"); leaving = true; bow = 0; time = 0; angry = false; bar.removeAllPlayers(); Bosses.reward(p, this); }
            return;
        }
        if (cool == 0) {
            cool = 60;
            Vec3 c = p.position().add(p.getKnownMovement().scale(8));
            switch (random.nextInt(3)) {
                case 0 -> { for (int i = 0; i < 9; i++) root(c.x + Math.cos(i * 0.7) * 2.2, c.z + Math.sin(i * 0.7) * 2.2, 14 + i); root(c.x, c.z, 24); }
                case 1 -> { Vec3 d = c.subtract(position()).multiply(1, 0, 1).normalize(); for (int i = 1; i < 18; i++) for (int s = -1; s <= 1; s++) root(getX() + d.x * i * 1.2 - d.z * s * i * 0.18, getZ() + d.z * i * 1.2 + d.x * s * i * 0.18, 12 + i); }
                default -> { for (int i = 0; i < 14; i++) root(c.x + random.nextGaussian() * 3.5, c.z + random.nextGaussian() * 3.5, 14 + random.nextInt(12)); }
            }
            playSound(SoundEvents.WOOD_BREAK, 2f, 0.4f);
        }
        if (getHealth() < getMaxHealth() * 0.55f || time > 900) { mode = Mode.CHASE; time = 0; aim = p.position(); say(p, "run"); hint(p, "run"); }
    }

    // ---------------- 9077 女王 ----------------

    private void spider(ServerPlayer p) {
        if (!angry) anger();
        if (getTarget() != p) setTarget(p);
        int stage = (int) ((1 - getHealth() / getMaxHealth()) * 3);
        if (stage > calls && calls < 2) {
            calls++;
            playSound(SoundEvents.SPIDER_DEATH, 2f, 0.5f);
            for (int i = 0; i < 2; i++) {
                Vec3 at = stand(position().add(new Vec3(3, 0, 0).yRot(random.nextFloat() * 6.28f)));
                BackroomsEntity kid = at == null ? null : ModEntities.MOBS.get(16).get().create(level());
                if (kid == null) continue;
                kid.moveTo(at.x, at.y, at.z, getYRot(), 0);
                level().addFreshEntity(kid);
                kid.setTarget(p);
            }
        }
        if (mark != null) {                                      // 絲：先畫出落點，一秒後才打到
            particles(ParticleTypes.ITEM_COBWEB, mark.add(0, 0.2, 0), 6, 0.6);
            if (tickCount >= markAt) {
                if (p.position().distanceTo(mark) < 2.4) {
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 4));
                    p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
                    p.playNotifySound(SoundEvents.COBWEB_PLACE, SoundSource.HOSTILE, 1f, 0.7f);
                }
                mark = null;
            }
        } else if (cool == 0 && hasLineOfSight(p) && distanceTo(p) > 4) {
            if (random.nextBoolean() || distanceTo(p) > 14) { mark = p.position(); markAt = tickCount + 20; cool = 130; playSound(SoundEvents.SPIDER_AMBIENT, 2f, 0.5f); hint(p, "web"); }
            else {
                Vec3 d = p.position().subtract(position());
                setDeltaMovement(d.x * 0.16, 0.45, d.z * 0.16);
                cool = 90;
            }
        }
    }

    // ---------------- 死亡 ----------------

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource src, boolean byPlayer) {
        super.dropCustomDeathLoot(l, src, byPlayer);
        for (var s : loot(l, this, 4)) spawnAtLocation(s);
    }

    static List<net.minecraft.world.item.ItemStack> loot(ServerLevel l, Entity at, int rolls) {
        List<net.minecraft.world.item.ItemStack> out = new ArrayList<>();
        var table = l.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, BackroomsMod.id("chests/boss")));
        var params = new LootParams.Builder(l).withParameter(LootContextParams.ORIGIN, at.position()).create(LootContextParamSets.CHEST);
        for (int i = 0; i < rolls; i++) out.addAll(table.getRandomItems(params));
        return out;
    }
}
