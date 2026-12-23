package dev.backrooms.item;

import dev.backrooms.Home;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** 家門鑰匙：按住右鍵五秒回家，受傷會中斷。見 {@link Home}。 */
public class HomeKeyItem extends Item {
    public HomeKeyItem(Properties p) { super(p); }

    @Override public int getUseDuration(ItemStack s, LivingEntity e) { return 100; }
    @Override public UseAnim getUseAnimation(ItemStack s) { return UseAnim.BOW; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand hand) {
        p.startUsingItem(hand);
        return InteractionResultHolder.consume(p.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level l, LivingEntity e, ItemStack s, int left) {
        if (!l.isClientSide && left % 20 == 0) l.playSound(null, e.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.5f, 0.6f + (100 - left) / 200f);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level l, LivingEntity e) {
        if (e instanceof ServerPlayer p && Home.use(p)) p.getCooldowns().addCooldown(this, Home.COOLDOWN);
        return s;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        out.add(Component.translatable("item.backrooms.home_key.tip").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
