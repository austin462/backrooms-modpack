package dev.backrooms;

import dev.backrooms.block.SeatBlock;
import dev.backrooms.gen.Level12Layout;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;

/**
 * Level 12「矩陣」：SL12M 探險紀錄裡唯一可靠的離開方法。
 * 1. 坐在主房間的椅子上，平均十五分鐘。
 * 2. 起身去開那扇門（一定是鎖著的，但一定要試）。
 * 3. 從角落走到外面，找到一扇一模一樣的門，走進去 → 回到主房間。
 * 4. 等剛好一小時，再去開主房間的門：開了，通往 1、4、10、19、23、25、34、287 其中之一。
 * 時間照比例縮短：十五分鐘 = 1 分鐘，一小時 = 4 分鐘（前後 20 秒內都算準時）。
 */
public final class Matrix {
    static final int SIT = 60, WAIT = 240, SLACK = 20;

    private static final class State { int phase, seconds; }

    private static final Map<UUID, State> STATES = new HashMap<>();

    static void forget(ServerPlayer p) { STATES.remove(p.getUUID()); }

    private static boolean here(ServerPlayer p) { return p.level().dimension() == Levels.LEVEL_12.key(); }

    static void second(ServerPlayer p) {
        if (!here(p)) { forget(p); return; }
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        if (s.phase == 0) {
            boolean seated = p.getVehicle() != null && p.getVehicle().getTags().contains(SeatBlock.TAG) && Level12Layout.inRoom(p.getBlockX(), p.getBlockZ());
            if (!seated) { s.seconds = 0; return; }
            if (++s.seconds == 1) say(p, "sit");
            if (s.seconds == SIT / 2) say(p, "sit_more");
            if (s.seconds >= SIT) { s.phase = 1; s.seconds = 0; say(p, "stand"); }
        } else if (s.phase == 3) {
            s.seconds++;
            if (s.seconds == WAIT / 2) say(p, "half");
            if (s.seconds == WAIT) {
                say(p, "now");
                BlockPos d = Level12Layout.roomDoor(p.getBlockX(), p.getBlockZ());
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.IRON_TRAPDOOR_OPEN),
                        SoundSource.BLOCKS, d.getX() + 0.5, d.getY(), d.getZ() + 0.5, 1f, 0.5f, 0));
            }
            if (s.seconds > WAIT + SLACK) { s.phase = 1; s.seconds = 0; say(p, "late"); }
        }
    }

    /** 碰到 Level 12 的門。回傳 true = 已經處理。 */
    public static boolean door(ServerPlayer p, BlockPos pos) {
        if (!here(p)) return false;
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        if (!Level12Layout.inRoom(pos.getX(), pos.getZ())) {
            // 外面的門：回到主房間（少數平淡無奇的門通往 Level 13，照原本的規則走）
            if (dev.backrooms.gen.G.u(12, pos.getX(), pos.getZ(), 1) < 0.15) return false;
            BlockPos c = Level12Layout.roomDoor(pos.getX(), pos.getZ()).offset(2, 0, 3);
            p.teleportTo(c.getX() + 0.5, c.getY(), c.getZ() + 0.5);
            p.setPortalCooldown(60);
            if (s.phase == 2) { s.phase = 3; s.seconds = 0; say(p, "return"); } else say(p, "again");
            return true;
        }
        if (s.phase == 3 && Math.abs(s.seconds - WAIT) <= SLACK) {
            forget(p);
            p.level().playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.8f);
            SpecialExits.go(p, "matrix", p.getRandom().nextLong());
            return true;
        }
        p.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 1.5);      // 門不開：退回門前
        p.level().playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1f, 0.8f);
        if (s.phase == 1) { s.phase = 2; say(p, "locked"); }
        else say(p, s.phase == 2 ? "locked" : s.phase == 3 ? "early" : "shut");
        return true;
    }

    /** 測試用：把等待的時間往前撥。 */
    public static void skip(ServerPlayer p, int seconds) {
        State s = STATES.get(p.getUUID());
        if (s != null) s.seconds += seconds;
    }

    private static void say(ServerPlayer p, String key) { p.displayClientMessage(Component.translatable("backrooms.matrix." + key), true); }

    private Matrix() {}
}
