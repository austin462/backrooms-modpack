package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 226–237。 */
final class TwoHundreds3 {
    /** 斯拉姆城：空心的地球，內壁全是城市。正中央，鐵籠裡關著一顆發光的「眼睛」。 */
    static final class L226 extends Kit3 {
        static final int P = 420, C = 30;
        L226() { super("level_226"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 210 + 33, F + 1, fd(z, P) * P + 210 + 60); }
        static int tall(long seed, int cx, int cz, double r, int s) { double e = Math.max(0, Math.min(1, (r - 60) / 90)); return (int) (10 + e * (18 + ri(seed, cx, cz, s, 52))); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 210, b = fm(z, P) - 210; double r = Math.hypot(a, b), rim = Math.max(0, r - 165) * 0.55; int fl = F + (int) rim, top = 226 - (int) rim, EY = 128; w.fill(x, 0, fl, z, STONE); w.fill(x, top, 240, z, v(Blocks.DEEPSLATE));
            // 眼睛、鐵籠，和四條撐到地面底下的腿
            if (r < 21) { int o = (int) Math.sqrt(441 - r * r); boolean bar = fm(a, 7) == 0 || fm(b, 7) == 0; if (r > 18 || bar) { w.set(x, EY + o, z, v(Blocks.IRON_BLOCK)); w.set(x, EY - o, z, v(Blocks.IRON_BLOCK)); } if (r > 19) for (int y = EY - o; y <= EY + o; y++) if (fm(y, 7) == 0 || bar) w.set(x, y, z, v(Blocks.IRON_BLOCK)); if (r < 15) { int i = (int) Math.sqrt(225 - r * r); w.fill(x, EY - i, EY + i, z, m("slam_eye")); } }
            for (int s = 0; s < 2; s++) { int l = s == 0 ? Math.abs(a) : Math.abs(b), o = s == 0 ? Math.abs(b) : Math.abs(a); if (o <= 3 && l > 12 && l < 124) { int y = EY - (int) ((l - 12) * 0.9); if (y > fl - 3) w.fill(x, y - 6, y, z, o == 3 ? v(Blocks.IRON_BLOCK) : v(Blocks.GRAY_CONCRETE)); } }
            int i = fm(x, C), j = fm(z, C), cx = fd(x, C), cz = fd(z, C); boolean road = i < 9 || j < 9; if (road) { int c = i < 9 && j >= 9 ? i : j < 9 && i >= 9 ? j : 4; w.set(x, fl, z, c == 0 || c == 8 ? mod(ModBlocks.SIDEWALK) : c == 4 && fm(x + z, 4) < 2 ? v(Blocks.ORANGE_TERRACOTTA) : mod(ModBlocks.ASPHALT)); w.set(x, top, z, mod(ModBlocks.ASPHALT)); if (fm(x, 60) < 9 && fm(z, 30) == 12 && i == 8) { w.fill(x, fl + 1, fl + 6, z, IRON); w.set(x, fl + 7, z, LANTERN); } if ((c == 2 || c == 3 || c == 5 || c == 6) && u(seed, x, z, 3401) < 0.01) w.set(x, top - 1, z, LAMP); return; }
            if (r > 196) { w.fill(x, fl, top, z, v(Blocks.DEEPSLATE)); return; } int H = tall(seed, cx, cz, r, 3402), K = tall(seed, cx, cz, r, 3403), p = i - 9, q = j - 9, k = ri(seed, cx, cz, 3404, 4); boolean e = p == 0 || q == 0 || p == 20 || q == 20; int base = F + (int) (Math.max(0, Math.hypot(fm(cx * C + 19, P) - 210, fm(cz * C + 19, P) - 210) - 165) * 0.55); BlockState con = v(k == 0 ? Blocks.LIGHT_GRAY_CONCRETE : k == 1 ? Blocks.GRAY_CONCRETE : k == 2 ? Blocks.STONE : Blocks.CYAN_TERRACOTTA); if (r < 28) { w.set(x, fl, z, v(Blocks.POLISHED_ANDESITE)); return; }
            int hu = Math.min(base + H, 116), hd = Math.max(top - K, 142); for (int y = fl; y <= hu; y++) { int f = fm(y - base, 6); w.set(x, y, z, e ? f == 0 || fm(p + q, 5) == 0 ? con : f < 3 ? v(Blocks.GRAY_STAINED_GLASS) : con : y - base < 8 && y > base ? AIR : f == 0 ? con : y == hu ? con : AIR); } if (e && (p == 10 && q == 0)) { w.fill(x, base + 1, base + 4, z, AIR); if (k == 0) exit(w, x, base + 1, z, "metal"); } if (!e && fm(p, 8) == 4 && fm(q, 8) == 4) { w.set(x, base + 7, z, LAMP); w.set(x, base + 4, z, glow(11)); } if (k == 1 && p > 3 && p < 8 && q > 3 && q < 8) w.fill(x, hu, hu + 9, z, v(Blocks.COPPER_BLOCK)); if (k == 3 && p == 10 && q == 10) w.fill(x, hu, hu + 14, z, IRON);
            for (int y = hd; y <= top; y++) { int f = fm(top - y, 6); if (e || y == hd) w.set(x, y, z, f == 0 || fm(p + q, 5) == 0 || y == hd ? con : u(seed, cx * 7L + (p + q) / 5, cz * 5L + y / 6, 3405) < 0.4 ? v(Blocks.YELLOW_STAINED_GLASS) : v(Blocks.GRAY_STAINED_GLASS)); }
        }
    }

