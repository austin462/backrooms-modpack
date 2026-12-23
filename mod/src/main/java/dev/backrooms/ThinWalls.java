package dev.backrooms;

import dev.backrooms.gen.G;
import dev.backrooms.graph.LevelGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 切出（noclip）：後室裡有些地方的牆是「薄」的。看起來和旁邊一樣，貼著它一直往前走幾秒，有機會就穿過去。
 * 沒有特別的方塊；提示只有靠近時燈的嗡鳴斷一下、牆上掉一點碎屑。
 * 沒有牆的室外層：地面也有薄的地方，在上面蹲著不動就會沉下去。
 */
public final class ThinWalls {
    private static final String KEY = "backrooms_thin";
    /** 每 6x6 格一個單位；約 7% 的單位是薄的。 */
    private static final int CELL = 6;

    /** 這一層切得出去嗎？（有切出目的地，或還沒整理出口） */
    static boolean canLeave(ServerLevel level) {
        LevelGraph.Node n = LevelGraph.get(level.dimension());
        return Levels.isBackrooms(level.dimension()) && (!n.noclip().isEmpty() || n.all().isEmpty() || Noclip.unrecorded(level.dimension()));
    }

    static boolean thin(ServerLevel level, BlockPos pos, BlockState s) {
        if (s.is(net.minecraft.world.level.block.Blocks.RED_STAINED_GLASS)) return false;      // Level 20 的遊戲螢幕：輸了才走（SpecialExits）
        String id = level.dimension().location().getPath();
        // Wiki：Level 13 壁紙顏色比較深黃的牆、Level 11 的窗戶
        if (id.equals("level_13") && s.is(ModBlocks.YELLOW_WALLPAPER.get())) return true;
        double p = id.equals("level_11") && s.getSoundType() == net.minecraft.world.level.block.SoundType.GLASS ? 0.35 : id.equals("level_0") ? 0.2 : 0.07;   // Level 0 只有這條路，多一點
        return G.u(id.hashCode(), G.fd(pos.getX(), CELL), G.fd(pos.getZ(), CELL), 900) < p;
    }

