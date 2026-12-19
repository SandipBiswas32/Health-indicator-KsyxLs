package me.andrew.ksyxls;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class KsyxLsMod implements ClientModInitializer {
    public static final String MOD_ID = "ksyxls";

    public static final String CONFIG_FILE = "ksyxls.json";

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    public static final KeyMapping RENDERING_ENABLED_KEY_BINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + MOD_ID + ".renderingEnabled",
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    ));
    public static final KeyMapping HEART_STACKING_ENABLED_KEY_BINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + MOD_ID + ".heartStackingEnabled",
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    ));
    public static final KeyMapping INCREASE_HEART_OFFSET_KEY_BINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + MOD_ID + ".increaseHeartOffset",
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    ));
    public static final KeyMapping DECREASE_HEART_OFFSET_KEY_BINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + MOD_ID + ".decreaseHeartOffset",
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    ));

    @Override
    public void onInitializeClient() {
        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (RENDERING_ENABLED_KEY_BINDING.consumeClick()) {
                Config.setRenderingEnabled(!Config.getRenderingEnabled());
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal((Config.getRenderingEnabled() ? "Enabled" : "Disabled") + " KsyxLs"), true);
                }
            }

            while (HEART_STACKING_ENABLED_KEY_BINDING.consumeClick()) {
                Config.setHeartStackingEnabled(!Config.getHeartStackingEnabled());
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal((Config.getHeartStackingEnabled() ? "Enabled" : "Disabled") + " Heart Stacking"), true);
                }
            }

            while (INCREASE_HEART_OFFSET_KEY_BINDING.consumeClick()) {
                Config.setHeartOffset(Config.getHeartOffset() + 1);
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal("Set heart offset to " + Config.getHeartOffset()), true);
                }
            }

            while (DECREASE_HEART_OFFSET_KEY_BINDING.consumeClick()) {
                Config.setHeartOffset(Config.getHeartOffset() - 1);
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal("Set heart offset to " + Config.getHeartOffset()), true);
                }
            }
        });
    }
}
