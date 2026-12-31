package pvpess;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public class ShieldState {
    // ARGB tint for the shield being drawn in first person, 0 for none.
    public static int tint = 0;

    public static int colorFor(ItemStack shield, Hand hand) {
        Config c = Config.INSTANCE;
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return 0;

        if (c.shieldDisabled && player.getItemCooldownManager().isCoolingDown(shield)) {
            return 0xA0C02020; // red
        }
        if (c.shieldDelay && player.isUsingItem() && player.getActiveHand() == hand) {
            int ms = 250;
            if (c.shieldDelayPing && client.getNetworkHandler() != null) {
                PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(player.getUuid());
                if (entry != null) ms += Math.max(0, entry.getLatency());
            }
            if (player.getItemUseTime() * 50 < ms) return 0xA0B89000; // dark yellow
        }
        return 0;
    }
}
