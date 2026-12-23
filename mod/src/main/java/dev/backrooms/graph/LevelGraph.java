package dev.backrooms.graph;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.backrooms.BackroomsMod;
import dev.backrooms.Levels;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.Level;

/**
 * 層級連結圖（仿後室 Wiki 的「出口」寫法）。
 * 每一層一個 JSON：data/<命名空間>/backrooms_levels/<名字>.json
 * <pre>
 * {
 *   "dimension": "backrooms:level_5",
 *   "exits": [
 *     {"how": "door", "style": "dark_wood", "to": "backrooms:level_9", "desc": "打開一扇深色木門"},
 *     {"how": "threshold", "to": "backrooms:level_6", "desc": "深入鍋爐房"},
 *     {"how": "other", "to": "backrooms:level_63", "desc": "找到一扇顯現出森林景象的門"}
 *   ]
 * }
 * </pre>
 * how：
 * - door：門。門的樣式（style）決定它通往哪裡，玩家可以從外觀認出目的地。
 * - threshold：平滑閾界。一條逐漸「故障」成目標層樣貌的走廊，走到底就無縫進入目標層。
 * - noclip：切出。穿過薄牆、跑到結構外面、掉出地板（或沉到海底）時，只會去這些地方。
 * - special：特別的走法（trigger 決定條件，見 SpecialExits），例如泡進水裡、玩一台機台、走很遠。
 * - other：只寫在說明裡、還沒有實作的方式。
 * 目的地模組包裡還沒有的出口不會生成，只會在進入層級時的「出口說明」裡標成「尚未開放」。
 * desc 是說明文字；語言檔裡有 backrooms.exit.<層>.<序號> 的話會優先用翻譯。
 */
public final class LevelGraph extends SimpleJsonResourceReloadListener {
    public enum How { DOOR, THRESHOLD, NOCLIP, OTHER, SPECIAL }

    public record Exit(How how, String trigger, String style, ResourceKey<Level> to, int weight, String desc, int index) {
        /** 這個出口現在真的能用嗎？ */
        public boolean open() { return how != How.OTHER && (Levels.isBuilt(to) || pseudo(to)); }
    }

    /** doors / thresholds / noclip 只放能用的出口；all 是完整的說明清單。 */
    public record Node(List<Exit> doors, List<Exit> thresholds, List<Exit> noclip, List<Exit> special, List<Exit> all) {
        public static final Node EMPTY = new Node(List.of(), List.of(), List.of(), List.of(), List.of());
    }

    /** 不是真正的層：anywhere = 任何一層；back = 你來的那一層。 */
    public static boolean pseudo(ResourceKey<Level> to) {
        String p = to.location().getPath();
        return p.equals("anywhere") || p.equals("back") || p.equals("below_38") || p.equals("dangerous");
    }

    private static volatile Map<ResourceKey<Level>, Node> nodes = Map.of();

    public LevelGraph() { super(new Gson(), "backrooms_levels"); }

    public static Node get(ResourceKey<Level> dim) { return nodes.getOrDefault(dim, Node.EMPTY); }

    public static Node get(String backroomsId) {
        return get(ResourceKey.create(Registries.DIMENSION, BackroomsMod.id(backroomsId)));
    }

    /** 依權重挑一個出口；h 是任意雜湊值（生成時用座標雜湊，確保決定性）。 */
    public static Exit pick(List<Exit> list, long h) {
        if (list.isEmpty()) return null;
        int total = 0;
        for (Exit e : list) total += e.weight();
        long r = Math.floorMod(h, (long) total);
        for (Exit e : list) {
            r -= e.weight();
            if (r < 0) return e;
        }
        return list.get(0);
    }

    public static List<Exit> withStyle(List<Exit> list, String style) {
        List<Exit> out = new ArrayList<>();
        for (Exit e : list) if (e.style().equals(style)) out.add(e);
        return out;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        Map<ResourceKey<Level>, Node> map = new HashMap<>();
        files.forEach((id, json) -> {
            try {
                JsonObject o = json.getAsJsonObject();
                ResourceKey<Level> dim = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(o.get("dimension").getAsString()));
                List<Exit> all = new ArrayList<>();
                if (o.has("exits")) for (JsonElement el : o.getAsJsonArray("exits")) all.add(exit(el.getAsJsonObject(), null, all.size()));
                // 舊格式相容
                legacy(o, "doors", How.DOOR, all);
                legacy(o, "thresholds", How.THRESHOLD, all);
                legacy(o, "noclip", How.NOCLIP, all);
                map.put(dim, new Node(open(all, How.DOOR), open(all, How.THRESHOLD), open(all, How.NOCLIP), open(all, How.SPECIAL), List.copyOf(all)));
            } catch (Exception e) {
                BackroomsMod.LOGGER.error("Bad backrooms level file {}: {}", id, e.toString());
            }
        });
        nodes = Map.copyOf(map);
        BackroomsMod.LOGGER.info("Loaded {} backrooms level nodes", map.size());
    }

    private static List<Exit> open(List<Exit> all, How how) {
        List<Exit> out = new ArrayList<>();
        for (Exit e : all) if (e.how() == how && e.open()) out.add(e);
        return List.copyOf(out);
    }

    private static void legacy(JsonObject o, String key, How how, List<Exit> all) {
        if (!o.has(key)) return;
        JsonArray arr = o.getAsJsonArray(key);
        for (JsonElement el : arr) all.add(exit(el.getAsJsonObject(), how, all.size()));
    }

    private static Exit exit(JsonObject e, How forced, int index) {
        How how = forced != null ? forced : How.valueOf(e.get("how").getAsString().toUpperCase(java.util.Locale.ROOT));
        return new Exit(how, e.has("trigger") ? e.get("trigger").getAsString() : "",
                // 沒寫樣式的門就是一般的金屬出口門
                e.has("style") ? e.get("style").getAsString() : how == How.DOOR ? "metal" : "",
                ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(e.get("to").getAsString())),
                e.has("weight") ? e.get("weight").getAsInt() : 1,
                e.has("desc") ? e.get("desc").getAsString() : "",
                index);
    }
}
