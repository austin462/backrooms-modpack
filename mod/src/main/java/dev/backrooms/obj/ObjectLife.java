package dev.backrooms.obj;

import static dev.backrooms.obj.Obj.*;

import dev.backrooms.BackroomsMod;
import dev.backrooms.Levels;
import dev.backrooms.ModEffects;
import dev.backrooms.ModEntities;
import dev.backrooms.Noclip;
import dev.backrooms.Sanity;
import dev.backrooms.block.LooseItemBlock;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.item.ObjectItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 物品在玩家身上留下的事：延遲的副作用、穿戴、會自己出現的東西、死亡與掉落。 */
@EventBusSubscriber(modid = BackroomsMod.MODID)
public final class ObjectLife {
    // ---------- 現實清新劑 ----------
    private record Calm(net.minecraft.resources.ResourceKey<Level> dim, Vec3 at, long until) {}
    private static final List<Calm> CALM = new ArrayList<>();

    public static void freshen(ServerLevel l, Vec3 at, int ticks) { CALM.add(new Calm(l.dimension(), at, now(l) + ticks)); }

    public static boolean calmed(ServerLevel l, Vec3 at) {
        CALM.removeIf(c -> c.until < now(l));
        return CALM.stream().anyMatch(c -> c.dim == l.dimension() && c.at.distanceTo(at) < 7);
    }

    // ---------- 狀態查詢 ----------
    public static boolean dulled(Player p) { return !p.level().isClientSide && pd(p).getLong("royal_dull") > now(p.level()); }

    public static boolean scarab(Player p) { return pd(p).getLong("scarab_until") > now(p.level()); }

    public static void scarabEnd(ServerPlayer p) { pd(p).putLong("scarab_until", 0); cool(p, "scarab", 2 * HOUR); }

    /** 身邊還有另一份皇家口糧時，忍不住吃掉。 */
    public static void crave(ServerPlayer p, ItemStack s) {
        say(p, "royal.cannot_resist");
        ItemStack one = s.copyWithCount(1);
        s.shrink(1);
        one.getItem().finishUsingItem(one, p.level(), p);
    }

    // ---------- 紙片人斯坦利 ----------
    private static final net.minecraft.resources.ResourceLocation FLAT = BackroomsMod.id("flat");

