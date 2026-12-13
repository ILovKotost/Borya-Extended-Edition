/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javazoom.jl.decoder.Bitstream
 *  javazoom.jl.decoder.Decoder
 *  javazoom.jl.decoder.Header
 *  javazoom.jl.decoder.SampleBuffer
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_4228
 *  net.minecraft.class_4231
 */
package ru.tixyyy.boryaskineditor;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.sound.sampled.AudioFormat;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_4228;
import net.minecraft.class_4231;

public final class BoryaSoundManager {
    private static final String NS = "mcfriend";
    private static final long MAX_BYTES = 0x1400000L;
    private static final String[] EXTENSIONS;
    public static final List<Slot> SLOTS;
    private static final Map<String, Slot> BY_FILE;
    private static final Map<String, class_4231> CACHE;

    private BoryaSoundManager() {
    }

    public static Path getSoundsDir() {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve("borya-skin-editor").resolve("sounds");
        try {
            Files.createDirectories(dir, new FileAttribute[0]);
        }
        catch (Exception exception) {
            // empty catch block
        }
        return dir;
    }

    public static Path findFile(Slot slot) {
        for (String ext : EXTENSIONS) {
            Path p = BoryaSoundManager.getSoundsDir().resolve(slot.key() + "." + ext);
            if (!Files.isRegularFile(p, new LinkOption[0])) continue;
            return p;
        }
        return null;
    }

    public static boolean hasCustom(Slot slot) {
        return BoryaSoundManager.findFile(slot) != null;
    }

    public static class_4231 getCustomSound(class_2960 id) {
        Slot slot;
        if (id == null || !NS.equals(id.method_12836())) {
            return null;
        }
        String path = id.method_12832();
        if (path.startsWith("sounds/")) {
            path = path.substring("sounds/".length());
        }
        if (path.endsWith(".ogg")) {
            path = path.substring(0, path.length() - 4);
        }
        if ((slot = BY_FILE.get(path)) == null) {
            return null;
        }
        class_4231 cached = CACHE.get(slot.key());
        if (cached != null) {
            return cached;
        }
        Path file = BoryaSoundManager.findFile(slot);
        if (file == null) {
            return null;
        }
        try {
            class_4231 sound = BoryaSoundManager.decode(file);
            CACHE.put(slot.key(), sound);
            return sound;
        }
        catch (Exception e) {
            System.err.println("[Borya Skin Editor] Sound load error: " + e.getMessage());
            return null;
        }
    }

    public static String importSound(Slot slot, Path source) {
        if (slot == null || source == null || !Files.isRegularFile(source, new LinkOption[0])) {
            return "\u0424\u0430\u0439\u043b \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d";
        }
        String name = source.getFileName().toString().toLowerCase(Locale.ROOT);
        String ext = name.endsWith(".ogg") ? "ogg" : name.endsWith(".wav") ? "wav" : name.endsWith(".mp3") ? "mp3" : null;
        if (ext == null) {
            return "\u041d\u0443\u0436\u0435\u043d \u0444\u0430\u0439\u043b .ogg, .wav \u0438\u043b\u0438 .mp3";
        }
        try {
            if (Files.size(source) > 0x1400000L) {
                return "\u0424\u0430\u0439\u043b \u0431\u043e\u043b\u044c\u0448\u0435 20 \u041c\u0411";
            }
            BoryaSoundManager.decode(source);
            Path dir = BoryaSoundManager.getSoundsDir();
            BoryaSoundManager.deleteAllVariants(dir, slot);
            Files.copy(source, dir.resolve(slot.key() + "." + ext), StandardCopyOption.REPLACE_EXISTING);
            CACHE.remove(slot.key());
            return null;
        }
        catch (Exception e) {
            return "\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u0440\u043e\u0447\u0438\u0442\u0430\u0442\u044c \u0430\u0443\u0434\u0438\u043e (\u043d\u0443\u0436\u0435\u043d \u043c\u043e\u043d\u043e/\u0441\u0442\u0435\u0440\u0435\u043e ogg, wav \u0438\u043b\u0438 mp3)";
        }
    }

