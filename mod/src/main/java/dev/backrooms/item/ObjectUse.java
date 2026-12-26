package dev.backrooms.item;

import static dev.backrooms.obj.Obj.*;

import dev.backrooms.Levels;
import dev.backrooms.ModEffects;
import dev.backrooms.ModEntities;
import dev.backrooms.ModItems;
import dev.backrooms.Noclip;
import dev.backrooms.Sanity;
import dev.backrooms.block.PropBlock;
import dev.backrooms.block.ExitDoorBlock;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.entity.CompanionEntity;
import dev.backrooms.graph.ExitInfo;
import dev.backrooms.graph.LevelGraph;
import dev.backrooms.obj.ObjectLife;
import dev.backrooms.obj.Tarot;
import dev.backrooms.obj.Visits;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 每件物品「做什麼」。全部照 Wiki 各 Object 頁面的描述（整理在 docs/reference/objects.md）。
 * use = 右鍵；consume = 吃完或喝完；useOn / useOnEntity = 對著方塊／生物；carried = 帶在身上每秒一次。
 */
public final class ObjectUse {
    /** 吃喝類的物品，蹲著右鍵有另一種用法。 */
    static boolean hasSneakUse(String id) { return Set.of("object_3", "object_44", "object_48", "object_17", "object_85", "object_100").contains(id); }

    static boolean usesBlock(String id) { return Set.of("object_2", "object_28", "object_30", "object_69", "object_201", "object_74", "object_16", "warpberry_seeds").contains(id); }

