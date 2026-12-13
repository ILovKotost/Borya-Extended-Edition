package ru.tixyyy.boryaskineditor;
import java.nio.file.Path;
import java.util.*;
import net.donila.friend.client.BoryaOptions;
import net.donila.friend.client.BoryaUi;
import com.mojang.blaze3d.systems.RenderSystem;

/** New wardrobe: catalog, independent model viewport, command panel. */
public final class BoryaSkinScreen extends net.minecraft.client.gui.screens.Screen {
    private final net.minecraft.client.gui.screens.Screen parent;
    private StudioLayout.Wardrobe layout;
    private List<String> skins=List.of();
    private String selected=BoryaSkinEditor.getActiveSkin(), search="", path="", status="Выбери образ. Примерь его перед применением.";
    private final StudioStyle.Edge edge=new StudioStyle.Edge(); private int beforeSearch; private int scroll; private String confirmDelete=""; private long statusAt=net.minecraft.util.Util.getMillis();
    private net.minecraft.client.gui.components.EditBox filter,input;
    private net.minecraft.client.gui.components.Button apply,eyes,delete;
    private net.minecraft.client.model.player.PlayerModel previewModel;
    private boolean dragging=false, edgeDragging=false;
    private float modelYaw=25,modelPitch=-6,zoom=1;
    public BoryaSkinScreen(net.minecraft.client.gui.screens.Screen parent){super(StudioStyle.t("Мастерская Бори"));this.parent=parent;}
    private void say(String s){status=s;statusAt=net.minecraft.util.Util.getMillis();}
    private net.minecraft.client.gui.components.Button button(String s,int x,int y,int w,int h,Runnable r){return addRenderableWidget(net.donila.friend.client.WarmWidgets.button(StudioStyle.t(s),b->r.run()).bounds(x,y,Math.max(1,w),Math.max(1,h)).build());}
    private int visible(){return Math.max(0,(layout.list().h()-listTop()-2)/layout.row());}
    private void refresh(){skins=BoryaSkinEditor.getAllSkinsWithDefault().stream().filter(s->BoryaSkinEditor.getDisplayName(s).toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))).toList();if(!skins.contains(selected)&&!skins.isEmpty())selected=skins.getFirst();scroll=Math.clamp(scroll,0,Math.max(0,skins.size()-visible()));if(skins.contains(selected)&&visible()>0){int i=skins.indexOf(selected);if(i<scroll)scroll=i;if(i>=scroll+visible())scroll=i-visible()+1;}update();}
    private int listTop(){return layout.list().h()<53?16:34;}
    private boolean valid(){return skins.contains(selected);}
    private void update(){if(apply!=null)apply.active=valid();if(delete!=null){delete.active=valid()&&!BoryaSkinEditor.isDefaultSkin(selected);delete.setMessage(StudioStyle.t(selected.equals(confirmDelete)?"Точно?":"Удалить"));}if(eyes!=null){eyes.active=valid();}}
    @Override protected void init(){
        layout=StudioLayout.wardrobe(width,height);apply=eyes=delete=null;dragging=edgeDragging=false;
        if(previewModel==null){previewModel=new net.minecraft.client.model.player.PlayerModel(minecraft.getEntityModels().bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM),true);}
        var l=layout.list();var a=layout.actions();var f=layout.footer();
        filter=new net.donila.friend.client.WarmWidgets.Field(font,l.x()+4,l.y()+(listTop()==16?2:15),l.w()-8,listTop()==16?12:16,StudioStyle.t("Поиск"));filter.setMaxLength(80);filter.setValue(search);filter.setHint(StudioStyle.t("Поиск скина"));filter.setResponder(s->{if(search.isBlank()&&!s.isBlank())beforeSearch=scroll;boolean cancel=s.isBlank();edge.search(cancel);search=s;scroll=0;confirmDelete="";refresh();if(cancel)scroll=Math.clamp(beforeSearch,0,Math.max(0,skins.size()-visible()));});addRenderableWidget(filter);
        boolean wide=width>=180; int cols=wide?2:4, rows=8/cols, gap=2, bw=(a.w()-8-(cols-1)*gap)/cols, bh=Math.max(7,Math.min(20,(a.h()-14-(rows-1)*gap)/rows));
        String[] names={"Надеть","Рисовать","Глаза","Удалить","Косметика","Звуки","Фразы","Обновить"};
        Runnable[] actions={this::applySkin,()->{if(valid())minecraft.gui.setScreen(new BoryaPixelEditorScreen(this,selected));},()->{if(valid())minecraft.gui.setScreen(new BoryaEyesScreen(this,selected));},this::deleteSkin,()->minecraft.gui.setScreen(new CosmeticScreen(this)),()->minecraft.gui.setScreen(new BoryaSoundScreen(this)),()->minecraft.gui.setScreen(new BoryaPhraseScreen(this)),()->{BoryaSkinEditor.clearPreviews();refresh();say("Каталог обновлён.");}};
        for(int i=0;i<8;i++){var b=button(names[i],a.x()+4+(i%cols)*(bw+gap),a.y()+(wide?13:4)+(i/cols)*(bh+gap),bw,bh,actions[i]);if(i==0)apply=b;if(i==2)eyes=b;if(i==3)delete=b;}
        int bw2=Math.min(58,Math.max(12,(f.w()-12)/4));int iw=f.w()-3*(bw2+3);input=new net.donila.friend.client.WarmWidgets.Field(font,f.x(),f.y(),iw,f.h(),StudioStyle.t("PNG"));input.setMaxLength(1024);input.setValue(path);input.setHint(StudioStyle.t("Путь к PNG / перетащи файл"));input.setResponder(s->path=s);addRenderableWidget(input);
        button("Импорт",f.x()+iw+3,f.y(),bw2,f.h(),this::importPath);button("Папка",f.x()+iw+3+bw2+3,f.y(),bw2,f.h(),()->{try{java.awt.Desktop.getDesktop().open(BoryaSkinEditor.getSkinsDir().toFile());}catch(Exception e){say("Не удалось открыть папку.");}});button("Назад",f.right()-bw2,f.y(),bw2,f.h(),this::onClose);
        refresh();
    }
    private void applySkin(){if(valid()&&BoryaSkinEditor.selectSkin(selected))say("Образ выбран. Настройки внешности сервера имеют приоритет.");else say("Не удалось применить скин.");}
    private void deleteSkin(){if(!valid()||BoryaSkinEditor.isDefaultSkin(selected))return;if(!selected.equals(confirmDelete)){confirmDelete=selected;update();say("Нажми «Точно?» ещё раз для удаления.");return;}boolean ok=BoryaSkinEditor.deleteSkin(selected);confirmDelete="";selected=BoryaSkinEditor.getActiveSkin();refresh();say(ok?"Скин удалён.":"Не удалось удалить скин.");}
    private void importPath(){try{String s=path.trim();if(s.startsWith("\"")&&s.endsWith("\"")&&s.length()>1)s=s.substring(1,s.length()-1);if(s.isEmpty()){say("Укажи путь к PNG или перетащи его в окно.");return;}onFilesDrop(List.of(Path.of(s)));}catch(Exception e){say("Некорректный путь к файлу.");}}
    @Override public void onFilesDrop(List<Path> paths){int count=0;for(Path p:paths)if(BoryaSkinEditor.importSkin(p))count++;if(count>0){selected=BoryaSkinEditor.getActiveSkin();search="";path="";filter.setValue("");input.setValue("");refresh();}say("Импортировано: "+count+" из "+paths.size()+". PNG 64×64 или 64×32.");}
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
    @Override public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g,int mx,int my,float dt){
        extractBackground(g,mx,my,dt);g.fill(0,0,width,height,0xff171310);
        var l=layout.list();var p=layout.preview();var a=layout.actions();
        if(height>=135)StudioStyle.header(g,font,width,"М А С Т Е Р С К А Я   Б О Р И","Активен: "+BoryaSkinEditor.getDisplayName(BoryaSkinEditor.getActiveSkin()));
        else StudioStyle.center(g,font,"Гардероб Бори",width/2,5,width-10,StudioStyle.GOLD);
        StudioStyle.panel(g,l);StudioStyle.panel(g,p);StudioStyle.panel(g,a);
        if(listTop()>16)StudioStyle.label(g,font,"ОБРАЗЫ · "+skins.size(),l.x()+5,l.y()+4,l.w()-10,StudioStyle.GOLD);
        for(int i=scroll;i<Math.min(skins.size(),scroll+visible());i++){
            String id=skins.get(i);int y=l.y()+listTop()+(i-scroll)*layout.row();boolean sel=id.equals(selected),active=id.equals(BoryaSkinEditor.getActiveSkin());
            boolean hover=mx>=l.x()+3&&mx<=l.right()-3&&my>=y&&my<=y+layout.row()-2;
            BoryaUi.panel(g,l.x()+3,y,l.right()-3,y+layout.row()-2,sel?StudioStyle.SELECT:(hover?0xff35291f:0xff2b231c),active?0xffffd681:sel?0xffba9564:StudioStyle.LINE);

            int size=layout.row()-4;StudioStyle.head(g,id,l.x()+7,y+1,size);
            String label=BoryaSkinEditor.getDisplayName(id);
            drawRowLabel(g,label,l.x()+10+size,y+(layout.row()-8)/2,l.w()-17-size,sel?StudioStyle.CREAM:StudioStyle.MUTED,hover);
        }
        if(skins.isEmpty())StudioStyle.center(g,font,"Ничего не найдено",(l.x()+l.right())/2,l.y()+listTop()+1,l.w()-8,StudioStyle.MUTED);
        edge.draw(g,l.x(),l.y(),l.right(),l.bottom(),skins.size(),visible(),scroll);
        StudioStyle.label(g,font,"ПРИМЕРКА",p.x()+5,p.y()+4,p.w()-10,StudioStyle.GOLD);
        if(valid()&&p.h()>32&&p.w()>12){int top=p.y()+15,bot=p.bottom()-13;int scale=Math.max(4,(int)(Math.min((p.w()-10)/1.6,(bot-top)/2.35)*zoom));g.enableScissor(p.x()+2,top,p.right()-2,bot);try{render3DSkinModel(g,selected,(p.x()+p.right())/2,(top+bot)/2+(int)(scale*.25),scale,p.x()+2,top,p.right()-2,bot);}finally{g.disableScissor();}}
        if(p.h()>32)StudioStyle.center(g,font,"ЛКМ: поворот · колёсико",(p.x()+p.right())/2,p.bottom()-10,p.w()-8,StudioStyle.MUTED);
        if(width>=180)StudioStyle.label(g,font,"ИНСТРУМЕНТЫ",a.x()+5,a.y()+3,a.w()-10,StudioStyle.GOLD);

        long age=Math.max(0,net.minecraft.util.Util.getMillis()-statusAt);int count=BoryaOptions.motion()?Math.min(status.length(),(int)Math.min(Integer.MAX_VALUE,age/18)):status.length();if(height>=135)StudioStyle.center(g,font,status.substring(0,count),width/2,height-33,width-12,StudioStyle.CREAM);
        super.extractRenderState(g,mx,my,dt);
    }
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean repeatedClick) {
      double x = event.x();
      double y = event.y();
      int b = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(super.mouseClicked(event, repeatedClick))return true;if(b==0&&layout.list().hit(x,y)&&x>=layout.list().right()-3){edgeDragging=true;scroll=edge.scrollAt(y,layout.list().y(),layout.list().bottom(),skins.size(),visible());return true;}if(b==0&&layout.preview().hit(x,y)){dragging=true;return true;}if(b==1&&layout.preview().hit(x,y)){modelYaw=25;modelPitch=-6;zoom=1;return true;}if(b==0&&layout.list().hit(x,y)&&y>=layout.list().y()+listTop()){int i=scroll+(int)(y-layout.list().y()-listTop())/layout.row();if(i>=scroll&&i<Math.min(skins.size(),scroll+visible())){selected=skins.get(i);confirmDelete="";update();say("Примеряем: "+BoryaSkinEditor.getDisplayName(selected));return true;}}return false;}
    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
      double x = event.x();
      double y = event.y();
      int b = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(b==0&&edgeDragging){scroll=edge.scrollAt(y,layout.list().y(),layout.list().bottom(),skins.size(),visible());return true;}if(b==0&&dragging){modelYaw-=dx*1.5f;modelPitch=Math.clamp(modelPitch+(float)dy,-35,35);return true;}return super.mouseDragged(event, dx, dy);}
    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
      double x = event.x();
      double y = event.y();
      int b = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(b==0&&edgeDragging){edgeDragging=false;return true;}if(b==0&&dragging){dragging=false;return true;}return super.mouseReleased(event);}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){if(layout.preview().hit(x,y)){zoom=Math.clamp(zoom+(float)dy*.1f,.6f,1.7f);return true;}if(layout.list().hit(x,y)){scroll=Math.clamp(scroll-(int)Math.signum(dy),0,Math.max(0,skins.size()-visible()));return true;}return super.mouseScrolled(x,y,dx,dy);}
    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
      int key = event.key();
      int scan = event.keycode();
      int mods = event.modifiers();
