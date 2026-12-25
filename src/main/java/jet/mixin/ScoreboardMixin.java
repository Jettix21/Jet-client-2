package jet.mixin;

import jet.JetClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class ScoreboardMixin {
    private static final String TARGET = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V";

    @Inject(method = TARGET, at = @At("HEAD"), cancellable = true)
    private void jet$before(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        if (JetClient.CFG.scoreboardHidden) { ci.cancel(); return; }
        float s = JetClient.CFG.sbScale / 100f;
        // scale around the middle of the right edge
        float ax = c.getScaledWindowWidth(), ay = c.getScaledWindowHeight() / 2f;
        c.getMatrices().push();
        c.getMatrices().translate(ax + JetClient.CFG.sbX, ay + JetClient.CFG.sbY, 0);
        c.getMatrices().scale(s, s, 1);
        c.getMatrices().translate(-ax, -ay, 0);
    }

    @Inject(method = TARGET, at = @At("RETURN"))
    private void jet$after(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        if (!JetClient.CFG.scoreboardHidden) c.getMatrices().pop();
    }
}
