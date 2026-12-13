/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  com.mojang.blaze3d.platform.NativeImage
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.resources.Identifier
 *  net.minecraft.client.Minecraft
 *  net.minecraft.server.packs.resources.Resource
 */
package ru.tixyyy.boryaskineditor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;
import ru.tixyyy.boryaskineditor.BoryaPhraseManager;
import ru.tixyyy.boryaskineditor.CosmeticManager;

public final class BoryaSkinEditor
implements ClientModInitializer {
    public static final net.minecraft.resources.Identifier CUSTOM_TEXTURE = net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"borya_skin_editor", (String)"custom_borya");
    private static final net.minecraft.resources.Identifier FALLBACK_STEVE_TEXTURE = net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"minecraft", (String)"textures/entity/player/wide/steve.png");
    private static final List<net.minecraft.resources.Identifier> DEFAULT_BORYA_CANDIDATES = List.of(net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"mcfriend", (String)"textures/entity/borya2.png"), net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"mcfriend", (String)"textures/entity/borya.png"), net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"friend", (String)"textures/entity/borya.png"), net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"mcfriend", (String)"textures/entity/walker/borya.png"), net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"friend", (String)"textures/entity/walker/borya.png"));
    public static final String DEFAULT_SKIN_ID = "__default_borya__";
    public static final String DEFAULT_SKIN_NAME = "\u041f\u0435\u0440\u0432\u043e\u043d\u0430\u0447\u0430\u043b\u044c\u043d\u044b\u0439 \u0441\u043a\u0438\u043d \u0411\u043e\u0440\u0438";
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("borya-skin-editor");
    private static final Path SKINS_DIR = CONFIG_DIR.resolve("skins");
    private static final Path OLD_SKIN = CONFIG_DIR.resolve("custom.png");
    private static final Path ACTIVE_FILE = CONFIG_DIR.resolve("active.txt");
    private static final Path DISABLED_EYES_FILE = CONFIG_DIR.resolve("disabled_eyes.txt");
    private static final Set<String> disabledEyeSkins = new HashSet<String>();
    private static final Map<String, PreviewEntry> previewCache = new HashMap<String, PreviewEntry>();
    private static PreviewEntry defaultPreview = null;
    private static int previewCounter = 0;
    private static boolean customLoaded = false;
    private static String activeSkin = "";

    public void onInitializeClient() {
        StudioPreview.register();
        try {
            Files.createDirectories(SKINS_DIR, new FileAttribute[0]);
            BoryaSkinEditor.readActiveSkin();
            installPresets();
            updateWhitePreset();
            BoryaSkinEditor.readDisabledEyeSkins();
            BoryaSkinEditor.migrateOldSkin();
            CosmeticManager.load();
        }
        catch (IOException e) {
            System.err.println("[Borya Skin Editor] Init error: " + e.getMessage());
        }
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> BoryaSkinEditor.loadActiveSkin());
        BoryaPhraseManager.init();
    }

    private static void installPresets() throws IOException {
        Path installed = CONFIG_DIR.resolve("skin-presets-v2");
        if (Files.exists(installed)) return;
        String[] files = {"winter", "white", "ginger"};
        String[] names = {"Зимний Боря.png", "Белый Боря.png", "Рыжий кот.png"};
        for (int i = 0; i < files.length; i++) {
            Path destination = SKINS_DIR.resolve(names[i]);
            boolean replaceWinter = i == 0 && matchesPreset(destination,
                "cdf4b819b07f954cbb81c50b18552ec9c11e0dad8ab25922cd2528d0c97aec23");
            if (!Files.exists(destination) || replaceWinter) copyPreset(files[i], destination, replaceWinter);
        }
        Files.createFile(installed);
    }

    private static void updateWhitePreset() throws IOException {
        Path installed = CONFIG_DIR.resolve("white-preset-v3");
        if (Files.exists(installed)) return;
        Path destination = SKINS_DIR.resolve("Белый Боря.png");
        if (matchesPreset(destination, "e417920ea8c651b358ec30dab78b3a2adad8e9dd30ca71bc5230b6cb250cb8c9")) {
            copyPreset("white", destination, true);
        }
        Files.createFile(installed);
    }

    private static void copyPreset(String name, Path destination, boolean replace) throws IOException {
        try (var in = BoryaSkinEditor.class.getResourceAsStream(
            "/assets/mcfriend/textures/entity/presets/" + name + ".png")) {
            if (in == null) throw new IOException("Missing skin preset " + name);
            if (!replace) {
                Files.copy(in, destination);
                return;
            }
            Path pending = Files.createTempFile(SKINS_DIR, "preset-", ".tmp");
            try {
                Files.copy(in, pending, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                Files.move(pending, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(pending);
            }
        }
    }

    private static boolean matchesPreset(Path file, String expectedDigest) throws IOException {
        if (!Files.isRegularFile(file) || Files.size(file) > 65536) return false;
        try {
            var sha256 = java.security.MessageDigest.getInstance("SHA-256");
            return java.util.HexFormat.of().formatHex(sha256.digest(Files.readAllBytes(file)))
                .equals(expectedDigest);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void migrateOldSkin() throws IOException {
        if (Files.isRegularFile(OLD_SKIN, new LinkOption[0])) {
            Path destination = SKINS_DIR.resolve("Old Borya Skin.png");
            if (!Files.exists(destination, new LinkOption[0])) {
                Files.copy(OLD_SKIN, destination, new CopyOption[0]);
            }
            if (activeSkin.isEmpty()) {
                activeSkin = destination.getFileName().toString();
                BoryaSkinEditor.saveActiveSkin();
            }
        }
    }

    private static void readActiveSkin() {
        try {
            if (Files.isRegularFile(ACTIVE_FILE, new LinkOption[0])) {
                activeSkin = Files.readString(ACTIVE_FILE).trim();
            }
        }
        catch (IOException e) {
            System.err.println("[Borya Skin Editor] Read active error: " + e.getMessage());
        }
    }

    private static void saveActiveSkin() {
        try {
            Files.createDirectories(CONFIG_DIR, new FileAttribute[0]);
            Files.writeString(ACTIVE_FILE, (CharSequence)activeSkin, new OpenOption[0]);
        }
        catch (IOException e) {
            System.err.println("[Borya Skin Editor] Save active error: " + e.getMessage());
        }
    }

    private static void readDisabledEyeSkins() {
        disabledEyeSkins.clear();
        if (!Files.isRegularFile(DISABLED_EYES_FILE, new LinkOption[0])) {
            return;
        }
        try {
            for (String line : Files.readAllLines(DISABLED_EYES_FILE)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                disabledEyeSkins.add(trimmed);
            }
        }
        catch (IOException e) {
            System.err.println("[Borya Skin Editor] Read disabled eyes error: " + e.getMessage());
        }
    }

    private static void saveDisabledEyeSkins() {
        try {
            Files.createDirectories(CONFIG_DIR, new FileAttribute[0]);
            Files.write(DISABLED_EYES_FILE, disabledEyeSkins.stream().sorted().toList(), new OpenOption[0]);
        }
        catch (IOException e) {
            System.err.println("[Borya Skin Editor] Save disabled eyes error: " + e.getMessage());
        }
    }

    public static boolean isDefaultSkin(String skinId) {
        return DEFAULT_SKIN_ID.equals(skinId);
    }

    public static String getDisplayName(String skinId) {
        if (BoryaSkinEditor.isDefaultSkin(skinId)) {
            return DEFAULT_SKIN_NAME;
        }
        return skinId == null ? "" : skinId;
    }

    public static Path getSkinsDir() {
        try {
            Files.createDirectories(SKINS_DIR, new FileAttribute[0]);
        }
        catch (IOException iOException) {
            // empty catch block
        }
        return SKINS_DIR;
    }

    public static boolean isEyeAnimationDisabled(String skinId) {
        if (skinId == null || skinId.isEmpty()) {
            return false;
        }
        return disabledEyeSkins.contains(skinId);
    }

    public static void setEyeAnimationDisabled(String skinId, boolean disabled) {
        if (skinId == null || skinId.isEmpty()) {
            return;
        }
        if (disabled) {
            disabledEyeSkins.add(skinId);
        } else {
            disabledEyeSkins.remove(skinId);
        }
        BoryaSkinEditor.saveDisabledEyeSkins();
    }

    public static boolean shouldAnimateEyes() {
        if (!customLoaded || activeSkin.isEmpty() || BoryaSkinEditor.isDefaultSkin(activeSkin)) {
            return true;
        }
        return !disabledEyeSkins.contains(activeSkin);
    }

    public static List<String> getCustomSkins() {
        try (Stream<Path> stream = Files.list(SKINS_DIR)) {
            return stream.filter(Files::isRegularFile).map(path -> path.getFileName().toString())
                .filter(name -> name.toLowerCase(Locale.ROOT).endsWith(".png")).sorted().toList();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static List<String> getAllSkinsWithDefault() {
        ArrayList<String> result = new ArrayList<String>();
        result.add(DEFAULT_SKIN_ID);
        result.addAll(BoryaSkinEditor.getCustomSkins());
        return result;
    }

    public static String getActiveSkin() {
        if (!customLoaded || activeSkin.isEmpty()) {
            return DEFAULT_SKIN_ID;
        }
        return activeSkin;
    }

    public static boolean hasCustomSkin() {
        return customLoaded && !activeSkin.isEmpty() && !BoryaSkinEditor.isDefaultSkin(activeSkin);
    }

    public static PreviewEntry getPreviewEntry(String skinId) {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || skinId == null || skinId.isEmpty()) {
            return new PreviewEntry(FALLBACK_STEVE_TEXTURE, 64, 64);
        }
        if (BoryaSkinEditor.isDefaultSkin(skinId)) {
            if (defaultPreview == null) {
                defaultPreview = new PreviewEntry(FALLBACK_STEVE_TEXTURE, 64, 64);
                for (net.minecraft.resources.Identifier candidate : DEFAULT_BORYA_CANDIDATES) {
                    if (!client.getResourceManager().getResource(candidate).isPresent()) continue;
                    defaultPreview = new PreviewEntry(candidate, 64, 64);
                    break;
                }
            }
            return defaultPreview;
        }
        PreviewEntry cached = previewCache.get(skinId);
        if (cached != null) {
            return cached;
        }
        Path skinPath = BoryaSkinEditor.resolveSkinPath(skinId);
        if (skinPath == null) {
            return new PreviewEntry(FALLBACK_STEVE_TEXTURE, 64, 64);
        }
        try {
            com.mojang.blaze3d.platform.NativeImage image = BoryaSkinEditor.readSkinImage(skinPath);
            if (image == null) {
                return new PreviewEntry(FALLBACK_STEVE_TEXTURE, 64, 64);
            }
            net.minecraft.resources.Identifier previewId = net.minecraft.resources.Identifier.fromNamespaceAndPath((String)"borya_skin_editor", (String)("preview_" + previewCounter++));
            client.getTextureManager().register(previewId, new net.minecraft.client.renderer.texture.DynamicTexture(previewId::toString, image));
            PreviewEntry entry = new PreviewEntry(previewId, image.getWidth(), image.getHeight());
            previewCache.put(skinId, entry);
            return entry;
        }
        catch (IOException e) {
            return new PreviewEntry(FALLBACK_STEVE_TEXTURE, 64, 64);
        }
    }

    public static void clearPreviews() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        for (PreviewEntry entry : previewCache.values()) {
            if (client == null) continue;
            client.getTextureManager().release(entry.texture());
        }
        previewCache.clear();
    }

    private static Path resolveSkinPath(String skinId) {
        Path skinPath;
        Path baseDir = SKINS_DIR.normalize();
        if (!baseDir.equals((skinPath = baseDir.resolve(skinId).normalize()).getParent()) || !Files.isRegularFile(skinPath, new LinkOption[0])) {
            return null;
        }
        return skinPath;
    }

    private static com.mojang.blaze3d.platform.NativeImage readSkinImage(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path, new OpenOption[0]);){
            com.mojang.blaze3d.platform.NativeImage image = com.mojang.blaze3d.platform.NativeImage.read((InputStream)in);
            if (!BoryaSkinEditor.validSkinSize(image)) {
                image.close();
                com.mojang.blaze3d.platform.NativeImage badSize = null;
                return badSize;
            }
            com.mojang.blaze3d.platform.NativeImage normalized = image.getHeight() == 32 ? BoryaSkinEditor.upgradeLegacySkin(image) : image;
            return normalized;
        }
    }

    private static com.mojang.blaze3d.platform.NativeImage upgradeLegacySkin(com.mojang.blaze3d.platform.NativeImage legacy) {
        com.mojang.blaze3d.platform.NativeImage out = new com.mojang.blaze3d.platform.NativeImage(64, 64, true);
        out.copyFrom(legacy);
        legacy.close();
        out.fillRect(0, 32, 64, 32, 0);
        out.copyRect(4, 16, 16, 32, 4, 4, true, false);
        out.copyRect(8, 16, 16, 32, 4, 4, true, false);
        out.copyRect(0, 20, 24, 32, 4, 12, true, false);
        out.copyRect(4, 20, 16, 32, 4, 12, true, false);
        out.copyRect(8, 20, 8, 32, 4, 12, true, false);
        out.copyRect(12, 20, 16, 32, 4, 12, true, false);
        out.copyRect(44, 16, -8, 32, 4, 4, true, false);
        out.copyRect(48, 16, -8, 32, 4, 4, true, false);
        out.copyRect(40, 20, 0, 32, 4, 12, true, false);
        out.copyRect(44, 20, -8, 32, 4, 12, true, false);
        out.copyRect(48, 20, -16, 32, 4, 12, true, false);
        out.copyRect(52, 20, -8, 32, 4, 12, true, false);
        return out;
    }

    private static void runOnClientThread(net.minecraft.client.Minecraft client, Runnable task) {
        if (client.isSameThread()) {
            task.run();
        } else {
            client.execute(task);
        }
    }

    public static void evictPreview(String skinId) {
        net.minecraft.client.Minecraft client;
        PreviewEntry removed = previewCache.remove(skinId);
        if (removed != null && (client = net.minecraft.client.Minecraft.getInstance()) != null) {
            BoryaSkinEditor.runOnClientThread(client, () -> client.getTextureManager().release(removed.texture()));
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static boolean importSkin(Path source) {
        if (source == null) return false;
        if (!Files.isRegularFile(source, new LinkOption[0])) {
            return false;
        }
        try {
            Files.createDirectories(SKINS_DIR, new FileAttribute[0]);
            try (InputStream in = Files.newInputStream(source, new OpenOption[0]);
                 com.mojang.blaze3d.platform.NativeImage image = com.mojang.blaze3d.platform.NativeImage.read((InputStream)in);){
                if (!BoryaSkinEditor.validSkinSize(image)) {
                    boolean bl = false;
                    return bl;
                }
            }
            Object rawName = source.getFileName().toString().trim();
            if (((String)rawName).isEmpty()) {
                return false;
            }
            if (!((String)rawName).toLowerCase(Locale.ROOT).endsWith(".png")) {
                rawName = (String)rawName + ".png";
            }
            Path destination = BoryaSkinEditor.resolveUniqueSkinPath((String)rawName);
            Files.copy(source, destination, new CopyOption[0]);
            String createdName = destination.getFileName().toString();
            BoryaSkinEditor.evictPreview(createdName);
            return BoryaSkinEditor.selectSkin(createdName);
        }
        catch (Exception e) {
            System.err.println("[Borya Skin Editor] Import error: " + e.getMessage());
            return false;
        }
    }

    private static Path resolveUniqueSkinPath(String fileName) {
        Path baseDir = SKINS_DIR.normalize();
        Path candidate = baseDir.resolve(fileName).normalize();
        if (!candidate.getParent().equals(baseDir)) {
            fileName = Path.of(fileName, new String[0]).getFileName().toString();
            candidate = baseDir.resolve(fileName).normalize();
        }
        if (!Files.exists(candidate, new LinkOption[0])) {
            return candidate;
        }
        String lower = fileName.toLowerCase(Locale.ROOT);
        String stem = lower.endsWith(".png") ? fileName.substring(0, fileName.length() - 4) : fileName;
        int index = 2;
        Path next;
        while (Files.exists(next = baseDir.resolve(stem + " (" + index + ").png").normalize(), new LinkOption[0])) {
            ++index;
        }
        return next;
    }

    public static boolean selectSkin(String skinId) {
        if (skinId == null || skinId.isBlank()) {
            return false;
        }
        if (BoryaSkinEditor.isDefaultSkin(skinId)) {
            BoryaSkinEditor.resetSkin();
            return true;
        }
        Path skinPath = BoryaSkinEditor.resolveSkinPath(skinId);
        if (skinPath == null) {
            return false;
        }
        try {
            com.mojang.blaze3d.platform.NativeImage image = BoryaSkinEditor.readSkinImage(skinPath);
            if (image == null) {
                return false;
            }
            net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
            if (client == null) {
                image.close();
                return false;
            }
            BoryaSkinEditor.runOnClientThread(client, () -> {
                client.getTextureManager().release(CUSTOM_TEXTURE);
                client.getTextureManager().register(CUSTOM_TEXTURE, new net.minecraft.client.renderer.texture.DynamicTexture(CUSTOM_TEXTURE::toString, image));
                customLoaded = true;
            });
            activeSkin = skinPath.getFileName().toString();
            BoryaSkinEditor.saveActiveSkin();
            return true;
        }
        catch (IOException e) {
            System.err.println("[Borya Skin Editor] Select error: " + e.getMessage());
            return false;
        }
    }

    public static void loadActiveSkin() {
        if (activeSkin.isEmpty() || BoryaSkinEditor.isDefaultSkin(activeSkin)) {
            BoryaSkinEditor.resetSkin();
            return;
        }
        if (!BoryaSkinEditor.selectSkin(activeSkin)) {
            BoryaSkinEditor.resetSkin();
        }
    }

    public static boolean deleteSkin(String skinId) {
        if (skinId == null || skinId.isBlank() || BoryaSkinEditor.isDefaultSkin(skinId)) {
            return false;
        }
        Path baseDir = SKINS_DIR.normalize();
        Path target = baseDir.resolve(skinId).normalize();
        if (!target.getParent().equals(baseDir)) {
            return false;
        }
        try {
            String fileName = target.getFileName().toString();
            boolean deleted = Files.deleteIfExists(target);
            BoryaSkinEditor.evictPreview(fileName);
            if (disabledEyeSkins.remove(fileName)) {
                BoryaSkinEditor.saveDisabledEyeSkins();
            }
            if (activeSkin.equals(fileName)) {
                BoryaSkinEditor.resetSkin();
            }
            return deleted;
        }
        catch (IOException e) {
            System.err.println("[Borya Skin Editor] Delete error: " + e.getMessage());
            return false;
        }
    }

    public static void resetSkin() {
        activeSkin = DEFAULT_SKIN_ID;
        BoryaSkinEditor.saveActiveSkin();
        customLoaded = false;
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client != null) {
            BoryaSkinEditor.runOnClientThread(client, () -> client.getTextureManager().release(CUSTOM_TEXTURE));
        }
    }

    private static boolean validSkinSize(com.mojang.blaze3d.platform.NativeImage image) {
        return image != null && image.getWidth() == 64 && (image.getHeight() == 64 || image.getHeight() == 32);
    }

    public static int[] getEditablePixels(String skinId) {
        try (com.mojang.blaze3d.platform.NativeImage image = editableImage(skinId)) {
            if (image == null || image.getWidth() != 64 || image.getHeight() != 64) return null;
            int[] pixels = new int[4096];
            for (int y = 0; y < 64; y++) {
                for (int x = 0; x < 64; x++) pixels[y * 64 + x] = image.getPixel(x, y);
            }
            return pixels;
        } catch (IOException e) {
            return null;
        }
    }

    private static com.mojang.blaze3d.platform.NativeImage editableImage(String skinId) throws IOException {
        if (!isDefaultSkin(skinId)) {
            Path path = resolveSkinPath(skinId);
            return path == null ? null : readSkinImage(path);
        }
        var resources = net.minecraft.client.Minecraft.getInstance().getResourceManager();
        for (net.minecraft.resources.Identifier candidate : DEFAULT_BORYA_CANDIDATES) {
            var resource = resources.getResource(candidate);
            if (resource.isEmpty()) continue;
            try (InputStream in = resource.get().open()) {
                return com.mojang.blaze3d.platform.NativeImage.read(in);
            }
        }
        return null;
    }

    private static int swapRb(int c) {
        return c & 0xFF00FF00 | c >> 16 & 0xFF | (c & 0xFF) << 16;
    }

    public static String savePixels(String requestedName, int[] argb) {
        if (argb == null || argb.length != 4096) {
            return null;
        }
        try {
            String clean;
            String string = clean = requestedName == null ? "" : requestedName.replaceAll("[^\\p{L}\\p{N} _\\-]", "").trim();
            if (clean.isEmpty()) {
                clean = "\u041c\u043e\u0439 \u0441\u043a\u0438\u043d";
            }
            Files.createDirectories(SKINS_DIR, new FileAttribute[0]);
            Path destination = BoryaSkinEditor.resolveUniqueSkinPath(clean + ".png");
            try (com.mojang.blaze3d.platform.NativeImage image = new com.mojang.blaze3d.platform.NativeImage(64, 64, true);){
                for (int y = 0; y < 64; ++y) {
                    for (int x = 0; x < 64; ++x) {
                        image.setPixel(x, y, argb[y * 64 + x]);
                    }
                }
                image.writeToFile(destination);
            }
            String created = destination.getFileName().toString();
            BoryaSkinEditor.evictPreview(created);
            return BoryaSkinEditor.selectSkin(created) ? created : null;
        }
        catch (Exception e) {
            System.err.println("[Borya Skin Editor] Save pixels error: " + e.getMessage());
            return null;
        }
    }

    public record PreviewEntry(net.minecraft.resources.Identifier texture, int width, int height) {
    }
}

