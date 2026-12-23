package dev.backrooms.item;

import dev.backrooms.Sanity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** 杏仁水：恢復理智。 */
public class AlmondWaterItem extends Item {
    public AlmondWaterItem(Properties props) { super(props); }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            Sanity.add(player, 35f);
            dev.backrooms.Stages.almond(player);
        }
        ItemStack remaining = super.finishUsingItem(stack, level, entity);
        if (entity instanceof net.minecraft.world.entity.player.Player p && !p.getAbilities().instabuild) {
            if (remaining.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
            if (!p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) p.drop(new ItemStack(Items.GLASS_BOTTLE), false);
        }
        return remaining;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    @Override
    public SoundEvent getDrinkingSound() { return SoundEvents.GENERIC_DRINK; }

    @Override
    public SoundEvent getEatingSound() { return SoundEvents.GENERIC_DRINK; }
}
