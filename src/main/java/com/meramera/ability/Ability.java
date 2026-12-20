package com.meramera.ability;

import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;
import java.util.Locale;

/** Здібності Ейса. cooldownTicks: 20 тіків = 1 секунда. */
public enum Ability {
    HIKEN(0, 160),    // Вогняний кулак — велика вогняна куля
    HIGAN(1, 100),    // Вогняні кулі — залп дрібних вогняних куль
    ENJOMO(2, 240),   // Вогняне кільце навколо гравця
    KAGEROU(3, 120);  // Вогняний ривок уперед

    public final int id;
    public final int cooldownTicks;

    Ability(int id, int cooldownTicks) {
        this.id = id;
        this.cooldownTicks = cooldownTicks;
    }

    public Component displayName() {
        return Component.translatable("ability.meramera." + name().toLowerCase(Locale.ROOT));
    }

    @Nullable
    public static Ability byId(int id) {
        for (Ability ability : values()) {
            if (ability.id == id) {
                return ability;
            }
        }
        return null;
    }
}
