package com.meramera.ability;

import com.meramera.data.FruitData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Серверна логіка здібностей: перевірки, перезарядка, ефекти. */
public final class AbilityHandler {
    private static final Map<UUID, long[]> COOLDOWNS = new ConcurrentHashMap<>();

    private AbilityHandler() {}

    public static void clear(UUID playerId) {
        COOLDOWNS.remove(playerId);
    }

    public static void tryUse(ServerPlayer player, Ability ability) {
        if (!FruitData.has(player)) {
            player.displayClientMessage(Component.translatable("message.meramera.no_power"), true);
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        if (player.isInWater()) {
            player.displayClientMessage(Component.translatable("message.meramera.in_water"), true);
            return;
        }

        long now = player.server.getTickCount();
        long[] readyAt = COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new long[Ability.values().length]);
        long ready = readyAt[ability.ordinal()];
        if (now < ready) {
            String seconds = String.format(Locale.ROOT, "%.1f", (ready - now) / 20.0);
            player.displayClientMessage(
                    Component.translatable("message.meramera.cooldown", ability.displayName(), seconds), true);
            return;
        }
        readyAt[ability.ordinal()] = now + ability.cooldownTicks;

        switch (ability) {
            case HIKEN -> hiken(player);
            case HIGAN -> higan(player);
            case ENJOMO -> enjomo(player);
            case KAGEROU -> kagerou(player);
        }
        player.displayClientMessage(ability.displayName(), true);
    }

    // ---------------------------------------------------------------- Hiken

    /** Хікен: велика вогняна куля, що вибухає при влучанні. */
    private static void hiken(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();

        LargeFireball fireball = new LargeFireball(level, player, look.x, look.y, look.z, 2);
        fireball.setPos(
                player.getX() + look.x * 1.5,
                player.getEyeY() - 0.2 + look.y * 1.5,
                player.getZ() + look.z * 1.5);
        fireball.setDeltaMovement(look.scale(1.4));
        level.addFreshEntity(fireball);

        sound(level, player, SoundEvents.BLAZE_SHOOT, 1.5F, 0.7F);
        level.sendParticles(ParticleTypes.FLAME,
                player.getX() + look.x, player.getEyeY() - 0.2 + look.y, player.getZ() + look.z,
                20, 0.3, 0.3, 0.3, 0.05);
    }

    // ---------------------------------------------------------------- Higan

    /** Хіґан: залп із п'яти дрібних вогняних куль зі невеликим розкидом. */
    private static void higan(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        RandomSource random = player.getRandom();

        for (int i = 0; i < 5; i++) {
            Vec3 dir = look.add(
                    (random.nextDouble() - 0.5) * 0.16,
                    (random.nextDouble() - 0.5) * 0.16,
                    (random.nextDouble() - 0.5) * 0.16).normalize();

            SmallFireball fireball = new SmallFireball(level, player, dir.x, dir.y, dir.z);
            fireball.setPos(
                    player.getX() + dir.x * 1.2,
                    player.getEyeY() - 0.2 + dir.y * 1.2,
                    player.getZ() + dir.z * 1.2);
            fireball.setDeltaMovement(dir.scale(1.6));
            level.addFreshEntity(fireball);
        }

        sound(level, player, SoundEvents.BLAZE_SHOOT, 1.0F, 1.4F);
    }

    // --------------------------------------------------------------- Enjomo

    /** Енджомо: вогняне кільце — шкодить, підпалює й відштовхує всіх навколо. */
    private static void enjomo(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        double radius = 5.5;
        DamageSource source = level.damageSources().playerAttack(player);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                e -> canTarget(player, e) && e.distanceToSqr(player) <= radius * radius)) {
            target.hurt(source, 6.0F);
            target.setSecondsOnFire(6);
            target.knockback(0.6, player.getX() - target.getX(), player.getZ() - target.getZ());
        }

        for (int layer = 0; layer < 3; layer++) {
            for (int i = 0; i < 48; i++) {
                double angle = 2.0 * Math.PI * i / 48.0;
                level.sendParticles(ParticleTypes.FLAME,
                        player.getX() + Math.cos(angle) * radius,
                        player.getY() + 0.2 + layer * 0.7,
                        player.getZ() + Math.sin(angle) * radius,
                        2, 0.05, 0.2, 0.05, 0.01);
            }
        }
        level.sendParticles(ParticleTypes.LAVA,
                player.getX(), player.getY() + 1.0, player.getZ(), 20, 1.5, 0.5, 1.5, 0.0);
        sound(level, player, SoundEvents.FIRECHARGE_USE, 1.5F, 0.6F);
    }

    // -------------------------------------------------------------- Kagerou

    /** Кагеро: вогняний ривок уперед; усіх на шляху обпікає. */
    private static void kagerou(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        Vec3 dir = new Vec3(look.x, look.y * 0.6, look.z).normalize();
        double reach = 7.0;

        AABB path = player.getBoundingBox().expandTowards(dir.scale(reach)).inflate(1.0);
        DamageSource source = level.damageSources().playerAttack(player);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, path, e -> canTarget(player, e))) {
            target.hurt(source, 5.0F);
            target.setSecondsOnFire(4);
        }

        for (double d = 0.0; d <= reach; d += 0.5) {
            level.sendParticles(ParticleTypes.FLAME,
                    player.getX() + dir.x * d, player.getY() + 1.0 + dir.y * d, player.getZ() + dir.z * d,
                    4, 0.25, 0.25, 0.25, 0.02);
            level.sendParticles(ParticleTypes.LARGE_SMOKE,
                    player.getX() + dir.x * d, player.getY() + 1.0 + dir.y * d, player.getZ() + dir.z * d,
                    1, 0.15, 0.15, 0.15, 0.0);
        }

        player.setDeltaMovement(dir.x * 1.8, dir.y * 1.2 + 0.1, dir.z * 1.8);
        player.hurtMarked = true; // змусити сервер відправити клієнту нову швидкість
        player.fallDistance = 0.0F;
        sound(level, player, SoundEvents.FIRECHARGE_USE, 1.2F, 1.2F);
    }

    // -------------------------------------------------------------- helpers

    private static boolean canTarget(ServerPlayer owner, LivingEntity entity) {
        if (entity == owner || !entity.isAlive() || entity.isSpectator() || entity instanceof ArmorStand) {
            return false;
        }
        if (entity instanceof Player other && !owner.canHarmPlayer(other)) {
            return false;
        }
        return !(entity instanceof TamableAnimal pet && pet.isOwnedBy(owner));
    }

    private static void sound(ServerLevel level, ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }
}
