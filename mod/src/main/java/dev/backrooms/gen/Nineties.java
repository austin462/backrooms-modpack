package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Level 91–100：照 wikidot 的描述與圖片重做。 */
public final class Nineties {
    /** 只是一段回憶：陽光下的小島，懸崖上一棟小屋。 */
    static final class L91 extends Kit2 {
        static final int P = 1024;
        final House cottage = new House(26, 20, 2, 5, v(Blocks.WHITE_CONCRETE), OAK, v(Blocks.STONE_BRICKS), GLASS, LANTERN, "living", "kitchen", "bath", "bed", "bed", "office");

        L91() { super("level_91"); }

        static int ground(long seed, int x, int z) {
            double dx = fm(x, P) - 512, dz = fm(z, P) - 512, d = Math.hypot(dx, dz) + (nn(seed, x, z, 40, 1301) - 0.5) * 34;
            if (Math.abs(dx) < 19 && dz > -34 && dz < -4) return F + 52;
            double cliff = dz < 0 ? 1 : Math.max(0, 1 - dz / 80);                        // 北邊是懸崖，往南緩緩下到沙灘
            double t = Math.max(-1, Math.min(1, (90 - d) / (dz < 0 ? 10 : 50)));
            return t <= 0 ? F + 28 + (int) (t * 40) : F + 28 + (int) (t * (2 + cliff * 23) + nn(seed, x, z, 14, 1302) * 2);
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 512, sz = fd(z, P) * P + 540; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), sea = F + 28, dx = fm(x, P) - 512, dz = fm(z, P) - 512;
            boolean beach = g <= sea + 2;
            w.set(x, 0, z, BEDROCK); w.fill(x, Math.max(1, g - 26), g - 1, z, beach ? SAND : STONE); w.fill(x, g - 2, g, z, beach ? SAND : DIRT); if (!beach) w.set(x, g, z, GRASS);
            if (g < sea) { w.fill(x, g + 1, sea, z, WATER); return; }
            if (house(w, x, z, dx + 13, dz + 28, F + 52, cottage, null, seed)) return;
            if (dx <= -13 && dx >= -18 || dx >= 13 && dx <= 18) if (dz > -34 && dz < -4) return;
            if (Math.abs(dx - Math.sin(dz / 9.0) * 2 * Math.min(1, (dz + 8) / 10.0)) <= 1.5 && dz >= -8 && dz < 70) { w.set(x, g, z, u(seed, x, z, 1303) < 0.6 ? v(Blocks.GRAVEL) : v(Blocks.ANDESITE)); return; }     // 鵝卵石小路
            if (!beach && u(seed, x, z, 1304) < 0.14) w.set(x, g + 1, z, v(new Block[]{Blocks.SHORT_GRASS, Blocks.SHORT_GRASS, Blocks.PINK_TULIP, Blocks.CORNFLOWER}[ri(seed, x, z, 1305, 4)]));
        }
    }

    /** 輻射避難所：扭曲的隧道把一座座冷戰掩體接在一起；水管、鋼筋、巨大的防爆門。 */
    static final class L92 extends Kit2 {
        static final int P = 112;
        final BlockState conc = ModBlocks.st(ModBlocks.WET_CONCRETE), warm = ModBlocks.st(ModBlocks.WAREHOUSE_CONCRETE), rebar = m("corrugated_rust"), pipe = ModBlocks.st(ModBlocks.RUSTY_PIPES), blast = m("blast_door");

        L92() { super("level_92"); }

        static boolean hot(long seed, int cx, int cz) { return u(seed, cx, cz, 1311) < 0.22; }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 56, F + 1, fd(z, P) * P + 60); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, P), cz = fd(z, P), dx = fm(x, P) - 56, dz = fm(z, P) - 56, ax = Math.abs(dx), az = Math.abs(dz);
            boolean hot = hot(seed, cx, cz);                                  // 輻射區：塌了、沒有燈
            w.fill(x, F - 1, F, z, conc);
            if (ax <= 24 && az <= 24) { bunker(w, x, z, dx, dz, ax, az, cx, cz, hot, seed); return; }
            double lane = Math.min(1, (Math.max(ax, az) - 24) / 8.0) * Math.min(1, (56 - Math.max(ax, az)) / 8.0);
            double tx = dz - Math.sin(x / 7.0) * 5 * lane, tz = dx - Math.sin(z / 7.0) * 5 * lane; double t = ax > az ? tx : tz;
            int s = ax > az ? x : z;
            if (Math.abs(t) > 5.5) { w.fill(x, F + 1, F + 14, z, conc); return; }
            int H = 9;
            w.fill(x, F + H + 1, F + 14, z, conc); w.set(x, F + H, z, fm(s, 6) == 0 ? rebar : warm);
            if (Math.abs(t) > 4.2) {
                w.fill(x, F + 1, F + H, z, fm(s, 6) == 0 ? rebar : warm);
                double q = u(seed, x, z, 1312);
                if (fm(s, 23) == 11) { if (q < 0.12) w.fill(x, F + 2, F + 4, z, ModBlocks.st(ModBlocks.VOID_WHITE)); else if (q < 0.4) { BlockState d = door("metal"); if (d != null) putDoor(w, x, F + 1, z, d); } }
                return;
            }
            if (t < -3.2) { w.set(x, F + 3, z, pipe); w.set(x, F + 5, z, pipe); w.set(x, F + 8, z, pipe); } if (t > 3.2) w.set(x, F + 8, z, pipe);        // 很多很多細水管
            if (Math.abs(t) < 0.6 && fm(s, 11) == 5 && !hot) w.set(x, F + H - 1, z, u(seed, x, z, 1313) < 0.6 ? BULB : DEAD);
            if (u(seed, x, z, 1314) < 0.015) w.set(x, F, z, WATER);
        }

        void bunker(Writer w, int x, int z, int dx, int dz, int ax, int az, int cx, int cz, boolean hot, long seed) {
            int H = 16, r = Math.max(ax, az), t = Math.min(ax, az), k = ri(seed, cx, cz, 1315, 4);
            w.fill(x, F + H, F + H + 1, z, conc); w.set(x, F, z, fm(x, 6) == 0 || fm(z, 6) == 0 ? ModBlocks.st(ModBlocks.CONCRETE_FLOOR) : conc);
            if (r >= 22) {                                                              // 巨大的防爆門，推開了一半
                w.fill(x, F + 1, F + H - 1, z, conc); if (t <= 5) { w.fill(x, F + 1, F + 9, z, AIR); if (t == 5) w.fill(x, F + 1, F + 10, z, v(Blocks.YELLOW_CONCRETE)); }
                return;
            }
            if (r == 21 && t >= 5 && t <= 12 && (ax > az ? dz > 0 : dx > 0)) { w.fill(x, F + 1, F + 9, z, blast); return; }
            if (hot && nn(seed, x, z, 7, 1316) > 0.58) { w.fill(x, F + 1, F + 1 + ri(seed, x, z, 1317, 4), z, v(u(seed, x, z, 1318) < 0.5 ? Blocks.COBBLESTONE : Blocks.GRAVEL)); return; }
            if (!hot && fm(dx, 10) == 0 && fm(dz, 10) == 0) { w.set(x, F + H - 1, z, u(seed, x, z, 1319) < 0.65 ? LAMP : DEAD); w.set(x, F + 5, z, glow(8)); }
            if (fm(dx, 9) == 4 && r < 22) w.set(x, F + H - 2, z, pipe);
            if (t <= 3) return;
            switch (k) {
                case 0 -> { if (fm(az, 6) == 1 && ax > 4 && ax < 18 && fm(ax, 7) != 0) w.fill(x, F + 1, F + 4, z, fm(ax, 7) == 3 ? v(Blocks.IRON_BLOCK) : m("station_console")); }                                                                              // 老電腦
                case 1 -> { if (fm(az, 6) <= 1 && fm(az, 6) >= 0 && fm(ax, 4) == 1 && ax < 19 && az < 20) { w.set(x, F + 1, z, bed(Blocks.GREEN_BED, dz > 0 ? S : N, fm(az, 6) == 1)); w.set(x, F + 3, z, bed(Blocks.GREEN_BED, dz > 0 ? S : N, fm(az, 6) == 1)); } }        // 行軍床
                case 2 -> { if (fm(ax, 5) >= 3 && fm(az, 5) >= 3) w.fill(x, F + 1, F + 1 + ri(seed, fd(x, 5), fd(z, 5), 1320, 5), z, v(u(seed, fd(x, 5), fd(z, 5), 1321) < 0.5 ? Blocks.BARREL : Blocks.CYAN_TERRACOTTA)); if (dx == 18 && dz == 18) w.chest(x, F + 1, z, N, h(seed, x, z, 1322)); }
                default -> { if (ax == 10 && az > 6 && az < 16) { w.set(x, F + 1, z, m("table_white")); if (fm(az, 4) == 0) w.set(x, F + 2, z, v(Blocks.NOTE_BLOCK)); } if (ax == 12 && az > 6 && az < 16 && fm(az, 2) == 0) w.set(x, F + 1, z, seat("seat_black", dx > 0 ? WEST : EAST)); }
            }
        }
    }

    /** 頂峰：沒有山腳的雪山。空氣稀薄，隨時可能雪崩。 */
    static final class L93 extends Kit2 {
        static final int P = 1400;
        final BlockState ice = v(Blocks.PACKED_ICE), rock = v(Blocks.STONE);

        L93() { super("level_93"); }

        static int ground(long seed, int x, int z) {
            double d = Math.hypot(fm(x, P) - P / 2.0, fm(z, P) - P / 2.0), base = 232 - Math.pow(d, 0.86) * 0.62;
            double ridge = Math.abs(nn(seed, x, z, 70, 1331) - 0.5) * 2, y = base - ridge * Math.min(60, d * 0.4) + nn(seed, x, z, 13, 1332) * 5;
            double shelf = Math.floor(y / 14) * 14; if (nn(seed, x, z, 60, 1333) > 0.58) y = shelf + Math.min(4, (y - shelf) * 0.5);      // 平坦的台地
            return (int) Math.max(6, y);
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + P / 2 + 90, sz = fd(z, P) * P + P / 2 + 60; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), gx = ground(seed, x + 1, z), gz = ground(seed, x, z + 1), slope = Math.max(Math.abs(gx - g), Math.abs(gz - g));
            w.set(x, 0, z, BEDROCK); w.fill(x, Math.max(1, g - 24), g, z, rock);
            if (slope <= 2) { w.fill(x, g - 2, g, z, SNOW); } else if (nn(seed, x, z, 20, 1334) > 0.6) w.fill(x, g - 3, g, z, ice);
            if (nn(seed, x, z, 46, 1335) > 0.74 && slope <= 2) { w.set(x, g, z, v(Blocks.BLUE_ICE)); if (nn(seed, x, z, 9, 1336) > 0.7) w.fill(x, g - 14, g, z, AIR); return; }                                                    // 冰川裂隙
            if (slope > 1) return;
            boolean flat = nn(seed, x, z, 60, 1333) > 0.58;
            if (flat && Outdoor2.tree(w, x, z, g, 13, 9, 0.3, Blocks.SPRUCE_LOG, SNOW, seed, 1337, (p, q) -> ground(seed, p, q))) return;
            int tx = fm(x, 90) - 45, tz = fm(z, 90) - 45, o = Math.abs(tx);              // 搜尋隊留下的帳篷
            if (u(seed, fd(x, 90), fd(z, 90), 1338) < 0.3 && o <= 3 && tz >= 0 && tz <= 6) { int y = ground(seed, x - tx, z - tz); if (Math.abs(y - g) <= 1) { w.fill(x, y + 1, y + 8, z, AIR); w.set(x, y, z, SNOW); w.set(x, y + 4 - o, z, v(Blocks.ORANGE_WOOL)); if (tz == 0) w.fill(x, y + 1, y + 4 - o, z, v(Blocks.ORANGE_WOOL)); if (tx == 1 && tz == 1) w.chest(x, y + 1, z, S, h(seed, x, z, 1339)); if (tx == -1 && tz == 4) w.set(x, y + 1, z, LANTERN); } return; }
            double q = u(seed, x, z, 1340);
            if (q < 0.0008) { w.fill(x, g + 1, g + 2, z, ice); w.set(x, g + 3, z, v(Blocks.ZOMBIE_HEAD)); } else if (q < 0.3) w.set(x, g + 1, z, v(Blocks.SNOW));                                                                   // 凍僵的實體
        }
    }

    /** 動畫：黏土定格動畫的小鎮，歪歪斜斜的奶油色房子；城堡浮在透明山上，「王」坐在裡面。 */
    static final class L94 extends Kit2 {
        static final int P = 640;
        final BlockState ga = m("clay_grass"), gb = m("clay_grass_dark"), cream = m("clay_cream"), roof = m("clay_roof"), white = v(Blocks.WHITE_CONCRETE), road = v(Blocks.LIGHT_GRAY_CONCRETE_POWDER);
        final House home = new House(18, 16, 2, 5, cream, OAK, roof, v(Blocks.BLACK_STAINED_GLASS), LANTERN, "living", "kitchen", "store", "bed", "bed", "bath");

        L94() { super("level_94"); }

        static double lane(int z) { return 320 + Math.sin(z / 44.0) * 26 + Math.sin(z / 17.0) * 5; }
        static int ground(long seed, int x, int z) {
            double d = Math.abs(fm(x, P) - lane(z)), t = Math.min(1, Math.max(0, (d - 34) / 50));
            return F + 10 + (int) (nn(seed, x, z, 58, 1351) * 34 * t);
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + (int) lane(z); return at(sx, ground(seed, sx, z) + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P); double off = a - lane(z), d = Math.abs(off);
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 6, g - 1, z, DIRT); w.set(x, g, z, fm(g, 2) == 0 ? ga : gb);     // 一圈一圈條紋的山丘
            castle(w, x, z, a - 90, fm(z, P) - 320, seed);
            if (d <= 5) { w.set(x, g, z, Math.abs(d) < 0.6 && fm(z, 8) < 4 ? white : road); int s = fd(z, 60); if (fm(z, 60) >= 20 && fm(z, 60) <= 25 && u(seed, s, fd(x, P), 1352) < 0.6) car(w, x, g + 1, z, (int) Math.round(off) - 2, fm(z, 60) - 20, v(new Block[]{Blocks.RED_CONCRETE, Blocks.WHITE_CONCRETE, Blocks.CYAN_CONCRETE}[ri(seed, s, 3, 1353, 3)]), true, false, seed); return; }
            if (d <= 7) { w.set(x, g, z, cream); return; }
            int sideIdx = off > 0 ? 1 : 0, s = fd(z, 32), t = fm(z, 32), lx = (int) Math.round(off > 0 ? off : -off) - 12, base = F + 10, k = ri(seed, s * 2L + sideIdx, fd(x, P), 1354, 7);
            // 房子以每段中央的路心對齊，整棟才不會被彎路切歪
            double c = lane(fd(z, 32) * 32 + 16); int hx = off > 0 ? (int) Math.round(a - c) - 14 : (int) Math.round(c - a) - 14, hz = t - 8;
            if (hx >= -4 && hx < 22 && d < 36) {
                w.fill(x, g - 6, base - 1, z, DIRT); w.set(x, base, z, fm(x + z, 9) < 5 ? ga : gb); if (g > base) w.fill(x, base + 1, g, z, AIR);
                if (k <= 4) {
                    int tilt = u(seed, s, sideIdx, 1355) < 0.5 ? 1 : 0;                   // 歪的
                    BlockState dr = u(seed, s, sideIdx, 1356) < 0.3 ? door("wooden") : null;
                    boolean in = house(w, x, z, hz + 1, 15 - hx, base, home, dr, seed);
                    if (in && tilt == 1 && hz == 4 && hx > 9 && hx < 13) w.fill(x, base + 14, base + 24, z, roof);                                                                                    // 歪煙囪
                    if (hx == -3 && fm(z, 2) == 0 && Math.abs(hz - 8) > 1 || hx == -3 && Math.abs(hz - 8) > 1) w.set(x, base + 1, z, v(Blocks.DIORITE_WALL));                                          // 白色尖木樁籬笆
                } else if (k == 5) { double r = Math.hypot(hx - 9, hz - 8); if (r < 6) { w.set(x, base, z, r > 4.8 ? QUARTZ : WATER); if (r > 4.8) w.set(x, base + 1, z, QUARTZ); if (r < 0.8) w.fill(x, base, base + 5, z, QUARTZ); } }     // 杏仁水噴泉
                else if (k == 6) { double r = Math.hypot(hx - 9, hz - 8); if (r < 5.5) { w.fill(x, base + 14, base + 22, z, r > 4.3 ? v(Blocks.LIGHT_BLUE_TERRACOTTA) : AIR); if (r < 4.3) w.set(x, base + 14, z, white); w.set(x, base + 23 + (int) (5.5 - r) / 2, z, roof); } if (Math.abs(hx - 9) == 4 && Math.abs(hz - 8) == 3) w.fill(x, base + 1, base + 14, z, white); }     // 水塔
                return;
            }
            if (d < 9 && fm(z, 64) == 3) { w.fill(x, g + 1, g + 3, z, IRON); w.set(x, g + 4, z, v(Blocks.RED_CONCRETE)); if (u(seed, x, z, 1357) < 0.5) w.set(x, g + 4, z, v(Blocks.JUKEBOX)); return; }                                 // STOP 牌、喇叭
            if (d > 40 && Outdoor2.tree(w, x, z, g, 17, 7, 0.4, Blocks.STRIPPED_OAK_LOG, gb, seed, 1358, (p, q) -> ground(seed, p, q))) return;
        }

        /** 透明山與浮在上面的城堡。 */
        void castle(Writer w, int x, int z, int dx, int dz, long seed) {
            double r = Math.hypot(dx, dz); int y = 150; if (r > 62) return;
            int mt = (int) (y - 4 - Math.max(0, r - 40) * 5.2);
            int g = ground(seed, x, z);
            if (r > 40 && mt > g) w.set(x, mt, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS)); if (r > 40 && mt > g) w.fill(x, Math.max(g + 1, mt - 5), mt, z, v(Blocks.LIGHT_BLUE_STAINED_GLASS));
            if (r > 42) return;
            w.fill(x, y - 3, y, z, r > 34 ? v(Blocks.GLASS) : white);
            // 山路：從小鎮這側螺旋爬上去太陡，改成一根玻璃梯
            if (dx == 41 && dz == 0) { w.fill(x, g + 1, y, z, ladder(EAST)); } if (dx == 40 && dz == 0) w.fill(x, g + 1, y, z, v(Blocks.GLASS));
            int ax = Math.abs(dx), az = Math.abs(dz), m = Math.max(ax, az);
            if (m > 26) return;
            if (ax >= 20 && az >= 20) { double t = Math.hypot(ax - 23, az - 23); if (t <= 3.6) { w.fill(x, y + 1, y + 28, z, t > 2.4 ? white : AIR); for (int i = 0; i < 9; i++) if (t <= 3.6 * (1 - i / 9.0)) w.set(x, y + 29 + i, z, v(Blocks.RED_CONCRETE)); } return; }
            if (m > 22) return;
            w.set(x, y, z, fm(x + z, 2) == 0 ? white : v(Blocks.YELLOW_CONCRETE)); w.fill(x, y + 18, y + 18 + (22 - ax) / 3, z, v(Blocks.RED_CONCRETE));
            boolean e = m == 22, in = (ax == 8 || dz == 0 && ax > 8);
            if (e || in) { w.fill(x, y + 1, y + 18, z, white); int t = ax == 22 || ax == 8 ? az : ax; if (e && ax == 22 && az <= 1) w.fill(x, y + 1, y + 5, z, AIR); if (ax == 8 && (az == 11 || az == 3)) w.fill(x, y + 1, y + 4, z, AIR); if (e && fm(t, 8) == 4) w.fill(x, y + 6, y + 11, z, v(Blocks.YELLOW_STAINED_GLASS)); return; }
            if (fm(dx, 10) == 4 && fm(dz, 10) == 4) w.set(x, y + 8, z, glow(14));
            if (ax < 8) { if (ax <= 1) w.set(x, y, z, v(Blocks.RED_WOOL)); if (dz <= -18 && ax <= 3) w.set(x, y + 1, z, v(Blocks.RED_WOOL)); if (dx == 0 && dz == -20) w.fill(x, y + 2, y + 5, z, m("clay_throne")); if (dx == 0 && dz == -19) w.set(x, y + 2, z, seat("seat_red", S)); }   // 王座廳
            else if (dx > 0 && dz > 0) { w.set(x, y + 1, z, v(new Block[]{Blocks.RED_WOOL, Blocks.BLUE_WOOL, Blocks.YELLOW_WOOL, Blocks.LIME_WOOL, Blocks.PINK_WOOL}[ri(seed, x, z, 1359, 5)])); if (ax < 11 || az < 3) w.set(x, y + 1, z, AIR); }                                          // 球池
            else if (dx > 0) { if (fm(dz, 6) == 3 && ax < 20 && ax > 10) w.set(x, y + 1 + (ax - 10) / 2, z, v(Blocks.CYAN_CONCRETE)); }
            else if (fm(dx, 5) == 2 && fm(dz, 5) == 2) { w.set(x, y + 1, z, v(Blocks.OAK_FENCE)); w.set(x, y + 2, z, BLACK); }                                                                                                                                                                   // 攝影棚
        }
    }

    /** 敬仰的聖愛：機械之神不停增建的鋼鐵教堂，輪中有輪，油從樑上滴下來。 */
    static final class L95 extends Kit2 {
        static final int P = 384;
        final BlockState steel = m("oily_steel"), gear = m("gear_plate"), iron = v(Blocks.IRON_BLOCK), grate = ModBlocks.st(ModBlocks.METAL_GRATING), rust = m("corrugated_rust");

        L95() { super("level_95"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 192, F + 1, fd(z, P) * P + 192 + 100); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int dx = fm(x, P) - 192, dz = fm(z, P) - 192; double r = Math.hypot(dx, dz);
            w.fill(x, F - 2, F - 1, z, steel); w.set(x, F, z, fm(x, 7) == 0 || fm(z, 7) == 0 ? iron : grate);
            if (r < 76) { nave(w, x, z, dx, dz, r, seed); return; }
            // 分岔又重合的走廊：24 格一組的尖拱
            int C = 32, a = fm(x, C), b = fm(z, C), H = 24 + ri(seed, fd(x, C * 2), fd(z, C * 2), 1361, 4) * 10;
            boolean wl = wall(x, z, C, 4, 13, 0.8, seed, 1362); int ax = Math.abs(a - 17), az = Math.abs(b - 17);
            if (a < 4 || b < 4) {
                int t = a < 4 ? b : a, o = Math.abs(t - 16);
                if (wl) { w.fill(x, F + 1, F + 60, z, steel); if (a < 4 && b < 4) w.fill(x, F + 1, F + 60, z, fm(a + b, 3) == 0 ? iron : steel); else wheel(w, x, z, t - 17, 12, 7, a == 0 || a == 3 || b == 0 || b == 3); return; }
                int arch = Math.max(4, 20 - o * 2); w.fill(x, F + arch, F + 60, z, steel); return;
            }
            int vault = H - (int) (Math.pow(Math.min(ax, az) / 14.0, 2) * 9);
            w.fill(x, F + vault, F + vault + 1, z, a == b || a + b == 34 ? iron : steel); w.set(x, F + 60, z, steel);
            if (a == 17 && b == 17) { w.fill(x, F + 12, F + vault - 1, z, v(Blocks.CHAIN)); w.set(x, F + 11, z, u(seed, x, z, 1363) < 0.8 ? v(Blocks.SHROOMLIGHT) : gear); w.set(x, F + 4, z, glow(12)); }
            if (ax == 9 && az == 9) w.set(x, F + 9, z, glow(10));
            if (nn(seed, x, z, 6, 1364) > 0.78) w.set(x, F, z, m("black_ooze"));                                    // 滴下來的油
            if (u(seed, x, z, 1365) < 0.0008) w.chest(x, F + 1, z, S, h(seed, x, z, 1366));
            if (u(seed, fd(x, C), fd(z, C), 1367) < 0.3 && Math.abs(ax - 9) <= 1 && Math.abs(az - 9) <= 1) w.fill(x, F + 1, F + vault - 1, z, fm(x + z, 2) == 0 ? gear : iron);
        }

        /** 牆上的齒輪：圓盤＋輪齒。 */
        void wheel(Writer w, int x, int z, int t, int cy, int r, boolean face) {
            if (!face) return;
            for (int y = 1; y < 28; y++) { double d = Math.hypot(t, y - cy), an = Math.atan2(y - cy, t); if (d <= r || d <= r + 2 && Math.sin(an * 10) > 0) w.set(x, F + y, z, d < 2 ? rust : Math.abs(d - r * 0.6) < 1.1 ? iron : gear); }
        }

        void nave(Writer w, int x, int z, int dx, int dz, double r, long seed) {
            int top = 40 + (int) (Math.sqrt(76 * 76 - r * r) * 1.35);
            w.fill(x, F + top, F + top + 2, z, fm((int) (Math.atan2(dz, dx) * 30), 6) == 0 ? iron : steel);
            boolean gate = Math.abs(dx) <= 7 || Math.abs(dz) <= 7;
            if (r > 72) { w.fill(x, F + 1, F + top, z, steel); if (gate) w.fill(x, F + 1, F + 18 - Math.min(Math.abs(dx), Math.abs(dz)), z, AIR); return; }
            // 輪中有輪：水平懸著的大齒輪一層套一層
            for (int k = 0; k < 4; k++) { double R = 62 - k * 13; double an = Math.atan2(dz, dx); if (Math.abs(r - R) < 2.4 || r > R && r < R + 5 && Math.sin(an * (22 - k * 4)) > 0) w.set(x, F + 34 + k * 14, z, k % 2 == 0 ? gear : iron); if (r < R && r > 4 && Math.abs(Math.sin(an * 3 + k)) < 0.05) w.set(x, F + 34 + k * 14, z, iron); }
            for (int k = 0; k < 5; k++) if (Math.abs(r - (8 + k * 6)) < 0.8) w.set(x, F + 30 - k, z, v(Blocks.SEA_LANTERN));      // 圖裡那一圈圈往中心收攏的白光
            if (r < 2.5) w.fill(x, F + 30, F + top, z, iron);
            double pr = Math.abs(r - 50); if (pr < 2.2 && Math.sin(Math.atan2(dz, dx) * 12) > 0.86 && !gate) { w.fill(x, F + 1, F + top, z, fm(dx + dz, 4) == 0 ? gear : steel); return; }
            if (r < 20) { int s = (int) Math.min(9, (20 - r) * 0.7); w.fill(x, F, F + s, z, s == 9 ? iron : steel); if (dx == 0 && dz == 0) { w.fill(x, F + 10, F + 15, z, m("sapphire_throne")); } if (Math.abs(dx) <= 1 && dz == -1) w.fill(x, F + 10, F + 18 - Math.abs(dx) * 2, z, m("sapphire_throne")); }
            if (fm(dx, 14) == 7 && fm(dz, 14) == 7) w.set(x, F + 14, z, glow(14));
            if (r > 22 && r < 46 && fm(dz, 5) == 0 && dz > 0 && Math.abs(dx) > 5 && fm(dx, 3) != 0) w.set(x, F + 1, z, half(Blocks.POLISHED_BLACKSTONE_SLAB, false));   // 長椅
        }
    }

    /** 慰藉：戰火後安靜的黎巴嫩老街，三連拱窗的石屋，地上散落著照片。 */
    static final class L96 extends Kit2 {
        static final int P = 88;
        final BlockState stone = m("golden_stone"), gold = v(Blocks.SMOOTH_SANDSTONE), red = v(Blocks.RED_TERRACOTTA), road = ModBlocks.st(ModBlocks.ASPHALT);

        L96() { super("level_96"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 5, F + 1, fd(z, P) * P + 50); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, P), cz = fd(z, P), a = fm(x, P), b = fm(z, P);
            w.set(x, 0, z, BEDROCK); w.fill(x, F - 4, F - 1, z, DIRT);
            if (a < 12 || b < 12) { boolean r = a > 1 && a < 10 || b > 1 && b < 10; w.set(x, F, z, r ? (nn(seed, x, z, 8, 1371) > 0.72 ? v(Blocks.GRAVEL) : road) : gold); if (a >= 6 && a <= 8 && b >= 30 && b <= 35 && u(seed, cx, cz, 1372) < 0.4) car(w, x, F + 1, z, a - 6, b - 30, v(Blocks.LIGHT_GRAY_CONCRETE), false, true, seed); return; }
            w.set(x, F, z, GRASS);
            int p = a - 26, q = b - 24, W = 44, D = 40, FH = 9;
            boolean yard = p < 0 || q < 0 || p >= W || q >= D;
            if (yard) {
                if (a == 12 || b == 12 || a == P - 1 || b == P - 1) { if (Math.abs((a == 12 ? b : a) - 48) > 3) { w.fill(x, F + 1, F + 2, z, stone); w.set(x, F + 3, z, IRON); } return; }
                if (Math.abs(p - W / 2) <= 2 && q > 0 || Math.abs(b - 48) <= 2 && a < 26) { w.set(x, F, z, gold); return; }
                double o = u(seed, x, z, 1373); if (o < 0.5) w.set(x, F + 1, z, v(o < 0.35 ? Blocks.SHORT_GRASS : Blocks.FERN)); Outdoor2.tree(w, x, z, F, 12, 6, 0.4, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 1374, (i, j) -> F);
                return;
            }
            boolean e = p == 0 || q == 0 || p == W - 1 || q == D - 1, ruin = u(seed, cx, cz, 1375) < 0.4;
            int bite = ruin ? (int) (Math.max(0, nn(seed, x, z, 14, 1376) - 0.45) * 34) : 0;
            for (int k = 0; k < 2; k++) {
                int y = F + k * (FH + 1); if (k == 1 && bite > 6) break;
                w.set(x, y, z, u(seed, x + k, z, 1377) < 0.03 ? m("photo_floor") : fm(x, 2) == fm(z, 2) ? v(Blocks.WHITE_TERRACOTTA) : v(Blocks.BROWN_TERRACOTTA));
                if (e) {
                    int t = p == 0 || p == W - 1 ? q : p, n = p == 0 || p == W - 1 ? D : W, c = Math.abs(t - n / 2);
                    int hTop = y + FH - (k == 1 ? bite : 0); w.fill(x, y + 1, hTop, z, fm(y + t, 7) == 0 ? gold : stone);
                    boolean triple = c <= 7; int cc = c <= 1 ? c : c - 5;                  // 三連拱窗
                    if (triple && c != 2 && c != 3) { int half = c <= 1 ? c : Math.abs(c - 5); if (half <= 1) w.fill(x, y + (k == 0 && c <= 1 ? 1 : 3), y + 7 - half, z, k == 0 && c <= 1 ? AIR : v(Blocks.GLASS_PANE)); }
                    else if (fm(c - 10, 6) == 0 && c >= 10 && c < n / 2 - 2) w.fill(x, y + 3, y + 5, z, v(Blocks.GLASS_PANE)); else if ((fm(c - 10, 6) == 1 || fm(c - 10, 6) == 5) && c >= 9 && c < n / 2 - 2) w.fill(x, y + 3, y + 5, z, red);          // 紅色的百葉窗
                    if (k == 1 && c <= 9 && p != 0) w.set(x, y, z, gold);
                    continue;
                }
                boolean iw = p == W / 3 || p == W * 2 / 3 || q == D / 2; if (iw) { int t = q == D / 2 ? p : q, o = Math.abs(fm(t, 20) - 10); if (o > 2) w.fill(x, y + 1, y + FH, z, m("cream_wall")); else w.fill(x, y + 8 - o, y + FH, z, m("cream_wall")); continue; }
                if (fm(p, 14) == 7 && fm(q, 20) == 10) { w.set(x, y + FH, z, k == 0 && !ruin ? BULB : DEAD); }
                if (p > W / 3 && p < W * 2 / 3 && q > D / 2) { if (p == 20 && q == 34) w.set(x, y + 1, z, seat("seat_red", N)); if (p == 24 && q == 34) w.set(x, y + 1, z, seat("seat_red", N)); if (p == 22 && q == 32) w.set(x, y + 1, z, m("table_wood")); }
                if (k == 0 && p >= 2 && p <= 3 && q >= 3 && q <= 12) { w.fill(x, y + 1, y + FH + 1, z, AIR); w.fill(x, y + 1, y + q - 2, z, stone); }
                if (k == 1 && p >= 2 && p <= 3 && q >= 3 && q <= 12) { w.set(x, y, z, q == 12 ? stone : AIR); if (q < 12) w.set(x, F + q - 2, z, stone); }
                if (u(seed, x + 5L * k, z, 1378) < 0.004) w.set(x, y + 1, z, v(Blocks.DECORATED_POT)); if (u(seed, x + 5L * k, z, 1379) < 0.0006) w.chest(x, y + 1, z, S, h(seed, x, z, 1380));
            }
            if (bite == 0) { w.set(x, F + 2 * (FH + 1), z, stone); if (e) w.set(x, F + 2 * (FH + 1) + 1, z, stone); else { int rr = Math.min(Math.min(p, W - 1 - p), Math.min(q, D - 1 - q)); w.set(x, F + 2 * (FH + 1) + rr / 2, z, red); } } else if (bite <= 6) w.set(x, F + 2 * (FH + 1), z, bite < 3 ? stone : AIR);
        }
    }

    /** 燈塔：永夜的小島、冰封的十八世紀沉船，還有那道會摧毀一切的光。 */
    public static final class L97 extends Kit2 {
        public static final int P = 768, SEA = F + 14, LIGHT = SEA + 100;
        final BlockState tower = v(Blocks.WHITE_CONCRETE), ship = v(Blocks.DARK_OAK_PLANKS), ice = v(Blocks.PACKED_ICE);

        L97() { super("level_97"); }

        static double isle(long seed, int x, int z) { return Math.hypot(fm(x, P) - 384.0, (fm(z, P) - 384.0) * 1.2) + (nn(seed, x, z, 44, 1391) - 0.5) * 60; }
        static int ground(long seed, int x, int z) {
            double d = 120 - isle(seed, x, z);
            if (Math.hypot(fm(x, P) - 384, fm(z, P) - 384) < 22) return SEA + 24;
            return d < 0 ? SEA - (int) Math.min(34, -d * 0.6) - 1 : SEA + (int) (Math.min(24, d * 0.32) + nn(seed, x, z, 9, 1392) * Math.min(4, d * 0.1));
        }

        /** 光束掃到哪裡：回傳角度（弧度），12 秒轉一圈。 */
        public static double beam(long time) { return (time % 240) / 240.0 * Math.PI * 2; }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 384, SEA + 3, fd(z, P) * P + 384 + 150); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), dx = fm(x, P) - 384, dz = fm(z, P) - 384; double r = Math.hypot(dx, dz);
            w.set(x, 0, z, BEDROCK); w.fill(x, Math.max(1, g - 8), g, z, STONE);
            if (g > SEA) w.set(x, g, z, nn(seed, x, z, 8, 1393) > 0.45 ? v(Blocks.MOSS_BLOCK) : v(Blocks.MOSSY_COBBLESTONE));
            if (g < SEA) { w.fill(x, g + 1, SEA, z, WATER); }
            if (Math.hypot(dx, dz - 150) < 34 && g <= SEA) w.set(x, SEA, z, ice);
            if (r < 14) { lighthouse(w, x, z, dx, dz, r, SEA + 24, seed); return; }
            if (Math.abs(dx) <= 38 && dz >= 138 && dz <= 162) { wreck(w, x, z, dx, dz - 150, seed); return; }
            if (g > SEA) { double q = u(seed, x, z, 1394); int tx = fm(x, 7), tz = fm(z, 9); if (tx == 3 && tz == 4 && q < 0.4 && r > 26) { w.fill(x, g + 1, g + 2, z, v(Blocks.MOSSY_STONE_BRICK_WALL)); } else if (q < 0.2) w.set(x, g + 1, z, v(q < 0.17 ? Blocks.SHORT_GRASS : Blocks.DEAD_BUSH)); }
        }

        void lighthouse(Writer w, int x, int z, int dx, int dz, double r, int y, long seed) {
            for (int k = 0; k < 78; k++) {
                double R = 11 - k * 0.055; if (r > R) break;
                boolean sh = r > R - 1.6;
                if (sh) { w.set(x, y + 1 + k, z, fm(k, 20) == 10 && (Math.abs(dx) <= 1 || Math.abs(dz) <= 1) ? v(Blocks.GLASS) : tower); if (k < 4 && dz > 0 && Math.abs(dx) <= 1) w.set(x, y + 1 + k, z, AIR); }
                else { double an = (Math.atan2(dz, dx) + Math.PI) / (2 * Math.PI) * 16; if (r > 1.6 && r < 6.2 && fm(k, 16) == (int) an) w.set(x, y + 1 + k, z, v(Blocks.SPRUCE_PLANKS)); if (r <= 1.6) w.set(x, y + 1 + k, z, v(Blocks.STONE_BRICKS)); }
            }
            if (Math.abs(dx) <= 4 && dz == -12) w.fill(x, y - 1, y + 7 - Math.abs(dx), z, v(Blocks.MOSSY_COBBLESTONE));
            if (Math.abs(dx) <= 3 && dz == -13) w.fill(x, y + 1, y + 6 - Math.abs(dx), z, v(Blocks.VINE).setValue(BlockStateProperties.SOUTH, true));      // 藤葉後面有路
            int t = y + 79; if (r < 10) w.set(x, t, z, r > 1.6 && r < 6.2 && dx > 0 ? AIR : v(Blocks.STONE_BRICKS)); if (r < 10 && r > 9) w.set(x, t + 1, z, IRON);
            if (r < 5.5) { w.fill(x, t + 1, t + 6, z, r > 4.4 ? GLASS : AIR); if (r < 2) w.fill(x, t + 2, t + 5, z, v(Blocks.SEA_LANTERN)); w.set(x, t + 7, z, BLACK); w.set(x, t + 8 + (int) ((5.5 - r) / 1.5), z, BLACK); }
        }

        void wreck(Writer w, int x, int z, int a, int b, long seed) {                    // 十八世紀的木船，凍在岸邊
            double hw = 11 * Math.sqrt(Math.max(0, 1 - Math.pow(a / 38.0, 2))); int ab = Math.abs(b); if (ab > hw) return;
            boolean side = ab > hw - 1.3; int deck = SEA + 9;
            w.fill(x, SEA - 4, SEA + 1, z, ship); w.set(x, SEA + 2, z, v(Blocks.SPRUCE_PLANKS)); w.fill(x, SEA + 3, deck - 1, z, AIR); w.set(x, deck, z, v(Blocks.SPRUCE_PLANKS));
            if (side) { w.fill(x, SEA - 4, deck + 1, z, ship); if (fm(a, 9) == 3 && Math.abs(a) < 30) w.fill(x, SEA + 5, SEA + 6, z, v(Blocks.GLASS)); if (a == 14 && b > 0) w.fill(x, SEA + 3, SEA + 4, z, m("wall_hole")); if (a == -14 && b < 0) { BlockState d = door("wooden"); if (d != null) putDoor(w, x, SEA + 3, z, d); } if (a == 0 && b < 0) w.fill(x, SEA + 3, deck + 1, z, AIR); return; }
            if (fm(a, 24) == 0 && b == 0) { w.fill(x, deck + 1, deck + 26, z, v(Blocks.SPRUCE_LOG)); }
            if (fm(a, 24) == 0 && ab < 8) w.set(x, deck + 18, z, v(Blocks.SPRUCE_FENCE)); if (fm(a, 24) == 1 && ab < 7 && nn(seed, b, 1, 4, 1395) > 0.4) w.fill(x, deck + 8, deck + 17, z, v(Blocks.LIGHT_GRAY_WOOL));
            if (a == 5 && b == 3) w.fill(x, SEA + 3, deck, z, ladder(N)); if (a == 5 && b == 4) w.fill(x, SEA + 3, deck, z, ship);
            if (fm(a, 12) == 6 && b == 0) w.set(x, deck - 1, z, LANTERN.setValue(BlockStateProperties.HANGING, true));                                                       // 前哨站：船艙裡是安全的
            if (Math.abs(a) > 18 && fm(a, 4) == 1 && ab == 4) w.set(x, SEA + 3, z, v(Blocks.BARREL)); if (a == 20 && b == 0) w.chest(x, SEA + 3, z, WEST, h(seed, x, z, 1396)); if (a == -8 && ab == 5) w.set(x, SEA + 3, z, v(Blocks.HAY_BLOCK));
        }
    }

    /** 城中小館：深夜裡一條會循環的磚路，只有一間餐館亮著燈。 */
    static final class L98 extends Kit2 {
        static final int P = 192, W = 96;
        final BlockState brick = v(Blocks.BRICKS), dark = v(Blocks.POLISHED_BLACKSTONE_BRICKS), chrome = v(Blocks.IRON_BLOCK), red = v(Blocks.RED_CONCRETE);

        static final int[][] DINER = {{30, 17, 17, 17, 30}, {14, 4, 4, 4, 14}, {17, 25, 21, 19, 17}, {31, 16, 30, 16, 31}, {30, 17, 30, 18, 17}};

        L98() { super("level_98"); }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, W) * W + 14, F + 1, fd(z, P) * P + 64); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, W), b = fm(z, P);
            w.set(x, 0, z, BEDROCK); w.fill(x, F - 3, F - 1, z, STONE);
            boolean street = a < 28;
            w.set(x, F, z, street ? (a < 5 || a > 22 ? ModBlocks.st(ModBlocks.SIDEWALK) : fm(x + (fm(z, 2)), 4) == 0 ? v(Blocks.BRICKS) : v(Blocks.GRANITE)) : STONE);
            if (street) {
                if ((a == 4 || a == 23) && fm(b, 48) == 10) { w.fill(x, F + 1, F + 7, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 8, z, v(Blocks.GRAY_STAINED_GLASS)); }
                if (a == 23 && b >= 44 && b <= 84 && fm(b, 8) == 4) w.set(x, F + 5, z, glow(12));
                return;
            }
            int p = a - 28, q = b - 40;
            if (p < 30 && q >= 0 && q < 48) { diner(w, x, z, p, q, seed); return; }
            // 兩側是沒有燈、進不去的黑樓
            boolean alley = b >= 150 && b < 156 && p < 40;
            if (alley) { if (p == 39) { w.fill(x, F + 1, F + 30, z, brick); if (b == 152 || b == 153) w.fill(x, F + 1, F + 3, z, m("wall_hole")); } else if (p == 12 && b == 151) w.fill(x, F + 1, F + 2, z, v(Blocks.GREEN_TERRACOTTA)); return; }
            int blk = fd(b, 24), top = F + 20 + ri(seed, fd(a - 28, 34), blk, 1401, 5) * 6; boolean e = p == 0 || p >= 66 || fm(b, 24) == 0 || b == 156 || b == 149 || b == 88 || b == 39 || p == 30;
            if (p == 0 || p == 67) { boolean win = fm(b, 6) >= 2 && fm(b, 6) <= 4; w.fill(x, F + 1, top, z, fm(blk, 2) == 0 ? brick : dark); if (win) for (int y = F + 4; y < top - 2; y += 6) w.fill(x, y, y + 2, z, v(Blocks.BLACK_STAINED_GLASS)); if (p == 0 && fm(b, 96) == 10) putDoorIf(w, x, z); return; }
            w.fill(x, F + 1, F + 2, z, e ? brick : STONE); if (e) w.fill(x, F + 1, top, z, brick); w.set(x, top, z, dark);
        }

        void putDoorIf(Writer w, int x, int z) { BlockState d = door("metal"); if (d != null) { putDoor(w, x, F + 1, z, d); w.set(x, F + 3, z, SIGN); } }

        void diner(Writer w, int x, int z, int p, int q, long seed) {
            int H = 10; boolean e = p == 0 || p == 29 || q == 0 || q == 47;
            int arch = F + H - (int) (Math.pow((p - 14.5) / 15, 2) * 4);                    // 弧形天花板
            w.set(x, F, z, fm(x + z, 2) == 0 ? BLACK : v(Blocks.WHITE_CONCRETE)); w.fill(x, arch, arch + 1, z, fm(q, 6) == 3 && Math.abs(p - 14) < 9 && fm(p, 6) == 2 ? LAMP : chrome);
            if (p == 0 || p == 1) { if (q >= 8 && q <= 39) w.fill(x, F + 12, F + 18, z, p == 0 ? (q == 8 || q == 39 ? BLACK : v(Blocks.YELLOW_CONCRETE)) : BLACK); if (p == 0) for (int y = 0; y < 5; y++) { int c = (q - 9) / 6, l = fm(q - 9, 6); if (q >= 9 && c < 5 && l < 5 && (DINER[c][4 - y] >> (4 - l) & 1) == 1) w.set(x, F + 13 + y, z, BLACK); } if (p == 1 && fm(q, 5) == 2) w.set(x, F + 15, z, glow(12)); }                                // 黃底黑字的大霓虹招牌
            if (e) { w.fill(x, F + 1, arch, z, chrome); w.set(x, F + 1, z, red); if (p == 0) { if (Math.abs(q - 24) <= 1) w.fill(x, F + 1, F + 4, z, AIR); else if (fm(q, 8) != 0) w.fill(x, F + 2, F + 6, z, GLASS); } return; }
            if (fm(p, 10) == 5 && fm(q, 10) == 5) w.set(x, F + 5, z, glow(14));
            if (p <= 5) { int t = fm(q, 8); if (Math.abs(q - 24) > 3) { if (t == 1) w.fill(x, F + 1, F + 1, z, seat("seat_red", S)); if (t == 3 && p <= 4) w.set(x, F + 1, z, m("table_white")); if (t == 5) w.set(x, F + 1, z, seat("seat_red", N)); if (t == 7) w.fill(x, F + 1, F + 2, z, v(Blocks.LIGHT_GRAY_CONCRETE)); } }
            if (p == 14 && q > 4 && q < 43) { w.set(x, F + 1, z, chrome); w.set(x, F + 2, z, fm(q, 11) == 5 ? v(Blocks.POTTED_POPPY) : half(Blocks.SMOOTH_QUARTZ_SLAB, false)); } if (p == 12 && q > 4 && q < 43 && fm(q, 3) == 0) w.set(x, F + 1, z, seat("seat_red", EAST));     // 聖誕紅
            if (p >= 20 && q == 38) { w.fill(x, F + 1, arch, z, red); if (p == 23) { BlockState d = door("white"); if (d != null) putDoor(w, x, F + 1, z, d); } }
            if (p == 28 && q < 36) w.fill(x, F + 1, F + 3, z, fm(q, 5) == 0 ? v(Blocks.SMOKER) : m("magnet_fridge")); if (p == 27 && q == 44) w.chest(x, F + 1, z, WEST, h(seed, x, z, 1402));
        }
    }

    /** 食屍鬼鎮：鐵鏽沙漠裡的小鎮，空氣裡三成是鏽。鎮外各個方向遠遠立著標了字的門。 */
    static final class L99 extends Kit2 {
        static final int P = 720;
        final BlockState sand = m("rust_sand"), rust = m("corrugated_rust"), wood = v(Blocks.STRIPPED_ACACIA_WOOD);
        final House hut = new House(18, 14, 2, 5, v(Blocks.STRIPPED_ACACIA_WOOD), v(Blocks.ACACIA_PLANKS), m("corrugated_rust"), AIR, LANTERN, "living", "kitchen", "store", "bed", "bed", "bath");

        L99() { super("level_99"); }

        static int ground(long seed, int x, int z) {
            double d = Math.hypot(fm(x, P) - 360, fm(z, P) - 360), t = Math.min(1, Math.max(0, (d - 78) / 50));
            return F + 10 + (int) (Math.pow(nn(seed, x, z, 54, 1411), 1.4) * 26 * t);
        }

        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 360, F + 11, fd(z, P) * P + 366); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 360, b = fm(z, P) - 360;
            w.set(x, 0, z, BEDROCK); w.fill(x, g - 6, g, z, sand);
            // 四扇門：進來的那扇在鎮中央，「游泳池」西北、「塵土」南、「遊戲廳！！！」東
            int[][] d = {{0, -4}, {-170, -170}, {0, 250}, {300, 0}}; String[] st = {"rusty", "blue", "wooden", "metal"}; int[] sign = {-1, 0, 1, 2};
            for (int i = 0; i < 4; i++) { int p = a - d[i][0], q = b - d[i][1]; if (Math.abs(p) <= 4 && Math.abs(q) <= 4 && (i > 0 || q == 0 && Math.abs(p) <= 1)) {
                int y = ground(seed, x - p, z - q); w.fill(x, y - 6, y, z, sand); if (g > y) w.fill(x, y + 1, g, z, AIR);
                if (q == 0 && Math.abs(p) <= 1) { w.fill(x, y + 1, y + 4, z, rust); if (p == 0) { BlockState s = door(st[i]); if (s != null) putDoor(w, x, y + 1, z, s); w.set(x, y + 3, z, SIGN); w.set(x, y + 5, z, i == 0 ? LANTERN : v(Blocks.SHROOMLIGHT)); } }
                return; } }
            if (Math.hypot(a, b) < 74) {
                boolean street = Math.abs(a) <= 6 || Math.abs(b) <= 6; if (street) { w.set(x, g, z, v(Blocks.RED_SAND)); w.fill(x, g - 1, g - 1, z, sand); if (Math.abs(a) == 6 && fm(b, 20) == 10) { w.fill(x, g + 1, g + 4, z, v(Blocks.ACACIA_FENCE)); w.set(x, g + 5, z, LANTERN); } return; }
                int s1 = a > 0 ? 1 : -1, s2 = b > 0 ? 1 : -1, p = Math.abs(a) - 8, q = Math.abs(b) - 9, i = fd(p, 24), j = fd(q, 20);
                if (p >= 0 && q >= 0 && i < 2 && j < 2) { house(w, x, z, fm(p, 24) , 13 - fm(q, 20), F + 10, hut, null, seed); return; }
                return;
            }
            if (u(seed, x, z, 1412) < 0.003) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH)); else if (u(seed, x, z, 1413) < 0.00025) w.set(x, g + 1, z, v(Blocks.HAY_BLOCK));                                                       // 風滾草
            if (u(seed, fd(x, 50), fd(z, 50), 1414) < 0.3) { int p = fm(x, 50) - 25, q = fm(z, 50) - 25; if (Math.abs(p) <= 1 && Math.abs(q) <= 1) w.fill(x, g, g + 5 + ri(seed, fd(x, 50), fd(z, 50), 1415, 14), z, rust); }
            if (u(seed, x, z, 1416) < 0.00006) w.chest(x, g + 1, z, S, h(seed, x, z, 1417));
        }
    }

    /** 片刻平靜：緬因州海邊的小鎮，路旁有個畫滿塗鴉的信箱；沙灘、礁石、隔板屋。 */
    static final class L100 extends Kit2 {
        static final int P = 96;
        final BlockState road = ModBlocks.st(ModBlocks.ASPHALT);
        final House home = new House(24, 20, 2, 6, ModBlocks.st(ModBlocks.VINYL_SIDING), OAK, v(Blocks.DARK_OAK_PLANKS), GLASS, LANTERN, "living", "kitchen", "bath", "bed", "bed", "office");

        L100() { super("level_100"); }

        static double shore(int z) { return Math.sin(z / 73.0) * 22 + Math.sin(z / 29.0) * 6; }
        /** 海在 x 正向；越往陸地越高。 */
        static int ground(long seed, int x, int z) {
            double d = shore(z) - x;
            if (d < 0) return F + 24 - (int) Math.min(40, 1 - d * 0.3);
            if (d < 40) return F + 24 + (int) (d * 0.12);
            return F + 28 + (int) (Math.min(1, (d - 40) / 60) * 8);
        }

        @Override public BlockPos spawn(int x, int z, long seed) { int sx = (int) shore(z) - 74; return at(sx, ground(seed, sx, z) + 1, z); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), sea = F + 24; double d = shore(z) - x;
            w.set(x, 0, z, BEDROCK); w.fill(x, Math.max(1, g - 7), g, z, d < 42 ? SAND : DIRT); if (d < 42) w.fill(x, Math.max(1, g - 7), g - 4, z, v(Blocks.SANDSTONE)); else w.set(x, g, z, GRASS);
            if (d < 0) {
                w.fill(x, g + 1, sea, z, WATER);
                double r = Math.hypot(fm(x, 120) - 60, (fm(z, 150) - 75) * 0.6) + nn(seed, x, z, 7, 1421) * 10; if (r < 20 && d > -120) w.fill(x, g, (int) (sea + (18 - r) * 0.5), z, STONE);       // 礁石
                return;
            }
            if (d >= 70 && d <= 79) { w.set(x, g, z, Math.abs(d - 74.5) < 0.6 && fm(z, 8) < 5 ? v(Blocks.YELLOW_CONCRETE) : road); return; }
            int s = fd(z, P), t = fm(z, P); double c = shore(s * P + 48);
            if (Math.abs(d - 82) < 0.6 && t == 60) { w.set(x, g + 1, z, v(Blocks.OAK_FENCE)); w.set(x, g + 2, z, m("graffiti_mailbox")); return; }
            int hx = (int) Math.floor(c - x) - 94, hz = t - 38;                              // 房子對齊每段中央的岸線
            if (d > 80 && hx >= -3 && hx <= 24 && hz >= -3 && hz <= 27) {
                int y = F + 36; w.fill(x, g - 4, y, z, DIRT); w.set(x, y, z, GRASS); if (g > y) w.fill(x, y + 1, g, z, AIR);
                if (u(seed, s, 0, 1422) < 0.7 || s == 0) { if (house(w, x, z, hz + 1, 20 - 1 - hx, y, home, null, seed)) return; if (hx < 0 && Math.abs(hz - 11) <= 1) w.set(x, y, z, v(Blocks.GRAVEL)); }
                return;
            }
            if (d > 84 && Outdoor2.tree(w, x, z, g, 9, 14, d > 124 ? 0.7 : 0.25, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 1423, (p, q) -> ground(seed, p, q))) return;
            if (d >= 42 && d < 68) { double q = u(seed, x, z, 1424); if (q < 0.25) w.set(x, g + 1, z, v(q < 0.2 ? Blocks.SHORT_GRASS : Blocks.OXEYE_DAISY)); }
            else if (d < 42 && u(seed, x, z, 1425) < 0.004) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH));
            if (d < 30 && u(seed, x, z, 1426) < 0.0002) w.chest(x, g + 1, z, EAST, h(seed, x, z, 1427));
        }
    }

    private Nineties() {}
}
