package ru.tixyyy.boryaskineditor;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/** Small client-side cache of recoloured iris atlases. */
@Environment(EnvType.CLIENT)
public final class BoryaEyeTextures {
    private static final net.minecraft.resources.Identifier ORIGINAL = net.minecraft.resources.Identifier.fromNamespaceAndPath("mcfriend", "textures/entity/peeper_eyes.png");
    private static final Map<Integer, net.minecraft.resources.Identifier> CACHE = new ConcurrentHashMap<>();

    private BoryaEyeTextures() {}

    public static net.minecraft.resources.Identifier get(int rgb) {
        int color = rgb & 0xFFFFFF;
        if (color == 0xFFFFFF) return ORIGINAL;
        return CACHE.computeIfAbsent(color, BoryaEyeTextures::create);
    }

    private static net.minecraft.resources.Identifier create(int color) {
        try {
            var client = net.minecraft.client.Minecraft.getInstance();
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
            com.mojang.blaze3d.platform.NativeImage nativeImage = com.mojang.blaze3d.platform.NativeImage.read(new ByteArrayInputStream(bytes.toByteArray()));
            net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.fromNamespaceAndPath("mcfriend", "textures/entity/peeper_eyes_" + Integer.toHexString(color) + ".png");
            client.getTextureManager().register(id, new net.minecraft.client.renderer.texture.DynamicTexture(id::toString, nativeImage));
            return id;
        } catch (Exception failure) {
            net.donila.friend.McFriend.LOGGER.warn("Could not create Borya eye colour texture", failure);
            return ORIGINAL;
        }
    }
}
