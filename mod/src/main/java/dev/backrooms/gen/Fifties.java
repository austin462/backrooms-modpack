package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Level 51–60：照 wikidot 的描述與圖片重做。 */
final class Fifties {
    /** 遺忘之城：巨大地下洞穴裡，大理石迷宮圍著一座半埋在沙裡的古城，正中央是傾斜的神殿。 */
    static final class L51 extends Kit2 {
        static final int P = 448, R = 150, C = 14, MH = 13;
        final BlockState marble = v(Blocks.CALCITE), gold = m("gold_zigzag"), pillar = v(Blocks.QUARTZ_PILLAR), sandst = v(Blocks.SANDSTONE), cut = v(Blocks.CUT_SANDSTONE), glyph = m("glyph_stone"), ooze = m("black_ooze"), rock = v(Blocks.TUFF);

        L51() { super("level_51"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 9, F + 1, fd(z, P) * P + 9); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, P) - P / 2, dz = fm(z, P) - P / 2;
            double r = Math.hypot(dx, dz) + nn(seed, x, z, 40, 511) * 14;
            w.set(x, F - 1, z, rock);
            if (r > R) { maze(w, x, z, r, seed); return; }
            int roof = F + 26 + (int) (Math.sqrt(Math.max(0, R * R - r * r)) * 0.62 + nn(seed, x, z, 18, 513) * 12);
            w.fill(x, roof, Math.min(roof + 3, F + 140), z, u(seed, x, z, 514) < 0.012 ? v(Blocks.GLOWSTONE) : rock);
            if (fm(x, 18) == 9 && fm(z, 18) == 9) { w.set(x, F + 20, z, glow(12)); w.set(x, F + 44, z, glow(11)); }
            double tr = Math.hypot(dx, dz);
            if (tr < 44) { temple(w, x, z, dx, dz, tr, seed); return; }
            int sand = F + (int) (nn(seed, x, z, 26, 515) * 6 * Math.min(1, (r > R - 10 ? 0 : 1)));
            w.fill(x, F, sand, z, SAND);
            // 半埋的古城：每塊 24 格一棟，牆頂崩塌
            int cx = fd(dx, 24), cz = fd(dz, 24), a = fm(dx, 24), b = fm(dz, 24);
            if (u(seed, cx, cz, 516) < 0.86 && a >= 3 && b >= 3 && r < R - 16) {
                int fl = 1 + ri(seed, cx, cz, 517, 4), break_ = (int) (nn(seed, x, z, 7, 518) * 9);
                boolean ex = a == 3 || a == 23, ez = b == 3 || b == 23;
                if (ex || ez) {
                    int hTop = F + 2 + fl * 6 - break_, t = ex ? b : a;
                    for (int y = sand + 1; y <= hTop; y++) if (!(fm(y - F, 6) >= 2 && fm(y - F, 6) <= 4 && fm(t, 5) == 1)) w.set(x, y, z, fm(y - F, 6) == 0 ? cut : sandst);
                    if (Math.abs(t - 13) <= 1) w.fill(x, sand + 1, sand + 4, z, AIR);
                } else {
                    for (int k = 1; k < fl; k++) if (nn(seed, x, z, 6, 519 + k) > 0.5) w.set(x, F + 2 + k * 6, z, cut);
                    if (u(seed, x, z, 520) < 0.02) w.set(x, sand + 1, z, v(u(seed, x, z, 521) < 0.5 ? Blocks.DECORATED_POT : Blocks.FLOWER_POT));
                }
            }
        }

