package dev.backrooms.entity;

import dev.backrooms.BackroomsMod;
import dev.backrooms.ModEffects;
import dev.backrooms.Noclip;
import dev.backrooms.Sanity;
import dev.backrooms.item.FlashlightItem;
import dev.backrooms.item.ObjectItem;
import dev.backrooms.obj.Obj;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 每種實體自己的習性（tools/entity_traits.py 的 TRAITS，依 Wiki 的描述）。一個特性寫成「名字」或「名字:參數」。
 * BackroomsEntity 只管共通的部分，其餘都在這裡：goals 掛目標、born 出生、tick 每 tick、mayHunt 能不能追、hit 打中、hurt 被打、use 右鍵、killed 殺了誰、died 死掉。
 */
@EventBusSubscriber(modid = BackroomsMod.MODID)
public final class Traits {
    // ---------------- 玩家的紀錄（說過的話、走過的路、上次移動） ----------------
    private static final ArrayDeque<String> SAID = new ArrayDeque<>();
    private record Moment(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> level, Vec3 at, float hp, int food) {}
    private static final Map<UUID, ArrayDeque<Moment>> PAST = new HashMap<>();
    private static final Map<UUID, Vec3> LAST = new HashMap<>();
    private static final Map<UUID, Integer> MOVED = new HashMap<>();
    private static final Map<UUID, Integer> VOICE = new HashMap<>();

    /** 竊皮者會學聽過的話。 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onChat(ServerChatEvent e) {
        String s = e.getRawText();
        if (s.length() > 60) return;
        SAID.addLast(s);
        if (SAID.size() > 12) SAID.removeFirst();
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Vec3 was = LAST.put(p.getUUID(), p.position());
        if (was == null || was.distanceToSqr(p.position()) > 1e-4) MOVED.put(p.getUUID(), p.tickCount);
        if (p.tickCount % 20 != 0 || !p.isAlive()) return;
        ArrayDeque<Moment> q = PAST.computeIfAbsent(p.getUUID(), k -> new ArrayDeque<>());
        q.addLast(new Moment(p.level().dimension(), p.position(), p.getHealth(), p.getFoodData().getFoodLevel()));
        while (q.size() > 61) q.removeFirst();
    }

    @SubscribeEvent
    public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) {
        UUID u = e.getEntity().getUUID();
        PAST.remove(u); LAST.remove(u); MOVED.remove(u); VOICE.remove(u);
    }

    /** 靠聲音找人的實體：腳步、開箱、挖方塊、丟東西落地都聽得到；潛行走路沒有聲音。 */
    @SubscribeEvent
    public static void onNoise(VanillaGameEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        Entity who = e.getCause();
        if (who instanceof BackroomsEntity) return;
        if (who instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        String g = e.getVanillaEvent().unwrapKey().map(k -> k.location().getPath()).orElse("");
        double r = switch (g) {
            case "step" -> who instanceof Player p ? (p.isSprinting() ? 20 : 12) : 0;
            case "hit_ground", "swim", "splash", "elytra_glide" -> 12;
            case "projectile_land", "projectile_shoot", "item_interact_finish" -> 20;
            case "block_destroy", "block_place", "container_open", "container_close", "block_open", "block_close", "entity_damage" -> 16;
            case "explode", "prime_fuse" -> 48;
            default -> 0;
        };
        if (r == 0) return;
        Vec3 at = e.getEventPosition();
        for (BackroomsEntity b : l.getEntitiesOfClass(BackroomsEntity.class, new AABB(at, at).inflate(r), b -> b.isAlive() && b.has("sound") && b.position().distanceTo(at) < r)) {
            boolean thrown = g.startsWith("projectile_land");
            b.heard = at;
            b.heardTicks = 100;
            b.heardWho = !thrown && who instanceof Player ? who.getUUID() : null;
            if (thrown && b.getTarget() != null && b.distanceTo(b.getTarget()) > 3) b.setTarget(null);     // 丟東西引開牠
        }
    }

    // ---------------- 小工具 ----------------

    private static boolean prey(Player p) { return p.isAlive() && !p.isCreative() && !p.isSpectator(); }

    private static ServerPlayer nearest(BackroomsEntity e, double r, boolean preyOnly) {
        ServerPlayer best = null;
        double d = r * r;
        for (Player p : e.level().players()) {
            if (!(p instanceof ServerPlayer sp) || p.isSpectator() || !p.isAlive() || (preyOnly && !prey(p))) continue;
            double q = p.distanceToSqr(e);
            if (q < d) { d = q; best = sp; }
        }
        return best;
    }

    /** 這個人的視線正對著 e（中間沒有牆）。 */
    private static boolean gazes(Player p, Entity e, double cos) {
        Vec3 to = new Vec3(e.getX() - p.getX(), e.getY() + e.getBbHeight() * 0.7 - p.getEyeY(), e.getZ() - p.getZ());
        double len = to.length();
        return len < 0.5 || (p.getViewVector(1).dot(to.scale(1 / len)) > cos && p.hasLineOfSight(e));
    }

    private static void puff(BackroomsEntity e, ParticleOptions o, int n, double speed) {
        if (e.level() instanceof ServerLevel l)
            l.sendParticles(o, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), n, e.getBbWidth() / 3, e.getBbHeight() / 4, e.getBbWidth() / 3, speed);
    }

    private static void snd(Entity e, SoundEvent s, float vol, float pitch) {
        e.level().playSound(null, e.blockPosition(), s, e instanceof BackroomsEntity b && b.def().hostile() ? SoundSource.HOSTILE : SoundSource.NEUTRAL, vol, pitch);
    }

    private static void bar(Player p, String key, Object... a) { p.displayClientMessage(Component.translatable("backrooms.e." + key, a), true); }

    private static void shove(Entity t, Vec3 v) { t.setDeltaMovement(t.getDeltaMovement().add(v)); t.hurtMarked = true; }

    private static void go(BackroomsEntity e, Vec3 at, double speed) { e.getNavigation().moveTo(at.x, at.y, at.z, speed); }

    /** 站得下的位置：從 at 上下找有地板的地方。 */
    private static BlockPos stand(BackroomsEntity e, Vec3 at, int up, int down) {
        if (!(e.level() instanceof ServerLevel l)) return null;
        for (int dy = 0; dy <= up + down; dy++) {
            int y = (int) Math.floor(at.y) + (dy <= up ? dy : up - dy);
            BlockPos b = new BlockPos((int) Math.floor(at.x), y, (int) Math.floor(at.z));
            if (!l.isLoaded(b)) return null;
            if (!e.def().fly() && !l.getBlockState(b.below()).isFaceSturdy(l, b.below(), net.minecraft.core.Direction.UP)) continue;
            AABB box = e.getType().getSpawnAABB(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
            if (l.noCollision(e, box) && !l.containsAnyLiquid(box)) return b;
        }
        return null;
    }

    private static boolean blink(BackroomsEntity e, Vec3 at, boolean show) {
        BlockPos b = stand(e, at, 2, 4);
        if (b == null) return false;
        if (show) puff(e, ParticleTypes.SMOKE, 20, 0.02);
        e.getNavigation().stop();
        e.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
        if (show) puff(e, ParticleTypes.SMOKE, 20, 0.02);
        return true;
    }

    private static boolean isLight(ItemStack s) {
        return s.getItem() instanceof FlashlightItem ? FlashlightItem.isOn(s) : s.getItem() instanceof BlockItem b && b.getBlock().defaultBlockState().getLightEmission() > 0
                || s.getItem() instanceof ObjectItem o && o.def.light();
    }

    // ---------------- 說話 ----------------

    static Component line(BackroomsEntity e) {
        int n = e.def().lines();
        return n > 0 ? Component.translatable("backrooms.talk." + e.def().n() + "." + e.getRandom().nextInt(n)) : Component.translatable("backrooms.talk." + e.getRandom().nextInt(10));
    }

    static void speak(BackroomsEntity e, Player p, Component line) {
        p.sendSystemMessage(Component.literal("<").append(e.getDisplayName()).append("> ").append(line));
    }

    /** 從看不見的地方傳來的聲音。 */
    private static void lure(BackroomsEntity e, ServerPlayer p) {
        int now = p.tickCount;
        if (now - VOICE.getOrDefault(p.getUUID(), -9999) < 500 && now >= VOICE.getOrDefault(p.getUUID(), -9999)) return;
        VOICE.put(p.getUUID(), now);
        Component line = e.def().n() == 10 && !SAID.isEmpty() && e.getRandom().nextInt(3) > 0      // 竊皮者重複牠聽過的話
                ? Component.literal(new ArrayList<>(SAID).get(e.getRandom().nextInt(SAID.size()))) : line(e);
        MutableComponent m = Component.translatable("backrooms.e.voice", line).withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC);
        p.sendSystemMessage(m);
        snd(e, dev.backrooms.ModSounds.BREATH.get(), 0.8f, 1.1f);
    }

