package dev.backrooms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** 層級本身的危害（每秒檢查一次）。 */
final class Hazards {
    /** 戰壕口的高度：腳到這裡（或人在兩條戰壕之間）、頭頂又看得到天空，就等於離開了戰壕。 */
    private static final int PARAPET = 38;

    private static final net.minecraft.resources.ResourceLocation WEAK = BackroomsMod.id("weak_gravity");

    /** 正站在 Level 16 變成冰河期的地方？ */
    static boolean iceAge(ServerPlayer p) {
        return p.level().dimension().location().getPath().equals("level_16") && p.serverLevel().getChunkSource().getGenerator() instanceof dev.backrooms.gen.BackroomsChunkGenerator gen
                && dev.backrooms.gen.Level16Layout.ice(gen.seed(p.serverLevel().getChunkSource().randomState()), p.getBlockX(), p.getBlockZ());
    }

    /** Level 16 的雨林重力很弱；變成冰河期的地方就恢復正常。 */
    private static void gravity(ServerPlayer p) {
        String lv = p.level().dimension().location().getPath();
        boolean weak = lv.equals("level_78") || lv.equals("level_149") || lv.equals("level_16") && !iceAge(p);     // 78：太空站，幾乎沒有重力
        var g = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
        var fall = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE);
        if (g == null || fall == null || weak == g.hasModifier(WEAK)) return;
        if (weak) {
            g.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(WEAK, lv.equals("level_78") ? -0.9 : -0.7, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            fall.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(WEAK, 9, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        } else { g.removeModifier(WEAK); fall.removeModifier(WEAK); }
    }

    private static void cold(ServerPlayer p, boolean deadly) { if (deadly || p.getTicksFrozen() < 100) p.setTicksFrozen(deadly ? 260 : 130); }

    private static void warn(ServerPlayer p, String key) { p.displayClientMessage(Component.translatable("backrooms.hazard." + key), true); }

    /** 每 tick：螺旋樓梯接回頂端；燈塔的光束。 */
    static void tick(ServerPlayer p) {
        String lv = p.level().dimension().location().getPath();
        if (lv.equals("level_54") && p.isAlive() && p.getY() < 15 && p.fallDistance < 12) {      // 無限往下的樓梯：每 32 格的走廊都一樣，直接接回上面（用摔的會摔死）
            var v = p.getDeltaMovement();
            p.connection.teleport(p.getX(), p.getY() + 192, p.getZ(), p.getYRot(), p.getXRot());
            p.setDeltaMovement(v);
        }
        if (!lv.equals("level_97")) return;
        int P = dev.backrooms.gen.Nineties.L97.P;
        double cx = Math.floorDiv(p.getBlockX(), P) * P + P / 2.0, cz = Math.floorDiv(p.getBlockZ(), P) * P + P / 2.0, cy = dev.backrooms.gen.Nineties.L97.LIGHT + 6;
        double an = dev.backrooms.gen.Nineties.L97.beam(p.level().getGameTime()), dx = p.getX() - cx, dz = p.getZ() - cz, d = Math.hypot(dx, dz);
        if (p.isCreative() || p.isSpectator() || d < 16 || d > 230 || p.isInWater()) return;
        double diff = Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx) - an)));
        if (diff < 1.6 && p.level().canSeeSky(p.blockPosition().above()) && p.tickCount - p.getPersistentData().getInt("backrooms_beam") > 60) {
            p.getPersistentData().putInt("backrooms_beam", p.tickCount);
            warn(p, "beam");
            p.hurt(p.damageSources().magic(), 7);
            p.setRemainingFireTicks(40);
        }
        if (p.getPersistentData().getInt("backrooms_beam") > p.tickCount) p.getPersistentData().putInt("backrooms_beam", 0);
    }

    static void second(ServerPlayer p) {
        gravity(p);
        if (p.isCreative() || p.isSpectator()) return;
        BlockPos at = p.blockPosition();
        switch (p.level().dimension().location().getPath()) {
            case "level_49" -> {      // Wiki：試圖離開戰壕的人都瞬間死亡，防護裝備毫無效果
                var data = p.getPersistentData();
                if (p.getY() < PARAPET && dev.backrooms.gen.Trenches.inside(at.getX(), at.getZ()) || !p.level().canSeeSky(at.above())) { data.putInt("backrooms_sniper", 0); return; }
                int n = data.getInt("backrooms_sniper") + 1;
                data.putInt("backrooms_sniper", n);
                p.level().playSound(null, at, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.5f, 2f);
                if (n == 1) p.displayClientMessage(Component.translatable("backrooms.hazard.trench"), true);
                if (n >= 3) { data.putInt("backrooms_sniper", 0); p.hurt(p.damageSources().genericKill(), Float.MAX_VALUE); }
            }
            case "level_46" -> {      // 白天酷熱、夜晚酷寒；綠洲（水邊）與室內不受影響
                if (p.tickCount % 200 >= 20 || !p.level().canSeeSky(at.above()) || p.isInWater()) return;
                boolean day = p.level().getDayTime() % 24000 < 12500;
                p.addEffect(new MobEffectInstance(day ? MobEffects.HUNGER : MobEffects.MOVEMENT_SLOWDOWN, 120, 0, true, false));
            }
            case "level_56" -> {      // 越靠近「奇點」越冷，核心是絕對零度
                double d = Math.hypot(Math.floorMod(at.getX(), 576) - 288, Math.floorMod(at.getZ(), 576) - 288);
                if (d < 90) cold(p, d < 34);
                if (d < 34) warn(p, "absolute_zero");
            }
            case "level_70", "level_93" -> {
                if (p.level().canSeeSky(at.above())) cold(p, false);
                if (p.level().dimension().location().getPath().equals("level_93") && p.isSprinting()) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));     // 缺氧
            }
            case "level_88", "level_72" -> { if (p.isInWater()) cold(p, false); }
            case "level_68" -> {      // 坐在影廳的椅子上 = 被消化
                if (!p.isPassenger()) return;
                warn(p, "digest");
                if (p.tickCount % 40 < 20) p.hurt(p.damageSources().magic(), 2);
            }
            case "level_85" -> { if (p.isInWater() && p.tickCount % 40 < 20) { warn(p, "sewage"); p.hurt(p.damageSources().magic(), 1); } }
            case "level_99" -> {      // 空氣裡三成是鏽；屋子裡或戴著東西就沒事
                if (p.tickCount % 240 >= 20 || !p.level().canSeeSky(at.above()) || !p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty()) return;
                warn(p, "rust");
                if (p.getHealth() > 6) p.hurt(p.damageSources().magic(), 1); else p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 260, 0, true, false));
            }
            case "level_110", "level_129", "level_152", "level_168" -> { if (p.level().canSeeSky(at.above()) || p.level().dimension().location().getPath().equals("level_152")) cold(p, false); }
            case "level_146", "level_159" -> { if (p.level().canSeeSky(at.above())) cold(p, false); }      // 暴風雪；進到屋裡就暖了
            case "level_127" -> {      // 米黃色的牆看久了會頭痛、噁心
                if (p.tickCount % 1800 < 20 && p.tickCount > 1800) { warn(p, "headache"); p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0, true, false)); }
            }
            case "level_141", "level_187" -> {      // 熔爐 56 度、永夏的田野：越跑越渴
                if (p.tickCount % 400 < 20) { warn(p, "heat"); p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, p.isSprinting() ? 1 : 0, true, false)); }
            }
            case "level_154" -> { if (p.level().getBlockState(at).is(BuiltInRegistries.BLOCK.get(BackroomsMod.id("laser")))) p.hurt(p.damageSources().magic(), 3); }      // 光束會割人
            case "level_166" -> {      // 站在燈照不到的地方，人會慢慢消失
                if (p.level().getMaxLocalRawBrightness(at) > 2) { p.getPersistentData().putInt("backrooms_dark", 0); return; }
                int n = p.getPersistentData().getInt("backrooms_dark") + 1; p.getPersistentData().putInt("backrooms_dark", n);
                if (n > 6) { warn(p, "vanish"); p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, true, false)); if (n > 14) p.hurt(p.damageSources().magic(), 2); }
            }
            case "level_172" -> {      // 纜椅坐得越久越冷
                int n = p.isPassenger() ? p.getPersistentData().getInt("backrooms_lift") + 1 : 0; p.getPersistentData().putInt("backrooms_lift", n);
                if (n > 60) cold(p, n > 420); if (n == 60 || n == 300) warn(p, "lift");
            }
            case "level_177" -> {      // 劇院的座椅：坐久了就不想站起來
                if (!p.isPassenger()) return;
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2, true, false));
                if (p.tickCount % 100 < 20) { warn(p, "theatre"); p.hurt(p.damageSources().magic(), 2); }
            }
            case "level_380" -> {      // 站在車道上：先聽見喇叭，再來就是車
                String on = BuiltInRegistries.BLOCK.getKey(p.level().getBlockState(p.getBlockPosBelowThatAffectsMyMovement()).getBlock()).getPath();
                int n = on.equals("deadly_road") || on.equals("yellow_concrete") ? p.getPersistentData().getInt("backrooms_road") + 1 : 0; p.getPersistentData().putInt("backrooms_road", n);
                if (n == 1) { warn(p, "road"); p.level().playSound(null, at, net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, net.minecraft.sounds.SoundSource.BLOCKS, 1.2f, 0.5f); }
                if (n > 2) p.hurt(p.damageSources().flyIntoWall(), 200);
            }
            case "level_322" -> { if (p.tickCount % 900 < 20 && p.tickCount > 900) { warn(p, "strobe"); p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0, true, false)); } }      // 一直閃的牆
            default -> { }
        }
    }

    private Hazards() {}
}
