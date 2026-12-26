package dev.backrooms;

import dev.backrooms.graph.ExitInfo;
import dev.backrooms.graph.LevelGraph;
import dev.backrooms.net.LogPayload;
import dev.backrooms.obj.Obj;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 流浪者手冊：第一次進世界時撿到的一本書，前一個主人沒寫完。
 * 五頁，前三頁：這裡（層級、狀態、出口）、接下來（一次只給一個目標）、活下去（最少要知道的事）。
 * 詳細的檔案在 FTB 任務裡，手冊的按鈕會直接翻過去。死了也不會弄丟。
 */
@EventBusSubscriber(modid = BackroomsMod.MODID)
public final class Handbook {
    private static final String INTRO = "intro", READ = "log_read", DONE = "log_done", PAGES = "log_pages";

    // ---------- 目標 ----------

    /** 走過幾層就算完成；0 = 看有沒有拿過東西。 */
    private record Goal(String key, int levels, java.util.function.Supplier<? extends Item> item) {}
    private static final List<Goal> GOALS = List.of(
            new Goal("enter", 1, null), new Goal("leave", 2, null),
            new Goal("water", 0, ModItems.ALMOND_WATER), new Goal("light", 0, ModItems.FLASHLIGHT),
            new Goal("five", 5, null), new Goal("home", Home.NEED, null),
            new Goal("fifty", 50, null), new Goal("hundred", 100, null), new Goal("all", 300, null));

    private static int update(ServerPlayer p) {
        CompoundTag d = Obj.pd(p);
        int bits = d.getInt(DONE), n = Home.explored(p);
        for (int i = 0; i < GOALS.size(); i++) {
            Goal g = GOALS.get(i);
            if (g.item() == null ? n >= g.levels() : p.getInventory().contains(new ItemStack(g.item().get())) || p.getInventory().hasAnyMatching(s -> s.is(g.item().get()))) bits |= 1 << i;
        }
        d.putInt(DONE, bits);
        return bits;
    }

    // ---------- 內容 ----------

