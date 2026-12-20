package io.github.term4.cuttlefish.link;

import io.github.term4.cuttlefish.Cuttlefish;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Raw bytes on one of our channels; {@code protocol} reads and writes them. */
record Payload(Type<Payload> type, byte[] data) implements CustomPacketPayload {

    static Type<Payload> channel(String name) {
        return new Type<>(Identifier.fromNamespaceAndPath(Cuttlefish.ID, name));
    }

    static StreamCodec<RegistryFriendlyByteBuf, Payload> codec(Type<Payload> type) {
        return StreamCodec.of((buf, payload) -> buf.writeBytes(payload.data), buf -> {
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return new Payload(type, data);
        });
    }
}
