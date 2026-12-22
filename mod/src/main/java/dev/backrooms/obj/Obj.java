package dev.backrooms.obj;

import dev.backrooms.BackroomsMod;
import dev.backrooms.block.ExitDoorBlock;
import dev.backrooms.entity.BackroomsEntity;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** 物品系統的共用小工具。 */
public final class Obj {
    /** 遊戲裡的一天。Wiki 寫「數小時／數天」的時間都照這個比例換算（一天 = 20 分鐘）。 */
    public static final int DAY = 24000, HOUR = 1000, SEC = 20;

    // ---------- 物品 ----------
    public static Item item(String id) { return BuiltInRegistries.ITEM.get(id.contains(":") ? ResourceLocation.parse(id) : BackroomsMod.id(id)); }

    public static ItemStack stack(String id, int n) { return new ItemStack(item(id), n); }

    public static ItemStack stack(String id, int n, int variant) {
        ItemStack s = stack(id, n);
        if (variant >= 0) edit(s, t -> t.putInt("v", variant));
        return s;
    }

    public static boolean is(ItemStack s, String id) { return !s.isEmpty() && s.is(item(id)); }

    public static CompoundTag tag(ItemStack s) { return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag(); }

    public static void edit(ItemStack s, Consumer<CompoundTag> f) { CustomData.update(DataComponents.CUSTOM_DATA, s, f); }

    public static int variant(ItemStack s) { CompoundTag t = tag(s); return t.contains("v") ? t.getInt("v") : 0; }

    public static void give(Player p, ItemStack s) { if (!s.isEmpty() && !p.getInventory().add(s)) p.drop(s, false); }

