package dev.backrooms.story;

import dev.backrooms.ModBlocks;
import dev.backrooms.ModEntities;
import dev.backrooms.Sanity;
import dev.backrooms.entity.BackroomsEntity;
import dev.backrooms.gen.Layout;
import dev.backrooms.gen.WillLayout;
import dev.backrooms.obj.Obj;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 後室意志。牠沒有身體，打不死，也沒有血量：場地中央那座塔就是牠，四邊各有一條根，接著整座迷宮。
 * 玩家一路學會的東西在這裡全部用上：
 * <pre>
 *   0 條　牠會看過來。心跳＝警告，眼睛張開就不能動；躲在柱子後面可以動
 *   1 條　＋以前走不出去的人（悲屍，最多三隻）→ 閃光器
 *   2 條　＋地板會被抽走：先變紅，將近兩秒後才掉
 *   3 條　＋燈全滅 → 定位器會指向最後一條根
 * </pre>
 * 注視和抽地板絕不會同時來（一個要你停、一個要你跑）。倒下不會死、不掉東西，只是被吐出去，隨時可以再來。
 */
public final class Will {
    public static final ResourceKey<Level> KEY = Obj.level("the_will");
    private static final int F = Layout.FLOOR, REST = 190, WARN = 50, LOOK = 80, LINK = 60;

    private static final class Fight {
        final ServerBossEvent bar = new ServerBossEvent(Story.t("will"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_6);
        final boolean[] cut = new boolean[4];
        final List<Patch> patches = new ArrayList<>();
        final List<UUID> lost = new ArrayList<>();
        final BlockPos c;
        int t, eye = -200, link, linking = -1, echo = 200, patch = 160;
        boolean hit, won;
        Vec3 from = Vec3.ZERO;
        Fight(BlockPos c) { this.c = c; }
        int cuts() { int n = 0; for (boolean b : cut) if (b) n++; return n; }
        boolean looking() { return eye >= WARN; }
    }
    private record Patch(BlockPos at, int[] t) {}
    private static final Map<UUID, Fight> FIGHTS = new HashMap<>();

    public static boolean inside(ServerPlayer p) { return p.level().dimension() == KEY; }

    private static BlockPos center(ServerPlayer p) { int s = Math.floorMod(p.getUUID().hashCode(), 2000); return new BlockPos(s * WillLayout.CELL + WillLayout.MID, F, WillLayout.MID); }

    // ---------- 進出 ----------

    static void enter(ServerPlayer p) {
        ServerLevel l = p.server.getLevel(KEY);
        if (l == null) return;
        Obj.savePos(Story.data(p), "back", p);
        BlockPos c = center(p);
        reset(l, c);
        FIGHTS.put(p.getUUID(), new Fight(c));
        p.stopRiding();
        p.teleportTo(l, c.getX() + 28.5, F + 1, c.getZ() + 28.5, 135, 0);
        p.setPortalCooldown(60);
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
        p.playNotifySound(SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 0.6f, 0.5f);
        Story.line(p, "will.enter", 60);
        Story.note(p, "will.how");
    }

    static void leave(ServerPlayer p) {
        Fight f = FIGHTS.remove(p.getUUID());
        if (f == null) return;
        f.bar.removeAllPlayers();
        ServerLevel l = p.server.getLevel(KEY);
        if (l != null) for (UUID u : f.lost) if (l.getEntity(u) != null) l.getEntity(u).discard();
    }

    /** 倒下：吐回原來的地方，東西都在。 */
    static void spit(ServerPlayer p, boolean beaten) {
        leave(p);
        Story.show(p, 0);
        p.setHealth(Math.max(p.getHealth(), 8));
        p.clearFire();
        p.removeEffect(MobEffects.DARKNESS);
        CompoundBack.go(p);
        Story.later(p, 5);       // 剛被吐出來，讓人喘口氣
        if (beaten) { Story.line(p, "will.spit", 60); Story.note(p, "will.again"); }
    }

