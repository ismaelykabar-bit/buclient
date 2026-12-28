package buclient;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

public class ModMenuScreen extends Screen {
    public ModMenuScreen() {
        super(Component.literal("BuClient Mods"));
    }

    @Override
    protected void init() {
        int top = height / 2 - 50;
        toggle("FPS", top, () -> BuClient.fps, () -> BuClient.fps = !BuClient.fps);
        toggle("Coordinates", top + 24, () -> BuClient.coords, () -> BuClient.coords = !BuClient.coords);
        toggle("Clock", top + 48, () -> BuClient.clock, () -> BuClient.clock = !BuClient.clock);
        addRenderableWidget(Button.builder(Component.literal("BuClient: Done"), b -> onClose())
                .bounds(width / 2 - 75, top + 80, 150, 20).build());
    }

    private void toggle(String name, int y, BooleanSupplier on, Runnable flip) {
        addRenderableWidget(Button.builder(label(name, on), b -> {
            flip.run();
            b.setMessage(label(name, on));
        }).bounds(width / 2 - 75, y, 150, 20).build());
    }

    private Component label(String name, BooleanSupplier on) {
        return Component.literal(name + ": " + (on.getAsBoolean() ? "ON" : "OFF"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
