package jet.mixin;

import jet.JetClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryMixin extends HandledScreen<PlayerScreenHandler> {
    private InventoryMixin(PlayerScreenHandler h, PlayerInventory i, Text t) { super(h, i, t); }

    @Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
    private void jet$black(DrawContext c, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        if (!JetClient.CFG.blackInventory) return;
        c.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xE8050507);
        c.drawBorder(x, y, backgroundWidth, backgroundHeight, 0xFF4FC3FF);
        c.fill(x + 26, y + 8, x + 75, y + 78, 0xFF000000);
        for (Slot s : handler.slots) {
            c.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF17181D);
            c.drawBorder(x + s.x - 1, y + s.y - 1, 18, 18, 0x30FFFFFF);
        }
        InventoryScreen.drawEntity(c, x + 26, y + 8, x + 75, y + 78, 30, 0.0625f, mouseX, mouseY, client.player);
        ci.cancel();
    }

    @Inject(method = "drawForeground", at = @At("HEAD"), cancellable = true)
    private void jet$title(DrawContext c, int mouseX, int mouseY, CallbackInfo ci) {
        if (!JetClient.CFG.blackInventory) return;
        c.drawText(textRenderer, title, titleX, titleY, 0xFF9FDCFF, false);
        ci.cancel();
    }
}