    /** 把場地恢復原狀：眼睛閉上、根接回去、燈亮著、地板補滿。 */
    private static void reset(ServerLevel l, BlockPos c) {
        for (int x = -56; x <= 56; x++) for (int z = -56; z <= 56; z++) if (WillLayout.floor(x, z)) set(l, c.offset(x, 0, z), WillLayout.FLOOR_BLOCK.get());
        for (int i = 0; i < 4; i++) root(l, c, i, false);
        lamps(l, c, true);
        eye(l, c, 0);
        door(l, c, false);
        for (var e : l.getEntitiesOfClass(BackroomsEntity.class, new net.minecraft.world.phys.AABB(c).inflate(80))) e.discard();
    }

    private static void set(ServerLevel l, BlockPos b, BlockState s) { if (l.getBlockState(b) != s) l.setBlock(b, s, 2 | 16); }

    // ---------- 場地上會變的東西 ----------

    /** 四條根：0 東 1 南 2 西 3 北。 */
    static BlockPos rootAt(BlockPos c, int i) { return c.offset(i == 0 ? 47 : i == 2 ? -47 : 0, 1, i == 1 ? 47 : i == 3 ? -47 : 0); }

    private static void root(ServerLevel l, BlockPos c, int i, boolean cut) {
        BlockPos b = rootAt(c, i);
        for (int y = 0; y < 9; y++) set(l, b.above(y), y == 1 ? (cut ? Blocks.POLISHED_BLACKSTONE : Blocks.REDSTONE_BLOCK).defaultBlockState()
                : y < 3 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : cut ? Blocks.AIR.defaultBlockState() : (y % 3 == 0 ? Blocks.SHROOMLIGHT : Blocks.NETHER_WART_BLOCK).defaultBlockState());
    }

    static boolean won(ServerPlayer p) { return FIGHTS.containsKey(p.getUUID()) && FIGHTS.get(p.getUUID()).won; }

    static BlockPos nextRoot(ServerPlayer p) {
        Fight f = FIGHTS.get(p.getUUID());
        if (f == null) return null;
        BlockPos best = f.won ? f.c.offset(0, 1, 8) : null;
        for (int i = 0; i < 4; i++) if (!f.cut[i] && (best == null || rootAt(f.c, i).distSqr(p.blockPosition()) < best.distSqr(p.blockPosition()))) best = rootAt(f.c, i);
        return best;
    }

    private static void lamps(ServerLevel l, BlockPos c, boolean on) {
        for (int[] q : WillLayout.PILLARS) for (int[] d : WillLayout.LAMPS) set(l, c.offset(q[0] + d[0], 5, q[1] + d[1]), (on ? ModBlocks.FLUORESCENT_LIGHT : ModBlocks.DEAD_LIGHT).get().defaultBlockState());
    }

    /** 0 閉著、1 半開、2 張開。塔的四面都有。 */
    private static void eye(ServerLevel l, BlockPos c, int open) {
        for (int a = -6; a <= 6; a++) for (int h = -4; h <= 4; h++) {
            double top = (open == 0 ? 0.5 : open == 1 ? 2 : 4.4) * Math.sqrt(1 - a * a / 42.0);
            double r = Math.sqrt(a * a + h * h);
            BlockState s = Math.abs(h) > top ? ModBlocks.RED_WALLPAPER.get().defaultBlockState()
                    : open == 0 ? Blocks.BLACK_CONCRETE.defaultBlockState()
                    : r < 1.5 ? Blocks.BLACK_CONCRETE.defaultBlockState()
                    : r < 3.3 ? Blocks.SHROOMLIGHT.defaultBlockState() : ModBlocks.POOL_LIGHT.get().defaultBlockState();
            set(l, c.offset(a, 12 + h, 7), s); set(l, c.offset(a, 12 + h, -7), s);
            set(l, c.offset(7, 12 + h, a), s); set(l, c.offset(-7, 12 + h, a), s);
        }
    }

    private static void door(ServerLevel l, BlockPos c, boolean on) {
        for (int y = 1; y <= 2; y++) set(l, c.offset(0, y, 7), on ? ModBlocks.WHITE_DOOR.get().defaultBlockState().setValue(dev.backrooms.block.ExitDoorBlock.UPPER, y == 2) : ModBlocks.RED_WALLPAPER.get().defaultBlockState());
        set(l, c.offset(0, 3, 7), on ? ModBlocks.POOL_LIGHT.get().defaultBlockState() : ModBlocks.RED_WALLPAPER.get().defaultBlockState());
    }

