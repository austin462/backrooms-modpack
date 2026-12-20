package dev.backrooms.gen;

import dev.backrooms.ModBlocks;
import dev.backrooms.graph.LevelGraph;
import net.minecraft.world.level.block.state.BlockState;

/** 生成器查詢「這一層有哪些出口」。 */
public final class Exits {
    /** 依連結圖挑一種門；這一層沒有門出口 → null（不生成門）。 */
    public static BlockState door(String levelId, long h) {
        LevelGraph.Exit e = LevelGraph.pick(LevelGraph.get(levelId).doors(), h);
        if (e == null) return null;
        var block = ModBlocks.DOORS_BY_STYLE.getOrDefault(e.style(), ModBlocks.EXIT_DOOR);
        return block.get().defaultBlockState();
    }

    /** 指定樣式的門：這一層的連結圖裡有這種門才回傳（例如 Level 20 等待廳的員工專用門）。 */
    public static BlockState styled(String levelId, String style) {
        if (LevelGraph.withStyle(LevelGraph.get(levelId).doors(), style).isEmpty()) return null;
        var block = ModBlocks.DOORS_BY_STYLE.get(style);
        return block == null ? null : block.get().defaultBlockState();
    }

    /** 這一層可以切出嗎？不行的話就不生成切出裂縫。還沒整理出口的層級也給裂縫，切出會回到前面的層。 */
    public static boolean noclip(String levelId) {
        LevelGraph.Node node = LevelGraph.get(levelId);
        return !node.noclip().isEmpty() || node.all().isEmpty();
    }

    private Exits() {}
}
