/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.screens.Screen
 */
package ru.tixyyy.boryaskineditor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import ru.tixyyy.boryaskineditor.BoryaPhraseManager;

public final class BoryaPhraseScreen
extends net.minecraft.client.gui.screens.Screen {
    private static final int ROW = 22;
    private static final int TOP = 70;
    private static final int ACCENT = 0xffd8a84d;
    private static final int BORDER = 0xff866832;
    private static final int C_GREEN = 0xfff6d783;
    private static final int C_RED = -31355;
    private static final int C_ORANGE = -16264;
    private static final int C_GRAY = 0xfff1e8d9;
    private static final int C_BLUE = 0xffd8a84d;
    private static final Map<String, String> KEY_NAMES = new HashMap<String, String>();
    private final net.minecraft.client.gui.screens.Screen parent;
    private Mode mode = Mode.PHRASES;
    private int level = 0;
    private String openKey = null;
    private String searchText = "";
    private final Set<String> expanded = new HashSet<String>();
    private Map<String, String> groupIdByKey = null;
    private Map<String, String> groupLabels = new HashMap<String, String>();
    private List<Entry> entries = new ArrayList<Entry>();
    private List<PGroup> phraseGroups = new ArrayList<PGroup>();
    private int phraseTotal = 0;
    private List<BoryaPhraseManager.Trigger> triggers = new ArrayList<BoryaPhraseManager.Trigger>();
    private List<String> banWords = new ArrayList<String>();
    private int selected = -1;
    private final StudioStyle.Edge edge=new StudioStyle.Edge(); private int beforeSearch; private boolean edgeDragging; private int scroll = 0;
    private int voiceIndex = 0;
    private long lastClickTime = 0L;
    private int lastClickIndex = -1;
    private net.minecraft.client.gui.components.EditBox field1;
    private net.minecraft.client.gui.components.EditBox field2;
    private net.minecraft.client.gui.components.Button[] row1 = new net.minecraft.client.gui.components.Button[0];
    private net.minecraft.client.gui.components.Button[] row2 = new net.minecraft.client.gui.components.Button[0];
    private final List<net.minecraft.client.gui.components.Button> tabButtons = new ArrayList<net.minecraft.client.gui.components.Button>();
    private String status = "";
    private int statusColor = 0xffcfb99d;

    public BoryaPhraseScreen(net.minecraft.client.gui.screens.Screen parent) {
        super((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0424\u0440\u0430\u0437\u044b \u0411\u043e\u0440\u0438"));
        this.parent = parent;
    }

    protected void init() {
        int margin = 16;
        int total = Math.max(260, this.width - margin * 2);
        this.tabButtons.clear(); edgeDragging=false;
        int tabW = (total - 12) / 3;
        String[] tabNames = new String[]{"\u0424\u0440\u0430\u0437\u044b", "\u0422\u0440\u0438\u0433\u0433\u0435\u0440\u044b", "\u0424\u0438\u043b\u044c\u0442\u0440 \u00ab\u043c\u0443\u0440\u00bb"};
        Mode[] tabModes = new Mode[]{Mode.PHRASES, Mode.TRIGGERS, Mode.FILTER};
        for (int i = 0; i < 3; ++i) {
            Mode m = tabModes[i];
            net.minecraft.client.gui.components.Button b = net.donila.friend.client.WarmWidgets.button((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)tabNames[i]), x -> this.switchMode(m)).bounds(margin + (tabW + 6) * i, 34, i == 2 ? total - tabW * 2 - 12 : tabW, 20).build();
            b.active = this.mode != m;
            this.tabButtons.add((net.minecraft.client.gui.components.Button)this.addRenderableWidget(b));
        }
        int y1 = this.height - 76;
        int yb1 = this.height - 52;
        int yb2 = this.height - 28;
        this.field1 = null;
        this.field2 = null;
        switch (this.mode.ordinal()) {
            case 0: {
                if (this.level == 0) {
                    this.field1 = this.makeField(margin, y1, total, "\u041f\u043e\u0438\u0441\u043a: \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u0435 \u0441\u0438\u0442\u0443\u0430\u0446\u0438\u0438 \u0438\u043b\u0438 \u0441\u043b\u043e\u0432\u043e \u0438\u0437 \u0444\u0440\u0430\u0437\u044b\u2026");
                    this.field1.setValue(this.searchText);
                    this.field1.setResponder(t -> {
                        if(this.searchText.isBlank()&&!t.isBlank())beforeSearch=scroll;
                        boolean cancel=t.isBlank();edge.search(cancel);
                        this.searchText = t;
                        this.selected = -1;
                        this.scroll = 0;
                        this.rebuildRows();
                        if(cancel)scroll=Math.clamp(beforeSearch,0,maxScroll());
                        this.updateButtons();
                    });
                    this.row1 = this.buttons(margin, total, yb1, new String[]{"\u041e\u0442\u043a\u0440\u044b\u0442\u044c / \u0440\u0430\u0441\u043a\u0440\u044b\u0442\u044c", "\u0420\u0430\u0437\u0432\u0435\u0440\u043d\u0443\u0442\u044c \u0432\u0441\u0451", "\u0421\u0432\u0435\u0440\u043d\u0443\u0442\u044c \u0432\u0441\u0451"}, new Runnable[]{this::openSelected, this::expandAll, this::collapseAll});
                    this.row2 = this.buttons(margin, total, yb2, new String[]{"\u041f\u0440\u0438\u043c\u0435\u043d\u0438\u0442\u044c \u0441\u0435\u0439\u0447\u0430\u0441", "\u041d\u0430\u0437\u0430\u0434"}, new Runnable[]{this::applyNow, this::onClose});
                    break;
                }
                this.field1 = this.makeField(margin, y1, total, "\u0422\u0435\u043a\u0441\u0442 \u0444\u0440\u0430\u0437\u044b (\u0442\u0435\u0433\u0438 \u0432 [\u0441\u043a\u043e\u0431\u043a\u0430\u0445] \u043d\u0435 \u0442\u0440\u043e\u0433\u0430\u0439, \u0435\u0441\u043b\u0438 \u043d\u0435 \u0437\u043d\u0430\u0435\u0448\u044c \u0447\u0442\u043e \u044d\u0442\u043e)");
                this.field1.setMaxLength(400);
                this.row1 = this.buttons(margin, total, yb1, new String[]{"\u0421\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c \u043f\u0440\u0430\u0432\u043a\u0443", "\u0423\u0431\u0440\u0430\u0442\u044c", "\u0421\u0431\u0440\u043e\u0441\u0438\u0442\u044c"}, new Runnable[]{this::saveEdit, this::toggleRemove, this::resetPhrase});
                this.row2 = this.buttons(margin, total, yb2, new String[]{"\u041d\u043e\u0432\u0430\u044f \u0444\u0440\u0430\u0437\u0430", "\u0421\u043a\u0430\u0437\u0430\u0442\u044c", "\u041a \u0441\u0438\u0442\u0443\u0430\u0446\u0438\u044f\u043c", "\u041d\u0430\u0437\u0430\u0434"}, new Runnable[]{this::newPhrase, this::sayPhrase, this::backToList, this::onClose});
                break;
            }
            case 1: {
                int half = (total - 6) / 2;
                this.field1 = this.makeField(margin, y1, half, "\u0421\u043b\u043e\u0432\u0430: \u043f\u0440\u0438\u0432\u0435\u0442, \u0437\u0434\u0430\u0440\u043e\u0432\u0430, \u043f\u0440\u0438\u0432*");
                this.field2 = this.makeField(margin + half + 6, y1, total - half - 6, "\u041e\u0442\u0432\u0435\u0442\u044b \u0447\u0435\u0440\u0435\u0437 |  \u043f\u0440\u0438\u0432\u0435\u0442, \u043a\u0430\u043a \u0434\u0435\u043b\u0430?|\u0437\u0434\u043e\u0440\u043e\u0432\u043e!");
                this.row1 = this.buttons(margin, total, yb1, new String[]{"\u0414\u043e\u0431\u0430\u0432\u0438\u0442\u044c", "\u0421\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c", "\u0412\u043a\u043b/\u0412\u044b\u043a\u043b", "\u0423\u0434\u0430\u043b\u0438\u0442\u044c"}, new Runnable[]{this::triggerAdd, this::triggerSave, this::triggerToggle, this::triggerDelete});
                this.row2 = this.buttons(margin, total, yb2, new String[]{"\u0413\u043e\u043b\u043e\u0441: " + BoryaPhraseManager.VOICES[this.voiceIndex], "\u041f\u0440\u043e\u0432\u0435\u0440\u0438\u0442\u044c", "\u041e\u0447\u0438\u0441\u0442\u0438\u0442\u044c \u043f\u043e\u043b\u044f", "\u041d\u0430\u0437\u0430\u0434"}, new Runnable[]{this::triggerVoice, this::triggerTest, this::triggerClear, this::onClose});
                break;
            }
            case 2: {
                this.field1 = this.makeField(margin, y1, total, "\u0421\u043b\u043e\u0432\u043e, \u043a\u043e\u0442\u043e\u0440\u043e\u0435 \u0411\u043e\u0440\u044f \u043d\u0435 \u0434\u043e\u043b\u0436\u0435\u043d \u0433\u043e\u0432\u043e\u0440\u0438\u0442\u044c (\u043d\u0430\u043f\u0440\u0438\u043c\u0435\u0440: \u043c\u0443\u0440)");
                this.row1 = this.buttons(margin, total, yb1, new String[]{"\u0414\u043e\u0431\u0430\u0432\u0438\u0442\u044c \u0441\u043b\u043e\u0432\u043e", "\u0423\u0434\u0430\u043b\u0438\u0442\u044c \u0441\u043b\u043e\u0432\u043e", this.filterLabel()}, new Runnable[]{this::banAdd, this::banRemove, this::banToggle});
                this.row2 = this.buttons(margin, total, yb2, new String[]{"\u041f\u0440\u0438\u043c\u0435\u043d\u0438\u0442\u044c \u0441\u0435\u0439\u0447\u0430\u0441", "\u041d\u0430\u0437\u0430\u0434"}, new Runnable[]{this::applyNow, this::onClose});
            }
        }
        if (this.status.isEmpty()) {
            this.status = this.defaultStatus();
        }
        this.rebuildRows();
        this.fillFieldsFromSelection();
        this.updateButtons();
    }

    private net.minecraft.client.gui.components.EditBox makeField(int x, int y, int w, String placeholder) {
        net.minecraft.client.gui.components.EditBox f = new net.donila.friend.client.WarmWidgets.Field(this.font, x, y, w, 20, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)placeholder));
        f.setMaxLength(1024);
        f.setHint((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)placeholder));
        return (net.minecraft.client.gui.components.EditBox)this.addRenderableWidget(f);
    }

    private net.minecraft.client.gui.components.Button[] buttons(int margin, int total, int y, String[] labels, Runnable[] actions) {
        int n = labels.length;
        int w = (total - 6 * (n - 1)) / n;
        net.minecraft.client.gui.components.Button[] out = new net.minecraft.client.gui.components.Button[n];
        for (int i = 0; i < n; ++i) {
            int width = i == n - 1 ? total - (w + 6) * (n - 1) : w;
            Runnable action = actions[i];
            out[i] = (net.minecraft.client.gui.components.Button)this.addRenderableWidget(net.donila.friend.client.WarmWidgets.button((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)labels[i]), b -> action.run()).bounds(margin + (w + 6) * i, y, width, 20).build());
        }
        return out;
    }

    private String defaultStatus() {
        return switch (this.mode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (this.level == 0) {
                    yield "\u041a\u043b\u0438\u043a \u043f\u043e \u043f\u0430\u043f\u043a\u0435 \u2014 \u0440\u0430\u0441\u043a\u0440\u044b\u0442\u044c. \u0414\u0432\u043e\u0439\u043d\u043e\u0439 \u043a\u043b\u0438\u043a \u043f\u043e \u0441\u0438\u0442\u0443\u0430\u0446\u0438\u0438 \u2014 \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u0435\u0451 \u0444\u0440\u0430\u0437\u044b";
                }
                yield "\u0412\u044b\u0431\u0435\u0440\u0438 \u0444\u0440\u0430\u0437\u0443, \u043f\u043e\u043c\u0435\u043d\u044f\u0439 \u0442\u0435\u043a\u0441\u0442 \u0432\u043d\u0438\u0437\u0443 \u0438 \u043d\u0430\u0436\u043c\u0438 \u00ab\u0421\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c \u043f\u0440\u0430\u0432\u043a\u0443\u00bb";
            }
            case 1 -> "\u0412\u043f\u0438\u0448\u0438 \u0441\u043b\u043e\u0432\u0430 \u0438 \u043e\u0442\u0432\u0435\u0442, \u043d\u0430\u0436\u043c\u0438 \u00ab\u0414\u043e\u0431\u0430\u0432\u0438\u0442\u044c\u00bb. \u0420\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u0432 \u043e\u0434\u0438\u043d\u043e\u0447\u043d\u043e\u0439 \u0438\u0433\u0440\u0435, \u0411\u043e\u0440\u044f \u0434\u043e\u043b\u0436\u0435\u043d \u0431\u044b\u0442\u044c \u0440\u044f\u0434\u043e\u043c";
            case 2 -> "\u0424\u0440\u0430\u0437\u044b \u0441\u043e \u0441\u043b\u043e\u0432\u0430\u043c\u0438 \u0438\u0437 \u0441\u043f\u0438\u0441\u043a\u0430 \u0411\u043e\u0440\u044f \u0433\u043e\u0432\u043e\u0440\u0438\u0442\u044c \u043d\u0435 \u0431\u0443\u0434\u0435\u0442";
        };
    }

    private void setStatus(String text, int color) {
        this.status = text;
        this.statusColor = color;
    }

    private void switchMode(Mode m) {
        if (m == this.mode) {
            return;
        }
        this.mode = m;
        this.level = 0;
        this.openKey = null;
        this.selected = -1;
        this.scroll = 0;
        this.status = "";
        this.statusColor = 0xffcfb99d;
        this.rebuildWidgets();
    }

    private static String titlePrefix(String title) {
        int i = title.indexOf(58);
        return i > 0 ? title.substring(0, i).trim() : null;
    }

    private static String keyPrefix(String key) {
        int i = key.indexOf(95);
        return i > 0 ? key.substring(0, i) : null;
    }

    private void buildGroups() {
        String kp;
        String tp;
        if (this.groupIdByKey != null) {
            return;
        }
        this.groupIdByKey = new HashMap<String, String>();
        this.groupLabels = new HashMap<String, String>();
        HashMap<String, Integer> titleCount = new HashMap<String, Integer>();
        HashMap<String, Integer> keyCount = new HashMap<String, Integer>();
        for (BoryaPhraseManager.Situation s : BoryaPhraseManager.situations()) {
            tp = BoryaPhraseScreen.titlePrefix(s.title());
            kp = BoryaPhraseScreen.keyPrefix(s.key());
            if (tp != null) {
                titleCount.merge(tp, 1, Integer::sum);
            }
            if (kp == null) continue;
            keyCount.merge(kp, 1, Integer::sum);
        }
        for (BoryaPhraseManager.Situation s : BoryaPhraseManager.situations()) {
            tp = BoryaPhraseScreen.titlePrefix(s.title());
            kp = BoryaPhraseScreen.keyPrefix(s.key());
            if (tp != null && titleCount.getOrDefault(tp, 0) >= 2) {
                this.groupIdByKey.put(s.key(), "t:" + tp);
                this.groupLabels.put("t:" + tp, tp);
                continue;
            }
            if (kp == null || keyCount.getOrDefault(kp, 0) < 3) continue;
            String label = KEY_NAMES.getOrDefault(kp, Character.toUpperCase(kp.charAt(0)) + kp.substring(1));
            this.groupIdByKey.put(s.key(), "k:" + kp);
            this.groupLabels.put("k:" + kp, label);
        }
    }

    private String shortTitle(Entry e) {
        int i;
        String title = e.s().title();
        String gid = e.groupId();
        if (gid != null && gid.startsWith("t:") && (i = title.indexOf(58)) > 0 && i + 1 < title.length()) {
            return title.substring(i + 1).trim();
        }
        return title;
    }

    private void expandAll() {
        this.buildGroups();
        this.expanded.addAll(this.groupLabels.keySet());
        this.selected = -1;
        this.rebuildRows();
        this.updateButtons();
        this.setStatus("\u0412\u0441\u0435 \u043f\u0430\u043f\u043a\u0438 \u0440\u0430\u0441\u043a\u0440\u044b\u0442\u044b", 0xfff6d783);
    }

    private void collapseAll() {
        this.expanded.clear();
        this.selected = -1;
        this.scroll = 0;
        this.rebuildRows();
        this.updateButtons();
        this.setStatus("\u0412\u0441\u0435 \u043f\u0430\u043f\u043a\u0438 \u0441\u0432\u0451\u0440\u043d\u0443\u0442\u044b", 0xfff6d783);
    }

    private void rebuildRows() {
        switch (this.mode.ordinal()) {
            case 0: {
                if (this.level == 0) {
                    this.buildGroups();
                    this.buildEntries();
                    break;
                }
                this.buildPhraseGroups();
                break;
            }
            case 1: {
                this.triggers = BoryaPhraseManager.getTriggers();
                break;
            }
            case 2: {
                this.banWords = BoryaPhraseManager.getBanWords();
            }
        }
        if (this.selected >= this.rowCount()) {
            this.selected = this.rowCount() - 1;
        }
        this.scroll = Math.max(0, Math.min(this.scroll, this.maxScroll()));
    }

    private void buildEntries() {
        String q = this.searchText.trim().toLowerCase(Locale.ROOT);
        boolean searching = !q.isEmpty();
        ArrayList<BoryaPhraseManager.Situation> match = new ArrayList<BoryaPhraseManager.Situation>();
        for (BoryaPhraseManager.Situation situation : BoryaPhraseManager.situations()) {
            if (searching && !situation.haystack().contains(q)) continue;
            match.add(situation);
        }
        LinkedHashMap<String, List> byGroup = new LinkedHashMap<String, List>();
        for (BoryaPhraseManager.Situation situation : match) {
            String gid = this.groupIdByKey.get(situation.key());
            if (gid == null) continue;
            byGroup.computeIfAbsent(gid, k -> new ArrayList()).add(situation);
        }
        ArrayList<Entry> arrayList = new ArrayList<Entry>();
        HashSet<String> hashSet = new HashSet<String>();
        for (BoryaPhraseManager.Situation situation : match) {
            String gid = this.groupIdByKey.get(situation.key());
            if (gid == null) {
                arrayList.add(new Entry(false, null, null, 0, false, situation));
                continue;
            }
            if (!hashSet.add(gid)) continue;
            List<BoryaPhraseManager.Situation> members = byGroup.get(gid);
            boolean changed = false;
            for (BoryaPhraseManager.Situation m : members) {
                changed |= BoryaPhraseManager.hasChanges(m.key());
            }
            arrayList.add(new Entry(true, gid, this.groupLabels.get(gid), members.size(), changed, null));
            if (!searching && !this.expanded.contains(gid)) continue;
            for (BoryaPhraseManager.Situation m : members) {
                arrayList.add(new Entry(false, gid, null, 0, false, m));
            }
        }
        this.entries = arrayList;
    }

    private void buildPhraseGroups() {
        List<BoryaPhraseManager.PhraseRow> rows = BoryaPhraseManager.phrasesOf(this.openKey);
        this.phraseTotal = rows.size();
        HashMap<String, Integer> index = new HashMap<String, Integer>();
        ArrayList<PGroup> out = new ArrayList<PGroup>();
        for (BoryaPhraseManager.PhraseRow r : rows) {
            if (r.status == BoryaPhraseManager.Status.ADDED || r.orig == null) {
                out.add(new PGroup(r, 1));
                continue;
            }
            Integer at = (Integer)index.get(r.orig);
            if (at == null) {
                index.put(r.orig, out.size());
                out.add(new PGroup(r, 1));
                continue;
            }
            PGroup g = (PGroup)out.get(at);
            out.set(at, new PGroup(g.row(), g.count() + 1));
        }
        this.phraseGroups = out;
    }

    private int rowCount() {
        return switch (this.mode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (this.level == 0) {
                    yield this.entries.size();
                }
                yield this.phraseGroups.size();
            }
            case 1 -> this.triggers.size();
            case 2 -> this.banWords.size();
        };
    }

    private int listBottom() {
        return this.height - 98;
    }

    private int visibleRows() {
        return Math.max(0, (this.listBottom() - 76 - 2) / 22);
    }

    private int maxScroll() {
        return Math.max(0, this.rowCount() - this.visibleRows());
    }

    private void ensureSelectedVisible() {
        int visible = this.visibleRows();
        if (this.selected < this.scroll) {
            this.scroll = this.selected;
        } else if (visible>0 && this.selected >= this.scroll + visible) {
            this.scroll = this.selected - visible + 1;
        }
        this.scroll = Math.max(0, Math.min(this.scroll, this.maxScroll()));
    }

    private BoryaPhraseManager.PhraseRow selectedPhrase() {
        if (this.mode != Mode.PHRASES || this.level != 1 || this.selected < 0 || this.selected >= this.phraseGroups.size()) {
            return null;
        }
        return this.phraseGroups.get(this.selected).row();
    }

    private Entry selectedEntry() {
        if (this.mode != Mode.PHRASES || this.level != 0 || this.selected < 0 || this.selected >= this.entries.size()) {
            return null;
        }
        return this.entries.get(this.selected);
    }

    private BoryaPhraseManager.Trigger selectedTrigger() {
        if (this.mode != Mode.TRIGGERS || this.selected < 0 || this.selected >= this.triggers.size()) {
            return null;
        }
        return this.triggers.get(this.selected);
    }

    private void fillFieldsFromSelection() {
        BoryaPhraseManager.Trigger t;
        if (this.mode == Mode.PHRASES && this.level == 1 && this.field1 != null) {
            BoryaPhraseManager.PhraseRow r = this.selectedPhrase();
            this.field1.setValue(r == null ? "" : r.text);
            this.field1.moveCursorToStart(false);
        } else if (this.mode == Mode.TRIGGERS && (t = this.selectedTrigger()) != null && this.field1 != null && this.field2 != null) {
            this.field1.setValue(String.join((CharSequence)", ", t.words));
            this.field2.setValue(String.join((CharSequence)" | ", t.replies));
            this.field1.moveCursorToStart(false);
            this.field2.moveCursorToStart(false);
            for (int i = 0; i < BoryaPhraseManager.VOICES.length; ++i) {
                if (!BoryaPhraseManager.VOICES[i].equals(t.voice)) continue;
                this.voiceIndex = i;
            }
            if (this.row2.length > 0) {
                this.row2[0].setMessage((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)("\u0413\u043e\u043b\u043e\u0441: " + BoryaPhraseManager.VOICES[this.voiceIndex])));
            }
        }
    }

    private void updateButtons() {
        if (this.mode == Mode.PHRASES && this.level == 1 && this.row1.length >= 3) {
            boolean has;
            BoryaPhraseManager.PhraseRow r = this.selectedPhrase();
            this.row1[0].active = has = r != null;
            this.row1[1].active = has;
            this.row1[2].active = has && r.status != BoryaPhraseManager.Status.ADDED;
            String label = "\u0423\u0431\u0440\u0430\u0442\u044c";
            if (has && r.status == BoryaPhraseManager.Status.REMOVED) {
                label = "\u0412\u0435\u0440\u043d\u0443\u0442\u044c";
            } else if (has && r.status == BoryaPhraseManager.Status.ADDED) {
                label = "\u0423\u0434\u0430\u043b\u0438\u0442\u044c";
            }
            this.row1[1].setMessage((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)label));
        } else if (this.mode == Mode.PHRASES && this.level == 0 && this.row1.length >= 1) {
            Entry e = this.selectedEntry();
            this.row1[0].active = e != null;
            this.row1[0].setMessage((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)(e != null && e.header() ? "\u0420\u0430\u0441\u043a\u0440\u044b\u0442\u044c / \u0441\u0432\u0435\u0440\u043d\u0443\u0442\u044c" : "\u041e\u0442\u043a\u0440\u044b\u0442\u044c \u0441\u0438\u0442\u0443\u0430\u0446\u0438\u044e")));
        } else if (this.mode == Mode.TRIGGERS && this.row1.length >= 4) {
            boolean has;
            this.row1[1].active = has = this.selectedTrigger() != null;
            this.row1[2].active = has;
            this.row1[3].active = has;
        } else if (this.mode == Mode.FILTER && this.row1.length >= 3) {
            this.row1[1].active = this.selected >= 0;
            this.row1[2].setMessage((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)this.filterLabel()));
        }
    }

    private String filterLabel() {
        return "\u0424\u0438\u043b\u044c\u0442\u0440: " + (BoryaPhraseManager.isBanEnabled() ? "\u0412\u041a\u041b" : "\u0412\u042b\u041a\u041b");
    }

    private void toggleGroup(String gid) {
        if (!this.expanded.remove(gid)) {
            this.expanded.add(gid);
        }
        this.rebuildRows();
        this.updateButtons();
    }

    private void openSelected() {
        Entry e = this.selectedEntry();
        if (e == null) {
            this.setStatus("\u0412\u044b\u0431\u0435\u0440\u0438 \u0441\u0438\u0442\u0443\u0430\u0446\u0438\u044e \u0438\u043b\u0438 \u043f\u0430\u043f\u043a\u0443 \u0432 \u0441\u043f\u0438\u0441\u043a\u0435", -16264);
            return;
        }
        if (e.header()) {
            this.toggleGroup(e.groupId());
            return;
        }
        this.openKey = e.s().key();
        this.level = 1;
        this.selected = -1;
        this.scroll = 0;
        this.status = "";
        this.rebuildWidgets();
    }

    private void backToList() {
        this.level = 0;
        this.openKey = null;
        this.selected = -1;
        this.scroll = 0;
        this.status = "";
        this.rebuildWidgets();
    }

    private void saveEdit() {
        String err;
        BoryaPhraseManager.PhraseRow r = this.selectedPhrase();
        if (r == null) {
            this.setStatus("\u0421\u043d\u0430\u0447\u0430\u043b\u0430 \u0432\u044b\u0431\u0435\u0440\u0438 \u0444\u0440\u0430\u0437\u0443 \u0432 \u0441\u043f\u0438\u0441\u043a\u0435", -16264);
            return;
        }
        String text = this.field1.getValue();
        String string = err = r.status == BoryaPhraseManager.Status.ADDED ? BoryaPhraseManager.editAdded(this.openKey, r.addedIndex, text) : BoryaPhraseManager.setEdit(this.openKey, r.orig, text);
        if (err != null) {
            this.setStatus(err, -31355);
            return;
        }
        this.rebuildRows();
        this.updateButtons();
        this.setStatus("\u0424\u0440\u0430\u0437\u0430 \u0441\u043e\u0445\u0440\u0430\u043d\u0435\u043d\u0430 (\u0443 \u043e\u0434\u0438\u043d\u0430\u043a\u043e\u0432\u044b\u0445 \u2014 \u0441\u0440\u0430\u0437\u0443 \u0443 \u0432\u0441\u0435\u0445). \u041f\u0440\u0438\u043c\u0435\u043d\u0438\u0442\u0441\u044f \u043f\u0440\u0438 \u0432\u044b\u0445\u043e\u0434\u0435 \u0438\u043b\u0438 \u043f\u043e \u00ab\u041f\u0440\u0438\u043c\u0435\u043d\u0438\u0442\u044c\u00bb", 0xfff6d783);
    }

    private void toggleRemove() {
        BoryaPhraseManager.PhraseRow r = this.selectedPhrase();
        if (r == null) {
            return;
        }
        if (r.status == BoryaPhraseManager.Status.ADDED) {
            BoryaPhraseManager.removeAdded(this.openKey, r.addedIndex);
            this.selected = -1;
            this.rebuildRows();
            this.fillFieldsFromSelection();
            this.updateButtons();
            this.setStatus("\u0421\u0432\u043e\u044f \u0444\u0440\u0430\u0437\u0430 \u0443\u0434\u0430\u043b\u0435\u043d\u0430", 0xfff6d783);
            return;
        }
        if (r.status == BoryaPhraseManager.Status.BANNED) {
            this.setStatus("\u0424\u0440\u0430\u0437\u0430 \u0441\u043a\u0440\u044b\u0442\u0430 \u0444\u0438\u043b\u044c\u0442\u0440\u043e\u043c \u0441\u043b\u043e\u0432 \u2014 \u0441\u043c\u043e\u0442\u0440\u0438 \u0432\u043a\u043b\u0430\u0434\u043a\u0443 \u00ab\u0424\u0438\u043b\u044c\u0442\u0440\u00bb", -16264);
            return;
        }
        boolean wasRemoved = r.status == BoryaPhraseManager.Status.REMOVED;
        BoryaPhraseManager.toggleRemoved(this.openKey, r.orig);
        this.rebuildRows();
        this.updateButtons();
        this.setStatus(wasRemoved ? "\u0424\u0440\u0430\u0437\u0430 \u0432\u043e\u0437\u0432\u0440\u0430\u0449\u0435\u043d\u0430" : "\u0424\u0440\u0430\u0437\u0430 \u0443\u0431\u0440\u0430\u043d\u0430 \u2014 \u0411\u043e\u0440\u044f \u0435\u0451 \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u0441\u043a\u0430\u0436\u0435\u0442", 0xfff6d783);
    }

    private void resetPhrase() {
        BoryaPhraseManager.PhraseRow r = this.selectedPhrase();
        if (r == null || r.orig == null) {
            return;
        }
        BoryaPhraseManager.resetPhrase(this.openKey, r.orig);
        this.rebuildRows();
        this.fillFieldsFromSelection();
        this.updateButtons();
        this.setStatus("\u0412\u043e\u0437\u0432\u0440\u0430\u0449\u0435\u043d\u0430 \u043e\u0440\u0438\u0433\u0438\u043d\u0430\u043b\u044c\u043d\u0430\u044f \u0444\u0440\u0430\u0437\u0430", 0xfff6d783);
    }

    private void newPhrase() {
        String err = BoryaPhraseManager.addPhrase(this.openKey, this.field1.getValue());
        if (err != null) {
            this.setStatus(err, -31355);
            return;
        }
        this.rebuildRows();
        this.selected = this.rowCount() - 1;
        this.ensureSelectedVisible();
        this.fillFieldsFromSelection();
        this.updateButtons();
        this.setStatus("\u041d\u043e\u0432\u0430\u044f \u0444\u0440\u0430\u0437\u0430 \u0434\u043e\u0431\u0430\u0432\u043b\u0435\u043d\u0430 \u0432 \u044d\u0442\u0443 \u0441\u0438\u0442\u0443\u0430\u0446\u0438\u044e", 0xfff6d783);
    }

    private void sayPhrase() {
        BoryaPhraseManager.Situation s;
        String voice;
        String err;
        String text = this.field1 == null ? "" : this.field1.getValue();
        BoryaPhraseManager.PhraseRow r = this.selectedPhrase();
        if (text.isBlank() && r != null) {
            text = r.text;
        }
        if ((err = BoryaPhraseManager.sayNow(text, voice = (s = BoryaPhraseManager.situation(this.openKey)) == null ? "\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e" : s.voice())) != null) {
            this.setStatus(err, -16264);
        } else {
            this.setStatus("\u0411\u043e\u0440\u044f \u0441\u043a\u0430\u0436\u0435\u0442 \u044d\u0442\u043e, \u0435\u0441\u043b\u0438 \u043e\u043d \u0440\u044f\u0434\u043e\u043c (\u0434\u043e 32 \u0431\u043b\u043e\u043a\u043e\u0432)", 0xfff1e8d9);
        }
    }

    private void applyNow() {
        BoryaPhraseManager.reloadLines();
        this.setStatus("\u0424\u0440\u0430\u0437\u044b \u043f\u0435\u0440\u0435\u0447\u0438\u0442\u0430\u043d\u044b \u2014 \u043f\u0440\u0430\u0432\u043a\u0438 \u0434\u0435\u0439\u0441\u0442\u0432\u0443\u044e\u0442", 0xfff6d783);
    }

    private void triggerAdd() {
        String err = BoryaPhraseManager.saveTrigger(-1, this.field1.getValue(), this.field2.getValue(), BoryaPhraseManager.VOICES[this.voiceIndex], true);
        if (err != null) {
            this.setStatus(err, -31355);
            return;
        }
        this.rebuildRows();
        this.selected = this.rowCount() - 1;
        this.ensureSelectedVisible();
        this.updateButtons();
        this.setStatus("\u0422\u0440\u0438\u0433\u0433\u0435\u0440 \u0434\u043e\u0431\u0430\u0432\u043b\u0435\u043d. \u041d\u0430\u043f\u0438\u0448\u0438 \u0441\u043b\u043e\u0432\u043e \u0432 \u0447\u0430\u0442\u0435 \u0438\u0433\u0440\u044b!", 0xfff6d783);
    }

    private void triggerSave() {
        BoryaPhraseManager.Trigger t = this.selectedTrigger();
        if (t == null) {
            this.setStatus("\u0412\u044b\u0431\u0435\u0440\u0438 \u0442\u0440\u0438\u0433\u0433\u0435\u0440 \u0432 \u0441\u043f\u0438\u0441\u043a\u0435", -16264);
            return;
        }
        String err = BoryaPhraseManager.saveTrigger(this.selected, this.field1.getValue(), this.field2.getValue(), BoryaPhraseManager.VOICES[this.voiceIndex], t.enabled);
        if (err != null) {
            this.setStatus(err, -31355);
            return;
        }
        this.rebuildRows();
        this.updateButtons();
        this.setStatus("\u0422\u0440\u0438\u0433\u0433\u0435\u0440 \u0441\u043e\u0445\u0440\u0430\u043d\u0451\u043d", 0xfff6d783);
    }

    private void triggerToggle() {
        BoryaPhraseManager.Trigger t = this.selectedTrigger();
        if (t == null) {
            return;
        }
        BoryaPhraseManager.setTriggerEnabled(this.selected, !t.enabled);
        this.rebuildRows();
        this.updateButtons();
        this.setStatus(t.enabled ? "\u0422\u0440\u0438\u0433\u0433\u0435\u0440 \u0432\u043a\u043b\u044e\u0447\u0451\u043d" : "\u0422\u0440\u0438\u0433\u0433\u0435\u0440 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d", 0xfff6d783);
    }

    private void triggerDelete() {
        if (this.selectedTrigger() == null) {
            return;
        }
        BoryaPhraseManager.removeTrigger(this.selected);
        this.selected = -1;
        this.rebuildRows();
        this.field1.setValue("");
        this.field2.setValue("");
        this.updateButtons();
        this.setStatus("\u0422\u0440\u0438\u0433\u0433\u0435\u0440 \u0443\u0434\u0430\u043b\u0451\u043d", 0xfff6d783);
    }

    private void triggerVoice() {
        this.voiceIndex = (this.voiceIndex + 1) % BoryaPhraseManager.VOICES.length;
        this.row2[0].setMessage((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)("\u0413\u043e\u043b\u043e\u0441: " + BoryaPhraseManager.VOICES[this.voiceIndex])));
    }

    private void triggerTest() {
        List<String> replies = BoryaPhraseManager.splitReplies(this.field2.getValue());
        if (replies.isEmpty()) {
            this.setStatus("\u0412\u043f\u0438\u0448\u0438 \u043e\u0442\u0432\u0435\u0442, \u0447\u0442\u043e\u0431\u044b \u043f\u0440\u043e\u0432\u0435\u0440\u0438\u0442\u044c", -16264);
            return;
        }
        String err = BoryaPhraseManager.sayNow(replies.get(0), BoryaPhraseManager.VOICES[this.voiceIndex]);
        if (err != null) {
            this.setStatus(err, -16264);
        } else {
            this.setStatus("\u0411\u043e\u0440\u044f \u0441\u043a\u0430\u0436\u0435\u0442 \u044d\u0442\u043e, \u0435\u0441\u043b\u0438 \u043e\u043d \u0440\u044f\u0434\u043e\u043c (\u0434\u043e 32 \u0431\u043b\u043e\u043a\u043e\u0432)", 0xfff1e8d9);
        }
    }

    private void triggerClear() {
        this.selected = -1;
        this.field1.setValue("");
        this.field2.setValue("");
        this.updateButtons();
    }

    private void banAdd() {
        String err = BoryaPhraseManager.addBanWord(this.field1.getValue());
        if (err != null) {
            this.setStatus(err, -31355);
            return;
        }
        this.field1.setValue("");
        this.rebuildRows();
        this.setStatus("\u0421\u043b\u043e\u0432\u043e \u0434\u043e\u0431\u0430\u0432\u043b\u0435\u043d\u043e. \u041d\u0435 \u0437\u0430\u0431\u0443\u0434\u044c \u0432\u043a\u043b\u044e\u0447\u0438\u0442\u044c \u0444\u0438\u043b\u044c\u0442\u0440 \u0438 \u043d\u0430\u0436\u0430\u0442\u044c \u00ab\u041f\u0440\u0438\u043c\u0435\u043d\u0438\u0442\u044c \u0441\u0435\u0439\u0447\u0430\u0441\u00bb", 0xfff6d783);
    }

    private void banRemove() {
        if (this.selected < 0 || this.selected >= this.banWords.size()) {
            this.setStatus("\u0412\u044b\u0431\u0435\u0440\u0438 \u0441\u043b\u043e\u0432\u043e \u0432 \u0441\u043f\u0438\u0441\u043a\u0435", -16264);
            return;
        }
        BoryaPhraseManager.removeBanWord(this.selected);
        this.selected = -1;
        this.rebuildRows();
        this.updateButtons();
        this.setStatus("\u0421\u043b\u043e\u0432\u043e \u0443\u0434\u0430\u043b\u0435\u043d\u043e \u0438\u0437 \u0444\u0438\u043b\u044c\u0442\u0440\u0430", 0xfff6d783);
    }

    private void banToggle() {
        BoryaPhraseManager.setBanEnabled(!BoryaPhraseManager.isBanEnabled());
        this.updateButtons();
        this.setStatus(BoryaPhraseManager.isBanEnabled() ? "\u0424\u0438\u043b\u044c\u0442\u0440 \u0432\u043a\u043b\u044e\u0447\u0451\u043d: \u0444\u0440\u0430\u0437\u044b \u0441 \u044d\u0442\u0438\u043c\u0438 \u0441\u043b\u043e\u0432\u0430\u043c\u0438 \u0443\u0431\u0440\u0430\u043d\u044b" : "\u0424\u0438\u043b\u044c\u0442\u0440 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d", 0xfff6d783);
    }

    private String statusTag(BoryaPhraseManager.Status st) {
        return switch (st) {
            default -> throw new MatchException(null, null);
            case BoryaPhraseManager.Status.ORIGINAL -> "\u043e\u0440\u0438\u0433\u0438\u043d\u0430\u043b";
            case BoryaPhraseManager.Status.EDITED -> "\u0438\u0437\u043c\u0435\u043d\u0435\u043d\u0430";
            case BoryaPhraseManager.Status.REMOVED -> "\u0443\u0431\u0440\u0430\u043d\u0430";
            case BoryaPhraseManager.Status.BANNED -> "\u0444\u0438\u043b\u044c\u0442\u0440";
            case BoryaPhraseManager.Status.ADDED -> "\u0441\u0432\u043e\u044f";
        };
    }

    private int statusColorOf(BoryaPhraseManager.Status st) {
        return switch (st) {
            default -> throw new MatchException(null, null);
            case BoryaPhraseManager.Status.ORIGINAL -> 0xfff1e8d9;
            case BoryaPhraseManager.Status.EDITED -> 0xfff6d783;
            case BoryaPhraseManager.Status.REMOVED, BoryaPhraseManager.Status.BANNED -> -31355;
            case BoryaPhraseManager.Status.ADDED -> 0xffd8a84d;
        };
    }

    private String subtitle() {
        return switch (this.mode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (this.level == 0) {
                    yield "\u0421\u0438\u0442\u0443\u0430\u0446\u0438\u0438 \u0411\u043e\u0440\u0438, \u0441\u043e\u0431\u0440\u0430\u043d\u043d\u044b\u0435 \u0432 \u043f\u0430\u043f\u043a\u0438 \u00b7 \u0447\u0438\u0441\u043b\u043e \u0441\u043f\u0440\u0430\u0432\u0430 \u2014 \u0441\u043a\u043e\u043b\u044c\u043a\u043e \u0442\u0430\u043c \u0441\u0438\u0442\u0443\u0430\u0446\u0438\u0439/\u0444\u0440\u0430\u0437";
                }
                BoryaPhraseManager.Situation s = BoryaPhraseManager.situation(this.openKey);
                String title = s == null ? this.openKey : s.title();
                int dups = this.phraseTotal - this.phraseGroups.size();
                yield "\u0421\u0438\u0442\u0443\u0430\u0446\u0438\u0438  \u203a  " + title + "  \u00b7  \u0444\u0440\u0430\u0437: " + this.phraseTotal + (String)(dups > 0 ? " (\u043e\u0434\u0438\u043d\u0430\u043a\u043e\u0432\u044b\u0445 \u043e\u0431\u044a\u0435\u0434\u0438\u043d\u0435\u043d\u043e: " + dups + ")" : "");
            }
            case 1 -> "\u0421\u043b\u043e\u0432\u043e \u0432 \u0447\u0430\u0442\u0435 \u2192 \u043e\u0442\u0432\u0435\u0442 \u0411\u043e\u0440\u0438. \u00ab\u043f\u0440\u0438\u0432*\u00bb \u043b\u043e\u0432\u0438\u0442 \u00ab\u043f\u0440\u0438\u0432\u0435\u0442\u00bb, \u00ab\u043f\u0440\u0438\u0432\u0435\u0442\u0438\u043a\u00bb";
            case 2 -> "\u0421\u043b\u043e\u0432\u0430-\u00ab\u043c\u0443\u0440\u00bb: \u0444\u0440\u0430\u0437\u044b, \u0433\u0434\u0435 \u0441\u043b\u043e\u0432\u043e \u043d\u0430\u0447\u0438\u043d\u0430\u0435\u0442\u0441\u044f \u0442\u0430\u043a, \u0411\u043e\u0440\u044f \u043d\u0435 \u0441\u043a\u0430\u0436\u0435\u0442";
        };
    }

    private int drawPill(net.minecraft.client.gui.GuiGraphicsExtractor context, int right, int rowY, String text, int color) {
        int w = this.font.width(text) + 8;
        int x = right - w;
        net.donila.friend.client.BoryaUi.panel(context, x, rowY + 3, right, rowY + 22 - 5, color & 0xFFFFFF | 0x33000000, color & 0xFFFFFF | 0x88000000);
        context.text(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)text), x + 4, rowY + 6, color);
        return x - 4;
    }

    private void drawRow(net.minecraft.client.gui.GuiGraphicsExtractor context, int i, int left, int right, int rowY, boolean isSelected) {
        Object text;
        int textX = left + 12;
        int pillRight = right - 10;
        int textColor = isSelected ? 0xfff8ead8 : 0xfff1e8d9;
        switch (this.mode.ordinal()) {
            case 0: {
                if (this.level == 0) {
                    Entry e = this.entries.get(i);
                    if (e.header()) {
                        boolean open = !this.searchText.isBlank() || this.expanded.contains(e.groupId());
                        context.text(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)(open ? "-" : "+")), textX, rowY + 7, 0xffd8a84d);
                        text = e.label();
                        textX += 14;
                        textColor = -5720;
                        pillRight = this.drawPill(context, pillRight, rowY, String.valueOf(e.count()), 0xfff1e8d9);
                        if (!e.changed()) break;
                        pillRight = this.drawPill(context, pillRight, rowY, "\u0435\u0441\u0442\u044c \u043f\u0440\u0430\u0432\u043a\u0438", 0xfff6d783);
                        break;
                    }
                    text = this.shortTitle(e);
                    if (e.groupId() != null) {
                        textX += 22;
                    }
                    pillRight = this.drawPill(context, pillRight, rowY, String.valueOf(e.s().count()), 0xfff1e8d9);
                    if (!BoryaPhraseManager.hasChanges(e.s().key())) break;
                    pillRight = this.drawPill(context, pillRight, rowY, "\u0438\u0437\u043c\u0435\u043d\u0435\u043d\u043e", 0xfff6d783);
                    break;
                }
                PGroup g = this.phraseGroups.get(i);
                BoryaPhraseManager.Status st = g.row().status;
                text = g.row().text;
                if (st == BoryaPhraseManager.Status.REMOVED || st == BoryaPhraseManager.Status.BANNED) {
                    textColor = 0xffb49a7e;
                }
                pillRight = this.drawPill(context, pillRight, rowY, this.statusTag(st), this.statusColorOf(st));
                if (g.count() <= 1) break;
                pillRight = this.drawPill(context, pillRight, rowY, "\u00d7" + g.count(), -16264);
                break;
            }
            case 1: {
                BoryaPhraseManager.Trigger t = this.triggers.get(i);
                String first = t.replies.isEmpty() ? "" : t.replies.get(0);
                text = String.join((CharSequence)", ", t.words) + "  \u2192  " + first + (t.replies.size() > 1 ? " \u2026" : "");
                pillRight = this.drawPill(context, pillRight, rowY, t.enabled ? "\u0432\u043a\u043b" : "\u0432\u044b\u043a\u043b", t.enabled ? 0xfff6d783 : -31355);
                break;
            }
            default: {
                text = this.banWords.get(i);
            }
        }
        String trimmed = this.font.plainSubstrByWidth((String)text, Math.max(20, pillRight - textX - 4));
        context.text(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)trimmed), textX, rowY + 7, textColor);
    }

    /*
     * Exception decompiling
     */
    public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        String headRight = "";
        String string;
        this.extractBackground(context, mouseX, mouseY, delta);
        context.fill(0,0,this.width,this.height,0xff171310);
        net.donila.friend.client.BoryaUi.panel(context, 16, 4, width-16, 33, 0xff292119, 0xff795b39);
        int margin = 16;
        context.centeredText(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0424\u0420\u0410\u0417\u042b \u0411\u041e\u0420\u0418"), this.width / 2, 10, 0xfffff9ed);
        context.centeredText(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)this.font.plainSubstrByWidth(this.subtitle(), this.width - 32)), this.width / 2, 22, 0xfff1e8d9);
        int left = margin;
        int right = this.width - margin;
        int bottom = this.listBottom();
        net.donila.friend.client.BoryaUi.panel(context, left, 58, right, 70, 0xff201c16, 0xff866832);
        switch (this.mode.ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                if (this.level == 0) {
                    string = "\u0421\u0438\u0442\u0443\u0430\u0446\u0438\u044f";
                    break;
                }
                string = "\u0424\u0440\u0430\u0437\u0430  (\u0434\u0432\u043e\u0439\u043d\u044b\u0435 \u0438 \u043e\u0434\u0438\u043d\u0430\u043a\u043e\u0432\u044b\u0435 \u043e\u0431\u044a\u0435\u0434\u0438\u043d\u0435\u043d\u044b)";
                break;
            }
            case 1: {
                string = "\u0421\u043b\u043e\u0432\u0430 \u0432 \u0447\u0430\u0442\u0435  \u2192  \u043e\u0442\u0432\u0435\u0442";
                break;
            }
            case 2: {
                string = "\u0417\u0430\u043f\u0440\u0435\u0449\u0451\u043d\u043d\u044b\u0435 \u0441\u043b\u043e\u0432\u0430";
            }
        }
        String head = string;
        context.text(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)head), left + 12, 60, 0xffcfb99d);
        switch (this.mode.ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                if (this.level == 0) {
                    headRight = "\u0441\u0438\u0442\u0443\u0430\u0446\u0438\u0439";
                    break;
                }
                headRight = "\u0441\u0442\u0430\u0442\u0443\u0441";
                break;
            }
            case 1: {
                headRight = "\u0441\u043e\u0441\u0442\u043e\u044f\u043d\u0438\u0435";
                break;
            }
            case 2: {
                headRight = "";
            }
        }
        if (!headRight.isEmpty()) {
            context.text(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)headRight), right - 10 - this.font.width(headRight), 60, 0xffcfb99d);
        }
        net.donila.friend.client.BoryaUi.panel(context, left, 73, right, bottom, 0xff241e19, 0xff866832);
        int count = this.rowCount();
        if (count == 0) {
            String string3;
            switch (this.mode.ordinal()) {
                default: {
                    throw new MatchException(null, null);
                }
                case 0: {
                    if (this.level == 0) {
                        string3 = "\u041d\u0438\u0447\u0435\u0433\u043e \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d\u043e";
                        break;
                    }
                    string3 = "\u0412 \u044d\u0442\u043e\u0439 \u0441\u0438\u0442\u0443\u0430\u0446\u0438\u0438 \u043d\u0435\u0442 \u0444\u0440\u0430\u0437";
                    break;
                }
                case 1: {
                    string3 = "\u0422\u0440\u0438\u0433\u0433\u0435\u0440\u043e\u0432 \u043f\u043e\u043a\u0430 \u043d\u0435\u0442 \u2014 \u0441\u043e\u0437\u0434\u0430\u0439 \u043f\u0435\u0440\u0432\u044b\u0439 \u0432\u043d\u0438\u0437\u0443";
                    break;
                }
                case 2: {
                    string3 = "\u0421\u043b\u043e\u0432 \u043d\u0435\u0442 \u2014 \u0434\u043e\u0431\u0430\u0432\u044c, \u043d\u0430\u043f\u0440\u0438\u043c\u0435\u0440 \u00ab\u043c\u0443\u0440\u00bb";
                }
            }
            String empty = string3;
            context.centeredText(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)empty), this.width / 2, 70 + (bottom - 70) / 2 - 4, 0xfff1e8d9);
        }
        int visible = this.visibleRows();
        int end = Math.min(count, this.scroll + visible);
        for (int i = this.scroll; i < end; ++i) {
            boolean header;
            int rowY = 76 + (i - this.scroll) * 22;
            int rowBottom = rowY + 22 - 2;
            boolean isSelected = i == this.selected;
            boolean hovered = mouseX >= left + 3 && mouseX <= right - 3 && mouseY >= rowY && mouseY <= rowBottom;
            boolean bl = header = this.mode == Mode.PHRASES && this.level == 0 && this.entries.get(i).header();
            if (isSelected) {
                net.donila.friend.client.BoryaUi.panel(context, left + 3, rowY, right - 3, rowBottom, 0xff483420, 0xff483420);
                edge.select(context,i,left+3,rowY,right-3,rowBottom);
            } else if (header) {
                net.donila.friend.client.BoryaUi.panel(context, left + 3, rowY, right - 3, rowBottom, hovered ? 0xff392c20 : 0xff30251b, 0xff795b39);
            } else if (hovered) {
                net.donila.friend.client.BoryaUi.panel(context, left + 3, rowY, right - 3, rowBottom, 0xff392c20, 0xff795b39);
            } else if (i % 2 == 1) {
                net.donila.friend.client.BoryaUi.panel(context, left + 3, rowY, right - 3, rowBottom, 0xff2a231c, 0xff795b39);
            }
            this.drawRow(context, i, left, right, rowY, isSelected);
        }
        edge.draw(context,left,73,right,bottom,count,visible,scroll);
        context.centeredText(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)this.font.plainSubstrByWidth(this.status, this.width - 32)), this.width / 2, this.height - 92, this.statusColor);
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    private void selectIndex(int index) {
        this.selected = index;
        this.ensureSelectedVisible();
        this.fillFieldsFromSelection();
        this.updateButtons();
    }

    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean repeatedClick) {
      double mouseX = event.x();
      double mouseY = event.y();
      int button = net.donila.friend.client.BoryaMouseButtons.screenButton(event);

        if (super.mouseClicked(event, repeatedClick)) return true;
        if(button==0&&mouseX>=width-19&&mouseX<=width-15&&mouseY>=73&&mouseY<listBottom()){edgeDragging=true;scroll=edge.scrollAt(mouseY,73,listBottom(),rowCount(),visibleRows());return true;}
        int index;
        if (button == 0 && mouseX >= 18.0 && mouseX <= (double)(this.width - 18) && mouseY >= 76.0 && mouseY < (double)this.listBottom() && (index = this.scroll + (int)((mouseY - 76.0) / 22.0)) >= 0 && index < this.rowCount()) {
            long now = System.currentTimeMillis();
            boolean doubleClick = index == this.lastClickIndex && now - this.lastClickTime < 400L;
            this.lastClickIndex = index;
            this.lastClickTime = now;
            if (this.mode == Mode.PHRASES && this.level == 0 && this.entries.get(index).header()) {
                this.selectIndex(index);
                this.toggleGroup(this.entries.get(index).groupId());
                this.lastClickIndex = -1;
                return true;
            }
            this.selectIndex(index);
            if (doubleClick && this.mode == Mode.PHRASES && this.level == 0) {
                this.openSelected();
            }
            return true;
        }
        return false;
    }

    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
      double x = event.x();
      double y = event.y();
      int button = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(button==0&&edgeDragging){scroll=edge.scrollAt(y,73,listBottom(),rowCount(),visibleRows());return true;}return super.mouseDragged(event, dx, dy);}
    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
      double x = event.x();
      double y = event.y();
      int button = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(button==0&&edgeDragging){edgeDragging=false;return true;}return super.mouseReleased(event);}

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.maxScroll() > 0) {
            this.scroll = Math.max(0, Math.min(this.scroll - (int)Math.signum(verticalAmount) * 2, this.maxScroll()));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
      int keyCode = event.key();
      int scanCode = event.keycode();
      int modifiers = event.modifiers();

        boolean typing;
        boolean enter = keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER;
        boolean bl = typing = this.field1 != null && this.field1.isFocused() || this.field2 != null && this.field2.isFocused();
        if (enter) {
            if (this.mode == Mode.PHRASES && this.level == 0) {
                if (this.selected >= 0) {
                    this.openSelected();
                    return true;
                }
            } else {
                if (this.mode == Mode.PHRASES) {
                    this.saveEdit();
                    return true;
                }
                if (this.mode == Mode.TRIGGERS) {
                    if (this.selectedTrigger() != null) {
                        this.triggerSave();
                    } else {
                        this.triggerAdd();
                    }
                    return true;
                }
                this.banAdd();
                return true;
            }
        }
        if (!typing || this.mode == Mode.PHRASES && this.level == 0) {
            if (keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_DOWN && this.rowCount() > 0) {
                this.selectIndex(Math.min(this.rowCount() - 1, this.selected + 1));
                return true;
            }
            if (keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_UP && this.rowCount() > 0) {
                this.selectIndex(Math.max(0, this.selected - 1));
                return true;
            }
        }
        return super.keyPressed(event);
    }

    public void onClose() {
        if (BoryaPhraseManager.isReloadNeeded()) {
            BoryaPhraseManager.reloadLines();
        }
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    static {
        KEY_NAMES.put("bed", "\u041a\u0440\u043e\u0432\u0430\u0442\u044c");
        KEY_NAMES.put("fight", "\u0414\u0440\u0430\u043a\u0430");
        KEY_NAMES.put("blocks", "\u0411\u043b\u043e\u043a\u0438");
        KEY_NAMES.put("flower", "\u0426\u0432\u0435\u0442\u044b");
        KEY_NAMES.put("ask", "\u0412\u043e\u043f\u0440\u043e\u0441\u044b");
        KEY_NAMES.put("angry", "\u0417\u043b\u043e\u0441\u0442\u044c");
        KEY_NAMES.put("hunger", "\u0413\u043e\u043b\u043e\u0434");
    }

    private static enum Mode {
        PHRASES,
        TRIGGERS,
        FILTER;

    }

    private record Entry(boolean header, String groupId, String label, int count, boolean changed, BoryaPhraseManager.Situation s) {
    }

    private record PGroup(BoryaPhraseManager.PhraseRow row, int count) {
    }
}

