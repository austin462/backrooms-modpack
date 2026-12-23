package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 239–250。 */
final class TwoHundreds4 {
    /** 出口異常：到處都是紅色的「出口」，沒有一個是真的。 */
    static final class L239 extends Kit3 {
        static final int C = 46;
        final BlockState tar = m("tar_wall");
        L239() { super("level_239"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 23, F + 1, fd(z, C) * C + 23); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 23, b = fm(z, C) - 23, aa = Math.abs(a), ab = Math.abs(b), hw = 10 + ri(seed, cx, cz, 3601, 10), hd = 10 + ri(seed, cx, cz, 3602, 10), H = 9 + ri(seed, cx, cz, 3603, 16); boolean room = aa <= hw && ab <= hd, cor = ab <= 2 && a > -24 || aa <= 2; w.fill(x, F - 3, F + 30, z, tar); w.set(x, F, z, room ? m("patterned_metal") : v(Blocks.POLISHED_BLACKSTONE)); if (!room && !cor) return; int up = room ? H : 6; w.fill(x, F + 1, F + up, z, AIR);
            int s = ri(seed, cx, cz, 3604, 4); if (room && (aa == hw || ab == hd)) { int o = aa == hw ? b : a; if (Math.abs(o) > 2) { boolean glass = s == 0 && Math.abs(o) < hw - 1 && Math.abs(o) > 3; w.fill(x, F + 1, F + up, z, tar); if (glass) { w.fill(x, F + 2, F + 5, z, GLASS); if (o == 6) w.set(x, F + 3, z, m("flicker_shop")); } } else if (o == 0) { w.fill(x, F + 5, F + up, z, tar); w.set(x, F + 5, z, SIGN); } else w.fill(x, F + 5, F + up, z, tar); return; }
            if (room && aa > 3 && ab > 3) { int i = fm(a, 7), j = fm(b, 5); if (i > 1 && i < 6 && j == 2) w.set(x, F + 1, z, v(Blocks.POLISHED_BLACKSTONE)); else if (i > 1 && i < 6 && (j == 0 || j == 4)) w.set(x, F + 1, z, half(Blocks.POLISHED_BLACKSTONE_SLAB, false)); } if (!room && (aa == 0 && fm(b, 17) == 0 || ab == 0 && fm(a, 17) == 0)) { w.set(x, F + 6, z, SIGN); w.set(x, F + 3, z, glow(3)); } if (room && s == 1 && a == hw - 1 && ab < 6 && ab > 3) w.fill(x, F + 3, F + 5, z, m("night_window"));
        }
    }

