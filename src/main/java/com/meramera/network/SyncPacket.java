package com.meramera.network;

import com.meramera.client.ClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Сервер -> клієнт: чи має гравець силу фрукта і чи діє слабкість до води. */
public record SyncPacket(boolean hasFruit, boolean waterWeak) {

    public static void encode(SyncPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.hasFruit());
        buf.writeBoolean(msg.waterWeak());
    }

    public static SyncPacket decode(FriendlyByteBuf buf) {
        return new SyncPacket(buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(SyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        // ClientState — звичайний клас без клієнтських імпортів, тому безпечний і на сервері.
        context.enqueueWork(() -> {
            ClientState.hasFruit = msg.hasFruit();
            ClientState.waterWeak = msg.waterWeak();
        });
        context.setPacketHandled(true);
    }
}
