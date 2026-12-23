package dev.backrooms;

import dev.backrooms.block.ArcadeBlock;
import dev.backrooms.block.SeatBlock;
import dev.backrooms.graph.LevelGraph;
import dev.backrooms.graph.LevelGraph.Exit;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 不是門、也不是切出的走法（連結圖裡 how = special）。trigger 的寫法：
 * <pre>
 * swim 或 swim:低-高      整個人泡在水裡 3 秒（可限定高度）
 * in:方塊                身體碰進那種方塊（瀝青……）持續 3 秒
 * on:方塊                站在那種方塊上 3 秒
 * touch:方塊             貼著那種方塊 2 秒
 * near:方塊:秒           在它旁邊待夠久
 * use:方塊               對它按右鍵（街機要亮著的才行）
 * kneel:方塊            蹲在它前面 10 秒
 * far:格數               從抵達的地方走了這麼遠之後，每秒有小機率
 * sky                   在冰河期的地方抬頭看著天空（每秒有機率）
 * storm                 露天時被閃電打中
 * fall                  掉出這一層
 * say:一句話|另一種寫法   在聊天欄說出這句話（標點、空白、大小寫不計）
 * follow / matrix / label:號碼   由各自的程式處理
 * </pre>
 * 同一種 trigger 有好幾個目的地時：看得到的東西（方塊）由位置決定，永遠一樣；其他依權重隨機。
 */
public final class SpecialExits {
    private static final String KEY = "backrooms_sx";

    public static void arrived(ServerPlayer p, BlockPos spot) {
        CompoundTag t = new CompoundTag();
        t.putInt("x", spot.getX());
        t.putInt("z", spot.getZ());
        p.getPersistentData().put(KEY, t);
    }

    static List<Exit> with(ServerPlayer p, String trigger) {
        List<Exit> out = new ArrayList<>();
        for (Exit e : LevelGraph.get(p.level().dimension()).special()) if (e.trigger().equals(trigger)) out.add(e);
        return out;
    }

    /** 觸發這種走法；這一層沒有 → false。 */
    public static boolean go(ServerPlayer p, String trigger, long h) {
        Exit e = LevelGraph.pick(with(p, trigger), dev.backrooms.gen.G.mix(h));
        if (e == null) return false;
        Noclip.travel(p, e.to(), Noclip.Mode.NOCLIP);
        return true;
    }

