package pvpess;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public float fireHeight = 0f;      // -0.6 (low) to 0.4 (high)
    public boolean hideFire = false;
    public float shieldHeight = 0f;    // -0.6 to 0.3
    public float shieldSide = 0f;      // 0 to 0.5, outwards
    public float itemScale = 1f;       // totems and golden apples in hand
    public boolean smallTotem = false;
    public boolean smallApple = false;
    public boolean smallPop = false;
    public boolean noPumpkin = false;
    public boolean noExplosions = false;
    public boolean noBobber = false;
    public boolean armorHud = true;
    public boolean indicatorBrackets = true;
    public int bracketColor = 0;        // index into Colors
    public boolean bracketSeeThrough = false;
    public boolean colorOnTarget = false;
    public int targetColor = 1;
    public boolean solidCrosshair = false;
    public int crosshairColor = 0;
    public boolean elytraIcon = false;
    public int elytraColor = 0;
    public boolean elytraSeeThrough = false;
    public boolean shieldDelay = true;
    public boolean shieldDelayPing = true;
    public boolean shieldDisabled = true;
    public boolean hitboxes = false;
    public boolean mobHitboxes = false;
    public boolean crystalHitboxes = false;
    public boolean arrowHitboxes = false;
    public boolean fireballHitboxes = false;
    public int hitboxColor = 0;
    public float hitboxWidth = 2.5f;    // 1 to 8

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpessentials.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Config();
    }

    public static void save() {
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(INSTANCE));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
