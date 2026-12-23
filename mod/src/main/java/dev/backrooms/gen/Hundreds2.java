package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 114–125。 */
final class Hundreds2 {
    /** 小時候的房間，懸在什麼都沒有的地方。別讓燈熄掉。家具大得像你又變回了小孩。 */
    static final class L114 extends Kit3 {
        static final int P = 192, W = 34, D = 42, H = 20;
        final BlockState wall = m("cream_wall");
        L114() { super("level_114"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 96, F + 1, fd(z, P) * P + 112); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 96 + W / 2, b = fm(z, P) - 96 + D / 2;
            if (a < 0 || b < 0 || a >= W || b >= D) return;
            w.fill(x, F - 2, F - 1, z, wall); w.set(x, F, z, v(Blocks.GRAY_WOOL)); w.fill(x, F + H, F + H + 1, z, wall);
            if (a == 0 || b == 0 || a == W - 1 || b == D - 1) {
                w.fill(x, F + 1, F + H, z, wall); w.fill(x, F + 1, F + 2, z, v(Blocks.WHITE_CONCRETE));
                if (b == D - 1 && a >= 22 && a <= 27) w.fill(x, F + 1, F + 13, z, a == 22 || a == 27 ? WHITE : a == 26 ? v(Blocks.WHITE_TERRACOTTA) : BLACK);      // 門後是黑的
                if (a == 0 && b >= 8 && b <= 13) w.fill(x, F + 9, F + 16, z, m("party_poster"));
                if (b == 0 && a >= 9 && a <= 24) w.fill(x, F + 7, F + 16, z, a == 9 || a == 24 || a == 16 || a == 17 ? WHITE : v(Blocks.BLACK_STAINED_GLASS));
                return;
            }
            if (a <= 11 && b >= 4 && b <= 22) {                                                                   // 藍色的床：大得要爬上去
                int y = F + 5; if ((a <= 2 || a == 11) && (b == 4 || b == 22)) w.fill(x, F + 1, y - 2, z, OAK);
                w.set(x, y - 1, z, OAK); w.set(x, y, z, b < 9 ? v(Blocks.WHITE_WOOL) : v(Blocks.LIGHT_BLUE_WOOL)); if (b < 8 && a > 2 && a < 10) w.set(x, y + 1, z, v(Blocks.WHITE_WOOL)); if (b == 4) w.fill(x, y, y + 5, z, OAK);
                if (b == 22 && a == 6) w.set(x, y - 1, z, OAK);
                return;
            }
            if (b == 23 && a >= 5 && a <= 7) { w.set(x, F + 1, z, OAK); w.set(x, F + 2, z, OAK); w.set(x, F + 3, z, half(Blocks.OAK_SLAB, true)); return; } if (b == 24 && a >= 5 && a <= 7) { w.set(x, F + 1, z, OAK); w.set(x, F + 2, z, half(Blocks.OAK_SLAB, false)); return; } if (b == 25 && a >= 5 && a <= 7) { w.set(x, F + 1, z, half(Blocks.OAK_SLAB, false)); return; }
            if (a <= 5 && b >= 27 && b <= 31) { w.fill(x, F + 1, F + 5, z, v(Blocks.PINK_CONCRETE)); if (a == 3 && b == 29) w.fill(x, F + 6, F + 7, z, v(Blocks.PEARLESCENT_FROGLIGHT)); return; }                                       // 粉紅凳子上的夜燈
            if (a >= 26 && b >= 6 && b <= 24) { boolean leg = (a == 26 || a == 32) && (b == 6 || b == 24); if (leg) w.fill(x, F + 1, F + 8, z, v(Blocks.BIRCH_PLANKS)); w.set(x, F + 9, z, v(Blocks.BIRCH_PLANKS)); if (a == 30 && b == 10) w.fill(x, F + 10, F + 13, z, v(Blocks.LIGHTNING_ROD)); if (a >= 29 && a <= 31 && b >= 9 && b <= 11) w.set(x, F + 14, z, v(Blocks.OCHRE_FROGLIGHT)); if (a > 27 && b > 14 && b < 20) w.set(x, F + 10, z, WHITE); return; }
            if (a >= 27 && b >= 30 && b <= 39) { w.fill(x, F + 1, F + 16, z, a == 27 ? (b == 34 || b == 35) ? v(Blocks.STRIPPED_BIRCH_WOOD) : v(Blocks.WHITE_TERRACOTTA) : BLACK); return; }             // 衣櫃
            if (Math.abs(a - 17) < 5 && Math.abs(b - 28) < 5) w.set(x, F + 1, z, v(Blocks.PINK_CARPET));
            if (fm(a, 11) == 6 && fm(b, 14) == 7) w.set(x, F + 7, z, glow(9));
        }
    }

    /** 檔案庫：架子高到得搭梯子，一排接一排，沒有盡頭。衰敗區的紙已經爛成一片。 */
    static final class L115 extends Kit3 {
        static final int AI = 9, CR = 60, H = 26;
        L115() { super("level_115"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, F + 1, fd(z, CR) * CR + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, AI), b = fm(z, CR), cx = fd(x, AI), cz = fd(z, CR); double rot = nn(seed, x, z, 130, 1601); boolean bad = rot > 0.62;
            w.fill(x, F - 2, F - 1, z, STONE); w.set(x, F, z, bad ? pick(seed, x, z, 1602, Blocks.MUD, Blocks.COARSE_DIRT, Blocks.MOSS_BLOCK) : mod(ModBlocks.CONCRETE_FLOOR)); w.set(x, F + H, z, mod(ModBlocks.WAREHOUSE_CONCRETE));
            if (fm(z, 6) == 0) w.set(x, F + H - 1, z, v(Blocks.IRON_BLOCK));
            boolean fire = fd(cx, 14) * 14 == cx && b >= 30 && b <= 33;
            if (b < 9) {                                                                                         // 橫向的主走道
                if (b == 4 && a == 4) { w.fill(x, F + H - 5, F + H - 1, z, CHAIN); w.set(x, F + H - 6, z, bad ? DEAD : LAMP); w.set(x, F + 6, z, glow(bad ? 4 : 13)); }
                if (b == 1 && a == 4 && fm(cx, 6) == 0) w.set(x, F + 1, z, seat("seat_wood", S)); if (b == 0 && a >= 3 && a <= 5 && fm(cx, 6) == 0) w.set(x, F + 1, z, m("table_wood")); if (b == 0 && a == 4 && fm(cx, 6) == 0) w.set(x, F + 2, z, v(Blocks.LANTERN)); return;
            }
            if (a >= 5) {                                                                                        // 書架：四格深，每 6 格一層鐵架
                if (fm(cx, 14) == 0 && a == 5 && b == 34) { w.fill(x, F + 1, F + 5, z, v(Blocks.RED_CONCRETE)); return; }
                for (int y = F + 1; y < F + H - 2; y++) {
                    int l = fm(y - F, 5); double q = u(seed, x * 31L + y, z, 1603), gap = nn(seed, x + y * 3, z, 6, 1604);
                    if (fm(b, 10) == 9) { if (a == 5 || a == 8) w.set(x, y, z, v(Blocks.IRON_BARS)); continue; }
                    if (l == 0) { w.set(x, y, z, half(Blocks.SMOOTH_STONE_SLAB, false)); continue; }
                    if (bad && gap > 0.45 || gap > 0.8) continue;
                    w.set(x, y, z, v(bad ? q < 0.5 ? Blocks.MUDDY_MANGROVE_ROOTS : Blocks.BROWN_MUSHROOM_BLOCK : q < 0.5 ? Blocks.BOOKSHELF : q < 0.8 ? Blocks.BARREL : Blocks.CHISELED_BOOKSHELF));
                }
                return;
            }
            if (a == 1 && fm(z, 20) == 14) { w.fill(x, F + 1, F + H - 4, z, ladder(EAST)); return; } if (a == 0 && fm(z, 20) == 14) { w.fill(x, F + 1, F + H - 4, z, v(Blocks.IRON_BLOCK)); return; }
            if (fire && b == 31 && a <= 4) { w.fill(x, F + 1, F + H, z, mod(ModBlocks.WAREHOUSE_CONCRETE)); if (a == 2) { exit(w, x, F + 1, z, "stairwell"); w.set(x, F + 4, z, SIGN); } return; }                                      // 消防通道
            if (a == 2 && fm(b, 12) == 6) { w.set(x, F + H - 4, z, bad || u(seed, x, z, 1605) < 0.2 ? DEAD : LAMP); w.set(x, F + H - 3, z, CHAIN); w.set(x, F + 6, z, glow(bad ? 0 : 10)); }
            if (bad && u(seed, x, z, 1606) < 0.12) w.set(x, F + 1, z, v(u(seed, x, z, 1607) < 0.6 ? Blocks.BROWN_CARPET : Blocks.RED_MUSHROOM)); else if (u(seed, x, z, 1608) < 0.002) w.chest(x, F + 1, z, EAST, h(seed, x, z, 1609));
        }
    }

