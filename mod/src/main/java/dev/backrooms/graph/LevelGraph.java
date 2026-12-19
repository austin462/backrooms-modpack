package dev.backrooms.graph;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.backrooms.BackroomsMod;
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
 *   "dimension": "backrooms:level_1",
 *   "doors":      [ {"style": "metal", "to": "backrooms:level_2", "weight": 3} ],
 *   "thresholds": [ {"to": "backrooms:level_37", "weight": 1} ],
 *   "noclip":     [ {"to": "backrooms:level_0", "weight": 1} ]
 * }
 * </pre>
 * - doors：門。門的樣式（style）決定它通往哪裡，玩家可以從外觀認出目的地。
 * - thresholds：平滑閾界。一條逐漸「故障」成目標層樣貌的走廊，走到底就無縫進入目標層。
 * - noclip：切出。切出方塊、掉出地板、主世界卡牆窒息時，只會去這些地方。
 * 列表是空的，代表這一層沒有那種出口（某些層就只能從特定地方進來）。
 */
public final class LevelGraph extends SimpleJsonResourceReloadListener {
    public record Exit(String style, ResourceKey<Level> to, int weight) {}

    public record Node(List<Exit> doors, List<Exit> thresholds, List<Exit> noclip) {
        public static final Node EMPTY = new Node(List.of(), List.of(), List.of());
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
                map.put(dim, new Node(list(o, "doors"), list(o, "thresholds"), list(o, "noclip")));
            } catch (Exception e) {
                BackroomsMod.LOGGER.error("Bad backrooms level file {}: {}", id, e.toString());
            }
        });
        nodes = Map.copyOf(map);
        BackroomsMod.LOGGER.info("Loaded {} backrooms level nodes", map.size());
    }

    private static List<Exit> list(JsonObject o, String key) {
        List<Exit> out = new ArrayList<>();
        if (!o.has(key)) return out;
        JsonArray arr = o.getAsJsonArray(key);
        for (JsonElement el : arr) {
            JsonObject e = el.getAsJsonObject();
            out.add(new Exit(
                    e.has("style") ? e.get("style").getAsString() : "",
                    ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(e.get("to").getAsString())),
                    e.has("weight") ? e.get("weight").getAsInt() : 1));
        }
        return List.copyOf(out);
    }
}
