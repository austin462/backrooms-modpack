package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 371–386。 */
final class ThreeHundreds5 {
    /** 黯然：空的辦公室，地板破了大洞，底下是天空。掉下去會再掉回來。 */
    static final class L371 extends Kit4 {
        static final int C = 40, Y = F + 60;
        L371() { super("level_371"); }
        static double hole(long s, int x, int z) { return nn(s, x, z, 24, 5601); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 1, Y + 1, fd(z, C) * C + 1); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = 5; double k = hole(seed, x, z); boolean lane = a < 3 || b < 3; BlockState wall = m("office_blue"), wp = u(seed, cx, cz, 5602) < 0.5 ? m("office_yellow") : wall;
            boolean gone = k > 0.56 && !(lane && k < 0.66) && !(a < 5 && b < 5); int ix = fm(x, C * 4) - 100, iz = fm(z, C * 4) - 60; double di = Math.hypot(ix, iz); if (di < 26) gone = true; if (di < 26 && Math.abs(iz) < 1 && ix < 0) gone = false;
            for (int f = 0; f < 5; f++) { int y = Y + f * 7; boolean g2 = f == 0 ? gone : hole(seed + f, x, z) > 0.62 && !(lane && a < 3 && b < 3); if (!g2) { w.set(x, y, z, f == 0 && di < 26 ? m("rail_iron") : m("office_carpet")); w.set(x, y - 1, z, m("concrete_floor")); } }
            w.fill(x, Y + 34, Y + 37, z, m("concrete_floor")); if (di < 6) ball(w, x, z, di, 6, Y - 5, DIRT); if (di < 6) { w.fill(x, Y + 1, Y + 6, z, AIR); w.set(x, Y, z, m("sky_grass")); if (di < 1) { w.fill(x, Y + 1, Y + 4, z, v(Blocks.OAK_LOG)); } else if (di < 3) w.fill(x, Y + 4, Y + 5, z, leaf(Blocks.OAK_LEAVES)); return; }
            for (int f = 0; f < 5; f++) { int y = Y + f * 7; if (f == 0 && di < 26) continue; boolean g2 = f == 0 ? gone : hole(seed + f, x, z) > 0.62 && !(a < 3 && b < 3); boolean wa = (a == 3 || a == C - 1) && b >= 3, wb = (b == 3 || b == C - 1) && a >= 3; int o = wa ? b : a; if ((wa || wb) && !g2) { w.fill(x, y + 1, y + 5, z, fm(o, 9) == 4 ? wp : wall); if (fm(o, 9) > 5 && a != C - 1 && b != C - 1) w.fill(x, y + 2, y + 4, z, GLASS); if (Math.abs(o - 20) < 2 || Math.abs(o - 7) < 1) w.fill(x, y + 1, y + 3, z, AIR); if (fm(o, 27) == 12) w.set(x, y + 1, z, m("skirting_vent")); } if (!g2 && fm(x, 10) == 1 && fm(z, 10) == 1) { w.set(x, y + 6, z, LAMP); w.set(x, y + 4, z, glow(11)); } if (!g2 && !wa && !wb && a > 4 && b > 4 && fm(a, 8) == 6 && fm(b, 8) == 6 && u(seed, x, z + f, 5603) < 0.22) w.set(x, y + 1, z, m("table_white")); }
            int s = b - 24, q = a - 30; if (q >= 0 && q < 2 && s >= 0 && s < 7 && di > 28) for (int f = 0; f < 4; f++) { if (fm(f, 2) == 0 && q == 0 || fm(f, 2) == 1 && q == 1) { int y = Y + f * 7; w.fill(x, y, y + s, z, m("concrete_floor")); w.set(x, y + s + 1, z, s == 6 && f == 0 ? m("upper_step") : step(Blocks.SMOOTH_QUARTZ_STAIRS, S, false)); w.fill(x, y + s + 2, y + 10, z, AIR); } }
        }
    }

    /** 昏睡：黑天底下的白沙漠，中間有一小塊地方在作夢。每次醒來，夢都換了位置。 */
    static final class L372 extends Kit4 {
        static final int P = 1500;
        L372() { super("level_372"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + P / 2, F + 5, fd(z, P) * P + P / 2 + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - P / 2, b = fm(z, P) - P / 2; double r = Math.max(Math.abs(a), Math.abs(b)); int g = F + 4 + (r > 100 ? (int) (nn(seed, x, z, 60, 5621) * 10 * Math.min(1, (r - 100) / 50)) : 0); long s = h(seed, fd(x, P), fd(z, P), 5622); terr(w, x, z, g, r < 98 ? m("dream_floor") : m("void_white"), m("void_white")); if (r > 98) { if (r > 200 && u(seed, x, z, 5623) < 0.00015) w.fill(x, g + 1, g + 2, z, m("pure_wall")); return; }
            int qx = a < 0 ? 0 : 1, qz = b < 0 ? 0 : 1, k = fm(qx + qz * 2 + ri(s, 1, 1, 5624, 4), 4), p = Math.abs(a) - 4, q = Math.abs(b) - 4; if (p < 0 || q < 0) { if (Math.abs(a) < 2 || Math.abs(b) < 2) w.set(x, g, z, m("sidewalk")); if (Math.abs(a) == 3 && fm(b, 16) == 8 || Math.abs(b) == 3 && fm(a, 16) == 8) { w.fill(x, g + 1, g + 6, z, m("rail_iron")); w.set(x, g + 7, z, BULB); } return; }
            switch (k) {
                case 0 -> { house(w, x, z, p - 24, q - 20, g, new House(23, 17, 1, 4, m("peeling_wallpaper"), DOAK, v(Blocks.DARK_OAK_PLANKS), PANE, BULB, "living", "bed", "bath"), null, s); }     // 372.1 剝落的小屋
                case 1 -> { int W = 84, D = 40, i = p - 4, j = q - 20; if (i < 0 || j < 0 || i >= W || j >= D) return; boolean e = i == 0 || j == 0 || i == W - 1 || j == D - 1; w.set(x, g, z, m("school_floor")); w.set(x, g + 6, z, ModBlocks.st(ModBlocks.CEILING_TILE)); w.set(x, g + 7, z, CONC); boolean hall = j > 16 && j < 23, in = !hall && (fm(i, 14) == 0 || j == 16 || j == 23); if (e || in) { w.fill(x, g + 1, g + 5, z, e ? m("silver_brick") : m("cream_wall")); w.set(x, g + 1, z, m("school_stripe")); if (e && fm(i + j, 7) > 2 && fm(i + j, 7) < 6) w.fill(x, g + 2, g + 4, z, PANE); if (e && hall || (j == 16 || j == 23) && fm(i, 14) == 4) w.fill(x, g + 1, g + 3, z, AIR); return; } if (hall) { if (j == 19 && fm(i, 9) == 4) { w.set(x, g + 6, z, FLICKER); w.set(x, g + 4, z, glow(8)); } if (j == 17 && fm(i, 14) > 6) w.fill(x, g + 1, g + 2, z, m("school_locker")); return; } int u = fm(i, 14), v1 = j < 16 ? j : 39 - j; if (v1 == 1 && u > 4 && u < 10) w.fill(x, g + 2, g + 3, z, m("chalkboard")); if (v1 > 4 && v1 < 14 && fm(u, 3) == 2 && fm(v1, 3) == 0) w.set(x, g + 1, z, m("table_wood")); if (v1 > 4 && v1 < 15 && fm(u, 3) == 2 && fm(v1, 3) == 1) w.set(x, g + 1, z, seat("seat_wood", j < 16 ? N : S)); if (u == 7 && v1 == 8) w.set(x, g + 6, z, BULB); }
                case 2 -> { house(w, x, z, p - 28, q - 24, g, new House(27, 21, 2, 5, m("vinyl_siding"), m("rink_wood"), v(Blocks.DEEPSLATE_TILES), PANE, BULB, "living", "kitchen", "store", "bed", "bed", "bath"), null, s + 5); if (Math.hypot(p - 12, q - 12) < 0.8) w.fill(x, g + 1, g + 7, z, v(Blocks.OAK_LOG)); }
                default -> { w.set(x, g, z, nn(seed, x, z, 6, 5625) > 0.5 ? v(Blocks.PODZOL) : GRASS); Outdoor2.tree(w, x, z, g, 7, 14, 0.9, Blocks.DARK_OAK_LOG, leaf(Blocks.DARK_OAK_LEAVES), seed, 5626, (i, j) -> { int c = fm(i, P) - P / 2, d = fm(j, P) - P / 2; int kk = fm((c < 0 ? 0 : 1) + (d < 0 ? 0 : 1) * 2 + ri(s, 1, 1, 5624, 4), 4); return kk == 3 && Math.abs(c) > 8 && Math.abs(d) > 8 && Math.max(Math.abs(c), Math.abs(d)) < 94 ? F + 4 : -60; }); }
            }
        }
    }

    /** 霧河：灰藍色的水、枯樹、會發綠光的漿果。擺渡人的船沒有人在划。 */
    static final class L373 extends Kit4 {
        static final int R = 170;
        L373() { super("level_373"); }
        static double river(int x, int z) { return fm(z, R) - 85 + Math.sin(x / 47.0) * 16 + Math.sin(x / 19.0) * 4; }
        static int ground(long s, int x, int z) { double r = Math.abs(river(x, z)); return r < 20 ? F + 1 : F + 4 + (int) (Math.min(1, (r - 20) / 16) * (2 + nn(s, x, z, 28, 5641) * 12)); }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int t = 0; t < R; t++) { int q = fd(z, R) * R + t; double r = river(x, q); if (r > -30 && r < -25) return at(x, ground(seed, x, q) + 1, q); } return null; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 4; double r = river(x, z), rr = Math.abs(r); terr(w, x, z, g, rr < 22 ? m("river_algae") : nn(seed, x, z, 7, 5642) > 0.5 ? COARSE : v(Blocks.PODZOL), DIRT); if (g < WL) w.fill(x, g + 1, WL, z, WATER); if (rr > 17 && rr < 20 && u(seed, x, z, 5643) < 0.6) w.set(x, WL, z, m("river_algae"));
            int fx = fm(x, 260) - 130; double fr = r; if (Math.abs(fx) <= 9 && Math.abs(fr) < 3.6 - Math.max(0, Math.abs(fx) - 5) * 0.7) { boolean e = Math.abs(fr) > 2.6 - Math.max(0, Math.abs(fx) - 5) * 0.7 || Math.abs(fx) == 9; w.set(x, WL + 1, z, m("ferry_deck")); if (e) w.fill(x, WL + 1, WL + 2, z, v(Blocks.DARK_OAK_PLANKS)); if (fx == 8 && !e) { w.fill(x, WL + 2, WL + 4, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, WL + 5, z, SOUL.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, false)); } return; } if (fx > -2 && fx < 2 && r < -3.6 && r > -26) { w.set(x, WL + 1, z, m("rotten_planks")); w.fill(x, WL + 2, WL + 8, z, AIR); return; }
            if (rr < 22) return; if (Math.abs(fx - 60) <= 1 && rr > 58 && rr < 61.5 && r > 0) { int k = fx - 60; int y = ground(seed, x - k, z); w.fill(x, Math.min(g, y), y, z, DIRT); w.fill(x, y + 1, y + 4, z, k == 0 && rr < 60.5 ? AIR : m("rotten_planks")); w.set(x, y + 5, z, v(Blocks.DARK_OAK_PLANKS)); if (k == 0 && rr > 59 && rr < 60.5) w.set(x, y + 1, z, m("outhouse_pit")); return; }
            int cx = fd(x, 8), cz = fd(z, 8), tx = cx * 8 + 2 + ri(seed, cx, cz, 5644, 4), tz = cz * 8 + 2 + ri(seed, cx, cz, 5645, 4), dx = x - tx, dz = z - tz; double t = u(seed, cx, cz, 5646); if (t < 0.6 && Math.abs(river(tx, tz)) > 23) { BlockState log = t < 0.02 ? m("jet_black_tree") : v(Blocks.STRIPPED_DARK_OAK_LOG); int top = ground(seed, tx, tz) + 9 + ri(seed, cx, cz, 5647, 9); if (dx == 0 && dz == 0) { w.fill(x, g + 1, top, z, log); return; } if ((dx == 0 || dz == 0) && Math.abs(dx + dz) < 4) { int k = Math.abs(dx + dz); w.set(x, top - 3 + k - fm(dx + dz * 2, 3) * 2, z, log); } }
            if (t > 0.93 && Math.hypot(dx, dz) < 2.6) { ball(w, x, z, Math.hypot(dx, dz), 2.6, g + 1, m("limestone")); return; } double q = u(seed, x, z, 5648); if (q < 0.02) w.set(x, g + 1, z, m("green_glow_bush")); else if (q < 0.08) w.set(x, g + 1, z, v(q < 0.05 ? Blocks.DEAD_BUSH : Blocks.FERN));
        }
    }

    /** 枝繁葉茂：巨大的鐵道隧道，植物贏了。列車停在兩百公尺外，再也沒有開過。 */
    static final class L374 extends Kit4 {
        static final int P = 150, Z = 260, HW = 17;
        L374() { super("level_374"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + P / 2 - 11, F + 2, fd(z, Z) * Z + 40); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - P / 2, b = fm(z, Z), aa = Math.abs(a); double moss = nn(seed, x, z, 8, 5661); BlockState con = moss > 0.55 ? v(Blocks.MOSS_BLOCK) : m("wet_concrete"); w.fill(x, F - 6, F + 44, z, STONE);
            if (aa <= HW) {
                int top = round(a, HW + 0.5, 15); w.set(x, F, z, m("concrete_floor")); w.fill(x, F + 1, F + top - 1, z, AIR); w.fill(x, F + top, F + top + 1, z, con); if (aa > 7) w.set(x, F + 1, z, aa == 8 ? m("hazard_stripe") : con); if (aa >= HW - 1) w.fill(x, F + 1, F + top, z, con); else if (aa < 7) { w.set(x, F, z, moss > 0.6 ? v(Blocks.MOSS_BLOCK) : GRAVEL); if (aa == 5 || aa == 2) w.set(x, F + 1, z, v(Blocks.POLISHED_DEEPSLATE_SLAB)); }
                if (a == 0 && nn(seed, 0, z, 9, 5662) > 0.3) { w.set(x, F + top - 1, z, u(seed, 1, z, 5663) < 0.25 ? FLICKER : LAMP); if (fm(z, 5) == 0) w.set(x, F + top - 9, z, glow(15)); } if (aa == 10 && fm(z, 9) == 4) w.set(x, F + 7, z, glow(12)); if (aa > 2 && aa < HW - 1 && u(seed, x, z, 5664) < 0.05) w.fill(x, F + top - 1 - ri(seed, x, z, 5665, 14), F + top - 1, z, m("tunnel_vine")); else if (aa > 6 && aa < HW - 1 && u(seed, x, z, 5666) < 0.03) w.set(x, F + top - 1, z, m(u(seed, x, z, 5667) < 0.5 ? "ceiling_shroom_blue" : "ceiling_shroom_purple"));
                int tb = b - 150; if (tb >= 0 && tb < 76 && a <= 0 && a >= -7) { int p = a + 7; boolean e = p == 0 || p == 7 || tb == 0 || tb == 75; w.set(x, F + 1, z, BLACK); w.fill(x, F + 2, F + 7, z, e ? WHITE : AIR); w.set(x, F + 8, z, p == 0 || p == 7 ? AIR : WHITE); w.set(x, F + 2, z, m("linoleum")); if (e && tb > 0 && tb < 75) { w.set(x, F + 3, z, v(Blocks.BLUE_CONCRETE)); if (fm(tb, 5) > 1) w.fill(x, F + 5, F + 6, z, GLASS); if (p == 0 && fm(tb, 25) == 12) w.fill(x, F + 3, F + 5, z, m("train_open_door")); if (p == 0 && fm(tb, 25) == 5) w.set(x, F + 7, z, m("valley_express")); } else if (!e) { if ((p < 3 || p > 4) && fm(tb, 3) == 1) w.set(x, F + 3, z, m("train_seat")); if (p == 3 && fm(tb, 10) == 5) w.set(x, F + 8, z, m("dim_bulb")); if (moss > 0.62) w.set(x, F + 2, z, v(Blocks.MOSS_BLOCK)); } return; }
                if (aa > 8 && aa < HW - 1) { int cx = fd(z, 23); int fz = cx * 23 + 11, fa = 11 * (fm(cx, 2) == 0 ? 1 : -1); double d = Math.hypot(a - fa, z - fz); if (u(seed, cx, fd(x, P), 5668) < 0.5 && d < 4) { if (d < 0.7) w.fill(x, F + 2, F + 11, z, v(Blocks.STRIPPED_WARPED_STEM)); else if (d > 1) { int y = F + 11 + (int) (d * 0.8); w.set(x, y, z, fm((int) (Math.atan2(a - fa, z - fz) * 4 + 20), 3) == 0 ? v(Blocks.PINK_CONCRETE) : m("aralian_petal")); } return; } double q = u(seed, x, z, 5669); if (moss > 0.45 && q < 0.4) w.set(x, F + 2, z, v(q < 0.05 ? Blocks.FLOWERING_AZALEA : q < 0.08 ? Blocks.PINK_TULIP : Blocks.FERN)); else if (q > 0.996) w.set(x, F + 2, z, m("thick_bush")); if (aa == 14 && fm(b, 65) == 30 && q < 0.3) w.chest(x, F + 2, z, a > 0 ? WEST : EAST, h(seed, x, z, 5670)); } return; }
            int m0 = aa - HW, lb = fm(b, 65); boolean side = a > 0; if (m0 == 1 || m0 == 2) { if (lb == 32) { if (m0 == 1) exit(w, x, F + 2, z, side ? "blue" : "rusty"); w.fill(x, F + 1, F + 1, z, CONC); if (m0 == 2) w.fill(x, F + 2, F + 3, z, AIR); } if (lb == 10 && m0 == 1) w.fill(x, F + 2, F + 4, z, AIR); if (lb == 10 && m0 == 2) w.fill(x, F + 2, F + 4, z, AIR); if (lb == 50 && m0 == 1 && !side) w.fill(x, F + 2, F + 3, z, m("glow_vine_hole")); return; }
            if (m0 > 2 && m0 < 7 || lb > 7 && lb < 12 && m0 > 2) { w.set(x, F + 1, z, m("metal_grating")); w.fill(x, F + 2, F + 5, z, AIR); if (m0 == 6) w.fill(x, F + 4, F + 5, z, m("rusty_pipes")); if (m0 == 4 && fm(b, 10) == 5) { w.set(x, F + 6, z, BULB); w.set(x, F + 4, z, glow(8)); } if (m0 > 6 && fm(m0, 10) == 5 && lb == 9) w.set(x, F + 6, z, BULB); }
        }
    }

    /** 馬鈴薯田：晴天、樹、小木屋、一望無際的馬鈴薯。這裡什麼壞事都不會發生。 */
    static final class L375 extends Kit4 {
        static final int P = 260;
        L375() { super("level_375"); }
        static int ground(long s, int x, int z) { return F + 8 + (int) (nn(s, x, z, 90, 5681) * 12); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 130, sz = fd(z, P) * P + 158; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 130, b = fm(z, P) - 130, y0 = ground(seed, x - a, z - b); boolean yard = Math.abs(a) < 14 && Math.abs(b) < 14; if (yard) g = y0; int row = fm(x, 9), pr = fm(z, 48); boolean path = row == 0 || pr < 2 || yard; terr(w, x, z, g, path ? yard ? GRASS : v(Blocks.DIRT_PATH) : v(Blocks.FARMLAND).setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7), DIRT); if (yard) { if (house(w, x, z, a + 8, b + 7, y0, new House(17, 13, 1, 4, v(Blocks.SPRUCE_LOG), PLANK, v(Blocks.SPRUCE_PLANKS), PANE, m("dim_bulb"), "living", "kitchen", "bed"), null, seed)) return; }
            int i = a - 60, j = b - 10; if (Math.abs(i) <= 1 && j == 0) { w.set(x, g, z, DIRT); if (i == 0) { exit(w, x, g + 1, z, "wooden"); w.set(x, g + 3, z, m("potato_frame")); } else w.fill(x, g + 1, g + 3, z, m("potato_frame")); return; }
            if (!yard && Outdoor2.tree(w, x, z, g, 46, 8, 0.55, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 5682, (s, t) -> Math.abs(fm(s, P) - 130) < 20 && Math.abs(fm(t, P) - 130) < 34 || Math.abs(fm(s, P) - 190) < 5 ? -60 : ground(seed, s, t))) return; if (!path && Math.hypot(i, j) > 2) w.set(x, g + 1, z, v(Blocks.POTATOES).setValue(net.minecraft.world.level.block.CropBlock.AGE, 4 + ri(seed, x, z, 5683, 4)));
        }
    }

    /** 行人之難：筆直的雙線道，旁邊一條泥土路。過馬路之前先看左右，看了也沒有用。 */
    static final class L380 extends Kit4 {
        static final int R = 360;
        L380() { super("level_380"); }
        static double off(int x) { return fm(x, R) - R / 2; }
        static int ground(long s, int x, int z) { double o = Math.abs(off(x)); return F + 6 + (int) (nn(s, x, z, 50, 5701) * 16 * Math.min(1, Math.max(0, o - 16) / 40)); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, R) * R + R / 2 + 13, F + 7, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), o = (int) off(x), b = fm(z, 420); BlockState top = Math.abs(o) <= 5 ? o == 0 && fm(z, 8) < 4 ? v(Blocks.YELLOW_CONCRETE) : Math.abs(o) == 5 ? WHITE : m("deadly_road") : Math.abs(o) <= 8 ? GRAVEL : o > 11 && o < 15 ? v(Blocks.DIRT_PATH) : nn(seed, x, z, 9, 5702) > 0.6 ? v(Blocks.PODZOL) : GRASS; terr(w, x, z, g, top, DIRT); if (Math.abs(o) < 11) { if (Math.abs(o) == 9 && fm(z, 40) == 0) w.fill(x, g + 1, g + 2, z, WHITE); return; }
            if (o == 11 && fm(z, 60) == 20) { w.fill(x, g + 1, g + 3, z, m("rail_iron")); w.set(x, g + 4, z, m("crossing_sign")); return; }
            int p = o - 20, q = b - 180; if (p >= 0 && p < 60 && q >= 0 && q < 60) { w.fill(x, F + 7, F + 30, z, AIR); w.fill(x, F, F + 5, z, DIRT); w.set(x, F + 6, z, COARSE); g = F + 6;                            // 過路者的營地
                int i = fm(p, 15), j = fm(q, 15); if (q < 30) { if (i > 2 && i < 11 && j > 3 && j < 11) { int up = 4 - Math.abs(i - 7); if (up >= 0) { w.set(x, g + 1 + up, z, v(fm(fd(p, 15) + fd(q, 15), 2) == 0 ? Blocks.ORANGE_WOOL : Blocks.GREEN_WOOL)); if (up > 0 && j == 4) w.fill(x, g + 1, g + up, z, v(Blocks.WHITE_WOOL)); if (i == 7 && (j == 6 || j == 7)) w.set(x, g + 1, z, bed(Blocks.GREEN_BED, N, j == 6)); } } if (i == 13 && j == 13) w.set(x, g + 1, z, v(Blocks.CAMPFIRE)); if (p == 13 && q == 11) w.chest(x, g + 1, z, S, h(seed, x, z, 5703)); return; }
                boolean fence = p == 20 || p == 50 || q == 32 || q == 56; if (p >= 20 && p <= 50 && q >= 32 && q <= 56) { w.set(x, F + 6, z, GRAVEL); if (fence) w.fill(x, g + 1, g + 3, z, p == 35 && q == 32 ? AIR : m("mesh_fence")); else if (fm(p, 8) == 1 && fm(q, 8) < 4 && q > 36) w.fill(x, g + 1, g + 5, z, m("electric_box")); else if (fm(p, 8) == 1 && fm(q, 8) == 6) { w.fill(x, g + 1, g + 12, z, m("rail_iron")); } int k = p - 38, l = q - 34; if (k >= 0 && l >= 0 && k < 9 && l < 7) { boolean e = k == 0 || l == 0 || k == 8 || l == 6; w.fill(x, g + 1, g + 4, z, e ? m("silver_brick") : AIR); w.set(x, g + 5, z, CONC); if (l == 6 && k == 4) exit(w, x, g + 1, z, "metal"); if (l == 1 && !e && k != 4) w.fill(x, g + 1, g + 2, z, m("breaker_panel")); if (k == 4 && l == 3) w.set(x, g + 4, z, glow(10)); } } return; }
            if (Math.abs(o) > 16) { if (Outdoor2.tree(w, x, z, g, 6, 12, 0.85, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 5704, (s, t) -> Math.abs(off(s)) < 19 || off(s) > 16 && off(s) < 84 && fm(t, 420) > 176 && fm(t, 420) < 244 ? -60 : ground(seed, s, t))) return; if (u(seed, x, z, 5705) < 0.2) w.set(x, g + 1, z, v(Blocks.FERN)); }
        }
    }

    /** 舒適地窖：地牢改裝的公寓。血漬上貼了海報，刑架上鋪了床單。 */
    static final class L381 extends Kit4 {
        static final int C = 34;
        L381() { super("level_381"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 3, F + 1, fd(z, C) * C + 20); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), kind = fm(cx + cz * 2, 3); boolean cor = a < 7 || b < 7; w.fill(x, F - 3, F + 14, z, u(seed, x, z, 5721) < 0.3 ? v(Blocks.CRACKED_STONE_BRICKS) : BRICK); BlockState blood = v(Blocks.RED_TERRACOTTA);
            if (cor) { int o = a < 7 && b < 7 ? 3 : a < 7 ? a : b, run = a < 7 ? b : a; int top = round(o - 3, 3.5, 4); w.fill(x, F + 1, F + top, z, AIR); boolean node = a < 7 && b < 7; w.set(x, F, z, Math.abs(o - 3) < 2 ? v(new Block[]{Blocks.RED_WOOL, Blocks.GREEN_WOOL, Blocks.BLUE_WOOL}[kind]) : nn(seed, x, z, 5, 5722) > 0.7 ? blood : v(Blocks.POLISHED_ANDESITE)); if (!node && (o == 0 || o == 6) && !(run > 17 && run < 21)) { w.fill(x, F + 1, F + 5, z, BRICK); if (fm(run, 5) == 1) w.fill(x, F + 2, F + 3, z, m("cozy_poster")); else if (nn(seed, x, z, 3, 5723) > 0.7) w.set(x, F + 1, z, blood); } if (node ? a == 3 && b == 3 : o == 3 && fm(run, 9) == 4) { w.set(x, F + 7, z, HUNG); w.set(x, F + 3, z, glow(8)); } if (a < 7 && b == 7 && u(seed, cx, cz, 5724) < 0.12) { w.fill(x, F + 1, F + 7, z, BRICK); if (a == 3) exit(w, x, F + 1, z, "wooden"); } return; }
            if ((a == 7 || b == 7)) { int o = a == 7 ? b : a; if (o > 17 && o < 21) w.fill(x, F + 1, F + 3, z, AIR); return; } int p = a - 8, q = b - 8; if (p > 24 || q > 24) return; int i = fm(p, 13), j = fm(q, 13); if (i == 12 || j == 12) { if (i == 12 && (j == 6 || j == 5) || j == 12 && (i == 6 || i == 5)) w.fill(x, F + 1, F + 3, z, AIR); return; }     // 四間房
            int room = fd(p, 13) + fd(q, 13) * 2; w.fill(x, F + 1, F + 6, z, AIR); w.set(x, F, z, Math.hypot(i - 6, j - 6) < 4 ? v(new Block[]{Blocks.RED_WOOL, Blocks.ORANGE_WOOL, Blocks.PURPLE_WOOL}[kind]) : nn(seed, x, z, 4, 5725) > 0.72 ? blood : PLANK); if (i == 6 && j == 6) { w.set(x, F + 6, z, HUNG); w.set(x, F + 4, z, glow(11)); }
            if (j == 0 && Math.abs(i - 6) < 2 && room == 0) { w.set(x, F + 1, z, i == 6 ? m("fire_salt_wall") : BRICK); w.fill(x, F + 2, F + 6, z, BRICK); } if (room == 3 && j < 2 && (i == 2 || i == 9)) w.set(x, F + 1, z, bed(kind == 0 ? Blocks.RED_BED : Blocks.BLUE_BED, N, j == 0)); if (room == 1 && i == 11) w.fill(x, F + 1, F + 4, z, fm(j, 2) == 0 ? IRON : v(Blocks.WHITE_WOOL)); if (room == 1 && Math.abs(i - 5) < 2 && j == 5) w.set(x, F + 1, z, m("table_wood")); if (room == 1 && Math.abs(i - 5) < 2 && (j == 4 || j == 6)) w.set(x, F + 1, z, seat("seat_wood", j == 4 ? S : N)); if (room == 2 && j == 0 && fm(i, 3) != 2) { w.fill(x, F + 1, F + 2, z, v(Blocks.BOOKSHELF)); } if (room == 2 && i == 1 && j == 9) w.chest(x, F + 1, z, EAST, h(seed, x, z, 5726)); if (room == 0 && j == 9 && i > 3 && i < 9) w.set(x, F + 1, z, seat("seat_red", N)); if (room == 2 && i == 9 && j == 8) { w.fill(x, F + 3, F + 6, z, CHAIN); w.set(x, F + 2, z, v(Blocks.POTTED_FERN)); w.set(x, F + 1, z, m("table_wood")); }
        }
    }

    /** 小巷：雨停在半路上。每盞路燈的樣式都不一樣，每扇亮著的門都鎖著。 */
    static final class L386 extends Kit4 {
        static final int C = 26;
        L386() { super("level_386"); }
        static int alt(long s, int cx, int cz) { return ri(s, cx, cz, 5741, 3) * 3; }
        /** 巷子地面的高度：每個路口一個高度，中間用樓梯接。 */
        static int ground(long s, int x, int z) { int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); int g0 = alt(s, cx, cz); if (a < 6 && b < 6) return F + g0; int g1 = a < 6 ? alt(s, cx, cz + 1) : alt(s, cx + 1, cz), t = (a < 6 ? b : a) - 10; int d = g1 - g0; return F + g0 + (d == 0 ? 0 : Integer.signum(d) * Math.min(Math.abs(d), Math.max(0, t))); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, C) * C + 3, sz = fd(z, C) * C + 3; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); boolean al = a < 6, bl = b < 6; w.set(x, 0, z, BEDROCK); w.fill(x, F - 14, F - 1, z, STONE); if (al || bl) { int g = ground(seed, x, z); w.fill(x, F - 4, g, z, CONC); w.set(x, g, z, nn(seed, x, z, 6, 5742) > 0.6 ? m("wet_asphalt") : m("asphalt")); int o = al && bl ? 3 : al ? a : b, run = al ? b : a; if (al && bl) { if (a == 3 && b == 3 && u(seed, cx, cz, 5743) < 0.6) { w.fill(x, g + 1, g + 7, z, m("rail_iron")); w.set(x, g + 8, z, v(Blocks.OCHRE_FROGLIGHT)); } return; } if (o == 1 && fm(run, 26) == 16 || o == 4 && fm(run, 26) == 8) { int k = ri(seed, cx * 2 + (al ? 1 : 0), cz, 5744, 3); int len = 4 + k; w.fill(x, g + 1, g + len, z, k == 0 ? v(Blocks.DARK_OAK_FENCE) : m("rail_iron")); w.set(x, g + len + 1, z, k == 0 ? LANTERN : k == 1 ? v(Blocks.OCHRE_FROGLIGHT) : m("work_lamp")); } if (u(seed, x, z, 5745) < 0.012) w.set(x, g + 5 + ri(seed, x, z, 5746, 20), z, m(new String[]{"cardboard", "tire", "traffic_cone", "grey_umbrella", "crumpled_note"}[ri(seed, x, z, 5747, 5)])); if ((o == 0 || o == 5) && u(seed, x, z, 5748) < 0.04) w.set(x, g + 1, z, m(u(seed, x, z, 5749) < 0.5 ? "cardboard" : "sandbag")); return; }
            int H = F + 26 + ri(seed, cx, cz, 5750, 34); BlockState wall = v(new Block[]{Blocks.GRAY_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.STONE, Blocks.BRICKS}[ri(seed, cx, cz, 5751, 4)]); if (a > 6 && a < C - 1 && b > 6 && b < C - 1) { w.fill(x, H - 1, H, z, CONC); return; } w.fill(x, F - 2, H, z, wall); boolean fa = a == 6 || a == C - 1; int o = fa ? b : a; if (o < 7 || o > C - 2) return; int nx = a == 6 ? x - 1 : a == C - 1 ? x + 1 : x, nz = fa ? z : b == 6 ? z - 1 : z + 1, g = ground(seed, nx, nz); double t = u(seed, cx * 4 + (a == 6 ? 0 : a == C - 1 ? 1 : b == 6 ? 2 : 3), cz, 5752);
            if (o == 9) { if (t < 0.3) exit(w, x, g + 1, z, t < 0.15 ? "wooden" : "dark_wood"); else if (t < 0.7) w.fill(x, g + 1, g + 2, z, m("bright_locked_door")); } if (t < 0.3 && o == 9) w.set(x, g + 3, z, m("carved_sign")); if (o > 12 && o < 21 && t > 0.35) { for (int y = 2; y < 9; y++) if (nn(seed, o + cx * 31, y + cz * 17, 4, 5753) > 0.4) w.set(x, g + y, z, m(t > 0.7 ? "graffiti_wall" : "cave_painting")); } if (fm(o, 5) == 3) for (int y = g + 12; y < H - 3; y += 6) w.fill(x, y, y + 1, z, u(seed, x + y, z, 5754) < 0.1 ? m("night_window") : BLACK);
        }
    }
}
