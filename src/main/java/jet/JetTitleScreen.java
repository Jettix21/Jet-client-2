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
        c.fillGradient(0, 0, width, height, 0xFF1B2A55, 0xFF0A0614);
        long t = System.currentTimeMillis();
        int[] colors = {0x4FC3FF, 0xB388FF, 0xFF5C9D, 0x4FFFD0};
        for (int i = 0; i < 4; i++) { // drifting light orbs behind the glass
            double a = t / (3000.0 + i * 900) + i * 1.7;
            int cx = (int) (width / 2 + Math.cos(a) * width * 0.3);
            int cy = (int) (height / 2 + Math.sin(a * 1.3) * height * 0.3);
            for (int r = height / 4; r > 0; r -= 6) {
                JetClient.glass(c, cx - r, cy - r, r * 2, r * 2, 0x14000000 | colors[i], 0);
            }
        }
        for (int i = 0; i < 30; i++) {
            int len = 12 + i * 7 % 50;
            int x = (int) ((t / (8 + i % 9) + i * 137L) % (width + len)) - len;
            int y = i * 71 % Math.max(1, height);
            c.fill(x, y, x + len, y + 1, 0x604FC3FF);
        }
        c.draw();
        applyBlur(delta); // frosted look (follows the Menu Background Blur setting)
        client.getFramebuffer().beginWrite(false);
        JetClient.glass(c, width / 2 - 108, height / 2 - 96, 216, 170, 0x28FFFFFF, 0x80FFFFFF);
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
