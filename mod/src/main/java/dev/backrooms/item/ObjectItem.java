package dev.backrooms.item;

import dev.backrooms.graph.ExitInfo;
import dev.backrooms.obj.Obj;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;

/** 後室 Wiki 的物品與相關材料。外在設定看 {@link ObjectDef}，實際效果看 {@link ObjectUse}。 */
public class ObjectItem extends Item implements Equipable {
    public final ObjectDef def;

    public ObjectItem(ObjectDef def, Properties props) {
        super(props);
        this.def = def;
    }

    // ---------- 名稱與說明 ----------
    @Override
    public Component getName(ItemStack s) {
        CompoundTag t = Obj.tag(s);
        if (def.vars() == 0 || !t.contains("v")) return super.getName(s);
        return Component.translatable("backrooms.o.variant", super.getName(s), Component.translatable(getDescriptionId() + ".v." + t.getInt("v")));
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        for (int i = 0; i < 5; i++) {
            String k = getDescriptionId() + ".desc." + i;
            if (net.minecraft.locale.Language.getInstance().getOrDefault(k, "").isEmpty()) break;
            lines.add(Component.translatable(k).withStyle(ChatFormatting.GRAY));
        }
        CompoundTag t = Obj.tag(s);
        switch (def.id()) {
            case "object_2" -> lines.add(!t.contains("level") ? Component.translatable("backrooms.o.key.unbound").withStyle(ChatFormatting.DARK_GRAY)
                    : Component.translatable("backrooms.o.key.bound", ExitInfo.levelName(Obj.level(t.getString("level")))).withStyle(ChatFormatting.GOLD));
            case "object_19" -> lines.add(Component.translatable("backrooms.o.squirt.tank", Component.translatable("backrooms.o.liquid." + (t.getInt("shots") > 0 ? t.getString("liquid") : "none")),
                    t.getInt("shots")).withStyle(ChatFormatting.AQUA));
            case "object_4" -> lines.add(Component.translatable("backrooms.o.fuel", t.getInt("fuel")).withStyle(ChatFormatting.AQUA));
            case "object_99" -> lines.add(Component.translatable("backrooms.o.hermes.range", ObjectUse.hermesRange(s)).withStyle(ChatFormatting.AQUA));
            case "object_71" -> lines.add(Component.translatable("backrooms.o.rounds", t.contains("rounds") ? t.getInt("rounds") : 10).withStyle(ChatFormatting.AQUA));
            case "tcg_card" -> { if (t.contains("name")) lines.add(Component.translatable(t.getString("name")).append(" · ").append(Component.translatable("backrooms.o.tcg.rarity." + t.getInt("r")))
                    .withStyle(new ChatFormatting[]{ChatFormatting.WHITE, ChatFormatting.AQUA, ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD}[Math.clamp(t.getInt("r"), 0, 3)])); }
            default -> { }
        }
        if (t.getBoolean("hot")) lines.add(Component.translatable("backrooms.o.hot").withStyle(ChatFormatting.RED));
        if (t.getBoolean("frozen")) lines.add(Component.translatable("backrooms.o.frozen").withStyle(ChatFormatting.AQUA));
        if (def.id().equals("object_30") && !t.getBoolean("melted")) lines.add(Component.translatable("backrooms.o.marsh.how").withStyle(ChatFormatting.YELLOW));
        if (t.getBoolean("melted")) lines.add(Component.translatable("backrooms.o.melted").withStyle(ChatFormatting.GOLD));
        if (def.n() > 0) lines.add(Component.translatable("backrooms.o.see_book").withStyle(ChatFormatting.DARK_GRAY));
    }

    // ---------- 穿戴 ----------
    @Override
    public EquipmentSlot getEquipmentSlot() {
        return switch (def.equip()) {
            case "head" -> EquipmentSlot.HEAD;
            case "chest" -> EquipmentSlot.CHEST;
            case "feet" -> EquipmentSlot.FEET;
            default -> EquipmentSlot.MAINHAND;
        };
    }

    public boolean wearable() { return !def.equip().isEmpty(); }

