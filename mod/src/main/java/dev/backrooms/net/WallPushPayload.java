package dev.backrooms.net;

import dev.backrooms.BackroomsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 客戶端→伺服器：玩家剛剛又持續推著牆走了一秒（只有客戶端知道玩家按著前進鍵）。 */
public record WallPushPayload() implements CustomPacketPayload {
    public static final WallPushPayload INSTANCE = new WallPushPayload();
    public static final Type<WallPushPayload> TYPE = new Type<>(BackroomsMod.id("wall_push"));
    public static final StreamCodec<ByteBuf, WallPushPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
