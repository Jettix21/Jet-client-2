package jet.mixin;

import jet.JetClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Client-side time changer: only changes what you see. */
@Mixin(targets = "net.minecraft.client.ClientClockManager$ClientClockInstance")
public class TimeMixin {
    @Inject(method = "totalTicks", at = @At("RETURN"), cancellable = true)
    private void jet$time(CallbackInfoReturnable<Long> cir) {
        if (JetClient.CFG.time > 0 && (Object) this == JetClient.overworldClock) {
            cir.setReturnValue(JetClient.TIMES[JetClient.CFG.time]);
        }
    }
}