    public static void flatten(ServerPlayer p, int sec) {
        var a = p.getAttribute(Attributes.SCALE);
        if (a == null) return;
        a.removeModifier(FLAT);
        a.addTransientModifier(new AttributeModifier(FLAT, -0.88, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        BlockPos b = p.blockPosition();   // 貼到最近的平面上
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL)
            for (int i = 1; i <= 4; i++) if (p.level().getBlockState(b.relative(d, i)).isSolid()) {
                Vec3 v = Vec3.atBottomCenterOf(b.relative(d, i - 1)).add(d.getStepX() * 0.4, 0, d.getStepZ() * 0.4);
                p.teleportTo(v.x, p.getY(), v.z);
                later(p, sec * SEC, "unflat");
                return;
            }
        later(p, sec * SEC, "unflat");
    }

    /** 變回來的時候如果還在縫裡，就會被擠死。 */
    private static void unflatten(ServerPlayer p) {
        var a = p.getAttribute(Attributes.SCALE);
        if (a == null || !a.hasModifier(FLAT)) return;
        a.removeModifier(FLAT);
        p.refreshDimensions();
        var box = p.getDimensions(net.minecraft.world.entity.Pose.CROUCHING).makeBoundingBox(p.position()).deflate(0.05);
        if (!p.level().noBlockCollision(p, box)) { say(p, "candy.squashed"); p.hurt(p.damageSources().inWall(), 1000); }
    }

    // ---------- 收音機：沒人看著時會消失，過一陣子在別處出現 ----------
    public static void radioLeaves(ServerPlayer p) { cool(p, "radio", HOUR + p.getRandom().nextInt(6 * HOUR)); }

    private static void radioAppears(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        Vec3 back = p.position().subtract(p.getLookAngle().multiply(1, 0, 1).normalize().scale(3));
        BlockPos b = BlockPos.containing(back.x, p.getY() + 0.1, back.z);
        if (!l.getBlockState(b).isAir() || !l.getBlockState(b.below()).isSolid()) return;
        LooseItemBlock.place(l, b, stack("object_77", 1), false);
        pd(p).putLong("radio_at", b.asLong());
        cool(p, "radio", 6 * HOUR);
        l.playSound(null, b, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.RECORDS, 0.6f, 0.7f);
    }

    /** 時之神格歸零：記憶被改寫。經歷過的層級數、座標都變得不可信。 */
    public static void mandela(ServerPlayer p) {
        fx(p, MobEffects.BLINDNESS, 6, 0);
        fx(p, MobEffects.CONFUSION, 20, 0);
        sanity(p, -50);
        say(p, "apotheosis.zero");
        CompoundTag home = pd(p).getCompound("berry_home");
        if (home.contains("dim")) { savePos(home, "x", p); pd(p).put("berry_home", home.getCompound("x")); }   // 漿果「記得」的是另一個地方
        p.setExperienceLevels(p.getRandom().nextInt(Math.max(1, p.experienceLevel + 5)));
    }

    // =====================================================================================
    //  每 tick / 每秒
    // =====================================================================================
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post ev) {
        if (!(ev.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
        runQueue(p);
        Visits.tick(p);
        if (p.tickCount % 20 == 0) second(p);
    }

    private static void runQueue(ServerPlayer p) {
        ListTag q = pd(p).getList("queue", Tag.TAG_COMPOUND);
        if (q.isEmpty()) return;
        long now = now(p.level());
        List<CompoundTag> due = new ArrayList<>();
        q.removeIf(t -> { if (((CompoundTag) t).getLong("t") > now) return false; due.add((CompoundTag) t); return true; });
        for (CompoundTag t : due) fire(p, t.getString("k"), t);
    }

    private static void second(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        RandomSource r = p.getRandom();
        CompoundTag d = pd(p);
        long now = now(l);
        boolean inside = Levels.isBackrooms(l.dimension());
        Props.around(p);
        wear(p);

        if (scarab(p)) {   // 聖甲蟲：整整一分鐘的藍光與嗡鳴
            for (LivingEntity e : near(l, p.position(), 14, e -> e instanceof BackroomsEntity b && b.def().hostile())) {
                BackroomsEntity b = (BackroomsEntity) e;
                if (b.def().dark() || isEntity(e, 3)) b.stutter(3 * SEC); else b.scare(p.position(), 60);
            }
            l.sendParticles(ParticleTypes.GLOW, p.getX(), p.getY() + 1.4, p.getZ(), 12, 0.6, 0.6, 0.6, 0.02);
            if (now % 40 < 20) sound(p, SoundEvents.BEE_LOOP, 0.8f, 0.5f);
            if (d.getLong("scarab_until") - now <= 20) { scarabEnd(p); say(p, "scarab.end"); }
        }
        // 熄滅後 2–4 分鐘，實體仍然不敢靠近
        if (d.getLong("heluum_off") > 0 && now - d.getLong("heluum_off") < 180 * SEC)
            for (LivingEntity e : near(l, p.position(), 9, Obj::hostile)) if (e instanceof BackroomsEntity b) b.scare(p.position(), 60);
        // 精神紐帶：跟戴著小帽子的刺劍水母說話
        if (now % 300 < 20) for (LivingEntity e : near(l, p.position(), 10, e -> e.getPersistentData().getBoolean("backrooms_link"))) {
            int mood = e.getHealth() < e.getMaxHealth() * 0.5 ? 2 : Sanity.get(p) < 30 ? 3 : r.nextInt(3) == 0 ? 4 : 1;
            say(p, "link.mood." + mood);
            break;
        }
        if (p.hasEffect(ModEffects.CLARITY)) { sanity(p, 0.5f); p.removeEffect(MobEffects.DARKNESS); p.removeEffect(MobEffects.CONFUSION); }
        if (d.getBoolean("letter_read") && Sanity.get(p) < 60) sanity(p, 0.12f);   // 信：情緒永久改善
        if (d.getInt("super_n") >= 7) {   // 超級杏仁水喝了很多天：持續癒合、灼傷碰到的敵意實體
            if (now % 100 < 20) p.heal(1);
            for (LivingEntity e : near(l, p.position(), 1.8, Obj::hostile)) e.hurt(p.damageSources().magic(), 20);
        }
        if (d.getInt("marsh") > 0 && now - d.getLong("marsh_t") > 40 * 60 * SEC) d.putInt("marsh", 0);

        if (!inside || p.isCreative() || p.isSpectator()) return;
        String lv = l.dimension().location().getPath();
        // ---- 會自己出現的物品 ----
        if (Sanity.get(p) < 10 && p.getHealth() <= 8 && !d.getBoolean("letter_given") && r.nextInt(12) == 0) {
            d.putBoolean("letter_given", true);
            give(p, stack("object_55", 1));
            say(p, "letter.appear");
        }
        if (cooling(p, "radio") == 0 && r.nextInt(lv.equals("level_2") ? 900 : 5400) == 0) radioAppears(p);
        if (d.contains("radio_at")) {   // 沒人看著的收音機
            BlockPos b = BlockPos.of(d.getLong("radio_at"));
            Vec3 to = Vec3.atCenterOf(b).subtract(p.getEyePosition());
            if (l.isLoaded(b) && (to.length() > 24 || to.normalize().dot(p.getLookAngle()) < 0.2) && r.nextInt(25) == 0) {
                if (l.getBlockEntity(b) instanceof LooseItemBlock.Entity be && is(be.item, "object_77")) l.removeBlock(b, false);
                d.remove("radio_at");
            }
        }
        if (!d.getBoolean("string_given") && lv.equals("level_85") && (p.hasEffect(MobEffects.CONFUSION) || Sanity.get(p) < 30) && r.nextInt(20) == 0
                || !d.getBoolean("string_given") && lv.equals("level_313") && p.isSleeping()) {
            d.putBoolean("string_given", true);
            p.stopSleeping();
            give(p, stack("object_45", 1));
            say(p, "string.found");
            Noclip.randomJump(p);
            return;
        }
        // ---- 走過的層級 → 獎章 ----
        ListTag seen = d.getList("seen", Tag.TAG_STRING);
        if (seen.stream().noneMatch(t -> t.getAsString().equals(lv))) {
            seen.add(StringTag.valueOf(lv));
            d.put("seen", seen);
            int n = seen.size();
            if (n == dev.backrooms.Home.NEED) dev.backrooms.Home.unlocked(p);
            if (n == 6 || n == 15 || n == 40 || n == 100) medal(p);
        }
        // ---- 證明過自己的人會收到阿爾戈斯之眼的邀請 ----
        if (!d.getBoolean("argus") && d.getInt("kills") >= 25 && Sanity.get(p) > 70 && r.nextInt(60) == 0) {
            d.putBoolean("argus", true);
            say(p, "argus.invite");
            later(p, 12 * SEC, "argus");
        }
    }

    private static void medal(ServerPlayer p) {
        give(p, stack("object_27", 1));
        p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.6f, 1);
        say(p, "medal.get");
    }

    // ---------- 穿在身上的東西 ----------
    private static void wear(ServerPlayer p) {
        ItemStack head = p.getItemBySlot(EquipmentSlot.HEAD), feet = p.getItemBySlot(EquipmentSlot.FEET), chest = p.getItemBySlot(EquipmentSlot.CHEST);
        RandomSource r = p.getRandom();
        ServerLevel l = p.serverLevel();
        if (is(head, "object_24") && pd(p).getLong("mask_calm") < now(l)) {   // 牆面具：殺戮的衝動
            int v = variant(head), tier = v / 3;
            fx(p, MobEffects.DAMAGE_BOOST, 3, tier);
            sanity(p, -0.3f - 0.3f * tier);
            if (r.nextInt(12) == 0) say(p, "mask.urge." + r.nextInt(3));
            var prey = near(l, p.position(), 3.5, e -> e != p && !hostile(e));
            if (!prey.isEmpty() && r.nextInt(4 - tier) == 0) { p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true); p.attack(prey.get(0)); }
        }
        if (is(feet, "object_63")) {   // 鴨子拖鞋：在暗處必叫
            boolean dark = l.getBrightness(LightLayer.BLOCK, p.blockPosition()) < 5;
            if (dark ? r.nextInt(4) == 0 : r.nextInt(45) == 0) {
                sound(p, SoundEvents.CHICKEN_AMBIENT, 1f, 0.6f);
                sanity(p, -0.8f);
                for (LivingEntity e : near(l, p.position(), 20, e -> e instanceof BackroomsEntity b && b.def().hostile() && b.getTarget() == null)) ((BackroomsEntity) e).getNavigation().moveTo(p, 1);
            }
        }
        if (is(chest, "object_92") && r.nextInt(30) == 0) say(p, "clothes.stick");
        if (is(head, "object_29") && r.nextInt(200) == 0) bar(p, "glasses.stuck");
    }

