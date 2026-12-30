package me.swkgaming.enchain.neoforge;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record MultiUsePayload(boolean cycle) implements CustomPacketPayload {
    public static final Type<MultiUsePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("enchain", "multi_use"));
    public static final StreamCodec<FriendlyByteBuf, MultiUsePayload> CODEC =
        StreamCodec.composite(ByteBufCodecs.BOOL, MultiUsePayload::cycle, MultiUsePayload::new);
    @Override public Type<MultiUsePayload> type() { return TYPE; }
}
