package geckocolor.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public final class ColorUtils {
    private ColorUtils() {}

    /**
     * Parses a list of hex strings into TextColor objects.
     * Logs warnings and falls back to white for invalid entries.
     */
    public static List<TextColor> parseColors(List<String> colors, String effectName, Logger log) {
        List<TextColor> cs = new ArrayList<>();
        if (colors == null || colors.isEmpty()) {
            log.warning("No colors in rainbow effect '" + effectName + "', using white");
            cs.add(TextColor.color(0xFFFFFF));
            return cs;
        }
        for (String h : colors) {
            TextColor tc = TextColor.fromHexString(h);
            if (tc == null) {
                log.warning("Invalid hex color '" + h + "' in effect '" + effectName + "', using white");
                tc = TextColor.color(0xFFFFFF);
            }
            cs.add(tc);
        }
        return cs;
    }

    /**
     * Parses a single hex string into TextColor.
     * Logs warning and returns white if invalid.
     */
    public static TextColor parseColor(String hex, String effectName, Logger log) {
        if (hex == null) {
            log.warning("Missing color in gradient effect '" + effectName + "', using white");
            return TextColor.color(0xFFFFFF);
        }
        TextColor tc = TextColor.fromHexString(hex);
        if (tc == null) {
            log.warning("Invalid hex color '" + hex + "' in effect '" + effectName + "', using white");
            return TextColor.color(0xFFFFFF);
        }
        return tc;
    }

    /**
     * Creates a rainbow component.
     */
    public static Component rainbow(String text, List<TextColor> colors, boolean bold) {
        Component c = Component.empty();
        for (int i = 0; i < text.length(); i++) {
            TextColor col = colors.get(i % colors.size());
            TextComponent.Builder tb = Component.text().content(String.valueOf(text.charAt(i))).color(col);
            if (bold) tb.decorate(TextDecoration.BOLD);
            c = c.append(tb.build());
        }
        return c;
    }

    /**
     * Linear interpolation between two colors.
     */
    public static TextColor lerp(TextColor a, TextColor b, float ratio) {
        int red = Math.round(a.red() * (1 - ratio) + b.red() * ratio);
        int green = Math.round(a.green() * (1 - ratio) + b.green() * ratio);
        int blue = Math.round(a.blue() * (1 - ratio) + b.blue() * ratio);
        return TextColor.color(red, green, blue);
    }

    /**
     * Creates a gradient component.
     */
    public static Component gradient(String text, TextColor from, TextColor to, boolean bold) {
        Component c = Component.empty();
        int len = text.length();
        if (len == 0) return c;
        for (int i = 0; i < len; i++) {
            float point = len > 1 ? (float) i / (len - 1) : 0;
            TextColor col = lerp(from, to, point);
            TextComponent.Builder tb = Component.text().content(String.valueOf(text.charAt(i))).color(col);
            if (bold) tb.decorate(TextDecoration.BOLD);
            c = c.append(tb.build());
        }
        return c;
    }
}