    private static ItemStack other(ServerPlayer p, InteractionHand hand) { return p.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND); }

    private static void used(ServerPlayer p, ItemStack s) { if (!p.getAbilities().instabuild) s.shrink(1); }

    private static void cd(ServerPlayer p, ItemStack s, int ticks) { p.getCooldowns().addCooldown(s.getItem(), ticks); }

    /** 消耗一顆電池；沒有就提示。 */
    private static boolean battery(ServerPlayer p) {
        if (p.getAbilities().instabuild || count(p, "power_outlet") > 0) return true;   // 拆下來還有電的插座＝無窮電源
        ItemStack b = find(p, "battery");
        if (b.isEmpty()) { bar(p, "no_battery"); return false; }
        b.shrink(1);
        return true;
    }

    // =====================================================================================
    //  右鍵
    // =====================================================================================
    static boolean use(ServerPlayer p, ItemStack s, InteractionHand hand, String id) {
        RandomSource r = p.getRandom();
        ServerLevel level = p.serverLevel();
        Vec3 at = p.position();
        // 現實清新劑旁邊：異常物品暫時失效
        if (Set.of("object_4", "object_99", "object_86", "object_95", "object_80", "object_96", "object_666").contains(id) && ObjectLife.calmed(level, at)) {
            bar(p, "nullified");
            return true;
        }
        switch (id) {
            // ---- 液體，蹲著用 ----
            case "object_3" -> {   // 驅笑劑：灑一滴，20 米內的笑魘潰散
                int n = 0;
                for (LivingEntity e : near(level, at, 20, e -> isEntity(e, 3))) {
                    ((BackroomsEntity) e).scare(at, 60 * SEC);
                    fx(e, MobEffects.WEAKNESS, 60, 2);
                    n++;
                }
                fx(p, ModEffects.REPELLENT, 60, 0);
                sound(p, SoundEvents.BOTTLE_EMPTY, 1, 1.3f);
                bar(p, n > 0 ? "smiler.flee" : "smiler.none");
                used(p, s);
            }
            case "object_44", "object_48", "object_17", "object_100" -> shoot(p, s, 0.9f, 1);
            case "object_85" -> {   // 果汁滴進眼睛：刺痛，但看得更清楚
                p.hurt(p.damageSources().magic(), 1);
                fx(p, MobEffects.NIGHT_VISION, 180, 0);
                fx(p, ModEffects.SIGHT, 30, 0);
                say(p, "fruit.eyes");
                used(p, s);
            }

            // ---- 丟出去的 ----
            case "object_15", "great_salt", "object_20", "object_42", "object_69", "candy_gun", "fire_oil" -> {
                if (id.equals("object_42") && p.isShiftKeyDown()) {   // 自己拔掉瓶塞
                    var bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(level);
                    if (bolt != null) { bolt.moveTo(at); level.addFreshEntity(bolt); }
                    say(p, "lightning.self");
                    used(p, s);
                    return true;
                }
                if (id.equals("object_42") && variant(s) == 1 && chargeable(other(p, hand))) {   // 人造閃電：安全的能源
                    charge(other(p, hand));
                    bar(p, "charged");
                    used(p, s);
                    return true;
                }
                shoot(p, s, id.equals("candy_gun") ? 2.2f : 1.4f, 1);
                if (id.equals("candy_gun")) cd(p, s, 6);
            }
            case "object_49" -> {   // 壓縮立方：先按住兩面（啟動），一秒後在手上就會打開
                CompoundTag t = tag(s);
                if (t.getBoolean("full")) {
                    int left = t.getInt("empty") + 1;
                    if (left >= 4) {
                        edit(s, x -> { x.remove("full"); x.remove("empty"); });
                        for (int i = 0; i < 1 + r.nextInt(2); i++) p.drop(stack("scrap_steel", 1), false);
                        level.sendParticles(ParticleTypes.ITEM_SLIME, p.getX(), p.getY() + 1, p.getZ(), 20, 0.4, 0.2, 0.4, 0.05);
                        bar(p, "cube.emptied");
                    } else { edit(s, x -> x.putInt("empty", left)); bar(p, "cube.emptying", left, 4); }
                    cd(p, s, 20);
                    return true;
                }
                if (!t.contains("armed")) {
                    long boom = now(level) + 40;
                    edit(s, x -> x.putLong("armed", boom));
                    sound(p, SoundEvents.IRON_TRAPDOOR_OPEN, 1, 1.6f);
                    bar(p, "cube.armed");
                    return true;
                }
                edit(s, x -> x.remove("armed"));
                shoot(p, s, 1.5f, 1);
            }
            case "object_23" -> { bar(p, "clump.need_gun"); return false; }
            case "shotgun" -> {
                ItemStack a = find(p, "object_23");
                if (a.isEmpty() && !p.getAbilities().instabuild) { bar(p, "clump.no_ammo"); return true; }
                if (!a.isEmpty()) used(p, a);
                shootAs(p, stack("object_23", 1), 2.6f, 6);
                sound(p, SoundEvents.GENERIC_EXPLODE.value(), 0.6f, 1.6f);
                cd(p, s, 24);
            }

            // ---- 滋水槍 ----
            case "object_19" -> squirt(p, s, other(p, hand));
            case "tarot_gun" -> {
                shootAs(p, stack("tarot_gun", 1), 3.5f, 1);
                sound(p, SoundEvents.GENERIC_EXPLODE.value(), 0.5f, 2f);
                int left = (tag(s).contains("rounds") ? tag(s).getInt("rounds") : 5) - 1;
                edit(s, t -> t.putInt("rounds", left));
                if (left <= 0) s.shrink(1);
                cd(p, s, 10);
            }

            // ---- 槍與武器 ----
            case "object_71" -> {
                CompoundTag t = tag(s);
                int rounds = t.contains("rounds") ? t.getInt("rounds") : 10;
                if (rounds <= 0) {
                    if (now(level) < t.getLong("reload")) { bar(p, "pixie.empty", Math.max(1, (t.getLong("reload") - now(level)) / DAY)); return true; }
                    rounds = 10;
                }
                int left = rounds - 1;
                edit(s, x -> { x.putInt("rounds", left); if (left == 0) x.putLong("reload", now(level) + 35L * DAY); });
                if (r.nextInt(14) == 0) {   // 會在手上爆炸
                    s.shrink(1);
                    level.explode(null, p.getX(), p.getY() + 1, p.getZ(), 4, false, Level.ExplosionInteraction.NONE);
                    p.hurt(p.damageSources().explosion(null, null), 40);
                    return true;
                }
                shoot(p, s, 2.6f, 1);
                sound(p, SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.2f, 0.6f);
                cd(p, s, 300 * SEC);
            }
            case "object_75" -> {   // 契訶夫之槍：扣下扳機，目標和槍一起消失
                LivingEntity target = p.getLastHurtByMob();
                if (target == null || !target.isAlive() || target.distanceTo(p) > 48) {
                    var l = near(level, at, 48, e -> e != p && hostile(e));
                    target = l.isEmpty() ? null : l.stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(p))).get();
                }
                if (target == null) { bar(p, "chekhov.wait"); return true; }
                level.sendParticles(ParticleTypes.POOF, target.getX(), target.getY() + 1, target.getZ(), 30, 0.4, 0.8, 0.4, 0.02);
                target.discard();
                s.setCount(0);
                say(p, "chekhov.fired");
            }
            case "object_80" -> {   // 懲罰者：威力 = 意志，痛會分給自己
                float will = Sanity.get(p);
                if (will < 15) { say(p, "retributor.weak"); return true; }
                ItemStack shot = stack("object_80", 1);
                edit(shot, t -> t.putFloat("dmg", 4 + will / 8f));
                shootAs(p, shot, 2.8f, 1);
                sound(p, SoundEvents.BLAZE_SHOOT, 0.7f, 0.7f);
                sanity(p, -4);
                int n = dose(p, "retributor", 60 * SEC);
                if (n % 5 == 0) say(p, "retributor.voice." + r.nextInt(3));
                if (n > 12) { fx(p, MobEffects.WEAKNESS, 120, 1); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 120, 0); say(p, "retributor.chronic"); }
                cd(p, s, 30);
            }

            // ---- 空間 ----
            case "object_4" -> { return deuclidator(p, s, other(p, hand)); }
            case "object_99" -> { return hermes(p, s, other(p, hand)); }
            case "object_45" -> strings(p);
            case "object_96" -> {   // Blanche 的書：手指由左至右劃過簽名
                say(p, "blanche.sign");
                Noclip.travel(p, level("level_906"), Noclip.Mode.DOOR);
                cd(p, s, 100);
            }
            case "object_39" -> {   // 無限之書：書不見了，人在書裡
                s.shrink(1);
                Visits.start(p, "book_loop", 180 * SEC);
                say(p, "book.fall");
            }
            case "object_88" -> {   // 外典：吹響長笛
                sound(p, SoundEvents.MUSIC_DISC_OTHERSIDE.value(), 0.6f, 1f);
                p.hurt(p.damageSources().magic(), 4);   // 代價是呼吸，是生命
                Visits.start(p, "meadow", 45 * SEC);
                say(p, "flute.arrive");
                cd(p, s, 2 * HOUR);
            }

            // ---- 袋子 ----
            case "object_51" -> { if (p.isShiftKeyDown()) Bag.turnPage(p, s, 4); else Bag.open(p, s, 6); }
            case "object_87" -> {
                if (p.isShiftKeyDown()) { Visits.start(p, "sack", 5 * 60 * SEC); say(p, "sack.in"); }
                else Bag.open(p, s, 6);
            }
            case "cloth_bag" -> {
                int n = tag(s).getInt("opened") + 1;
                edit(s, t -> t.putInt("opened", n));
                if (n >= 40) {   // 用久了：褪色、刮痕、補丁
                    ItemStack w = s.transmuteCopy(item("worn_bag"), 1);
                    p.setItemInHand(hand, w);
                    say(p, "bag.worn");
                    Bag.open(p, w, 3);
                } else Bag.open(p, s, 3);
            }
            case "worn_bag" -> {
                ItemStack o = other(p, hand);
                if (is(o, "dust_bin")) {
                    if (tag(s).getBoolean("cashew")) { say(p, "bag.cashew"); return true; }
                    o.shrink(1);
                    p.setItemInHand(hand, s.transmuteCopy(item("object_87"), 1));
                    sound(p, SoundEvents.UI_LOOM_TAKE_RESULT, 1, 0.8f);
                    say(p, "bag.made");
                } else Bag.open(p, s, 3);
            }

            // ---- 光、聲音、機器 ----
            case "object_216" -> {
                if (!tag(s).getBoolean("on") && Sanity.get(p) < 25) { say(p, "heluum.no_faith"); return true; }
                toggle(p, s);
                if (!tag(s).getBoolean("on")) pd(p).putLong("heluum_off", now(level));
            }
            case "object_68" -> toggle(p, s);
            case "object_34" -> toggle(p, s);
            case "object_90a" -> { return false; }
            case "object_32" -> {   // 現實清新劑：要插電
                if (nearestBlockWithin(level, p.blockPosition(), 4, "object_41") == null && !battery(p)) return true;
                ObjectLife.freshen(level, at, 20 * SEC);
                for (LivingEntity e : near(level, at, 7, e -> e instanceof BackroomsEntity)) {
                    fx(e, MobEffects.MOVEMENT_SLOWDOWN, 20, 5);
                    fx(e, MobEffects.WEAKNESS, 20, 3);
                }
                level.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 1, p.getZ(), 60, 2.5, 0.8, 2.5, 0.01);
                sound(p, SoundEvents.FIRE_EXTINGUISH, 0.5f, 1.6f);
                bar(p, "freshener");
                cd(p, s, 30 * SEC);
            }
            case "object_86" -> lag(p, s, r);
            case "object_93" -> pdc(p, s);
            case "object_94" -> {
                ItemStack o = other(p, hand);
                if (!is(o, "object_93")) { bar(p, "os.need_pc"); return true; }
                if (tag(o).getBoolean("os")) { bar(p, "os.already"); return true; }
                edit(o, t -> t.putBoolean("os", true));
                say(p, "os.installed");
                used(p, s);
            }
            case "object_98" -> usb(p, s, other(p, hand), r);
            case "object_91" -> {   // 無唱片機：上發條
                sound(p, SoundEvents.CROSSBOW_LOADING_START.value(), 1, 0.7f);
                boolean child = r.nextInt(5) == 0;
                say(p, child ? "player.child." + r.nextInt(3) : "player.voice." + r.nextInt(5));
                sanity(p, child ? -20 : 14);
                cd(p, s, 40 * SEC);
            }
            case "object_64" -> {   // 臨終低語：一段從探索到死亡的錄音
                int i = tag(s).getInt("i");
                say(p, "whisper." + i);
                edit(s, t -> t.putInt("i", (i + 1) % 8));
                sanity(p, i >= 5 ? -10 : -3);
                if (i >= 4) fx(p, MobEffects.CONFUSION, 8, 0);
                if (i == 7) say(p, "whisper.turn_in");
                cd(p, s, 60);
            }

            // ---- 紙、牌、書 ----
            case "object_25" -> {   // 巴別潤唇膏：人聽得懂你、你也聽得懂人；對實體無效
                fx(p, ModEffects.BABEL, 600 + r.nextInt(3000), 0);
                bar(p, "babel");
                sound(p, SoundEvents.HONEY_BLOCK_SLIDE, 0.6f, 1.6f);
                if (!p.getAbilities().instabuild) s.hurtAndBreak(1, p, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
            }
            case "object_46" -> {   // 銀舌：含在口中，說服任何人
                fx(p, ModEffects.PERSUASION, 300, 3);
                bar(p, "silver_tongue");
                int calmed = 0;
                for (LivingEntity e : near(level, at, 10, e -> e instanceof BackroomsEntity b && b.def().talk())) { ((BackroomsEntity) e).calm(300 * SEC); calmed++; }
                if (calmed > 0) say(p, "silver_tongue.calm");
                cd(p, s, 100);
            }
            case "object_56" -> openBook(p, s, hand, "cookbook", 8);
            case "object_40" -> tcg(p, s, r);
            case "object_43" -> Tarot.use(p, s);
            case "object_31" -> ouija(p, s, r);
            case "object_55" -> letter(p, s, r);
            case "object_26" -> {   // 女郎的墨水：寫上去的東西會被刪除
                ItemStack o = other(p, hand);
                if (o.isEmpty()) { say(p, "ink.blank"); return true; }
                boolean had = o.has(DataComponents.CUSTOM_NAME) || o.has(DataComponents.WRITTEN_BOOK_CONTENT) || o.has(DataComponents.WRITABLE_BOOK_CONTENT);
                if (o.is(Items.WRITTEN_BOOK)) p.setItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, new ItemStack(Items.WRITABLE_BOOK));
                else { o.remove(DataComponents.CUSTOM_NAME); o.remove(DataComponents.WRITABLE_BOOK_CONTENT); o.remove(DataComponents.LORE); }
                say(p, had ? "ink.erased" : "ink.blank");
            }
            case "object_38" -> {   // 紅白光：碰一下食物
                ItemStack o = other(p, hand);
                FoodProperties f = o.get(DataComponents.FOOD);
                if (f == null && !(o.getItem() instanceof ObjectItem oi && oi.def.usesItem()) ) { bar(p, "stick.need_food"); return true; }
                boolean bad = Set.of("rotten_flesh", "chicken", "beef", "porkchop", "mutton", "rabbit", "cod", "salmon", "spider_eye").contains(BuiltInRegistries.ITEM.getKey(o.getItem()).getPath());
                say(p, bad ? "stick.red" : "stick.white", o.getHoverName());
                if (tag(s).getBoolean("wild")) { fx(p, MobEffects.POISON, 20, 0); fx(p, MobEffects.HUNGER, 60, 1); say(p, "stick.wild"); }
                used(p, s);
            }
            case "object_36" -> { bar(p, "link.need"); return false; }

            // ---- 會跟著你的東西 ----
            case "object_8" -> CompanionEntity.release(p, s, "lamp");
            case "object_33" -> CompanionEntity.release(p, s, CompanionEntity.PETS[Math.floorMod(variant(s), CompanionEntity.PETS.length)]);

            // ---- 其他 ----
            case "object_7" -> {
                CompoundTag t = tag(s);
                if (!t.contains("mem")) { bar(p, "jar.empty"); return true; }
                int m = t.getInt("mem");
                say(p, "jar.mem." + m + "." + r.nextInt(2));
                sanity(p, new float[]{12, -8, -15, 5, -5, 8, -20}[m]);
                sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.8f);
                cd(p, s, 60);
            }
            case "object_12" -> shatter(p, s);
            case "object_14" -> {
                if (cooling(p, "scarab") > 0) { bar(p, "scarab.rest"); return true; }
                if (ObjectLife.scarab(p)) { ObjectLife.scarabEnd(p); say(p, "scarab.thanks"); return true; }
                pd(p).putLong("scarab_until", now(level) + 60 * SEC);
                say(p, "scarab.whisper");
                sound(p, SoundEvents.BEE_LOOP, 1, 0.6f);
            }
            case "object_59" -> {   // 祈禱杯：會吸飲你
                p.hurt(p.damageSources().magic(), 7);
                p.getFoodData().setFoodLevel(Math.max(0, p.getFoodData().getFoodLevel() - 8));
                fx(p, MobEffects.WEAKNESS, 120, 1);
                fx(p, MobEffects.MOVEMENT_SLOWDOWN, 60, 1);
                sanity(p, -15);
                say(p, "prayer.sip");
                if (r.nextInt(3) == 0) { s.shrink(1); sound(p, SoundEvents.GLASS_BREAK, 1, 1); say(p, "prayer.break"); }
                cd(p, s, 10 * SEC);
            }
            case "object_66" -> tooth(p, s, other(p, hand));
            case "object_78" -> {   // 藍凝膠：替裝置充電；配上閃電會過充爆炸
                ItemStack o = other(p, hand);
                if (is(o, "object_42")) {
                    o.shrink(1); used(p, s);
                    level.explode(null, p.getX(), p.getY() + 1, p.getZ(), 2.5f, true, Level.ExplosionInteraction.NONE);
                    say(p, "gel.overload");
                } else if (chargeable(o)) { charge(o); used(p, s); bar(p, "charged"); } else bar(p, "gel.what");
            }
            case "object_79" -> say(p, "watch.note", countdown());
            case "object_95" -> {
                long left = Math.max(0, pd(p).getLong("apotheosis") - now(level));
                say(p, "apotheosis.look", left / SEC / 60, String.format("%02d", left / SEC % 60));
                sanity(p, -6 - 14f * (1 - Math.min(1, left / (float) DAY)));
                fx(p, MobEffects.DARKNESS, 6, 0);
                cd(p, s, 60);
            }
            case "object_666" -> dice(p, s, r);
            case "object_27" -> say(p, "medal." + r.nextInt(4));
            case "object_82" -> { bar(p, "sage.look"); return true; }
            case "object_101" -> { bar(p, "jade.look." + Math.min(4, tag(s).getInt("danger"))); return true; }
            case "object_57" -> { return false; }
            case "blanche_perfume" -> {   // 星光香水：用不完
                Vec3 c = at;
                for (LivingEntity e : near(level, c, 8, e -> e instanceof BackroomsEntity)) ((BackroomsEntity) e).calm(60 * SEC);
                sanity(p, 15);
                level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 40, 1.5, 0.8, 1.5, 0.01);
                bar(p, "perfume");
                cd(p, s, 60 * SEC);
            }
            case "blanche_doll" -> { sanity(p, 8); bar(p, "doll"); cd(p, s, 60 * SEC); }
            case "blanche_blanket" -> { fx(p, MobEffects.DAMAGE_RESISTANCE, 60, 0); p.setTicksFrozen(0); sanity(p, 6); bar(p, "blanket"); cd(p, s, 90 * SEC); }
            default -> { return false; }
        }
        return true;
    }

    // =====================================================================================
    //  吃完／喝完
    // =====================================================================================
    static void consume(ServerPlayer p, ItemStack s, String id) {
        RandomSource r = p.getRandom();
        ServerLevel level = p.serverLevel();
        switch (id) {
            case "almond_water_gray" -> { sanity(p, 30); fx(p, MobEffects.SATURATION, 1, 4); }
            case "almond_water_green" -> { sanity(p, 25); fx(p, MobEffects.MOVEMENT_SPEED, 180, 0); fx(p, MobEffects.DIG_SPEED, 180, 0); }
            case "almond_water_red" -> {   // 治病但疲倦，8 小時最多一瓶
                if (dose(p, "red_water", 8 * HOUR) > 1) { fx(p, MobEffects.POISON, 15, 1); say(p, "red_water.much"); }
                else { for (var e : List.of(MobEffects.POISON, MobEffects.WITHER, MobEffects.HUNGER, MobEffects.WEAKNESS, MobEffects.CONFUSION)) p.removeEffect(e);
                    p.heal(8); sanity(p, 20); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 90, 0); fx(p, MobEffects.DIG_SLOWDOWN, 90, 0); }
            }
            case "boiled_almond" -> { sanity(p, 35); p.removeEffect(MobEffects.POISON); }
            case "object_3" -> { sanity(p, 10); fx(p, ModEffects.REPELLENT, 180, 0); }
            case "object_5" -> candy(p, s);
            case "object_9" -> {   // 呆呆口香糖：先是強烈的柑橘味
                say(p, "gum.citrus");
                later(p, 25 * SEC, "gum1");
            }
            case "object_16" -> {   // 皇家口糧：一口就完全飽足，之後離不開它
                p.getFoodData().eat(20, 1);
                pd(p).putLong("royal_full", now(level) + 2L * DAY);
                pd(p).putLong("royal_dull", now(level) + 4L * DAY);
                sanity(p, 25);
                say(p, "royal.eat");
                later(p, 90 * SEC, "royal_crave");
            }
            case "object_28" -> {
                switch (variant(s)) {
                    case 1 -> { fx(p, MobEffects.MOVEMENT_SPEED, 120, 0); fx(p, MobEffects.DIG_SPEED, 120, 0); }        // 草莓：咖啡因
                    case 2 -> { p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN); p.removeEffect(MobEffects.DIG_SLOWDOWN); fx(p, MobEffects.REGENERATION, 6, 0); } // 巧克力：背痛
                    case 3 -> { p.removeEffect(MobEffects.CONFUSION); p.removeEffect(MobEffects.DARKNESS); sanity(p, 15); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 20, 0); } // 抹茶：鎮靜
                    case 5 -> {   // 運氣款：看起來和香蕉一樣；冷的倒楣、熱的走運
                        boolean hot = tag(s).getBoolean("hot");
                        fx(p, hot ? MobEffects.LUCK : MobEffects.UNLUCK, 600, hot ? 1 : 2);
                        say(p, hot ? "milk.lucky" : "milk.unlucky");
                        if (!hot) later(p, 20 * SEC, "bad_luck");
                    }
                    default -> { }
                }
                sanity(p, 15);
            }
            case "object_30" -> marshmallow(p, s);
            case "object_35" -> vial(p, variant(s));
            case "object_37" -> starCandy(p, 1);
            case "star_syrup" -> { starCandy(p, 0); p.heal(6); fx(p, MobEffects.REGENERATION, 12, 0); sanity(p, 25); }
            case "object_44" -> {   // 腰果水：對人是劇毒
                say(p, "cashew.drink");
                fx(p, MobEffects.WITHER, 40, 3);
                fx(p, MobEffects.CONFUSION, 40, 0);
                p.setTicksFrozen(400);
            }
            case "object_48", "pain_water" -> { say(p, "pain.drink"); later(p, 15 * SEC, "pain1"); }
            case "object_17" -> { say(p, "silence.drink"); fx(p, MobEffects.WITHER, 15, 1); sanity(p, -30); }
            case "object_67" -> {
                int n = dose(p, "choco", DAY);
                fx(p, MobEffects.MOVEMENT_SPEED, 60, variant(s) == 1 ? 1 : 0);
                fx(p, MobEffects.DIG_SPEED, 60, 0);
                sanity(p, variant(s) == 2 ? 14 : 9);
                if (n > 10) { say(p, "choco.bitter"); fx(p, MobEffects.WITHER, 6 * (n - 10), 1); fx(p, MobEffects.CONFUSION, 30, 0); sanity(p, -30); }
                else if (n > 6) say(p, "choco.warn");
            }
            case "object_73" -> apple(p, variant(s), r);
            case "object_74" -> {   // 遷躍漿果：回到第一次找到它的地方
                CompoundTag home = pd(p).getCompound("berry_home");
                if (!home.contains("dim")) { savePos(pd(p), "berry_home", p); say(p, "berry.first"); return; }
                Vec3 from = p.position();
                level.sendParticles(ParticleTypes.PORTAL, from.x, from.y + 0.2, from.z, 60, 0.3, 0.1, 0.3, 0.3);
                sound(p, dev.backrooms.ModSounds.NOCLIP.get(), 0.7f, 1.3f);
                if (goTo(p, home)) { bar(p, "berry.back"); fx(p, MobEffects.BLINDNESS, 1, 0); }
            }
            case "object_85" -> {
                int n = dose(p, "fruit", HOUR);
                later(p, 25 * SEC, "fruit_heal");
                fx(p, MobEffects.REGENERATION, 25, 0);
                if (n > 5) { fx(p, MobEffects.CONFUSION, 60, 0); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 60, 1); fx(p, MobEffects.BLINDNESS, 8, 0); say(p, "fruit.drunk"); }
                else if (dose(p, "fruit_day", DAY) > 2) say(p, "fruit.crave");
            }
            case "object_100" -> {   // 超級杏仁水：要連喝很多天
                CompoundTag d = pd(p);
                long day = now(level) / DAY;
                sanity(p, 35);
                if (d.getLong("super_day") == day) { bar(p, "super.today"); return; }
                int n = day - d.getLong("super_day") == 1 ? d.getInt("super_n") + 1 : 1;
                d.putLong("super_day", day);
                d.putInt("super_n", n);
                p.heal(4 + n * 2);
                fx(p, MobEffects.REGENERATION, 20, 0);
                say(p, n >= 7 ? "super.done" : "super.dose", n);
            }
            case "object_201" -> {   // 光暈抗病毒血清：解所有的毒，但要先冰過
                boolean frozen = tag(s).getBoolean("frozen");
                for (MobEffectInstance e : List.copyOf(p.getActiveEffects()))
                    if (e.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) p.removeEffect(e.getEffect());
                cancel(p, "pain1", "pain2", "gum1", "gum2", "gum3", "choke");
                p.setTicksFrozen(0);
                p.heal(6);
                if (!frozen) { fx(p, MobEffects.CONFUSION, 60, 0); sanity(p, -25); later(p, 5 * SEC, "hallucinate", t -> t.putInt("n", 6)); say(p, "serum.warm"); } else say(p, "serum.cold");
            }
            case "object_365" -> {   // 知茶：每次別超過兩撮
                int n = dose(p, "seer", DAY / 2);
                if (n > 2) { fx(p, MobEffects.CONFUSION, 60, 0); fx(p, MobEffects.BLINDNESS, 20, 0); sanity(p, -40); say(p, "seer.much"); return; }
                fx(p, MobEffects.MOVEMENT_SPEED, 300, 0);
                fx(p, MobEffects.DIG_SPEED, 300, 1);
                fx(p, MobEffects.LUCK, 300, 1);
                fx(p, ModEffects.SIGHT, 300, 0);
                fx(p, ModEffects.CLARITY, 300, 0);
                sanity(p, 40);
                say(p, "seer.calm");
                ExitInfo.send(p, level.dimension());
            }
            case "memory_juice" -> {   // 過濾煮過的記憶汁：適度使用
                int n = dose(p, "memory", 3 * DAY);
                sanity(p, 20);
                fx(p, ModEffects.CLARITY, 60, 0);
                say(p, "jar.mem." + r.nextInt(6) + "." + r.nextInt(2));
                if (n > 2) { say(p, "memory.addict"); fx(p, MobEffects.CONFUSION, 40, 0); sanity(p, -35); }
            }
            case "raw_memory" -> forget(p);
            case "royal_shake" -> { p.getFoodData().eat(20, 1); pd(p).putLong("royal_full", now(level) + DAY); sanity(p, 35); }
            case "salt_cocktail" -> { fx(p, MobEffects.FIRE_RESISTANCE, 180, 0); fx(p, MobEffects.CONFUSION, 12, 0); sanity(p, 18); }
            case "milk_icecream" -> sanity(p, 22);
            case "fried_spider" -> sanity(p, 4);
            case "blanche_bento" -> { p.heal(10); sanity(p, 40); say(p, "bento"); }
            default -> { }
        }
    }

    /** 取消排程中的壞事（解毒）。 */
    static void cancel(ServerPlayer p, String... keys) {
        var q = pd(p).getList("queue", net.minecraft.nbt.Tag.TAG_COMPOUND);
        q.removeIf(t -> Set.of(keys).contains(((CompoundTag) t).getString("k")));
    }

    /** 喝生的記憶汁：除了基本技能，什麼都忘了。 */
    public static void forget(ServerPlayer p) {
        p.setExperienceLevels(0);
        p.setExperiencePoints(0);
        pd(p).remove("berry_home");
        fx(p, MobEffects.BLINDNESS, 8, 0);
        fx(p, MobEffects.CONFUSION, 15, 0);
        say(p, "memory.forget");
    }

    // ---------- 糖果 ----------
    private static void candy(ServerPlayer p, ItemStack s) {
        int v = variant(s);
        say(p, "candy." + v);
        switch (v) {
            case 0 -> fx(p, ModEffects.PERSUASION, 120, 0);                                  // 銀舌頭
            case 1 -> { fx(p, ModEffects.NUMB, 60, 0); }                                     // 咀嚼子彈：失去觸覺
            case 2 -> {                                                                       // 槍糖
                ItemStack g = stack("candy_gun", 1);
                edit(g, t -> t.putLong("until", now(p.level()) + 60 * SEC));
                give(p, g);
            }
            case 3 -> ObjectLife.flatten(p, 20);                                              // 紙片人斯坦利
            case 4 -> { fx(p, MobEffects.POISON, 5, 0); fx(p, ModEffects.ACID, 60, 0); }      // 危害廢料
            case 5 -> { }                                                                     // 天才糖：只是自覺聰明
            default -> sanity(p, 5);                                                          // 杏仁薄荷糖
        }
        if (dose(p, "candy", 6 * HOUR) > 8) { say(p, "candy.crave"); sanity(p, -10); }
    }

    private static void starCandy(ServerPlayer p, int doses) {
        p.causeFoodExhaustion(-4);
        fx(p, MobEffects.REGENERATION, 5, 0);
        fx(p, MobEffects.MOVEMENT_SPEED, 15, 0);
        for (var e : List.of(MobEffects.CONFUSION, MobEffects.DARKNESS)) p.removeEffect(e);
        sanity(p, 14);
        if (doses > 0 && dose(p, "star", 4 * HOUR) > 10) { say(p, "star.addict"); sanity(p, -20); }
    }

    // ---------- 油膩棉花糖 ----------
    private static void marshmallow(ServerPlayer p, ItemStack s) {
        CompoundTag d = pd(p);
        int n = d.getInt("marsh") + 1;
        d.putInt("marsh", n);
        d.putLong("marsh_t", now(p.level()));
        if (tag(s).getBoolean("melted")) { p.getFoodData().eat(3, 0.6f); fx(p, MobEffects.MOVEMENT_SPEED, 40, 0); fx(p, MobEffects.DIG_SPEED, 40, 0); sanity(p, 4); }
        else { fx(p, MobEffects.MOVEMENT_SLOWDOWN, 40, 0); fx(p, MobEffects.DIG_SLOWDOWN, 40, 0); say(p, "marsh.raw"); }
        if (n >= 100) { say(p, "marsh.turn"); p.hurt(p.damageSources().genericKill(), 1000); d.putInt("marsh", 0); }
        else if (n >= 50) { say(p, "marsh.skin"); fx(p, MobEffects.WEAKNESS, 120, 1); fx(p, MobEffects.JUMP, 120, 1); }
        else if (n > 30) { say(p, "marsh.ache"); fx(p, MobEffects.CONFUSION, 15, 0); p.hurt(p.damageSources().magic(), 2); }
    }

    // ---------- 暗黑修復瓶：先看晶體的顏色 ----------
    private static void vial(ServerPlayer p, int v) {
        say(p, "vial." + v);
        switch (v) {
            case 0 -> { p.removeEffect(MobEffects.POISON); p.removeEffect(MobEffects.WITHER); p.removeEffect(MobEffects.HUNGER); fx(p, MobEffects.REGENERATION, 45, 1); } // 綠松石
            case 1 -> { p.hurt(p.damageSources().magic(), 12); fx(p, MobEffects.WITHER, 15, 1); }                     // 紫
            case 2 -> { p.getFoodData().eat(8, 1); fx(p, MobEffects.MOVEMENT_SPEED, 120, 1); p.igniteForSeconds(2); } // 寶石紅
            case 3 -> { p.heal(20); later(p, 60 * SEC, "crystal", t -> t.putInt("n", 0)); }                            // 瑪瑙黑：先癒合，再晶化
            case 4 -> { fx(p, MobEffects.CONFUSION, 60, 0); sanity(p, 30); later(p, 180 * SEC, "withdrawal"); }       // 深海軍藍
            default -> { fx(p, MobEffects.DARKNESS, 20, 0); sanity(p, -80); later(p, 20 * SEC, "become"); }           // 石英白：變成實體
        }
    }

    // ---------- 超級蘋果 ----------
    private static void apple(ServerPlayer p, int v, RandomSource r) {
        CompoundTag d = pd(p);
        int rad = d.getInt("rad") + new int[]{10, 100, 1000}[v];
        d.putInt("rad", rad);
        switch (v) {
            case 0 -> { fx(p, MobEffects.MOVEMENT_SPEED, 120, 0); fx(p, MobEffects.DIG_SPEED, 120, 0); p.heal(3); }
            case 1 -> { p.heal(14); fx(p, MobEffects.MOVEMENT_SPEED, 180, 1); fx(p, MobEffects.DAMAGE_BOOST, 180, 0); }
            default -> { fx(p, MobEffects.DAMAGE_BOOST, 300, 3); fx(p, MobEffects.MOVEMENT_SPEED, 300, 3); fx(p, MobEffects.JUMP, 300, 3); fx(p, MobEffects.DAMAGE_RESISTANCE, 300, 2);
                if (r.nextInt(20) == 0) later(p, 300 * SEC, "rad_death"); }
        }
        if (rad >= 1000) { say(p, "apple.sick"); later(p, 60 * SEC, "rad", t -> t.putInt("n", 8)); d.putInt("rad", rad - 1000); }
        else if (rad >= 200) { say(p, "apple.warn"); fx(p, MobEffects.CONFUSION, 20, 0); }
    }

    // =====================================================================================
    //  對著方塊、生物
    // =====================================================================================
    private static boolean hot(BlockState st) {
        return st.is(Blocks.FIRE) || st.is(Blocks.SOUL_FIRE) || st.is(Blocks.LAVA) || st.is(Blocks.MAGMA_BLOCK) || st.is(Blocks.TORCH) || st.is(Blocks.WALL_TORCH) || st.is(Blocks.SOUL_TORCH) || st.is(Blocks.SOUL_WALL_TORCH)
                || (st.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) && st.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                && (st.is(BlockTags.CAMPFIRES) || st.is(BlockTags.CANDLES) || st.is(Blocks.FURNACE) || st.is(Blocks.SMOKER) || st.is(Blocks.BLAST_FURNACE)));
    }

    static boolean useOn(ServerPlayer p, UseOnContext ctx, String id) {
        ItemStack s = ctx.getItemInHand();
        ServerLevel level = p.serverLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState st = level.getBlockState(pos);
        // 火源就在點到的方塊旁邊也算，不必剛好瞄到那根火把
        boolean heat = false;
        for (BlockPos b : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 1, 1))) if (hot(level.getBlockState(b))) { heat = true; break; }
        switch (id) {
            case "object_2" -> { return key(p, s, st, pos, ctx); }
            case "object_28" -> {
                if (!heat) return false;
                edit(s, t -> t.putBoolean("hot", true));
                bar(p, "milk.heated");
                sound(p, SoundEvents.CAMPFIRE_CRACKLE, 1, 1);
                return true;
            }
            case "object_30" -> {   // 融化：火上烤，用掉一瓶杏仁水效果最好
                if (!heat) return false;
                edit(s, t -> t.putBoolean("melted", true));
                sound(p, SoundEvents.CAMPFIRE_CRACKLE, 1, 1.4f);
                bar(p, "marsh.melt");
                return true;
            }
            case "object_201" -> {
                if (!st.is(BlockTags.ICE) && !st.is(BlockTags.SNOW) && !st.is(Blocks.POWDER_SNOW)) return false;
                edit(s, t -> t.putBoolean("frozen", true));
                bar(p, "serum.froze");
                return true;
            }
            case "warpberry_seeds" -> {
                BlockPos up = pos.above();
                if (ctx.getClickedFace() != net.minecraft.core.Direction.UP || !level.getBlockState(up).isAir()
                        || !(st.is(BlockTags.DIRT) || st.is(Blocks.FARMLAND))) { bar(p, "berry.soil"); return false; }
                level.setBlockAndUpdate(up, dev.backrooms.ModBlocks.WARPBERRY_BUSH.get().defaultBlockState());
                sound(p, SoundEvents.CROP_PLANTED, 1, 1);
                used(p, s);
                return true;
            }
            default -> { return false; }
        }
    }

    /** 層級鑰匙：插進門、順時針轉三圈。沒有門的層級，鑰匙會讓牆面浮現一扇門。 */
    private static boolean key(ServerPlayer p, ItemStack s, BlockState st, BlockPos pos, UseOnContext ctx) {
        boolean door = st.getBlock() instanceof DoorBlock || st.getBlock() instanceof ExitDoorBlock;
        ServerLevel level = p.serverLevel();
        if (!tag(s).contains("level")) { bar(p, "key.unknown"); return true; }
        if (!door) {
            boolean doorless = LevelGraph.get(level.dimension()).doors().isEmpty();
            if (!doorless || ctx.getClickedFace().getAxis().isVertical() || !st.isSolid()) return false;
            say(p, "key.surface");
        }
        sound(level, Vec3.atCenterOf(pos), SoundEvents.CHAIN_PLACE, 1, 1.4f);
        sound(level, Vec3.atCenterOf(pos), SoundEvents.IRON_DOOR_OPEN, 1, 0.8f);
        Noclip.travel(p, level(tag(s).getString("level")), Noclip.Mode.DOOR);
        return true;
    }

    static boolean useOnEntity(ServerPlayer p, ItemStack s, LivingEntity e, String id) {
        switch (id) {
            case "object_37" -> {   // 無面靈、獵犬吃了星形糖會變溫順
                if (!isEntity(e, 9) && !isEntity(e, 8)) return false;
                ((BackroomsEntity) e).calm(5 * 60 * SEC);
                p.serverLevel().sendParticles(ParticleTypes.HEART, e.getX(), e.getY() + e.getBbHeight(), e.getZ(), 5, 0.3, 0.2, 0.3, 0);
                used(p, s);
                return true;
            }
            case "object_36" -> {   // 精神紐帶：給刺劍水母戴上
                if (!isEntity(e, 600)) { bar(p, "link.wrong"); return true; }
                e.getPersistentData().putBoolean("backrooms_link", true);
                ((BackroomsEntity) e).setPersistenceRequired();
                ((BackroomsEntity) e).calm(Integer.MAX_VALUE / 2);
                say(p, "link.on");
                used(p, s);
                return true;
            }
            case "object_44" -> {   // 餵腰果水：實體會大幅增強
                e.heal(40);
                fx(e, MobEffects.DAMAGE_BOOST, 300, 2);
                fx(e, MobEffects.MOVEMENT_SPEED, 300, 1);
                used(p, s);
                return true;
            }
            case "object_7", "object_80" -> { return false; }
            case "object_92" -> { return false; }
            default -> { return false; }
        }
    }

    // =====================================================================================
    //  帶在身上：每秒一次
    // =====================================================================================
    static void carried(ServerPlayer p, ItemStack s, String id, int slot, boolean held) {
        ServerLevel level = p.serverLevel();
        RandomSource r = p.getRandom();
        CompoundTag t = tag(s);
        long now = now(level);
        switch (id) {
            case "object_2" -> {   // 鑰匙只屬於它被找到的那一層
                if (!t.contains("level")) { String lv = level.dimension().location().getPath(); if (Levels.isBackrooms(level.dimension())) edit(s, x -> x.putString("level", lv)); }
                else if (held && p.isInWater()) bar(p, "key.points", ExitInfo.levelName(level(t.getString("level"))));
            }
            case "object_7" -> {
                if (t.contains("mem") && held) {
                    int n = near(level, p.position(), 20, e -> e != p && hostile(e)).size();
                    if (n > 0) bar(p, "jar.warn", n);
                }
            }
            case "object_12" -> { if (Sanity.get(p) < 45 && r.nextInt(8) == 0) shatter(p, s); }
            case "object_16" -> { if (pd(p).getLong("royal_dull") > now && pd(p).getLong("royal_full") < now + DAY && r.nextInt(120) == 0) ObjectLife.crave(p, s); }
            case "object_17" -> {   // 30 米內的人和實體都會害怕
                for (LivingEntity e : near(level, p.position(), 30, e -> e instanceof BackroomsEntity b && b.def().hostile() && b.def().hp() < 100)) ((BackroomsEntity) e).scare(p.position(), 60);
                if (!p.isCreative()) sanity(p, -0.6f);
            }
            case "object_30" -> { if (now % 200 < 20) lure(p, 24); }
            case "object_44" -> { if (now % 400 < 20) lure(p, 28); }
            case "object_34" -> {   // 播放中：3 米內大多數實體變溫順
                if (!t.getBoolean("on")) return;
                int left = t.getInt("left") > 0 ? t.getInt("left") - 1 : 120 + r.nextInt(180);
                edit(s, x -> x.putInt("left", left));
                if (now % 160 < 20) p.playNotifySound(SoundEvents.MUSIC_DISC_FAR.value(), net.minecraft.sounds.SoundSource.RECORDS, 0f, 1f);
                if (left % 4 == 0) sound(p, SoundEvents.NOTE_BLOCK_HARP.value(), 0.5f, 0.6f + r.nextInt(8) * 0.1f);
                for (LivingEntity e : near(level, p.position(), 3.5, e -> e instanceof BackroomsEntity b && b.def().hp() < 100)) ((BackroomsEntity) e).calm(100);
                if (left == 1) { edit(s, x -> x.putBoolean("on", false)); bar(p, "tape.end"); }
            }
            case "object_42" -> { if (variant(s) == 2 && r.nextInt(1800) == 0) { s.shrink(1); level.explode(null, p.getX(), p.getY() + 1, p.getZ(), 3, false, Level.ExplosionInteraction.NONE); say(p, "lightning.black"); } }
            case "object_45" -> { if (held) strings(p); }
            case "object_49" -> {
                if (t.contains("armed") && now >= t.getLong("armed")) {   // 按了卻沒丟出去
                    edit(s, x -> x.remove("armed"));
                    say(p, "cube.self");
                    p.hurt(p.damageSources().inWall(), 1000);
                }
            }
            case "object_64" -> { if (r.nextInt(240) == 0) say(p, "whisper.urge"); }
            case "object_68" -> {
                if (!t.getBoolean("on")) return;
                int n = t.getInt("t") + 1;
                edit(s, x -> x.putInt("t", n));
                sanity(p, 0.6f);
                p.removeEffect(MobEffects.CONFUSION);
                if (n % 10 == 0) p.heal(1);
                fx(p, ModEffects.HUSH, 3, 0);
                if (n > 420 && n % 30 == 0) { p.hurt(p.damageSources().magic(), 3); fx(p, MobEffects.BLINDNESS, 5, 0); say(p, "ottava.side"); }   // 用太久的副作用
            }
            case "object_75" -> {
                if (!t.contains("until")) edit(s, x -> x.putLong("until", now + 60 * SEC));
                else if (now > t.getLong("until")) { s.setCount(0); bar(p, "chekhov.gone"); }
            }
            case "object_77" -> {
                if (!held) { if (r.nextInt(20) == 0) { s.setCount(0); ObjectLife.radioLeaves(p); } }
                else if (now % 120 < 20) say(p, "radio." + r.nextInt(12));
            }
            case "candy_gun", "tarot_gun" -> { if (t.contains("until") && now > t.getLong("until")) s.setCount(0); }
            case "object_82" -> { if (r.nextInt(5400) == 0) { say(p, "sage.curse"); Noclip.randomJump(p); } }   // 可能被附了咒
            case "object_95" -> {
                CompoundTag d = pd(p);
                if (!d.contains("apotheosis")) d.putLong("apotheosis", now + 6000 + r.nextInt(4 * DAY));
                long left = d.getLong("apotheosis") - now;
                if (left <= 0) { ObjectLife.mandela(p); d.putLong("apotheosis", now + 6000 + r.nextInt(4 * DAY)); }
                else if (left < 1200 && now % 200 < 20) { sanity(p, -2); bar(p, "apotheosis.near"); }
            }
            case "object_101" -> {   // 福友玉：附近有實體就發光，越亮越危險
                double worst = 0;
                for (LivingEntity e : near(level, p.position(), 24, e -> e instanceof BackroomsEntity b && !Set.of(9, 41, 137).contains(b.def().n())))
                    worst = Math.max(worst, ((BackroomsEntity) e).def().hostile() ? ((BackroomsEntity) e).def().hp() * ((BackroomsEntity) e).def().dmg() : 1);
                int d = worst == 0 ? 0 : worst < 60 ? 1 : worst < 220 ? 2 : worst < 500 ? 3 : 4;
                if (t.getInt("danger") != d) edit(s, x -> { x.putInt("danger", d); x.putBoolean("on", d >= 2); });
            }
            case "object_216" -> { if (t.getBoolean("on")) heluum(p, s); }
            case "object_36" -> { }
            case "object_40" -> { }
            default -> { }
        }
    }

    /** 氣味引來實體。 */
    private static void lure(ServerPlayer p, double range) {
        for (LivingEntity e : near(p.level(), p.position(), range, e -> e instanceof BackroomsEntity b && b.def().hostile() && b.getTarget() == null))
            ((BackroomsEntity) e).getNavigation().moveTo(p, 1.0);
    }

    /** 海魯姆神燈：4.6 米內的敵意實體被灼傷，9 米內不敢靠近；溫暖、平靜。要靠信念維持。 */
    private static void heluum(ServerPlayer p, ItemStack s) {
        if (Sanity.get(p) < 12) { edit(s, t -> t.putBoolean("on", false)); say(p, "heluum.out"); return; }
        sanity(p, 0.35f);
        for (LivingEntity e : near(p.level(), p.position(), 9.2, e -> e != p && hostile(e))) {
            if (e.distanceTo(p) < 4.6) { e.igniteForSeconds(3); e.hurt(p.damageSources().onFire(), 3); }
            if (e instanceof BackroomsEntity b) b.scare(p.position(), 180 * SEC / 2);
        }
    }

    // =====================================================================================
    //  各別的機制
    // =====================================================================================
    private static void toggle(ServerPlayer p, ItemStack s) {
        boolean on = !tag(s).getBoolean("on");
        edit(s, t -> { t.putBoolean("on", on); if (on) t.putInt("t", 0); });
        sound(p, on ? SoundEvents.LEVER_CLICK : SoundEvents.STONE_BUTTON_CLICK_OFF, 0.7f, on ? 1.2f : 0.9f);
    }

    static void shatter(ServerPlayer p, ItemStack s) {   // 告死裂片：不傷身體，但你會看見自己的死亡
        s.shrink(1);
        sound(p, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.4f, 0.5f);
        float fear = 100 - Sanity.get(p);
        fx(p, MobEffects.BLINDNESS, 3 + (int) (fear / 10), 0);
        fx(p, MobEffects.DARKNESS, 10 + (int) (fear / 4), 0);
        sanity(p, -15 - fear / 4);
        say(p, "shard.death." + p.getRandom().nextInt(4));
    }

    /** 能充電的東西：手電筒、P.D.C.、現實滯後機、機械寵物。 */
    public static boolean chargeable(ItemStack s) { return s.is(ModItems.FLASHLIGHT.get()) || is(s, "object_93") || is(s, "object_86") || is(s, "object_33"); }

    public static void charge(ItemStack s) {
        if (s.is(ModItems.FLASHLIGHT.get())) s.setDamageValue(0);
        else edit(s, t -> { t.putInt("power", 0); t.putInt("drain", 0); });
    }

    private static BlockPos nearestBlockWithin(ServerLevel l, BlockPos at, int r, String block) {
        var b = BuiltInRegistries.BLOCK.get(dev.backrooms.BackroomsMod.id(block));
        for (BlockPos q : BlockPos.withinManhattan(at, r, r, r)) if (l.getBlockState(q).is(b) || l.getBlockState(q).is(dev.backrooms.ModBlocks.WALLPAPER_OUTLET.get())) return q.immutable();
        return null;
    }

    static void shoot(ServerPlayer p, ItemStack s, float speed, int n) {
        shootAs(p, s.copyWithCount(1), speed, n);
        if (!Set.of("candy_gun", "object_71").contains(((ObjectItem) s.getItem()).def.id())) used(p, s);
    }

    static void shootAs(ServerPlayer p, ItemStack proj, float speed, int n) {
        String id = ((ObjectItem) proj.getItem()).def.id();
        for (int i = 0; i < n; i++) {
            ObjectProjectile pr = new ObjectProjectile(ModEntities.OBJECT_PROJECTILE.get(), p, p.level());
            pr.setItem(proj);
            pr.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, speed, n > 1 ? 8 : id.equals("object_71") ? 14 : 0.6f);
            p.level().addFreshEntity(pr);
        }
        if (n == 1) sound(p, SoundEvents.SNOWBALL_THROW, 0.6f, 0.6f);
    }

    // ---------- 滋水槍：效果看裝了什麼 ----------
    private static void squirt(ServerPlayer p, ItemStack s, ItemStack o) {
        String liquid = o.is(Items.WATER_BUCKET) || o.is(Items.POTION) ? "water" : o.is(ModItems.ALMOND_WATER.get()) || is(o, "boiled_almond") ? "almond" : is(o, "object_44") ? "cashew"
                : is(o, "object_3") ? "repellent" : is(o, "fire_oil") ? "fire_oil" : is(o, "object_48") || is(o, "pain_water") ? "pain" : is(o, "memory_juice") || is(o, "raw_memory") ? "memory" : "";
        CompoundTag t = tag(s);
        if (!liquid.isEmpty()) {
            int shots = o.is(Items.WATER_BUCKET) ? 24 : 8;
            boolean bucket = o.is(Items.WATER_BUCKET);
            used(p, o);
            give(p, new ItemStack(bucket ? Items.BUCKET : Items.GLASS_BOTTLE));
            edit(s, x -> { x.putInt("shots", (x.getString("liquid").equals(liquid) ? x.getInt("shots") : 0) + shots); x.putString("liquid", liquid); });
            sound(p, SoundEvents.BOTTLE_FILL, 1, 1);
            bar(p, "squirt.loaded", Component.translatable("backrooms.o.liquid." + liquid));
            return;
        }
        if (t.getInt("shots") <= 0) { bar(p, "squirt.empty"); return; }
        String l = t.getString("liquid");
        edit(s, x -> x.putInt("shots", x.getInt("shots") - 1));
        if (p.isShiftKeyDown()) {   // 射進自己嘴裡
            switch (l) {
                case "almond" -> sanity(p, 5);
                case "cashew" -> fx(p, MobEffects.WITHER, 8, 1);
                case "pain" -> fx(p, MobEffects.WITHER, 10, 2);
                case "fire_oil" -> p.igniteForSeconds(4);
                case "memory" -> forget(p);
                default -> { }
            }
            return;
        }
        ItemStack shot = stack("object_19", 1);
        edit(shot, x -> x.putString("liquid", l));
        shootAs(p, shot, 1.5f, 1);
        cd(p, s, 8);
    }

    // ---------- 反歐幾里得裝置：讓遠處變近 ----------
    private static final java.util.Map<String, Integer> FUEL = java.util.Map.of("minecraft:diamond", 24, "minecraft:copper_ingot", 6, "minecraft:slime_ball", 5,
            "minecraft:iron_ingot", 4, "minecraft:paper", 1, "minecraft:coal", 2);

    private static boolean deuclidator(ServerPlayer p, ItemStack s, ItemStack o) {
        Integer f = o.isEmpty() ? null : FUEL.get(BuiltInRegistries.ITEM.getKey(o.getItem()).toString());
        if (f != null) {
            used(p, o);
            edit(s, t -> t.putInt("fuel", t.getInt("fuel") + f));
            sound(p, SoundEvents.CRAFTER_CRAFT, 1, 0.8f);
            bar(p, "fuel", tag(s).getInt("fuel"));
            return true;
        }
        int fuel = tag(s).getInt("fuel");
        if (fuel <= 0 && !p.getAbilities().instabuild) { bar(p, "deucl.empty"); return true; }
        ServerLevel level = p.serverLevel();
        LivingEntity target = lookedAt(p, 50);
        if (target != null) {   // 對準生物：把它那裡的空間扭到半空或地下
            boolean up = p.getRandom().nextBoolean();
            if (up) { target.teleportTo(target.getX(), target.getY() + 7, target.getZ()); target.hasImpulse = true; target.fallDistance = 9; }
            else { target.teleportTo(target.getX(), target.getY() - 1.2, target.getZ()); target.hurt(p.damageSources().inWall(), 12); }
            sound(target, SoundEvents.ENDERMAN_TELEPORT, 1, 0.5f);
        } else {
            Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
            var hit = level.clip(new ClipContext(eye, eye.add(look.scale(50)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            Vec3 to = hit.getLocation().subtract(look.scale(0.6));
            BlockPos b = BlockPos.containing(to);
            for (int i = 0; i < 50 && level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty(); i++) b = b.below();
            if (!level.getBlockState(b).getCollisionShape(level, b).isEmpty() || !level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty()) { bar(p, "deucl.fail"); return true; }
            p.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
            p.fallDistance = 0;
            sound(p, SoundEvents.BEACON_POWER_SELECT, 0.8f, 1.6f);
        }
        edit(s, t -> t.putInt("fuel", Math.max(0, fuel - 1)));
        fx(p, MobEffects.CONFUSION, 5, 0);
        if (dose(p, "deucl", DAY / 4) > 20) { sanity(p, -25); fx(p, MobEffects.DARKNESS, 20, 0); say(p, "deucl.much"); } else sanity(p, -2);
        cd(p, s, 30);
        return true;
    }

    // ---------- 赫爾墨斯裝置 ----------
    private static final int[] RANGES = {50, 25, 10, 2, 80};

    static int hermesRange(ItemStack s) { return RANGES[Math.floorMod(tag(s).getInt("range"), RANGES.length)]; }

    /**
     * 缸裡的大腦想像目前層級前後各 N 層，電流通過插頭時就把你送過去。
     * 副手拿：苦痛汁液 → 調整範圍；大腦 → 換掉退化的大腦。電流：一顆電池（或站在插座旁）。
     */
    private static boolean hermes(ServerPlayer p, ItemStack s, ItemStack o) {
        if (is(o, "object_48")) {
            used(p, o);
            edit(s, t -> t.putInt("range", (t.getInt("range") + 1) % RANGES.length));
            sound(p, SoundEvents.BREWING_STAND_BREW, 1, 0.7f);
            bar(p, "hermes.range", hermesRange(s));
            return true;
        }
        if (is(o, "brain")) {
            if (s.getDamageValue() == 0) { bar(p, "hermes.fresh"); return true; }
            used(p, o);
            s.setDamageValue(0);
            sound(p, SoundEvents.HONEY_BLOCK_PLACE, 1, 0.6f);
            bar(p, "hermes.swapped");
            return true;
        }
        if (s.getDamageValue() >= s.getMaxDamage() - 1) { bar(p, "hermes.dead"); return true; }
        ServerLevel level = p.serverLevel();
        int here = levelNumber(level.dimension());
        if (here < 0) { bar(p, "hermes.lost"); return true; }
        if (nearestBlockWithin(level, p.blockPosition(), 3, "object_41") == null && !battery(p)) return true;
        int range = hermesRange(s);
        List<Integer> options = new ArrayList<>();
        for (var i : Levels.ALL) { int n = levelNumber(i.key()); if (n >= 0 && n != here && Math.abs(n - here) <= range) options.add(n); }
        if (options.isEmpty()) return true;
        int to = options.get(p.getRandom().nextInt(options.size()));
        s.setDamageValue(s.getDamageValue() + 1);
        for (ServerPlayer q : level.getPlayers(q -> q.distanceTo(p) < 12)) q.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket(
                ParticleTypes.ELECTRIC_SPARK, true, p.getX(), p.getY() + 1, p.getZ(), 0.6f, 0.9f, 0.6f, 0.4f, 80));
        sound(p, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.6f, 1.6f);
        // 上限 150 公斤：帶太多東西時，只有一部分會跟著過去
        var inv = p.getInventory();
        int full = 0;
        List<Integer> loose = new ArrayList<>();
        for (int i = 0; i < 36; i++) if (!inv.getItem(i).isEmpty()) { full++; if (inv.getItem(i) != s && i >= 9) loose.add(i); }
        if (full > 30 && !loose.isEmpty() && !p.getAbilities().instabuild) {
            for (int k = 0; k < 2 + p.getRandom().nextInt(3) && !loose.isEmpty(); k++) p.drop(inv.removeItemNoUpdate(loose.remove(p.getRandom().nextInt(loose.size()))), false);
            say(p, "hermes.heavy");
        }
        Noclip.travel(p, level("level_" + to), Noclip.Mode.NOCLIP);
        int left = s.getMaxDamage() - 1 - s.getDamageValue();
        say(p, left <= 2 ? "hermes.decay" : "hermes.jump", here, to, left);
        cd(p, s, 60);
        return true;
    }

    // ---------- 阿里阿德涅之弦：握著就知道方向 ----------
    private static void strings(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        BlockPos exit = nearestExit(l, p.blockPosition());
        BlockPos base = nearestBlock(l, p.blockPosition(), 6, st -> st.getBlock() instanceof PropBlock b && b.isBase());
        var foes = near(l, p.position(), 40, e -> e != p && hostile(e));
        Component none = Component.literal("—");
        bar(p, "string.points", exit == null ? none : arrow(p, exit), base == null ? none : arrow(p, base),
                foes.isEmpty() ? none : arrow(p, foes.stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(p))).get().blockPosition()));
    }

    // ---------- 現實滯後機 ----------
    private static void lag(ServerPlayer p, ItemStack s, RandomSource r) {
        int heat = Math.max(0, tag(s).getInt("heat") - (int) ((now(p.level()) - tag(s).getLong("last")) / 100));
        int power = tag(s).getInt("power");
        if (power >= 12) { bar(p, "lag.power"); return; }
        edit(s, t -> { t.putInt("heat", heat + 1); t.putLong("last", now(p.level())); t.putInt("power", power + 1); });
        Vec3 look = p.getLookAngle();
        int n = 0;
        for (LivingEntity e : near(p.level(), p.position(), 18, e -> e != p)) {
            Vec3 to = e.position().subtract(p.position());
            if (to.normalize().dot(look) < 0.82) continue;
            if (e instanceof BackroomsEntity b) b.stutter(8 * SEC);
            else fx(e, MobEffects.MOVEMENT_SLOWDOWN, 8, 6);
            n++;
        }
        for (int i = 2; i < 18; i += 2) p.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX() + look.x * i, p.getEyeY() + look.y * i, p.getZ() + look.z * i, 6 + i, i * 0.25, i * 0.25, i * 0.25, 0);
        sound(p, SoundEvents.BEACON_DEACTIVATE, 1, 0.5f);
        if (heat >= 5) {   // 過熱
            s.shrink(1);
            p.level().explode(null, p.getX(), p.getY() + 1, p.getZ(), 5, false, Level.ExplosionInteraction.NONE);
            say(p, "lag.boom");
            Noclip.randomJump(p);
        } else if (heat >= 3) bar(p, "lag.hot"); else bar(p, "lag.pulse", n);
        cd(p, s, 40);
    }

    // ---------- P.D.C. 與 Back OS ----------
    private static void pdc(ServerPlayer p, ItemStack s) {
        int drain = tag(s).getInt("drain");
        if (drain >= 10) { bar(p, "pdc.dead"); return; }
        edit(s, t -> t.putInt("drain", drain + 1));
        var info = Levels.of(p.level().dimension());
        if (info == null) { bar(p, "pdc.nowifi"); return; }
        if (info.sanityDrain() > 0.1f && p.getRandom().nextInt(3) == 0) { bar(p, "pdc.nowifi"); cd(p, s, 60); return; }   // 越不穩定的層級越容易斷線
        ExitInfo.send(p, p.level().dimension());
        if (tag(s).getBoolean("os")) {
            var ents = dev.backrooms.entity.EntityDef.BY_LEVEL.getOrDefault(info.id(), List.of());
            var line = Component.empty();
            for (int i = 0; i < Math.min(12, ents.size()); i++) line.append(i > 0 ? ", " : "").append(Component.translatable("entity.backrooms.e_" + ents.get(i).n()));
            say(p, "os.entities", ents.isEmpty() ? Component.literal("—") : line);
            say(p, "os.chat." + p.getRandom().nextInt(6));
        }
        cd(p, s, 40);
    }

    // ---------- 致那些空洞的人 ----------
    private static void usb(ServerPlayer p, ItemStack s, ItemStack o, RandomSource r) {
        if (!p.getInventory().hasAnyMatching(x -> is(x, "gloves"))) { p.hurt(p.damageSources().cactus(), 3); bar(p, "usb.cut"); return; }
        if (tag(s).getBoolean("bye")) { say(p, "usb.bye"); return; }
        if (!is(o, "object_93")) {
            if (chargeable(o)) { edit(s, t -> t.putBoolean("bye", true)); say(p, "usb.bye"); } else bar(p, "usb.need_pc");
            return;
        }
        if (cooling(p, "usb") > 0) { say(p, "usb.early"); return; }
        cool(p, "usb", 2 * HOUR + r.nextInt(2 * HOUR));
        int k = r.nextInt(4);
        say(p, "usb.poem." + k + ".0");
        say(p, "usb.poem." + k + ".1");
        say(p, "usb.poem." + k + ".2");
        later(p, 2 * DAY + r.nextInt(DAY), "prophecy", t -> t.putInt("n", k));   // 兩到三天內應驗
    }

    // ---------- 信 ----------
    private static void letter(ServerPlayer p, ItemStack s, RandomSource r) {
        s.shrink(1);
        fx(p, MobEffects.BLINDNESS, 25, 0);
        pd(p).putBoolean("letter_read", true);
        for (int i = 0; i < 4; i++) { int k = i; later(p, (3 + i * 5) * SEC, "letter_line", t -> t.putInt("n", k)); }
        String[] homes = {"level_48", "level_48", "level_48", "level_11", "level_10", "level_13"};
        later(p, 24 * SEC, "letter_go", t -> t.putString("to", homes[r.nextInt(homes.length)]));
        sanity(p, 100);
    }

    // ---------- TCG ----------
    private static void tcg(ServerPlayer p, ItemStack s, RandomSource r) {
        used(p, s);
        for (int i = 0; i < 5; i++) {
            ItemStack c = stack("tcg_card", 1);
            int rare = i < 3 ? 0 : i == 3 ? 1 + (r.nextInt(4) == 0 ? 1 : 0) : r.nextInt(12) == 0 ? 3 : r.nextInt(3) == 0 ? 2 : 1;
            String name;
            switch (r.nextInt(3)) {
                case 0 -> { var a = Levels.ALL; name = "backrooms.level." + a.get(r.nextInt(a.size())).id(); }
                case 1 -> { var a = dev.backrooms.entity.EntityDef.ALL; name = "entity.backrooms.e_" + a.get(r.nextInt(a.size())).n(); }
                default -> { var a = ObjectDef.ALL.values().stream().filter(d -> d.n() > 0).toList(); name = "item.backrooms." + a.get(r.nextInt(a.size())).id(); }
            }
            edit(c, t -> { t.putString("name", name); t.putInt("r", rare); });
            give(p, c);
            say(p, "tcg.card", Component.translatable(name), Component.translatable("backrooms.o.tcg.rarity." + rare));
        }
        sound(p, SoundEvents.BOOK_PAGE_TURN, 1, 1.4f);
    }

    // ---------- 通靈板：和逝去的朋友說話 ----------
    private static void ouija(ServerPlayer p, ItemStack s, RandomSource r) {
        if (cooling(p, "ouija") > 0) { say(p, "ouija.rest"); return; }
        int n = tag(s).getInt("q");
        say(p, "ouija." + (n == 0 ? "hello" : "a." + r.nextInt(10)));
        sound(p, SoundEvents.WOOD_HIT, 0.6f, 0.6f);
        if (n >= 8) { edit(s, t -> t.putInt("q", 0)); cool(p, "ouija", 4 * HOUR); say(p, "ouija.bye"); sanity(p, r.nextInt(4) == 0 ? -30 : 20); }
        else { edit(s, t -> t.putInt("q", n + 1)); sanity(p, 2); }
        cd(p, s, 40);
    }

    // ---------- 利維坦之牙 ----------
    private static void tooth(ServerPlayer p, ItemStack s, ItemStack tag) {
        if (!tag.is(Items.NAME_TAG) || !tag.has(DataComponents.CUSTOM_NAME)) { say(p, "tooth.need"); return; }
        String name = tag.getHoverName().getString();
        var loved = p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(24), e -> e != p && e.hasCustomName() && e.getCustomName().getString().equals(name));
        LivingEntity who = loved.isEmpty() ? null : loved.get(0);
        tag.shrink(1);
        s.shrink(1);
        if (who != null && ((who instanceof TamableAnimal t && t.isOwnedBy(p) && who.tickCount > 6000) || who instanceof ServerPlayer)) {
            say(p, "tooth.home", name);
            who.hurt(p.damageSources().genericKill(), 10000);
            Noclip.sendHome(p);
            return;
        }
        // 愛有瑕疵：取走你最珍貴的東西
        ItemStack best = ItemStack.EMPTY;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack x = p.getInventory().getItem(i);
            if (!x.isEmpty() && (best.isEmpty() || x.getRarity().ordinal() * 100 + x.getMaxDamage() / 10 > best.getRarity().ordinal() * 100 + best.getMaxDamage() / 10)) best = x;
        }
        say(p, "tooth.take", best.isEmpty() ? Component.literal("—") : best.getHoverName().copy());
        best.setCount(0);
        p.hurt(p.damageSources().magic(), 15);
        sanity(p, -60);
    }

    // ---------- 命運之骰 ----------
    private static void dice(ServerPlayer p, ItemStack s, RandomSource r) {
        ServerLevel level = p.serverLevel();
        int k = r.nextInt(10);
        say(p, "dice." + k);
        sound(p, SoundEvents.BONE_BLOCK_HIT, 1, 1.2f);
        switch (k) {
            case 0 -> { give(p, new ItemStack(Items.GOLD_INGOT, 24)); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 600, 2); }          // 發財：重得走不動
            case 1 -> { p.heal(40); fx(p, MobEffects.HUNGER, 300, 3); }                                                     // 不再受傷：餓
            case 2 -> { give(p, stack("object_16", 1)); later(p, 60 * SEC, "royal_crave"); pd(p).putLong("royal_dull", now(level) + 6L * DAY); }
            case 3 -> { for (LivingEntity e : near(level, p.position(), 40, e -> e != p && hostile(e))) e.discard(); fx(p, MobEffects.BLINDNESS, 60, 0); }  // 看不見怪物
            case 4 -> { Noclip.travel(p, level("level_6"), Noclip.Mode.NOCLIP); }                                             // 離開這裡
            case 5 -> { fx(p, MobEffects.MOVEMENT_SPEED, 300, 4); fx(p, MobEffects.CONFUSION, 60, 0); }
            case 6 -> { var e = ModEntities.MOBS.get(9).get().create(level); if (e != null) { e.moveTo(p.getX() + 1, p.getY(), p.getZ()); level.addFreshEntity(e); } sanity(p, -15); } // 朋友：沒有臉
            case 7 -> later(p, 5 * SEC, "dice_spin", t -> t.putInt("n", 0));                                                  // 停不下來
            case 8 -> { }                                                                                                    // 空白的那一面
            default -> { sanity(p, 100); p.setHealth(Math.max(1, p.getHealth() / 4)); }
        }
        cd(p, s, 60 * SEC);
    }

    // ---------- 書 ----------
    /** 打開一本書（內容是翻譯鍵 backrooms.book.<id>.<頁>）。 */
    static void openBook(ServerPlayer p, ItemStack s, InteractionHand hand, String id, int pages) {
        if (!s.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
            var list = new ArrayList<net.minecraft.server.network.Filterable<Component>>();
            for (int i = 0; i < pages; i++) list.add(net.minecraft.server.network.Filterable.passThrough(Component.translatable("backrooms.book." + id + "." + i)));
            s.set(DataComponents.WRITTEN_BOOK_CONTENT, new net.minecraft.world.item.component.WrittenBookContent(
                    net.minecraft.server.network.Filterable.passThrough(id), "?", 0, list, true));
            p.containerMenu.broadcastChanges();
        }
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundOpenBookPacket(hand));
    }

    // ---------- 有事將要發生：朝 2029-09-07 02:38:13 倒數 ----------
    public static String countdown() {
        var d = java.time.Duration.between(java.time.LocalDateTime.now(), java.time.LocalDateTime.of(2029, 9, 7, 2, 38, 13));
        if (d.isNegative()) d = d.negated();
        return d.toDays() + ":" + String.format("%02d:%02d:%02d", d.toHoursPart(), d.toMinutesPart(), d.toSecondsPart());
    }

    /** 隨機決定款式。暗黑修復瓶和鑰匙看層級。 */
    /** 給 /backrooms objects use：右鍵、吃喝、帶在身上，全部跑一遍。 */
    public static void test(ServerPlayer p, ObjectDef d, int v) {
        ItemStack s = stack(d.id(), 1, d.vars() > 0 ? v : -1);
        p.getInventory().setItem(p.getInventory().selected, s);
        s.inventoryTick(p.level(), p, p.getInventory().selected, true);
        if (!(s.getItem() instanceof ObjectItem)) return;
        for (int i = 0; i < 3; i++) carried(p, s, d.id(), p.getInventory().selected, i % 2 == 0);
        ItemStack two = p.getMainHandItem();
        if (d.usesItem()) consume(p, s.copyWithCount(1), d.id());
        if (!d.usesItem() || hasSneakUse(d.id())) use(p, two, InteractionHand.MAIN_HAND, d.id());
        p.getInventory().setItem(p.getInventory().selected, ItemStack.EMPTY);
    }

    static int rollVariant(ObjectDef d, ServerPlayer p) {
        int n = levelNumber(p.level().dimension());
        if (d.id().equals("object_35")) return switch (n) { case 143 -> 0; case 205, 260, 299 -> 1; case 158 -> 2; case 197 -> 4; default -> 3; };
        if (d.id().equals("object_42")) return p.getRandom().nextInt(10) == 0 ? 2 : p.getRandom().nextInt(4) == 0 ? 1 : 0;
        if (d.id().equals("object_73")) return p.getRandom().nextInt(10) < 6 ? 0 : p.getRandom().nextInt(4) < 3 ? 1 : 2;
        return p.getRandom().nextInt(d.vars());
    }

    private ObjectUse() {}
}