    /** 每秒一次。 */
    static void second(ServerPlayer p) {
        // 從椅子上站起來 → 收掉看不見的座位
        if (p.tickCount % 100 == 0) for (var s : p.level().getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class, p.getBoundingBox().inflate(32),
                a -> a.getTags().contains(SeatBlock.TAG) && a.getPassengers().isEmpty())) s.discard();
        Matrix.second(p);
        if (p.isSpectator() || p.isOnPortalCooldown()) return;
        var special = LevelGraph.get(p.level().dimension()).special();
        if (special.isEmpty()) return;
        CompoundTag t = p.getPersistentData().getCompound(KEY);
        int secs = t.getInt("secs") + 1;
        t.putInt("secs", secs);
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Exit e : special) {
            if (!seen.add(e.trigger())) continue;
            String[] a = e.trigger().split(":", 2);
            String arg = a.length > 1 ? a[1] : "";
            BlockPos hit = p.blockPosition();
            int need = 3;
            boolean ok = false;
            switch (a[0]) {
                case "swim" -> {
                    ok = p.isUnderWater();
                    if (ok && !arg.isEmpty()) { String[] r = arg.split("-"); ok = p.getY() >= Integer.parseInt(r[0]) && p.getY() <= Integer.parseInt(r[1]); }
                }
                case "in" -> ok = (hit = find(p, arg, 0)) != null;
                case "on" -> ok = (hit = p.getBlockPosBelowThatAffectsMyMovement()) != null && is(p.level().getBlockState(hit), arg);
                case "touch" -> { need = 2; ok = (hit = find(p, arg, 0.2)) != null; }
                case "near" -> {
                    int i = arg.lastIndexOf(':');
                    need = Integer.parseInt(arg.substring(i + 1));
                    ok = (hit = find(p, arg.substring(0, i), 2)) != null;
                }
                case "kneel" -> { need = 10; ok = p.isShiftKeyDown() && (hit = find(p, arg, 5)) != null; }
                case "far" -> {
                    double dx = p.getX() - t.getInt("x"), dz = p.getZ() - t.getInt("z");
                    ok = t.contains("x") && dx * dx + dz * dz > Math.pow(Integer.parseInt(arg), 2) && p.getRandom().nextInt(25) == 0;
                    need = 1;
                }
                case "drown" -> {     // 在這個深度把氣憋光
                    String[] r = arg.split("-");
                    need = 1;
                    ok = p.isUnderWater() && p.getAirSupply() <= 20 && p.getY() >= Integer.parseInt(r[0]) && p.getY() <= Integer.parseInt(r[1]);
                }
                case "time" -> {      // time:至少幾秒-之後平均再等幾秒
                    String[] r = arg.split("-");
                    need = 1;
                    ok = secs >= Integer.parseInt(r[0]) && p.getRandom().nextInt(Integer.parseInt(r[1])) == 0;
                }
                case "late" -> {      // 進來夠久之後，站在某種方塊上
                    int i = arg.lastIndexOf(':');
                    hit = p.getBlockPosBelowThatAffectsMyMovement();
                    ok = hit != null && is(p.level().getBlockState(hit), arg.substring(0, i));
                    if (ok && secs < Integer.parseInt(arg.substring(i + 1))) { ok = false; p.displayClientMessage(net.minecraft.network.chat.Component.translatable("backrooms.exit.not_yet"), true); }
                }
                case "sit" -> {       // 坐在某種椅子上睡著
                    int i = arg.lastIndexOf(':');
                    need = Integer.parseInt(arg.substring(i + 1));
                    ok = p.isPassenger() && (hit = find(p, arg.substring(0, i), 0.6)) != null;
                    if (ok && t.getInt("n_" + e.trigger()) == need / 2) p.displayClientMessage(net.minecraft.network.chat.Component.translatable("backrooms.exit.sleepy"), true);
                }
                case "low" -> ok = p.getY() < Integer.parseInt(arg);
                case "west" -> { need = 1; ok = t.contains("x") && t.getInt("x") - p.getX() > Integer.parseInt(arg); }
                case "walk", "follow" -> {     // 累計秒數，中途離開不會歸零
                    int i = arg.lastIndexOf(':');
                    String what = arg.substring(0, i);
                    boolean on;
                    if (a[0].equals("walk")) {
                        BlockPos under = p.getBlockPosBelowThatAffectsMyMovement();
                        on = under != null && is(p.level().getBlockState(under), what) && p.getDeltaMovement().horizontalDistanceSqr() >= 0;
                    } else {
                        on = !p.level().getEntities(p, p.getBoundingBox().inflate(10), en -> BuiltInRegistries.ENTITY_TYPE.getKey(en.getType()).getPath().equals(what)).isEmpty();
                    }
                    if (on) t.putInt("w_" + e.trigger(), t.getInt("w_" + e.trigger()) + 1);
                    need = 1;
                    ok = t.getInt("w_" + e.trigger()) >= Integer.parseInt(arg.substring(i + 1));
                    if (ok) t.remove("w_" + e.trigger());
                }
                case "leap" -> { need = 1; ok = p.getXRot() < -45 && !p.onGround() && !p.isInWater() && !p.getAbilities().flying && p.level().canSeeSky(p.blockPosition().above()); }   // 抬頭看著天空往上跳
                case "sky" -> {
                    ok = p.getXRot() < -50 && p.level().canSeeSky(p.blockPosition().above()) && Hazards.iceAge(p) && p.getRandom().nextInt(6) != 0;
                    need = 5;
                }
                case "storm" -> { if (storm(p)) return; }
                default -> { }
            }
            String k = "n_" + e.trigger();
            int n = ok ? t.getInt(k) + 1 : 0;
            t.putInt(k, n);
            if (n >= need) {
                boolean fixed = a[0].equals("touch") || a[0].equals("near");
                go(p, e.trigger(), fixed ? BlockPos.asLong(hit.getX() >> 3, 0, hit.getZ() >> 3) : p.getRandom().nextLong());
                return;
            }
        }
        p.getPersistentData().put(KEY, t);
    }

    /** 每 tick：電線一碰就絆倒。 */
    static void tick(ServerPlayer p) {
        if (p.isOnPortalCooldown() || p.isSpectator() || with(p, "trip").isEmpty()) return;
        if (find(p, "minecraft.tripwire", 0) != null) go(p, "trip", p.getRandom().nextLong());
    }

    private static boolean storm(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        var r = p.getRandom();
        if (r.nextInt(45) == 0) {     // 遠處的閃電：只有光和聲音
            var bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(l);
            boolean struck = r.nextInt(25) == 0 && l.canSeeSky(p.blockPosition().above());
            double ang = r.nextDouble() * Math.PI * 2, d = struck ? 0 : 40 + r.nextInt(60);
            int x = (int) (p.getX() + Math.cos(ang) * d), z = (int) (p.getZ() + Math.sin(ang) * d);
            if (bolt != null) { bolt.moveTo(x, p.getY(), z); bolt.setVisualOnly(true); l.addFreshEntity(bolt); }
            if (struck) { p.hurt(l.damageSources().lightningBolt(), 4); return p.isAlive() && go(p, "storm", r.nextLong()); }
        }
        return false;
    }

    public static boolean is(BlockState s, String id) {
        for (String one : id.split(",")) if (BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString().equals(one.contains(".") ? one.replace('.', ':') : "backrooms:" + one)) return true;
        return false;
    }

    private static BlockPos find(ServerPlayer p, String id, double grow) {
        AABB b = p.getBoundingBox().inflate(grow, grow >= 2 ? 2 : grow > 0 ? 0 : -0.01, grow);
        for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(b.minX, b.minY, b.minZ), BlockPos.containing(b.maxX, b.maxY, b.maxZ)))
            if (is(p.level().getBlockState(q), id)) return q.immutable();
        return null;
    }

    private static String plain(String s) { return s.toLowerCase(java.util.Locale.ROOT).replaceAll("[\\p{P}\\p{S}\\s]", ""); }

    /** 說出了一句話。 */
    static void said(ServerPlayer p, String text) {
        if (p.isOnPortalCooldown() || p.isSpectator()) return;
        String t = plain(text);
        for (Exit e : LevelGraph.get(p.level().dimension()).special()) {
            if (!e.trigger().startsWith("say:")) continue;
            for (String one : e.trigger().substring(4).split("\\|")) if (!t.isEmpty() && t.contains(plain(one))) {
                go(p, e.trigger(), p.getRandom().nextLong());
                return;
            }
        }
    }

    /** 右鍵點了一個方塊。 */
    static void used(ServerPlayer p, BlockPos pos) {
        if (p.isOnPortalCooldown() || p.isSpectator()) return;
        BlockState s = p.level().getBlockState(pos);
        if (s.getBlock() instanceof ArcadeBlock && !s.getValue(ArcadeBlock.LIT)) return;
        for (Exit e : LevelGraph.get(p.level().dimension()).special()) {
            if (e.trigger().startsWith("use:") && is(s, e.trigger().substring(4))) {
                go(p, e.trigger(), BlockPos.asLong(pos.getX(), 0, pos.getZ()));
                return;
            }
        }
    }

    private SpecialExits() {}
}
