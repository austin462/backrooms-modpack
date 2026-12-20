package dev.backrooms.item;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 一件後室物品（Object N）的設定，讀自 backrooms_objects.json（由 tools/gen_data.py 從 tools/objects_def.py 產生）。
 */
public record ObjectDef(int n, String rarity, int stack, int nutrition, float saturation, boolean drink, boolean eat,
                        boolean bottle, float sanity, float heal, List<Fx> fx, String action, int cooldown, boolean keep,
                        boolean light, String equip, String worn, float weapon, Throw thrown, boolean heavy, boolean sticky,
                        int lines) {
    public record Fx(String id, int seconds, int amp) {}

    public record Throw(float dmg, float explode, boolean fire, boolean lightning, boolean cloud, boolean water,
                        boolean flash, boolean pixie, int pellets) {}

    public static final Map<Integer, ObjectDef> ALL = load();

    public boolean usesItem() { return eat || drink; }

    private static Map<Integer, ObjectDef> load() {
        Map<Integer, ObjectDef> m = new LinkedHashMap<>();
        var in = ObjectDef.class.getResourceAsStream("/backrooms_objects.json");
        if (in == null) return m;
        JsonArray arr = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
        for (JsonElement el : arr) {
            JsonObject o = el.getAsJsonObject();
            List<Fx> fx = new ArrayList<>();
            if (o.has("fx")) for (JsonElement f : o.getAsJsonArray("fx")) {
                JsonArray a = f.getAsJsonArray();
                fx.add(new Fx(a.get(0).getAsString(), a.get(1).getAsInt(), a.get(2).getAsInt()));
            }
            Throw t = null;
            if (o.has("throw")) {
                JsonObject j = o.getAsJsonObject("throw");
                t = new Throw(f(j, "dmg"), f(j, "explode"), b(j, "fire"), b(j, "lightning"), b(j, "cloud"), b(j, "water"),
                        b(j, "flash"), b(j, "pixie"), j.has("pellets") ? j.get("pellets").getAsInt() : 1);
            }
            int n = o.get("n").getAsInt();
            m.put(n, new ObjectDef(n, s(o, "rarity", "c"), o.has("stack") ? o.get("stack").getAsInt() : 1,
                    o.has("nutrition") ? o.get("nutrition").getAsInt() : 0, f(o, "saturation"), b(o, "drink"), b(o, "eat"),
                    b(o, "bottle"), f(o, "sanity"), f(o, "heal"), fx, s(o, "action", ""), o.has("cd") ? o.get("cd").getAsInt() : 0,
                    b(o, "keep"), b(o, "light"), s(o, "equip", ""), s(o, "worn", ""), f(o, "weapon"), t, b(o, "heavy"),
                    b(o, "sticky"), o.has("lines") ? o.get("lines").getAsInt() : 0));
        }
        return m;
    }

    private static float f(JsonObject o, String k) { return o.has(k) ? o.get(k).getAsFloat() : 0f; }
    private static boolean b(JsonObject o, String k) { return o.has(k) && o.get(k).getAsBoolean(); }
    private static String s(JsonObject o, String k, String d) { return o.has(k) ? o.get(k).getAsString() : d; }
}