    public static void open(ServerPlayer p) {
        Obj.pd(p).putBoolean(READ, true);
        String path = p.level().dimension().location().getPath();
        boolean in = Levels.isBackrooms(p.level().dimension());
        int level = -1;
        if (in) try { level = Integer.parseInt(path.substring(6)); } catch (NumberFormatException ignored) { }
        PacketDistributor.sendToPlayer(p, new LogPayload(level, List.of(here(p, in), next(p), alive(), dev.backrooms.story.Story.pocket(p), dev.backrooms.story.LevelNotes.pocket(p))));
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8f, 0.8f);
    }

    private static Component t(String key, Object... a) { return Component.translatable("backrooms.log." + key, a); }

    private static List<Component> here(ServerPlayer p, boolean in) {
        List<Component> out = new ArrayList<>();
        var dim = p.level().dimension();
        if (!in) {
            boolean home = Home.inside(p.level());
            out.add(t(home ? "at_home" : "reality").copy().withStyle(ChatFormatting.BOLD));
            out.add(Component.empty());
            for (int i = 0; i < 4; i++) out.add(t((home ? "at_home." : "reality.") + i));
        } else {
            out.add(ExitInfo.levelName(dim).withStyle(ChatFormatting.BOLD));
            String card = "backrooms.card." + dim.location().getPath();
            if (net.minecraft.locale.Language.getInstance().has(card)) out.add(Component.translatable(card).withStyle(ChatFormatting.DARK_RED));
            out.add(Component.empty());
            boolean blank = Noclip.unrecorded(dim);
            if (blank) { out.add(Component.translatable("backrooms.unrecorded", ExitInfo.levelName(Noclip.lastBuilt(p)))); out.add(Component.empty()); }
            LevelGraph.Node node = LevelGraph.get(dim);
            var open = node.all().stream().filter(LevelGraph.Exit::open).toList();
            if (!open.isEmpty() || !blank) out.add(t(open.isEmpty() ? "no_exits" : "exits").copy().withStyle(ChatFormatting.UNDERLINE));
            for (LevelGraph.Exit e : open)
                out.add(Component.literal("• ").append(Component.translatable("backrooms.exits.how." + e.how().name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.DARK_GREEN))
                        .append(" ").append(Component.translatableWithFallback("backrooms.exit." + dim.location().getPath() + "." + e.index(), e.desc()))
                        .append(" → ").append(ExitInfo.levelName(e.to()).withStyle(ChatFormatting.DARK_BLUE)));
        }
        float s = Sanity.get(p);
        if (s < 35) {   // 你沒有寫過這一行
            out.add(Component.empty());
            out.add(t("scrawl." + p.getRandom().nextInt(6)).copy().withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        }
        return out;
    }

    /** 做完的劃掉，現在的寫清楚，後面的不先說。 */
    private static List<Component> next(ServerPlayer p) {
        List<Component> out = new ArrayList<>();
        int bits = update(p), n = Home.explored(p);
        out.add(t("pages", n).copy().withStyle(ChatFormatting.BOLD));
        out.add(Component.empty());
        out.add(t("story").copy().withStyle(ChatFormatting.UNDERLINE));
        out.add(Component.literal("▶ ").append(dev.backrooms.story.Story.goal(p)).withStyle(ChatFormatting.DARK_RED));
        out.add(Component.empty());
        out.add(t("journey").copy().withStyle(ChatFormatting.UNDERLINE));
        boolean shown = false;
        for (int i = 0; i < GOALS.size() && !shown; i++) {
            Goal g = GOALS.get(i);
            if ((bits >> i & 1) != 0) { out.add(Component.literal("✔ ").append(t("goal." + g.key()).copy().withStyle(ChatFormatting.STRIKETHROUGH)).withStyle(ChatFormatting.GRAY)); continue; }
            shown = true;
            out.add(Component.literal("▶ ").append(t("goal." + g.key())).append(g.levels() > 2 ? Component.literal("　" + n + " / " + g.levels()) : Component.empty()).withStyle(ChatFormatting.DARK_RED));
            out.add(t("goal." + g.key() + ".how"));
        }
        out.add(Component.empty());
        out.add(t(shown ? "more" : "full").copy().withStyle(ChatFormatting.ITALIC));
        return out;
    }

    private static List<Component> alive() {
        List<Component> out = new ArrayList<>();
        out.add(t("alive").copy().withStyle(ChatFormatting.BOLD));
        out.add(Component.empty());
        for (int i = 0; i < 8; i++) out.add(Component.literal("• ").append(t("alive." + i)));
        return out;
    }

    // ---------- 開場 ----------

    private static void line(ServerPlayer p, String key, int stay) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(20, stay, 20));
        p.connection.send(new ClientboundSetSubtitleTextPacket(t(key)));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(" ")));
    }

    /** 測試用：重播開場。 */
    public static void replay(ServerPlayer p) { Obj.pd(p).putInt(INTRO, 1); Obj.pd(p).remove(READ); }

    static boolean has(ServerPlayer p) { return p.getInventory().hasAnyMatching(s -> s.is(ModItems.FIELD_LOG.get())); }

    private static void give(ServerPlayer p) {
        if (has(p)) return;
        ItemStack s = new ItemStack(ModItems.FIELD_LOG.get());
        if (p.getInventory().getSelected().isEmpty()) p.getInventory().setItem(p.getInventory().selected, s);
        else if (!p.getInventory().add(s)) p.drop(s, false);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.isAlive()) return;
        CompoundTag d = Obj.pd(p);
        int n = d.getInt(INTRO);
        if (n < 400) {
            d.putInt(INTRO, n + 1);
            if (n == 0 && Home.explored(p) > 0) { d.putInt(INTRO, 400); give(p); return; }   // 舊存檔：直接補一本
            if (n == 30) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 350, 0, false, false));   // 字浮現的時候什麼都看不見
            if (n == 60) { line(p, "intro.0", 60); p.playNotifySound(ModSounds.LIGHT_BUZZ.get(), SoundSource.AMBIENT, 0.25f, 0.8f); }
            if (n == 170) { give(p); line(p, "intro.1", 60); p.playNotifySound(SoundEvents.BOOK_PUT, SoundSource.PLAYERS, 1f, 0.6f); }
            if (n == 280) line(p, "intro.2", 70);
            return;
        }
        if (p.tickCount % 40 == 0) {
            if (!d.getBoolean(READ) && has(p)) p.displayClientMessage(t("remind").copy().withStyle(ChatFormatting.YELLOW), true);
            // 到了新的層：提醒一聲，內容自己翻
            int n2 = Home.explored(p);
            if (n2 != d.getInt(PAGES)) {
                if (n2 > d.getInt(PAGES) && has(p)) {
                    p.displayClientMessage(t("page").copy().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
                    p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.7f, 0.7f);
                }
                d.putInt(PAGES, n2);
                update(p);
                return;
            }
            int before = d.getInt(DONE), now = update(p);
            if (now != before && d.getBoolean(READ) && has(p)) {
                p.displayClientMessage(t("written").copy().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
                p.playNotifySound(SoundEvents.VILLAGER_WORK_CARTOGRAPHER, SoundSource.PLAYERS, 0.6f, 0.8f);
            }
        }
    }

    // ---------- 弄不丟 ----------

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void onDrops(LivingDropsEvent e) {
        if (e.getEntity() instanceof ServerPlayer && e.getDrops().removeIf(i -> i.getItem().is(ModItems.FIELD_LOG.get())))
            Obj.pd((ServerPlayer) e.getEntity()).putBoolean("log_back", true);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !Obj.pd(p).getBoolean("log_back")) return;
        Obj.pd(p).remove("log_back");
        give(p);
    }

    private Handbook() {}
}
