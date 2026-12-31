package pvpess.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvpess.Config;

@Mixin(InGameOverlayRenderer.class)
public class OverlayMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void pvp$fireStart(CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) MatrixStack matrices) {
        if (Config.INSTANCE.hideFire) {
            ci.cancel();
            return;
        }
        matrices.push();
        matrices.translate(0f, Config.INSTANCE.fireHeight, 0f);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void pvp$fireEnd(CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) MatrixStack matrices) {
        matrices.pop();
    }

    @Inject(method = "renderFloatingItem", at = @At("HEAD"))
    private void pvp$popStart(CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) MatrixStack matrices) {
        matrices.push();
        if (Config.INSTANCE.smallPop) matrices.scale(0.4f, 0.4f, 1f);
    }

    @Inject(method = "renderFloatingItem", at = @At("RETURN"))
    private void pvp$popEnd(CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) MatrixStack matrices) {
        matrices.pop();
    }
}
