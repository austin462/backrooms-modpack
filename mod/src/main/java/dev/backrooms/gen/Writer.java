package dev.backrooms.gen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.storage.loot.LootTable;
import dev.backrooms.BackroomsMod;

/** 把方塊寫進正在生成的區塊。座標都是世界座標。 */
public final class Writer {
    public static final ResourceKey<LootTable> SUPPLY = ResourceKey.create(Registries.LOOT_TABLE, BackroomsMod.id("chests/supply"));

    /** 不寫進區塊，而是交給別人（量某一柱原本長怎樣、或重排已經存在的區塊）。 */
    public interface Sink { void set(int x, int y, int z, BlockState s); }

    private final ChunkAccess chunk;
    private final Sink sink;
    private final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
    private final int minY, maxY;

    private final ResourceKey<LootTable> loot;

    public Writer(ChunkAccess chunk) { this(chunk, SUPPLY); }

    /** loot：這一層補給箱的戰利品表（有專屬物品的層用 chests/levels/<層>）。 */
    public Writer(ChunkAccess chunk, ResourceKey<LootTable> loot) {
        this.chunk = chunk;
        this.sink = null;
        this.loot = loot;
        this.minY = chunk.getMinBuildHeight();
        this.maxY = chunk.getMaxBuildHeight();
    }

    public Writer(Sink sink, int minY, int maxY) {
        this.chunk = null;
        this.sink = sink;
        this.loot = SUPPLY;
        this.minY = minY;
        this.maxY = maxY;
    }

    private static final java.util.Set<String> LEVEL_LOOT = loadLevelLoot();

    private static java.util.Set<String> loadLevelLoot() {
        var in = Writer.class.getResourceAsStream("/backrooms_object_loot.json");
        if (in == null) return java.util.Set.of();
        var set = new java.util.HashSet<String>();
        com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8))
                .getAsJsonArray().forEach(e -> set.add(e.getAsString()));
        return set;
    }

    /** 某一層的補給箱戰利品表。 */
    public static ResourceKey<LootTable> lootFor(String levelId) {
        return LEVEL_LOOT.contains(levelId) ? ResourceKey.create(Registries.LOOT_TABLE, BackroomsMod.id("chests/levels/" + levelId)) : SUPPLY;
    }

    public void set(int x, int y, int z, BlockState s) {
        if (y < minY || y >= maxY) return;
        if (sink != null) { sink.set(x, y, z, s); return; }
        // 看不見的補光不能把燈柱、欄杆挖出一個洞
        if (s.is(net.minecraft.world.level.block.Blocks.LIGHT) && chunk.getBlockState(m.set(x, y, z)).blocksMotion()) return;
        if (s.getBlock() instanceof dev.backrooms.block.ExitDoorBlock) {
            BlockState under = y > minY ? chunk.getBlockState(m.set(x, y - 1, z)) : null;
            boolean upper = under != null && under.is(s.getBlock()) && !under.getValue(dev.backrooms.block.ExitDoorBlock.UPPER);
            s = s.setValue(dev.backrooms.block.ExitDoorBlock.UPPER, upper);
        }
        chunk.setBlockState(m.set(x, y, z), s, false);
        // 欄杆、玻璃片、柵欄、樓梯轉角：區塊完成時依鄰居連起來（跨區塊也會），和原版結構的做法一樣
        if (s.getBlock() instanceof net.minecraft.world.level.block.CrossCollisionBlock || s.getBlock() instanceof net.minecraft.world.level.block.WallBlock || s.getBlock() instanceof net.minecraft.world.level.block.StairBlock)
            chunk.markPosForPostprocessing(m);
    }

    /** 填滿 y0..y1（含兩端） */
    public void fill(int x, int y0, int y1, int z, BlockState s) {
        for (int y = y0; y <= y1; y++) set(x, y, z, s);
    }

    public void chest(int x, int y, int z, Direction facing, long lootSeed) {
        BlockState st = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        set(x, y, z, st);
        if (sink != null) return;
        ChestBlockEntity be = new ChestBlockEntity(new BlockPos(x, y, z), st);
        be.setLootTable(loot, lootSeed);
        chunk.setBlockEntity(be);
    }

    /** 講台上放一本已經寫好的書；pages 是語言鍵。 */
    public void lectern(int x, int y, int z, Direction facing, String titleKey, java.util.List<String> pages) {
        BlockState st = Blocks.LECTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LecternBlock.FACING, facing)
                .setValue(net.minecraft.world.level.block.LecternBlock.HAS_BOOK, true);
        set(x, y, z, st);
        if (sink != null) return;
        var book = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WRITTEN_BOOK);
        var list = pages.stream().map(k -> net.minecraft.server.network.Filterable.passThrough(
                (net.minecraft.network.chat.Component) net.minecraft.network.chat.Component.translatable(k))).toList();
        book.set(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT, new net.minecraft.world.item.component.WrittenBookContent(
                net.minecraft.server.network.Filterable.passThrough("M.E.G."), "M.E.G.", 0, list, true));
        book.set(net.minecraft.core.component.DataComponents.ITEM_NAME, net.minecraft.network.chat.Component.translatable(titleKey));
        var be = new net.minecraft.world.level.block.entity.LecternBlockEntity(new BlockPos(x, y, z), st);
        be.setBook(book);
        chunk.setBlockEntity(be);
    }
}
