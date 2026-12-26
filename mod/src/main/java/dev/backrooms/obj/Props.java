package dev.backrooms.obj;

import static dev.backrooms.obj.Obj.*;

import dev.backrooms.ModEffects;
import dev.backrooms.ModEntities;
import dev.backrooms.Noclip;
import dev.backrooms.block.PropBlock;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.item.ObjectUse;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** 固定在某處的物品與設施：右鍵、敲打、靠近時各自的反應。 */
public final class Props {
    private static long hash(BlockPos p, int salt) { return dev.backrooms.gen.G.h(salt, p.getX(), p.getZ(), p.getY()); }

    private static String at(String k, BlockPos p) { return k + "_" + p.asLong(); }

    private static void used(ServerLevel l, BlockPos pos, BlockState s) { l.setBlockAndUpdate(pos, s.setValue(PropBlock.USED, true)); }

    // =====================================================================================
    //  右鍵
    // =====================================================================================
    public static void use(ServerPlayer p, ServerLevel l, BlockPos pos, BlockState s, PropBlock b, ItemStack held) {
        RandomSource r = p.getRandom();
        CompoundTag d = pd(p);
        Vec3 c = Vec3.atCenterOf(pos);
        if (!b.kind.shop().isEmpty()) {
            if (b.kind.id().equals("meg_desk")) megDesk(p, held);
            sound(l, c, SoundEvents.VILLAGER_YES, 0.4f, 0.9f);
            Shops.open(p, b.kind.shop());
            return;
        }
        switch (b.kind.id()) {
            case "remodel_employee" -> {   // 後室裝修公司員工：直接要，他就會給（現實清新劑、P.D.C.）
                if (cooling(p, "employee") > 0) { say(p, "employee.done"); return; }
                cool(p, "employee", 7 * DAY);
                give(p, stack("object_32", 1));
                give(p, stack("object_93", 1));
                sound(l, c, SoundEvents.VILLAGER_YES, 0.6f, 0.8f);
                say(p, "employee.gift");
            }
            case "object_6" -> say(p, "mirror.look");
            case "object_10" -> {   // 稻草人：在腳下獻一盤食物
                if (d.getLong("permit_from") > 0 && now(l) >= d.getLong("permit_from")) { say(p, "scarecrow.permit"); return; }
                if (held.has(DataComponents.FOOD)) {
                    held.shrink(1);
                    d.putLong("permit_from", now(l) + DAY);
                    say(p, "scarecrow.offer");
                } else say(p, d.contains("permit_from") ? "scarecrow.wait" : "scarecrow.look");
            }
            case "object_11" -> say(p, s.getValue(PropBlock.USED) ? "ghostlight.burst" : "ghostlight.look");
            case "object_18" -> say(p, "phonograph.touch");
            case "object_22" -> wayback(p, l, pos, held);
            case "object_41" -> outlet(p, l, pos, s, held);
            case "object_47" -> backrom(p, l, held, r);
            case "object_52" -> say(p, "herald");
            case "object_60" -> {   // 王座：坐下，偶爾得到祝福
                if (cooling(p, "throne") > 0) { say(p, "throne.sit"); return; }
                cool(p, "throne", DAY / 2);
                sound(l, c, SoundEvents.CHAIN_STEP, 1, 0.6f);
                if (r.nextInt(3) > 0) { say(p, "throne.sit"); return; }
                int k = r.nextInt(5);
                say(p, "throne.bless." + k);
                switch (k) {
                    case 0 -> { sanity(p, 100); fx(p, ModEffects.CLARITY, 600, 0); }
                    case 1 -> dev.backrooms.graph.ExitInfo.send(p, l.dimension());
                    case 2 -> { fx(p, MobEffects.DAMAGE_RESISTANCE, 600, 0); fx(p, MobEffects.DAMAGE_BOOST, 600, 0); }
                    case 3 -> p.giveExperienceLevels(5);
                    default -> { fx(p, MobEffects.HEALTH_BOOST, 1200, 2); p.heal(12); }
                }
            }
            case "object_61" -> {   // 布瑞森的船：搭乘換層時會被「消毒」
                if (cooling(p, "boat") <= 0) { cool(p, "boat", 20 * SEC); pd(p).putLong("boat_ok", now(l) + 20 * SEC); say(p, "boat.warn"); return; }
                List<String> to = new ArrayList<>(List.of("level_10", "level_4", "level_5", "level_8", "level_11"));
                to.remove(l.dimension().location().getPath());
                Noclip.travel(p, level(to.get(r.nextInt(to.size()))), Noclip.Mode.THRESHOLD);
                say(p, "boat.disinfect");
                p.hurt(p.damageSources().magic(), 19);
                fx(p, MobEffects.WITHER, 6, 0);
            }
            case "object_65" -> say(p, "mannequin.look");
            case "object_70" -> {   // 屍體手上的公事包
                if (s.getValue(PropBlock.USED)) { say(p, "corpse.empty"); return; }
                used(l, pos, s);
                sound(l, c, SoundEvents.IRON_TRAPDOOR_OPEN, 0.8f, 1.3f);
                give(p, new ItemStack(List.of(Items.BREAD, Items.COOKED_CHICKEN, Items.BAKED_POTATO, Items.MUSHROOM_STEW).get(r.nextInt(4)), 1));
                give(p, new ItemStack(Items.PAPER, 1 + r.nextInt(3)));
                if (r.nextBoolean()) give(p, stack("almond_water", 1));
                if (r.nextInt(3) == 0) give(p, new ItemStack(List.of(Items.CLOCK, Items.NAME_TAG, Items.SPYGLASS, Items.FEATHER, Items.INK_SAC).get(r.nextInt(5))));
                if (r.nextInt(25) == 0) give(p, stack("object_40", 1));
                say(p, "corpse.look");
            }
            case "lost_corpse" -> {   // 失落一族的屍體：身上可能有聖甲蟲
                if (s.getValue(PropBlock.USED)) { say(p, "lost.empty"); return; }
                used(l, pos, s);
                if (r.nextInt(3) == 0) { give(p, stack("object_14", 1)); say(p, "lost.scarab"); } else { if (r.nextBoolean()) give(p, stack("object_82", 1)); say(p, "lost.nothing"); }
            }
            case "object_81" -> {   // 簡樸的會幕：蹲下＝跪下禱告
                if (!p.isShiftKeyDown()) { say(p, "tabernacle.stand"); return; }
                if (cooling(p, "tabernacle") > 0) { say(p, "tabernacle.quiet"); return; }
                cool(p, "tabernacle", 3 * HOUR);
                say(p, "tabernacle.pray." + r.nextInt(6));
                sanity(p, 25);
                l.sendParticles(ParticleTypes.END_ROD, c.x, c.y + 0.6, c.z, 12, 0.3, 0.4, 0.3, 0.01);
            }
            case "object_84" -> { p.igniteForSeconds(3); p.hurt(p.damageSources().hotFloor(), 5); say(p, "tv.burn"); }
            case "object_89" -> { say(p, "grave.look"); d.putLong("grave", pos.asLong()); }
            case "object_90_clear" -> say(p, "fiber.message." + r.nextInt(6));
            case "object_90_blue" -> { radiation(p, l, pos); l.removeBlock(pos, false); }
            case "object_90_curved" -> { say(p, "fiber.suck"); Noclip.travel(p, dev.backrooms.Levels.ALL.get(r.nextInt(dev.backrooms.Levels.ALL.size())).key(), Noclip.Mode.NOCLIP); }
            case "object_97" -> transmute(p, l, pos, held, r);
            case "wifi_sign" -> say(p, "wifi.sign", wifi(l), Long.toHexString(hash(pos, 21)).substring(0, 8).toUpperCase());
            case "gashapon" -> {   // Level 4 扭蛋機：不用錢、不用插座
                if (cooling(p, "gashapon") > 0) { bar(p, "gashapon.wait"); return; }
                cool(p, "gashapon", 90 * SEC);
                sound(l, c, SoundEvents.DISPENSER_DISPENSE, 1, 1.2f);
                give(p, stack("object_28", 1, r.nextInt(6)));
                bar(p, "gashapon.drop");
            }
            case "slot_machine" -> slots(p, l, c, held, r);
            case "raffle_drum" -> {   // 斯拉姆城鑄造廠抽獎
                if (!is(held, "almond_water") || held.getCount() < 2) { say(p, "raffle.need"); return; }
                held.shrink(2);
                sound(l, c, SoundEvents.NOTE_BLOCK_BELL.value(), 1, 1);
                int k = r.nextInt(100);
                if (k < 12) { give(p, stack("object_68", 1)); say(p, "raffle.win"); }
                else if (k < 14) { give(p, stack("object_66", 1)); say(p, "raffle.tooth"); }
                else if (k < 45) { give(p, stack("object_67", 1, r.nextInt(3))); say(p, "raffle.small"); }
                else say(p, "raffle.lose");
            }
            case "fence_gate_safe" -> {   // Level 9 發光窗子的屋子：保險箱
                if (s.getValue(PropBlock.USED)) { bar(p, "safe.empty"); return; }
                used(l, pos, s);
                give(p, stack("object_51", 1));
                say(p, "pocket.found");
                watch(p);
            }
            case "vat" -> bar(p, "vat");
            default -> { }
        }
    }

