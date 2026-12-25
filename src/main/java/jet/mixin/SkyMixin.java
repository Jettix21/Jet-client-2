package jet.mixin;

import jet.JetClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void jet$sky(Vec3d pos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        int sky = JetClient.CFG.sky;
        if (sky == 0) return;
        int rgb = sky == 5 ? JetClient.color(6) : new int[]{0, 0x000005, 0x5B2A99, 0xFF7A3D, 0x6FE8C4}[sky];
        cir.setReturnValue(new Vec3d((rgb >> 16 & 255) / 255.0, (rgb >> 8 & 255) / 255.0, (rgb & 255) / 255.0));
    }
}
