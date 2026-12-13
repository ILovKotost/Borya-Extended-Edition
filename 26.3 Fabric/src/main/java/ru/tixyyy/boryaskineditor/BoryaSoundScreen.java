/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Util
 *  net.minecraft.network.chat.Component
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.client.gui.components.EditBox
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.screens.Screen
 */
package ru.tixyyy.boryaskineditor;

import java.nio.file.Path;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import ru.tixyyy.boryaskineditor.BoryaSoundManager;

public final class BoryaSoundScreen
extends net.minecraft.client.gui.screens.Screen {
    private static final int ROW = 22;
    private static final int TOP = 40;
    private static final int ACCENT = 0xffd8a84d;
    private static final int BORDER = 0xff866832;
    private final net.minecraft.client.gui.screens.Screen parent;
    private final List<BoryaSoundManager.Slot> slots = BoryaSoundManager.SLOTS;
    private net.minecraft.client.gui.components.EditBox pathField;
    private net.minecraft.client.gui.components.Button resetButton;
    private int selected = 0;
    private final StudioStyle.Edge edge=new StudioStyle.Edge(); private int scroll = 0; private boolean edgeDragging;
    private String status = "\u0412\u044b\u0431\u0435\u0440\u0438\u0442\u0435 \u0441\u043b\u043e\u0442, \u0432\u0441\u0442\u0430\u0432\u044c\u0442\u0435 \u043f\u0443\u0442\u044c \u043a .ogg/.wav \u0438\u043b\u0438 \u043f\u0435\u0440\u0435\u0442\u0430\u0449\u0438\u0442\u0435 \u0444\u0430\u0439\u043b \u0432 \u043e\u043a\u043d\u043e";
    private int statusColor = 0xffcfb99d;

    public BoryaSoundScreen(net.minecraft.client.gui.screens.Screen parent) {
        super((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0417\u0432\u0443\u043a\u0438 \u0411\u043e\u0440\u0438"));
        this.parent = parent;
    }

    protected void init() {
        int margin = 16;
        int total = Math.max(120, this.width - margin * 2);
        int y1 = this.height - 52;
        int y2 = this.height - 28;
        int addW = Math.min(90, total / 3);
        this.pathField = new net.donila.friend.client.WarmWidgets.Field(this.font, margin, y1, total - addW - 6, 20, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u041f\u0443\u0442\u044c \u043a \u0437\u0432\u0443\u043a\u0443"));
        this.pathField.setMaxLength(1024);
        this.pathField.setHint((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u041f\u0443\u0442\u044c \u043a .ogg \u0438\u043b\u0438 .wav"));
        this.addRenderableWidget(this.pathField);
        this.addRenderableWidget(net.donila.friend.client.WarmWidgets.button((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0414\u043e\u0431\u0430\u0432\u0438\u0442\u044c"), b -> this.chooseOrImport()).bounds(margin + total - addW, y1, addW, 20).build());
        int w = (total - 18) / 4;
        int last = total - w * 3 - 18;
        this.addRenderableWidget(net.donila.friend.client.WarmWidgets.button((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u041f\u0440\u043e\u0441\u043b\u0443\u0448\u0430\u0442\u044c"), b -> this.handlePlay()).bounds(margin, y2, w, 20).build());
        this.resetButton = (net.minecraft.client.gui.components.Button)this.addRenderableWidget(net.donila.friend.client.WarmWidgets.button((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0421\u0431\u0440\u043e\u0441\u0438\u0442\u044c"), b -> this.handleReset()).bounds(margin + w + 6, y2, w, 20).build());
        this.addRenderableWidget(net.donila.friend.client.WarmWidgets.button((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u041f\u0430\u043f\u043a\u0430"), b -> this.handleFolder()).bounds(margin + (w + 6) * 2, y2, w, 20).build());
        this.addRenderableWidget(net.donila.friend.client.WarmWidgets.button((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u041d\u0430\u0437\u0430\u0434"), b -> this.onClose()).bounds(margin + (w + 6) * 3, y2, last, 20).build());
        this.ensureSelectedVisible();
        this.updateButtons();
    }

    private int listBottom() {
        return this.height - 76;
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
            this.resetButton.active = BoryaSoundManager.hasCustom(this.current());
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
        if (!pathField.getValue().isBlank()) { handleAdd(); return; }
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
                this.minecraft.execute(() -> {
                    if (this.minecraft.gui.screen() != this || this.current() != slot) return;
                    applyFile(path);
                });
            } finally { owner.dispose(); }
        });
    }

    private void handleAdd() {
        String raw = this.pathField.getValue().trim();
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            raw = raw.substring(1, raw.length() - 1).trim();
        }
        if (raw.isEmpty()) {
            this.setStatus("\u0412\u0441\u0442\u0430\u0432\u044c\u0442\u0435 \u043f\u0443\u0442\u044c \u043a .ogg \u0438\u043b\u0438 .wav \u0444\u0430\u0439\u043b\u0443", -16264);
            return;
        }
        try {
            this.applyFile(Path.of(raw, new String[0]));
            this.pathField.setValue("");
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
            java.awt.Desktop.getDesktop().open(BoryaSoundManager.getSoundsDir().toFile());
            this.setStatus("\u041e\u0442\u043a\u0440\u044b\u0442\u0430 \u043f\u0430\u043f\u043a\u0430 \u0437\u0432\u0443\u043a\u043e\u0432", 0xfff1e8d9);
        }
        catch (Exception e) {
            this.setStatus("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u043f\u0430\u043f\u043a\u0443", -31355);
        }
    }

    public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        this.extractBackground(context, mouseX, mouseY, delta);
        context.fill(0,0,this.width,this.height,0xff171310);
        net.donila.friend.client.BoryaUi.panel(context, 16, 4, width-16, 33, 0xff292119, 0xff795b39);
        int margin = 16;
        context.centeredText(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0417\u0412\u0423\u041a\u0418 \u0411\u041e\u0420\u0418"), this.width / 2, 10, 0xfffff9ed);
        context.centeredText(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0424\u043e\u0440\u043c\u0430\u0442: .ogg \u0438\u043b\u0438 .wav, \u043b\u0443\u0447\u0448\u0435 \u043c\u043e\u043d\u043e"), this.width / 2, 24, 0xfff1e8d9);
        int left = margin;
        int right = this.width - margin;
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
            context.text(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)slot.title()), left + 12, rowY + 7, isSelected ? 0xfff8ead8 : 0xfff1e8d9);
            String tag = custom ? "[\u0441\u0432\u043e\u0439 \u0437\u0432\u0443\u043a]" : "[\u043e\u0440\u0438\u0433\u0438\u043d\u0430\u043b]";
            int tagColor = custom ? 0xfff6d783 : 0xfff1e8d9;
            context.text(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)tag), right - 12 - this.font.width(tag), rowY + 7, tagColor);
        }
        edge.draw(context,left,40,right,bottom,slots.size(),visible,scroll);
        context.centeredText(this.font, (net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)this.font.plainSubstrByWidth(this.status, this.width - 32)), this.width / 2, this.height - 68, this.statusColor);
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean repeatedClick) {
      double mouseX = event.x();
      double mouseY = event.y();
      int button = net.donila.friend.client.BoryaMouseButtons.screenButton(event);

        if(button==0 && maxScroll()>0 && mouseX>=width-20 && mouseX<width-15 && mouseY>=40 && mouseY<listBottom()){edgeDragging=true;scroll=edge.scrollAt(mouseY,40,listBottom(),slots.size(),visibleRows());return true;}
        int index;
        if (button == 0 && mouseX >= 18.0 && mouseX <= (double)(this.width - 18) && mouseY >= 43.0 && mouseY < (double)this.listBottom() && (index = this.scroll + (int)((mouseY - 43.0) / 22.0)) >= 0 && index < this.slots.size()) {
            this.selected = index;
            this.updateButtons();
            this.setStatus("\u0412\u044b\u0431\u0440\u0430\u043d: " + this.current().title(), -3023637);
            return true;
        }
        return super.mouseClicked(event, repeatedClick);
    }

    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
      double x = event.x();
      double y = event.y();
      int b = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(b==0&&edgeDragging){scroll=edge.scrollAt(y,40,listBottom(),slots.size(),visibleRows());return true;}return super.mouseDragged(event, dx, dy);}
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
      double x = event.x();
      double y = event.y();
      int b = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(b==0&&edgeDragging){edgeDragging=false;return true;}return super.mouseReleased(event);}
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.maxScroll() > 0) {
            this.scroll = Math.max(0, Math.min(this.scroll - (int)Math.signum(verticalAmount), this.maxScroll()));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
      int keyCode = event.key();
      int scanCode = event.keycode();
      int modifiers = event.modifiers();

        if (this.pathField != null && this.pathField.isFocused()) {
            if (keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER) {
                this.handleAdd();
                return true;
            }
            return super.keyPressed(event);
        }
        if (keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_DOWN) {
            this.selected = (this.selected + 1) % this.slots.size();
            this.ensureSelectedVisible();
            this.updateButtons();
            return true;
        }
        if (keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_UP) {
            this.selected = (this.selected - 1 + this.slots.size()) % this.slots.size();
            this.ensureSelectedVisible();
            this.updateButtons();
            return true;
        }
        if (keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || keyCode == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER) {
            this.handlePlay();
            return true;
        }
        return super.keyPressed(event);
    }

    public void onFilesDrop(List<Path> paths) {
        if (!paths.isEmpty()) {
            this.applyFile(paths.get(0));
        }
    }

    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}