    /** 巨植群落：這整片森林，長在一棵行星大小的樹的其中一根樹枝上。 */
    static final class L227 extends Kit3 {
        static final int P = 460;
        L227() { super("level_227"); }
        static double mid(long seed, int z) { return 230 + (n0(seed, z) - 0.5) * 160; }
        static double n0(long seed, int z) { return nn(seed, 7, z, 170, 3411); }
        static double off(long seed, int x, int z) { return Math.abs(fm(x, P) - mid(seed, z)); }
        static int ground(long seed, int x, int z) { double o = off(seed, x, z), R = 92 + nn(seed, 3, z, 90, 3412) * 26; if (o > R) return -1; return (int) (92 + Math.sqrt(Math.max(0, 1 - o * o / R / R)) * 46 + nn(seed, x, z, 22, 3413) * 7); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + (int) mid(seed, z); return at(sx, ground(seed, sx, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); if (g < 0) { double o = off(seed, x, z); int bz = fd(z, 64), side = fm(x, P) > mid(seed, z) ? 1 : -1; int zz = bz * 64 + 32 + (int) ((o - 100) * 0.35); if (o < 190 && u(seed, bz, side, 3414) < 0.6 && Math.abs(z - zz) < 7 - o / 40) w.fill(x, 98 - (int) (o / 12), 104 - (int) (o / 14), z, v(Blocks.OAK_WOOD)); if (o > 150 && o < 200 && nn(seed, x, z, 20, 3415) > 0.55) w.fill(x, 90, 90 + (int) (nn(seed, x, z, 20, 3415) * 18), z, leaf(Blocks.OAK_LEAVES)); return; }
            double o = off(seed, x, z), R = 92 + nn(seed, 3, z, 90, 3412) * 26; int lo = (int) (92 - Math.sqrt(Math.max(0, 1 - o * o / R / R)) * 40); w.fill(x, lo, g - 1, z, v(Blocks.STRIPPED_OAK_WOOD)); w.fill(x, lo, lo + 1, z, v(Blocks.OAK_WOOD)); w.set(x, g, z, nn(seed, x, z, 9, 3416) > 0.42 ? v(Blocks.MOSS_BLOCK) : v(Blocks.OAK_WOOD));
            if (Outdoor2.tree(w, x, z, g, 13, 40, 0.8, Blocks.DARK_OAK_LOG, leaf(Blocks.DARK_OAK_LEAVES), seed, 3417, (p, q) -> { int y = ground(seed, p, q); return y < 0 ? -40 : y; })) return; if (Outdoor2.tree(w, x, z, g, 9, 13, 0.6, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 3418, (p, q) -> { int y = ground(seed, p, q); return y < 0 ? -40 : y; })) return;
            double q = u(seed, x, z, 3419); if (q < 0.5) w.set(x, g + 1, z, q < 0.03 ? m("glow_shroom") : v(q < 0.3 ? Blocks.FERN : Blocks.SHORT_GRASS)); if (fm(x, 21) == 4 && fm(z, 21) == 9) w.set(x, g + 4, z, glow(7));
        }
    }

    /** 鏡之迷宮：藍、綠、紅的光，還有一千個你。右手扶牆，一直走。 */
    static final class L228 extends Kit3 {
        static final int C = 8;
        static final Block[] GL = {Blocks.CYAN_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.LIME_CONCRETE, Blocks.RED_CONCRETE, Blocks.PURPLE_CONCRETE};
        L228() { super("level_228"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 4, F + 1, fd(z, C) * C + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); BlockState col = v(GL[ri(seed, fd(x + z, 24), fd(x - z, 24), 3421, GL.length)]); w.fill(x, F - 2, F, z, a == 0 || b == 0 ? BLACK : v(Blocks.POLISHED_BLACKSTONE)); int H = 15; w.fill(x, F + H, F + H + 1, z, BLACK);
            if (a == 0 && b == 0 || (a == 0 || b == 0) && (a == 0 ? b : a) % (C - 1) == 0) { w.fill(x, F + 1, F + H, z, col); w.set(x, F + 6, z, v(Blocks.IRON_BLOCK)); return; }
            if (a == 0 || b == 0) { int o = (a == 0 ? b : a) - 4; boolean open = a == 0 ? Math.floorMod(h(seed, cx, cz, 3422), 2) == 0 || u(seed, cx, cz, 3423) < 0.2 : Math.floorMod(h(seed, cx, cz, 3422), 2) == 1 || u(seed, cx, cz, 3424) < 0.2; int up = gothic(o, 3.4, 6); w.fill(x, F + 1, F + H, z, col); if (up > 0) w.fill(x, F + 1, F + Math.min(up, H - 2), z, open ? AIR : u(seed, cx * 2L + (a == 0 ? 1 : 0), cz, 3425) < 0.05 ? m(u(seed, cx, cz, 3426) < 0.6 ? "marked_mirror_11" : "marked_mirror_196") : m("maze_mirror")); return; }
            if (a == 4 && b == 4) { w.set(x, F + H, z, mod(new net.neoforged.neoforge.registries.DeferredBlock[]{ModBlocks.NEON_CYAN, ModBlocks.NEON_GREEN, ModBlocks.NEON_PINK}[ri(seed, cx, cz, 3427, 3)])); w.set(x, F + 5, z, glow(12)); }
        }
    }

