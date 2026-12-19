package dev.backrooms;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** 所有層級，以及主線流程：前廳(主世界) → 0 → 1 → 2 → 37 → 逃出 */
public final class Levels {
    public record Info(ResourceKey<Level> key, String id, float sanityDrain, int fogFar, int fogColor) {}

    public static final Info LEVEL_0 = make("level_0", 0.08f, 56, 0x6b6237);
    public static final Info LEVEL_1 = make("level_1", 0.04f, 120, 0x2a2c2e);
    public static final Info LEVEL_2 = make("level_2", 0.15f, 48, 0x24170f);
    public static final Info LEVEL_37 = make("level_37", 0.02f, 96, 0xbfe3ea);

    public static final List<Info> ALL = List.of(LEVEL_0, LEVEL_1, LEVEL_2, LEVEL_37);

    private static Info make(String id, float drain, int fog, int fogColor) {
        return new Info(ResourceKey.create(Registries.DIMENSION, BackroomsMod.id(id)), id, drain, fog, fogColor);
    }

    public static Info of(ResourceKey<Level> key) {
        for (Info i : ALL) if (i.key().equals(key)) return i;
        return null;
    }

    public static boolean isBackrooms(ResourceKey<Level> key) {
        return of(key) != null;
    }

    private Levels() {}
}
