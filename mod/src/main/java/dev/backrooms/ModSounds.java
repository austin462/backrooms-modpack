package dev.backrooms;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, BackroomsMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_LEVEL_0 = reg("ambient.level_0");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_LEVEL_1 = reg("ambient.level_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_LEVEL_2 = reg("ambient.level_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_LEVEL_37 = reg("ambient.level_37");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_LEVEL_5 = reg("ambient.level_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_LEVEL_20 = reg("ambient.level_20");
    public static final DeferredHolder<SoundEvent, SoundEvent> BREATH = reg("entity.breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> NOCLIP = reg("noclip");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIGHT_BUZZ = reg("light_buzz");

    public static final DeferredHolder<SoundEvent, SoundEvent> VOICES = reg("level0.voices");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRATCHING = reg("level0.scratching");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_CLANG = reg("dread.clang");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_DOOR = reg("dread.door");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_DRAG = reg("dread.drag");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_DRIP = reg("dread.drip");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREAD_SWITCH = reg("dread.switch");
    public static final DeferredHolder<SoundEvent, SoundEvent> INSECTS = reg("level0.insects");

    private static DeferredHolder<SoundEvent, SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(BackroomsMod.id(name)));
    }

    private ModSounds() {}
}