    public static ItemStack find(Player p, String id) {
        Item it = item(id);
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(it)) return p.getInventory().getItem(i);
        return ItemStack.EMPTY;
    }

    public static int count(Player p, String id) { return p.getInventory().countItem(item(id)); }

    // ---------- 玩家身上的長期紀錄（死亡也保留） ----------
    public static CompoundTag pd(Player p) {
        CompoundTag root = p.getPersistentData(), per = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, per);
        CompoundTag b = per.getCompound("backrooms");
        per.put("backrooms", b);
        return b;
    }

    public static long now(Level l) { return l.getServer() == null ? l.getGameTime() : l.getServer().overworld().getGameTime(); }

    /** 過一段時間後對這個玩家發生的事（見 ObjectLife.fire）。會跟著存檔。 */
    public static void later(ServerPlayer p, int ticks, String key, Consumer<CompoundTag> data) {
        ListTag q = pd(p).getList("queue", Tag.TAG_COMPOUND);
        CompoundTag e = new CompoundTag();
        data.accept(e);
        e.putString("k", key);
        e.putLong("t", now(p.level()) + ticks);
        q.add(e);
        pd(p).put("queue", q);
    }

    public static void later(ServerPlayer p, int ticks, String key) { later(p, ticks, key, t -> {}); }

    public static boolean pending(Player p, String key) {
        for (Tag t : pd(p).getList("queue", Tag.TAG_COMPOUND)) if (((CompoundTag) t).getString("k").equals(key)) return true;
        return false;
    }

    /** 用了幾次、隔一段時間沒用就歸零（上癮、過量用）。 */
    public static int dose(Player p, String key, int forget) {
        CompoundTag d = pd(p);
        long now = now(p.level());
        int n = now - d.getLong(key + "_t") > forget ? 1 : d.getInt(key + "_n") + 1;
        d.putInt(key + "_n", n);
        d.putLong(key + "_t", now);
        return n;
    }

    /** 冷卻還剩幾 tick（跟玩家走，換一個同樣的物品也一樣）。 */
    public static long cooling(Player p, String key) { return Math.max(0, pd(p).getLong("cd_" + key) - now(p.level())); }

    public static void cool(Player p, String key, int ticks) { pd(p).putLong("cd_" + key, now(p.level()) + ticks); }

    public static void savePos(CompoundTag t, String key, ServerPlayer p) {
        CompoundTag c = new CompoundTag();
        c.putString("dim", p.level().dimension().location().toString());
        c.putDouble("x", p.getX()); c.putDouble("y", p.getY()); c.putDouble("z", p.getZ());
        t.put(key, c);
    }

    public static boolean goTo(ServerPlayer p, CompoundTag c) {
        if (!c.contains("dim")) return false;
        ServerLevel to = p.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(c.getString("dim"))));
        if (to == null) return false;
        p.stopRiding();
        p.teleportTo(to, c.getDouble("x"), c.getDouble("y"), c.getDouble("z"), p.getYRot(), p.getXRot());
        p.setPortalCooldown(60);
        p.fallDistance = 0;
        return true;
    }

    // ---------- 說話、聲音、效果 ----------
    public static void say(Player p, String key, Object... args) {
        p.sendSystemMessage(Component.translatable("backrooms.o." + key, args).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    public static void bar(Player p, String key, Object... args) { p.displayClientMessage(Component.translatable("backrooms.o." + key, args), true); }

    public static void sound(Level l, Vec3 at, SoundEvent s, float vol, float pitch) { l.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, vol, pitch); }

    public static void sound(LivingEntity e, SoundEvent s, float vol, float pitch) { sound(e.level(), e.position(), s, vol, pitch); }

    public static void fx(LivingEntity e, Holder<MobEffect> f, int sec, int amp) { e.addEffect(new MobEffectInstance(f, sec * SEC, amp)); }

    public static void sanity(ServerPlayer p, float d) { dev.backrooms.Sanity.add(p, d); }

    // ---------- 實體 ----------
    public static boolean hostile(LivingEntity e) { return e instanceof BackroomsEntity b ? b.def().hostile() : e instanceof Enemy; }

    public static boolean isEntity(LivingEntity e, int n) { return e instanceof BackroomsEntity b && b.def().n() == n; }

    public static List<LivingEntity> near(Level l, Vec3 at, double r, Predicate<LivingEntity> f) {
        return l.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(r),
                e -> e.isAlive() && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand) && e.position().distanceTo(at) <= r && f.test(e));
    }

    /** 視線上最近的生物。 */
    public static LivingEntity lookedAt(Player p, double range) {
        LivingEntity best = null;
        double bd = range;
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        for (LivingEntity e : near(p.level(), eye, range, e -> e != p)) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d < bd && look.dot(to.normalize()) > 1 - 0.5 / Math.max(d, 2) * 0.35 && p.hasLineOfSight(e)) { best = e; bd = d; }
        }
        return best;
    }

    // ---------- 找東西、指方向 ----------
    /** 已載入的區塊裡，離 at 最近、符合條件的方塊。 */
    public static BlockPos nearestBlock(ServerLevel l, BlockPos at, int chunks, Predicate<BlockState> f) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        int cx = at.getX() >> 4, cz = at.getZ() >> 4;
        for (int dx = -chunks; dx <= chunks; dx++) for (int dz = -chunks; dz <= chunks; dz++) {
            var c = l.getChunkSource().getChunkNow(cx + dx, cz + dz);
            if (c == null) continue;
            var secs = c.getSections();
            for (int i = 0; i < secs.length; i++) {
                if (secs[i].hasOnlyAir() || !secs[i].maybeHas(f)) continue;
                int y0 = c.getSectionYFromSectionIndex(i) << 4;
                for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++)
                    if (f.test(secs[i].getBlockState(x, y, z))) {
                        BlockPos b = new BlockPos(((cx + dx) << 4) + x, y0 + y, ((cz + dz) << 4) + z);
                        double d = b.distSqr(at);
                        if (d < bd) { bd = d; best = b; }
                    }
            }
        }
        return best;
    }

    /** 最近的出口門（這一層連結圖裡打得開的樣式）。 */
    public static BlockPos nearestExit(ServerLevel l, BlockPos at) {
        var doors = dev.backrooms.graph.LevelGraph.get(l.dimension()).doors();
        return nearestBlock(l, at, 6, s -> s.getBlock() instanceof ExitDoorBlock d && doors.stream().anyMatch(e -> e.style().equals(d.style())));
    }

    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

    /** 「↗ 34 m」：相對玩家面向的方向。 */
    public static Component arrow(Player p, BlockPos to) {
        double dx = to.getX() + 0.5 - p.getX(), dz = to.getZ() + 0.5 - p.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        int i = Math.floorMod(Math.round(Mth.wrapDegrees(yaw - p.getYRot()) / 45f), 8);
        int dy = to.getY() - p.getBlockY();
        return Component.literal(ARROWS[i] + " " + Math.round(Math.sqrt(dx * dx + dz * dz)) + " m" + (dy > 2 ? " ▲" + dy : dy < -2 ? " ▼" + -dy : ""));
    }

    public static ResourceKey<Level> level(String id) { return ResourceKey.create(Registries.DIMENSION, BackroomsMod.id(id)); }

    /** level_37 → 37；不是數字層級 → -1。 */
    public static int levelNumber(ResourceKey<Level> k) {
        String s = k.location().getPath();
        return s.matches("level_\\d+") ? Integer.parseInt(s.substring(6)) : -1;
    }

    private Obj() {}
}