    // =====================================================================================
    //  敲打
    // =====================================================================================
    public static void hit(ServerPlayer p, ServerLevel l, BlockPos pos, BlockState s, PropBlock b) {
        switch (b.kind.id()) {
            case "object_6" -> { p.hurt(p.damageSources().thorns(p), 6); say(p, "mirror.hit"); }   // 攻擊會反擊
            case "object_84" -> { p.igniteForSeconds(2); }
            case "object_10" -> { fx(p, MobEffects.UNLUCK, 1200, 1); sanity(p, -10); pd(p).remove("permit_from"); say(p, "scarecrow.anger"); }
            case "object_90_blue" -> radiation(p, l, pos);
            default -> { }
        }
    }

    private static void radiation(ServerPlayer p, ServerLevel l, BlockPos pos) {
        l.sendParticles(ParticleTypes.GLOW, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 60, 1.5, 1.5, 1.5, 0.05);
        say(p, "fiber.blue");
        for (LivingEntity e : near(l, Vec3.atCenterOf(pos), 3.5, e -> true)) { fx(e, MobEffects.WITHER, 40, 3); fx(e, MobEffects.CONFUSION, 40, 0); }
    }

    // =====================================================================================
    //  靠近
    // =====================================================================================
    /** 每秒一次：玩家周圍 6 格內有沒有會起作用的東西。 */
    static void around(ServerPlayer p) {
        if (p.isSpectator()) return;
        ServerLevel l = p.serverLevel();
        CompoundTag d = pd(p);
        long now = now(l);
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-6, -3, -6), p.blockPosition().offset(6, 4, 6))) {
            BlockState s = l.getBlockState(q);
            if (!(s.getBlock() instanceof PropBlock b)) continue;
            BlockPos pos = q.immutable();
            Vec3 c = Vec3.atCenterOf(pos);
            double dist = c.distanceTo(p.getEyePosition());
            boolean sees = p.getLookAngle().dot(c.subtract(p.getEyePosition()).normalize()) > 0.85;
            switch (b.kind.id()) {
                case "object_6" -> {   // 看久了，會映出你最想念的
                    if (!sees || dist > 5) break;
                    int n = d.getInt("mirror") + 1;
                    d.putInt("mirror", n % 24);
                    if (n == 8) say(p, "mirror.see.0"); else if (n == 14) { say(p, "mirror.see." + (1 + p.getRandom().nextInt(4))); sanity(p, 10); } else if (n == 23) { say(p, "mirror.see.end"); sanity(p, -15); }
                }
                case "object_11" -> ghostLight(p, l, pos, s, c);
                case "object_18" -> {   // 留聲機：待越久，越不想走
                    if (dist > 6) break;
                    int n = d.getLong("phono_t") > now - 60 ? d.getInt("phono") + 1 : 1;
                    d.putInt("phono", n);
                    d.putLong("phono_t", now);
                    if (n % 3 == 0) l.playSound(null, pos, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.RECORDS, 0.8f, (float) Math.pow(2, new int[]{0, 3, 5, 7, 10}[n / 3 % 5] / 12.0) * 0.6f);
                    if (n == 5) say(p, "phonograph.0");
                    if (n > 20) { fx(p, MobEffects.MOVEMENT_SLOWDOWN, 3, Math.min(4, n / 40)); sanity(p, -0.4f); }
                    if (n == 60) say(p, "phonograph.1");
                    if (n == 150) say(p, "phonograph.2");
                    if (n > 180) { fx(p, MobEffects.WITHER, 3, 1); fx(p, MobEffects.DARKNESS, 4, 0); }
                }
                case "object_60" -> { if (dist < 5 && cooling(p, "throne_feel") == 0) { cool(p, "throne_feel", 600 * SEC); say(p, "throne.precious"); } }
                case "object_65" -> {   // 看見它以後，眼角一直都有它
                    if (sees && dist < 7 && d.getLong("guardian") < now) { d.putLong("guardian", now + 5L * DAY); say(p, "mannequin.seen"); }
                }
                case "object_84" -> {   // 自由電視：催眠
                    if (!sees || dist > 5.5) break;
                    int n = d.getInt("tv") + 1;
                    d.putInt("tv", n > 14 ? -25 : n);
                    if (n <= 0) break;
                    if (n % 4 == 1) say(p, "tv.ad." + p.getRandom().nextInt(6));
                    fx(p, MobEffects.MOVEMENT_SLOWDOWN, 2, 9); fx(p, MobEffects.JUMP, 2, 128);
                    sanity(p, -1.2f);
                    l.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 4, 0.4, 0.3, 0.4, 0);
                }
                case "object_89" -> { }
                case "object_10" -> {
                    if (d.getLong("permit_from") > 0 && now >= d.getLong("permit_from") && !d.getBoolean("permit")) { d.putBoolean("permit", true); say(p, "scarecrow.eaten"); }
                    for (LivingEntity e : near(l, c, 24, Obj::hostile)) if (e instanceof BackroomsEntity x && x.def().n() != 126) x.scare(c, 60);
                }
                case "object_90_curved" -> { if (dist < 1.6 && p.getRandom().nextInt(4) == 0) use(p, l, pos, s, b, ItemStack.EMPTY); }
                default -> { }
            }
        }
        // Kat 的墓：轉過身再回頭就不見了
        if (d.contains("grave")) {
            BlockPos g = BlockPos.of(d.getLong("grave"));
            if (p.getEyePosition().distanceTo(Vec3.atCenterOf(g)) > 12) {
                d.remove("grave");
                if (l.isLoaded(g) && l.getBlockState(g).getBlock() instanceof PropBlock b && b.kind.id().equals("object_89")) l.removeBlock(g, false);
            }
        }
        // Level 10 的居住許可
        if (d.getBoolean("permit") && l.dimension() == dev.backrooms.Levels.LEVEL_10.key()) sanity(p, 0.2f);
        // 鄰里守望
        if (d.getLong("watch_until") > now) {
            if (l.dimension() == dev.backrooms.Levels.LEVEL_10.key()) { d.remove("watch_until"); say(p, "pocket.escaped"); }
            else if (now % 400 < 20 && l.dimension() == dev.backrooms.Levels.LEVEL_9.key()) {
                bar(p, "pocket.time", (d.getLong("watch_until") - now) / SEC / 60, String.format("%02d", (d.getLong("watch_until") - now) / SEC % 60));
                hunt(p, 1);
            }
        } else if (d.contains("watch_until")) { d.remove("watch_until"); if (l.dimension() == dev.backrooms.Levels.LEVEL_9.key()) { say(p, "pocket.caught"); hunt(p, 6); } }
        // 帶著「一些口袋」的人不應該再進 Level 9
        else if (l.dimension() == dev.backrooms.Levels.LEVEL_9.key() && now % 200 < 20 && count(p, "object_51") > 0 && cooling(p, "watch_again") == 0) watch(p);
    }

    private static void ghostLight(ServerPlayer p, ServerLevel l, BlockPos pos, BlockState s, Vec3 c) {
        if (s.getValue(PropBlock.USED)) return;
        List<LivingEntity> in = near(l, c, 4.5, e -> !(e instanceof BackroomsEntity b && b.def().still()));
        if (in.size() >= 3) {   // 三個實體（人也算）：燈泡爆裂，全部暈眩
            used(l, pos, s);
            l.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.5f, 0.7f);
            l.sendParticles(ParticleTypes.FLASH, c.x, c.y + 0.8, c.z, 1, 0, 0, 0, 0);
            for (LivingEntity e : in) { fx(e, MobEffects.CONFUSION, 20, 0); fx(e, MobEffects.MOVEMENT_SLOWDOWN, 15, 3); fx(e, MobEffects.BLINDNESS, 5, 0); }
            say(p, "ghostlight.pop");
            return;
        }
        for (LivingEntity e : near(l, c, 8, e -> e instanceof BackroomsEntity b && b.def().hostile() && !b.def().fly())) ((BackroomsEntity) e).scare(c, 50);
        if (p.position().distanceTo(c) < 4.5) {
            int n = pd(p).getInt("stage") + 1;
            pd(p).putInt("stage", n % 200);
            if (n == 90) { say(p, "ghostlight.stage"); fx(p, MobEffects.DARKNESS, 10, 0); sanity(p, -15); } else sanity(p, 0.1f);
        }
    }

    /** 鄰里守望：八分鐘內逃到 Level 10。 */
    private static void watch(ServerPlayer p) {
        pd(p).putLong("watch_until", now(p.level()) + 8 * 60 * SEC);
        cool(p, "watch_again", 20 * 60 * SEC);
        p.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1, 0.5f);
        say(p, "pocket.watch");
    }

    private static void hunt(ServerPlayer p, int n) {
        for (int i = 0; i < n; i++) {
            var e = ModEntities.MOBS.get(96).get().create(p.serverLevel());
            if (e == null) return;
            double a = p.getRandom().nextDouble() * 6.28;
            double x = p.getX() + Math.cos(a) * 14, z = p.getZ() + Math.sin(a) * 14;
            if (!p.level().getBlockState(BlockPos.containing(x, p.getY(), z)).isAir()) continue;
            e.moveTo(x, p.getY(), z);
            e.setTarget(p);
            p.level().addFreshEntity(e);
        }
    }

    /** 撿起躺在地上的東西時。 */
    public static void picked(ServerPlayer p, ItemStack s) {
        dev.backrooms.story.Story.picked(p, s);
        if (is(s, "object_74") && !pd(p).getCompound("berry_home").contains("dim")) { savePos(pd(p), "berry_home", p); say(p, "berry.first"); }
        if (is(s, "object_51")) { say(p, "pocket.found"); watch(p); }
        if (is(s, "object_77")) pd(p).remove("radio_at");
    }

    // =====================================================================================
    //  設施
    // =====================================================================================
    private static void megDesk(ServerPlayer p, ItemStack held) {
        CompoundTag d = pd(p);
        if (cooling(p, "meg_daily") == 0) {   // 免費發放：超級杏仁水、紅白光；第一次還有小檯燈
            cool(p, "meg_daily", DAY);
            give(p, stack("object_100", 1));
            give(p, stack("object_38", 2));
            say(p, "meg.daily");
            if (!d.getBoolean("meg_lamp")) { d.putBoolean("meg_lamp", true); give(p, stack("object_8", 1)); say(p, "meg.lamp"); }
        }
        if (is(held, "object_64")) { held.shrink(1); give(p, stack("almond_water", 5)); p.giveExperiencePoints(40); say(p, "meg.recording"); }
        if (!d.getBoolean("parcel") && d.getList("seen", net.minecraft.nbt.Tag.TAG_STRING).size() >= 8) {   // 沒有寄件人的包裹
            d.putBoolean("parcel", true);
            give(p, stack("object_79", 1));
            say(p, "meg.parcel");
        }
    }

    private static void outlet(ServerPlayer p, ServerLevel l, BlockPos pos, BlockState s, ItemStack held) {
        if (s.getValue(PropBlock.USED)) { bar(p, "outlet.gone"); return; }
        if (held.is(net.minecraft.tags.ItemTags.PICKAXES) || held.is(net.minecraft.tags.ItemTags.AXES)) {   // 拆下來：通常就停電了
            used(l, pos, s);
            l.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1, 1);
            boolean endless = Math.floorMod(hash(pos, 41), 40L) == 0;
            if (endless) { give(p, stack("power_outlet", 1)); say(p, "outlet.endless"); } else say(p, "outlet.dead");
            return;
        }
        if (is(held, "object_17")) { overload(p, held); return; }
        if (ObjectUse.chargeable(held)) {
            ObjectUse.charge(held);
            l.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.4f, 1.8f);
            bar(p, "charged");
            if (p.getRandom().nextInt(3) == 0) say(p, "outlet.msg." + p.getRandom().nextInt(6));
        } else bar(p, "outlet.look");
    }

    /** 寂靜汁液通電：一次放出所有存下來的聲音。 */
    public static void overload(ServerPlayer p, ItemStack held) {
        held.shrink(1);
        p.level().explode(null, p.getX(), p.getY() + 1, p.getZ(), 3.2f, false, Level.ExplosionInteraction.NONE);
        say(p, "silence.boom");
    }

    /** 回溯機器：看見物品的歷史。右鍵＝還原到全新；蹲著右鍵＝拆回原材料。 */
    private static void wayback(ServerPlayer p, ServerLevel l, BlockPos pos, ItemStack held) {
        if (Math.floorMod(hash(pos, 22), 5L) < 3) { say(p, "wayback.broken"); return; }
        if (held.isEmpty()) { say(p, "wayback.idle"); return; }
        if (cooling(p, "wayback") > 0) { bar(p, "wayback.busy"); return; }
        if (p.isShiftKeyDown()) {
            for (var h : l.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
                ItemStack out = h.value().getResultItem(l.registryAccess());
                if (!out.is(held.getItem()) || out.getCount() > held.getCount() || h.value().getIngredients().isEmpty()) continue;
                held.shrink(out.getCount());
                for (var ing : h.value().getIngredients()) if (ing.getItems().length > 0) give(p, ing.getItems()[0].copyWithCount(1));
                cool(p, "wayback", 30 * SEC);
                l.playSound(null, pos, SoundEvents.CRAFTER_CRAFT, SoundSource.BLOCKS, 1, 0.6f);
                say(p, "wayback.raw");
                return;
            }
            say(p, "wayback.norecord");
            return;
        }
        if (is(held, "worn_bag")) { p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held.transmuteCopy(item("cloth_bag"), 1)); }
        else if (held.isDamaged()) held.setDamageValue(0);
        else if (held.is(Items.ROTTEN_FLESH) || held.is(Items.PAPER)) { say(p, "wayback.history", held.getHoverName()); return; }
        else { say(p, "wayback.history", held.getHoverName()); return; }
        cool(p, "wayback", 60 * SEC);
        l.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.7f, 1.6f);
        say(p, "wayback.restored");
    }

    private static void backrom(ServerPlayer p, ServerLevel l, ItemStack held, RandomSource r) {
        if (!is(held, "cartridge")) { say(p, "backrom.need"); return; }
        int v = variant(held);
        say(p, "backrom." + v);
        sound(p, SoundEvents.NOTE_BLOCK_BIT.value(), 1, 0.5f);
        switch (v) {
            case 0 -> { sanity(p, -25); fx(p, MobEffects.CONFUSION, 90, 0); fx(p, MobEffects.HUNGER, 60, 2); later(p, 40, "hallucinate", t -> t.putInt("n", 8)); }
            case 1 -> { fx(p, MobEffects.DARKNESS, 60, 0); sanity(p, -35); p.hurt(p.damageSources().magic(), 6); }
            case 2 -> {   // CLOWNS：昏睡，夢見搶劫；醒來時夢裡搶到的東西就在手上
                fx(p, MobEffects.BLINDNESS, 40, 0); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 40, 9);
                give(p, new ItemStack(r.nextBoolean() ? Items.GOLD_INGOT : Items.EMERALD, 2 + r.nextInt(6)));
            }
            default -> { if (r.nextInt(3) == 0) Noclip.randomJump(p); else fx(p, MobEffects.LEVITATION, 6, 1); }
        }
    }

    // ---------- 萬物機器：變成性質相近的別種東西 ----------
    private static final List<List<String>> ALIKE = List.of(
            List.of("minecraft:iron_ingot", "minecraft:copper_ingot", "minecraft:gold_ingot", "scrap_steel", "minecraft:netherite_scrap"),
            List.of("minecraft:diamond", "minecraft:emerald", "minecraft:amethyst_shard", "minecraft:quartz", "minecraft:lapis_lazuli", "object_82"),
            List.of("minecraft:bread", "minecraft:baked_potato", "minecraft:cookie", "minecraft:pumpkin_pie", "minecraft:cooked_beef", "minecraft:apple"),
            List.of("almond_water", "object_28", "object_44", "minecraft:honey_bottle", "almond_water_gray", "almond_water_green"),
            List.of("object_5", "object_9", "object_37", "object_67", "minecraft:sweet_berries", "object_30"),
            List.of("object_15", "minecraft:fire_charge", "minecraft:gunpowder", "minecraft:blaze_powder", "object_69"),
            List.of("minecraft:paper", "minecraft:book", "minecraft:map", "object_40", "minecraft:name_tag"),
            List.of("minecraft:leather", "minecraft:string", "minecraft:rabbit_hide", "minecraft:feather", "gloves"),
            List.of("battery", "minecraft:redstone", "minecraft:glowstone_dust", "object_78"),
            List.of("minecraft:iron_pickaxe", "minecraft:iron_axe", "minecraft:iron_sword", "minecraft:shears", "minecraft:iron_shovel"));

    private static void transmute(ServerPlayer p, ServerLevel l, BlockPos pos, ItemStack held, RandomSource r) {
        if (cooling(p, "everything") > 0) { say(p, "everything.sleep"); return; }
        if (held.isEmpty()) { say(p, "everything.idle"); return; }
        List<Item> pool = null;
        for (List<String> g : ALIKE) if (g.stream().anyMatch(x -> held.is(item(x)))) pool = g.stream().map(Obj::item).filter(x -> !held.is(x)).toList();
        if (pool == null) {   // 其他東西：同一個標籤的方塊／物品
            var tag = held.getTags().filter(t -> !t.location().getPath().contains("enchantable") && !t.location().getPath().contains("mineable")).toList();
            for (var t : tag) {
                List<Item> x = BuiltInRegistries.ITEM.getOrCreateTag(t).stream().map(h -> h.value()).filter(i -> !held.is(i)).toList();
                if (x.size() > 1 && (pool == null || x.size() < pool.size())) pool = x;
            }
        }
        if (pool == null || pool.isEmpty()) { say(p, "everything.refuse"); return; }
        int n = held.getCount();
        ItemStack out = new ItemStack(pool.get(r.nextInt(pool.size())));
        out.setCount(Math.min(n, out.getMaxStackSize()));
        held.shrink(out.getCount());
        give(p, out);
        l.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1, 0.6f);
        l.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 20, 0.3, 0.2, 0.3, 0.02);
        say(p, "everything.done", Component.empty().append(out.getHoverName()));
        if (dose(p, "everything", DAY) >= 6) { cool(p, "everything", 7 * DAY); pd(p).putInt("everything_n", 0); say(p, "everything.tired"); }
    }

    private static void slots(ServerPlayer p, ServerLevel l, Vec3 c, ItemStack held, RandomSource r) {
        if (!is(held, "almond_water")) { say(p, "slots.need"); return; }
        held.shrink(1);
        sound(l, c, SoundEvents.NOTE_BLOCK_PLING.value(), 1, 1);
        int k = r.nextInt(200);
        if (k < 2) { give(p, stack("object_666", 1)); say(p, "slots.dice"); sound(l, c, SoundEvents.PLAYER_LEVELUP, 1, 1); }
        else if (k < 14) { give(p, stack("object_7", 1)); say(p, "slots.jar"); }
        else if (k < 60) { give(p, stack("almond_water", 2)); bar(p, "slots.small"); }
        else bar(p, "slots.lose");
    }

    /** 每一層的無線網路名稱（Level 0 照 Wiki；其他層由層級編號算出固定的名稱）。 */
    static String wifi(ServerLevel l) {
        String s = l.dimension().location().getPath();
        if (s.equals("level_0")) return "K38Suh9FH98mBKR";
        StringBuilder b = new StringBuilder();
        long h = dev.backrooms.gen.G.mix(s.hashCode() * 7919L);
        String abc = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
        for (int i = 0; i < 15; i++) { b.append(abc.charAt((int) Math.floorMod(h, (long) abc.length()))); h = dev.backrooms.gen.G.mix(h + i); }
        return b.toString();
    }

    /** 留聲機附近的門打不開。 */
    public static boolean doorsLocked(ServerPlayer p) { return pd(p).getInt("phono") > 5 && pd(p).getLong("phono_t") > now(p.level()) - 60; }

    private Props() {}
}
