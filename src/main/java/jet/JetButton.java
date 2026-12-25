package jet;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

public class JetButton extends PressableWidget {
    private final Runnable action;
    private final boolean active_;

    public JetButton(int x, int y, int w, int h, String label, boolean highlighted, Runnable action) {
        super(x, y, w, h, Text.literal(label));
        this.action = action;
        this.active_ = highlighted;
    }

    @Override
    public void onPress() { action.run(); }

    @Override
    protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY(), r = x + getWidth(), b = y + getHeight();
        boolean hot = isSelected() || active_;
        c.fillGradient(x, y, r, b, hot ? 0xE0303848 : 0xB0181a20, hot ? 0xE0141c2c : 0xC0050507);
        c.fill(x + 1, y + 1, r - 1, y + getHeight() / 2, 0x18FFFFFF); // gloss
        c.drawBorder(x, y, getWidth(), getHeight(), hot ? 0xFF4FC3FF : 0x40FFFFFF);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
                x + getWidth() / 2, y + (getHeight() - 8) / 2, hot ? 0xFF9FDCFF : 0xFFFFFFFF);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) { appendDefaultNarrations(builder); }
}