    /** 福恩特斯那本墨水畫集裡的小鎮：黑色的教堂、緋紅的海、山上只有一條路。 */
    static final class L116 extends Kit3 {
        static final int P = 420;
        final BlockState ink = v(Blocks.BLACKSTONE), pale = v(Blocks.CALCITE);
        final House cot = new House(11, 12, 2, 4, v(Blocks.CALCITE), v(Blocks.DEEPSLATE_TILES), v(Blocks.DEEPSLATE_TILES), v(Blocks.GRAY_STAINED_GLASS_PANE), SOUL, "store", "bed");
        L116() { super("level_116"); }
        static int ground(long seed, int x, int z) {
            int a = fm(x, P) - 210, b = fm(z, P) - 210; double hill = Math.hypot(a, b + 120);
            double g = F + 12 + Math.max(0, 70 - hill) * 1.15 + nn(seed, x, z, 26, 1611) * 3;
            if (hill < 16) g = F + 12 + 54 * 1.15;
            if (b > 80) g = F + 14 - (b - 80) * 0.35; if (Math.abs(a) > 170) g = Math.min(g, F + 14 - (Math.abs(a) - 170) * 0.5); if (b < -190) g = Math.min(g, F + 14 - (-190 - b) * 0.6);
            return (int) g;
        }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 210, sz = fd(z, P) * P + 280; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 210, b = fm(z, P) - 210, g = ground(seed, x, z), sea = F + 6; double hill = Math.hypot(a, b + 120);
            terr(w, x, z, g, g < sea + 2 ? v(Blocks.GRAY_CONCRETE_POWDER) : hill < 66 ? pick(seed, x, z, 1612, Blocks.TUFF, Blocks.STONE, Blocks.ANDESITE) : v(Blocks.COARSE_DIRT), STONE);
            if (g < sea) { w.fill(x, g + 1, sea, z, WATER); return; }                                             // 海水的緋紅由生態域的水色給
            double path = Math.abs(a - Math.sin((b + 60) / 11.0) * Math.max(0, 14 - Math.abs(b + 85) * 0.2));
            if (hill < 74) { if (path < 2 && b > -120) { w.set(x, g, z, COBBLE); if (path >= 1 && fm(b, 9) == 0) { w.set(x, g + 1, z, v(Blocks.COBBLED_DEEPSLATE_WALL)); w.set(x, g + 2, z, v(Blocks.SOUL_LANTERN)); } } if (hill < 14) { if (hill > 12.5) w.fill(x, g + 1, g + 2 + fm(a * 3 + b, 5), z, v(Blocks.COBBLED_DEEPSLATE_WALL)); if (Math.abs(a) <= 5 && Math.abs(b + 120) <= 5) { w.fill(x, g - 9, g, z, AIR); if (a == 0 && b + 120 == 0) w.set(x, g - 9, z, m("cave_painting")); if (a == 5 && b + 120 == 0) w.fill(x, g - 9, g, z, ladder(WEST)); } } return; }                          // 聖山：山頂的洞通往峽谷
            // 黑色教堂
            int p = a, q = b - 20;
            if (Math.abs(p) <= 17 && q >= -36 && q <= 14) { church(w, x, z, p, q, g, seed); return; }
            if (Math.abs(b - 60) <= 3 || Math.abs(a) <= 3 || Math.abs(Math.abs(a) - 70) <= 2 || Math.abs(b + 30) <= 2) { w.set(x, g, z, u(seed, x, z, 1613) < 0.5 ? COBBLE : v(Blocks.COBBLED_DEEPSLATE)); if (Math.abs(a) == 3 && fm(b, 18) == 0) { w.fill(x, g + 1, g + 4, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, g + 5, z, v(Blocks.SOUL_LANTERN)); } return; }
            int hx = fm(a, 20), hz = fm(b, 20), cx = fd(x - hx, 1), cz = fd(z - hz, 1);
            if (Math.abs(a) < 150 && b > -60 && b < 76) {
                int gy = ground(seed, x - hx + 9, z - hz + 9); double kind = u(seed, x - hx, z - hz, 1614);
                boolean near = Math.abs(a - hx + 9) < 24 && Math.abs(b - hz + 9 - 10) < 36;
                boolean onRoad = false; for (int k : new int[]{0, 10}) onRoad |= Math.abs(b - hz + k + 4 - 60) <= 8 || Math.abs(a - hx + k + 4) <= 8 || Math.abs(Math.abs(a - hx + k + 4) - 70) <= 7 || Math.abs(b - hz + k + 4 + 30) <= 7;
                if (!near && !onRoad && kind < 0.8) {
                    if (hx >= 3 && hx < 16 && hz >= 3 && hz < 17) w.fill(x, g, gy, z, COBBLE);
                    if (house(w, x, z, hx - 4, hz - 4, gy, cot, null, seed)) { if (hx == 6 && hz == 6) w.fill(x, cot.top(gy) + 3, cot.top(gy) + 9, z, v(Blocks.COBBLED_DEEPSLATE_WALL)); return; }
                }
            }
            if (Outdoor2.tree(w, x, z, g, 23, 10, 0.3, Blocks.DARK_OAK_LOG, AIR, seed, 1615, (s, t) -> ground(seed, s, t))) return;
            if (u(seed, x, z, 1616) < 0.1) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }

