package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 139–150（143 在任何語言的 Wiki 都沒有資料，維持佔位層）。 */
final class Hundreds4 {
    /** 熱帶島上的火山。「如果你看到這裡，你的勇者試煉才剛剛開始。」 */
    static final class L139 extends Kit3 {
        static final int P = 620, SEA = F + 12;
        L139() { super("level_139"); }
        static double rad(long seed, int x, int z) { return Math.hypot(fm(x, P) - 310, fm(z, P) - 310) + (nn(seed, x, z, 46, 2001) - 0.5) * 40; }
        static int ground(long seed, int x, int z) {
            double r = rad(seed, x, z); if (r > 230) return SEA - 2 - (int) Math.min(26, (r - 230) * 0.5); if (r > 206) return SEA + 1 + (int) ((230 - r) * 0.12);
            double t = (206 - r) / 206; int g = SEA + 4 + (int) (Math.pow(t, 2.1) * 175 + nn(seed, x, z, 24, 2002) * 14 * Math.min(1, t * 4)); if (r < 26) g -= (int) ((26 - r) * 5); return Math.min(g, 236);
        }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 310; for (int b = 300; b > 120; b--) { int sz = fd(z, P) * P + 310 + b; int g = ground(seed, sx, sz); if (g >= SEA + 2) return at(sx, g + 1, sz); } return null; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 310, b = fm(z, P) - 310; double r = rad(seed, x, z); boolean top = g > SEA + 105;
            terr(w, x, z, g, r > 200 || g <= SEA + 2 ? SAND : top ? pick(seed, x, z, 2003, Blocks.BASALT, Blocks.BLACKSTONE, Blocks.TUFF) : g > SEA + 80 ? v(Blocks.COARSE_DIRT) : GRASS, r > 200 ? SAND : top ? v(Blocks.BLACKSTONE) : DIRT);
            if (g < SEA) { w.fill(x, g + 1, SEA, z, WATER); return; }
            if (r < 20) { w.set(x, g, z, r < 15 ? v(Blocks.MAGMA_BLOCK) : v(Blocks.OBSIDIAN)); if (r < 12) w.set(x, g, z, m("lava_mouth")); return; }
            // 試煉的山洞：沙灘上裂開的洞口，一路往上爬到火山口的下緣
            double shaft = Math.hypot(a, b - 176); int yb = SEA - 6;
            if (shaft < 5) { w.fill(x, yb, g + 1, z, AIR); w.set(x, yb - 1, z, STONE); if (a == 0 && b == 180) { w.fill(x, yb, g + 1, z, ladder(N)); } return; }
            if (a == 0 && b == 181) w.fill(x, yb, g, z, STONE);
            if (Math.abs(a - Math.sin(b / 16.0) * 9 * Math.min(1, (176 - b) / 20.0)) < 4 && b > 30 && b < 176) {
                int c = yb + (176 - b) / 2, s = fm(b, 48); boolean pit = s > 20 && s < 34; for (int y = c - (pit ? 7 : 0); y < c + 11; y++) w.set(x, y, z, AIR); w.set(x, c - (pit ? 8 : 1), z, pit ? v(Blocks.MAGMA_BLOCK) : STONE);
                if (pit && fm(b, 4) == 0 && u(seed, x, fd(b, 4), 2004) < 0.45) w.fill(x, c - 7, c - 1, z, v(Blocks.BASALT)); if (!pit && fm(b, 12) == 0 && a == 0) w.set(x, c + 9, z, SOUL); if (fm(b, 14) == 7) w.set(x, c + 4, z, glow(6)); if (b < 38 && c + 11 < g) { w.fill(x, c, Math.min(g + 1, c + 60), z, AIR); if (b == 31) w.fill(x, c, g, z, ladder(S)); } return; }
            if (Math.abs(a) < 5 && b == 30) { int c = yb + 73; w.fill(x, c, g, z, v(Blocks.BLACKSTONE)); }
            if (Math.abs(a - 4) <= 5 && b == 190) { w.fill(x, g + 1, g + (Math.abs(a - 4) == 5 ? 7 : 2), z, Math.abs(a - 4) == 5 ? v(Blocks.JUNGLE_LOG) : AIR); if (Math.abs(a - 4) < 5) w.fill(x, g + 4, g + 6, z, v(Blocks.JUNGLE_PLANKS)); return; }                      // 標誌
            if (r < 200 && !top) { if (Outdoor2.tree(w, x, z, g, 10, g < SEA + 40 ? 12 : 9, 0.7, Blocks.JUNGLE_LOG, leaf(Blocks.JUNGLE_LEAVES), seed, 2005, (p, q) -> ground(seed, p, q))) return; if (u(seed, x, z, 2006) < 0.3) w.set(x, g + 1, z, v(Blocks.FERN)); }
            else if (r >= 200) palm(w, x, z, seed, 17, 2007, (p, q) -> { int y = ground(seed, p, q); return rad(seed, p, q) < 226 && rad(seed, p, q) > 200 ? y : -1; });
        }
    }

    interface Ground { int at(int x, int z); }

    /** 椰子樹：微微彎的細幹，八片垂下來的葉。 */
    static boolean palm(Writer w, int x, int z, long seed, int cell, int salt, Ground g) {
        int cx = fd(x, cell), cz = fd(z, cell);
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            if (u(seed, cx + i, cz + j, salt) > 0.6) continue; int X = (cx + i) * cell + 5 + ri(seed, cx + i, cz + j, salt + 1000, cell - 9), Z = (cz + j) * cell + 5 + ri(seed, cx + i, cz + j, salt + 1001, cell - 9); int dx = x - X, dz = z - Z; if (Math.abs(dx) > 7 || Math.abs(dz) > 7) continue;
            int y = g.at(X, Z); if (y < 0) continue; int hh = 9 + ri(seed, cx + i, cz + j, salt + 1002, 6), lean = ri(seed, cx + i, cz + j, salt + 1003, 3) - 1;
            for (int k = 1; k <= hh; k++) if (dx == lean * (k * k * 3 / (hh * hh)) && dz == 0) w.set(x, y + k, z, Kit3.v(Blocks.STRIPPED_JUNGLE_LOG));
            int ex = dx - lean * 3, r = Math.max(Math.abs(ex), Math.abs(dz)); if (r <= 5 && (ex == 0 || dz == 0 || Math.abs(ex) == Math.abs(dz) && r <= 4)) { w.set(x, y + hh + 1 - r * r / 8, z, Kit3.leaf(Blocks.JUNGLE_LEAVES)); if (r == 1 && ex != 0 && dz == 0) w.set(x, y + hh - 1, z, Kit3.v(Blocks.BROWN_TERRACOTTA)); }
            if (dx == lean * 3 && dz == 0) return true;
        }
        return false;
    }

    /** 向日葵田、蜂巢、一棟小屋。她還在窗邊數著日落。 */
    static final class L140 extends Kit3 {
        static final int P = 360;
        final House home = new House(16, 14, 2, 5, v(Blocks.WHITE_TERRACOTTA), OAK, v(Blocks.HONEYCOMB_BLOCK), PANE, LANTERN, "kitchen", "store", "living", "bed", "bath", "bed");
        L140() { super("level_140"); }
        static int ground(long seed, int x, int z) { double d = Math.min(1, Math.max(0, (Math.hypot(fm(x, P) - 180, fm(z, P) - 180) - 24) / 50)); return F + 14 + (int) ((nn(seed, x, z, 90, 2011) * 46 + nn(seed, x, z, 28, 2012) * 5 - 8) * d); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 180, sz = fd(z, P) * P + 202; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 180, b = fm(z, P) - 180; terr(w, x, z, g, GRASS, DIRT); if (house(w, x, z, a + 8, b + 7, F + 14, home, null, seed)) return; if (Math.abs(a) < 11 && Math.abs(b) < 10) return;
            if (b >= 7 && Math.abs(a) <= 1 && b < 60) { w.set(x, g, z, v(Blocks.DIRT_PATH)); return; }
            if (a >= 14 && a <= 34 && fm(a, 5) == 0 && b > -10 && b < 12 && fm(b, 5) == 0) { w.set(x, g + 1, z, v(Blocks.SPRUCE_FENCE)); w.set(x, g + 2, z, v(Blocks.BEEHIVE)); return; }
            if (a == -14 && b == 4) { w.set(x, g + 1, z, m("hydrangea")); return; }
            boolean field = nn(seed, x, z, 70, 2013) > 0.45; if (field && u(seed, x, z, 2014) < 0.62) { w.set(x, g + 1, z, v(Blocks.SUNFLOWER)); w.set(x, g + 2, z, Blocks.SUNFLOWER.defaultBlockState().setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)); }
            else if (!field && Outdoor2.tree(w, x, z, g, 26, 9, 0.35, Blocks.OAK_LOG, leaf(Blocks.FLOWERING_AZALEA_LEAVES), seed, 2015, (p, q) -> ground(seed, p, q))) return; else if (u(seed, x, z, 2016) < 0.3) w.set(x, g + 1, z, v(u(seed, x, z, 2017) < 0.15 ? Blocks.DANDELION : Blocks.SHORT_GRASS));
        }
    }

    /** 熔爐：一排排綠色鍋爐、滿牆的儀表與管線，再用黃色的公路隧道接到下一座鍋爐房。 */
    static final class L141 extends Kit3 {
        static final int P = 128;
        final BlockState boiler = m("boiler_plate"), gauge = m("gauge_panel"), pipe = mod(ModBlocks.RUSTY_PIPES), grate = mod(ModBlocks.METAL_GRATING), brick = mod(ModBlocks.GRIMY_BRICK);
        L141() { super("level_141"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 64, F + 1, fd(z, P) * P + 64); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), dx = a - 64, dz = b - 64, H = 44; boolean cold = u(seed, cx, cz, 2021) < 0.14; w.fill(x, F - 5, F + H + 5, z, STONE);
            int in = Math.min(46 - Math.abs(dx), 40 - Math.abs(dz));
            if (in < 0) {                                                                                           // 隧道：真的像公路，50 度
                int o = Math.abs(dz) > 40 && Math.abs(dx) <= 9 ? Math.abs(dx) : Math.abs(dx) > 46 && Math.abs(dz) <= 9 ? Math.abs(dz) : 99, al = Math.abs(dz) > 40 ? b : a; int t = round(o, 9.5, 2); if (o == 99) return; w.set(x, F, z, o == 0 && fm(al, 6) < 3 ? v(Blocks.YELLOW_CONCRETE) : o >= 8 ? v(Blocks.SMOOTH_STONE) : mod(ModBlocks.ASPHALT)); w.fill(x, F + t, F + t + 1, z, v(Blocks.YELLOW_TERRACOTTA)); w.fill(x, F + 1, F + t - 1, z, AIR); if (o >= 9) { w.fill(x, F + 1, F + t, z, fm(al, 8) == 0 ? v(Blocks.SMOOTH_STONE) : v(Blocks.YELLOW_TERRACOTTA)); int n = Math.floorMod(al, 24); if (n == 12) exit(w, x, F + 1, z, "metal"); } if (o == 0 && fm(al, 5) == 0) { w.set(x, F + t - 1, z, v(Blocks.OCHRE_FROGLIGHT)); } return;
            }
            if (in == 0) { w.fill(x, F + 1, F + H, z, brick); boolean door = Math.abs(dx) <= 7 && Math.abs(dz) == 40 || Math.abs(dz) <= 7 && Math.abs(dx) == 46; if (door) w.fill(x, F + 1, F + 9, z, AIR); else if (Math.abs(dx) == 46 ? fm(b, 9) < 6 : fm(a, 9) < 6) w.fill(x, F + 2, F + 9, z, gauge); if (Math.abs(dz) == 40 && dx == 20) exit(w, x, F + 1, z, "stairwell"); if (Math.abs(dz) == 40 && dx == -20) exit(w, x, F + 1, z, "elevator"); w.set(x, F, z, v(Blocks.SMOOTH_STONE)); return; }
            w.fill(x, F + 1, F + H, z, AIR); w.set(x, F, z, fm(a, 16) == 0 || fm(b, 16) == 0 ? mod(ModBlocks.HAZARD_STRIPE) : v(Blocks.SMOOTH_STONE)); if (cold) w.set(x, F, z, v(Blocks.PACKED_ICE));
            // 鍋爐：橫躺的巨大圓筒，前後有法蘭與爐門
            int bx = fm(a - 20, 22) - 11, side = dz > 0 ? 1 : -1, bz = Math.abs(dz) - 21; double rr = Math.hypot(bx, 0);
            if (in > 4 && Math.abs(bz) <= 13 && Math.abs(dx) < 44) { for (int y = 1; y <= 16; y++) { double d = Math.hypot(bx, y - 8.5); boolean flange = Math.abs(bz) == 13 || fm(bz, 6) == 0; if (d <= (flange ? 7.4 : 6.6) && Math.abs(bz) <= 13) { w.set(x, F + y, z, cold ? v(Blocks.BLUE_ICE) : Math.abs(bz) == 13 ? d < 2.6 ? v(Blocks.SHROOMLIGHT) : d < 3.6 ? IRON : boiler : flange ? v(Blocks.IRON_BLOCK) : boiler); } } if (bx == 0 && Math.abs(bz) < 2) w.fill(x, F + 16, F + H, z, pipe); if (Math.abs(bx) == 5 && fm(bz, 6) == 0) w.fill(x, F + 1, F + 3, z, v(Blocks.IRON_BLOCK)); return; }
            if (cold && Math.abs(dx) <= 1 && dz > 2 && dz < 8) { w.fill(x, F + 1, F + dz - 2, z, v(Blocks.PACKED_ICE)); if (dz == 7) w.set(x, F + 6, z, v(Blocks.BLUE_ICE)); }
            for (int k = 0; k < 6; k++) { int y = F + 18 + k * 4, s = ri(seed, cx * 7L + k, cz, 2022, 40); if (k % 2 == 0 ? Math.abs(fm(b, 40) - s) <= k % 3 / 2 : Math.abs(fm(a, 40) - s) <= k % 3 / 2) w.set(x, y, z, k == 3 ? v(Blocks.COPPER_BLOCK) : pipe); }
            boolean walk = Math.abs(dz) <= 2 && in > 0 || Math.abs(Math.abs(dx) - 44) <= 1; if (walk) { w.set(x, F + 17, z, grate); if (Math.abs(dz) == 2 && Math.abs(dx) < 43 || Math.abs(dx) == 43 && Math.abs(dz) > 2) w.set(x, F + 18, z, IRON); } if (dx == 40 && dz == 3) { w.fill(x, F + 1, F + 17, z, ladder(S)); } if (dx == 40 && dz == 2) w.fill(x, F + 1, F + 17, z, v(Blocks.IRON_BLOCK));
            if (fm(a, 11) == 5 && fm(b, 11) == 5) { w.fill(x, F + 30, F + H, z, CHAIN); w.set(x, F + 29, z, cold ? SOUL : v(Blocks.SHROOMLIGHT)); w.set(x, F + 8, z, glow(10)); w.set(x, F + 20, z, glow(11)); }
            // 員工休息室：角落裡的小磚屋，牆上有一根開著的管道
            if (dx > -44 && dx < -32 && dz > 33) { boolean e = dx == -43 || dx == -33 || dz == 34 || dz == 39; w.set(x, F + 6, z, brick); if (e) { w.fill(x, F + 1, F + 6, z, brick); if (dx == -33 && dz == 37) w.fill(x, F + 1, F + 3, z, AIR); if (dx == -43 && dz == 36) w.fill(x, F + 2, F + 3, z, m("propane_pipe")); } else if (dx == -40 && dz == 37) w.set(x, F + 5, z, LANTERN); else if (dx == -36 && dz == 38) w.set(x, F + 1, z, v(Blocks.SKELETON_SKULL)); }
        }
    }

    /** 操場，盪鞦韆還在晃。所有人都回家了，只剩你。 */
    static final class L142 extends Kit3 {
        static final int P = 240;
        L142() { super("level_142"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 120, F + 1, fd(z, P) * P + 150); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 120, b = fm(z, P) - 120, r = Math.max(Math.abs(a), Math.abs(b)); boolean chips = Math.abs(b - 6) < 11 && Math.abs(a) < 62; w.set(x, 0, z, BEDROCK); w.fill(x, F - 6, F - 1, z, DIRT); w.set(x, F, z, chips ? v(Blocks.PODZOL) : GRASS);
            if (r == 100) { boolean gate = Math.abs(a) < 3; if (!gate) w.fill(x, F + 1, F + 2, z, v(Blocks.BIRCH_FENCE)); else if (Math.abs(a) == 2) w.fill(x, F + 1, F + 4, z, WHITE); return; }                    // 白色的門欄
            if (r > 100) { if (r > 104 && Outdoor2.tree(w, x, z, F, 12, 13, 0.8, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 2031, (p, q) -> F)) return; if (u(seed, x, z, 2032) < 0.3) w.set(x, F + 1, z, v(Blocks.SHORT_GRASS)); return; }
            // 一整排望不到頭的鞦韆
            if (Math.abs(a) <= 60 && b >= 2 && b <= 10) { int s = fm(a, 6), o = b - 6; if (o == 0) w.set(x, F + 15, z, v(Blocks.IRON_BLOCK)); if (s == 0) { int y = 15 - Math.abs(o) * 4; if (Math.abs(o) <= 3) w.fill(x, F + Math.max(1, y - 3), F + y, z, v(Blocks.POLISHED_DEEPSLATE_WALL)); } else if (s == 2 || s == 4) { if (o == 0) w.fill(x, F + 4, F + 14, z, CHAIN); } if (s >= 2 && s <= 4 && o == 0) w.set(x, F + 3, z, v(u(seed, fd(x, 6), 0, 2033) < 0.5 ? Blocks.BLACK_CARPET : Blocks.BLUE_CARPET)); if (s == 3 && o == 0) w.set(x, F + 3, z, m("playground_swing")); return; }
            // 溜滑梯、球、花圃、沙坑
            int p = a + 34, q = b + 34; if (Math.abs(p) <= 2 && q >= 0 && q <= 20) { int h = Math.max(0, 14 - q * 14 / 18); if (q > 2) { w.set(x, F + 1 + h, z, Math.abs(p) == 2 ? v(Blocks.RED_CONCRETE) : v(Blocks.YELLOW_CONCRETE)); if (Math.abs(p) == 2) w.set(x, F + 2 + h, z, v(Blocks.RED_CONCRETE)); if (fm(q, 6) == 0 && Math.abs(p) == 2) w.fill(x, F + 1, F + h, z, v(Blocks.IRON_BLOCK)); } else { if (q == 1 || p == 0) w.fill(x, F + 1, F + 15, z, p == 0 && q == 0 ? ladder(N) : v(Blocks.BLUE_CONCRETE)); if (q == 2) w.set(x, F + 15, z, v(Blocks.YELLOW_CONCRETE)); } return; }
            if (Math.hypot(a - 40, b + 40) < 12) { w.set(x, F, z, SAND); return; } double ball = Math.hypot(a - 8, b + 26); if (ball < 2.2) w.fill(x, F + 1, F + (ball < 1.2 ? 4 : 3), z, v(Blocks.RED_WOOL));
            if (b > 60 && b < 90 && Math.abs(a) > 6 && Math.abs(a) < 60) { w.set(x, F + 1, z, pick(seed, x, z, 2034, Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.BLUE_ORCHID, Blocks.RED_TULIP, Blocks.SHORT_GRASS)); return; }
            if (b < -70 && b > -90 && Math.abs(a) < 70) { boolean e = b == -71 || b == -89 || Math.abs(a) == 69; int H = 18; w.set(x, F, z, mod(ModBlocks.LINOLEUM)); w.set(x, F + H, z, WHITE); if (e) { w.fill(x, F + 1, F + H, z, v(Blocks.BRICKS)); if (fm(a, 8) > 1 && fm(a, 8) < 7) { w.fill(x, F + 3, F + 7, z, GLASS); w.fill(x, F + 11, F + 15, z, GLASS); } if (Math.abs(a) <= 2 && b == -71) w.fill(x, F + 1, F + 7, z, AIR); return; } if (fm(a, 16) == 0) { w.fill(x, F + 1, F + H, z, v(Blocks.YELLOW_TERRACOTTA)); if (b > -78) w.fill(x, F + 1, F + 4, z, AIR); return; } if (fm(a, 4) == 2 && fm(b, 4) == 2 && b < -76) w.set(x, F + 1, z, v(Blocks.OAK_FENCE)); if (fm(a, 4) == 2 && fm(b, 4) == 2 && b < -76) w.set(x, F + 2, z, v(Blocks.OAK_PRESSURE_PLATE)); if (fm(a, 16) == 8 && fm(b, 8) == 0) { w.set(x, F + H, z, LAMP); w.set(x, F + 5, z, glow(9)); } return; }        // 空蕩蕩的教室
            if (u(seed, x, z, 2035) < 0.25 && !chips) w.set(x, F + 1, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 雷雨裡的泥沼。十五格高、一格半寬的石堤，連著一座又一座哥德式的廢墟。 */
    static final class L144 extends Kit3 {
        static final int P = 192;
        L144() { super("level_144"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 96, F + 21, fd(z, P) * P + 96); }

        static BlockState st(long seed, int x, int y, int z) { double q = u(seed, x * 31L + y, z, 2041); return v(q < 0.3 ? Blocks.STONE_BRICKS : q < 0.5 ? Blocks.CRACKED_STONE_BRICKS : q < 0.68 ? Blocks.MOSSY_STONE_BRICKS : q < 0.85 ? Blocks.COBBLESTONE : Blocks.ANDESITE); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 96, b = fm(z, P) - 96, cx = fd(x, P), cz = fd(z, P), g = F + 2 + (int) (nn(seed, x, z, 30, 2042) * 5), Y = F + 20; w.set(x, 0, z, BEDROCK); w.fill(x, 1, F - 4, z, STONE); w.fill(x, F - 3, g, z, m("deep_mud")); if (g < F + 4) w.set(x, g + 1, z, nn(seed, x, z, 9, 2043) > 0.6 ? v(Blocks.MANGROVE_ROOTS) : AIR);
            int aa = Math.abs(a), ab = Math.abs(b); boolean ruin = aa <= 22 && ab <= 40;
            if (!ruin) {
                boolean ns = u(seed, cx, fd(z + 96, P), 2044) < 0.8, ew = u(seed, fd(x + 96, P), cz, 2045) < 0.8; double wx = a - Math.sin(b / 17.0) * 5 * Math.min(1, (96 - ab) / 20.0) * Math.min(1, (ab - 38) / 12.0), wz = b - Math.sin(a / 15.0) * 5 * Math.min(1, (96 - aa) / 20.0) * Math.min(1, (aa - 20) / 12.0);
                boolean c1 = Math.abs(wx) <= 1.2 && ab > 38, c2 = Math.abs(wz) <= 1.2 && aa > 20; if (c1 || c2) { int al = c1 ? b : a; boolean gone = !(c1 ? ns : ew) && Math.abs(al) > 70 || u(seed, x, z, 2046) < 0.03; int arch = fm(al, 14), t = round(arch - 7, 6, Y - F - 10); if (!gone) { w.set(x, Y, z, st(seed, x, 0, z)); if (t < 0 || arch == 0) w.fill(x, g, Y - 1, z, st(seed, x, 1, z)); else w.fill(x, Math.min(Y - 1, F + 5 + t), Y - 1, z, st(seed, x, 2, z)); } else if (t < 0) w.fill(x, g, Y - 4 - ri(seed, x, z, 2047, 6), z, COBBLE); }
                else if (Outdoor2.tree(w, x, z, g, 25, 12, 0.3, Blocks.DARK_OAK_LOG, AIR, seed, 2048, (p, q) -> F + 2 + (int) (nn(seed, p, q, 30, 2042) * 5))) { }
                return;
            }
            // 修道院的殘骸：只剩三面牆、尖拱和幾根指著天空的塔
            w.fill(x, F - 2, Y, z, st(seed, x, 0, z)); w.set(x, Y, z, u(seed, x, z, 2049) < 0.15 ? v(Blocks.MOSS_BLOCK) : st(seed, x, 7, z)); double decay = 0.45 + nn(seed, x, z, 11, 2050); boolean edgeW = aa == 14 || aa == 15, end = ab >= 37; int bay = fm(b, 10);
            if (aa > 15) { if (aa <= 20 && bay == 0 && ab < 38) { w.fill(x, Y + 1, Y + (int) ((22 - (aa - 15) * 4) * decay), z, st(seed, x, 3, z)); } return; }
            double tw = Math.max(Math.abs(aa - 13), Math.abs(ab - 37)); if (tw <= 3) { int top = (int) (58 * (0.5 + 0.5 * u(seed, cx * 4L + (a > 0 ? 1 : 0), cz * 4L + (b > 0 ? 1 : 0), 2051))); if (tw >= 2) { w.fill(x, Y + 1, Y + top, z, st(seed, x, 4, z)); if (aa == 13 && ab < 37 || ab == 37 && aa < 13) for (int y = 6; y < top - 8; y += 14) w.fill(x, Y + y, Y + y + 6, z, AIR); if (tw == 3 && aa - 13 != 0 && Math.abs(aa - 13) == Math.abs(ab - 37)) w.fill(x, Y + top, Y + top + 7, z, v(Blocks.STONE_BRICK_WALL)); } return; }
            if (end && ab <= 38) { int hh = (int) ((30 + (14 - aa) * 1.4) * Math.min(1, decay + 0.25)); w.fill(x, Y + 1, Y + hh, z, st(seed, x, 5, z)); int o = gothic(a, 4.5, 16); if (o > 0) w.fill(x, Y + (b > 0 ? 1 : 7), Y + o, z, aa == 0 && b < 0 ? v(Blocks.STONE_BRICK_WALL) : AIR); return; }
            if (edgeW) { int hh = (int) (32 * Math.min(1, decay)); w.fill(x, Y + 1, Y + hh, z, st(seed, x, 6, z)); int o = gothic(bay - 5, 2.6, 12); if (o > 0) w.fill(x, Y + 5, Y + 3 + o, z, bay == 5 ? v(Blocks.STONE_BRICK_WALL) : AIR); if (Math.abs(b) <= 1) w.fill(x, Y + 1, Y + 6, z, AIR); return; }
            if (ab > 40) return; if (b < -18 && aa < 13) { if (b > -28) { boolean e = b == -19 || b == -27 || aa == 12; w.set(x, Y + 9, z, st(seed, x, 8, z)); if (e) w.fill(x, Y + 1, Y + 9, z, st(seed, x, 9, z)); if (b == -19 && aa <= 1) w.fill(x, Y + 1, Y + 4, z, AIR); if (b == -27 && a == 5 && u(seed, cx, cz, 2052) < 0.12) exit(w, x, Y + 1, z, "dark_wood"); if (!e && b == -23 && a == 0) w.set(x, Y + 8, z, SOUL); } }         // 還有屋頂的小房間：十座廢墟裡只有一座還有出口
            double q = u(seed, x, z, 2053); if (q < 0.04) w.set(x, Y + 1, z, v(q < 0.02 ? Blocks.BROWN_MUSHROOM : Blocks.MOSS_CARPET)); else if (q < 0.05) w.set(x, Y + 1, z, v(q < 0.045 ? Blocks.SKELETON_SKULL : Blocks.BONE_BLOCK)); else if (q < 0.055) w.set(x, Y + 1, z, st(seed, x, 11, z));
        }
    }

    /** 一間接一間的牢房。門通往下一間牢房，再下一間，再下一間。 */
    static final class L145 extends Kit3 {
        static final int CZ = 11, LAY = 12;
        final BlockState wall = m("cell_wall"), damp = mod(ModBlocks.WET_CONCRETE);
        L145() { super("level_145"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 1, fd(z, CZ) * CZ + 5); }
        static int wid(long seed, int seg, int row, int f) { return 5 + ri(seed, seg, row * 9L + f, 2061, 3) * 2; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, CZ), cz = fd(z, CZ), big = fd(x, 11), a = fm(x, 11);
            for (int f = 0; f < 5; f++) {                                                                          // 五層牢房疊起來；層與層之間偶爾塌了一個洞
                int y = F - 20 + f * LAY, W = wid(seed, big, cz, f), H = 9; boolean tall = u(seed, fd(big, 6), cz, 2062) < 0.25 && f % 2 == 0; long k = h(seed, big * 7L + f, cz, 2063); int half = W / 2; boolean inX = a > 0, inZ = Math.abs(b - 5) <= half;
                w.fill(x, y - 2, y + LAY - 3, z, inZ || b == 0 ? wall : damp); if (!inZ && Math.abs(b - 5) > half + 1) { if (b == 0 || b == 10) w.fill(x, y - 2, y + LAY - 3, z, STONE); if (Math.abs(b - 5) == 5) continue; }
                if (!inZ) { if (fm(k, 5) == 0 && a == 5 && b - 5 == half + 1) { exit(w, x, y + 1, z, "wooden"); } continue; }
                w.fill(x, y + 1, y + H - 1, z, AIR); w.set(x, y, z, nn(seed, x, z, 5, 2064) > 0.65 ? v(Blocks.MUD) : damp);
                boolean dead = fm(k >> 5, 40) == 0;
                if (!inX) { w.fill(x, y + 1, y + H - 1, z, wall); if (b == 5 && !dead) { w.fill(x, y + 1, y + 2, z, AIR); w.set(x, y + 3, z, IRON); } continue; }
                if (a == 10 && Math.abs(b - 5) == half && fm(k >> 11, 3) == 0) { w.fill(x, y + 5, y + 6, z, IRON); }
                if (b - 5 == -half) { if (a >= 4 && a <= 6 && fm(k >> 14, 3) == 0) { w.fill(x, y + 6, y + 7, z, v(Blocks.IRON_BARS)); w.set(x, y + 6, z, a == 5 ? mod(ModBlocks.VOID_WHITE) : IRON); } if (a >= 7 && a <= 9) w.set(x, y + 2, z, half(Blocks.SMOOTH_STONE_SLAB, false)); }
                if (b - 5 == half && a == 2) w.set(x, y + 1, z, v(Blocks.CAULDRON)); if (a == 5 && b == 5 && fm(k >> 17, 4) == 0) { w.set(x, y + H - 1, z, mod(ModBlocks.DIM_BULB)); }
                if (a == 5 && b == 5) w.set(x, y + 4, z, glow(fm(k >> 17, 4) == 0 ? 7 : 3)); if (W > 5 && a == 6 && Math.abs(b - 5) >= 1) w.fill(x, y + 1, y + H - 1, z, IRON);
                if (f > 0 && fm(k >> 20, 9) == 0 && a == 3 && b == 4) { w.fill(x, y - 4, y + 1, z, ladder(EAST)); } if (f > 0 && fm(k >> 20, 9) == 0 && a == 2 && b == 4) w.fill(x, y - 12, y, z, wall); if (f < 4 && fm(h(seed, big * 7L + f + 1, cz, 2063) >> 20, 9) == 0 && a == 3 && b == 4) w.fill(x, y + 1, y + H + 3, z, ladder(EAST)); if (f < 4 && fm(h(seed, big * 7L + f + 1, cz, 2063) >> 20, 9) == 0 && a == 2 && b == 4) w.fill(x, y + 1, y + H + 3, z, wall);
            }
        }
        static int fm(long a, int b) { return (int) Math.floorMod(a, (long) b); }
    }

    /** 感激旅館：暴風雪裡唯一亮著的窗。壁爐、熱湯、嘎吱作響的木桌。 */
    static final class L146 extends Kit3 {
        static final int P = 300;
        final BlockState timber = v(Blocks.DARK_OAK_LOG), stone = v(Blocks.COBBLESTONE), plank = v(Blocks.SPRUCE_PLANKS);
        L146() { super("level_146"); }
        static int ground(long seed, int x, int z) { double d = Math.min(1, Math.max(0, (Math.hypot(fm(x, P) - 150, fm(z, P) - 150) - 42) / 40)); return F + 10 + (int) ((nn(seed, x, z, 40, 2071) * 26 - 6) * d); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 150, F + 11, fd(z, P) * P + 190); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 150, b = fm(z, P) - 150, aa = Math.abs(a), ab = Math.abs(b); terr(w, x, z, g, SNOW, SNOW); int Y = F + 10;
            boolean main = aa <= 24 && ab <= 13, wing = a >= 6 && a <= 20 && b >= -30 && b < -13; if (main || wing) { inn(w, x, z, a, b, Y, main, seed); return; }
            if (aa <= 26 && ab <= 15 && !main) { int r = 15 - ab; w.set(x, Y + 20 + Math.min(r, 3) - 2, z, v(Blocks.DARK_OAK_PLANKS)); if (aa <= 24) w.set(x, Y + 21, z, Blocks.SNOW.defaultBlockState()); }
            if (Math.abs(a) <= 1 && b > 13 && b < 60) { w.set(x, g, z, fm(b, 5) < 3 ? v(Blocks.PACKED_ICE) : SNOW); } if (aa == 4 && b > 16 && fm(b, 12) == 0 && b < 60) { w.fill(x, g + 1, g + 4, z, v(Blocks.SPRUCE_FENCE)); w.set(x, g + 5, z, LANTERN); return; }
            if (Math.hypot(a, b) > 48 && Outdoor2.tree(w, x, z, g, 13, 24, 0.75, Blocks.DARK_OAK_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 2072, (p, q) -> ground(seed, p, q))) return; if (u(seed, x, z, 2073) < 0.5) w.set(x, g + 1, z, Blocks.SNOW.defaultBlockState());
        }

        void inn(Writer w, int x, int z, int a, int b, int Y, boolean main, long seed) {
            int e = main ? Math.min(24 - Math.abs(a), 13 - Math.abs(b)) : Math.min(Math.min(a - 6, 20 - a), b + 30), rh = main ? 13 - Math.abs(b) : Math.min(a - 6, 20 - a); int al = Math.abs(b) == 13 || !main && b == -30 ? a : b; w.fill(x, Y - 4, Y, z, stone); w.set(x, Y, z, plank);
            w.fill(x, Y + 20 + rh, Y + 21 + rh, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, Y + 22 + rh, z, Blocks.SNOW.defaultBlockState());
            if (e == 0) { boolean post = fm(al, 6) == 0; w.fill(x, Y + 1, Y + 9, z, post ? timber : stone); w.fill(x, Y + 10, Y + 20 + (main && Math.abs(a) == 24 || !main && b == -30 ? rh : 0), z, post ? timber : v(Blocks.WHITE_TERRACOTTA)); w.set(x, Y + 10, z, timber); if (fm(al, 6) >= 2 && fm(al, 6) <= 4) { w.fill(x, Y + 4, Y + 7, z, v(Blocks.YELLOW_STAINED_GLASS)); w.fill(x, Y + 13, Y + 16, z, v(Blocks.YELLOW_STAINED_GLASS)); } if (main && b == 13 && Math.abs(a) <= 1) w.fill(x, Y + 1, Y + 4, z, AIR); if (main && b == 13 && Math.abs(a) == 2) w.fill(x, Y + 1, Y + 6, z, timber); return; }
            if (main && b == -12 && Math.abs(a) <= 5) { boolean mouth = Math.abs(a) <= 3; w.fill(x, Y + 1, Y + 38, z, stone); if (mouth) { w.fill(x, Y + 1, Y + 5, z, AIR); w.set(x, Y, z, v(Blocks.NETHERRACK)); w.set(x, Y + 1, z, v(Blocks.CAMPFIRE)); } return; } if (main && b == -11 && Math.abs(a) <= 6) { w.set(x, Y, z, v(Blocks.STONE_BRICKS)); w.set(x, Y + 7, z, half(Blocks.DARK_OAK_SLAB, true)); }          // 大壁爐
            boolean gallery = main && (Math.abs(b) > 7 || Math.abs(a) > 17) || !main; if (gallery && !(a == -22 && b == 6)) { w.set(x, Y + 10, z, plank); if (main && (Math.abs(b) == 8 && Math.abs(a) <= 18 || Math.abs(a) == 18 && Math.abs(b) <= 8)) w.set(x, Y + 11, z, v(Blocks.DARK_OAK_FENCE)); }
            if (a == -22 && b == 6) { w.fill(x, Y + 1, Y + 11, z, ladder(EAST)); } if (a == -23 && b == 6) w.fill(x, Y + 1, Y + 11, z, timber); if (main && fm(a, 12) == 0) w.set(x, Y + 20, z, timber);
            if (main && b == 0 && fm(a, 12) == 6) { hang(w, x, z, Y + 32, 18, LANTERN.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING, true)); w.set(x, Y + 6, z, glow(11)); }
            if (main && Math.abs(b) <= 6 && Math.abs(a) <= 16) { int p = fm(a, 11) - 5, q = fm(b + 1, 7) - 3; if (Math.abs(p) <= 2 && q == 0) { w.set(x, Y + 1, z, m("table_wood")); if (p == 0) w.set(x, Y + 2, z, v(Blocks.CANDLE).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true)); } else if (Math.abs(p) == 1 && Math.abs(q) == 1) w.set(x, Y + 1, z, seat("seat_wood", q > 0 ? N : S)); }
            if (main && a >= 18 && a <= 22 && Math.abs(b) <= 5) { if (a == 18) { w.set(x, Y + 1, z, timber); w.set(x, Y + 2, z, half(Blocks.SPRUCE_SLAB, false)); } if (a == 22 && fm(b, 2) == 0) w.fill(x, Y + 1, Y + 4, z, v(Blocks.BARREL)); if (a == 20 && b == 5) w.set(x, Y + 1, z, v(Blocks.WATER_CAULDRON).setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3)); }
            if (!main) { if (fm(b, 6) == 0) w.fill(x, Y + 1, Y + 9, z, a == 13 ? AIR : v(Blocks.STRIPPED_SPRUCE_LOG)); else if (fm(b, 6) == 3 && (a == 7 || a == 8)) w.set(x, Y + 1, z, bed(Blocks.RED_BED, WEST, a == 7)); else if (fm(b, 6) == 3 && a == 18) w.set(x, Y + 4, z, LANTERN); if (b == -16 && a == 13) w.set(x, Y + 5, z, glow(8)); }
            if (main && a == -20 && b == -11) exit(w, x, Y + 1, z, "wooden");
        }
    }

    /** 紫霧沉在街上的城。房裡只有兩張並排的椅子：一張柔軟，一張鋪滿碎玻璃。 */
    static final class L147 extends Kit3 {
        static final int B = 52;
        L147() { super("level_147"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, B) * B + 6, F + 1, fd(z, B) * B + 6); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, B), b = fm(z, B), cx = fd(x, B), cz = fd(z, B); w.fill(x, F - 6, F - 1, z, STONE); boolean ra = a < 13, rb = b < 13;
            if (ra || rb) {
                int c = ra && !rb ? a : rb && !ra ? b : 6, al = ra ? b : a; boolean walk = c <= 1 || c >= 11; w.set(x, F, z, walk && !(ra && rb) ? mod(ModBlocks.SIDEWALK) : c == 6 && fm(al, 6) < 3 && !(ra && rb) ? v(Blocks.WHITE_CONCRETE) : mod(ModBlocks.ASPHALT)); if (c == 1 && fm(al, 18) == 4 && !(ra && rb)) { w.fill(x, F + 1, F + 9, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 10, z, v(Blocks.PURPLE_STAINED_GLASS)); w.set(x, F + 9, z, glow(9)); }
                if (rb && !ra && u(seed, cx, cz, 2081) < 0.12 && a >= 18 && a < 32 && b >= 2 && b <= 5) { boolean e = b == 2 || b == 5 || a == 18 || a == 31; w.set(x, F + 1, z, v(Blocks.BLACK_CONCRETE)); w.set(x, F + 5, z, m("bus_side")); if (e) w.fill(x, F + 2, F + 4, z, fm(a, 4) == 0 ? m("bus_side") : v(Blocks.PURPLE_STAINED_GLASS)); if (b == 5 && a >= 20 && a <= 21) w.fill(x, F + 1, F + 4, z, AIR); if (!e && fm(a, 3) == 0) w.set(x, F + 2, z, seat("seat_blue", WEST)); }         // 34 路公車
                return;
            }
            int p = a - 13, q = b - 13, W = B - 13, kind = ri(seed, cx, cz, 2082, 7), rim = Math.min(Math.min(p, W - 1 - p), Math.min(q, W - 1 - q)); boolean glass = kind == 6 && u(seed, cx, cz, 2083) < 0.35; int H = kind == 0 ? 9 : 30 + ri(seed, cx, cz, 2084, 7) * 22; if (kind == 0) { rim -= 6; if (rim < 0) { w.set(x, F, z, mod(ModBlocks.SIDEWALK)); return; } }
            w.set(x, F, z, v(Blocks.LIGHT_GRAY_CONCRETE)); BlockState skin = glass ? v(Blocks.MAGENTA_STAINED_GLASS) : kind == 0 ? v(Blocks.CALCITE) : new BlockState[]{GRAY, v(Blocks.BRICKS), v(Blocks.DEEPSLATE_TILES), v(Blocks.STONE_BRICKS), v(Blocks.LIGHT_GRAY_CONCRETE), v(Blocks.POLISHED_DEEPSLATE), GRAY}[kind]; int s = p == 0 || p == W - 1 ? q : p;
            for (int y = 1; y <= H; y++) { int fl = fm(y, 9), set = y > H * 2 / 3 && kind > 0 ? 6 : 0, e = rim - set; if (e < 0) continue; if (e == 0) { boolean win = fl > 2 && fl < 7 && fm(s, 5) > 1 && kind > 0 || kind == 0 && fl > 2 && fl < 6 && fm(s, 7) == 3; w.set(x, F + y, z, win && !glass ? u(seed, x + y / 9 * 31L, z, 2085) < 0.04 ? v(Blocks.PEARLESCENT_FROGLIGHT) : v(Blocks.BLACK_STAINED_GLASS) : skin); } else if (fl == 0 || y == H) w.set(x, F + y, z, v(Blocks.LIGHT_GRAY_CONCRETE)); else if (glass && y < 9 && (fm(p, 6) == 0 && u(seed, fd(q, 6), cx * 31L + p, 2086) < 0.7 || fm(q, 6) == 0 && u(seed, fd(p, 6), cz * 31L + q, 2087) < 0.6)) w.set(x, F + y, z, v(Blocks.PURPLE_STAINED_GLASS)); }
            if (rim == 0 && Math.abs(p - W / 2) <= 1) w.fill(x, F + 1, F + 4, z, AIR); if (glass && p == 10 && q == 10) exit(w, x, F + 1, z, "glass");
            int lx = p - 8, lz = q - 8; if (rim > 0 && lx == 0 && lz == 0) w.fill(x, F + 1, F + H - 2, z, ladder(EAST)); if (lx == -1 && lz == 0 && rim > 0) w.fill(x, F + 1, F + H - 2, z, GRAY);
            for (int k = 0; k * 9 < H - 8 && rim > 1; k++) if (u(seed, cx * 9L + k, cz, 2088) < 0.5) { int y = F + k * 9 + 1; if (p == W / 2 && q == W / 2) w.set(x, y, z, seat("seat_blue", N)); if (p == W / 2 + 1 && q == W / 2) { w.set(x, y, z, seat("seat_black", N)); } if (p == W / 2 + 1 && q == W / 2 - 1) w.set(x, y, z, m("barbed_wire")); }
            if (rim > 0 && fm(p, 9) == 4 && fm(q, 9) == 4) w.set(x, F + 5, z, glow(5));
        }
    }

    /** 活體層級：整層都是牠。聽見你的腳步，牆就會換位置。 */
    static final class L148 extends Kit3 {
        static final int P = 60;
        final BlockState live = m("living_wall");
        L148() { super("level_148"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 30, F + 1, fd(z, P) * P + 12); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), kind = ri(seed, cx, cz, 2091, 6), H = kind == 2 ? 46 : kind == 4 ? 30 : 13; double bulge = nn(seed, x, z, 9, 2092);
            BlockState wall = kind == 0 ? v(Blocks.GRAY_TERRACOTTA) : kind == 1 ? v(Blocks.CALCITE) : kind == 3 ? m("graffiti_wall") : kind == 5 ? mod(ModBlocks.YELLOW_WALLPAPER) : live; w.fill(x, F - 8, F - 1, z, live); w.fill(x, F + H, F + 50, z, live); w.set(x, F, z, kind == 0 ? mod(ModBlocks.WET_CONCRETE) : kind == 3 ? v(Blocks.OAK_PLANKS) : kind == 5 ? mod(ModBlocks.DAMP_CARPET) : live);
            int o = a < 3 ? b : a; boolean ex = a < 3, ez = b < 3; if (ex || ez) { w.fill(x, F + 1, F + H, z, live); if (Math.abs(o - 30) <= 3 && !(ex && ez)) w.fill(x, F + 1, F + 6 - Math.max(0, Math.abs(o - 30) - 1), z, AIR); return; }
            int e = Math.min(Math.min(a - 3, P - 1 - a), Math.min(b - 3, P - 1 - b)); if (e == 0 && kind != 2 && Math.abs((a == 3 || a == P - 1 ? b : a) - 30) > 3) { w.fill(x, F + 1, F + H - 1, z, bulge > 0.55 ? live : wall); return; }
            if (kind == 1) { int c = Math.abs(a - 30); if (c < 11) { w.set(x, F, z, AIR); w.fill(x, F - 5, F, z, AIR); w.fill(x, F - 5, F - 1, z, WATER); } else if (c == 12 && fm(b, 6) == 0) w.fill(x, F + 1, F + H - 1, z, wall); if (c < 2) { w.set(x, F, z, fm(b, 9) == 0 ? AIR : v(Blocks.DARK_OAK_PLANKS)); } }              // 泡在黑水裡的長廊
            else if (kind == 2) { double d = Math.hypot(a - 31, b - 31); if (d < 21 && Math.abs(a - 30) > 1 && Math.abs(b - 30) > 1) { w.fill(x, F - 8, F, z, AIR); } if (d < 21 && d > 8) { int s = (int) ((Math.atan2(b - 31, a - 31) + Math.PI) / 6.283 * 40); if (d > 16) w.set(x, F + 1 + s, z, s < 40 ? half(Blocks.DARK_OAK_SLAB, false) : AIR); } }                                 // 虛空：掉下去會到別處
            else if (kind == 3) { if (a > 40 && b > 40 && bulge > 0.4) w.fill(x, F + 1, F + 1 + (int) ((bulge - 0.4) * 9), z, pick(seed, x, z, 2093, Blocks.WHITE_WOOL, Blocks.PINK_WOOL, Blocks.BLUE_WOOL, Blocks.RED_WOOL)); }
            else if (kind == 4) { int s = fm(a, 20) - 10; if (Math.abs(s) <= 2 && b > 8 && b < 50) w.set(x, F + 1 + (b - 8) / 2, z, step(Blocks.DARK_OAK_STAIRS, S, false)); if (a == 30 && b == 50) w.fill(x, F + 1, F + 20, z, live); }
            else if (kind == 5) { if (fm(a, 11) == 4 && b % 30 > 8 || fm(b, 13) == 5 && a % 27 > 6) w.fill(x, F + 1, F + H - 1, z, wall); if (a == 12 && b == 50) w.fill(x, F + 1, F + 9, z, m("copper_mirror")); }
            else { if (e == 1 && u(seed, x, z, 2094) < 0.15) w.fill(x, F + 1, F + 2, z, v(Blocks.BARREL)); if (e == 1 && fm(a + b, 9) == 0) w.fill(x, F + 1, F + H - 1, z, mod(ModBlocks.RUSTY_PIPES)); if (a == 20 && b == 5) w.fill(x, F + 3, F + 5, z, m("electric_box")); }
            if (fm(a, 14) == 9 && fm(b, 14) == 9) { boolean on = u(seed, x, z, 2095) < 0.5; w.set(x, F + H - 1, z, on ? mod(ModBlocks.DIM_BULB) : AIR); w.set(x, F + 5, z, glow(on ? 9 : 3)); }
            if (u(seed, x, z, 2096) < 0.001) w.chest(x, F + 1, z, N, h(seed, x, z, 2097));
        }
    }

    /** 椰子島：夜空裡飄著兩千座島，重力只有月球那麼大。 */
    static final class L149 extends Kit3 {
        static final int C = 84;
        L149() { super("level_149"); }
        /** {中心 x, z, 半徑, 高度}；沒有島 → null。 */
        static int[] isle(long seed, int cx, int cz, int lay) { if (u(seed, cx * 3L + lay, cz, 2101) > (lay == 1 ? 0.85 : 0.45)) return null; int r = 9 + (int) (Math.pow(u(seed, cx * 3L + lay, cz, 2102), 2) * 30); int room = Math.max(1, C - 2 * r); return new int[]{cx * C + r + ri(seed, cx * 3L + lay, cz, 2103, room), cz * C + r + ri(seed, cx * 3L + lay, cz, 2104, room), r, 60 + lay * 56 + ri(seed, cx * 3L + lay, cz, 2105, 34)}; }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 30; i++) { int[] s = isle(seed, fd(x, C) + i, fd(z, C), 1); if (s != null && s[2] > 14) return at(s[0], top(seed, s, s[0], s[1]) + 1, s[1]); } return null; }
        static int top(long seed, int[] s, int x, int z) { double t = Math.hypot(x - s[0], z - s[1]) / s[2]; double sx = (h(seed, s[0], s[1], 2106) % 100) / 500.0; return (int) (s[3] + (1 - t * t) * s[2] * 0.22 + (x - s[0]) * sx); }

        @Override public void column(Writer w, int x, int z, long seed) {
            for (int lay = 0; lay < 3; lay++) {
                int cx = fd(x, C), cz = fd(z, C); int[] s = isle(seed, cx, cz, lay); if (s == null) continue; double d = Math.hypot(x - s[0], z - s[1]) / s[2] + (nn(seed, x, z, 9, 2107 + lay) - 0.5) * 0.24; if (d >= 1) continue;
                int g = top(seed, s, x, z), under = (int) ((1 - d * d) * s[2] * 0.95 + nn(seed, x, z, 5, 2108) * 4); w.fill(x, g - under, g - 4, z, STONE); w.fill(x, Math.max(g - under, g - 3), g, z, SAND); if (d < 0.6 && s[2] > 12) w.set(x, g, z, GRASS);
                if (s[2] > 24 && Math.abs(x - s[0]) <= 5 && Math.abs(z - s[1]) <= 9) { int p = Math.abs(x - s[0]), q = Math.abs(z - s[1]), y = top(seed, s, s[0], s[1]); w.fill(x, Math.min(g, y), y, z, SAND); if (g > y) w.fill(x, y + 1, g, z, AIR); int h = 7 - p; if (q <= 9 && h > 0) { w.set(x, y + 1 + h, z, v(Blocks.BAMBOO_MOSAIC)); if (p == 5) w.fill(x, y + 1, y + 2, z, v(Blocks.STRIPPED_OAK_LOG)); if (q == 9 && p > 1) w.fill(x, y + 1, y + h, z, v(Blocks.BAMBOO_PLANKS)); if (p == 0 && q % 5 == 0) w.set(x, y + 1, z, v(q == 0 ? Blocks.CAMPFIRE : Blocks.LANTERN)); } if (p == 4 && q == 4 && x > s[0]) w.chest(x, y + 1, z, WEST, h(seed, x, z, 2109)); continue; }               // 失落一族的長屋
                if (d < 0.62) { palm(w, x, z, seed, 12, 2110 + lay * 7, (p, q) -> Math.hypot(p - s[0], q - s[1]) / s[2] < 0.5 && !(s[2] > 24 && Math.abs(p - s[0]) < 9 && Math.abs(q - s[1]) < 13) ? top(seed, s, p, q) : -1); if (u(seed, x, z, 2140) < 0.12) w.set(x, g + 1, z, v(u(seed, x, z, 2141) < 0.2 ? Blocks.ALLIUM : Blocks.FERN)); }
            }
        }
    }

    /** 一條破敗的路穿過松林，赤瞳掛在天上看著你。走再遠，都會回到同一個地方；直到鑄造廠出現。 */
    static final class L150 extends Kit3 {
        static final int P = 700;
        final BlockState rust = m("corrugated_rust"), pipe = mod(ModBlocks.RUSTY_PIPES);
        L150() { super("level_150"); }
        static double road(int z) { return Math.sin(z / 38.0) * 12 + Math.sin(z / 91.0) * 18; }
        static int ground(long seed, int x, int z) { double d = Math.abs(fm(x, P) - 350 - road(z)); return F + 6 + (int) (Math.min(1, Math.max(0, d - 6) / 30) * nn(seed, x, z, 36, 2151) * 15); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 350 + (int) Math.round(road(z)), F + 7, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 350; double d = a - road(z), ad = Math.abs(d); int kz = fd(z, 460), fz = fm(z, 460); terr(w, x, z, g, u(seed, x, z, 2152) < 0.5 ? v(Blocks.PODZOL) : GRASS, DIRT);
            double ex = fm(x, P) - 350 - 64, ez = fm(z, 460) - 230;                                               // 赤瞳：一顆完美的紅球
            { double e = ex * ex + ez * ez; if (e < 18 * 18) { int hh = (int) Math.sqrt(18 * 18 - e); w.set(x, 214 - hh, z, m("red_eye")); w.set(x, 214 + hh, z, m("red_eye")); if (e > 15 * 15) w.fill(x, 214 - hh, 214 + hh, z, m("red_eye")); } }
            if (ad <= 5) { double c = nn(seed, x, z, 5, 2153); w.set(x, g, z, c > 0.74 ? GRAVEL : c > 0.68 ? GRASS : ad < 0.6 && fm(z, 9) < 4 ? v(Blocks.YELLOW_TERRACOTTA) : mod(ModBlocks.ASPHALT)); if (c > 0.8) w.set(x, g, z, half(Blocks.COBBLESTONE_SLAB, false)); if (c > 0.68 && c < 0.72) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS)); return; }
            boolean works = u(seed, kz, 0, 2154) < 0.55; int p = (int) (d - 16), q = fz - 140;
            if (works && p >= 0 && p < 90 && q >= 0 && q < 120) { foundry(w, x, z, p, q, F + 6 , g, seed); return; }
            if (d > 6 && d < 16 && works && q > 50 && q < 60) { w.set(x, g, z, GRAVEL); return; }
            if (Outdoor2.tree(w, x, z, g, 7, 21, ad < 14 ? 0.95 : 0.75, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 2155, (s, t) -> Math.abs(fm(s, P) - 350 - road(t)) > 8 ? ground(seed, s, t) : -40)) { if (ad <= 7) return; } if (u(seed, x, z, 2156) < 0.1) w.set(x, g + 1, z, v(Blocks.FERN));
        }

        void foundry(Writer w, int x, int z, int p, int q, int y, int g, long seed) {
            w.fill(x, Math.min(g, y), y, z, mod(ModBlocks.WAREHOUSE_CONCRETE)); if (g > y) w.fill(x, y + 1, g, z, AIR); int sink = p / 9;                                                                     // 整座廠房歪著陷進土裡
            for (int k = 0; k < 3; k++) { double c = Math.hypot(p - 78, q - 20 - k * 38); if (c < 6) { int top = y + 96 - k * 17; if (c > 4) w.fill(x, y + 1, top, z, k == 1 ? rust : mod(ModBlocks.GRIMY_BRICK)); else { w.set(x, y + 1, z, v(Blocks.MAGMA_BLOCK)); if (c < 1) w.set(x, top, z, v(Blocks.CAMPFIRE)); } return; } }
            if (p > 68) { if (fm(q, 12) == 0) w.set(x, y + 14, z, pipe); return; }
            int e = Math.min(Math.min(p, 68 - p), Math.min(q, 119 - q)), H = 44 - sink; if (e == 0) { w.fill(x, y + 1, y + H, z, fm(p + q, 8) == 0 ? v(Blocks.IRON_BLOCK) : rust); if (fm(p + q, 8) > 1 && fm(p + q, 8) < 7) w.fill(x, y + 22, y + 32, z, u(seed, x, z, 2157) < 0.3 ? AIR : v(Blocks.TINTED_GLASS)); if (p == 0 && Math.abs(q - 55) < 5) w.fill(x, y + 1, y + 12, z, AIR); return; }
            w.set(x, y + H, z, fm(p, 10) < 3 && fm(q, 14) > 2 ? v(Blocks.BLACK_STAINED_GLASS) : rust); if (fm(q, 14) == 0) w.fill(x, y + H - 2, y + H - 1, z, v(Blocks.IRON_BLOCK));
            double c = Math.hypot(p - 36, q - 60); if (c < 15) {                                                  // 中央的熔爐：青綠色的燈繞了一圈
                if (c < 11) { for (int k = 1; k < 34; k++) { double r = k < 8 ? 11 : k < 20 ? 9 - (k - 8) * 0.12 : 7.5 - (k - 20) * 0.3; if (c <= r && c > r - 1.6) w.set(x, y + k, z, k % 8 == 0 ? v(Blocks.VERDANT_FROGLIGHT) : k % 4 == 0 ? pipe : v(Blocks.OXIDIZED_COPPER)); } if (c < 8) w.set(x, y + 1, z, v(Blocks.CRYING_OBSIDIAN)); } if (c > 12 && c < 14) { w.set(x, y + 16, z, mod(ModBlocks.METAL_GRATING)); if (c > 13) w.set(x, y + 17, z, IRON); } }
            if (fm(p, 17) == 0 && fm(q, 17) == 8) w.fill(x, y + 1, y + H - 1, z, v(Blocks.IRON_BLOCK)); if (fm(q, 17) == 8 && c > 14) w.set(x, y + 26, z, pipe); if (fm(p, 17) == 8 && c > 14) w.set(x, y + 30, z, v(Blocks.OXIDIZED_COPPER)); if (fm(p, 12) == 6 && fm(q, 12) == 6) { hang(w, x, z, y + H - 1, 14, SOUL); w.set(x, y + 5, z, glow(8)); }
            if (p == 60 && q == 100) exit(w, x, y + 1, z, "rusty"); if (u(seed, x, z, 2158) < 0.006) w.fill(x, y + 1, y + 2, z, v(Blocks.ANVIL));
        }
    }

    private Hundreds4() {}
}
