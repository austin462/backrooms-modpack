package dev.backrooms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/**
 * 回家：後室裡的一個固定點。
 * 放下「歸途錨」並右鍵 → 這裡是家。拿「家門鑰匙」按住右鍵五秒 → 回家；在家附近再用一次 → 回到剛才離開的地方。
 * 死在後室也會在家裡醒來。錨被拆掉就沒有家了。帶不回現實，也不能從現實進來。
 */
public final class Home {
    private static final String HOME = "backrooms_home", BACK = "backrooms_home_back";
    public static final int COOLDOWN = 20 * 180;

    private static CompoundTag write(ServerPlayer p, BlockPos at) {
        CompoundTag t = new CompoundTag();
        t.putString("dim", p.level().dimension().location().toString());
        t.putLong("pos", at.asLong());
        return t;
    }

    private static ServerLevel level(ServerPlayer p, CompoundTag t) {
        return p.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("dim"))));
    }

    /** 對錨按右鍵。 */
    public static void set(ServerPlayer p, BlockPos anchor) {
        if (!Levels.isBackrooms(p.level().dimension())) { say(p, "not_here"); return; }
        p.getPersistentData().put(HOME, write(p, anchor));
        p.serverLevel().playSound(null, anchor, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1f, 0.8f);
        say(p, "set");
    }

    /** 家現在在哪裡站得住；沒有家、或錨不見了 → null。 */
    private static BlockPos spot(ServerPlayer p) {
        CompoundTag h = p.getPersistentData().getCompound(HOME);
        if (h.isEmpty()) return null;
        ServerLevel l = level(p, h);
        BlockPos a = BlockPos.of(h.getLong("pos"));
        if (l == null) return null;
        l.getChunk(a);
        if (!l.getBlockState(a).is(ModBlocks.more("home_anchor").getBlock())) { p.getPersistentData().remove(HOME); return null; }
        for (int dy = 0; dy >= -2; dy--) for (int r = 1; r <= 2; r++) for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos q = a.relative(d, r).above(dy);
            if (l.getBlockState(q).getCollisionShape(l, q).isEmpty() && l.getBlockState(q.above()).getCollisionShape(l, q.above()).isEmpty() && l.getBlockState(q.below()).isSolid()) return q;
        }
        return a.above();
    }

    /** 死後在家醒來。回傳 false = 沒有家。 */
    static boolean wake(ServerPlayer p) {
        BlockPos q = spot(p);
        if (q == null) return false;
        Noclip.to(p, level(p, p.getPersistentData().getCompound(HOME)), q);
        say(p, "woke");
        return true;
    }

    /** 用鑰匙。回傳 true = 真的走了（才算冷卻）。 */
    public static boolean use(ServerPlayer p) {
        if (!Levels.isBackrooms(p.level().dimension())) { say(p, "not_here"); return false; }
        if (dev.backrooms.entity.Bosses.hunted(p)) { say(p, "hunted"); return false; }
        CompoundTag h = p.getPersistentData().getCompound(HOME);
        BlockPos q = spot(p);
        if (q == null) { say(p, h.isEmpty() ? "none" : "gone"); return false; }
        ServerLevel l = level(p, h);
        if (l == p.level() && q.distSqr(p.blockPosition()) < 48 * 48) {     // 已經在家：回去剛才的地方
            CompoundTag b = p.getPersistentData().getCompound(BACK);
            ServerLevel to = b.isEmpty() ? null : level(p, b);
            if (to == null) { say(p, "no_back"); return false; }
            p.getPersistentData().remove(BACK);
            Noclip.to(p, to, BlockPos.of(b.getLong("pos")));
            say(p, "back");
            return true;
        }
        p.getPersistentData().put(BACK, write(p, p.blockPosition()));
        Noclip.to(p, l, q);
        say(p, "home");
        return true;
    }

    private static void say(ServerPlayer p, String key) { p.displayClientMessage(Component.translatable("backrooms.home." + key), true); }

    private Home() {}
}
