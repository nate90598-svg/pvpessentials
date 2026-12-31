package pvpess.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvpess.Config;

@Mixin(InGameHud.class)
public class HudMixin {
    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void pvp$pumpkin(CallbackInfo ci, @Local(argsOnly = true) Identifier texture) {
        if (Config.INSTANCE.noPumpkin && texture.getPath().contains("pumpkinblur")) ci.cancel();
    }
}
