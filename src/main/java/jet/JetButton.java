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
        int x = getX(), y = getY();
        boolean hot = isSelected() || active_;
        JetClient.glass(c, x, y, getWidth(), getHeight(), hot ? 0x604FC3FF : 0x30FFFFFF, hot ? 0xD09FDCFF : 0x60FFFFFF);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
                x + getWidth() / 2, y + (getHeight() - 8) / 2, hot ? 0xFF9FDCFF : 0xFFFFFFFF);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) { appendDefaultNarrations(builder); }
}
