package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;
import static dev.backrooms.gen.Outdoor.*;

import dev.backrooms.Levels;
import dev.backrooms.ModBlocks;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Level 21–999 的佔位地形。每層的「種類」由 tools/gen_data.py 依 Wiki 描述的關鍵字挑選
 * （森林、沙漠、海洋、城市、旅館、辦公室……），寫在 backrooms_placeholders.json。
 * 之後做專屬巨構時，在 BackroomsChunkGenerator 換成自己的 Layout 即可，連結圖不用改。
 */
public final class PlaceholderLayout {
    /** 室內種類：用房間網格，換材質與尺寸。 */
    public enum Kind {
        LIMINAL(true, 26, 12), OFFICE(true, 44, 12), HOTEL(true, 24, 12), MALL(true, 60, 24), SCHOOL(true, 30, 12),
        HOSPITAL(true, 28, 12), WAREHOUSE(true, 72, 44), INDUSTRIAL(true, 30, 22), POOL(true, 36, 20), HOUSE(true, 20, 11),
        LIBRARY(true, 28, 24), DARK(true, 20, 16), CAVE(true, 24, 22), CONCRETE(true, 44, 20),
        FIELD(false, 0, 0), FOREST(false, 0, 0), DESERT(false, 0, 0), SNOW(false, 0, 0), OCEAN(false, 0, 0), CITY(false, 0, 0);

        public final boolean indoor;
        final int cell, height;
        Kind(boolean indoor, int cell, int height) { this.indoor = indoor; this.cell = cell; this.height = height; }
    }

    // 用 DeferredBlock（不是 Block）：這個類別在方塊註冊前就會被載入
    @SuppressWarnings("unchecked")
    static final DeferredBlock<Block>[] WALLPAPERS = new DeferredBlock[] { ModBlocks.YELLOW_WALLPAPER, ModBlocks.STAINED_DRYWALL,
            ModBlocks.APARTMENT_WALLPAPER, ModBlocks.DRYWALL, ModBlocks.HOTEL_WALLPAPER, ModBlocks.NURSERY_WALLPAPER,
            ModBlocks.VINYL_SIDING, ModBlocks.LAB_PANEL };
    @SuppressWarnings("unchecked")
    static final DeferredBlock<Block>[] CARPETS = new DeferredBlock[] { ModBlocks.DAMP_CARPET, ModBlocks.OFFICE_CARPET,
            ModBlocks.HALLWAY_CARPET, ModBlocks.WAITING_CARPET, ModBlocks.HOTEL_CARPET, ModBlocks.LINOLEUM };

    static BlockState m(DeferredBlock<? extends Block> b) { return b.get().defaultBlockState(); }
    static BlockState s(Block b) { return b.defaultBlockState(); }

