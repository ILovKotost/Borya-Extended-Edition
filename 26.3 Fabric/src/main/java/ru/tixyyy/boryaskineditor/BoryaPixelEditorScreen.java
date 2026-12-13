package ru.tixyyy.boryaskineditor;
import java.util.*;
import net.donila.friend.client.BoryaOptions;

/** Pixel workshop; editing is isolated from the active skin until saved as a copy. */
public final class BoryaPixelEditorScreen extends net.minecraft.client.gui.screens.Screen {
    enum Tool {BRUSH,ERASE,FILL,PICK}
    private static final int[] COLORS={0xff161311,0xff392d29,0xff65483a,0xff92674d,0xffc19b73,0xffffd681,0xffffedcb,0xffad6a72,0xff743e38,0xffe6d6ba,0xff88817a,0xffffffff};
    private final net.minecraft.client.gui.screens.Screen parent;
    private final PixelDocument doc;
    private final boolean loaded;
    private StudioLayout.Paint layout;
    private Tool tool=Tool.BRUSH;
    private int brush=1,color=0xffd5a362,tab=0,ox=0,oy=0,wanted=64,lastX=-1,lastY=-1;
    private boolean mirror=false,grid=true,guide=false,drawing=false,closeArmed=false,clearArmed=false,backView=false,sync=false,textureDirty=true;
    private String name,status="ЛКМ рисует, ПКМ берёт цвет. Колёсико приближает.";
    private long statusAt=net.minecraft.util.Util.getMillis();
    private net.minecraft.client.gui.components.EditBox hex,nameField;
    private net.minecraft.client.renderer.texture.DynamicTexture texture;
    private net.minecraft.resources.Identifier textureId;
    private final List<int[]> palette=new ArrayList<>();
    private net.minecraft.client.gui.components.Button undoButton,redoButton;
    public BoryaPixelEditorScreen(net.minecraft.client.gui.screens.Screen parent,String id){super(StudioStyle.t("Пиксельная мастерская"));this.parent=parent;int[] p=BoryaSkinEditor.getEditablePixels(id);loaded=p!=null&&p.length==4096;doc=new PixelDocument(loaded?p:new int[4096]);name=BoryaSkinEditor.isDefaultSkin(id)?"Мой Боря":id.replaceFirst("(?i)\\.png$","");if(!loaded)say("Скин не прочитан. Открыт пустой холст; исходник не изменён.");}
    private void say(String s){status=s;statusAt=net.minecraft.util.Util.getMillis();}
    private net.minecraft.client.gui.components.Button button(String s,int x,int y,int w,int h,Runnable r){return addRenderableWidget(net.donila.friend.client.WarmWidgets.button(StudioStyle.t(s),b->r.run()).bounds(x,y,Math.max(1,w),Math.max(1,h)).build());}
    private void update(){textureDirty=true;closeArmed=false;clearArmed=false;if(undoButton!=null)undoButton.active=doc.canUndo();if(redoButton!=null)redoButton.active=doc.canRedo();}
    private void rebuild(){clearWidgets();init();}
    @Override protected void init(){
        doc.end();drawing=false;layout=StudioLayout.paint(width,height,wanted);ox=Math.clamp(ox,0,64-layout.side());oy=Math.clamp(oy,0,64-layout.side());palette.clear();hex=null;nameField=null;undoButton=redoButton=null;
        var r=layout.tools();var f=layout.footer();int x=r.x()+4, w=r.w()-8, gap=2, hw=(w-gap)/2;
        String[] tabs={"Кисть","Цвет","Файл","Вид"};int tw=(w-3*gap)/4;for(int i=0;i<4;i++){final int index=i;button((i==tab?"· ":"")+tabs[i],x+i*(tw+gap),r.y()+3,tw,15,()->{tab=index;rebuild();});}
        int y=r.y()+21;int step=Math.max(7,Math.min(19,(r.h()-23)/5)),bh=step-1;
        if(tab==0){Tool[] ts=Tool.values();String[] labels={"Кисть","Ластик","Заливка","Пипетка"};for(int i=0;i<4;i++){final Tool t=ts[i];button((tool==t?"· ":"")+labels[i],x+(i%2)*(hw+gap),y+(i/2)*step,hw,bh,()->{tool=t;rebuild();});}y+=2*step;
            button("Размер: "+brush,x,y,hw,bh,()->{brush=brush%8+1;rebuild();});button("Зеркало: "+(mirror?"да":"нет"),x+hw+gap,y,hw,bh,()->{mirror=!mirror;rebuild();});y+=step;
            button("Сетка: "+(grid?"да":"нет"),x,y,hw,bh,()->{grid=!grid;rebuild();});button("UV: "+(guide?"да":"нет"),x+hw+gap,y,hw,bh,()->{guide=!guide;rebuild();});y+=step;
            button("Весь скин",x,y,hw,bh,()->{wanted=64;ox=oy=0;rebuild();});button("Обзор",x+hw+gap,y,hw,bh,()->{tab=3;rebuild();});
        }else if(tab==1){hex=new net.donila.friend.client.WarmWidgets.Field(font,x,y,w,Math.min(16,bh+2),StudioStyle.t("HEX"));hex.setMaxLength(9);hex.setValue(hex());hex.setResponder(s->{if(sync)return;try{String v=s.replace("#","");if(v.length()==6)setColor((int)Long.parseLong(v,16)|0xff000000,false);else if(v.length()==8)setColor((int)Long.parseLong(v,16),false);}catch(NumberFormatException ignored){}});addRenderableWidget(hex);y+=step;
            int sw=Math.max(4,Math.min(Math.min(14,(w-5*gap)/6),Math.max(4,(r.bottom()-y-5)/2-2)));for(int i=0;i<COLORS.length;i++)palette.add(new int[]{x+i%6*(sw+gap),y+i/6*(sw+gap),sw,COLORS[i]});y+=2*(sw+gap)+2;
            if(y+10<r.bottom()){button(backView?"Вид: спина":"Вид: лицо",x,y,w,Math.min(15,r.bottom()-y-1),()->{backView=!backView;rebuild();});}
        }else if(tab==2){ nameField=new net.donila.friend.client.WarmWidgets.Field(font,x,y,w,Math.min(18,bh+3),StudioStyle.t("Имя копии"));nameField.setMaxLength(48);nameField.setValue(name);nameField.setResponder(s->name=s);addRenderableWidget(nameField);y+=step+3;
            button("Сохранить копию",x,y,w,bh,this::save);y+=step;
            button(clearArmed?"Точно очистить?":"Очистить холст",x,y,w,bh,()->{if(!clearArmed){clearArmed=true;rebuild();say("Нажми ещё раз. Исходный скин не будет удалён.");}else{doc.clear();update();rebuild();say("Холст очищен.");}});y+=step;
            button("Прозрачный цвет",x,y,w,bh,()->{setColor(0,true);say("Выбран прозрачный цвет.");});
        }else{button(backView?"Вид: спина":"Вид: лицо",x,y,w,Math.min(16,bh+3),()->{backView=!backView;rebuild();});}
        int fw=(f.w()-4*gap)/5;undoButton=button("↶ Отмена",f.x(),f.y(),fw,f.h(),()->{doc.undo();update();say("Отмена.");});redoButton=button("↷ Повтор",f.x()+fw+gap,f.y(),fw,f.h(),()->{doc.redo();update();say("Повтор.");});button("− Зум",f.x()+2*(fw+gap),f.y(),fw,f.h(),()->zoom(false,ox+layout.side()/2,oy+layout.side()/2));button("+ Зум",f.x()+3*(fw+gap),f.y(),fw,f.h(),()->zoom(true,ox+layout.side()/2,oy+layout.side()/2));button("Назад",f.x()+4*(fw+gap),f.y(),f.right()-(f.x()+4*(fw+gap)),f.h(),this::onClose);undoButton.active=doc.canUndo();redoButton.active=doc.canRedo();
    }
    private String hex(){return String.format(Locale.ROOT,"#%08X",color);}
    private void setColor(int c,boolean refreshField){color=c;if(refreshField&&hex!=null){sync=true;hex.setValue(hex());sync=false;}}
    private void zoom(boolean in,int px,int py){int old=layout.side(),next=in?Math.max(8,old/2):Math.min(64,old*2);if(next==old)return;wanted=next;ox=Math.clamp(px-next/2,0,64-next);oy=Math.clamp(py-next/2,0,64-next);rebuild();}
    private void pan(int dx,int dy){ox=Math.clamp(ox+dx,0,64-layout.side());oy=Math.clamp(oy+dy,0,64-layout.side());}
    private int cx(double x){return Math.clamp(ox+(int)((x-layout.canvas().x())/layout.pixel()),ox,ox+layout.side()-1);}
    private int cy(double y){return Math.clamp(oy+(int)((y-layout.canvas().y())/layout.pixel()),oy,oy+layout.side()-1);}
    private void save(){doc.end();String id=BoryaSkinEditor.savePixels(name,doc.copy());if(id!=null){doc.saved();update();say("Сохранено и надето: "+id);}else say("Не удалось записать PNG. Изменения остались на холсте.");}
    private void ensureTexture(){if(texture==null){textureId=net.donila.friend.McFriend.id("borya_studio_canvas");texture=new net.minecraft.client.renderer.texture.DynamicTexture(textureId::toString,64,64,true);minecraft.getTextureManager().register(textureId,texture);textureDirty=true;}if(textureDirty){int[] p=doc.copy();var img=texture.getPixels();for(int y=0;y<64;y++)for(int x=0;x<64;x++){int c=p[y*64+x];img.setPixel(x,y,c);}texture.upload();textureDirty=false;}}
    private void drawPart(net.minecraft.client.gui.GuiGraphicsExtractor g,int sx,int sy,int sw,int sh,int x,int y,int s){g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textureId, x, y, (float)sx, (float)sy, sw*s, sh*s, sw, sh, 64, 64);}
    private void preview(net.minecraft.client.gui.GuiGraphicsExtractor g,int x,int y,int s){int head=backView?24:8,body=backView?32:20,arm=backView?51:44,leg=backView?12:4;
        drawPart(g,head,8,8,8,x+4*s,y,s);drawPart(g,body,20,8,12,x+4*s,y+8*s,s);
        drawPart(g,arm,20,3,12,x+(backView?12:1)*s,y+8*s,s);drawPart(g,backView?43:36,52,3,12,x+(backView?1:12)*s,y+8*s,s);
        drawPart(g,leg,20,4,12,x+(backView?8:4)*s,y+20*s,s);drawPart(g,backView?28:20,52,4,12,x+(backView?4:8)*s,y+20*s,s);
        drawPart(g,head+32,8,8,8,x+4*s,y,s);drawPart(g,body,36,8,12,x+4*s,y+8*s,s);drawPart(g,arm,36,3,12,x+(backView?12:1)*s,y+8*s,s);drawPart(g,backView?59:52,52,Math.min(3,64-(backView?59:52)),12,x+(backView?1:12)*s,y+8*s,s);drawPart(g,leg,36,4,12,x+(backView?8:4)*s,y+20*s,s);drawPart(g,backView?12:4,52,4,12,x+(backView?4:8)*s,y+20*s,s);}
    @Override public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g,int mx,int my,float dt){extractBackground(g,mx,my,dt);g.fill(0,0,width,height,0xff171310);ensureTexture();var r=layout.canvas();var t=layout.tools();int p=layout.pixel(),side=layout.side();StudioStyle.header(g,font,width,"П И К С Е Л Ь Н А Я   М А С Т Е Р С К А Я",name+(doc.dirty()?" *":"")+" · "+side+"×"+side+" · "+hex());StudioStyle.panel(g,t);
        for(int y=0;y<side;y+=4)for(int x=0;x<side;x+=4)g.fill(r.x()+x*p,r.y()+y*p,r.x()+Math.min(side,x+4)*p,r.y()+Math.min(side,y+4)*p,((x+y)/4%2==0?0xff594e43:0xff3d342d));g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, textureId, r.x(), r.y(), (float)ox, (float)oy, r.w(), r.h(), side, side, 64, 64);
        if(grid&&p>=3){for(int i=1;i<side;i++){g.fill(r.x()+i*p,r.y(),r.x()+i*p+1,r.bottom(),0x33514332);g.fill(r.x(),r.y()+i*p,r.right(),r.y()+i*p+1,0x33514332);}}if(guide){g.enableScissor(r.x(),r.y(),r.right(),r.bottom());try{for(int j=0;j<=64;j+=16){int xx=r.x()+(j-ox)*p,yy=r.y()+(j-oy)*p;g.fill(xx,r.y(),xx+1,r.bottom(),0xccd7a956);g.fill(r.x(),yy,r.right(),yy+1,0xccd7a956);}}finally{g.disableScissor();}}
        if(r.hit(mx,my)){int x=r.x()+(cx(mx)-ox)*p,y=r.y()+(cy(my)-oy)*p;g.outline(x,y,p,p,StudioStyle.GOLD);}
        for(int[] s:palette){g.fill(s[0],s[1],s[0]+s[2],s[1]+s[2],s[3]);if(s[3]==color)g.outline(s[0]-1,s[1]-1,s[2]+2,s[2]+2,StudioStyle.GOLD);}
        // Independent, live front/back preview in remaining panel space. At tiny GUI scales it is intentionally hidden.
        int top=t.y()+(tab==3?43:tab==1?83:21+5*Math.max(7,Math.min(19,(t.h()-23)/5)));int space=t.bottom()-top-4;int scale=Math.min(tab==3?6:3,Math.min((t.w()-8)/16,space/32));if(scale>=1)preview(g,t.x()+(t.w()-16*scale)/2,top,scale);
        long age=Math.max(0,net.minecraft.util.Util.getMillis()-statusAt);int count=BoryaOptions.motion()?Math.min(status.length(),(int)Math.min(Integer.MAX_VALUE,age/18)):status.length();StudioStyle.center(g,font,status.substring(0,count),width/2,height-33,width-12,StudioStyle.CREAM);super.extractRenderState(g,mx,my,dt);}
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean repeatedClick) {
      double x = event.x();
      double y = event.y();
      int b = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
for(int[] s:palette)if(b==0&&x>=s[0]&&x<s[0]+s[2]&&y>=s[1]&&y<s[1]+s[2]){setColor(s[3],true);return true;}if(super.mouseClicked(event, repeatedClick))return true;if(!layout.canvas().hit(x,y))return false;int a=cx(x),c=cy(y);if(b==1||tool==Tool.PICK){setColor(doc.get(a,c),true);say("Цвет: "+hex());return true;}if(b!=0)return false;doc.begin();if(tool==Tool.FILL){doc.fill(a,c,color,ox,oy,layout.side());doc.end();update();}else{drawing=true;lastX=a;lastY=c;doc.stamp(a,c,brush,tool==Tool.ERASE?0:color,ox,oy,layout.side(),mirror);textureDirty=true;}return true;}
    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
      double x = event.x();
      double y = event.y();
      int b = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(b==0&&drawing){if(!layout.canvas().hit(x,y)){lastX=lastY=-1;return true;}int a=cx(x),c=cy(y);if(lastX<0)doc.stamp(a,c,brush,tool==Tool.ERASE?0:color,ox,oy,layout.side(),mirror);else doc.line(lastX,lastY,a,c,brush,tool==Tool.ERASE?0:color,ox,oy,layout.side(),mirror);lastX=a;lastY=c;textureDirty=true;return true;}return super.mouseDragged(event, dx, dy);}
    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
      double x = event.x();
      double y = event.y();
      int b = net.donila.friend.client.BoryaMouseButtons.screenButton(event);
