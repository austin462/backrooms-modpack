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
    public enum Mode { NOCLIP, DOOR, THRESHOLD }

    /** 切出：只會去這一層連結圖裡 noclip 列出的地方。 */
    public static void randomJump(ServerPlayer player) {
        LevelGraph.Exit exit = LevelGraph.pick(LevelGraph.get(player.level().dimension()).noclip(), player.getRandom().nextLong());
        if (exit != null) {
            travel(player, exit.to(), Mode.NOCLIP);
        } else if (Levels.isBackrooms(player.level().dimension()) && LevelGraph.get(player.level().dimension()).all().isEmpty()) {
            // 還沒整理出口的層級：切出時回到較前面的層，不會被困住
            int r = player.getRandom().nextInt(10);
            travel(player, (r < 6 ? Levels.LEVEL_0 : r < 8 ? Levels.LEVEL_1 : Levels.LEVEL_2).key(), Mode.NOCLIP);
        } else if (Levels.isBackrooms(player.level().dimension())) {
            // 這層切不出去：只會在同一層的別處醒來
            travel(player, player.level().dimension(), Mode.NOCLIP);
        }
    }

    public static void travel(ServerPlayer player, ResourceKey<Level> to, Mode mode) {
        if (to == Level.OVERWORLD) {
            sendHome(player);
            return;
        }
        ServerLevel target = player.server.getLevel(to);
        if (target == null) {
            BackroomsMod.LOGGER.warn("Level graph points to missing dimension {}", to.location());
            return;
        }
        RandomSource r = player.getRandom();
        BlockPos spot = findSafe(target, r.nextInt(40000) - 20000, r.nextInt(40000) - 20000, r);
        arrive(player, target, spot, mode);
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
                // 室外層：只落在地面（不上屋頂）
                if (!indoor && y != dev.backrooms.gen.Layout.FLOOR + 1) continue;
                if (level.getBlockState(p.set(px, y, pz)).isAir() && level.getBlockState(p.set(px, y + 1, pz)).isAir()
                        && (!indoor || hasCeiling(level, p, px, y + 2, pz))) {
                    candidates.add(y);
                }
            }
            if (!candidates.isEmpty()) return new BlockPos(px, candidates.get(r.nextInt(candidates.size())), pz);
        }
        return new BlockPos(x, 40, z);
    }

    /** 頭上 40 格內要有天花板，避免被丟到屋頂上面。 */
    private static boolean hasCeiling(ServerLevel level, BlockPos.MutableBlockPos p, int x, int from, int z) {
        for (int y = from; y < Math.min(from + 40, level.getMaxBuildHeight()); y++) {
            if (!level.getBlockState(p.set(x, y, z)).isAir()) return true;
        }
        return false;
    }

    private Noclip() {}
}
