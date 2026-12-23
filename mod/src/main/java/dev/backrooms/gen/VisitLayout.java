package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 物品帶你去的小空間：外典的草地、無限之書的書頁走廊、磨損的布袋裡面。 */
public record VisitLayout(String kind) implements Layout {
    private static BlockState s(net.minecraft.world.level.block.Block b) { return b.defaultBlockState(); }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        switch (kind) {
            case "home" -> { }     // 空的：房間由 Home.java 放
            case "meadow" -> {   // 平緩起伏、一路開滿花的草地
                int h = FLOOR + (int) Math.round(1.5 * Math.sin(x / 23.0) + 1.5 * Math.cos(z / 29.0)) - 1;
                w.fill(x, FLOOR - 8, h - 1, z, s(Blocks.DIRT));
                w.set(x, h, z, s(Blocks.GRASS_BLOCK));
                double r = u(seed, x, z, 1);
                BlockState f = r < 0.35 ? s(Blocks.SHORT_GRASS) : r < 0.40 ? s(Blocks.POPPY) : r < 0.45 ? s(Blocks.CORNFLOWER) : r < 0.50 ? s(Blocks.OXEYE_DAISY) : r < 0.54 ? s(Blocks.DANDELION) : null;
                if (f != null) w.set(x, h + 1, z, f);
            }
            case "book_loop" -> {   // 每一間都一樣的閱覽室
                int ox = fm(x, 12), oz = fm(z, 12);
                w.set(x, FLOOR, z, s(Blocks.DARK_OAK_PLANKS));
                w.set(x, FLOOR + 12, z, s(Blocks.DARK_OAK_PLANKS));
                boolean door = (ox == 0 && oz >= 5 && oz <= 7) || (oz == 0 && ox >= 5 && ox <= 7);
                if (ox == 0 || oz == 0) w.fill(x, door ? FLOOR + 5 : FLOOR + 1, FLOOR + 11, z, s(Blocks.BOOKSHELF));
                else if (ox == 6 && oz == 6) { w.fill(x, FLOOR + 8, FLOOR + 11, z, s(Blocks.CHAIN)); w.set(x, FLOOR + 7, z, s(Blocks.SHROOMLIGHT)); }
                else if (ox == 9 && oz >= 3 && oz <= 4) w.fill(x, FLOOR + 1, FLOOR + 1, z, s(Blocks.DARK_OAK_PLANKS));
            }
            default -> {   // 布袋裡：約 700 立方米的布面空間
                int ox = fm(x, 64) - 32, oz = fm(z, 64) - 32;
                int d = Math.max(Math.abs(ox), Math.abs(oz));
                if (d > 6) return;
                if (d == 6) { w.fill(x, FLOOR - 1, FLOOR + 6, z, ModBlocks.INSULATION.get().defaultBlockState()); w.fill(x, FLOOR, FLOOR + 6, z, s(Blocks.BROWN_WOOL)); return; }
                w.set(x, FLOOR, z, s(Blocks.BROWN_WOOL));
                w.set(x, FLOOR + 6, z, Math.abs(ox) == 2 && Math.abs(oz) == 2 ? s(Blocks.SHROOMLIGHT) : s(Blocks.BROWN_WOOL));
            }
        }
    }
}
