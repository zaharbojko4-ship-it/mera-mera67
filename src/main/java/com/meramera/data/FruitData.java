package com.meramera.data;

import com.meramera.config.MeraConfig;
import com.meramera.network.ModNetwork;
import com.meramera.network.SyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/** Зберігає, чи має гравець силу Мера Мера но Мі (у persistent NBT гравця). */
public final class FruitData {
    private static final String KEY = "meramera_has_fruit";

    private FruitData() {}

    public static boolean has(Player player) {
        return player.getPersistentData().getBoolean(KEY);
    }

    public static void set(ServerPlayer player, boolean value) {
        if (value) {
            player.getPersistentData().putBoolean(KEY, true);
        } else {
            player.getPersistentData().remove(KEY);
        }
        sync(player);
    }

    /** Переносить стан зі старого екземпляра гравця на новий (смерть / повернення з Енду). */
    public static void copy(Player from, Player to) {
        if (has(from)) {
            to.getPersistentData().putBoolean(KEY, true);
        }
    }

    public static void sync(ServerPlayer player) {
        boolean has = has(player);
        boolean weak = has && MeraConfig.WATER_WEAKNESS.get();
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncPacket(has, weak));
    }
}
