package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 151–162。 */
final class Hundreds5 {
    /** 巨大的都鐸娃娃屋：木骨架大廳、紅色長椅、假的蠟燭與壁爐。窗外只有白霧。 */
    static final class L151 extends Kit3 {
        static final int PX = 40, PZ = 96;
        final BlockState beam = v(Blocks.DARK_OAK_LOG), plaster = m("cream_wall"), floor = v(Blocks.STRIPPED_OAK_WOOD);
        L151() { super("level_151"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 20, F + 1, fd(z, PZ) * PZ + 30); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX), b = fm(z, PZ), cx = fd(x, PX), cz = fd(z, PZ), W = PX, wall = 22; int half = Math.min(a, W - a); w.fill(x, F - 6, F - 1, z, v(Blocks.OAK_PLANKS)); w.set(x, F, z, floor);
            int roof = wall + Math.min(half, 20) * 9 / 10; w.fill(x, F + roof, F + roof + 2, z, v(Blocks.DARK_OAK_PLANKS)); w.fill(x, F + roof + 3, F + 60, z, v(Blocks.OAK_PLANKS));
            if (a < 4) {                                                                                           // 兩座大廳之間的夾牆，裡面藏著密道
                boolean core = a == 1 || a == 2, door = Math.abs(b - 48) <= 2; w.fill(x, F + 1, F + roof, z, plaster); if (core) { w.fill(x, F + 1, F + 6, z, AIR); w.set(x, F, z, v(Blocks.DARK_OAK_PLANKS)); if (fm(b, 16) == 8) w.set(x, F + 5, z, glow(3)); if (a == 1 && b == 84 && u(seed, cx, cz, 2201) < 0.5) { w.set(x, F, z, v(Blocks.SCULK)); } } if (door) w.fill(x, F + 1, F + 8 - Math.max(0, Math.abs(b - 48) - 1), z, AIR); if (b == 74 && (a == 0 || a == 3)) { w.fill(x, F + 1, F + 2, z, m("bookcase_door")); }
                if (a == 0 || a == 3) { if (fm(b, 12) == 0) w.fill(x, F + 1, F + wall, z, beam); else if (fm(b, 6) == 0) w.fill(x, F + 10, F + wall, z, beam); w.set(x, F + 10, z, beam); if (fm(b, 12) >= 4 && fm(b, 12) <= 8 && !door) { w.fill(x, F + 12, F + 18, z, fm(b, 2) == 0 ? mod(ModBlocks.VOID_WHITE) : WHITE); } } return;
            }
            if (b == 0) { w.fill(x, F + 1, F + roof, z, plaster); if (fm(a, 9) == 2) w.fill(x, F + 1, F + roof, z, beam); if (Math.abs(a - 22) <= 3) w.fill(x, F + 1, F + 11 - Math.abs(a - 22), z, AIR); return; }
            int bay = fm(b, 12);
            if (bay == 0) { w.set(x, F + wall, z, beam); w.fill(x, F + roof - 2, F + roof - 1, z, beam); if (a == 12 || a == 32) { w.fill(x, F + 1, F + roof, z, beam); } if (a == 22) w.fill(x, F + wall, F + roof, z, beam); int d = Math.min(Math.abs(a - 12), Math.abs(a - 32)); if (d <= 5) w.set(x, F + wall - 6 + d, z, beam); if (a == 13 || a == 31) w.set(x, F + 7, z, m("fake_candle")); } else if (fm(b, 4) == 0) w.set(x, F + roof - 1, z, beam);
            if (half == 5 || a == 4 || a == PX - 1) { if (bay > 1 && bay < 11 && Math.abs(b - 48) > 3 && Math.abs(b - 74) > 1) { if (a == 4 || a == PX - 1) w.set(x, F + 1, z, seat("seat_red", a == 4 ? EAST : WEST)); } }
            if (Math.abs(a - 22) <= 3 && b >= 90 && b <= 94) { w.fill(x, F + 1, F + roof - 1, z, v(Blocks.BRICKS)); if (Math.abs(a - 22) <= 2) { w.fill(x, F + 1, F + 4, z, AIR); w.set(x, F + 1, z, m("paper_fire")); } }
            if (a == 22 && bay == 6) { hang(w, x, z, F + roof - 1, 14, m("fake_candle")); w.set(x, F + 7, z, glow(12)); } if (a == 36 && b == 60) { w.set(x, F + 1, z, m("mannequin_doll")); }
        }
    }

    /** 冰冷漆黑，箱子堆成看不見邊的山，只有一台終端機還亮著。 */
    static final class L152 extends Kit3 {
        static final int P = 96;
        L152() { super("level_152"); }
        static int pile(long seed, int x, int z) { int cx = fd(x, 3), cz = fd(z, 3); double d = Math.hypot(fm(x, P) - 48, fm(z, P) - 48); return d < 6 ? 0 : (int) (Math.pow(nn(seed, cx * 3, cz * 3, 26, 2211), 1.6) * 34 * Math.min(1, (d - 5) / 14)) / 3 * 3 + (u(seed, cx, cz, 2212) < 0.3 ? 3 : 0); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 48, F + 1, fd(z, P) * P + 50); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 48, b = fm(z, P) - 48, h = pile(seed, x, z), cx = fd(x, 3), cz = fd(z, 3); w.fill(x, F - 8, F, z, v(Blocks.BLACK_CONCRETE)); w.fill(x, F + 60, F + 62, z, v(Blocks.BLACK_CONCRETE));
            for (int y = 1; y <= h; y++) { int k = ri(seed, cx * 31L + (y - 1) / 3, cz, 2213, 5); boolean rim = fm(x, 3) != 1 && fm(z, 3) != 1; w.set(x, F + y, z, k == 0 ? m("cardboard") : k == 1 ? v(Blocks.BROWN_CONCRETE) : k == 2 ? v(Blocks.STRIPPED_SPRUCE_WOOD) : rim ? v(Blocks.SPRUCE_LOG) : v(Blocks.SPRUCE_PLANKS)); }
            if (a == 0 && b == 0) { w.set(x, F + 1, z, m("table_wood")); w.set(x, F + 2, z, m("terminal")); w.set(x, F + 3, z, glow(5)); } if (a == 0 && b == 1) w.set(x, F + 1, z, seat("seat_black", N));
            if (h >= 3 && fm(x, 3) == 1 && fm(z, 3) == 1 && u(seed, cx, cz, 2214) < 0.004) w.chest(x, F + h + 1, z, N, h(seed, cx, cz, 2215)); if (u(seed, x, z, 2216) < 0.0009) w.set(x, F + h + 1, z, m("symbol_" + ri(seed, x, z, 2217, 5)));
        }
    }

    /** 街角的書店，把 1950 年代的舊書、皮椅和留聲機留到現在。走出去，還是同一條街。 */
    static final class L153 extends Kit3 {
        static final int P = 80;
        final BlockState book = v(Blocks.BOOKSHELF), wood = v(Blocks.DARK_OAK_PLANKS);
        L153() { super("level_153"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 40, F + 1, fd(z, P) * P + 8); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P); w.fill(x, F - 6, F - 1, z, STONE);
            if (b < 16) { boolean walk = b < 4 || b > 11; w.set(x, F, z, walk ? v(Blocks.ANDESITE) : fm(x + b / 2 * 3, 2) == 0 ? COBBLE : v(Blocks.STONE)); if (b == 4 || b == 11) w.set(x, F, z, v(Blocks.SMOOTH_STONE)); if (b == 13 && fm(a, 20) == 0) { w.fill(x, F + 1, F + 7, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 8, z, LANTERN); } if (b >= 7 && b <= 9 && fm(a, 40) > 24 && fm(a, 40) < 32) { car(w, x, F + 1, z, b - 7, fm(a, 40) - 25, pick(seed, fd(x, 40), cz, 2221, Blocks.BLACK_CONCRETE, Blocks.GREEN_TERRACOTTA, Blocks.RED_TERRACOTTA), false, false, seed); } return; }
            if (a < 6) { w.set(x, F, z, COBBLE); return; }                                                         // 屋與屋之間的小巷
            int p = a - 43, q = b - 16; boolean shop = u(seed, cx, cz, 2222) < 0.55; int H = 46; if (!shop) {
                int hw = fm(a - 6, 18), row = fd(a - 6, 18), hh = 26 + ri(seed, cx * 5L + row, cz, 2223, 4) * 5, e = Math.min(Math.min(hw, 17 - hw), Math.min(q, 63 - q)); if (row > 3) return; w.set(x, F, z, wood); w.set(x, F + hh, z, v(Blocks.TERRACOTTA)); BlockState skin = pick(seed, cx * 5 + row, cz, 2224, Blocks.CALCITE, Blocks.YELLOW_TERRACOTTA, Blocks.LIGHT_GRAY_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.PINK_TERRACOTTA); if (e == 0) { w.fill(x, F + 1, F + hh, z, skin); boolean face = q == 0 || q == 63; if (face) for (int y = 0; y + 6 < hh; y += 8) { if (hw % 6 >= 2 && hw % 6 <= 4) { w.fill(x, F + y + 3, F + y + 6, z, v(Blocks.BLACK_STAINED_GLASS)); } if (hw % 6 >= 1 && hw % 6 <= 5 && q == 0) w.set(x, F + y + 1, z, QUARTZ); } } else for (int y = 8; y < hh; y += 8) w.set(x, F + y, z, wood); return;
            }
            int e = Math.min(36 - Math.abs(p), Math.min(q, 63 - q)); w.set(x, F, z, fm(a / 2 + b / 2, 2) == 0 ? wood : v(Blocks.SPRUCE_PLANKS)); w.set(x, F + H, z, WHITE);
            if (e <= 0) { w.fill(x, F + 1, F + H, z, v(Blocks.CALCITE)); if (q == 0) { int g = gothic(p, 9.5, 26), g2 = gothic(fm(p, 9) - 4, 2.5, 7); if (Math.abs(p) <= 9 && g > 0) { w.fill(x, F + 1, F + g, z, g < 14 ? QUARTZ : fm(p, 3) == 0 ? v(Blocks.QUARTZ_PILLAR) : GLASS); w.set(x, F + 13, z, v(Blocks.CHISELED_QUARTZ_BLOCK)); } if (Math.abs(p) <= 1) w.fill(x, F + 1, F + 4, z, AIR); if (Math.abs(p) > 10 && g2 > 0) { w.fill(x, F + 3, F + 3 + g2, z, PANE); w.fill(x, F + 20, F + 20 + g2, z, PANE); w.fill(x, F + 33, F + 33 + g2, z, PANE); } if (Math.abs(p) == 10) w.fill(x, F + 1, F + H + 6, z, v(Blocks.QUARTZ_PILLAR)); if (fm(p, 3) == 0) w.fill(x, F + H + 1, F + H + 3, z, v(Blocks.SANDSTONE_WALL)); } return; }
            // 中庭挑高四層，書牆一圈一圈往上，紅色的雙弧樓梯在正中央
            boolean ring = Math.abs(p) > 13 || q < 8 || q > 54; if (ring) for (int k = 1; k <= 3; k++) { w.set(x, F + k * 11, z, wood); if ((Math.abs(p) == 14 && q >= 8 && q <= 54) || (q == 7 || q == 55) && Math.abs(p) <= 14) w.set(x, F + k * 11 + 1, z, v(Blocks.DARK_OAK_FENCE)); }
            if (e == 1 && q > 1 || Math.abs(p) > 16 && Math.abs(p) < 34 && fm(q, 9) == 4 && q > 8 && q < 54) for (int k = 0; k < 4; k++) w.fill(x, F + k * 11 + 1, F + k * 11 + (e == 1 ? 10 : 6), z, fm(e == 1 ? p + q : p, 7) == 0 ? v(Blocks.DARK_OAK_LOG) : u(seed, x + k * 77L, z, 2225) < 0.08 ? v(Blocks.CHISELED_BOOKSHELF) : book);
            if (q >= 20 && q <= 41 && Math.abs(p) <= 10) { double cu = 2 + Math.pow((q - 20) / 21.0, 2) * 8; if (Math.abs(Math.abs(p) - cu) <= 1.6) { int y = (q - 20) / 2 + 1; w.set(x, F + y, z, v(Blocks.RED_WOOL)); w.fill(x, F + Math.max(1, y - 2), F + y - 1, z, v(Blocks.DARK_OAK_PLANKS)); } } if (q >= 41 && q <= 54 && Math.abs(p) <= 13) { w.set(x, F + 11, z, wood); if (q == 41 && Math.abs(p) < 8) w.set(x, F + 12, z, v(Blocks.DARK_OAK_FENCE)); }
            if (Math.abs(p) == 8 && fm(q, 14) == 5 && q < 20) w.set(x, F + 1, z, seat("seat_red", p > 0 ? WEST : EAST)); if (p == 0 && q == 14) w.set(x, F + 1, z, v(Blocks.JUKEBOX)); if (p == 3 && q == 50) { w.set(x, F + 12, z, m("table_wood")); w.set(x, F + 13, z, m("blanche_book")); }
            if (Math.abs(p) == 6 && fm(q, 12) == 6) { hang(w, x, z, F + H - 1, 26, LANTERN.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING, true)); w.set(x, F + 6, z, glow(11)); w.set(x, F + 28, z, glow(11)); } if (Math.abs(p) == 24 && fm(q, 9) == 0) for (int k = 0; k < 4; k++) w.set(x, F + k * 11 + 7, z, glow(9));
        }
    }

    /** 黑石迷宮，跟著顏色走。五種房間，五面掛旗，地上的光束會割開你。 */
    static final class L154 extends Kit3 {
        static final int M = 11, R = 99;
        final BlockState wall = v(Blocks.POLISHED_BLACKSTONE), dark = v(Blocks.BLACKSTONE);
        static final Block[] LIT = {Blocks.BLUE_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.RED_CONCRETE, Blocks.LIME_CONCRETE, Blocks.MAGENTA_CONCRETE};
        static final Block[] GLAS = {Blocks.BLUE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS, Blocks.RED_STAINED_GLASS, Blocks.LIME_STAINED_GLASS, Blocks.MAGENTA_STAINED_GLASS};
        L154() { super("level_154"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + 5, F + 1, fd(z, R) * R + 5); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, R), b = fm(z, R), cx = fd(x, R), cz = fd(z, R), k = ri(seed, cx, cz, 2231, 5); int H = 16; w.fill(x, F - 4, F, z, dark); w.fill(x, F + H, F + 34, z, dark); boolean room = a >= 33 && a <= 77 && b >= 33 && b <= 77;
            if (!room) { int p = fm(x, M), q = fm(z, M), X = fd(x, M), Z = fd(z, M); boolean solid = p == 0 && q == 0 || p == 0 && u(seed, X, Z, 2232) < 0.5 || q == 0 && u(seed, X, Z, 2233) < 0.5; if ((a == 32 || a == 78 || b == 32 || b == 78) && a >= 32 && a <= 78 && b >= 32 && b <= 78) solid = true; if (solid) { w.fill(x, F + 1, F + H, z, wall); if (fm(a + b, 11) == 5) w.fill(x, F + 4, F + 5, z, v(LIT[k])); if ((a == 32 && Math.abs(b - 55) < 3 || b == 32 && Math.abs(a - 55) < 3)) { w.fill(x, F + 1, F + 7, z, AIR); w.set(x, F + 8, z, m("symbol_" + k)); } return; } if (p == 5 && q == 5) { w.set(x, F + H, z, v(LIT[k])); w.set(x, F + 6, z, glow(12)); } return; }
            int p = a - 55, q = b - 55; H = 30; w.fill(x, F + 16, F + 29, z, AIR); w.set(x, F, z, Math.max(Math.abs(p), Math.abs(q)) % 5 == 0 ? v(LIT[k]) : dark); if (Math.abs(p) == 22 && Math.abs(q) == 22) w.fill(x, F + 1, F + 29, z, v(LIT[k]));
            // 光束：每一種房間的走法都不同
            boolean beam = switch (k) { case 0 -> fm(q, 7) == 0 && p != 0 && (p > 0) == (fm(fd(q, 7), 2) == 0) ; case 1 -> { double d = Math.hypot(p, q); yield d % 6 < 1 && d > 5 && Math.atan2(q, p) * 3 % 2 < 1.4; } case 2 -> fm(p + q, 9) == 0 && fm(q, 11) > 2; case 3 -> (fm(p, 9) == 0 || fm(q, 9) == 0) && u(seed, x, z, 2234) < 0.72; default -> (Math.abs(p) == Math.abs(q) || fm(p - 2 * q, 13) == 0) && Math.abs(p) + Math.abs(q) > 8 && fm(p, 5) != 0; };
            if (beam && Math.max(Math.abs(p), Math.abs(q)) < 21) { w.set(x, F + 2, z, v(GLAS[k])); w.set(x, F + 1, z, m("laser")); } if (fm(p, 11) == 0 && fm(q, 11) == 0) { w.set(x, F + 29, z, v(LIT[k])); w.set(x, F + 8, z, glow(12)); }
            if (p == 0 && q == 0) { w.fill(x, F + 1, F + 4, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 5, z, m("symbol_" + k)); } if (Math.abs(p) + Math.abs(q) == 1) { w.set(x, F + 1, z, half(Blocks.POLISHED_BLACKSTONE_SLAB, false)); w.set(x, F + 2, z, m("hung_flag")); }
        }
    }

    /** 望不到頂的白石英拱頂。遠處有一個紅點，大概是人。 */
    static final class L155 extends Kit3 {
        static final int PX = 120, PZ = 160;
        final BlockState q = QUARTZ, floor = v(Blocks.SMOOTH_QUARTZ);
        L155() { super("level_155"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 60, F + 1, fd(z, PZ) * PZ + 60); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX) - 60, b = fm(z, PZ), cx = fd(x, PX), cz = fd(z, PZ); int hw = 44 + (int) (8 * Math.sin(b / 160.0 * 6.283)); int aa = Math.abs(a); w.fill(x, 2, F - 1, z, q); w.set(x, F, z, floor);
            double t = aa / (double) hw; int top = t >= 1 ? 0 : (int) (30 + 170 * Math.pow(1 - Math.pow(t, 1.7), 0.8)); w.fill(x, F + Math.max(top, 1), F + 214, z, q); if (t >= 1) {
                boolean pass = Math.abs(b - 80) <= 9; if (pass) { int r = round(b - 80, 9.5, 22); w.fill(x, F + 1, F + Math.max(1, r), z, AIR); if (b == 80 && fm(x, 9) == 0) w.set(x, F + 7, z, glow(13)); if (Math.abs(b - 80) == 9 && fm(x, 6) == 0) w.fill(x, F + 1, F + 12, z, q); } if (Math.abs(b - 20) <= 2 && aa < 58) { w.fill(x, F + 1, F + 5, z, AIR); if (aa == 57 && b == 20) w.fill(x, F + 1, F + 3, z, m("fire_salt_wall")); if (fm(x, 5) == 0 && b == 20) w.set(x, F + 4, z, glow(11)); } return; }
            if (fm(b, 10) == 0 && top > 4) w.fill(x, F + top - 4, F + top, z, v(Blocks.QUARTZ_PILLAR)); else if (fm(b + aa, 10) < 1) w.set(x, F + top - 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); else if (top > 120) { w.set(x, F + top, z, mod(ModBlocks.VOID_WHITE)); }
            if (aa < 2) { int y = (int) (80 + 14 * Math.sin(b / 26.0)); if (aa == Math.abs((int) (2 * Math.sin(b / 9.0)))) w.set(x, F + y, z, v(Blocks.BLACK_CONCRETE)); }
            double ramp = Math.abs(aa - hw + 9); if (ramp < 4) { int y = (int) ((b < 80 ? b : 160 - b) * 0.42); w.set(x, F + Math.max(0, y), z, floor); if (y > 2 && ramp > 3) w.set(x, F + y + 1, z, v(Blocks.QUARTZ_SLAB)); }
            if (fm(a, 16) == 0 && fm(b, 16) == 8) for (int y = 9; y < top - 3; y += 26) w.set(x, F + y, z, glow(14)); if (Math.hypot(a + 20, b - 110) < 6 - fm(z, 3) && Math.hypot(a + 20, b - 110) > 1) w.fill(x, F + 1, F + 1 + (int) (5 - Math.hypot(a + 20, b - 110)) / 2, z, SNOW); if (a == 14 && b == 140) { w.fill(x, F + 1, F + 2, z, v(Blocks.RED_CONCRETE)); }
        }
    }

    /** 謝幕後的學校劇院。你可以待在後台任何地方，就是不能走上舞台。 */
    static final class L156 extends Kit3 {
        static final int P = 112;
        final BlockState wall = m("painted_cmu"), black = v(Blocks.BLACK_CONCRETE), curtain = v(Blocks.RED_WOOL);
        L156() { super("level_156"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 56, F + 1, fd(z, P) * P + 88); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P); w.fill(x, F - 6, F, z, STONE); w.fill(x, F + 12, F + 50, z, STONE); w.set(x, F, z, mod(ModBlocks.LINOLEUM));
            if (b < 72) {                                                                                          // 舞台與側台：吊桿、布幕、斜坡一樣的觀眾席
                int p = a - 56, H = 42; if (a == 0) { w.fill(x, F + 1, F + H, z, v(Blocks.BRICKS)); return; } w.fill(x, F + 1, F + H, z, AIR); w.set(x, F + H, z, black);
                if (b > 40) { boolean stage = Math.abs(p) < 30; w.set(x, F, z, v(Blocks.DARK_OAK_PLANKS)); if (stage) { w.fill(x, F, F + 2, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, F + 2, z, m("stage_floor")); } if (Math.abs(p) == 30) w.set(x, F + 1, z, half(Blocks.DARK_OAK_SLAB, false)); if (stage && (b == 48 || b == 56 || b == 64) && Math.abs(p) > 17) w.fill(x, F + 4, F + 34, z, v(Blocks.BLACK_WOOL)); if (b == 71) { w.fill(x, F + 1, F + H, z, v(Blocks.BRICKS)); if (Math.abs(p) > 40 && Math.abs(p) < 44) w.fill(x, F + 1, F + 4, z, AIR); } if (fm(b, 6) == 3 && stage) w.set(x, F + 34, z, IRON); if (Math.abs(p) == 36 && fm(b, 3) == 0) w.fill(x, F + 1, F + H, z, CHAIN); if (Math.abs(p) > 40 && fm(p, 7) < 3 && fm(b, 9) < 2 && b < 68) w.fill(x, F + 1, F + 3 + ri(seed, fd(x, 7), fd(z, 9), 2241, 3), z, m("cardboard")); if (p == 0 && b == 56) { w.set(x, F + H - 1, z, LAMP); w.set(x, F + 7, z, glow(9)); } if (Math.abs(p) == 45 && b == 58) w.set(x, F + 5, z, glow(5)); return; }
                if (b == 40) { w.fill(x, F + 24, F + H, z, v(Blocks.BRICKS)); if (Math.abs(p) >= 30) w.fill(x, F + 1, F + H, z, v(Blocks.BRICKS)); else { if (Math.abs(p) > 24 - (int) (u(seed, x, 0, 2242) * 2)) w.fill(x, F + 1, F + 24, z, curtain); w.fill(x, F + 20, F + 24, z, curtain); } return; }
                int up = Math.max(0, (34 - b) / 3); w.fill(x, F, F + up, z, v(Blocks.GRAY_CONCRETE)); if (b < 34 && Math.abs(p) > 2 && Math.abs(p) < 40 && fm(34 - b, 3) == 1) w.set(x, F + up + 1, z, seat("seat_red", S)); if (b == 0) w.fill(x, F + 1, F + H, z, v(Blocks.BRICKS)); return;
            }
            int q = b - 72; boolean corr = q >= 14 && q <= 19; if (corr) { if (fm(a, 14) == 7 && q == 16) { w.set(x, F + 11, z, u(seed, fd(x, 14), fd(z, P), 2243) < 0.7 ? mod(ModBlocks.FLUORESCENT_LIGHT) : DEAD); w.set(x, F + 5, z, glow(9)); } return; }
            boolean cross = q == 13 || q == 20 || q == 39, div = fm(a, 28) == 0; if (cross || div || q == 0) { w.fill(x, F + 1, F + 12, z, wall); if ((q == 13 || q == 20) && fm(a, 28) == 14) putDoorish(w, x, F + 1, z); if (fm(a, 28) != 0 && q == 0 && (fm(a, 112) == 14 || fm(a, 112) == 98)) w.fill(x, F + 1, F + 4, z, AIR); if (q == 20 && fm(a, 112) == 10) { exit(w, x, F + 1, z, "stairwell"); } if (q == 13 && fm(a, 7) == 3) w.fill(x, F + 4, F + 6, z, m("poster_play")); return; }
            int k = fd(a, 28) + (q > 20 ? 4 : 0), i = fm(a, 28), j = q > 20 ? q - 20 : q; if (i == 14 && fm(j, 6) == 3) { w.set(x, F + 11, z, mod(ModBlocks.DIM_BULB)); w.set(x, F + 5, z, glow(8)); }
            if (k == 0 || k == 3 || k == 5) { if (j == (q > 20 ? 18 : 1) && i > 2 && i < 26 && !(q < 13 && i >= 12 && i <= 16)) { w.set(x, F + 1, z, m("table_white")); w.fill(x, F + 2, F + 4, z, GLASS); w.set(x, F + 5, z, fm(i, 3) == 0 ? v(Blocks.OCHRE_FROGLIGHT) : v(Blocks.SMOOTH_QUARTZ)); } if (j == (q > 20 ? 16 : 3) && fm(i, 4) == 2) w.set(x, F + 1, z, seat("seat_black", q > 20 ? S : N)); }                              // 更衣室：一整排鏡子
            else if (k == 6) { if (j > 3 && j < 17 && fm(j, 4) == 0 && i > 3 && i < 24) { w.fill(x, F + 1, F + 2, z, pick(seed, x, z, 2244, Blocks.RED_WOOL, Blocks.PURPLE_WOOL, Blocks.WHITE_WOOL, Blocks.BLUE_WOOL, Blocks.GREEN_WOOL)); w.set(x, F + 3, z, IRON); } } else if (k == 2 && i == 8 && j == 6) w.set(x, F + 1, z, m("table_wood")); else if (u(seed, x, z, 2245) < 0.01) w.set(x, F + 1, z, m("cardboard"));
        }
        void putDoorish(Writer w, int x, int y, int z) { w.fill(x, y, y + 2, z, AIR); }
    }

    /** 沒有盡頭的棋盤。城堡棋子像塔一樣立在夜裡。三角在等你坐下來。 */
    static final class L157 extends Kit3 {
        static final int P = 180;
        L157() { super("level_157"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 90, F + 1, fd(z, P) * P + 112); }

        /** 棋子的旋成面半徑：y 是 0–1 的高度比例。 */
        static double prof(double t, int kind) { double r = t < 0.06 ? 1 : t < 0.1 ? 0.92 : t < 0.14 ? 1 : t < 0.2 ? 0.7 : t < 0.6 ? 0.5 - (t - 0.2) * 0.35 : 0.36; if (kind == 0) return t > 0.78 ? 0.68 : t > 0.72 ? 0.55 : Math.max(r, 0.46); if (t > 0.6 && t < 0.66) return 0.66; if (kind == 1) return t > 0.68 ? 0.52 * Math.sqrt(Math.max(0, 1 - Math.pow((t - 0.84) / 0.16, 2))) : r; if (kind == 2) return t > 0.68 && t < 0.92 ? 0.34 + (t - 0.68) * 1.3 : t >= 0.92 ? 0.3 * (1 - (t - 0.92) * 11) : r; return t > 0.7 ? 0.5 * Math.sqrt(Math.max(0, 1 - Math.pow((t - 0.82) / 0.15, 2))) : r; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 90, b = fm(z, P) - 90, cx = fd(x, P), cz = fd(z, P); boolean dom = u(seed, cx, cz, 2251) < 0.5; w.fill(x, 0, F - 1, z, v(Blocks.DEEPSLATE)); w.set(x, F, z, fm(x + z, 2) == 0 ? v(Blocks.SMOOTH_QUARTZ) : v(Blocks.POLISHED_BLACKSTONE));
            if (Math.abs(a) <= 14 && Math.abs(b) <= 14) { boolean rim = Math.max(Math.abs(a), Math.abs(b)) > 12; w.set(x, F, z, rim ? v(Blocks.GOLD_BLOCK) : fm(fd(a + 12, 3) + fd(b + 12, 3), 2) == 0 ? v(Blocks.SMOOTH_QUARTZ) : v(Blocks.BLACK_CONCRETE)); if (Math.abs(a) <= 1 && Math.abs(b) <= 1) { w.set(x, F + 1, z, a == 0 && b == 0 ? m("table_chess") : AIR); } if (a == 0 && Math.abs(b) == 2) w.set(x, F + 1, z, seat("seat_wood", b > 0 ? N : S)); if (rim && Math.abs(a) == Math.abs(b) && Math.abs(a) == 14) { w.fill(x, F + 1, F + 9, z, v(Blocks.QUARTZ_PILLAR)); w.set(x, F + 10, z, SOUL); w.set(x, F + 5, z, glow(8)); } return; }
            int px = fm(a + 90, 36) - 18, pz = fm(b + 90, 60) - 30, ix = fd(x, 36), iz = fd(z, 60); double q = u(seed, ix, iz, 2252); if (q < 0.55) { int kind = q < 0.27 ? 0 : 1 + ri(seed, ix, iz, 2253, 3), hh = kind == 0 ? 44 + ri(seed, ix, iz, 2254, 40) : 26 + ri(seed, ix, iz, 2254, 24); double rad = kind == 0 ? 9 : 8, d = Math.hypot(px, pz) / rad; BlockState c = u(seed, ix, iz, 2255) < 0.5 ? v(Blocks.SMOOTH_QUARTZ) : v(Blocks.POLISHED_BLACKSTONE); if (d <= 1) { for (int y = 0; y < hh; y++) if (d <= prof(y / (double) hh, kind)) w.set(x, F + 1 + y, z, c); if (kind == 0 && d < 0.68 && d > 0.48 && fm((int) Math.floor((Math.atan2(pz, px) + Math.PI) * 8 / 6.2832), 2) == 0) w.fill(x, F + 1 + hh, F + 3 + hh, z, c); if (kind == 0 && d < 0.45) w.fill(x, F + 1, F + hh - 2, z, d < 0.36 ? AIR : c); if (kind == 0 && Math.abs(px) <= 1 && pz > 0) w.fill(x, F + 1, F + 4, z, AIR); if (kind == 0 && px == 0 && pz == -3) w.fill(x, F + 1, F + hh, z, ladder(S)); if (kind == 3 && d < 0.13) { w.fill(x, F + hh, F + hh + 5, z, c); } } }
            if (dom && fm(x, 24) == 0 && fm(z, 24) == 0) { w.set(x, F + 6, z, glow(6)); }
        }
    }

    /** 雙魚站與白羊站，還有「Onslaught!」的招募海報。 */
    static final class L158 extends Kit3 {
        static final int PX = 160, PZ = 88;
        L158() { super("level_158"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, PX) * PX + 80, F + 1, fd(z, PZ) * PZ + 24); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, PX), b = fm(z, PZ), H = 18; boolean aries = fm(fd(z, PZ), 2) == 0; BlockState tile = v(aries ? Blocks.RED_GLAZED_TERRACOTTA : Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA), wall = m("station_wall"); w.fill(x, F - 10, F + 40, z, STONE);
            boolean st = a > 14 && a < 146;
            if (b < 20 || b >= 28 && b < 48) {                                                                     // 兩條軌道：隧道往黑裡去
                int c = b < 20 ? b - 10 : b - 38; boolean tube = Math.abs(c) <= 6; if (b < 4 || c > 9 && b < 20 && !st) return; if (!tube && !st) return; int t = st ? H : round(c, 6.6, 7); w.fill(x, F - 3, F + t, z, AIR); w.set(x, F - 4, z, GRAVEL); if (Math.abs(c) == 2) w.set(x, F - 3, z, v(Blocks.IRON_TRAPDOOR)); else if (fm(x, 3) == 0 && Math.abs(c) < 4) w.set(x, F - 3, z, half(Blocks.DARK_OAK_SLAB, false)); if (!st) { if (c == 6 && fm(x, 20) == 0) w.set(x, F + 3, z, mod(ModBlocks.DIM_BULB)); if (a == 0 && Math.abs(c) <= 3 && b >= 28) { w.fill(x, F - 3, F + 3, z, v(Blocks.SCULK)); } } else if (Math.abs(c) >= 8 || b == 4 || b == 47) { w.fill(x, F - 4, F, z, WHITE); if (b == 4 || b == 47) w.fill(x, F - 4, F + H, z, fm(x, 12) > 2 && fm(x, 12) < 7 ? WHITE : tile); if (b == 4 && fm(x, 24) > 14 && fm(x, 24) < 18) w.fill(x, F + 2, F + 6, z, m("onslaught_poster")); if (b != 4 && b != 47) w.set(x, F, z, v(Blocks.YELLOW_CONCRETE)); } if (st) { w.set(x, F + H, z, fm(x, 8) == 0 ? LAMP : WHITE); if (fm(x, 8) == 0 && c == 0) w.set(x, F + 7, z, glow(12)); if (a > 30 && a < 120 && b >= 28 && Math.abs(c) <= 4 && u(seed, fd(x, PX), fd(z, PZ), 2261) < 0.5) { boolean e = Math.abs(c) == 4; w.set(x, F - 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); w.set(x, F + 5, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (e) w.fill(x, F, F + 4, z, fm(a, 10) < 3 ? AIR : fm(a, 10) < 9 ? GLASS : v(aries ? Blocks.RED_CONCRETE : Blocks.BLUE_CONCRETE)); } } return;
            }
            if (b < 28) { if (!st) return; w.fill(x, F + 1, F + H, z, AIR); w.set(x, F + H, z, WHITE); w.set(x, F, z, fm(a + b, 2) == 0 ? v(Blocks.LIGHT_GRAY_CONCRETE) : m("station_tile")); if ((a == 15 || a == 145)) w.fill(x, F + 1, F + H, z, wall); if ((b == 24 || b == 23) && fm(a, 16) < 2) w.fill(x, F + 1, F + H, z, tile); if (b == 24 && fm(a, 16) == 8) { w.set(x, F + H, z, LAMP); w.set(x, F + 6, z, glow(13)); } if (b == 24 && fm(a, 32) == 5) w.fill(x, F + 1, F + 3, z, m("vending_machine_old")); if (b == 25 && fm(a, 32) == 11) w.set(x, F + 1, z, seat("seat_blue", S)); if (b == 23 && a == 77) { w.fill(x, F + 1, F + 2, z, m("sound_kiosk")); } return; }
            // 閘口大廳：廁所的鏡子、往上的樓梯
            if (b >= 48 && b < 86) { w.set(x, F, z, m("station_tile")); if (!st) return; int c = b - 48; boolean e = c == 0 || c == 37 || a == 15 || a == 145; w.fill(x, F + 1, F + 11, z, AIR); w.set(x, F + 12, z, WHITE); if (e) { w.fill(x, F + 1, F + 12, z, fm(a + b, 12) == 0 ? tile : WHITE); if (c == 0 && fm(a, 26) > 4 && fm(a, 26) < 20) w.fill(x, F + 1, F + 8, z, AIR); if (c == 37 && a == 80) exit(w, x, F + 1, z, "stairwell"); return; } if (c == 12 && fm(a, 5) < 2 && a > 50 && a < 110) w.set(x, F + 1, z, v(Blocks.IRON_BLOCK)); if (a < 44 && a > 20 && c > 16) { boolean pe = a == 43 || a == 21 || c == 17; if (pe) w.fill(x, F + 1, F + 12, z, WHITE); if (a == 43 && Math.abs(c - 27) < 2) w.fill(x, F + 1, F + 4, z, AIR); if (a == 21 && c > 20 && c < 34) { w.fill(x, F + 3, F + 5, z, m("washroom_mirror")); } if (a == 22 && fm(c, 3) == 0) w.set(x, F + 1, z, v(Blocks.CAULDRON)); if (c > 32 && fm(a, 4) == 0) w.fill(x, F + 1, F + 5, z, v(Blocks.LIGHT_BLUE_TERRACOTTA)); } if (fm(a, 14) == 7 && fm(c, 12) == 6) { w.set(x, F + 12, z, LAMP); w.set(x, F + 6, z, glow(12)); } }
        }
    }

    /** 八〇年代末的美國小鎮，夜裡的暴風雪，橘色的鈉燈。 */
    static final class L159 extends Kit3 {
        static final int P = 128;
        final House home = new House(18, 14, 2, 5, v(Blocks.WHITE_TERRACOTTA), OAK, v(Blocks.DARK_PRISMARINE), PANE, mod(ModBlocks.DIM_BULB), "living", "kitchen", "bed", "bath", "bed", "study");
        L159() { super("level_159"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 6, F + 1, fd(z, P) * P + 40); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), k = ri(seed, cx, cz, 2271, 5); w.set(x, 0, z, BEDROCK); w.fill(x, F - 6, F - 1, z, DIRT); boolean ra = a < 14, rb = b < 14; w.set(x, F, z, SNOW);
            if (ra || rb) { int c = ra && !rb ? a : rb && !ra ? b : 7, al = ra ? b : a; w.set(x, F, z, c >= 2 && c <= 11 ? nn(seed, x, z, 7, 2272) > 0.5 ? mod(ModBlocks.ASPHALT) : v(Blocks.SNOW_BLOCK) : mod(ModBlocks.SIDEWALK)); w.set(x, F + 1, z, c == 4 || c == 9 ? AIR : Blocks.SNOW.defaultBlockState()); if (c == 1 && fm(al, 26) == 6 && !(ra && rb)) { w.fill(x, F + 1, F + 11, z, v(Blocks.SPRUCE_FENCE)); w.set(x, F + 12, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, F + 6, z, glow(11)); } if (c == 7 && !(ra && rb) && al == 70) { w.set(x, F, z, m("manhole")); w.set(x, F + 1, z, AIR); } if (!ra && rb && c >= 3 && c <= 5 && fm(a, 50) > 20 && fm(a, 50) < 28) car(w, x, F + 1, z, c - 3, fm(a, 50) - 21, pick(seed, fd(x, 50), cz, 2273, Blocks.BLUE_TERRACOTTA, Blocks.BROWN_TERRACOTTA, Blocks.RED_TERRACOTTA), false, false, seed); return; }
            int p = a - 14, q = b - 14, W = 114;
            if (k == 0) {                                                                                          // 加油站：白得發亮的棚子
                if (p > 20 && p < 74 && q > 14 && q < 44) { w.set(x, F + 13, z, WHITE); w.set(x, F + 14, z, WHITE); boolean e = p == 21 || p == 73 || q == 15 || q == 43; if (e) { w.set(x, F + 13, z, v(Blocks.RED_CONCRETE)); } w.set(x, F, z, mod(ModBlocks.CONCRETE_FLOOR)); if (fm(p, 10) == 5 && fm(q, 10) == 5) { w.set(x, F + 13, z, LAMP); w.set(x, F + 6, z, glow(13)); } if ((p == 32 || p == 62) && (q == 22 || q == 36)) w.fill(x, F + 1, F + 12, z, WHITE); if ((p == 40 || p == 52) && (q == 24 || q == 34)) w.fill(x, F + 1, F + 2, z, m("gas_pump")); return; }
                shop(w, x, z, p - 26, q - 56, 44, 24, v(Blocks.WHITE_CONCRETE), v(Blocks.RED_CONCRETE), null, seed, cx, cz); snowy(w, x, z, seed); return;
            }
            if (k == 1) { if (p > 6 && p < 106 && q > 14 && q < 100) { mall(w, x, z, p - 6, q - 14, seed); return; } snowy(w, x, z, seed); return; }
            if (k == 2) { shop(w, x, z, p - 8, q - 6, 30, 26, v(Blocks.PINK_CONCRETE), WHITE, "white", seed, cx, cz); shop(w, x, z, p - 46, q - 6, 44, 34, v(Blocks.BLACK_CONCRETE), v(Blocks.MAGENTA_CONCRETE), "glass", seed, cx, cz); snowy(w, x, z, seed); return; }             // 甜品店 → 11；Roller Rockin' Pizza! → 40
            int hx = fm(p, 38), hz = fm(q, 57), hi = fd(p, 38), hj = fd(q, 57); if (hi < 3 && hj < 2) { if (house(w, x, z, hx - 9, hz - 14, F, home, null, h(seed, cx * 9L + hi, cz * 5L + hj, 2274))) return; if (hx > 5 && hx < 32 && hz > 10 && hz < 32) return; }
            snowy(w, x, z, seed); if (Outdoor2.tree(w, x, z, F, 19, 12, 0.4, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 2275, (s, t) -> fm(s, P) > 18 && fm(t, P) > 18 && fm(fm(t, P) - 14, 57) > 38 ? F : -40)) return;
        }
        void snowy(Writer w, int x, int z, long seed) { double q = nn(seed, x, z, 14, 2276); w.set(x, F + 1, z, q > 0.62 ? SNOW : Blocks.SNOW.defaultBlockState()); if (q > 0.62) w.set(x, F + 2, z, Blocks.SNOW.defaultBlockState()); }
        void shop(Writer w, int x, int z, int p, int q, int W, int D, BlockState wall, BlockState trim, String style, long seed, int cx, int cz) {
            if (p < 0 || q < 0 || p > W || q > D) return; int H = 11; boolean e = p == 0 || q == 0 || p == W || q == D; w.set(x, F, z, fm(p + q, 2) == 0 ? WHITE : v(Blocks.LIGHT_GRAY_CONCRETE)); w.set(x, F + H, z, WHITE); w.set(x, F + H + 1, z, SNOW); if (e) { w.fill(x, F + 1, F + H, z, wall); if (q == 0 && fm(p, 8) > 0) w.fill(x, F + 2, F + 6, z, GLASS); if (q == 0) { w.fill(x, F + 8, F + H + 3, z, trim); if (Math.abs(p - W / 2) < 9) w.fill(x, F + 9, F + 11, z, m("shop_sign")); } if (q == 0 && p == W / 2) { if (style != null) exit(w, x, F + 1, z, style); else w.fill(x, F + 1, F + 4, z, AIR); } return; } if (fm(p, 6) == 3 && fm(q, 6) == 3) { w.set(x, F + H, z, LAMP); w.set(x, F + 6, z, glow(11)); } if (fm(p, 7) == 4 && q > 4 && q < D - 3) w.fill(x, F + 1, F + 3, z, v(Blocks.BARREL));
        }
        void mall(Writer w, int x, int z, int p, int q, long seed) {
            int H = 26; boolean e = p == 1 || p == 99 || q == 1 || q == 85; w.set(x, F, z, fm(p, 8) == 0 || fm(q, 8) == 0 ? v(Blocks.BROWN_TERRACOTTA) : v(Blocks.WHITE_TERRACOTTA)); w.set(x, F + H, z, fm(p, 20) > 6 && fm(p, 20) < 14 && Math.abs(q - 43) < 9 ? GLASS : v(Blocks.LIGHT_GRAY_CONCRETE)); if (e) { w.fill(x, F + 1, F + H, z, v(Blocks.BROWN_CONCRETE)); if (Math.abs(p - 50) < 4) w.fill(x, F + 1, F + 7, z, AIR); return; }
            boolean aisle = Math.abs(q - 43) < 12 || Math.abs(p - 50) < 9; if (!aisle) { w.set(x, F + 12, z, WHITE); w.set(x, F + H - 1, z, WHITE); } int d = Math.min(Math.abs(Math.abs(q - 43) - 12), Math.abs(Math.abs(p - 50) - 9)); if (!aisle && (fm(p, 14) == 0 || q == 31 || q == 55 || Math.abs(p - 50) == 9)) { boolean front = q == 31 || q == 55 || Math.abs(p - 50) == 9; w.fill(x, F + 1, F + H, z, WHITE); if (front && fm(p, 14) > 2 && fm(p, 14) < 12) { w.fill(x, F + 1, F + 8, z, u(seed, fd(x, 14), fd(z, 20), 2277) < 0.6 ? m("mall_shutter") : AIR); w.set(x, F + 10, z, m("shop_sign")); w.fill(x, F + 14, F + 20, z, GLASS); } } if (Math.hypot(p - 50, q - 43) < 6) { w.set(x, F, z, v(Blocks.CYAN_TERRACOTTA)); if (Math.hypot(p - 50, q - 43) > 5) w.set(x, F + 1, z, v(Blocks.CALCITE)); } if (fm(p, 16) == 8 && fm(q, 14) == 1) { w.set(x, F + 6, z, glow(6)); } if (aisle && fm(p, 11) == 3 && fm(q, 13) == 4) w.fill(x, F + 1, F + 2, z, leaf(Blocks.FLOWERING_AZALEA_LEAVES));
        }
    }

    /** 黑白的房子，樹下斷掉的鞦韆，暗紅色的天空。什麼都不會發生。 */
    static final class L160 extends Kit3 {
        static final int P = 260;
        final House home = new House(22, 16, 2, 6, WHITE, v(Blocks.LIGHT_GRAY_CONCRETE), v(Blocks.BLACK_CONCRETE), PANE, mod(ModBlocks.DIM_BULB), "living", "empty", "study", "bed", "empty", "empty");
        L160() { super("level_160"); }
        static int ground(long seed, int x, int z) { double d = Math.min(1, Math.max(0, (Math.hypot(fm(x, P) - 130, fm(z, P) - 130) - 36) / 60)); return F + 8 + (int) (nn(seed, x, z, 80, 2281) * 16 * d); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 130, sz = fd(z, P) * P + 200; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 130, b = fm(z, P) - 130; terr(w, x, z, g, nn(seed, x, z, 12, 2282) > 0.5 ? v(Blocks.GRAY_CONCRETE_POWDER) : v(Blocks.LIGHT_GRAY_CONCRETE_POWDER), STONE); if (house(w, x, z, a + 11, b + 8, F + 8, home, null, seed)) return; if (Math.abs(a) < 14 && Math.abs(b) < 11) return;
            if (Math.abs(a) <= 1 && b > 0 && b < 80) { w.set(x, g, z, fm(b, 4) == 0 ? STONE : v(Blocks.SMOOTH_STONE)); return; }
            int tx = a - 40, tz = b - 24; if (Math.hypot(tx, tz) < 3.2) { w.fill(x, g, F + 8 + 24, z, v(Blocks.DARK_OAK_LOG)); return; } if (Math.abs(tz) <= 1 && tx < 0 && tx > -15) w.set(x, F + 8 + 20 + Math.abs(tx) / 6, z, v(Blocks.DARK_OAK_WOOD)); if (Math.hypot(tx, tz) < 19 && n(seed, x, z, 5, 2283) > 0.52) { w.set(x, F + 34 + (int) (n(seed, x, z, 7, 2284) * 8), z, v(Blocks.DARK_OAK_WOOD)); } if (tz == 0 && tx == -10) w.fill(x, F + 11, F + 29, z, CHAIN); if (tz == 0 && tx == -7) w.fill(x, F + 22, F + 29, z, CHAIN); if (tz == 0 && tx <= -8 && tx >= -10) w.set(x, F + 10 - (tx + 10) / 2, z, half(Blocks.DARK_OAK_SLAB, false));             // 斷了一邊的鞦韆
            if (b < -50 && b > -80 && Math.abs(a) < 100) { boolean lane = b < -61 && b > -69; if (lane) { w.set(x, g, z, COBBLE); return; } int hx = fm(a, 14); int hh = 13; if (b >= -61 && b < -52 || b <= -69 && b > -78) { boolean e = hx == 0 || b == -61 || b == -53 || b == -69 || b == -77; if (e) w.fill(x, g + 1, F + 12 + hh, z, v(Blocks.STONE_BRICKS)); w.set(x, F + 12 + hh, z, v(Blocks.DEEPSLATE_TILES)); if (hx == 7 && (b == -61 || b == -69)) w.fill(x, g + 1, g + 3, z, v(Blocks.BLACK_CONCRETE)); if (hx > 9 && hx < 12 && (b == -61 || b == -69)) w.fill(x, g + 3, g + 5, z, v(Blocks.BLACK_STAINED_GLASS)); } return; }
            if (Outdoor2.tree(w, x, z, g, 38, 13, 0.4, Blocks.DARK_OAK_LOG, AIR, seed, 2285, (p, q) -> Math.hypot(fm(p, P) - 130, fm(q, P) - 130) > 60 ? ground(seed, p, q) : -40)) return; if (u(seed, x, z, 2286) < 0.08) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    /** 停屍間：用色紙和膠水黏出來的 1940 年代娃娃屋。每扇窗看出去，都是另一個房間。 */
    static final class L161 extends Kit3 {
        static final int R = 18, LH = 13;
        L161() { super("level_161"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + 9, F + 1, fd(z, R) * R + 9); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, R), b = fm(z, R), cx = fd(x, R), cz = fd(z, R);
            for (int f = -2; f < 14; f++) {                                                                        // 十六層樓；再往上往下都還有
                int y = F + f * LH, k = ri(seed, cx * 31L + f, cz, 2291, 7); long s = h(seed, cx * 31L + f, cz, 2292); BlockState paper = k == 6 ? v(Blocks.DEEPSLATE_TILES) : new BlockState[]{m("flower_wall"), m("flower_wall_pink"), v(Blocks.PINK_TERRACOTTA), m("cream_wall"), v(Blocks.TERRACOTTA), m("teal_plaster")}[k];
                w.set(x, y, z, k == 6 ? v(Blocks.POLISHED_DEEPSLATE) : k == 3 || k == 1 ? fm(a + b, 2) == 0 ? WHITE : v(Blocks.BLACK_CONCRETE) : m("paper_floor")); w.set(x, y - 1, z, m("cardboard"));
                if (a == 0 || b == 0) { w.fill(x, y + 1, y + LH - 2, z, a == 0 && b == 0 ? v(Blocks.STRIPPED_BIRCH_LOG) : paper); int o = a == 0 ? b : a; double q = u(seed, (a == 0 ? x : fd(x, R) * 7L) + f * 131L, a == 0 ? fd(z, R) * 5L : z, 2293); if (a != 0 || b != 0) { if (q < 0.6) { if (Math.abs(o - 9) <= 1) w.fill(x, y + 1, y + 4, z, AIR); if (Math.abs(o - 9) == 2) w.fill(x, y + 1, y + 5, z, v(Blocks.STRIPPED_BIRCH_LOG)); } if (o >= 3 && o <= 5 || o >= 13 && o <= 15) w.fill(x, y + 4, y + 7, z, v(Blocks.CYAN_STAINED_GLASS)); } continue; }
                boolean stair = Math.floorMod(s >> 9, 6) == 0; if (stair && a == 15 && b == 15) { w.fill(x, y + 1, y + LH, z, ladder(N)); } if (stair && a == 15 && b == 16) w.fill(x, y + 1, y + LH, z, m("cardboard")); boolean below = f > -2 && Math.floorMod(h(seed, cx * 31L + f - 1, cz, 2292) >> 9, 6) == 0; if (below && a == 15 && b == 15) { w.set(x, y, z, ladder(N)); w.set(x, y - 1, z, ladder(N)); }
                if (a == 9 && b == 9) { w.set(x, y + LH - 2, z, k == 6 ? mod(ModBlocks.DIM_BULB) : v(Blocks.PEARLESCENT_FROGLIGHT)); w.set(x, y + 5, z, glow(k == 6 ? 3 : 10)); }
                // 家具都是紙板與膠水，大小永遠差了一點
                if (k == 6) { if (b == 1 && a > 2 && a < 16) { w.fill(x, y + 1, y + 2, z, a == 9 && Math.floorMod(s >> 3, 3) == 0 ? m("dark_washer") : m("washer")); } } else if (k == 0 || k == 4) { if (a >= 3 && a <= 5 && b >= 2 && b <= 7) w.set(x, y + 1, z, b < 4 ? WHITE : v(Blocks.PINK_WOOL)); if (a >= 3 && a <= 5 && b == 2) w.fill(x, y + 2, y + 3, z, IRON); if (a == 13 && b == 4) w.set(x, y + 1, z, seat("seat_wood", WEST)); if (a == 11 && b == 11 && Math.floorMod(s >> 5, 3) == 0) w.set(x, y + 1, z, m("mannequin_doll")); }
                else if (k == 1) { if (a >= 2 && a <= 3 && b >= 4 && b <= 9) w.set(x, y + 1, z, v(Blocks.PINK_CONCRETE)); if (a == 16 && b == 6) w.set(x, y + 1, z, v(Blocks.CAULDRON)); if (a == 12 && b == 2) w.fill(x, y + 1, y + 3, z, v(Blocks.PINK_CONCRETE)); } else if (k == 2 || k == 5) { if (b == 3 && (a == 6 || a == 12)) w.set(x, y + 1, z, seat("seat_red", S)); if (a == 9 && b == 3) w.set(x, y + 1, z, m("table_wood")); if (Math.abs(a - 9) <= 3 && Math.abs(b - 9) <= 2) w.set(x, y + 1, z, v(Blocks.ORANGE_CARPET)); if (a == 9 && b == 10 && Math.floorMod(s >> 5, 2) == 0) w.set(x, y + 1, z, m("mannequin_doll")); } else { if (b == 2 && a > 2 && a < 12) w.set(x, y + 1, z, a == 6 ? v(Blocks.FURNACE) : m("table_white")); if (a == 12 && b == 11) w.set(x, y + 1, z, m("table_wood")); }
            }
            w.fill(x, F + 14 * LH - 1, F + 14 * LH + 1, z, m("cardboard"));
        }
    }

    /** 沒有邊的混凝土牆，平台一塊塊從牆裡伸出來，又慢慢縮回去。 */
    static final class L162 extends Kit3 {
        static final int P = 200, CX = 40, CY = 26;
        final BlockState con = m("concrete_face");
        L162() { super("level_162"); }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 40; i++) { int cx = fd(x, CX) + i; int[] p = plat(seed, cx, 5, fd(z, P)); if (p != null) return at(cx * CX + p[0] + 8, p[1] + 1, fd(z, P) * P + 30 + 9); } return null; }
        /** {左緣, 高度, 寬, 深, 種類} */
        static int[] plat(long seed, int cx, int cy, int cz) { long k = cx * 31L + cy; if (u(seed, k, cz, 2301) > 0.42) return null; int w = 14 + ri(seed, k, cz, 2302, 14); return new int[]{3 + ri(seed, k, cz, 2303, Math.max(1, CX - w - 5)), 8 + cy * CY + ri(seed, k, cz, 2304, 6), w, 12 + ri(seed, k, cz, 2305, 14), ri(seed, k, cz, 2306, 6)}; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, P), cz = fd(z, P), cx = fd(x, CX), a = fm(x, CX); if (b < 30) { w.fill(x, 0, 255, z, con); if (b == 29) for (int y = 0; y < 255; y += 26) if (fm(x, 40) == 0) w.set(x, y, z, v(Blocks.CRACKED_STONE_BRICKS)); return; }
            int q = b - 30; if (q > 30) return;
            for (int cy = 0; cy < 9; cy++) { int[] p = plat(seed, cx, cy, cz); if (p == null || q > p[3]) continue; int s = a - p[0], y = p[1]; if (s < 0 || s > p[2]) continue; int k = p[4], H = 13; w.fill(x, y - 1, y, z, v(Blocks.SMOOTH_STONE)); BlockState wall = k == 0 ? v(Blocks.LIGHT_BLUE_TERRACOTTA) : k == 1 ? m("cream_wall") : k == 2 ? mod(ModBlocks.WAREHOUSE_CONCRETE) : k == 3 ? v(Blocks.WHITE_CONCRETE) : k == 4 ? mod(ModBlocks.LAB_PANEL) : v(Blocks.LIGHT_GRAY_CONCRETE); boolean walls = u(seed, cx * 31L + cy, cz, 2308) < 0.6;
                w.set(x, y, z, k == 0 ? v(Blocks.LIGHT_GRAY_WOOL) : k == 1 ? v(Blocks.YELLOW_TERRACOTTA) : k == 3 ? mod(ModBlocks.POOL_TILE) : k == 5 ? mod(ModBlocks.OFFICE_CARPET) : mod(ModBlocks.LINOLEUM)); if (walls && (s == 0 || s == p[2])) { w.fill(x, y + 1, y + H, z, wall); } if (walls) w.set(x, y + H, z, wall); if (q == 0) w.fill(x, y + 1, y + (walls ? H : 9), z, wall); if (q == p[3] && !walls) w.set(x, y + 1, z, v(Blocks.IRON_BARS));
                if (k == 0) { if (s % 7 >= 2 && s % 7 <= 3 && q >= 2 && q <= 4 && s < p[2] - 2) w.set(x, y + 1, z, q == 2 ? WHITE : v(Blocks.BLUE_WOOL)); } else if (k == 1) { if (q == 1 && s > 0 && s < p[2]) { w.set(x, y + 1, z, v(Blocks.STRIPPED_OAK_WOOD)); w.set(x, y + 5, z, v(Blocks.STRIPPED_OAK_WOOD)); } } else if (k == 2) { if (fm(s, 5) < 2 && fm(q, 5) > 1) w.fill(x, y + 1, y + 2 + ri(seed, fd(x, 5), cy, 2309, 3), z, m("cardboard")); } else if (k == 3) { if (q == 1 && fm(s, 4) == 2) w.set(x, y + 1, z, v(Blocks.CAULDRON)); if (q > 4 && q < 9 && s > 3 && s < p[2] - 3) w.set(x, y, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); } else if (k == 4) { if (fm(q, 5) == 3 && s > 2 && s < p[2] - 2) w.set(x, y + 1, z, m("table_white")); } else { if (fm(s, 5) == 2 && fm(q, 5) == 3) w.set(x, y + 1, z, m("table_wood")); if (fm(s, 5) == 2 && fm(q, 5) == 4) w.set(x, y + 1, z, seat("seat_black", N)); if (q == 0 && s == p[2] / 2) exit(w, x, y + 1, z, "metal"); }
                if (s == p[2] / 2 && q == p[3] / 2) { w.set(x, y + 6, z, glow(12)); if (walls) w.set(x, y + H, z, LAMP); }
            }
            if (q == 0) { if (a == 1) w.fill(x, 4, 250, z, ladder(S)); }                                    // 牆上生鏽的踏釘，把每一層平台連起來
            if (q <= 2) for (int cy = 0; cy < 9; cy++) if (fm(x + 1, CX) >= 2 || q > 0) { int[] p = plat(seed, cx, cy, cz); if (p != null && a >= 1 && a <= p[0] + 1 && !(q == 0 && a == 1)) w.set(x, p[1], z, mod(ModBlocks.METAL_GRATING)); }
        }
    }

    private Hundreds5() {}
}
