package buclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BuClient implements ClientModInitializer {
    public static boolean fps = true;
    public static boolean coords = true;
    public static boolean clock = false;

    @Override
    public void onInitializeClient() {
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.buclient.menu", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                client.gui.setScreen(new ModMenuScreen());
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("buclient", "hud"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            int y = 5;
            if (fps) {
                graphics.text(mc.font, "FPS: " + mc.getFps(), 5, y, 0xFFFFFFFF);
                y += 11;
            }
            if (coords) {
                String pos = String.format("XYZ: %.0f %.0f %.0f",
                        mc.player.getX(), mc.player.getY(), mc.player.getZ());
                graphics.text(mc.font, pos, 5, y, 0xFFFFFFFF);
                y += 11;
            }
            if (clock) {
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
                graphics.text(mc.font, time, 5, y, 0xFFFFFFFF);
            }
        });
    }
}