    // ---------------- 出生 ----------------

    static void born(BackroomsEntity e) {
        RandomSource r = e.getRandom();
        for (var t : e.def().tr().entrySet()) switch (t.getKey()) {
            case "disguise" -> {
                if (t.getValue().equals("wear") && r.nextInt(5) < 2) break;       // 有的還沒找到皮
                if (!t.getValue().equals("self")) e.setLook("p:" + UUID.randomUUID());
            }
            case "shape" -> e.setLook("i:" + BuiltInRegistries.ITEM.getKey(goods(r)));
            case "burrow" -> e.setLook("under");
            case "varied" -> {   // 悲屍：有快有慢，叫聲愈高的跑得愈快
                float f = 0.7f + r.nextFloat() * 0.9f;
                e.mem.putFloat("pace", f);
                var a = e.getAttribute(Attributes.MOVEMENT_SPEED);
                if (a != null) a.setBaseValue(a.getBaseValue() * f);
            }
            case "male" -> e.mem.putBoolean("male", r.nextBoolean());
            default -> { }
        }
    }

    private static net.minecraft.world.item.Item goods(RandomSource r) {
        String[] g = {"almond_water", "minecraft:bread", "battery", "flashlight", "minecraft:golden_apple", "minecraft:cookie", "royal_shake", "minecraft:clock"};
        return Obj.item(g[r.nextInt(g.length)]);
    }

    // ---------------- 目標 ----------------

    static void goals(BackroomsEntity e, EntityDef d, net.minecraft.world.entity.ai.goal.GoalSelector goal, net.minecraft.world.entity.ai.goal.GoalSelector target) {
        var tr = d.tr();
        if (tr.containsKey("protect") || tr.containsKey("prey")) {
            List<String> ns = tr.containsKey("prey") ? List.of(tr.get("prey").split(",")) : List.of();
            if (!d.hostile() && !"neutral".equals(d.ai())) goal.addGoal(0, new MeleeAttackGoal(e, 1.4, false));
            target.addGoal(1, new NearestAttackableTargetGoal<>(e, BackroomsEntity.class, 10, true, false, x -> {
                if (!(x instanceof BackroomsEntity b) || b == e || b.getLook().equals("under")) return false;
                return ns.isEmpty() ? b.def().hostile() && !(b instanceof BossEntity) : ns.contains(String.valueOf(b.def().n()));
            }));
        }
        if (tr.containsKey("guilt")) target.addGoal(1, new NearestAttackableTargetGoal<>(e, Player.class, 10, true, false,
                p -> Obj.pd((Player) p).getLong("guilt") > Obj.now(e.level()) && e.distanceTo(p) < 24));
        if (tr.containsKey("temper")) {
            goal.addGoal(0, new MeleeAttackGoal(e, 1.25, true));
            target.addGoal(1, new NearestAttackableTargetGoal<>(e, Player.class, 10, true, false, p -> e.mem.getBoolean("rage")));
        }
    }

    /** 被打時叫上同伴的（無面靈、紙鶴、老鼠…）。 */
    static HurtByTargetGoal revenge(BackroomsEntity e, EntityDef d) {
        HurtByTargetGoal g = new HurtByTargetGoal(e);
        return d.tr().containsKey("pack") ? g.setAlertOthers() : g;
    }

    static boolean mayHunt(BackroomsEntity e, Player p) {
        if (e.busy > 0 || e.isFriend(p) || !e.getLook().isEmpty() && !e.getLook().startsWith("i:")) return false;
        double dist = e.distanceTo(p);
        for (var t : e.def().tr().entrySet()) switch (t.getKey()) {
            case "sound" -> { if (dist > 2 && !(e.heardTicks > 0 && p.getUUID().equals(e.heardWho))) return false; }
            case "near" -> { if (dist > num(t.getValue(), 8)) return false; }
            case "male" -> { if (e.mem.getBoolean("male")) return false; }
            case "patient" -> {
                boolean weak = p.getHealth() < p.getMaxHealth() * 0.5f || p.isSleeping() || p.containerMenu != p.inventoryMenu;
                if (t.getValue().equals("weak") ? !weak && !(dist < 7 && !gazes(p, e, 0.2)) : e.waited < num(t.getValue(), 200)) return false;
            }
            case "takes" -> { return false; }
            case "spot" -> { if (e.getTarget() != p) return false; }        // 光照到你才會動手
            default -> { }
        }
        return true;
    }

    static double num(String s, double def) { try { return s.isEmpty() ? def : Double.parseDouble(s); } catch (NumberFormatException x) { return def; } }

    /** 一頓一頓的（動畫）；你不動它也不動（追逐者）。 */
    static boolean frozen(BackroomsEntity e) {
        if (e.has("jerky") && e.tickCount / 3 % 3 == 0) return true;
        if (!e.has("mirror") || e.level().isClientSide) return false;
        ServerPlayer p = nearest(e, 40, false);
        return p != null && p.tickCount - MOVED.getOrDefault(p.getUUID(), p.tickCount) > 4;
    }

    // ---------------- 每 tick ----------------

    static void tick(BackroomsEntity e) {
        ServerLevel l = (ServerLevel) e.level();
        int t = e.tickCount + e.getId() * 7;
        if (e.busy > 0) e.busy--;
        if (e.heardTicks > 0) e.heardTicks--;
        LivingEntity target = e.getTarget();
        if (target != null && e.had == null) spotted(e, target);
        e.had = target;
        for (var en : e.def().tr().entrySet()) one(e, l, en.getKey(), en.getValue(), t, target);
        lead(e, l, t);
        friend(e, t);
    }

    /** 剛發現獵物。 */
    private static void spotted(BackroomsEntity e, LivingEntity target) {
        if (e.has("alert") || e.has("scream")) {
            boolean howl = e.has("alert");
            snd(e, howl ? SoundEvents.WOLF_HOWL : SoundEvents.GHAST_SCREAM, howl ? 2.2f : 1.4f, howl ? 0.6f : 0.5f);
            for (BackroomsEntity b : e.level().getEntitiesOfClass(BackroomsEntity.class, e.getBoundingBox().inflate(e.num(howl ? "alert" : "scream", 24)),
                    b -> b != e && b.isAlive() && b.getTarget() == null && b.def().hostile() && !(b instanceof BossEntity) && (!howl || b.def().n() == e.def().n()))) b.setTarget(target);
        }
        if (e.getLook().startsWith("i:")) reveal(e, target);
    }

