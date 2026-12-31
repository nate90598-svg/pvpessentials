package pvpess.mixin;

import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.ShieldEntityModel;
import net.minecraft.client.render.item.model.special.ShieldModelRenderer;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.ComponentMap;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.Unit;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvpess.ShieldState;

// Draws a see-through color over the finished shield, so its texture and banner pattern still show.
@Mixin(ShieldModelRenderer.class)
public class ShieldMixin {
    @Shadow @Final private ShieldEntityModel model;
    @Shadow @Final private SpriteHolder spriteHolder;

    @Inject(method = "render(Lnet/minecraft/component/ComponentMap;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;IIZI)V",
            at = @At("TAIL"))
    private void pvp$tint(ComponentMap components, ItemDisplayContext context, MatrixStack matrices,
            OrderedRenderCommandQueue queue, int light, int overlay, boolean glint, int outline, CallbackInfo ci) {
        if (ShieldState.tint == 0) return;
        Sprite sprite = spriteHolder.getSprite(ModelBaker.SHIELD_BASE_NO_PATTERN);
        matrices.push();
        matrices.scale(1f, -1f, -1f);
        queue.submitModel(model, Unit.INSTANCE, matrices, RenderLayers.entityTranslucent(sprite.getAtlasId()),
                light, overlay, ShieldState.tint, sprite, 0, null);
        matrices.pop();
    }
}
