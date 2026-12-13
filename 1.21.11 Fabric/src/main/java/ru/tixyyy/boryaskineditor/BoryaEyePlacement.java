package ru.tixyyy.boryaskineditor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.class_2487;

public record BoryaEyePlacement(int height, int percent, int spacing, int color, int endColor) {
    public static final BoryaEyePlacement DEFAULT = new BoryaEyePlacement(0, 100, 0, -1, -1);
    private static final Path FILE = Path.of("config", "borya-skin-editor", "eye-placement.properties");
    private static final Properties settings = load();

    public BoryaEyePlacement(int height, int percent, int spacing, int color) {
        this(height, percent, spacing, color == 0xFFFFFF ? -1 : color, -1);
    }

    public BoryaEyePlacement {
        height = Math.clamp(height, -8, 8);
        percent = Math.clamp(percent, 50, 150);
        spacing = Math.clamp(spacing, -8, 8);
        if (color != -1) color &= 0xFFFFFF;
        if (endColor != -1) endColor &= 0xFFFFFF;
    }

    private static Properties load() {
        var result = new Properties();
        if (Files.isRegularFile(FILE)) {
            try (var in = Files.newInputStream(FILE)) {
                result.load(in);
            } catch (IOException | IllegalArgumentException failure) {
                net.donila.friend.McFriend.LOGGER.warn("Could not load Borya eye placement", failure);
            }
        }
        return result;
    }

    public static BoryaEyePlacement get(String skin) {
        String value = settings.getProperty(skin);
        if (value == null) return preset(skin);
        String[] values = value.split(",");
        if (values.length < 2) return DEFAULT;
        try {
            int height = Integer.parseInt(values[0]);
            int percent = Integer.parseInt(values[1]);
            int spacing = values.length >= 3 ? Integer.parseInt(values[2]) : 0;
            int color = values.length >= 4 ? Integer.parseInt(values[3], 16) : -1;
            if (values.length < 5) return new BoryaEyePlacement(height, percent, spacing, color);
            return new BoryaEyePlacement(height, percent, spacing, color, Integer.parseInt(values[4], 16));
        } catch (NumberFormatException failure) {
            return DEFAULT;
        }
    }

    static boolean save(String skin, BoryaEyePlacement placement) {
        var updated = new Properties();
        updated.putAll(settings);
        if (placement.equals(preset(skin))) updated.remove(skin);
        else updated.setProperty(skin, placement.height + "," + placement.percent + "," + placement.spacing + "," + Integer.toString(placement.color, 16) + "," + Integer.toString(placement.endColor, 16));
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) {
                updated.store(out, "Borya animated eyes per skin");
            }
            settings.clear();
            settings.putAll(updated);
            return true;
        } catch (IOException failure) {
            net.donila.friend.McFriend.LOGGER.warn("Could not save Borya eye placement", failure);
            return false;
        }
    }

    public static BoryaEyePlacement forWorld(class_2487 appearance) {
        if (appearance != null && appearance.method_10577("managed").orElse(false)
            && (appearance.method_10545("eyeHeight") || appearance.method_10545("eyeScale")
                || appearance.method_10545("eyeSpacing") || appearance.method_10545("eyeColor")
                || appearance.method_10545("eyeEndColor"))) {
            boolean gradient = appearance.method_10545("eyeEndColor");
            int start = appearance.method_10545("eyeColor") ? appearance.method_10550("eyeColor").orElse(0) : -1;
            if (!gradient && start == 0xFFFFFF) start = -1;
            return new BoryaEyePlacement(appearance.method_10545("eyeHeight") ? appearance.method_10550("eyeHeight").orElse(0) : 0,
                appearance.method_10545("eyeScale") ? appearance.method_10550("eyeScale").orElse(0) : 100,
                appearance.method_10545("eyeSpacing") ? appearance.method_10550("eyeSpacing").orElse(0) : 0,
                start, gradient ? appearance.method_10550("eyeEndColor").orElse(0) : -1);
        }
        return get(BoryaSkinEditor.getActiveSkin());
    }

    static BoryaEyePlacement preset(String skin) {
        return switch (skin) {
            case "Зимний Боря.png" -> new BoryaEyePlacement(0, 100, 0, 0xE9FCFF, 0x71CFFF);
            case "Белый Боря.png" -> new BoryaEyePlacement(0, 93, 1, 0xAEEAFF, -1);
            case "Рыжий кот.png" -> new BoryaEyePlacement(0, 94, 0, 0x9DE27F, -1);
            default -> DEFAULT;
        };
    }

    public boolean customColor() { return color != -1 || endColor != -1; }

    public int displayedColor(long millis, boolean motion) {
        int start = color == -1 ? 0xFFD638 : color;
        if (!motion || endColor == -1) return start;
        double t = (1 - Math.cos((millis % 2600) * (2 * Math.PI / 2600))) / 2;
        int rgb = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = (start >> shift) & 255, to = (endColor >> shift) & 255;
            rgb |= (int) Math.round(from + (to - from) * t) << shift;
        }
        return rgb;
    }

    public float scale() { return percent / 100F; }
    public float up() { return height / 32F; }
    public float spacingCanvas() { return spacing * (900.0F / 128.0F); }
}
