package dev.backrooms.obj;

import static dev.backrooms.obj.Obj.*;

import dev.backrooms.ModSounds;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

/**
 * 暫時去一個地方，之後會回到原位：
 * book_loop（無限之書裡的循環）、meadow（外典的草地）、sack（磨損的布袋裡面）。
 */
public final class Visits {
    public static final Set<String> KINDS = Set.of("book_loop", "meadow", "sack");

    public static boolean isVisit(ServerPlayer p) { return KINDS.contains(p.level().dimension().location().getPath()); }

    public static void start(ServerPlayer p, String kind, int ticks) {
        if (isVisit(p)) { if (p.level().dimension().location().getPath().equals("sack")) end(p, true); return; }
        ServerLevel to = p.server.getLevel(level(kind));
        if (to == null) return;
        CompoundTag v = new CompoundTag();
        savePos(v, "back", p);
        v.putLong("until", now(p.level()) + ticks);
        v.putString("kind", kind);
        pd(p).put("visit", v);
        double x, z;
        if (kind.equals("sack")) {   // 每個布袋有自己的內部，放在裡面的東西會留著
            ItemStack bag = find(p, "object_87");
            if (!tag(bag).contains("room")) { int room = p.server.overworld().getRandom().nextInt(100000) + 1; edit(bag, t -> t.putInt("room", room)); }
            int room = tag(bag).getInt("room");
            x = (room % 300) * 64 + 32.5; z = (room / 300) * 64 + 32.5;
        } else {
            var r = p.getRandom();
            BlockPos b = new BlockPos(r.nextInt(20000) * 16 + 8, 33, r.nextInt(20000) * 16 + 8);
            x = b.getX() + 0.5; z = b.getZ() + 0.5;
        }
        p.stopRiding();
        p.teleportTo(to, x, 33, z, p.getYRot(), 0);
        p.setPortalCooldown(60);
        p.fallDistance = 0;
        fx(p, MobEffects.BLINDNESS, 2, 0);
        p.playNotifySound(ModSounds.NOCLIP.get(), net.minecraft.sounds.SoundSource.PLAYERS, 0.4f, 1.5f);
    }

    public static void tick(ServerPlayer p) {
        CompoundTag v = pd(p).getCompound("visit");
        if (!v.contains("kind")) {   // 不知道怎麼進來的（指令、重生）：送回 Level 0
            if (isVisit(p) && !p.isCreative()) dev.backrooms.Noclip.travel(p, dev.backrooms.Levels.LEVEL_0.key(), dev.backrooms.Noclip.Mode.NOCLIP);
            return;
        }
        if (!isVisit(p)) { pd(p).remove("visit"); return; }
        long left = v.getLong("until") - now(p.level());
        if (p.getY() < 20) p.teleportTo(p.getX(), 34, p.getZ());
        if (left <= 0) { end(p, false); return; }
        String kind = v.getString("kind");
        if (p.tickCount % 20 == 0) {
            if (kind.equals("meadow")) sanity(p, 2);
            if (kind.equals("book_loop") && p.tickCount % 500 == 0) say(p, "book.line." + p.getRandom().nextInt(5));
            if (kind.equals("sack") && left < 20 * SEC && left % 100 < 20) { bar(p, "sack.air"); }
        }
    }

    public static void end(ServerPlayer p, boolean early) {
        CompoundTag v = pd(p).getCompound("visit");
        pd(p).remove("visit");
        if (!goTo(p, v.getCompound("back"))) dev.backrooms.Noclip.travel(p, dev.backrooms.Levels.LEVEL_0.key(), dev.backrooms.Noclip.Mode.NOCLIP);
        fx(p, MobEffects.BLINDNESS, 2, 0);
        switch (v.getString("kind")) {
            case "meadow" -> { say(p, "flute.gone"); if (dose(p, "flute", 2 * DAY) > 2) { sanity(p, -25); say(p, "flute.long"); } }   // 結束得很突然，讓人渴求再來
            case "book_loop" -> say(p, "book.out");
            default -> { if (!early) { p.hurt(p.damageSources().drown(), 4); say(p, "sack.out"); } }
        }
    }

    private Visits() {}
}
