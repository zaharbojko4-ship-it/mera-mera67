package com.meramera.client;

import com.meramera.MeraMeraMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Реєстрація клавіш (шина мода, тільки клієнт). Змінити їх можна в Керуванні. */
@Mod.EventBusSubscriber(modid = MeraMeraMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    public static final String CATEGORY = "key.categories.meramera";

    public static final KeyMapping KEY_HIKEN = create("hiken", GLFW.GLFW_KEY_R);
    public static final KeyMapping KEY_HIGAN = create("higan", GLFW.GLFW_KEY_G);
    public static final KeyMapping KEY_ENJOMO = create("enjomo", GLFW.GLFW_KEY_V);
    public static final KeyMapping KEY_KAGEROU = create("kagerou", GLFW.GLFW_KEY_B);

    private ClientModEvents() {}

    private static KeyMapping create(String name, int keyCode) {
        return new KeyMapping("key.meramera." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, keyCode, CATEGORY);
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(KEY_HIKEN);
        event.register(KEY_HIGAN);
        event.register(KEY_ENJOMO);
        event.register(KEY_KAGEROU);
    }
}
