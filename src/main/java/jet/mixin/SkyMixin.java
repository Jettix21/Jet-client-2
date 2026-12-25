package jet.mixin;

import jet.JetClient;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnvironmentAttributeProbe.class)
public class SkyMixin {
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private void jet$sky(EnvironmentAttribute<?> attribute, float partialTicks, CallbackInfoReturnable<Object> cir) {
        if (attribute != EnvironmentAttributes.SKY_COLOR) return;
        int sky = JetClient.CFG.sky;
        if (sky == 0) return;
        int rgb = sky == 5 ? JetClient.color(6) : new int[]{0, 0x000005, 0x5B2A99, 0xFF7A3D, 0x6FE8C4}[sky];
        cir.setReturnValue(new Vector3f((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f));
    }
}
