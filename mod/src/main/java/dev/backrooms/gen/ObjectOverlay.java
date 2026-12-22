package dev.backrooms.gen;

import static dev.backrooms.gen.G.*;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dev.backrooms.BackroomsMod;
import dev.backrooms.Levels;
import dev.backrooms.ModBlocks;
import dev.backrooms.block.LooseItemBlock;
import dev.backrooms.block.PropBlock;
import dev.backrooms.obj.Obj;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * 地形蓋好之後，照 Wiki 寫的地點把物品放進世界裡：地上、角落、牆上、桌上、結構深處……
 * 放什麼、放哪裡、多少見，寫在 backrooms_places.json（來源：tools/objects_def.py 的 place=）。
 */
public final class ObjectOverlay {
    /** what：item:<id> 或 block:<id>；spot：floor、corner、dark、wall、embed、table；chance：每個區塊的機率。 */
    public record Place(String what, int v, int lo, int hi, List<String> levels, List<String> kinds, String spot, double chance, boolean lock) {}

    private static final List<Place> ALL = load();
    private static final Map<String, List<Place>> CACHE = new ConcurrentHashMap<>();

    private static List<Place> load() {
        var in = ObjectOverlay.class.getResourceAsStream("/backrooms_places.json");
        return in == null ? List.of() : new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<List<Place>>() {}.getType());
    }

    private static List<Place> forLevel(String id) {
        return CACHE.computeIfAbsent(id, k -> {
            var ph = Levels.PLACEHOLDERS.get(k);
            List<Place> out = new ArrayList<>();
            for (Place p : ALL) if (p.levels.contains("*") || p.levels.contains(k) || (ph != null && p.kinds.contains(ph.kind().name()))) out.add(p);
            return out;
        });
    }

    /** 給指令和測試用：這一層會放哪些東西。 */
    public static List<Place> list(String id) { return forLevel(id); }

    public static void apply(ChunkAccess c, String level, long seed) {
        int cx = c.getPos().x, cz = c.getPos().z;
        List<Place> places = forLevel(level);
        for (int i = 0; i < places.size(); i++) {
            Place p = places.get(i);
            long salt = 9000 + Math.floorMod((long) (p.what + p.v + p.spot).hashCode(), 100000L);   // 跟清單順序無關
            if (u(seed, cx, cz, salt) >= p.chance) continue;
            int n = p.lo + ri(seed, cx, cz, salt + 1, p.hi - p.lo + 1);
            for (int t = 0; t < 60; t++) {
                int x = 1 + ri(seed, cx * 61L + t, cz, salt + 2, 14), z = 1 + ri(seed, cx, cz * 61L + t, salt + 3, 14);
                if (tryPut(c, p, x, z, n, h(seed, cx * 31L + t, cz, salt + 4), t > 40)) break;
            }
        }
    }

    private static boolean tryPut(ChunkAccess c, Place p, int x, int z, int n, long rnd, boolean loose) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int bx = c.getPos().getMinBlockX(), bz = c.getPos().getMinBlockZ();
        // 這一柱裡所有「腳下是地板、上面兩格空的」高度
        List<Integer> ys = new ArrayList<>();
        int top = 0;
        for (int y = Layout.FLOOR - 24; y < 250; y++) if (!c.getBlockState(m.set(x, y, z)).isAir()) top = y;
        boolean indoor = top > Layout.FLOOR + 2;
        for (int y = Math.max(1, Layout.FLOOR - 24); y <= top + 1 && y < 250; y++) {
            BlockState below = c.getBlockState(m.set(x, y - 1, z));
            if (!below.isSolid() || below.getBlock() instanceof PropBlock) continue;
            if (!c.getBlockState(m.set(x, y, z)).isAir() || !c.getBlockState(m.set(x, y + 1, z)).isAir()) continue;
            if (indoor && y > top) continue;                          // 不放在屋頂上
            if (y < Layout.FLOOR - 4 && !below.is(dev.backrooms.Bounds.STRUCTURE)) continue;
            ys.add(y);
        }
        if (ys.isEmpty()) return false;
        int y = ys.get((int) Math.floorMod(rnd, (long) ys.size()));
        List<Direction> walls = new ArrayList<>();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState s = c.getBlockState(m.set(x + d.getStepX(), y, z + d.getStepZ())), s2 = c.getBlockState(m.set(x + d.getStepX(), y + 1, z + d.getStepZ()));
            if (s.isSolid() && s2.isSolid() && s.is(dev.backrooms.Bounds.STRUCTURE)) walls.add(d);
        }
        String spot = p.spot;
        Direction facing = Direction.from2DDataValue((int) Math.floorMod(rnd >>> 9, 4L));
        switch (spot) {
            case "wall" -> { if (walls.isEmpty()) return false; facing = walls.get(0).getOpposite(); y += p.what.startsWith("item:") ? 1 : 0; }
            case "corner", "dark" -> { if (walls.size() < 2 && !loose) return false; if (!walls.isEmpty()) facing = walls.get(0).getOpposite(); }
            case "back" -> { if (walls.isEmpty()) return false; facing = walls.get(0).getOpposite(); }   // 背靠著牆站著的東西
            case "embed" -> {
                if (walls.isEmpty()) return false;
                Direction d = walls.get(0);
                BlockPos at = new BlockPos(bx + x + d.getStepX(), y + (int) Math.floorMod(rnd >>> 5, 2L), bz + z + d.getStepZ());
                c.setBlockState(at, block(p.what).defaultBlockState(), false);
                return true;
            }
            case "table" -> { if (!loose && c.getBlockState(m.set(x, y - 1, z)).is(dev.backrooms.Bounds.STRUCTURE)) return false; }
            default -> { if (!walls.isEmpty() && !loose && Math.floorMod(rnd >>> 13, 2L) == 0) return false; }
        }
        BlockPos at = new BlockPos(bx + x, y, bz + z);
        if (p.what.startsWith("block:")) {
            BlockState s = block(p.what).defaultBlockState();
            if (s.hasProperty(PropBlock.FACING)) s = s.setValue(PropBlock.FACING, facing);
            c.setBlockState(at, s, false);
            return true;
        }
        if (p.what.startsWith("entity:")) {
            if (!(c instanceof net.minecraft.world.level.chunk.ProtoChunk pc)) return false;
            net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
            t.putString("id", BackroomsMod.id("companion").toString());
            t.putString("kind", p.what.substring(7));
            net.minecraft.nbt.ListTag pos = new net.minecraft.nbt.ListTag();
            for (double v : new double[]{at.getX() + 0.5, at.getY(), at.getZ() + 0.5}) pos.add(net.minecraft.nbt.DoubleTag.valueOf(v));
            t.put("Pos", pos);
            pc.addEntity(t);
            return true;
        }
        BlockState s = ModBlocks.LOOSE_ITEM.get().defaultBlockState().setValue(LooseItemBlock.FACING, spot.equals("wall") ? facing : Direction.UP);
        c.setBlockState(at, s, false);
        LooseItemBlock.Entity be = new LooseItemBlock.Entity(at, s);
        ItemStack item = Obj.stack(p.what.substring(5), n, p.v);
        if (p.v == -2) Obj.edit(item, t -> t.putBoolean("wild", true));   // 野外的仿製品
        be.item = item;
        be.locked = p.lock;
        c.setBlockEntity(be);
        return true;
    }

    private static net.minecraft.world.level.block.Block block(String what) { return BuiltInRegistries.BLOCK.get(BackroomsMod.id(what.substring(6))); }

    private ObjectOverlay() {}
}
