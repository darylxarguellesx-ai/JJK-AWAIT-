package com.jjkawait.net;

import com.jjkawait.JjkAwait;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client to server: a single action id (choose a path, toggle the veil). */
public record ActionPayload(int action) implements CustomPayload {
    public static final CustomPayload.Id<ActionPayload> ID =
        new CustomPayload.Id<>(Identifier.of(JjkAwait.MOD_ID, "action"));

    public static final PacketCodec<RegistryByteBuf, ActionPayload> CODEC = new PacketCodec<>() {
        @Override
        public ActionPayload decode(RegistryByteBuf buf) {
            return new ActionPayload(buf.readVarInt());
        }

        @Override
        public void encode(RegistryByteBuf buf, ActionPayload v) {
            buf.writeVarInt(v.action());
        }
    };

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
