package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 276–300（286、292、293、297 在 Wiki 上沒有頁面）。 */
final class TwoHundreds6 {
    /** 蜂巢：血流成河，白骨成山。1980 年封閉的洞口，封的是裡面的東西。 */
    static final class L276 extends Kit3 {
        L276() { super("level_276"); }
        static double n3(long s, int x, int z) { return nn(s, x, z, 46, 4101); }
        static int floor(long s, int x, int z) { return F + (int) (nn(s, x, z, 26, 4102) * 22 - 4 + Math.pow(nn(s, x, z, 60, 4103), 2) * 26); }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 400; i++) if (n3(seed, x + i, z) > 0.55 && floor(seed, x + i, z) > F + 6) return at(x + i, floor(seed, x + i, z) + 1, z); return at(x, floor(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = floor(seed, x, z), WL = F + 4; double o = n3(seed, x, z); BlockState rock = nn(seed, x, z, 7, 4104) > 0.5 ? m("rot_flesh") : v(Blocks.RED_TERRACOTTA); w.fill(x, 0, 200, z, rock); int H = (int) (Math.max(0, o - 0.34) * 190); if (H < 6) return; int top = Math.min(196, g + H + (int) (nn(seed, x, z, 6, 4105) * 7)); w.fill(x, g + 1, top, z, AIR); if (g < WL) { w.set(x, g, z, m("rot_vein")); w.fill(x, g + 1, WL, z, m("blood_river")); } boolean bone = nn(seed, x, z, 40, 4106) > 0.6; w.set(x, Math.max(g, 1), z, bone ? v(Blocks.BONE_BLOCK) : m("flesh"));
            if (bone && u(seed, x, z, 4107) < 0.05) w.fill(x, g + 1, g + 1 + ri(seed, x, z, 4108, 3), z, v(Blocks.BONE_BLOCK)); int i = fm(x, 41) - 20, j = fm(z, 41) - 20; if (Math.hypot(i, j) < 4 && H > 40) w.fill(x, g, top, z, fm(x + z, 3) == 0 ? v(Blocks.BONE_BLOCK) : m("hive_comb")); if (nn(seed, x, z, 9, 4109) > 0.72) w.fill(x, top + 1, top + 3, z, m("hive_comb")); if (fm(x, 19) == 9 && fm(z, 19) == 9) { w.set(x, g + 5, z, glow(9)); if (H > 50) w.set(x, g + 30, z, glow(8)); }
        }
    }

