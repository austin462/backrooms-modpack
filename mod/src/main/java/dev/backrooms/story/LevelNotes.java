package dev.backrooms.story;

import dev.backrooms.Levels;
import dev.backrooms.ModItems;
import dev.backrooms.Noclip;
import dev.backrooms.block.LooseItemBlock;
import dev.backrooms.gen.ThresholdOverlay;
import dev.backrooms.graph.ExitInfo;
import dev.backrooms.graph.LevelGraph;
import dev.backrooms.net.PagePayload;
import dev.backrooms.obj.Obj;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 層級紙：每一層都有一張前人留下的紙，寫著這是哪一層、能通往哪些層，撿起來時還會多一行最近的出口在哪個方向。
 * 到新的層幾秒後落在腳邊不遠處；撿起來自動夾進手冊（第五個頁籤），之後在哪裡都翻得到。
 */
public final class LevelNotes {
    private static final String LIST = "level_notes", STATE = "level_note";
    private static final int WAIT = 6, RETRY = 40, TRIES = 3;

    private static ListTag list(ServerPlayer p) { return Obj.pd(p).getList(LIST, Tag.TAG_STRING); }
    private static boolean has(ServerPlayer p, String id) { return list(p).stream().anyMatch(t -> t.getAsString().equals(id)); }

    /** 每秒一次。 */
    static void second(ServerPlayer p) {
        ResourceKey<Level> dim = p.level().dimension();
        String id = dim.location().getPath();
        if (Obj.levelNumber(dim) < 0 || has(p, id)) return;
        CompoundTag d = Obj.pd(p), s = d.getCompound(STATE);
        if (!s.getString("lv").equals(id)) { s = new CompoundTag(); s.putString("lv", id); s.putInt("wait", WAIT); }
        d.put(STATE, s);
        ServerLevel l = p.serverLevel();
        if (s.contains("at")) {
            BlockPos at = BlockPos.of(s.getLong("at"));
            if (at.distSqr(p.blockPosition()) < 64 * 64) {
                if (l.isLoaded(at) && !(l.getBlockEntity(at) instanceof LooseItemBlock.Entity be && be.item.is(ModItems.TORN_PAGE.get()))) s.remove("at");
                else { if (p.tickCount % 40 == 0) l.sendParticles(p, ParticleTypes.END_ROD, true, at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5, 3, 0.15, 0.3, 0.15, 0.005); return; }
            } else if (s.getInt("wait") <= 0) { s.remove("at"); s.putInt("wait", RETRY); }      // 走遠了：過一會兒再落一張
        }
        if (s.getInt("wait") > 0) { s.putInt("wait", s.getInt("wait") - 1); return; }
        BlockPos b = Story.walkable(p, 3, 8);
        if (b == null) {      // 在水裡、在半空中：試過幾次就直接飄到手上
            s.putInt("wait", 5);
            s.putInt("tries", s.getInt("tries") + 1);
            if (s.getInt("tries") >= TRIES) picked(p, id);
            return;
        }
        ItemStack paper = new ItemStack(ModItems.TORN_PAGE.get());
        Obj.edit(paper, t -> t.putString("level", id));
        LooseItemBlock.place(l, b, paper, false);
        s.putLong("at", b.asLong());
        s.putInt("wait", 0);
        l.playSound(null, b, SoundEvents.BOOK_PAGE_TURN, SoundSource.AMBIENT, 0.8f, 0.6f);
    }

    static boolean is(ItemStack s) { return Obj.tag(s).contains("level"); }

    static void picked(ServerPlayer p, String id) {
        if (!has(p, id)) {
            ListTag l = list(p);
            l.add(StringTag.valueOf(id));
            Obj.pd(p).put(LIST, l);
        }
        MutableComponent text = Component.empty();
        List<Component> lines = write(id);
        BlockPos out = p.level().dimension().location().getPath().equals(id) ? wayOut(p) : null;
        if (out != null) lines.add(1, Story.t("note.near", Obj.arrow(p, out)).copy().withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        for (int i = 0; i < lines.size(); i++) text.append(i == 0 ? "" : "\n").append(lines.get(i));
        PacketDistributor.sendToPlayer(p, new PagePayload(100 + Obj.levelNumber(Obj.level(id)), text));
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 0.8f);
        Story.note(p, "note.tucked");
    }

    /** 這一層叫什麼、通往哪裡。 */
    private static List<Component> write(String id) {
        ResourceKey<Level> dim = Obj.level(id);
        List<Component> out = new ArrayList<>();
        out.add(ExitInfo.levelName(dim).copy().withStyle(ChatFormatting.BOLD));
        String card = "backrooms.card." + id;
        if (net.minecraft.locale.Language.getInstance().has(card)) out.add(Component.translatable(card).withStyle(ChatFormatting.DARK_RED));
        var open = LevelGraph.get(dim).all().stream().filter(LevelGraph.Exit::open).toList();
        if (open.isEmpty()) out.add(Story.t(Noclip.unrecorded(dim) ? "note.blank" : "note.none"));
        for (LevelGraph.Exit e : open)
            out.add(Component.literal("• ").append(Component.translatable("backrooms.exits.how." + e.how().name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.DARK_GREEN)).append(" ")
                    .append(Component.translatableWithFallback("backrooms.exit." + id + "." + e.index(), e.desc()))
                    .append(" → ").append(ExitInfo.levelName(e.to()).copy().withStyle(ChatFormatting.DARK_BLUE)));
        return out;
    }

    /** 手冊的第五頁：最近撿到的在最前面。 */
    public static List<Component> pocket(ServerPlayer p) {
        List<Component> out = new ArrayList<>();
        ListTag l = list(p);
        out.add(Story.t("note.title", l.size()).copy().withStyle(ChatFormatting.BOLD));
        out.add(Component.empty());
        if (l.isEmpty()) out.add(Story.t("note.how"));
        for (int i = l.size() - 1; i >= 0; i--) { out.addAll(write(l.getString(i))); out.add(Component.empty()); }
        return out;
    }

    /** 最近的出口：門、薄牆、閾界三種取最近的。 */
    static BlockPos wayOut(ServerPlayer p) {
        BlockPos best = null, at = p.blockPosition();
        for (BlockPos b : new BlockPos[]{dev.backrooms.ThinWalls.nearest(p, 32), Obj.nearestExit(p.serverLevel(), at), ThresholdOverlay.nearest(p.serverLevel(), at)})
            if (b != null && (best == null || b.distSqr(at) < best.distSqr(at))) best = b;
        return best;
    }

    private LevelNotes() {}
}
