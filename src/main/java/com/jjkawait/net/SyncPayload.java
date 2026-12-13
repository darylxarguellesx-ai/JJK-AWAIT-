package com.jjkawait.net;

import com.jjkawait.JjkAwait;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Server to client: everything the HUD needs. */
public record SyncPayload(int origin, int level, int xp, int energy, int focus, int veil) implements CustomPayload {
    public static final CustomPayload.Id<SyncPayload> ID =
        new CustomPayload.Id<>(Identifier.of(JjkAwait.MOD_ID, "sync"));

    public static final PacketCodec<RegistryByteBuf, SyncPayload> CODEC = new PacketCodec<>() {
        @Override
        public SyncPayload decode(RegistryByteBuf buf) {
            return new SyncPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
        }

        @Override
        public void encode(RegistryByteBuf buf, SyncPayload v) {
            buf.writeVarInt(v.origin());
            buf.writeVarInt(v.level());
            buf.writeVarInt(v.xp());
            buf.writeVarInt(v.energy());
            buf.writeVarInt(v.focus());
            buf.writeVarInt(v.veil());
        }
    };

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