    public static void reset(Slot slot) {
        try {
            BoryaSoundManager.deleteAllVariants(BoryaSoundManager.getSoundsDir(), slot);
        }
        catch (Exception e) {
            System.err.println("[Borya Skin Editor] Sound reset error: " + e.getMessage());
        }
        CACHE.remove(slot.key());
    }

    private static void deleteAllVariants(Path dir, Slot slot) throws Exception {
        for (String ext : EXTENSIONS) {
            Files.deleteIfExists(dir.resolve(slot.key() + "." + ext));
        }
    }

    public static void preview(Slot slot) {
        class_310 client = class_310.method_1551();
        if (client == null) {
            return;
        }
        client.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)class_3414.method_47908((class_2960)class_2960.method_60655((String)NS, (String)slot.event())), (float)1.0f, (float)1.0f));
    }

    private static ByteBuffer readAllOgg(class_4228 ogg) throws Exception {
        for (Method m : class_4228.class.getMethods()) {
            if (m.getParameterCount() != 0 || m.getReturnType() != ByteBuffer.class) continue;
            return (ByteBuffer)m.invoke((Object)ogg, new Object[0]);
        }
        throw new IllegalStateException("OggAudioStream: \u043c\u0435\u0442\u043e\u0434 \u0447\u0442\u0435\u043d\u0438\u044f \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static class_4231 decodeMp3(InputStream in) throws Exception {
        Bitstream bitstream = new Bitstream((InputStream)new BufferedInputStream(in));
        Decoder decoder = new Decoder();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int sampleRate = 0;
        int channels = 0;
        try {
            Header header;
            while ((header = bitstream.readFrame()) != null) {
                SampleBuffer samples = (SampleBuffer)decoder.decodeFrame(header, bitstream);
                if (sampleRate == 0) {
                    sampleRate = samples.getSampleFrequency();
                    channels = samples.getChannelCount();
                }
                short[] buf = samples.getBuffer();
                int len = samples.getBufferLength();
                for (int i = 0; i < len; ++i) {
                    out.write(buf[i] & 0xFF);
                    out.write(buf[i] >> 8 & 0xFF);
                }
                bitstream.closeFrame();
            }
        }
        finally {
            bitstream.close();
        }
        if (out.size() == 0 || channels < 1 || channels > 2) {
            throw new IllegalArgumentException("Bad mp3");
        }
        byte[] data = out.toByteArray();
        ByteBuffer buffer = ByteBuffer.allocateDirect(data.length).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(data);
        buffer.flip();
        AudioFormat format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, sampleRate, 16, channels, channels * 2, sampleRate, false);
        return new class_4231(buffer, format);
    }

    /*
     * Exception decompiling
     */
    private static class_4231 decode(Path file) throws Exception {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [0[TRYBLOCK]], but top level block is 5[TRYBLOCK]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    static {
        int i;
        EXTENSIONS = new String[]{"ogg", "wav", "mp3"};
        BY_FILE = new HashMap<String, Slot>();
        CACHE = new ConcurrentHashMap<String, class_4231>();
        ArrayList<Slot> l = new ArrayList<Slot>();
        for (i = 1; i <= 6; ++i) {
            l.add(new Slot("calm" + i, "\u0421\u043f\u043e\u043a\u043e\u0439\u043d\u044b\u0439 \u0433\u043e\u043b\u043e\u0441 " + i, "calm" + i, List.of("calm" + i)));
        }
        for (i = 1; i <= 5; ++i) {
            l.add(new Slot("mad" + i, "\u0417\u043b\u043e\u0439 \u0433\u043e\u043b\u043e\u0441 " + i, "mad" + i, List.of("mad" + i)));
        }
        l.add(new Slot("purr", "\u041c\u0443\u0440\u0447\u0430\u043d\u0438\u0435", "skills.purr", List.of("skills/purr1", "skills/purr2")));
        l.add(new Slot("riser", "\u0417\u0432\u0443\u043a \u0441\u043f\u0430\u0432\u043d\u0435\u0440\u0430 (riser)", "skills.riser", List.of("skills/riser_spawner")));
        SLOTS = List.copyOf(l);
        for (Slot s : SLOTS) {
            for (String f : s.files()) {
                BY_FILE.put(f, s);
            }
        }
    }

    public record Slot(String key, String title, String event, List<String> files) {
    }
}

