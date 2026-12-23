package dev.backrooms;

import dev.backrooms.graph.LevelGraph;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** 層與層之間的移動。目的地一律由層級連結圖（LevelGraph）決定。 */
public final class Noclip {
    /** 生存難度 5 或特別致命的層。 */
    private static final int[] DANGEROUS = {2, 3, 5, 21, 26, 32, 41, 49};
    public enum Mode { NOCLIP, DOOR, THRESHOLD }

    /** 切出：只會去這一層連結圖裡 noclip 列出的地方。 */
    public static void randomJump(ServerPlayer player) {
        // 從現實掉進來，一律醒在 Level 0
        if (player.level().dimension() == Level.OVERWORLD) {
            travel(player, Levels.LEVEL_0.key(), Mode.NOCLIP);
            return;
        }
        LevelGraph.Exit exit = LevelGraph.pick(LevelGraph.get(player.level().dimension()).noclip(), player.getRandom().nextLong());
        if (exit != null) {
            travel(player, exit.to(), Mode.NOCLIP);
        } else if (Levels.isBackrooms(player.level().dimension()) && LevelGraph.get(player.level().dimension()).all().isEmpty()) {
            // 還沒整理出口的層級：切出時回到較前面的層，不會被困住
            int r = player.getRandom().nextInt(10);
            travel(player, (r < 6 ? Levels.LEVEL_0 : r < 8 ? Levels.LEVEL_1 : Levels.LEVEL_2).key(), Mode.NOCLIP);
        } else if (unrecorded(player.level().dimension())) {
            travel(player, lastBuilt(player), Mode.NOCLIP);
        } else if (Levels.isBackrooms(player.level().dimension())) {
            // 這層切不出去：只會在同一層的別處醒來
            travel(player, player.level().dimension(), Mode.NOCLIP);
        }
    }

    private static final String BUILT = "backrooms_built";

    /** 還沒做專屬地形的層（Level 201 以後，以及 Wiki 上也沒有紀錄的 143、169）。 */
    public static boolean unrecorded(ResourceKey<Level> k) {
        String p = k.location().getPath();
        if (!k.location().getNamespace().equals(BackroomsMod.MODID) || !p.startsWith("level_")) return false;
        try { return dev.backrooms.gen.BackroomsChunkGenerator.unbuilt(Integer.parseInt(p.substring(6))); } catch (NumberFormatException e) { return false; }
    }

