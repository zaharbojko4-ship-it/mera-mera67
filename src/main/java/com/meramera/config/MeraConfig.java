package com.meramera.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Серверний/спільний конфіг: config/meramera-common.toml */
public final class MeraConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue LOGIA_DODGE_CHANCE;
    public static final ForgeConfigSpec.BooleanValue WATER_WEAKNESS;
    public static final ForgeConfigSpec.BooleanValue KEEP_ON_DEATH;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("general");

        LOGIA_DODGE_CHANCE = b
                .comment("Шанс (0.0 - 1.0), що удар/снаряд пройде крізь тіло-вогонь (Логія) і не завдасть шкоди.")
                .defineInRange("logiaDodgeChance", 0.15D, 0.0D, 1.0D);

        WATER_WEAKNESS = b
                .comment("Слабкість до води: у воді гравець тоне, слабшає і сповільнюється.")
                .define("waterWeakness", true);

        KEEP_ON_DEATH = b
                .comment("Чи зберігати силу фрукта після смерті.")
                .define("keepPowerOnDeath", true);

        b.pop();
        SPEC = b.build();
    }

    private MeraConfig() {}
}
