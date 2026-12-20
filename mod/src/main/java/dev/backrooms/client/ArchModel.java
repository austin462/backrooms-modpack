package dev.backrooms.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.backrooms.entity.BackroomsEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 從 /backrooms_entity_models.json（tools/entity_models.py）組出來的方塊模型，動畫依每個部位的角色。
 */
public class ArchModel extends EntityModel<BackroomsEntity> {
    /** 一個部位的動畫設定 */
    record Anim(String part, String role, int ph, int side, int i, float amp) {}

    public static final Map<String, JsonObject> ARCH = new LinkedHashMap<>();

    static {
        var in = ArchModel.class.getResourceAsStream("/backrooms_entity_models.json");
        if (in != null) for (var e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().entrySet())
            ARCH.put(e.getKey(), e.getValue().getAsJsonObject());
    }

    public static LayerDefinition layer(String arch) {
        JsonObject a = ARCH.get(arch);
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (JsonElement pe : a.getAsJsonArray("parts")) {
            JsonObject p = pe.getAsJsonObject();
            CubeListBuilder b = CubeListBuilder.create();
            for (JsonElement ce : p.getAsJsonArray("cubes")) {
                JsonObject c = ce.getAsJsonObject();
                float[] o = f3(c, "o"), s = f3(c, "s");
                var uv = c.getAsJsonArray("uv");
                b.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt()).addBox(o[0], o[1], o[2], s[0], s[1], s[2]);
            }
            float[] pv = f3(p, "pivot"), r = f3(p, "rot");
            root.addOrReplaceChild(p.get("name").getAsString(), b, PartPose.offsetAndRotation(pv[0], pv[1], pv[2], r[0], r[1], r[2]));
        }
        var tex = a.getAsJsonArray("tex");
        return LayerDefinition.create(mesh, tex.get(0).getAsInt(), tex.get(1).getAsInt());
    }

    private static float[] f3(JsonObject o, String k) {
        var a = o.getAsJsonArray(k);
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }

    private final ModelPart root;
    private final List<ModelPart> parts = new ArrayList<>();
    private final List<Anim> anims = new ArrayList<>();
    private final boolean humanoidArms;

    public ArchModel(ModelPart root, String arch) {
        this.root = root;
        boolean arms = false;
        for (JsonElement pe : ARCH.get(arch).getAsJsonArray("parts")) {
            JsonObject p = pe.getAsJsonObject();
            String name = p.get("name").getAsString();
            parts.add(root.getChild(name));
            anims.add(new Anim(name, p.get("anim").getAsString(), p.has("ph") ? p.get("ph").getAsInt() : 0,
                    p.has("side") ? p.get("side").getAsInt() : 0, p.has("i") ? p.get("i").getAsInt() : 0,
                    p.has("amp") ? p.get("amp").getAsFloat() : 1f));
            if (name.startsWith("arm")) arms = true;
        }
        this.humanoidArms = arms;
    }

    @Override
    public void setupAnim(BackroomsEntity e, float swing, float amount, float age, float yaw, float pitch) {
        boolean frozen = e.isNoAi();
        if (frozen) age = 0;
        for (int k = 0; k < parts.size(); k++) {
            ModelPart p = parts.get(k);
            Anim a = anims.get(k);
            p.resetPose();
            switch (a.role()) {
                case "head" -> {
                    p.yRot += yaw * Mth.DEG_TO_RAD;
                    p.xRot += pitch * Mth.DEG_TO_RAD;
                }
                case "leg" -> p.xRot += Mth.cos(swing * 0.6662f + a.ph() * Mth.PI) * 1.3f * amount;
                case "arm" -> {
                    if (humanoidArms && e.isAggressive()) { // 原版殭屍那樣把手伸出來
                        p.xRot += -1.45f + Mth.sin(age * 0.09f + a.ph()) * 0.05f;
                    } else {
                        p.xRot += Mth.cos(swing * 0.6662f + a.ph() * Mth.PI) * 1.1f * amount;
                        p.zRot += (a.ph() == 0 ? 1 : -1) * (Mth.cos(age * 0.09f) * 0.04f + 0.04f);
                    }
                }
                case "wing" -> p.zRot += a.side() * (e.onGround() && !e.isNoGravity() ? 0.1f : 0.25f + Mth.sin(age * 1.3f) * 0.6f);
                case "tail" -> p.yRot += Mth.sin(age * 0.25f + swing * 0.5f) * 0.35f;
                case "seg" -> {
                    float w = Mth.sin(age * 0.25f + swing * 0.6f - a.i() * 0.7f);
                    p.yRot += w * 0.3f;
                    p.x += w * 1.2f;
                }
                case "float" -> p.y += Mth.sin(age * 0.1f) * a.amp();
                case "spin" -> {
                    p.yRot += age * 0.05f;
                    p.y += Mth.sin(age * 0.1f);
                }
                case "wheel" -> p.xRot += swing * 1.2f;
                case "sleg" -> {
                    float ph = a.i() * Mth.HALF_PI + a.ph() * Mth.PI;
                    float sgn = a.ph() == 0 ? 1 : -1;
                    p.yRot += -Mth.cos(swing * 0.6662f * 2 + ph) * 0.4f * amount * sgn;
                    p.zRot += Math.abs(Mth.sin(swing * 0.6662f + ph) * 0.4f) * amount * sgn;
                }
                case "flail" -> {
                    p.xRot += Mth.sin(age * 0.35f + a.i() * 1.7f) * 0.35f + Mth.cos(swing * 0.9f + a.i()) * amount * 0.8f;
                    p.zRot += Mth.cos(age * 0.27f + a.i()) * 0.25f;
                }
                case "sway" -> p.zRot += Mth.sin(age * 0.06f) * 0.07f;
                default -> { }
            }
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buf, int light, int overlay, int color) {
        root.render(pose, buf, light, overlay, color);
    }
}