    /** 時之沙：永遠的正午。沙子已經走進屋裡，坐在你的房間。 */
    static final class L229 extends Kit3 {
        static final int C = 72;
        L229() { super("level_229"); }
        static int ground(long seed, int x, int z) { return F + 6 + (int) (Math.pow(nn(seed, x, z, 60, 3431), 1.5) * 26 + nn(seed, x, z, 17, 3432) * 4); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, C) * C + 4, sz = fd(z, C) * C + 4; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 22, b = fm(z, C) - 24, W = 28, D = 20; terr(w, x, z, g, SAND, v(Blocks.SANDSTONE)); if (u(seed, cx, cz, 3433) > 0.62) { if (u(seed, x, z, 3434) < 0.0012) w.set(x, g + 1, z, m("tumbleweed")); return; }
            int gy = ground(seed, cx * C + 36, cz * C + 34) - 2, fl = 7; long s = h(seed, cx, cz, 3435); if (a < 0 || b < 0 || a > W || b > D) { if (u(seed, x, z, 3436) < 0.003) w.set(x, g + 1, z, pick(seed, x, z, 3437, Blocks.OAK_TRAPDOOR, Blocks.OAK_PLANKS, Blocks.BARREL)); return; }
            BlockState out = m("sand_plaster"), in = v(new Block[]{Blocks.TERRACOTTA, Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.YELLOW_TERRACOTTA, Blocks.WHITE_TERRACOTTA}[Math.floorMod(s >> 4, 4)]); boolean e = a == 0 || b == 0 || a == W || b == D; int o = a == 0 || a == W ? b : a; w.fill(x, Math.min(g, gy), gy, z, v(Blocks.SANDSTONE)); w.fill(x, gy + 1, gy + 32, z, AIR); w.set(x, gy, z, v(Blocks.OAK_PLANKS)); boolean fall = nn(seed, x, z, 7, 3438) > 0.76;
            for (int f = 0; f < 2; f++) { int y = gy + f * fl; if (e) { w.fill(x, y + 1, y + fl, z, out); int q = fm(o, 7); if (q >= 3 && q <= 5) w.fill(x, y + 3, y + (q == 4 ? 6 : 5), z, AIR); } else { if (f == 1 && !fall) w.set(x, y, z, v(Blocks.OAK_PLANKS)); boolean part = a == 9 || a == 19 || b == 10 && a > 9; if (part) { w.fill(x, y + 1, y + fl - 1, z, in); if (a == 9 && b == 5 || a == 19 && b == 5 || a == 9 && b == 15 || b == 10 && (a == 14 || a == 23)) w.fill(x, y + 1, y + 4, z, AIR); } } }
            if (b == D && (a == 4 || a == 5)) w.fill(x, gy + 1, gy + 5, z, AIR); if (!e) { int roof = gy + fl * 2 + Math.min(a, W - a) * 0 + Math.min(b, D - b) / 2 + 1; if (nn(seed, x, z, 6, 3439) < 0.72) w.fill(x, roof, roof + 1, z, v(Blocks.DARK_OAK_PLANKS)); double pile = nn(seed, x, z, 9, 3440); if (pile > 0.45) w.fill(x, gy + 1, gy + 1 + (int) ((pile - 0.45) * 13), z, SAND); } if (a == 24 && b == 1) { w.fill(x, gy + 1, gy + 4, z, AIR); exit(w, x, gy + 1, z, "dark_wood"); } if (a == 24 && b == 2) w.fill(x, gy + 1, gy + 4, z, AIR); if (a >= 1 && a <= 7 && b == 1) { w.fill(x, gy + 1, gy + 12, z, AIR); w.fill(x, gy + 1, gy + a, z, v(Blocks.OAK_PLANKS)); } if (a == 14 && b == 5) w.set(x, gy + 5, z, glow(6));
        }
    }

    /** 疑雲港：不會天亮的碼頭。箱子會自己補滿，招牌上的名字都不像真的。 */
    static final class L230 extends Kit3 {
        static final int P = 260;
        L230() { super("level_230"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 128, F + 1, fd(z, 40) * 40 + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P); w.fill(x, 0, F - 14, z, STONE); w.fill(x, F - 13, F - 12, z, MUD);
            if (a < 110) { w.fill(x, F - 11, F - 2, z, WATER); int q = fm(z, 58); boolean pier = q < 7 && a > 20 || a > 30 && a < 36 && fm(z, 116) < 64; if (pier) { if ((q == 0 || q == 6) && fm(a, 6) == 0) w.fill(x, F - 11, F + 2, z, v(Blocks.STRIPPED_SPRUCE_LOG)); else w.set(x, F, z, u(seed, x, z, 3441) < 0.08 ? AIR : m("rotten_planks")); if (q == 3 && fm(a, 24) == 0) { w.fill(x, F + 1, F + 3, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, F + 4, z, LANTERN); } if (q == 5 && u(seed, x, z, 3442) < 0.05) w.chest(x, F + 1, z, N, h(seed, x, z, 3443)); else if (q == 1 && u(seed, x, z, 3444) < 0.16) w.fill(x, F + 1, F + 1 + ri(seed, x, z, 3445, 3), z, v(Blocks.BARREL)); } boat(w, x, z, a - 76, fm(z, 58) - 30, seed); return; }
            w.fill(x, F - 11, F - 1, z, STONE); if (a < 114) { w.fill(x, F - 11, F, z, v(Blocks.STONE_BRICKS)); return; } int st = fm(a - 114, 50), k = fd(a - 114, 50), j = fm(z, 40), cz = fd(z, 40); boolean sx = st < 11, sz = j < 9; if (sx || sz) { w.set(x, F, z, u(seed, x, z, 3446) < 0.55 ? COBBLE : v(Blocks.MOSSY_COBBLESTONE)); if (sx && st == 9 && fm(z, 20) == 14) { w.fill(x, F + 1, F + 5, z, v(Blocks.POLISHED_BLACKSTONE_WALL)); w.set(x, F + 6, z, LANTERN); } if (sx && st > 1 && st < 5 && u(seed, x, z, 3447) < 0.02) w.fill(x, F + 1, F + 2, z, v(Blocks.BARREL)); return; }
            int p = st - 11, q = j - 9, H = 20 + ri(seed, k + fd(x, P) * 5, cz, 3448, 4) * 7; boolean e = p == 0 || p == 38 || q == 0 || q == 30; int o = p == 0 || p == 38 ? q : p; BlockState wl = v(new Block[]{Blocks.STONE_BRICKS, Blocks.DARK_OAK_PLANKS, Blocks.DEEPSLATE_BRICKS, Blocks.MUD_BRICKS}[ri(seed, k + fd(x, P) * 5, cz, 3449, 4)]); w.fill(x, F + H - 1, F + H, z, v(Blocks.DEEPSLATE_TILES)); if (e) { w.fill(x, F, F + H, z, wl); if (fm(o, 5) > 2) for (int y = F + 9; y < F + H - 3; y += 7) w.fill(x, y, y + 2, z, u(seed, x + y, z, 3450) < 0.25 ? v(Blocks.YELLOW_STAINED_GLASS) : BLACK); if (o == 6 && p == 0) { w.fill(x, F + 1, F + 4, z, AIR); w.set(x, F + 5, z, m("closed_sign")); } if (p == 0 && o == 20) { int t = ri(seed, k, cz, 3451, 3); exit(w, x, F + 1, z, t == 0 ? "rusty" : t == 1 ? "blue" : "wooden"); if (t == 2) w.fill(x, F + 1, F + 2, z, wl); w.set(x, F + 4, z, t == 0 ? m("rick_sign") : t == 1 ? m("sal_sign") : m("closed_sign")); } return; }
            w.set(x, F, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, F + 7, z, v(Blocks.DARK_OAK_PLANKS)); if (fm(p, 8) == 0 && q > 3 && q < 27) w.fill(x, F + 1, F + 4, z, u(seed, x, z, 3452) < 0.5 ? v(Blocks.BARREL) : v(Blocks.DARK_OAK_PLANKS)); if (fm(p, 16) == 4 && fm(q, 12) == 6) { w.set(x, F + 6, z, HUNG); }
        }
        void boat(Writer w, int x, int z, int p, int q, long seed) { if (u(seed, fd(x, P), fd(z, 58), 3453) < 0.4) return; int L = 26; if (Math.abs(p) > L) return; double hw = 7 * Math.sqrt(1 - Math.pow(p / (double) L, 2) * 0.96); if (Math.abs(q) > hw) return; boolean e = Math.abs(q) > hw - 1.2; int lo = F - 6 + (int) (Math.pow(Math.abs(p) / 26.0, 3) * 5); w.fill(x, lo, F + 1, z, e ? v(Blocks.DARK_OAK_PLANKS) : AIR); w.set(x, lo, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, F + 1, z, v(Blocks.SPRUCE_PLANKS)); if (e) w.set(x, F + 2, z, v(Blocks.DARK_OAK_FENCE)); if (q == 0 && Math.abs(p) == 9) w.fill(x, F + 2, F + 26, z, v(Blocks.SPRUCE_LOG)); if (q == 0 && Math.abs(Math.abs(p) - 9) < 7 && p != 9 && p != -9) w.fill(x, F + 9, F + 22 - Math.abs(Math.abs(p) - 9), z, u(seed, x, z, 3454) < 0.2 ? AIR : v(Blocks.LIGHT_GRAY_WOOL)); }
    }

