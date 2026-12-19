package dev.backrooms.net;

import dev.backrooms.BackroomsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SanityPayload(float value) implements CustomPacketPayload {
    public static final Type<SanityPayload> TYPE = new Type<>(BackroomsMod.id("sanity"));
    public static final StreamCodec<ByteBuf, SanityPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, SanityPayload::value, SanityPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
