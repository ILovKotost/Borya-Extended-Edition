/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.donila.friend.entity.BoryaEntity
 *  net.donila.friend.talk.Lines
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.fabricmc.loader.api.ModContainer
 *  net.minecraft.client.server.IntegratedServer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.client.Minecraft
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 */
package ru.tixyyy.boryaskineditor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class BoryaPhraseManager {
    public static final String[] VOICES = new String[]{"\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e", "\u0440\u0430\u0434\u043e\u0441\u0442\u044c", "\u0432\u043e\u0440\u0447\u0438\u0442", "\u0432\u043e\u043f\u0440\u043e\u0441", "\u0437\u043b\u043e\u0439", "\u0438\u0441\u043f\u0443\u0433"};
    private static final String LINES_DIR = "assets/mcfriend/lines";
    private static final Pattern NUMBERED = Pattern.compile("^\\s*(\\d+)\\.\\s*(.*)$");
    private static final Pattern TAGS = Pattern.compile("\\[[^\\]]*\\]");
    private static final Pattern VOICE_LINE = Pattern.compile("^\u0433\u043e\u043b\u043e\u0441\\s+(.+)$");
    private static final int MAX_LEN = 220;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Random RANDOM = new Random();
    private static final Object LOCK = new Object();
    private static Data data = new Data();
    private static boolean loaded = false;
    private static List<Pattern> banPatterns = List.of();
    private static List<Situation> situationCache = null;
    private static final Map<String, List<String>> ORIGINALS = new HashMap<String, List<String>>();
    private static final List<Pending> PENDING = new ArrayList<Pending>();
    private static boolean reloadNeeded = false;

    private BoryaPhraseManager() {
    }

    public static void init() {
        BoryaPhraseManager.ensureLoaded();
        try {
            ClientSendMessageEvents.CHAT.register(BoryaPhraseManager::onChat);
            ClientTickEvents.END_CLIENT_TICK.register(client -> BoryaPhraseManager.tickPending());
        }
        catch (Throwable t) {
            System.err.println("[Borya Skin Editor] \u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0438\u0442\u044c \u0442\u0440\u0438\u0433\u0433\u0435\u0440\u044b \u0447\u0430\u0442\u0430: " + String.valueOf(t));
        }
    }

    public static Path getFile() {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve("borya-skin-editor");
        try {
            Files.createDirectories(dir, new FileAttribute[0]);
        }
        catch (Exception exception) {
            // empty catch block
        }
        return dir.resolve("phrases.json");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void ensureLoaded() {
        Object object = LOCK;
        synchronized (object) {
            if (loaded) {
                return;
            }
            loaded = true;
            Path file = BoryaPhraseManager.getFile();
            if (Files.isRegularFile(file, new LinkOption[0])) {
                try {
                    String json = Files.readString(file, StandardCharsets.UTF_8);
                    Data d = (Data)GSON.fromJson(json, Data.class);
                    if (d != null) {
                        data = d;
                    }
                }
                catch (Exception e) {
                    System.err.println("[Borya Skin Editor] phrases.json \u043d\u0435 \u043f\u0440\u043e\u0447\u0438\u0442\u0430\u043b\u0441\u044f: " + String.valueOf(e));
                }
            }
            BoryaPhraseManager.normalize();
            BoryaPhraseManager.rebuildBans();
        }
    }

    private static void normalize() {
        if (BoryaPhraseManager.data.triggers == null) {
            BoryaPhraseManager.data.triggers = new ArrayList<Trigger>();
        }
        if (BoryaPhraseManager.data.edits == null) {
            BoryaPhraseManager.data.edits = new LinkedHashMap<String, Map<String, String>>();
        }
        if (BoryaPhraseManager.data.removed == null) {
            BoryaPhraseManager.data.removed = new LinkedHashMap<String, List<String>>();
        }
        if (BoryaPhraseManager.data.added == null) {
            BoryaPhraseManager.data.added = new LinkedHashMap<String, List<String>>();
        }
        if (BoryaPhraseManager.data.banWords == null) {
            BoryaPhraseManager.data.banWords = new ArrayList<String>();
        }
        for (Trigger t : BoryaPhraseManager.data.triggers) {
            if (t.words == null) {
                t.words = new ArrayList<String>();
            }
            if (t.replies == null) {
                t.replies = new ArrayList<String>();
            }
            if (t.voice != null && !t.voice.isBlank()) continue;
            t.voice = "\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e";
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void save() {
        Object object = LOCK;
        synchronized (object) {
            try {
                Files.writeString(BoryaPhraseManager.getFile(), (CharSequence)GSON.toJson((Object)data), StandardCharsets.UTF_8, new OpenOption[0]);
            }
            catch (Exception e) {
                System.err.println("[Borya Skin Editor] phrases.json \u043d\u0435 \u0441\u043e\u0445\u0440\u0430\u043d\u0438\u043b\u0441\u044f: " + String.valueOf(e));
            }
        }
    }

    private static void rebuildBans() {
        ArrayList<Pattern> list = new ArrayList<Pattern>();
        for (String w : BoryaPhraseManager.data.banWords) {
            if (w == null || w.isBlank()) continue;
            list.add(Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(w.trim()), 66));
        }
        banPatterns = list;
    }

    public static String sanitize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.replace("(", "").replace(")", "").replace('\n', ' ').replace('\r', ' ').replace('\t', ' ').replaceAll("\\s+", " ").trim();
        if (s.length() > 220) {
            s = s.substring(0, 220).trim();
        }
        return s;
    }

    public static String plainSpeech(String raw) {
        return BoryaPhraseManager.sanitize(TAGS.matcher(raw == null ? "" : raw).replaceAll(" "));
    }

    private static boolean isBanned(String text) {
        if (!BoryaPhraseManager.data.banEnabled || text == null) {
            return false;
        }
        for (Pattern p : banPatterns) {
            if (!p.matcher(text).find()) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<Situation> situations() {
        Object object = LOCK;
        synchronized (object) {
            ArrayList<Situation> out;
            block15: {
                if (situationCache != null) {
                    return situationCache;
                }
                out = new ArrayList<Situation>();
                try {
                    Optional dir;
                    Optional mod = FabricLoader.getInstance().getModContainer("mcfriend");
                    if (!mod.isPresent() || !(dir = ((ModContainer)mod.get()).findPath(LINES_DIR)).isPresent()) break block15;
                    try (Stream<Path> files = Files.list((Path)dir.get());){
                        for (Path p : (Iterable<Path>) files::iterator) {
                            String name = p.getFileName().toString();
                            if (!name.endsWith(".md")) continue;
                            String key = name.substring(0, name.length() - 3);
                            try {
                                List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
                                ORIGINALS.put(key, lines);
                                out.add(BoryaPhraseManager.describe(key, lines));
                            }
                            catch (Exception e) {
                                System.err.println("[Borya Skin Editor] " + name + ": " + String.valueOf(e));
                            }
                        }
                    }
                }
                catch (Throwable t) {
                    System.err.println("[Borya Skin Editor] \u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u043e\u043b\u0443\u0447\u0438\u0442\u044c \u0441\u043f\u0438\u0441\u043e\u043a \u0444\u0440\u0430\u0437: " + String.valueOf(t));
                }
            }
            out.sort(Comparator.comparing(s -> s.title().toLowerCase(Locale.ROOT)));
            situationCache = out;
            return out;
        }
    }

    private static Situation describe(String key, List<String> lines) {
        String title = key;
        String voice = "\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e";
        int count = 0;
        StringBuilder hay = new StringBuilder(key.toLowerCase(Locale.ROOT));
        for (String line : lines) {
            String t = line.trim();
            if (t.startsWith("#")) {
                title = t.substring(1).trim();
                hay.append(' ').append(title.toLowerCase(Locale.ROOT));
                continue;
            }
            Matcher v = VOICE_LINE.matcher(t.toLowerCase(Locale.ROOT));
            if (v.matches()) {
                String first = v.group(1).split(",")[0].trim();
                if (!Arrays.asList(VOICES).contains(first)) continue;
                voice = first;
                continue;
            }
            Matcher n = NUMBERED.matcher(t);
            if (!n.matches()) continue;
            ++count;
            hay.append(' ').append(n.group(2).toLowerCase(Locale.ROOT));
        }
        return new Situation(key, title, voice, count, hay.toString());
    }

    public static Situation situation(String key) {
        for (Situation s : BoryaPhraseManager.situations()) {
            if (!s.key().equals(key)) continue;
            return s;
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<PhraseRow> phrasesOf(String key) {
        BoryaPhraseManager.ensureLoaded();
        BoryaPhraseManager.situations();
        ArrayList<PhraseRow> rows = new ArrayList<PhraseRow>();
        Object object = LOCK;
        synchronized (object) {
            List<String> lines = ORIGINALS.get(key);
            if (lines != null) {
                Map edits = BoryaPhraseManager.data.edits.getOrDefault(key, Map.of());
                List removed = BoryaPhraseManager.data.removed.getOrDefault(key, List.of());
                for (String line : lines) {
                    String finalText;
                    String raw;
                    Matcher n = NUMBERED.matcher(line.trim());
                    if (!n.matches() || (raw = n.group(2).trim()).isEmpty() || raw.contains("(")) continue;
                    if (removed.contains(raw)) {
                        rows.add(new PhraseRow(raw, raw, Status.REMOVED, -1));
                        continue;
                    }
                    String edited = (String)edits.get(raw);
                    String string = finalText = edited != null ? edited : raw;
                    if (BoryaPhraseManager.isBanned(finalText)) {
                        rows.add(new PhraseRow(raw, finalText, Status.BANNED, -1));
                        continue;
                    }
                    if (edited != null) {
                        rows.add(new PhraseRow(raw, edited, Status.EDITED, -1));
                        continue;
                    }
                    rows.add(new PhraseRow(raw, raw, Status.ORIGINAL, -1));
                }
            }
            List<String> added = BoryaPhraseManager.data.added.getOrDefault(key, List.of());
            for (int i = 0; i < added.size(); ++i) {
                rows.add(new PhraseRow(null, (String)added.get(i), Status.ADDED, i));
            }
        }
        return rows;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String setEdit(String key, String orig, String newText) {
        BoryaPhraseManager.ensureLoaded();
        String text = BoryaPhraseManager.sanitize(newText);
        if (text.isEmpty()) {
            return "\u0424\u0440\u0430\u0437\u0430 \u043f\u0443\u0441\u0442\u0430\u044f";
        }
        Object object = LOCK;
        synchronized (object) {
            List<String> removed = BoryaPhraseManager.data.removed.get(key);
            if (removed != null) {
                removed.remove(orig);
                if (removed.isEmpty()) {
                    BoryaPhraseManager.data.removed.remove(key);
                }
            }
            if (text.equals(orig)) {
                Map<String, String> m = BoryaPhraseManager.data.edits.get(key);
                if (m != null) {
                    m.remove(orig);
                    if (m.isEmpty()) {
                        BoryaPhraseManager.data.edits.remove(key);
                    }
                }
            } else {
                BoryaPhraseManager.data.edits.computeIfAbsent(key, k -> new LinkedHashMap()).put(orig, text);
            }
        }
        BoryaPhraseManager.changed();
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void toggleRemoved(String key, String orig) {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            List removed = BoryaPhraseManager.data.removed.computeIfAbsent(key, k -> new ArrayList());
            if (!removed.remove(orig)) {
                removed.add(orig);
            }
            if (removed.isEmpty()) {
                BoryaPhraseManager.data.removed.remove(key);
            }
        }
        BoryaPhraseManager.changed();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void resetPhrase(String key, String orig) {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            List<String> removed;
            Map<String, String> m = BoryaPhraseManager.data.edits.get(key);
            if (m != null) {
                m.remove(orig);
                if (m.isEmpty()) {
                    BoryaPhraseManager.data.edits.remove(key);
                }
            }
            if ((removed = BoryaPhraseManager.data.removed.get(key)) != null) {
                removed.remove(orig);
                if (removed.isEmpty()) {
                    BoryaPhraseManager.data.removed.remove(key);
                }
            }
        }
        BoryaPhraseManager.changed();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String addPhrase(String key, String text) {
        BoryaPhraseManager.ensureLoaded();
        String t = BoryaPhraseManager.sanitize(text);
        if (t.isEmpty()) {
            return "\u0424\u0440\u0430\u0437\u0430 \u043f\u0443\u0441\u0442\u0430\u044f";
        }
        Object object = LOCK;
        synchronized (object) {
            BoryaPhraseManager.data.added.computeIfAbsent(key, k -> new ArrayList()).add(t);
        }
        BoryaPhraseManager.changed();
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String editAdded(String key, int index, String text) {
        BoryaPhraseManager.ensureLoaded();
        String t = BoryaPhraseManager.sanitize(text);
        if (t.isEmpty()) {
            return "\u0424\u0440\u0430\u0437\u0430 \u043f\u0443\u0441\u0442\u0430\u044f";
        }
        Object object = LOCK;
        synchronized (object) {
            List<String> list = BoryaPhraseManager.data.added.get(key);
            if (list == null || index < 0 || index >= list.size()) {
                return "\u0424\u0440\u0430\u0437\u0430 \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d\u0430";
            }
            list.set(index, t);
        }
        BoryaPhraseManager.changed();
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void removeAdded(String key, int index) {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            List<String> list = BoryaPhraseManager.data.added.get(key);
            if (list != null && index >= 0 && index < list.size()) {
                list.remove(index);
                if (list.isEmpty()) {
                    BoryaPhraseManager.data.added.remove(key);
                }
            }
        }
        BoryaPhraseManager.changed();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean hasChanges(String key) {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            return BoryaPhraseManager.data.edits.containsKey(key) || BoryaPhraseManager.data.removed.containsKey(key) || BoryaPhraseManager.data.added.containsKey(key);
        }
    }

    public static boolean isBanEnabled() {
        BoryaPhraseManager.ensureLoaded();
        return BoryaPhraseManager.data.banEnabled;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void setBanEnabled(boolean value) {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            BoryaPhraseManager.data.banEnabled = value;
        }
        BoryaPhraseManager.changed();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<String> getBanWords() {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            return new ArrayList<String>(BoryaPhraseManager.data.banWords);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String addBanWord(String word) {
        BoryaPhraseManager.ensureLoaded();
        String w = BoryaPhraseManager.sanitize(word).toLowerCase(Locale.ROOT);
        if (w.isEmpty()) {
            return "\u0421\u043b\u043e\u0432\u043e \u043f\u0443\u0441\u0442\u043e\u0435";
        }
        Object object = LOCK;
        synchronized (object) {
            if (BoryaPhraseManager.data.banWords.contains(w)) {
                return "\u0422\u0430\u043a\u043e\u0435 \u0441\u043b\u043e\u0432\u043e \u0443\u0436\u0435 \u0435\u0441\u0442\u044c";
            }
            BoryaPhraseManager.data.banWords.add(w);
        }
        BoryaPhraseManager.changed();
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void removeBanWord(int index) {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            if (index >= 0 && index < BoryaPhraseManager.data.banWords.size()) {
                BoryaPhraseManager.data.banWords.remove(index);
            }
        }
        BoryaPhraseManager.changed();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<Trigger> getTriggers() {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            return new ArrayList<Trigger>(BoryaPhraseManager.data.triggers);
        }
    }

    public static List<String> splitWords(String raw) {
        ArrayList<String> out = new ArrayList<String>();
        if (raw == null) {
            return out;
        }
        for (String part : raw.split("[,;\\n]")) {
            String w = BoryaPhraseManager.sanitize(part).toLowerCase(Locale.ROOT).replace('\u0451', '\u0435');
            if (w.isEmpty() || out.contains(w)) continue;
            out.add(w);
        }
        return out;
    }

    public static List<String> splitReplies(String raw) {
        ArrayList<String> out = new ArrayList<String>();
        if (raw == null) {
            return out;
        }
        for (String part : raw.split("\\|")) {
            String r = BoryaPhraseManager.plainSpeech(part);
            if (r.isEmpty()) continue;
            out.add(r);
        }
        return out;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String saveTrigger(int index, String words, String replies, String voice, boolean enabled) {
        BoryaPhraseManager.ensureLoaded();
        List<String> w = BoryaPhraseManager.splitWords(words);
        List<String> r = BoryaPhraseManager.splitReplies(replies);
        if (w.isEmpty()) {
            return "\u0412\u043f\u0438\u0448\u0438 \u0445\u043e\u0442\u044f \u0431\u044b \u043e\u0434\u043d\u043e \u0441\u043b\u043e\u0432\u043e-\u0442\u0440\u0438\u0433\u0433\u0435\u0440";
        }
        if (r.isEmpty()) {
            return "\u0412\u043f\u0438\u0448\u0438 \u0445\u043e\u0442\u044f \u0431\u044b \u043e\u0434\u0438\u043d \u043e\u0442\u0432\u0435\u0442";
        }
        Trigger t = new Trigger();
        t.words = w;
        t.replies = r;
        t.voice = voice == null ? "\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e" : voice;
        t.enabled = enabled;
        Object object = LOCK;
        synchronized (object) {
            if (index >= 0 && index < BoryaPhraseManager.data.triggers.size()) {
                BoryaPhraseManager.data.triggers.set(index, t);
            } else {
                BoryaPhraseManager.data.triggers.add(t);
            }
        }
        BoryaPhraseManager.save();
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void removeTrigger(int index) {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            if (index >= 0 && index < BoryaPhraseManager.data.triggers.size()) {
                BoryaPhraseManager.data.triggers.remove(index);
            }
        }
        BoryaPhraseManager.save();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void setTriggerEnabled(int index, boolean value) {
        BoryaPhraseManager.ensureLoaded();
        Object object = LOCK;
        synchronized (object) {
            if (index >= 0 && index < BoryaPhraseManager.data.triggers.size()) {
                BoryaPhraseManager.data.triggers.get((int)index).enabled = value;
            }
        }
        BoryaPhraseManager.save();
    }

    private static boolean wordMatches(String message, String word) {
        String w;
        boolean prefix = word.endsWith("*");
        String string = w = prefix ? word.substring(0, word.length() - 1) : word;
        if (w.isEmpty()) {
            return false;
        }
        String regex = "(?<![\\p{L}\\p{N}])" + Pattern.quote(w) + (prefix ? "" : "(?![\\p{L}\\p{N}])");
        return Pattern.compile(regex, 66).matcher(message).find();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void onChat(String message) {
        try {
            BoryaPhraseManager.ensureLoaded();
            if (message == null || message.isBlank()) {
                return;
            }
            String msg = message.toLowerCase(Locale.ROOT).replace('\u0451', '\u0435');
            Trigger hit = null;
            Object object = LOCK;
            synchronized (object) {
                block8: for (Trigger t : BoryaPhraseManager.data.triggers) {
                    if (!t.enabled || t.replies.isEmpty()) continue;
                    for (String w : t.words) {
                        if (!BoryaPhraseManager.wordMatches(msg, w)) continue;
                        hit = t;
                        break block8;
                    }
                }
            }
            if (hit == null) {
                return;
            }
            String reply = hit.replies.get(RANDOM.nextInt(hit.replies.size()));
            List<Pending> list = PENDING;
            synchronized (list) {
                PENDING.add(new Pending(reply, hit.voice, 14));
            }
        }
        catch (Throwable t) {
            System.err.println("[Borya Skin Editor] \u041e\u0448\u0438\u0431\u043a\u0430 \u0442\u0440\u0438\u0433\u0433\u0435\u0440\u0430: " + String.valueOf(t));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void tickPending() {
        ArrayList<Pending> ready = new ArrayList<Pending>();
        List<Pending> list = PENDING;
        synchronized (list) {
            if (PENDING.isEmpty()) {
                return;
            }
            ArrayList<Pending> next = new ArrayList<Pending>();
            for (Pending p : PENDING) {
                int left = p.ticks() - 1;
                if (left <= 0) {
                    ready.add(p);
                    continue;
                }
                next.add(new Pending(p.text(), p.voice(), left));
            }
            PENDING.clear();
            PENDING.addAll(next);
        }
        for (Pending p : ready) {
            BoryaPhraseManager.sayNow(p.text(), p.voice());
        }
    }

    public static String sayNow(String text, String voice) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc == null || mc.player == null) {
            return "\u0417\u0430\u0439\u0434\u0438 \u0432 \u043c\u0438\u0440, \u0447\u0442\u043e\u0431\u044b \u0411\u043e\u0440\u044f \u043c\u043e\u0433 \u0433\u043e\u0432\u043e\u0440\u0438\u0442\u044c";
        }
        net.minecraft.client.server.IntegratedServer server = mc.getSingleplayerServer();
        if (server == null) {
            return "\u0420\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u0442\u043e\u043b\u044c\u043a\u043e \u0432 \u043e\u0434\u0438\u043d\u043e\u0447\u043d\u043e\u0439 \u0438\u0433\u0440\u0435";
        }
        String clean = BoryaPhraseManager.plainSpeech(text);
        if (clean.isEmpty()) {
            return "\u041d\u0435\u0447\u0435\u0433\u043e \u0433\u043e\u0432\u043e\u0440\u0438\u0442\u044c";
        }
        String v = Arrays.asList(VOICES).contains(voice) ? voice : "\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e";
        UUID id = mc.player.getUUID();
        server.execute(() -> {
            try {
                net.minecraft.world.level.Level patt0$temp;
                net.minecraft.server.level.ServerPlayer player = server.getPlayerList().getPlayer(id);
                if (player == null || !((patt0$temp = player.level()) instanceof net.minecraft.server.level.ServerLevel)) {
                    return;
                }
                net.minecraft.server.level.ServerLevel world = (net.minecraft.server.level.ServerLevel)patt0$temp;
                net.minecraft.world.phys.AABB box = player.getBoundingBox().inflate(32.0);
                List<BoryaEntity> list = world.getEntitiesOfClass(BoryaEntity.class, box, e -> e.isAlive());
                BoryaEntity best = null;
                double bestDist = Double.MAX_VALUE;
                for (BoryaEntity b : list) {
                    double d = b.distanceToSqr((net.minecraft.world.entity.Entity)player);
                    if (!(d < bestDist)) continue;
                    bestDist = d;
                    best = b;
                }
                if (best != null) {
                    best.bubble().\u0441\u043a\u0430\u0437\u0430\u0442\u044c(clean, v);
                }
            }
            catch (Throwable t) {
                System.err.println("[Borya Skin Editor] \u0411\u043e\u0440\u044f \u043d\u0435 \u0441\u043c\u043e\u0433 \u0441\u043a\u0430\u0437\u0430\u0442\u044c \u0444\u0440\u0430\u0437\u0443: " + String.valueOf(t));
            }
        });
        return null;
    }

    private static void changed() {
        reloadNeeded = true;
        BoryaPhraseManager.save();
    }

    public static boolean isReloadNeeded() {
        return reloadNeeded;
    }

    public static void reloadLines() {
        reloadNeeded = false;
        try {
            net.minecraft.client.server.IntegratedServer server;
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            server = mc == null ? null : mc.getSingleplayerServer();
            if (server != null) {
                server.execute(BoryaPhraseManager::loadLinesSafe);
            } else {
                BoryaPhraseManager.loadLinesSafe();
            }
        }
        catch (Throwable t) {
            System.err.println("[Borya Skin Editor] \u041f\u0435\u0440\u0435\u0447\u0438\u0442\u0430\u0442\u044c \u0444\u0440\u0430\u0437\u044b \u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c: " + String.valueOf(t));
        }
    }

    private static void loadLinesSafe() {
        try {
            Lines.load();
        }
        catch (Throwable t) {
            System.err.println("[Borya Skin Editor] Lines.load() \u0443\u043f\u0430\u043b: " + String.valueOf(t));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<String> applyEdits(String key, List<String> original) {
        BoryaPhraseManager.ensureLoaded();
        if (original == null || key == null) {
            return original;
        }
        Object object = LOCK;
        synchronized (object) {
            boolean nothing;
            Map edits = BoryaPhraseManager.data.edits.getOrDefault(key, Map.of());
            List removed = BoryaPhraseManager.data.removed.getOrDefault(key, List.of());
            List<String> added = BoryaPhraseManager.data.added.getOrDefault(key, List.of());
            boolean bl = nothing = edits.isEmpty() && removed.isEmpty() && added.isEmpty() && banPatterns.isEmpty();
            if (nothing || !BoryaPhraseManager.data.banEnabled && edits.isEmpty() && removed.isEmpty() && added.isEmpty()) {
                return original;
            }
            ArrayList<String> out = new ArrayList<String>();
            int maxNumber = 0;
            int phrases = 0;
            for (String line : original) {
                String finalText;
                String raw;
                Matcher n = NUMBERED.matcher(line.trim());
                if (!n.matches()) {
                    out.add(line);
                    continue;
                }
                try {
                    maxNumber = Math.max(maxNumber, Integer.parseInt(n.group(1)));
                }
                catch (NumberFormatException numberFormatException) {
                    // empty catch block
                }
                if (removed.contains(raw = n.group(2).trim())) continue;
                String edited = (String)edits.get(raw);
                String string = finalText = edited != null ? edited : raw;
                if (BoryaPhraseManager.isBanned(finalText)) continue;
                out.add(n.group(1) + ". " + finalText);
                ++phrases;
            }
            for (String a : added) {
                out.add(++maxNumber + ". " + a);
                ++phrases;
            }
            if (phrases == 0) {
                return original;
            }
            return out;
        }
    }

    public static final class Data {
        public List<Trigger> triggers = new ArrayList<Trigger>();
        public Map<String, Map<String, String>> edits = new LinkedHashMap<String, Map<String, String>>();
        public Map<String, List<String>> removed = new LinkedHashMap<String, List<String>>();
        public Map<String, List<String>> added = new LinkedHashMap<String, List<String>>();
        public List<String> banWords = new ArrayList<String>(List.of("\u043c\u0443\u0440", "\u043c\u044f\u0443", "\u043c\u0440\u0440"));
        public boolean banEnabled = false;
    }

    public static final class Trigger {
        public List<String> words = new ArrayList<String>();
        public List<String> replies = new ArrayList<String>();
        public String voice = "\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e";
        public boolean enabled = true;
    }

    public record Situation(String key, String title, String voice, int count, String haystack) {
    }

    public static final class PhraseRow {
        public final String orig;
        public final String text;
        public final Status status;
        public final int addedIndex;

        PhraseRow(String orig, String text, Status status, int addedIndex) {
            this.orig = orig;
            this.text = text;
            this.status = status;
            this.addedIndex = addedIndex;
        }
    }

    public static enum Status {
        ORIGINAL,
        EDITED,
        REMOVED,
        BANNED,
        ADDED;

    }

    private record Pending(String text, String voice, int ticks) {
    }
}