if(input.isFocused()&&(key==com.mojang.blaze3d.platform.InputConstants.KEY_RETURN||key==com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER)){importPath();return true;}if(!input.isFocused()&&!filter.isFocused()&&!skins.isEmpty()&&(key==com.mojang.blaze3d.platform.InputConstants.KEY_DOWN||key==com.mojang.blaze3d.platform.InputConstants.KEY_UP)){int i=Math.clamp(skins.indexOf(selected)+(key==com.mojang.blaze3d.platform.InputConstants.KEY_DOWN?1:-1),0,skins.size()-1);selected=skins.get(i);confirmDelete="";refresh();return true;}return super.keyPressed(event);}

    private void drawRowLabel(net.minecraft.client.gui.GuiGraphicsExtractor g,String text,int x,int y,int width,int color,boolean hover){
        if(width<=0)return;
        int full=font.width(text);
        if(full<=width){
            StudioStyle.label(g,font,text,x,y,width,color);
            return;
        }
        String clipped=font.plainSubstrByWidth(text,width);
        if(!hover){
            g.text(font,StudioStyle.t(clipped),x,y,color);
            return;
        }
        long t=net.minecraft.util.Util.getMillis();
        int gap=14;
        int travel=full-width+gap;
        int offset=(int)((t/45L)%Math.max(1,travel));
        g.enableScissor(x,y-1,x+width+1,y+10);
        g.text(font,StudioStyle.t(text),x-offset,y,color);
        g.text(font,StudioStyle.t(text),x-offset+full+gap,y,color);
        g.disableScissor();
    }

    private void render3DSkinModel(net.minecraft.client.gui.GuiGraphicsExtractor context, String skinId, int centerX, int centerY, int scale, int left, int top, int right, int bottom) {
        if (this.previewModel == null) {
            return;
        }
        BoryaSkinEditor.PreviewEntry entry = BoryaSkinEditor.getPreviewEntry(skinId);
        net.minecraft.resources.Identifier texture = entry.texture();
        StudioPreview.submit(context, left, top, right, bottom, centerX, centerY, scale, (matrices, consumers) -> {
        matrices.rotate(com.mojang.math.Axis.YP.rotationDegrees(this.modelYaw));
        matrices.rotate(com.mojang.math.Axis.XP.rotationDegrees(this.modelPitch));
        float time = (float)(System.currentTimeMillis() % 60000L) / 1000.0f;
        float idleSwing = BoryaOptions.motion() ? (float)Math.sin(time * 2.2f) * 0.06f : 0f;
        this.previewModel.head.xRot = BoryaOptions.motion() ? 0.04f * (float)Math.cos(time * 1.6f) : 0f;
        this.previewModel.head.yRot = 0.0f;
        this.previewModel.hat.loadPose(this.previewModel.head.storePose());
        this.previewModel.body.xRot = 0.0f;
        this.previewModel.jacket.loadPose(this.previewModel.body.storePose());
        this.previewModel.rightArm.xRot = idleSwing;
        this.previewModel.rightArm.zRot = 0.05f;
        this.previewModel.rightSleeve.loadPose(this.previewModel.rightArm.storePose());
        this.previewModel.leftArm.xRot = -idleSwing;
        this.previewModel.leftArm.zRot = -0.05f;
        this.previewModel.leftSleeve.loadPose(this.previewModel.leftArm.storePose());
        this.previewModel.rightLeg.xRot = 0.0f;
        this.previewModel.rightPants.loadPose(this.previewModel.rightLeg.storePose());
        this.previewModel.leftLeg.xRot = 0.0f;
        this.previewModel.leftPants.loadPose(this.previewModel.leftLeg.storePose());
        matrices.translate(0.0f, -0.75f, 0.0f);
        com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer = consumers.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent((net.minecraft.resources.Identifier)texture));
        this.previewModel.renderToBuffer(matrices, vertexConsumer, 0xF000F0, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, -1);
        });
    }

}
