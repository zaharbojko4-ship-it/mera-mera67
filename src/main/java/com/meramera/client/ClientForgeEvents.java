package com.meramera.client;

import com.meramera.MeraMeraMod;
import com.meramera.ability.Ability;
import com.meramera.network.AbilityPacket;
import com.meramera.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Клієнтські події: натискання клавіш і «тонемо у воді». */
@Mod.EventBusSubscriber(modid = MeraMeraMod.MODID, value = Dist.CLIENT)
public final class ClientForgeEvents {

    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        poll(ClientModEvents.KEY_HIKEN, Ability.HIKEN);
        poll(ClientModEvents.KEY_HIGAN, Ability.HIGAN);
        poll(ClientModEvents.KEY_ENJOMO, Ability.ENJOMO);
        poll(ClientModEvents.KEY_KAGEROU, Ability.KAGEROU);

        // Слабкість до води: користувач Дияволського фрукта тоне, як камінь.
        // Можна вибратися, якщо стоїш на дні або впираєшся в стіну (щоб не застрягти в ямі).
        if (ClientState.hasFruit && ClientState.waterWeak
                && player.isInWater() && !player.isPassenger()
                && !player.getAbilities().flying
                && !player.onGround() && !player.horizontalCollision) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, Math.min(motion.y, -0.15), motion.z);
        }
    }

    private static void poll(KeyMapping key, Ability ability) {
        while (key.consumeClick()) {
            if (ClientState.hasFruit) {
                ModNetwork.CHANNEL.sendToServer(new AbilityPacket(ability.id));
            }
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientState.reset();
    }
}
