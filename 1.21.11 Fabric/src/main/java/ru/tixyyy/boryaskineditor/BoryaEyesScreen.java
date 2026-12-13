package ru.tixyyy.boryaskineditor;

import net.donila.friend.client.BoryaOptions;
import net.minecraft.*;
import net.donila.friend.face.Face;
import net.minecraft.class_156;
import net.minecraft.class_332;
import net.minecraft.class_437;

final class BoryaEyesScreen extends class_437 {
    private static final int[] COLORS = {
        -1, 0xFFFFFF, 0xC6EEFF, 0x70D4FF, 0x347DDF, 0x68DED2,
        0xA8EF83, 0x44875A, 0xFFE873, 0xFFAE65, 0xAD7048, 0x713C35,
        0xE98A86, 0xFAAADA, 0xC6A0FF, 0x8367D5, 0xABADC8, 0x626886
    };
    private final class_437 parent;
    private final String skin;
    private BoryaEyePlacement placement;
    private boolean enabled;
    private boolean editEnd;
    private String status = "";
    private int width, paletteX, paletteY, swatch, paletteColumns;
    private StudioLayout.Rect preview, tools;
    private class_591 model;
    private float rotation;
    private boolean dragging;

    BoryaEyesScreen(class_437 parent, String skin) {
        super(StudioStyle.t("Глаза Бори"));
        this.parent = parent;
        this.skin = skin;
        placement = BoryaEyePlacement.get(skin);
        enabled = !BoryaSkinEditor.isEyeAnimationDisabled(skin);
    }

    @Override
    protected void method_25426() {
        if (model == null) {
            model = new class_591(field_22787.method_31974().method_32072(class_5602.field_27581), true);
            
        }
        var layout = StudioLayout.eyes(field_22789, field_22790);
        preview = layout.preview();
        tools = layout.tools();
        width = Math.min(420, Math.max(1, field_22789 - 12));
        int row = layout.row();
        swatch = layout.swatch();
        paletteColumns = layout.columns();
        paletteX = tools.x() + (tools.w() - paletteColumns * swatch) / 2;
        paletteY = tools.y() + 5;
        int top = paletteY + COLORS.length / paletteColumns * swatch + 3;
        int half = (tools.w() - 14) / 2;
        int x = tools.x() + 5;
        int right = x + half + 4;
        button("Ниже", x, top, half, row, () -> adjust(-1, 0, 0));
        button("Выше", right, top, half, row, () -> adjust(1, 0, 0));
        button("Меньше", x, top + row, half, row, () -> adjust(0, -5, 0));
        button("Больше", right, top + row, half, row, () -> adjust(0, 5, 0));
        button("Ближе", x, top + 2 * row, half, row, () -> adjust(0, 0, -1));
        button("Дальше", right, top + 2 * row, half, row, () -> adjust(0, 0, 1));
        button(editEnd ? "Цвет: второй" : "Цвет: первый", x, top + 3 * row, half, row, () -> {
            editEnd = !editEnd;
            refresh();
        });
        button(placement.endColor() == -1 ? "Включить перелив" : "Выключить перелив",
            right, top + 3 * row, half, row, () -> {
                placement = new BoryaEyePlacement(placement.height(), placement.percent(), placement.spacing(),
                    placement.color(), placement.endColor() == -1 ? 0x70D4FF : -1);
                editEnd = placement.endColor() != -1;
                refresh();
            });
        button("Сбросить", x, top + 4 * row, half, row, () -> {
            placement = BoryaEyePlacement.preset(skin);
            editEnd = false;
            refresh();
        });
        button(enabled ? "Глаза: вкл." : "Глаза: выкл.", right, top + 4 * row, half, row, () -> {
            enabled = !enabled;
            refresh();
        }).field_22763 = !BoryaSkinEditor.isDefaultSkin(skin);
        button("Назад", x, top + 5 * row, half, row, this::method_25419);
        button("Сохранить", right, top + 5 * row, half, row, this::save);
    }

    private void refresh() {
        method_37067();
        method_25426();
    }

    private net.minecraft.class_4185 button(String label, int x, int y, int w, int row, Runnable action) {
        return method_37063(new EyeButton(x, y, w, row - 2, label, action));
    }

    private final class EyeButton extends class_4185 {
        EyeButton(int x, int y, int w, int h, String label, Runnable action) {
            super(x, y, Math.max(1, w), Math.max(1, h), StudioStyle.t(label), b -> action.run(), field_40754);
        }

        @Override
        protected void method_75752(class_332 g, int mx, int my, float delta) {
            int x = method_46426(), y = method_46427(), w = method_25368(), h = method_25364();
            boolean hot = field_22763 && (field_22762 || method_25370());
            rounded(g, x, y, w, h, hot ? 0xFF795B39 : StudioStyle.LINE);
            rounded(g, x + 1, y + 1, w - 2, h - 2, hot ? StudioStyle.SELECT : 0xFF2C241D);
            StudioStyle.center(g, field_22793, method_25369().getString(), x + w / 2,
                y + (h - 8) / 2, w - 4, field_22763 ? StudioStyle.CREAM : StudioStyle.MUTED);
        }
    }

