package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import dev.backrooms.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 356–370。 */
final class ThreeHundreds4 {
    /** 閾限的定義：所有的走廊接在一起。每走一段，它就變成另一條你好像去過的走廊。 */
    static final class L356 extends Kit4 {
        static final int C = 54;
        L356() { super("level_356"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 4, F + 1, fd(z, C) * C + 20); }

        /** 風格：地板、下半牆、上半牆、天花板。 */
        static BlockState[] style(int k) {
            return switch (k) {
                case 0 -> new BlockState[]{m("hotel_carpet"), m("hotel_wainscot"), m("hotel_wallpaper"), m("clean_ceiling")};
                case 1 -> new BlockState[]{m("gallery_floor"), m("maroon_wall"), m("maroon_wall"), m("clean_ceiling")};
                case 2 -> new BlockState[]{m("linoleum"), v(Blocks.LIGHT_BLUE_CONCRETE), m("clean_plaster"), ModBlocks.st(ModBlocks.CEILING_TILE)};
                case 3 -> new BlockState[]{m("striped_carpet"), m("mustard_brick"), m("dotted_wallpaper"), m("clean_ceiling")};
                case 4 -> new BlockState[]{m("school_floor"), m("school_stripe"), m("cream_wall"), ModBlocks.st(ModBlocks.CEILING_TILE)};
                case 5 -> new BlockState[]{v(Blocks.POLISHED_BLACKSTONE), m("maze_mirror"), m("maze_mirror"), BLACK};
                case 6 -> new BlockState[]{m("concrete_floor"), m("grimy_brick"), m("wet_concrete"), m("rusty_pipes")};
                default -> new BlockState[]{m("lobby_marble"), QUARTZ, WHITE, WHITE};
            };
        }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C); boolean ca = a < 9, cb = b < 9, node = ca && cb; int o = ca ? a : b, run = ca ? b : a; w.fill(x, F - 3, F + 14, z, STONE); if (!ca && !cb) { if (Math.hypot(a - 31, b - 31) > 14) return; double d = Math.hypot(a - 31, b - 31); w.set(x, F, z, m("lobby_marble")); w.fill(x, F + 1, F + 12, z, d > 13 ? QUARTZ : AIR); if (d < 1) w.set(x, F + 6, z, m("pool_light")); if (d > 4 && d < 5) w.fill(x, F + 1, F + 12, z, fm(a + b, 3) == 0 ? QUARTZ : AIR); if ((Math.abs(a - 31) < 2 || Math.abs(b - 31) < 2) && d > 12.5) w.fill(x, F + 1, F + 3, z, AIR); return; }
            if ((ca && Math.abs(b - 31) < 2 && a == 8) || (cb && Math.abs(a - 31) < 2 && b == 8)) { w.set(x, F, z, m("lobby_marble")); w.fill(x, F + 1, F + 3, z, AIR); return; }
            int seg = run < 24 ? 0 : 1; double t = Math.min(1, Math.max(0, (fm(run + 8, 30) - 20) / 10.0)); long s = ca ? 5481 : 5482; int k0 = ri(seed, cx * 4 + (ca ? 0 : seg), cz * 4 + (ca ? seg : 0), s, 8), k1 = ri(seed, cx * 4 + (ca ? 0 : seg + 1 > 1 ? 4 : 1), cz * 4 + (ca ? seg + 1 > 1 ? 4 : 1 : 0), s, 8); int k = run < 9 ? 7 : u(seed, x, z, 5483) < t ? k1 : k0; BlockState[] st = style(node ? 7 : k); int H = node ? 10 : k == 7 || k == 1 ? 8 : 5;     // 兩種走廊在交界處一點一點混在一起
            int in = node ? 4 : Math.min(o, 8 - o); w.set(x, F, z, st[0]); w.set(x, F + H + 1, z, st[3]); w.fill(x, F + 1, F + H, z, AIR); if (in == 0 && !node) { w.fill(x, F + 1, F + 2, z, st[1]); w.fill(x, F + 3, F + H, z, st[2]); if (k == 7 && fm(run, 6) == 0) w.fill(x, F + 1, F + H, z, QUARTZ); if (k == 0 && fm(run, 8) == 4) { w.fill(x, F + 1, F + 2, z, m("hotel_door_fake")); } if (k == 1 && fm(run, 8) > 2 && fm(run, 8) < 6) w.fill(x, F + 2, F + 4, z, m("art_" + new String[]{"city", "field", "island", "ocean", "temple", "garage"}[ri(seed, run / 8, cx + cz, 5484, 6)])); if (k == 4 && fm(run, 12) < 5) w.fill(x, F + 1, F + 2, z, m("school_locker")); if (k == 6 && fm(run, 5) == 0) w.fill(x, F + 1, F + H, z, m("rusty_pipes")); return; }
            if (in == 4 && fm(run, 8) == 4 || node && a == 4 && b == 4) { w.set(x, F + H + 1, z, k == 6 ? BULB : LAMP); w.set(x, F + 4, z, glow(10)); } if (k == 7 && in == 1 && fm(run, 6) == 0 && !node) w.fill(x, F + 1, F + H, z, v(Blocks.QUARTZ_PILLAR)); if (k == 2 && in == 1 && fm(run, 11) == 5) w.set(x, F + 1, z, seat("seat_blue", ca ? o < 4 ? EAST : WEST : o < 4 ? S : N));
        }
    }

    /** 鋼琴室：走廊盡頭有一間書房。壁爐是熱的。有人剛彈完最後一個音。 */
    static final class L357 extends Kit4 {
        static final int P = 128;
        L357() { super("level_357"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 64, F + 1, fd(z, P) * P + 46); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 64, b = fm(z, P), aa = Math.abs(a), H = 14; BlockState star = m("starry_wall"), wood = m("piano_wood"); w.fill(x, F - 4, F + H + 3, z, STONE);
            if (b >= 14 && b < 74 && aa <= 4) {                                          // 走廊
                w.set(x, F, z, aa < 3 ? m("deep_carpet") : v(Blocks.DARK_OAK_PLANKS)); w.fill(x, F + 1, F + 6, z, aa == 4 || b == 14 ? star : AIR); w.fill(x, F + 1, F + 2, z, aa == 4 || b == 14 ? wood : AIR); w.set(x, F + 7, z, v(Blocks.DARK_OAK_PLANKS)); if (a == 0 && fm(b, 12) == 8) { w.set(x, F + 6, z, HUNG); } if (aa == 3 && fm(b, 12) == 2) { w.set(x, F + 1, z, m("table_wood")); w.set(x, F + 2, z, v(Blocks.POTTED_FERN)); } if (a == 0 && b == 14) exit(w, x, F + 1, z, "dark_wood"); return; }
            int q = b - 74; if (q < 0 || q > 34 || aa > 20) { boolean out = b > 109 && b < 124 && aa < 30; if (out) { w.fill(x, F + 1, F + H, z, AIR); w.set(x, F, z, v(Blocks.GRASS_BLOCK)); if (fm(a, 7) == 0 && b == 114 || fm(a, 7) != 3 && fm(a, 7) != 4 && Math.abs(b - 114) < 2 && fm(a + 1, 7) < 3) w.fill(x, F + 1, F + 11, z, leaf(Blocks.SPRUCE_LEAVES)); if (b > 121) w.fill(x, F + 1, F + H, z, BLACK); } return; }
            boolean e = aa == 20 || q == 0 || q == 34; w.set(x, F, z, fm(x, 4) == 0 && fm(z, 4) < 2 ? v(Blocks.DARK_OAK_PLANKS) : DOAK); w.set(x, F + H + 1, z, v(Blocks.DARK_OAK_PLANKS)); w.fill(x, F + 1, F + H, z, AIR); if (e) { w.fill(x, F + 1, F + H, z, q == 34 ? star : wood); if (q == 0 && aa < 4) w.fill(x, F + 1, F + 6, z, AIR); if (q == 34 && fm(a + 20, 10) > 2 && fm(a + 20, 10) < 8) w.fill(x, F + 2, F + 11, z, PANE); return; }
            if (q == 33 && (fm(a + 20, 10) == 2 || fm(a + 20, 10) == 8)) w.fill(x, F + 1, F + 12, z, v(Blocks.RED_WOOL)); if (q == 33) { w.set(x, F + 13, z, v(Blocks.RED_WOOL)); return; } if (aa == 19 && fm(q, 11) != 5 && !(a < 0 && Math.abs(q - 17) < 5)) { w.fill(x, F + 1, F + 10, z, m("antique_books")); w.set(x, F + 11, z, wood); return; }
            if (a <= -17 && Math.abs(q - 17) < 5) { int d = Math.abs(q - 17); w.fill(x, F + 1, F + H, z, d > 2 || a == -19 ? BRICK : AIR); if (d <= 2 && a > -19) { w.fill(x, F + 5, F + H, z, v(Blocks.STONE_BRICKS)); if (a == -18) w.set(x, F + 1, z, v(Blocks.CAMPFIRE)); w.set(x, F, z, BRICK); } if (a == -17 && d > 2) w.set(x, F + 6, z, v(Blocks.POLISHED_ANDESITE)); return; }
            if (Math.hypot(a + 6, q - 17) < 9) w.set(x, F, z, m("deep_carpet")); if (a == -10 && (q == 14 || q == 20)) w.set(x, F + 1, z, seat("seat_red", WEST)); if (a == -11 && q == 17) { w.set(x, F + 1, z, m("table_wood")); w.set(x, F + 2, z, v(Blocks.CANDLE)); }
            int i = a - 5, j = q - 12; if (i >= 0 && i < 6 && j >= 0 && j < 8) {                          // 平台鋼琴
                boolean body = j == 0 || i < 6 - j / 2 && j < 7; if (body) { w.set(x, F + 2, z, m("piano_black")); if (j == 0) w.set(x, F + 2, z, m("piano_keys")); if (j == 0 && (i == 0 || i == 5) || j == 6 && i == 1) w.set(x, F + 1, z, v(Blocks.DARK_OAK_FENCE)); if (i == 0 && j > 0) w.fill(x, F + 3, F + 4, z, m("piano_black")); if (j == 1 && i == 3) w.set(x, F + 3, z, m("sheet_music")); } return; } if (j == -2 && (i == 2 || i == 3)) w.set(x, F + 1, z, seat("seat_black", S));
            if (a == 0 && q == 17) { hang(w, x, z, F + H, 5, LANTERN); w.set(x, F + 7, z, glow(15)); } if (aa == 10 && fm(q, 12) == 8) w.set(x, F + 7, z, glow(13)); if (aa == 12 && fm(q, 11) == 5) { w.set(x, F + 1, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, F + 2, z, v(Blocks.DARK_OAK_FENCE)); w.set(x, F + 3, z, LANTERN); } if (a == 14 && q == 28) w.chest(x, F + 1, z, WEST, h(seed, x, z, 5491));
        }
    }

    /** 往昔嘶喊之廊：大教堂的走廊一段接一段，每一段都來自不同的教堂。天窗的顏色在走。 */
    static final class L360 extends Kit4 {
        static final int C = 124, HW = 11, SEG = 31;
        L360() { super("level_360"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 14, F + 1, fd(z, C) * C + 62); }

        record Sty(BlockState core, Block wall, BlockState ring, BlockState f1, BlockState f2, BlockState glass) {}
        static Sty sty(int k) {
            return switch (k) {
                case 0 -> new Sty(v(Blocks.CALCITE), Blocks.DIORITE_WALL, QUARTZ, QUARTZ, BLACK, v(Blocks.ORANGE_STAINED_GLASS));
                case 1 -> new Sty(m("limestone"), Blocks.SANDSTONE_WALL, v(Blocks.SMOOTH_SANDSTONE), v(Blocks.SMOOTH_SANDSTONE), v(Blocks.BROWN_TERRACOTTA), v(Blocks.YELLOW_STAINED_GLASS));
                case 2 -> new Sty(v(Blocks.DEEPSLATE_BRICKS), Blocks.DEEPSLATE_BRICK_WALL, v(Blocks.POLISHED_DEEPSLATE), v(Blocks.POLISHED_DEEPSLATE), v(Blocks.CALCITE), v(Blocks.BLUE_STAINED_GLASS));
                default -> new Sty(m("corrugated_rust"), Blocks.GRANITE_WALL, m("boiler_plate"), m("metal_grating"), m("patterned_metal"), v(Blocks.LIGHT_BLUE_STAINED_GLASS));
            };
        }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C) - 14, b = fm(z, C) - 14; boolean ca = Math.abs(a) <= HW + 3, cb = Math.abs(b) <= HW + 3; w.fill(x, F - 4, F - 1, z, STONE); if (!ca && !cb) { w.fill(x, F, F + 62, z, STONE); return; }
            int o = ca && cb ? (Math.abs(a) < Math.abs(b) ? a : b) : ca ? a : b, run = ca && !cb ? z : x; boolean node = ca && cb; int k = node ? 2 : ri(seed, fd(run, SEG), (ca ? fd(x, C) : fd(z, C)) * 2 + (ca ? 0 : 1), 5501, 4); Sty s = sty(k); int H = 44, d = Math.abs(o), t = fm(run, SEG); int top = gothic(d, HW + 0.5, 24);
            if (node) { int m0 = Math.max(Math.abs(a), Math.abs(b)); int r = (int) Math.sqrt(Math.max(0, 300 - a * a - b * b)); w.set(x, F, z, fm(fd(x, 2) + fd(z, 2), 2) == 0 ? s.f1 : s.f2); w.fill(x, F + 1, F + 62, z, s.core); w.fill(x, F + 1, F + 30 + r, z, AIR); if (r > 14 && fm(a + b, 5) != 0) w.set(x, F + 31 + r, z, v(Blocks.PURPLE_STAINED_GLASS)); if (Math.abs(a) >= HW + 1 && Math.abs(b) >= HW + 1) w.fill(x, F + 1, F + 40, z, s.core); if (a == 0 && b == 0) { hang(w, x, z, F + 30 + r, 20, SOUL); w.set(x, F + 8, z, glow(12)); } return; }
            w.set(x, F, z, fm(fd(x, 2) + fd(z, 2), 2) == 0 ? s.f1 : s.f2); if (d > HW) { w.fill(x, F + 1, F + 62, z, s.core); int bay = fm(run, 10) - 5; if (d == HW + 1 && Math.abs(bay) < 3 && t > 1) { w.fill(x, F + 6, F + 19 - Math.abs(bay) * 2, z, s.glass); if (bay == 0) w.set(x, F + 1, z, SEA); } else if (d == HW + 1) w.set(x, F + 5, z, s.ring); return; }
            w.fill(x, F + 1, F + top - 1, z, AIR); w.fill(x, F + top, F + 62, z, s.core); int bay = fm(run, 10); if (bay == 0) { w.fill(x, F + top - 2, F + top - 1, z, s.ring); if (d >= HW - 1) w.fill(x, F + 1, F + top - 1, z, d == HW ? s.core : v(s.wall)); } else if (d < 3 && bay > 2 && bay < 8) { w.set(x, F + top, z, s.glass); w.set(x, F + top + 1, z, u(seed, fd(run, 10), k, 5502) < 0.5 ? SEA : v(Blocks.OCHRE_FROGLIGHT)); } if (d == 0 && bay == 5) { w.set(x, F + 7, z, glow(13)); w.set(x, F + 20, z, glow(10)); } if (d == 7 && bay == 0) { w.fill(x, F + 1, F + 9, z, v(s.wall)); w.set(x, F + 10, z, SOUL.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, false)); }
            if (d < 7 && t == 15 && Math.abs(o) < 3 && u(seed, fd(run, SEG), 5, 5503) < 0.4) { w.set(x, F + 1, z, s.ring); if (d == 0) w.fill(x, F + 2, F + 6, z, m("mourner")); } if (d == HW && bay == 5 && u(seed, run, ca ? x : z, 5504) < 0.12) exit(w, x, F + 1, z, "metal"); if (d == 9 && bay == 5 && u(seed, run, o, 5505) < 0.04) w.chest(x, F + 1, z, S, h(seed, x, z, 5506));
        }
    }

    /** 你作弊了。：一個房間。門開了一條縫，外面什麼都沒有。穿牆只會回到這裡。 */
    static final class L363 extends Kit4 {
        static final int P = 24;
        L363() { super("level_363"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, P) * P + 12, F + 1, fd(z, P) * P + 12); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, P) - 7, b = fm(z, P) - 7; w.fill(x, F - 8, F + 20, z, m("vacuum")); if (a < 0 || b < 0 || a > 10 || b > 10) return; boolean e = a == 0 || b == 0 || a == 10 || b == 10; w.set(x, F, z, m("concrete_floor")); w.set(x, F + 5, z, m("clean_ceiling")); w.fill(x, F + 1, F + 4, z, e ? m("beige_wall") : AIR); if (a == 5 && b == 5) w.set(x, F + 5, z, LAMP); if (b == 0 && a == 5) { w.fill(x, F + 1, F + 2, z, AIR); for (int k = 0; k < 2; k++) w.set(x, F + 1 + k, z, facing(Blocks.BIRCH_DOOR, N).setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true).setValue(net.minecraft.world.level.block.DoorBlock.HALF, k == 0 ? net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER : net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)); }
        }
    }

    /** 你最大的敵人：鏡子迷宮。全黑的那種叫夜鏡，別盯著看。只有電梯裡沒有鏡子。 */
    static final class L365 extends Kit4 {
        static final int C = 5, Z = 90;
        L365() { super("level_365"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, 60) * 60 + 3, F + 1, fd(z, 60) * 60 + 3); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int bx = fd(x, C), bz = fd(z, C), a = fm(x, C), b = fm(z, C), H = 4; int kind = ri(seed, fd(x, Z), fd(z, Z), 5521, 3), la = fm(x, 60), lb = fm(z, 60); BlockState wallp = kind == 1 ? fm(x + z, 2) == 0 ? v(Blocks.RED_CONCRETE) : v(Blocks.YELLOW_CONCRETE) : m("clean_plaster"); w.fill(x, F - 3, F - 1, z, STONE); w.set(x, F, z, kind == 0 ? m("bath_tile") : kind == 1 ? fm(x + z, 2) == 0 ? BLACK : WHITE : m("linoleum")); w.set(x, F + H + 1, z, m("clean_ceiling"));
            if (la >= 25 && la <= 29 && lb >= 25 && lb <= 29) { boolean e = la == 25 || la == 29 || lb == 25 || lb == 29; w.fill(x, F + 1, F + H, z, e ? v(Blocks.IRON_BLOCK) : AIR); w.set(x, F, z, m("oily_steel")); if (lb == 29 && la == 27) w.fill(x, F + 1, F + 2, z, AIR); if (la == 27 && lb == 27) w.set(x, F + 5, z, m("lift_lamp")); if (la == 28 && lb == 26) w.chest(x, F + 1, z, S, h(seed, x, z, 5522)); return; }
            boolean wa = a == 0 && u(seed, bx, bz, 5523) < 0.62, wb = b == 0 && u(seed, bx, bz, 5524) < 0.55, post = a == 0 && b == 0; if (lb == 30 && la > 24 && la < 31 || la < 7 && lb < 7 && !post) wa = wb = false;
            if (wa || wb || post) { double t = u(seed, bx * 2 + (wa ? 1 : 0), bz, 5525); w.fill(x, F + 1, F + H, z, wallp); int o = wa ? b : a; if (!post && t < 0.82) w.fill(x, F + 1, F + 3, z, t < 0.03 ? m("copper_mirror") : t < 0.15 ? m("night_mirror") : kind == 1 && t < 0.35 ? m("carnival_mirror") : t > 0.79 ? m("liquid_mirror") : t > 0.72 ? m("faint_mirror") : m("maze_mirror")); return; }
            if (fm(x, 10) == 7 && fm(z, 10) == 7) { w.set(x, F + H + 1, z, kind == 2 && u(seed, x, z, 5526) < 0.4 ? FLICKER : LAMP); w.set(x, F + 3, z, glow(10)); }
        }
    }

    /** 繁縟：永遠燒不完的木屋。火不燙，也沒有煙。只是一直在燒。 */
    static final class L368 extends Kit4 {
        static final int C = 30;
        L368() { super("level_368"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 8, F + 1, fd(z, C) * C + 8); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, C), b = fm(z, C), cx = fd(x, C), cz = fd(z, C), H = 8 + ri(seed, cx, cz, 5541, 4) * 5; double k = nn(seed, x, z, 7, 5542); boolean open = fm(cx * 3 + cz * 5, 11) == 4, L = u(seed, cx, cz, 5543) < 0.45 && a > 14 && b > 14; w.fill(x, F - 4, F - 1, z, m("charred_wood")); w.set(x, F, z, k > 0.7 ? m("ember_wood") : m("charred_floor")); w.fill(x, F + H + 1, F + 27, z, open ? AIR : m("charred_wood"));
            if (a == 0 || b == 0) { int o = a == 0 ? b : a; w.fill(x, F + 1, F + 27, z, m("charred_wood")); if (nn(seed, x, z, 4, 5544) > 0.6) w.fill(x, F + 2, F + 5, z, m("ember_wood")); if (o > 5 && o < 10 || o > 20 && o < 23 && u(seed, cx, cz, a == 0 ? 5545 : 5546) < 0.5) w.fill(x, F + 1, F + 4, z, AIR); return; } if (L) { w.fill(x, F + 1, F + H, z, a == 15 || b == 15 ? m("charred_wood") : STONE); return; }
            if (open) { if (Math.hypot(a - 20, b - 20) < 6) { w.set(x, F, z, m("grass_window")); } } int s = a - 18, t = b - 3; if (!open && fm(cx + cz * 3, 6) == 1 && s >= 0 && s < 3 && t >= 0 && t < 7) { w.set(x, F + t + 1, z, step(Blocks.DARK_OAK_STAIRS, S, false)); w.fill(x, F + 1, F + t, z, m("charred_wood")); if (t == 6) w.set(x, F + 7, z, m("charred_step")); return; }
            boolean beam = fm(a, 10) == 5 && !open; if (beam) w.set(x, F + H, z, m("ember_wood")); if (k > 0.72 && u(seed, x, z, 5547) < 0.7) w.set(x, F + 1, z, m("cold_fire")); else if (a == 1 || b == 1 || a == C - 1 || b == C - 1) { if (nn(seed, x, z, 5, 5548) > 0.5 && !(a > 4 && a < 11) && !(b > 4 && b < 11)) w.set(x, F + 1, z, m("cold_fire")); } else if (u(seed, x, z, 5549) < 0.025) w.set(x, F + 1, z, m("wood_chips")); if (a == 8 && b == 8) w.set(x, F + 5, z, glow(11)); if (a == 24 && b == 8 && !open) { w.set(x, F + H + 1, z, u(seed, cx, cz, 5550) < 0.12 ? m("red_spotlight") : m("ember_wood")); if (u(seed, cx, cz, 5550) < 0.12) { w.set(x, F + 1, z, m("red_spotlight")); } w.set(x, F + 5, z, glow(9)); } if (a == 12 && b == 26 && u(seed, cx, cz, 5551) < 0.1) w.chest(x, F + 1, z, N, h(seed, x, z, 5552));
        }
    }

    /** 疏朗：長在室內的花園。天窗的光很暖，牆的形狀都有點怪。 */
    static final class L369 extends Kit4 {
        static final int C = 36;
        L369() { super("level_369"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, C) * C + 12, F + 1, fd(z, C) * C + 12); }
        static int[] site(long s, int i, int j) { return new int[]{i * C + 8 + ri(s, i, j, 5561, 20), j * C + 8 + ri(s, i, j, 5562, 20)}; }

        @Override public void column(Writer w, int x, int z, long seed) {
            int cx = fd(x, C), cz = fd(z, C); double d1 = 1e9, d2 = 1e9; int bi = 0, bj = 0, ni = 0, nj = 0; for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { int[] p = site(seed, cx + i, cz + j); double d = Math.hypot(x - p[0], z - p[1]); if (d < d1) { d2 = d1; ni = bi; nj = bj; d1 = d; bi = cx + i; bj = cz + j; } else if (d < d2) { d2 = d; ni = cx + i; nj = cz + j; } }
            int[] A = site(seed, bi, bj), B = site(seed, ni, nj); double len = Math.hypot(A[0] - B[0], A[1] - B[1]); double along = Math.abs((x - (A[0] + B[0]) / 2.0) * -(B[1] - A[1]) + (z - (A[1] + B[1]) / 2.0) * (B[0] - A[0])) / Math.max(1, len); boolean dark = u(seed, bi, bj, 5563) < 0.07; int H = 8 + ri(seed, bi, bj, 5564, 4) * 4; BlockState wall = u(seed, bi, bj, 5565) < 0.5 ? m("clean_plaster") : m("pale_brick"); boolean edge = d2 - d1 < 1.9;
            w.fill(x, F - 4, F - 1, z, DIRT); boolean pave = along < 2.2 && d1 > 5 || nn(seed, x, z, 9, 5566) > 0.68; w.set(x, F, z, pave ? m("herringbone") : GRASS); w.fill(x, F + H + 1, F + 26, z, wall); if (edge) { w.fill(x, F + 1, F + H, z, wall); if (along < 2.2) { double t = u(seed, bi * 3 + ni, bj * 3 + nj, 5567); w.fill(x, F + 1, F + (along < 1.2 ? 5 : 4), z, AIR); if (t < 0.12) w.fill(x, F + 1, F + 5, z, m("soft_drape")); else if (t < 0.2) w.fill(x, F + 1, F + 3, z, m("vine_arch")); } return; }
            boolean sky = d1 < 7; if (sky && !dark) { w.fill(x, F + H + 1, F + 26, z, AIR); if (d1 > 5.8) w.fill(x, F + H + 1, F + 27, z, wall); else { w.set(x, F + 27, z, GLASS); } if (d1 < 1) w.set(x, F + 7, z, glow(14)); } if (dark) { w.set(x, F, z, m("mine_dark")); if (d1 < 2) w.fill(x, F + 1, F + 3, z, m("dark_nap")); return; } if (d1 < 1) { w.fill(x, F + 1, F + 6, z, v(Blocks.OAK_LOG)); } if (d1 < 3.6) w.fill(x, F + 6, F + 8, z, leaf(d1 < 2 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES)); if (d2 - d1 < 3.4 && along > 3) { if (nn(seed, x, z, 5, 5568) > 0.55) w.fill(x, F + 1 + ri(seed, x, z, 5569, 5), F + H, z, leaf(Blocks.OAK_LEAVES)); else w.set(x, F + 1, z, pick(seed, x, z, 5570, Blocks.PINK_TULIP, Blocks.ALLIUM, Blocks.OXEYE_DAISY, Blocks.FERN)); return; }
            double t = u(seed, x, z, 5571); if (!pave && t < 0.25) w.set(x, F + 1, z, v(t < 0.03 ? Blocks.OXEYE_DAISY : t < 0.05 ? Blocks.AZURE_BLUET : Blocks.SHORT_GRASS)); if (Math.hypot(x - A[0] - 5, z - A[1] - 4) < 0.5) w.set(x, F + 1, z, seat("seat_wood", N)); if (x == A[0] - 6 && z == A[1] + 3 && u(seed, bi, bj, 5572) < 0.12) w.chest(x, F + 1, z, S, h(seed, x, z, 5573));
        }
    }

    /** 池房：每間 20 × 45，牆跟地毯同一個顏色，中間一張撞球桌。球已經排好了。 */
    static final class L370 extends Kit4 {
        static final int CX = 24, CZ = 50;
        static final Block[][] COL = {{Blocks.RED_TERRACOTTA, Blocks.RED_WOOL}, {Blocks.ORANGE_TERRACOTTA, Blocks.ORANGE_WOOL}, {Blocks.YELLOW_TERRACOTTA, Blocks.YELLOW_WOOL}, {Blocks.BROWN_TERRACOTTA, Blocks.BROWN_WOOL}, {Blocks.PINK_TERRACOTTA, Blocks.PINK_WOOL}};
        static final String[] NEON = {"grey", "black", "white", "yellow"};
        L370() { super("level_370"); }
        @Override public BlockPos spawn(int x, int z, long seed) { return at(fd(x, CX) * CX + 5, F + 1, fd(z, CZ) * CZ + 12); }

        @Override public void column(Writer w, int x, int z, long seed) {
            int a = fm(x, CX), b = fm(z, CZ), cx = fd(x, CX), cz = fd(z, CZ), H = 6; Block[] c = COL[ri(seed, cx, cz, 5581, 5)]; w.fill(x, F - 3, F - 1, z, STONE); w.set(x, F, z, v(c[1])); w.fill(x, F + H + 1, F + H + 3, z, STONE); w.set(x, F + H + 1, z, v(c[0]));
            if (a <= 1 || b <= 1) { boolean A = a <= 1; int o = A ? b : a; w.fill(x, F + 1, F + H, z, v(c[0])); w.set(x, F + 1, z, m("piano_wood")); if (a <= 1 && b <= 1) return; long s = h(seed, cx, cz * 2 + (A ? 1 : 0), 5582); double t = u(s, 1, 1, 5583); int mid = A ? 25 : 12; if (Math.abs(o - mid) <= 1 && t < 0.85) w.fill(x, F + 1, F + 3, z, AIR); else if (o == (A ? 10 : 5) && (A ? a : b) == 1) { double r = u(s, 2, 2, 5584); if (r < 0.10) { w.fill(x, F + 1, F + 2, z, m("neon_door_" + NEON[ri(s, 3, 3, 5585, 4)])); } else if (r < 0.14) exit(w, x, F + 1, z, "rusty"); else if (r < 0.18) exit(w, x, F + 1, z, "glass"); else if (r < 0.3) w.fill(x, F + 2, F + 3, z, m("tree_window")); else if (r < 0.42) w.fill(x, F + 2, F + 3, z, m("suburb_window")); } else if (A && fm(o, 9) == 4) w.fill(x, F + 2, F + 3, z, m("art_pool")); return; }
            int p = a - 13, q = b - 26; if (Math.abs(p) <= 2 && Math.abs(q) <= 4) { boolean rim = Math.abs(p) == 2 || Math.abs(q) == 4, pocket = Math.abs(p) == 2 && (Math.abs(q) == 4 || q == 0); w.set(x, F + 1, z, pocket ? m("billiard_pocket") : rim ? m("piano_wood") : v(u(seed, cx, cz, 5586) < 0.6 ? Blocks.GREEN_WOOL : Blocks.BLUE_WOOL)); if (!rim && u(seed, x, z, 5587) < 0.35) w.set(x, F + 2, z, m("billiard_balls")); if (p == 0 && Math.abs(q) == 2) { w.set(x, F + 5, z, m("billiard_lamp")); w.set(x, F + 6, z, CHAIN); } return; }
            if (a == CX - 1 && b > 6 && b < 18) { w.fill(x, F + 1, F + 4, z, v(Blocks.BOOKSHELF)); return; } if (a == CX - 1 && b > 33 && b < 45 && fm(b, 4) != 0) { w.set(x, F + 1, z, m("sage_cabinet")); if (fm(b, 4) == 2) w.set(x, F + 2, z, m("goods_" + ri(seed, x, z, 5588, 5))); return; } if (Math.abs(a - 8) < 2 && Math.abs(b - 42) < 4 && u(seed, cx, cz, 5589) < 0.2) { w.fill(x, F + 1, F + 3, z, m("island_bookcase")); return; } if ((a == 5 || a == 20) && (b == 12 || b == 40)) { w.set(x, F + H + 1, z, m("dim_bulb")); w.set(x, F + 4, z, glow(13)); } if (a == 13 && fm(b, 12) == 2) w.set(x, F + 4, z, glow(12)); if (a == 3 && b == 38) w.set(x, F + 1, z, seat("seat_red", EAST)); if (a == 3 && b == 40) w.set(x, F + 1, z, m("table_wood")); if (a == 4 && b == 46 && u(seed, cx, cz, 5590) < 0.12) w.chest(x, F + 1, z, N, h(seed, x, z, 5591)); if (a == 20 && b == 46 && u(seed, cx, cz, 5592) < 0.06) w.fill(x, F + 1, F + 2, z, m("neon_cabinet"));
            int s = b - 30; if (fm(cx + cz * 2, 7) == 3 && a >= 18 && a < 20 && s >= 0 && s < 6) { w.fill(x, F + 1, F + s, z, v(c[0])); w.set(x, F + s + 1, z, s > 3 ? m("billiard_step") : step(Blocks.DARK_OAK_STAIRS, S, false)); }
        }
    }
}
