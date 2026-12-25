package dev.backrooms.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** 流浪者手冊：右鍵翻開（內容見 {@link dev.backrooms.Handbook}）。 */
public class FieldLogItem extends Item {
    public FieldLogItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand hand) {
        if (p instanceof ServerPlayer sp) dev.backrooms.Handbook.open(sp);
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand), l.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        out.add(Component.translatable("item.backrooms.field_log.tip").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
