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
            Map.entry("level_101", Hundreds1.L101::new),
            Map.entry("level_102", Hundreds1.L102::new),
            Map.entry("level_103", Hundreds1.L103::new),
            Map.entry("level_104", Hundreds1.L104::new),
            Map.entry("level_105", Hundreds1.L105::new),
            Map.entry("level_106", Hundreds1.L106::new),
            Map.entry("level_107", Hundreds1.L107::new),
            Map.entry("level_108", Hundreds1.L108::new),
            Map.entry("level_109", Hundreds1.L109::new),
            Map.entry("level_110", Hundreds1.L110::new),
            Map.entry("level_111", Hundreds1.L111::new),
            Map.entry("level_112", Hundreds1.L112::new),
            Map.entry("level_113", Hundreds1.L113::new),
            Map.entry("level_114", Hundreds2.L114::new),
            Map.entry("level_115", Hundreds2.L115::new),
            Map.entry("level_116", Hundreds2.L116::new),
            Map.entry("level_117", Hundreds2.L117::new),
            Map.entry("level_118", Hundreds2.L118::new),
            Map.entry("level_119", Hundreds2.L119::new),
            Map.entry("level_120", Hundreds2.L120::new),
            Map.entry("level_121", Hundreds2.L121::new),
            Map.entry("level_122", Hundreds2.L122::new),
            Map.entry("level_123", Hundreds2.L123::new),
            Map.entry("level_124", Hundreds2.L124::new),
            Map.entry("level_125", Hundreds2.L125::new),
            Map.entry("level_126", Hundreds3.L126::new),
            Map.entry("level_127", Hundreds3.L127::new),
            Map.entry("level_128", Hundreds3.L128::new),
            Map.entry("level_129", Hundreds3.L129::new),
            Map.entry("level_130", Hundreds3.L130::new),
            Map.entry("level_131", Hundreds3.L131::new),
            Map.entry("level_132", Hundreds3.L132::new),
            Map.entry("level_133", Hundreds3.L133::new),
            Map.entry("level_134", Hundreds3.L134::new),
            Map.entry("level_135", Hundreds3.L135::new),
            Map.entry("level_136", Hundreds3.L136::new),
            Map.entry("level_137", Hundreds3.L137::new),
            Map.entry("level_138", Hundreds3.L138::new),
            Map.entry("level_139", Hundreds4.L139::new),
            Map.entry("level_140", Hundreds4.L140::new),
            Map.entry("level_141", Hundreds4.L141::new),
            Map.entry("level_142", Hundreds4.L142::new),
            Map.entry("level_144", Hundreds4.L144::new),
            Map.entry("level_145", Hundreds4.L145::new),
            Map.entry("level_146", Hundreds4.L146::new),
            Map.entry("level_147", Hundreds4.L147::new),
            Map.entry("level_148", Hundreds4.L148::new),
            Map.entry("level_149", Hundreds4.L149::new),
            Map.entry("level_150", Hundreds4.L150::new),
            Map.entry("level_151", Hundreds5.L151::new),
            Map.entry("level_152", Hundreds5.L152::new),
            Map.entry("level_153", Hundreds5.L153::new),
            Map.entry("level_154", Hundreds5.L154::new),
            Map.entry("level_155", Hundreds5.L155::new),
            Map.entry("level_156", Hundreds5.L156::new),
            Map.entry("level_157", Hundreds5.L157::new),
            Map.entry("level_158", Hundreds5.L158::new),
            Map.entry("level_159", Hundreds5.L159::new),
            Map.entry("level_160", Hundreds5.L160::new),
            Map.entry("level_161", Hundreds5.L161::new),
            Map.entry("level_162", Hundreds5.L162::new),
            Map.entry("level_163", Hundreds6.L163::new),
            Map.entry("level_164", Hundreds6.L164::new),
            Map.entry("level_165", Hundreds6.L165::new),
            Map.entry("level_166", Hundreds6.L166::new),
            Map.entry("level_167", Hundreds6.L167::new),
            Map.entry("level_168", Hundreds6.L168::new),
            Map.entry("level_170", Hundreds6.L170::new),
            Map.entry("level_171", Hundreds6.L171::new),
            Map.entry("level_172", Hundreds6.L172::new),
            Map.entry("level_173", Hundreds6.L173::new),
            Map.entry("level_174", Hundreds6.L174::new),
            Map.entry("level_175", Hundreds6.L175::new),
            Map.entry("level_176", Hundreds7.L176::new),
            Map.entry("level_177", Hundreds7.L177::new),
            Map.entry("level_178", Hundreds7.L178::new),
            Map.entry("level_179", Hundreds7.L179::new),
            Map.entry("level_180", Hundreds7.L180::new),
            Map.entry("level_181", Hundreds7.L181::new),
            Map.entry("level_182", Hundreds7.L182::new),
            Map.entry("level_183", Hundreds7.L183::new),
            Map.entry("level_184", Hundreds7.L184::new),
            Map.entry("level_185", Hundreds7.L185::new),
            Map.entry("level_186", Hundreds7.L186::new),
            Map.entry("level_187", Hundreds7.L187::new),
            Map.entry("level_188", Hundreds7.L188::new),
            Map.entry("level_189", Hundreds8.L189::new),
            Map.entry("level_190", Hundreds8.L190::new),
            Map.entry("level_191", Hundreds8.L191::new),
            Map.entry("level_192", Hundreds8.L192::new),
            Map.entry("level_193", Hundreds8.L193::new),
            Map.entry("level_194", Hundreds8.L194::new),
            Map.entry("level_195", Hundreds8.L195::new),
            Map.entry("level_196", Hundreds8.L196::new),
            Map.entry("level_197", Hundreds8.L197::new),
            Map.entry("level_198", Hundreds8.L198::new),
            Map.entry("level_199", Hundreds8.L199::new),
            Map.entry("level_200", Hundreds8.L200::new),
            Map.entry("level_201", TwoHundreds1.L201::new),
            Map.entry("level_202", TwoHundreds1.L202::new),
            Map.entry("level_203", TwoHundreds1.L203::new),
            Map.entry("level_204", TwoHundreds1.L204::new),
            Map.entry("level_205", TwoHundreds1.L205::new),
            Map.entry("level_206", TwoHundreds1.L206::new),
            Map.entry("level_207", TwoHundreds1.L207::new),
            Map.entry("level_208", TwoHundreds1.L208::new),
            Map.entry("level_209", TwoHundreds1.L209::new),
            Map.entry("level_210", TwoHundreds1.L210::new),
            Map.entry("level_211", TwoHundreds1.L211::new),
            Map.entry("level_212", TwoHundreds1.L212::new),
            Map.entry("level_213", TwoHundreds2.L213::new),
            Map.entry("level_214", TwoHundreds2.L214::new),
            Map.entry("level_215", TwoHundreds2.L215::new),
            Map.entry("level_216", TwoHundreds2.L216::new),
            Map.entry("level_217", TwoHundreds2.L217::new),
            Map.entry("level_218", TwoHundreds2.L218::new),
            Map.entry("level_219", TwoHundreds2.L219::new),
            Map.entry("level_220", TwoHundreds2.L220::new),
            Map.entry("level_221", TwoHundreds2.L221::new),
            Map.entry("level_222", TwoHundreds2.L222::new),
            Map.entry("level_223", TwoHundreds2.L223::new),
            Map.entry("level_224", TwoHundreds2.L224::new),
            Map.entry("level_225", TwoHundreds2.L225::new),
            Map.entry("level_226", TwoHundreds3.L226::new),
            Map.entry("level_227", TwoHundreds3.L227::new),
            Map.entry("level_228", TwoHundreds3.L228::new),
            Map.entry("level_229", TwoHundreds3.L229::new),
            Map.entry("level_230", TwoHundreds3.L230::new),
            Map.entry("level_231", TwoHundreds3.L231::new),
            Map.entry("level_232", TwoHundreds3.L232::new),
            Map.entry("level_233", TwoHundreds3.L233::new),
            Map.entry("level_234", TwoHundreds3.L234::new),
            Map.entry("level_235", TwoHundreds3.L235::new),
            Map.entry("level_237", TwoHundreds3.L237::new),
            Map.entry("level_239", TwoHundreds4.L239::new),
            Map.entry("level_240", TwoHundreds4.L240::new),
            Map.entry("level_241", TwoHundreds4.L241::new),
            Map.entry("level_242", TwoHundreds4.L242::new),
            Map.entry("level_243", TwoHundreds4.L243::new),
            Map.entry("level_244", TwoHundreds4.L244::new),
            Map.entry("level_245", TwoHundreds4.L245::new),
            Map.entry("level_246", TwoHundreds4.L246::new),
            Map.entry("level_247", TwoHundreds4.L247::new),
            Map.entry("level_248", TwoHundreds4.L248::new),
            Map.entry("level_249", TwoHundreds4.L249::new),
            Map.entry("level_250", TwoHundreds4.L250::new),
            Map.entry("level_251", TwoHundreds5.L251::new),
            Map.entry("level_252", TwoHundreds5.L252::new),
            Map.entry("level_253", TwoHundreds5.L253::new),
            Map.entry("level_255", TwoHundreds5.L255::new),
            Map.entry("level_256", TwoHundreds5.L256::new),
            Map.entry("level_257", TwoHundreds5.L257::new),
            Map.entry("level_258", TwoHundreds5.L258::new),
            Map.entry("level_259", TwoHundreds5.L259::new),
            Map.entry("level_260", TwoHundreds5.L260::new),
            Map.entry("level_261", TwoHundreds5.L261::new),
            Map.entry("level_262", TwoHundreds5.L262::new),
            Map.entry("level_263", TwoHundreds5.L263::new),
            Map.entry("level_264", TwoHundreds5.L264::new),
            Map.entry("level_265", TwoHundreds5.L265::new),
            Map.entry("level_266", TwoHundreds5.L266::new),
            Map.entry("level_267", TwoHundreds5.L267::new),
            Map.entry("level_268", TwoHundreds5.L268::new),
            Map.entry("level_269", TwoHundreds5.L269::new),
            Map.entry("level_270", TwoHundreds5.L270::new),
            Map.entry("level_273", TwoHundreds5.L273::new),
            Map.entry("level_275", TwoHundreds5.L275::new),
            Map.entry("level_276", TwoHundreds6.L276::new),
            Map.entry("level_277", TwoHundreds6.L277::new),
            Map.entry("level_278", TwoHundreds6.L278::new),
            Map.entry("level_279", TwoHundreds6.L279::new),
            Map.entry("level_280", TwoHundreds6.L280::new),
            Map.entry("level_281", TwoHundreds6.L281::new),
            Map.entry("level_282", TwoHundreds6.L282::new),
            Map.entry("level_283", TwoHundreds6.L283::new),
            Map.entry("level_284", TwoHundreds6.L284::new),
            Map.entry("level_285", TwoHundreds6.L285::new),
            Map.entry("level_287", TwoHundreds6.L287::new),
            Map.entry("level_288", TwoHundreds6.L288::new),
            Map.entry("level_289", TwoHundreds6.L289::new),
            Map.entry("level_290", TwoHundreds6.L290::new),
            Map.entry("level_291", TwoHundreds6.L291::new),
            Map.entry("level_294", TwoHundreds6.L294::new),
            Map.entry("level_295", TwoHundreds6.L295::new),
            Map.entry("level_296", TwoHundreds6.L296::new),
            Map.entry("level_298", TwoHundreds6.L298::new),
            Map.entry("level_299", TwoHundreds6.L299::new),
            Map.entry("level_300", TwoHundreds6.L300::new),
            Map.entry("level_301", ThreeHundreds1.L301::new),
            Map.entry("level_302", ThreeHundreds1.L302::new),
            Map.entry("level_303", ThreeHundreds1.L303::new),
            Map.entry("level_304", ThreeHundreds1.L304::new),
            Map.entry("level_305", ThreeHundreds1.L305::new),
            Map.entry("level_307", ThreeHundreds1.L307::new),
            Map.entry("level_308", ThreeHundreds1.L308::new),
            Map.entry("level_309", ThreeHundreds1.L309::new),
            Map.entry("level_310", ThreeHundreds1.L310::new),
            Map.entry("level_311", ThreeHundreds1.L311::new),
            Map.entry("level_312", ThreeHundreds1.L312::new),
            Map.entry("level_313", ThreeHundreds1.L313::new),
            Map.entry("level_314", ThreeHundreds1.L314::new),
            Map.entry("level_317", ThreeHundreds2.L317::new),
            Map.entry("level_320", ThreeHundreds2.L320::new),
            Map.entry("level_321", ThreeHundreds2.L321::new),
            Map.entry("level_322", ThreeHundreds2.L322::new),
            Map.entry("level_323", ThreeHundreds2.L323::new),
            Map.entry("level_325", ThreeHundreds2.L325::new),
            Map.entry("level_326", ThreeHundreds2.L326::new),
            Map.entry("level_327", ThreeHundreds2.L327::new),
            Map.entry("level_330", ThreeHundreds3.L330::new),
            Map.entry("level_333", ThreeHundreds3.L333::new),
            Map.entry("level_335", ThreeHundreds3.L335::new),
            Map.entry("level_337", ThreeHundreds3.L337::new),
            Map.entry("level_340", ThreeHundreds3.L340::new),
            Map.entry("level_343", ThreeHundreds3.L343::new),
            Map.entry("level_345", ThreeHundreds3.L345::new),
            Map.entry("level_350", ThreeHundreds3.L350::new),
            Map.entry("level_352", ThreeHundreds3.L352::new),
            Map.entry("level_353", ThreeHundreds3.L353::new),
            Map.entry("level_356", ThreeHundreds4.L356::new),
            Map.entry("level_357", ThreeHundreds4.L357::new),
            Map.entry("level_360", ThreeHundreds4.L360::new),
            Map.entry("level_363", ThreeHundreds4.L363::new),
            Map.entry("level_365", ThreeHundreds4.L365::new),
            Map.entry("level_368", ThreeHundreds4.L368::new),
            Map.entry("level_369", ThreeHundreds4.L369::new),
            Map.entry("level_370", ThreeHundreds4.L370::new),
            Map.entry("level_371", ThreeHundreds5.L371::new),
            Map.entry("level_372", ThreeHundreds5.L372::new),
            Map.entry("level_373", ThreeHundreds5.L373::new),
            Map.entry("level_374", ThreeHundreds5.L374::new),
            Map.entry("level_375", ThreeHundreds5.L375::new),
            Map.entry("level_380", ThreeHundreds5.L380::new),
            Map.entry("level_381", ThreeHundreds5.L381::new),
            Map.entry("level_386", ThreeHundreds5.L386::new),
            Map.entry("level_387", ThreeHundreds6.L387::new),
            Map.entry("level_388", ThreeHundreds6.L388::new),
            Map.entry("level_389", ThreeHundreds6.L389::new),
            Map.entry("level_395", ThreeHundreds6.L395::new),
            Map.entry("level_398", ThreeHundreds6.L398::new),
            Map.entry("level_400", ThreeHundreds6.L400::new),
            Map.entry("the_will", WillLayout::new),
            Map.entry("frontrooms", FrontLayout::new),
            Map.entry("level_37", Level37Layout::new));

    /** 100 以後、沒有專屬地形的層。 */
    public static boolean unbuilt(int n) { return n > 100 && !LAYOUTS.containsKey("level_" + n); }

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

    public static String genTest(int chunks) {
        var bad = new java.util.concurrent.ConcurrentSkipListMap<String, String>();
        LAYOUTS.entrySet().parallelStream().forEach(en -> {
            Layout l = en.getValue().get(); var r = new java.util.Random(en.getKey().hashCode());
            Writer w = new Writer((x, y, z, s) -> { if (s == null) throw new NullPointerException("null block at y=" + y); }, 0, 256);
            for (int i = 0; i < chunks; i++) {
                long seed = r.nextLong(); int cx = r.nextInt(2400) - 1200, cz = r.nextInt(2400) - 1200;
                for (int k = 0; k < 256; k++) try { l.column(w, (cx << 4) + (k & 15), (cz << 4) + (k >> 4), seed); } catch (RuntimeException e) {
                    StackTraceElement at = java.util.Arrays.stream(e.getStackTrace()).filter(t -> t.getClassName().contains("$L") || t.getClassName().contains("gen.")).skip(e.getStackTrace()[0].getClassName().endsWith("Writer") ? 1 : 0).findFirst().orElse(e.getStackTrace()[0]);
                    bad.merge(en.getKey() + " " + e + " " + at.getFileName() + ":" + at.getLineNumber(), "1", (p, q) -> String.valueOf(Integer.parseInt(p) + 1));
                }
            }
        });
        return "gentest " + LAYOUTS.size() + " 層 × " + chunks + " 區塊，錯誤 " + bad.size() + "：" + bad;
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
