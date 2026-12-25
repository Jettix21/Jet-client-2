package jet.mixin;

import jet.JetClient;
import jet.Textures;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class SkinMixin {
    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void jet$skin(CallbackInfoReturnable<SkinTextures> cir) {
        if ((Object) this != MinecraftClient.getInstance().player) return;
        if (Textures.skin == null && Textures.cape == null) return;
        SkinTextures o = cir.getReturnValue();
        boolean custom = Textures.skin != null;
        cir.setReturnValue(new SkinTextures(
                custom ? Textures.skin : o.texture(),
                o.textureUrl(),
                Textures.cape != null ? Textures.cape : o.capeTexture(),
                Textures.cape != null ? Textures.cape : o.elytraTexture(),
                custom ? (JetClient.CFG.slim ? SkinTextures.Model.SLIM : SkinTextures.Model.WIDE) : o.model(),
                o.secure()));
    }
}