    private static void one(BackroomsEntity e, ServerLevel l, String k, String v, int t, LivingEntity target) {
        RandomSource r = e.getRandom();
        switch (k) {
            case "sound" -> {
                if (e.heardTicks > 0 && e.heard != null && target == null && t % 10 == 0) go(e, e.heard, 1.15);
            }
            case "light_lure" -> {
                if (t % 20 != 0) return;
                List<ItemEntity> in = l.getEntitiesOfClass(ItemEntity.class, e.getBoundingBox().inflate(14), x -> isLight(x.getItem()));
                Vec3 at = in.isEmpty() ? null : in.get(0).position();
                if (at == null && target == null && t % 100 == 0) {
                    for (BlockPos b : BlockPos.betweenClosed(e.blockPosition().offset(-7, -2, -7), e.blockPosition().offset(7, 3, 7))) {
                        BlockState s = l.getBlockState(b);
                        if (s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN) || s.is(Blocks.CAMPFIRE)) { at = Vec3.atCenterOf(b); break; }
                    }
                }
                if (at == null || (target != null && e.distanceTo(target) < 4)) return;
                e.busy = 40;                                   // 把光丟出去，牠就會去追光
                e.setTarget(null);
                go(e, at, 1.2);
                if (!in.isEmpty() && e.distanceTo(in.get(0)) < 1.8 && r.nextInt(6) == 0) {
                    in.get(0).getItem().shrink(1);
                    if (in.get(0).getItem().isEmpty()) in.get(0).discard();
                    snd(e, SoundEvents.CANDLE_EXTINGUISH, 1, 0.7f);
                }
            }
            case "light_fear" -> {
                if (t % 10 != 0) return;
                ServerPlayer p = nearest(e, 14, false);
                if (p != null && ObjectItem.holdsLight(p) && gazes(p, e, 0.85)) { e.scare(p.position(), 60); if (t % 40 == 0) snd(e, SoundEvents.SPIDER_HURT, 1, 0.6f); }
            }
            case "grab" -> {
                if (t % 80 != 0 || target == null) return;
                double dist = e.distanceTo(target);
                if (dist < 2.2 || dist > num(v, 5) || !e.hasLineOfSight(target)) return;
                shove(target, e.position().subtract(target.position()).normalize().scale(0.4 + 0.17 * dist).add(0, 0.18, 0));
                target.hurt(l.damageSources().mobAttack(e), 2);
                e.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                snd(e, SoundEvents.FISHING_BOBBER_RETRIEVE, 1, 0.5f);
                if (target instanceof Player p) bar(p, "grab", e.getDisplayName());
            }
            case "pull" -> {
                if (t % 2 != 0) return;
                double range = num(v, 5);
                for (Player p : l.players()) {
                    if (!prey(p) || p.distanceTo(e) > range || p.distanceTo(e) < 1.6 || !p.hasLineOfSight(e)) continue;
                    shove(p, e.position().subtract(p.position()).normalize().scale(p.isShiftKeyDown() ? 0.02 : 0.055));
                    if (t % 160 == 0) bar(p, "pull", e.getDisplayName());
                }
            }
            case "phase" -> {
                if (t % 60 != 0) return;
                LivingEntity to = target != null ? target : e.def().hostile() ? nearest(e, 12, true) : null;
                if (to != null && e.distanceTo(to) < 14 && !e.hasLineOfSight(to)) {
                    double a = r.nextDouble() * Math.PI * 2;
                    blink(e, to.position().add(Math.cos(a) * 3, 0, Math.sin(a) * 3), true);
                } else if (to == null && r.nextInt(4) == 0) blink(e, e.position().add(r.nextInt(9) - 4, 0, r.nextInt(9) - 4), true);
            }
            case "wallgrab" -> {
                if (t % 20 != 0 || e.busy > 0) return;
                ServerPlayer p = nearest(e, num(v, 3.2), true);
                if (p == null || p.hasLineOfSight(e) || e.isFriend(p) || p.hasEffect(ModEffects.REPELLENT)) return;
                e.busy = 100;
                p.hurt(l.damageSources().mobAttack(e), 5);
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 4), e);
                shove(p, e.position().subtract(p.position()).normalize().scale(0.4));
                Sanity.add(p, -5);
                bar(p, "wallgrab");
                snd(p, SoundEvents.PLAYER_ATTACK_STRONG, 1, 0.5f);
            }
            case "burrow" -> burrow(e, l, t, target);
            case "disguise" -> disguise(e, l, v, t);
            case "shape" -> {
                if (e.def().n() == 173 && !e.mem.getBoolean("picked")) {      // 呼喚：變成你身上的某樣東西
                    ServerPlayer p = nearest(e, 32, false);
                    if (p == null) return;
                    e.mem.putBoolean("picked", true);
                    List<ItemStack> own = p.getInventory().items.stream().filter(s -> !s.isEmpty()).toList();
                    if (!own.isEmpty()) e.setLook("i:" + BuiltInRegistries.ITEM.getKey(own.get(r.nextInt(own.size())).getItem()));
                }
                if (e.getLook().isEmpty() && target == null && t % 200 == 0 && nearest(e, 12, false) == null) e.setLook("i:" + BuiltInRegistries.ITEM.getKey(goods(r)));
            }
            case "voice" -> {
                if (t % 40 != 0 || r.nextInt(6) != 0) return;
                ServerPlayer p = nearest(e, 30, false);
                if (p != null && target == null && e.distanceTo(p) > 6 && !p.hasLineOfSight(e)) lure(e, p);
            }
            case "gaze" -> gaze(e, l, v, t);
            case "appear", "snap" -> {
                if (t % (int) num(v, 120) != 0 || e.watched()) return;
                ServerPlayer p = nearest(e, 48, false);
                if (p == null) return;
                if (k.equals("appear")) {                                     // 龍石像：轉個身，它又在你面前
                    Vec3 f = Vec3.directionFromRotation(0, p.getYRot() + r.nextInt(50) - 25);
                    if (gazes(p, e, 0.5) || !blink(e, p.position().add(f.scale(6 + r.nextInt(4))), false)) return;
                } else if (e.def().still()) {                                 // 推土機：沒看見它動過，但它換了位置
                    if (e.distanceTo(p) < 10) return;
                    double a = r.nextDouble() * Math.PI * 2;
                    blink(e, p.position().add(Math.cos(a) * 14, 0, Math.sin(a) * 14), false);
                } else if (e.distanceTo(p) > 3) blink(e, p.position().add(e.position().subtract(p.position()).scale(0.6)), false);
                e.lookAt(p, 360, 90);
            }
            case "warn" -> warn(e, l, t);
            case "music" -> {
                if (t % 20 == 0) l.sendParticles(ParticleTypes.NOTE, e.getX(), e.getY() + e.getBbHeight() + 0.3, e.getZ(), 1, 0.3, 0.1, 0.3, 1);
                if (t % 12 == 0 && nearest(e, 24, false) != null) snd(e, (v.equals("loud") ? SoundEvents.NOTE_BLOCK_GUITAR : v.equals("joy") ? SoundEvents.NOTE_BLOCK_PLING : SoundEvents.NOTE_BLOCK_FLUTE).value(),
                        v.equals("loud") ? 1.6f : 0.5f, (float) Math.pow(2, new int[]{0, 3, 5, 7, 10, 12}[r.nextInt(6)] / 12.0 - 0.5));
                if (t % 60 != 0) return;
                for (BackroomsEntity b : l.getEntitiesOfClass(BackroomsEntity.class, e.getBoundingBox().inflate(v.equals("loud") ? 40 : 14), b -> b.def().hostile() && !(b instanceof BossEntity))) {
                    if (v.equals("calm")) b.calm(80);
                    else if (v.equals("loud") && b.getTarget() == null) b.getNavigation().moveTo(e, 1.1);     // 搖滾太大聲，什麼都引來了
                }
                for (Player p : l.players()) if (p instanceof ServerPlayer sp && p.distanceTo(e) < 14) Sanity.add(sp, 1.5f);
            }
            case "comfort" -> {
                if (t % 20 == 0) for (Player p : l.players()) if (p instanceof ServerPlayer sp && p.distanceTo(e) < 7) Sanity.add(sp, (float) num(v, 0.5));
            }
            case "drown" -> {
                var a = e.getAttribute(Attributes.MOVEMENT_SPEED);
                if (t % 20 == 0 && a != null) a.setBaseValue(e.def().spd() * (e.isInWaterOrRain() || e.isInWater() ? 1.9 : 0.75));
                if (target instanceof ServerPlayer p && e.distanceTo(p) < 1.9) {
                    p.setAirSupply(Math.max(-19, Math.min(p.getAirSupply(), 40) - 6));
                    if (t % 20 == 0) { p.hurt(l.damageSources().drown(), 2); l.sendParticles(ParticleTypes.BUBBLE_POP, p.getX(), p.getEyeY(), p.getZ(), 12, 0.3, 0.2, 0.3, 0.02); bar(p, "drown"); snd(p, SoundEvents.DROWNED_AMBIENT_WATER, 1, 0.8f); }
                }
            }
            case "charge" -> {
                if (e.dash > 0) {
                    e.dash--;
                    if (target != null && e.distanceTo(target) < e.getBbWidth() / 2 + 1.5) {
                        e.dash = 0;
                        e.doHurtTarget(target);
                        shove(target, e.getDeltaMovement().multiply(1, 0, 1).normalize().scale(1.1).add(0, 0.4, 0));
                    }
                } else if (target != null && t % (int) num(v, 100) == 0 && e.onGround() && e.hasLineOfSight(target) && e.distanceTo(target) > 5 && e.distanceTo(target) < 20) {
                    e.lookAt(target, 360, 30);
                    e.setDeltaMovement(target.position().subtract(e.position()).normalize().scale(1.35).add(0, 0.22, 0));
                    e.dash = 16;
                    snd(e, e.def().arch().equals("x776") || e.def().arch().equals("x777") ? SoundEvents.RAVAGER_ROAR : SoundEvents.RAVAGER_STEP, 1.6f, 0.7f);
                }
            }
            case "shoot" -> shoot(e, l, v, t, target);
            case "follow" -> {
                if (t % 20 != 0 || target != null) return;
                ServerPlayer p = nearest(e, 20, false);
                if (p == null) return;
                if (e.distanceTo(p) > num(v, 4)) e.getNavigation().moveTo(p, 1.15); else { e.getNavigation().stop(); e.lookAt(p, 60, 60); }
            }
            case "takes" -> {
                if (t % 5 != 0) return;
                ServerPlayer p = nearest(e, e.getBbWidth() / 2 + 1.0, true);
                if (p != null) take(e, p, v);
            }
            case "relive" -> {
                ServerPlayer p = t % 5 == 0 ? nearest(e, 1.8, false) : null;
                if (p != null) relive(e, p);
            }
            case "thief", "eats" -> {
                if (t % 20 != 0 || e.busy > 0) return;
                List<ItemEntity> in = l.getEntitiesOfClass(ItemEntity.class, e.getBoundingBox().inflate(9), x -> !x.hasPickUpDelay() && (k.equals("thief") || x.getItem().has(DataComponents.FOOD)));
                if (in.isEmpty()) return;
                ItemEntity x = in.get(0);
                if (e.distanceTo(x) > 1.8) { go(e, x.position(), 1.2); return; }
                if (k.equals("thief")) stash(e, x.getItem()); else e.heal(4);
                snd(e, k.equals("thief") ? SoundEvents.ITEM_PICKUP : SoundEvents.GENERIC_EAT, 0.7f, 1);
                x.discard();
            }
            case "snatch" -> {
                if (t % 10 != 0 || e.mem.getList("loot", Tag.TAG_COMPOUND).size() > 0 || e.busy > 0) return;
                ServerPlayer p = nearest(e, 18, true);
                if (p == null || p.getMainHandItem().isEmpty()) return;
                if (e.distanceTo(p) > 2) { e.getNavigation().moveTo(p, 1.3); return; }
                bar(p, "snatch", e.getDisplayName(), p.getMainHandItem().getHoverName());
                stash(e, p.getMainHandItem().copy());
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                snd(e, SoundEvents.ITEM_PICKUP, 1, 0.8f);
                e.setPersistenceRequired();
                e.scare(p.position(), 600);
            }
            case "patient" -> {
                ServerPlayer p = nearest(e, 26, true);
                if (p == null || target != null) { if (target == null) e.waited = 0; return; }
                e.waited++;
                e.getLookControl().setLookAt(p, 60, 60);
                if (t % 20 == 0 && e.distanceTo(p) < 9) e.getNavigation().stop();                               // 先站在那裡看著你
            }
            case "temper" -> {
                if (e.mem.getBoolean("rage")) return;
                ServerPlayer p = nearest(e, 24, true);
                if (p != null && ++e.waited > num(v, 1800)) { e.mem.putBoolean("rage", true); bar(p, "temper", e.getDisplayName()); snd(e, SoundEvents.ENDERMAN_STARE, 1, 0.6f); e.setTarget(p); }
            }
            case "web" -> {
                if (t % 100 != 0 || target == null || e.distanceTo(target) > 12 || !e.hasLineOfSight(target)) return;
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 4), e);
                l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.COBWEB)), target.getX(), target.getY() + 0.8, target.getZ(), 40, 0.4, 0.6, 0.4, 0.05);
                snd(target, SoundEvents.COBWEB_PLACE, 1.4f, 0.7f);
            }
            case "drain" -> {
                if (t % 20 != 0) return;
                for (Player p : l.players()) if (prey(p) && p.distanceTo(e) < 12) {
                    for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof FlashlightItem) s.setDamageValue(Math.min(s.getMaxDamage() - 1, s.getDamageValue() + 25));
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
                    if (t % 60 == 0) { l.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 20, 0.4, 0.7, 0.4, 0.1); if (p.distanceTo(e) < 5 && p.hasLineOfSight(e)) p.hurt(l.damageSources().mobAttack(e), 3); }
                }
            }
            case "burn" -> { if (t % 20 == 0) for (Player p : l.players()) if (prey(p) && !e.isFriend(p) && p.distanceTo(e) < num(v, 2)) p.igniteForSeconds(2); }
            case "rush" -> {   // 傳送者：愈追愈快
                var a = e.getAttribute(e.def().fly() ? Attributes.FLYING_SPEED : Attributes.MOVEMENT_SPEED);
                if (t % 20 == 0 && a != null) a.setBaseValue(target == null ? e.def().spd() * 0.7 : Math.min(e.def().spd() * 2, a.getBaseValue() * 1.08));
            }
            case "push" -> {   // 觸不可及：靠近的東西都會被推開，有時會被推到牆的另一邊
                for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(4), x -> x != e && !x.isSpectator())) {
                    shove(x, x.position().subtract(e.position()).multiply(1, 0, 1).normalize().scale(0.16));
                    if (x.horizontalCollision && t % 40 == 0 && x instanceof ServerPlayer p && r.nextInt(3) == 0) {
                        Vec3 to = p.position().add(p.position().subtract(e.position()).multiply(1, 0, 1).normalize().scale(3));
                        if (l.noCollision(p, p.getBoundingBox().move(to.subtract(p.position())))) { p.teleportTo(to.x, to.y, to.z); bar(p, "push"); }
                    }
                }
            }
            case "spot" -> {   // 有光束的眼睛：被照到就完了
                if (t % 5 != 0) return;
                ServerPlayer p = nearest(e, 22, true);
                if (p == null || !e.hasLineOfSight(p) || e.getViewVector(1).dot(p.getEyePosition().subtract(e.getEyePosition()).normalize()) < 0.88) { e.waited = Math.max(0, e.waited - 2); return; }
                beam(l, e.getEyePosition(), p.getEyePosition(), ParticleTypes.END_ROD, 1.2);
                if (e.waited == 0) bar(p, "spot");
                if ((e.waited += 5) >= 45 && target == null) { e.waited = 0; e.setTarget(p); snd(e, SoundEvents.WARDEN_NEARBY_CLOSEST, 2, 1); }
            }
            case "fearme" -> {
                if (t % 40 == 0) for (BackroomsEntity b : l.getEntitiesOfClass(BackroomsEntity.class, e.getBoundingBox().inflate(9), b -> b != e && b.def().hostile() && !(b instanceof BossEntity) && b.def().n() != e.def().n())) b.scare(e.position(), 60);
            }
            case "box" -> {   // Photoshop：黑邊的裁切框
                if (t % 8 != 0 || nearest(e, 7, false) == null || e.isCalm()) return;
                DustParticleOptions ink = new DustParticleOptions(new org.joml.Vector3f(0, 0, 0), 0.8f);
                for (int i = 0; i <= 8; i++) for (int s = 0; s < 4; s++) {
                    double a = -1.7 + i * 3.4 / 8, x = s < 2 ? a : s == 2 ? -1.7 : 1.7, z = s < 2 ? (s == 0 ? -1.7 : 1.7) : a;
                    l.sendParticles(ink, e.getX() + x, e.getY() + 0.05, e.getZ() + z, 1, 0, 0, 0, 0);
                    l.sendParticles(ink, e.getX() + x, e.getY() + 2.4, e.getZ() + z, 1, 0, 0, 0, 0);
                }
            }
            case "flash" -> { if (t % 10 == 0) e.setGlowingTag(nearest(e, 12, false) != null || e.hurtTime > 0); }
            case "leap" -> {
                if (t % 50 == 0 && e.onGround() && r.nextBoolean()) e.setDeltaMovement(e.getViewVector(1).multiply(1, 0, 1).normalize().scale(0.35).add(0, 0.75, 0));
            }
            case "talks" -> {   // 會自己開口
                if (t % 20 != 0 || r.nextInt((int) num(v, 20)) != 0 || target != null) return;
                ServerPlayer p = nearest(e, 7, false);
                if (p != null && p.hasLineOfSight(e)) speak(e, p, line(e));
            }
            case "auto" -> {
                ServerPlayer p = t % 40 == 0 && e.leadWho == null ? nearest(e, 9, false) : null;
                if (p != null && Obj.cooling(p, "auto_guide") == 0) { Obj.cool(p, "auto_guide", 3600); startLead(e, p, e.def().tr().get("guide")); }
            }
            case "duo" -> {   // 落單就逃；成群就不怕
                if (t % 40 == 0 && l.getEntitiesOfClass(BackroomsEntity.class, e.getBoundingBox().inflate(12), b -> b.def().n() == e.def().n()).size() < 2) {
                    ServerPlayer p = nearest(e, 10, false);
                    if (p != null) e.scare(p.position(), 60);
                }
            }
            default -> { }
        }
    }

    // ---------------- 一項一項 ----------------

    private static void burrow(BackroomsEntity e, ServerLevel l, int t, LivingEntity target) {
        if (e.getLook().equals("under")) {
            ServerPlayer p = nearest(e, 22, true);
            if (p == null || p.hasEffect(ModEffects.REPELLENT)) { e.waited = 0; return; }
            if (t % 10 == 0) e.getNavigation().moveTo(p, 0.9);
            BlockState ground = l.getBlockState(e.blockPosition().below());
            boolean below = p.position().subtract(e.position()).horizontalDistance() < 2.2 && Math.abs(p.getY() - e.getY()) < 2;
            if (!ground.isAir() && (t % 6 == 0 || below && t % 2 == 0)) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), e.getX(), e.getY() + 0.1, e.getZ(), 6, 0.5, 0.05, 0.5, 0.02);
            e.waited = below ? e.waited + 1 : Math.max(0, e.waited - 1);
            if (e.waited == 40) { bar(p, "burrow"); snd(e, SoundEvents.WARDEN_DIG, 0.8f, 0.7f); }
            if (e.waited > 110 + e.getId() % 70) {                  // 在同一個地方站了 5～9 秒
                e.waited = 0;
                e.setLook("");
                e.up = 220;
                snd(e, SoundEvents.WARDEN_EMERGE, 1.4f, 1.3f);
                if (!ground.isAir()) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), e.getX(), e.getY() + 0.5, e.getZ(), 80, 0.7, 0.6, 0.7, 0.2);
                e.doHurtTarget(p);
                shove(p, new Vec3(0, 0.55, 0));
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3), e);
                e.setTarget(p);
            }
        } else if (--e.up <= 0 && e.onGround() && !l.getBlockState(e.blockPosition().below()).isAir()) {
            e.setLook("under");
            e.setTarget(null);
            snd(e, SoundEvents.WARDEN_DIG, 1, 1.2f);
        }
    }

    /**
     * 披著別人的皮。wear：竊皮者；human：一開始就裝成人；self：學最近的人的樣子（鬼伴）。
     * 走過來、跟你說話；靠得夠近，或你一轉身，就不裝了。
     */
    private static void disguise(BackroomsEntity e, ServerLevel l, String mode, int t) {
        if (mode.equals("self")) {
            if (e.getLook().isEmpty() && !e.mem.getBoolean("rage")) { ServerPlayer p = nearest(e, 40, false); if (p != null) e.setLook("p:" + p.getUUID()); }
            return;
        }
        long full = e.mem.getLong("full");
        if (full > 0) {                                             // 吃飽了：穿著那個人的皮到處走，二十四小時後皮就消化完了
            if (Obj.now(l) < full) { if (t % 40 == 0 && e.getTarget() instanceof Player && e.getLastHurtByMob() == null) e.setTarget(null); return; }
            e.mem.remove("full");
            e.mem.remove("victim");
            e.setLook("");
            e.setCustomName(null);
            puff(e, ParticleTypes.FALLING_WATER, 40, 0);
        }
        if (!e.getLook().startsWith("p:")) return;
        ServerPlayer p = nearest(e, 28, true);
        if (p == null) { e.waited = 0; return; }
        double dist = e.distanceTo(p);
        if (t % 20 == 0) {
            if (dist > 3) e.getNavigation().moveTo(p, 0.72); else e.getNavigation().stop();
            e.getLookControl().setLookAt(p, 60, 60);
            if (dist < 12 && p.hasLineOfSight(e) && e.getRandom().nextInt(7) == 0) speak(e, p, line(e));
        }
        if (dist < 6) e.waited++;
        boolean turned = dist < 5 && !gazes(p, e, 0.1) && e.waited > 60;
        if (turned || dist < 2.6 && e.waited > 120 || e.waited > 400) reveal(e, p);
    }

    static void reveal(BackroomsEntity e, LivingEntity by) {
        if (e.getLook().isEmpty() || e.getLook().equals("under")) return;
        boolean stolen = e.mem.getLong("full") > 0;
        e.setLook("");
        e.waited = 0;
        e.mem.remove("full");
        if (stolen) e.setCustomName(null);
        puff(e, ParticleTypes.POOF, 14, 0.03);
        snd(e, SoundEvents.SLIME_BLOCK_BREAK, 1.3f, 0.5f);
        snd(e, SoundEvents.ENDERMAN_STARE, 0.8f, 1.5f);
        if (by instanceof ServerPlayer p) {
            Sanity.add(p, -8);
            bar(p, e.def().n() == 10 ? "skin" : "reveal", e.getDisplayName());
        }
        e.setTarget(by);
    }

    private static void gaze(BackroomsEntity e, ServerLevel l, String v, int t) {
        if (t % 10 != 0) return;
        for (Player q : l.players()) {
            if (!(q instanceof ServerPlayer p) || !prey(p) || e.isFriend(p) || p.distanceTo(e) > 24 || !gazes(p, e, 0.95)) continue;
            switch (v) {
                case "nausea" -> Obj.fx(p, MobEffects.CONFUSION, 8, 0);
                case "blind" -> { Obj.fx(p, MobEffects.BLINDNESS, 5, 0); if (t % 40 == 0) bar(p, "gaze.blind"); }
                case "burn" -> { p.igniteForSeconds(2); if (t % 40 == 0) bar(p, "gaze.burn"); }
                case "bones" -> {
                    if (p.distanceTo(e) > 14) continue;
                    Obj.fx(p, MobEffects.WEAKNESS, 8, 1); Obj.fx(p, MobEffects.MOVEMENT_SLOWDOWN, 4, 2);
                    if (t % 40 == 0) { p.hurt(l.damageSources().magic(), 3); bar(p, "gaze.bones"); snd(p, SoundEvents.SKELETON_HURT, 1, 0.6f); }
                }
                case "headache" -> { Obj.fx(p, MobEffects.CONFUSION, 6, 0); Sanity.add(p, -1); if (t % 60 == 0) bar(p, "gaze.headache"); }
                case "hypnosis" -> { Obj.fx(p, MobEffects.MOVEMENT_SLOWDOWN, 2, 2); shove(p, e.position().subtract(p.position()).normalize().scale(0.12)); if (t % 60 == 0) bar(p, "gaze.hypnosis"); }
                default -> { }
            }
        }
    }

    private static void warn(BackroomsEntity e, ServerLevel l, int t) {
        if (t % 20 != 0) return;
        ServerPlayer p = nearest(e, 20, false);
        if (p == null) return;
        double d = 99;
        for (BackroomsEntity b : l.getEntitiesOfClass(BackroomsEntity.class, p.getBoundingBox().inflate(30), b -> b.isAlive() && b.def().hostile())) d = Math.min(d, b.distanceTo(p));
        if (d < 30) {
            float near = (float) (1 - d / 30);
            snd(e, SoundEvents.PHANTOM_FLAP, 0.4f + near * 1.6f, 0.8f + near);
            if (near > 0.4f) snd(e, SoundEvents.NOTE_BLOCK_BELL.value(), near * 1.5f, 0.6f + near * 1.2f);
            bar(p, near > 0.6f ? "warn.now" : near > 0.3f ? "warn.near" : "warn.far");
            e.mem.putBoolean("danger", true);
        } else if (e.mem.getBoolean("danger")) {
            e.mem.putBoolean("danger", false);
            l.sendParticles(ParticleTypes.FIREWORK, e.getX(), e.getY(), e.getZ(), 60, 0.5, 0.5, 0.5, 0.12);
            snd(e, SoundEvents.FIREWORK_ROCKET_BLAST, 1, 1.2f);
            snd(e, SoundEvents.VILLAGER_CELEBRATE, 1, 1.4f);
            bar(p, "warn.safe");
        }
    }

    static void beam(ServerLevel l, Vec3 a, Vec3 b, ParticleOptions o, double step) {
        Vec3 d = b.subtract(a);
        int n = (int) (d.length() / step);
        for (int i = 1; i < n; i++) { Vec3 q = a.add(d.scale((double) i / n)); l.sendParticles(o, q.x, q.y, q.z, 1, 0, 0, 0, 0); }
    }

    private static void shoot(BackroomsEntity e, ServerLevel l, String v, int t, LivingEntity target) {
        if (target == null) return;
        int wait = v.equals("beam") ? 90 : v.equals("gun") ? 30 : 70;
        double dist = e.distanceTo(target);
        if (dist > 24 || dist < 3 || !e.hasLineOfSight(target)) return;
        if (v.equals("beam") && t % wait == wait - 20) { beam(l, e.getEyePosition(), target.getEyePosition(), ParticleTypes.ELECTRIC_SPARK, 0.8); snd(e, SoundEvents.BEACON_POWER_SELECT, 1.4f, 1.6f); }
        if (t % wait != 0) return;
        if (v.equals("beam")) {
            beam(l, e.getEyePosition(), target.getEyePosition(), ParticleTypes.END_ROD, 0.25);
            target.hurt(l.damageSources().mobAttack(e), e.def().dmg() * 0.45f);
            snd(e, SoundEvents.FIREWORK_ROCKET_BLAST, 1.5f, 0.6f);
            return;
        }
        Arrow a = new Arrow(l, e, new ItemStack(Items.ARROW), null);
        a.setPos(e.getX(), e.getEyeY() - 0.1, e.getZ());
        Vec3 d = target.getEyePosition().subtract(a.position());
        a.shoot(d.x, d.y + d.horizontalDistance() * (v.equals("gun") ? 0.03 : 0.12), d.z, v.equals("gun") ? 2.8f : 1.7f, 5);
        a.setBaseDamage(e.def().dmg() / (v.equals("gun") ? 7.5 : 4.5));
        a.pickup = AbstractArrow.Pickup.DISALLOWED;
        a.setSilent(v.equals("gun"));
        l.addFreshEntity(a);
        snd(e, v.equals("gun") ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.CROSSBOW_SHOOT, v.equals("gun") ? 0.5f : 1, v.equals("gun") ? 2 : 0.9f);
    }

    private static void take(BackroomsEntity e, ServerPlayer p, String to) {
        snd(p, SoundEvents.PORTAL_TRIGGER, 0.5f, 1.6f);
        bar(p, "takes");
        e.discard();
        if (to.isEmpty()) Noclip.randomJump(p); else Noclip.travel(p, Obj.level("level_" + to), Noclip.Mode.NOCLIP);
    }

    private static void relive(BackroomsEntity e, ServerPlayer p) {
        ArrayDeque<Moment> q = PAST.get(p.getUUID());
        if (q == null || q.isEmpty() || q.peekFirst().level != p.level().dimension()) return;
        Moment m = q.peekFirst();
        puff(e, ParticleTypes.REVERSE_PORTAL, 60, 0.2);
        e.discard();
        p.teleportTo(m.at.x, m.at.y, m.at.z);
        p.setHealth(Math.max(1, m.hp));
        p.getFoodData().setFoodLevel(m.food);
        q.clear();
        bar(p, "relive");
        snd(p, SoundEvents.BELL_RESONATE, 1, 1.6f);
    }

    private static void stash(BackroomsEntity e, ItemStack s) {
        ListTag loot = e.mem.getList("loot", Tag.TAG_COMPOUND);
        if (loot.size() < 27 && !s.isEmpty()) loot.add(s.save(e.registryAccess()));
        e.mem.put("loot", loot);
    }

    // ---------------- 帶路、跟隨 ----------------

    static void startLead(BackroomsEntity e, ServerPlayer p, String what) {
        ServerLevel l = p.serverLevel();
        BlockPos to = "exit".equals(what) ? Obj.nearestExit(l, p.blockPosition())
                : Obj.nearestBlock(l, p.blockPosition(), 6, s -> s.is(Blocks.CHEST) || s.is(Blocks.BARREL) || s.is(dev.backrooms.ModBlocks.LOOSE_ITEM.get()));
        if (to == null) { bar(p, "guide.none", e.getDisplayName()); return; }
        e.leadWho = p.getUUID();
        e.leadTo = to;
        e.waited = 0;
        e.setPersistenceRequired();
        bar(p, "guide." + ("exit".equals(what) ? "exit" : "chest"), e.getDisplayName(), Obj.arrow(p, to));
    }

    private static void lead(BackroomsEntity e, ServerLevel l, int t) {
        if (e.leadWho == null || t % 20 != 0) return;
        if (!(l.getPlayerByUUID(e.leadWho) instanceof ServerPlayer p) || ++e.waited > 240 || p.blockPosition().distSqr(e.leadTo) < 20) { e.leadWho = null; return; }
        Vec3 at = Vec3.atBottomCenterOf(e.leadTo);
        if (e.distanceTo(p) > 14) e.getNavigation().moveTo(p, 1.3);
        else {   // 走在前面幾步
            Vec3 d = at.subtract(p.position());
            go(e, d.length() < 10 ? at : p.position().add(d.normalize().scale(8)), 1.15);
        }
        if (t % 40 == 0) Obj.bar(p, "guide.follow", Obj.arrow(p, e.leadTo));
    }

    private static void friend(BackroomsEntity e, int t) {
        if (t % 20 != 0 || !e.mem.hasUUID("friend") || e.leadWho != null || e.getTarget() != null) return;
        if (!(e.level().getPlayerByUUID(e.mem.getUUID("friend")) instanceof ServerPlayer p) || p.isSpectator()) return;
        double d = e.distanceTo(p);
        if (d > 22) blink(e, p.position().add(1.5, 0, 1.5), true);
        else if (d > 5) e.getNavigation().moveTo(p, 1.3);
    }

    // ---------------- 打與被打 ----------------

    static void hit(BackroomsEntity e, LivingEntity le) {
        if (e.has("memory") && le instanceof ServerPlayer p) { p.giveExperienceLevels(-1); Sanity.add(p, -4); bar(p, "memory"); }
        if (e.has("dental")) { Obj.fx(le, MobEffects.DIG_SLOWDOWN, 10, 1); Obj.fx(le, MobEffects.HUNGER, 10, 2); }
        if (e.has("throw")) shove(le, new Vec3(0, 0.75, 0).add(le.position().subtract(e.position()).normalize().scale(0.6)));
        if (e.has("root")) Obj.fx(le, MobEffects.MOVEMENT_SLOWDOWN, 3, 6);
        if (e.has("infect")) { Obj.fx(le, MobEffects.HUNGER, 20, 1); Obj.fx(le, MobEffects.WEAKNESS, 20, 0); }
        if (e.has("blind")) Obj.fx(le, MobEffects.BLINDNESS, 6, 0);
    }

    /** 回傳實際傷害；負數 = 完全擋下。 */
    static float hurt(BackroomsEntity e, DamageSource src, float amount) {
        Entity by = src.getEntity();
        if (src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
        if (e.getLook().equals("under")) return -1;
        if (e.has("armor")) amount *= (float) e.num("armor", 0.3);
        if (amount <= 0) { if (by instanceof Player p) bar(p, "armor"); return -1; }
        if (by instanceof ServerPlayer p) {
            if (!e.def().hostile() && e.getTarget() != p && e.getLook().isEmpty()) Obj.pd(p).putLong("guilt", Obj.now(p.level()) + 12000);
            if (e.has("shock") && src.isDirect() && (p.getMainHandItem().getItem() instanceof TieredItem ti && ti.getTier() != net.minecraft.world.item.Tiers.WOOD && ti.getTier() != net.minecraft.world.item.Tiers.STONE)) {
                p.hurt(e.level().damageSources().lightningBolt(), 5);
                Obj.fx(p, MobEffects.MOVEMENT_SLOWDOWN, 3, 3);
                bar(p, "shock");
                snd(p, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.7f, 1.6f);
            }
            if (e.isFriend(p)) e.mem.remove("friend");
        }
        if (e.getLook().startsWith("p:") && !e.def().tr().getOrDefault("disguise", "").equals("self")) {
            if (e.def().n() == 10) {                                // 血液透明，趕快逃開
                puff(e, ParticleTypes.SPLASH, 40, 0.1);
                puff(e, ParticleTypes.DRIPPING_WATER, 20, 0);
                if (by instanceof Player p) p.sendSystemMessage(Component.translatable("backrooms.e.clear_blood").withStyle(net.minecraft.ChatFormatting.AQUA));
            }
            if (by instanceof LivingEntity le) reveal(e, le);
        }
        if (e.has("temper") && by instanceof Player) e.mem.putBoolean("rage", true);
        return amount;
    }

    static void killed(BackroomsEntity e, Entity dead) {
        if (!(dead instanceof ServerPlayer p) || !(e.level() instanceof ServerLevel l)) return;
        if (e.def().tr().getOrDefault("disguise", "").equals("wear")) {                                          // 竊皮：從此穿著你的皮
            e.setLook("p:" + p.getUUID());
            e.mem.putLong("full", Obj.now(l) + 24000);
            e.mem.putUUID("victim", p.getUUID());
            e.mem.putString("victim_name", p.getGameProfile().getName());
            e.setCustomName(Component.literal(p.getGameProfile().getName()));
            e.setPersistenceRequired();
            e.setTarget(null);
            snd(e, SoundEvents.SLIME_BLOCK_PLACE, 1.5f, 0.5f);
            p.sendSystemMessage(Component.translatable("backrooms.e.stolen").withStyle(net.minecraft.ChatFormatting.DARK_RED));
        }
        if (e.has("convert")) {                                                                                    // 派對客：你也來派對
            BackroomsEntity b = dev.backrooms.ModEntities.MOBS.get(67).get().create(l);
            if (b == null) return;
            b.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
            b.setCustomName(Component.literal(p.getGameProfile().getName() + " =)"));
            b.setPersistenceRequired();
            l.addFreshEntity(b);
            p.sendSystemMessage(Component.translatable("backrooms.e.party").withStyle(net.minecraft.ChatFormatting.YELLOW));
        }
    }

    static void died(BackroomsEntity e, ServerLevel l) {
        for (Tag x : e.mem.getList("loot", Tag.TAG_COMPOUND)) ItemStack.parse(e.registryAccess(), x).ifPresent(e::spawnAtLocation);
        e.mem.remove("loot");
        if (e.mem.hasUUID("victim")) {                               // 把皮拿回來
            ItemStack s = new ItemStack(Items.PLAYER_HEAD);
            Player v = l.getServer().getPlayerList().getPlayer(e.mem.getUUID("victim"));
            if (v != null) s.set(DataComponents.PROFILE, new ResolvableProfile(v.getGameProfile()));
            s.set(DataComponents.CUSTOM_NAME, Component.translatable("backrooms.e.skin_item", e.mem.getString("victim_name")));
            e.spawnAtLocation(s);
        }
    }

    // ---------------- 右鍵 ----------------

    /** 回傳 true = 已經處理。 */
    static boolean use(BackroomsEntity e, ServerPlayer p, ItemStack held) {
        var tr = e.def().tr();
        int n = e.def().n();
        if (e.getLook().startsWith("p:") && !e.def().hostile()) return false;
        boolean angry = e.getTarget() == p;                // 正在追你的時候，只有餵牠、給牠東西有用
        for (var en : tr.entrySet()) {
            String v = en.getValue();
            if (angry && !en.getKey().equals("tame") && !en.getKey().equals("bribe")) continue;
            switch (en.getKey()) {
                case "takes" -> { take(e, p, v); return true; }
                case "tame" -> {
                    boolean ok = v.equals("food") ? held.has(DataComponents.FOOD) : v.equals("almond") ? Obj.is(held, "almond_water") : held.is(Obj.item(v));
                    if (!ok || e.isFriend(p)) break;
                    if (!p.isCreative()) held.shrink(1);
                    e.mem.putUUID("friend", p.getUUID());
                    e.calm(40);
                    e.setPersistenceRequired();
                    puff(e, ParticleTypes.HEART, 8, 0.05);
                    snd(e, SoundEvents.GENERIC_EAT, 1, 1.2f);
                    bar(p, "tame", e.getDisplayName());
                    if (n == 220) startLead(e, p, "exit");
                    return true;
                }
                case "bribe" -> {
                    if (held.isEmpty()) break;
                    if (!p.isCreative()) held.shrink(1);
                    e.calm(12000);
                    puff(e, ParticleTypes.HAPPY_VILLAGER, 12, 0.05);
                    bar(p, "bribe", e.getDisplayName());
                    return true;
                }
                case "pet" -> {
                    if (!held.isEmpty()) break;
                    puff(e, ParticleTypes.HEART, 3, 0.05);
                    snd(e, n == 84 ? SoundEvents.WOLF_WHINE : SoundEvents.CAT_PURR, 1, 1);
                    if (Obj.cooling(p, "pet") == 0) { Obj.cool(p, "pet", 1200); Sanity.add(p, 6); }
                    if (v.equals("scratch") && e.getRandom().nextInt(3) == 0) { p.hurt(e.level().damageSources().mobAttack(e), 1); snd(e, SoundEvents.CAT_HISS, 1, 1); bar(p, "scratch", e.getDisplayName()); }
                    else if (!v.isEmpty() && !v.equals("scratch")) {      // 拉斯普京：摸著摸著，手陷進毛裡，然後是整個人
                        if (e.mem.getInt("pets") < 2) { e.mem.putInt("pets", e.mem.getInt("pets") + 1); bar(p, "fur"); }
                        else { e.mem.putInt("pets", 0); Noclip.travel(p, Obj.level("level_" + v), Noclip.Mode.NOCLIP); }
                    }
                    return true;
                }
                case "guide" -> { if (e.leadWho == null) { startLead(e, p, v); if (e.leadWho != null) { if (e.def().talk()) speak(e, p, line(e)); return true; } } }
                case "trade" -> { return dev.backrooms.obj.Shops.open(p, v); }
                case "ride" -> { if (!p.isShiftKeyDown() && e.getPassengers().isEmpty()) { p.startRiding(e); return true; } }
                case "heal" -> {
                    if (Obj.cooling(p, "heal_" + n) > 0 || p.getHealth() >= p.getMaxHealth()) break;
                    Obj.cool(p, "heal_" + n, 6000);
                    p.heal((float) num(v, 8));
                    puff(e, ParticleTypes.HEART, 5, 0.05);
                    bar(p, "heal", e.getDisplayName());
                    return true;
                }
                case "gift" -> {
                    if (Obj.cooling(p, "gift_" + n) > 0) break;
                    Obj.cool(p, "gift_" + n, Obj.DAY);
                    String[] g = v.split(",");
                    String[] one = g[e.getRandom().nextInt(g.length)].split("\\*");
                    ItemStack s = Obj.stack(one[0], one.length > 1 ? Integer.parseInt(one[1]) : 1);
                    bar(p, "gift", e.getDisplayName(), s.getHoverName());
                    Obj.give(p, s);
                    if (e.def().talk()) speak(e, p, line(e));
                    return true;
                }
                case "vend" -> {
                    if (!Obj.is(held, "almond_water") && !held.is(Items.IRON_INGOT) && !held.is(Items.GOLD_NUGGET)) { bar(p, "vend.pay"); return true; }
                    if (!p.isCreative()) held.shrink(1);
                    Item3 g = VEND[e.getRandom().nextInt(VEND.length)];
                    Obj.give(p, new ItemStack(g.item, g.n));
                    Sanity.add(p, -5);
                    snd(e, SoundEvents.DISPENSER_DISPENSE, 1, 0.7f);
                    speak(e, p, line(e));
                    return true;
                }
                case "game" -> {
                    if (Obj.cooling(p, "game_" + n) > 0) break;
                    Obj.cool(p, "game_" + n, 2400);
                    boolean win = e.getRandom().nextInt(5) < 3;
                    speak(e, p, line(e));
                    if (win) { ItemStack s = Obj.stack(new String[]{"almond_water", "battery", "minecraft:golden_carrot", "minecraft:pumpkin_pie", "minecraft:diamond"}[e.getRandom().nextInt(5)], 1); bar(p, "game.win", s.getHoverName()); Obj.give(p, s); snd(p, SoundEvents.PLAYER_LEVELUP, 1, 1.3f); }
                    else { bar(p, "game.lose"); p.hurt(e.level().damageSources().magic(), 4); Sanity.add(p, -4); snd(p, SoundEvents.VILLAGER_NO, 1, 0.8f); }
                    return true;
                }
                case "ideas" -> {
                    if (Obj.cooling(p, "ideas") > 0) break;
                    Obj.cool(p, "ideas", 600);
                    speak(e, p, line(e));
                    switch (e.getRandom().nextInt(5)) { case 0 -> Obj.fx(p, MobEffects.LUCK, 120, 1); case 1 -> Obj.fx(p, MobEffects.JUMP, 30, 2); case 2 -> Obj.fx(p, MobEffects.DIG_SPEED, 60, 0); case 3 -> Obj.fx(p, MobEffects.LEVITATION, 3, 0); default -> Obj.fx(p, MobEffects.CONFUSION, 6, 0); }
                    return true;
                }
                case "eat" -> {
                    if (Obj.cooling(p, "eat") > 0) { bar(p, "eat.later"); return true; }
                    Obj.cool(p, "eat", 2400);
                    p.getFoodData().eat(5, 0.4f);
                    snd(p, SoundEvents.GENERIC_EAT, 1, 0.8f);
                    bar(p, "eat");
                    return true;
                }
                case "lift" -> { Obj.fx(p, MobEffects.LEVITATION, 4, 1); Obj.fx(p, MobEffects.SLOW_FALLING, 20, 0); puff(e, ParticleTypes.ENCHANT, 40, 0.5); bar(p, "lift", e.getDisplayName()); return true; }
                case "joke" -> { speak(e, p, line(e)); if (Obj.cooling(p, "joke") == 0) { Obj.cool(p, "joke", 600); Sanity.add(p, e.getRandom().nextInt(4) == 0 ? -3 : 5); } return true; }
                case "pickup" -> {                                    // 生物槍：撿起來，它的根就扎進手裡
                    ItemStack s = new ItemStack(Items.CROSSBOW);
                    var en2 = p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
                    s.enchant(en2.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.QUICK_CHARGE), 3);
                    s.enchant(en2.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PIERCING), 2);
                    s.set(DataComponents.CUSTOM_NAME, e.getType().getDescription().copy());
                    Obj.give(p, s); Obj.give(p, new ItemStack(Items.ARROW, 12));
                    p.hurt(e.level().damageSources().cactus(), 6);
                    Obj.fx(p, MobEffects.WITHER, 5, 0);
                    Sanity.add(p, -8);
                    bar(p, "pickup");
                    e.discard();
                    return true;
                }
                default -> { }
            }
        }
        return false;
    }

    private record Item3(net.minecraft.world.item.Item item, int n) {}
    private static final Item3[] VEND = {new Item3(Items.COOKED_PORKCHOP, 2), new Item3(Items.ROTTEN_FLESH, 3), new Item3(Items.BONE, 4), new Item3(Items.LEATHER, 2), new Item3(Items.BREAD, 2), new Item3(Items.STRING, 4)};

    private Traits() {}
}
