package dev.backrooms.item;

import dev.backrooms.ModBlocks;
import dev.backrooms.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 手電筒：右鍵開關，潛行右鍵用背包裡的電池充電。
 * 開著拿在手上時，沿視線照到的位置會亮（放一個暫時的看不見的光源，見 FlashlightBeamBlock），
 * 所以是「照哪裡亮哪裡」的直線光，不是燈籠那樣照亮自己周圍。耐久條就是電量，沒電不會壞。
 */
public class FlashlightItem extends Item {
    public static final int CAPACITY = 900; // 秒（15 分鐘）
    private static final double RANGE = 28;

    public FlashlightItem(Properties props) { super(props); }

    public static boolean isOn(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d != null && d.copyTag().getBoolean("on");
    }

    private static void setOn(ItemStack s, boolean on) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putBoolean("on", on));
    }

    private static boolean empty(ItemStack s) { return s.getDamageValue() >= s.getMaxDamage() - 1; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(s);
        if (player.isShiftKeyDown()) {
            if (s.getDamageValue() == 0) {
                player.displayClientMessage(Component.translatable("backrooms.flashlight.full"), true);
                return InteractionResultHolder.fail(s);
            }
            int slot = findBattery(player);
            if (slot < 0) {
                player.displayClientMessage(Component.translatable("backrooms.flashlight.no_battery"), true);
                return InteractionResultHolder.fail(s);
            }
            if (!player.getAbilities().instabuild) player.getInventory().getItem(slot).shrink(1);
            s.setDamageValue(0);
            level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.6f, 1.6f);
            player.displayClientMessage(Component.translatable("backrooms.flashlight.charged"), true);
            return InteractionResultHolder.consume(s);
        }
        if (!isOn(s) && empty(s)) {
            player.displayClientMessage(Component.translatable("backrooms.flashlight.dead"), true);
            level.playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.PLAYERS, 0.5f, 1.8f);
            return InteractionResultHolder.fail(s);
        }
        boolean on = !isOn(s);
        setOn(s, on);
        level.playSound(null, player.blockPosition(), on ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundSource.PLAYERS, 0.5f, 1.8f);
        return InteractionResultHolder.consume(s);
    }

    private static int findBattery(Player p) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(ModItems.BATTERY.get())) return i;
        return -1;
    }

    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int slot, boolean selected) {
        if (level.isClientSide || !(e instanceof Player p) || !isOn(s)) return;
        boolean held = p.getMainHandItem() == s || p.getOffhandItem() == s;
        if (!held) return;
        if (empty(s)) {
            setOn(s, false);
            p.displayClientMessage(Component.translatable("backrooms.flashlight.dead"), true);
            level.playSound(null, p.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.PLAYERS, 0.5f, 1.2f);
            return;
        }
        if (level.getGameTime() % 20 == 0 && !p.getAbilities().instabuild) s.setDamageValue(s.getDamageValue() + 1);
        beam((ServerLevel) level, p);
    }

    /** 沿視線找到照到的地方，在那前面一格點最亮的；路上每隔幾格再補較暗的，看起來像一道光柱。 */
    private static void beam(ServerLevel level, Player p) {
        Vec3 eye = p.getEyePosition();
        Vec3 dir = p.getLookAngle();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(dir.scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 end = hit.getType() == HitResult.Type.MISS ? hit.getLocation() : hit.getLocation().subtract(dir.scale(0.5));
        double dist = end.distanceTo(eye);
        var beam = ModBlocks.FLASHLIGHT_BEAM.get();
        beam.light(level, BlockPos.containing(end), 15);
        for (double d = 4; d < dist - 2; d += 5) // 近處稍暗：不會像燈籠一樣照亮自己四周
            beam.light(level, BlockPos.containing(eye.add(dir.scale(d))), d < 6 ? 12 : 15);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(oldStack.getItem()); // 耗電改耐久時不要一直重拿
    }

    @Override
    public boolean isRepairable(ItemStack stack) { return false; }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        int left = s.getMaxDamage() - s.getDamageValue();
        tip.add(Component.translatable("backrooms.flashlight.charge", left / 60, String.format("%02d", left % 60))
                .withStyle(net.minecraft.ChatFormatting.GRAY));
        tip.add(Component.translatable("backrooms.flashlight.tip").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }
}