if(b==0&&drawing){drawing=false;doc.end();update();return true;}return super.mouseReleased(event);}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){if(layout.canvas().hit(x,y)&&dy!=0){zoom(dy>0,cx(x),cy(y));return true;}return super.mouseScrolled(x,y,dx,dy);}
    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
      int key = event.key();
      int scan = event.keycode();
      int mods = event.modifiers();
if(event.hasControlDownWithQuirk()){if(key==com.mojang.blaze3d.platform.InputConstants.KEY_Z){if(event.hasShiftDown())doc.redo();else doc.undo();update();return true;}if(key==com.mojang.blaze3d.platform.InputConstants.KEY_Y){doc.redo();update();return true;}if(key==com.mojang.blaze3d.platform.InputConstants.KEY_S){save();return true;}}if((hex!=null&&hex.isFocused())||(nameField!=null&&nameField.isFocused()))return super.keyPressed(event);int delta=Math.max(1,layout.side()/4);switch(key){case com.mojang.blaze3d.platform.InputConstants.KEY_LEFT->pan(-delta,0);case com.mojang.blaze3d.platform.InputConstants.KEY_RIGHT->pan(delta,0);case com.mojang.blaze3d.platform.InputConstants.KEY_UP->pan(0,-delta);case com.mojang.blaze3d.platform.InputConstants.KEY_DOWN->pan(0,delta);case com.mojang.blaze3d.platform.InputConstants.KEY_B->{tool=Tool.BRUSH;rebuild();}case com.mojang.blaze3d.platform.InputConstants.KEY_E->{tool=Tool.ERASE;rebuild();}case com.mojang.blaze3d.platform.InputConstants.KEY_F->{tool=Tool.FILL;rebuild();}case com.mojang.blaze3d.platform.InputConstants.KEY_I->{tool=Tool.PICK;rebuild();}default->{return super.keyPressed(event);}}return true;}
    @Override public void onClose(){doc.end();if(doc.dirty()&&!closeArmed){closeArmed=true;say("Изменения не сохранены. Esc / Назад ещё раз — выйти без сохранения.");return;}minecraft.gui.setScreen(parent);}
    @Override public void removed(){if(textureId!=null){minecraft.getTextureManager().release(textureId);textureId=null;texture=null;}super.removed();}
}
