/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_156
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package ru.tixyyy.boryaskineditor;

import java.nio.file.Path;
import java.util.List;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import ru.tixyyy.boryaskineditor.BoryaSoundManager;

public final class BoryaSoundScreen
extends class_437 {
    private static final int ROW = 22;
    private static final int TOP = 40;
    private static final int ACCENT = 0xffd8a84d;
    private static final int BORDER = 0xff866832;
    private final class_437 parent;
    private final List<BoryaSoundManager.Slot> slots = BoryaSoundManager.SLOTS;
    private class_342 pathField;
    private class_4185 resetButton;
    private int selected = 0;
    private final StudioStyle.Edge edge=new StudioStyle.Edge(); private int scroll = 0; private boolean edgeDragging;
    private String status = "\u0412\u044b\u0431\u0435\u0440\u0438\u0442\u0435 \u0441\u043b\u043e\u0442, \u0432\u0441\u0442\u0430\u0432\u044c\u0442\u0435 \u043f\u0443\u0442\u044c \u043a .ogg/.wav \u0438\u043b\u0438 \u043f\u0435\u0440\u0435\u0442\u0430\u0449\u0438\u0442\u0435 \u0444\u0430\u0439\u043b \u0432 \u043e\u043a\u043d\u043e";
    private int statusColor = 0xffcfb99d;

    public BoryaSoundScreen(class_437 parent) {
        super((class_2561)class_2561.method_43470((String)"\u0417\u0432\u0443\u043a\u0438 \u0411\u043e\u0440\u0438"));
        this.parent = parent;
    }

    protected void method_25426() {
        int margin = 16;
        int total = Math.max(120, this.field_22789 - margin * 2);
        int y1 = this.field_22790 - 52;
        int y2 = this.field_22790 - 28;
        int addW = Math.min(90, total / 3);
        this.pathField = new net.donila.friend.client.WarmWidgets.Field(this.field_22793, margin, y1, total - addW - 6, 20, (class_2561)class_2561.method_43470((String)"\u041f\u0443\u0442\u044c \u043a \u0437\u0432\u0443\u043a\u0443"));
        this.pathField.method_1880(1024);
        this.pathField.method_47404((class_2561)class_2561.method_43470((String)"\u041f\u0443\u0442\u044c \u043a .ogg \u0438\u043b\u0438 .wav"));
        this.method_37063(this.pathField);
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"\u0414\u043e\u0431\u0430\u0432\u0438\u0442\u044c"), b -> this.chooseOrImport()).method_46434(margin + total - addW, y1, addW, 20).method_46431());
        int w = (total - 18) / 4;
        int last = total - w * 3 - 18;
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"\u041f\u0440\u043e\u0441\u043b\u0443\u0448\u0430\u0442\u044c"), b -> this.handlePlay()).method_46434(margin, y2, w, 20).method_46431());
        this.resetButton = (class_4185)this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"\u0421\u0431\u0440\u043e\u0441\u0438\u0442\u044c"), b -> this.handleReset()).method_46434(margin + w + 6, y2, w, 20).method_46431());
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"\u041f\u0430\u043f\u043a\u0430"), b -> this.handleFolder()).method_46434(margin + (w + 6) * 2, y2, w, 20).method_46431());
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"\u041d\u0430\u0437\u0430\u0434"), b -> this.method_25419()).method_46434(margin + (w + 6) * 3, y2, last, 20).method_46431());
        this.ensureSelectedVisible();
        this.updateButtons();
    }

    private int listBottom() {
        return this.field_22790 - 76;
    }

    private int visibleRows() {
        return Math.max(1, (this.listBottom() - 40 - 4) / 22);
    }

    private int maxScroll() {
        return Math.max(0, this.slots.size() - this.visibleRows());
    }

    private void ensureSelectedVisible() {
        int visible = this.visibleRows();
        if (this.selected < this.scroll) {
            this.scroll = this.selected;
        } else if (this.selected >= this.scroll + visible) {
            this.scroll = this.selected - visible + 1;
        }
        this.scroll = Math.max(0, Math.min(this.scroll, this.maxScroll()));
    }

    private BoryaSoundManager.Slot current() {
        return this.slots.get(Math.max(0, Math.min(this.selected, this.slots.size() - 1)));
    }

    private void updateButtons() {
        if (this.resetButton != null) {
            this.resetButton.field_22763 = BoryaSoundManager.hasCustom(this.current());
        }
    }

    private void setStatus(String text, int color) {
        this.status = text;
        this.statusColor = color;
    }

    private void applyFile(Path path) {
        String error = BoryaSoundManager.importSound(this.current(), path);
        if (error == null) {
            this.setStatus("\u0423\u0441\u0442\u0430\u043d\u043e\u0432\u043b\u0435\u043d \u0441\u0432\u043e\u0439 \u0437\u0432\u0443\u043a: " + this.current().title(), 0xfff6d783);
            BoryaSoundManager.preview(this.current());
        } else {
            this.setStatus(error, -31355);
        }
        this.updateButtons();
    }

    private void chooseOrImport() {
        if (!pathField.method_1882().isBlank()) { handleAdd(); return; }
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            setStatus("Вставь путь к файлу или перетащи OGG, WAV или MP3.", 0xffffdb81);
            return;
        }
        var slot = this.current();
        javax.swing.SwingUtilities.invokeLater(() -> {
            var picker = new javax.swing.JFileChooser();
            picker.setDialogTitle("Выбери звук Бори");
            picker.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Аудио (OGG, WAV, MP3)", "ogg", "wav", "mp3"));
            var owner = new javax.swing.JDialog();
            owner.setAlwaysOnTop(true);
            try {
                if (picker.showOpenDialog(owner) != javax.swing.JFileChooser.APPROVE_OPTION) return;
                var path = picker.getSelectedFile().toPath();
                this.field_22787.execute(() -> {
                    if (this.field_22787.field_1755 != this || this.current() != slot) return;
                    applyFile(path);
                });
            } finally { owner.dispose(); }
        });
    }

    private void handleAdd() {
        String raw = this.pathField.method_1882().trim();
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            raw = raw.substring(1, raw.length() - 1).trim();
        }
        if (raw.isEmpty()) {
            this.setStatus("\u0412\u0441\u0442\u0430\u0432\u044c\u0442\u0435 \u043f\u0443\u0442\u044c \u043a .ogg \u0438\u043b\u0438 .wav \u0444\u0430\u0439\u043b\u0443", -16264);
            return;
        }
        try {
            this.applyFile(Path.of(raw, new String[0]));
            this.pathField.method_1852("");
        }
        catch (Exception e) {
            this.setStatus("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u0444\u0430\u0439\u043b \u043f\u043e \u0443\u043a\u0430\u0437\u0430\u043d\u043d\u043e\u043c\u0443 \u043f\u0443\u0442\u0438", -31355);
        }
    }

    private void handlePlay() {
        BoryaSoundManager.preview(this.current());
        this.setStatus("\u041f\u0440\u043e\u0438\u0433\u0440\u044b\u0432\u0430\u0435\u0442\u0441\u044f: " + this.current().title(), 0xfff1e8d9);
    }

    private void handleReset() {
        BoryaSoundManager.reset(this.current());
        this.updateButtons();
        this.setStatus("\u0412\u043e\u0437\u0432\u0440\u0430\u0449\u0451\u043d \u043e\u0440\u0438\u0433\u0438\u043d\u0430\u043b\u044c\u043d\u044b\u0439 \u0437\u0432\u0443\u043a: " + this.current().title(), 0xfff6d783);
    }

    private void handleFolder() {
        try {
            class_156.method_668().method_672(BoryaSoundManager.getSoundsDir().toFile());
            this.setStatus("\u041e\u0442\u043a\u0440\u044b\u0442\u0430 \u043f\u0430\u043f\u043a\u0430 \u0437\u0432\u0443\u043a\u043e\u0432", 0xfff1e8d9);
        }
        catch (Exception e) {
            this.setStatus("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u043f\u0430\u043f\u043a\u0443", -31355);
        }
    }

    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        this.method_25420(context, mouseX, mouseY, delta);
        context.method_25294(0,0,this.field_22789,this.field_22790,0xff171310);
        net.donila.friend.client.BoryaUi.panel(context, 16, 4, field_22789-16, 33, 0xff292119, 0xff795b39);
        int margin = 16;
        context.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)"\u0417\u0412\u0423\u041a\u0418 \u0411\u041e\u0420\u0418"), this.field_22789 / 2, 10, 0xfffff9ed);
        context.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)"\u0424\u043e\u0440\u043c\u0430\u0442: .ogg \u0438\u043b\u0438 .wav, \u043b\u0443\u0447\u0448\u0435 \u043c\u043e\u043d\u043e"), this.field_22789 / 2, 24, 0xfff1e8d9);
        int left = margin;
        int right = this.field_22789 - margin;
        int bottom = this.listBottom();
        net.donila.friend.client.BoryaUi.panel(context, left, 40, right, bottom, 0xff241e19, 0xff866832);
        int visible = this.visibleRows();
        int end = Math.min(this.slots.size(), this.scroll + visible);
        for (int i = this.scroll; i < end; ++i) {
            boolean hovered;
            BoryaSoundManager.Slot slot = this.slots.get(i);
            int rowY = 43 + (i - this.scroll) * 22;
            int rowBottom = rowY + 22 - 2;
            boolean isSelected = i == this.selected;
            boolean custom = BoryaSoundManager.hasCustom(slot);
            boolean bl = hovered = mouseX >= left + 3 && mouseX <= right - 3 && mouseY >= rowY && mouseY <= rowBottom;
            if (isSelected) {
                net.donila.friend.client.BoryaUi.panel(context, left + 3, rowY, right - 3, rowBottom, 0xff3d3020, 0xff3d3020);
                edge.select(context,i,left+3,rowY,right-3,rowBottom);
            } else if (hovered) {
                net.donila.friend.client.BoryaUi.panel(context, left + 3, rowY, right - 3, rowBottom, 0xff392c20, 0xff795b39);
            }
            context.method_27535(this.field_22793, (class_2561)class_2561.method_43470((String)slot.title()), left + 12, rowY + 7, isSelected ? 0xfff8ead8 : 0xfff1e8d9);
            String tag = custom ? "[\u0441\u0432\u043e\u0439 \u0437\u0432\u0443\u043a]" : "[\u043e\u0440\u0438\u0433\u0438\u043d\u0430\u043b]";
            int tagColor = custom ? 0xfff6d783 : 0xfff1e8d9;
            context.method_27535(this.field_22793, (class_2561)class_2561.method_43470((String)tag), right - 12 - this.field_22793.method_1727(tag), rowY + 7, tagColor);
        }
        edge.draw(context,left,40,right,bottom,slots.size(),visible,scroll);
        context.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)this.field_22793.method_27523(this.status, this.field_22789 - 32)), this.field_22789 / 2, this.field_22790 - 68, this.statusColor);
        super.method_25394(context, mouseX, mouseY, delta);
    }

    public boolean method_25402(net.minecraft.class_11909 event, boolean repeatedClick) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      int button = event.method_74245();

        if(button==0 && maxScroll()>0 && mouseX>=field_22789-20 && mouseX<field_22789-15 && mouseY>=40 && mouseY<listBottom()){edgeDragging=true;scroll=edge.scrollAt(mouseY,40,listBottom(),slots.size(),visibleRows());return true;}
        int index;
        if (button == 0 && mouseX >= 18.0 && mouseX <= (double)(this.field_22789 - 18) && mouseY >= 43.0 && mouseY < (double)this.listBottom() && (index = this.scroll + (int)((mouseY - 43.0) / 22.0)) >= 0 && index < this.slots.size()) {
            this.selected = index;
            this.updateButtons();
            this.setStatus("\u0412\u044b\u0431\u0440\u0430\u043d: " + this.current().title(), -3023637);
            return true;
        }
        return super.method_25402(event, repeatedClick);
    }

    public boolean method_25403(net.minecraft.class_11909 event, double dx, double dy) {
      double x = event.comp_4798();
      double y = event.comp_4799();
      int b = event.method_74245();
if(b==0&&edgeDragging){scroll=edge.scrollAt(y,40,listBottom(),slots.size(),visibleRows());return true;}return super.method_25403(event, dx, dy);}
    public boolean method_25406(net.minecraft.class_11909 event) {
      double x = event.comp_4798();
      double y = event.comp_4799();
      int b = event.method_74245();
if(b==0&&edgeDragging){edgeDragging=false;return true;}return super.method_25406(event);}
    public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.maxScroll() > 0) {
            this.scroll = Math.max(0, Math.min(this.scroll - (int)Math.signum(verticalAmount), this.maxScroll()));
            return true;
        }
        return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean method_25404(net.minecraft.class_11908 event) {
      int keyCode = event.comp_4795();
      int scanCode = event.comp_4796();
      int modifiers = event.comp_4797();

        if (this.pathField != null && this.pathField.method_25370()) {
            if (keyCode == 257 || keyCode == 335) {
                this.handleAdd();
                return true;
            }
            return super.method_25404(event);
        }
        if (keyCode == 264) {
            this.selected = (this.selected + 1) % this.slots.size();
            this.ensureSelectedVisible();
            this.updateButtons();
            return true;
        }
        if (keyCode == 265) {
            this.selected = (this.selected - 1 + this.slots.size()) % this.slots.size();
            this.ensureSelectedVisible();
            this.updateButtons();
            return true;
        }
        if (keyCode == 257 || keyCode == 335) {
            this.handlePlay();
            return true;
        }
        return super.method_25404(event);
    }

    public void method_29638(List<Path> paths) {
        if (!paths.isEmpty()) {
            this.applyFile(paths.get(0));
        }
    }

    public void method_25419() {
        if (this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
        }
    }
}

