package jet.mixin;

import jet.JetClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryMixin extends AbstractContainerScreen<InventoryMenu> {
    private InventoryMixin(InventoryMenu m, Inventory i, Component t) { super(m, i, t); }

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void jet$black(GuiGraphicsExtractor c, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!JetClient.CFG.blackInventory) return;
        extractTransparentBackground(c);
        int x = leftPos, y = topPos;
        c.fill(x, y, x + imageWidth, y + imageHeight, 0xE8050507);
        c.outline(x, y, imageWidth, imageHeight, 0xFF4FC3FF);
        c.fill(x + 26, y + 8, x + 75, y + 78, 0xFF000000);
        for (Slot s : menu.slots) {
            c.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF17181D);
            c.outline(x + s.x - 1, y + s.y - 1, 18, 18, 0x30FFFFFF);
        }
        InventoryScreen.extractEntityInInventoryFollowsMouse(c, x + 26, y + 8, x + 75, y + 78, 30, 0.0625f,
                mouseX, mouseY, minecraft.player);
        ci.cancel();
    }

    @Inject(method = "extractLabels", at = @At("HEAD"), cancellable = true)
    private void jet$title(GuiGraphicsExtractor c, int mouseX, int mouseY, CallbackInfo ci) {
        if (!JetClient.CFG.blackInventory) return;
        c.text(font, title, titleLabelX, titleLabelY, 0xFF9FDCFF, false);
        ci.cancel();
    }
}
