package jet;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class JetTitleScreen extends Screen {
    public JetTitleScreen() { super(Text.literal("Jet Client")); }

    @Override
    protected void init() {
        int x = width / 2 - 90, y = height / 2 - 34;
        add(x, y, 180, "Singleplayer", () -> client.setScreen(new SelectWorldScreen(this)));
        add(x, y + 24, 180, "Multiplayer", () -> client.setScreen(new MultiplayerScreen(this)));
        add(x, y + 48, 180, "Jet Menu", () -> client.setScreen(new JetMenu(this)));
        add(x, y + 72, 88, "Options", () -> client.setScreen(new OptionsScreen(this, client.options)));
        add(x + 92, y + 72, 88, "Quit", () -> client.scheduleStop());
    }

    private void add(int x, int y, int w, String label, Runnable r) {
        addDrawableChild(new JetButton(x, y, w, 20, label, false, r));
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fillGradient(0, 0, width, height, 0xFF0B1020, 0xFF000000);
        long t = System.currentTimeMillis();
        for (int i = 0; i < 45; i++) { // jet streaks
            int len = 12 + i * 7 % 50;
            int x = (int) ((t / (8 + i % 9) + i * 137L) % (width + len)) - len;
            int y = i * 71 % Math.max(1, height);
            c.fill(x, y, x + len, y + 1, 0x304FC3FF);
            c.fill(x + len - 3, y, x + len, y + 1, 0xC0CFEFFF);
        }
        c.fill(width / 2 - 104, height / 2 - 92, width / 2 + 104, height / 2 + 70, 0x80000000);
        c.fill(width / 2 - 104, height / 2 - 92, width / 2 + 104, height / 2 - 52, 0x14FFFFFF);
        c.drawBorder(width / 2 - 104, height / 2 - 92, 208, 162, 0x604FC3FF);
        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, height / 2f - 80, 0);
        m.scale(3, 3, 1);
        c.drawCenteredTextWithShadow(textRenderer, "JET CLIENT", 0, 0, 0xFFFFFFFF);
        m.pop();
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