    /** 最近待過的、有專屬地形的層。 */
    public static ResourceKey<Level> lastBuilt(ServerPlayer p) {
        String s = p.getPersistentData().getString(BUILT);
        return s.isEmpty() ? Levels.LEVEL_1.key() : ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(s));
    }

    /** 直接到某一點（回家用），不經過連結圖。 */
    public static void to(ServerPlayer p, ServerLevel level, BlockPos at) {
        if (level != p.level()) p.getPersistentData().putString("backrooms_prev", p.level().dimension().location().toString());
        p.stopRiding();
        SpecialExits.arrived(p, at);
        arrive(p, level, at, Mode.NOCLIP);
    }

    public static void travel(ServerPlayer player, ResourceKey<Level> to, Mode mode) {
        if (to == Level.OVERWORLD) {
            sendHome(player);
            return;
        }
        var data = player.getPersistentData();
        if (LevelGraph.pseudo(to)) {
            ResourceKey<Level> back = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                    net.minecraft.resources.ResourceLocation.parse(data.contains("backrooms_prev") ? data.getString("backrooms_prev") : "backrooms:level_11"));
            boolean below = to.location().getPath().equals("below_38");
            boolean danger = to.location().getPath().equals("dangerous");
            if (below || danger || to.location().getPath().equals("anywhere") || !Levels.isBackrooms(back) || back == player.level().dimension()) {
                do back = Levels.numbered(danger ? DANGEROUS[player.getRandom().nextInt(DANGEROUS.length)] : player.getRandom().nextInt(below ? 38 : 51)); while (back == player.level().dimension());
            }
            to = back;
        }
        ServerLevel target = player.server.getLevel(to);
        if (target == null) {
            BackroomsMod.LOGGER.warn("Level graph points to missing dimension {}", to.location());
            return;
        }
        RandomSource r = player.getRandom();
        BlockPos spot = findSafe(target, r.nextInt(40000) - 20000, r.nextInt(40000) - 20000, r);
        if (to != player.level().dimension()) data.putString("backrooms_prev", player.level().dimension().location().toString());
        if (Levels.isBackrooms(player.level().dimension()) && !unrecorded(player.level().dimension()) && unrecorded(to))
            data.putString(BUILT, player.level().dimension().location().toString());
        SpecialExits.arrived(player, spot);
        arrive(player, target, spot, mode);
        if (unrecorded(to)) player.sendSystemMessage(Component.translatable("backrooms.unrecorded", dev.backrooms.graph.ExitInfo.levelName(lastBuilt(player))).withStyle(net.minecraft.ChatFormatting.GREEN));
        player.displayClientMessage(dev.backrooms.graph.ExitInfo.levelName(to), true);
        dev.backrooms.graph.ExitInfo.send(player, to);
    }

    /** 舊的呼叫方式（指令用） */
    public static void sendTo(ServerPlayer player, Levels.Info info) { travel(player, info.key(), Mode.NOCLIP); }

    public static void sendHome(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        BlockPos top = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
        arrive(player, overworld, top, Mode.DOOR);
        player.displayClientMessage(Component.translatable("backrooms.escaped"), true);
    }

    private static void arrive(ServerPlayer player, ServerLevel target, BlockPos spot, Mode mode) {
        player.teleportTo(target, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.setPortalCooldown(60);
        player.fallDistance = 0;
        switch (mode) {
            case NOCLIP -> {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, false, false));
                target.playSound(null, spot, ModSounds.NOCLIP.get(), SoundSource.PLAYERS, 1f, 1f);
            }
            case DOOR -> player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 15, 0, false, false));
            case THRESHOLD -> { } // 無縫：什麼都不加
        }
    }

    /** 在目標點附近找一個「腳下有地板、頭上兩格是空氣、上方有天花板」的位置。 */
    public static BlockPos findSafe(ServerLevel level, int x, int z, RandomSource r) {
        Levels.Info info = Levels.of(level.dimension());
        boolean indoor = info == null || info.indoor();
        // 有些層只有某些地方能落腳（船上、島上、大樓裡），由那一層自己說
        if (level.getChunkSource().getGenerator() instanceof dev.backrooms.gen.BackroomsChunkGenerator gen) {
            for (int t = 0; t < 12; t++) {
                BlockPos s = gen.layoutFor().spawn(x + (t == 0 ? 0 : r.nextInt(801) - 400), z + (t == 0 ? 0 : r.nextInt(801) - 400), gen.seed(level.getChunkSource().randomState()));
                if (s == null) break;
                level.getChunk(s);
                for (int dx = 0; dx < 7; dx++) for (int k = 0; k < 13; k++) {      // 先試原本的高度，再往上下找
                    BlockPos q = s.offset(dx, k % 2 == 0 ? -k / 2 : (k + 1) / 2, 0);
                    if (level.getBlockState(q.below()).isSolid() && level.getBlockState(q).isAir() && level.getBlockState(q.above()).isAir()) return q;
                }
            }
        }
        for (int attempt = 0; attempt < 64; attempt++) {
            int px = x + (attempt == 0 ? 0 : r.nextInt(33) - 16);
            int pz = z + (attempt == 0 ? 0 : r.nextInt(33) - 16);
            // 不會一醒來就在紅房間裡
            if (info == Levels.LEVEL_0 && level.getChunkSource().getGenerator() instanceof dev.backrooms.gen.BackroomsChunkGenerator gen
                    && dev.backrooms.gen.Level0Layout.redCenter(gen.seed(level.getChunkSource().randomState()), px, pz) != null) {
                x += 256;
                continue;
            }
            level.getChunk(px >> 4, pz >> 4);
            List<Integer> candidates = new ArrayList<>();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int y = level.getMinBuildHeight() + 1; y < level.getMaxBuildHeight() - 2; y++) {
                BlockState below = level.getBlockState(p.set(px, y - 1, pz));
                if (!below.isSolid() || below.is(ModBlocks.NOCLIP_BLOCK.get())) continue;
                // Level 0 的洞底不能落腳
                if (info == Levels.LEVEL_0 && y < dev.backrooms.gen.Layout.FLOOR) continue;
                // 室外層與只有一層樓的巨構：只落在地面（不上屋頂、管架、機器頂）
                if ((!indoor || info != null && SINGLE_STOREY.contains(info.id())) && y != dev.backrooms.gen.Layout.FLOOR + 1) continue;
                if (level.getBlockState(p.set(px, y, pz)).isAir() && level.getBlockState(p.set(px, y + 1, pz)).isAir()
                        && (!indoor || hasCeiling(level, p, px, y + 2, pz))
                        && (attempt >= 48 || info == Levels.LEVEL_0 || openFloor(level, p, px, y, pz))) {
                    candidates.add(y);
                }
            }
            if (!candidates.isEmpty()) return new BlockPos(px, candidates.get(r.nextInt(candidates.size())), pz);
        }
        return new BlockPos(x, 40, z);
    }

    private static final java.util.Set<String> SINGLE_STOREY = java.util.Set.of("level_2", "level_3", "level_6", "level_8", "level_12", "level_15", "level_19", "level_20", "level_37");

    /** 四周兩格外至少三面也站得住，避免落在窄架子或密封的夾縫裡。 */
    private static boolean openFloor(ServerLevel level, BlockPos.MutableBlockPos p, int x, int y, int z) {
        int n = 0;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            int ax = x + d.getStepX() * 2, az = z + d.getStepZ() * 2;
            if (level.getBlockState(p.set(ax, y - 1, az)).isSolid() && level.getBlockState(p.set(ax, y, az)).isAir() && level.getBlockState(p.set(ax, y + 1, az)).isAir()) n++;
        }
        return n >= 3;
    }

    /** 頭上要有天花板（巨構可以很高），避免被丟到屋頂上面。 */
    private static boolean hasCeiling(ServerLevel level, BlockPos.MutableBlockPos p, int x, int from, int z) {
        for (int y = from; y < level.getMaxBuildHeight(); y++) {
            if (!level.getBlockState(p.set(x, y, z)).isAir()) return true;
        }
        return false;
    }

    private Noclip() {}
}
