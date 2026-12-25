package jet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

public class JetButton extends AbstractButton {
    private final Runnable action;
    private final boolean active_;

    public JetButton(int x, int y, int w, int h, String label, boolean highlighted, Runnable action) {
        super(x, y, w, h, Component.literal(label));
        this.action = action;
        this.active_ = highlighted;
    }

    @Override
    public void onPress(InputWithModifiers input) { action.run(); }

    @Override
    protected void extractContents(GuiGraphicsExtractor c, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY();
        boolean hot = isHoveredOrFocused() || active_;
        JetClient.glass(c, x, y, getWidth(), getHeight(), hot ? 0x604FC3FF : 0x30FFFFFF, hot ? 0xD09FDCFF : 0x60FFFFFF);
        c.centeredText(Minecraft.getInstance().font, getMessage(),
                x + getWidth() / 2, y + (getHeight() - 8) / 2, hot ? 0xFF9FDCFF : 0xFFFFFFFF);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
}
