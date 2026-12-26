package dev.backrooms;

import dev.backrooms.obj.Obj;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * 家：一個單獨的維度，被挖不動的牆圍起來，裡面有一棟房子和一點物資（tools/build_home.py 產生 structure/home.nbt）。
 * 走過 {@link #NEED} 個不同的層才進得去。拿「家門鑰匙」按住右鍵五秒 → 回家；在家再用一次、或走牆上那扇綠色的門 → 回到剛才離開的地方。
 * 死在後室：身上的東西掉一半在原地，留一半；有家的人在家裡醒來。
 */
@EventBusSubscriber(modid = BackroomsMod.MODID)
public final class Home {
    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, BackroomsMod.id("home"));
    public static final int NEED = 15, COOLDOWN = 20 * 180;
    private static final String ROOM = "backrooms_home_room", BACK = "backrooms_home_back", KEPT = "backrooms_kept", LOST = "backrooms_lost";
    /** 死了也要記得的事。 */
    static final String[] REMEMBER = {ROOM, KEPT, LOST, "backrooms_built"};

    // 對應 build_home.py：結構的 (0,0,0) 是外殼的角，草地 y=0 在第 4 層，房間中心在 21
    private static final int STEP = 128, FLOOR = 64, MID = 21, DEEP = 4, HIGH = 31, HALF = 20;
    private static final BlockPos GATE = new BlockPos(-4, 1, 18), BEDSIDE = new BlockPos(-6, 8, -6);
    private static final int RESTOCK = 72000;

    public static GameRules.Key<GameRules.IntegerValue> LOSS;

    static void rules() { LOSS = GameRules.register("backroomsDeathLoss", GameRules.Category.DROPS, GameRules.IntegerValue.create(50)); }

    // ---------- 解鎖 ----------

    public static int explored(ServerPlayer p) { return Obj.pd(p).getList("seen", Tag.TAG_STRING).size(); }
    public static boolean open(ServerPlayer p) { return explored(p) >= NEED || p.getPersistentData().contains(ROOM); }
    public static boolean inside(Level l) { return l.dimension() == KEY; }

    /** 剛走到第十五個不同的層：口袋裡多了一把鑰匙。 */
    public static void unlocked(ServerPlayer p) {
        ItemStack key = new ItemStack(ModItems.HOME_KEY.get());
        if (!p.getInventory().add(key)) p.drop(key, false);
        p.sendSystemMessage(Component.translatable("backrooms.home.unlocked").withStyle(ChatFormatting.GREEN));
        p.playNotifySound(SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1f, 0.7f);
    }

    // ---------- 房間 ----------

    /** 房間中心、草地的高度。第一次會把整間放好。 */
    private static BlockPos room(ServerPlayer p, ServerLevel l) {
        CompoundTag d = p.getPersistentData();
        if (!d.contains(ROOM)) {
            BlockPos c;
            int n;
            do {
                n = l.random.nextInt(40000);
                c = center(n);
            } while (!l.getBlockState(c.below(DEEP)).isAir());
            BlockPos at = c.offset(-MID, -DEEP, -MID);
            var t = l.getStructureManager().getOrCreate(BackroomsMod.id("home"));
            t.placeInWorld(l, at, at, new StructurePlaceSettings().setKnownShape(true), l.random, 2 | 16);
            d.putInt(ROOM, n);
            d.putLong(ROOM + "_time", l.getGameTime());
        }
        return center(d.getInt(ROOM));
    }

    private static BlockPos center(int n) { return new BlockPos((n % 200) * STEP + 64, FLOOR, (n / 200) * STEP + 64); }

    private static AABB bounds(BlockPos c) { return new AABB(c.getX() - HALF - 1, c.getY() - DEEP, c.getZ() - HALF - 1, c.getX() + HALF + 2, c.getY() + HIGH, c.getZ() + HALF + 2); }

    private static void enter(ServerPlayer p, BlockPos spot) {
        ServerLevel l = p.server.getLevel(KEY);
        BlockPos c = room(p, l);
        restock(p, l, c);
        go(p, l, c.offset(spot), 180);
    }

    private static void go(ServerPlayer p, ServerLevel to, BlockPos at, float yaw) {
        p.stopRiding();
        p.teleportTo(to, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        p.setPortalCooldown(60);
        p.fallDistance = 0;
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
        to.playSound(null, at, SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.PLAYERS, 0.8f, 0.8f);
    }

    /** 食物櫃吃完之後，每三天（一小時）會自己補一次。誰補的？ */
    private static void restock(ServerPlayer p, ServerLevel l, BlockPos c) {
        CompoundTag d = p.getPersistentData();
        if (l.getGameTime() - d.getLong(ROOM + "_time") < RESTOCK) return;
        for (int cx = (c.getX() - HALF) >> 4; cx <= (c.getX() + HALF) >> 4; cx++) for (int cz = (c.getZ() - HALF) >> 4; cz <= (c.getZ() + HALF) >> 4; cz++)
            for (var be : List.copyOf(l.getChunk(cx, cz).getBlockEntities().values())) {
                String table = be.getPersistentData().getString("backrooms_restock");
                if (table.isEmpty() || !(be instanceof RandomizableContainerBlockEntity box) || box.getLootTable() != null || !box.isEmpty()) continue;
                box.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(table)), l.random.nextLong());
                box.setChanged();
                d.putLong(ROOM + "_time", l.getGameTime());
                p.sendSystemMessage(Component.translatable("backrooms.home.restock").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            }
    }

    // ---------- 進出 ----------

    /** 用鑰匙。回傳 true = 真的走了（才算冷卻）。 */
    public static boolean use(ServerPlayer p) {
        if (inside(p.level())) { leave(p); return true; }
        if (!Levels.isBackrooms(p.level().dimension())) { say(p, "not_here"); return false; }
        if (!open(p)) { p.displayClientMessage(Component.translatable("backrooms.home.locked", explored(p), NEED), true); return false; }
        if (dev.backrooms.entity.Bosses.hunted(p)) { say(p, "hunted"); return false; }
        visit(p);
        return true;
    }

    public static void visit(ServerPlayer p) {
        if (Levels.isBackrooms(p.level().dimension())) {
            CompoundTag t = new CompoundTag();
            t.putString("dim", p.level().dimension().location().toString());
            t.putDouble("x", p.getX()); t.putDouble("y", p.getY()); t.putDouble("z", p.getZ());
            p.getPersistentData().put(BACK, t);
        }
        enter(p, GATE);
        say(p, "home");
    }

    /** 出門：回到剛才離開的地方；沒有的話（死後醒來）從 Level 0 重新開始。 */
    public static void leave(ServerPlayer p) {
        CompoundTag b = p.getPersistentData().getCompound(BACK);
        p.getPersistentData().remove(BACK);
        ServerLevel to = b.isEmpty() ? null : p.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(b.getString("dim"))));
        if (to == null) { Noclip.travel(p, Levels.LEVEL_0.key(), Noclip.Mode.DOOR); return; }
        BlockPos at = BlockPos.containing(b.getDouble("x"), b.getDouble("y") + 0.01, b.getDouble("z"));
        SpecialExits.arrived(p, at);
        go(p, to, at, p.getYRot());
        say(p, "back");
    }

    /** 死後在家醒來。回傳 false = 還沒有家。 */
    static boolean wake(ServerPlayer p) {
        if (!open(p)) return false;
        p.getPersistentData().remove(BACK);
        enter(p, BEDSIDE);
        p.sendSystemMessage(Component.translatable("backrooms.home.woke"));
        return true;
    }

    /** 每秒一次：在家理智慢慢回升；萬一跑到牆外面就拉回來。 */
    static void second(ServerPlayer p) {
        warn(p);
        if (!inside(p.level()) || p.isCreative() || p.isSpectator()) return;
        Sanity.add(p, 0.5f);
        BlockPos c = p.getPersistentData().contains(ROOM) ? center(p.getPersistentData().getInt(ROOM)) : null;
        if (c == null || !bounds(c).contains(p.position())) enter(p, GATE);
    }

    // ---------- 死亡：掉一半，留一半 ----------

    private static boolean ours(ServerPlayer p) { return Levels.isBackrooms(p.level().dimension()) || inside(p.level()) || dev.backrooms.obj.Visits.isVisit(p); }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onDeathDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !ours(p)) return;
        double keep = 1 - Math.clamp(p.level().getGameRules().getInt(LOSS), 0, 100) / 100.0;
        var r = p.getRandom();
        ListTag kept = new ListTag();
        List<ItemEntity> single = new ArrayList<>();
        int lost = 0;
        for (ItemEntity it : List.copyOf(e.getDrops())) {
            ItemStack s = it.getItem();
            if (s.is(ModItems.HOME_KEY.get()) || dev.backrooms.story.Story.isStory(s)) { kept.add(s.save(p.registryAccess())); e.getDrops().remove(it); continue; }   // 鑰匙和主線的東西永遠不會掉
            if (backpack(s)) {        // 背包本身一定留著，裡面的東西照一樣的比例掉
                var in = s.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.ITEM);
                if (in != null) for (int i = 0; i < in.getSlots(); i++) {
                    ItemStack x = in.getStackInSlot(i);
                    int gone = x.isEmpty() ? 0 : x.getCount() - part(x.getCount() * keep, r);
                    if (gone <= 0) continue;
                    ItemStack out = in.extractItem(i, gone, false);
                    if (out.isEmpty()) continue;
                    e.getDrops().add(new ItemEntity(p.level(), p.getX(), p.getY() + 0.5, p.getZ(), out));
                    lost += out.getCount();
                }
                kept.add(s.save(p.registryAccess()));
                e.getDrops().remove(it);
                continue;
            }
            if (s.getMaxStackSize() == 1) { single.add(it); continue; }
            int n = part(s.getCount() * keep, r);
            if (n > 0) kept.add(s.split(n).save(p.registryAccess()));
            if (s.isEmpty()) e.getDrops().remove(it);
            else { it.setItem(s); lost += s.getCount(); }
        }
        java.util.Collections.shuffle(single, new java.util.Random(r.nextLong()));      // 裝備：每兩件隨機留一件
        int n = part(single.size() * keep, r);
        for (int i = 0; i < single.size(); i++) {
            if (i >= n) { lost++; continue; }
            kept.add(single.get(i).getItem().save(p.registryAccess()));
            e.getDrops().remove(single.get(i));
        }
        p.getPersistentData().put(KEPT, kept);
        if (lost > 0) {
            CompoundTag t = new CompoundTag();
            t.putString("dim", p.level().dimension().location().toString());
            t.putLong("pos", p.blockPosition().asLong());
            p.getPersistentData().put(LOST, t);
        }
    }

    private static boolean backpack(ItemStack s) {
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem());
        return id.getNamespace().equals("sophisticatedbackpacks") && id.getPath().endsWith("backpack");
    }

    /** 舊存檔的遊戲規則還記著 75：改成新的 50（自己設過別的數字就不動）。 */
    @SubscribeEvent
    public static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent e) {
        var rule = e.getServer().getGameRules().getRule(LOSS);
        if (rule.get() == 75) rule.set(50, e.getServer());
    }

    /** 第一次待在後室的時候先把規矩講清楚，不要等死了才知道。 */
    static void warn(ServerPlayer p) {
        CompoundTag d = Obj.pd(p);
        if (d.getBoolean("death_told") || !Levels.isBackrooms(p.level().dimension())) return;
        int n = d.getInt("death_wait") + 1;
        d.putInt("death_wait", n);
        if (n < 12) return;                                       // 先讓人看一眼周圍
        d.putBoolean("death_told", true);
        d.remove("death_wait");
        int loss = Math.clamp(p.level().getGameRules().getInt(LOSS), 0, 100);
        if (loss == 0 || p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        p.sendSystemMessage(Component.translatable("backrooms.home.warn", loss).withStyle(ChatFormatting.RED));
        p.sendSystemMessage(Component.translatable("backrooms.home.warn2").withStyle(ChatFormatting.GRAY));
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 0.6f);
    }

    private static int part(double x, net.minecraft.util.RandomSource r) { int n = (int) x; return n + (r.nextDouble() < x - n ? 1 : 0); }

    /** 重生後把留住的那一半還給他。 */
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        CompoundTag d = p.getPersistentData();
        for (Tag t : d.getList(KEPT, Tag.TAG_COMPOUND)) ItemStack.parse(p.registryAccess(), t).ifPresent(s -> { if (!p.getInventory().add(s)) p.drop(s, false); });
        d.remove(KEPT);
        if (!d.contains(LOST)) return;
        CompoundTag l = d.getCompound(LOST);
        d.remove(LOST);
        BlockPos at = BlockPos.of(l.getLong("pos"));
        p.sendSystemMessage(Component.translatable("backrooms.home.lost", dev.backrooms.graph.ExitInfo.levelName(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(l.getString("dim")))),
                at.getX(), at.getY(), at.getZ()).withStyle(ChatFormatting.GRAY));
    }

    // ---------- 家裡的規矩 ----------

    /** 家裡的床可以睡，但不能當重生點（不然從現實死掉也會回到這裡）。 */
    @SubscribeEvent
    public static void onSetSpawn(PlayerSetSpawnEvent e) { if (e.getSpawnLevel() == KEY) e.setCanceled(true); }

    @SubscribeEvent
    public static void onWake(PlayerWakeUpEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !inside(p.level()) || p.getSleepTimer() < 100) return;
        Sanity.set(p, 100f);
        p.heal(p.getMaxHealth());
        say(p, "rested");
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof Level l && inside(l) && e.getState().is(ModBlocks.RETURN_DOOR.get()) && !e.getPlayer().isCreative()) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onBang(ExplosionEvent.Detonate e) {
        if (inside(e.getLevel())) e.getAffectedBlocks().removeIf(b -> e.getLevel().getBlockState(b).is(ModBlocks.RETURN_DOOR.get()));
    }

    private static void say(ServerPlayer p, String key) { p.displayClientMessage(Component.translatable("backrooms.home." + key), true); }

    private Home() {}
}
