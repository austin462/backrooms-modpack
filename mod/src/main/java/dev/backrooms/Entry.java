package dev.backrooms;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

/**
 * 從現實進入後室：「如果你不小心，在錯誤的地方切出了現實……」
 * 不能合成、也沒有傳送門。只能是意外：
 * - 一直推著牆走（每秒都有很小的機率穿過去）。在「錯誤的地方」（看不到天空、又暗）機率高很多，還會聽到日光燈的嗡嗡聲。
 * - 卡在牆裡窒息時（見 CommonEvents）。
 */
public final class Entry {
    static final String KEY = "backrooms_wall_push";

    public static void onWallPush(ServerPlayer player) {
        if (Levels.isBackrooms(player.level().dimension())) { ThinWalls.onPush(player); return; }
        if (player.level().dimension() != Level.OVERWORLD || player.isSpectator() || player.isOnPortalCooldown()) return;
        CompoundTag tag = player.getPersistentData();
        long now = player.level().getGameTime();
        int streak = now - tag.getLong(KEY + "_t") > 40 ? 1 : tag.getInt(KEY) + 1;
        tag.putLong(KEY + "_t", now);
        tag.putInt(KEY, streak);
        if (streak < 3 || player.swinging) return;       // 正在挖東西的不算

        BlockPos eye = BlockPos.containing(player.getEyePosition());
        boolean wrongPlace = !player.level().canSeeSky(eye) && player.level().getBrightness(LightLayer.BLOCK, eye) < 8;
        var r = player.getRandom();
        if (streak % (wrongPlace ? 3 : 8) == 0) {
            player.playNotifySound(ModSounds.LIGHT_BUZZ.get(), SoundSource.AMBIENT, 0.25f + Math.min(streak, 40) / 80f, 1f);
        }
        // 一直看得到自己推到哪了：牆是實的 → 開始變軟 → 快穿過去了。最久 60 秒（錯誤的地方 20 秒）一定會進去。
        int limit = wrongPlace ? 20 : 60;
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(streak * 3 < limit ? "backrooms.entry.1" : streak * 3 < limit * 2 ? "backrooms.entry.2" : "backrooms.entry.3"), true);
        if (streak >= limit || r.nextInt(wrongPlace ? 12 : 60) == 0) {
            tag.putInt(KEY, 0);
            Noclip.randomJump(player);
        }
    }

    private Entry() {}
}
