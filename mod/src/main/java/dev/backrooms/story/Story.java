package dev.backrooms.story;

import dev.backrooms.BackroomsMod;
import dev.backrooms.Dread;
import dev.backrooms.Home;
import dev.backrooms.Levels;
import dev.backrooms.ModBlocks;
import dev.backrooms.ModItems;
import dev.backrooms.Sanity;
import dev.backrooms.ThinWalls;
import dev.backrooms.block.LooseItemBlock;
import dev.backrooms.entity.Bosses;
import dev.backrooms.entity.EntitySpawner;
import dev.backrooms.net.DeskPayload;
import dev.backrooms.net.GazePayload;
import dev.backrooms.net.PagePayload;
import dev.backrooms.obj.Obj;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 主線：兩條線互相卡著，最後會合（設計見 docs/story-beta.md）。
 * <pre>
 *   技術線：研究桌 → 定位器 → 閃光器 → 現實錨 → 門框
 *   意志線：紙頁 1 → 紙頁 2（要定位器才找得到）→ 紙頁 3（要閃光器）→ 撐過一次注視 → 紙頁 4 → 紙頁 5（要現實錨）
 *   會合　：門框 → 後室意志（Will.java）→ 前廳
 * </pre>
 * 沒有任何一步靠運氣：紙頁一定放在走得到的地方，沒撿到會再出現；裝置丟了可以重做；死了進度都在。
 * 不想玩主線的人只要不撿第一張紙，什麼都不會發生。
 */
public final class Story {
    public static final int PAGES = 5;

    /** 一件裝置：要先讀到第幾頁、研究過幾種東西、材料。 */
    public record Device(String id, int page, int studied, List<Need> needs) {}
    public record Need(String item, int n) {}
    public static final List<Device> DEVICES = List.of(
            new Device("locator", 1, 3, List.of(new Need("minecraft:iron_ingot", 2), new Need("backrooms:battery", 1), new Need("minecraft:paper", 1))),
            new Device("flash_unit", 2, 5, List.of(new Need("minecraft:iron_ingot", 3), new Need("backrooms:battery", 2), new Need("minecraft:glass_bottle", 1))),
            new Device("reality_anchor", 4, 7, List.of(new Need("minecraft:iron_ingot", 4), new Need("backrooms:battery", 2), new Need("backrooms:almond_water", 2))),
            new Device("door_frame", 5, 9, List.of(new Need("minecraft:iron_ingot", 6), new Need("backrooms:battery", 4), new Need("backrooms:almond_water", 4))));
    /** 各紙頁要走過幾層才會出現（第 0 格不用）。 */
    static final int[] LEVELS = {0, 2, 4, 6, 8, 10};

    // ---------- 進度 ----------

    public static CompoundTag data(ServerPlayer p) {
        CompoundTag d = Obj.pd(p), s = d.getCompound("story");
        d.put("story", s);
        return s;
    }

    public static int pages(ServerPlayer p) { return data(p).getInt("pages"); }
    public static boolean made(ServerPlayer p, String id) { return data(p).getBoolean("made_" + id); }
    public static int studied(ServerPlayer p) { return data(p).getList("studied", Tag.TAG_STRING).size(); }
    public static boolean done(ServerPlayer p) { return data(p).getBoolean("done"); }

    public static boolean isStory(ItemStack s) {
        return !s.isEmpty() && (s.is(ModItems.TORN_PAGE.get()) || s.getItem() instanceof DeviceItem);
    }

    static void award(ServerPlayer p, String id) {
        var a = p.server.getAdvancements().get(BackroomsMod.id("story/" + id));
        if (a != null) for (String c : a.value().criteria().keySet()) p.getAdvancements().award(a, c);
    }

    static Component t(String key, Object... a) { return Component.translatable("backrooms.story." + key, a); }

