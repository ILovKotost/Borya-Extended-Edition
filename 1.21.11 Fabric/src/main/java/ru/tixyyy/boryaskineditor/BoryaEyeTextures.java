package ru.tixyyy.boryaskineditor;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/** Small client-side cache of recoloured iris atlases. */
@Environment(EnvType.CLIENT)
public final class BoryaEyeTextures {
    private static final class_2960 ORIGINAL = class_2960.method_60655("mcfriend", "textures/entity/peeper_eyes.png");
    private static final Map<Integer, class_2960> CACHE = new ConcurrentHashMap<>();

    private BoryaEyeTextures() {}

    public static class_2960 get(int rgb) {
        int color = rgb & 0xFFFFFF;
        if (color == 0xFFFFFF) return ORIGINAL;
        return CACHE.computeIfAbsent(color, BoryaEyeTextures::create);
    }

    private static class_2960 create(int color) {
        try {
            var client = class_310.method_1551();
            if (client == null) return ORIGINAL;
            BufferedImage image;
            try (InputStream in = BoryaEyeTextures.class.getResourceAsStream("/assets/mcfriend/textures/entity/peeper_eyes.png")) {
                if (in == null) return ORIGINAL;
                image = ImageIO.read(in);
            }
            if (image == null || image.getWidth() < 256 || image.getHeight() < 120) return ORIGINAL;

            int tr = (color >> 16) & 255;
            int tg = (color >> 8) & 255;
            int tb = color & 255;
            // A separate 40x40 iris swatch lives in the unused transparent atlas area.
            // The original 176,0 region is the pupil and deliberately remains untouched.
            for (int y = 80; y < 120; y++) {
                for (int x = 216; x < 256; x++) {
                    double dx = (x - 235.5) / 20.0;
                    double dy = (y - 99.5) / 20.0;
                    double radius = Math.min(1.0, Math.sqrt(dx * dx + dy * dy));
                    double shade = 1.0 - 0.22 * radius + 0.04 * (1.0 - dy);
                    int rr = (int)Math.clamp(Math.round(tr * shade), 0, 255);
                    int gg = (int)Math.clamp(Math.round(tg * shade), 0, 255);
                    int bb = (int)Math.clamp(Math.round(tb * shade), 0, 255);
                    image.setRGB(x, y, 0xFF000000 | (rr << 16) | (gg << 8) | bb);
                }
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", bytes);
            class_1011 nativeImage = class_1011.method_4309(new ByteArrayInputStream(bytes.toByteArray()));
            class_2960 id = class_2960.method_60655("mcfriend", "textures/entity/peeper_eyes_" + Integer.toHexString(color) + ".png");
            client.method_1531().method_4616(id, new class_1043(id::toString, nativeImage));
            return id;
        } catch (Exception failure) {
            net.donila.friend.McFriend.LOGGER.warn("Could not create Borya eye colour texture", failure);
            return ORIGINAL;
        }
    }
}
