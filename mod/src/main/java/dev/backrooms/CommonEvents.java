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
    public static void onChat(net.neoforged.neoforge.event.ServerChatEvent event) {
        var p = event.getPlayer();
        p.server.execute(() -> SpecialExits.said(p, event.getRawText()));     // 先讓話說出口，再離開
    }

    @SubscribeEvent
    public static void onRightClickBlock(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        dev.backrooms.item.ObjectItem.onRightClickBlock(e);
        if (!e.isCanceled() && e.getEntity() instanceof ServerPlayer b) barrel(b, e.getPos());
        if (!e.isCanceled() && e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND && e.getEntity() instanceof ServerPlayer p) SpecialExits.used(p, e.getPos());
    }

    /** 原本就在那裡的木桶：第一次打開才決定裡面有沒有東西（大約一半是空的）。 */
    private static void barrel(ServerPlayer p, BlockPos pos) {
        var level = p.serverLevel();
        if (!Levels.isBackrooms(level.dimension()) || !level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.BARREL)
                || !(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.BarrelBlockEntity be)
                || be.getPersistentData().getBoolean("backrooms_rolled") || be.getLootTable() != null) return;
        be.getPersistentData().putBoolean("backrooms_rolled", true);
        be.setChanged();
        if (be.isEmpty() && Bounds.isOriginal(level, pos, level.getBlockState(pos)))
            be.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, BackroomsMod.id("chests/barrel")), pos.asLong() ^ level.getSeed());
    }

    /** 後室意志的肚子裡不會真的死。 */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && dev.backrooms.story.Will.saved(p)) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Levels.Info here = Levels.of(player.level().dimension());
        dev.backrooms.entity.EntitySpawner.tick(player);
        if (player.isAlive()) dev.backrooms.story.Story.tick(player);

        // 掉出地板 → 不會死，而是切出到別的層
        // Level 0 的洞底下就是虛空，掉得快，早一點接住（不然會先摔死）
        int bottom = player.level().getMinBuildHeight() + (here == Levels.LEVEL_0 || here == Levels.LEVEL_15 ? 7 : 2);
        if (here != null && player.getY() < bottom) {
            if (SpecialExits.go(player, "fall", player.getRandom().nextLong())) return;
            Noclip.randomJump(player);
            return;
        }
        // 在主世界掉進虛空 → 一樣掉進 Level 0
        if (here == null && player.level().dimension() == Level.OVERWORLD && player.getY() < player.level().getMinBuildHeight() - 4 && !player.isSpectator()) {
            Noclip.randomJump(player);
            return;
        }
        // 跑到結構外面（屋頂上、厚牆裡面）→ 一樣是切出
        if (here != null && player.tickCount % 5 == 0 && !player.isCreative() && !player.isSpectator() && !player.isOnPortalCooldown()
                && Bounds.outside(player, here)) {
            Noclip.randomJump(player);
            return;
        }
        if (here != null) { SpecialExits.tick(player); Hazards.tick(player); ThinWalls.tick(player); }
        if (here != null && player.tickCount % 20 == 0) { ThinWalls.second(player); SpecialExits.second(player); Hazards.second(player); }
        if (here == Levels.LEVEL_0) Lobby.tick(player);
        else if (here != null) Dread.tick(player);

        if (player.tickCount % 20 != 0 || player.isCreative() || player.isSpectator()) return;
        dev.backrooms.entity.Bosses.tidy(player);
        if (here != null) { Stages.second(player); dev.backrooms.entity.Bosses.second(player); }
        Stages.ail(player);
        Home.second(player);
        if (!player.isAlive()) return;

        float sanity = Sanity.get(player);
        if (here == null) {
            if (sanity < 100f) Sanity.add(player, 0.5f);
            return;
        }
        float drain = here.sanityDrain() * (dev.backrooms.story.Story.done(player) ? 0.5f : 1);
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        if (dev.backrooms.story.DeviceItem.anchored(player)) drain = 0;
        else if (!here.calm() && player.level().getBrightness(LightLayer.BLOCK, eye) < 4 && !dev.backrooms.item.ObjectItem.holdsLight(player)) drain += 0.12f; // 待在黑暗裡掉更快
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
            Hurt.hit(player, "madness", 1f);
        }
    }

    /** 在後室裡死掉的人（等重生後送回 Level 0）。 */
    private static final java.util.Set<java.util.UUID> DIED_INSIDE = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** 後室沒有出口，死亡也不是：在後室死去的人會在 Level 0 的某處醒來。 */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        // 家在哪裡、上一個做好的層：死了也記得
        for (String k : Home.REMEMBER) {
            var tag = event.getOriginal().getPersistentData().get(k);
            if (tag != null) event.getEntity().getPersistentData().put(k, tag.copy());
        }
        if (event.isWasDeath() && event.getOriginal() instanceof ServerPlayer old && (Levels.isBackrooms(old.level().dimension()) || Home.inside(old.level()) || dev.backrooms.obj.Visits.isVisit(old))) {
            DIED_INSIDE.add(old.getUUID());
        }
    }

    @SubscribeEvent
    public static void onRespawnInside(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered() || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (!DIED_INSIDE.remove(player.getUUID())) return;
        Stages.reset(player);
        if (Home.wake(player)) return;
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

    /** 後室的牆、地板、天花板（包括拿原版方塊蓋的）：不管用什麼工具都要挖 80 幾秒。 */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        var p = event.getEntity();
        if (!Levels.isBackrooms(p.level().dimension()) || !event.getState().is(Bounds.STRUCTURE)) return;
        float hardness = event.getState().getDestroySpeed(p.level(), event.getPosition().orElse(p.blockPosition()));
        int div = p.hasCorrectToolForDrops(event.getState()) ? 30 : 100;
        event.setNewSpeed(Math.min(event.getNewSpeed(), Math.max(0.0001f, hardness * div / 1650f)));
    }

    /** 金屬零件用任何鎬子都拆得下來（後室裡沒有石頭可以先做石鎬）。 */
    @SubscribeEvent
    public static void onHarvest(PlayerEvent.HarvestCheck event) {
        if (event.getEntity().getMainHandItem().is(net.minecraft.tags.ItemTags.PICKAXES) && event.getTargetBlock().is(SALVAGE)
                && Levels.isBackrooms(event.getEntity().level().dimension())) event.setCanHarvest(true);
    }

    /** 機器、管件、欄杆：可以拆來做裝備。 */
    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> SALVAGE =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, BackroomsMod.id("salvage"));

    /** 拆原本就在那裡的金屬塊：拿到的是還能用的錠，不是整塊。 */
    @SubscribeEvent
    public static void onSalvage(net.neoforged.neoforge.event.level.BlockDropsEvent event) {
        var s = event.getState();
        boolean iron = s.is(net.minecraft.world.level.block.Blocks.IRON_BLOCK), gold = s.is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK);
        if (!iron && !gold || !Levels.isBackrooms(event.getLevel().dimension()) || event.getDrops().isEmpty()
                || !Bounds.isOriginal(event.getLevel(), event.getPos(), s)) return;
        var item = iron ? net.minecraft.world.item.Items.IRON_INGOT : net.minecraft.world.item.Items.GOLD_INGOT;
        for (var d : event.getDrops()) d.setItem(new net.minecraft.world.item.ItemStack(item, 1 + event.getLevel().random.nextInt(3)));
    }

    /** 原本就在那裡的結構方塊挖掉不會掉東西；自己帶進來放的會。 */
    @SubscribeEvent
    public static void onDrops(net.neoforged.neoforge.event.level.BlockDropsEvent event) {
        if (Levels.isBackrooms(event.getLevel().dimension()) && event.getState().is(Bounds.STRUCTURE)
                && Bounds.isOriginal(event.getLevel(), event.getPos(), event.getState())) event.setCanceled(true);
    }

    /** 巨大的聲響（小小會昏頭）。 */
    @SubscribeEvent
    public static void onBang(net.neoforged.neoforge.event.level.ExplosionEvent.Start event) {
        if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel l) dev.backrooms.entity.Bosses.noise(l, event.getExplosion().center());
    }

    /** 爆炸炸不開後室的結構。 */
    @SubscribeEvent
    public static void onExplode(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
        if (Levels.isBackrooms(event.getLevel().dimension()))
            event.getAffectedBlocks().removeIf(b -> event.getLevel().getBlockState(b).is(Bounds.STRUCTURE));
    }

    @SubscribeEvent
    public static void onServerStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) { Bounds.clear(); }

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
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) { Lobby.forget(p); Dread.forget(p); Matrix.forget(p); ThinWalls.forget(p); Stages.forgetPlayer(p); dev.backrooms.story.Story.forget(p); }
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
            reg.playToClient(dev.backrooms.net.LogPayload.TYPE, dev.backrooms.net.LogPayload.STREAM_CODEC,
                    (payload, ctx) -> dev.backrooms.client.LogScreen.show(payload));
            reg.playToClient(dev.backrooms.net.PagePayload.TYPE, dev.backrooms.net.PagePayload.STREAM_CODEC, (payload, ctx) -> dev.backrooms.client.PageScreen.show(payload));
            reg.playToClient(dev.backrooms.net.DeskPayload.TYPE, dev.backrooms.net.DeskPayload.STREAM_CODEC, (payload, ctx) -> dev.backrooms.client.DeskScreen.show(payload));
            reg.playToClient(dev.backrooms.net.GazePayload.TYPE, dev.backrooms.net.GazePayload.STREAM_CODEC, (payload, ctx) -> ClientSanity.gaze(payload.state()));
            reg.playToServer(dev.backrooms.net.BuildPayload.TYPE, dev.backrooms.net.BuildPayload.STREAM_CODEC,
                    (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) dev.backrooms.story.Story.build(sp, payload.device()); }));
            reg.playToServer(dev.backrooms.net.WallPushPayload.TYPE, dev.backrooms.net.WallPushPayload.STREAM_CODEC,
                    (payload, ctx) -> ctx.enqueueWork(() -> {
                        if (ctx.player() instanceof ServerPlayer sp) Entry.onWallPush(sp);
                    }));
        }
    }

    private CommonEvents() {}
}
