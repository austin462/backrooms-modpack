package dev.backrooms.story;

import dev.backrooms.Levels;
import dev.backrooms.ModItems;
import dev.backrooms.Sanity;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.entity.Bosses;
import dev.backrooms.entity.BossEntity;
import dev.backrooms.obj.Obj;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** 研究桌做出來的四件裝置。沒有一件會傷害任何東西。耐久就是電量：潛行＋右鍵換電池。 */
public class DeviceItem extends Item {
    public enum Kind { LOCATOR, FLASH, ANCHOR, FRAME }
    private final Kind kind;
    public static final int ANCHOR_TICKS = 20 * 300;

    public DeviceItem(Kind kind, Properties p) { super(p); this.kind = kind; }

    // ---------- 現實錨 ----------

    public static boolean anchored(ServerPlayer p) { return Obj.cooling(p, "anchor_on") > 0; }

    /** 定位器正指著哪裡。 */
    private record Aim(BlockPos at, int until, net.minecraft.resources.ResourceKey<Level> in) {}
    private static final Map<UUID, Aim> AIMS = new HashMap<>();

    static void tick(ServerPlayer p) {
        if (anchored(p)) {
            if (p.tickCount % 20 == 0) Sanity.add(p, 0.35f);
            if (p.tickCount % 30 == 0) p.serverLevel().sendParticles(ParticleTypes.ENCHANT, p.getX(), p.getY() + 0.2, p.getZ(), 8, 0.6, 0.1, 0.6, 0.02);
            if (Obj.cooling(p, "anchor_on") == 1) { p.displayClientMessage(Story.t("anchor.off"), true); p.playNotifySound(SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.8f, 1f); }
        }
        Aim a = AIMS.get(p.getUUID());
        if (a == null || p.tickCount % 5 != 0) return;
        if (p.tickCount > a.until || a.until - p.tickCount > 1000 || p.level().dimension() != a.in) { AIMS.remove(p.getUUID()); return; }
        boolean held = p.getMainHandItem().is(ModItems.LOCATOR.get()) || p.getOffhandItem().is(ModItems.LOCATOR.get());
        if (Will.inside(p)) {                 // 拔掉一條就自動指向下一條，最後指向門
            BlockPos next = Will.nextRoot(p);
            if (next == null) { AIMS.remove(p.getUUID()); return; }
            if (!next.equals(a.at)) AIMS.put(p.getUUID(), a = new Aim(next, a.until, a.in));
        }
        if (held) p.displayClientMessage(Story.t(a.at.equals(Story.lying(p)) ? "locator.page" : Will.inside(p) ? (Will.won(p) ? "locator.door" : "locator.root") : "locator.exit", Obj.arrow(p, a.at)), true);
    }

    // ---------- 使用 ----------

    private static boolean dead(ItemStack s) { return s.isDamageableItem() && s.getDamageValue() >= s.getMaxDamage(); }

    private static boolean charge(Player p, ItemStack s) {
        if (s.getDamageValue() == 0) { p.displayClientMessage(Component.translatable("backrooms.flashlight.full"), true); return false; }
        ItemStack b = Obj.find(p, "battery");
        if (b.isEmpty() && !p.getAbilities().instabuild) { p.displayClientMessage(Component.translatable("backrooms.flashlight.no_battery"), true); return false; }
        if (!p.getAbilities().instabuild) b.shrink(1);
        s.setDamageValue(0);
        p.level().playSound(null, p.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.6f, 1.6f);
        p.displayClientMessage(Component.translatable("backrooms.flashlight.charged"), true);
        return true;
    }

