package pvpess;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Supplier;

// Adds a PvP Essentials page to OneConfig. Uses reflection, so the mod still builds and runs without OneConfig.
public class OneConfigHook {
    private static final String API = "org.polyfrost.oneconfig.api.config.v1.";

    private final Object tree;
    private String group = "General";

    private OneConfigHook() throws Exception {
        tree = call("Tree", null, "tree", "pvpessentials");
    }

    public static void register() {
        try {
            Class.forName(API + "Tree");
        } catch (ClassNotFoundException e) {
            return; // OneConfig is not installed
        }
        try {
            new OneConfigHook().build();
        } catch (Throwable t) {
            System.err.println("[PvP Essentials] Could not add the OneConfig page");
            t.printStackTrace();
        }
    }

    private void build() throws Exception {
        Config c = Config.INSTANCE;
        call("Tree", tree, "setTitle", "PvP Essentials");
        meta(tree, "category", Class.forName(API + "Config$Category").getField("VISUALS").get(null));
        meta(tree, "custom_save", (Runnable) Config::save);

        group = "View";
        slider("fireHeight", "Fire height", -0.6f, 0.4f, () -> c.fireHeight, v -> c.fireHeight = v);
        toggle("hideFire", "Hide fire", () -> c.hideFire, v -> c.hideFire = v);
        slider("itemScale", "Small item size", 0.3f, 1f, () -> c.itemScale, v -> c.itemScale = v);
        toggle("smallTotem", "Small totem", () -> c.smallTotem, v -> c.smallTotem = v);
        toggle("smallApple", "Small golden apple", () -> c.smallApple, v -> c.smallApple = v);
        toggle("smallPop", "Small totem pop", () -> c.smallPop, v -> c.smallPop = v);
        toggle("noPumpkin", "Hide pumpkin blur", () -> c.noPumpkin, v -> c.noPumpkin = v);
        toggle("noExplosions", "Explosion animations off", () -> c.noExplosions, v -> c.noExplosions = v);
        toggle("noBobber", "Hide bobber on you", () -> c.noBobber, v -> c.noBobber = v);
        toggle("armorHud", "Armor HUD", () -> c.armorHud, v -> c.armorHud = v);

        group = "Shields";
        slider("shieldHeight", "Shield height", -0.6f, 0.3f, () -> c.shieldHeight, v -> c.shieldHeight = v);
        slider("shieldSide", "Side shield", 0f, 0.5f, () -> c.shieldSide, v -> c.shieldSide = v);
        toggle("shieldDelay", "Delay status", () -> c.shieldDelay, v -> c.shieldDelay = v);
        toggle("shieldDelayPing", "Add ping to delay", () -> c.shieldDelayPing, v -> c.shieldDelayPing = v);
        toggle("shieldDisabled", "Disabled status", () -> c.shieldDisabled, v -> c.shieldDisabled = v);

        group = "Crosshair";
        toggle("solidCrosshair", "Solid crosshair", () -> c.solidCrosshair, v -> c.solidCrosshair = v);
        color("crosshairColor", "Crosshair color", () -> c.crosshairColor, v -> c.crosshairColor = v);
        toggle("colorOnTarget", "Color on target", () -> c.colorOnTarget, v -> c.colorOnTarget = v);
        color("targetColor", "Target color", () -> c.targetColor, v -> c.targetColor = v);
        toggle("indicatorBrackets", "Target brackets", () -> c.indicatorBrackets, v -> c.indicatorBrackets = v);
        color("bracketColor", "Bracket color", () -> c.bracketColor, v -> c.bracketColor = v);
        toggle("bracketSeeThrough", "See-through brackets", () -> c.bracketSeeThrough, v -> c.bracketSeeThrough = v);
        toggle("elytraIcon", "Elytra icon", () -> c.elytraIcon, v -> c.elytraIcon = v);
        color("elytraColor", "Elytra color", () -> c.elytraColor, v -> c.elytraColor = v);
        toggle("elytraSeeThrough", "See-through elytra", () -> c.elytraSeeThrough, v -> c.elytraSeeThrough = v);

        group = "Hitboxes";
        toggle("hitboxes", "Player hitboxes", () -> c.hitboxes, v -> c.hitboxes = v);
        toggle("mobHitboxes", "Mob hitboxes", () -> c.mobHitboxes, v -> c.mobHitboxes = v);
        toggle("crystalHitboxes", "Crystal hitboxes", () -> c.crystalHitboxes, v -> c.crystalHitboxes = v);
        toggle("arrowHitboxes", "Arrow hitboxes", () -> c.arrowHitboxes, v -> c.arrowHitboxes = v);
        toggle("fireballHitboxes", "Fireball hitboxes", () -> c.fireballHitboxes, v -> c.fireballHitboxes = v);
        color("hitboxColor", "Hitbox color", () -> c.hitboxColor, v -> c.hitboxColor = v);
        slider("hitboxWidth", "Hitbox thickness", 1f, 8f, () -> c.hitboxWidth, v -> c.hitboxWidth = v);

        Class<?> treeClass = Class.forName(API + "Tree");
        Object manager = call("ConfigManager", null, "active");
        manager.getClass().getMethod("register", treeClass).invoke(manager, tree);
    }

    private <T> Object property(String id, String title, Class<T> type, Supplier<T> get, Consumer<T> set)
            throws Exception {
        Consumer<T> saving = v -> {
            set.accept(v);
            Config.save();
        };
        return call("Properties", null, "functional", get, saving, id, title, "", type);
    }

    private void toggle(String id, String title, Supplier<Boolean> get, Consumer<Boolean> set) throws Exception {
        add(property(id, title, boolean.class, get, set), "Switch");
    }

    private void slider(String id, String title, float min, float max, Supplier<Float> get, Consumer<Float> set)
            throws Exception {
        Object p = property(id, title, float.class, get, set);
        meta(p, "min", min);
        meta(p, "max", max);
        add(p, "Slider");
    }

    private void color(String id, String title, Supplier<Integer> get, Consumer<Integer> set) throws Exception {
        Object p = property(id, title, int.class, get, set);
        meta(p, "options", Arrays.asList(Colors.NAMES));
        add(p, "Dropdown");
    }

    private void add(Object property, String kind) throws Exception {
        meta(property, "visualizer", Class.forName(API + "Visualizer$" + kind + "Visualizer"));
        meta(property, "category", "General");
        meta(property, "subcategory", group);
        Class<?> node = Class.forName(API + "Node");
        tree.getClass().getMethod("put", node).invoke(tree, property);
    }

    private static void meta(Object node, String key, Object value) throws Exception {
        Class.forName(API + "Node").getMethod("addMetadata", String.class, Object.class).invoke(node, key, value);
    }

    // Calls a public method by name and argument count, on a static class, a Kotlin object or an instance.
    private static Object call(String className, Object target, String name, Object... args) throws Exception {
        Class<?> type = Class.forName(API + className);
        for (Method m : type.getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
            if (target == null && !java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                return m.invoke(type.getField("INSTANCE").get(null), args);
            }
            return m.invoke(target, args);
        }
        throw new NoSuchMethodException(className + "." + name);
    }
}