    private static void sound(ServerPlayer p, SoundEvent s, float v, float pitch) { p.playNotifySound(s, SoundSource.HOSTILE, v, pitch); }

    // ---------- 每 tick ----------

    /** 回傳 true = 人在這裡，主線其他的事先不管。 */
    static boolean tick(ServerPlayer p) {
        if (!inside(p)) { if (FIGHTS.containsKey(p.getUUID())) { leave(p); Story.show(p, 0); } return false; }
        DeviceItem.tick(p);
        if (p.isSpectator()) return true;
        ServerLevel l = p.serverLevel();
        Fight f = FIGHTS.get(p.getUUID());
        if (f == null) {                     // 打到一半離線、伺服器重開：從頭來
            f = new Fight(center(p));
            reset(l, f.c);
            FIGHTS.put(p.getUUID(), f);
        }
        f.t++;
        f.bar.addPlayer(p);
        if (p.getY() < F - 8) {              // 掉進抽走的地板：丟回邊緣
            p.teleportTo(f.c.getX() + 28.5, F + 1, f.c.getZ() + 28.5);
            p.fallDistance = 0;
            hurt(p, 4);
            if (!inside(p)) return true;
        }
        patches(l, p, f);
        if (f.won) {
            if (f.t % 20 == 0) l.sendParticles(ParticleTypes.END_ROD, f.c.getX() + 0.5, F + 2.5, f.c.getZ() + 8.5, 6, 0.4, 0.8, 0.4, 0.01);
            return true;
        }
        gaze(l, p, f);
        if (!inside(p) || FIGHTS.get(p.getUUID()) != f) return true;
        cutting(l, p, f);
        if (f.cuts() >= 1) echoes(l, p, f);
        if (f.cuts() >= 2 && --f.patch <= 0 && f.eye < -60) {     // 離下一次注視還有至少三秒才抽，不會兩個要求同時來
            f.patches.add(new Patch(new BlockPos(p.getBlockX(), F, p.getBlockZ()), new int[1]));
            f.patch = 170;
        }
        f.bar.setProgress(1 - f.cuts() / 4f);
        f.bar.setColor(f.looking() ? BossEvent.BossBarColor.RED : f.eye >= 0 ? BossEvent.BossBarColor.WHITE : BossEvent.BossBarColor.YELLOW);
        return true;
    }

    private static void gaze(ServerLevel l, ServerPlayer p, Fight f) {
        f.eye++;
        if (f.eye == 0) { eye(l, f.c, 1); Story.show(p, 1); Story.line(p, "will.warn", 30); f.hit = false; }
        if (f.eye >= 0 && f.eye % 14 == 0) sound(p, SoundEvents.WARDEN_HEARTBEAT, 1.8f, 0.6f);
        if (f.eye == WARN) { eye(l, f.c, 2); Story.show(p, 2); f.from = p.position(); sound(p, SoundEvents.WARDEN_LISTENING_ANGRY, 0.8f, 0.5f); }
        if (f.eye > WARN && !f.hit) {
            boolean moved = p.position().distanceToSqr(f.from) > 0.3 * 0.3;
            if (!seen(l, p, f.c)) f.from = p.position();                 // 躲在柱子後面：可以動
            else if (moved) {
                f.hit = true;
                if (DeviceItem.anchored(p)) { Obj.cool(p, "anchor_on", 0); p.displayClientMessage(Story.t("will.anchor"), true); sound(p, SoundEvents.BEACON_DEACTIVATE, 1f, 1.2f); }
                else {
                    Story.show(p, 3);
                    f.link = 0;
                    Sanity.add(p, -6);
                    sound(p, SoundEvents.WARDEN_SONIC_BOOM, 0.7f, 0.8f);
                    hurt(p, 6);
                    if (!inside(p)) return;
                }
            }
        }
        if (f.eye >= WARN + LOOK) { eye(l, f.c, 0); Story.show(p, 0); f.eye = -REST + f.cuts() * 20; }
    }

