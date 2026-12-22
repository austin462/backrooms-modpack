package dev.backrooms.client;

import dev.backrooms.Levels;
import dev.backrooms.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;

/**
 * Level 0 的燈管嗡鳴。平常很小聲、緩慢起伏；很偶爾會越來越大聲，然後突然整個安靜下來（Wiki）。
 * 沒有燈的地方（停電區）聽不到。
 */
public class LobbyHum extends AbstractTickableSoundInstance {
    private static LobbyHum playing;
    private int t, spikeAt = 20 * 180;
    private float target;

    private LobbyHum() {
        super(ModSounds.AMBIENT_LEVEL_0.get(), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        looping = true;
        delay = 0;
        relative = true;
        attenuation = Attenuation.NONE;
        volume = 0.01f;
    }

    static void clientTick(Minecraft mc) {
        boolean here = mc.level != null && mc.player != null && Levels.of(mc.level.dimension()) == Levels.LEVEL_0;
        if (here && (playing == null || playing.isStopped() || !mc.getSoundManager().isActive(playing) && playing.t > 40)) {
            playing = new LobbyHum();
            mc.getSoundManager().play(playing);
        }
    }

    @Override
    public boolean canStartSilent() { return true; }

    @Override
    public void tick() {
        var mc = Minecraft.getInstance();
        t++;
        if (mc.level == null || mc.player == null || Levels.of(mc.level.dimension()) != Levels.LEVEL_0) { stop(); return; }
        if (t % 10 == 1) {
            int light = mc.level.getBrightness(LightLayer.BLOCK, BlockPos.containing(mc.player.getEyePosition()).above(3));
            target = light < 3 ? 0 : 0.13f + 0.05f * Mth.sin(t * 0.004f);
        }
        float goal = target;
        int s = t - spikeAt;
        if (s >= 0 && s < 160) goal = target * (1 + s / 160f * 1.8f);       // 八秒內越來越大聲
        else if (s >= 160 && s < 360) { volume = 0; return; }               // 然後突然什麼都沒有
        else if (s >= 360) spikeAt = t + 20 * (180 + random.nextInt(300));
        volume += (goal - volume) * 0.05f;
    }
}
