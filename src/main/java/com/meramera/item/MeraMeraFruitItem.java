package com.meramera.item;

import com.meramera.client.ClientState;
import com.meramera.data.FruitData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Мера Мера но Мі — з'їж, щоб отримати вогняну силу Ейса. */
public class MeraMeraFruitItem extends Item {

    public MeraMeraFruitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // На клієнті стан приходить пакетом синхронізації, на сервері — з NBT гравця.
        boolean alreadyHas = level.isClientSide ? ClientState.hasFruit : FruitData.has(player);
        if (alreadyHas) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.meramera.already"), true);
            }
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer player && !FruitData.has(player)) {
            FruitData.set(player, true);

            ServerLevel serverLevel = player.serverLevel();
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2F, 0.8F);
            serverLevel.sendParticles(ParticleTypes.FLAME,
                    player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.5, 0.8, 0.5, 0.08);
            serverLevel.sendParticles(ParticleTypes.LAVA,
                    player.getX(), player.getY() + 1.0, player.getZ(), 15, 0.4, 0.6, 0.4, 0.0);

            // Дияволські фрукти жахливі на смак.
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100));
            player.displayClientMessage(Component.translatable("message.meramera.eaten")
                    .withStyle(ChatFormatting.GOLD), false);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.meramera.mera_mera_no_mi.tooltip.1").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item.meramera.mera_mera_no_mi.tooltip.2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.meramera.mera_mera_no_mi.tooltip.3").withStyle(ChatFormatting.DARK_AQUA));
    }
}