    static void line(ServerPlayer p, String key, int stay, Object... a) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(8, stay, 14));
        p.connection.send(new ClientboundSetSubtitleTextPacket(t(key, a)));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(" ")));
    }

    static void note(ServerPlayer p, String key, Object... a) { p.sendSystemMessage(t(key, a).copy().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)); }

    /** 現在該做什麼。手冊與任務都問這裡，所以玩家永遠知道自己卡在哪。 */
    public static Component goal(ServerPlayer p) {
        int pages = pages(p), seen = Home.explored(p);
        if (done(p)) return t("goal.done");
        if (data(p).getBoolean("won")) return t("goal.table");
        for (Device d : DEVICES) if (pages >= d.page && !made(p, d.id)) {
            Component name = Component.translatable("item.backrooms." + d.id);
            if (!data(p).getBoolean("desk")) return t("goal.desk");
            if (studied(p) < d.studied) return t("goal.study", studied(p), d.studied, name);
            return t("goal.build", name);
        }
        if (pages == PAGES) return t("goal.door");
        if (pages == 3 && data(p).getInt("survived") == 0) return t("goal.gaze");
        if (seen < LEVELS[pages + 1]) return t("goal.levels", seen, LEVELS[pages + 1]);
        return t(pages == 0 ? "goal.first" : "goal.locate");
    }

    /** 現在找得到第幾頁；0 = 還沒到時候。 */
    static int due(ServerPlayer p) {
        int n = pages(p) + 1;
        if (n > PAGES || Home.explored(p) < LEVELS[n]) return 0;
        boolean ok = switch (n) {
            case 2 -> made(p, "locator");
            case 3 -> made(p, "flash_unit");
            case 4 -> data(p).getInt("survived") > 0;
            case 5 -> made(p, "reality_anchor");
            default -> true;
        };
        return ok ? n : 0;
    }

    // ---------- 紙頁 ----------

    static ItemStack page(int n) { ItemStack s = new ItemStack(ModItems.TORN_PAGE.get()); Obj.edit(s, t -> t.putInt("page", n)); return s; }

    /** 從玩家腳下走出去，找一個真的走得到的落點。最多看 5000 格，找不到就算了（下次再試，不會一直重試）。 */
    static BlockPos walkable(ServerPlayer p, int min, int max) {
        ServerLevel l = p.serverLevel();
        BlockPos start = p.blockPosition();
        if (!stand(l, start)) { start = start.below(); if (!stand(l, start)) return null; }
        ArrayDeque<BlockPos> q = new ArrayDeque<>(List.of(start));
        java.util.Set<Long> seen = new java.util.HashSet<>(List.of(start.asLong()));
        List<BlockPos> good = new ArrayList<>();
        BlockPos far = null;
        while (!q.isEmpty() && seen.size() < 5000) {
            BlockPos b = q.poll();
            double d = Math.sqrt(b.distSqr(start));
            if (d > max) continue;
            if (l.getBlockState(b).isAir() && l.getBlockState(b.below()).isFaceSturdy(l, b.below(), Direction.UP)) {
                if (d >= min) good.add(b);
                else if (d >= 3 && (far == null || d > Math.sqrt(far.distSqr(start)))) far = b;
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) for (int dy : new int[]{0, 1, -1}) {
                BlockPos n = b.relative(dir).above(dy);
                if (!l.isLoaded(n) || !stand(l, n) || dy == 1 && !open(l, b.above(2)) || dy == -1 && !open(l, n.above(2))) continue;
                if (seen.add(n.asLong())) q.add(n);
                break;
            }
        }
        return good.isEmpty() ? far : good.get(p.getRandom().nextInt(good.size()));
    }

    private static boolean open(ServerLevel l, BlockPos b) {
        BlockState s = l.getBlockState(b);
        return s.getCollisionShape(l, b).isEmpty() && s.getFluidState().isEmpty() && !s.is(ModBlocks.THRESHOLD.get()) && !s.is(ModBlocks.NOCLIP_BLOCK.get());
    }

    private static boolean stand(ServerLevel l, BlockPos b) { return open(l, b) && open(l, b.above()) && !l.getBlockState(b.below()).getCollisionShape(l, b.below()).isEmpty(); }

    /** 紙現在放在哪（還在的話）。 */
    static BlockPos lying(ServerPlayer p) {
        CompoundTag s = data(p);
        if (!s.contains("at") || !s.getString("at_dim").equals(p.level().dimension().location().toString())) return null;
        BlockPos b = BlockPos.of(s.getLong("at"));
        if (b.distSqr(p.blockPosition()) > 96 * 96) return null;
        return p.level().isLoaded(b) && p.level().getBlockEntity(b) instanceof LooseItemBlock.Entity be && be.item.is(ModItems.TORN_PAGE.get()) ? b : null;
    }

    static BlockPos drop(ServerPlayer p, int n, int min, int max) {
        BlockPos b = walkable(p, min, max);
        if (b == null) return null;
        LooseItemBlock.place(p.serverLevel(), b, page(n), false);
        data(p).putLong("at", b.asLong());
        data(p).putString("at_dim", p.level().dimension().location().toString());
        return b;
    }

    /** 撿起來就夾進手冊（不佔背包），馬上攤開來讀。 */
    public static void picked(ServerPlayer p, ItemStack s) {
        if (!s.is(ModItems.TORN_PAGE.get())) return;
        int n = Obj.tag(s).getInt("page");
        CompoundTag d = data(p);
        if (n == 6 && !done(p)) {
            d.putBoolean("done", true);
            award(p, "end");
        } else if (n == pages(p) + 1 && n <= PAGES) {
            d.putInt("pages", n);
            d.remove("at");
            award(p, "page_" + n);
            if (n == 3) d.putLong("gaze_at", Obj.now(p.level()) + 20 * 100);
        }
        read(p, n);
        note(p, "tucked");
    }

    public static void read(ServerPlayer p, int n) {
        PacketDistributor.sendToPlayer(p, new PagePayload(n, text(p, n)));
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 0.8f);
    }

    private static Component text(ServerPlayer p, int n) { return n == 6 ? t("page.6", p.getGameProfile().getName()) : t("page." + n); }

    /** 手冊裡夾著的紙。 */
    public static List<Component> pocket(ServerPlayer p) {
        List<Component> out = new ArrayList<>();
        out.add(t("pocket").copy().withStyle(ChatFormatting.BOLD));
        out.add(Component.empty());
        int n = done(p) ? 6 : pages(p);
        if (n == 0) out.add(t("pocket.none"));
        for (int i = n; i >= 1; i--) {
            if (i == 6) { out.add(text(p, 6)); out.add(Component.empty()); continue; }
            out.add(text(p, i));
            if (i > 1) out.add(Component.literal("—————"));
        }
        return out;
    }

    // ---------- 研究桌 ----------

    public static boolean studiable(ItemStack s) {
        if (s.isEmpty() || isStory(s)) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(s.getItem());
        return id.getNamespace().equals("backrooms") && (ModItems.OBJECTS.containsKey(id.getPath()) || s.is(ModItems.ALMOND_WATER.get()) || s.is(ModItems.BATTERY.get()) || s.is(ModItems.FLASHLIGHT.get()));
    }

    /** 對著研究桌按右鍵：手上有沒研究過的東西就研究它（不會用掉），沒有就打開桌子。 */
    public static void desk(ServerPlayer p, ItemStack s) {
        CompoundTag d = data(p);
        if (!d.getBoolean("desk")) { d.putBoolean("desk", true); award(p, "desk"); }
        if (studiable(s)) {
            String id = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
            ListTag list = d.getList("studied", Tag.TAG_STRING);
            if (list.stream().noneMatch(t -> t.getAsString().equals(id))) {
                list.add(StringTag.valueOf(id));
                d.put("studied", list);
                p.sendSystemMessage(t("studied", s.getHoverName(), list.size()).copy().withStyle(ChatFormatting.GREEN));
                p.playNotifySound(SoundEvents.VILLAGER_WORK_CARTOGRAPHER, SoundSource.PLAYERS, 1f, 1f);
                for (Device v : DEVICES) if (v.studied == list.size() && pages(p) >= v.page && !made(p, v.id)) note(p, "ready", Component.translatable("item.backrooms." + v.id));
                return;
            }
            p.displayClientMessage(t("studied.already"), true);
        }
        PacketDistributor.sendToPlayer(p, new DeskPayload(pages(p), studied(p)));
    }

    private static int has(ServerPlayer p, String item) { return p.getInventory().countItem(BuiltInRegistries.ITEM.get(ResourceLocation.parse(item))); }

    /** 客戶端按下「製作」。所有條件都在這裡再查一次。 */
    public static void build(ServerPlayer p, int i) {
        if (i < 0 || i >= DEVICES.size() || !nearDesk(p)) return;
        Device d = DEVICES.get(i);
        if (pages(p) < d.page || studied(p) < d.studied) return;
        if (!p.getAbilities().instabuild) {
            for (Need n : d.needs) if (has(p, n.item) < n.n) return;
            for (Need n : d.needs) p.getInventory().clearOrCountMatchingItems(s -> s.is(BuiltInRegistries.ITEM.get(ResourceLocation.parse(n.item))), n.n, p.inventoryMenu.getCraftSlots());
        }
        give(p, d.id);
        PacketDistributor.sendToPlayer(p, new DeskPayload(pages(p), studied(p)));
    }

    private static boolean nearDesk(ServerPlayer p) {
        for (BlockPos b : BlockPos.withinManhattan(p.blockPosition(), 6, 4, 6)) if (p.level().getBlockState(b).is(ModBlocks.RESEARCH_DESK.get())) return true;
        return false;
    }

    static void give(ServerPlayer p, String id) {
        Obj.give(p, Obj.stack(id, 1));
        p.level().playSound(null, p.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 1f, 0.9f);
        if (made(p, id)) return;
        data(p).putBoolean("made_" + id, true);
        award(p, id);
        note(p, "made." + id);
    }

    // ---------- 定位器 ----------

    /** 指向哪裡；null = 什麼都沒有。會先把該出現的紙放出來。 */
    static BlockPos locate(ServerPlayer p) {
        if (Will.inside(p)) return Will.nextRoot(p);
        BlockPos at = lying(p);
        int n = due(p);
        if (at == null && n > 0) at = drop(p, n, 18, 40);
        if (at != null && n > 0) { p.displayClientMessage(t("locator.page", Obj.arrow(p, at)), true); return at; }
        BlockPos wall = ThinWalls.nearest(p, 32), door = Obj.nearestExit(p.serverLevel(), p.blockPosition());
        if (wall == null || door != null && door.distSqr(p.blockPosition()) < wall.distSqr(p.blockPosition())) wall = door;
        return wall;
    }

    // ---------- 注視 ----------

    /** 0 沒事；正數 = 第幾 tick。前 WARN 是警告，之後 LOOK 是真的在看。 */
    static final int WARN = 70, LOOK = 90;
    private static final class Eye { int t; Vec3 at; }
    private static final Map<UUID, Eye> EYES = new HashMap<>();

    public static void forget(ServerPlayer p) { EYES.remove(p.getUUID()); Will.leave(p); }

    static void gaze(ServerPlayer p) { EYES.put(p.getUUID(), new Eye()); }

    static void show(ServerPlayer p, int state) { PacketDistributor.sendToPlayer(p, new GazePayload(state)); }

    private static void gazing(ServerPlayer p) {
        Eye e = EYES.get(p.getUUID());
        if (e == null) return;
        if (++e.t == 1) {
            show(p, 1);
            line(p, data(p).getInt("survived") == 0 ? "gaze.warn.first" : "gaze.warn", 45);
            Dread.fire(p, Dread.Event.LIGHTS);
        }
        if (e.t % 18 == 1) p.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.4f, 0.7f);
        if (e.t < WARN) return;
        if (e.t == WARN) { e.at = p.position(); show(p, 2); }
        if (DeviceItem.anchored(p)) {
            EYES.remove(p.getUUID());
            show(p, 0);
            line(p, "gaze.anchor", 40);
            survived(p);
            return;
        }
        if (p.position().distanceToSqr(e.at) > 0.3 * 0.3 && !p.isPassenger()) {
            EYES.remove(p.getUUID());
            show(p, 3);
            line(p, "gaze.seen", 40);
            Sanity.add(p, -12);
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
            p.playNotifySound(SoundEvents.WARDEN_NEARBY_CLOSEST, SoundSource.HOSTILE, 0.7f, 0.6f);
            EntitySpawner.spawn(p, p.serverLevel(), true);
            later(p, 5);
        } else if (e.t >= WARN + LOOK) {
            EYES.remove(p.getUUID());
            show(p, 0);
            line(p, "gaze.past", 40);
            survived(p);
        }
    }

    private static void survived(ServerPlayer p) {
        CompoundTag s = data(p);
        s.putInt("survived", s.getInt("survived") + 1);
        if (s.getInt("survived") == 1) award(p, "gaze");
        later(p, 9);
    }

    static void later(ServerPlayer p, int minutes) { data(p).putLong("gaze_at", Obj.now(p.level()) + 1200L * minutes + p.getRandom().nextInt(4800)); }

    // ---------- 每 tick、每秒 ----------

    /** 不管在哪個維度，活著的非旁觀玩家每 tick 一次。 */
    public static void tick(ServerPlayer p) {
        if (Will.tick(p) || Frontrooms.tick(p)) return;
        DeviceItem.tick(p);
        if (!Levels.isBackrooms(p.level().dimension())) { if (EYES.remove(p.getUUID()) != null) show(p, 0); return; }
        gazing(p);
        if (p.tickCount % 20 != 0 || p.isCreative()) return;
        CompoundTag s = data(p);
        // 第一張紙自己會落在附近；之後的要用定位器找
        BlockPos at = lying(p);
        if (at != null && p.tickCount % 40 == 0) p.serverLevel().sendParticles(p, ParticleTypes.END_ROD, true, at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5, 3, 0.15, 0.3, 0.15, 0.005);
        int wait = s.getInt("wait") - 1;
        String here = p.level().dimension().location().getPath();
        if (!here.equals(s.getString("here"))) { s.putString("here", here); wait = 40; }       // 到新的層先給一點時間看看周圍
        int n = due(p);
        if (n > 0 && at == null && wait <= 0 && !Bosses.hunted(p)) {
            if (n == 1) {
                BlockPos b = drop(p, 1, 6, 12);
                if (b != null) {
                    note(p, "paper");
                    p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(SoundEvents.BOOK_PAGE_TURN), SoundSource.AMBIENT, b.getX(), b.getY(), b.getZ(), 1.5f, 0.6f, p.getRandom().nextLong()));
                }
                wait = 90;
            } else {
                p.displayClientMessage(t("locator.clicks").copy().withStyle(ChatFormatting.YELLOW), true);
                p.playNotifySound(SoundEvents.COMPARATOR_CLICK, SoundSource.PLAYERS, 0.8f, 1.4f);
                wait = 180;
            }
        }
        s.putInt("wait", Math.max(0, wait));
        // 讀過第三頁之後，它會不時看過來。正被追的時候不會（沒辦法停下來就不公平了）
        if (pages(p) >= 3 && !done(p) && !EYES.containsKey(p.getUUID()) && Obj.now(p.level()) >= s.getLong("gaze_at") && p.onGround()) {
            boolean chased = Bosses.hunted(p) || !Obj.near(p.level(), p.position(), 20, e -> e instanceof net.minecraft.world.entity.Mob m && m.getTarget() == p).isEmpty();
            if (chased) s.putLong("gaze_at", Obj.now(p.level()) + 400); else gaze(p);
        }
    }

    // ---------- 測試指令 ----------

    /** 往下推一步（/backrooms story next）。 */
    public static Component next(ServerPlayer p) {
        CompoundTag s = data(p);
        for (Device d : DEVICES) if (pages(p) >= d.page && !made(p, d.id)) {
            if (!s.getBoolean("desk")) { s.putBoolean("desk", true); award(p, "desk"); Obj.give(p, Obj.stack("research_desk", 1)); }
            ListTag list = s.getList("studied", Tag.TAG_STRING);
            for (String o : ModItems.OBJECTS.keySet()) if (list.size() < d.studied && list.stream().noneMatch(t -> t.getAsString().equals(o))) list.add(StringTag.valueOf(o));
            s.put("studied", list);
            give(p, d.id);
            return goal(p);
        }
        if (pages(p) == 3 && s.getInt("survived") == 0) { gaze(p); return goal(p); }
        if (pages(p) < PAGES) picked(p, page(pages(p) + 1));
        return goal(p);
    }

    public static Component command(ServerPlayer p, String what) {
        switch (what) {
            case "next" -> next(p);
            case "reset" -> reset(p);
            case "gaze" -> gaze(p);
            case "will" -> { data(p).putInt("pages", PAGES); Will.enter(p); }
            case "cut" -> Will.cutOne(p);
            case "front" -> Frontrooms.enter(p);
            default -> { }
        }
        return Component.literal("[" + pages(p) + "/" + PAGES + " · " + studied(p) + "] ").append(goal(p));
    }

    public static void reset(ServerPlayer p) { Obj.pd(p).remove("story"); EYES.remove(p.getUUID()); }

    private Story() {}
}