    @SubscribeEvent
    public static void equip(LivingEquipmentChangeEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount < 40) return;
        boolean on = false, off = false;
        if (!e.getFrom().is(e.getTo().getItem())) { on = true; off = true; }
        if (off && is(e.getFrom(), "object_92") && p.isAlive()) { p.hurt(p.damageSources().generic(), 14); say(p, "clothes.tear"); }
        if ((on && is(e.getTo(), "object_29")) || (off && is(e.getFrom(), "object_29"))) fx(p, MobEffects.CONFUSION, 12, 0);
        if (on && is(e.getTo(), "object_24")) {
            say(p, "mask.on");
            if (variant(e.getTo()) >= 6) bind(p, e.getTo(), true);
        }
    }

    /** 禁忌面具會黏在臉上（綁定詛咒）；喝三瓶杏仁水才能鬆開。 */
    private static void bind(ServerPlayer p, ItemStack s, boolean on) {
        var ench = p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.BINDING_CURSE);
        net.minecraft.world.item.enchantment.EnchantmentHelper.updateEnchantments(s, m -> m.set(ench, on ? 1 : 0));
    }

    @SubscribeEvent
    public static void drank(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (e.getItem().is(dev.backrooms.ModItems.ALMOND_WATER.get()) || is(e.getItem(), "boiled_almond")) {
            pd(p).putLong("mask_calm", now(p.level()) + 180 * SEC);
            ItemStack head = p.getItemBySlot(EquipmentSlot.HEAD);
            if (is(head, "object_24") && variant(head) >= 6 && dose(p, "mask_loosen", 600 * SEC) >= 3) { bind(p, head, false); say(p, "mask.loose"); }
            Level l = p.level();   // 某些層級的杏仁水有毒，煮過才能喝
            if (e.getItem().is(dev.backrooms.ModItems.ALMOND_WATER.get()) && Levels.isBackrooms(l.dimension()) && Levels.of(l.dimension()).sanityDrain() >= 0.15f && p.getRandom().nextInt(6) == 0) {
                fx(p, MobEffects.POISON, 8, 0);
                say(p, "water.bad");
            }
        }
        if (dulled(p) && e.getItem().has(net.minecraft.core.component.DataComponents.FOOD) && !is(e.getItem(), "object_16") && p.getRandom().nextInt(3) == 0) bar(p, "royal.bland");
    }

    // =====================================================================================
    //  延遲發生的事
    // =====================================================================================
    private static void fire(ServerPlayer p, String k, CompoundTag t) {
        RandomSource r = p.getRandom();
        ServerLevel l = p.serverLevel();
        int n = t.getInt("n");
        switch (k) {
            case "gum1" -> { say(p, "gum.burn"); p.hurt(p.damageSources().magic(), 2); fx(p, MobEffects.WEAKNESS, 40, 1); later(p, 12 * SEC, "gum2"); }
            case "gum2" -> { say(p, "gum.limp"); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 40, 5); fx(p, MobEffects.DIG_SLOWDOWN, 40, 3); later(p, 10 * SEC, "gum3"); }
            case "gum3" -> { fx(p, MobEffects.BLINDNESS, 42, 0); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 42, 9); fx(p, MobEffects.JUMP, 42, 128); pd(p).remove("berry_home"); sanity(p, -20); later(p, 42 * SEC, "gum4"); }
            case "gum4" -> say(p, "gum.wake");
            case "royal_crave" -> say(p, "royal.crave");
            case "bad_luck" -> { switch (r.nextInt(3)) {
                case 0 -> { p.hurt(p.damageSources().fall(), 5); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 15, 2); }
                case 1 -> { var inv = p.getInventory(); int s = r.nextInt(36); if (!inv.getItem(s).isEmpty() && !(inv.getItem(s).getItem() instanceof ObjectItem)) p.drop(inv.removeItem(s, 64), false); }
                default -> { for (LivingEntity e : near(l, p.position(), 40, Obj::hostile)) if (e instanceof BackroomsEntity b) b.setTarget(p); } }
                say(p, "milk.badluck"); }
            case "pain1" -> { say(p, "pain.inside"); fx(p, MobEffects.WITHER, 60, 2); }
            case "fruit_heal" -> { p.heal(8); for (var e : List.of(MobEffects.POISON, MobEffects.HUNGER, MobEffects.WEAKNESS)) p.removeEffect(e); }
            case "hallucinate" -> {
                double a = r.nextDouble() * 6.28;
                l.playSound(null, p.getX() + Math.cos(a) * 6, p.getY(), p.getZ() + Math.sin(a) * 6, r.nextBoolean() ? SoundEvents.ENDERMAN_STARE : SoundEvents.WARDEN_NEARBY_CLOSE, SoundSource.AMBIENT, 0.6f, 0.8f);
                if (n > 0) later(p, 8 * SEC, "hallucinate", x -> x.putInt("n", n - 1));
            }
            case "crystal" -> {   // 瑪瑙黑：身體從傷口開始結晶
                say(p, "vial.crystal." + Math.min(n, 2));
                fx(p, MobEffects.MOVEMENT_SLOWDOWN, 30, 1 + n * 2);
                p.hurt(p.damageSources().freeze(), n >= 3 ? 1000 : 4);
                if (n < 3) later(p, 25 * SEC, "crystal", x -> x.putInt("n", n + 1));
            }
            case "withdrawal" -> { say(p, "vial.withdrawal"); sanity(p, -45); fx(p, MobEffects.WEAKNESS, 120, 0); }
            case "become" -> {   // 石英白：你變成了實體
                say(p, "vial.become");
                Vec3 at = p.position();
                p.hurt(p.damageSources().genericKill(), 10000);
                var e = ModEntities.MOBS.get(15).get().create(l);
                if (e != null) { e.moveTo(at); e.setCustomName(p.getName()); e.setPersistenceRequired(); l.addFreshEntity(e); }
            }
            case "rad" -> {   // 急性輻射病
                p.hurt(p.damageSources().magic(), 3);
                fx(p, MobEffects.HUNGER, 30, 1); fx(p, MobEffects.CONFUSION, 8, 0);
                if (n > 0) later(p, 20 * SEC, "rad", x -> x.putInt("n", n - 1));
            }
            case "rad_death" -> { say(p, "apple.die"); p.hurt(p.damageSources().genericKill(), 1000); }
            case "letter_line" -> say(p, "letter.line." + n);
            case "letter_go" -> { Noclip.travel(p, level(t.getString("to")), Noclip.Mode.THRESHOLD); say(p, "letter.after"); }
            case "unflat" -> unflatten(p);
            case "argus" -> { give(p, stack("object_80", 1)); sound(p, SoundEvents.BELL_RESONATE, 1, 0.5f); say(p, "argus.grant"); }
            case "prophecy" -> {   // 那首詩的最後一句
                say(p, "usb.true");
                switch (n) {
                    case 0 -> { fx(p, MobEffects.DARKNESS, 30, 0); for (LivingEntity e : near(l, p.position(), 48, Obj::hostile)) if (e instanceof BackroomsEntity b) b.setTarget(p); }
                    case 1 -> Noclip.randomJump(p);
                    case 2 -> give(p, stack("object_28", 2, 5));
                    default -> { p.hurt(p.damageSources().magic(), 8); sanity(p, -20); }
                }
            }
            case "dice_spin" -> {   // 停不下來的骰子：越轉越快，最後像子彈一樣飛出去
                sound(p, SoundEvents.BONE_BLOCK_HIT, 1, 0.8f + n * 0.05f);
                if (n < 25) later(p, 12 * SEC, "dice_spin", x -> x.putInt("n", n + 1));
                else { for (LivingEntity e : near(l, p.position(), 10, e -> true)) e.hurt(l.damageSources().generic(), 14); l.explode(null, p.getX(), p.getY(), p.getZ(), 2, false, Level.ExplosionInteraction.NONE); }
            }
            default -> Tarot.later(p, k, t);
        }
    }

    // =====================================================================================
    //  傷害、死亡、掉落
    // =====================================================================================
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hurt(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) {
            if (e.getSource().getEntity() instanceof ServerPlayer p && p.hasEffect(ModEffects.ACID)) { e.getEntity().addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 100, 1)); }
            return;
        }
        if (Tarot.untouchable(p)) { e.setCanceled(true); return; }
        float after = p.getHealth() + p.getAbsorptionAmount() - e.getAmount();
        LivingEntity by = e.getSource().getEntity() instanceof LivingEntity x && x != p ? x : null;
        CompoundTag d = pd(p);
        if (after <= 0 && by != null && d.getLong("guardian") > now(p.level())) {   // 麥迪遜大道的人體模型擋下致命一擊
            e.setCanceled(true);
            d.remove("guardian");
            sound(p, SoundEvents.WOOD_BREAK, 1.2f, 0.7f);
            say(p, "mannequin.saved");
            return;
        }
        // 契訶夫之槍：被攻擊、生命垂危時出現在腳邊
        if (by != null && hostile(by) && after > 0 && after <= 6 && cooling(p, "chekhov") == 0 && !p.isCreative() && p.getRandom().nextInt(4) == 0) {
            cool(p, "chekhov", DAY);
            ItemEntity it = new ItemEntity(p.level(), p.getX(), p.getY() + 0.2, p.getZ(), stack("object_75", 1));
            it.setDeltaMovement(0, 0, 0);
            it.setNoPickUpDelay();
            p.level().addFreshEntity(it);
            say(p, "chekhov.appear");
        }
        if (p.hasEffect(ModEffects.NUMB)) p.hurtTime = 0;   // 失去觸覺：不知道自己受傷了
    }

    @SubscribeEvent
    public static void attack(AttackEntityEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getTarget() instanceof LivingEntity t)) return;
        if (is(p.getMainHandItem(), "object_74")) return;
        if (p.hasEffect(ModEffects.ACID)) t.hurt(p.damageSources().magic(), 3);
    }

    /** 記憶的顏色：粉快樂 藍悲傷 紅暴力 綠淡然 紫膽小 黃勇敢 黑實體 */
    @SubscribeEvent
    public static void death(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (dead.level().isClientSide) return;
        ServerLevel l = (ServerLevel) dead.level();
        int mem = dead instanceof BackroomsEntity ? 6 : dead.getRandom().nextInt(6);
        for (ServerPlayer p : l.getPlayers(q -> q != dead && q.distanceTo(dead) < 20)) {
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                ItemStack s = p.getInventory().getItem(i);
                if (!is(s, "object_7") || tag(s).contains("mem")) continue;
                edit(s, t -> t.putInt("mem", mem));
                say(p, "jar.filled." + mem);
                sound(p, SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 1.2f);
                break;
            }
        }
        if (e.getSource().getEntity() instanceof ServerPlayer p && hostile(dead)) pd(p).putInt("kills", pd(p).getInt("kills") + 1);
    }

    private static final Map<Integer, String[]> DROPS = Map.of(
            97, new String[]{"object_17"}, 201, new String[]{"deer_blood"}, 365, new String[]{"seer_husk"}, 10, new String[]{"stealer_skin"},
            15, new String[]{"wretch_sludge"}, 42, new String[]{"memory_worm"}, 5, new String[]{"brain"}, 9, new String[]{"brain"}, 38, new String[]{"brain"}, 77, new String[]{"brain"});

    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        LivingEntity dead = e.getEntity();
        RandomSource r = dead.getRandom();
        String id = null;
        int n = 1;
        if (dead instanceof BackroomsEntity b) {
            String[] d = DROPS.get(b.def().n());
            if (d == null) return;
            id = d[0];
            if (b.def().n() == 97) n = 3 + r.nextInt(3);        // 尖噬怪：一隻有 40–50 升寂靜汁液
            else if (id.equals("memory_worm")) n = 2 + r.nextInt(4);
            else if (id.equals("wretch_sludge") && r.nextInt(3) > 0) return;
            else if (id.equals("brain") && r.nextInt(3) > 0) return;
        } else if ((dead instanceof net.minecraft.world.entity.animal.Animal || dead instanceof net.minecraft.world.entity.npc.AbstractVillager) && dead.getBbWidth() > 0.55 && r.nextInt(4) == 0) id = "brain";
        else if (dead instanceof dev.backrooms.entity.CompanionEntity) return;
        if (id != null) e.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getY() + 0.3, dead.getZ(), stack(id, n)));
    }

    /** 跟會說話的實體互動時，先看看物品有沒有特別的反應。 */
    public static boolean talk(ServerPlayer p, BackroomsEntity e) {
        int n = e.def().n();
        if (n == 137 && !pd(p).getBoolean("tape_given")) {   // 音樂家：只送給掙扎中的流浪者
            if (p.getHealth() > 10 && Sanity.get(p) > 40) { say(p, "musician.not_yet"); return true; }
            pd(p).putBoolean("tape_given", true);
            give(p, stack("object_34", 1));
            say(p, "musician.gift");
            return true;
        }
        if (n == 140) {   // Blanche：禮物只有她會送，一天一件
            if (cooling(p, "blanche") > 0) { say(p, "blanche.later"); return true; }
            cool(p, "blanche", DAY);
            String[] g = {"object_96", "blanche_pendant", "blanche_perfume", "blanche_doll", "blanche_blanket", "blanche_bento"};
            List<String> left = new ArrayList<>();
            for (String x : g) if (count(p, x) == 0) left.add(x);
            String x = left.isEmpty() ? "blanche_bento" : left.get(p.getRandom().nextInt(left.size()));
            give(p, stack(x, 1));
            say(p, "blanche.gift", stack(x, 1).getHoverName());
            return true;
        }
        if (n == 230) { return Shops.open(p, "black_market"); }
        if (n == 124) { return Shops.open(p, "memory_merchant"); }
        return false;
    }

    private ObjectLife() {}
}
