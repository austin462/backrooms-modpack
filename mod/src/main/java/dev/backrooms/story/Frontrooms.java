package dev.backrooms.story;

import dev.backrooms.ModItems;
import dev.backrooms.block.LooseItemBlock;
import dev.backrooms.gen.FrontLayout;
import dev.backrooms.obj.Obj;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

/**
 * 前廳：一條住宅街，天氣很好。每一棟房子都一樣，連面對牆壁的那張椅子都一樣。
 * 沒有東西會傷人，也沒有人。屋裡通往地下室的門會回到後室。
 */
public final class Frontrooms {
    public static final ResourceKey<Level> KEY = Obj.level("frontrooms");

    public static boolean inside(ServerPlayer p) { return p.level().dimension() == KEY; }

    static void enter(ServerPlayer p) {
        ServerLevel l = p.server.getLevel(KEY);
        if (l == null) return;
        if (dev.backrooms.Levels.isBackrooms(p.level().dimension())) Obj.savePos(Story.data(p), "back", p);
        int s = Math.floorMod(p.getUUID().hashCode(), 2000) * 4;
        BlockPos o = new BlockPos(s * FrontLayout.LOT_X, FrontLayout.G, 0);
        if (!Story.done(p)) {
            LooseItemBlock.place(l, o.offset(FrontLayout.TABLE_X, 2, FrontLayout.TABLE_Z), Story.page(6), false);
            Story.data(p).putInt("front", 1);
        }
        p.stopRiding();
        p.teleportTo(l, o.getX() + FrontLayout.BED_X + 0.5, FrontLayout.G + 1, o.getZ() + FrontLayout.BED_Z + 0.5, -90, 0);
        p.setPortalCooldown(60);
        p.fallDistance = 0;
        p.setHealth(p.getMaxHealth());
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false));
    }

    static boolean tick(ServerPlayer p) {
        if (!inside(p)) return false;
        if (p.getY() < FrontLayout.G - 12) p.teleportTo(p.getX(), FrontLayout.G + 14, p.getZ());
        var s = Story.data(p);
        int n = s.getInt("front");
        if (n > 0) {
            s.putInt("front", n == 420 ? 0 : n + 1);
            if (n == 50) { Story.line(p, "front.0", 60); p.playNotifySound(SoundEvents.PARROT_AMBIENT, SoundSource.AMBIENT, 0.3f, 1.4f); }
            if (n == 180) Story.line(p, "front.1", 60);
            if (n == 310) Story.line(p, "front.2", 60);
        }
        return true;
    }

    /** 地下室的門。 */
    public static boolean door(ServerPlayer p) {
        if (!inside(p)) return false;
        p.setPortalCooldown(60);
        Story.data(p).remove("front");
        Will.CompoundBack.go(p);
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false));
        p.playNotifySound(dev.backrooms.ModSounds.LIGHT_BUZZ.get(), SoundSource.AMBIENT, 0.4f, 0.8f);
        Story.line(p, Story.done(p) ? "front.back" : "front.early", 70);
        return true;
    }

    private Frontrooms() {}
}