    /** 洛特卡湖：只有小孩進得來的湖。水面底下有一雙眼睛，牠沒有惡意。 */
    static final class L240 extends Kit3 {
        static final int P = 460;
        L240() { super("level_240"); }
        static double lake(long seed, int x, int z) { return Math.hypot((fm(x, P) - 230) * 0.8, fm(z, P) - 230) + (nn(seed, x, z, 40, 3611) - 0.5) * 50; }
        static int ground(long seed, int x, int z) { double r = lake(seed, x, z); return (int) (r < 100 ? F + 8 - (100 - r) * 0.24 : F + 8 + Math.min(1, (r - 100) / 60) * (nn(seed, x, z, 50, 3612) * 26 + 1)); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 230, sz = fd(z, P) * P + 230; for (int i = 100; i < 170; i++) if (lake(seed, sx, sz + i) > 106) return at(sx, ground(seed, sx, sz + i) + 1, sz + i); return at(sx, F + 20, sz + 160); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), a = fm(x, P) - 230, b = fm(z, P) - 230, WL = F + 7; double r = lake(seed, x, z); terr(w, x, z, g, g < WL ? MUD : r < 106 ? SAND : GRASS, DIRT); if (g < WL) { w.fill(x, g + 1, WL, z, WATER); double e = Math.min(Math.hypot(a - 5, b), Math.hypot(a + 5, b)); if (e < 1.6) w.set(x, WL - 2, z, m("lake_eye")); }
            if (Math.abs(a) <= 1 && b > 50 && r < 112) { w.set(x, WL + 1, z, v(Blocks.SPRUCE_PLANKS)); if (Math.abs(a) == 1 && fm(b, 6) == 0) w.fill(x, WL - 8, WL + 2, z, v(Blocks.SPRUCE_LOG)); if (b == 51 && a == 0) w.set(x, WL + 2, z, LANTERN); return; }
            // 營地：帳篷、營火，大孩子照顧小孩子
            int i = fm(x, 58) - 29, j = fm(z, 58) - 29, cx = fd(x, 58), cz = fd(z, 58); double cr = lake(seed, cx * 58 + 29, cz * 58 + 29); if (cr > 116 && cr < 176) { int gy = ground(seed, cx * 58 + 29, cz * 58 + 29); int k = ri(seed, cx, cz, 3613, 3); double d = Math.hypot(i, j); if (d < 15) { w.fill(x, Math.min(g, gy), gy, z, DIRT); w.set(x, gy, z, d < 3 ? GRAVEL : GRASS); w.fill(x, gy + 1, gy + 24, z, AIR); if (d < 1) w.set(x, gy + 1, z, v(Blocks.CAMPFIRE)); if (d < 1) w.set(x, gy + 6, z, glow(12)); if (Math.abs(d - 4) < 0.6 && fm(i + j, 3) == 0) w.set(x, gy + 1, z, v(Blocks.STRIPPED_SPRUCE_LOG)); int p = Math.abs(i) - 9, q = j; if (Math.abs(p) <= 3 && Math.abs(q) <= 4) { int hh = 4 - Math.abs(p); w.set(x, gy + hh, z, v(new Block[]{Blocks.ORANGE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.RED_WOOL}[k])); if (Math.abs(p) == 3) w.set(x, gy + 1, z, v(new Block[]{Blocks.ORANGE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.RED_WOOL}[k])); if (q == 4 && Math.abs(p) == 1) w.fill(x, gy + 1, gy + hh, z, WHITE); if (p == 0 && q == -1) w.set(x, gy + 1, z, v(Blocks.WHITE_WOOL)); } if (k == 0 && i == 0 && j == -11) exit(w, x, gy + 1, z, "white"); if (k == 0 && Math.abs(i) == 1 && j == -11) w.fill(x, gy + 1, gy + 3, z, m("stickman_frame")); return; } }
            if (Outdoor2.tree(w, x, z, g, 10, 24, 0.75, Blocks.SPRUCE_LOG, leaf(Blocks.SPRUCE_LEAVES), seed, 3614, (s, t) -> { int I = fm(s, 58) - 29, J = fm(t, 58) - 29; double c = lake(seed, fd(s, 58) * 58 + 29, fd(t, 58) * 58 + 29); return lake(seed, s, t) < 116 || c > 116 && c < 176 && Math.hypot(I, J) < 19 ? -40 : ground(seed, s, t); })) return; double q = u(seed, x, z, 3615); if (g >= WL && q < 0.35) w.set(x, g + 1, z, v(q < 0.02 ? Blocks.OXEYE_DAISY : q < 0.04 ? Blocks.POPPY : Blocks.SHORT_GRASS)); else if (g < WL && g > WL - 3 && q < 0.2) w.fill(x, WL + 1, WL + 2, z, v(Blocks.SUGAR_CANE));
        }
    }

    /** 所有狗狗的去處：領養中心、收容所，和右邊那扇門後面的墓園。 */
    static final class L241 extends Kit3 {
        static final int P = 180;
        L241() { super("level_241"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 45, F + 1, fd(z, 60) * 60 + 5); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P), b = fm(z, 60), H = 14; if (a >= 100) { grave(w, x, z, a - 100, seed); return; } boolean dark = a >= 54; w.fill(x, F - 3, F - 1, z, STONE); BlockState wl = dark ? mod(ModBlocks.WET_CONCRETE) : WHITE; w.set(x, F, z, u(seed, x, z, 3621) < 0.05 ? m("mud_paws") : dark ? mod(ModBlocks.CONCRETE_FLOOR) : v(Blocks.SMOOTH_SANDSTONE)); w.fill(x, F + H, F + H + 1, z, dark ? mod(ModBlocks.WET_CONCRETE) : mod(ModBlocks.CEILING_TILE));
            if (a == 0 || a == 99 || a == 54) { w.fill(x, F + 1, F + H, z, wl); if (b >= 4 && b <= 6) w.fill(x, F + 1, F + 5, z, AIR); if (a == 0 && b == 5) { exit(w, x, F + 1, z, "glass"); w.set(x, F + 4, z, SIGN); } return; } if (b < 10) { if (b == 4 && fm(a, 7) == 3) { if (!dark || fm(a, 21) == 3) { w.set(x, F + H, z, LAMP); w.set(x, F + 5, z, glow(dark ? 8 : 15)); } } if (b == 9 && !dark && fm(a, 18) == 2) w.fill(x, F + 1, F + 1, z, seat("seat_wood", N)); if (b == 0 && fm(a, 18) > 12) w.fill(x, F + 5, F + 9, z, GLASS); return; }
            int i = fm(a, 9), j = b - 10, row = j / 25, q = j % 25; if (q >= 9 && q < 16) { if (fm(a, dark ? 18 : 9) == 5 && q == 12) { w.set(x, F + H, z, dark ? BULB : LAMP); w.set(x, F + 5, z, glow(dark ? 7 : 15)); } return; } boolean front = q == 8 || q == 16; if (i == 0) { w.fill(x, F + 1, F + 7, z, wl); return; } if (front) { w.fill(x, F + 1, F + 6, z, IRON); if (i == 5) w.fill(x, F + 1, F + 2, z, AIR); w.set(x, F + 7, z, v(Blocks.IRON_BLOCK)); return; } if (q == 0 || q == 24) { w.fill(x, F + 1, F + H, z, wl); return; }
            if (i == 2 && (q == 6 || q == 18)) w.set(x, F + 1, z, v(Blocks.HEAVY_CORE)); if ((i == 6 || i == 7) && (q == 3 || q == 21)) w.set(x, F + 1, z, v(dark ? Blocks.BROWN_CARPET : ri(seed, fd(x, 9), fd(z, 12), 3622, 2) == 0 ? Blocks.RED_CARPET : Blocks.LIGHT_BLUE_CARPET));
        }
        void grave(Writer w, int x, int z, int a, long seed) {
            w.fill(x, F - 5, F - 1, z, DIRT); boolean edge = a == 0 || a == 79; w.set(x, F, z, GRASS); int b = fm(z, 60); if (edge) { if (b < 4 || b > 6) w.fill(x, F + 1, F + 6, z, leaf(Blocks.OAK_LEAVES)); else w.set(x, F, z, GRAVEL); return; } int i = fm(a, 13), j = fm(z, 11); if (i < 2 || b > 2 && b < 8) { w.set(x, F, z, GRAVEL); return; } if (i == 6 && j == 2) { w.fill(x, F + 1, F + 2, z, m("pet_grave")); return; } if (i > 4 && i < 8 && j > 2 && j < 7) { boolean in = i == 6 && j > 3 && j < 6; w.set(x, F, z, in ? v(Blocks.COARSE_DIRT) : v(Blocks.CALCITE)); if (in) w.set(x, F + 1, z, pick(seed, x, z, 3623, Blocks.POPPY, Blocks.PINK_TULIP, Blocks.ORANGE_TULIP, Blocks.OXEYE_DAISY)); return; } if (Outdoor2.tree(w, x, z, F, 26, 13, 0.6, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 3624, (s, t) -> { int A = fm(s, P) - 100; return A > 6 && A < 73 && fm(A, 13) > 9 && fm(t, 60) > 12 ? F : -40; })) return; if (u(seed, x, z, 3625) < 0.15) w.set(x, F + 1, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 朽爛之野：地面是活的肉。塔從肉裡長出來，越往上越像石頭。 */
    static final class L242 extends Kit3 {
        static final int P = 380;
        L242() { super("level_242"); }
        static int ground(long seed, int x, int z) { double warp = nn(seed, x, z, 40, 3631) * 9; return F + 10 + (int) (Math.abs(Math.sin((x + z * 0.4) / 13.0 + warp)) * 11 + nn(seed, x, z, 80, 3632) * 28); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z); double vein = Math.abs(nn(seed, x, z, 9, 3633) - 0.5); BlockState fl = vein < 0.035 ? m("rot_vein") : nn(seed, x, z, 15, 3634) > 0.55 ? m("rot_flesh") : m("flesh"); w.fill(x, 0, g - 1, z, m("rot_flesh")); w.set(x, g, z, fl);
            int cx = fd(x, 95), cz = fd(z, 95), i = fm(x, 95) - 47, j = fm(z, 95) - 47, gy = ground(seed, cx * 95 + 47, cz * 95 + 47), k = ri(seed, cx, cz, 3635, 5), a = fm(x, P) - 190, b = fm(z, P) - 190; if (Math.max(Math.abs(a), Math.abs(b)) < 46) { castle(w, x, z, a, b, ground(seed, fd(x, P) * P + 190, fd(z, P) * P + 190), g, seed); return; } double d = Math.hypot(i, j); int H = 70 + ri(seed, cx, cz, 3636, 50); if (Math.max(Math.abs(fm(cx * 95 + 47, P) - 190), Math.abs(fm(cz * 95 + 47, P) - 190)) < 70) return;
            if (k < 2) { double rr = 11; if (d < rr + 5) for (int y = 0; y < H; y++) { double r = 7 + 9 * Math.pow(1 - y / (double) H, 3) + Math.sin(y / 5.0 + Math.atan2(j, i) * 3) * 0.7 * (1 - y / (double) H); if (d < r) { boolean in = d < r - 2.4 && y > 1; BlockState m = y < H * 0.35 ? m("rot_flesh") : y < H * 0.7 ? nn(seed, x + y, z - y, 5, 3637) > 0.5 ? m("rot_flesh") : v(Blocks.BLACKSTONE) : v(Blocks.POLISHED_BLACKSTONE_BRICKS); if (y > 4 && fm(y, 14) < 4 && in == false && (Math.abs(i) <= 1 || Math.abs(j) <= 1) && y > H * 0.35) m = AIR; w.set(x, gy + y, z, in ? AIR : m); if (y < 6 && Math.abs(i) <= 1 && j > 0) w.set(x, gy + y, z, y < 1 ? fl : AIR); } } if (d < 1) w.fill(x, gy + H, gy + H + 22, z, IRON); return; }
            if (k == 2 && Math.abs(i) <= 9 && Math.abs(j) <= 7) { boolean e = Math.abs(i) == 9 || Math.abs(j) == 7; int hh = 9 + (7 - Math.abs(j)); w.fill(x, gy + 1, gy + 16, z, AIR); w.fill(x, Math.min(g, gy), gy, z, m("rot_flesh")); if (e) w.fill(x, gy + 1, gy + Math.min(hh, 9), z, v(Blocks.CRIMSON_HYPHAE)); w.set(x, gy + hh, z, m("rot_flesh")); if (j == 7 && Math.abs(i) <= 1) w.fill(x, gy + 1, gy + 4, z, AIR); if (i == 0 && j == 0) w.set(x, gy + 5, z, glow(5)); return; }
            if (fm(x + z, 31) < 2 && u(seed, fd(x + z, 31), fd(x - z, 44), 3638) < 0.4) { int t = fm(x - z, 44) - 22; if (Math.abs(t) < 12) w.fill(x, g, g + 16 - t * t / 9, z, v(Blocks.BONE_BLOCK)); } if (fm(x, 25) == 3 && fm(z, 25) == 3) w.set(x, g + 4, z, glow(5));
        }
        void castle(Writer w, int x, int z, int a, int b, int gy, int g, long seed) {
            int aa = Math.abs(a), ab = Math.abs(b); BlockState br = v(Blocks.POLISHED_BLACKSTONE_BRICKS); w.fill(x, Math.min(g, gy), gy, z, m("rot_flesh")); if (g > gy) w.fill(x, gy + 1, g + 1, z, AIR); double t = Math.hypot(aa - 34, ab - 34); if (t < 9) { int H = 58; w.fill(x, gy + 1, gy + H, z, t > 6.5 ? br : AIR); if (t <= 6.5) w.set(x, gy + H, z, br); if (t > 6.5 && fm(aa + ab, 3) == 0) w.fill(x, gy + H, gy + H + 3, z, br); return; } if (aa > 36 || ab > 36) return; w.set(x, gy, z, br); if (aa >= 33 || ab >= 33) { w.fill(x, gy + 1, gy + 26 + (fm(a + b, 4) < 2 ? 3 : 0), z, br); int d = gothic(a, 5, 8); if (b > 0 && d > 0 && ab >= 33) w.fill(x, gy + 1, gy + d, z, AIR); return; }
            boolean keep = aa <= 20 && ab <= 20; if (keep) { boolean e = aa >= 19 || ab >= 19; int H = 66; if (e) { w.fill(x, gy + 1, gy + H, z, br); int o = aa >= 19 ? b : a, d = gothic(o, 3, 7); if (b > 0 && ab >= 19 && d > 0) w.fill(x, gy + 1, gy + d, z, AIR); int s = gothic(fm(o + 20, 10) - 5, 2, 30); if (s > 0) w.fill(x, gy + 22, gy + s, z, v(Blocks.RED_STAINED_GLASS)); } else { w.fill(x, gy + 1, gy + H - 6, z, AIR); w.fill(x, gy + H - 6, gy + H, z, m("rot_flesh")); if (fm(aa, 12) == 11 && fm(ab, 12) == 11) w.fill(x, gy + 1, gy + H - 6, z, br); if (a == 0 && b == -17) exit(w, x, gy + 1, z, "metal"); if (aa <= 2 && b > -15) w.set(x, gy + 1, z, v(Blocks.RED_CARPET)); if (fm(a, 12) == 5 && fm(b, 12) == 5) w.set(x, gy + 5, z, glow(8)); } } else if (fm(a, 17) == 3 && fm(b, 17) == 3) w.set(x, gy + 5, z, glow(6));
        }
    }

    /** 空無：照紙條上的步驟做，就會來到這裡。理論上。 */
    static final class L243 extends Kit3 {
        L243() { super("level_243"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, 160) * 160 + 80, F + 1, fd(z, 160) * 160 + 86); }
        @Override public void column(Writer w, int x, int z, long seed) {
            w.fill(x, F - 3, F, z, BLACK); int a = fm(x, 160) - 80, b = fm(z, 160) - 80; if (a == 0 && b == 0) { w.fill(x, F + 1, F + 7, z, IRON); w.set(x, F + 2, z, m("pinned_note")); w.set(x, F + 8, z, LANTERN); } if (a == 1 && b == 0) w.set(x, F + 5, z, glow(12)); if (u(seed, x, z, 3641) < 0.0004) w.set(x, F, z, m("crumpled_note")); if (Math.abs(a - 52) <= 1 && b == 40) w.fill(x, F + 1, F + 3, z, a == 52 ? m("sealed_door") : v(Blocks.DARK_OAK_PLANKS));
        }
    }

    /** Monsignor 之幻象：這間美術館知道你在。畫在你沒看的時候換位置。 */
    static final class L244 extends Kit3 {
        static final int C = 40;
        static final Block[] ART = {Blocks.RED_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.BLACK_CONCRETE, Blocks.ORANGE_CONCRETE, Blocks.CYAN_CONCRETE, Blocks.WHITE_CONCRETE, Blocks.PINK_CONCRETE};
        L244() { super("level_244"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 6, F + 1, fd(z, C) * C + 6); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), k = Math.floorMod(h(seed, cx, cz, 3651), 5), H = 22; BlockState wood = m("gallery_floor"); w.fill(x, F - 3, F, z, wood); w.fill(x, F + H, F + H + 1, z, WHITE); boolean e = a == 0 || b == 0; int o = a == 0 ? b : a;
            if (e) { w.fill(x, F + 1, F + H, z, WHITE); boolean open = u(seed, cx * 2L + (a == 0 ? 1 : 0), cz, 3652) < 0.72; if (open && o >= 5 && o <= 9 && !(a == 0 && b == 0)) { w.fill(x, F + 1, F + 8, z, AIR); return; } int p = fm(o - 12, 12), id = fd(o - 12, 12); if (o >= 12 && o < 38 && p < 9 && u(seed, cx * 9L + id, cz * 2L + (a == 0 ? 1 : 0), 3653) < 0.8) { for (int y = 4; y <= 12; y++) { boolean fr = p == 0 || p == 8 || y == 4 || y == 12; long s = h(seed, cx * 9L + id, cz * 2L + (a == 0 ? 1 : 0), 3654); int t = fr ? 0 : fm((int) ((p + s % 5) / 3) * 3 + (int) ((y + (s >> 6) % 4) / 3) * 5 + (p * y > 18 + (s >> 10) % 20 ? 1 : 0) + (int) (s >> 14 & 7), ART.length); w.set(x, F + y, z, fr ? v(Blocks.DARK_OAK_PLANKS) : v(ART[t])); } } return; }
            if (fm(a, 13) == 6 && fm(b, 13) == 6) { w.set(x, F + H, z, LAMP); w.set(x, F + 8, z, glow(14)); }
            if (k == 1) { int i = Math.abs(a - 22), j = Math.abs(b - 22); if (i <= 7 && j <= 7) { w.fill(x, 0, 250, z, AIR); if (i == 7 || j == 7) { w.fill(x, 0, F, z, wood); w.fill(x, F + H, 250, z, wood); w.set(x, F + 1, z, GLASS); } } }
            else if (k == 2) { double d = Math.hypot(a - 22, b - 22); if (d < 9) for (int y = 1; y < 18; y++) { double tw = y / 3.0, r = 2.2 + Math.sin(y / 2.5) * 1.1; if (Math.hypot(a - 22 - Math.cos(tw) * 4, b - 22 - Math.sin(tw) * 4) < r) w.set(x, F + y, z, v(Blocks.QUARTZ_BLOCK)); } }
            else if (k == 3) { int i = fm(a, 13) - 6, j = fm(b, 13) - 3; if (Math.abs(i) < 2 && Math.abs(j) < 2) { w.set(x, F + 1, z, v(Blocks.CALCITE)); int q = ri(seed, fd(x, 13), fd(z, 13), 3655, 3); if (q == 0) w.fill(x, F + 2, F + 3 + Math.abs(i * 2 + j) * 2, z, v(Blocks.COPPER_BLOCK)); else if (q == 1 && i == 0) w.fill(x, F + 2, F + 7 - j, z, v(Blocks.PURPUR_PILLAR)); else if (q == 2 && (i + j & 1) == 0) w.fill(x, F + 2, F + 5, z, v(Blocks.WARPED_WART_BLOCK)); } }
            else if (k == 4) { if (a == 38 && b == 20) { w.fill(x, F + 1, F + 3, z, WHITE); exit(w, x, F + 1, z, "white"); } }                                                            // 空無間
        }
    }

    /** 沉船之海：所有沒回到港口的船，都會漂到這裡，然後撞上去。 */
    static final class L245 extends Kit3 {
        static final int P = 260;
        L245() { super("level_245"); }
        static double isle(long seed, int x, int z) { int cx = fd(x, P), cz = fd(z, P); return Math.hypot(fm(x, P) - 130, fm(z, P) - 130) - 30 - ri(seed, cx, cz, 3661, 34) + (nn(seed, x, z, 26, 3662) - 0.5) * 46; }
        static int ground(long seed, int x, int z) { double d = isle(seed, x, z); return d > 0 ? (int) (F + 14 - Math.min(26, d * 0.7)) : (int) (F + 14 + Math.min(1, -d / 12) * (3 + Math.pow(nn(seed, x, z, 17, 3663), 1.5) * 44)); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 130, sz = fd(z, P) * P + 130; return at(sx + 9, ground(seed, sx + 9, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 16, cx = fd(x, P), cz = fd(z, P), a = fm(x, P) - 130, b = fm(z, P) - 130; int gy = ground(seed, cx * P + 130, cz * P + 130); double lr = Math.hypot(a, b); w.fill(x, 0, g, z, nn(seed, x, z, 7, 3664) > 0.6 ? v(Blocks.COBBLED_DEEPSLATE) : STONE); if (g < WL) w.fill(x, g + 1, WL, z, WATER); else if (g < WL + 3) w.set(x, g, z, GRAVEL);
            if (Math.floorMod(h(seed, cx, cz, 3665), 3) == 0 && lr < 6.5) { int H = 48; w.fill(x, Math.min(g, gy), gy, z, STONE); w.fill(x, gy + 1, gy + H, z, lr > 4.6 ? fm(gy, 1) == 0 && fm((int) lr, 9) >= 0 ? WHITE : WHITE : AIR); if (lr > 4.6) for (int y = 0; y < H; y += 12) w.fill(x, gy + 1 + y, gy + 6 + y, z, v(Blocks.RED_CONCRETE)); w.set(x, gy + H, z, v(Blocks.GRAY_CONCRETE)); if (lr < 2) w.fill(x, gy + H + 1, gy + H + 4, z, v(Blocks.OCHRE_FROGLIGHT)); if (lr > 5.4) w.set(x, gy + H + 1, z, IRON); if (lr < 4) w.set(x, gy + H + 7, z, v(Blocks.RED_CONCRETE)); if (a == 0 && b > 0 && lr > 4.6) w.fill(x, gy + 1, gy + 3, z, AIR); if (a == 0 && b == -4) w.fill(x, gy + 1, gy + H, z, ladder(S)); return; }
            // 船：八十到一百六十公尺，有些擱在礁石上，有些還漂著
            for (int s = 0; s < 6; s++) { int sx = ri(seed, cx * 7L + s, cz, 3666, 150) + 55, sz = ri(seed, cx * 7L + s, cz, 3667, 200) + 30; boolean al = Math.floorMod(h(seed, cx * 7L + s, cz, 3668), 2) == 0; int p = al ? fm(x, P) - sx : fm(z, P) - sz, q = al ? fm(z, P) - sz : fm(x, P) - sx, L = 28 + ri(seed, cx * 7L + s, cz, 3669, 24); if (al && (sx - L < 0 || sx + L >= P) || !al && (sz - L < 0 || sz + L >= P)) continue; if (Math.abs(p) > L) continue; double hw = (L / 5.0 + 1) * Math.sqrt(1 - Math.pow(p / (double) L, 4)); if (Math.abs(q) > hw) continue; int tilt = (int) (p * (u(seed, cx * 7L + s, cz, 3670) - 0.5) * 0.35) + (int) (q * (u(seed, cx * 7L + s, cz, 3671) - 0.5) * 0.8), dk = WL + 6 + tilt, kl = dk - 12 + (int) (Math.pow(Math.abs(p) / (double) L, 4) * 7); boolean e = Math.abs(q) > hw - 1.3; BlockState hull = nn(seed, x, z, 6, 3672) > 0.5 ? m("corrugated_rust") : v(Blocks.EXPOSED_COPPER); if (nn(seed, x, z, 9, 3673) > 0.8) hull = AIR; w.fill(x, kl, dk, z, e ? hull : AIR); if (kl < WL && !e && nn(seed, cx * 9, s * 50, 5, 3674) > 0.5) w.fill(x, kl, Math.min(WL, dk - 1), z, WATER); w.set(x, kl, z, m("corrugated_rust")); if (!e || true) w.set(x, dk, z, nn(seed, x, z, 5, 3675) > 0.72 ? AIR : v(Blocks.DARK_OAK_PLANKS)); if (e) w.set(x, dk + 1, z, IRON); int c = p + L / 2; if (Math.abs(c) < 7 && Math.abs(q) < hw - 2) { boolean ce = Math.abs(c) == 6 || Math.abs(q) > hw - 3.2; w.fill(x, dk + 1, dk + 9, z, ce ? WHITE : AIR); if (ce) { w.fill(x, dk + 6, dk + 7, z, BLACK); if (Math.abs(q) < 1) w.fill(x, dk + 1, dk + 3, z, AIR); } w.set(x, dk + 5, z, v(Blocks.SPRUCE_PLANKS)); w.set(x, dk + 10, z, WHITE); if (c == 0 && q == 0) w.fill(x, dk + 11, dk + 19, z, v(Blocks.RED_CONCRETE)); if (!ce && u(seed, x, z, 3676) < 0.04) w.chest(x, dk + 1, z, S, h(seed, x, z, 3677)); } else if (p == L / 3 && q == 0) w.fill(x, dk + 1, dk + 22, z, v(Blocks.SPRUCE_LOG)); return; }
        }
    }

    /** 恐龍巷：兩層石灰岩高原，像醉漢堆的蛋糕。只有晚上的巨石陣能離開。 */
    static final class L246 extends Kit3 {
        static final int P = 720;
        L246() { super("level_246"); }
        static double rad(long seed, int x, int z) { return Math.hypot(fm(x, P) - 360, (fm(z, P) - 360) * 1.1) + (nn(seed, x, z, 50, 3681) - 0.5) * 60; }
        static int ground(long seed, int x, int z) { double r = rad(seed, x, z); double n = nn(seed, x, z, 34, 3682) * 6; if (r > 300) return (int) (F + 8 - Math.min(18, (r - 300) * 0.4)); return (int) (r > 230 ? F + 10 + n * 0.5 : r > 226 ? F + 60 : r > 120 ? F + 72 + n : r > 116 ? F + 124 : F + 138 + (r > 44 ? n : 3)); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 360, ground(seed, fd(x, P) * P + 360, fd(z, P) * P + 360) + 1, fd(z, P) * P + 360); }

        @Override public void column(Writer w, int x, int z, long seed) {
            double r = rad(seed, x, z); int g = ground(seed, x, z), a = fm(x, P) - 360, b = fm(z, P) - 360; BlockState lime = nn(seed, x, z, 8, 3683) > 0.5 ? v(Blocks.CALCITE) : v(Blocks.SMOOTH_SANDSTONE); w.fill(x, 0, g - 1, z, lime); boolean cliff = r > 226 && r <= 230 || r > 116 && r <= 120; w.set(x, g, z, r > 296 ? SAND : cliff ? lime : GRASS); if (g < F + 7) w.fill(x, g + 1, F + 7, z, WATER);
            double ho = Math.hypot(a, b); if (ho < 34) { w.fill(x, g + 1, g + 2, z, AIR); double an = Math.toDegrees(Math.atan2(b, a)) + 360; int s = fm((int) an, 24); if (ho >= 25 && ho < 29) { if (s < 12) w.fill(x, g + 1, g + 13, z, m("henge_stone")); w.fill(x, g + 14, g + 16, z, nn(seed, a, b, 9, 3684) > 0.7 ? AIR : m("henge_stone")); } if (ho >= 13 && ho < 16.5 && fm((int) an, 72) < 26) w.fill(x, g + 1, g + 17, z, m("henge_stone")); return; }                             // 巨石陣 2.0
            // 藏在懸崖裡的人造階梯：從海邊一直走到最上層
            if (Math.abs(b) <= 3 && a > 40 && a < 290) { for (int s = 0; s < 2; s++) { int top = s == 0 ? 90 : 200, len = s == 0 ? 76 : 70, y0 = s == 0 ? F + 72 : F + 11, y1 = s == 0 ? F + 141 : F + 75; double t = (top + len - a) / (double) len; if (t < -0.12 || t > 1.12) continue; int y = (int) (y0 + Math.max(0, Math.min(1, t)) * (y1 - y0)); if (y < g + 2) { w.fill(x, y + 1, Math.min(y + 9, 250), z, AIR); w.set(x, y, z, v(Blocks.SMOOTH_SANDSTONE)); if (Math.abs(b) == 3) w.set(x, y + 1, z, v(Blocks.SANDSTONE_WALL)); if (b == 0 && fm(a, 10) == 0) w.set(x, y + 6, z, glow(12)); if (Math.abs(b) == 3 && fm(a, 10) == 0) w.set(x, y + 2, z, LANTERN); } } }
            if (Math.abs(b) <= 5 && a > 36) return; if (r < 226 && r > 122 || r < 114 && r > 46 || r > 232 && r < 290) { if (Outdoor2.tree(w, x, z, g, 15, 22, 0.55, Blocks.JUNGLE_LOG, leaf(Blocks.JUNGLE_LEAVES), seed, 3685, (p, q) -> { double d = rad(seed, p, q); int B = fm(q, P) - 360; return (d < 220 && d > 128 || d < 108 && d > 52 || d > 238 && d < 286) && Math.abs(B) > 9 ? ground(seed, p, q) : -40; })) return; double q = u(seed, x, z, 3686); if (q < 0.4) w.set(x, g + 1, z, v(q < 0.25 ? Blocks.FERN : Blocks.SHORT_GRASS)); if (q > 0.9995) w.fill(x, g + 1, g + 5, z, v(Blocks.BONE_BLOCK)); }
        }
    }

    /** 蔥鬱林地：太密、太安靜。別在這裡待太久，它會開始長。 */
    static final class L247 extends Kit3 {
        static final int C = 90;
        L247() { super("level_247"); }
        static int ground(long seed, int x, int z) { return F + 8 + (int) (nn(seed, x, z, 46, 3691) * 16); }
        static double way(long seed, int x, int z) { return Math.min(Math.abs(nn(seed, x, z, 70, 3692) - 0.5) * 70, 40); }
        static boolean lot(int x, int z) { int a = fm(x, C) - 30, b = fm(z, C) - 30; return a > -5 && a < 31 && b > -5 && b < 25; }
        @Override public BlockPos spawn(int x, int z, long seed) { for (int i = 0; i < 300; i++) if (way(seed, x + i, z) < 0.8 && !lot(x + i, z)) return at(x + i, ground(seed, x + i, z) + 1, z); return at(x, ground(seed, x, z) + 1, z); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), cx = fd(x, C), cz = fd(z, C), a = fm(x, C) - 30, b = fm(z, C) - 30; double p = way(seed, x, z); boolean lot = lot(x, z) && u(seed, cx, cz, 3693) < 0.75; terr(w, x, z, g, p < 2 ? v(Blocks.DIRT_PATH) : nn(seed, x, z, 7, 3694) > 0.5 ? v(Blocks.MOSS_BLOCK) : GRASS, DIRT);
            if (lot) { int gy = ground(seed, cx * C + 43, cz * C + 40), W = 26, D = 20, H = 15; w.fill(x, Math.min(g, gy), gy, z, DIRT); if (g > gy) w.fill(x, gy + 1, g, z, AIR); w.set(x, gy, z, GRASS); if (a < 0 || b < 0 || a > W || b > D) return; boolean e = a == 0 || b == 0 || a == W || b == D; int o = a == 0 || a == W ? b : a, k = ri(seed, cx, cz, 3695, 3); w.set(x, gy, z, v(Blocks.OAK_PLANKS)); if (e) { w.fill(x, gy + 1, gy + H - (int) (nn(seed, x, z, 5, 3696) * 5), z, nn(seed, x, z, 4, 3697) > 0.6 ? v(Blocks.MOSSY_STONE_BRICKS) : BRICK); if (fm(o, 6) > 3) { w.fill(x, gy + 3, gy + 5, z, AIR); w.fill(x, gy + 9, gy + 11, z, AIR); } if (b == D && a > 11 && a < 15) w.fill(x, gy + 1, gy + 4, z, AIR); if (b == 0 && a == 8) exit(w, x, gy + 1, z, k == 0 ? "metal" : "glass"); if (u(seed, x, z, 3698) < 0.3) w.fill(x, gy + 2, gy + 9, z, leaf(Blocks.AZALEA_LEAVES)); } else { if (nn(seed, x, z, 6, 3699) < 0.55) w.set(x, gy + 7, z, v(Blocks.OAK_PLANKS)); if (a == 13 && b < 14) w.fill(x, gy + 1, gy + 6, z, v(Blocks.WHITE_TERRACOTTA)); if (u(seed, x, z, 3700) < 0.14) w.set(x, gy + 1, z, v(Blocks.FERN)); } return; }
            int tx = fd(x, 37), tz = fd(z, 37), ti = fm(x, 37) - 18, tj = fm(z, 37) - 18; double big = Math.hypot(ti, tj); if (big < 3.6 && u(seed, tx, tz, 3701) < 0.5 && way(seed, tx * 37 + 18, tz * 37 + 18) > 6 && !lot(tx * 37 + 18, tz * 37 + 18)) { w.fill(x, g - 1, g + 34, z, v(Blocks.OAK_WOOD)); if (big < 1.5) w.fill(x, g + 1, g + 4, z, m("tree_hollow")); if (tj > 0 && Math.abs(ti) < 1) w.fill(x, g + 1, g + 3, z, m("tree_hollow")); return; } if (big < 14 && u(seed, tx, tz, 3701) < 0.5 && way(seed, tx * 37 + 18, tz * 37 + 18) > 6 && !lot(tx * 37 + 18, tz * 37 + 18)) { int up = (int) Math.sqrt(196 - big * big); w.fill(x, g + 34 - up / 3, g + 34 + up / 2, z, leaf(Blocks.OAK_LEAVES)); }
            if (Outdoor2.tree(w, x, z, g, 7, 20, 0.9, Blocks.OAK_LOG, leaf(Blocks.OAK_LEAVES), seed, 3702, (s, t) -> way(seed, s, t) < 3.5 || lot(s, t) ? -40 : ground(seed, s, t))) return; if (Outdoor2.tree(w, x, z, g, 5, 6, 0.5, Blocks.OAK_LOG, leaf(Blocks.AZALEA_LEAVES), seed, 3703, (s, t) -> way(seed, s, t) < 3.5 || lot(s, t) ? -40 : ground(seed, s, t))) return; double q = u(seed, x, z, 3704); if (p > 2 && q < 0.6) w.set(x, g + 1, z, v(q < 0.35 ? Blocks.FERN : Blocks.SHORT_GRASS));
        }
    }

    /** 門徑：酒店走廊、電梯、樓梯，樓層編號沒有一個對得上。寫檔案的人已經瘋了。 */
    static final class L248 extends Kit3 {
        static final int C = 44, FH = 14;
        L248() { super("level_248"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 4, F + 1 + FH, fd(z, C) * C + 4); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); w.fill(x, F - 4, F - 1, z, STONE); BlockState wall = m("pa_wall");
            for (int f = 0; f < 5; f++) { int y = F + f * FH; boolean ha = a < 9, hb = b < 9 && (fm(cz + f, 2) == 0 || a < 9); w.set(x, y, z, fm(a / 2 + b / 2, 3) == 0 ? v(Blocks.GRAY_WOOL) : v(Blocks.LIGHT_GRAY_WOOL)); w.fill(x, y + FH - 2, y + FH - 1, z, v(Blocks.SMOOTH_QUARTZ)); if (!ha && !hb) { w.fill(x, y + 1, y + FH - 1, z, wall); } int c = ha && b >= 9 ? a : hb && a >= 9 ? b : -1, o = ha && b >= 9 ? b : a; if (c == 0 || c == 8) { w.fill(x, y + 1, y + FH - 3, z, fm(o, 7) == 0 ? v(Blocks.STRIPPED_OAK_WOOD) : wall); if (fm(o, 7) == 3) { int t = ri(seed, x * 5L + f, z, 3711, 60); if (t < 2) exit(w, x, y + 1, z, "dark_wood"); else { w.fill(x, y + 1, y + 3, z, v(Blocks.DARK_OAK_PLANKS)); w.set(x, y + 4, z, m("symbol_" + ri(seed, x * 7L + f, z, 3712, 5))); } } if (c == 8 && ha && (o == 25 || o == 26) && fm(cx + cz, 2) == 0) { w.fill(x, y + 1, y + 4, z, v(Blocks.IRON_BLOCK)); if (o == 25) exit(w, x, y + 1, z, "elevator"); } } if ((c == 4 && fm(o, 9) == 4 || a == 4 && b == 4) && u(seed, x + f * 13, z, 3713) < 0.7) { w.set(x, y + FH - 2, z, LAMP); w.set(x, y + 6, z, glow(12)); } }
            // 每個路口旁的步梯：上下全部樓層
            if (a >= 9 && a <= 13 && b >= 9 && b <= 21) { boolean e = a == 9 || a == 13 || b == 21; for (int f = 0; f < 4; f++) { int y = F + f * FH; if (b == 9) { w.fill(x, y + 1, y + FH - 1, z, wall); if (a > 9 && a < 13) w.fill(x, y + 1, y + 5, z, AIR); continue; } if (e) { w.fill(x, y + 1, y + FH, z, wall); if (a == 9 && b == 11) w.fill(x, y + 1, y + 5, z, AIR); continue; } w.fill(x, y + 1, y + FH, z, AIR); if (a == 12 && b == 20) w.fill(x, y + 1, y + FH, z, ladder(N)); if (f == 3 && !(a == 12 && b == 20)) w.set(x, y + FH, z, v(Blocks.LIGHT_GRAY_WOOL)); else if (!(a == 12 && b == 20)) w.set(x, y + FH, z, v(Blocks.LIGHT_GRAY_WOOL)); if (a == 11 && b == 14) w.set(x, y + 5, z, glow(9)); } }
            w.fill(x, F + 5 * FH, F + 5 * FH + 1, z, STONE);
        }
    }

    /** 你的葬禮：墓園的棚屋、毛毛雨，和一群長得像你家人的人。 */
    static final class L249 extends Kit3 {
        static final int P = 300;
        static final House HOME = new House(38, 24, 2, 7, v(Blocks.DEEPSLATE_BRICKS), BLACK, v(Blocks.DEEPSLATE_TILES), PANE, LANTERN, "living", "living", "empty", "empty");
        L249() { super("level_249"); }
        static int ground(long seed, int x, int z) { return F + 6 + (int) (nn(seed, x, z, 70, 3721) * 8); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 150, sz = fd(z, P) * P + 200; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 150, b = fm(z, P) - 200, g = ground(seed, x, z); terr(w, x, z, g, nn(seed, x, z, 12, 3722) > 0.7 ? v(Blocks.COARSE_DIRT) : GRASS, DIRT); int sy = ground(seed, fd(x, P) * P + 150, fd(z, P) * P + 200), hy = ground(seed, fd(x, P) * P + 150, fd(z, P) * P + 90), fy = ground(seed, fd(x, P) * P + 150, fd(z, P) * P + 150);
            if (Math.abs(a) <= 4 && Math.abs(b) <= 4) { w.fill(x, Math.min(g, sy), sy - 1, z, DIRT); w.fill(x, sy + 1, sy + 9, z, AIR); w.set(x, sy, z, m("shed_floor")); boolean e = Math.abs(a) == 4 || Math.abs(b) == 4; if (e) { w.fill(x, sy + 1, sy + 5, z, m("grey_boards")); if (b == -4 && Math.abs(a) <= 1) w.fill(x, sy + 1, sy + 4, z, AIR); } w.set(x, sy + 9 - Math.abs(a), z, v(Blocks.DEEPSLATE_TILES)); if (Math.abs(b) == 4) w.fill(x, sy + 5, sy + 9 - Math.abs(a), z, m("grey_boards")); if (a == 0 && b == 2) w.set(x, sy + 5, z, glow(7)); if (a == -3 && b == 3) w.fill(x, sy + 1, sy + 2, z, v(Blocks.BARREL)); return; }
            int hx = a + 19, hz = b + 122; if (hx > -3 && hx < 42 && hz > -3 && hz < 28) { w.fill(x, Math.min(g, hy), hy, z, DIRT); if (g > hy) w.fill(x, hy + 1, g, z, AIR); if (house(w, x, z, hx, hz, hy, HOME, null, seed)) return; w.set(x, hy, z, GRAVEL); return; }                                                    // 殯儀館
            int p = a, q = b + 50; if (Math.abs(p) <= 1 && Math.abs(q) <= 2) { w.fill(x, fy - 3, fy + 2, z, AIR); w.fill(x, Math.min(g, fy) - 6, fy - 4, z, DIRT); w.set(x, fy - 3, z, v(Blocks.DARK_OAK_PLANKS)); return; } if (Math.abs(p) <= 9 && Math.abs(q) <= 9) { w.fill(x, Math.min(g, fy), fy, z, DIRT); if (g > fy) w.fill(x, fy + 1, g, z, AIR); w.set(x, fy, z, GRASS); if (p == 0 && q == -4) w.fill(x, fy + 1, fy + 2, z, m("your_grave")); if (Math.abs(Math.max(Math.abs(p), Math.abs(q)) - 5) == 0 && u(seed, x, z, 3723) < 0.5 && q > -4) w.fill(x, fy + 1, fy + 2, z, m("mourner")); if (p == 4 && Math.abs(q) < 3) w.set(x, fy + 1, z, v(Blocks.COARSE_DIRT)); return; }
            if (Math.abs(a) <= 2 && b < -4 && b > -98 || Math.abs(b + 97) < 3 && Math.abs(a) < 140) { w.set(x, g, z, GRAVEL); return; } if (Math.abs(a) < 7 && Math.abs(b) < 8) return; int i = fm(x, 9), j = fm(z, 12); if (b > -90 && i == 4 && j == 3 && u(seed, x, z, 3724) < 0.8) { w.fill(x, g + 1, g + 1 + ri(seed, x, z, 3725, 2), z, pick(seed, x, z, 3726, Blocks.STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.POLISHED_ANDESITE)); return; } if (Outdoor2.tree(w, x, z, g, 27, 16, 0.5, Blocks.DARK_OAK_LOG, AIR, seed, 3727, (s, t) -> { int A = fm(s, P) - 150, B = fm(t, P) - 200; return Math.abs(A) < 26 && B > -134 && B < 14 ? -40 : ground(seed, s, t); })) return; if (u(seed, x, z, 3728) < 0.2) w.set(x, g + 1, z, v(Blocks.SHORT_GRASS));
        }
    }

    /** 雙星領域：蘆葦、香蒲、一整片夜空。上面那兩顆星星，正在看你。 */
    static final class L250 extends Kit3 {
        static final int P = 512;
        L250() { super("level_250"); }
        static int ground(long seed, int x, int z) { return F + 6 + (int) (nn(seed, x, z, 90, 3731) * 9 + nn(seed, x, z, 22, 3732) * 2); }
        @Override public BlockPos spawn(int x, int z, long seed) { int sx = fd(x, P) * P + 256, sz = fd(z, P) * P + 326; return at(sx, ground(seed, sx, sz) + 1, sz); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int g = ground(seed, x, z), WL = F + 9; terr(w, x, z, g, g < WL ? MUD : GRASS, DIRT); if (g < WL) w.fill(x, g + 1, WL, z, WATER); int a = fm(x, P) - 256, b = fm(z, P) - 256; for (int s = -1; s <= 1; s += 2) { double d = Math.hypot(a - s * 26, b); if (d < 8) { int up = (int) Math.sqrt(64 - d * d); w.fill(x, 138 - up, 138 + up, z, m("twin_star")); } }
            double q = u(seed, x, z, 3733); if (g >= WL) { if (q < 0.72) { int t = q < 0.16 ? 2 + ri(seed, x, z, 3734, 2) : 1; if (t == 1) w.set(x, g + 1, z, v(q < 0.4 ? Blocks.FERN : Blocks.SHORT_GRASS)); else w.fill(x, g + 1, g + t, z, m("reed")); } } else if (g == WL - 1 && q < 0.4) w.fill(x, WL + 1, WL + 1 + ri(seed, x, z, 3735, 3), z, m("cattail"));
        }
    }

    private TwoHundreds4() {}
}
