package pvpess;

import net.minecraft.text.Text;

public class Colors {
    public static final String[] NAMES = {"White", "Red", "Orange", "Yellow", "Green", "Aqua", "Blue",
            "Purple", "Pink", "Black"};
    private static final int[] RGB = {0xFFFFFF, 0xFF3333, 0xFF9900, 0xFFFF33, 0x33FF33, 0x33FFFF, 0x3366FF,
            0xAA33FF, 0xFF77CC, 0x000000};

    public static int argb(int index, boolean seeThrough) {
        return (seeThrough ? 0x80000000 : 0xFF000000) | RGB[Math.floorMod(index, RGB.length)];
    }

    public static Text label(String name, int index) {
        return Text.literal(name + " color: " + NAMES[Math.floorMod(index, NAMES.length)]);
    }
}
