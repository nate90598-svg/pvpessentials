package pvpess;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private int index;
    private final int page; // 0 main, 1 crosshair, 2 hitboxes, 3 shields

    public ConfigScreen(Screen parent) {
        this(parent, 0, "PvP Essentials");
    }

    private ConfigScreen(Screen parent, int page, String name) {
        super(Text.literal(name));
        this.parent = parent;
        this.page = page;
    }

    @Override
    protected void init() {
        index = 0;
        Config c = Config.INSTANCE;
        if (page == 1) {
            toggle("Solid crosshair", () -> c.solidCrosshair, v -> c.solidCrosshair = v);
            color("Crosshair", () -> c.crosshairColor, v -> c.crosshairColor = v);
            toggle("Color on target", () -> c.colorOnTarget, v -> c.colorOnTarget = v);
            color("Target", () -> c.targetColor, v -> c.targetColor = v);
            toggle("Target brackets", () -> c.indicatorBrackets, v -> c.indicatorBrackets = v);
            color("Brackets", () -> c.bracketColor, v -> c.bracketColor = v);
            toggle("See-through brackets", () -> c.bracketSeeThrough, v -> c.bracketSeeThrough = v);
            toggle("Elytra icon", () -> c.elytraIcon, v -> c.elytraIcon = v);
            color("Elytra", () -> c.elytraColor, v -> c.elytraColor = v);
            toggle("See-through elytra", () -> c.elytraSeeThrough, v -> c.elytraSeeThrough = v);
            done(width / 2 - 75);
            return;
        }
        if (page == 3) {
            slider("Shield height", -0.6f, 0.3f, () -> c.shieldHeight, v -> c.shieldHeight = v);
            slider("Side shield", 0f, 0.5f, () -> c.shieldSide, v -> c.shieldSide = v);
            toggle("Delay status", () -> c.shieldDelay, v -> c.shieldDelay = v);
            toggle("Add ping to delay", () -> c.shieldDelayPing, v -> c.shieldDelayPing = v);
            toggle("Disabled status", () -> c.shieldDisabled, v -> c.shieldDisabled = v);
            done(width / 2 - 75);
            return;
        }
        if (page == 2) {
            toggle("Player hitboxes", () -> c.hitboxes, v -> c.hitboxes = v);
            toggle("Mob hitboxes", () -> c.mobHitboxes, v -> c.mobHitboxes = v);
            toggle("Crystal hitboxes", () -> c.crystalHitboxes, v -> c.crystalHitboxes = v);
            toggle("Arrow hitboxes", () -> c.arrowHitboxes, v -> c.arrowHitboxes = v);
            toggle("Fireball hitboxes", () -> c.fireballHitboxes, v -> c.fireballHitboxes = v);
            color("Hitbox", () -> c.hitboxColor, v -> c.hitboxColor = v);
            slider("Thickness", 1f, 8f, () -> c.hitboxWidth, v -> c.hitboxWidth = v);
            done(width / 2 - 75);
            return;
        }
        slider("Fire height", -0.6f, 0.4f, () -> c.fireHeight, v -> c.fireHeight = v);
        toggle("Hide fire", () -> c.hideFire, v -> c.hideFire = v);
        slider("Small item size", 0.3f, 1f, () -> c.itemScale, v -> c.itemScale = v);
        toggle("Small totem", () -> c.smallTotem, v -> c.smallTotem = v);
        toggle("Small golden apple", () -> c.smallApple, v -> c.smallApple = v);
        toggle("Small totem pop", () -> c.smallPop, v -> c.smallPop = v);
        toggle("Hide pumpkin blur", () -> c.noPumpkin, v -> c.noPumpkin = v);
        toggle("Explosion animations off", () -> c.noExplosions, v -> c.noExplosions = v);
        toggle("Hide bobber on you", () -> c.noBobber, v -> c.noBobber = v);
        toggle("Armor HUD", () -> c.armorHud, v -> c.armorHud = v);
        page("Shields...", 3, "Shields");
        page("Crosshair...", 1, "Crosshair");
        page("Hitboxes...", 2, "Hitboxes");
        done(width / 2 - 75);
    }

    private void done(int x) {
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, height - 28, 150, 20).build());
    }

    private void page(String label, int number, String name) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label),
                b -> client.setScreen(new ConfigScreen(this, number, name)))
                .dimensions(nextX(), nextY(), 150, 20).build());
        index++;
    }

    private void color(String name, Supplier<Integer> get, Consumer<Integer> set) {
        addDrawableChild(ButtonWidget.builder(Colors.label(name, get.get()), b -> {
            set.accept((get.get() + 1) % Colors.NAMES.length);
            b.setMessage(Colors.label(name, get.get()));
        }).dimensions(nextX(), nextY(), 150, 20).build());
        index++;
    }

    private int nextX() { return width / 2 - 155 + (index % 2) * 160; }
    private int nextY() { return 24 + (index / 2) * 22; }

    private void toggle(String name, Supplier<Boolean> get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name, get.get()), b -> {
            set.accept(!get.get());
            b.setMessage(label(name, get.get()));
        }).dimensions(nextX(), nextY(), 150, 20).build());
        index++;
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    private void slider(String name, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        double start = (get.get() - min) / (max - min);
        addDrawableChild(new SliderWidget(nextX(), nextY(), 150, 20, Text.empty(), start) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(max > 1f
                        ? name + ": " + String.format("%.1f", min + value * (max - min))
                        : name + ": " + Math.round(value * 100) + "%"));
            }

            @Override
            protected void applyValue() {
                set.accept((float) (min + value * (max - min)));
            }
        });
        index++;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
