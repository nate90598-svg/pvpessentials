package pvpess.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvpess.Colors;
import pvpess.Config;

@Mixin(DebugRenderer.class)
public class HitboxMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void pvp$hitboxes(Frustum frustum, double camX, double camY, double camZ, float tickProgress,
            CallbackInfo ci) {
        Config c = Config.INSTANCE;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;
        for (Entity entity : client.world.getEntities()) {
            boolean wanted = entity instanceof PlayerEntity ? c.hitboxes
                    : entity instanceof MobEntity ? c.mobHitboxes
                    : entity instanceof EndCrystalEntity ? c.crystalHitboxes
                    : entity instanceof PersistentProjectileEntity ? c.arrowHitboxes
                    : entity instanceof ExplosiveProjectileEntity && c.fireballHitboxes;
            if (!wanted || entity.isInvisible()) continue;
            if (entity == client.player && client.options.getPerspective().isFirstPerson()) continue;
            Vec3d offset = entity.getLerpedPos(tickProgress)
                    .subtract(entity.getX(), entity.getY(), entity.getZ());
            GizmoDrawing.box(entity.getBoundingBox().offset(offset),
                    DrawStyle.stroked(Colors.argb(c.hitboxColor, false), c.hitboxWidth));
        }
    }
}