    /** 塔看不看得見這個人（視線有沒有被柱子擋住）。 */
    static boolean seen(ServerLevel l, ServerPlayer p, BlockPos c) {
        Vec3 eye = p.getEyePosition(), to = new Vec3(c.getX() + 0.5, F + 12.5, c.getZ() + 0.5);
        var hit = l.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return hit.getType() == HitResult.Type.MISS || Math.max(Math.abs(hit.getBlockPos().getX() - c.getX()), Math.abs(hit.getBlockPos().getZ() - c.getZ())) <= 7;
    }

    /** 站在根旁邊就會開始拔；離開就停，不用按住任何鍵。 */
    private static void cutting(ServerLevel l, ServerPlayer p, Fight f) {
        int near = -1;
        for (int i = 0; i < 4; i++) if (!f.cut[i] && rootAt(f.c, i).getCenter().distanceTo(p.position()) < 3.6) near = i;
        if (near != f.linking) { f.linking = near; f.link = 0; }
        if (near < 0) return;
        f.link++;
        BlockPos b = rootAt(f.c, near);
        if (f.link % 6 == 0) {
            int n = Math.min(10, f.link * 10 / LINK);
            p.displayClientMessage(Story.t("will.cutting", "█".repeat(n) + "░".repeat(10 - n)), true);
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, b.getX() + 0.5, b.getY() + 1.5, b.getZ() + 0.5, 6, 0.5, 0.6, 0.5, 0.02);
            sound(p, SoundEvents.CHAIN_STEP, 1f, 0.5f + n * 0.08f);
        }
        if (f.link < LINK) return;
        f.cut[near] = true;
        f.link = 0;
        f.linking = -1;
        root(l, f.c, near, true);
        sound(p, SoundEvents.CHAIN_BREAK, 1.5f, 0.5f);
        sound(p, SoundEvents.WARDEN_HURT, 1.5f, 0.5f);
        p.heal(4);
        int n = f.cuts();
        if (n == 4) { win(l, p, f); return; }
        if (n == 3) lamps(l, f.c, false);
        f.echo = 60;
        f.patch = 100;
        if (f.eye >= 0) { eye(l, f.c, 0); Story.show(p, 0); }
        f.eye = -REST;
        Story.line(p, "will.cut." + n, 70);
    }

    private static void win(ServerLevel l, ServerPlayer p, Fight f) {
        f.won = true;
        Story.show(p, 0);
        Story.data(p).putBoolean("won", true);
        eye(l, f.c, 0);
        lamps(l, f.c, true);
        door(l, f.c, true);
        for (UUID u : f.lost) if (l.getEntity(u) != null) { var e = l.getEntity(u); l.sendParticles(ParticleTypes.POOF, e.getX(), e.getY() + 1, e.getZ(), 12, 0.3, 0.6, 0.3, 0.01); e.discard(); }
        f.lost.clear();
        f.bar.removeAllPlayers();
        f.bar.setVisible(false);
        p.removeEffect(MobEffects.DARKNESS);
        p.setHealth(p.getMaxHealth());
        sound(p, SoundEvents.WARDEN_DEATH, 1f, 0.5f);
        Story.award(p, "will");
        Story.line(p, "will.win", 80);
        Story.note(p, "will.door");
    }

