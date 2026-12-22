package dev.backrooms.obj;

import static dev.backrooms.obj.Obj.*;

import dev.backrooms.ModEffects;
import dev.backrooms.Noclip;
import dev.backrooms.entity.BackroomsEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Object 43 塔羅牌：先抽牌（右鍵），20 秒內大聲唸出來（再右鍵），不唸會燒起來。22 張大牌正逆位各有效果。 */
public final class Tarot {
    public static void use(ServerPlayer p, ItemStack s) {
        CompoundTag d = pd(p);
        long now = now(p.level());
        if (d.getLong("tarot_draw") > now) {   // 唸出來
            d.remove("tarot_draw");
            cool(p, "tarot", 2 * DAY);   // 之後 48 小時（遊戲裡兩天）打不開
            int c = d.getInt("tarot_card");
            boolean rev = d.getBoolean("tarot_rev");
            say(p, "tarot.read", name(c, rev));
            say(p, "tarot.fx." + c + (rev ? ".r" : ""));
            apply(p, c, rev);
            return;
        }
        if (cooling(p, "tarot") > 0) { bar(p, "tarot.locked", Math.max(1, cooling(p, "tarot") / SEC / 60)); return; }
        RandomSource r = p.getRandom();
        d.putInt("tarot_card", r.nextInt(22));
        d.putBoolean("tarot_rev", r.nextBoolean());
        d.putLong("tarot_draw", now + 20 * SEC);
        Obj.later(p, 20 * SEC + 1, "tarot_burn", t -> {});
        sound(p, SoundEvents.BOOK_PAGE_TURN, 1, 0.8f);
        say(p, "tarot.draw", name(d.getInt("tarot_card"), d.getBoolean("tarot_rev")));
    }

    private static Component name(int c, boolean rev) {
        return Component.translatable("backrooms.o.tarot.name." + c).append(Component.translatable(rev ? "backrooms.o.tarot.reversed" : "backrooms.o.tarot.upright"));
    }

    private static void status(ServerPlayer p, String k, int sec) { pd(p).putLong("tarot_" + k, now(p.level()) + sec * SEC); }

    private static boolean has(ServerPlayer p, String k) { return pd(p).getLong("tarot_" + k) > now(p.level()); }

    /** 戰車：無敵；倒吊者：殺不死。 */
    static boolean untouchable(ServerPlayer p) { return has(p, "invuln") || (has(p, "hanged") && p.getHealth() < 6); }

