package dev.backrooms.client;

import dev.backrooms.BackroomsMod;
import dev.backrooms.ModEffects;
import dev.backrooms.ModItems;
import dev.backrooms.item.ObjectDef;
import dev.backrooms.item.ObjectItem;
import dev.backrooms.obj.Obj;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/** 物品在客戶端的效果：款式貼圖、3D 視覺眼鏡、奧塔瓦靜謐燈。 */
@EventBusSubscriber(modid = BackroomsMod.MODID, value = Dist.CLIENT)
public final class ObjectClient {
    /** 有款式的物品依款式換貼圖；開著的東西換成亮的貼圖。 */
    static void models() {
        for (ObjectDef d : ObjectDef.ALL.values()) {
            if (d.vars() > 0) ItemProperties.register(ModItems.OBJECTS.get(d.id()).get(), BackroomsMod.id("v"), (s, l, e, seed) -> Obj.variant(s));
            if (d.id().equals("object_7")) ItemProperties.register(ModItems.OBJECTS.get(d.id()).get(), BackroomsMod.id("v"), (s, l, e, seed) -> Obj.tag(s).contains("mem") ? 1 + Obj.tag(s).getInt("mem") : 0);
            if (d.id().equals("object_101")) ItemProperties.register(ModItems.OBJECTS.get(d.id()).get(), BackroomsMod.id("v"), (s, l, e, seed) -> Obj.tag(s).getInt("danger"));
        }
    }

    private static CameraType before;

    /** 3D 視覺眼鏡：戴著就是第三人稱。 */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post ev) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { before = null; return; }
        boolean on = ObjectItem.wears(mc.player, EquipmentSlot.HEAD, "object_29");
        if (on) {
            if (before == null) before = mc.options.getCameraType();
            if (mc.options.getCameraType() == CameraType.FIRST_PERSON) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (before != null) { mc.options.setCameraType(before); before = null; }
    }

    /** 奧塔瓦靜謐燈：周圍一片寂靜。 */
    @SubscribeEvent
    public static void sound(PlaySoundEvent ev) {
        var p = Minecraft.getInstance().player;
        if (p != null && ev.getSound() != null && ev.getSound().getLocation().getPath().endsWith(".step") && ObjectItem.wears(p, EquipmentSlot.FEET, "silent_boots")
                && p.distanceToSqr(ev.getSound().getX(), ev.getSound().getY(), ev.getSound().getZ()) < 4) { ev.setSound(null); return; }
        if (p != null && p.hasEffect(ModEffects.HUSH) && ev.getSound() != null && ev.getSound().getSource() != net.minecraft.sounds.SoundSource.MASTER) ev.setSound(null);
    }

    private ObjectClient() {}
}
