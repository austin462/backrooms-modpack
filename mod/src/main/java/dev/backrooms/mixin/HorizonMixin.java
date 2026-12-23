package dev.backrooms.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 原版站在高度 63 以下時，會在天空下半部畫一塊黑色的盤子。後室的地面大多在 32，會變成海平線上的一條黑帶，所以拿掉。 */
@Mixin(ClientLevel.ClientLevelData.class)
abstract class HorizonMixin {
    @Inject(method = "getHorizonHeight", at = @At("HEAD"), cancellable = true)
    private void backrooms$noVoidDisc(LevelHeightAccessor level, CallbackInfoReturnable<Double> cir) {
        if (level instanceof ClientLevel l && l.dimension().location().getNamespace().equals("backrooms")) cir.setReturnValue((double) level.getMinBuildHeight());
    }
}
