package dev.backrooms;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * 所有已經做出來的層級。連結（誰能去哪）不在這裡，在 data/backrooms/backrooms_levels/*.json。
 * indoor = 有天花板（傳送時要找天花板下的位置）；室外層一律落在地面。
 */
public final class Levels {
    public record Info(ResourceKey<Level> key, String id, float sanityDrain, int fogFar, int fogColor, boolean indoor) {}

    public static final Info LEVEL_0 = make("level_0", 0.08f, 56, 0x6b6237, true);
    public static final Info LEVEL_1 = make("level_1", 0.04f, 120, 0x2a2c2e, true);
    public static final Info LEVEL_2 = make("level_2", 0.15f, 48, 0x24170f, true);
    public static final Info LEVEL_3 = make("level_3", 0.12f, 48, 0x2b2620, true);
    public static final Info LEVEL_4 = make("level_4", 0.03f, 96, 0x8a8f94, true);
    public static final Info LEVEL_5 = make("level_5", 0.10f, 56, 0x3a1a14, true);
    public static final Info LEVEL_6 = make("level_6", 0.25f, 10, 0x000000, true);
    public static final Info LEVEL_7 = make("level_7", 0.10f, 72, 0x0e2a3a, true);
    public static final Info LEVEL_8 = make("level_8", 0.15f, 28, 0x070707, true);
    public static final Info LEVEL_9 = make("level_9", 0.08f, 64, 0x0b0d18, false);
    public static final Info LEVEL_10 = make("level_10", 0.01f, 160, 0xd8c890, false);
    public static final Info LEVEL_11 = make("level_11", 0.005f, 192, 0xb8c4d0, false);
    public static final Info LEVEL_12 = make("level_12", 0.10f, 72, 0xededed, true);
    public static final Info LEVEL_13 = make("level_13", 0.0f, 80, 0x6e6250, true);
    public static final Info LEVEL_14 = make("level_14", 0.0f, 48, 0x5a6058, false);
    public static final Info LEVEL_15 = make("level_15", 0.06f, 96, 0xd8dde2, true);
    public static final Info LEVEL_16 = make("level_16", 0.05f, 72, 0xc8d4e0, false);
    public static final Info LEVEL_17 = make("level_17", 0.12f, 40, 0x2c3034, true);
    public static final Info LEVEL_18 = make("level_18", 0.03f, 64, 0x8a7458, true);
    public static final Info LEVEL_19 = make("level_19", 0.14f, 32, 0x3a2410, true);
    public static final Info LEVEL_20 = make("level_20", 0.08f, 72, 0x1a0a28, true);
    public static final Info LEVEL_37 = make("level_37", 0.02f, 96, 0xbfe3ea, true);

    /** 佔位層級（Level 21–999）：名稱、出口、地形種類由 tools/gen_data.py 從 Wiki 產生。 */
    public record Placeholder(String id, dev.backrooms.gen.PlaceholderLayout.Kind kind, int variant) {}
    public static final Map<String, Placeholder> PLACEHOLDERS = new HashMap<>();

    private static final List<Info> BUILT = List.of(LEVEL_0, LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6,
            LEVEL_7, LEVEL_8, LEVEL_9, LEVEL_10, LEVEL_11, LEVEL_12, LEVEL_13, LEVEL_14, LEVEL_15, LEVEL_16, LEVEL_17, LEVEL_18,
            LEVEL_19, LEVEL_20, LEVEL_37);

    public static final List<Info> ALL;
    private static final Map<ResourceKey<Level>, Info> BY_KEY = new HashMap<>();

    static {
        List<Info> all = new ArrayList<>(BUILT);
        try (var in = Levels.class.getResourceAsStream("/backrooms_placeholders.json")) {
            if (in != null) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (var e : root.entrySet()) {
                    JsonObject o = e.getValue().getAsJsonObject();
                    var kind = dev.backrooms.gen.PlaceholderLayout.Kind.valueOf(o.get("kind").getAsString());
                    PLACEHOLDERS.put(e.getKey(), new Placeholder(e.getKey(), kind, o.get("variant").getAsInt()));
                    all.add(make(e.getKey(), o.get("drain").getAsFloat(), o.get("far").getAsInt(), o.get("fog").getAsInt(), kind.indoor));
                }
            }
        } catch (Exception ex) {
            BackroomsMod.LOGGER.error("Could not read backrooms_placeholders.json", ex);
        }
        ALL = List.copyOf(all);
        for (Info i : ALL) BY_KEY.put(i.key(), i);
    }

    /** 光源會失去作用的層（Level 6）。 */
    public static final java.util.Set<ResourceKey<Level>> NO_LIGHT = java.util.Set.of(LEVEL_6.key());

    private static Info make(String id, float drain, int fog, int fogColor, boolean indoor) {
        return new Info(ResourceKey.create(Registries.DIMENSION, BackroomsMod.id(id)), id, drain, fog, fogColor, indoor);
    }

    public static Info of(ResourceKey<Level> key) {
        return BY_KEY.get(key);
    }

    public static boolean isBackrooms(ResourceKey<Level> key) {
        return of(key) != null;
    }

    /** 這個目的地模組包裡有沒有？（沒有的出口只會寫在說明裡，標成「尚未開放」） */
    public static boolean isBuilt(ResourceKey<Level> key) {
        return key == Level.OVERWORLD || isBackrooms(key);
    }

    private Levels() {}
}
