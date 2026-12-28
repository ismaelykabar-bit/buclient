package buclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Base screen with BuClient's own button style. */
public abstract class BuScreen extends Screen {
    private record Btn(int x, int y, int w, Supplier<String> label, Supplier<Boolean> lit, Runnable action) {
        boolean over(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + 20;
        }
    }

    private final List<Btn> buttons = new ArrayList<>();

    protected BuScreen(String title) {
        super(Component.literal(title));
    }

    @Override
    protected void init() {
        buttons.clear();
        build();
    }

    protected abstract void build();

    protected void button(int x, int y, int w, Supplier<String> label, Supplier<Boolean> lit, Runnable action) {
        buttons.add(new Btn(x, y, w, label, lit, action));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        g.centeredText(font, title, width / 2, height / 2 - 100, 0xFF4FC3F7);
        for (Btn b : buttons) {
            g.fill(b.x, b.y, b.x + b.w, b.y + 20, b.over(mx, my) ? 0xE0263B5E : 0xC0101826);
            g.fill(b.x, b.y, b.x + 3, b.y + 20, b.lit.get() ? 0xFF4FC3F7 : 0xFF555555);
            g.centeredText(font, b.label.get(), b.x + b.w / 2, b.y + 6, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (Btn b : buttons) {
                if (b.over(event.x(), event.y())) {
                    b.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }
}
