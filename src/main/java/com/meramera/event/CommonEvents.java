package com.meramera.event;

import com.meramera.MeraMeraMod;
import com.meramera.ability.AbilityHandler;
import com.meramera.command.MeraCommand;
import com.meramera.config.MeraConfig;
import com.meramera.data.FruitData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Пасивні властивості фрукта: імунітет до вогню, Логія, слабкість до води. */
@Mod.EventBusSubscriber(modid = MeraMeraMod.MODID)
public final class CommonEvents {

    private CommonEvents() {}

    @SubscribeEvent
    public static void onAttacked(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !FruitData.has(player)) {
            return;
        }
        DamageSource source = event.getSource();

        // 1) Повний імунітет до вогню й лави.
        if (source.is(DamageTypeTags.IS_FIRE)) {
            event.setCanceled(true);
            player.clearFire();
            return;
        }

        // 2) Власні вогняні кулі не шкодять власнику (вибух).
        if (source.is(DamageTypeTags.IS_EXPLOSION)
                && source.getDirectEntity() instanceof Fireball
                && source.getEntity() == player) {
            event.setCanceled(true);
            return;
        }

        // 3) Логія: удар/снаряд іноді проходить крізь тіло-вогонь.
        if (source.getDirectEntity() != null
                && !source.is(DamageTypeTags.IS_EXPLOSION)
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && player.getRandom().nextDouble() < MeraConfig.LOGIA_DODGE_CHANCE.get()) {
            event.setCanceled(true);
            ServerLevel level = player.serverLevel();
            level.sendParticles(ParticleTypes.FLAME,
                    player.getX(), player.getY() + 1.0, player.getZ(), 25, 0.4, 0.6, 0.4, 0.05);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8F, 1.5F);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)
                || !FruitData.has(player)) {
            return;
        }

        if (player.isOnFire()) {
            player.clearFire();
        }

        if (MeraConfig.WATER_WEAKNESS.get() && player.isInWater() && !player.isPassenger()) {
            // Слабкість до води: слабшаєш і сповільнюєшся (тонути змушує клієнтська частина).
            if (player.tickCount % 10 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1, false, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 0, false, false, true));
            }
        } else if (player.tickCount % 6 == 0 && !player.isSpectator() && !player.isInvisible()) {
            // Ледь помітні язики полум'я навколо тіла.
            player.serverLevel().sendParticles(ParticleTypes.FLAME,
                    player.getX(), player.getY() + 1.0, player.getZ(), 1, 0.3, 0.5, 0.3, 0.01);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && !MeraConfig.KEEP_ON_DEATH.get()) {
            return;
        }
        FruitData.copy(event.getOriginal(), event.getEntity());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FruitData.sync(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FruitData.sync(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        AbilityHandler.clear(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        MeraCommand.register(event.getDispatcher());
    }
}
