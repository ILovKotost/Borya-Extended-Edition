package ru.tixyyy.boryaskineditor;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.*;
import net.donila.friend.client.BoryaOptions;
import net.donila.friend.client.BoryaUi;
import com.mojang.blaze3d.systems.RenderSystem;

/** New wardrobe: catalog, independent model viewport, command panel. */
public final class BoryaSkinScreen extends class_437 {
    private final class_437 parent;
    private StudioLayout.Wardrobe layout;
    private List<String> skins=List.of();
    private String selected=BoryaSkinEditor.getActiveSkin(), search="", path="", status="Выбери образ. Примерь его перед применением.";
    private final StudioStyle.Edge edge=new StudioStyle.Edge(); private int beforeSearch; private int scroll; private String confirmDelete=""; private long statusAt=class_156.method_658();
    private class_342 filter,input;
    private class_4185 apply,eyes,delete;
    private class_591 previewModel;
    private boolean dragging=false, edgeDragging=false;
    private float modelYaw=25,modelPitch=-6,zoom=1;
    public BoryaSkinScreen(class_437 parent){super(StudioStyle.t("Мастерская Бори"));this.parent=parent;}
    private void say(String s){status=s;statusAt=class_156.method_658();}
    private class_4185 button(String s,int x,int y,int w,int h,Runnable r){return method_37063(net.donila.friend.client.WarmWidgets.button(StudioStyle.t(s),b->r.run()).method_46434(x,y,Math.max(1,w),Math.max(1,h)).method_46431());}
    private int visible(){return Math.max(0,(layout.list().h()-listTop()-2)/layout.row());}
    private void refresh(){skins=BoryaSkinEditor.getAllSkinsWithDefault().stream().filter(s->BoryaSkinEditor.getDisplayName(s).toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))).toList();if(!skins.contains(selected)&&!skins.isEmpty())selected=skins.getFirst();scroll=Math.clamp(scroll,0,Math.max(0,skins.size()-visible()));if(skins.contains(selected)&&visible()>0){int i=skins.indexOf(selected);if(i<scroll)scroll=i;if(i>=scroll+visible())scroll=i-visible()+1;}update();}
    private int listTop(){return layout.list().h()<53?16:34;}
    private boolean valid(){return skins.contains(selected);}
    private void update(){if(apply!=null)apply.field_22763=valid();if(delete!=null){delete.field_22763=valid()&&!BoryaSkinEditor.isDefaultSkin(selected);delete.method_25355(StudioStyle.t(selected.equals(confirmDelete)?"Точно?":"Удалить"));}if(eyes!=null){eyes.field_22763=valid();}}
    @Override protected void method_25426(){
        layout=StudioLayout.wardrobe(field_22789,field_22790);apply=eyes=delete=null;dragging=edgeDragging=false;
        if(previewModel==null){previewModel=new class_591(field_22787.method_31974().method_32072(class_5602.field_27581),true);}
        var l=layout.list();var a=layout.actions();var f=layout.footer();
        filter=new net.donila.friend.client.WarmWidgets.Field(field_22793,l.x()+4,l.y()+(listTop()==16?2:15),l.w()-8,listTop()==16?12:16,StudioStyle.t("Поиск"));filter.method_1880(80);filter.method_1852(search);filter.method_47404(StudioStyle.t("Поиск скина"));filter.method_1863(s->{if(search.isBlank()&&!s.isBlank())beforeSearch=scroll;boolean cancel=s.isBlank();edge.search(cancel);search=s;scroll=0;confirmDelete="";refresh();if(cancel)scroll=Math.clamp(beforeSearch,0,Math.max(0,skins.size()-visible()));});method_37063(filter);
        boolean wide=field_22789>=180; int cols=wide?2:4, rows=8/cols, gap=2, bw=(a.w()-8-(cols-1)*gap)/cols, bh=Math.max(7,Math.min(20,(a.h()-14-(rows-1)*gap)/rows));
        String[] names={"Надеть","Рисовать","Глаза","Удалить","Косметика","Звуки","Фразы","Обновить"};
        Runnable[] actions={this::applySkin,()->{if(valid())field_22787.method_1507(new BoryaPixelEditorScreen(this,selected));},()->{if(valid())field_22787.method_1507(new BoryaEyesScreen(this,selected));},this::deleteSkin,()->field_22787.method_1507(new CosmeticScreen(this)),()->field_22787.method_1507(new BoryaSoundScreen(this)),()->field_22787.method_1507(new BoryaPhraseScreen(this)),()->{BoryaSkinEditor.clearPreviews();refresh();say("Каталог обновлён.");}};
        for(int i=0;i<8;i++){var b=button(names[i],a.x()+4+(i%cols)*(bw+gap),a.y()+(wide?13:4)+(i/cols)*(bh+gap),bw,bh,actions[i]);if(i==0)apply=b;if(i==2)eyes=b;if(i==3)delete=b;}
        int bw2=Math.min(58,Math.max(12,(f.w()-12)/4));int iw=f.w()-3*(bw2+3);input=new net.donila.friend.client.WarmWidgets.Field(field_22793,f.x(),f.y(),iw,f.h(),StudioStyle.t("PNG"));input.method_1880(1024);input.method_1852(path);input.method_47404(StudioStyle.t("Путь к PNG / перетащи файл"));input.method_1863(s->path=s);method_37063(input);
        button("Импорт",f.x()+iw+3,f.y(),bw2,f.h(),this::importPath);button("Папка",f.x()+iw+3+bw2+3,f.y(),bw2,f.h(),()->{try{class_156.method_668().method_672(BoryaSkinEditor.getSkinsDir().toFile());}catch(Exception e){say("Не удалось открыть папку.");}});button("Назад",f.right()-bw2,f.y(),bw2,f.h(),this::method_25419);
        refresh();
    }
    private void applySkin(){if(valid()&&BoryaSkinEditor.selectSkin(selected))say("Образ выбран. Настройки внешности сервера имеют приоритет.");else say("Не удалось применить скин.");}
    private void deleteSkin(){if(!valid()||BoryaSkinEditor.isDefaultSkin(selected))return;if(!selected.equals(confirmDelete)){confirmDelete=selected;update();say("Нажми «Точно?» ещё раз для удаления.");return;}boolean ok=BoryaSkinEditor.deleteSkin(selected);confirmDelete="";selected=BoryaSkinEditor.getActiveSkin();refresh();say(ok?"Скин удалён.":"Не удалось удалить скин.");}
    private void importPath(){try{String s=path.trim();if(s.startsWith("\"")&&s.endsWith("\"")&&s.length()>1)s=s.substring(1,s.length()-1);if(s.isEmpty()){say("Укажи путь к PNG или перетащи его в окно.");return;}method_29638(List.of(Path.of(s)));}catch(Exception e){say("Некорректный путь к файлу.");}}
    @Override public void method_29638(List<Path> paths){int count=0;for(Path p:paths)if(BoryaSkinEditor.importSkin(p))count++;if(count>0){selected=BoryaSkinEditor.getActiveSkin();search="";path="";filter.method_1852("");input.method_1852("");refresh();}say("Импортировано: "+count+" из "+paths.size()+". PNG 64×64 или 64×32.");}
    @Override public void method_25419(){field_22787.method_1507(parent);}
    @Override public void method_25394(class_332 g,int mx,int my,float dt){
        method_25420(g,mx,my,dt);g.method_25294(0,0,field_22789,field_22790,0xff171310);
        var l=layout.list();var p=layout.preview();var a=layout.actions();
        if(field_22790>=135)StudioStyle.header(g,field_22793,field_22789,"М А С Т Е Р С К А Я   Б О Р И","Активен: "+BoryaSkinEditor.getDisplayName(BoryaSkinEditor.getActiveSkin()));
        else StudioStyle.center(g,field_22793,"Гардероб Бори",field_22789/2,5,field_22789-10,StudioStyle.GOLD);
        StudioStyle.panel(g,l);StudioStyle.panel(g,p);StudioStyle.panel(g,a);
        if(listTop()>16)StudioStyle.label(g,field_22793,"ОБРАЗЫ · "+skins.size(),l.x()+5,l.y()+4,l.w()-10,StudioStyle.GOLD);
        for(int i=scroll;i<Math.min(skins.size(),scroll+visible());i++){
            String id=skins.get(i);int y=l.y()+listTop()+(i-scroll)*layout.row();boolean sel=id.equals(selected),active=id.equals(BoryaSkinEditor.getActiveSkin());
            boolean hover=mx>=l.x()+3&&mx<=l.right()-3&&my>=y&&my<=y+layout.row()-2;
            BoryaUi.panel(g,l.x()+3,y,l.right()-3,y+layout.row()-2,sel?StudioStyle.SELECT:(hover?0xff35291f:0xff2b231c),active?0xffffd681:sel?0xffba9564:StudioStyle.LINE);

            int size=layout.row()-4;StudioStyle.head(g,id,l.x()+7,y+1,size);
            String label=BoryaSkinEditor.getDisplayName(id);
            drawRowLabel(g,label,l.x()+10+size,y+(layout.row()-8)/2,l.w()-17-size,sel?StudioStyle.CREAM:StudioStyle.MUTED,hover);
        }
        if(skins.isEmpty())StudioStyle.center(g,field_22793,"Ничего не найдено",(l.x()+l.right())/2,l.y()+listTop()+1,l.w()-8,StudioStyle.MUTED);
        edge.draw(g,l.x(),l.y(),l.right(),l.bottom(),skins.size(),visible(),scroll);
        StudioStyle.label(g,field_22793,"ПРИМЕРКА",p.x()+5,p.y()+4,p.w()-10,StudioStyle.GOLD);
        if(valid()&&p.h()>32&&p.w()>12){int top=p.y()+15,bot=p.bottom()-13;int scale=Math.max(4,(int)(Math.min((p.w()-10)/1.6,(bot-top)/2.35)*zoom));g.method_44379(p.x()+2,top,p.right()-2,bot);try{render3DSkinModel(g,selected,(p.x()+p.right())/2,(top+bot)/2+(int)(scale*.25),scale,p.x()+2,top,p.right()-2,bot);}finally{g.method_44380();}}
        if(p.h()>32)StudioStyle.center(g,field_22793,"ЛКМ: поворот · колёсико",(p.x()+p.right())/2,p.bottom()-10,p.w()-8,StudioStyle.MUTED);
        if(field_22789>=180)StudioStyle.label(g,field_22793,"ИНСТРУМЕНТЫ",a.x()+5,a.y()+3,a.w()-10,StudioStyle.GOLD);

        long age=Math.max(0,class_156.method_658()-statusAt);int count=BoryaOptions.motion()?Math.min(status.length(),(int)Math.min(Integer.MAX_VALUE,age/18)):status.length();if(field_22790>=135)StudioStyle.center(g,field_22793,status.substring(0,count),field_22789/2,field_22790-33,field_22789-12,StudioStyle.CREAM);
        super.method_25394(g,mx,my,dt);
    }
    @Override public boolean method_25402(net.minecraft.class_11909 event, boolean repeatedClick) {
      double x = event.comp_4798();
      double y = event.comp_4799();
      int b = event.method_74245();
if(super.method_25402(event, repeatedClick))return true;if(b==0&&layout.list().hit(x,y)&&x>=layout.list().right()-3){edgeDragging=true;scroll=edge.scrollAt(y,layout.list().y(),layout.list().bottom(),skins.size(),visible());return true;}if(b==0&&layout.preview().hit(x,y)){dragging=true;return true;}if(b==1&&layout.preview().hit(x,y)){modelYaw=25;modelPitch=-6;zoom=1;return true;}if(b==0&&layout.list().hit(x,y)&&y>=layout.list().y()+listTop()){int i=scroll+(int)(y-layout.list().y()-listTop())/layout.row();if(i>=scroll&&i<Math.min(skins.size(),scroll+visible())){selected=skins.get(i);confirmDelete="";update();say("Примеряем: "+BoryaSkinEditor.getDisplayName(selected));return true;}}return false;}
    @Override public boolean method_25403(net.minecraft.class_11909 event, double dx, double dy) {
      double x = event.comp_4798();
      double y = event.comp_4799();
      int b = event.method_74245();
if(b==0&&edgeDragging){scroll=edge.scrollAt(y,layout.list().y(),layout.list().bottom(),skins.size(),visible());return true;}if(b==0&&dragging){modelYaw-=dx*1.5f;modelPitch=Math.clamp(modelPitch+(float)dy,-35,35);return true;}return super.method_25403(event, dx, dy);}
    @Override public boolean method_25406(net.minecraft.class_11909 event) {
      double x = event.comp_4798();
      double y = event.comp_4799();
      int b = event.method_74245();
if(b==0&&edgeDragging){edgeDragging=false;return true;}if(b==0&&dragging){dragging=false;return true;}return super.method_25406(event);}
    @Override public boolean method_25401(double x,double y,double dx,double dy){if(layout.preview().hit(x,y)){zoom=Math.clamp(zoom+(float)dy*.1f,.6f,1.7f);return true;}if(layout.list().hit(x,y)){scroll=Math.clamp(scroll-(int)Math.signum(dy),0,Math.max(0,skins.size()-visible()));return true;}return super.method_25401(x,y,dx,dy);}
    @Override public boolean method_25404(net.minecraft.class_11908 event) {
      int key = event.comp_4795();
      int scan = event.comp_4796();
      int mods = event.comp_4797();
if(input.method_25370()&&(key==257||key==335)){importPath();return true;}if(!input.method_25370()&&!filter.method_25370()&&!skins.isEmpty()&&(key==264||key==265)){int i=Math.clamp(skins.indexOf(selected)+(key==264?1:-1),0,skins.size()-1);selected=skins.get(i);confirmDelete="";refresh();return true;}return super.method_25404(event);}

    private void drawRowLabel(class_332 g,String text,int x,int y,int width,int color,boolean hover){
        if(width<=0)return;
        int full=field_22793.method_1727(text);
        if(full<=width){
            StudioStyle.label(g,field_22793,text,x,y,width,color);
            return;
        }
        String clipped=field_22793.method_27523(text,width);
        if(!hover){
            g.method_27535(field_22793,StudioStyle.t(clipped),x,y,color);
            return;
        }
        long t=class_156.method_658();
        int gap=14;
        int travel=full-width+gap;
        int offset=(int)((t/45L)%Math.max(1,travel));
        g.method_44379(x,y-1,x+width+1,y+10);
        g.method_27535(field_22793,StudioStyle.t(text),x-offset,y,color);
        g.method_27535(field_22793,StudioStyle.t(text),x-offset+full+gap,y,color);
        g.method_44380();
    }

    private void render3DSkinModel(class_332 context, String skinId, int centerX, int centerY, int scale, int left, int top, int right, int bottom) {
        if (this.previewModel == null) {
            return;
        }
        BoryaSkinEditor.PreviewEntry entry = BoryaSkinEditor.getPreviewEntry(skinId);
        class_2960 texture = entry.texture();
        StudioPreview.submit(context, left, top, right, bottom, centerX, centerY, scale, (matrices, consumers) -> {
        matrices.method_22907(class_7833.field_40716.rotationDegrees(180.0f + this.modelYaw));
        matrices.method_22907(class_7833.field_40714.rotationDegrees(this.modelPitch));
        float time = (float)(System.currentTimeMillis() % 60000L) / 1000.0f;
        float idleSwing = BoryaOptions.motion() ? (float)Math.sin(time * 2.2f) * 0.06f : 0f;
        this.previewModel.field_3398.field_3654 = BoryaOptions.motion() ? 0.04f * (float)Math.cos(time * 1.6f) : 0f;
        this.previewModel.field_3398.field_3675 = 0.0f;
        this.previewModel.field_3394.method_32085(this.previewModel.field_3398.method_32084());
        this.previewModel.field_3391.field_3654 = 0.0f;
        this.previewModel.field_3483.method_32085(this.previewModel.field_3391.method_32084());
        this.previewModel.field_3401.field_3654 = idleSwing;
        this.previewModel.field_3401.field_3674 = 0.05f;
        this.previewModel.field_3486.method_32085(this.previewModel.field_3401.method_32084());
        this.previewModel.field_27433.field_3654 = -idleSwing;
        this.previewModel.field_27433.field_3674 = -0.05f;
        this.previewModel.field_3484.method_32085(this.previewModel.field_27433.method_32084());
        this.previewModel.field_3392.field_3654 = 0.0f;
        this.previewModel.field_3479.method_32085(this.previewModel.field_3392.method_32084());
        this.previewModel.field_3397.field_3654 = 0.0f;
        this.previewModel.field_3482.method_32085(this.previewModel.field_3397.method_32084());
        matrices.method_46416(0.0f, -0.75f, 0.0f);
        class_4588 vertexConsumer = consumers.method_73477(net.minecraft.class_12249.method_76000((class_2960)texture));
        this.previewModel.method_60879(matrices, vertexConsumer, 0xF000F0, class_4608.field_21444);
        });
    }

}
