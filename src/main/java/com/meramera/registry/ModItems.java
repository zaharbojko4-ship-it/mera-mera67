package com.meramera.registry;

import com.meramera.MeraMeraMod;
import com.meramera.item.MeraMeraFruitItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MeraMeraMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MeraMeraMod.MODID);

    public static final RegistryObject<Item> MERA_MERA_NO_MI = ITEMS.register("mera_mera_no_mi",
            () -> new MeraMeraFruitItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
                    .food(new FoodProperties.Builder()
                            .nutrition(1)
                            .saturationMod(0.1F)
                            .alwaysEat()
                            .build())));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("meramera",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.meramera"))
                    .icon(() -> new ItemStack(MERA_MERA_NO_MI.get()))
                    .displayItems((params, output) -> output.accept(MERA_MERA_NO_MI.get()))
                    .build());

    private ModItems() {}
}
