/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_156
 *  net.minecraft.class_1921
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_308
 *  net.minecraft.class_332
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4597
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_4608
 *  net.minecraft.class_5602
 *  net.minecraft.class_591
 *  net.minecraft.class_630
 *  net.minecraft.class_742
 *  net.minecraft.class_7833
 *  org.joml.Matrix4f
 */
package ru.tixyyy.boryaskineditor;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.class_156;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_5602;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_742;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import ru.tixyyy.boryaskineditor.BoryaSkinEditor;
import ru.tixyyy.boryaskineditor.CosmeticManager;
import ru.tixyyy.boryaskineditor.CosmeticModelLoader;
import ru.tixyyy.boryaskineditor.CosmeticModelManager;

public class CosmeticScreen
extends class_437 {
    private static final int BG_PANEL = 0xff241e19;
    private static final int BG_CARD = 0xff2b231c;
    private static final int BORDER = 0xff866832;
    private static final int ACCENT = 0xffd8a84d;
    private static final int TEXT_WHITE = 0xfffff9ed;
    private static final int TEXT_MUTED = 0xfff1e8d9;
    private final class_437 parent;
    private class_591 previewModel;
    private final List<String> models = new ArrayList<String>();
    private final StudioStyle.Edge edge=new StudioStyle.Edge(); private int listScroll = 0;
    private float camYaw = 25.0f;
    private float camPitch = -8.0f;
    private float camZoom = 1.0f;
    private float panX = 0.0f;
    private float panY = 0.0f;
    private boolean draggingObject = false;
    private int lookMouseX = 0;
    private int lookMouseY = 0;
    private float smoothHeadYaw = 0.0f;
    private float smoothHeadPitch = 0.0f;
    private boolean draggingOrbit = false;
    private boolean draggingPan = false;
    private double lastMouseX = 0.0;
    private double lastMouseY = 0.0;
    private GizmoMode gizmoMode = GizmoMode.MOVE;
    private boolean showGizmo = true;
    private boolean animateIdle = true;
    private int vpLeft;
    private int vpTop;
    private int vpRight;
    private int vpBottom;
    private int leftPanelX;
    private int leftPanelW;
    private int rightPanelX;
    private int rightPanelW;
    private int panelsTop;
    private int panelsBottom;
    private int propertiesScroll, propertiesMax;
    private final StudioStyle.Edge propertiesEdge=new StudioStyle.Edge(); private int edgeDragging;
    private boolean compact, modelsTab = true;
    private int axisHeight;
    private String statusText = "\u041f\u0435\u0440\u0435\u0442\u0430\u0449\u0438 .glb / .bbmodel / .json \u0432 \u043e\u043a\u043d\u043e \u0438\u043b\u0438 \u0432\u044b\u0431\u0435\u0440\u0438 \u0441\u043b\u0435\u0432\u0430";
    private int statusColor = 0xfff6d783;

    public CosmeticScreen(class_437 parent) {
        super((class_2561)class_2561.method_43470((String)"\u0421\u0442\u0443\u0434\u0438\u044f \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0438 \u0411\u043e\u0440\u0438"));
        this.parent = parent;
    }

    protected void method_25426() {
        if (this.field_22787 != null && this.previewModel == null) {
            this.previewModel = new class_591(this.field_22787.method_31974().method_32072(class_5602.field_27581), true);
            
        }
        CosmeticManager.load();
        this.loadModels();
        this.rebuildLayout();
    }

    private void rebuildLayout() {
        this.method_37067();
        int margin = 6;
        this.compact = field_22789 < 360;
        this.panelsTop = 27;
        this.panelsBottom = Math.max(panelsTop+36, field_22790 - 26);
        this.leftPanelW = Math.max(75, Math.min(160, (int)(field_22789 * .23f)));
        this.rightPanelW = Math.max(126, Math.min(208, (int)(field_22789 * .29f)));
        if (compact) {
            int side = Math.min(field_22789 - 54, Math.max(100, field_22789 * 54 / 100));
            leftPanelW = modelsTab ? side : 0;
            rightPanelW = modelsTab ? 0 : side;
            leftPanelX = rightPanelX = field_22789 - margin - side;
            vpLeft = margin;
            vpRight = leftPanelX - 4;
        } else {
            leftPanelX = margin;
            rightPanelX = field_22789 - margin - rightPanelW;
            vpLeft = leftPanelX + leftPanelW + 6;
            vpRight = rightPanelX - 6;
        }
        vpTop = panelsTop;
        vpBottom = panelsBottom;
        int dense = 18, h = dense-2;
        axisHeight = h;
        int lInnerX = leftPanelX+4, lInnerW = leftPanelW-8;
        if (leftPanelW > 0) {
            method_37063(net.donila.friend.client.WarmWidgets.button(class_2561.method_43470("+ Модель"), b -> openFileDialog()).method_46434(lInnerX,panelsBottom-32,lInnerW,14).method_46431());
            method_37063(net.donila.friend.client.WarmWidgets.button(class_2561.method_43470("Папка"), b -> openModelFolder()).method_46434(lInnerX,panelsBottom-16,lInnerW,14).method_46431());
        }
        if (rightPanelW > 0) {
        propertiesMax = Math.max(0, 18+10*dense-(panelsBottom-panelsTop));
        propertiesScroll = Math.clamp(propertiesScroll,0,propertiesMax);
        int rX = this.rightPanelX + 8;
        int rW = this.rightPanelW - 16;
        int y = this.panelsTop + 18 - propertiesScroll;
        int halfW = (rW - 4) / 2;
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)(this.gizmoMode == GizmoMode.MOVE ? "[Сдвиг]" : "Сдвиг")), b -> { this.gizmoMode = GizmoMode.MOVE; this.rebuildLayout(); }).method_46434(rX, y, halfW, h).method_46431());
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)(this.gizmoMode == GizmoMode.ROTATE ? "[Угол]" : "Угол")), b -> { this.gizmoMode = GizmoMode.ROTATE; this.rebuildLayout(); }).method_46434(rX + halfW + 4, y, rW - halfW - 4, h).method_46431());
        y += dense;
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)(this.gizmoMode == GizmoMode.SCALE ? "[Размер]" : "Размер")), b -> { this.gizmoMode = GizmoMode.SCALE; this.rebuildLayout(); }).method_46434(rX, y, halfW, h).method_46431());
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)(this.showGizmo ? "Оси: ВКЛ" : "Оси: ВЫКЛ")), b -> { this.showGizmo = !this.showGizmo; this.rebuildLayout(); }).method_46434(rX + halfW + 4, y, rW - halfW - 4, h).method_46431());
        y += dense;
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)(CosmeticManager.isEnabled() ? "Вид: ВКЛ" : "Вид: ВЫКЛ")), b -> { CosmeticManager.toggleEnabled(); this.rebuildLayout(); }).method_46434(rX, y, halfW, h).method_46431());
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)(this.animateIdle ? "Поза: Живая" : "Поза: T-Pose")), b -> { this.animateIdle = !this.animateIdle; this.rebuildLayout(); }).method_46434(rX + halfW + 4, y, rW - halfW - 4, h).method_46431());
        y += dense;
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)("Кость: " + CosmeticManager.getAnchorPart().title)), b -> {
            CosmeticManager.BodyPart[] parts = CosmeticManager.BodyPart.values();
            int next = (CosmeticManager.getAnchorPart().ordinal() + 1) % parts.length;
            CosmeticManager.setAnchorPart(parts[next]);
            this.rebuildLayout();
        }).method_46434(rX, y, rW, h).method_46431());
        y += dense;
        int btnW = (rW - 8) / 3;
        if (this.gizmoMode == GizmoMode.MOVE) {
            this.addAxisRow(rX, y, btnW, "X", -0.05f, 0.05f, CosmeticManager::changeX);
            this.addAxisRow(rX, y += dense, btnW, "Y", -0.05f, 0.05f, CosmeticManager::changeY);
            this.addAxisRow(rX, y += dense, btnW, "Z", -0.05f, 0.05f, CosmeticManager::changeZ);
            y += dense;
        } else if (this.gizmoMode == GizmoMode.ROTATE) {
            this.addAxisRow(rX, y, btnW, "RX", -10.0f, 10.0f, CosmeticManager::changeRotX);
            this.addAxisRow(rX, y += dense, btnW, "RY", -10.0f, 10.0f, CosmeticManager::changeRotY);
            this.addAxisRow(rX, y += dense, btnW, "RZ", -10.0f, 10.0f, CosmeticManager::changeRotZ);
            y += dense;
        } else {
            this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"-0.1"), b -> CosmeticManager.changeScale(this.field_22787.method_74187() ? -0.02f : -0.1f)).method_46434(rX, y, btnW, h).method_46431());
            this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"1.0x"), b -> CosmeticManager.setScale(1.0f)).method_46434(rX + btnW + 4, y, btnW, h).method_46431());
            this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"+0.1"), b -> CosmeticManager.changeScale(this.field_22787.method_74187() ? 0.02f : 0.1f)).method_46434(rX + (btnW + 4) * 2, y, btnW, h).method_46431());
            y += dense * 2;
        }
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"Оттенок"), b -> CosmeticManager.nextColor()).method_46434(rX, y, halfW, h).method_46431());
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"Сброс"), b -> {
            CosmeticManager.resetTransform();
            this.camYaw = 25.0f;
            this.camPitch = -8.0f;
            this.camZoom = 1.0f;
            this.panX = 0.0f;
            this.panY = 0.0f;
        }).method_46434(rX + halfW + 4, y, rW - halfW - 4, h).method_46431());
        y += dense;
        int slotW = (rW - 8) / 3;
        for (int slot = 1; slot <= 3; ++slot) {
            final int slotId = slot;
            this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)("Сохр." + slotId)), b -> {
                CosmeticManager.saveOutfit(slotId);
                this.setStatus("Комплект #" + slotId + " сохранён", 0xfff6d783);
            }).method_46434(rX + (slotId - 1) * (slotW + 4), y, slotW, h).method_46431());
            this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)("Надеть " + slotId)), b -> {
                CosmeticManager.loadOutfit(slotId);
                this.rebuildLayout();
                this.setStatus("Надет комплект #" + slotId, 0xffd8a84d);
            }).method_46434(rX + (slotId - 1) * (slotW + 4), y + dense, slotW, h).method_46431());
        }
        // A widget is rendered/clickable only when entirely inside the properties panel.
        for (var widget : net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(this)) {
            if (widget.method_46426() >= rightPanelX && widget.method_46426() < rightPanelX+rightPanelW) {
                widget.field_22764 = widget.method_46427() >= panelsTop+16 && widget.method_46427()+widget.method_25364() <= panelsBottom-2;
                widget.field_22763 = widget.field_22764;
            }
        }
        }
        if (compact) {
            method_37063(net.donila.friend.client.WarmWidgets.button(class_2561.method_43470(modelsTab?"Свойства »":"« Модели"), b->{modelsTab=!modelsTab;rebuildLayout();}).method_46434(6,field_22790-23,Math.min(96,field_22789/2-9),18).method_46431());
        }
        method_37063(net.donila.friend.client.WarmWidgets.button(class_2561.method_43470("Готово"),b->method_25419()).method_46434(field_22789-86,field_22790-23,80,18).method_46431());
    }

    private void addAxisRow(int x, int y, int btnW, String label, float minus, float plus, FloatConsumer fn) {
        int h = axisHeight;
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)(label + " -")), b -> fn.accept(this.field_22787.method_74187() ? minus * 0.2f : minus)).method_46434(x, y, btnW, h).method_46431());
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)"0"), b -> {
            switch (label) {
                case "X": {
                    CosmeticManager.changeX(-CosmeticManager.getX());
                    break;
                }
                case "Y": {
                    CosmeticManager.changeY(-CosmeticManager.getY());
                    break;
                }
                case "Z": {
                    CosmeticManager.changeZ(-CosmeticManager.getZ());
                    break;
                }
                case "RX": {
                    CosmeticManager.changeRotX(-CosmeticManager.getRotX());
                    break;
                }
                case "RY": {
                    CosmeticManager.changeRotY(-CosmeticManager.getRotY());
                    break;
                }
                case "RZ": {
                    CosmeticManager.changeRotZ(-CosmeticManager.getRotZ());
                }
            }
        }).method_46434(x + btnW + 4, y, btnW, h).method_46431());
        this.method_37063(net.donila.friend.client.WarmWidgets.button((class_2561)class_2561.method_43470((String)(label + " +")), b -> fn.accept(this.field_22787.method_74187() ? plus * 0.2f : plus)).method_46434(x + (btnW + 4) * 2, y, btnW, h).method_46431());
    }

    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        this.method_25420(context, mouseX, mouseY, delta);
        context.method_25294(0,0,this.field_22789,this.field_22790,0xff171310);
        net.donila.friend.client.BoryaUi.panel(context, 6, 4, this.field_22789 - 6, 24, 0xff292119, 0xff866832);
        context.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)"ПРИМЕРОЧНАЯ БОРИ"), this.field_22789 / 2, 10, 0xfffff9ed);
        if(leftPanelW>0){this.drawPanel(context,leftPanelX,panelsTop,leftPanelW,panelsBottom-panelsTop,"МОДЕЛИ ("+models.size()+")");this.renderModelList(context,mouseX,mouseY);}
        net.donila.friend.client.BoryaUi.panel(context, this.vpLeft, this.vpTop, this.vpRight, this.vpBottom, 0xff46382a, 0xff866832);
        this.lookMouseX = mouseX;
        this.lookMouseY = mouseY;
        if(vpRight-vpLeft>8 && vpBottom-vpTop>20){context.method_44379(vpLeft+1,vpTop+4,vpRight-1,vpBottom-24);try{render3DViewport(context);}finally{context.method_44380();}}
        int textRoom=Math.max(0,vpRight-vpLeft-10);int cx=(vpLeft+vpRight)/2;
        String pos=String.format(Locale.ROOT,"X %.2f  Y %.2f  Z %.2f",CosmeticManager.getX(),CosmeticManager.getY(),CosmeticManager.getZ());
        String rot=String.format(Locale.ROOT,"%.0f° / %.0f° / %.0f° · %.2fx",CosmeticManager.getRotX(),CosmeticManager.getRotY(),CosmeticManager.getRotZ(),CosmeticManager.getScale());
        if(vpBottom-vpTop>28){net.donila.friend.client.BoryaUi.panel(context,vpLeft+3,vpBottom-22,vpRight-3,vpBottom-3,0xff292119,0xff795b39);StudioStyle.center(context,field_22793,pos,cx,vpBottom-21,textRoom,StudioStyle.CREAM);StudioStyle.center(context,field_22793,rot,cx,vpBottom-12,textRoom,StudioStyle.MUTED);}
        if(rightPanelW>0){this.drawPanel(context,rightPanelX,panelsTop,rightPanelW,panelsBottom-panelsTop,propertiesMax>0?"СВОЙСТВА ↕":"СВОЙСТВА");int visible=Math.max(1,panelsBottom-panelsTop-18);propertiesEdge.draw(context,rightPanelX,panelsTop,rightPanelX+rightPanelW,panelsBottom,visible+propertiesMax,visible,propertiesScroll);}
        if(!compact && field_22789>360)context.method_27535(field_22793,class_2561.method_43470(field_22793.method_27523(statusText,field_22789-104)),6,field_22790-17,statusColor);
        super.method_25394(context, mouseX, mouseY, delta);
    }

    private void drawPanel(class_332 context, int x, int y, int w, int h, String header) {
        net.donila.friend.client.BoryaUi.panel(context, x, y, x + w, y + h, 0xff241e19, 0xff866832);
        context.method_25294(x + 1, y + 1, x + w - 1, y + 2, 0xffd8a84d);
        context.method_27535(this.field_22793, (class_2561)class_2561.method_43470((String)header), x + 8, y + 7, 0xffd8a84d);
    }

    private void renderModelList(class_332 context, int mouseX, int mouseY) {
        int listTop = this.panelsTop + 16;
        int listBottom = this.panelsBottom - 34;
        int rowH = 16;
        int maxRows = Math.max(0, (listBottom - listTop) / rowH);
        listScroll=Math.clamp(listScroll,0,Math.max(0,models.size()+1-maxRows));
        ArrayList<String> items = new ArrayList<String>();
        items.add("");
        items.addAll(this.models);
        String current = CosmeticManager.getSelectedModel();
        int end = Math.min(items.size(), this.listScroll + maxRows);
        for (int i = this.listScroll; i < end; ++i) {
            boolean hovered;
            String item = (String)items.get(i);
            int ry = listTop + (i - this.listScroll) * rowH;
            boolean selected = item.equals(current);
            boolean bl = hovered = mouseX >= this.leftPanelX + 6 && mouseX <= this.leftPanelX + this.leftPanelW - 6 && mouseY >= ry && mouseY <= ry + rowH - 2;
            int bg = selected ? 0xff3d3020 : (hovered ? 0xff392c20 : 0xff2b231c);
            net.donila.friend.client.BoryaUi.panel(context,this.leftPanelX + 6, ry, this.leftPanelX + this.leftPanelW - 6, ry + rowH - 2, bg, selected?bg:0xff795b39);
            if (selected) {
                edge.select(context,item,leftPanelX+6,ry,leftPanelX+leftPanelW-6,ry+rowH-2);
            }
            String label = item.isEmpty() ? "\u00d7 \u0411\u0435\u0437 \u043c\u043e\u0434\u0435\u043b\u0438" : CosmeticModelManager.label(item);
            String trimmed = this.field_22793.method_27523(label, this.leftPanelW - 20);
            context.method_27535(this.field_22793, (class_2561)class_2561.method_43470((String)trimmed), this.leftPanelX + 12, ry + (rowH-2-8)/2, selected ? 0xfff8ead8 : 0xffe6d3bc);
        }
        edge.draw(context,leftPanelX,panelsTop,leftPanelX+leftPanelW,panelsBottom,items.size(),maxRows,listScroll);
    }

    private void render3DViewport(class_332 context) {
        if (this.previewModel == null) {
            return;
        }
        int centerX = (this.vpLeft + this.vpRight) / 2 + (int)this.panX;
        int centerY = this.vpTop + (int)((float)(this.vpBottom - this.vpTop-12) * 0.60f) + (int)this.panY;
        float baseScale = Math.max(8f, Math.min(Math.min(68f,(vpRight-vpLeft)*.47f),(vpBottom-vpTop-24)*.36f))*camZoom;
        String activeSkin = BoryaSkinEditor.getActiveSkin();
        class_2960 skinTex = BoryaSkinEditor.getPreviewEntry(activeSkin).texture();
        StudioPreview.submit(context, vpLeft + 1, vpTop + 4, vpRight - 1, vpBottom - 24, centerX, centerY, baseScale, (matrices, consumers) -> {
        matrices.method_22907(class_7833.field_40716.rotationDegrees(180.0f + this.camYaw));
        matrices.method_22907(class_7833.field_40714.rotationDegrees(this.camPitch));
        float time = (float)(System.currentTimeMillis() % 60000L) / 1000.0f;
        float swing = this.animateIdle ? (float)Math.sin(time * 2.2f) * 0.06f : 0.0f;
        this.previewModel.field_3398.field_3654 = this.animateIdle ? 0.04f * (float)Math.cos(time * 1.6f) : 0.0f;
        float targetYaw = (float)Math.atan((double)(centerX - this.lookMouseX) / 60.0) * 0.55f;
        float targetPitch = (float)Math.atan((double)((float)this.lookMouseY - ((float)centerY - baseScale)) / 60.0) * 0.45f;
        this.smoothHeadYaw += (targetYaw - this.smoothHeadYaw) * 0.15f;
        this.smoothHeadPitch += (targetPitch - this.smoothHeadPitch) * 0.15f;
        this.previewModel.field_3398.field_3675 = this.smoothHeadYaw;
        this.previewModel.field_3398.field_3654 += this.smoothHeadPitch;
        this.previewModel.field_3394.method_32085(this.previewModel.field_3398.method_32084());
        this.previewModel.field_3391.field_3654 = 0.0f;
        this.previewModel.field_3483.method_32085(this.previewModel.field_3391.method_32084());
        this.previewModel.field_3401.field_3654 = swing;
        this.previewModel.field_3401.field_3674 = this.animateIdle ? 0.05f : 0.15f;
        this.previewModel.field_3486.method_32085(this.previewModel.field_3401.method_32084());
        this.previewModel.field_27433.field_3654 = -swing;
        this.previewModel.field_27433.field_3674 = this.animateIdle ? -0.05f : -0.15f;
        this.previewModel.field_3484.method_32085(this.previewModel.field_27433.method_32084());
        this.previewModel.field_3392.field_3654 = 0.0f;
        this.previewModel.field_3479.method_32085(this.previewModel.field_3392.method_32084());
        this.previewModel.field_3397.field_3654 = 0.0f;
        this.previewModel.field_3482.method_32085(this.previewModel.field_3397.method_32084());
        matrices.method_46416(0.0f, -0.75f, 0.0f);
        class_4588 playerVc = consumers.method_73477(net.minecraft.class_12249.method_76000((class_2960)skinTex));
        this.previewModel.method_60879(matrices, playerVc, 0xF000F0, class_4608.field_21444);
        this.renderAttachedCosmetic(matrices, (class_4597)consumers, 0xF000F0);
        });
    }

    public void renderAttachedCosmetic(class_4587 matrices, class_4597 consumers, int light) {
        CosmeticModelLoader.ParsedModel parsed;
        if (!CosmeticManager.isEnabled()) {
            return;
        }
        matrices.method_22903();
        class_630 bone = switch (CosmeticManager.getAnchorPart()) {
            default -> throw new MatchException(null, null);
            case CosmeticManager.BodyPart.HEAD -> this.previewModel.field_3398;
            case CosmeticManager.BodyPart.BODY -> this.previewModel.field_3391;
            case CosmeticManager.BodyPart.RIGHT_ARM -> this.previewModel.field_3401;
            case CosmeticManager.BodyPart.LEFT_ARM -> this.previewModel.field_27433;
            case CosmeticManager.BodyPart.RIGHT_LEG -> this.previewModel.field_3392;
            case CosmeticManager.BodyPart.LEFT_LEG -> this.previewModel.field_3397;
        };
        bone.method_22703(matrices);
        matrices.method_46416(CosmeticManager.getX(), CosmeticManager.getY(), CosmeticManager.getZ());
        matrices.method_22907(class_7833.field_40718.rotationDegrees(CosmeticManager.getRotZ()));
        matrices.method_22907(class_7833.field_40716.rotationDegrees(CosmeticManager.getRotY()));
        matrices.method_22907(class_7833.field_40714.rotationDegrees(CosmeticManager.getRotX()));
        if (this.showGizmo) {
            this.drawBlenderAxisGizmo(matrices, consumers);
        }
        float s = CosmeticManager.getScale();
        matrices.method_22905(s, s, s);
        String modelFile = CosmeticManager.getSelectedModel();
        if (modelFile != null && !modelFile.isEmpty() && (parsed = CosmeticModelLoader.getModel(modelFile)) != null) {
            CosmeticModelLoader.renderModel(parsed, matrices, consumers, light, CosmeticManager.getColor());
        }
        matrices.method_22909();
    }

    private void drawBlenderAxisGizmo(class_4587 matrices, class_4597 consumers) {
        class_4588 lineVc = consumers.method_73477(net.minecraft.class_12249.method_76015());
        class_4587.class_4665 entry = matrices.method_23760();
        Matrix4f mat = entry.method_23761();
        float len = 0.45f;
        lineVc.method_22918(mat, 0.0f, 0.0f, 0.0f).method_1336(255, 70, 70, 255).method_60831(entry, 1.0f, 0.0f, 0.0f).method_75298(1.0F);
        lineVc.method_22918(mat, len, 0.0f, 0.0f).method_1336(255, 70, 70, 255).method_60831(entry, 1.0f, 0.0f, 0.0f).method_75298(1.0F);
        lineVc.method_22918(mat, 0.0f, 0.0f, 0.0f).method_1336(160, 113, 70, 255).method_60831(entry, 0.0f, 1.0f, 0.0f).method_75298(1.0F);
        lineVc.method_22918(mat, 0.0f, -len, 0.0f).method_1336(160, 113, 70, 255).method_60831(entry, 0.0f, 1.0f, 0.0f).method_75298(1.0F);
        lineVc.method_22918(mat, 0.0f, 0.0f, 0.0f).method_1336(218, 179, 105, 255).method_60831(entry, 0.0f, 0.0f, 1.0f).method_75298(1.0F);
        lineVc.method_22918(mat, 0.0f, 0.0f, len).method_1336(218, 179, 105, 255).method_60831(entry, 0.0f, 0.0f, 1.0f).method_75298(1.0F);
    }

    public boolean method_25402(net.minecraft.class_11909 event, boolean repeatedClick) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      int button = event.method_74245();

        if(button==0&&mouseY>=panelsTop&&mouseY<panelsBottom){
            if(leftPanelW>0&&mouseX>=leftPanelX+leftPanelW-4&&mouseX<leftPanelX+leftPanelW){edgeDragging=1;moveEdge(mouseY);return true;}
            if(rightPanelW>0&&propertiesMax>0&&mouseX>=rightPanelX+rightPanelW-4&&mouseX<rightPanelX+rightPanelW){edgeDragging=2;moveEdge(mouseY);return true;}
        }
        if (button == 0 && super.method_25402(event, repeatedClick)) return true;
        int listTop = this.panelsTop + 16;
        int listBottom = this.panelsBottom - 34;
        if (leftPanelW>0 && button == 0 && mouseX >= (double)(this.leftPanelX + 6) && mouseX <= (double)(this.leftPanelX + this.leftPanelW - 6) && mouseY >= (double)listTop && mouseY <= (double)listBottom) {
            int rowH = 16;
            int idx = this.listScroll + (int)((mouseY - (double)listTop) / (double)rowH);
            ArrayList<String> items = new ArrayList<String>();
            items.add("");
            items.addAll(this.models);
            if (idx >= 0 && idx < items.size() && idx < listScroll + Math.max(0,(listBottom-listTop)/rowH)) {
                CosmeticManager.setSelectedModel((String)items.get(idx));
                this.setStatus((String)(((String)items.get(idx)).isEmpty() ? "\u0410\u043a\u0441\u0435\u0441\u0441\u0443\u0430\u0440 \u0441\u043d\u044f\u0442" : "\u0412\u044b\u0431\u0440\u0430\u043d\u043e: " + CosmeticModelManager.label(items.get(idx))), 0xffd8a84d);
                return true;
            }
        }
        if (mouseX >= (double)this.vpLeft && mouseX <= (double)this.vpRight && mouseY >= (double)(this.vpTop + 4) && mouseY <= (double)(this.vpBottom - 18)) {
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
            if (button == 0) {
                this.draggingObject = true;
                return true;
            }
            if (button == 1) {
                this.draggingOrbit = true;
                return true;
            }
            if (button == 2) {
                this.draggingPan = true;
                return true;
            }
        }
        return button != 0 && super.method_25402(event, repeatedClick);
    }

    private void moveEdge(double y){if(edgeDragging==1){listScroll=edge.scrollAt(y,panelsTop,panelsBottom,models.size()+1,Math.max(0,(panelsBottom-panelsTop-50)/16));}else if(edgeDragging==2){int visible=Math.max(1,panelsBottom-panelsTop-18);propertiesScroll=propertiesEdge.scrollAt(y,panelsTop,panelsBottom,visible+propertiesMax,visible);rebuildLayout();}}
    public boolean method_25403(net.minecraft.class_11909 event, double deltaX, double deltaY) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      int button = event.method_74245();

        if(button==0&&edgeDragging!=0){moveEdge(mouseY);return true;}
        double dx = mouseX - this.lastMouseX;
        double dy = mouseY - this.lastMouseY;
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        if (this.draggingObject) {
            switch (this.gizmoMode.ordinal()) {
                case 0: {
                    CosmeticManager.changeX((float)dx * 0.01f);
                    CosmeticManager.changeY((float)(-dy) * 0.01f);
                    break;
                }
                case 1: {
                    CosmeticManager.changeRotY((float)dx);
                    CosmeticManager.changeRotX((float)dy);
                    break;
                }
                case 2: {
                    CosmeticManager.changeScale((float)(-dy) * 0.01f);
                }
            }
            return true;
        }
        if (this.draggingOrbit) {
            this.camYaw = (float)(((double)this.camYaw - dx * 0.8) % 360.0);
            this.camPitch = Math.max(-85.0f, Math.min(85.0f, this.camPitch + (float)dy * 0.6f));
            return true;
        }
        if (this.draggingPan) {
            this.panX += (float)dx;
            this.panY += (float)dy;
            return true;
        }
        return super.method_25403(event, deltaX, deltaY);
    }

    public boolean method_25406(net.minecraft.class_11909 event) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      int button = event.method_74245();

        if(button==0&&edgeDragging!=0){edgeDragging=0;return true;}
        this.draggingObject = false;
        this.draggingOrbit = false;
        this.draggingPan = false;
        return super.method_25406(event);
    }

    public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= (double)this.vpLeft && mouseX <= (double)this.vpRight && mouseY >= (double)this.vpTop && mouseY <= (double)this.vpBottom) {
            this.camZoom = Math.max(0.4f, Math.min(3.5f, this.camZoom + (float)verticalAmount * 0.15f));
            return true;
        }
        if (rightPanelW>0 && mouseX>=rightPanelX && mouseX<rightPanelX+rightPanelW && mouseY>=panelsTop && mouseY<panelsBottom && propertiesMax>0) {
            propertiesScroll=Math.clamp(propertiesScroll-(int)Math.signum(verticalAmount)*18,0,propertiesMax);rebuildLayout();return true;
        }
        if (leftPanelW>0 && mouseX >= (double)this.leftPanelX && mouseX <= (double)(this.leftPanelX + this.leftPanelW)) {
            int maxScroll = Math.max(0, this.models.size() + 1 - Math.max(0,(panelsBottom-panelsTop-50)/16));
            this.listScroll = Math.max(0, Math.min(maxScroll, this.listScroll - (int)Math.signum(verticalAmount)));
            return true;
        }
        return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean method_25404(net.minecraft.class_11908 event) {
      int keyCode = event.comp_4795();
      int scanCode = event.comp_4796();
      int modifiers = event.comp_4797();

        if (keyCode == 71) {
            this.gizmoMode = GizmoMode.MOVE;
            this.rebuildLayout();
            return true;
        }
        if (keyCode == 82) {
            this.gizmoMode = GizmoMode.ROTATE;
            this.rebuildLayout();
            return true;
        }
        if (keyCode == 83) {
            this.gizmoMode = GizmoMode.SCALE;
            this.rebuildLayout();
            return true;
        }
        return super.method_25404(event);
    }

    public void method_29638(List<Path> paths) {
        int imported = 0;
        try {
            Files.createDirectories(CosmeticModelManager.FOLDER, new FileAttribute[0]);
            for (Path p : paths) {
                String originalName = p.getFileName().toString();
                String name = originalName.toLowerCase(Locale.ROOT);
                boolean supported = CosmeticModelManager.isSupported(name);
                boolean png = name.endsWith(".png");
                if (!supported && !png) continue;
                Files.copy(p, CosmeticModelManager.FOLDER.resolve(originalName), StandardCopyOption.REPLACE_EXISTING);
                if (!supported) continue;
                CosmeticManager.setSelectedModel(originalName);
                ++imported;
            }
            CosmeticModelLoader.clearCache();
            this.loadModels();
            if (imported > 0) {
                this.setStatus("\u0418\u043c\u043f\u043e\u0440\u0442\u0438\u0440\u043e\u0432\u0430\u043d\u043e \u043c\u043e\u0434\u0435\u043b\u0435\u0439: " + imported, 0xfff6d783);
            } else {
                this.setStatus("\u041f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u044e\u0442\u0441\u044f .glb, .bbmodel \u0438 .json", -16264);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
            this.setStatus("\u041e\u0448\u0438\u0431\u043a\u0430 \u0438\u043c\u043f\u043e\u0440\u0442\u0430 \u0444\u0430\u0439\u043b\u0430", -31355);
        }
    }

    private void openFileDialog() {
        if (GraphicsEnvironment.isHeadless()) {
            this.openModelFolder();
            this.setStatus("\u041f\u0435\u0440\u0435\u0442\u0430\u0449\u0438\u0442\u0435 .glb / .bbmodel / .json \u043f\u0440\u044f\u043c\u043e \u0432 \u043e\u043a\u043d\u043e \u0438\u0433\u0440\u044b", -16264);
            return;
        }
        try {
            Files.createDirectories(CosmeticModelManager.FOLDER, new FileAttribute[0]);
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("\u0412\u044b\u0431\u0435\u0440\u0438 \u043c\u043e\u0434\u0435\u043b\u044c \u0430\u043a\u0441\u0435\u0441\u0441\u0443\u0430\u0440\u0430");
            chooser.setFileFilter(new FileNameExtensionFilter("3D-\u043c\u043e\u0434\u0435\u043b\u0438 (*.glb, *.bbmodel, *.json)", "glb", "bbmodel", "json"));
            if (chooser.showOpenDialog(null) == 0) {
                File f = chooser.getSelectedFile();
                String name = f.getName();
                if (!CosmeticModelManager.isSupported(name)) {
                    this.setStatus("\u041d\u0435\u043f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u043c\u044b\u0439 \u0444\u043e\u0440\u043c\u0430\u0442", -31355);
                    return;
                }
                Files.copy(f.toPath(), CosmeticModelManager.FOLDER.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                CosmeticModelLoader.clearCache();
                CosmeticManager.setSelectedModel(name);
                this.loadModels();
                this.setStatus("\u0417\u0430\u0433\u0440\u0443\u0436\u0435\u043d\u0430 \u043c\u043e\u0434\u0435\u043b\u044c: " + name, 0xfff6d783);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            this.setStatus("\u041e\u0448\u0438\u0431\u043a\u0430 \u0432\u044b\u0431\u043e\u0440\u0430 \u0444\u0430\u0439\u043b\u0430", -31355);
        }
    }

    private void openModelFolder() {
        try {
            Files.createDirectories(CosmeticModelManager.FOLDER, new FileAttribute[0]);
            class_156.method_668().method_672(CosmeticModelManager.FOLDER.toFile());
        }
        catch (Exception e) {
            this.setStatus("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u043f\u0430\u043f\u043a\u0443", -31355);
        }
    }

    private void loadModels() {
        this.models.clear();
        this.models.addAll(CosmeticModelManager.getModels());
        this.listScroll = Math.clamp(listScroll, 0, Math.max(0, models.size() + 1 - 6));
    }

    private void setStatus(String text, int color) {
        this.statusText = text;
        this.statusColor = color;
    }

    public void method_25419() {
        if (this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
        }
    }

    private static enum GizmoMode {
        MOVE("\u041f\u0435\u0440\u0435\u043c\u0435\u0449\u0435\u043d\u0438\u0435 [G]"),
        ROTATE("\u0412\u0440\u0430\u0449\u0435\u043d\u0438\u0435 [R]"),
        SCALE("\u041c\u0430\u0441\u0448\u0442\u0430\u0431 [S]");

        final String label;

        private GizmoMode(String label) {
            this.label = label;
        }
    }

    private static interface FloatConsumer {
        public void accept(float var1);
    }
}

