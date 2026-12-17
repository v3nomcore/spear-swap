package spearswap.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spearswap.SpearSwap;

@Mixin(MultiPlayerGameMode.class)
public class StabMixin {
    // Runs right after the spear jab has been sent to the server.
    @Inject(method = "piercingAttack", at = @At("TAIL"))
    private void spearswap$afterStab(CallbackInfo ci) {
        SpearSwap.afterStab();
    }
}
