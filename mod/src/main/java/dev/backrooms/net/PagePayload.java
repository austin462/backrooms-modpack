package dev.backrooms.net;

import dev.backrooms.BackroomsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 攤開一張撕下來的紙。 */
public record PagePayload(int n, Component text) implements CustomPacketPayload {
    public static final Type<PagePayload> TYPE = new Type<>(BackroomsMod.id("page"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PagePayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.INT, PagePayload::n, ComponentSerialization.STREAM_CODEC, PagePayload::text, PagePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
