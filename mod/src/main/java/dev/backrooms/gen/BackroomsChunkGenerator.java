package dev.backrooms.gen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.backrooms.BackroomsMod;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BackroomsChunkGenerator extends ChunkGenerator {
    public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, BackroomsMod.MODID);

    public static final MapCodec<BackroomsChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource),
            Codec.STRING.fieldOf("layout").forGetter(g -> g.layoutName)
    ).apply(i, i.stable(BackroomsChunkGenerator::new)));

    static {
        GENERATORS.register("backrooms", () -> CODEC);
    }

    private static final Map<String, Supplier<Layout>> LAYOUTS = Map.ofEntries(
            Map.entry("level_0", Level0Layout::new),
            Map.entry("level_1", Level1Layout::new),
            Map.entry("level_2", Level2Layout::new),
            Map.entry("level_3", Level3Layout::new),
            Map.entry("level_4", Level4Layout::new),
            Map.entry("level_5", Level5Layout::new),
            Map.entry("level_6", Level6Layout::new),
            Map.entry("level_7", Level7Layout::new),
            Map.entry("level_8", Level8Layout::new),
            Map.entry("level_9", Level9Layout::new),
            Map.entry("level_10", Level10Layout::new),
            Map.entry("level_11", Level11Layout::new),
            Map.entry("level_12", Level12Layout::new),
            Map.entry("level_13", Level13Layout::new),
            Map.entry("level_14", () -> new WildLayout(WildLayout.Kind.FOREST)),
            Map.entry("level_15", Level15Layout::new),
            Map.entry("level_16", Level16Layout::new),
            Map.entry("level_17", Level17Layout::new),
            Map.entry("level_18", Level18Layout::new),
            Map.entry("level_19", Level19Layout::new),
            Map.entry("level_20", Level20Layout::new),
            Map.entry("meadow", () -> new VisitLayout("meadow")),
            Map.entry("book_loop", () -> new VisitLayout("book_loop")),
            Map.entry("home", () -> new VisitLayout("home")),
            Map.entry("sack", () -> new VisitLayout("sack")),
            Map.entry("level_21", Twenties.L21::new),
            Map.entry("level_22", Twenties.L22::new),
            Map.entry("level_23", Twenties.L23::new),
            Map.entry("level_24", Twenties.L24::new),
            Map.entry("level_25", Twenties.L25::new),
            Map.entry("level_26", Twenties.L26::new),
            Map.entry("level_27", Twenties.L27::new),
            Map.entry("level_28", Twenties.L28::new),
            Map.entry("level_29", Twenties.L29::new),
            Map.entry("level_30", Twenties.L30::new),
            Map.entry("level_31", Thirties.L31::new),
            Map.entry("level_32", Thirties.L32::new),
            Map.entry("level_33", Thirties.L33::new),
            Map.entry("level_34", Thirties.L34::new),
            Map.entry("level_35", Thirties.L35::new),
            Map.entry("level_36", Thirties.L36::new),
            Map.entry("level_38", Thirties.L38::new),
            Map.entry("level_39", Thirties.L39::new),
            Map.entry("level_40", Thirties.L40::new),
            Map.entry("level_41", Forties.L41::new),
            Map.entry("level_42", Forties.L42::new),
            Map.entry("level_43", Forties.L43::new),
            Map.entry("level_44", Forties.L44::new),
            Map.entry("level_45", Forties.L45::new),
            Map.entry("level_46", Forties.L46::new),
            Map.entry("level_47", Forties.L47::new),
            Map.entry("level_48", Forties.L48::new),
            Map.entry("level_49", Forties.L49::new),
            Map.entry("level_50", Forties.L50::new),
            Map.entry("level_51", Fifties.L51::new),
            Map.entry("level_52", Fifties.L52::new),
            Map.entry("level_53", Fifties.L53::new),
            Map.entry("level_54", Fifties.L54::new),
            Map.entry("level_55", Fifties.L55::new),
            Map.entry("level_56", Fifties.L56::new),
            Map.entry("level_57", Fifties.L57::new),
            Map.entry("level_58", Fifties.L58::new),
            Map.entry("level_59", Fifties.L59::new),
            Map.entry("level_60", Fifties.L60::new),
            Map.entry("level_61", Sixties.L61::new),
            Map.entry("level_62", Sixties.L62::new),
            Map.entry("level_63", Sixties.L63::new),
            Map.entry("level_64", Sixties.L64::new),
            Map.entry("level_65", Sixties.L65::new),
            Map.entry("level_66", Sixties.L66::new),
            Map.entry("level_67", Sixties.L67::new),
            Map.entry("level_68", Sixties.L68::new),
            Map.entry("level_69", Sixties.L69::new),
            Map.entry("level_70", Sixties.L70::new),
            Map.entry("level_71", Seventies.L71::new),
            Map.entry("level_72", Seventies.L72::new),
            Map.entry("level_73", Seventies.L73::new),
            Map.entry("level_74", Seventies.L74::new),
            Map.entry("level_75", Seventies.L75::new),
            Map.entry("level_76", Seventies.L76::new),
            Map.entry("level_77", Seventies.L77::new),
            Map.entry("level_78", Seventies.L78::new),
            Map.entry("level_79", Seventies.L79::new),
            Map.entry("level_80", Seventies.L80::new),
            Map.entry("level_81", Eighties.L81::new),
            Map.entry("level_82", Eighties.L82::new),
            Map.entry("level_83", Eighties.L83::new),
            Map.entry("level_84", Eighties.L84::new),
            Map.entry("level_85", Eighties.L85::new),
            Map.entry("level_86", Eighties.L86::new),
            Map.entry("level_87", Eighties.L87::new),
            Map.entry("level_88", Eighties.L88::new),
            Map.entry("level_89", Eighties.L89::new),
            Map.entry("level_90", Eighties.L90::new),
            Map.entry("level_91", Nineties.L91::new),
            Map.entry("level_92", Nineties.L92::new),
            Map.entry("level_93", Nineties.L93::new),
            Map.entry("level_94", Nineties.L94::new),
            Map.entry("level_95", Nineties.L95::new),
            Map.entry("level_96", Nineties.L96::new),
            Map.entry("level_97", Nineties.L97::new),
            Map.entry("level_98", Nineties.L98::new),
            Map.entry("level_99", Nineties.L99::new),
            Map.entry("level_100", Nineties.L100::new),
            Map.entry("level_37", Level37Layout::new));

    private final String layoutName;
    private Layout layout;

    public BackroomsChunkGenerator(BiomeSource biomeSource, String layoutName) {
        super(biomeSource);
        this.layoutName = layoutName;
    }

    private Layout layout() {
        if (layout == null) {
            Supplier<Layout> s = LAYOUTS.get(layoutName);
            var ph = dev.backrooms.Levels.PLACEHOLDERS.get(layoutName);
            if (s == null && ph != null) s = () -> PlaceholderLayout.create(ph);
            if (s == null) throw new IllegalArgumentException("Unknown backrooms layout: " + layoutName);
            layout = s.get();
        }
        return layout;
    }

    public long seed(RandomState rs) {
        return rs.getOrCreateRandomFactory(BackroomsMod.id("layout/" + layoutName)).at(0, 0, 0).nextLong();
    }

    public Layout layoutFor() { return layout(); }

    /** 這一柱（x,z）原本生成出來是什麼樣子，不管後來被挖成怎樣。沒寫到的地方是 null（空氣）。 */
    public BlockState[] probe(RandomState rs, int x, int z) {
        BlockState[] col = new BlockState[256];
        Writer w = new Writer((bx, y, bz, st) -> { if (bx == x && bz == z) col[y] = st.isAir() ? null : st; }, 0, 256);
        long seed = seed(rs);
        layout().column(w, x, z, seed);
        ThresholdOverlay.apply(w, layoutName, x >> 4, z >> 4, seed);
        return col;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() { return CODEC; }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState, StructureManager structures, ChunkAccess chunk) {
        Writer w = new Writer(chunk, Writer.lootFor(layoutName));
        long seed = seed(randomState);
        layout().generate(w, chunk.getPos().x, chunk.getPos().z, seed);
        ThresholdOverlay.apply(w, layoutName, chunk.getPos().x, chunk.getPos().z, seed);
        ObjectOverlay.apply(chunk, layoutName, seed);
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomes, StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {}

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState randomState, ChunkAccess chunk) {}

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {}

    @Override
    public int getGenDepth() { return 256; }

    @Override
    public int getSeaLevel() { return Layout.FLOOR; }

    @Override
    public int getMinY() { return 0; }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState randomState) {
        return Layout.FLOOR + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
        BlockState[] states = new BlockState[level.getHeight()];
        Arrays.fill(states, Blocks.AIR.defaultBlockState());
        return new NoiseColumn(level.getMinBuildHeight(), states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos) {
        info.add("Backrooms layout: " + layoutName);
    }
}