    /** 資源之城：沙漠山丘上，一模一樣的混凝土空樓。其中一扇窗透著黃光。 */
    static final class L231 extends Kit3 {
        static final int C = 38;
        static final String[] CR = {"yellow_crystal", "yellow_crystal", "blue_crystal", "green_crystal"};
        L231() { super("level_231"); }
        static int ground(long seed, int x, int z) { return F + 6 + (int) (Math.pow(nn(seed, x, z, 120, 3461), 1.6) * 74 + nn(seed, x, z, 24, 3462) * 6); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 9, b = fm(z, C) - 9; boolean town = nn(seed, cx * C, cz * C, 150, 3463) > 0.4 && u(seed, cx, cz, 3464) < 0.85; terr(w, x, z, g, nn(seed, x, z, 13, 3465) > 0.6 ? v(Blocks.COARSE_DIRT) : SAND, v(Blocks.SANDSTONE)); if (!town || a < 0 || b < 0 || a > 20 || b > 20) { if (u(seed, x, z, 3466) < 0.004) w.set(x, g + 1, z, v(Blocks.DEAD_BUSH)); return; }
            int gy = ground(seed, cx * C + 19, cz * C + 19), fl = 9 + ri(seed, cx, cz, 3467, 8), H = fl * 6; boolean cross = a >= 6 && a <= 14 || b >= 6 && b <= 14; w.fill(x, Math.min(g, gy) - 1, gy, z, v(Blocks.LIGHT_GRAY_CONCRETE)); w.fill(x, gy + 1, Math.max(g, gy) + 1, z, AIR); if (!cross) return; boolean e = a == 0 || a == 20 || b == 0 || b == 20 || (a == 6 || a == 14) && (b < 7 || b > 13) || (b == 6 || b == 14) && (a < 7 || a > 13); BlockState con = nn(seed, x, z, 11, 3468) > 0.6 ? v(Blocks.LIGHT_GRAY_TERRACOTTA) : v(Blocks.LIGHT_GRAY_CONCRETE); boolean st = a == 10 && b == 8;
            for (int f = 0; f < fl; f++) { int y = gy + f * 6; if (e) { w.fill(x, y + 1, y + 6, z, con); int o = a == 0 || a == 20 || a == 6 || a == 14 ? b : a; if (fm(o, 4) == 2 || fm(o, 4) == 3) w.fill(x, y + 3, y + 5, z, AIR); } w.set(x, y, z, con); if (a == 10 && b == 7) w.fill(x, y + 1, y + 6, z, con); if (st) w.fill(x, y, y + 6, z, ladder(S)); }
            w.set(x, gy + H, z, st ? ladder(S) : con); if (e) w.set(x, gy + H + 1, z, con); if (b == 20 && (a == 10 || a == 11)) w.fill(x, gy + 1, gy + 4, z, AIR); if (u(seed, cx, cz, 3469) < 0.4) { int cf = ri(seed, cx, cz, 3470, fl); double d = Math.hypot(a - 3, b - 10); if (d < 1.6) { w.fill(x, gy + cf * 6 + 1, gy + cf * 6 + (d < 1 ? 4 : 2), z, m(CR[ri(seed, cx, cz, 3471, 4)])); } }
        }
    }

