package dev.backrooms;

import dev.backrooms.net.SanityPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

public final class Sanity {
    public static float get(ServerPlayer p) { return p.getData(ModAttachments.SANITY); }

    public static void set(ServerPlayer p, float v) {
        float c = Mth.clamp(v, 0f, 100f);
        p.setData(ModAttachments.SANITY, c);
        PacketDistributor.sendToPlayer(p, new SanityPayload(c));
    }

    public static void add(ServerPlayer p, float d) { set(p, get(p) + d); }

    private Sanity() {}
}