    /** 用一格電；用到底就停在 0，不會壞掉。 */
    private static void spend(Player p, ItemStack s) { if (!p.getAbilities().instabuild) s.setDamageValue(Math.min(s.getMaxDamage(), s.getDamageValue() + 1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player who, InteractionHand hand) {
        ItemStack s = who.getItemInHand(hand);
        if (!(who instanceof ServerPlayer p)) return InteractionResultHolder.success(s);
        if (kind != Kind.FRAME && p.isShiftKeyDown()) return charge(p, s) ? InteractionResultHolder.consume(s) : InteractionResultHolder.fail(s);
        if (dead(s)) {
            p.displayClientMessage(Component.translatable("backrooms.flashlight.dead").copy().append(" ").append(Story.t("recharge")), true);
            p.playNotifySound(SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.PLAYERS, 0.6f, 1.6f);
            return InteractionResultHolder.fail(s);
        }
        boolean ok = switch (kind) {
            case LOCATOR -> locate(p);
            case FLASH -> flash(p);
            case ANCHOR -> anchor(p);
            case FRAME -> frame(p);
        };
        if (!ok) return InteractionResultHolder.fail(s);
        if (kind != Kind.FRAME) { spend(p, s); p.getCooldowns().addCooldown(this, kind == Kind.LOCATOR ? 40 : kind == Kind.FLASH ? 100 : 200); }
        return InteractionResultHolder.consume(s);
    }

    private static boolean locate(ServerPlayer p) {
        if (!Levels.isBackrooms(p.level().dimension()) && !Will.inside(p)) { p.displayClientMessage(Story.t("not_here"), true); return false; }
        BlockPos at = Story.locate(p);
        if (at == null) { p.displayClientMessage(Story.t("locator.none"), true); return false; }
        AIMS.put(p.getUUID(), new Aim(at, p.tickCount + 600, p.level().dimension()));
        p.playNotifySound(SoundEvents.COMPARATOR_CLICK, SoundSource.PLAYERS, 1f, 1.5f);
        return true;
    }

    /** 前方 60 度、12 格：照到的實體呆住 5 秒，然後暫時忘了你。 */
    private static boolean flash(ServerPlayer p) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        int n = 0;
        for (var e : Obj.near(p.level(), eye, 12, e -> e instanceof Mob)) {
            Vec3 to = e.getEyePosition().subtract(eye);
            if (look.dot(to.normalize()) < 0.5 || !p.hasLineOfSight(e)) continue;
            n++;
            if (e instanceof BossEntity) { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2)); continue; }
            if (e instanceof BackroomsEntity b) { b.stutter(-100); b.calm(140); }
            else { ((Mob) e).setTarget(null); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6)); }
        }
        p.serverLevel().sendParticles(ParticleTypes.FLASH, eye.x + look.x, eye.y + look.y, eye.z + look.z, 1, 0, 0, 0, 0);
        for (int i = 2; i < 12; i++) p.serverLevel().sendParticles(ParticleTypes.END_ROD, eye.x + look.x * i, eye.y + look.y * i, eye.z + look.z * i, 3, i * 0.08, i * 0.08, i * 0.08, 0.01);
        p.level().playSound(null, p.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.8f, 1.8f);
        if (n > 0) p.displayClientMessage(Story.t("flash.hit", n), true);
        return true;
    }

    private static boolean anchor(ServerPlayer p) {
        if (Will.inside(p)) {      // 在它肚子裡：只夠擋下一次
            Obj.cool(p, "anchor_on", 20 * 20);
            p.displayClientMessage(Story.t("anchor.will"), true);
        } else {
            Obj.cool(p, "anchor_on", ANCHOR_TICKS);
            p.displayClientMessage(Story.t("anchor.on"), true);
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1f);
        return true;
    }

    private static boolean frame(ServerPlayer p) {
        if (!Levels.isBackrooms(p.level().dimension())) { p.displayClientMessage(Story.t("not_here"), true); return false; }
        if (Bosses.hunted(p)) { p.displayClientMessage(Component.translatable("backrooms.home.hunted"), true); return false; }
        if (Story.done(p)) { Frontrooms.enter(p); return true; }
        if (Story.pages(p) < Story.PAGES) { p.displayClientMessage(Story.t("frame.dark"), true); return false; }
        if (Obj.cooling(p, "frame_ask") == 0) {          // 先說清楚規則，再按一次才進去
            Obj.cool(p, "frame_ask", 400);
            for (int i = 0; i < 4; i++) p.sendSystemMessage(Story.t("frame.ask." + i).copy().withStyle(i == 3 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
            p.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.2f, 0.6f);
            return false;
        }
        Will.enter(p);
        return true;
    }

    // ---------- 外觀 ----------

    @Override public boolean isRepairable(ItemStack s) { return false; }
    @Override public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slot) { return slot || !b.is(a.getItem()); }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        String id = s.getItemHolder().unwrapKey().map(k -> k.location().getPath()).orElse("");
        out.add(Component.translatable("item.backrooms." + id + ".tip").withStyle(ChatFormatting.GRAY));
        if (kind != Kind.FRAME) out.add(Story.t("charges", s.getMaxDamage() - s.getDamageValue(), s.getMaxDamage()).copy().withStyle(ChatFormatting.DARK_GRAY));
    }

    /** 撕下來的紙：右鍵攤開。 */
    public static class Page extends Item {
        public Page(Properties p) { super(p); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level l, Player who, InteractionHand hand) {
            ItemStack s = who.getItemInHand(hand);
            if (who instanceof ServerPlayer p) { Story.picked(p, s); s.shrink(1); }
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }

        @Override
        public Component getName(ItemStack s) {
            int n = Obj.tag(s).getInt("page");
            return n == 0 ? super.getName(s) : Component.translatable("item.backrooms.torn_page.n", n);
        }
    }
}