    private static void rounded(class_332 g, int x, int y, int w, int h, int color) {
        if (w < 7 || h < 7) {
            if (w > 0 && h > 0) g.method_25294(x, y, x + w, y + h, color);
            return;
        }
        g.method_25294(x + 3, y, x + w - 3, y + h, color);
        g.method_25294(x + 1, y + 2, x + w - 1, y + h - 2, color);
        g.method_25294(x, y + 3, x + w, y + h - 3, color);
    }

    private void adjust(int height, int percent, int spacing) {
        placement = new BoryaEyePlacement(placement.height() + height, placement.percent() + percent,
            placement.spacing() + spacing, placement.color(), placement.endColor());
    }

    private void save() {
        if (BoryaEyePlacement.save(skin, placement)) {
            BoryaSkinEditor.setEyeAnimationDisabled(skin, !enabled);
            method_25419();
        } else status = "Не удалось сохранить настройки";
    }

    @Override
    public boolean method_25402(net.minecraft.class_11909 event, boolean repeatedClick) {
      double x = event.comp_4798();
      double y = event.comp_4799();
      int button = event.method_74245();

        if (button == 0 && y >= paletteY && y < paletteY + COLORS.length / paletteColumns * swatch
            && x >= paletteX && x < paletteX + paletteColumns * swatch) {
            int index = (int) (y - paletteY) / swatch * paletteColumns + (int) (x - paletteX) / swatch;
            int color = COLORS[index];
            placement = new BoryaEyePlacement(placement.height(), placement.percent(), placement.spacing(),
                editEnd ? placement.color() : color, editEnd ? color : placement.endColor());
            refresh();
            return true;
        }
        if (button == 0 && preview.hit(x, y)) {
            dragging = true;
            return true;
        }
        return super.method_25402(event, repeatedClick);
    }

    @Override
    public boolean method_25403(net.minecraft.class_11909 event, double dx, double dy) {
      double x = event.comp_4798();
      double y = event.comp_4799();
      int button = event.method_74245();

        if (dragging && button == 0) {
            rotation = (float) ((rotation + dx * 2.5) % 360);
            return true;
        }
        return super.method_25403(event, dx, dy);
    }

    @Override
    public boolean method_25406(net.minecraft.class_11909 event) {
      double x = event.comp_4798();
      double y = event.comp_4799();
      int button = event.method_74245();

        if (button == 0 && dragging) {
            dragging = false;
            return true;
        }
        return super.method_25406(event);
    }

    @Override
    public void method_25419() { field_22787.method_1507(parent); }

    @Override
    public boolean method_25421() { return false; }

    @Override
    public void method_25420(class_332 g, int x, int y, float dt) {}

    @Override
    public void method_25394(class_332 g, int x, int y, float dt) {
        g.method_25294(0, 0, field_22789, field_22790, StudioStyle.BG);
        int center = field_22789 / 2;
        StudioStyle.center(g, field_22793, "Глаза · " + BoryaSkinEditor.getDisplayName(skin), center, 5,
            width, StudioStyle.GOLD);
        rounded(g, preview.x(), preview.y(), preview.w(), preview.h(), StudioStyle.LINE);
        rounded(g, preview.x() + 1, preview.y() + 1, preview.w() - 2, preview.h() - 2, StudioStyle.PANEL);
        rounded(g, tools.x(), tools.y(), tools.w(), tools.h(), StudioStyle.LINE);
        rounded(g, tools.x() + 1, tools.y() + 1, tools.w() - 2, tools.h() - 2, StudioStyle.PANEL);
        drawPreview(g);
        if (preview.h() >= 95) StudioStyle.center(g, field_22793, "Потяни, чтобы повернуть",
            preview.x() + preview.w() / 2, preview.bottom() - 11, preview.w() - 10, StudioStyle.MUTED);
        int selected = editEnd ? placement.endColor() : placement.color();
        for (int i = 0; i < COLORS.length; i++) {
            int color = COLORS[i];
            int a = paletteX + i % paletteColumns * swatch;
            int b = paletteY + i / paletteColumns * swatch;
            boolean hot = x >= a && x < a + swatch && y >= b && y < b + swatch;
            int edge = color == selected ? StudioStyle.CREAM : hot ? StudioStyle.GOLD : StudioStyle.LINE;
            rounded(g, a, b, swatch - 1, swatch - 1, edge);
            rounded(g, a + 1, b + 1, swatch - 3, swatch - 3,
                0xFF000000 | (color == -1 ? editEnd ? 0x241E19 : 0xFFD638 : color));
        }
        if (!status.isEmpty()) StudioStyle.center(g, field_22793, status, center, field_22790 - 9, width, StudioStyle.CREAM);
        super.method_25394(g, x, y, dt);
    }

