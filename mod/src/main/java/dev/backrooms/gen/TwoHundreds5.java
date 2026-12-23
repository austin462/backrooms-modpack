package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 251–275（254、271、272、274 在 Wiki 上沒有頁面）。 */
final class TwoHundreds5 {
    /** 情人遊船：發霉的愛情隧道。水很淺，前面那個聲音叫得出你的名字。 */
    static final class L251 extends Kit3 {
        static final int C = 64;
        L251() { super("level_251"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 20, F + 1, fd(z, C) * C + 5); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x + 8, C) - 8, b = fm(z + 8, C) - 8, cx = fd(x + 8, C), cz = fd(z + 8, C), aa = Math.abs(a), ab = Math.abs(b), T = 14; BlockState wall = nn(seed, x, z, 5, 3801) > 0.55 ? m("grimy_brick") : nn(seed, x, z, 9, 3802) > 0.5 ? m("heart_wall") : BRICK; w.fill(x, F - 6, F + 28, z, wall); w.set(x, 0, z, BEDROCK);
            boolean hub = Math.hypot(a, b) < 17, tx = ab <= 6, tz = aa <= 6; if (hub) { double d = Math.hypot(a, b); int h = round(d, 17, 7); if (h < 0) return; w.set(x, F, z, v(Blocks.STONE_BRICKS)); w.fill(x, F + 1, F + h, z, AIR); if (d < 11) water(w, x, z); if (d < 3) { w.fill(x, F - 1, F + 1, z, v(Blocks.STONE_BRICKS)); if (d < 1) w.fill(x, F + 2, F + 7, z, ri(seed, cx, cz, 3803, 2) == 0 ? m("vine_pillar") : v(Blocks.QUARTZ_PILLAR)); } if (d < 1) w.set(x, F + h, z, m("heart_lamp")); if (a == 13 && b == 9 && u(seed, cx, cz, 3804) < 0.35) exit(w, x, F + 1, z, "metal"); if (d > 10.4 && d < 11.4 && (tx || tz)) w.set(x, F, z, half(Blocks.STONE_BRICK_SLAB, false)); if (d > 12 && d < 13 && fm(a + b, 9) == 0) w.set(x, F + 4, z, glow(6)); return; }
            if (!tx && !tz) return; int p = tx ? b : a, o = tx ? a : b, ap = Math.abs(p), rib = fm(o, 16); double hw = rib == 0 ? 5 : 6.4; int h = round(p, hw, 4); if (h < 0) return; w.set(x, F, z, v(Blocks.STONE_BRICKS)); w.fill(x, F + 1, F + h, z, AIR); if (ap <= 3) water(w, x, z); if (rib == 0) { if (h > 0) w.set(x, F + h + 1, z, m("heart_wall")); if (ap <= 3) w.fill(x, F + 1, F + 1, z, AIR); } int k = ri(seed, cx * 5 + fd(o, 16), cz * 5 + (tx ? 1 : 0), 3805, 5); if (rib == 8 && p == 0 && k < 3) { w.set(x, F + h, z, m("heart_lamp")); w.set(x, F + 5, z, glow(k == 0 ? 8 : 5)); }
            if (ap == 1 && rib > 5 && rib < 9 && k == 4) { w.set(x, F, z, m("heart_wall")); if (rib == 7) w.set(x, F + 1, z, seat("seat_red", tx ? EAST : S)); }                                              // 半沉的遊船
        }
        void water(Writer w, int x, int z) { w.fill(x, F - 2, F - 1, z, MUD); w.set(x, F, z, WATER); w.set(x, F - 1, z, WATER); }
    }

    /** 完全對稱：老天文台。除了望遠鏡，一切都有左右兩份——包括天上的行星。 */
    static final class L252 extends Kit3 {
        static final int P = 240;
        L252() { super("level_252"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 120, F + 5, fd(z, P) * P + 146); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int sx = fm(x, P) - 120, a = Math.abs(sx), b = fm(z, P) - 120, cx = fd(x, P), cz = fd(z, P); double d = Math.hypot(a, b); int mx = cx * P + a; w.fill(x, F - 6, F - 1, z, v(Blocks.BLACKSTONE)); BlockState wood = v(Blocks.STRIPPED_SPRUCE_WOOD);
            for (int s = 0; s < 3; s++) { int px = 62 + s * 18, pz = ri(seed, cx, cz * 3 + s, 3811, 160) - 80, py = 120 + ri(seed, cx, cz * 3 + s, 3812, 60); int r = 7 + ri(seed, cx, cz * 3 + s, 3813, 9); double q = Math.hypot(a - px, b - pz); if (q < r) { int up = (int) Math.sqrt(r * r - q * q); w.fill(x, py - up, py + up, z, m("breathing_planet")); } if (q > r + 3 && q < r + 5 && s == 1) w.set(x, py, z, m("twin_star")); }          // 會呼吸的對稱星
            if (d < 48) { w.fill(x, F, F + 4, z, d < 45 ? wood : v(Blocks.DEEPSLATE_BRICKS)); double t = Math.toDegrees(Math.atan2(b, a)); if (d >= 45) { boolean door = a <= 3 && b > 0; w.fill(x, F + 5, F + 22, z, door ? AIR : v(Blocks.DEEPSLATE_BRICKS)); if (door) { w.fill(x, F + 12, F + 22, z, v(Blocks.DEEPSLATE_BRICKS)); } } else { w.set(x, F + 4, z, fm(a / 2 + b / 2, 2) == 0 ? wood : v(Blocks.SPRUCE_PLANKS)); }
                double R = 47, dome = Math.sqrt(R * R - Math.min(d, 46.9) * Math.min(d, 46.9)); boolean slit = a <= 5 && b < 12; if (!slit) { double in = d < 44.5 ? Math.sqrt(44.5 * 44.5 - d * d) : 0; w.fill(x, F + 22 + (int) in, F + 22 + (int) dome, z, d < 43 ? m("observatory_blue") : v(Blocks.WEATHERED_COPPER)); } if (d >= 43 && d < 45) { if (!(a <= 3 && b > 0)) w.fill(x, F + 5, F + 21, z, m("observatory_blue")); if (fm((int) (t + 360), 15) == 0) w.set(x, F + 9, z, LANTERN); }
                if (d > 28 && d < 31) { w.set(x, F + 14, z, v(Blocks.SPRUCE_PLANKS)); if (d < 29) w.set(x, F + 15, z, v(Blocks.SPRUCE_FENCE)); if (d > 30 && fm((int) (t + 360), 30) < 3) w.fill(x, F + 5, F + 13, z, v(Blocks.SPRUCE_LOG)); } if (d > 18 && d < 40 && fm(a, 11) == 5 && fm(b, 9) == 4) w.set(x, F + 5, z, seat("seat_wood", b > 0 ? N : S)); if (fm(a, 14) == 6 && fm(b, 14) == 6) w.set(x, F + 8, z, glow(13)); if (a == 38 && Math.abs(b) < 8) w.fill(x, F + 5, F + 8, z, v(Blocks.BOOKSHELF));
                // 望遠鏡：唯一沒有鏡像的東西
                if (Math.hypot(sx, b) < 5) w.fill(x, F + 5, F + 6, z, v(Blocks.IRON_BLOCK)); if (Math.hypot(sx, b) < 3) w.fill(x, F + 5, F + 18, z, v(Blocks.WAXED_CUT_COPPER)); double q = Math.abs(b + sx * 0.5) / 1.12; if (q < 3 && sx > -16 && sx < 26) { int cy = F + 24 + sx * 2 / 3; w.fill(x, cy - 3, cy + 3, z, sx > 23 ? m("twin_star") : v(Blocks.WAXED_CUT_COPPER)); } return; }
            w.set(x, F, z, a <= 3 ? v(Blocks.POLISHED_DEEPSLATE) : nn(seed, mx, z, 9, 3814) > 0.6 ? v(Blocks.BLACKSTONE) : v(Blocks.SMOOTH_BASALT)); if (a <= 3 && d < 54) w.set(x, F + 54 - (int) d < F + 5 ? F + Math.max(1, 54 - (int) d) : F + 4, z, v(Blocks.POLISHED_DEEPSLATE)); if (a == 5 && fm(b, 14) == 0) { w.fill(x, F + 1, F + 4, z, v(Blocks.DEEPSLATE_BRICK_WALL)); w.set(x, F + 5, z, LANTERN); } if (a > 10 && fm(a, 17) == 6 && fm(b, 17) == 6 && u(seed, mx, z, 3815) < 0.6) w.fill(x, F + 1, F + 2 + ri(seed, mx, z, 3816, 14), z, v(Blocks.POLISHED_BLACKSTONE));
        }
    }

    /** 五家店：便利店、裁縫店、五金店、餐廳、兒童天地。越往裡走，店越不對勁。 */
    static final class L253 extends Kit3 {
        static final int W = 62, D = 58;
        L253() { super("level_253"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, W) * W + 31, F + 1, fd(z, D * 5) * D * 5 + 6); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, W), b = fm(z, D), k = fm(fd(z, D), 5), H = new int[]{10, 18, 12, 11, 32}[k]; w.fill(x, F - 14, F - 1, z, STONE); BlockState wall = new BlockState[]{WHITE, m("pale_plaster"), v(Blocks.SPRUCE_PLANKS), m("diner_wall"), m("nursery_wallpaper")}[k], fl = new BlockState[]{v(Blocks.BRICKS), m("rotten_planks"), v(Blocks.SPRUCE_PLANKS), v(Blocks.BROWN_WOOL), m("rotten_planks")}[k]; w.set(x, F, z, fl); w.fill(x, F + H, F + 34, z, wall);
            if (a == 0 || b == 0) { w.fill(x, F + 1, F + H, z, wall); if (b == 0 && a > 28 && a < 34) { w.fill(x, F + 1, F + 5, z, k == 0 ? wall : AIR); } if (k == 0 && b == 0 && a == 31) exit(w, x, F + 1, z, "glass"); return; }
            if (k == 0) { int i = fm(a, 7); if (b == 8 && a > 4 && a < 22) { w.set(x, F + 1, z, half(Blocks.SMOOTH_STONE_SLAB, true)); if (a == 12) w.set(x, F + 2, z, m("till")); } else if (b > 14 && b < 50 && i < 2 && fm(b, 18) > 3) w.fill(x, F + 1, F + 4, z, m("goods_" + ri(seed, x, z / 3, 3821, 5))); if (fm(a, 14) == 11 && fm(b, 14) == 9) w.set(x, F + 7, z, glow(5)); }
            else if (k == 1) { boolean up = b > 14; if (up) w.set(x, F + 9, z, m("rotten_planks")); int i = fm(a, 9); if (b > 4 && b < 54 && i == 3 && fm(b, 12) > 2) { w.set(x, F + 1, z, m("clothes_" + ri(seed, x, z / 2, 3822, 4))); w.set(x, F + 2, z, m("clothes_" + ri(seed, x, z / 2, 3823, 4))); w.set(x, F + 3, z, CHAIN); } if (b > 14 && a > 44) { boolean hall = b < 19; if (!hall && (fm(b, 7) == 5 || a == 45 && fm(b, 7) != 1)) w.fill(x, F + 10, F + 14, z, v(Blocks.GREEN_TERRACOTTA)); if (a == 60 && fm(b, 7) == 1) w.fill(x, F + 10, F + 11, z, m("washroom_mirror")); } int s = b - 3, r = a - 3; if (r >= 0 && r < 14 && b > 9 && b < 14) { w.set(x, F + 9, z, AIR); if (r < 9) w.set(x, F + 1 + r, z, stairs(Blocks.STONE_BRICK_STAIRS, EAST)); else if (r < 14) w.set(x, F + 9, z, m("rotten_planks")); } if (fm(a, 13) == 6 && fm(b, 13) == 6) { w.set(x, F + 6, z, glow(4)); w.set(x, F + 14, z, glow(4)); } }
            else if (k == 2) { boolean mid = fm(b, 19) == 0; if (mid && (a < 28 || a > 33)) { w.fill(x, F + 1, F + H, z, wall); return; } if (a < 4 || a > 58) w.fill(x, F + 1, F + 9, z, v(u(seed, x, fd(z, 2), 3824) < 0.4 ? Blocks.BARREL : Blocks.CHISELED_BOOKSHELF)); int i = fm(a, 11); if (i == 5 && fm(b, 19) > 4 && fm(b, 19) < 15) w.fill(x, F + 1, F + 1 + ri(seed, x, z, 3825, 6), z, m("cardboard")); if (u(seed, x, z, 3826) < 0.05) w.set(x, F + 1, z, v(Blocks.OAK_PRESSURE_PLATE)); if (fm(a, 11) == 0 && fm(b, 19) == 9) { w.set(x, F + 8, z, HUNG); w.set(x, F + 7, z, glow(12)); } }
            else if (k == 3) { double kd = Math.hypot(a - 48, b - 40); if (kd < 11) { w.fill(x, F + 1, F + H, z, kd > 10 ? AIR : AIR); if (kd > 10 && !(a < 40)) w.fill(x, F + 1, F + H - 1, z, WHITE); if (kd < 4) w.fill(x, F - 14, F, z, AIR); if (kd < 4) w.set(x, F - 13, z, m("sticky_carpet")); return; } if (b == 20 && a > 6 && a < 34) w.set(x, F + 1, z, m("dinner_table")); if (b == 18 && a > 6 && a < 34 && fm(a, 3) == 0) w.set(x, F + 1, z, seat("seat_red", S)); int i = fm(a, 9), j = fm(b, 10); if (b > 28 && a < 36) { if (i == 2 && j < 6) w.set(x, F + 1, z, seat("seat_party", EAST)); if (i > 3 && i < 6 && j > 1 && j < 5) w.set(x, F + 1, z, m("dinner_table")); if (i == 7 && j < 6) w.set(x, F + 1, z, seat("seat_party", WEST)); } if (nn(seed, x, z, 6, 3827) > 0.72) w.fill(x, F + H - 2, F + H, z, AIR); if (fm(a, 13) == 6 && fm(b, 13) == 6) { w.set(x, F + 7, z, glow(9)); if (ri(seed, x, z, 3828, 3) == 0) w.set(x, F + 1, z, m("mannequin_doll")); } if (b == 1 && a > 8 && a < 24) w.fill(x, F + 5, F + 7, z, m("diner_neon")); }
            else { int fy = fm(a, 62); for (int f = 1; f < 3; f++) if (a < 14 || a > 48 || b > 46) w.set(x, F + f * 10, z, m("rotten_planks")); int i = fm(a, 9), j = fm(b, 21); if (i == 4 && j > 3 && j < 18 && b < 45) { int h = 8 + ri(seed, fd(x, 9), fd(z, 21), 3829, 18); if (a >= 14 && a <= 48) for (int y = 1; y < h; y++) w.set(x, F + y, z, fm(y, 4) == 0 || j == 4 || j == 17 ? v(Blocks.OAK_PLANKS) : u(seed, x, z * 40L + y, 3830) < 0.5 ? m(u(seed, x, z * 40L + y, 3831) < 0.5 ? "toy_wagon" : "toy_engine") : AIR); } if (a > 1 && a < 13 && b > 20 && b < 42) { int s = b - 21; if (a < 5 && s < 10) { w.set(x, F + 10, z, AIR); w.set(x, F + 1 + s, z, stairs(Blocks.OAK_STAIRS, S)); } if (a > 7 && a < 12 && s < 10) { w.set(x, F + 20, z, AIR); w.set(x, F + 11 + s, z, stairs(Blocks.OAK_STAIRS, S)); } } if (a == 31 && b == 56) { w.fill(x, F + 21, F + 24, z, v(Blocks.OAK_PLANKS)); exit(w, x, F + 21, z, "blue"); } if (fm(a, 15) == 7 && fm(b, 15) == 7) for (int y = 5; y < 31; y += 10) w.set(x, F + y, z, glow(6)); }
        }
    }

    /** 死亡工廠：每一座工廠都一模一樣，煤灰像雪一樣落下。別問肉是從哪來的。 */
    static final class L255 extends Kit3 {
        static final int P = 150, B0 = F - 26;
        L255() { super("level_255"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 118, F + 1, fd(z, P) * P + 112); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, P), cx = fd(x, P), cz = fd(z, P), H = 34; w.fill(x, 0, B0, z, STONE); w.set(x, B0, z, m("metal_grating")); w.fill(x, B0 + 1, F - 4, z, AIR); w.fill(x, F - 3, F - 1, z, GRAY);
            // 地下層：所有工廠在這裡連成一片肉鉤的海
            if (fm(a, 25) < 3 && fm(b, 25) < 3) w.fill(x, B0 + 1, F - 4, z, v(Blocks.DEEPSLATE_BRICKS)); if (fm(a, 6) == 0) { w.set(x, F - 5, z, m("rail_iron")); if (fm(b, 4) == 1) { w.fill(x, F - 8, F - 6, z, CHAIN); w.fill(x, F - 10 - ri(seed, x, z, 3841, 2), F - 9, z, m("hung_meat")); } } if (fm(b, 25) == 14) { w.set(x, B0 + 9, z, m("metal_grating")); } if (fm(a, 25) == 12 && fm(b, 25) == 12) w.set(x, B0 + 6, z, glow(11));
            boolean L = a >= 12 && a <= 98 && b >= 12 && b <= 48 || a >= 12 && a <= 48 && b >= 12 && b <= 128; w.set(x, F, z, nn(seed, x, z, 11, 3842) > 0.4 ? m("soot") : m("asphalt")); for (int c = 0; c < 3; c++) { double d = Math.hypot(a - 60 - c * 14, b - 30); if (d < 5) { w.fill(x, F + 1, F + 88, z, d > 3 ? m("sooty_brick") : AIR); if (d <= 3) w.set(x, F + 88, z, v(Blocks.CAMPFIRE)); if (d <= 3) w.set(x, F + 87, z, v(Blocks.HAY_BLOCK)); return; } }
            if (!L) { if (u(seed, x, z, 3843) < 0.4) w.set(x, F + 1, z, v(Blocks.GRAY_CARPET)); int i = fm(a, 24) - 6, j = b - 66; if (a > 60 && a < 140 && j >= 0 && j < 22 && i >= 0 && i < 6 && u(seed, cx * 9L + a / 24, cz, 3844) < 0.7) { boolean cab = j < 5; if (j == 5) w.set(x, F + 1, z, v(Blocks.IRON_BLOCK)); else { w.fill(x, F + 1, F + (cab ? 5 : 7), z, cab ? v(Blocks.RED_CONCRETE) : i == 0 || i == 5 || j == 6 || j == 21 ? v(Blocks.LIGHT_GRAY_CONCRETE) : v(Blocks.LIGHT_GRAY_CONCRETE)); if (cab && j == 0) w.set(x, F + 4, z, GLASS); if (cab && (i == 0 || i == 5) && j > 1 && j < 4) w.fill(x, F + 1, F + 3, z, m("truck_door")); if (!cab || j > 3) w.set(x, F + 1, z, fm(j, 6) < 2 && (i == 0 || i == 5) ? m("tire") : v(Blocks.BLACK_CONCRETE)); } w.set(x, F + (cab ? 6 : 8), z, m("soot")); } if (a == 104 && fm(b, 26) == 12) { w.fill(x, F + 1, F + 9, z, IRON); w.set(x, F + 10, z, m("work_lamp")); w.set(x, F + 6, z, glow(9)); } return; }
            boolean e = a == 12 || b == 12 || a == 48 && b >= 48 || b == 48 && a >= 48 || a == 98 || b == 128; w.set(x, F, z, mod(ModBlocks.CONCRETE_FLOOR)); w.set(x, F + H, z, v(Blocks.IRON_BLOCK)); w.set(x, F + H + 1, z, m("soot")); int o = a == 12 || a == 48 || a == 98 ? b : a; if (e) { w.fill(x, F + 1, F + H, z, m("sooty_brick")); if (fm(o, 9) > 5) w.fill(x, F + 18, F + 27, z, v(Blocks.GRAY_STAINED_GLASS)); if (a == 48 && b > 80 && fm(b, 16) < 6 && b < 124) w.fill(x, F + 1, F + 6, z, AIR); if (b == 48 && a > 70 && a < 76) w.fill(x, F + 1, F + 6, z, AIR); return; }
            boolean cor = a > 48 ? b == 40 : a == 40 && b > 48; if (cor) { w.fill(x, F + 1, F + 10, z, m("sooty_brick")); int t = fm(o = a > 48 ? a : b, 18); if (t == 9) exit(w, x, F + 1, z, "metal"); return; } if (a > 40 && a < 48 && b > 46 || b > 40 && b < 48 && a > 46) { w.set(x, F + 11, z, m("metal_grating")); if (fm(a + b, 15) == 0) w.set(x, F + 6, z, glow(8)); return; }
            int p = b > 48 ? a : b, q = b > 48 ? b : a; if (fm(p, 9) == 4) { w.set(x, F + 1, z, v(Blocks.BLACK_CONCRETE)); w.set(x, F + 13, z, m("rail_iron")); if (fm(q, 5) == 2) { w.fill(x, F + 8, F + 12, z, CHAIN); w.fill(x, F + 5, F + 7, z, m("hung_meat")); } } if (fm(p, 9) == 0 && fm(q, 22) == 11) { w.fill(x, F + 1, F + 9, z, m("boiler_plate")); } if (p == 26) { w.set(x, F + 20, z, m("metal_grating")); } if (fm(p, 9) == 0 && fm(q, 11) == 3) { w.set(x, F + 7, z, glow(10)); w.set(x, F + H - 1, z, m("work_lamp")); }
        }
    }

    /** 演示場景：廢棄的技術展示中心。螢幕上播的是你，從背後拍的。 */
    static final class L256 extends Kit3 {
        static final int C = 38;
        static final String[] NEON = {"neon_cyan", "neon_pink", "neon_green", "neon_orange"};
        L256() { super("level_256"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 6, F + 1, fd(z, C) * C + 6); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), k = ri(seed, cx, cz, 3851, 5), H = 20; w.fill(x, F - 3, F, z, BLACK); w.fill(x, F + H, F + H + 1, z, BLACK); String nc = NEON[ri(seed, cx, cz, 3852, 4)]; if (a == 0 || b == 0) { int o = a == 0 ? b : a; w.fill(x, F + 1, F + H, z, BLACK); boolean open = u(seed, cx * 2L + (a == 0 ? 1 : 0), cz, 3853) < 0.65; if (open && o > 12 && o < 26) { w.fill(x, F + 1, F + 11, z, AIR); if (o == 13 || o == 25) w.fill(x, F + 1, F + 11, z, m(nc)); else w.set(x, F + 12, z, m(nc)); } else if (!open && o == 19) w.fill(x, F + 1, F + 3, z, m("sealed_door")); else if (o > 3 && o < 35 && fm(o, 16) < 9) { w.fill(x, F + 6, F + 13, z, v(Blocks.TINTED_GLASS)); } return; }
            if (k == 0) { if (fm(a, 9) == 5 && fm(b, 9) == 5) { w.fill(x, F + 1, F + 1, z, WHITE); w.set(x, F + 2, z, m(ri(seed, x, z, 3854, 3) == 0 ? "glitch_screen" : "static_tv")); w.set(x, F + 3, z, glow(4)); } }
            else if (k == 1) { double d = Math.hypot(a - 19, b - 19); if (d < 12 && fm((int) d, 4) == 0) w.set(x, F, z, m("neon_cyan")); if (d < 1) w.fill(x, F + 1, F + 14, z, m("neon_cyan")); }
            else if (k == 2) { if (b == 30 && a > 6 && a < 32) { w.fill(x, F + 1, F + 16, z, m("glitch_screen")); if (a == 19 || a == 18 || a == 20) w.fill(x, F + 1, F + 9 + (a == 19 ? 3 : 0), z, BLACK); } if (b > 8 && b < 20 && fm(b, 4) == 0 && a > 9 && a < 29) w.set(x, F + 1, z, half(Blocks.SMOOTH_QUARTZ_SLAB, false)); }
            else if (k == 3) { int i = fm(a, 12) - 6, j = fm(b, 12) - 6; if (Math.abs(i) == 3 && Math.abs(j) == 3) w.fill(x, F + 1, F + 9, z, m(nc)); if (Math.max(Math.abs(i), Math.abs(j)) == 3) w.set(x, F + 10, z, m(nc)); }
            else if (fm(a, 4) == 2 && (b == 12 || b == 26)) arcade(w, x, F + 1, z, CABINETS[ri(seed, x, z, 3855, 3)], b == 12 ? S : N, true); if (a == 19 && b == 8) w.set(x, F + 6, z, glow(5));
        }
    }

    /** 夕陽的紫羅蘭色調：紫羅蘭原野、紫羅蘭森林。他在窗下種了一座玻璃穹頂給你。 */
    static final class L257 extends Kit3 {
        static final int P = 340;
        L257() { super("level_257"); }
        static int ground(long seed, int x, int z) { return F + 8 + (int) (nn(seed, x, z, 80, 3861) * 22 + nn(seed, x, z, 14, 3862) * 3); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 170, sz = fd(z, P) * P + 220; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 170, b = fm(z, P) - 170, gy = ground(seed, fd(x, P) * P + 170, fd(z, P) * P + 170); double d = Math.hypot(a, b), fo = nn(seed, x, z, 90, 3863), q = u(seed, x, z, 3864); boolean rock = nn(seed, x, z, 9, 3865) > 0.68; terr(w, x, z, g, rock ? v(Blocks.ANDESITE) : GRASS, DIRT);
            if (d < 36) { w.fill(x, Math.min(g, gy), gy, z, DIRT); if (g > gy) w.fill(x, gy + 1, g, z, AIR); w.set(x, gy, z, d > 33 ? v(Blocks.QUARTZ_BRICKS) : Math.abs(a) < 2 || Math.abs(b) < 2 ? GRAVEL : GRASS); double o = Math.sqrt(Math.max(0, 35.5 * 35.5 - d * d)), in = d < 34 ? Math.sqrt(34 * 34 - d * d) : 0; if (d < 35.5) w.fill(x, gy + 1 + (int) in, gy + 1 + (int) o, z, fm((int) (Math.toDegrees(Math.atan2(b, a)) + 360), 30) < 2 ? v(Blocks.QUARTZ_BRICKS) : GLASS); if (Math.abs(a) < 2 && b > 30) w.fill(x, gy + 1, gy + 4, z, AIR); if (d < 32 && Math.abs(a) >= 2 && Math.abs(b) >= 2 && q < 0.75) w.set(x, gy + 1, z, m("violet")); if (d < 1) { w.fill(x, gy + 1, gy + 2, z, m("blank_epitaph")); } if (fm(a, 16) == 8 && fm(b, 16) == 8 && d < 30) w.set(x, gy + 6, z, glow(8)); return; }
            if (fo > 0.5 && Outdoor2.tree(w, x, z, g, 11, 20, 0.75, Blocks.DARK_OAK_LOG, AIR, seed, 3866, (s, t) -> nn(seed, s, t, 90, 3863) > 0.52 && Math.hypot(fm(s, P) - 170, fm(t, P) - 170) > 44 ? ground(seed, s, t) : -40)) return; if (rock) { if (q < 0.12) w.fill(x, g + 1, g + 1, z, v(Blocks.ANDESITE)); return; } if (q < 0.6) w.set(x, g + 1, z, m("violet")); else if (q < 0.75) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 地毯房：站著剛剛好，躺下就不行。牆是濕的，頭頂上有個寫著「出口」的洞。 */
    static final class L258 extends Kit3 {
        L258() { super("level_258"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, 7) * 7 + 3, F + 1, fd(z, 7) * 7 + 3); }
        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, 7) - 3, b = fm(z, 7) - 3; BlockState c = nn(seed, x, z, 4, 3871) > 0.74 ? m("carpet_mold") : m("wet_red_carpet"); w.fill(x, 0, F + 60, z, c); if (a == 0 && b == 0) { w.fill(x, F + 1, F + 3, z, AIR); w.set(x, F + 4, z, AIR); w.set(x, F + 4, z, ladder(N)); w.set(x, F + 3, z, ladder(N)); w.fill(x, F + 1, F + 2, z, ladder(N)); }
            // 洞的上面：一片只能彎著腰走的夾層，下面是無數間一樣的房間（Wiki 沒寫洞通到哪，這裡是想像）
            w.fill(x, F + 5, F + 6, z, AIR); if (a == 0 && b == 0) w.set(x, F + 5, z, ladder(N)); if (a == 0 && b == 1) w.fill(x, F + 1, F + 5, z, c); if (fm(x, 49) < 2 || fm(z, 49) < 2) { if (fm(x, 49) < 2 && fm(z, 7) > 1 && fm(z, 7) < 5 || fm(z, 49) < 2 && fm(x, 7) > 1 && fm(x, 7) < 5) return; w.fill(x, F + 5, F + 6, z, c); } if (a == 2 && b == 2) w.set(x, F + 6, z, m("dim_bulb")); if (a == 1 && b == 0) { w.set(x, F + 5, z, SIGN); }
        }
    }

    /** 軀體：你走在一個人的裡面。心跳越來越慢，等它把你換完，你就能醒來。 */
    static final class L259 extends Kit3 {
        static final int C = 74;
        L259() { super("level_259"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 37, F + 2, fd(z, C) * C + 5); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), k = Math.floorMod(h(seed, cx, cz, 3881), 4); double a = fm(x, C) - 37, b = fm(z, C) - 37, wob = (nn(seed, x, z, 9, 3882) - 0.5) * 7, d = Math.hypot(a, b) + wob; BlockState f = nn(seed, x, z, 7, 3883) > 0.55 ? m("flesh") : m("mucosa"); w.fill(x, 0, F + 52, z, f); double r = 27; if (d < r) { double s = Math.sqrt(1 - d * d / (r * r)); w.fill(x, F + 1 - (int) (s * 5), F + 6 + (int) (s * 32), z, AIR); w.set(x, F - (int) (s * 5), z, m("rot_vein")); }
            double ta = Math.abs(b + Math.sin(x / 9.0) * 3) + wob * 0.4, tb = Math.abs(a + Math.sin(z / 9.0) * 3) + wob * 0.4, t = Math.min(ta, tb); if (t < 6 && d >= r - 3) { double s = Math.sqrt(1 - t * t / 36); w.fill(x, F + 1 - (int) (s * 2), F + 4 + (int) (s * 7), z, AIR); if (fm(tb < ta ? z : x, 6) == 0) w.set(x, F + 5 + (int) (s * 7), z, v(Blocks.BONE_BLOCK)); if (t < 1 && fm(x + z, 14) == 0) w.set(x, F + 6, z, glow(7)); } double q = Math.hypot(a, b); int cy = F + 18;
            if (k == 0 && q < 13) { double pr = 13 * (1 - 0.15 * Math.sin(a)); int up = (int) Math.sqrt(169 - q * q); w.fill(x, cy - up, cy + up, z, nn(seed, x, z, 4, 3884) > 0.6 ? m("rot_vein") : m("rot_flesh")); if (q < 2) w.fill(x, cy + 10, F + 40, z, m("rot_vein")); }                                 // 心臟
            else if (k == 1 && q < 12) { int up = (int) Math.sqrt(144 - q * q); for (int y = -up; y <= up; y++) { double e = Math.hypot(a, y); w.set(x, cy + y, z, b > 0 && e < 2.6 ? BLACK : b > 0 && e < 5.5 ? v(Blocks.LIGHT_BLUE_TERRACOTTA) : u(seed, x, z * 50L + y, 3885) < 0.05 ? v(Blocks.RED_CONCRETE) : m("clay_cream")); } }                                                // 眼睛
            else if (k == 2 && Math.abs(b) < 20) { int j = fm((int) (b + 40), 7); double e = Math.abs(Math.abs(a) - 16); if (j < 2) { int y = (int) Math.sqrt(Math.max(0, 400 - a * a)); if (Math.abs(a) < 20) w.fill(x, F + 8 + y, F + 10 + y, z, v(Blocks.BONE_BLOCK)); if (e < 2) w.fill(x, F - 2, F + 20, z, v(Blocks.BONE_BLOCK)); } if (Math.abs(a) < 2) w.fill(x, F + 27, F + 30, z, v(Blocks.BONE_BLOCK)); }                  // 肋骨
            else if (k == 3 && q < 22 && Math.sin(q * 1.1 + Math.atan2(b, a) * 2) > 0.7) w.fill(x, F - 5, F + 3 + (int) (nn(seed, x, z, 6, 3886) * 14), z, m("mucosa")); if (d < 24 && fm(x, 15) == 7 && fm(z, 15) == 7) { w.set(x, F + 2, z, glow(12)); w.set(x, F + 20, z, glow(8)); }
        }
    }

    /** 閾限極光：沒有山、沒有星星以外的光。高原的邊緣是直直切下去的。 */
    static final class L260 extends Kit3 {
        static final int P = 900;
        L260() { super("level_260"); }
        static double edge(long seed, int x, int z) { return 380 + (nn(seed, x, z, 60, 3891) - 0.5) * 70 - Math.max(Math.abs(fm(x, P) - 450), Math.abs(fm(z, P) - 450)); }
        static int ground(long seed, int x, int z) { return F + 60 + (int) (nn(seed, x, z, 70, 3892) * 7 + nn(seed, x, z, 20, 3893) * 2); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 450, sz = fd(z, P) * P + 740; return at(sx, Math.max(ground(seed, sx, sz), F + 63) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            double e = edge(seed, x, z); int g = ground(seed, x, z), WL = F + 62; if (e > 0) { w.fill(x, 1, g - 1, z, nn(seed, x, z, 6, 3894) > 0.5 ? STONE : v(Blocks.PACKED_ICE)); w.set(x, 0, z, BEDROCK); w.set(x, g, z, SNOW); if (g < WL) { w.fill(x, g + 1, WL, z, WATER); w.set(x, WL, z, v(Blocks.ICE)); } } else { w.fill(x, 0, 3, z, v(Blocks.POWDER_SNOW)); }
            double A = z / 38.0 + nn(seed, x, 0, 60, 3895) * 3 + nn(seed, x, z, 90, 3896) * 2, m1 = Math.abs(A - Math.floor(A) - 0.5) * 38; if (m1 < 1.3 && nn(seed, x, fd(z, 38), 45, 3897) > 0.42) { int y = 128 + (int) (nn(seed, x, z, 30, 3898) * 20), hh = 12 + (int) (nn(seed, x, z, 5, 3899) * 26); w.fill(x, y, y + hh, z, m("aurora")); }
            if (e > 12 && g >= WL && Outdoor2.tree(w, x, z, g, 23, 17, 0.35, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 3900, (s, t) -> edge(seed, s, t) > 14 && ground(seed, s, t) >= F + 62 ? ground(seed, s, t) : -40)) return; if (e > 0 && g >= WL && u(seed, x, z, 3901) < 0.5) w.set(x, g + 1, z, v(Blocks.SNOW)); if (fm(x, 31) == 5 && fm(z, 31) == 5 && e > 0) w.set(x, g + 6, z, glow(6));
        }
    }

    /** 平台：阿爾戈斯之眼的海上堡壘。他們會救你，也會搜你的背包。 */
    static final class L261 extends Kit3 {
        static final int P = 620, DK = F + 46, WL = F + 14;
        L261() { super("level_261"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 310, DK + 1, fd(z, P) * P + 368); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 310, b = fm(z, P) - 310, aa = Math.abs(a), ab = Math.abs(b); w.fill(x, 0, 4, z, SAND); w.fill(x, 5, WL, z, WATER); if (aa > 74 || ab > 74) return; double leg = Math.hypot(Math.abs(aa - 44), Math.abs(ab - 44)); if (leg < 7) { w.fill(x, 0, DK - 1, z, leg > 5 ? v(Blocks.YELLOW_CONCRETE) : m("deck_plate")); } if (aa <= 56 && ab <= 56) { boolean br = Math.abs(aa - 44) < 1 && fm(b + 440, 88) < 88 || Math.abs(ab - 44) < 1; if (br) { int t = Math.abs(aa - 44) < 1 ? ab : aa; w.set(x, WL + 4 + t / 2, z, m("rail_iron")); w.set(x, WL + 30 - t / 2, z, m("rail_iron")); } }
            // 夾層：巡邏艇停在下面
            if (aa <= 50 && ab <= 50 && (aa > 38 || ab > 38 || aa < 3)) { w.set(x, DK - 16, z, m("metal_grating")); if (aa == 50 || ab == 50) w.set(x, DK - 15, z, IRON); if (fm(a, 14) == 0 && fm(b, 14) == 0) w.set(x, DK - 11, z, glow(9)); } if (aa > 60 || ab > 60) return; w.fill(x, DK - 1, DK, z, m("deck_plate")); if (aa == 60 || ab == 60) { w.set(x, DK + 1, z, IRON); return; } if (a == 0 && b == 40) { w.fill(x, WL - 4, DK, z, ladder(S)); return; } if (a == 0 && b == 39) w.fill(x, WL - 4, DK - 2, z, m("rail_iron"));
            // 井架
            int i = Math.abs(a + 26), j = Math.abs(b + 26); if (i < 13 && j < 13) for (int y = 0; y < 100; y++) { int r = 12 - y / 11; boolean cor = i == r && j == r, ring = Math.max(i, j) == r && fm(y, 11) == 0, x1 = Math.max(i, j) == r && Math.abs(Math.min(i, j) - fm(y, 11) * r / 11) < 1; if (cor || ring || x1) w.set(x, DK + 1 + y, z, m("rail_iron")); } if (i == 0 && j == 0) { w.fill(x, 5, DK + 90, z, v(Blocks.GRAY_CONCRETE)); w.set(x, DK + 102, z, m("red_eye")); }
            // 居住樓、油罐、直升機坪、吊車
            int p = a - 14, q = b + 50; if (p >= 0 && p <= 38 && q >= 0 && q <= 40) { boolean e = p == 0 || p == 38 || q == 0 || q == 40; for (int f = 0; f < 5; f++) { int y = DK + f * 7; w.set(x, y + 7, z, v(Blocks.LIGHT_GRAY_CONCRETE)); boolean room = Math.abs(p - 19) == 3 || fm(q, 10) == 0 && Math.abs(p - 19) > 3; w.fill(x, y + 1, y + 6, z, e || room ? WHITE : AIR); int o = p == 0 || p == 38 ? q : p; if (e && fm(o, 5) > 2) w.fill(x, y + 3, y + 4, z, PANE); if (e && fm(o, 10) == 1) w.set(x, y + 6, z, LAMP); if (room && !e && fm(q, 10) == 5) w.fill(x, y + 1, y + 3, z, AIR); if (e && f == 0 && q == 40 && Math.abs(p - 19) < 2) w.fill(x, y + 1, y + 4, z, AIR); if (!e && !room) { if (p == 19 && fm(q, 10) == 5) w.set(x, y + 5, z, glow(12)); if (Math.abs(p - 19) == 15 && fm(q, 10) == 3) w.set(x, y + 1, z, v(Blocks.GRAY_WOOL)); if (Math.abs(p - 19) == 10 && fm(q, 10) == 5) { w.set(x, y + 5, z, glow(10)); if (f == 0) w.chest(x, y + 1, z, S, h(seed, x, z, 3911)); } } if (p == 19 && q == 1) w.fill(x, y + 1, y + 7, z, ladder(S)); } return; }
            for (int t = 0; t < 3; t++) { double d = Math.hypot(a + 44 - t * 20, b - 30); if (d < 8) { w.fill(x, DK + 1, DK + 16 + (int) Math.sqrt(64 - d * d) / 3, z, v(d > 7 && t == 1 ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE)); return; } } double hp = Math.hypot(a - 36, b - 32); if (hp < 16) { w.set(x, DK + 12, z, hp > 13 && hp < 14.5 ? v(Blocks.YELLOW_CONCRETE) : (Math.abs(Math.abs(a - 36) - 4) < 1 && Math.abs(b - 32) < 7 || Math.abs(b - 32) < 1 && Math.abs(a - 36) < 5) ? WHITE : v(Blocks.GREEN_CONCRETE)); if (Math.abs(a - 36) == 9 && Math.abs(b - 32) == 9) w.fill(x, DK + 1, DK + 11, z, m("rail_iron")); return; } if (Math.abs(b - 12) < 2 && a < -40) { w.fill(x, DK + 1, DK + 30, z, v(Blocks.ORANGE_CONCRETE)); } if (Math.abs(b - 12) < 1 && a >= -44 && a < 8) w.set(x, DK + 31 + (a + 44) / 3, z, v(Blocks.ORANGE_CONCRETE)); if (fm(a, 15) == 0 && fm(b, 15) == 0) { w.set(x, DK + 6, z, glow(13)); } if (fm(a, 11) < 4 && fm(b, 13) < 3 && u(seed, fd(a, 11), fd(b, 13), 3912) < 0.25 && ab > 12) w.fill(x, DK + 1, DK + 3, z, v(Blocks.BLUE_TERRACOTTA));
        }
    }

    /** 域層級：每一顆球都是一個概念。在哪個概念裡睡著，就會在哪裡醒來。 */
    static final class L262 extends Kit3 {
        static final int C = 96;
        static final String[] K = {"concept_punish", "concept_privacy", "concept_space", "concept_peace", "concept_plain", "concept_plain"};
        L262() { super("level_262"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 48, F + 45, fd(z, C) * C + 48); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C) - 48, b = fm(z, C) - 48, cx = fd(x, C), cz = fd(z, C); BlockState big = m(K[Math.floorMod(h(seed, cx, cz, 3921), 6)]); double d = Math.hypot(a, b); int cy = F + 24, R = 20; if (d < R) { int up = (int) Math.sqrt(R * R - d * d); w.fill(x, cy - up, cy + up, z, big); } if (Math.min(Math.abs(a), Math.abs(b)) < 2 && d > 8) { int y = d < 16 ? 0 : 0; int ty = cy + 6 - (int) (14 * Math.sin(Math.min(1, (d - 16) / 32) * Math.PI / 2)); if (d >= 16) w.set(x, ty, z, m("bubble_glass")); else if (d < 17) { } }
            // 往上走到球頂的階梯
            if (Math.abs(a) < 2 && Math.abs(b) >= 3 && Math.abs(b) <= 20) { int y = cy + 20 - Math.max(0, Math.abs(b) - 5); if (Math.abs(b) > 5) { w.set(x, y, z, m("bubble_glass")); w.fill(x, y + 1, y + 3, z, AIR); } }
            for (int s = 0; s < 4; s++) { int px = ri(seed, cx * 4L + s, cz, 3922, 76) - 38, pz = ri(seed, cx * 4L + s, cz, 3923, 76) - 38, py = F + 60 + ri(seed, cx * 4L + s, cz, 3924, 90), r = 4 + ri(seed, cx * 4L + s, cz, 3925, 6); double q = s == 3 ? Math.abs(a - px) + Math.abs(b - pz) : Math.hypot(a - px, b - pz); if (q < r) { int up = s == 3 ? (int) (r - q) : (int) Math.sqrt(r * r - q * q); w.fill(x, py - up, py + up, z, s == 3 ? m("concept_plain") : m("bubble_glass")); } }
        }
    }

    /** 綺麗粉紅：她是粉紅色的，窗外是輕柔的雜訊。「拜託來看看我！」 */
    static final class L263 extends Kit3 {
        static final int C = 40;
        L263() { super("level_263"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 20, F + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C) - 20, aa = Math.abs(a), i = fm(z, 16), cx = fd(x, C), H = 40; BlockState pk = m("lovely_pink"); w.fill(x, F - 3, F - 1, z, pk); w.set(x, F, z, m("pink_carpet")); boolean cross = fm(z, 176) < 10; int hw = cross ? 20 : i < 3 ? 8 : 10; if (aa >= hw) { w.fill(x, F + 1, F + H, z, pk); if (!cross && aa == 10 && i > 4 && i < 15 && fm(i, 3) != 1) w.fill(x, F + 4, F + 27, z, m("static_window")); if (!cross && aa == 10 && i > 4) { w.set(x, F + 12, z, pk); w.set(x, F + 20, z, pk); } } else { if (aa == hw - 1 && !cross) w.set(x, F + 1, z, pk); if (fm(z, 16) == 9 && aa == 6) w.set(x, F + 8, z, glow(14)); if (a == 0 && fm(z, 16) == 1) w.set(x, F + 10, z, glow(12)); }
            // 每隔一段，會出現一整面雜訊牆；牆上的門通往你切入的地方
            int seg = fd(z, 88); if (fm(z, 88) == 60 && aa < 10 && u(seed, cx, seg, 3931) < 0.55) { w.fill(x, F + 1, F + H, z, m("static_window")); if (aa > 5) w.fill(x, F + 1, F + 8, z, AIR); if (aa < 2) w.fill(x, F + 1, F + 5, z, m("static_door")); }
        }
    }

    /** Barnaby Bun 的歡樂百貨城：1990 年就倒閉的兒童派對餐廳。黑暗裡有兩點紅光。 */
    static final class L264 extends Kit3 {
        static final int C = 66;
        L264() { super("level_264"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 8, F + 1, fd(z, C) * C + 8); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), k = Math.floorMod(h(seed, cx, cz, 3941), 4), H = 16; w.fill(x, F - 3, F - 1, z, STONE); w.set(x, F, z, k == 1 ? m("arcade_carpet") : fm(a / 2 + b / 2, 2) == 0 ? BLACK : WHITE); w.fill(x, F + H, F + H + 1, z, BLACK); boolean e = a == 0 || b == 0; if (e) { int o = a == 0 ? b : a; w.fill(x, F + 1, F + 4, z, fm(o / 2, 2) == 0 ? BLACK : WHITE); w.fill(x, F + 5, F + H, z, m("party_wall")); if (o > 28 && o < 38) w.fill(x, F + 1, F + 8, z, AIR); if (b == 0 && a == 8 && k == 0) exit(w, x, F + 1, z, "elevator"); if (o == 14 || o == 50) w.fill(x, F + 5, F + 7, z, m("bun_poster")); return; }
            if (k == 0) { int i = fm(a, 14); if (i > 3 && i < 7 && b > 12 && b < 54) w.set(x, F + 1, z, m("table_party")); if ((i == 2 || i == 8) && b > 12 && b < 54 && fm(b, 3) == 0) w.set(x, F + 1, z, seat("seat_party", i == 2 ? EAST : WEST)); if (i == 5 && b == 30) w.set(x, F + 2, z, m("birthday_sign")); }
            else if (k == 1) { if (fm(b, 12) == 5 && fm(a, 3) == 1 && a > 6 && a < 60) { arcade(w, x, F + 1, z, new String[]{"arcade_red", "arcade_yellow", "arcade_blue", "arcade_zoo"}[ri(seed, x, z, 3942, 4)], S, u(seed, x, z, 3943) < 0.12); } }
            else if (k == 2) { if (b > 40) { w.fill(x, F + 1, F + 2, z, m("stage_floor")); if (b == 41 && (a < 26 || a > 40)) w.fill(x, F + 3, F + H, z, v(Blocks.RED_WOOL)); if (b == 60) w.fill(x, F + 3, F + H, z, v(Blocks.RED_WOOL)); int i = Math.abs(a - 33), j = Math.abs(b - 52); if (i < 4 && j < 3) w.fill(x, F + 3, F + 11, z, m("bun_fur")); if (i < 3 && j < 3) w.fill(x, F + 12, F + 16, z, m("bun_fur")); if (i == 1 && b == 50) w.set(x, F + 14, z, m("red_eye")); if (i == 1 && j < 1) w.fill(x, F + 15, F + H, z, m("bun_fur")); } else if (b > 8 && fm(b, 5) == 0 && fm(a, 2) == 0 && Math.abs(a - 33) > 3) w.set(x, F + 1, z, seat("seat_party", S)); }
            else { double d = Math.hypot(a - 33, b - 33); boolean pit = Math.abs(a - 33) < 16 && Math.abs(b - 33) < 14; if (pit) { if (Math.abs(a - 33) == 15 || Math.abs(b - 33) == 13) w.fill(x, F + 1, F + 3, z, fm(a + b, 4) < 2 ? v(Blocks.YELLOW_WOOL) : v(Blocks.RED_WOOL)); else w.set(x, F + 1, z, pick(seed, x, z, 3944, Blocks.RED_CARPET, Blocks.YELLOW_CARPET, Blocks.BLUE_CARPET, Blocks.LIME_CARPET)); } if (d < 2) w.fill(x, F + 1, F + 13, z, v(Blocks.RED_CONCRETE)); if (d >= 2 && d < 5 && fm((int) (Math.toDegrees(Math.atan2(b - 33, a - 33)) + 360), 90) < 40) w.set(x, F + 9, z, v(Blocks.YELLOW_CONCRETE)); int i = a - 48, j = b - 50; if (i >= 0 && i < 14 && j >= 0 && j < 12) { boolean g = i == 0 || j == 0 || i == 13 || j == 11; if (g) { w.fill(x, F + 1, F + 8, z, v(Blocks.SPRUCE_PLANKS)); if (j == 0 && i > 3 && i < 10) w.fill(x, F + 2, F + 4, z, GLASS); if (i == 0 && j == 5) w.fill(x, F + 1, F + 3, z, AIR); if (i == 13 && j == 5) exit(w, x, F + 1, z, "metal"); } else if (j == 9) w.set(x, F + 1, z, m("static_tv")); } }
            if (fm(a, 22) == 11 && fm(b, 22) == 11) { w.set(x, F + H, z, FLICKER); if (u(seed, x, z, 3945) < 0.6) w.set(x, F + 6, z, glow(9)); } if (fm(a, 33) == 30 && fm(b, 33) == 30 && u(seed, x, z, 3946) < 0.15) w.set(x, F + 9, z, m("red_eye"));
        }
    }

    /** 山村：不管往哪走，翻過下一座山，前面還是這個村子。 */
    static final class L265 extends Kit3 {
        static final int P = 300;
        static final House[] HS = {new House(20, 14, 2, 6, v(Blocks.SPRUCE_PLANKS), v(Blocks.DARK_OAK_LOG), v(Blocks.DARK_OAK_PLANKS), PANE, LANTERN, "living", "kitchen", "bed", "bed"), new House(16, 12, 1, 6, v(Blocks.COBBLESTONE), v(Blocks.SPRUCE_LOG), v(Blocks.SPRUCE_PLANKS), PANE, LANTERN, "bed", "living")};
        L265() { super("level_265"); }
        static double vil(int x, int z) { return Math.hypot((fm(x, P) - 150) * 0.8, fm(z, P) - 150); }
        static int ground(long seed, int x, int z) { double r = Math.max(0, vil(x, z) - 78), t = Math.min(1, r / 55); return (int) (F + 10 + nn(seed, x, z, 60, 3951) * 5 + t * (Math.pow(nn(seed, x, z, 48, 3952), 1.3) * 90 + nn(seed, x, z, 14, 3953) * 8)); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 150, sz = fd(z, P) * P + 196; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 150, b = fm(z, P) - 150, cx = fd(x, P), cz = fd(z, P); double r = vil(x, z); boolean road = Math.abs(a) < 3 && b > -76 || Math.abs(b) < 3 && Math.abs(a) < 88 || Math.hypot(a, b) < 9; boolean steep = Math.abs(ground(seed, x + 1, z) - g) + Math.abs(ground(seed, x, z + 1) - g) > 3; terr(w, x, z, g, road ? pick(seed, x, z, 3954, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.GRAVEL) : steep ? STONE : GRASS, steep ? STONE : DIRT);
            if (g > F + 74 && !steep) w.set(x, g + 1, z, v(Blocks.SNOW)); if (Math.hypot(a, b) < 1) { w.fill(x, g + 1, g + 9, z, v(Blocks.BIRCH_LOG)); return; } if (Math.abs(a) == 4 && fm(b, 22) == 8 && r < 78) { w.fill(x, g + 1, g + 4, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, g + 5, z, LANTERN); w.set(x, g + 4, z, glow(11)); return; }
            for (int i = 0; i < 4; i++) for (int s = -1; s <= 1; s += 2) { int hz = b + 62 - i * 32, hx = s > 0 ? a - 10 : -a - 10; if (Math.abs(b - (-62 + i * 32 + 7)) > 14 || hx < -3 || hx > 24) continue; House H = HS[fm(i + (s > 0 ? 0 : 1), 2)]; int y = ground(seed, cx * P + 150 + s * 20, cz * P + 150 - 55 + i * 32); if (hz >= -2 && hz <= H.d() + 1 && hx >= -2 && hx <= H.w() + 1 && !(Math.abs(b) < 4)) { w.fill(x, Math.min(g, y) - 1, y, z, v(Blocks.COBBLESTONE)); if (g > y) w.fill(x, y + 1, g, z, AIR); if (house(w, x, z, hx, hz, y, H, null, seed)) return; w.set(x, y, z, GRASS); return; } } if (Math.abs(a) < 7 && b < -70 && b > -74 && fm(a, 3) == 0) { w.fill(x, g + 1, g + 2, z, m("mourner")); return; }                   // 面朝樹林站著的四個人
            if (Outdoor2.tree(w, x, z, g, 9, 24, 0.85, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 3955, (s, t) -> vil(s, t) < 82 || Math.abs(fm(s, P) - 150) < 5 ? -40 : ground(seed, s, t))) return; if (!steep && !road && u(seed, x, z, 3956) < 0.25) w.set(x, g + 1, z, v(u(seed, x, z, 3957) < 0.5 ? Blocks.FERN : Blocks.SHORT_GRASS)); double A = z / 60.0 + nn(seed, x, 0, 60, 3958) * 3, m1 = Math.abs(A - Math.floor(A) - 0.5) * 60; if (m1 < 0.8 && nn(seed, x, fd(z, 60), 45, 3959) > 0.5) w.fill(x, 176, 188 + (int) (nn(seed, x, z, 5, 3960) * 18), z, m("aurora"));
        }
    }

    /** 碾（碎）：巨大的樹根浮在霧裡，慢慢地動。洞一打開，就不會再打開第二次。 */
    static final class L266 extends Kit3 {
        static final int P = 420;
        L266() { super("level_266"); }
        static double top(long seed, int x, int z) { double r = Math.hypot(fm(x, P) - 210, fm(z, P) - 210); return F + 120 - (r < 80 ? 0 : Math.pow((r - 80) / 11, 2.05)) + nn(seed, x, z, 30, 3961) * 9; }
        static boolean root(long seed, int x, int z) { int a = fm(x, P) - 210, b = fm(z, P) - 210; double r = Math.hypot(a, b), an = Math.atan2(b, a) + nn(seed, x, z, 40, 3962) * 1.5; return r < 84 + nn(seed, x, z, 12, 3963) * 10 || Math.sin(an * 11 + r / 40) > Math.min(0.92, (r - 90) / 130); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 210, sz = fd(z, P) * P + 240; return at(sx, (int) top(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 210, b = fm(z, P) - 210; double r = Math.hypot(a, b), t = top(seed, x, z); if (t < 2 || !root(seed, x, z)) return; int g = (int) t; BlockState bark = m("grey_root"); boolean out = r > 175; double ho = Math.hypot(fm(a, 50) - 25, fm(b, 50) - 25); boolean hole = r > 40 && r < 160 && ho < 3 && u(seed, fd(x, 50), fd(z, 50), 3964) < 0.5; w.fill(x, out ? 0 : Math.max(0, g - 14 - (int) (nn(seed, x, z, 9, 3965) * 22) - (int) Math.max(0, r - 90)), g, z, bark); if (hole) { w.fill(x, g - 40, g, z, AIR); return; } if (r < 90 && nn(seed, x, z, 8, 3966) > 0.55) w.set(x, g, z, v(Blocks.ROOTED_DIRT));
            if (a == 24 && b == 0) { w.fill(x, g + 1, g + 5, z, v(Blocks.IRON_BLOCK)); exit(w, x, g + 1, z, "elevator"); return; } if (a == -30 && b == 12) { w.fill(x, g + 1, g + 3, z, m("dirty_mirror")); return; } int tx = fm(x, 13) - 6, tz = fm(z, 13) - 6; if (r < 150 && Math.hypot(a, b - 30) > 4 && Math.abs(a - 24) + Math.abs(b) > 8) { long s = h(seed, fd(x, 13), fd(z, 13), 3967); int H = 16 + (int) (s >> 5 & 15), ox = (int) (s >> 10 & 3) - 2, oz = (int) (s >> 13 & 3) - 2; if (tx == ox && tz == oz) { w.fill(x, g + 1, g + H, z, m("grey_root")); return; } if ((tx == ox) != (tz == oz) && Math.abs(tx - ox) + Math.abs(tz - oz) < 4) for (int y = 9; y < H; y += 3) if ((s >> y & 1) == 0 && ((tx == ox) == ((y & 1) == 0))) w.set(x, g + y + Math.abs(tx - ox) + Math.abs(tz - oz) - 1, z, m("grey_root")); if (tx == ox + 1 && fm(x + z, 3) == 0 && (s >> 20 & 7) == 0) w.fill(x, g + 3, g + 5, z, v(Blocks.COBWEB)); }
        }
    }

    /** 我們的家？：一座很美的島。河流進湖裡，有人在這裡等了你三年。 */
    static final class L267 extends Kit3 {
        static final int P = 640;
        static final House CAB = new House(18, 14, 1, 6, v(Blocks.OAK_PLANKS), v(Blocks.OAK_LOG), v(Blocks.SPRUCE_PLANKS), PANE, LANTERN, "living", "bed", "kitchen", "empty");
        L267() { super("level_267"); }
        static double sh(long seed, int x, int z) { return 235 + (nn(seed, x, z, 60, 3971) - 0.5) * 90 - Math.hypot(fm(x, P) - 320, fm(z, P) - 320); }
        static double lake(long seed, int x, int z) { return Math.hypot(fm(x, P) - 320, fm(z, P) - 320) + (nn(seed, x, z, 24, 3972) - 0.5) * 26; }
        static double riv(int x, int z) { int a = fm(x, P) - 320, b = fm(z, P) - 320; return b < 0 ? Math.abs(a - Math.sin(b / 24.0) * 18) : 99; }
        static int ground(long seed, int x, int z) { double s = sh(seed, x, z); if (s < 0) return (int) (F + 12 + Math.max(-14, s * 0.4)); double l = lake(seed, x, z), v = Math.min(l - 44, riv(x, z) - 5); double base = F + 13 + Math.min(1, s / 40) * (4 + nn(seed, x, z, 46, 3973) * 34) * Math.min(1, Math.max(0, v) / 34); return (int) (v < 0 ? F + 13 + Math.max(-7, v * 0.5) : base); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 320, sz = fd(z, P) * P + 380; return at(sx, Math.max(ground(seed, sx, sz), F + 13) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 13, a = fm(x, P) - 320, b = fm(z, P) - 320; double s = sh(seed, x, z); terr(w, x, z, g, g < WL ? pick(seed, x, z, 3974, Blocks.GRAVEL, Blocks.COBBLESTONE, Blocks.STONE) : s < 14 && g < WL + 2 ? SAND : GRASS, DIRT); if (g < WL) w.fill(x, g + 1, WL, z, WATER); if (Math.abs(b + 90) < 2 && riv(x, z) < 12) { w.fill(x, g + 1, WL + 2, z, u(seed, x, z, 3975) < 0.25 ? v(Blocks.MOSSY_COBBLESTONE) : v(Blocks.OAK_LOG)); return; }                          // 有人造的水壩
            int hx = a - 14, hz = b - 62, gy = ground(seed, fd(x, P) * P + 343, fd(z, P) * P + 389); if (hx > -3 && hx < 22 && hz > -3 && hz < 18) { w.fill(x, Math.min(g, gy), gy, z, DIRT); if (g > gy) w.fill(x, gy + 1, g, z, AIR); if (house(w, x, z, hx, hz, gy, CAB, null, seed)) return; w.set(x, gy, z, GRASS); if (hx == -2 && hz == 6) w.set(x, gy + 1, z, m("graffiti_mailbox")); return; } if (Outdoor2.tree(w, x, z, g, 10, 17, 0.75, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 3976, (p, q) -> { int B = fm(q, P) - 320, A = fm(p, P) - 320; return sh(seed, p, q) > 16 && ground(seed, p, q) > F + 15 && !(A > 4 && A < 44 && B > 50 && B < 88) ? ground(seed, p, q) : -40; })) return; double q = u(seed, x, z, 3977); if (g >= WL && s > 14 && q < 0.4) w.set(x, g + 1, z, v(q < 0.03 ? Blocks.CORNFLOWER : q < 0.06 ? Blocks.BLUE_ORCHID : q < 0.12 ? Blocks.FERN : Blocks.SHORT_GRASS));
        }
    }

    /** 衛生間：你終於找到了一間廁所。門在你走到之前關上，裡面有人在笑。 */
    static final class L268 extends Kit3 {
        static final int C = 30;
        L268() { super("level_268"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 4, F + 1, fd(z, C) * C + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = 11; w.fill(x, F - 3, F, z, v(Blocks.SMOOTH_SANDSTONE)); w.fill(x, F + 1, F + H + 2, z, m("mustard_brick")); boolean ca = a < 9 && u(seed, cx, fd(z, C), 3981) < 0.85, cb = b < 9; if (ca || cb) { w.fill(x, F + 1, F + H, z, AIR); w.set(x, F + H + 1, z, v(Blocks.SPRUCE_PLANKS)); if (a == 1 && !cb) w.set(x, F + H, z, v(Blocks.COPPER_BLOCK)); if (b == 1 && !ca) w.set(x, F + H, z, v(Blocks.COPPER_BLOCK)); if (a == 4 && b == 4) { w.set(x, F + H, z, BULB); w.set(x, F + 6, z, glow(9)); } }
            if (b == 9 && !ca && a > 12) { int o = fm(a, 9); if (o >= 3 && o <= 5) { boolean e = o != 4; w.fill(x, F + 1, F + 4, z, e ? v(Blocks.SPRUCE_LOG) : m("closed_washroom")); if (!e) w.set(x, F + 4, z, m("lit_transom")); } } if (b == 8 && !ca && fm(a, 9) == 4 && a > 12) w.set(x, F + 1, z, glow(6)); if (a >= 10 && b >= 11 && a < 29 && b < 14 && fm(a, 9) == 4) { w.fill(x, F + 1, F + 3, z, AIR); w.set(x, F + 3, z, glow(15)); if (b == 13) w.set(x, F + 1, z, m("spotless_toilet")); } if (a == 9 && b > 14 && b < 24 && ca) { w.fill(x, F + 1, F + 1 + (b - 14), z, v(Blocks.BLACKSTONE)); }
        }
    }

    /** 月光中的天狗：墓碑上是那些從來沒存在過的人。樹林通往大多數的層級。 */
    static final class L269 extends Kit3 {
        static final int P = 360;
        L269() { super("level_269"); }
        static int ground(long seed, int x, int z) { return F + 8 + (int) (nn(seed, x, z, 60, 3991) * 12); }
        static double yard(long seed, int x, int z) { return Math.hypot(fm(x, P) - 180, fm(z, P) - 180) + (nn(seed, x, z, 30, 3992) - 0.5) * 30; }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 184, sz = fd(z, P) * P + 180; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double r = yard(seed, x, z); terr(w, x, z, g, nn(seed, x, z, 9, 3993) > 0.6 ? v(Blocks.PODZOL) : GRASS, DIRT); if (r < 84) { int i = fm(x, 10), j = fm(z, 13); boolean on = u(seed, fd(x, 10), fd(z, 13), 3994) < 0.8; int gy = ground(seed, fd(x, 10) * 10 + 5, fd(z, 13) * 13 + 5); if (on && i >= 3 && i <= 6 && j >= 2 && j <= 9) { w.fill(x, Math.min(g, gy), gy, z, DIRT); if (g > gy) w.fill(x, gy + 1, g, z, AIR); boolean e = i == 3 || i == 6 || j == 9; if (j == 2) { int k = ri(seed, fd(x, 10), fd(z, 13), 3995, 3); if (i == 4 || i == 5) w.fill(x, gy + 1, gy + 2 + k, z, pick(seed, fd(x, 10), fd(z, 13), 3996, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.DEEPSLATE_BRICKS)); return; } w.set(x, gy, z, e ? v(Blocks.POLISHED_ANDESITE) : v(Blocks.COARSE_DIRT)); if (!e && u(seed, fd(x, 10), fd(z, 13), 3997) < 0.2) w.fill(x, gy - 3, gy, z, AIR); return; } if (u(seed, x, z, 3998) < 0.3) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS)); return; }
            if (Outdoor2.tree(w, x, z, g, 7, 26, 0.9, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 3999, (s, t) -> yard(seed, s, t) > 88 ? ground(seed, s, t) : -40)) return; if (fm(x, 71) == 8 && fm(z, 71) == 8 && r > 120) { w.fill(x, g + 1, g + 3, z, m("gold_door_ajar")); w.set(x, g + 4, z, glow(12)); return; } if (u(seed, x, z, 4000) < 0.2) w.set(x, g + 1, z, v(Blocks.FERN));
        }
    }

    /** 紅色世界：紅太陽、紅河、紅地平線。喝了這裡的水，你會看到更多紅色。 */
    static final class L270 extends Kit3 {
        static final int P = 600;
        L270() { super("level_270"); }
        static double river(long seed, int x, int z) { return Math.abs(nn(seed, x, z, 110, 4011) - 0.5) * 170; }
        static int ground(long seed, int x, int z) { double r = river(seed, x, z), c = nn(seed, x, z, 130, 4012); return (int) (F + 10 + (r < 11 ? -(11 - r) * 0.8 : Math.min(3, (r - 11) * 0.3)) + nn(seed, x, z, 20, 4013) * 2 + (c > 0.68 ? Math.min(34, (c - 0.68) * 700) : 0)); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 300, sz = fd(z, P) * P + 372; for (int i = 0; i < 200; i++) if (river(seed, sx + i, sz) > 16) return at(sx + i, ground(seed, sx + i, sz) + 1, sz); return at(sx, F + 20, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 9; w.fill(x, 0, g - 1, z, v(Blocks.RED_TERRACOTTA)); w.set(x, g, z, nn(seed, x, z, 8, 4014) > 0.5 ? m("red_soil") : v(Blocks.RED_SAND)); if (g < WL) w.fill(x, g + 1, WL, z, WATER); int a = fm(x, P) - 300, b = fm(z, P) - 260; double d = Math.hypot(a, b); if (d < 24 && Math.abs(b) < 2) { int up = (int) Math.sqrt(576 - a * a); w.fill(x, F + 50 - up, F + 50 + up, z, m("red_sun")); }
            if (g < WL - 4) { int i = fm(x, 23), j = fm(z, 23); if (i < 3 && j < 3 && u(seed, fd(x, 23), fd(z, 23), 4015) < 0.5) { if (i == 1 && j == 1) { w.set(x, g, z, m("steel_breach")); } else w.set(x, g, z, v(Blocks.IRON_BLOCK)); } } else if (g > WL && u(seed, x, z, 4016) < 0.004) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
        }
    }

    /** 無盡廢礦：每一百公尺一個岔口，每條路一個數字。聽到管子轟隆作響，就快跑。 */
    static final class L273 extends Kit3 {
        static final int C = 100;
        L273() { super("level_273"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 50, F + 1, fd(z, C) * C); }

        @Override public void column(Writer w, int x, int z, long seed) {
            w.set(x, 0, z, BEDROCK); w.fill(x, 1, F + 60, z, nn(seed, x, z, 6, 4021) > 0.55 ? v(Blocks.COBBLED_DEEPSLATE) : v(Blocks.DEEPSLATE)); int a = fm(x + 50, C) - 50, b = fm(z + 50, C) - 50, cx = fd(x + 50, C), cz = fd(z + 50, C); double wx = Math.sin(z / 13.0) * 2 * Math.min(1, Math.max(0, Math.abs(b) - 20) / 15.0), wz = Math.sin(x / 13.0) * 2 * Math.min(1, Math.max(0, Math.abs(a) - 20) / 15.0), no = (nn(seed, x, z, 5, 4022) - 0.5) * 3, R = Math.hypot(a, b); boolean ex = Math.abs(b - wz) + no < 5, ez = Math.abs(a - wx) + no < 5;
            if (R < 17 + no) { double s = Math.sqrt(Math.max(0, 1 - R * R / 400)); w.set(x, F, z, GRAVEL); w.fill(x, F + 1, F + 5 + (int) (s * 24), z, AIR); int k = ri(seed, cx, cz, 4023, 8); if (R < 7) { w.fill(x, F - 24, F, z, AIR); w.fill(x, F - 25, F - 1, z, WATER); } if (Math.abs(Math.abs(a) - 8) < 1 && b == 13 || Math.abs(Math.abs(b) - 8) < 1 && a == 13) { w.fill(x, F + 1, F + 3, z, v(Blocks.OAK_FENCE)); w.set(x, F + 4, z, m("door_digit").setValue(dev.backrooms.block.Shaped.Digit.N, ri(seed, x, z, 4024, 10))); } if (a == -11 && b == -11 && k < 3) w.set(x, F + 1, z, m(k == 0 ? "mine_key_b" : "mine_key_a")); if (a == 11 && b == -11) { w.set(x, F + 1, z, LANTERN); w.set(x, F + 3, z, glow(8)); if (k == 5) w.chest(x, F + 1, z, S, h(seed, x, z, 4025)); } if (R > 13 && fm(a - b, 23) == 4) w.fill(x, F + 1, F + 8, z, m("rusty_pipes")); return; }
            if (!ex && !ez) return; double t = ex ? Math.abs(b - wz) + no : Math.abs(a - wx) + no; int o = ex ? a : b, up = 5 + (int) (Math.sqrt(Math.max(0, 25 - t * t)) * 0.9); w.set(x, F, z, u(seed, x, z, 4026) < 0.5 ? GRAVEL : MUD); w.fill(x, F + 1, F + up, z, AIR); int lat = (int) Math.round(ex ? b - wz : a - wx); if (fm(o, 9) == 0) { if (Math.abs(lat) == 3) w.fill(x, F + 1, F + 6, z, v(Blocks.SPRUCE_LOG)); if (Math.abs(lat) <= 3) w.set(x, F + 7, z, v(Blocks.SPRUCE_PLANKS)); } if (Math.abs(lat) == 1 && fm(o, 9) != 0) w.set(x, F, z, m("rail_iron")); if (lat == 2 && fm(o, 36) == 18) { w.set(x, F + 5, z, LANTERN); w.set(x, F + 4, z, glow(6)); } if (nn(seed, x, z, 7, 4027) > 0.75 && Math.abs(lat) < 2) { w.set(x, F, z, WATER); w.fill(x, F - 6, F - 1, z, WATER); }
        }
    }

    /** Parkson 的電梯：Question 和 Rose 向你問好。坐多久，由電梯決定。 */
    static final class L275 extends Kit3 {
        static final int P = 90;
        L275() { super("level_275"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 45, F + 101, fd(z, P) * P + 76); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 45, b = fm(z, P) - 45, aa = Math.abs(a), ab = Math.abs(b), Y = F + 100; w.fill(x, 0, 255, z, mod(ModBlocks.CONCRETE_FLOOR)); int m = Math.max(aa, ab);
            // 混凝土樓梯井，繞著電梯一直轉上去
            if (m <= 18) { w.fill(x, 4, 250, z, AIR); if (m >= 12 && m < 18) { double t = (Math.atan2(b, a) / Math.PI / 2 + 1) % 1; for (int k = 0; k < 16; k++) { int y = 6 + (int) ((k + t) * 16); if (y > Y - 1 && y < Y + 9 && b > 0 && aa < 6) continue; w.fill(x, y - 1, y, z, mod(ModBlocks.CONCRETE_FLOOR)); if (m == 12) w.set(x, y + 1, z, IRON); if (m == 15 && fm((int) (t * 96), 24) == 6) w.set(x, y + 5, z, glow(7)); } } }
            // 轎廂：綠牆、木條地板、銅柵欄
            if (aa <= 5 && ab <= 6) { boolean e = aa == 5 || ab == 6; w.set(x, Y, z, v(Blocks.STRIPPED_SPRUCE_LOG)); w.fill(x, Y + 1, Y + 8, z, e ? v(Blocks.GREEN_TERRACOTTA) : AIR); w.set(x, Y + 9, z, v(Blocks.STRIPPED_SPRUCE_LOG)); if (e) { w.set(x, Y + 1, z, v(Blocks.SPRUCE_PLANKS)); if (b == 6 && aa <= 2) w.fill(x, Y + 1, Y + 5, z, AIR); if (b == -6 && aa <= 3) w.fill(x, Y + 2, Y + 6, z, v(Blocks.COPPER_GRATE)); if (aa == 5 && ab < 2) w.fill(x, Y + 3, Y + 5, z, v(Blocks.COPPER_GRATE)); } if (a == 0 && b == 0) { w.set(x, Y + 8, z, LAMP); w.set(x, Y + 6, z, glow(12)); } if (a == -4 && ab < 4) w.set(x, Y + 1, z, seat("seat_wood", EAST)); if (aa < 2 && ab < 2) w.fill(x, Y + 10, 250, z, CHAIN); return; }
            // 門廳：白色棋盤地磚、楓木平台
            if (b > 6 && b < 40 && aa <= 5) { if (b < 19 && aa > 3) return; w.fill(x, Y - 1, Y, z, mod(ModBlocks.CONCRETE_FLOOR)); w.set(x, Y, z, fm(a + b, 2) == 0 ? WHITE : v(Blocks.LIGHT_GRAY_CONCRETE)); w.fill(x, Y + 1, Y + 9, z, AIR); w.set(x, Y + 10, z, mod(ModBlocks.CONCRETE_FLOOR)); if (b >= 19) { if (aa == 5) w.fill(x, Y + 1, Y + 9, z, m("drywall")); if (aa == 4) w.set(x, Y + 1, z, v(Blocks.BIRCH_PLANKS)); } else if (aa == 3) w.fill(x, Y + 1, Y + 1, z, IRON); if (b == 39) w.fill(x, Y + 1, Y + 9, z, m("drywall")); if (a == 0 && fm(b, 11) == 2) { w.set(x, Y + 9, z, b < 19 ? AIR : LAMP); w.set(x, Y + 6, z, glow(12)); } }
        }
    }

    private TwoHundreds5() {}
}
