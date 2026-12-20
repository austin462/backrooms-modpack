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

    private final ChunkAccess chunk;
    private final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
    private final int minY, maxY;

    private final ResourceKey<LootTable> loot;

    public Writer(ChunkAccess chunk) { this(chunk, SUPPLY); }

    /** loot：這一層補給箱的戰利品表（有專屬物品的層用 chests/levels/<層>）。 */
    public Writer(ChunkAccess chunk, ResourceKey<LootTable> loot) {
        this.chunk = chunk;
        this.loot = loot;
        this.minY = chunk.getMinBuildHeight();
        this.maxY = chunk.getMaxBuildHeight();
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
        chunk.setBlockState(m.set(x, y, z), s, false);
    }

    /** 填滿 y0..y1（含兩端） */
    public void fill(int x, int y0, int y1, int z, BlockState s) {
        for (int y = y0; y <= y1; y++) set(x, y, z, s);
    }

    public void chest(int x, int y, int z, Direction facing, long lootSeed) {
        BlockState st = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        set(x, y, z, st);
        ChestBlockEntity be = new ChestBlockEntity(new BlockPos(x, y, z), st);
        be.setLootTable(loot, lootSeed);
        chunk.setBlockEntity(be);
    }
}