    /** 以前走不出去的人。慢，但是會圍過來。 */
    private static void echoes(ServerLevel l, ServerPlayer p, Fight f) {
        f.lost.removeIf(u -> l.getEntity(u) == null || !l.getEntity(u).isAlive());
        if (--f.echo > 0 || f.lost.size() >= Math.min(3, f.cuts() + 1)) return;
        f.echo = 260;
        for (int i = 0; i < 20; i++) {
            Vec3 at = p.position().add(new Vec3(16 + p.getRandom().nextInt(8), 0, 0).yRot(p.getRandom().nextFloat() * 6.28f));
            int x = (int) Math.floor(at.x) - f.c.getX(), z = (int) Math.floor(at.z) - f.c.getZ();
            if (!WillLayout.floor(x, z) || !l.getBlockState(f.c.offset(x, 1, z)).isAir() || l.getBlockState(f.c.offset(x, 0, z)).isAir()) continue;
            BackroomsEntity e = ModEntities.MOBS.get(15).get().create(l);
            if (e == null) return;
            e.moveTo(f.c.getX() + x + 0.5, F + 1, f.c.getZ() + z + 0.5, 0, 0);
            e.setPersistenceRequired();
            l.addFreshEntity(e);
            e.setTarget(p);
            f.lost.add(e.getUUID());
            l.sendParticles(ParticleTypes.SCULK_SOUL, e.getX(), F + 1.5, e.getZ(), 14, 0.3, 0.7, 0.3, 0.02);
            sound(p, SoundEvents.SCULK_SHRIEKER_SHRIEK, 0.5f, 0.6f);
            return;
        }
    }

    /** 地板：先變紅 35 tick，再抽走 6 秒，然後長回來。 */
    private static void patches(ServerLevel l, ServerPlayer p, Fight f) {
        for (var it = f.patches.iterator(); it.hasNext(); ) {
            Patch q = it.next();
            int t = q.t[0]++;
            if (t == 0) { fill(l, f.c, q.at, ModBlocks.RED_WALLPAPER.get().defaultBlockState()); sound(p, SoundEvents.SCULK_BLOCK_CHARGE, 2f, 0.6f); if (f.t < 4000) p.displayClientMessage(Story.t("will.floor"), true); }
            else if (t == 35) { fill(l, f.c, q.at, Blocks.AIR.defaultBlockState()); sound(p, SoundEvents.DEEPSLATE_BREAK, 2f, 0.5f); }
            else if (t == 155 || f.won && t > 35) { fill(l, f.c, q.at, WillLayout.FLOOR_BLOCK.get()); it.remove(); }
        }
    }

    private static void fill(ServerLevel l, BlockPos c, BlockPos at, BlockState s) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            BlockPos b = at.offset(x, 0, z);
            int rx = b.getX() - c.getX(), rz = b.getZ() - c.getZ();
            if (x * x + z * z > 18 || !WillLayout.floor(rx, rz)) continue;
            boolean root = false;
            for (int i = 0; i < 4; i++) root |= rootAt(c, i).distManhattan(b) <= 2;
            if (!root) set(l, b, s);
        }
    }

    private static void hurt(ServerPlayer p, float dmg) { dev.backrooms.Hurt.hit(p, "madness", dmg); }

    /** 在這裡不會真的死。 */
    public static boolean saved(ServerPlayer p) {
        if (!inside(p)) return false;
        p.setHealth(8);
        p.server.execute(() -> { if (inside(p)) spit(p, true); });
        return true;
    }

    /** 走進塔底那扇門。 */
    public static boolean door(ServerPlayer p) {
        if (!inside(p)) return false;
        p.setPortalCooldown(60);
        leave(p);
        Frontrooms.enter(p);
        return true;
    }

    /** 回到進來之前的地方；找不到就 Level 0。 */
    static final class CompoundBack {
        static void go(ServerPlayer p) {
            var s = Story.data(p);
            boolean ok = s.contains("back") && Obj.goTo(p, s.getCompound("back"));
            if (ok) dev.backrooms.SpecialExits.arrived(p, p.blockPosition());
            else dev.backrooms.Noclip.travel(p, dev.backrooms.Levels.LEVEL_0.key(), dev.backrooms.Noclip.Mode.DOOR);
        }
    }

    /** 測試：直接拔掉一條。 */
    public static void cutOne(ServerPlayer p) {
        Fight f = FIGHTS.get(p.getUUID());
        if (f == null) return;
        for (int i = 0; i < 4; i++) if (!f.cut[i]) { BlockPos b = rootAt(f.c, i); p.teleportTo(b.getX() + (i == 0 ? -2 : i == 2 ? 2 : 0) + 0.5, F + 1, b.getZ() + (i == 1 ? -2 : i == 3 ? 2 : 0) + 0.5); f.linking = i; f.link = LINK - 2; return; }
    }

    private Will() {}
}
