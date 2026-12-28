package buclient;

public class ModMenuScreen extends BuScreen {
    public ModMenuScreen() {
        super("BUCLIENT MODS");
    }

    @Override
    protected void build() {
        BuClient.Mod[] mods = BuClient.Mod.values();
        for (int i = 0; i < mods.length; i++) {
            BuClient.Mod m = mods[i];
            button(width / 2 - 154 + (i % 2) * 158, height / 2 - 82 + (i / 2) * 24, 150,
                    () -> m.label + (m.on ? ": ON" : ": OFF"), () -> m.on, () -> m.on = !m.on);
        }
        button(width / 2 - 75, height / 2 + 70, 150, () -> "Done", () -> true, this::onClose);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