        void maze(Writer w, int x, int z, double r, long seed) {
            w.set(x, F, z, gold);
            int top = F + MH;
            boolean wall = wall(x, z, C, 4, 5, 0.72, seed, 522);
            if (r < R + 4) { boolean gate = fm(x, C) >= 7 && fm(x, C) <= 11 || fm(z, C) >= 7 && fm(z, C) <= 11; w.fill(x, F + 1, F + 40, z, marble); if (gate) w.fill(x, F + 1, F + 8, z, AIR); return; }
            if (wall) {
                w.fill(x, F + 1, top, z, marble);
                w.set(x, F + 1, z, v(Blocks.QUARTZ_BRICKS)); w.set(x, top - 1, z, gold);
                if (u(seed, x, z, 523) < 0.05) w.fill(x, F + 2 + ri(seed, x, z, 524, 5), F + 8, z, v(Blocks.MOSS_BLOCK));       // 裂縫裡的藤
            } else {
                int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C);
                boolean hole = u(seed, cx, cz, 525) < 0.05 && !(cx == fd(x, P) * P / C && cz == fd(z, P) * P / C);
                if (hole && Math.abs(a - 9) <= 1 && Math.abs(b - 9) <= 1) {
                    w.fill(x, top, top + 5, z, a == 9 && b == 9 ? AIR : ooze); w.set(x, top + 6, z, ooze);
                    if (a == 9 && b == 9) w.fill(x, F + 1, top + 5, z, v(Blocks.SCAFFOLDING).setValue(BlockStateProperties.STABILITY_DISTANCE, 0));
                    if (a == 10 && b == 10) w.set(x, F, z, ooze);
                    return;
                }
                if ((a == 4 || a == 13 || b == 4 || b == 13)) {
                    double q = u(seed, x, z, 526);
                    if (q < 0.10) w.set(x, F + 1, z, v(Blocks.DECORATED_POT));
                    else if (q < 0.13) w.set(x, F + 1, z, v(Blocks.BARREL));
                    else if (q < 0.17) w.set(x, F + 1, z, v(Blocks.CANDLE).setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 3));
                    else if (q < 0.172) w.chest(x, F + 1, z, S, h(seed, x, z, 527));
                }
                if (a == 9 && b == 9) { w.set(x, top - 1, z, LANTERN.setValue(BlockStateProperties.HANGING, true)); w.set(x, F + 5, z, glow(12)); }
            }
            w.fill(x, top, top + 1, z, marble);
        }

        void temple(Writer w, int x, int z, int dx, int dz, double r, long seed) {
            int tilt = fd(dx, 11), base = F + 6 + tilt;                               // 整座神殿歪了
            int step = (int) Math.max(0, (r - 34) * 0.7);
            w.fill(x, F, base - step, z, r > 34 ? cut : v(Blocks.SMOOTH_SANDSTONE));
            if (r > 34) { if (u(seed, x, z, 528) < 0.05) w.set(x, base - step + 1, z, v(Blocks.DEAD_BUSH)); return; }
            // 地面以下：藏起來的圓桌大廳
            if (r < 24) {
                w.fill(x, F - 14, F + 1, z, AIR); w.set(x, F - 15, z, gold);
                if (r > 22) { w.fill(x, F - 14, F + 1, z, marble); }
                int ax = Math.abs(dx), az = Math.abs(dz);
                if (r < 5) w.set(x, F - 14, z, marble);
                for (int k = 0; k < 12; k++) {
                    double an = k * Math.PI / 6; int px = (int) Math.round(Math.cos(an) * 21), pz = (int) Math.round(Math.sin(an) * 21);
                    if (dx == px && dz == pz) { BlockState d = u(seed, k, 0, 529) < 0.34 ? door("dark_wood") : null; w.fill(x, F - 14, F - 10, z, marble); if (d != null) putDoor(w, x, F - 14, z, d); else w.fill(x, F - 14, F - 13, z, v(Blocks.IRON_BLOCK)); }
                    int qx = (int) Math.round(Math.cos(an) * 9), qz = (int) Math.round(Math.sin(an) * 9);
                    if (dx == qx && dz == qz) { w.set(x, F - 14, z, pillar); w.fill(x, F - 13, F - 12, z, QUARTZ); }
                }
                if (ax == 12 && az == 12) { w.fill(x, F - 14, F + 1, z, pillar); }
                if (ax == 10 && az == 10) w.set(x, F - 9, z, glow(13));
                if (dx == 0 && dz == 16) w.fill(x, F - 14, base, z, ladder(N));
                if (dx == 0 && dz == 17) w.fill(x, F - 14, base, z, marble);
                if (dx == 0 && dz == 16) { w.set(x, base + 1, z, AIR); }
            }
            boolean col = r > 28 && r < 33 && fm(dx, 8) < 2 && fm(dz, 8) < 2;
            int roof = base + 18;
            if (col) w.fill(x, base + 1, roof - 1, z, pillar);
            if (r < 26 && r > 24 && !(Math.abs(dx) < 4 || Math.abs(dz) < 4)) w.fill(x, base + 1, roof - 1, z, dz < 0 && Math.abs(dx) < 14 ? glyph : marble);     // 銘文牆
            if (nn(seed, x, z, 9, 530) > 0.36) w.fill(x, roof, roof + Math.max(1, (int) ((34 - r) * 0.35)), z, cut);
            if (r < 34 && u(seed, x, z, 531) < 0.06 && !(dx == 0 && dz == 16)) w.set(x, base, z, v(Blocks.MOSS_BLOCK));
            if ((Math.abs(dx) == 12 && Math.abs(dz) == 12)) { w.set(x, base, z, WATER); w.fill(x, base + 1, base + 5, z, WATER); }                                  // 噴水
            if (Math.abs(dx) == 18 && dz == 0) { w.fill(x, base + 1, base + 3, z, v(Blocks.CHISELED_QUARTZ_BLOCK)); w.set(x, base + 4, z, v(Blocks.CARVED_PUMPKIN)); }
            if (fm(dx, 10) == 0 && fm(dz, 10) == 0) w.set(x, base + 6, z, glow(12));
        }
    }

    /** 已抵達目的地：伸手不見五指的石灰岩洞，牆上有赭紅色的壁畫。有東西在看著你。 */
    static final class L52 extends Kit2 {
        final BlockState rock = v(Blocks.DRIPSTONE_BLOCK), lime = m("limestone"), paint = m("cave_painting"), brown = v(Blocks.PACKED_MUD);

        L52() { super("level_52"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, CC) * CC + 48, F + 1, fd(z, CC) * CC + 48); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            double o = cave(seed, x, z, 34, 541);
            BlockState st = nn(seed, x, z, 12, 542) > 0.5 ? rock : nn(seed, x, z, 9, 543) > 0.55 ? lime : brown;
            w.set(x, F - 1, z, rock); w.set(x, F, z, st);
            double big = nn(seed, x, z, 120, 544);
            int hgt = o <= 0 ? 0 : 2 + (int) (Math.min(1, o * 5) * (1 + Math.pow(big, 3) * 110) + o * 12);     // 有的地方不到 2 米，有的高得看不見頂
            if (hgt == 0) { w.fill(x, F + 1, F + 60, z, st); if (u(seed, fd(x, 3), fd(z, 3), 545) < 0.16) w.fill(x, F + 2, F + 3, z, paint); return; }
            w.fill(x, F + hgt + 1, F + Math.max(64, hgt + 3), z, st);
            if (hgt > 5 && u(seed, x, z, 546) < 0.09) w.fill(x, F + hgt + 1 - ri(seed, x, z, 547, Math.min(9, hgt - 3)), F + hgt, z, v(Blocks.POINTED_DRIPSTONE).setValue(BlockStateProperties.VERTICAL_DIRECTION, net.minecraft.core.Direction.DOWN));
            double q = u(seed, x, z, 548);
            if (fm(x, CC) == 48 && fm(z, CC) == 48) return;
            if (q < 0.0012) w.set(x, F + 1, z, v(Blocks.CAMPFIRE).setValue(BlockStateProperties.LIT, false));
            else if (q < 0.004) w.set(x, F + 1, z, v(Blocks.SKELETON_SKULL));
            else if (q < 0.0046) w.chest(x, F + 1, z, S, h(seed, x, z, 549));
            else if (q < 0.010) w.set(x, F, z, WATER);
        }
    }

    /** 孤獨：一間普通的屋子，前門走出去還是這間屋子。窗外永遠是清晨。 */
    static final class L53 extends Kit2 {
        static final int P = 56, W = 34, D = 30;
        final House h = new House(W, D, 2, 6, m("cream_wall"), OAK, v(Blocks.SMOOTH_QUARTZ), m("false_window"), BULB, "living", "kitchen", "bath", "bed", "bed", "bath");

        L53() { super("level_53"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 11 + W / 2, F + 1, fd(z, P) * P + 13 + D - 4); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 11, b = fm(z, P) - 13;
            boolean in = a >= 0 && a < W && b >= 0 && b < D;
            w.fill(x, F - 9, F - 1, z, in ? v(Blocks.COBBLESTONE) : BLACK);
            if (!in) return;
            house(w, x, z, a, b, F, h, ModBlocks.st(ModBlocks.WHITE_DOOR), seed);
            boolean edge = a == 0 || b == 0 || a == W - 1 || b == D - 1;
            if (!edge) {                                                               // 地下室：堆著吃的
                w.fill(x, F - 7, F - 1, z, AIR);
                furnish(w, x, z, a - 1, b - 1, W - 2, D - 2, F - 8, "store", seed);
                if (fm(a, 7) == 3 && fm(b, 6) >= 2 && b > 6) w.fill(x, F - 7, F - 6 + ri(seed, x, z, 551, 3), z, v(ri(seed, x, z, 552, 2) == 0 ? Blocks.HAY_BLOCK : Blocks.MELON));
                if (a == W - 2 && b == D - 2) w.fill(x, F - 7, F, z, ladder(WEST));
                if (fm(a, 11) == 5 && fm(b, 11) == 5) w.set(x, F - 1, z, BULB);
            }
            // 聖誕裝飾與碎玻璃
            if (a >= W - 8 && a <= W - 4 && b >= D - 8 && b <= D - 4) {
                int r = Math.abs(a - W + 6) + Math.abs(b - D + 6);
                if (r == 0) { w.fill(x, F + 1, F + 5, z, v(Blocks.SPRUCE_LOG)); w.set(x, F + 6, z, m("star_lamp")); }
                else if (r <= 2) w.fill(x, F + 2, F + 6 - r * 2, z, u(seed, x, z, 553) < 0.3 ? v(Blocks.REDSTONE_LAMP).setValue(BlockStateProperties.LIT, true) : leaf(Blocks.SPRUCE_LEAVES));
                else if (r == 3) w.set(x, F + 1, z, v(ri(seed, x, z, 554, 2) == 0 ? Blocks.RED_GLAZED_TERRACOTTA : Blocks.LIME_GLAZED_TERRACOTTA));
            }
            if (!edge && b == D - 2 && fm(a, 3) == 0 && Math.abs(a - W / 2) > 1) w.set(x, F + 5, z, v(Blocks.SPRUCE_LEAVES).setValue(BlockStateProperties.PERSISTENT, true));
        }
    }

    /** 螺旋樓梯間：方形天井的樓梯一路往下；淺藍色剝落的壁紙，走廊與房間，窗外是深藍的海。 */
    static final class L54 extends Kit2 {
        static final int P = 96, C = 48, STEP = 16;
        final BlockState paper = m("blue_peeling"), rot = m("rotten_planks"), metal = ModBlocks.st(ModBlocks.METAL_GRATING);

        L54() { super("level_54"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + C + 13, 8 + 32 * 4 + 1, fd(z, P) * P + C); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, P) - C, dz = fm(z, P) - C, ax = Math.abs(dx), az = Math.abs(dz), r = Math.max(ax, az);
            w.fill(x, 0, 2, z, paper); w.fill(x, 240, 242, z, paper);
            if (r <= 10) { shaft(w, x, z, dx, dz, r, seed); return; }
            for (int k = 0; k < 7; k++) level(w, x, z, dx, dz, r, 8 + 32 * k, k, seed);
        }

        /** 一片一片剝落的壁紙。 */
        BlockState paper(long seed, int x, int y, int z) { return nn(seed, x + z, y, 7, 574) > 0.62 ? m("blue_peeling_bad") : paper; }

        void shaft(Writer w, int x, int z, int dx, int dz, int r, long seed) {
            if (r == 10) {
                for (int y = 3; y < 240; y++) w.set(x, y, z, paper(seed, x, y, z));
                if (dx == 10 && Math.abs(dz) <= 1) for (int k = 0; k < 7; k++) w.fill(x, 8 + 32 * k + 1, 8 + 32 * k + 4, z, AIR);
                return;
            }
            if (r <= 4) {                                                             // 天井；中央偶爾漂著一顆藍色的球
                if (u(seed, fd(x, P), fd(z, P), 561) < 0.35) for (int y = -4; y <= 4; y++) { double d = Math.sqrt(dx * dx + dz * dz + y * y); if (d <= 3.6) w.set(x, 128 + y, z, d < 2 ? v(Blocks.SEA_LANTERN) : v(Blocks.LIGHT_BLUE_STAINED_GLASS)); }
                if (r == 4 && (Math.abs(dx) == 4 && Math.abs(dz) == 4)) w.fill(x, 3, 239, z, v(Blocks.IRON_BLOCK));
                return;
            }
            int s = dx == r ? 0 : dz == r ? 1 : dx == -r ? 2 : 3;                    // 沿著四邊繞一圈升 16 格；東側中點 = 平台
            double t = (s == 0 ? dz : s == 1 ? -dx : s == 2 ? -dz : dx) / (double) r;
            double turn = fmod((s + t * 0.5) / 4.0);
            int half = Math.abs(dx) >= 5 && s == 0 && Math.abs(dz) <= 1 ? 0 : (int) (turn * STEP * 2);
            for (int k = 0; k < 15; k++) {
                int y = 8 + k * STEP + half / 2;
                boolean gone = u(seed, x * 31L + k, z, 562) < 0.015 && half > 2;
                w.set(x, y, z, metal);
                if (gone) continue;
                if (fm(half, 2) == 1) w.set(x, y + 1, z, half(Blocks.DARK_OAK_SLAB, false)); else w.set(x, y, z, rot);
                if (r == 5) w.set(x, y + (fm(half, 2) == 1 ? 2 : 1), z, IRON);
                if (r == 9 && half == 16) w.set(x, y + 5, z, u(seed, x, z + k, 563) < 0.55 ? BULB : DEAD);
                if (r == 9 && half == 0 && dz == 0) w.set(x, y + 5, z, BULB);
            }
        }

        static double fmod(double d) { return d - Math.floor(d); }

        void level(Writer w, int x, int z, int dx, int dz, int r, int y, int k, long seed) {
            int H = 9;
            w.set(x, y - 1, z, DOAK); w.set(x, y, z, rot); w.set(x, y + H, z, paper);
            boolean cx = Math.abs(dx) <= 2, cz = Math.abs(dz) <= 2, ring = r <= 15;
            if (ring || cx || cz) {
                if (fm(dx + dz, 12) == 0 && (r == 13 || cx && cz || (cx && dx == 0) || (cz && dz == 0))) w.set(x, y + H - 1, z, u(seed, x + k * 77L, z, 564) < 0.4 ? BULB : u(seed, x, z, 565) < 0.4 ? FLICKER : DEAD);
                if (u(seed, x + k * 13L, z, 566) < 0.004) w.set(x, y, z, WATER);
                return;
            }
            // 走廊兩側的房間：16 格一間
            int px = Math.abs(dx) - 3, pz = Math.abs(dz) - 3;
            int a = fm(px, 15), b = fm(pz, 15);
            long room = h(seed, fd(x - C, P) * 977L + fd(dx, 15) + (dx < 0 ? 40 : 0), fd(z - C, P) * 991L + fd(dz, 15) + (dz < 0 ? 40 : 0), 567 + k);
            boolean wx = a == 0 || r == 16 && Math.abs(dx) == 16, wz = b == 0 || r == 16 && Math.abs(dz) == 16;
            if (wx || wz) {
                for (int i = y + 1; i < y + H; i++) w.set(x, i, z, paper(seed, x, i, z));
                int t = wx ? b : a;
                boolean corridor = wx && px == 0 || wz && pz == 0;
                if (!(wx && wz) && t == 8) {
                    double q = u(seed, x * 7L + k, z, 568);
                    if (corridor && q < 0.45) { BlockState d = door("wooden"); if (q < 0.16 && d != null) putDoor(w, x, y + 1, z, d); else w.fill(x, y + 1, y + 2, z, v(Blocks.SPRUCE_WOOD)); }
                    else w.fill(x, y + 1, y + 4, z, AIR);
                }
                if (corridor && t == 3 && u(seed, x * 3L + k, z, 569) < 0.05) w.set(x, y + 2, z, m("shop_sign"));
                return;
            }
            int kind = (int) Math.floorMod(room, 7L);
            if (kind == 0) {                                                          // 深藍色的海
                if (a >= 11) w.fill(x, y + 1, y + H - 1, z, a == 11 ? v(Blocks.BLUE_STAINED_GLASS) : a == 14 ? v(Blocks.PRISMARINE) : WATER);
                if (a == 13 && fm(b, 4) == 2) w.set(x, y + 1, z, v(Blocks.SEA_LANTERN));
            } else if (kind == 1 && Math.floorMod(room >> 8, 3) == 0) {              // 撞穿牆壁的火車
                if (b >= 5 && b <= 9 && a >= 4) { w.fill(x, y + 1, y + 5, z, a == 4 ? m("train_front") : v(Blocks.RED_CONCRETE)); if (a > 4) w.set(x, y + 3, z, GLASS); }
                else if (a > 2 && u(seed, x, z, 570) < 0.3) w.set(x, y + 1, z, v(Blocks.COBBLESTONE));
            } else {
                double q = u(seed, x + k * 5L, z, 571);
                if (q < 0.05) w.set(x, y + 1, z, seat("seat_wood", net.minecraft.core.Direction.from2DDataValue(ri(seed, x, z, 572, 4))));
                else if (q < 0.08) w.set(x, y + 1, z, m("table_wood"));
                else if (q < 0.081) w.chest(x, y + 1, z, S, h(seed, x, z, 573 + k));
                if (a == 7 && b == 7 && Math.floorMod(room >> 4, 3) == 0) w.set(x, y + H - 1, z, BULB);
            }
        }
    }

    /** 休憩驛站：無盡相連、無人的鄉村餐館。點餐櫃台、廚房、一排排綠色卡座。 */
    static final class L55 extends Kit2 {
        static final int W = 56, D = 44, H = 11;
        final BlockState floor = m("herringbone"), wall = m("diner_wall"), trim = v(Blocks.STRIPPED_SPRUCE_WOOD), brick = ModBlocks.st(ModBlocks.GRIMY_BRICK), tile = ModBlocks.st(ModBlocks.CEILING_TILE);

        L55() { super("level_55"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, W) * W + 28, F + 1, fd(z, D) * D + 40); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, W), b = fm(z, D), cx = fd(x, W), cz = fd(z, D);
            boolean warm = fm(cx + cz, 2) == 0;
            w.set(x, F - 1, z, STONE); w.set(x, F, z, warm ? floor : v(Blocks.POLISHED_ANDESITE));
            w.set(x, F + H, z, tile); w.set(x, F + H + 1, z, STONE);
            boolean wx = a == 0, wz = b == 0;
            if (wx || wz) {
                w.fill(x, F + 1, F + H - 1, z, warm ? wall : brick); w.fill(x, F + 1, F + 2, z, trim); if (warm) w.set(x, F + H - 1, z, v(Blocks.BRICKS));
                int t = wx ? b : a, mid = wx ? 34 : 28;
                if (!(wx && wz) && Math.abs(t - mid) <= 2) { w.fill(x, F + 1, F + 6, z, AIR); if (Math.abs(t - mid) == 2) w.fill(x, F + 1, F + 6, z, trim); }
                else if (!(wx && wz) && fm(t, 7) >= 4) w.fill(x, F + 4, F + 7, z, m("false_window"));
                if (wz && a == 46) { BlockState d = u(seed, cx, cz, 581) < 0.25 ? door("glass") : null; if (d != null) { putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, SIGN); } }
                return;
            }
            if (fm(a, 9) == 4 && fm(b, 9) == 4) w.set(x, F + H, z, u(seed, x, z, 582) < 0.75 ? LAMP : DEAD);
            if (fm(a, 18) == 9 && fm(b, 18) == 9) w.set(x, F + 5, z, glow(11));
            if (fm(a, 18) <= 2 && fm(b, 18) <= 2 && a > 3 && b > 18) { w.set(x, F + H - 2, z, fm(a, 18) == 1 && fm(b, 18) == 1 ? v(Blocks.DARK_OAK_FENCE) : fm(a, 18) == 1 || fm(b, 18) == 1 ? half(Blocks.DARK_OAK_SLAB, true) : AIR); if (fm(a, 18) == 1 && fm(b, 18) == 1) w.set(x, F + H - 1, z, v(Blocks.DARK_OAK_FENCE)); }
            if (b <= 13 && a >= 6 && a <= 50) {                                       // 廚房與點餐櫃台
                if (b == 13) { if (a < 44) { w.set(x, F + 1, z, trim); w.set(x, F + 2, z, half(Blocks.SMOOTH_STONE_SLAB, false)); } w.fill(x, F + 7, F + H - 1, z, warm ? trim : brick); return; }
                if (a == 6 || a == 50) { w.fill(x, F + 1, F + H - 1, z, brick); if (b == 10) w.fill(x, F + 1, F + 3, z, AIR); return; }
                w.set(x, F, z, ModBlocks.st(ModBlocks.WAITING_TILE));
                if (b == 6 && a < 40) w.set(x, F + 1, z, v(fm(a, 4) == 0 ? Blocks.SMOKER : fm(a, 4) == 2 ? Blocks.CAULDRON : Blocks.SMOOTH_STONE));
                if (b == 1 && a < 40) w.fill(x, F + 1, F + 2, z, m("magnet_fridge"));
                if (a >= 41 && b <= 8) {                                               // 冷凍庫
                    if (a == 41 || b == 8) { w.fill(x, F + 1, F + 5, z, v(Blocks.IRON_BLOCK)); if (a == 45) w.fill(x, F + 1, F + 3, z, AIR); }
                    else { w.set(x, F + 6, z, v(Blocks.IRON_BLOCK)); double q = u(seed, cx, cz, 583);
                        if (b == 1) w.fill(x, F + 1, F + 2, z, a == 44 && q < 0.10 ? m("red_freezer") : a == 47 && q > 0.93 ? m("gold_freezer") : v(Blocks.WHITE_CONCRETE));
                        if (a == 49 && b >= 3 && b <= 5 && q > 0.3 && q < 0.5) { w.fill(x, F + 1, F + 3, z, v(Blocks.BLUE_ICE)); }
                        if (a == 45 && b == 4) w.set(x, F + 4, z, glow(9)); }
                }
                if (a == 20 && b == 3) w.chest(x, F + 1, z, S, h(seed, x, z, 584));
                return;
            }
            if (b >= 18 && b <= 41) {
                int t = fm(b - 18, 6), s = fm(a - 3, 13);
                boolean aisle = Math.abs(a - 28) <= 3 || Math.abs(b - 34) <= 1;
                if (warm && s < 9 && a > 3 && !aisle) {                                // 綠色卡座＋木邊
                    if (t == 0) w.set(x, F + 1, z, seat("seat_green", S));
                    if (t == 2 && s >= 3 && s <= 5) w.set(x, F + 1, z, m("table_wood"));
                    if (t == 4) w.set(x, F + 1, z, seat("seat_green", N));
                    if (t == 5) w.fill(x, F + 1, F + 2, z, trim);
                } else if (!warm && !aisle && a > 3) {                                 // 高腳木桌、紅色長椅
                    if (t == 1 && fm(s, 4) == 1) w.fill(x, F + 1, F + 1, z, m("table_wood"));
                    if (t == 1 && fm(s, 4) != 1 && fm(s, 2) == 0) w.set(x, F + 1, z, seat("seat_wood", fm(s, 4) == 0 ? EAST : WEST));
                    if (b == 41) w.set(x, F + 1, z, seat("seat_red", N));
                }
                if (u(seed, x, z, 585) < 0.01) w.set(x, F, z, v(Blocks.GRAVEL));
            }
        }
    }

    /** 凍傷：光滑的藍冰圓形隧道，發出青色的光，一路往下通到「奇點」。 */
    static final class L56 extends Kit2 {
        static final int P = 576;
        final BlockState ice = v(Blocks.BLUE_ICE), pack = v(Blocks.PACKED_ICE), dark = v(Blocks.DEEPSLATE);

        L56() { super("level_56"); }

        static int ground(int x, int z) { double d = Math.hypot(fm(x, P) - P / 2.0, fm(z, P) - P / 2.0); return 18 + (int) (Math.min(1, Math.max(0, d - 24) / 230) * 70); }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 48, sz = fd(z, P) * P + 48; return at(sx, ground(sx, sz) + 1, sz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(x, z), dx = fm(x, P) - P / 2, dz = fm(z, P) - P / 2; double d = Math.hypot(dx, dz);
            w.set(x, g - 1, z, dark);
            if (d < 26) {                                                             // 奇點：頂上破了洞，光柱落下來
                w.set(x, g, z, d < 6 ? v(Blocks.SEA_LANTERN) : ice);
                int top = g + 12 + (int) (Math.sqrt(26 * 26 - d * d) * 1.6);
                if (d > 24 && !(Math.abs(dx) <= 3 || Math.abs(dz) <= 3)) w.fill(x, g + 1, top + 8, z, ice);
                if (!(nn(seed, x, z, 7, 591) > 0.66)) w.fill(x, top, top + 3, z, ice);
                if (fm(dx, 9) == 0 && fm(dz, 9) == 0) w.set(x, g + 6, z, glow(15));
                if (d > 8 && u(seed, x, z, 592) < 0.012) { w.fill(x, g + 1, g + 2, z, pack); w.set(x, g + 3, z, v(Blocks.ZOMBIE_HEAD)); }                        // 凍住的實體
                return;
            }
            double o = cave(seed, x, z, 40, 593);
            boolean snow = nn(seed, x, z, 90, 594) > 0.7 && o > 0.12;                 // 變寬、鋪著雪的洞
            w.set(x, g, z, snow ? SNOW : u(seed, x, z, 595) < 0.12 ? ice : nn(seed, x, z, 8, 596) > 0.55 ? v(Blocks.BLACKSTONE) : dark);
            BlockState st = nn(seed, x, z, 14, 597) > 0.42 ? ice : pack;
            int hgt = o <= 0 ? 0 : 3 + (int) (Math.sqrt(Math.min(1, o * 4.5)) * (8 + nn(seed, x, z, 80, 598) * 26));
            if (hgt == 0) {
                w.fill(x, g + 1, g + 38, z, st);
                if (fm(z, CC) == 48 && cave(seed, x + 1, z, 40, 593) > 0 && u(seed, x, z, 599) < 0.6) { BlockState door = door("metal"); if (door != null) putDoor(w, x, g + 1, z, door); }
                return;
            }
            w.fill(x, g + hgt + 1, g + 40, z, st);
            if (fm(x, 6) == 3 && fm(z, 6) == 3) { w.set(x, g + Math.max(2, hgt - 1), z, glow(12)); if (hgt > 16) w.set(x, g + 5, z, glow(8)); }
            if (d < 170 && u(seed, x, z, 600) < 0.10) w.fill(x, g + hgt + 1 - ri(seed, x, z, 601, Math.max(1, hgt / 2)), g + hgt, z, pack);              // 越靠近核心，冰柱越多
            double q = u(seed, x, z, 602);
            if (q < 0.0012) w.chest(x, g + 1, z, S, h(seed, x, z, 603)); else if (q < 0.005) w.set(x, g + 1, z, v(Blocks.BARREL));
        }
    }

    /** 白日美術館：登記室後面是無盡的畫廊；盯著一幅畫，就會被吸進它描繪的層級。 */
    static final class L57 extends Kit2 {
        static final int W = 52, D = 40, H = 15;
        final BlockState white = v(Blocks.WHITE_CONCRETE), dark = v(Blocks.POLISHED_DEEPSLATE), cream = m("cream_wall");

        L57() { super("level_57"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, W * 4) * W * 4 + 26, F + 1, fd(z, D * 4) * D * 4 + 30); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, W), b = fm(z, D), cx = fd(x, W), cz = fd(z, D);
            boolean reg = fm(cx, 4) == 0 && fm(cz, 4) == 0, studio = !reg && u(seed, cx, cz, 611) < 0.08;
            w.set(x, F - 1, z, STONE); w.set(x, F + H, z, fm(x, 4) == 0 ? v(Blocks.LIGHT_GRAY_CONCRETE) : white); w.set(x, F + H + 1, z, STONE);
            w.set(x, F, z, reg || studio ? OAK : dark);
            boolean wx = a <= 1, wz = b <= 1;
            if (wx || wz) {
                w.fill(x, F + 1, F + H - 1, z, white); w.set(x, F + 1, z, dark);
                if (wx && wz) return;
                int t = wx ? b - 2 : a - 2, len = wx ? D - 2 : W - 2, mid = len / 2;
                if (Math.abs(t - mid) <= 2) { w.fill(x, F + 1, F + 7, z, AIR); return; }
                int slot = t < mid ? 0 : 1, c = slot == 0 ? mid / 2 : mid + mid / 2 + 1, face = wx ? a : b;     // 每面牆左右各一幅，大小不一
                long k = h(seed, cx * 4L + slot * 2 + face, cz * 2L + (wx ? 1 : 0), 612);
                int pw = 5 + 2 * (int) Math.floorMod(k, 4L), ph = 5 + (int) Math.floorMod(k >> 5, 4L), p = t - c + pw / 2, q = F + 2;
                if (p >= 0 && p < pw) for (int i = 0; i < ph; i++) w.set(x, q + i, z, canvas((int) Math.floorMod(k >> 9, 8L), p, i, pw, ph));
                if (p == pw / 2) w.set(x, q + ph, z, v(Blocks.OCHRE_FROGLIGHT));
                return;
            }
            if (fm(a, 10) == 5 && fm(b, 9) == 5) { w.set(x, F + H - 1, z, LAMP); w.set(x, F + 7, z, glow(12)); }
            if (reg) registration(w, x, z, a - 2, b - 2, seed);
            else if (studio) studio(w, x, z, a - 2, b - 2, seed);
            else if (Math.abs(b - 21) <= 1 && Math.abs(a - 14) <= 3 || Math.abs(b - 21) <= 1 && Math.abs(a - 40) <= 3) w.set(x, F + 1, z, seat("seat_red", b < 21 ? N : S));
        }

        void registration(Writer w, int x, int z, int a, int b, long seed) {
            if (b == 6 && a >= 6 && a <= 18 || a == 18 && b <= 6 && b > 1) { w.set(x, F + 1, z, DOAK); w.set(x, F + 2, z, half(Blocks.SMOOTH_QUARTZ_SLAB, false)); }
            if (b == 0 && a >= 4 && a <= 20) w.fill(x, F + 1, F + 4, z, v(Blocks.BOOKSHELF));
            if (a == 0 && b > 20) w.fill(x, F + 1, F + 10, z, fm(b, 5) == 0 ? v(Blocks.WHITE_WOOL) : m("false_window"));
            if ((a == 8 || a == 12) && (b == 25 || b == 29)) w.set(x, F + 1, z, seat("seat_black", a == 8 ? EAST : WEST));
            if (a == 10 && b >= 25 && b <= 29) w.set(x, F + 1, z, m("table_white"));
            if ((a == 6 || a == 24 || a == 42) && b == 16) { w.fill(x, F + 10, F + H - 1, z, v(Blocks.CHAIN)); w.set(x, F + 9, z, v(Blocks.FLOWERING_AZALEA)); }   // 三盆吊蘭
            if ((a == 38 || a == 46) && b == 6) { w.fill(x, F + 1, F + 2, z, v(Blocks.QUARTZ_PILLAR)); w.fill(x, F + 3, F + 5, z, v(Blocks.CHISELED_QUARTZ_BLOCK)); w.set(x, F + 6, z, v(Blocks.SKELETON_SKULL)); }
        }

        void studio(Writer w, int x, int z, int a, int b, long seed) {
            if (b == 0 && a >= 30 && a <= 42) w.fill(x, F + 1, F + 7, z, a == 30 || a == 42 ? OAK : m("art_island"));            // 假的海灘窗景
            int t = Math.abs(a - 38) + Math.abs(b - 28);
            if (t <= 5) { w.set(x, F + 7 - t, z, u(seed, x, z, 613) < 0.25 ? m("star_lamp") : v(Blocks.BLUE_WOOL)); if (t == 5 && a != 38) w.set(x, F + 1, z, v(Blocks.BLUE_WOOL)); }   // 有星星的藍帳篷
            if (a == 10 && b >= 8 && b <= 18 && fm(b, 4) != 0) w.fill(x, F + 1, F + 4, z, v(Blocks.BIRCH_TRAPDOOR).setValue(BlockStateProperties.OPEN, true).setValue(BlockStateProperties.HORIZONTAL_FACING, EAST));
            if (b == 30 && a >= 6 && a <= 10) w.set(x, F + 1, z, seat("seat_blue", N));
            if ((a == 18 || a == 19) && (b == 28 || b == 29)) w.set(x, F + 1, z, v(Blocks.BLUE_WOOL));
            if (a == 0 && b < 12) w.fill(x, F + 1, F + 5, z, v(Blocks.BOOKSHELF));
            if (a == 24 && b == 8) { w.set(x, F + 1, z, v(Blocks.OAK_FENCE)); w.set(x, F + 2, z, m(ARTS[ri(seed, x, z, 614, 8)])); }
            if (b == 0 && a >= 45 && a <= 47) { w.fill(x, F + 1, F + 4, z, v(Blocks.LIGHT_BLUE_TERRACOTTA)); if (a == 46) { BlockState d = door("white"); if (d != null) putDoor(w, x, F + 1, z, d); } }
        }
    }

    /** 水上奇觀：乾涸的室內水上樂園，漂流河、褪色的滑梯、塗鴉；窗外只有明亮的白色虛空。 */
    static final class L58 extends Kit2 {
        static final int W = 144, D = 120, HW = 118, HD = 92, H = 30;
        final BlockState wall = v(Blocks.LIGHT_GRAY_TERRACOTTA), graf = m("graffiti_wall"), beige = ModBlocks.st(ModBlocks.CONCRETE_FLOOR), blue = v(Blocks.LIGHT_BLUE_CONCRETE), turf = m("plastic_turf_blue"), pool = v(Blocks.SMOOTH_SANDSTONE);

        L58() { super("level_58"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, W) * W + 59, F + 1, fd(z, D) * D + 86); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, W), b = fm(z, D), cx = fd(x, W), cz = fd(z, D);
            w.fill(x, F - 3, F - 2, z, STONE);
            if (a >= HW || b >= HD) { service(w, x, z, a, b, seed); return; }
            w.fill(x, F - 1, F, z, beige);
            int arch = F + H - (int) (Math.pow((b - HD / 2.0) / (HD / 2.0), 2) * 12);
            w.fill(x, arch, arch + 1, z, fm(x, 9) == 0 ? v(Blocks.IRON_BLOCK) : fm(x, 9) == 4 && fm(b, 14) > 4 ? v(Blocks.WHITE_STAINED_GLASS) : wall);
            if (fm(x, 16) == 8 && fm(z, 16) == 8) { w.set(x, F + 13, z, glow(14)); w.set(x, F + 4, z, glow(9)); }
            boolean ex = a == 0 || a == HW - 1, ez = b == 0 || b == HD - 1;
            if (ex || ez) {
                int t = ex ? b : a;
                w.fill(x, F + 1, arch, z, wall);
                for (int i = 1; i <= 5; i++) w.set(x, F + i, z, u(seed, t * 7L + i, cz + (ex ? 9 : 0), 621) < 0.3 ? graf : wall);
                if (fm(t, 12) >= 3 && fm(t, 12) <= 8) w.fill(x, F + 8, F + 14, z, m("false_window"));
                if (Math.abs(t - (ex ? HD / 2 : HW / 2)) <= 2) w.fill(x, F + 1, F + 5, z, AIR);
                return;
            }
            // 彎彎的漂流河：現在是乾的
            double dx = (a - HW / 2.0) / 44, dz = (b - HD / 2.0) / 30, rr = Math.sqrt(dx * dx + dz * dz) + Math.sin(Math.atan2(dz, dx) * 3) * 0.12;
            boolean river = Math.abs(rr - 0.78) < 0.11, rim = Math.abs(rr - 0.78) < 0.135;
            if (river || rim) {
                if (rim && !river) { w.set(x, F, z, blue); return; }
                w.set(x, F, z, AIR); w.set(x, F - 1, z, pool);
                if (nn(seed, x, z, 8, 622) > 0.6) w.set(x, F, z, v(Blocks.RED_CARPET));                                              // 不知道哪來的紅葉
                return;
            }
            if (rr < 0.6) {
                if (nn(seed, x, z, 14, 623) > 0.4) {
                    w.set(x, F, z, turf);
                    Outdoor2.tree(w, x, z, F, 13, 7, 0.5, Blocks.BROWN_TERRACOTTA, m("plastic_turf_blue"), seed, 624, (p, q) -> F);
                    if (u(seed, x, z, 625) < 0.004) w.set(x, F + 1, z, v(Blocks.SWEET_BERRY_BUSH).setValue(BlockStateProperties.AGE_3, 3));
                    if (u(seed, fd(x, 4), fd(z, 4), 626) < 0.05) w.fill(x, F + 1, F + 1 + ri(seed, x, z, 627, 3), z, v(Blocks.GRAY_TERRACOTTA));
                }
            } else if (rr > 1.0 && b > HD - 18 && a > 20 && a < 96 && fm(a, 8) < 4) {                                              // 看台的野餐桌
                w.set(x, F, z, blue); int t = fm(b, 6); if (t == 2 && fm(a, 8) > 0) w.set(x, F + 1, z, m("table_wood")); if (t == 1 || t == 3) w.set(x, F + 1, z, seat("seat_wood", t == 1 ? S : N));
            }
            slides(w, x, z, a, b, cx, cz, seed);
        }

        void slides(Writer w, int x, int z, int a, int b, int cx, int cz, long seed) {
            BlockState[] col = {v(Blocks.PINK_TERRACOTTA), v(Blocks.YELLOW_TERRACOTTA), v(Blocks.LIGHT_BLUE_TERRACOTTA), v(Blocks.LIME_TERRACOTTA)};
            for (int k = 0; k < 4; k++) {                                             // 管狀滑梯：從高台繞圈往下
                double ox = k < 2 ? 22 : HW - 23, oz = fm(k, 2) == 0 ? 20 : HD - 21, dx = a - ox, dz = b - oz, r = Math.hypot(dx, dz);
                if (r > 14) continue;
                boolean black = k == 0 && u(seed, cx, cz, 628) < 0.5;
                double an = (Math.atan2(dz, dx) + Math.PI) / (2 * Math.PI);
                for (int t = 0; t < 3; t++) {
                    double cy = F + 2 + (an + t) * 6;
                    for (int y = F + 1; y < F + 25; y++) { double q = Math.hypot(r - 10, y - cy); if (q <= 2.6 && q > 1.5 && !(y > cy + 1.2 && fm(y + t, 5) < 2)) w.set(x, y, z, black ? v(Blocks.BLACK_GLAZED_TERRACOTTA) : col[k]); }
                }
                if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) { w.set(x, F + 21, z, v(Blocks.WHITE_CONCRETE)); if (Math.abs(dx) == 2 && Math.abs(dz) == 2) w.fill(x, F + 1, F + 20, z, u(seed, x, z + 1, 629) < 0.5 ? v(Blocks.WHITE_CONCRETE) : m("corrugated_rust")); if (dx == 0 && dz == 0) { w.fill(x, F + 1, F + 20, z, v(Blocks.WHITE_CONCRETE)); } if (dx == 1 && dz == 0) w.fill(x, F + 1, F + 21, z, ladder(EAST)); }
            }
        }

        /** 廊道、咖啡廳、儲藏室：地圖上藍、綠、黃的房間。 */
        void service(Writer w, int x, int z, int a, int b, long seed) {
            int H2 = 10, p = a >= HW ? a - HW : -1, q = b >= HD ? b - HD : -1;
            w.fill(x, F - 1, F, z, ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE)); w.fill(x, F + H2, F + H2 + 1, z, STONE);
            boolean hall = p >= 10 && p <= 15 || q >= 11 && q <= 16 || (p >= 0 && Math.abs(b - HD / 2) <= 2) || (q >= 0 && Math.abs(a - HW / 2) <= 2);
            if (hall) {
                if (p == 10 || q == 11) w.set(x, F + 8, z, ModBlocks.st(ModBlocks.RUSTY_PIPES));
                if (fm(x + z, 22) == 0) w.set(x, F + H2 - 1, z, u(seed, x, z, 630) < 0.5 ? BULB : DEAD);
                return;
            }
            int t = p >= 0 ? b : a, s = p >= 0 ? p : q, c = fm(t, 14), k = ri(seed, fd(x, 14), fd(z, 14), 631, 5);
            boolean edge = c == 0 || (p >= 0 ? p == 0 || p == 9 || p == 16 || p == 25 : q == 0 || q == 10 || q == 17 || q == 27);
            BlockState col = new BlockState[]{v(Blocks.LIGHT_BLUE_TERRACOTTA), v(Blocks.GREEN_TERRACOTTA), v(Blocks.YELLOW_TERRACOTTA), m("corrugated_rust"), v(Blocks.WHITE_TERRACOTTA)}[k];
            if (edge) { w.fill(x, F + 1, F + H2 - 1, z, col); if (c == 7 || c == 8) w.fill(x, F + 1, F + 3, z, AIR); if (u(seed, x, z, 632) < 0.04) w.fill(x, F + 1, F + H2 - 1, z, ModBlocks.st(ModBlocks.RUSTY_PIPES)); return; }
            if (k == 3 && fm(c, 14) == 1 && s > 3) w.fill(x, F + 3, F + 6, z, m("false_window"));
            double r = u(seed, x, z, 633);
            if (k == 4 && r < 0.35) w.set(x, F, z, v(Blocks.MOSS_BLOCK));
            if (r > 0.94) w.set(x, F + 1, z, r > 0.985 ? v(Blocks.BARREL) : r > 0.96 ? seat("seat_wood", net.minecraft.core.Direction.from2DDataValue(ri(seed, x, z, 634, 4))) : v(Blocks.OAK_PLANKS));
            if (r < 0.002) w.set(x, F + 1, z, m("red_one_box")); else if (r < 0.005) w.chest(x, F + 1, z, S, h(seed, x, z, 635));
            if (c == 7 && fm(s, 9) == 5) w.set(x, F + H2 - 1, z, BULB);
        }
    }

    /** 溺之歌：滿月下的海，浪與沙。 */
    static final class L59 extends Kit2 {
        L59() { super("level_59"); }

        static double shore(int z) { return Math.sin(z / 61.0) * 24 + Math.sin(z / 23.0) * 7; }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = (int) shore(z) - 10; return at(sx, top(seed, sx, z) + 1, z); }

        static int top(long seed, int x, int z) {
            double d = shore(z) - x;                                                   // > 0：陸地
            if (d < 0) return F + 24 - (int) Math.min(50, -d * 0.35 + nn(seed, x, z, 30, 641) * 3) - 1;
            return F + 24 + (int) (Math.min(10, d * 0.12) + nn(seed, x, z, 16, 642) * Math.min(5, d * 0.1));
        }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int t = top(seed, x, z), sea = F + 23;
            w.set(x, 0, z, BEDROCK); w.fill(x, Math.max(1, t - 8), t - 3, z, STONE); w.fill(x, t - 2, t, z, SAND);
            if (t < sea) w.fill(x, t + 1, sea, z, WATER);
            double d = x - shore(z);
            if (u(seed, fd(x, 90), fd(z, 90), 643) < 0.4 && d > 30) {                  // 海中的礁石
                double r = Math.hypot(fm(x, 90) - 45, (fm(z, 90) - 45) * 0.7) + nn(seed, x, z, 6, 644) * 8;
                if (r < 18) w.fill(x, t, (int) (sea + 14 - r), z, v(Blocks.BLACKSTONE));
            }
            if (d < -4 && u(seed, x, z, 645) < 0.004) w.set(x, t + 1, z, v(Blocks.DEAD_BUSH));
            if (d < -2 && u(seed, x, z, 646) < 0.0003) w.chest(x, t + 1, z, S, h(seed, x, z, 647));
        }
    }

    /** 海灣步道：永夜裡的水泥步道，路燈幾乎都壞了；底下是泥土路，再外面是「海」。 */
    static final class L60 extends Kit2 {
        static final int P = 420, UP = F + 24, LOW = F + 12, SEA = F + 9;
        final BlockState conc = ModBlocks.st(ModBlocks.SIDEWALK), wall = ModBlocks.st(ModBlocks.WET_CONCRETE);

        L60() { super("level_60"); }

        static int bend(int z) { return (int) (Math.sin(z / 90.0) * 20 + Math.sin(z / 37.0) * 5); }

        /** 步道後面爬升的黑色山坡。 */
        static int hill(long seed, int x, int z) {
            int a = fm(x, P) - 200 - bend(z), y = UP + (int) (Math.min(30, (a - 24) * 0.7) * (0.5 + nn(seed, x, z, 30, 658)));
            return a > 160 ? Math.min(y, UP + Math.max(-20, 205 - a)) : y;
        }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 200 + bend(z) + 12, UP + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 200 - bend(z);
            w.set(x, 0, z, BEDROCK);
            if (a < -14) {                                                             // 海（有的段落退潮，露出黑色的沙）
                boolean ebb = nn(seed, 0, z, 260, 651) > 0.62;
                int bed = SEA - 1 - (int) Math.min(ebb ? 1 : 28, (-14 - a) * 0.5);
                w.fill(x, Math.max(1, bed - 4), bed, z, m("black_sand")); if (!(ebb && a > -60)) w.fill(x, bed + 1, SEA, z, WATER);
                return;
            }
            if (a < 0) {                                                               // 下層：泥土路與施工留下的東西
                w.fill(x, LOW - 5, LOW, z, a > -9 && a < -4 ? v(Blocks.DIRT_PATH) : v(Blocks.COARSE_DIRT)); w.fill(x, LOW - 1, LOW - 1, z, DIRT);
                double q = u(seed, fd(x, 3), fd(z, 3), 652);
                if (a < -9 && q < 0.05) w.fill(x, LOW + 1, LOW + 1 + ri(seed, x, z, 653, 3), z, v(q < 0.025 ? Blocks.ANDESITE : Blocks.IRON_BLOCK));
                if (a == -3 && u(seed, x, z, 654) < 0.004) w.chest(x, LOW + 1, z, WEST, h(seed, x, z, 655));
                if (a == -6 && fm(z, 70) == 35) w.set(x, LOW + 1, z, m("traffic_cone"));
                if (a >= -1) w.fill(x, LOW, UP, z, wall);
                return;
            }
            if (a <= 24) {
                w.fill(x, LOW, UP, z, wall); w.set(x, UP, z, fm(z, 6) == 0 || fm(a, 6) == 0 ? v(Blocks.SMOOTH_STONE) : conc);
                if (a == 0) { w.set(x, UP + 1, z, v(Blocks.QUARTZ_PILLAR)); w.set(x, UP + 1, z, v(Blocks.WHITE_CONCRETE)); if (fm(z, 3) != 0) w.set(x, UP + 1, z, IRON); w.set(x, UP + 2, z, half(Blocks.SMOOTH_QUARTZ_SLAB, false)); }        // 白色的柵欄
                int s = fd(z, 26); boolean lit = u(seed, s, fd(x, P), 656) < 0.2;
                if (fm(z, 26) == 13 && (a == 3 || a == 21)) { w.fill(x, UP + 1, UP + 8, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, UP + 9, z, lit && a == 3 ? (u(seed, s, 1, 657) < 0.3 ? v(Blocks.VERDANT_FROGLIGHT) : v(Blocks.PEARLESCENT_FROGLIGHT)) : v(Blocks.GRAY_STAINED_GLASS)); }
                if (fm(z, 26) == 13 && a == 4 && lit) w.set(x, UP + 5, z, glow(12));
                if (a == 19 && fm(z, 26) >= 18 && fm(z, 26) <= 21) w.set(x, UP + 1, z, seat("seat_wood", WEST));
                if (a >= 1 && a <= 2 && fm(z, 104) < 14) {                              // 往下的樓梯
                    int y = UP - fm(z, 104); if (y >= LOW) { w.fill(x, y + 1, UP, z, AIR); w.set(x, y, z, conc); }
                }
                if (a == 0 && fm(z, 104) >= 11 && fm(z, 104) <= 13) w.fill(x, LOW + 1, LOW + 4, z, AIR);
                if (a == -1 && fm(z, 104) >= 11 && fm(z, 104) <= 13) w.fill(x, LOW + 1, LOW + 4, z, AIR);
                return;
            }
            int hill = hill(seed, x, z);
            w.fill(x, Math.max(1, hill - 5), hill, z, GRASS); w.fill(x, Math.max(1, hill - 5), hill - 1, z, DIRT);
            if (a == 25) w.fill(x, UP, UP + 2, z, wall);
            Outdoor2.tree(w, x, z, hill, 10, 10, a > 34 && a < 150 ? 0.4 : 0, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 659, (p, q) -> hill(seed, p, q));
        }
    }

    private Fifties() {}
}
