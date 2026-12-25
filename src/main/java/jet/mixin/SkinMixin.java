package jet.mixin;

import jet.JetClient;
import jet.Textures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class SkinMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void jet$skin(CallbackInfoReturnable<PlayerSkin> cir) {
        if ((Object) this != Minecraft.getInstance().player) return;
        if (Textures.skin == null && Textures.cape == null) return;
        PlayerSkin o = cir.getReturnValue();
        boolean custom = Textures.skin != null;
        ClientAsset.Texture body = custom ? new ClientAsset.ResourceTexture(Textures.skin, Textures.skin) : o.body();
        ClientAsset.Texture cape = Textures.cape != null ? new ClientAsset.ResourceTexture(Textures.cape, Textures.cape) : null;
        cir.setReturnValue(new PlayerSkin(
                body,
                cape != null ? cape : o.cape(),
                cape != null ? cape : o.elytra(),
                custom ? (JetClient.CFG.slim ? PlayerModelType.SLIM : PlayerModelType.WIDE) : o.model(),
                o.secure()));
    }
}
