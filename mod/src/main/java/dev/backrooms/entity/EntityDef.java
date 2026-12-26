package dev.backrooms.entity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 一個 Wiki 實體的設定（由 tools/gen_entities.py 產生的 /backrooms_entities.json）。 */
public record EntityDef(int n, String arch, String ai, float hp, float dmg, float spd, float scale, float w, float h,
                        boolean fly, boolean glow, String fx, String snd, int[] grp, int weight, boolean dark, float aura,
                        boolean talk, boolean uniq, int c1, int c2, List<String> levels, Map<String, String> tr, int lines) {

    public static final List<EntityDef> ALL;
    public static final Map<Integer, EntityDef> BY_N = new HashMap<>();
    /** 層級 id（level_N）→ 會在那裡出沒的實體 */
    public static final Map<String, List<EntityDef>> BY_LEVEL = new HashMap<>();
    private static final Map<EntityType<?>, EntityDef> BY_TYPE = new HashMap<>();

    static {
        var in = EntityDef.class.getResourceAsStream("/backrooms_entities.json");
        List<EntityDef> list = in == null ? List.of() : new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
                new TypeToken<List<EntityDef>>() {}.getType());
        ALL = List.copyOf(list);
        for (EntityDef d : ALL) {
            BY_N.put(d.n(), d);
            for (String l : d.levels()) BY_LEVEL.computeIfAbsent(l, k -> new ArrayList<>()).add(d);
        }
    }

    public static EntityDef of(EntityType<?> type) {
        return BY_TYPE.computeIfAbsent(type, t -> BY_N.get(Integer.parseInt(BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath().substring(2))));
    }

    private static final Set<String> HOSTILE = Set.of("hunter", "stare", "smiler", "angel", "ambush", "burst", "swarm", "trap");
    private static final Set<String> STILL = Set.of("trap", "static", "elevator");

    public boolean hostile() { return HOSTILE.contains(ai); }

    public boolean still() { return STILL.contains(ai); }
}