    private void drawPreview(class_332 g) {
        long now = class_156.method_658();
        boolean motion = BoryaOptions.motion();
        double time = now % 60000 / 1000.0;
        var entry = BoryaSkinEditor.getPreviewEntry(skin);
        boolean wholeBody = preview.h() >= 95;
        float scale = Math.min(preview.w() * (wholeBody ? .58F : .78F),
            (preview.h() - (wholeBody ? 17 : 8)) * (wholeBody ? .49F : 1.8F));
        if (scale <= 0) return;
        StudioPreview.submit(g, preview.x() + 2, preview.y() + 2, preview.right() - 2, preview.bottom() - 2,
            preview.x() + preview.w() / 2F, preview.y() + preview.h() / 2F, scale, (matrices, buffers) -> {
            float idle = motion && !dragging ? (float) Math.sin(time * 1.4) * 11 : 0;
            matrices.method_22907(class_7833.field_40716.rotationDegrees(180 + rotation + idle));
            matrices.method_22907(class_7833.field_40714.rotationDegrees(-7));
            matrices.method_46416(0, wholeBody ? -.68F : .24F, 0);
            model.field_3398.field_3654 = motion ? (float) Math.sin(time * 2) * .06F : 0;
            model.field_3398.field_3674 = motion ? (float) Math.cos(time * 1.6) * .04F : 0;
            model.field_3394.method_32085(model.field_3398.method_32084());
            model.field_3401.field_3654 = motion ? (float) Math.sin(time * 2.3) * .08F : 0;
            model.field_27433.field_3654 = -model.field_3401.field_3654;
            model.field_3486.method_32085(model.field_3401.method_32084());
            model.field_3484.method_32085(model.field_27433.method_32084());
            var vertices = buffers.method_73477(net.minecraft.class_12249.method_76000(entry.texture()));
            if (wholeBody) model.method_60879(matrices, vertices, 0xF000F0, class_4608.field_21444);
            else {
                model.field_3398.method_22699(matrices, vertices, 0xF000F0, class_4608.field_21444, -1);
                model.field_3394.method_22699(matrices, vertices, 0xF000F0, class_4608.field_21444, -1);
            }
            if (enabled) {
                model.field_3398.method_22703(matrices);
                drawEyes(matrices, buffers, now, motion, time);
            }
        });
    }

    private static final class_2960 SWATCH = class_2960.method_60655("mcfriend", "textures/gui/eye_preview.png");

    private void drawEyes(class_4587 matrices, class_4597 buffers, long now, boolean motion, double time) {
        var vertices = buffers.method_73477(net.minecraft.class_12249.method_76000(SWATCH));
        var pose = matrices.method_23760();
        Face face = Face.CALM;
        float colorOpen = motion ? (float) Math.clamp(Math.abs(now % 4100 - 3790) / 125.0, .13, 1) : 1;
        float scale = face.spread() / 900F * placement.scale();
        int rgb = placement.displayedColor(now, motion);
        for (boolean left : new boolean[]{true, false}) {
            var eye = face.eye(left, placement.spacing());
            float w = Math.max(.080F, (float) eye.w() * scale * 1.16F / 16);
            float x = (float) (eye.midX() - 450) * scale / 16 - w / 2;
            float h = (float) eye.h() * scale / 16;
            float y = ((float) (eye.y() - 210) * scale - 4 - face.lift()) / 16 - placement.up();
            y += h * (1 - colorOpen) / 2;
            h *= colorOpen;
            quad(pose, vertices, x, y, w, h, -.272F, 0xFF000000 | rgb);
            if (colorOpen >= .35) {
                int shade = ((rgb & 0xFEFEFE) >>> 1) + ((rgb & 0xFCFCFC) >>> 2);
                quad(pose, vertices, x, y + h * .78F, w, h * .22F, -.273F, 0xFF000000 | shade);
            }
            if (colorOpen < .35) continue;
            float glance = motion ? (float) Math.sin(time * 1.8) * .11F : 0;
            quad(pose, vertices, x + w * (.22F + glance), y + h * .16F, w * .56F, h * .68F, -.274F, 0xFF211518);
            quad(pose, vertices, x + w * (.29F + glance), y + h * .24F, w * .13F, h * .13F, -.275F, 0xFFFFF8E8);
        }
    }

    private static void quad(class_4587.class_4665 pose, class_4588 vertices, float x, float y,
                             float w, float h, float z, int color) {
        eyeVertex(pose, vertices, x, y, z, color);
        eyeVertex(pose, vertices, x, y + h, z, color);
        eyeVertex(pose, vertices, x + w, y + h, z, color);
        eyeVertex(pose, vertices, x + w, y, z, color);
    }

    private static void eyeVertex(class_4587.class_4665 pose, class_4588 vertices, float x, float y,
                                  float z, int color) {
        vertices.method_56824(pose, x, y, z).method_39415(color).method_22913(.5F, .5F)
            .method_22922(class_4608.field_21444).method_60803(0xF000F0).method_60831(pose, 0, 0, -1);
    }
}