    public static Palette palette(Kind k, int variant) {
        BlockState lamp = ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState(), tile = ModBlocks.CEILING_TILE.get().defaultBlockState(),
                bulb = ModBlocks.DIM_BULB.get().defaultBlockState();
        int v = Math.floorMod(variant, 64);
        return switch (k) {
            case LIMINAL -> new Palette(m(CARPETS[v % CARPETS.length]), m(WALLPAPERS[v % WALLPAPERS.length]), tile, lamp);
            case OFFICE -> new Palette(m(ModBlocks.OFFICE_CARPET), m(v % 3 == 0 ? ModBlocks.STAINED_DRYWALL : ModBlocks.DRYWALL), tile, lamp);
            case HOTEL -> new Palette(ModBlocks.HOTEL_CARPET.get().defaultBlockState(), ModBlocks.HOTEL_WALLPAPER.get().defaultBlockState(), m(ModBlocks.HOTEL_WAINSCOT), bulb);
            case MALL -> new Palette(m(ModBlocks.WAITING_TILE), m(ModBlocks.DRYWALL), tile, lamp);
            case SCHOOL -> new Palette(m(ModBlocks.LINOLEUM), v % 2 == 0 ? s(Blocks.LIGHT_BLUE_TERRACOTTA) : m(ModBlocks.STAINED_DRYWALL), tile, lamp);
            case HOSPITAL -> new Palette(m(ModBlocks.LAB_FLOOR), m(ModBlocks.LAB_PANEL), tile, lamp);
            case WAREHOUSE -> new Palette(m(ModBlocks.CONCRETE_FLOOR), m(ModBlocks.WAREHOUSE_CONCRETE), m(ModBlocks.METAL_GRATING), bulb);
            case INDUSTRIAL -> new Palette(m(ModBlocks.METAL_GRATING), m(v % 2 == 0 ? ModBlocks.INDUSTRIAL_PANEL : ModBlocks.GRIMY_BRICK), m(ModBlocks.RUSTY_PIPES), bulb);
            case POOL -> new Palette(ModBlocks.POOL_TILE.get().defaultBlockState(), ModBlocks.POOL_TILE.get().defaultBlockState(),
                    ModBlocks.POOL_TILE.get().defaultBlockState(), ModBlocks.POOL_LIGHT.get().defaultBlockState());
            case HOUSE -> new Palette(v % 2 == 0 ? s(Blocks.OAK_PLANKS) : m(ModBlocks.HALLWAY_CARPET), m(v % 2 == 0 ? ModBlocks.APARTMENT_WALLPAPER : ModBlocks.DRYWALL), m(ModBlocks.DRYWALL), m(ModBlocks.DIM_BULB));
            case LIBRARY -> new Palette(s(Blocks.DARK_OAK_PLANKS), s(Blocks.BOOKSHELF), s(Blocks.DARK_OAK_PLANKS), s(Blocks.GLOWSTONE));
            case DARK -> new Palette(m(ModBlocks.BLACK_PLASTER), m(ModBlocks.BLACK_PLASTER), m(ModBlocks.BLACK_PLASTER), m(ModBlocks.BLACK_PLASTER));
            case CAVE -> new Palette(s(Blocks.TUFF), s(v % 2 == 0 ? Blocks.STONE : Blocks.DEEPSLATE), s(Blocks.STONE), s(Blocks.SHROOMLIGHT));
            case CONCRETE -> new Palette(m(ModBlocks.CONCRETE_FLOOR), m(v % 2 == 0 ? ModBlocks.WAREHOUSE_CONCRETE : ModBlocks.WET_CONCRETE), m(ModBlocks.WAREHOUSE_CONCRETE), lamp);
            case FIELD -> new Palette(s(Blocks.GRASS_BLOCK), s(Blocks.OAK_PLANKS), s(Blocks.OAK_LEAVES), s(Blocks.SHROOMLIGHT));
            case FOREST -> new Palette(s(Blocks.GRASS_BLOCK), s(Blocks.DARK_OAK_LOG), s(Blocks.DARK_OAK_LEAVES), s(Blocks.OCHRE_FROGLIGHT));
            case DESERT -> new Palette(s(Blocks.SAND), s(Blocks.SANDSTONE), s(Blocks.SMOOTH_SANDSTONE), s(Blocks.GLOWSTONE));
            case SNOW -> new Palette(s(Blocks.SNOW_BLOCK), s(Blocks.PACKED_ICE), s(Blocks.SNOW_BLOCK), s(Blocks.SEA_LANTERN));
            case OCEAN -> new Palette(s(Blocks.SAND), s(Blocks.PRISMARINE_BRICKS), s(Blocks.LIGHT_GRAY_CONCRETE), s(Blocks.SEA_LANTERN));
            case CITY -> new Palette(m(ModBlocks.ASPHALT), m(ModBlocks.CURTAIN_WALL), m(ModBlocks.SIDEWALK), s(Blocks.SEA_LANTERN));
        };
    }

    public static Layout create(Levels.Placeholder p) { return new Return(p.kind(), base(p)); }

    /** 每 48 格一定有一扇綠色的門：回到上一個做好的層。每一層樓都有。 */
    record Return(Kind kind, Layout in) implements Layout {
        static final int P = 48;

