package pvpess.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pvpess.Config;

@Mixin(ParticleManager.class)
public class ParticleMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void pvp$explosion(ParticleEffect effect, double x, double y, double z,
            double dx, double dy, double dz, CallbackInfoReturnable<Particle> cir) {
        if (Config.INSTANCE.noExplosions && (effect.getType() == ParticleTypes.EXPLOSION
                || effect.getType() == ParticleTypes.EXPLOSION_EMITTER)) {
            cir.setReturnValue(null);
        }
    }
}
