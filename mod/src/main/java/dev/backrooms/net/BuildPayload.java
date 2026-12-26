package dev.backrooms.net;

import dev.backrooms.BackroomsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 在研究桌按下「製作」。 */
public record BuildPayload(int device) implements CustomPacketPayload {
    public static final Type<BuildPayload> TYPE = new Type<>(BackroomsMod.id("desk_build"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuildPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.INT, BuildPayload::device, BuildPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
