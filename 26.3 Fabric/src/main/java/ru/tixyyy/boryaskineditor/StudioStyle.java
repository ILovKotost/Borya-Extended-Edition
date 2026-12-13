package ru.tixyyy.boryaskineditor;
import net.donila.friend.client.BoryaUi;
final class StudioStyle {
    static final int BG=0xff171310,PANEL=0xff241e19,LINE=0xff795b39,GOLD=0xffffd681,CREAM=0xfff8ead8,MUTED=0xffc7aa8b,SELECT=0xff483420;
    static net.minecraft.network.chat.Component t(String s){return net.minecraft.network.chat.Component.literal(s);}
    static void panel(net.minecraft.client.gui.GuiGraphicsExtractor g,StudioLayout.Rect r){if(r.w()>0&&r.h()>0)BoryaUi.panel(g,r.x(),r.y(),r.right(),r.bottom(),PANEL,LINE);}
    static void label(net.minecraft.client.gui.GuiGraphicsExtractor g,net.minecraft.client.gui.Font f,String s,int x,int y,int width,int c){if(width>0)g.text(f,t(f.plainSubstrByWidth(s,width)),x,y,c);}
    static void center(net.minecraft.client.gui.GuiGraphicsExtractor g,net.minecraft.client.gui.Font f,String s,int x,int y,int width,int c){if(width>0)g.centeredText(f,t(f.plainSubstrByWidth(s,width)),x,y,c);}
    static void head(net.minecraft.client.gui.GuiGraphicsExtractor g,String id,int x,int y,int size){var e=BoryaSkinEditor.getPreviewEntry(id);g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, e.texture(), x, y, 8f, 8f, size, size, 8, 8, e.width(), e.height());g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, e.texture(), x, y, 40f, 8f, size, size, 8, 8, e.width(), e.height());}
    static void header(net.minecraft.client.gui.GuiGraphicsExtractor g,net.minecraft.client.gui.Font f,int w,String title,String sub){BoryaUi.panel(g,4,0,w-4,25,0xff292119,LINE);center(g,f,title,w/2,4,w-10,GOLD);center(g,f,sub,w/2,15,w-10,MUTED);}
    static final class Edge {
        private Object selected;
        private long selectedAt;
        private final StudioMotion.Flight flight=new StudioMotion.Flight();
        void select(net.minecraft.client.gui.GuiGraphicsExtractor g,Object key,int x,int y,int right,int bottom){
            long now=net.minecraft.util.Util.getMillis();if(!java.util.Objects.equals(selected,key)){selected=key;selectedAt=now;}
            double t=net.donila.friend.client.BoryaOptions.motion()?StudioMotion.ease((now-selectedAt)/220.0):1;
            int w=right-x,h=bottom-y;if(h<5||w<6)return;
            int mid=(h-1)/2, arm=Math.min(9,Math.max(0,w-4));
            // Two branches of the same outline, growing from the middle towards the rounded corners.
            int limit=Math.max(mid-2,h-3-mid)+1+arm;
            int steps=(int)Math.round(limit*t);
            for(int dir:new int[]{-1,1}){
                int vertical=dir<0?mid-2:h-3-mid;
                for(int n=0;n<=Math.min(steps,vertical);n++)g.fill(x,y+mid+dir*n,x+1,y+mid+dir*n+1,GOLD);
                if(steps>vertical){int yy=dir<0?y+1:bottom-2;g.fill(x+1,yy,x+2,yy+1,GOLD);}
                int wing=Math.min(arm,Math.max(0,steps-vertical-1));
                if(wing>0){int yy=dir<0?y:bottom-1;g.fill(x+2,yy,x+2+wing,yy+1,GOLD);}
            }
        }
        void search(boolean cancel){flight.search(net.minecraft.util.Util.getMillis(),cancel);}
        void draw(net.minecraft.client.gui.GuiGraphicsExtractor g,int x,int y,int right,int bottom,int count,int visible,int scroll){
            int w=right-x,h=bottom-y;if(w<8||h<8)return;
            var track=StudioMotion.track(h-4,count,visible);int len=track.length();
            int offset=track.offset(scroll),perimeter=StudioMotion.perimeter(w,h);
            double target=(1+offset+(len-1)/2.0)/perimeter;
            long now=net.minecraft.util.Util.getMillis();boolean animate=net.donila.friend.client.BoryaOptions.motion();
            double pos=flight.position(now,target,animate);
            if(animate&&flight.active(now)){
                int marker=Math.max(4,Math.min(18,len));
                for(int i=0;i<marker;i++){
                    var p=StudioMotion.point(w,h,(int)Math.round(pos*perimeter)+i-marker/2);
                    g.fill(x+p.x(),y+p.y(),x+p.x()+1,y+p.y()+1,GOLD);
                }
                return;
            }
            int yy=y+2+offset;g.fill(right-1,yy,right,yy+len,GOLD);
        }
        int scrollAt(double mouseY,int top,int bottom,int count,int visible){return StudioMotion.track(bottom-top-4,count,visible).index(mouseY-top-2);}
    }
}