        void church(Writer w, int x, int z, int p, int q, int g, long seed) {
            int ap = Math.abs(p), y0 = F + 14, bay = fm(q, 9); w.fill(x, Math.min(g, y0), y0, z, ink);
            boolean tower = q >= 2 && ap <= 8; int hw = 12;
            if (tower) {
                int r = Math.max(ap, Math.abs(q - 9)); if (r > 7) return; int top = y0 + 66, sp = 8 - r;
                if (r >= 6) { w.fill(x, y0 + 1, top, z, r == 7 && (ap == 7 && Math.abs(q - 9) == 7 || ap == 0 || q == 9) ? v(Blocks.POLISHED_BLACKSTONE_BRICKS) : ink); int o = gothic(ap == r ? q - 9 : p, 3.2, 7); if (o > 0) { if (q > 9 && ap < 6 || q < 9 && ap < 6) w.fill(x, y0 + 1, y0 + o, z, AIR); w.fill(x, y0 + 46, y0 + 46 + o, z, v(Blocks.IRON_BARS)); } }
                else { w.set(x, y0 + 44, z, v(Blocks.DEEPSLATE_TILES)); if (r == 0) { w.fill(x, y0 + 54, top, z, CHAIN); w.set(x, y0 + 53, z, v(Blocks.BELL).setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT, net.minecraft.world.level.block.state.properties.BellAttachType.CEILING)); } }
                w.fill(x, top + 1, top + 1 + sp * sp / 2 + sp, z, v(Blocks.DEEPSLATE_TILES)); if (r == 0) { w.fill(x, top + 41, top + 47, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); }
                return;
            }
            if (q > 2 || ap > hw + 3) return;
            if (ap > hw) { if (bay == 0) w.fill(x, y0 + 1, y0 + 26 - (ap - hw) * 5, z, v(Blocks.POLISHED_BLACKSTONE_BRICKS)); return; }
            int rise = (hw - ap) * 3 / 2 + 1;
            if (ap == hw || q == -36 || q == 2) { w.fill(x, y0 + 1, y0 + 30 + (ap == hw ? 0 : rise), z, ink); int o = ap == hw ? gothic(bay - 4.5, 2.2, 14) : q == -36 ? gothic(p, 5, 18) : -1; if (o > 0) w.fill(x, y0 + 6, y0 + 4 + o, z, v(bay == 4 || p == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.RED_STAINED_GLASS)); if (q == 2 && ap <= 3) w.fill(x, y0 + 1, y0 + gothic(p, 3.5, 7), z, AIR); }
            w.fill(x, y0 + 30 + rise, y0 + 31 + rise, z, v(Blocks.DEEPSLATE_TILES)); w.set(x, y0, z, v(ap <= 1 ? Blocks.RED_CONCRETE : Blocks.POLISHED_BLACKSTONE));
            if (ap == hw || q == -36 || q == 2) return;
            if (bay == 0) { int o = gothic(p, hw, 20); w.fill(x, y0 + o, y0 + 29 + rise, z, v(Blocks.POLISHED_BLACKSTONE_BRICKS)); if (p == 0) hang(w, x, z, y0 + o - 1, 12, SOUL); if (ap == 5) w.set(x, y0 + 5, z, glow(6)); }
            if (ap >= 3 && ap <= 9 && q > -26 && fm(q, 3) == 0) w.set(x, y0 + 1, z, step(Blocks.DARK_OAK_STAIRS, S, false));
            if (q == -32 && ap <= 2) w.fill(x, y0 + 1, y0 + 2, z, v(Blocks.CHISELED_POLISHED_BLACKSTONE)); if (q == -34 && p == 0) w.fill(x, y0 + 1, y0 + 15, z, v(Blocks.CRYING_OBSIDIAN)); if (q == -34 && ap <= 3) w.set(x, y0 + 11, z, v(Blocks.CRYING_OBSIDIAN));
        }
    }

    /** 哭泣洞穴：石灰岩的峽谷，兩壁刻著故事；往下是滴水的洞。 */
    static final class L117 extends Kit3 {
        static final int P = 96;
        final BlockState lime = m("limestone"), carved = m("cave_painting");
        L117() { super("level_117"); }
        static double mid(int z) { return Math.sin(z / 47.0) * 22 + Math.sin(z / 19.0) * 7; }
        @Override public BlockPos spawn(int x, int z, long seed) { int c = fd(x, P) * P + 48; return at(c + (int) Math.round(mid(z)), F + 57, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            double d = Math.abs(fm(x, P) - 48 - mid(z)), wob = nn(seed, x, z, 13, 1621) * 5; int lip = 170 + (int) (nn(seed, x, z, 40, 1622) * 22), floor = F + 56;
            w.set(x, 0, z, BEDROCK);
            for (int y = 1; y <= lip; y++) {
                double half = 9 + wob + Math.max(0, y - floor) * 0.05 + Math.sin(y * 0.35 + z * 0.04) * 1.6;
                boolean open = y > floor && d < half;
                if (y > F && y <= floor - 6) { double c = nn(seed, x, z, 30, 1623) - Math.abs(y - (F + 26)) / 60.0; open = c > 0.36; }      // 底下的哭泣洞穴
                if (open) continue;
                int st = fm(y + (int) (nn(seed, x, z, 60, 1624) * 6), 11);
                w.set(x, y, z, y > floor + 3 && y < floor + 26 && d < half + 1.6 && u(seed, fd(z, 9), y / 9 + (d == 0 ? 0 : 1), 1625) < 0.4 ? carved : st == 0 ? v(Blocks.SMOOTH_SANDSTONE) : st < 3 ? v(Blocks.CUT_SANDSTONE) : lime);
            }
            double c = nn(seed, x, z, 30, 1623); int lo = -1, hi = -1;
            for (int y = F + 1; y <= floor - 6; y++) if (c - Math.abs(y - (F + 26)) / 60.0 > 0.36) { if (lo < 0) lo = y; hi = y; }
            if (lo > 0) {
                double s = u(seed, fd(x, 2), fd(z, 2), 1626); int gap = hi - lo;
                if (s < 0.05) { w.fill(x, lo, lo + (int) (gap * u(seed, x, z, 1627) * 0.7), z, v(Blocks.DRIPSTONE_BLOCK)); } if (s > 0.95) w.fill(x, hi - (int) (gap * u(seed, x, z, 1628) * 0.7), hi, z, v(Blocks.DRIPSTONE_BLOCK));
                if (nn(seed, x, z, 17, 1629) > 0.6) { w.set(x, lo - 1, z, WATER); } else if (u(seed, x, z, 1630) < 0.006) w.set(x, lo, z, m("glow_shroom"));
                if (c > 0.82) w.set(x, lo, z, m("wall_hole"));                                                    // 最深處：再下去就是「峽谷都」
            }
            int hole = fm(z, 120); if (d < 4 && hole > 50 && hole < 58) { w.fill(x, floor - 30, floor, z, AIR); w.fill(x, floor - 32, floor - 28, z, WATER); }             // 峽谷底通往洞穴的豎井：底下是水
            if (d < 1 && hole == 10) w.set(x, floor + 1, z, half(Blocks.SANDSTONE_SLAB, false));
            if (d >= 6 && d < 9 && u(seed, x, z, 1631) < 0.05) w.fill(x, floor + 1, floor + 1 + ri(seed, x, z, 1632, 7), z, v(Blocks.SANDSTONE_WALL));
        }
    }

    /** 沒有光的營地。帳篷、串燈、枯白的樹幹，三盞燈是你的極限；黑暗裡的東西會被擦掉。 */
    static final class L118 extends Kit3 {
        static final int P = 110;
        L118() { super("level_118"); }
        static int ground(long seed, int x, int z) { return F + 4 + (int) (nn(seed, x, z, 40, 1641) * 7); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 55, sz = fd(z, P) * P + 60; return at(sx, ground(seed, fd(x, P) * P + 55, fd(z, P) * P + 55) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 55, b = fm(z, P) - 55, cx = fd(x, P), cz = fd(z, P), yc = ground(seed, cx * P + 55, cz * P + 55); double d = Math.hypot(a, b);
            int g = d < 26 ? yc : d < 36 ? (int) (yc + (ground(seed, x, z) - yc) * (d - 26) / 10) : ground(seed, x, z);
            terr(w, x, z, g, u(seed, x, z, 1642) < 0.4 ? v(Blocks.PODZOL) : v(Blocks.COARSE_DIRT), DIRT);
            if (d < 26) {
                if (d < 1) { w.set(x, g + 1, z, v(Blocks.CAMPFIRE).setValue(net.minecraft.world.level.block.CampfireBlock.LIT, u(seed, cx, cz, 1643) < 0.3)); return; } if (d < 2.3 && d > 1.3) { w.set(x, g, z, COBBLE); return; }
                for (int k = 0; k < 4; k++) {                                                                     // 橘色的帳篷
                    int tx = k < 2 ? -14 : 14, tz = k % 2 == 0 ? -10 : 9, p = Math.abs(a - tx), q = b - tz; if (u(seed, cx * 4L + k, cz, 1644) < 0.2) continue;
                    if (p <= 4 && Math.abs(q) <= 5) { int hh = 5 - p; if (hh > 0) { w.set(x, g + hh, z, v(k == 1 ? Blocks.CYAN_WOOL : Blocks.ORANGE_WOOL)); if (Math.abs(q) == 5 && p > 1) w.fill(x, g + 1, g + hh, z, v(k == 1 ? Blocks.CYAN_WOOL : Blocks.ORANGE_WOOL)); } if (p < 3 && Math.abs(q) < 5) w.set(x, g + 1, z, p == 0 && q == 2 ? v(Blocks.LANTERN) : v(Blocks.GRAY_CARPET)); if (p == 1 && q == -2) w.chest(x, g + 1, z, S, h(seed, x, z, 1645)); return; }
                }
                if (fm(a, 10) == 0 && b == 0 && a != 0) w.fill(x, g + 1, g + 6, z, v(Blocks.SPRUCE_FENCE)); if (b == 0 && a != 0) { w.set(x, g + 7 - (fm(a, 10) > 2 && fm(a, 10) < 8 ? 1 : 0), z, fm(a, 3) == 0 && u(seed, x, z, 1646) < 0.3 ? HUNG : CHAIN.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, Direction.Axis.X)); }
                if (d > 4 && d < 5.4 && fm((int) (Math.atan2(b, a) * 4), 4) == 0) w.set(x, g + 1, z, half(Blocks.SPRUCE_SLAB, false));
                return;
            }
            int ex = ri(seed, cx, cz, 1647, 60) - 30, ez = 42;                                                    // 森林裡格格不入的東西：一扇立著的門、一座電梯、幾株玉米
            if (b == ez && Math.abs(a - ex) <= 1) { int kind = ri(seed, cx, cz, 1648, 3); if (kind == 0) { if (a == ex) exit(w, x, g + 1, z, "wooden"); } else if (kind == 1) { w.fill(x, g + 1, g + 4, z, v(Blocks.IRON_BLOCK)); if (a == ex) exit(w, x, g + 1, z, "elevator"); } else w.fill(x, g + 1, g + 3, z, v(Blocks.HAY_BLOCK)); return; }
            int tx = fm(x, 9), tz = fm(z, 9); long k = h(seed, fd(x, 9), fd(z, 9), 1649); if (tx == 1 + (int) Math.floorMod(k, 7) && tz == 1 + (int) Math.floorMod(k >> 8, 7) && (k >> 20 & 3) != 0) { int hh = 18 + (int) Math.floorMod(k >> 24, 40); w.fill(x, g + 1, g + hh, z, v((k >> 32 & 1) == 0 ? Blocks.BIRCH_LOG : Blocks.STRIPPED_BIRCH_LOG)); return; }
            if (u(seed, x, z, 1650) < 0.08) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    /** 廢棄的水上樂園。直徑五格以上的管子盤在頭上，從外面看是彩色的，裡面全是鏽。 */
    static final class L119 extends Kit3 {
        static final int P = 128;
        static final Block[] HUE = {Blocks.LIGHT_BLUE_CONCRETE, Blocks.RED_CONCRETE, Blocks.WHITE_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.BLACK_CONCRETE, Blocks.ORANGE_CONCRETE, Blocks.PINK_CONCRETE, Blocks.GRAY_CONCRETE, Blocks.SMOOTH_SANDSTONE};
        static final Block[] MARK = {Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA, Blocks.RED_GLAZED_TERRACOTTA, Blocks.WHITE_GLAZED_TERRACOTTA, Blocks.YELLOW_GLAZED_TERRACOTTA, Blocks.BLACK_GLAZED_TERRACOTTA, Blocks.ORANGE_GLAZED_TERRACOTTA, Blocks.PINK_GLAZED_TERRACOTTA, Blocks.GRAY_GLAZED_TERRACOTTA, Blocks.BROWN_GLAZED_TERRACOTTA};
        final BlockState rust = m("corrugated_rust"), tile = mod(ModBlocks.POOL_TILE);
        L119() { super("level_119"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 6, F + 1, fd(z, P) * P + 6); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), H = 78, hue = ri(seed, cx, cz, 1651, 9); double grime = nn(seed, x, z, 11, 1652);
            BlockState deck = grime > 0.66 ? m("moldy_tile") : tile;
            w.fill(x, F - 10, F - 1, z, tile); w.set(x, F, z, deck);
            boolean beam = a % 32 == 0 || b % 32 == 0; w.set(x, F + H, z, beam ? v(Blocks.IRON_BLOCK) : fm(a, 8) == 0 || fm(b, 8) == 0 ? rust : v(Blocks.LIGHT_GRAY_STAINED_GLASS)); w.set(x, F + H + 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (fm(a, 16) == 8 && fm(b, 16) == 8) { w.set(x, F + H - 1, z, u(seed, x, z, 1653) < 0.5 ? LAMP : DEAD); w.set(x, F + 46, z, glow(13)); w.set(x, F + 24, z, glow(13)); w.set(x, F + 5, z, glow(13)); }
            if (a % 32 <= 1 && b % 32 <= 1) { w.fill(x, F + 1, F + H, z, rust); return; }
            // 水池：四面是池壁，水絕對不會流出來
            int px = a - 64, pz = b - 64; double pool = Math.max(Math.abs(px) / 46.0, Math.abs(pz) / 40.0) + (nn(seed, x, z, 30, 1654) - 0.5) * 0.18;
            if (pool < 0.8) { int dep = 2 + (int) ((0.8 - pool) * 9); w.fill(x, F - dep, F, z, AIR); if (u(seed, cx, cz, 1655) < 0.75) w.fill(x, F - dep, F - 1, z, WATER); w.set(x, F - dep - 1, z, m("moldy_tile")); } else if (pool < 0.84) w.set(x, F, z, v(Blocks.WHITE_GLAZED_TERRACOTTA));
            // 滑梯塔
            double td = Math.max(Math.abs(px), Math.abs(pz + 46)); if (td <= 6) { boolean leg = Math.abs(px) == 6 && Math.abs(pz + 46) == 6; if (leg) w.fill(x, F + 1, F + 58, z, v(Blocks.IRON_BLOCK)); for (int y = F + 14; y <= F + 56; y += 14) { w.set(x, y, z, mod(ModBlocks.METAL_GRATING)); if (td == 6 && !(y == F + 56 && pz + 46 == 6)) w.set(x, y + 1, z, IRON); } if (px == -4 && pz + 46 == 0) w.fill(x, F + 1, F + 57, z, ladder(EAST)); if (px == -5 && pz + 46 == 0) w.fill(x, F + 1, F + 57, z, v(Blocks.IRON_BLOCK)); }
            tube(w, x, z, px, pz, hue, seed);
            if (grime > 0.7 && u(seed, x, z, 1656) < 0.2 && pool > 0.9) w.set(x, F + 1, z, v(Blocks.MOSS_CARPET)); if (pool > 0.95 && u(seed, x, z, 1657) < 0.004) w.set(x, F + 1, z, seat("seat_blue", N));
            if (a == 1 && b == 64 && u(seed, cx, cz, 1658) < 0.15) { exit(w, x, F + 1, z, "glass"); }
        }

        /** 從塔頂盤旋兩圈半往下，掉進池子：半徑 34 的螺旋管，管子外徑 4、內徑 3，底部有水流過的痕跡。 */
        void tube(Writer w, int x, int z, int px, int pz, int hue, long seed) {
            int dir = (hue & 1) == 0 ? 1 : -1; double r = Math.hypot(px, pz), ang = Math.atan2(pz, px) * dir; double R = 42;
            if (Math.abs(r - R) <= 4.5) for (int k = 0; k < 3; k++) {
                double t = (ang + Math.PI / 2) / (Math.PI * 2); t -= Math.floor(t); t += k; if (t > 2.5) break; double yc = F + 60 - t * 20.5;
                for (int y = (int) yc - 5; y <= yc + 5; y++) { double e = Math.hypot(r - R, y - yc); if (e <= 4.3) w.set(x, y, z, e > 3.3 ? (e > 3.8 ? v(HUE[hue]) : rust) : AIR); }
            }
            if (Math.abs(px) <= 3 && pz < 42 + 4 && pz >= 0) {                                                    // 最後一段：朝池子中央收口，口子裡就是那個顏色
                double yc = F + 60 - 2.5 * 20.5; if (pz > 14 && pz < 42) for (int y = (int) yc - 4; y <= yc + 4; y++) { double e = Math.hypot(px, y - yc - 1); if (e <= 4.2) w.set(x, y, z, e > 3.2 ? v(HUE[hue]) : pz == 15 ? v(MARK[hue]) : AIR); }
            }
            if (Math.abs(px) <= 3 && Math.abs(pz + 42) <= 5) w.set(x, F + 56, z, mod(ModBlocks.METAL_GRATING));
        }
    }

    /** 被毀掉的伺服器機房、什麼都沒有的白房間、連燈都沒有的黑走廊。 */
    static final class L120 extends Kit3 {
        static final int P = 54;
        final BlockState rack = m("server_rack"), off = m("server_rack_off"), panel = mod(ModBlocks.LAB_PANEL);
        L120() { super("level_120"); }
        static int kind(long seed, int cx, int cz) { return cx == 0 && cz == 0 ? 0 : ri(seed, cx, cz, 1661, 9) < 5 ? 0 : ri(seed, cx, cz, 1662, 2) + 1; }
        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, P), cz = fd(z, P); for (int i = 0; i < 40; i++) if (kind(seed, cx + i, cz) == 0) return at((cx + i) * P + 27, F + 1, cz * P + 27); return null; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), k = kind(seed, cx, cz), H = k == 0 ? 20 : k == 1 ? 30 : 12;
            BlockState wall = k == 0 ? panel : k == 1 ? WHITE : BLACK;
            w.fill(x, F - 3, F - 2, z, STONE); w.set(x, F - 1, z, k == 0 ? v(Blocks.BLACK_WOOL) : wall); w.set(x, F, z, k == 0 ? mod(ModBlocks.LAB_FLOOR) : wall); w.set(x, F + 31, z, STONE); w.fill(x, F + H, F + 30, z, wall);
            boolean ex = a < 2, ez = b < 2;
            if (ex || ez) { int o = ex ? b : a; w.fill(x, F + 1, F + H, z, wall); boolean open = Math.abs(o - 27) <= 2 && !(ex && ez); if (open) w.fill(x, F + 1, F + 5, z, AIR); if (k != 1 && ez && b == 1 && a == 12) exit(w, x, F + 1, z, "metal"); return; }
            if (k == 1) { if (fm(a, 9) == 5 && fm(b, 9) == 5) w.set(x, F + H, z, LAMP); return; }
            if (k == 2) { boolean solid = fm(a - 2, 13) > 4 && fm(b - 2, 13) > 4 && !(Math.abs(a - 27) < 3 || Math.abs(b - 27) < 3); if (solid) w.fill(x, F + 1, F + H, z, BLACK); return; }
            boolean cross = Math.abs(b - 27) <= 3, isle = fm(a, 6) >= 3;                                          // 一排排機櫃，燈一明一滅；地板有些被掀起來
            if (isle && !cross && b > 5 && b < P - 4 && a > 3 && a < P - 2) {
                boolean fallen = u(seed, fd(x, 6), fd(b, 7) + cz * 9L, 1663) < 0.14; int hh = fallen ? 2 : 7;
                if (fm(a, 6) == 4 || !fallen) for (int y = 1; y <= hh; y++) w.set(x, F + y, z, u(seed, x * 31L + y, z, 1664) < (fallen ? 0.1 : 0.55) ? rack : off);
                if (!fallen && fm(b, 9) == 0) w.fill(x, F + 8, F + H - 1, z, fm(a, 6) == 4 ? v(Blocks.CHAIN) : AIR); if (!fallen) w.set(x, F + 8, z, trap(Blocks.IRON_TRAPDOOR, N).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false));
            } else {
                if (u(seed, x, z, 1665) < 0.05) w.set(x, F, z, AIR); if (u(seed, x, z, 1666) < 0.03) w.set(x, F + 1, z, v(Blocks.BLACK_CARPET));
                if (fm(a, 12) == 7 && fm(b, 12) == 3) { w.set(x, F + H, z, u(seed, x, z, 1667) < 0.4 ? FLICKER : DEAD); w.set(x, F + 5, z, glow(4)); }
            }
        }
    }

    /** 多瑪之土：長滿針葉樹的小島，海面底下是沉沒的道路與屋子。紫眸者看著你。 */
    static final class L121 extends Kit3 {
        static final int P = 480, SEA = F + 40;
        final House drowned = new House(12, 12, 2, 4, v(Blocks.PRISMARINE), v(Blocks.DARK_PRISMARINE), v(Blocks.DARK_PRISMARINE), WATER, v(Blocks.SEA_LANTERN), "store");
        L121() { super("level_121"); }
        static int ground(long seed, int x, int z) {
            int a = fm(x, P) - 240, b = fm(z, P) - 240; double main = Math.hypot(a, b * 1.2) + (nn(seed, x, z, 34, 1671) - 0.5) * 50;
            double isle = Math.max((130 - main) * 0.32, (nn(seed, x, z, 58, 1672) - 0.7) * 110);
            return (int) (SEA + Math.max(-26, Math.min(isle > 0 ? isle + nn(seed, x, z, 9, 1673) * 4 : isle * 1.5, 44)));
        }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 240, sz = fd(z, P) * P + 240; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 240, b = fm(z, P) - 240;
            terr(w, x, z, g, g > SEA + 2 ? nn(seed, x, z, 14, 1674) > 0.6 ? STONE : v(Blocks.PODZOL) : g >= SEA - 3 ? GRAVEL : SAND, g > SEA ? DIRT : STONE);
            if (g < SEA) {
                w.fill(x, g + 1, SEA, z, WATER);
                if (g <= SEA - 14) {                                                                              // 海底的公路、路燈、屋子
                    int ra = fm(x, 96); if (ra < 9) { w.set(x, g, z, ra == 4 && fm(z, 6) < 3 ? v(Blocks.YELLOW_CONCRETE) : mod(ModBlocks.ASPHALT)); if (ra == 0 && fm(z, 24) == 0) { w.fill(x, g + 1, g + 8, z, v(Blocks.PRISMARINE_WALL)); w.set(x, g + 9, z, v(Blocks.SEA_LANTERN)); } return; }
                    int hx = fm(x, 32), hz = fm(z, 32), y = SEA - 26; if (g == y && u(seed, fd(x, 32), fd(z, 32), 1675) < 0.4 && ra > 14) house(new Writer((X, Y, Z, s) -> w.set(X, Y, Z, s.isAir() ? WATER : s), 0, 256), x, z, hx - 10, hz - 10, y, drowned, null, seed);
                    if (u(seed, x, z, 1676) < 0.06) w.set(x, g + 1, z, v(Blocks.SEAGRASS));
                }
                return;
            }
            if (Math.abs(a - 30) <= 6 && Math.abs(b - 96) <= 1) { int e = Math.abs(b - 96); w.fill(x, g + 1, g + 3, z, e == 1 ? v(Blocks.STRIPPED_SPRUCE_LOG).setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X) : AIR); w.set(x, g + 3, z, v(Blocks.SPRUCE_LOG).setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X)); if (e == 0 && a == 30) w.fill(x, g + 1, g + 2, z, m("bush_hole")); return; }                 // 奇怪的空心原木
            double camp = Math.hypot(a + 34, b); if (camp < 20 && g > SEA + 3) {                                 // 紫眸者的營地：圍一圈的石頭，中央是紫色的火
                if (camp < 1.5) w.set(x, g + 1, z, v(Blocks.SOUL_CAMPFIRE)); else if (camp > 14 && camp < 16.5 && fm((int) (Math.atan2(b, a + 34) * 9), 6) < 2) w.fill(x, g + 1, g + 6 + ri(seed, x >> 1, z >> 1, 1677, 4), z, v(Blocks.CALCITE)); else if (u(seed, x, z, 1678) < 0.02) w.set(x, g + 1, z, v(Blocks.PURPLE_CANDLE)); return; }
            if (Outdoor2.tree(w, x, z, g, 10, 17, 0.72, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 1679, (p, q) -> ground(seed, p, q))) return;
            double r = nn(seed, x, z, 6, 1680); if (r > 0.8) w.fill(x, g + 1, g + 1 + (int) ((r - 0.8) * 26), z, v(Blocks.MOSSY_COBBLESTONE)); else if (u(seed, x, z, 1681) < 0.14) w.set(x, g + 1, z, v(Blocks.FERN));
        }
    }

    /** 霓虹購物中心：四層樓的中庭、噴泉、棕櫚樹。四樓的燈是紫色的。 */
    static final class L122 extends Kit3 {
        static final int P = 128, FH = 15, TOP = FH * 4 + 6;
        L122() { super("level_122"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 20, F + 1, fd(z, P) * P + 22); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), dx = a - 64, dz = b - 64, r = Math.max(Math.abs(dx), Math.abs(dz)); boolean dead = u(seed, cx, cz, 1691) < 0.22;
            BlockState pink = dead ? v(Blocks.GRAY_CONCRETE) : mod(ModBlocks.NEON_PINK), green = dead ? v(Blocks.GRAY_CONCRETE) : mod(ModBlocks.NEON_GREEN), cyan = dead ? v(Blocks.GRAY_CONCRETE) : mod(ModBlocks.NEON_CYAN);
            w.fill(x, F - 3, F - 1, z, WHITE); w.fill(x, F + TOP, F + TOP + 1, z, WHITE);
            if (r < 28) {                                                                                          // 中庭
                double d = Math.hypot(dx, dz); w.set(x, F, z, fm(a + b, 4) == 0 ? v(Blocks.PINK_TERRACOTTA) : m("lobby_marble"));
                w.set(x, F + TOP, z, r % 9 == 0 ? pink : r % 9 == 4 ? green : v(Blocks.TINTED_GLASS));
                if (d < 8.5) { w.set(x, F, z, WHITE); if (d > 7) { w.set(x, F + 1, z, v(Blocks.QUARTZ_BLOCK)); w.set(x, F, z, cyan); } else if (d < 1.5) { w.fill(x, F + 1, F + 14, z, QUARTZ); } else if (d < 3.4) { w.fill(x, F + 1, F + 5, z, QUARTZ); if (!dead) w.set(x, F + 6, z, cyan); } else w.set(x, F + 1, z, WATER); return; }
                if (Math.abs(Math.abs(dx) - 18) <= 5 && Math.abs(Math.abs(dz) - 18) <= 5) { int p = Math.abs(dx) - 18, q = Math.abs(dz) - 18; double e = Math.hypot(p, q); if (e < 2.4) w.set(x, F + 1, z, e < 1 ? DIRT : QUARTZ); if (e < 1) { w.fill(x, F + 2, F + 13, z, v(Blocks.JUNGLE_LOG)); } int y = F + 14 - (int) (e * 0.7); if (!dead && (p == 0 || q == 0 || Math.abs(p) == Math.abs(q))) w.set(x, y, z, leaf(Blocks.JUNGLE_LEAVES)); }
                if (fm(a, 12) == 4 && fm(b, 12) == 4) { w.set(x, F + 6, z, glow(dead ? 3 : 14)); w.set(x, F + 24, z, glow(dead ? 1 : 13)); w.set(x, F + 44, z, glow(dead ? 1 : 12)); }
                return;
            }
            for (int k = 0; k < 4; k++) {
                int y = F + k * FH, c = k == 3 ? F + TOP - 1 : y + FH - 1; boolean dark = k == 3; BlockState neon = dark ? v(Blocks.PURPLE_STAINED_GLASS) : k == 1 ? green : k == 2 ? cyan : pink;
                w.set(x, y, z, dark ? v(Blocks.PURPLE_TERRACOTTA) : fm(a, 8) == 0 || fm(b, 8) == 0 ? v(Blocks.PINK_TERRACOTTA) : m("lobby_marble")); if (k > 0) w.set(x, y - 1, z, WHITE);
                boolean walk = r < 38 || a < 12 || b < 12;                                                        // 走道圍著中庭一圈，再接到下一座中庭
                if (r == 28 && k > 0) { w.set(x, y + 1, z, v(Blocks.PINK_STAINED_GLASS_PANE)); w.set(x, y - 1, z, dark ? v(Blocks.AMETHYST_BLOCK) : neon); }
                if (walk) {
                    if (fm(a, 10) == 4 && fm(b, 10) == 4) { w.set(x, c, z, dead ? DEAD : dark ? v(Blocks.PURPLE_STAINED_GLASS) : LAMP); w.set(x, y + 5, z, glow(dead ? 3 : dark ? 8 : 13)); }
                    if (fm(r, 5) == 3 && !dead) w.set(x, c, z, neon);
                    if (r == 33 && dz == 0) w.fill(x, y + 1, k == 3 ? y + 1 : c + 1, z, ladder(dx > 0 ? WEST : EAST)); else if (r == 34 && dz == 0) w.fill(x, y + 1, c + 1, z, v(Blocks.IRON_BLOCK));
                    continue;
                }
                int sx = Math.min(Math.abs(dx) >= 38 ? Math.abs(dx) - 38 : 99, 99), sz = Math.abs(dz) >= 38 ? Math.abs(dz) - 38 : 99; int front = Math.min(sx, sz); int along = sx <= sz ? b : a; int bay = fm(along, 13), shop = ri(seed, fd(along, 13) + (sx <= sz ? 100 : 0) + (dx > 0 ? 200 : 0) + (dz > 0 ? 400 : 0), cx * 7L + cz * 3L + k, 1692, 6);
                boolean corner = sx < 99 && sz < 99;
                if (front == 0 || corner) { w.fill(x, y + 1, c, z, WHITE); if (!corner && bay > 1 && bay < 11) { w.fill(x, y + 1, y + 6, z, dead ? m("mall_shutter") : bay >= 5 && bay <= 7 ? AIR : GLASS); w.fill(x, y + 8, y + 9, z, new BlockState[]{pink, green, cyan, m("diner_neon"), mod(ModBlocks.NEON_ORANGE), pink}[shop]); } if (corner) { if (a == 105 && b == 102 && k == 0) exit(w, x, y + 1, z, "glass"); } continue; }
                if (bay == 0 || front > 21) { w.fill(x, y + 1, c, z, WHITE); continue; }                          // 店面內部：大多只剩貨架
                if (front % 7 == 3 && bay == 6) { w.set(x, c, z, dead ? DEAD : new BlockState[]{mod(ModBlocks.NEON_PINK), v(Blocks.VERDANT_FROGLIGHT), v(Blocks.SEA_LANTERN), v(Blocks.SHROOMLIGHT), mod(ModBlocks.NEON_ORANGE), v(Blocks.PEARLESCENT_FROGLIGHT)}[shop]); w.set(x, y + 4, z, glow(dead ? 0 : 12)); }
                if (front > 4 && front % 5 == 0 && bay > 2 && bay < 11) { if (shop == 1) w.fill(x, y + 1, y + 4, z, m("pastry_shelf")); else if (shop == 2) w.fill(x, y + 1, y + 2, z, bay % 3 == 0 ? AIR : v(Blocks.PINK_WOOL)); else if (shop == 3) w.set(x, y + 1, z, bay % 3 == 1 ? m("table_white") : bay % 3 == 2 ? seat("seat_red", N) : AIR); else if (shop == 5) w.set(x, y + 1, z, bay == 6 ? v(Blocks.PURPLE_WOOL) : AIR); }
            }
        }
    }

    /** 一間封死的老家。一旦你開始責怪自己，一切就倒回去重來。 */
    static final class L123 extends Kit3 {
        static final int P = 160;
        final BlockState wood = v(Blocks.DARK_OAK_PLANKS), paper = m("home_wallpaper");
        L123() { super("level_123"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 80, F + 1, fd(z, P) * P + 80); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 60, b = fm(z, P) - 60; if (a < 0 || b < 0 || a > 40 || b > 40) return; int cx = fd(x, P), cz = fd(z, P);
            boolean out = a == 0 || b == 0 || a == 40 || b == 40;
            for (int k = 0; k < 3; k++) {                                                                         // 三層一模一樣的樓：一層比一層舊
                int y = F + k * 13, c = y + 12; w.set(x, y, z, k == 2 ? v(Blocks.SPRUCE_PLANKS) : wood); w.set(x, c, z, k == 2 ? wood : v(Blocks.WHITE_TERRACOTTA));
                if (out) { w.fill(x, y + 1, c, z, paper); int o = a == 0 || a == 40 ? b : a; if (fm(o, 10) >= 4 && fm(o, 10) <= 6) { w.fill(x, y + 4, y + 8, z, k == 1 && o < 20 ? v(Blocks.BRICKS) : wood); if (fm(o, 10) == 5) w.fill(x, y + 4, y + 8, z, v(Blocks.WHITE_STAINED_GLASS)); } if (b == 40 && Math.abs(a - 20) <= 1 && k == 0) w.fill(x, y + 1, y + 5, z, v(Blocks.WHITE_CONCRETE)); continue; }   // 白色的門：從裡面打不開
                boolean wall = (a == 14 || a == 26) && !(b >= 17 && b <= 20) && !(b >= 5 && b <= 7) || (b == 14 || b == 27) && (a < 14 || a > 26) && !(fm(a, 26) >= 6 && fm(a, 26) <= 8);
                if (wall) { w.fill(x, y + 1, c - 1, z, paper); w.set(x, y + 1, z, wood); if (nn(seed, x, z, 5, 1701 + k) > 0.7 - k * 0.12) w.fill(x, y + 3, y + 4, z, m("blue_peeling_bad")); continue; }
                boolean stair = a >= 18 && a <= 22 && b >= 28 && b <= 38; if (stair) { int s = b - 28; if (k < 2) { w.fill(x, y + 1, y + 1 + s, z, wood); w.set(x, y + 1 + s, z, step(Blocks.DARK_OAK_STAIRS, S, false)); w.set(x, c, z, AIR); if (b > 35) w.fill(x, y + 1 + s, y + 12, z, b == 38 ? wood : AIR); } if (k > 0) { w.set(x, y, z, b >= 38 ? wood : AIR); } continue; }
                if (k > 0 && (a == 17 || a == 23) && b >= 28 && b <= 38) w.set(x, y + 1, z, v(Blocks.DARK_OAK_FENCE));
                int ra = a < 14 ? a - 1 : a > 26 ? a - 27 : 99, rb = b < 14 ? b - 1 : b > 27 ? b - 28 : b - 15;
                if (ra < 99) { String kind = new String[]{"living", "bed", "kitchen", "bed", "bath", "bed"}[(a > 26 ? 1 : 0) + (b < 14 ? 0 : b > 27 ? 2 : 4)]; furnish(w, x, z, ra, rb, 12, 12, y, u(seed, cx * 9L + k, cz + (a > 26 ? 1 : 0) + (b > 27 ? 2 : 0), 1704) < 0.35 ? "store" : kind, seed); if (ra == 6 && rb == 6) { hang(w, x, z, c - 1, 2, k == 2 ? SOUL : HUNG); } }
                else if (fm(b, 12) == 8 && a == 20) hang(w, x, z, c - 1, 3, k == 0 ? HUNG : SOUL);
            }
        }
    }

    /** 只剩風的黎凡特古城：石灰岩的屋子一階階往上疊。你漸漸忘了自己為什麼在這裡。 */
    static final class L124 extends Kit3 {
        static final int B = 24;
        final BlockState lime = m("limestone");
        L124() { super("level_124"); }
        static int base(long seed, int cx, int cz) { return F + 6 + (int) (nn(seed, cx * B, cz * B, 170, 1711) * 60); }
        @Override public BlockPos spawn(int x, int z, long seed) { int cx = fd(x, B), cz = fd(z, B); return at(cx * B + 1, base(seed, cx, cz) + 1, cz * B + 12); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, B), cz = fd(z, B), a = fm(x, B), b = fm(z, B), y = base(seed, cx, cz);
            BlockState st = u(seed, x, z, 1712) < 0.2 ? v(Blocks.SANDSTONE) : u(seed, x, z, 1713) < 0.12 ? v(Blocks.SMOOTH_SANDSTONE) : lime;
            w.set(x, 0, z, BEDROCK); w.fill(x, y - 30, y - 1, z, STONE); w.set(x, y, z, v(Blocks.CUT_SANDSTONE));
            if (a < 4 || b < 4) {                                                                                  // 巷弄：高低差用石階接，有些地方搭著拱
                int to = a < 4 ? base(seed, cx, cz - 1) : base(seed, cx - 1, cz), o = a < 4 ? b : a; boolean both = a < 4 && b < 4; int dy = to - y;
                int hh = both ? y : dy > 0 ? Math.max(y, y + dy - o + 0) : y; w.fill(x, y, hh, z, v(Blocks.CUT_SANDSTONE)); if (!both && dy > 0 && hh > y) w.set(x, hh, z, step(Blocks.SANDSTONE_STAIRS, a < 4 ? N : WEST, false));
                int s = a < 4 ? b : a, across = a < 4 ? a : b; if (!both && s >= 13 && s <= 16 && u(seed, cx, cz, a < 4 ? 1715 : 1716) < 0.4) w.fill(x, hh + 7 + (across == 1 || across == 2 ? 1 : 0), hh + 14, z, st);
                else if (!both && s == 9 && across == 1) w.set(x, hh + 1, z, u(seed, cx, cz, 1717) < 0.4 ? v(Blocks.DECORATED_POT) : AIR);
                return;
            }
            double kind = u(seed, cx, cz, 1718); int p = a - 4, q = b - 4, W = B - 4, r = Math.min(Math.min(p, W - 1 - p), Math.min(q, W - 1 - q));
            if (kind < 0.1) {                                                                                      // 廣場：乾掉的水池、一棵橄欖樹
                double d = Math.hypot(p - 9.5, q - 9.5); if (d < 5 && d > 3.6) w.set(x, y + 1, z, half(Blocks.SMOOTH_SANDSTONE_SLAB, false)); if (d < 1) w.fill(x, y + 1, y + 6, z, v(Blocks.OAK_LOG)); if (d < 5) for (int k = 6; k < 10; k++) if (d < 5 - (k - 6) && u(seed, x + k, z, 1719) < 0.7) w.set(x, y + k, z, leaf(Blocks.AZALEA_LEAVES)); return; }
            int h1 = 10 + ri(seed, cx, cz, 1720, 3) * 7, inset = ri(seed, cx, cz, 1721, 3) * 3; boolean domed = kind > 0.8;
            for (int lv = 0; lv < 2; lv++) {
                int e = r - (lv == 0 ? 0 : 2 + inset), y0 = lv == 0 ? y : y + h1, H = lv == 0 ? h1 : 9; if (e < 0) { if (lv == 1 && r == 0 && fm(p + q, 3) != 0) w.set(x, y0 + 1, z, st); continue; }
                if (e == 0) { w.fill(x, y0 + 1, y0 + H, z, st); int o = r == p || r == W - 1 - p ? q : p, f = fm(o, 7) - 3; for (int k = 3; k < H - 3; k += 7) { int t = round(f, 1.2, 2); if (t > 0) w.fill(x, y0 + k, y0 + k + t, z, AIR); } if (Math.abs(o - 9) <= 1) w.fill(x, y0 + 1, y0 + 4 + (o == 9 ? 1 : 0), z, AIR); if (fm(o, 7) == 0) w.set(x, y0 + H - 1, z, v(Blocks.STRIPPED_OAK_WOOD)); continue; }
                double d = Math.hypot(p - 9.5, q - 9.5); if (lv == 1 && domed && d < 8) { int t = (int) Math.sqrt(Math.max(0, 64 - d * d)); w.fill(x, y0 + H + t - 1, y0 + H + t, z, v(Blocks.SMOOTH_SANDSTONE)); } else w.set(x, y0 + H, z, u(seed, cx * 5L + lv, cz, 1722) < 0.2 && d < 4 ? AIR : v(Blocks.CUT_SANDSTONE));
                if (e == 1 && q == 9 && p < 9) w.fill(x, y0 + 1, y0 + H + 1, z, ladder(EAST));
                if (lv == 0 && u(seed, x, z, 1723) < 0.01) w.set(x, y0 + 1, z, pick(seed, x, z, 1724, Blocks.DECORATED_POT, Blocks.BARREL, Blocks.WHITE_CARPET));
            }
        }
    }

    /** 一條筆直的公路，兩旁是廢棄的加油站、遠處是雪山。「道路的盡頭」之後，屋子開始不對勁。 */
    static final class L125 extends Kit3 {
        static final int P = 420, S0 = 130;
        static final int END = 1000;
        final BlockState road = mod(ModBlocks.ASPHALT);
        final House farm = new House(16, 14, 2, 5, v(Blocks.WHITE_TERRACOTTA), OAK, v(Blocks.DARK_OAK_PLANKS), AIR, DEAD, "store", "bed", "living");
        L125() { super("level_125"); }
        static int ground(long seed, int x, int z) {
            int a = fm(x, P) - 210; double d = Math.abs(a), g = F + 8 + Math.max(0, d - 40) * 0.05 * nn(seed, x, z, 30, 1731) * 4;
            if (d > 140) g += (d - 140) * 1.5 * (0.6 + nn(seed, x, z, 40, 1732)); return (int) Math.min(210, g);
        }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 226, F + 9, fd(z, S0) * S0 + 100); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 210, d = Math.abs(a), g = ground(seed, x, z), b = fm(z, S0), cx = fd(x, P), cz = fd(z, S0); int along = fm(z, END); boolean past = along > 700;                      // 每一千格，柏油就斷一次
            terr(w, x, z, g, g > 120 ? SNOW : d > 146 ? STONE : nn(seed, x, z, 11, 1733) > 0.62 ? v(Blocks.COARSE_DIRT) : v(past ? Blocks.PODZOL : Blocks.RED_SAND), v(past ? Blocks.DIRT : Blocks.RED_SANDSTONE));
            if (d <= 6) {
                if (along == 698) { w.set(x, g + 1, z, d == 6 ? v(Blocks.OAK_FENCE) : d <= 4 ? v(Blocks.OAK_FENCE) : AIR); if (d <= 3) w.fill(x, g + 2, g + 3, z, m("road_ends")); return; }
                if (!past) w.set(x, g, z, d == 0 && fm(z, 9) < 5 ? v(Blocks.YELLOW_CONCRETE) : d == 6 ? v(Blocks.WHITE_CONCRETE) : u(seed, x, z, 1734) < 0.06 ? GRAVEL : road); else if (u(seed, x, z, 1735) < Math.max(0, (760 - along) / 60.0)) w.set(x, g, z, road);
                return;
            }
            if (d > 6 && d < 9 && fm(z, 40) == 0 && a > 0 && !past) { if (d == 8) { w.fill(x, g + 1, g + 13, z, v(Blocks.STRIPPED_SPRUCE_LOG)); } } if (d >= 7 && d <= 9 && a > 0 && fm(z, 40) == 0) w.set(x, g + 12, z, v(Blocks.SPRUCE_FENCE));
            // 加油站：大拱雨棚、兩座油泵、小商店
            boolean gas = u(seed, cx, cz, 1736) < 0.55 && !past; int p = a - 10, q = b - 60;
            if (gas && p >= 0 && p < 40 && q >= 0 && q < 26) {
                w.fill(x, F + 8, g, z, mod(ModBlocks.SIDEWALK)); w.set(x, F + 8, z, mod(ModBlocks.WAREHOUSE_CONCRETE)); for (int y = F + 9; y <= g; y++) w.set(x, y, z, AIR); int y = F + 8;
                if (p <= 20) { double t = (p - 10) / 10.0; int c = y + 7 + (int) (9 * Math.sqrt(Math.max(0, 1 - t * t))); if (q > 2 && q < 23) { w.set(x, c, z, v(Blocks.RED_CONCRETE)); if (q == 3 || q == 22) w.set(x, c + 1, z, WHITE); if ((p == 0 || p == 20) && (q == 4 || q == 21)) w.fill(x, y + 1, c, z, v(Blocks.WHITE_CONCRETE)); if (p == 10 && fm(q, 6) == 3) w.set(x, c - 1, z, u(seed, x, z, 1737) < 0.5 ? LAMP : DEAD); } if (p == 10 && (q == 9 || q == 16)) { w.fill(x, y + 1, y + 2, z, v(Blocks.RED_CONCRETE)); w.set(x, y + 3, z, WHITE); } return; }
                int s = p - 22, H = 8; if (s >= 0 && s < 17 && q >= 4 && q < 24) { boolean e = s == 0 || s == 16 || q == 4 || q == 23; w.set(x, y + H, z, WHITE); if (e) { w.fill(x, y + 1, y + H, z, WHITE); if (s == 0 && q > 6 && q < 21) w.fill(x, y + 2, y + 5, z, u(seed, x, z, 1738) < 0.4 ? AIR : GLASS); if (s == 0 && (q == 13 || q == 14)) w.fill(x, y + 1, y + 4, z, AIR); } else { if (fm(s, 5) == 0 && fm(q, 9) > 2 && s > 3) w.fill(x, y + 1, y + 3, z, m("pastry_shelf")); if (s == 8 && q == 13) w.set(x, y + H, z, FLICKER); if (s == 14 && q == 20) w.chest(x, y + 1, z, N, h(seed, x, z, 1739)); } }
                return;
            }
            if (past) {                                                                                            // 扭曲的農舍：一間插在另一間上
                int hx = fm(x, 60), hz = fm(z, 60), y = ground(seed, x - hx + 28, z - hz + 27); boolean here = Math.abs(a - hx + 28) > 26 && Math.abs(a - hx + 28) < 110;
                if (here && hx > 18 && hx < 40 && hz > 18 && hz < 40) w.fill(x, Math.min(g, y), y, z, DIRT);
                if (here && house(w, x, z, hx - 20, hz - 20, y, farm, null, seed)) { int i = hx - 20, j = hz - 20; for (int n = 1; n < 6; n++) if (i > n && i < 15 && j > n / 2 && j < 13) { int t = farm.top(y) + n * 9 - 4; boolean e = i == n + 1 || i == 14 || j == n / 2 + 1 || j == 12; w.set(x, t, z, OAK); w.fill(x, t + 1, t + 8, z, e ? fm(i + j, 5) > 2 ? AIR : v(Blocks.WHITE_TERRACOTTA) : AIR); if (n == 5) w.set(x, t + 9, z, v(Blocks.DARK_OAK_PLANKS)); } if (i == 8 && j == 12 && door("wooden") != null) exit(w, x, y + 1, z, "wooden"); return; }
                if (d < 140 && Outdoor2.tree(w, x, z, g, 13, 15, 0.6, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 1740, (s, t) -> ground(seed, s, t))) return;
            }
            if (d < 140 && u(seed, x, z, 1741) < 0.03) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    private Hundreds2() {}
}
