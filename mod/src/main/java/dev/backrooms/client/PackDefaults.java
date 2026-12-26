package dev.backrooms.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.backrooms.BackroomsMod;
import dev.backrooms.Levels;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

/**
 * 模組包的預設設定。每個版本只套用一次（記在 config/backrooms-defaults.txt），
 * 之後玩家自己改的設定不會被蓋掉；更新模組包也不需要覆蓋整個 options.txt。
 */
@EventBusSubscriber(modid = BackroomsMod.MODID, value = Dist.CLIENT)
public final class PackDefaults {
    private static final String VERSION = "3";
    private static boolean done;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (done) return;
        done = true;
        Path marker = FMLPaths.CONFIGDIR.get().resolve("backrooms-defaults.txt");
        try {
            String old = Files.exists(marker) ? Files.readString(marker).strip() : "";
            if (old.equals(VERSION)) return;
            Minecraft mc = Minecraft.getInstance();
            if (old.isEmpty()) apply(mc);
            // 第 2 版：最前面的載入畫面用黑底，不要紅底
            if (!old.equals("2")) mc.options.darkMojangStudiosBackground().set(true);
            keys(mc);
            mc.options.save();
            Files.writeString(marker, VERSION);
        } catch (IOException e) {
            BackroomsMod.LOGGER.warn("Could not store the pack defaults marker", e);
        }
    }

    private static void apply(Minecraft mc) {
        var o = mc.options;
        o.getSoundSourceOptionInstance(SoundSource.MUSIC).set(0.0);
        o.guiScale().set(3);
        o.bobView().set(false);
        o.gamma().set(1.0);
        o.framerateLimit().set(260); // 無限制
        o.enableVsync().set(true);
        o.renderDistance().set(12);
        o.simulationDistance().set(12);
        // 第一人稱模型的開關鍵預設是 F6，就在 F5（切換視角）旁邊，誤按後手會一直是原版的
        for (KeyMapping key : o.keyMappings)
            if (key.getName().equals("key.firstperson.toggle") && key.getKey().getValue() == 295) key.setKey(InputConstants.UNKNOWN);
        KeyMapping.resetMapping();
        o.save();
        mc.resizeDisplay();
        BackroomsMod.LOGGER.info("Applied the Backrooms pack default settings");
    }

    /** 第 3 版：同一個鍵不要做兩件事。只動還停在預設值的，玩家自己改過的不碰。 */
    private static void keys(Minecraft mc) {
        for (KeyMapping key : mc.options.keyMappings) {
            if (!key.isDefault()) continue;
            InputConstants.Key to = switch (key.getName()) {
                case "key.saveToolbarActivator" -> InputConstants.UNKNOWN;                              // C 留給放大鏡（這個只有創造模式會用到）
                case "iris.keybind.reload", "iris.keybind.toggleShaders" -> InputConstants.UNKNOWN;     // R 留給 JEI 看配方；K 誤按會關掉光影
                case "iris.keybind.shaderPackSelection" -> InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_F8);   // O 留給 JEI
                default -> null;
            };
            if (to != null) key.setKey(to);
        }
        KeyMapping.resetMapping();
    }

    /** 後室裡沒有原版配樂（就算之後把音樂音量打開）。 */
    @SubscribeEvent
    public static void music(SelectMusicEvent event) {
        var level = Minecraft.getInstance().level;
        if (level != null && Levels.of(level.dimension()) != null) event.setMusic(null);
    }

    private PackDefaults() {}
}
