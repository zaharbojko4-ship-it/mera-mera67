package com.meramera.client;

/**
 * Стан гравця на клієнті (приходить від сервера пакетом SyncPacket).
 * Свідомо БЕЗ клієнтських імпортів — клас безпечно завантажується і на сервері.
 */
public final class ClientState {
    public static volatile boolean hasFruit;
    public static volatile boolean waterWeak;

    private ClientState() {}

    public static void reset() {
        hasFruit = false;
        waterWeak = false;
    }
}