    /** 玩家（往牆走）又持續推了一秒。 */
    public static void onPush(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (player.isSpectator() || player.isOnPortalCooldown()) return;
        if (!canLeave(level)) { solid(player, "backrooms.push.none"); return; }
        BlockPos at = null;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos b = BlockPos.containing(player.getX() + d.getStepX() * 0.45, player.getY() + 0.5, player.getZ() + d.getStepZ() * 0.45);
            BlockState s = level.getBlockState(b);
            if (!b.equals(player.blockPosition()) && s.isCollisionShapeFullBlock(level, b) && thin(level, b, s)) { at = b; break; }
        }
        if (at == null) solid(player, "backrooms.push.solid"); else player.getPersistentData().putInt(KEY + "_s", 0);
        lean(player, at);
    }

    /** 推了三秒還是實心的 → 說一聲，不要讓人對著牆推到天荒地老。 */
    private static void solid(ServerPlayer p, String key) {
        CompoundTag tag = p.getPersistentData();
        long now = p.level().getGameTime();
        int n = now - tag.getLong(KEY + "_st") > 40 ? 1 : tag.getInt(KEY + "_s") + 1;
        tag.putLong(KEY + "_st", now);
        tag.putInt(KEY + "_s", n);
        if (n == 3) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable(key), true);
            p.playNotifySound(net.minecraft.sounds.SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7f, 0.5f);
        }
    }

    private static void lean(ServerPlayer player, BlockPos at) {
        CompoundTag tag = player.getPersistentData();
        long now = player.level().getGameTime();
        int streak = at == null ? 0 : now - tag.getLong(KEY + "_t") > 40 ? 1 : tag.getInt(KEY) + 1;
        tag.putLong(KEY + "_t", now);
        tag.putInt(KEY, streak);
        if (streak >= 1) {        // 推對了：聲音一秒比一秒大，視線開始搖晃
            hint(player, at);
            player.playNotifySound(ModSounds.LIGHT_BUZZ.get(), SoundSource.AMBIENT, 0.3f + streak * 0.2f, 0.7f + streak * 0.12f);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("backrooms.push.thin"), true);
            if (streak >= 2) player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONFUSION, 80, 0, false, false));
        }
        if (streak >= 3 && (streak >= 5 || player.getRandom().nextInt(3) == 0)) {
            tag.putInt(KEY, 0);
            Noclip.randomJump(player);
        }
    }

    private static void hint(ServerPlayer p, BlockPos at) {
        BlockState s = p.level().getBlockState(at);
        p.serverLevel().sendParticles(p, new BlockParticleOption(ParticleTypes.BLOCK, s), false,
                at.getX() + 0.5, p.getY() + 1.2, at.getZ() + 0.5, 22, 0.5, 0.9, 0.5, 0);
        // 聲音從那面牆傳出來，聽聲辨位
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.LIGHT_BUZZ.get()),
                SoundSource.AMBIENT, at.getX() + 0.5, p.getEyeY(), at.getZ() + 0.5, 0.7f, 0.55f + p.getRandom().nextFloat() * 0.2f, p.getRandom().nextLong()));
    }

    /** 每秒一次：蹲在薄地面上會往下沉；附近有薄牆時偶爾給一點提示。 */
    public static void second(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (p.isSpectator() || p.isOnPortalCooldown() || !canLeave(level)) return;
        Levels.Info info = Levels.of(level.dimension());
        BlockPos below = p.getOnPos();
        if (!info.indoor() && p.isShiftKeyDown() && p.onGround() && p.getDeltaMovement().horizontalDistanceSqr() < 0.001) {
            lean(p, thin(level, below, level.getBlockState(below)) ? below : null);
            return;
        }
        if (p.tickCount % 60 >= 20) return;
        BlockPos b = nearest(p, 12);
        if (b != null) { hint(p, b); glitch(p, b); return; }
        if (!info.indoor() && thin(level, below, level.getBlockState(below))) hint(p, below);
    }

    // ---------------- 閃爍：薄牆偶爾會「破圖」一下（只有自己看得到） ----------------

    private record Glitch(ServerLevel level, java.util.List<BlockPos> at, int start, BlockState with) {}
    private static final java.util.Map<java.util.UUID, Glitch> GLITCH = new java.util.HashMap<>();

    static void forget(ServerPlayer p) { GLITCH.remove(p.getUUID()); }

    /** 這一塊薄牆朝著玩家的那一面。 */
    private static void glitch(ServerPlayer p, BlockPos b) {
        ServerLevel level = p.serverLevel();
        if (GLITCH.containsKey(p.getUUID())) return;
        java.util.List<BlockPos> at = new java.util.ArrayList<>();
        int x0 = G.fd(b.getX(), CELL) * CELL, z0 = G.fd(b.getZ(), CELL) * CELL;
        for (int x = x0; x < x0 + CELL; x++) for (int z = z0; z < z0 + CELL; z++) for (int y = 0; y < 3; y++) {
            BlockPos q = new BlockPos(x, p.getBlockY() + y, z);
            BlockState s = level.getBlockState(q);
            if (s.hasBlockEntity() || !s.isCollisionShapeFullBlock(level, q)) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(q.relative(d)).isAir()) { at.add(q); break; }
        }
        if (!at.isEmpty()) GLITCH.put(p.getUUID(), new Glitch(level, at, p.tickCount,
                p.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, p.blockPosition().above()) >= 6 ? net.minecraft.world.level.block.Blocks.BLACK_CONCRETE.defaultBlockState()
                        : ModBlocks.FLUORESCENT_LIGHT.get().defaultBlockState()));
    }

    /** 每 tick：黑 → 恢復 → 黑 → 恢復，前後半秒多一點。 */
    public static void tick(ServerPlayer p) {
        Glitch g = GLITCH.get(p.getUUID());
        if (g == null) return;
        int t = p.tickCount - g.start;
        if (g.level != p.level() || t < 0) { GLITCH.remove(p.getUUID()); return; }
        boolean black = t == 1 || t == 7, back = t == 5 || t >= 12;
        if (black || back) for (BlockPos q : g.at) {
            if (black && p.getRandom().nextInt(6) == 0) continue;      // 破得不整齊
            p.connection.send(black ? new net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket(q, g.with)
                    : new net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket(g.level, q));
        }
        if (t >= 12) GLITCH.remove(p.getUUID());
    }

    public static BlockPos nearest(ServerPlayer p) { return nearest(p, 24); }

    /** 視線高度、腳邊走得到的最近薄牆；看得到的優先。 */
    public static BlockPos nearest(ServerPlayer p, int max) {
        BlockPos hidden = null, behind = null;
        var look = p.getViewVector(1);
        ServerLevel level = p.serverLevel();
        if (!canLeave(level)) return null;
        for (int r = 1; r <= max; r++) for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
            BlockPos b = p.blockPosition().offset(dx, 0, dz);
            BlockState s = level.getBlockState(b);
            if (!s.isCollisionShapeFullBlock(level, b) || !thin(level, b, s)) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(b.relative(d)).isAir()) {
                var face = net.minecraft.world.phys.Vec3.atCenterOf(b.above()).add(d.getStepX() * 0.6, 0, d.getStepZ() * 0.6);
                if (level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), face, net.minecraft.world.level.ClipContext.Block.VISUAL,
                        net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                    if (face.subtract(p.getEyePosition()).normalize().dot(look) > 0.5) return b;       // 就在眼前的最優先
                    if (behind == null) behind = b;
                }
                if (hidden == null) hidden = b;
            }
        }
        return behind != null ? behind : hidden;
    }

    private ThinWalls() {}
}
