package dev.backrooms.net;

import dev.backrooms.BackroomsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 注視的畫面效果：0 結束、1 警告、2 正在看、3 被看見。 */
public record GazePayload(int state) implements CustomPacketPayload {
    public static final Type<GazePayload> TYPE = new Type<>(BackroomsMod.id("gaze"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GazePayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.INT, GazePayload::state, GazePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
