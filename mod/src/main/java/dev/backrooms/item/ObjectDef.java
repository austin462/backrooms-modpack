package dev.backrooms.item;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 一件物品的外在設定（稀有度、堆疊、能不能吃喝、有幾種款式……），讀自 backrooms_objects.json。
 * 由 tools/gen_objects.py 從 tools/objects_def.py 產生。每件物品「做什麼」寫在 {@link ObjectUse}。
 * n = Wiki 的 Object 編號；0 = 材料或附屬物。vars = 款式數（例如糖果有 7 種）。
 */
public record ObjectDef(String id, int n, String rarity, int stack, boolean eat, boolean drink, boolean bottle,
                        int nut, float sat, String equip, int vars, int dur, boolean light, int lines) {
    public static final Map<String, ObjectDef> ALL = load();

    private static Map<String, ObjectDef> load() {
        Map<String, ObjectDef> m = new LinkedHashMap<>();
        var in = ObjectDef.class.getResourceAsStream("/backrooms_objects.json");
        if (in == null) return m;
        List<ObjectDef> l = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<List<ObjectDef>>() {}.getType());
        for (ObjectDef d : l) m.put(d.id(), d);
        return m;
    }

    public String equip() { return equip == null ? "" : equip; }
    public boolean usesItem() { return eat || drink; }
}
