/*
 * Decompiled with CFR 0.152.
 */
package ru.tixyyy.boryaskineditor;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Properties;

public class CosmeticManager {
    private static final Path FOLDER = Path.of("config", "borya-skin-editor");
    private static final Path SETTINGS = FOLDER.resolve("cosmetics.properties");
    private static String selectedModel = "";
    private static BodyPart anchorPart = BodyPart.HEAD;
    private static boolean enabled = true;
    private static float scale = 1.0f;
    private static float x = 0.0f;
    private static float y = 0.0f;
    private static float z = 0.0f;
    private static float rotX = 0.0f;
    private static float rotY = 0.0f;
    private static float rotZ = 0.0f;
    private static int color = 0xFFFFFF;

    public static String getSelectedModel() {
        return selectedModel;
    }

    public static void setSelectedModel(String modelFile) {
        String next = modelFile == null ? "" : modelFile;
        if (!next.equals(selectedModel) && CosmeticModelManager.BUILTINS.containsKey(next)) {
            anchorPart = BodyPart.HEAD;
            x = y = z = rotX = rotY = rotZ = 0;
            scale = 1;
            color = 0xffffff;
            enabled = true;
        }
        selectedModel = next;
        CosmeticManager.save();
    }

    public static BodyPart getAnchorPart() {
        return anchorPart;
    }

