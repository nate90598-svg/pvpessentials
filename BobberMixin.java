package pvpess.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pvpess.Config;

@Mixin(EntityRenderer.class)
public class BobberMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void pvp$bobber(Entity entity, Frustum frustum, double x, double y, double z,
            CallbackInfoReturnable<Boolean> cir) {
        if (Config.INSTANCE.noBobber && entity instanceof FishingBobberEntity bobber
                && bobber.getHookedEntity() == MinecraftClient.getInstance().player) {
            cir.setReturnValue(false);
        }
    }
}
