package dev.backrooms.graph;

import dev.backrooms.Levels;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * 「出口說明」：在聊天欄列出這一層走得通的出口和機率。進入層級時不會自動顯示（那一層的事寫在手冊裡，見 Handbook），
 * 只有查資料的物品、終端機會用到。
 */
public final class ExitInfo {
    public static void send(ServerPlayer player, ResourceKey<Level> dim) {
        LevelGraph.Node node = LevelGraph.get(dim);
        String path = dim.location().getPath();
        player.sendSystemMessage(Component.literal("━━ ").withStyle(ChatFormatting.GOLD)
                .append(levelName(dim).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                .append(Component.literal(" ━━").withStyle(ChatFormatting.GOLD)));
        // Wiki 頁首的檔案卡：生存難度、安全、穩定、實體（tools/cards.py）
        String card = "backrooms.card." + dim.location().getPath();
        if (net.minecraft.locale.Language.getInstance().has(card))
            player.sendSystemMessage(Component.translatable(card).withStyle(ChatFormatting.RED));
        if (node.all().isEmpty()) {
            player.sendSystemMessage(Component.translatable("backrooms.exits.none").withStyle(ChatFormatting.GRAY));
            return;
        }
        java.util.List<LevelGraph.Exit> known = node.all().stream().filter(LevelGraph.Exit::open).toList();
        if (known.isEmpty()) { player.sendSystemMessage(Component.translatable("backrooms.log.no_exits").withStyle(ChatFormatting.GRAY)); return; }
        player.sendSystemMessage(Component.translatable("backrooms.exits.header").withStyle(ChatFormatting.YELLOW));
        for (LevelGraph.Exit e : known) {
            MutableComponent line = Component.literal(" • ").withStyle(ChatFormatting.GREEN)
                    .append(Component.translatable("backrooms.exits.how." + e.how().name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.DARK_GREEN))
                    .append(Component.literal(" "))
                    .append(Component.translatableWithFallback("backrooms.exit." + path + "." + e.index(), e.desc()).withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" → ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(levelName(e.to()).withStyle(ChatFormatting.AQUA));
            int pct = percent(node, e);
            if (pct < 100) line.append(Component.translatable("backrooms.exits.chance", pct).withStyle(ChatFormatting.GOLD));
            player.sendSystemMessage(line);
        }
        if (node.noclip().isEmpty())
            player.sendSystemMessage(Component.translatable("backrooms.exits.no_noclip").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    /**
     * 同一種方式（同一種門的樣式／閾界／切出）通往不同地方時，各自的機率。
     * Wiki 沒有寫數字，權重是依照「一般／通常」「有時」「極少」這類用詞估的。
     */
    public static int percent(LevelGraph.Node node, LevelGraph.Exit e) {
        java.util.List<LevelGraph.Exit> group = switch (e.how()) {
            case DOOR -> LevelGraph.withStyle(node.doors(), e.style());
            case THRESHOLD -> node.thresholds();
            case NOCLIP -> node.noclip();
            case SPECIAL -> node.special().stream().filter(x -> x.trigger().equals(e.trigger())).toList();
            case OTHER -> java.util.List.of(e);
        };
        int total = 0;
        for (LevelGraph.Exit g : group) total += g.weight();
        return total == 0 ? 100 : Math.round(100f * e.weight() / total);
    }

    /** backrooms:level_6_1 → 「Level 6.1」；有翻譯就用翻譯。 */
    public static MutableComponent levelName(ResourceKey<Level> key) {
        String p = key.location().getPath();
        String fallback = p.startsWith("level_") ? "Level " + p.substring(6).replace('_', '.').replace("m", "-") : p;
        return Component.translatableWithFallback("backrooms.level." + p, fallback);
    }

    private ExitInfo() {}
}
