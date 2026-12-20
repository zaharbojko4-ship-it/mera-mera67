package com.meramera.network;

import com.meramera.ability.Ability;
import com.meramera.ability.AbilityHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клієнт -> сервер: гравець натиснув клавішу здібності. */
public record AbilityPacket(int abilityId) {

    public static void encode(AbilityPacket msg, FriendlyByteBuf buf) {
        buf.writeByte(msg.abilityId());
    }

    public static AbilityPacket decode(FriendlyByteBuf buf) {
        return new AbilityPacket(buf.readByte());
    }

    public static void handle(AbilityPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            Ability ability = Ability.byId(msg.abilityId());
            if (sender != null && ability != null) {
                AbilityHandler.tryUse(sender, ability);
            }
        });
        context.setPacketHandled(true);
    }
}