    public static void setAnchorPart(BodyPart part) {
        anchorPart = part;
        CosmeticManager.save();
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggleEnabled() {
        enabled = !enabled;
        CosmeticManager.save();
    }

    public static float getScale() {
        return scale;
    }

    public static void setScale(float v) {
        scale = Math.max(0.1f, Math.min(4.0f, v));
        CosmeticManager.save();
    }

    public static void changeScale(float amount) {
        CosmeticManager.setScale(scale + amount);
    }

    public static float getX() {
        return x;
    }

    public static float getY() {
        return y;
    }

    public static float getZ() {
        return z;
    }

    public static void changeX(float amount) {
        x += amount;
        CosmeticManager.save();
    }

    public static void changeY(float amount) {
        y += amount;
        CosmeticManager.save();
    }

    public static void changeZ(float amount) {
        z += amount;
        CosmeticManager.save();
    }

    public static float getRotX() {
        return rotX;
    }

    public static float getRotY() {
        return rotY;
    }

    public static float getRotZ() {
        return rotZ;
    }

    public static void changeRotX(float deg) {
        rotX = (rotX + deg) % 360.0f;
        CosmeticManager.save();
    }

    public static void changeRotY(float deg) {
        rotY = (rotY + deg) % 360.0f;
        CosmeticManager.save();
    }

    public static void changeRotZ(float deg) {
        rotZ = (rotZ + deg) % 360.0f;
        CosmeticManager.save();
    }

    public static void resetTransform() {
        x = 0.0f;
        y = 0.0f;
        z = 0.0f;
        rotX = 0.0f;
        rotY = 0.0f;
        rotZ = 0.0f;
        scale = 1.0f;
        CosmeticManager.save();
    }

    public static int getColor() {
        return color;
    }

    public static void nextColor() {
        int[] colors = new int[]{0xFFFFFF, 0xFF6B6B, 5361510, 3382000, 16565273, 13393384, 2275535, 4804695};
        int index = 0;
        for (int i = 0; i < colors.length; ++i) {
            if (colors[i] != color) continue;
            index = i;
            break;
        }
        color = colors[(index + 1) % colors.length];
        CosmeticManager.save();
    }

    public static void saveOutfit(int slot) {
        Properties p = CosmeticManager.loadProperties();
        String prefix = "outfit." + slot + ".";
        p.setProperty(prefix + "model", selectedModel);
        p.setProperty(prefix + "anchor", anchorPart.name());
        p.setProperty(prefix + "enabled", Boolean.toString(enabled));
        p.setProperty(prefix + "scale", Float.toString(scale));
        p.setProperty(prefix + "x", Float.toString(x));
        p.setProperty(prefix + "y", Float.toString(y));
        p.setProperty(prefix + "z", Float.toString(z));
        p.setProperty(prefix + "rotX", Float.toString(rotX));
        p.setProperty(prefix + "rotY", Float.toString(rotY));
        p.setProperty(prefix + "rotZ", Float.toString(rotZ));
        p.setProperty(prefix + "color", Integer.toString(color));
        CosmeticManager.storeProperties(p);
    }

    public static void loadOutfit(int slot) {
        Properties p = CosmeticManager.loadProperties();
        String prefix = "outfit." + slot + ".";
        selectedModel = p.getProperty(prefix + "model", "");
        try {
            anchorPart = BodyPart.valueOf(p.getProperty(prefix + "anchor", "HEAD"));
        }
        catch (IllegalArgumentException ignored) {
            anchorPart = BodyPart.HEAD;
        }
        enabled = Boolean.parseBoolean(p.getProperty(prefix + "enabled", "true"));
        scale = CosmeticManager.parseFloat(p, prefix + "scale", 1.0f);
        x = CosmeticManager.parseFloat(p, prefix + "x", 0.0f);
        y = CosmeticManager.parseFloat(p, prefix + "y", 0.0f);
        z = CosmeticManager.parseFloat(p, prefix + "z", 0.0f);
        rotX = CosmeticManager.parseFloat(p, prefix + "rotX", 0.0f);
        rotY = CosmeticManager.parseFloat(p, prefix + "rotY", 0.0f);
        rotZ = CosmeticManager.parseFloat(p, prefix + "rotZ", 0.0f);
        color = CosmeticManager.parseInt(p, prefix + "color", 0xFFFFFF);
        CosmeticManager.save();
    }

    public static void load() {
        Properties p = CosmeticManager.loadProperties();
        selectedModel = p.getProperty("model", "");
        try {
            anchorPart = BodyPart.valueOf(p.getProperty("anchor", "HEAD"));
        }
        catch (IllegalArgumentException ignored) {
            anchorPart = BodyPart.HEAD;
        }
        enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
        scale = CosmeticManager.parseFloat(p, "scale", 1.0f);
        x = CosmeticManager.parseFloat(p, "x", 0.0f);
        y = CosmeticManager.parseFloat(p, "y", 0.0f);
        z = CosmeticManager.parseFloat(p, "z", 0.0f);
        rotX = CosmeticManager.parseFloat(p, "rotX", 0.0f);
        rotY = CosmeticManager.parseFloat(p, "rotY", 0.0f);
        rotZ = CosmeticManager.parseFloat(p, "rotZ", 0.0f);
        color = CosmeticManager.parseInt(p, "color", 0xFFFFFF);
    }

    public static void save() {
        Properties p = CosmeticManager.loadProperties();
        p.setProperty("model", selectedModel);
        p.setProperty("anchor", anchorPart.name());
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("scale", Float.toString(scale));
        p.setProperty("x", Float.toString(x));
        p.setProperty("y", Float.toString(y));
        p.setProperty("z", Float.toString(z));
        p.setProperty("rotX", Float.toString(rotX));
        p.setProperty("rotY", Float.toString(rotY));
        p.setProperty("rotZ", Float.toString(rotZ));
        p.setProperty("color", Integer.toString(color));
        CosmeticManager.storeProperties(p);
    }

    private static Properties loadProperties() {
        Properties p = new Properties();
        try {
            if (Files.exists(SETTINGS, new LinkOption[0])) {
                p.load(Files.newInputStream(SETTINGS, new OpenOption[0]));
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return p;
    }

    private static void storeProperties(Properties p) {
        try {
            Files.createDirectories(FOLDER, new FileAttribute[0]);
            try (OutputStream output = Files.newOutputStream(SETTINGS, new OpenOption[0]);){
                p.store(output, "Borya Cosmetics");
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static float parseFloat(Properties p, String key, float fallback) {
        try {
            return Float.parseFloat(p.getProperty(key, Float.toString(fallback)));
        }
        catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int parseInt(Properties p, String key, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(key, Integer.toString(fallback)));
        }
        catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static enum BodyPart {
        HEAD("\u0413\u043e\u043b\u043e\u0432\u0430"),
        BODY("\u0422\u0435\u043b\u043e"),
        RIGHT_ARM("\u041f\u0440\u0430\u0432. \u0440\u0443\u043a\u0430"),
        LEFT_ARM("\u041b\u0435\u0432. \u0440\u0443\u043a\u0430"),
        RIGHT_LEG("\u041f\u0440\u0430\u0432. \u043d\u043e\u0433\u0430"),
        LEFT_LEG("\u041b\u0435\u0432. \u043d\u043e\u0433\u0430");

        public final String title;

        private BodyPart(String title) {
            this.title = title;
        }
    }
}

