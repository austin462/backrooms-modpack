package dev.backrooms.net;

import dev.backrooms.BackroomsMod;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 手冊翻開時的內容：每一頁是幾行字。level 是現在這一層的編號（不在後室是 -1）。 */
public record LogPayload(int level, List<List<Component>> pages) implements CustomPacketPayload {
    public static final Type<LogPayload> TYPE = new Type<>(BackroomsMod.id("log"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LogPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, LogPayload::level,
            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs.list()), LogPayload::pages,
            LogPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