        /** 這一格的門在哪（方塊座標 x, z）。 */
        static int[] door(Kind kind, long seed, int x, int z) {
            int cx = fd(x, P), cz = fd(z, P);
            if (kind == Kind.OCEAN) return new int[] {cx * P + 12, cz * P + 12};                              // 小島中間
            if (kind == Kind.CITY) return new int[] {fd(cx * P + 20, 32) * 32 + 7, cz * P + 24};             // 人行道上
            int c = kind.indoor ? kind.cell : P, k = kind.indoor ? Math.max(1, P / c) : 1;                     // 房間正中央附近，不會卡在牆裡
            return new int[] {fd(cx * P + ri(seed, cx, cz, 701, P / 2), c) * c + c / 2 + (k & 1), cz * P + 8 + ri(seed, cx, cz, 702, 32)};
        }

        @Override public net.minecraft.core.BlockPos spawn(int x, int z, long seed) { return in.spawn(x, z, seed); }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            in.column(w, x, z, seed);
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                int[] d = door(kind, seed, x + i * P, z + j * P);
                int ax = Math.abs(x - d[0]), az = Math.abs(z - d[1]);
                if (ax > 2 || az > 2) continue;
                w.fill(x, F + 1, F + 4, z, Blocks.AIR.defaultBlockState());
                if (ax == 0 && az == 0) { w.fill(x, F + 1, F + 2, z, m(ModBlocks.RETURN_DOOR)); w.set(x, F + 3, z, m(ModBlocks.EXIT_SIGN)); }
                return;
            }
        }
    }

    private static Layout base(Levels.Placeholder p) {
        Kind k = p.kind();
        if (k.indoor) {
            Palette pal = palette(k, p.variant());
            return new RoomsLayout(p.id(), k.cell, k.height, pal.floor(), pal.wall(), pal.ceiling(), pal.light()) {
                {
                    // 全部照巨構的尺度：燈很疏、門跟著房間變少，所以每段牆的機率要高一點
                    lightStep = 8; lightChance = 0.6; atriumChance = 0.4; chestChance = 0.1;
                    storeys = k.height >= 40 ? 2 : k.height >= 20 ? 3 : 6;
                    switch (k) {
                        case DARK -> { lightChance = 0; openChance = 0.7; missingChance = 0.1; }
                        case CAVE -> { lightChance = 0.12; openChance = 0.5; missingChance = 0.45; }
                        case WAREHOUSE -> { lightStep = 18; missingChance = 0.6; }
                        case MALL -> { openChance = 0.5; missingChance = 0.45; }
                        case HOUSE -> { lightStep = 10; lightChance = 0.5; }
                        default -> { }
                    }
                    doorChance = 0.3;
                }
            };
        }
        return new Outside(p.id(), k);
    }

    /** 室外佔位地形：地面 + 稀疏的特徵；出口門是立在空地上的門框。 */
    static final class Outside implements Layout {
        final String id;
        final Kind kind;
        final BlockState water = Blocks.WATER.defaultBlockState();
        final BlockState leaves = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);

        Outside(String id, Kind kind) { this.id = id; this.kind = kind; }

        @Override
        public void column(Writer w, int x, int z, long seed) {
            switch (kind) {
                case OCEAN -> {
                    // 海：每 24 格附近有一座小島（可以站的地方）
                    int cx = fd(x, 24), cz = fd(z, 24);
                    int ix = cx * 24 + 12, iz = cz * 24 + 12, r = 3 + ri(seed, cx, cz, 1, 3);
                    int d2 = (x - ix) * (x - ix) + (z - iz) * (z - iz);
                    w.set(x, 0, z, BEDROCK);
                    w.fill(x, 1, F - 12, z, STONE);
                    w.fill(x, F - 11, F - 9, z, Blocks.SAND.defaultBlockState());
                    if (d2 <= r * r) { w.fill(x, F - 8, F, z, Blocks.SAND.defaultBlockState()); }
                    else { w.fill(x, F - 8, F, z, water); return; }
                }
                case DESERT -> ground(w, x, z, Blocks.SAND.defaultBlockState());
                case SNOW -> {
                    ground(w, x, z, Blocks.SNOW_BLOCK.defaultBlockState());
                    int cx = fd(x, 9), cz = fd(z, 9);
                    if (u(seed, cx, cz, 2) < 0.35) {
                        int tx = cx * 9 + 2 + ri(seed, cx, cz, 3, 5), tz = cz * 9 + 2 + ri(seed, cx, cz, 4, 5);
                        int dx = Math.abs(x - tx), dz = Math.abs(z - tz);
                        if (dx == 0 && dz == 0) { w.fill(x, F + 1, F + 6, z, Blocks.SPRUCE_LOG.defaultBlockState()); w.set(x, F + 7, z, leaves); return; }
                        if (dx + dz <= 2) { w.fill(x, F + 3, F + 6 - dx - dz, z, leaves); return; }
                    }
                }
                case FOREST -> {
                    ground(w, x, z, GRASS);
                    for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                        int cx = fd(x, 8) + dx, cz = fd(z, 8) + dz;
                        if (u(seed, cx, cz, 5) > 0.7) continue;
                        if (tree(w, x, z, cx * 8 + 2 + ri(seed, cx, cz, 6, 4), cz * 8 + 2 + ri(seed, cx, cz, 7, 4), 13 + ri(seed, cx, cz, 8, 10))) return;
                    }
                }
                case CITY -> { city(w, x, z, seed); return; }
                default -> {   // FIELD
                    ground(w, x, z, GRASS);
                    if (u(seed, x, z, 9) < 0.15) w.set(x, F + 1, z, Blocks.SHORT_GRASS.defaultBlockState());
                    else if (u(seed, x, z, 10) < 0.002) lamp(w, x, z);
                }
            }
            features(w, x, z, seed);
        }

        /** 出口：空地上孤零零的門框，（切出見 ThinWalls）。 */
        void features(Writer w, int x, int z, long seed) {
            double r = u(seed, x, z, 11);
            if (r < 0.0004) {
                BlockState door = Exits.door(id, h(seed, x, z, 12));
                if (door != null) { w.fill(x, F + 1, F + 2, z, door); w.set(x, F + 3, z, ModBlocks.EXIT_SIGN.get().defaultBlockState()); }
            } else if (r < 0.0009) {
                w.chest(x, F + 1, z, net.minecraft.core.Direction.SOUTH, h(seed, x, z, 13));
            }
        }

        /** 城市：道路網格 + 方盒子大樓；門開在大樓正面。 */
        void city(Writer w, int x, int z, long seed) {
            int ox = fm(x, 32), oz = fm(z, 32), bx = fd(x, 32), bz = fd(z, 32);
            ground(w, x, z, ox < 6 || oz < 6 ? ASPHALT : SIDEWALK);
            if (ox < 6 || oz < 6) { if ((ox == 3 && fm(z, 8) < 4) || (oz == 3 && fm(x, 8) < 4)) w.set(x, F, z, LINE); return; }
            if (ox < 8 || oz < 8 || ox > 29 || oz > 29) { if ((ox == 7 || oz == 7) && fm(x + z, 12) == 0) lamp(w, x, z); return; }
            int height = 40 + ri(seed, bx, bz, 14, 120);
            boolean edge = ox == 8 || oz == 8 || ox == 29 || oz == 29;
            BlockState wall = ri(seed, bx, bz, 15, 3) == 0 ? s(Blocks.STONE_BRICKS) : m(ri(seed, bx, bz, 16, 2) == 0 ? ModBlocks.CURTAIN_WALL : ModBlocks.WAREHOUSE_CONCRETE);
            if (!edge) { w.set(x, F + height, z, wall); return; }
            for (int y = F + 1; y <= F + height; y++) {
                boolean window = fm(y - F, 4) >= 2 && fm(ox + oz, 3) != 0;
                w.set(x, y, z, window ? Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState() : wall);
            }
            if (oz == 8 && ox == 18) {   // 大樓正面的門
                BlockState door = Exits.door(id, h(seed, bx, bz, 16));
                w.fill(x, F + 1, F + 2, z, door != null ? door : Blocks.AIR.defaultBlockState());
            }
        }
    }

    private PlaceholderLayout() {}
}
