package buclient;

import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public class MainMenuScreen extends BuScreen {
    public MainMenuScreen() {
        super("B U C L I E N T");
    }

    @Override
    protected void build() {
        int x = width / 2 - 90;
        int y = height / 2 - 60;
        button(x, y, 180, () -> "Singleplayer", () -> true,
                () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
        button(x, y + 26, 180, () -> "Multiplayer", () -> true,
                () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
        button(x, y + 52, 180, () -> "Mods", () -> true,
                () -> minecraft.gui.setScreen(new ModMenuScreen()));
        button(x, y + 78, 180, () -> "Options", () -> true,
                () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false)));
        button(x, y + 104, 180, () -> "Quit", () -> false, () -> minecraft.stop());
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
