package pvpess.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvpess.Config;
import pvpess.ShieldState;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void pvp$start(CallbackInfo ci, @Local(argsOnly = true) ItemStack item,
            @Local(argsOnly = true) Hand hand, @Local(argsOnly = true) MatrixStack matrices) {
        matrices.push();
        ShieldState.tint = 0;
        if (item.isOf(Items.SHIELD)) {
            ShieldState.tint = ShieldState.colorFor(item, hand);
            // Assumes a right-handed player: off hand is on the left.
            float side = hand == Hand.MAIN_HAND ? 1f : -1f;
            matrices.translate(side * Config.INSTANCE.shieldSide, Config.INSTANCE.shieldHeight, 0f);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void pvp$end(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices) {
        matrices.pop();
        ShieldState.tint = 0;
    }

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"))
    private void pvp$small(CallbackInfo ci, @Local(argsOnly = true) ItemStack item,
            @Local(argsOnly = true) MatrixStack matrices) {
        Config c = Config.INSTANCE;
        boolean totem = c.smallTotem && item.isOf(Items.TOTEM_OF_UNDYING);
        boolean apple = c.smallApple && (item.isOf(Items.GOLDEN_APPLE) || item.isOf(Items.ENCHANTED_GOLDEN_APPLE));
        if (totem || apple) matrices.scale(c.itemScale, c.itemScale, c.itemScale);
    }
}