    private static void apply(ServerPlayer p, int c, boolean rev) {
        RandomSource r = p.getRandom();
        ServerLevel l = p.serverLevel();
        int m = 600;   // 十分鐘
        switch (c) {
            case 0 -> { if (!rev) Noclip.travel(p, l.dimension(), Noclip.Mode.THRESHOLD); else { fx(p, MobEffects.MOVEMENT_SLOWDOWN, 300, 0); fx(p, MobEffects.DIG_SLOWDOWN, 300, 1); fx(p, MobEffects.CONFUSION, 30, 0); } }
            case 1 -> { if (!rev) { fx(p, MobEffects.DIG_SPEED, m, 2); fx(p, MobEffects.JUMP, m, 1); } else Obj.later(p, 40, "hallucinate", t -> t.putInt("n", 20)); }
            case 2 -> { if (!rev) { fx(p, ModEffects.SIGHT, m, 0); fx(p, MobEffects.NIGHT_VISION, m, 0); } else { sanity(p, -35); Obj.later(p, 40, "hallucinate", t -> t.putInt("n", 10)); } }
            case 3 -> { if (!rev) fx(p, MobEffects.DAMAGE_RESISTANCE, m, 1); else { p.hurt(p.damageSources().magic(), Math.max(1, p.getHealth() - 2)); for (LivingEntity e : near(l, p.position(), 16, e -> e != p && !hostile(e))) e.heal(100); } }
            case 4 -> { if (!rev) give(p, stack("tarot_gun", 1)); else { ItemStack w = p.getOffhandItem().isDamageableItem() ? p.getOffhandItem() : weapon(p); if (!w.isEmpty()) w.setCount(0); sound(p, SoundEvents.ITEM_BREAK, 1, 1); } }
            case 5 -> { if (!rev) fx(p, ModEffects.PERSUASION, m, 1); else scareAll(p, 24); }
            case 6 -> { if (!rev) { fx(p, MobEffects.REGENERATION, 60, 0); fx(p, MobEffects.MOVEMENT_SPEED, m, 0); fx(p, MobEffects.LUCK, m, 0); } else sanity(p, -40); }
            case 7 -> { if (!rev) { status(p, "invuln", m); fx(p, MobEffects.MOVEMENT_SPEED, m, 2); }
                else { fx(p, MobEffects.MOVEMENT_SLOWDOWN, m, 9); fx(p, MobEffects.JUMP, m, 128); fx(p, MobEffects.DIG_SLOWDOWN, m, 9); status(p, "invuln", m); } }   // 變成石頭：動不了，也傷不了
            case 8 -> table(p, rev);
            case 9 -> { if (!rev) { fx(p, ModEffects.CLARITY, m, 0); sanity(p, 40); } else { ItemStack s = p.getInventory().getItem(r.nextInt(36)); if (!s.isEmpty()) { int n = s.getCount(); s.setCount(0); give(p, new ItemStack(Items.GOLD_NUGGET, n)); } } }
            case 10 -> fx(p, rev ? MobEffects.UNLUCK : MobEffects.LUCK, m, 3);
            case 11 -> { LivingEntity t = lookedAt(p, 24);
                if (rev) { fx(p, MobEffects.WEAKNESS, m, 2); if (t != null) fx(t, MobEffects.DAMAGE_BOOST, m, 1); }
                else { fx(p, MobEffects.DAMAGE_BOOST, m, 1); if (t != null) fx(t, MobEffects.WEAKNESS, m, 3); } }
            case 12 -> { if (!rev) { status(p, "hanged", m); fx(p, MobEffects.WEAKNESS, m, 1); } else { p.setHealth(1); fx(p, MobEffects.WEAKNESS, 60, 3); } }
            case 13 -> { if (!rev) { for (MobEffectInstance e : List.copyOf(p.getActiveEffects())) if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) { p.removeEffect(e.getEffect()); fx(p, MobEffects.REGENERATION, 20, 1); fx(p, MobEffects.MOVEMENT_SPEED, 120, 1); } sanity(p, 50); }
                else { savePos(pd(p), "tarot_loop", p); for (int i = 1; i <= 6; i++) Obj.later(p, i * 20 * SEC, "tarot_loop", t -> {}); } }
            case 14 -> { if (!rev) guide(p, nearestExit(l, p.blockPosition())); else { sanity(p, -30); fx(p, MobEffects.DARKNESS, 40, 0); } }
            case 15 -> { if (!rev) { fx(p, MobEffects.NIGHT_VISION, m, 0); fx(p, ModEffects.SIGHT, m, 0); } else { p.removeEffect(ModEffects.SIGHT); status(p, "blindspot", m); for (LivingEntity e : near(l, p.position(), 40, Obj::hostile)) { fx(e, MobEffects.INVISIBILITY, m, 0); e.setSilent(true); } } }
            case 16 -> { if (!rev) for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3; bomb(p, p.getX() + Math.cos(a) * 6, p.getZ() + Math.sin(a) * 6); }
                else { p.teleportTo(p.getX(), p.getY(), p.getZ()); for (LivingEntity e : near(l, p.position(), 8, e -> true)) e.push(0, 1.4, 0); p.hurtMarked = true; p.hurt(p.damageSources().inWall(), 6); } }
            case 17 -> { if (!rev) guide(p, nearestExit(l, p.blockPosition())); else guide(p, p.blockPosition().offset(r.nextInt(200) - 100, 0, r.nextInt(200) - 100)); }
            case 18 -> { if (!rev) { fx(p, MobEffects.MOVEMENT_SPEED, m, 1); fx(p, MobEffects.DAMAGE_BOOST, m, 0); fx(p, MobEffects.NIGHT_VISION, m, 0); } else { sanity(p, -50); fx(p, MobEffects.MOVEMENT_SLOWDOWN, 180, 0); } }
            case 19 -> { if (rev) fx(p, MobEffects.BLINDNESS, 90, 0); else for (LivingEntity e : near(l, p.position(), 100, e -> e != p)) { fx(e, MobEffects.BLINDNESS, 90, 0); if (e instanceof BackroomsEntity b) b.calm(90 * SEC); } }
            case 20 -> { boolean good = (pd(p).getInt("kills") < 60 && dev.backrooms.Sanity.get(p) > 35) != rev;
                if (good) { if (r.nextBoolean()) Noclip.travel(p, level(List.of("level_1", "level_4", "level_11", "level_13").get(r.nextInt(4))), Noclip.Mode.DOOR); else table(p, false); }
                else Noclip.travel(p, level(List.of("level_6", "level_7", "level_8", "level_5").get(r.nextInt(4))), Noclip.Mode.NOCLIP); }
            default -> { if (!rev) { for (LivingEntity e : near(l, p.position(), 64, e -> e != p)) { if (e instanceof BackroomsEntity b) b.stutter(-10 * SEC); else fx(e, MobEffects.MOVEMENT_SLOWDOWN, 10, 9); } }
                else { fx(p, MobEffects.MOVEMENT_SLOWDOWN, 10, 9); fx(p, MobEffects.JUMP, 10, 128); fx(p, MobEffects.BLINDNESS, 10, 0); } }
        }
        l.playSound(null, p.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, net.minecraft.sounds.SoundSource.PLAYERS, 1, rev ? 0.5f : 1.2f);
    }

    private static ItemStack weapon(ServerPlayer p) {
        for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).isDamageableItem()) return p.getInventory().getItem(i);
        return ItemStack.EMPTY;
    }

    private static void scareAll(ServerPlayer p, double range) { for (LivingEntity e : near(p.level(), p.position(), range, e -> e instanceof BackroomsEntity b && !b.def().hostile())) ((BackroomsEntity) e).scare(p.position(), 600 * SEC); }

    /** 正義：出現一桌補給；逆位的東西黏在桌上拿不走。 */
    private static void table(ServerPlayer p, boolean stuck) {
        if (stuck) { bar(p, "tarot.stuck"); return; }
        give(p, stack("almond_water", 3)); give(p, new ItemStack(Items.BREAD, 4)); give(p, stack("battery", 2)); give(p, new ItemStack(Items.COOKED_BEEF, 2));
    }

    private static void bomb(ServerPlayer p, double x, double z) {   // 對人類無害
        ServerLevel l = p.serverLevel();
        l.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, x, p.getY() + 0.5, z, 3, 0.4, 0.4, 0.4, 0);
        l.playSound(null, x, p.getY(), z, SoundEvents.GENERIC_EXPLODE.value(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1.2f);
        for (LivingEntity e : near(l, new net.minecraft.world.phys.Vec3(x, p.getY(), z), 5, e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.hurt(l.damageSources().generic(), 18);
    }

    private static void guide(ServerPlayer p, BlockPos to) {
        if (to == null) { bar(p, "tarot.nostar"); return; }
        pd(p).putLong("tarot_star", to.asLong());
        for (int i = 0; i < 90; i++) Obj.later(p, i * 2 * SEC, "tarot_star", t -> {});
    }

    static void later(ServerPlayer p, String k, CompoundTag t) {
        CompoundTag d = pd(p);
        switch (k) {
            case "tarot_burn" -> { if (d.contains("tarot_draw")) { d.remove("tarot_draw"); cool(p, "tarot", 2 * DAY); p.igniteForSeconds(5); say(p, "tarot.burn"); } }
            case "tarot_loop" -> { goTo(p, d.getCompound("tarot_loop")); bar(p, "tarot.again"); }
            case "tarot_star" -> bar(p, "tarot.star", arrow(p, BlockPos.of(d.getLong("tarot_star"))));
            default -> { }
        }
    }

    private Tarot() {}
}
