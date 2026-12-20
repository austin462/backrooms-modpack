package dev.backrooms;

import dev.backrooms.net.ClientSanity;
import dev.backrooms.net.SanityPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = BackroomsMod.MODID)
public final class CommonEvents {

    @SubscribeEvent
    public static void onRightClickBlock(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        dev.backrooms.item.ObjectItem.onRightClickBlock(e);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Levels.Info here = Levels.of(player.level().dimension());
        dev.backrooms.entity.EntitySpawner.tick(player);

        // 掉出地板 → 不會死，而是切出到別的層
        if (here != null && player.getY() < player.level().getMinBuildHeight() + 2) {
            Noclip.randomJump(player);
            return;
        }

        if (player.tickCount % 100 == 0) dev.backrooms.item.ObjectItem.record(player);
        if (player.tickCount % 20 == 0)
            for (var slot : new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.HEAD,
                    net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.FEET})
                if (player.getItemBySlot(slot).getItem() instanceof dev.backrooms.item.ObjectItem o && o.wearable()) o.wornTick(player);

        if (player.tickCount % 20 != 0 || player.isCreative() || player.isSpectator()) return;

        float sanity = Sanity.get(player);
        if (here == null) {
            if (sanity < 100f) Sanity.add(player, 0.5f);
            return;
        }
        float drain = here.sanityDrain();
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        if (player.level().getBrightness(LightLayer.BLOCK, eye) < 4 && !dev.backrooms.item.ObjectItem.holdsLight(player)) drain += 0.12f; // 待在黑暗裡掉更快
        Sanity.add(player, -drain);
        sanity = Sanity.get(player);

        var r = player.getRandom();
        if (sanity < 40 && r.nextInt(30) == 0) {
            // 只有自己聽得到的聲音
            player.playNotifySound(SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 0.8f, 0.6f + r.nextFloat() * 0.4f);
        }
        if (sanity < 20 && r.nextInt(15) == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false));
        }
        if (sanity <= 0 && player.tickCount % 100 == 0) {
            player.hurt(player.damageSources().magic(), 1f);
        }
    }

    /** 在後室裡死掉的人（等重生後送回 Level 0）。 */
    private static final java.util.Set<java.util.UUID> DIED_INSIDE = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** 後室沒有出口，死亡也不是：在後室死去的人會在 Level 0 的某處醒來。 */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getOriginal() instanceof ServerPlayer old && Levels.isBackrooms(old.level().dimension())) {
            DIED_INSIDE.add(old.getUUID());
        }
    }

    @SubscribeEvent
    public static void onRespawnInside(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered() || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (!DIED_INSIDE.remove(player.getUUID())) return;
        Noclip.travel(player, Levels.LEVEL_0.key(), Noclip.Mode.NOCLIP);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("backrooms.woke_up"), false);
    }

    /** 主世界被卡在牆裡窒息時，有機率切出進入後室。 */
    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().is(DamageTypes.IN_WALL)
                && player.level().dimension() == Level.OVERWORLD
                && !player.isOnPortalCooldown()
                && player.getRandom().nextFloat() < 0.08f) {
            event.setCanceled(true);
            Noclip.randomJump(player);
        }
    }

    /** Level 6「熄燈之時」：帶進來的光源會失去作用——放不下任何會發光的方塊。 */
    @SubscribeEvent
    public static void onPlace(net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof net.minecraft.world.level.Level lvl) || !Levels.NO_LIGHT.contains(lvl.dimension())) return;
        if (event.getPlacedBlock().getLightEmission(event.getLevel(), event.getPos()) > 0) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer p) {
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("backrooms.no_light"), true);
                lvl.playSound(null, event.getPos(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 1.4f);
            }
        }
    }

    @SubscribeEvent
    public static void onReload(net.neoforged.neoforge.event.AddReloadListenerEvent event) {
        event.addListener(new dev.backrooms.graph.LevelGraph());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Sanity.set(p, Sanity.get(p));
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Sanity.set(p, 100f);
    }

    @EventBusSubscriber(modid = BackroomsMod.MODID)
    public static final class ModBus {
        @SubscribeEvent
        public static void registerPayloads(RegisterPayloadHandlersEvent event) {
            var reg = event.registrar("1");
            reg.playToClient(SanityPayload.TYPE, SanityPayload.STREAM_CODEC,
                    (payload, ctx) -> ClientSanity.value = payload.value());
            reg.playToServer(dev.backrooms.net.WallPushPayload.TYPE, dev.backrooms.net.WallPushPayload.STREAM_CODEC,
                    (payload, ctx) -> ctx.enqueueWork(() -> {
                        if (ctx.player() instanceof ServerPlayer sp) Entry.onWallPush(sp);
                    }));
        }
    }

    private CommonEvents() {}
}