    /** 安保站點：不存在的保安公司，替你排好了明天的班。汽車還在組裝，只是沒有人。 */
    static final class L277 extends Kit3 {
        static final int C = 60;
        L277() { super("level_277"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 5, F + 1, fd(z, C) * C + 5); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), k = Math.floorMod(h(seed, cx, cz, 4111), 5), H = 22; w.fill(x, F - 4, F - 1, z, GRAY); w.set(x, F, z, k == 3 ? m("grimy_tile") : u(seed, x, z, 4112) < 0.02 ? m("red_ooze") : mod(ModBlocks.CONCRETE_FLOOR)); w.fill(x, F + H, F + H + 1, z, m("industrial_panel")); boolean e = a == 0 || b == 0; int o = a == 0 ? b : a; if (e) { w.fill(x, F + 1, F + H, z, o > 40 ? m("industrial_panel") : m("painted_cmu")); if (o > 24 && o < 34) { w.fill(x, F + 1, F + 9, z, AIR); if (o == 25 || o == 33) w.fill(x, F + 1, F + 9, z, m("hazard_stripe")); } else if (o == 22) w.fill(x, F + 3, F + 3, z, m("qr_code")); else if (o == 38) w.set(x, F + 4, z, m("level277_sign")); if (nn(seed, x, z, 5, 4113) > 0.75 && (o < 24 || o > 34)) w.fill(x, F + 1, F + 4, z, m("red_ooze")); return; }
            if (k <= 1) { if (Math.abs(b - 29) == 5) w.set(x, F + 1, z, m("rail_iron")); if (Math.abs(b - 29) < 5) { w.set(x, F, z, m("metal_grating")); int q = fm(a, 20) - 4; if (q >= 0 && q < 11 && Math.abs(b - 29) <= 2 && a < 57) car(w, x, F + 2, z, b - 27, 0, RED(), false, true, h(seed, cx, a / 20, 4114)); } if (Math.abs(b - 29) == 9 && fm(a, 10) == 5) { w.fill(x, F + 1, F + 6, z, v(Blocks.ORANGE_CONCRETE)); } if (Math.abs(b - 29) > 6 && Math.abs(b - 29) <= 9 && fm(a, 10) == 5) w.set(x, F + 7, z, v(Blocks.ORANGE_CONCRETE)); if (b == 29) w.set(x, F + 14, z, m("rail_iron")); }
            else if (k == 2) { int i = fm(a, 10), j = fm(b, 14); if (i < 3 && i > 0 && b > 6 && b < 54 && j > 2) for (int y = 1; y < 15; y++) w.set(x, F + y, z, fm(y, 5) == 0 ? m("rail_iron") : u(seed, x, z * 30L + y / 5, 4115) < 0.5 ? m("cardboard") : AIR); }
            else if (k == 3) { w.fill(x, F + 10, F + H, z, mod(ModBlocks.CEILING_TILE)); int i = fm(a, 12), j = fm(b, 12); if (i > 2 && i < 9 && j == 3 && u(seed, cx * 9L + a / 12, cz * 9L + b / 12, 4116) < 0.8) w.fill(x, F + 1, F + 2, z, v(Blocks.PINK_TERRACOTTA)); if (i > 2 && i < 8 && j == 5) w.set(x, F + 1, z, m("table_white")); if (i == 5 && j == 7) w.set(x, F + 1, z, seat("seat_black", N)); if (i == 5 && j == 5) w.set(x, F + 2, z, m("old_computer")); }
            else { if (fm(a, 20) == 10 && b > 8 && b < 52 && fm(b, 14) < 9) w.fill(x, F + 1, F + 6, z, m(fm(b, 14) == 4 ? "gauge_panel" : "electric_box")); if (b == 30) w.set(x, F + 11, z, m("metal_grating")); if (fm(a, 15) == 7 && fm(b, 15) == 7) w.fill(x, F + 1, F + H, z, m("rusty_pipes")); } if (fm(a, 15) == 7 && fm(b, 15) == 4) { w.set(x, F + (k == 3 ? 10 : H), z, ri(seed, x, z, 4117, 3) == 0 ? FLICKER : LAMP); w.set(x, F + 6, z, glow(11)); }
        }
        static BlockState RED() { return v(Blocks.LIGHT_GRAY_CONCRETE); }
    }

    /** 千屋之墟：你在這裡沒有身體。鏡子、椅子、豎琴，都在等一個不是人的房客。 */
    static final class L278 extends Kit3 {
        static final int C = 48;
        L278() { super("level_278"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 24, F + 1, fd(z, C) * C + 40); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = 30; BlockState wall = m("hermetic_plaster"); w.fill(x, F - 3, F, z, m("sand_dust")); w.fill(x, F + H, F + H + 1, z, wall); if (a == 0 || b == 0) { int o = a == 0 ? b : a, d = gothic(o - 24, 5, 12); w.fill(x, F + 1, F + H, z, fm(o, 12) == 0 ? v(Blocks.STRIPPED_MANGROVE_LOG) : wall); w.fill(x, F + 1, F + 2, z, v(Blocks.MANGROVE_PLANKS)); if (d > 0) w.fill(x, F + 1, F + d, z, AIR); return; }
            int s = Math.abs(a - 24); if (b == 6 && s <= 5) { w.fill(x, F + 1, F + 16 - s, z, v(Blocks.STRIPPED_MANGROVE_LOG)); if (s < 3) w.fill(x, F + 4, F + 11, z, m("washroom_mirror")); } if (b > 6 && b < 11 && s <= 4) w.set(x, F + 1, z, m("dinner_table")); if (a == 24 && b == 12) w.set(x, F + 1, z, seat("seat_wood", N)); int hx = a - 36; if (b == 9 && hx >= 0 && hx < 7) { if (hx == 0) w.fill(x, F + 1, F + 12, z, v(Blocks.DARK_OAK_LOG)); else { w.set(x, F + 12 - hx, z, v(Blocks.DARK_OAK_LOG)); w.set(x, F + 1, z, v(Blocks.DARK_OAK_LOG)); w.fill(x, F + 2, F + 11 - hx, z, CHAIN); } } if (a == 12 && b == 9) w.fill(x, F + 1, F + 9, z, v(Blocks.DARK_OAK_LOG)); if (a == 12 && b == 9) w.set(x, F + 10, z, LANTERN);
            double d = Math.hypot(a - 24, b - 26); if (d < 6 && u(seed, cx, cz, 4121) < 0.5) { int up = (int) Math.sqrt(36 - d * d); w.fill(x, F + 16 - up, F + 16 + up, z, m("soul_orb")); } if (fm(a, 16) == 8 && fm(b, 16) == 8) w.set(x, F + 5, z, glow(11));
        }
    }

    /** 駭人夢魘：鏡子做成的雕塑在叫你靠近。看久了，美術館就不見了。 */
    static final class L279 extends Kit3 {
        static final int C = 70;
        L279() { super("level_279"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 6, F + 1, fd(z, C) * C + 6); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = 30; boolean real = u(seed, cx, cz, 4131) < 0.3; BlockState wall = real ? m("nightmare_white") : v(Blocks.CYAN_TERRACOTTA); if (!real) wall = m("gallery_green"); w.fill(x, F - 3, F, z, real ? m("nightmare_white") : v(Blocks.LIGHT_GRAY_CONCRETE)); w.fill(x, F + H, F + H + 1, z, WHITE); if (a == 0 || b == 0) { int o = a == 0 ? b : a; w.fill(x, F + 1, F + H, z, wall); if (!real) { w.fill(x, F + 18, F + 19, z, v(Blocks.QUARTZ_BRICKS)); int d = round(fm(o, 14) - 7, 4, 22); if (d > 0) w.fill(x, F + 22, F + d, z, GLASS); } if (o > 30 && o < 40) w.fill(x, F + 1, F + 12, z, AIR); if (o == 12) { exit(w, x, F + 1, z, "metal"); w.set(x, F + 4, z, m("green_exit")); } return; }
            int i = Math.abs(a - 35), j = Math.abs(b - 38); if (i <= 24 && j <= 9) { if (i >= 23 || j >= 8) w.fill(x, F + 1, F + 4, z, m("cream_wall")); else { double p1 = Math.abs(fm(a, 16) - 8) * 1.7 + Math.abs(j - 2) * 1.3; int hh = (int) (15 - p1 + ri(seed, cx, a / 16, 4132, 5)); if (hh > 1) w.fill(x, F + 1, F + hh, z, fm(a + b, 7) == 0 ? BLACK : m("mirror_shard")); else w.set(x, F + 1, z, m("mirror_shard")); } } if (real && nn(seed, x, z, 8, 4133) > 0.7) w.fill(x, F - 2, F, z, BLACK); if (fm(a, 14) == 7 && (b == 14 || b == 60)) { w.set(x, F + 16, z, LAMP); w.set(x, F + 17, z, CHAIN); w.set(x, F + 7, z, glow(13)); }
        }
    }

    /** 霧梯：一道沒有盡頭的樓梯，穿過灰霧往上。後面有東西在數你的腳步。 */
    static final class L280 extends Kit3 {
        static final int P = 420;
        L280() { super("level_280"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 60, F + 1, fd(z, P) * P + 380); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P); boolean plat = a > 20 && a < 100 && b > 350 && b < 412; if (plat) { w.fill(x, F - 40, F, z, v(Blocks.DEEPSLATE)); w.set(x, F, z, v(Blocks.DEEPSLATE_TILES)); double c = Math.hypot(a - 32, (b - 364) * 1.0); if (c < 11) { int up = (int) (Math.sqrt(121 - c * c) * 0.9); w.fill(x, F + 1, F + up, z, v(Blocks.COBBLED_DEEPSLATE)); if (Math.abs(b - 364) < 2 && a > 33) w.fill(x, F + 1, F + 4, z, AIR); if (Math.abs(b - 364) < 2 && a == 33) w.fill(x, F + 1, F + 4, z, m("cave_mouth")); } int tx = a - 80, tz = b - 396; if (Math.abs(tx) < 5 && Math.abs(tz) < 5) { w.set(x, F + 7 - Math.abs(tx), z, v(Blocks.SPRUCE_PLANKS)); if (Math.abs(tz) == 4 && Math.abs(tx) < 4) w.fill(x, F + 1, F + 6 - Math.abs(tx), z, Math.abs(tx) < 1 ? AIR : v(Blocks.SPRUCE_PLANKS)); if (Math.abs(tx) == 4) w.fill(x, F + 1, F + 2, z, v(Blocks.SPRUCE_PLANKS)); if (tx == 0 && tz == 0) w.set(x, F + 5, z, LANTERN); } }
            // 一段四十格寬的巨大樓梯，繞著看不見的中心一直往上，跟下一區的平台接在一起
            for (int k = 0; k < 2; k++) { int y; boolean on; if (k == 0) { on = a > 50 && a < 78 && b <= 352 && b > 90; y = F + (352 - b) * 90 / 262; } else { on = b > 60 && b < 92 && a >= 50 && a < 330; y = F + 90 + (a - 50) * 85 / 280; } if (on) { int e = k == 0 ? Math.min(a - 51, 77 - a) : Math.min(b - 61, 91 - b); w.fill(x, y - 3, y, z, v(Blocks.POLISHED_BLACKSTONE)); if (k == 0 && b > 92 || k == 1 && a > 78) w.set(x, y, z, v(Blocks.DEEPSLATE_TILES)); if (e == 0) w.fill(x, y + 1, y + 2, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); if (e == 0 && fm(k == 0 ? b : a, 24) == 0) { w.set(x, y + 3, z, LANTERN); } if (e == 9 && fm(k == 0 ? b : a, 24) == 0) w.set(x, y + 5, z, glow(5)); } } if (a >= 326 && a < 334 && b > 66 && b < 86) { w.set(x, F + 175, z, v(Blocks.DEEPSLATE_TILES)); if (a == 332 && b == 76) w.set(x, F + 176, z, m("grey_umbrella")); }
            if (Math.hypot(fm(a, 70) - 35, fm(b, 70) - 35) < 4 && nn(seed, fd(x, 70) * 9, fd(z, 70) * 9, 7, 4141) > 0.5 && !(a > 46 && a < 82) && !(b > 56 && b < 96)) w.fill(x, 0, 150 + ri(seed, fd(x, 70), fd(z, 70), 4142, 60), z, v(Blocks.DEEPSLATE_BRICKS));
        }
    }

    /** 遠離孤獨：麥斯威爾說外面很危險，留下來吧。圍欄外面他沒有提。 */
    static final class L281 extends Kit3 {
        static final int P = 800;
        static final House BARN = new House(24, 18, 2, 7, v(Blocks.GRAY_CONCRETE), BLACK, v(Blocks.DEEPSLATE_TILES), PANE, LANTERN, "living", "kitchen", "bed", "empty");
        L281() { super("level_281"); }
        static double hill(long s, int x, int z) { return Math.pow(nn(s, x, z, 130, 4151), 2.6) * 130 * Math.min(1, Math.max(0, Math.hypot(fm(x, P) - 400, fm(z, P) - 412) - 26) / 110); }
        static int ground(long s, int x, int z) { return F + 8 + (int) (hill(s, x, z) + nn(s, x, z, 40, 4152) * 5); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 400, sz = fd(z, P) * P + 440; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 400, b = fm(z, P) - 400, m = Math.max(Math.abs(a), Math.abs(b)); boolean path = Math.abs(a + Math.sin(z / 17.0) * 4) < 2 && b > 20 || Math.abs(b - 40) < 2; terr(w, x, z, g, path ? v(Blocks.COARSE_DIRT) : v(Blocks.GRAY_CONCRETE_POWDER), DIRT); if (m == 340) { w.fill(x, g + 1, g + 6, z, m("mesh_fence")); w.set(x, g + 7, z, m("barbed_wire")); return; } if (m > 340) return; int hx = a + 12, hz = b - 4, gy = ground(seed, fd(x, P) * P + 400, fd(z, P) * P + 413); if (hx > -3 && hx < 28 && hz > -3 && hz < 22) { w.fill(x, Math.min(g, gy), gy, z, DIRT); if (g > gy) w.fill(x, gy + 1, g, z, AIR); if (house(w, x, z, hx, hz, gy, BARN, null, seed)) return; w.set(x, gy, z, v(Blocks.COARSE_DIRT)); return; } if (path) return;
            int i = fm(x, 64) - 30, j = fm(z, 64) - 30; if (i == 0 && j == 0 || Math.abs(i) <= 2 && j == 0) { if (i == 0) { w.fill(x, g + 1, g + 7, z, v(Blocks.DARK_OAK_FENCE)); w.fill(x, g + 4, g + 6, z, m("scarecrow_shirt")); w.set(x, g + 7, z, m("scarecrow_face")); } else { w.set(x, g + 6, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, g + 1, z, m("grey_wheat")); } return; } if (u(seed, x, z, 4153) < 0.93) { w.set(x, g + 1, z, m("grey_wheat")); if (u(seed, x, z, 4154) < 0.4) w.set(x, g + 2, z, m("grey_wheat")); }
        }
    }

    /** 艇穴：十公里長的混凝土隧道，而且每年都在變長。潛艇的艙門從裡面鎖著。 */
    static final class L282 extends Kit3 {
        static final int P = 130;
        L282() { super("level_282"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 37, F + 11, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 65, aa = Math.abs(a), seg = fd(z, 170), s = fm(z, 170), WL = F + 6; BlockState con = mod(ModBlocks.WET_CONCRETE); w.fill(x, 0, F + 74, z, con); int d = round(aa, 38, 24); if (fm(z, 34) < 3) d = round(aa, 36, 22); if (d > 0) { if (aa < 25) { w.fill(x, F - 14, F + d, z, AIR); w.fill(x, F - 14, WL, z, WATER); } else { w.fill(x, F + 11, F + d, z, AIR); w.set(x, F + 10, z, m("deck_plate")); if (aa == 25) { w.set(x, F + 10, z, v(Blocks.YELLOW_CONCRETE)); if (fm(z, 12) == 0) w.fill(x, WL - 2, F + 9, z, ladder(a > 0 ? WEST : EAST)); if (fm(z, 6) == 3) w.set(x, F + 11, z, v(Blocks.POLISHED_DEEPSLATE_WALL)); } if (aa == 35 && fm(z, 28) > 20) w.fill(x, F + 11, F + 13, z, m("cardboard")); } }
            if (s > 20 && s < 150 && u(seed, fd(x, P), seg, 4161) < 0.75) { double t = (s - 85) / 65.0, hr = 11 * Math.pow(1 - Math.pow(Math.abs(t), 3.5), 0.5), q = Math.abs(a + 4); if (q < hr) { int up = (int) Math.sqrt(hr * hr - q * q); int cy = WL - 2; w.fill(x, cy - up, cy + up, z, up > hr - 1.5 && q < 3 ? m("deck_plate") : m("sub_hull")); if (Math.abs(t) < 0.75 && hr > 9 && q < hr - 2) { int in = (int) Math.sqrt((hr - 2) * (hr - 2) - q * q); w.fill(x, cy - Math.min(3, in), cy + Math.min(in, 5), z, AIR); w.set(x, cy - 4, z, m("deck_plate")); if (fm(s, 18) == 0) w.set(x, cy + 3, z, glow(7)); if (q > 5 && fm(s, 7) < 4) w.fill(x, cy - 3, cy, z, m("gauge_panel")); if (fm(s, 26) == 0 && q > 1.5) w.fill(x, cy - 3, cy + 5, z, m("sub_hull")); } if (q < 3 && Math.abs(s - 78) < 9) { w.fill(x, cy + up, cy + up + 11, z, q > 1.5 || Math.abs(s - 78) > 7 ? m("sub_hull") : AIR); } if (a == -4 && s == 78) w.fill(x, cy - 3, cy + up + 12, z, ladder(N)); if (a == -4 && s == 77) w.fill(x, cy - 3, cy + up + 11, z, m("sub_hull")); if (a == -4 && s == 82) w.fill(x, cy + up + 11, cy + up + 20, z, m("rail_iron")); } }
            if (aa == 30 && fm(z, 28) == 20) { w.set(x, F + 15, z, glow(13)); w.set(x, F + 24, z, m("work_lamp")); } if (aa > 38 && aa < 46 && fm(z, 85) > 40 && fm(z, 85) < 47) { w.fill(x, F + 11, F + 16, z, AIR); w.set(x, F + 10, z, mod(ModBlocks.CONCRETE_FLOOR)); } if (aa >= 46 && fm(z, 85) > 40 && fm(z, 85) < 47) { w.fill(x, F + 11, F + 16, z, AIR); w.set(x, F + 10, z, mod(ModBlocks.CONCRETE_FLOOR)); if (aa == 56 && fm(z, 85) == 43) w.set(x, F + 15, z, glow(9)); }
        }
    }

    /** 遊樂天地：十五公尺高的堡壘、看不到底的球池，和一間寫著 FUN! 的休息室。=) */
    static final class L283 extends Kit3 {
        static final int C = 64;
        static final Block[] COL = {Blocks.RED_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.LIME_CONCRETE, Blocks.ORANGE_CONCRETE};
        L283() { super("level_283"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 4, F + 1, fd(z, C) * C + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), k = Math.floorMod(h(seed, cx, cz, 4171), 4), H = 40; w.fill(x, F - 22, F - 1, z, STONE); w.set(x, F, z, m("foam_mat")); w.fill(x, F + H, F + H + 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (fm(a, 16) == 4 && fm(b, 16) == 12) { w.set(x, F + H, z, LAMP); w.set(x, F + 7, z, glow(13)); w.set(x, F + 25, z, glow(11)); }
            if (a < 8 || b < 8) { if ((a == 0 || b == 0) && fm(a + b, 8) == 0) w.fill(x, F + 1, F + H - 1, z, v(COL[ri(seed, x, z, 4172, 5)])); return; }
            if (k <= 1) { int i = fm(a - 8, 8), j = fm(b - 8, 8); boolean post = i == 0 && j == 0; for (int f = 0; f < 4; f++) { int y = F + f * 8; BlockState c = v(COL[ri(seed, cx * 3L + a / 24, f, 4173, 5)]); if (f > 0) w.set(x, y, z, u(seed, fd(x, 8), fd(z, 8) * 5L + f, 4174) < 0.2 ? AIR : i == 0 || j == 0 ? c : m("foam_mat")); if ((i == 0 || j == 0) && !post) { boolean wl = u(seed, fd(x, 8) * 2L + (i == 0 ? 1 : 0), fd(z, 8) * 5L + f, 4175) < 0.5; if (wl) w.fill(x, y + 1, y + 6, z, m("play_net")); w.set(x, y + 7, z, c); }  } if (post) w.fill(x, F + 1, F + 36, z, v(Blocks.YELLOW_CONCRETE)); for (int y = 34; y < 39; y++) if (Math.abs(b - 36) < 3 && Math.max(Math.abs(b - 36), Math.abs(y - 36)) == 2) w.set(x, F + y, z, fm(a, 9) == 4 ? GLASS : v(Blocks.BLUE_CONCRETE)); if (a == 39 && Math.abs(b - 36) < 2 && u(seed, cx, cz, 4177) < 0.6) w.fill(x, F + 35, F + 37, z, m("cave_mouth")); if (i == 4 && j == 4 && u(seed, fd(x, 8), fd(z, 8), 4176) < 0.35) w.fill(x, F + 1, F + 35, z, m("play_rope")); if (a == 62 && b == 40) exit(w, x, F + 1, z, "wooden"); }
            else if (k == 2) { double d = Math.hypot(a - 36, b - 36); if (d < 26) { w.fill(x, F - 20, F + 1, z, AIR); w.fill(x, F - 20, F - 1, z, m("ball_pool")); if (d > 24.5) w.fill(x, F - 20, F + 1, z, v(Blocks.YELLOW_WOOL)); } if (d > 18 && d < 20) { int y = F + 9 + (int) (Math.toDegrees(Math.atan2(b - 36, a - 36)) + 180) / 15; w.fill(x, y, y, z, v(Blocks.RED_CONCRETE)); w.set(x, y + 3, z, v(Blocks.RED_CONCRETE)); } }
            else { int i = fm(a, 9), j = fm(b, 9); w.set(x, F, z, fm(a / 2 + b / 2, 2) == 0 ? WHITE : v(Blocks.RED_CONCRETE)); if (i > 3 && i < 6 && j > 3 && j < 6) w.set(x, F + 1, z, m("table_party")); if (j == 4 && (i == 2 || i == 7)) w.set(x, F + 1, z, seat("seat_party", i == 2 ? EAST : WEST)); int p = a - 44, q = b - 44; if (p >= 0 && p < 18 && q >= 0 && q < 16) { boolean e = p == 0 || q == 0 || p == 17 || q == 15; w.fill(x, F + 1, F + 9, z, e ? m("party_wall") : AIR); w.set(x, F + 10, z, v(Blocks.YELLOW_CONCRETE)); if (q == 0 && (p == 8 || p == 9)) w.fill(x, F + 1, F + 3, z, m("fun_door")); if (q == 0 && p > 5 && p < 12) w.set(x, F + 5, z, m("party_poster")); } if (b == 8 && a > 20 && a < 24) w.fill(x, F + 1, F + 5, z, a == 22 ? m("worried_clown") : v(Blocks.RED_CONCRETE)); }
        }
    }

    /** 需汝之地：把腳懸在水上，身旁有音響和炸食。你差一點就覺得有人在。 */
    static final class L284 extends Kit3 {
        static final int P = 380;
        static final House H1 = new House(20, 14, 3, 6, BRICK, WHITE, v(Blocks.GRAY_CONCRETE), PANE, LANTERN, "living", "kitchen", "bed", "bed");
        L284() { super("level_284"); }
        static double bank(int z, int x) { return fm(z, P) - 150 - Math.sin(x / 44.0) * 10; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sz = fd(z, P) * P + 146 + (int) (Math.sin(x / 44.0) * 10); return at(x, F + 9, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            double b = bank(z, x); int WL = F + 4, o = fm(x, 26); boolean water = b > 0 && b < 130; w.fill(x, 0, F - 8, z, STONE); if (water) { w.fill(x, F - 8, F - 6, z, MUD); w.fill(x, F - 5, WL, z, WATER); return; } double c = b <= 0 ? -b : b - 130; w.fill(x, F - 8, F + 7, z, DIRT); if (c < 12) { w.fill(x, F - 8, F + 8, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (c > 1.5 && c < 2.6 && fm(x, 9) == 0) w.set(x, F + 9, z, half(Blocks.SMOOTH_STONE_SLAB, false)); if (c > 8 && c < 9 && o == 4) { w.fill(x, F + 9, F + 14, z, IRON); w.set(x, F + 15, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, F + 13, z, glow(12)); } if (c > 3 && c < 4.2 && o == 14) w.set(x, F + 9, z, v(Blocks.JUKEBOX)); if (c > 3 && c < 4.2 && o == 16) w.set(x, F + 9, z, m("fried_snacks")); if (c > 6 && c < 7.2 && fm(x, 13) < 3) w.set(x, F + 9, z, seat("seat_wood", b <= 0 ? S : N)); return; }
            w.set(x, F + 8, z, GRASS); int hx = fm(x, 34) - 6, hz = (int) c - 34; if (c < 24 && c > 18) { w.set(x, F + 8, z, m("asphalt")); return; } if (hz >= -2 && hz < 17 && c < 60) { if (house(w, x, z, hx, b <= 0 ? 14 - hz : hz, F + 8, H1, null, seed)) return; } if (Outdoor2.tree(w, x, z, F + 8, 17, 12, 0.7, Blocks.CHERRY_LOG, leaf(Blocks.CHERRY_LEAVES), seed, 4181, (s, t) -> { double B = bank(t, s), C2 = B <= 0 ? -B : B - 130; return B > 0 && B < 130 || C2 < 13 || C2 > 16 && C2 < 58 ? -40 : F + 8; })) return; if (u(seed, x, z, 4182) < 0.3) w.set(x, F + 9, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 角骸裂谷：故事演完之後的佈景。巨石是墓碑，骨頭是道具，掌聲還沒有散。 */
    static final class L285 extends Kit3 {
        static final int P = 260;
        L285() { super("level_285"); }
        static double rift(long s, int x, int z) { return Math.abs(nn(s, x, z, 120, 4191) - 0.5) * 210; }
        static int ground(long s, int x, int z) { double r = rift(s, x, z); return (int) (F + 24 + nn(s, x, z, 44, 4192) * 14 + (r < 10 ? 0 : 0) + Math.pow(nn(s, x, z, 90, 4193), 3) * 60 - (r < 12 ? (12 - r) * 5 : 0)); }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 300; i++) if (rift(seed, x + i, z) > 22) return at(x + i, ground(seed, x + i, z) + 1, z); return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); BlockState ash = nn(seed, x, z, 8, 4194) > 0.5 ? v(Blocks.TUFF) : v(Blocks.GRAVEL); terr(w, x, z, Math.max(1, g), ash, v(Blocks.DEEPSLATE)); int cx = fd(x, P), cz = fd(z, P), a = fm(x, P) - 130, b = fm(z, P) - 130;
            int k = fm(fd(x, 52), 1), i = fm(x, 52) - 26, j = fm(z, 70) - 35, gy = ground(seed, fd(x, 52) * 52 + 26, fd(z, 70) * 70 + 35); double sc = u(seed, fd(x, 52), fd(z, 70), 4195); if (sc < 0.4 && Math.abs(j) < 3 && i > -6 && i < 16) { int H = 34 + (int) (sc * 60); if (i < 0) { w.fill(x, Math.min(g, gy) - 4, gy + H + i, z, fm(gy + i, 5) == 0 ? v(Blocks.POLISHED_TUFF) : m("monolith")); return; } int t = gy + H - i / 2; w.fill(x, t - 9, t, z, m("monolith")); }                                                                               // 折成直角的巨石
            double ax = Math.abs(a), rr = Math.hypot(a, 0); if (Math.abs(fm(b, 26) - 13) < 2 && Math.abs(b) < 92 && ax < 34) { int y = (int) Math.sqrt(34 * 34 - a * a); int base = ground(seed, cx * P + 130, cz * P + 130); w.fill(x, base + y - 3, base + y + (ax > 30 ? 0 : 1), z, v(Blocks.BONE_BLOCK)); if (ax > 30) w.fill(x, Math.min(g, base) - 3, base + y, z, v(Blocks.BONE_BLOCK)); } if (ax < 3 && Math.abs(b) < 100) { int base = ground(seed, cx * P + 130, cz * P + 130); w.fill(x, base + 32, base + 37, z, v(Blocks.BONE_BLOCK)); }                       // 橫躺的骨架，可以從肋骨底下走過去
            if (Outdoor2.tree(w, x, z, g, 13, 30, 0.5, Blocks.STRIPPED_DARK_OAK_LOG, AIR, seed, 4196, (s, t) -> nn(seed, s, t, 70, 4197) > 0.5 && rift(seed, s, t) > 14 ? ground(seed, s, t) : -40)) return; if (u(seed, x, z, 4198) < 0.006) w.fill(x, g + 1, g + 2, z, v(Blocks.BONE_BLOCK)); if (u(seed, x, z, 4199) < 0.0008) w.set(x, g + 1, z, m("fallen_curtain"));
        }
    }

    /** 故障大廳：一條走廊，數不清的黑門。鋼琴聲越來越大，你卻沒有越來越近。 */
    static final class L287 extends Kit3 {
        static final int P = 96;
        L287() { super("level_287"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 48, F + 1, z); }
        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 48, aa = Math.abs(a), i = fm(z, 8), H = 12; w.fill(x, 0, F + 40, z, STONE); if (aa > 6) return; w.set(x, F, z, m("mono_carpet")); w.fill(x, F + H, F + H + 1, z, BLACK); if (aa == 6) { w.fill(x, F + 1, F + H - 1, z, WHITE); return; } if (aa == 5) { w.fill(x, F + 1, F + H - 1, z, i == 0 ? v(Blocks.GRAY_CONCRETE) : WHITE); if (i > 2 && i < 6) { w.fill(x, F + 1, F + 5, z, BLACK); if (i == 4) { w.fill(x, F + 1, F + 3, z, m("black_door")); } } return; } w.fill(x, F + 1, F + H - 1, z, AIR); if (a == 0 && fm(z, 16) == 0) { w.set(x, F + H - 1, z, ri(seed, x, z, 4202, 5) == 0 ? FLICKER : LAMP); w.set(x, F + 6, z, glow(13)); } if (u(seed, x, z, 4203) < 0.004) w.set(x, F + 1, z, v(Blocks.LIGHT_BLUE_CARPET));
        }
    }

    /** 永夜遺光：星星一顆一顆熄了。島上的人還在，鐘每天敲一次，讓你知道方向。 */
    static final class L288 extends Kit3 {
        static final int P = 700, WL = F + 10;
        static final House HUT = new House(18, 12, 2, 5, v(Blocks.SPRUCE_PLANKS), v(Blocks.DARK_OAK_LOG), v(Blocks.DARK_OAK_PLANKS), PANE, LANTERN, "living", "kitchen", "bed", "empty");
        L288() { super("level_288"); }
        static double shore(long s, int x, int z) { return 200 + (nn(s, x, z, 60, 4211) - 0.5) * 70 - Math.hypot(fm(x, P) - 350, fm(z, P) - 350); }
        static int ground(long s, int x, int z) { double d = shore(s, x, z), pk = Math.max(0, 1 - Math.hypot(fm(x, P) - 320, fm(z, P) - 300) / 190); return d < 0 ? (int) (WL - Math.min(22, -d * 0.35)) : (int) (WL + 1 + Math.min(1, d / 30) * nn(s, x, z, 30, 4212) * 7 + Math.pow(pk, 1.7) * 150); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 380; for (int i = 0; i < 260; i++) { int sz = fd(z, P) * P + 600 - i; if (shore(seed, sx, sz) > 5) return at(sx, ground(seed, sx, sz) + 1, sz); } return at(sx, WL + 3, fd(z, P) * P + 480); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 350, b = fm(z, P) - 350; double d = shore(seed, x, z); boolean steep = Math.abs(ground(seed, x + 1, z) - g) + Math.abs(ground(seed, x, z + 1) - g) > 2; w.fill(x, 0, Math.max(0, g - 1), z, STONE); w.set(x, g, z, d < 22 ? SAND : steep ? STONE : GRASS); if (g < WL) w.fill(x, g + 1, WL, z, WATER); int hx = a - 34, hz = b + 10, gy = ground(seed, fd(x, P) * P + 393, fd(z, P) * P + 346);
            if (hx > -4 && hx < 23 && hz > -4 && hz < 17) { w.fill(x, Math.min(g, gy), gy, z, STONE); if (g > gy) w.fill(x, gy + 1, g, z, AIR); if (house(w, x, z, hx, hz, gy, HUT, null, seed)) { if (hx == 9 && hz == 6) { int t = HUT.top(gy); w.fill(x, t + 6, t + 9, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, t + 10, z, v(Blocks.GOLD_BLOCK)); } return; } w.set(x, gy, z, v(Blocks.COBBLESTONE)); return; }                                       // 半山腰的集會所，屋頂有銅鐘
            if (d > 6 && d < 14 && fm(x, 47) == 5 && fm(z, 47) < 24 && fm(z, 6) == 0) { w.set(x, g + 1, z, v(Blocks.CAMPFIRE)); w.set(x, g + 5, z, glow(10)); return; } if (Outdoor2.tree(w, x, z, g, 13, 14, 0.5, Blocks.JUNGLE_LOG, leaf(Blocks.JUNGLE_LEAVES), seed, 4213, (s, t) -> { int A = fm(s, P) - 350, B = fm(t, P) - 350; return shore(seed, s, t) > 24 && ground(seed, s, t) < F + 90 && !(A > 24 && A < 64 && B > -20 && B < 16) ? ground(seed, s, t) : -40; })) return; if (d > 22 && !steep && u(seed, x, z, 4214) < 0.25) w.set(x, g + 1, z, v(Blocks.FERN)); if (u(seed, x, z, 4215) < 0.0009 && g < F + 40 && d > 4) { w.fill(x, g + 1, g + 2, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, g + 3, z, LANTERN); }
        }
    }

    /** 過載：這個條目被清除了。只剩一張照片，拍的是淹水的地下室。 */
    static final class L289 extends Kit3 {
        static final int C = 26;
        L289() { super("level_289"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 17, F + 1, fd(z, C) * C + 16); }
        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); boolean e = a == 0 || b == 0, open = u(seed, cx * 2L + (a == 0 ? 1 : 0), cz, 4221) < 0.7; int o = a == 0 ? b : a; w.fill(x, F - 4, F - 2, z, mod(ModBlocks.CONCRETE_FLOOR)); w.fill(x, F - 1, F, z, WATER); w.fill(x, F + 11, F + 13, z, v(Blocks.SPRUCE_PLANKS)); if (e) { w.fill(x, F - 1, F + 10, z, nn(seed, x, z, 6, 4222) > 0.55 ? mod(ModBlocks.WET_CONCRETE) : v(Blocks.STONE_BRICKS)); if (open && o > 9 && o < 17) { w.fill(x, F - 1, F, z, WATER); w.fill(x, F + 1, F + 7, z, AIR); } return; } if (fm(a, 5) == 0) w.set(x, F + 10, z, v(Blocks.SPRUCE_LOG)); if (a == 13 && b == 13) { w.fill(x, F - 1, F + 10, z, m("rail_iron")); } if (a == 14 && b == 13 && u(seed, cx, cz, 4223) < 0.88) { w.set(x, F + 9, z, BULB); w.set(x, F + 4, z, glow(13)); } if (a == 3) w.set(x, F + 9, z, m("rusty_pipes")); int k = ri(seed, cx, cz, 4224, 4); if (k == 0 && a > 18 && a < 24 && b > 3 && b < 7) w.fill(x, F - 1, F + 2, z, m("cardboard")); if (k == 1 && a > 19 && a < 23 && b > 18 && b < 22) w.fill(x, F - 1, F + 5, z, m("boiler_plate")); if (k == 2 && b > 8 && b < 22 && a > 2 && a < 6) { int s = b - 9; w.fill(x, F - 1, Math.min(F + 10, F + s), z, v(Blocks.SPRUCE_PLANKS)); } if (u(seed, x, z, 4225) < 0.01) w.set(x, F + 1, z, v(Blocks.LILY_PAD));
        }
    }

    /** 多維影院：放映機一直轉，票亭一直開著。片名你都看過，結局都不一樣。 */
    static final class L290 extends Kit3 {
        static final int P = 104;
        L290() { super("level_290"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 7, F + 1, fd(z, 60) * 60 + 30); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, 60), hall = fd(z, 60), cx = fd(x, P), H = 14; BlockState red = m("deep_carpet"); w.fill(x, F - 14, F - 1, z, STONE); w.set(x, F, z, red); boolean lob = fm(z, 300) < 34; if (a < 16) { w.fill(x, F + H, F + 34, z, m("dark_cinema")); boolean e = a == 0 || a == 15; if (e) { w.fill(x, F + 1, F + H, z, m("dark_cinema")); w.set(x, F + 1, z, v(Blocks.RED_TERRACOTTA)); w.set(x, F + 4, z, v(Blocks.RED_TERRACOTTA)); if (b >= 28 && b <= 32) { w.fill(x, F + 1, F + 6, z, AIR); w.set(x, F + 8, z, SIGN); } if (a == 15 && b == 45 && ri(seed, cx, hall, 4231, 3) == 0) exit(w, x, F + 1, z, "rusty"); if (a == 0 && b == 45 && ri(seed, cx, hall, 4232, 3) == 0) exit(w, x, F + 1, z, "dark_wood"); if (a == 0 && fm(b, 20) == 10) w.fill(x, F + 3, F + 4, z, m("poster_play")); return; } if (a == 2 && b > 4 && b < 24 && fm(b, 2) == 0) w.set(x, F + 1, z, seat("seat_red", EAST)); if (a == 8 && fm(b, 15) == 7) { w.set(x, F + H, z, BULB); w.set(x, F + 7, z, glow(10)); } if (u(seed, x, z, 4233) < 0.01) w.set(x, F + 1, z, m("spilled_popcorn")); if (lob && a > 5 && a < 11 && b > 12 && b < 17) w.fill(x, F + 1, F + 5, z, a == 6 || a == 10 || b == 13 || b == 16 ? v(Blocks.RED_CONCRETE) : AIR); return; }
            // 放映廳：階梯座位、三十格高的銀幕
            int row = (a - 20) / 3; boolean e = b == 0 || a == 16 || a == 103; int st = a < 20 ? 12 : Math.max(0, 12 - row); w.fill(x, F + 34, F + 35, z, BLACK); if (e) { w.fill(x, F - 13, F + 33, z, fm(b + a, 10) < 2 ? v(Blocks.RED_WOOL) : m("dark_cinema")); if (a == 16 && b >= 28 && b <= 32) { w.fill(x, F + 1, F + 6, z, AIR); w.set(x, F, z, red); } if (a == 103) w.fill(x, F - 12, F + 33, z, m("dark_cinema")); return; } int y = a < 22 ? F : Math.max(F - 12, F - (a - 20) / 5); w.fill(x, y + 1, F + 33, z, AIR); w.fill(x, F - 13, y, z, BLACK); w.set(x, y, z, red); if (a > 24 && a < 82 && fm(a, 5) == 2 && b > 5 && b < 55 && Math.abs(b - 30) > 2) w.set(x, y + 1, z, seat("seat_red", EAST)); if (a == 100 && b > 6 && b < 54) w.fill(x, y + 3, F + 24, z, m("cinema_screen")); if (a > 98 && (b == 5 || b == 55)) w.fill(x, y + 1, F + 30, z, v(Blocks.RED_WOOL)); if (a == 92 && fm(b, 12) == 6) w.set(x, F + 6, z, glow(11)); if (a == 40 && fm(b, 20) == 10) w.set(x, F + 3, z, glow(4)); if (u(seed, x, z, 4234) < 0.02 && fm(a, 5) != 2) w.set(x, y + 1, z, m("spilled_popcorn"));
        }
    }

    /** 海上迷途：走不到盡頭的貨櫃船。船在動，山也在動，岸永遠一樣遠。 */
    static final class L291 extends Kit3 {
        static final int P = 420, WL = F + 8, DK = F + 34;
        L291() { super("level_291"); }
        static double coast(long s, int x, int z) { return Math.abs(fm(z, P) - 210) - 130 - nn(s, x, z, 50, 4241) * 30; }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, 26) * 26 + 24, DK + 1, fd(z, P) * P + 210); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int b = fm(z, P) - 210, ab = Math.abs(b); double c = coast(seed, x, z); if (c > 0) { int g = (int) (WL + Math.min(1, c / 40) * (20 + nn(seed, x, z, 45, 4242) * 80)); terr(w, x, z, g, c < 6 ? GRAVEL : nn(seed, x, z, 12, 4243) > 0.6 ? STONE : v(Blocks.COARSE_DIRT), STONE); return; } w.fill(x, 0, 6, z, SAND); w.fill(x, 7, WL, z, WATER); if (ab > 30) return; int kl = WL - 10 + (ab > 24 ? (ab - 24) * 2 : 0); boolean e = ab >= 29; w.fill(x, kl, DK - 1, z, m("ship_hull")); w.fill(x, kl, WL + 1, z, v(Blocks.RED_TERRACOTTA)); w.fill(x, WL + 2, DK - 1, z, m("ship_hull")); w.set(x, DK, z, m("deck_plate")); if (e) { w.set(x, DK + 1, z, IRON); return; }
            int i = fm(x, 26), j = fm(b + 25, 10), cx = fd(x, 26), cj = fd(b + 25, 10); if (ab == 26 && i == 23) { w.set(x, DK + 1, z, m("ship_hatch")); return; } if (ab < 25 && i < 22 && j < 9) { int n = 3 + ri(seed, cx, cj, 4244, 4); for (int k = 0; k < n; k++) { double q = u(seed, cx, cj * 9L + k, 4245); int y = DK + 1 + k * 7; BlockState m = q < 0.6 ? v(Blocks.LIGHT_GRAY_CONCRETE) : q < 0.76 ? v(Blocks.RED_CONCRETE) : q < 0.9 ? v(Blocks.BLUE_CONCRETE) : v(Blocks.GREEN_CONCRETE); boolean party = q > 0.985, wall = i == 0 || i == 21 || j == 0 || j == 8, op = q > 0.7 && q < 0.72 || q > 0.88 && q < 0.95; if (party) m = m("confetti_container"); w.fill(x, y, y + 6, z, wall || !op ? m : AIR); w.set(x, y, z, m); w.set(x, y + 6, z, m); if (op && i == 21 && j > 1 && j < 7) w.fill(x, y + 1, y + 4, z, AIR); if (op && i == 3 && j == 4) w.chest(x, y + 1, z, EAST, h(seed, x, y * 7L + z, 4246)); if (!op && (i == 21) && (j == 3 || j == 5)) w.fill(x, y + 1, y + 5, z, m("corrugated_rust")); } } if (i == 24 && fm(b, 12) == 0) w.set(x, DK + 6, z, glow(6));
            // 每六百格有一座艦橋
            int s = fm(x, 598); if (s < 22 && ab < 27) { w.fill(x, DK + 1, DK + 62, z, AIR); boolean o = s == 0 || s == 21 || ab == 26; for (int f = 0; f < 6; f++) { int y = DK + 1 + f * 8; w.fill(x, y, y + 7, z, o ? WHITE : AIR); w.set(x, y + 7, z, WHITE); if (o && fm(ab, 5) > 2) w.fill(x, y + 3, y + 4, z, PANE); if (ab < 2 && o && f == 0) w.fill(x, y, y + 4, z, AIR); if (!o && s == 11 && fm(b, 12) == 0) w.set(x, y + 5, z, glow(12)); if (s == 20 && b == 5) w.fill(x, y, y + 7, z, ladder(WEST)); } if (s == 11 && b == 0) w.fill(x, DK + 49, DK + 61, z, m("rail_iron")); }
        }
    }

    /** 閾限歌劇院：七千兩百個座位，全都有人剛離開的溫度。外面的城市只剩地上的輪廓。 */
    static final class L294 extends Kit3 {
        static final int P = 420;
        L294() { super("level_294"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 210, F + 1, fd(z, P) * P + 350); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 210, b = fm(z, P) - 190, aa = Math.abs(a); BlockState st = v(Blocks.SMOOTH_STONE), gold = v(Blocks.GOLD_BLOCK), red = v(Blocks.RED_WOOL); w.fill(x, 0, F - 24, z, STONE); w.fill(x, F - 23, F - 1, z, v(Blocks.LIGHT_GRAY_CONCRETE)); boolean etch = fm(x, 58) < 2 || fm(z, 46) < 2; w.set(x, F, z, etch ? v(Blocks.GRAY_CONCRETE) : v(Blocks.LIGHT_GRAY_CONCRETE)); double R = Math.hypot(a, b);
            // 圓形劇場：半徑 88
            if (R < 88) { double an = Math.toDegrees(Math.atan2(b, a)) + 360; int i = fm((int) (an * 2), 24); if (R > 84) { w.fill(x, F, F + 62, z, st); if (i > 7 && i < 17 && b < 40) w.fill(x, F + 12, F + 26, z, v(Blocks.YELLOW_STAINED_GLASS)); if (i < 3) w.fill(x, F, F + 62, z, v(Blocks.QUARTZ_PILLAR)); if (b > 0 && aa < 6) w.fill(x, F + 1, F + 11, z, AIR); return; } double dome = Math.sqrt(120 * 120 - R * R) - 82; w.fill(x, F + 60 + (int) dome, F + 61 + (int) dome, z, fm((int) an, 20) < 2 ? gold : v(Blocks.WHITE_STAINED_GLASS)); if (b < -40) { w.fill(x, F - 8, F - 6, z, m("stage_floor")); w.fill(x, F - 5, F + 59, z, AIR); if (b == -41 && aa > 40 - 0) w.fill(x, F - 5, F + 59, z, red); if (b == -41) w.fill(x, F + 34, F + 59, z, red); if (b < -78) w.fill(x, F - 5, F + 50, z, m("art_city")); if (b == -50 && fm(a, 20) == 0) w.set(x, F, z, glow(10)); return; }
                int y = F - 12 + (int) Math.max(0, (Math.hypot(a, b + 40) - 20) * 0.17); if (b > 74) y = F; w.fill(x, F - 13, y, z, v(Blocks.DARK_OAK_PLANKS)); w.fill(x, y + 1, F + 59, z, AIR); int ring = (int) Math.hypot(a, b + 40); if (b > -20 && R < 72 && aa > 3 && fm(ring, 3) == 0 && fm((int) (Math.toDegrees(Math.atan2(b + 40, a)) + 360), 30) > 1) w.set(x, y + 1, z, seat("seat_red", N)); if (aa <= 3) w.set(x, y, z, red); for (int f = 1; f < 5; f++) if (R > 74 && b > -36) { int by = F + f * 11; w.fill(x, by, by, z, v(Blocks.DARK_OAK_PLANKS)); if (R < 75.4) w.fill(x, by, by + 1, z, gold); if (R > 77 && R < 78.2 && fm((int) an, 3) == 0) w.set(x, by + 1, z, seat("seat_red", N)); if (fm((int) an, 12) == 0 && R > 74) w.fill(x, by + 1, by + 9, z, red); } if (R < 9) { int up = (int) (9 - R); w.fill(x, F + 48 - up, F + 48 + up / 2, z, fm(a + b, 2) == 0 ? gold : v(Blocks.OCHRE_FROGLIGHT)); if (R < 1) w.fill(x, F + 52, F + 96, z, CHAIN); } if (fm(a, 18) == 0 && fm(b, 18) == 0) w.set(x, y + 6, z, glow(9)); return; }
            // 主廳
            if (aa <= 60 && b >= 80 && b <= 140) { boolean e = aa == 60 || b == 140; w.fill(x, F + 48, F + 49, z, gold); if (e) { w.fill(x, F, F + 48, z, st); int o = aa == 60 ? b : a, d = round(fm(o + 60, 15) - 7, 4, 28); if (d > 0) w.fill(x, F + 12, F + d, z, v(Blocks.YELLOW_STAINED_GLASS)); if (b == 140 && aa < 4) w.fill(x, F + 1, F + 8, z, AIR); if (b == 140 && a == 0) { exit(w, x, F + 1, z, "glass"); } if (b == 140 && aa > 0 && aa < 4) w.fill(x, F + 1, F + 8, z, GLASS); return; } w.set(x, F, z, fm(a / 3 + b / 3, 2) == 0 ? v(Blocks.POLISHED_DIORITE) : BLACK); w.fill(x, F + 1, F + 47, z, AIR); if (pillar(w, x, z, fm(aa, 22) - 16, fm(b, 22) - 11, 1, F + 1, F + 47, v(Blocks.QUARTZ_PILLAR), Blocks.DIORITE_WALL, gold)) return; int s = b - 92; if (aa <= 10 && s >= 0 && s < 18) { int y = F + 18 - s; w.fill(x, F + 1, y, z, aa == 10 ? gold : red); if (aa == 10) w.set(x, y + 1, z, gold); } if (b < 92 && aa <= 58) { w.set(x, F + 19, z, v(Blocks.DARK_OAK_PLANKS)); if (b == 91 && aa > 10) w.set(x, F + 20, z, gold); if (aa < 5 && b < 86) w.fill(x, F + 20, F + 26, z, AIR); } if (a < -24 && a > -50 && b > 104 && b < 130 && fm(a, 4) == 0 && fm(b, 5) == 0) w.set(x, F + 1, z, seat("seat_red", S)); if (a > 30 && a < 44 && b == 118) w.set(x, F + 1, z, v(Blocks.POLISHED_BLACKSTONE)); if (aa == 59 && fm(b, 20) > 3 && fm(b, 20) < 11) w.fill(x, F + 4, F + 9, z, m(a < 0 ? "art_city" : b < 110 ? "art_ocean" : "art_field")); if (fm(a, 15) == 0 && fm(b, 15) == 5) w.set(x, F + 8, z, glow(13)); return; }
            if (aa < 40 && b > 140 && b < 156) { int s = 156 - b; if (aa > 8 && fm(aa, 10) == 5 && b == 146) w.fill(x, F + 1, F + 40, z, v(Blocks.QUARTZ_PILLAR)); if (b < 148 && aa > 4) w.fill(x, F + 40, F + 43, z, st); if (aa > 20 && aa < 32) w.fill(x, F + 1, F + Math.max(1, (32 - aa)), z, st); } int i = fm(x, 58), j = fm(z, 46); if (i > 6 && i < 14 && j == 5) w.set(x, F, z, BLACK);
        }
    }

    /** 永冬的瘟疫：亮藍色的霧、不毛的山丘。它會傳染——下一層也會變藍。 */
    static final class L295 extends Kit3 {
        L295() { super("level_295"); }
        static double river(long s, int x, int z) { return Math.abs(nn(s, x, z, 90, 4261) - 0.5) * 150; }
        static int ground(long s, int x, int z) { double r = river(s, x, z); return (int) (F + 8 + (r < 7 ? -4 : Math.min(1, (r - 7) / 34) * (nn(s, x, z, 34, 4262) * 14 + Math.pow(nn(s, x, z, 60, 4263), 2) * 50))); }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 400; i++) { double r = river(seed, x + i, z); if (r > 9 && r < 16) return at(x + i, ground(seed, x + i, z) + 1, z); } return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 6; double r = river(seed, x, z), n = nn(seed, x, z, 10, 4264); terr(w, x, z, g, g < WL ? MUD : n > 0.6 ? SNOW : n > 0.45 ? v(Blocks.BLUE_TERRACOTTA) : GRASS, DIRT); if (g < WL) { w.fill(x, g + 1, WL, z, WATER); return; } int tx = fm(x, 47) - 23, tz = fm(z, 47) - 23; boolean T = u(seed, fd(x, 47), fd(z, 47), 4265) < 0.4 && river(seed, fd(x, 47) * 47 + 23, fd(z, 47) * 47 + 23) > 14; double q = Math.hypot(tx, tz); if (T && q < 3.4) { int gy = ground(seed, fd(x, 47) * 47 + 23, fd(z, 47) * 47 + 23); w.fill(x, Math.min(g, gy), gy + 26 - (int) (q * 3), z, v(Blocks.DARK_OAK_WOOD)); if (tx == 0 && tz == 3) { w.fill(x, gy + 1, gy + 3, z, AIR); exit(w, x, gy + 1, z, "wooden"); } return; } if (T && q < 6) { return; }
            if (Outdoor2.tree(w, x, z, g, 9, 20, 0.65, Blocks.DARK_OAK_LOG, AIR, seed, 4266, (s, t) -> river(seed, s, t) > 11 ? ground(seed, s, t) : -40)) return; double p = u(seed, x, z, 4267); if (p < 0.12) w.set(x, g + 1, z, m("frost_shrub")); else if (p < 0.4 && n > 0.6) w.set(x, g + 1, z, v(Blocks.SNOW));
        }
    }

    /** 太空景觀：科萊歐克星，紅青相間。你在這裡死不了，這不是好消息。 */
    static final class L296 extends Kit3 {
        static final int P = 460;
        L296() { super("level_296"); }
        static int ground(long s, int x, int z) { double r = Math.hypot(fm(x, P) - 230, fm(z, P) - 230), h = F + 14 + nn(s, x, z, 60, 4271) * 10 + nn(s, x, z, 11, 4272) * 2; if (r < 130) { double q = (r - 104) / 13; h += 62 * Math.exp(-q * q) - (r < 104 ? 12 : 0); } int i = fm(x, 58) - 29, j = fm(z, 58) - 29; double c = Math.hypot(i, j), R = 6 + ri(s, fd(x, 58), fd(z, 58), 4273, 13); if (c < R + 4) h += c < R ? -(R - c) * 0.6 : 4 - (c - R); return (int) h; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 230, sz = fd(z, P) * P + 400; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double band = Math.sin((nn(seed, x, z, 50, 4274) * 9 + z / 40.0)); BlockState t = band > 0.1 ? m("kryok_red") : m("kryok_cyan"); w.fill(x, 0, g - 1, z, band > 0 ? v(Blocks.RED_TERRACOTTA) : v(Blocks.WARPED_WART_BLOCK)); w.set(x, g, z, t); int cx = fd(x, 116), cz = fd(z, 116), i = fm(x, 116) - 30, j = fm(z, 116) - 80; double d = Math.hypot(i, j); int gy = ground(seed, cx * 116 + 30, cz * 116 + 80); if (d < 11 && u(seed, cx, cz, 4275) < 0.7) { w.fill(x, Math.min(g, gy), gy, z, t); if (g > gy) w.fill(x, gy + 1, g, z, AIR); int o = (int) Math.sqrt(121 - d * d), in = d < 9 ? (int) Math.sqrt(81 - d * d) : -1; w.fill(x, gy + 1 + Math.max(0, in), gy + 1 + o, z, SNOW); if (Math.abs(i) < 2 && j > 6) w.fill(x, gy + 1, gy + 3, z, AIR); if (in > 0) { w.set(x, gy, z, WHITE); if (i == 0 && j == 0) w.set(x, gy + 5, z, glow(12)); if (i == -5 && Math.abs(j) < 2) w.set(x, gy + 1, z, m("table_white")); if (i == -4 && j == 0) w.set(x, gy + 1, z, seat("seat_blue", WEST)); if (i == 5 && Math.abs(j) < 2) w.set(x, gy + 1, z, v(Blocks.WHITE_WOOL)); if (i == 2 && j == -6) w.fill(x, gy + 1, gy + 2, z, m("broken_spacesuit")); if (i == -2 && j == -6) w.chest(x, gy + 1, z, S, h(seed, x, z, 4276)); } }                                                                  // 像冰屋的建築
            else if (u(seed, x, z, 4277) < 0.0016) w.fill(x, g + 1, g + 1 + ri(seed, x, z, 4278, 4), z, t);
        }
    }

    /** 冬日遊樂場：橘色的夜、空的鞦韆、雪天使。雪球仗輸了的人都還躺在這裡。 */
    static final class L298 extends Kit3 {
        static final int P = 380;
        L298() { super("level_298"); }
        static int ground(long s, int x, int z) { return F + 6 + (int) (nn(s, x, z, 30, 4281) * 3 + Math.max(0, Math.hypot(fm(x, P) - 190, fm(z, P) - 190) - 70) / 14 * nn(s, x, z, 44, 4282) * 2.4); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 190, sz = fd(z, P) * P + 222; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 190, b = fm(z, P) - 190; terr(w, x, z, g, SNOW, DIRT); double r = Math.hypot(a, b); if (r < 62) { if (a == 56 && b == 0) { w.fill(x, g + 1, g + 13, z, IRON); w.set(x, g + 14, z, v(Blocks.SEA_LANTERN)); } if (Math.abs(a - 52) < 1 && b == 0) w.set(x, g + 9, z, glow(15)); int y = ground(seed, x - a, z - b);
                if (Math.abs(b + 24) <= 3 && a >= -44 && a <= -20) { boolean leg = (a + 44) % 8 == 0 && Math.abs(b + 24) == 3; if (leg) w.fill(x, g + 1, y + 7, z, v(Blocks.RED_CONCRETE)); if (b == -24) { w.set(x, y + 8, z, v(Blocks.RED_CONCRETE)); if ((a + 44) % 8 == 4) { w.fill(x, y + 3, y + 7, z, CHAIN); w.set(x, y + 2, z, m("playground_swing")); } } if ((a + 44) % 8 == 0) w.set(x, y + 8 - Math.abs(b + 24) / 2, z, v(Blocks.RED_CONCRETE)); }                         // 鞦韆
                int s = a - 8; if (Math.abs(b + 20) <= 1 && s >= 0 && s < 26) { if (s < 4) { w.set(x, y + 13, z, v(Blocks.YELLOW_CONCRETE)); if (Math.abs(b + 20) == 1) w.fill(x, g + 1, y + 12, z, v(Blocks.RED_CONCRETE)); else if (s == 0) w.fill(x, g + 1, y + 13, z, ladder(WEST)); else if (s == 1) w.fill(x, g + 1, y + 12, z, v(Blocks.RED_CONCRETE)); } else { int t = y + 13 - (s - 3) * 12 / 22; w.set(x, t, z, v(Blocks.PINK_CONCRETE)); if (Math.abs(b + 20) == 1) w.set(x, t + 1, z, v(Blocks.PINK_CONCRETE)); } }                           // 滑梯
                double q = Math.hypot(a + 30, 0); if (Math.abs(b - 20) <= 3 && Math.abs(a + 30) <= 10) { int t = (int) Math.sqrt(100 - (a + 30) * (a + 30)); if (Math.abs(b - 20) == 3 || fm(a, 2) == 0) w.set(x, y + 1 + t, z, v(Blocks.LIGHT_BLUE_CONCRETE)); } int p = a - 22, o = b - 16; if (p >= 0 && p <= 10 && o >= 0 && o <= 8) { w.fill(x, y + 1, y + 8, z, AIR); if (p == 0 || p == 10 || o == 0 || o == 8) { w.fill(x, y + 1, y + 6, z, v(Blocks.BLUE_CONCRETE)); if (o == 0 && p > 3 && p < 7) w.fill(x, y + 1, y + 4, z, AIR); if (o == 8 && p > 2 && p < 8) w.fill(x, y + 3, y + 4, z, AIR); } w.set(x, y + 11 - Math.abs(o - 4), z, v(Blocks.YELLOW_CONCRETE)); if (p == 5 && o == 4) w.set(x, y + 5, z, glow(5)); return; } } int i = fm(x, 23), j = fm(z, 29); if (r > 8 && r < 90 && u(seed, fd(x, 23), fd(z, 29), 4283) < 0.6) { boolean ang = i == 10 && j > 8 && j < 16 || j == 11 && i > 6 && i < 14 || j == 15 && (i == 9 || i == 11) || j == 10 && (i == 6 || i == 14); if (ang) { w.set(x, g, z, m("snow_angel")); return; } }
            if (r > 82 && Outdoor2.tree(w, x, z, g, 8, 18, 0.85, Blocks.SPRUCE_LOG, AIR, seed, 4284, (s, t) -> Math.hypot(fm(s, P) - 190, fm(t, P) - 190) > 86 ? ground(seed, s, t) : -40)) return; if (u(seed, x, z, 4285) < 0.5) w.set(x, g + 1, z, v(Blocks.SNOW));
        }
    }

    /** 威斯敏斯特巷：四萬三千座鐘樓排在路的兩邊，每一座都比隔壁快一秒。 */
    static final class L299 extends Kit3 {
        static final int P = 720, D = 75;
        L299() { super("level_299"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 360, F + 1, fd(z, D) * D + 2); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 360, aa = Math.abs(a), s = a < 0 ? 0 : 1, id = fd(z, D) * 2 + s, b = fm(z, D) - 37, ab = Math.abs(b), p = aa - 54, ap = Math.abs(p); w.fill(x, F - 6, F - 1, z, STONE); if (aa <= 38) { w.set(x, F, z, nn(seed, x, z, 5, 4291) > 0.55 ? v(Blocks.ANDESITE) : v(Blocks.COBBLESTONE)); if (aa == 36 && fm(z, 25) == 0) { w.fill(x, F + 1, F + 6, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 7, z, v(Blocks.OCHRE_FROGLIGHT)); } if (aa == 34 && fm(z, 25) == 0) w.set(x, F + 5, z, glow(12)); } else w.set(x, F, z, nn(seed, x, z, 6, 4292) > 0.5 ? m("scorched_grit") : v(Blocks.BLACKSTONE)); int R = 8 + ri(seed, id, fd(x, P), 4293, 3), H = 88 + ri(seed, id, fd(x, P), 4294, 34), k = ri(seed, id, fd(x, P), 4295, 4), m = Math.max(ap, ab); if (m > R + 1) return;
            BlockState st = v(new Block[]{Blocks.CUT_SANDSTONE, Blocks.BRICKS, Blocks.STONE_BRICKS, Blocks.DEEPSLATE_BRICKS}[k]), tr = v(new Block[]{Blocks.SMOOTH_SANDSTONE, Blocks.QUARTZ_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_DEEPSLATE}[k]); int body = H - 34; if (m == R + 1) { if (ap == ab) w.fill(x, F + 1, F + body + 20, z, tr); else { w.fill(x, F + body - 1, F + body, z, tr); w.fill(x, F + body + 17, F + body + 18, z, tr); w.set(x, F + 1, z, tr); } return; }
            if (m == R) { w.fill(x, F + 1, F + body + 18, z, st); int o = ap == R ? b : p; if (fm(o + 40, 3) == 0) w.fill(x, F + 1, F + body, z, tr); else if (Math.abs(o) < R - 1) for (int y = 12; y < body - 6; y += 12) w.fill(x, F + y, F + y + 5, z, fm(id + y, 5) == 0 ? v(Blocks.YELLOW_STAINED_GLASS) : v(Blocks.GRAY_STAINED_GLASS)); double cr; for (int y = 0; y < 16; y++) { cr = Math.hypot(o, y - 8); if (cr < 7) { long t = Math.floorMod(id * 17L, 60); double an = t / 60.0 * Math.PI * 2; int dy = y - 8; double along = o * Math.sin(an) + dy * Math.cos(an), off = Math.abs(o * Math.cos(an) - dy * Math.sin(an)); boolean hand = along > 0 && along < 5.5 && off < 0.6 || o == 0 && dy <= 0 && dy > -4; w.set(x, F + body + 1 + y, z, cr > 6 ? v(Blocks.GOLD_BLOCK) : hand ? BLACK : m("clock_dial")); } } if (p == -R && Math.abs(b) < 2) w.fill(x, F + 1, F + 5, z, AIR); return; }
            // 裡面可以一路爬到鐘室
            w.set(x, F, z, v(Blocks.DARK_OAK_PLANKS)); w.fill(x, F + 1, F + body + 18, z, AIR); for (int y = 12; y <= body; y += 12) { boolean hole = p == R - 2 && b == 0; if (!hole) w.set(x, F + y, z, v(Blocks.DARK_OAK_PLANKS)); if (p == 0 && b == 0) w.set(x, F + y + 5, z, glow(9)); if (p == -3 && b == R - 2 && fm(id + y / 12, 4) == 0) w.fill(x, F + y + 1, F + y + 3, z, v(Blocks.BOOKSHELF)); if (p == 3 && b == -R + 2 && fm(id + y / 12, 5) == 0) w.chest(x, F + y + 1, z, S, h(seed, x, z + y, 4296)); } if (p == R - 1 && b == 0) w.fill(x, F + 1, F + body + 17, z, v(Blocks.DARK_OAK_PLANKS)); if (p == R - 2 && b == 0) w.fill(x, F + 1, F + body + 3, z, ladder(a < 0 ? EAST : WEST)); if (p == 0 && b == 3 && ri(seed, id, 7, 4297, 3) == 0) w.set(x, F, z, m("tower_hatch")); if (p == 0 && b == 0) w.set(x, F + 5, z, glow(9)); if (ap < 4 && ab < 4) { int c = Math.max(ap, ab); w.fill(x, F + body + 8, F + body + 13 - c, z, c == 3 || c < 3 ? v(Blocks.GOLD_BLOCK) : AIR); } int up = (R - m) * 2; w.fill(x, F + body + 18, F + body + 19 + up, z, v(Blocks.DARK_PRISMARINE)); if (m == 0) w.fill(x, F + body + 19 + up, F + body + 26 + up, z, v(Blocks.LIGHTNING_ROD));
        }
    }

    /** 生命之樹：樹幹比一座城市還寬。後室每一片葉子，都是從這裡長出去的。 */
    static final class L300 extends Kit3 {
        static final int P = 1400;
        L300() { super("level_300"); }
        static double rad(long s, int x, int z) { double a = fm(x, P) - 700, b = fm(z, P) - 700, r = Math.hypot(a, b), t = Math.atan2(b, a); return r - 120 - Math.pow(Math.abs(Math.sin(t * 4 + nn(s, fd(x, 1), z, 90, 4301) * 1.5)), 6) * Math.max(0, 170 - Math.max(0, r - 200) * 0.2) - (nn(s, x, z, 14, 4302) - 0.5) * 12; }
        static int ground(long s, int x, int z) { return F + 6 + (int) (nn(s, x, z, 60, 4303) * 12); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 700, sz = fd(z, P) * P + 700; for (int i = 130; i < 500; i++) if (rad(seed, sx + 90, sz + i) > 34) return at(sx + 90, Math.max(F + 10, ground(seed, sx + 90, sz + i)) + 1, sz + i); return at(sx, F + 30, sz + 420); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 9; double r = rad(seed, x, z), R = Math.hypot(fm(x, P) - 700, fm(z, P) - 700); BlockState bark = nn(seed, x, z * 1, 5, 4304) > 0.5 ? v(Blocks.MANGROVE_WOOD) : m("life_bark"); terr(w, x, z, g, g < WL ? MUD : v(Blocks.MOSS_BLOCK), DIRT); if (g < WL) w.fill(x, g + 1, WL, z, WATER);
            if (R < 122 + nn(seed, x, z, 14, 4302) * 8) { w.fill(x, 0, 255, z, bark); double hall = Math.hypot(fm(x, P) - 700, fm(z, P) - 700); if (hall < 60) { int H = (int) Math.sqrt(3600 - hall * hall); w.fill(x, F + 8, F + 9 + H, z, AIR); w.set(x, F + 7, z, v(Blocks.MOSS_BLOCK)); if (fm(x, 17) == 5 && fm(z, 17) == 5) w.set(x, F + 13, z, glow(9)); if (nn(seed, x, z, 6, 4305) > 0.75) w.set(x, F + 7, z, v(Blocks.OCHRE_FROGLIGHT)); } int bz = fm(z, P) - 700, bx = fm(x, P) - 700; int d = gothic(bx - 90 * 0, 7, 16); if (bz > 50 && d > 0) { w.fill(x, F + 8, F + 7 + d, z, AIR); } return; }
            if (r < 0) { int h = (int) Math.min(190, -r * 2.4 + Math.max(0, 260 - R) * 0.3); w.fill(x, g, g + h, z, bark); if (u(seed, x, z, 4306) < 0.5) w.set(x, g + h + 1, z, v(Blocks.MOSS_CARPET)); if (h > 30 && fm(x, 29) == 3 && fm(z, 29) == 3) w.set(x, g + h + 3, z, glow(8)); }
            // 樹枝城：環繞樹幹的木棧道
            for (int f = 0; f < 3; f++) { int y = F + 52 + f * 40; if (R > 118 && R < 136 + f * 5) { w.set(x, y, z, v(Blocks.MANGROVE_PLANKS)); w.fill(x, y + 1, y + 6, z, AIR); if (R > 134.6 + f * 5) w.set(x, y + 1, z, v(Blocks.MANGROVE_FENCE)); double t = Math.toDegrees(Math.atan2(fm(z, P) - 700, fm(x, P) - 700)) + 360; if (fm((int) (t * 3), 27) == 0 && R > 126 && R < 127) { w.set(x, y + 5, z, LANTERN); w.set(x, y + 4, z, glow(10)); } } }
            double br = Math.abs(Math.sin(Math.atan2(fm(z, P) - 700, fm(x, P) - 700) * 5 + 0.7)) * R; int by = 150 + (int) (R * 0.16); if (R < 480 && br < 34 * (1 - R / 520)) { double q = br / (34 * (1 - R / 520)); int th = (int) (Math.sqrt(1 - q * q) * 15 * (1 - R / 560)); w.fill(x, Math.min(250, by - th), Math.min(252, by + th), z, bark); } double can = nn(seed, x, z, 34, 4307); if (R > 150 && R < 620 && can > 0.5) w.fill(x, 222 - (int) ((can - 0.5) * 60), 236 + (int) ((can - 0.5) * 30), z, leaf(Blocks.OAK_LEAVES)); if (r < 4 || g < WL) return;
            if (Outdoor2.tree(w, x, z, g, 14, 22, 0.55, Blocks.MANGROVE_LOG, leaf(Blocks.OAK_LEAVES), seed, 4308, (s, t) -> rad(seed, s, t) > 12 && ground(seed, s, t) >= F + 9 ? ground(seed, s, t) : -40)) return; double q = u(seed, x, z, 4309); if (q < 0.4) w.set(x, g + 1, z, v(q < 0.02 ? Blocks.FLOWERING_AZALEA : q < 0.2 ? Blocks.FERN : Blocks.SHORT_GRASS)); if (Math.hypot(fm(x, 37) - 18, fm(z, 41) - 20) < 2.3 && u(seed, fd(x, 37), fd(z, 41), 4310) < 0.6) w.fill(x, g + 1, g + 2, z, m("thick_bush"));
        }
    }

    private TwoHundreds6() {}
}
