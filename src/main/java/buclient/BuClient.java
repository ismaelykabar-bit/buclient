package buclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BuClient implements ClientModInitializer {
    public enum Mod {
        FPS("FPS", true), COORDS("Coordinates", true), DIRECTION("Direction", false),
        CLOCK("Clock", false), PING("Ping", false), SPEED("Speed", false),
        MEMORY("Memory", false), KEYS("Keystrokes", true), ARMOR("Armor status", true),
        SPRINT("Toggle sprint", false);

        final String label;
        boolean on;

        Mod(String label, boolean on) {
            this.label = label;
            this.on = on;
        }
    }

    @Override
    public void onInitializeClient() {
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.buclient.menu", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.gui.screen() instanceof TitleScreen) {
                client.gui.setScreen(new MainMenuScreen());
            }
            while (menuKey.consumeClick()) {
                client.gui.setScreen(new ModMenuScreen());
            }
            if (Mod.SPRINT.on && client.player != null && client.options.keyUp.isDown()) {
                client.options.keySprint.setDown(true);
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("buclient", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            List<String> lines = new ArrayList<>();
            if (Mod.FPS.on) lines.add("FPS: " + mc.getFps());
            if (Mod.COORDS.on) lines.add(String.format("XYZ: %.0f %.0f %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            if (Mod.DIRECTION.on) lines.add("Facing: " + mc.player.getDirection().getName());
            if (Mod.CLOCK.on) lines.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            if (Mod.PING.on && mc.getConnection() != null) {
                var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                if (info != null) lines.add("Ping: " + info.getLatency() + " ms");
            }
            if (Mod.SPEED.on) {
                double dx = mc.player.getX() - mc.player.xOld;
                double dz = mc.player.getZ() - mc.player.zOld;
                lines.add(String.format("Speed: %.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
            }
            if (Mod.MEMORY.on) {
                Runtime r = Runtime.getRuntime();
                lines.add("RAM: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " MB");
            }
            int y = 5;
            for (String line : lines) {
                g.fill(3, y - 2, 9 + mc.font.width(line), y + 9, 0x90101826);
                g.text(mc.font, line, 6, y, 0xFFFFFFFF);
                y += 12;
            }
            if (Mod.KEYS.on) {
                var o = mc.options;
                int top = y + 4;
                key(g, mc, "W", o.keyUp.isDown(), 25, top);
                key(g, mc, "A", o.keyLeft.isDown(), 5, top + 20);
                key(g, mc, "S", o.keyDown.isDown(), 25, top + 20);
                key(g, mc, "D", o.keyRight.isDown(), 45, top + 20);
                key(g, mc, "L", o.keyAttack.isDown(), 5, top + 40);
                key(g, mc, "R", o.keyUse.isDown(), 45, top + 40);
            }
            if (Mod.ARMOR.on) {
                int ay = g.guiHeight() - 90;
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    ItemStack item = mc.player.getItemBySlot(slot);
                    if (item.isEmpty()) continue;
                    g.item(item, 5, ay);
                    if (item.isDamageableItem()) {
                        g.text(mc.font, String.valueOf(item.getMaxDamage() - item.getDamageValue()),
                                24, ay + 4, 0xFFFFFFFF);
                    }
                    ay += 18;
                }
            }
        });
    }

    private static void key(GuiGraphicsExtractor g, Minecraft mc, String name, boolean down, int x, int y) {
        g.fill(x, y, x + 18, y + 18, down ? 0xD04FC3F7 : 0x90101826);
        g.centeredText(mc.font, name, x + 9, y + 5, 0xFFFFFFFF);
    }
}
