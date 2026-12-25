package jet.mixin;

import jet.JetClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class LookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void jet$turn(double dx, double dy, CallbackInfo ci) {
        if (!JetClient.looking || (Object) this != MinecraftClient.getInstance().player) return;
        JetClient.lookYaw += (float) dx * 0.15f;
        JetClient.lookPitch = Math.max(-90, Math.min(90, JetClient.lookPitch + (float) dy * 0.15f));
        ci.cancel();
    }
}
