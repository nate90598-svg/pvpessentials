package pvpess;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class PvpEssentials implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> OneConfigHook.register());
        HudElementRegistry.addLast(Identifier.of("pvpessentials", "armor"), (ctx, counter) -> armor(ctx));
    }

    private void armor(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Config.INSTANCE.armorHud || client.player == null || client.options.hudHidden) return;
        int y = ctx.getScaledWindowHeight() / 2 - 40;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            ctx.drawItem(stack, 4, y);
            if (stack.isDamageable()) {
                int left = stack.getMaxDamage() - stack.getDamage();
                int pct = left * 100 / stack.getMaxDamage();
                int color = pct > 50 ? 0xFF55FF55 : pct > 20 ? 0xFFFFFF55 : 0xFFFF5555;
                ctx.drawTextWithShadow(client.textRenderer, String.valueOf(left), 24, y + 4, color);
            }
            y += 20;
        }
    }
}
