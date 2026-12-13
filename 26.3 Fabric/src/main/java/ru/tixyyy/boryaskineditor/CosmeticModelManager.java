/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Util
 */
package ru.tixyyy.boryaskineditor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.util.Util;
import ru.tixyyy.boryaskineditor.CosmeticModelLoader;

public final class CosmeticModelManager {
    public static final Path FOLDER = Path.of("config", "borya-skin-editor", "models");

    static final java.util.Map<String,String> BUILTINS = java.util.Map.of(
        "builtin/forester.json","Шляпа лесника",
        "builtin/bow.json","Бант");

    static String label(String model) {
        return BUILTINS.getOrDefault(model,model);
    }

    private CosmeticModelManager() {
    }

    public static void openFolder() {
        try {
            Files.createDirectories(FOLDER, new FileAttribute[0]);
            java.awt.Desktop.getDesktop().open(FOLDER.toFile());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addModel() {
        try {
            Files.createDirectories(FOLDER, new FileAttribute[0]);
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("\u0414\u043e\u0431\u0430\u0432\u0438\u0442\u044c \u043c\u043e\u0434\u0435\u043b\u044c \u0430\u043a\u0441\u0435\u0441\u0441\u0443\u0430\u0440\u0430");
            chooser.setFileFilter(new FileNameExtensionFilter("3D-\u043c\u043e\u0434\u0435\u043b\u0438 (*.glb, *.bbmodel, *.json)", "glb", "bbmodel", "json"));
            if (chooser.showOpenDialog(null) != 0) {
                return;
            }
            Path selected = chooser.getSelectedFile().toPath();
            String name = selected.getFileName().toString();
            if (!CosmeticModelManager.isSupported(name)) {
                return;
            }
            Files.copy(selected, FOLDER.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            CosmeticModelLoader.clearCache();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<String> getModels() {
        ArrayList<String> models = new ArrayList<>(List.of("builtin/forester.json", "builtin/bow.json"));
        try {
            Files.createDirectories(FOLDER, new FileAttribute[0]);
            try (Stream<Path> files = Files.list(FOLDER);){
                files.filter(x$0 -> Files.isRegularFile(x$0, new LinkOption[0])).filter(path -> CosmeticModelManager.isSupported(path.getFileName().toString())).map(path -> path.getFileName().toString()).sorted(String.CASE_INSENSITIVE_ORDER).forEach(models::add);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return models;
    }

    public static boolean isSupported(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".glb") || lower.endsWith(".bbmodel") || lower.endsWith(".json");
    }
}