    /** 古董店：架子之間的迷宮。直到有一條走廊，什麼都沒有賣。 */
    static final class L232 extends Kit3 {
        static final int C = 12, P = 288;
        static final String[] G = {"antique_vases", "antique_records", "antique_books", "antique_clocks"};
        L232() { super("level_232"); }
        static boolean open(long seed, int cx, int cz, boolean e) { return Math.floorMod(h(seed, cx, cz, 3481), 2) == (e ? 0 : 1) || u(seed, cx, cz, e ? 3482 : 3483) < 0.25; }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 6, F + 1, fd(z, P) * P + 66); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = 24, vz = fm(z, P), vx = fm(x, P); w.fill(x, F - 2, F - 1, z, STONE); w.set(x, F, z, fm(x / 2 + z / 2, 2) == 0 ? v(Blocks.DARK_OAK_PLANKS) : v(Blocks.SPRUCE_PLANKS)); w.fill(x, F + H, F + H + 1, z, v(Blocks.DARK_OAK_PLANKS)); if (fm(x, 6) == 0) w.set(x, F + H - 1, z, v(Blocks.STRIPPED_DARK_OAK_LOG));
            if (vz < 12) { boolean cor = vz > 2 && vz < 9; w.fill(x, F + 1, F + H, z, cor && vx > 3 ? AIR : v(Blocks.BROWN_TERRACOTTA)); if (vz == 9 || vz == 2) { if (fm(vx, 4) != 0) w.fill(x, F + 1, F + 8, z, v(fm(z, 2) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS)); if (vz == 9 && vx > 200 && vx < 204) w.fill(x, F + 1, F + 6, z, AIR); } if (vz > 9 && vx > 200 && vx < 204) w.fill(x, F + 1, F + 6, z, AIR); if (vx < 10 && cor && vx > 3) { boolean ring = vx > 5; if (ring) { double d = Math.hypot(vz - 5.5, 0); int y1 = 7; w.fill(x, F + y1, F + H, z, v(Blocks.IRON_BLOCK)); if (d > 2) w.fill(x, F + 1, F + y1, z, v(Blocks.IRON_BLOCK)); } } if (vx == 4 && (vz == 5 || vz == 6)) exit(w, x, F + 1, z, "metal"); if (cor && fm(vx, 30) == 15 && vz == 5) w.set(x, F + 7, z, glow(7)); return; }          // 沒有古董的走廊，盡頭是保險庫
            boolean sa = a < 3 && !open(seed, cx, cz, true), sb = b < 3 && !open(seed, cx, cz, false), post = a < 3 && b < 3; if (sa || sb || post) { boolean face = (sa || post) && (a == 0 || a == 2) || (sb || post) && (b == 0 || b == 2); for (int y = 1; y <= 13; y++) w.set(x, F + y, z, fm(y, 3) == 1 || !face ? v(Blocks.DARK_OAK_PLANKS) : u(seed, x * 3L + y, z, 3484) < 0.8 ? m(G[ri(seed, fd(x, 4) + y / 3, fd(z, 4), 3485, 4)]) : v(Blocks.DARK_OAK_PLANKS)); if (u(seed, x, z, 3486) < 0.12) w.set(x, F + 14, z, pick(seed, x, z, 3487, Blocks.DECORATED_POT, Blocks.BARREL, Blocks.JUKEBOX, Blocks.BELL)); return; }
            if (a == 7 && b == 7) { boolean on = u(seed, cx, cz, 3488) < 0.55; int l = 5 + ri(seed, cx, cz, 3489, 5); w.fill(x, F + H - l, F + H - 1, z, CHAIN); if (on) { w.set(x, F + H - l - 1, z, v(Blocks.OCHRE_FROGLIGHT)); w.set(x, F + 7, z, glow(12)); } } if (Math.abs(a - 7) + Math.abs(b - 7) == 1 && u(seed, cx, cz, 3488) < 0.3) w.set(x, F + H - 6 - ri(seed, cx, cz, 3489, 5), z, LANTERN); if (u(seed, x, z, 3490) < 0.012) w.set(x, F + 1, z, u(seed, x, z, 3491) < 0.5 ? seat("seat_wood", S) : v(Blocks.DECORATED_POT));
        }
    }

    /** 暖水酒店：綠色的水、綠色的磚，沒有別的客人。待在這裡，會慢慢不想走。 */
    static final class L233 extends Kit3 {
        static final int C = 64;
        L233() { super("level_233"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 4, F + 1, fd(z, C) * C + 30); }

        @Override public void column(Writer w, int x, int z, long seed) {
            double warp = nn(seed, x, z, 60, 3501) > 0.68 ? Math.sin(z / 5.0) * 2.4 : 0; int xx = x + (int) warp, a = fm(xx, C), b = fm(z, C), cx = fd(xx, C), cz = fd(z, C), k = Math.floorMod(h(seed, cx, cz, 3502), 3), H = 20; BlockState tile = m("bath_tile"), wal = m("sea_mural"); w.fill(x, F - 8, F - 1, z, STONE); w.set(x, F, z, tile); w.fill(x, F + H, F + H + 1, z, v(Blocks.SMOOTH_QUARTZ)); boolean hall = a < 8 || b < 8;
            if (hall) { w.set(x, F, z, v(Blocks.GREEN_CARPET.asItem() == null ? Blocks.MOSS_BLOCK : Blocks.GREEN_TERRACOTTA)); int c = a < 8 && b >= 8 ? a : b < 8 && a >= 8 ? b : -1; w.fill(x, F + 11, F + H, z, v(Blocks.SMOOTH_SANDSTONE)); if (c == 0 || c == 7) { int o = a < 8 ? b : a; boolean gate = k < 2 && Math.abs(o - 36) < 5 && c == 7; w.fill(x, F + 1, F + 10, z, gate ? AIR : fm(o, 9) == 4 ? v(Blocks.DARK_OAK_PLANKS) : tile); if (gate && Math.abs(o - 36) == 4) w.fill(x, F + 1, F + 10, z, QUARTZ); if (!gate && fm(o, 9) == 4) w.fill(x, F + 5, F + 10, z, tile); } if (c == 3 && fm(a < 8 ? b : a, 9) == 4 || a == 3 && b == 3) { w.set(x, F + 11, z, LAMP); w.set(x, F + 6, z, glow(12)); } return; }
            boolean e = a == 8 || b == 8 || a == C - 1 || b == C - 1; if (e) { int o = a == 8 || a == C - 1 ? b : a; w.fill(x, F + 1, F + H, z, fm(o, 9) < 2 ? QUARTZ : wal); if (k < 2 && (a == 8 || b == 8) && Math.abs(o - 36) < 4) w.fill(x, F + 1, F + 9, z, AIR); return; }
            if (k < 2) { double d = Math.max(Math.abs(a - 36), Math.abs(b - 36)); boolean pool = Math.abs(a - 36) <= 17 && Math.abs(b - 36) <= 12; if (pool) { w.fill(x, F - 6, F, z, WATER); w.set(x, F - 7, z, fm(a, 9) == 4 && fm(b, 9) == 4 ? v(Blocks.SEA_LANTERN) : tile); } else if (d > 21 && fm(a, 10) == 6 && fm(b, 10) == 6) w.fill(x, F + 1, F + H, z, QUARTZ); if (fm(a, 7) == 0) w.set(x, F + H - 1, z, v(Blocks.STRIPPED_BIRCH_LOG)); if (fm(a, 14) == 8 && fm(b, 14) == 8) { w.set(x, F + H - 1, z, v(Blocks.PEARLESCENT_FROGLIGHT)); w.set(x, F + 7, z, glow(13)); } if (!pool && Math.abs(a - 36) == 19 && fm(b, 8) == 0) w.set(x, F + 1, z, seat("seat_wood", a > 36 ? WEST : EAST)); if (k == 1 && b == 12 && a > 28 && a < 44) w.set(x, F + 1, z, v(Blocks.DARK_OAK_PLANKS)); if (k == 1 && b == 9 && a == 36) { exit(w, x, F + 1, z, "white"); w.set(x, F + 3, z, m("melting_door")); } if (k == 0 && b == 10 && a == 14) w.set(x, F + 1, z, m("vending_machine_old")); return; }
            // 客房與沒有食物的餐廳
            int i = fm(a - 9, 18), j = fm(b - 9, 27); w.set(x, F, z, mod(ModBlocks.HOTEL_CARPET)); w.fill(x, F + 9, F + H, z, v(Blocks.SMOOTH_SANDSTONE)); if (i == 17 || j == 26) { w.fill(x, F + 1, F + 9, z, tile); if (i == 17 && j == 13 || j == 26 && i == 8) w.fill(x, F + 1, F + 4, z, AIR); return; } if (i == 8 && j == 8) { w.set(x, F + 9, z, LAMP); w.set(x, F + 5, z, glow(11)); } if (i > 2 && i < 6 && j > 1 && j < 6) w.set(x, F + 1, z, i == 3 ? WHITE : v(Blocks.GREEN_WOOL)); if (i == 14 && j < 5 && j > 1) w.set(x, F + 1, z, v(Blocks.DARK_OAK_PLANKS));
        }
    }

    /** 監羈位面：先別出聲。等那個綠色的方框亮起來，跑。 */
    static final class L234 extends Kit3 {
        static final int P = 320;
        L234() { super("level_234"); }
        static int zone(long seed, int x, int z) { return Math.min(3, (int) (nn(seed, x, z, 110, 3511) * 5.6 - 0.8)); }
        static int ground(long seed, int x, int z) { return F + 8 + (int) (nn(seed, x, z, 50, 3512) * 7); }
        static double path(long seed, int x, int z) { return Math.abs(fm(z, P) - 160 - (nn(seed, x, 5, 60, 3513) - 0.5) * 50); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 100; int sz = fd(z, P) * P + 160 + (int) ((nn(seed, sx, 5, 60, 3513) - 0.5) * 50); return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), k = zone(seed, x, z), a = fm(x, P), pz = fd(z, P) * P; double t = path(seed, x, z); boolean woods = t < 70 || k <= 0; BlockState topb = t < 2.6 ? v(Blocks.DIRT_PATH) : woods ? v(Blocks.PODZOL) : k == 1 ? v(Blocks.COARSE_DIRT) : k == 2 ? GRASS : v(Blocks.RED_SAND); boolean lake = t > 76 && nn(seed, x, z, 34, 3514) > 0.7; if (lake) { w.fill(x, 0, g - 3, z, MUD); w.fill(x, F, F + 5, z, MUD); w.fill(x, F + 6, F + 7, z, WATER); return; } terr(w, x, z, g, topb, DIRT);
            // 傳送門：發著光的正方形框架
            int px = 240, cz = pz + 160 + (int) ((nn(seed, fd(x, P) * P + px, 5, 60, 3513) - 0.5) * 50), gy = ground(seed, fd(x, P) * P + px, cz), q = z - cz; if (a == px && Math.abs(q) <= 5) { w.fill(x, gy + 1, gy + 11, z, Math.abs(q) == 5 ? mod(ModBlocks.NEON_GREEN) : m("green_portal")); w.set(x, gy + 11, z, mod(ModBlocks.NEON_GREEN)); w.set(x, gy, z, mod(ModBlocks.NEON_GREEN)); return; } if (Math.abs(a - px) < 9 && Math.abs(q) < 9) return;
            // 看不穿的重玻璃穹頂。敲它，會有東西回應
            int cx = fd(x, 150), dz = fd(z, 150); double d = Math.hypot(fm(x, 150) - 75, fm(z, 150) - 75), R = 13 + ri(seed, cx, dz, 3515, 9); int cy = ground(seed, cx * 150 + 75, dz * 150 + 75); if (d < R && path(seed, cx * 150 + 75, dz * 150 + 75) > 45) { int up = (int) Math.sqrt(R * R - d * d); w.fill(x, g + 1, cy + up, z, d > R - 2 || true ? v(Blocks.TINTED_GLASS) : AIR); if (up > 3) w.fill(x, g + 1, cy + up - 3, z, AIR); return; }
            // 三種繩結：長繩梯、繩橋、渡口
            int kx = fm(x, 210), kz = fm(z, 210), kk = ri(seed, fd(x, 210), fd(z, 210), 3516, 3); if (Math.abs(kx - 30) < 4 && Math.abs(kz - 20) < 4) { w.fill(x, F, g + 9, z, AIR); w.fill(x, 0, F, z, STONE); if (kk == 0) { w.set(x, g, z, v(Blocks.SPRUCE_PLANKS)); if (kx == 30 && kz == 20) w.set(x, g, z, m("knot_ladder")); } else if (kk == 1) { w.set(x, g, z, Math.abs(kz - 20) < 2 ? m("knot_bridge") : AIR); } else { w.fill(x, F, g - 1, z, WATER); w.set(x, g - 1, z, m("knot_ferry")); } return; }
            if (Outdoor2.tree(w, x, z, g, 9, 19, 0.85, Blocks.DARK_OAK_LOG, u(seed, fd(x, 27), fd(z, 27), 3517) < 0.4 ? AIR : leaf(Blocks.DARK_OAK_LEAVES), seed, 3518, (s, u2) -> path(seed, s, u2) < 70 && path(seed, s, u2) > 5 || zone(seed, s, u2) <= 1 && path(seed, s, u2) > 5 && !(fm(s, 210) < 40 && fm(u2, 210) < 32) ? ground(seed, s, u2) : -40)) return; double r = u(seed, x, z, 3519); if (t > 3 && r < 0.18) w.set(x, g + 1, z, v(k == 2 && !woods ? Blocks.SWEET_BERRY_BUSH : k == 3 ? Blocks.DEAD_BUSH : woods ? Blocks.FERN : Blocks.DEAD_BUSH));
        }
    }

    /** 永無止境的蹦床樂園：發霉的綠牆黃牆紫牆。貼著「生日快樂」的門，不要開。 */
    static final class L235 extends Kit3 {
        static final int C = 60;
        static final Block[] WL = {Blocks.LIME_TERRACOTTA, Blocks.YELLOW_CONCRETE, Blocks.PURPLE_CONCRETE};
        L235() { super("level_235"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 3, F + 5, fd(z, C) * C + 3); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), k = Math.floorMod(h(seed, cx, cz, 3521), 6), H = 27; BlockState wl = v(WL[Math.floorMod(h(seed, cx, cz, 3522), 3)]); w.fill(x, F - 4, F, z, STONE); w.fill(x, F + H, F + H + 1, z, BLACK); boolean walk = a < 7 || b < 7;
            if (walk) { w.fill(x, F + 1, F + 4, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (a < 7 && b < 7 && a == 3 && b == 3 || a == 3 && fm(b, 14) == 0 || b == 3 && fm(a, 14) == 0) { w.set(x, F + H, z, LAMP); w.set(x, F + 10, z, glow(13)); } return; }
            boolean e = a == 7 || b == 7 || a == C - 1 || b == C - 1; int o = a == 7 || a == C - 1 ? b : a; if (k == 0) { // 生日派對
                w.fill(x, F + 1, F + 4, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (e) { w.fill(x, F + 5, F + H, z, wl); if ((a == 7 || b == 7) && Math.abs(o - 33) < 2) { w.fill(x, F + 5, F + 7, z, v(Blocks.LIME_STAINED_GLASS)); if (o == 33) w.set(x, F + 8, z, m("birthday_sign")); if (o == 33) w.fill(x, F + 5, F + 6, z, AIR); } return; } if (fm(a, 14) >= 5 && fm(a, 14) <= 6 && b > 14 && b < 52) w.set(x, F + 5, z, m("table_party")); else if ((fm(a, 14) == 4 || fm(a, 14) == 7) && fm(b, 3) == 0 && b > 14 && b < 52) w.set(x, F + 5, z, seat("seat_party", fm(a, 14) == 4 ? EAST : WEST)); if (u(seed, x, z, 3523) < 0.01) w.chest(x, F + 5, z, S, h(seed, x, z, 3524)); if (fm(a, 14) == 5 && fm(b, 14) == 5) w.set(x, F + 9, z, glow(10)); return; }
            if (k == 1) { w.fill(x, F + 1, F + 4, z, mod(ModBlocks.WET_CONCRETE)); if (e) { w.fill(x, F + 5, F + H, z, mod(ModBlocks.WET_CONCRETE)); if (Math.abs(o - 33) < 2) w.fill(x, F + 5, F + 8, z, AIR); } else if (a == 33 && b == 33) w.set(x, F + 9, z, glow(5)); return; }       // 安全區
            int i = fm(a - 7, 8), j = fm(b - 7, 8); boolean pad = i == 0 || j == 0 || e; int ti = fd(a - 7, 8), tj = fd(b - 7, 8); double q = u(seed, cx * 10L + ti, cz * 10L + tj, 3525); if (pad) { w.fill(x, F + 1, F + 4, z, v(ti % 2 == tj % 2 ? Blocks.LIME_WOOL : Blocks.YELLOW_WOOL)); if (e && fm(o, 17) == 0) w.fill(x, F + 5, F + H, z, wl); } else { boolean ring = i == 1 || i == 7 || j == 1 || j == 7; if (q < 0.08) { w.set(x, F + 4, z, m("bare_trampoline")); } else w.set(x, F + 4, z, ring ? BLACK : m("trampoline")); if (q > 0.9 && !ring) w.set(x, F + 4, z, AIR); }
            if (k == 3 && b == C - 1) { w.fill(x, F + 5, F + H - 6, z, wl); if (a == 33) exit(w, x, F + 5, z, "metal"); if (a == 33) w.set(x, F + 8, z, SIGN); if (a == 28 || a == 38) w.set(x, F + 5, z, m("vending_machine_old")); } if (k == 4 && a == C - 1) w.fill(x, F + 5, F + 14, z, wl); if (fm(a, 16) == 11 && fm(b, 16) == 11) { w.set(x, F + H, z, LAMP); w.set(x, F + 10, z, glow(12)); }
        }
    }

    /** 相伴城鎮：紅土上的鐵路小鎮。小鎮變得越真，你就變得越淡。 */
    static final class L237 extends Kit3 {
        static final int P = 340;
        static final House COT = new House(22, 14, 1, 6, WHITE, v(Blocks.WHITE_TERRACOTTA), v(Blocks.LIGHT_GRAY_CONCRETE), PANE, LANTERN, "living", "bed", "kitchen", "empty");
        L237() { super("level_237"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 170, F + 3, fd(z, P) * P + 16); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 170, b = fm(z, P) - 10, aa = Math.abs(a); w.fill(x, 0, F - 4, z, STONE); w.fill(x, F - 3, F - 1, z, v(Blocks.RED_SANDSTONE)); w.set(x, F, z, nn(seed, x, z, 20, 3531) > 0.6 ? v(Blocks.COARSE_DIRT) : v(Blocks.RED_SAND));
            if (b >= -5 && b <= 1) { w.set(x, F, z, GRAVEL); if (b == -2) w.set(x, F + 1, z, m("rail_iron")); if (fm(x, 3) == 0 && b >= -4 && b <= 0 && b != -2) w.set(x, F, z, v(Blocks.DARK_OAK_PLANKS)); if (aa <= 34 && b >= -4 && b <= 0) train(w, x, z, a, b + 2); if (b != -3 && b != -1) return; w.set(x, F + 1, z, aa <= 34 ? v(Blocks.POLISHED_ANDESITE) : m("rail_iron")); return; }
            if (b >= 2 && b <= 9 && aa < 46) { w.fill(x, F + 1, F + 2, z, m("rotten_planks")); if (b == 9 && fm(a, 7) == 0) w.fill(x, F + 3, F + 7, z, v(Blocks.STRIPPED_SPRUCE_LOG)); if (b >= 4) w.set(x, F + 8, z, v(Blocks.LIGHT_GRAY_CONCRETE)); if (b == 8 && aa > 14 && fm(a, 8) < 3) w.set(x, F + 3, z, seat("seat_wood", N)); if (b == 9 && aa <= 4) w.fill(x, F + 5, F + 6, z, m("campbellville_sign")); return; }
            if (b >= 10 && b <= 11 && aa < 5) { w.set(x, F + (b == 10 ? 2 : 1), z, half(Blocks.SPRUCE_SLAB, false)); if (b == 10) w.set(x, F + 1, z, m("rotten_planks")); return; }
            boolean main = b > 14 && b < 24, cross = fm(a + 170, 56) < 7; if (b > 14 && b < 220 && (main || cross) && aa < 165) { w.set(x, F, z, main ? mod(ModBlocks.ASPHALT) : v(Blocks.PACKED_MUD)); if (main && fm(a, 40) == 20 && b == 23) { w.fill(x, F + 1, F + 12, z, v(Blocks.STRIPPED_SPRUCE_LOG)); } if (b == 23 && Math.abs(fm(a, 40) - 20) <= 2 && fm(a, 40) != 20) w.set(x, F + 11, z, v(Blocks.SPRUCE_PLANKS)); return; }
            if (b >= 26 && b < 200 && aa < 165) { int i = fm(a + 170, 56) - 18, j = fm(b - 26, 44) - 8, cx = fd(a + 170, 56), cz = fd(b - 26, 44); if (cx == 2 && cz == 2) { boolean pool = i >= 0 && i < 22 && j >= 0 && j < 12; if (pool) { boolean e = i == 0 || i == 21 || j == 0 || j == 11; w.fill(x, F + 1, F + 4, z, e ? BRICK : WATER); w.set(x, F, z, QUARTZ); } else if (i == 22 && j == 5) w.fill(x, F + 1, F + 4, z, ladder(EAST)); return; } if (u(seed, fd(x, P) * 9L + cx, cz, 3532) < 0.8 && house(w, x, z, i, j, F, COT, null, h(seed, cx, cz, 3533))) return; if (j == -5 && i > -6 && i < 30) w.fill(x, F + 1, F + 1 + fm(i, 2), z, v(Blocks.BIRCH_FENCE)); }
            if (u(seed, x, z, 3534) < 0.004) w.set(x, F + 1, z, v(Blocks.DEAD_BUSH));
        }
        /** 停在月台邊的列車。司機要看得見你，才會讓你上車。 */
        void train(Writer w, int x, int z, int a, int q) { int aa = Math.abs(a); if (q == 2) { for (int y = F + 2; y <= F + 7; y++) w.set(x, y, z, y == F + 5 && fm(a, 5) > 1 ? GLASS : m("train_side")); if (Math.abs(fm(a, 20) - 10) <= 1) w.fill(x, F + 3, F + 5, z, AIR); } else if (q == -2) { for (int y = F + 2; y <= F + 7; y++) w.set(x, y, z, y == F + 5 && fm(a, 5) > 1 ? GLASS : m("train_side")); } else { w.set(x, F + 2, z, m("train_seat")); w.fill(x, F + 3, F + 6, z, aa == 34 ? m("train_side") : AIR); w.set(x, F + 7, z, v(Blocks.IRON_BLOCK)); if (q == -1 && fm(a, 5) > 2 && aa < 33) w.set(x, F + 3, z, seat("seat_green", N)); if (q == 0 && fm(a, 12) == 6) w.set(x, F + 6, z, glow(11)); } }
    }

    private TwoHundreds3() {}
}
