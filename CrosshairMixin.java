package pvpess.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import pvpess.Colors;
import pvpess.Config;

@Mixin(InGameHud.class)
public class CrosshairMixin {
    // Elytra icon pixels as x,y pairs. Shape from Crosshair Addons by Walksy (MIT).
    @Unique
    private static final int[] ELYTRA = {1,4, 1,5, 1,6, 1,7, 2,3, 2,8, 2,9, 3,3, 3,10, 3,11, 4,2, 4,11,
            5,2, 5,10, 6,2, 6,3, 6,4, 6,5, 6,6, 6,7, 6,8, 6,9, 7,2, 7,3, 8,2, 8,3, 8,4, 8,5, 8,6, 8,7,
            8,8, 8,9, 9,2, 9,10, 10,2, 10,11, 11,3, 11,10, 11,11, 12,3, 12,8, 12,9, 13,4, 13,5, 13,6, 13,7};

    // Target bracket pixels on a 15x15 grid, as in Crosshair Indicator (CC0).
    @Unique
    private static final int[] BRACKETS = {4,4, 5,4, 9,4, 10,4, 4,5, 10,5, 4,9, 10,9, 4,10, 5,10, 9,10, 10,10};

    @WrapOperation(method = "renderCrosshair", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"))
    private void pvp$crosshair(DrawContext ctx, RenderPipeline pipeline, Identifier sprite, int x, int y,
            int w, int h, Operation<Void> original) {
        if (!sprite.getPath().equals("hud/crosshair")) {
            original.call(ctx, pipeline, sprite, x, y, w, h);
            return;
        }
        Config c = Config.INSTANCE;
        MinecraftClient client = MinecraftClient.getInstance();
        boolean target = client.targetedEntity instanceof PlayerEntity;

        if (target && c.colorOnTarget) {
            ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h, Colors.argb(c.targetColor, false));
        } else if (c.solidCrosshair) {
            ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h, Colors.argb(c.crosshairColor, false));
        } else {
            original.call(ctx, pipeline, sprite, x, y, w, h);
        }

        if (target && c.indicatorBrackets) {
            pvp$pixels(ctx, BRACKETS, x, y, Colors.argb(c.bracketColor, c.bracketSeeThrough));
        }
        if (c.elytraIcon && client.player != null
                && client.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            pvp$pixels(ctx, ELYTRA, x, y + 11, Colors.argb(c.elytraColor, c.elytraSeeThrough));
        }
    }

    @Unique
    private static void pvp$pixels(DrawContext ctx, int[] pixels, int x, int y, int color) {
        for (int i = 0; i < pixels.length; i += 2) {
            int px = x + pixels[i];
            int py = y + pixels[i + 1];
            ctx.fill(px, py, px + 1, py + 1, color);
        }
    }
}
