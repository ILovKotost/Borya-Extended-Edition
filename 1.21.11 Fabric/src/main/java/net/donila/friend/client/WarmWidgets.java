package net.donila.friend.client;
import net.minecraft.*;
/** Local widgets: no changes to Minecraft or other mods' global controls. */
public final class WarmWidgets {
   private WarmWidgets(){}
   public static Builder button(class_2561 title,class_4185.class_4241 action){return new Builder(title,action);}
   public static final class Builder{
      private final class_2561 title;private final class_4185.class_4241 action;private int x,y,w=100,h=20;
      Builder(class_2561 t,class_4185.class_4241 a){title=t;action=a;}
      public Builder method_46434(int x,int y,int w,int h){this.x=x;this.y=y;this.w=Math.max(1,w);this.h=Math.max(1,h);return this;}
      public class_4185 method_46431(){return new WarmButton(x,y,w,h,title,action);}
   }
   private static final class WarmButton extends class_4185{
      WarmButton(int x,int y,int w,int h,class_2561 t,class_4241 a){super(x,y,w,h,t,a,field_40754);}
      @Override protected void method_75752(class_332 g,int mx,int my,float dt){
         int x=method_46426(),y=method_46427(),w=method_25368(),h=method_25364();boolean hot=field_22763&&(field_22762||method_25370());
         BoryaUi.panel(g,x,y,x+w,y+h,hot?0xff513b26:field_22763?0xff292119:0xff211d19,hot?0xffffd681:0xff795b39);
         var f=class_310.method_1551().field_1772;String label=method_25369().getString();int full=f.method_1727(label),room=w-6;
         if(room<1||h<8)return;int color=field_22763?0xfff8ead8:0xff998575;
         if(full<=room)g.method_27534(f,method_25369(),x+w/2,y+(h-8)/2,color);
         else if(hot){g.method_44379(x+3,y,x+w-3,y+h);int travel=full-room;long phase=Math.floorMod(class_156.method_658()/45,2L*travel+30);int offset=(int)Math.max(0,Math.min(travel,phase-10));if(phase>travel+20)offset=(int)Math.max(0,2L*travel+20-phase);g.method_27535(f,class_2561.method_43470(label),x+3-offset,y+(h-8)/2,color);g.method_44380();}
         else g.method_27534(f,class_2561.method_43470(f.method_27523(label,room)),x+w/2,y+(h-8)/2,color);
      }
   }
   public static class Field extends class_342{
      public Field(class_327 f,int x,int y,int w,int h,class_2561 t){super(f,x+3,y,Math.max(1,w-6),h,t);method_1858(false);method_1868(0xfff8ead8);method_1860(0xffb49a7e);}
      @Override public void method_48579(class_332 g,int mx,int my,float dt){int x=method_46426(),y=method_46427(),w=method_25368(),h=method_25364();BoryaUi.panel(g,x-3,y,x+w+3,y+h,0xff191510,method_25370()?0xffffd681:0xff795b39);g.method_44379(x,y,x+w,y+h);var pose=g.method_51448();pose.pushMatrix();try{pose.translate(0,(h-8)/2);super.method_48579(g,mx,my,dt);}finally{pose.popMatrix();g.method_44380();}}
   }
}
