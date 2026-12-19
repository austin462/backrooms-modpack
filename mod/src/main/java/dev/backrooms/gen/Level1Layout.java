package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 1「適居地帶」：六層樓高的無限混凝土倉庫。
 * - 每 16 格一根 3x3 柱子貫穿所有樓層
 * - 約 22% 的 48x48 區塊是「中庭」：中間樓板全部挖空，形成 60 格高的垂直大空間（有欄杆、吊燈）
 * - 部分柱子旁有梯子通往上層
 * - 有補給箱、木桶堆、隔間牆、出口門
 */
public class Level1Layout implements Layout {
    static final int F = FLOOR, STORY = 10, STORIES = 6;
    static final int TOP = F + STORIES * STORY; // 屋頂樓板頂面

    final BlockState floorTop = Blocks.SMOOTH_STONE.defaultBlockState();
    final BlockState slab = Blocks.GRAY_CONCRETE.defaultBlockState();
    final BlockState pillar = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
    final BlockState hazard = Blocks.YELLOW_CONCRETE.defaultBlockState();
    final BlockState wall = Blocks.GRAY_CONCRETE.defaultBlockState();
    final BlockState rail = Blocks.IRON_BARS.defaultBlockState();
    final BlockState chain = Blocks.CHAIN.defaultBlockState();
    final BlockState barrel = Blocks.BARREL.defaultBlockState();
    final BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
    final BlockState light = ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState();
    final BlockState flicker = ModBlocks.FLICKERING_LIGHT.get().defaultBlockState();
    final BlockState noclip = ModBlocks.NOCLIP_BLOCK.get().defaultBlockState();
    static final String ID = "level_1";
    final BlockState sign = ModBlocks.EXIT_SIGN.get().defaultBlockState();

    boolean atrium(long seed, int x, int z) {
        int ax = fd(x, 48), az = fd(z, 48);
        if (ax == 0 && az == 0) return false;
        return u(seed, ax, az, 30) < 0.22;
    }

    @Override
    public void column(Writer w, int x, int z, long seed) {
        int cx = fd(x, 16), cz = fd(z, 16), ox = fm(x, 16), oz = fm(z, 16);
        boolean atr = atrium(seed, x, z);
        boolean isPillar = ox < 3 && oz < 3;
        boolean shaft = !atr && u(seed, cx, cz, 40) < 0.14;
        boolean ladderCol = shaft && ox == 3 && oz == 1;
        // 中庭邊緣：不是中庭，但隔壁是 → 每層放欄杆
        boolean atrEdge = !atr && (atrium(seed, x + 1, z) || atrium(seed, x - 1, z) || atrium(seed, x, z + 1) || atrium(seed, x, z - 1));

        for (int k = 0; k <= STORIES; k++) {
            int base = F + k * STORY;
            boolean hasSlab = k == 0 || k == STORIES || !atr || isPillar;
            if (ladderCol && k > 0 && k < STORIES) hasSlab = false;
            if (hasSlab) {
                w.set(x, base - 1, z, slab);
                w.set(x, base, z, k == STORIES ? slab : floorTop);
            }
            if (k == STORIES) break;

            int top = base + STORY - 2; // 這層最高的空氣格
            if (isPillar) {
                w.set(x, base + 1, z, hazard);
                w.fill(x, base + 2, top, z, pillar);
                // 中庭裡的柱子：每層四面都有壁燈
                boolean faceCenter = (ox == 1) != (oz == 1);
                if (atr && faceCenter) w.set(x, base + 6, z, light);
                if (!atr || k == 0) exitOrNoclip(w, x, z, ox, oz, cx, cz, k, base, seed);
                continue;
            }
            if (ladderCol) w.fill(x, base + 1, top + (k < STORIES - 1 ? 2 : 0), z, ladder);

            if (!atr) {
                // 天花板燈帶（下一層樓板的底部）
                boolean slot = ox == 8 && fm(z, 4) != 0;
                if (slot && !ladderCol) {
                    boolean dark = u(seed, fd(x, 32), fd(z, 32), 31 + k) < 0.3;
                    if (!dark) w.set(x, top + 1, z, u(seed, x, z, 32 + k) < 0.1 ? flicker : light);
                }
                if (atrEdge && k > 0) w.set(x, base + 1, z, rail);
                partitions(w, x, z, ox, oz, cx, cz, k, base, top, seed);
                props(w, x, z, ox, oz, cx, cz, k, base, seed);
            } else {
                // 中庭吊燈：從屋頂垂下，高度不一
                if (k == 0 && fm(x, 8) == 6 && fm(z, 8) == 6) {
                    int bottom = F + 6 + STORY * ri(seed, x, z, 33, 5);
                    w.fill(x, bottom + 1, TOP - 2, z, chain);
                    w.set(x, bottom, z, light);
                }
                if (k == 0) props(w, x, z, ox, oz, cx, cz, k, base, seed);
            }
        }
    }

    void partitions(Writer w, int x, int z, int ox, int oz, int cx, int cz, int k, int base, int top, long seed) {
        boolean wx = ox == 9 && oz >= 3 && u(seed, cx, cz, 34 + k * 3) < 0.2;
        boolean wz = oz == 9 && ox >= 3 && u(seed, cx, cz, 35 + k * 3) < 0.2;
        if (!wx && !wz) return;
        int o = wx ? oz : ox;
        boolean doorway = o >= 8 && o <= 10;
        w.fill(x, doorway ? base + 5 : base + 1, top, z, wall);
    }

    void props(Writer w, int x, int z, int ox, int oz, int cx, int cz, int k, int base, long seed) {
        // 補給箱
        if (ox == 12 && oz == 12 && u(seed, cx * 7L + k, cz, 50) < 0.09) {
            w.chest(x, base + 1, z, Direction.WEST, h(seed, x, z, 51 + k));
            return;
        }
        // 木桶堆
        if (ox >= 12 && ox <= 14 && oz >= 4 && oz <= 6 && u(seed, cx * 7L + k, cz, 52) < 0.18) {
            int hgt = 1 + ri(seed, x, z, 53 + k, 3);
            w.fill(x, base + 1, base + hgt, z, barrel);
        }
    }

    void exitOrNoclip(Writer w, int x, int z, int ox, int oz, int cx, int cz, int k, int base, long seed) {
        // 柱子南面中央：出口門
        BlockState door = ox == 1 && oz == 2 && u(seed, cx, cz, 60 + k) < 0.015 ? Exits.door(ID, h(seed, cx, cz, 61 + k)) : null;
        if (door != null) {
            w.fill(x, base + 1, base + 2, z, door);
            w.set(x, base + 3, z, sign);
        }
        // 柱子北面角落：切出裂縫
        if (ox == 2 && oz == 0 && Exits.noclip(ID) && u(seed, cx, cz, 70 + k) < 0.01) {
            w.fill(x, base + 1, base + 2, z, noclip);
        }
    }
}