    // ---------- 使用 ----------
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (wearable()) return swapWithEquipmentSlot(this, level, player, hand);
        // 蹲著用：不是吃喝，而是這件物品的另一種用法（有的話）
        if (def.usesItem() && !(player.isShiftKeyDown() && ObjectUse.hasSneakUse(def.id()))) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(s);
        }
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.success(s);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(s);
        boolean done = ObjectUse.use(sp, s, hand, def.id());
        return done ? InteractionResultHolder.consume(player.getItemInHand(hand)) : InteractionResultHolder.pass(s);
    }

    @Override
    public int getUseDuration(ItemStack s, LivingEntity e) { return def.usesItem() ? (def.drink() ? 32 : 24) : 0; }

    @Override
    public UseAnim getUseAnimation(ItemStack s) { return def.drink() ? UseAnim.DRINK : def.eat() ? UseAnim.EAT : UseAnim.NONE; }

    @Override
    public SoundEvent getDrinkingSound() { return SoundEvents.GENERIC_DRINK; }

    @Override
    public SoundEvent getEatingSound() { return SoundEvents.GENERIC_EAT; }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level level, LivingEntity e) {
        if (!(e instanceof Player p)) return s;
        if (p instanceof ServerPlayer sp) {
            ItemStack one = s.copyWithCount(1);
            if (def.nut() > 0) sp.getFoodData().eat(dev.backrooms.obj.ObjectLife.dulled(sp) && !def.id().equals("object_16") ? Math.max(1, def.nut() / 2) : def.nut(), def.sat());
            ObjectUse.consume(sp, one, def.id());
        }
        if (p.getAbilities().instabuild) return s;
        if (def.dur() > 0) {   // 一塊可以分很多口
            if (level instanceof net.minecraft.server.level.ServerLevel sl && p instanceof ServerPlayer sp) s.hurtAndBreak(1, sl, sp, i -> {});
            return s;
        }
        s.shrink(1);
        if (def.bottle()) {
            if (s.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
            if (!level.isClientSide) Obj.give(p, new ItemStack(Items.GLASS_BOTTLE));
        }
        return s;
    }

    // ---------- 對著方塊用 ----------
    /** 門自己的開關會先觸發，所以鑰匙從事件攔截。 */
    public static void onRightClickBlock(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getItemStack().getItem() instanceof ObjectItem o) || !"object_2".equals(o.def.id())) return;
        var b = e.getLevel().getBlockState(e.getPos()).getBlock();
        if (!(b instanceof DoorBlock) && !(b instanceof dev.backrooms.block.ExitDoorBlock)) return;
        InteractionResult r = o.useOn(new UseOnContext(e.getEntity(), e.getHand(), e.getHitVec()));
        if (r != InteractionResult.PASS) { e.setCanceled(true); e.setCancellationResult(r); }
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!ObjectUse.usesBlock(def.id())) return super.useOn(ctx);
        if (!(ctx.getPlayer() instanceof ServerPlayer p)) return InteractionResult.PASS;
        return ObjectUse.useOn(p, ctx, def.id()) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack s, Player p, LivingEntity e, InteractionHand hand) {
        if (!(p instanceof ServerPlayer sp)) return InteractionResult.PASS;
        return ObjectUse.useOnEntity(sp, sp.getItemInHand(hand), e, def.id()) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int slot, boolean selected) {
        if (level.isClientSide || !(e instanceof ServerPlayer p)) return;
        if (def.vars() > 0 && !Obj.tag(s).contains("v")) {   // 還沒決定款式：第一次拿到時隨機
            int v = ObjectUse.rollVariant(def, p);
            Obj.edit(s, t -> t.putInt("v", v));
        }
        if ((p.tickCount + slot) % 20 == 0) ObjectUse.carried(p, s, def.id(), slot, selected || p.getOffhandItem() == s);
    }

    @Override
    public boolean onDroppedByPlayer(ItemStack s, Player p) {
        if (def.id().equals("object_45")) {   // 阿里阿德涅之弦：會回到主人手裡
            if (!p.level().isClientSide) Obj.bar(p, "string.back");
            return false;
        }
        return true;
    }

    // ---------- 外觀 ----------
    @Override
    public boolean isFoil(ItemStack s) { return "e".equals(def.rarity()) || s.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE); }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slotChanged) { return slotChanged || !a.is(b.getItem()); }

    @Override
    public boolean isRepairable(ItemStack s) { return false; }

    /** 拿在手上的光源。 */
    public static boolean holdsLight(Player p) {
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack s = p.getItemInHand(h);
            if (s.getItem() instanceof ObjectItem o && (o.def.light() || Obj.tag(s).getBoolean("on"))) return true;
            if (s.getItem() instanceof FlashlightItem && FlashlightItem.isOn(s)) return true;
            if (s.getItem() instanceof net.minecraft.world.item.BlockItem bi && bi.getBlock().defaultBlockState().getLightEmission() > 0) return true;
        }
        return false;
    }

    public static boolean wears(Player p, EquipmentSlot slot, String id) { return p.getItemBySlot(slot).is(Obj.item(id)); }

}
