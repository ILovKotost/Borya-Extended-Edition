package net.donila.friend.client;

import net.fabricmc.loader.api.FabricLoader;
import net.donila.friend.McFriend;

/** Shared pixel-rounded panels and Borya portrait utilities. */
public final class BoryaUi {
   private static final net.minecraft.resources.Identifier DEFAULT = McFriend.id("textures/entity/borya2.png");
   private static java.lang.reflect.Method custom;
   private static net.minecraft.resources.Identifier customTexture;
   private static boolean attempted;
   private static String last="";
   private static long changed;
   private BoryaUi() {}

   public static void panel(net.minecraft.client.gui.GuiGraphicsExtractor g,int x,int y,int r,int b,int fill,int border) {
      if(r-x<5||b-y<5){g.fill(x,y,r,b,fill);return;}
      g.fill(x+2,y,r-2,b,border);g.fill(x,y+2,r,b-2,border);
      g.fill(x+1,y+1,r-1,b-1,border);
      g.fill(x+2,y+1,r-2,b-1,fill);g.fill(x+1,y+2,r-1,b-2,fill);
   }

   private static net.minecraft.resources.Identifier skin(){
      if(!attempted){attempted=true;try{
         var type=Class.forName("ru.tixyyy.boryaskineditor.BoryaSkinEditor");
         custom=type.getMethod("hasCustomSkin");
         customTexture=(net.minecraft.resources.Identifier)type.getField("CUSTOM_TEXTURE").get(null);
      }catch(ReflectiveOperationException|LinkageError ignored){custom=null;}}
      try{if(custom!=null&&Boolean.TRUE.equals(custom.invoke(null)))return customTexture;}catch(ReflectiveOperationException|LinkageError ignored){}
      return DEFAULT;
   }

   public static void portrait(net.minecraft.client.gui.GuiGraphicsExtractor g,int x,int y,int size){
      var texture=skin();
      g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, x, y, 8f, 8f, size, size, 8, 8, 64, 64);
      g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, x, y, 40f, 8f, size, size, 8, 8, 64, 64);
   }

   /** Settings/dialogue face. Uses the actual eye atlas over Borya's head. */
   public static void portraitGuide(net.minecraft.client.gui.GuiGraphicsExtractor g,int x,int y,int size,long ageMs,int visibleChars,boolean allowMouth){
      portraitGuide(g,x,y,size,ageMs,'\0',0.0);
   }
   public static void portraitGuide(net.minecraft.client.gui.GuiGraphicsExtractor g,int x,int y,int size,long ageMs,char letter,double gaze){
      portrait(g,x,y,size);
      boolean motion=BoryaOptions.motion();
      boolean animateEyes=true;
      try{animateEyes=ru.tixyyy.boryaskineditor.BoryaSkinEditor.shouldAnimateEyes();}catch(Throwable ignored){}
      if(animateEyes){
         var atlas=McFriend.id("textures/entity/peeper_eyes.png");
         long phase=Math.floorMod(ageMs+1600,3200);
         double open=!motion||phase<2990?1:Math.abs(phase-3095)/105.0;
         int ew=Math.max(2,size*5/16), eh=Math.max(2,size*5/16), ey=y+size*5/16;
         int drawH=Math.max(1,(int)Math.round(eh*open));
         
         for(int ex:new int[]{x+size/16,x+size*10/16}){
            int yy=ey+(eh-drawH)/2;
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, atlas, ex, yy, 0f, 0f, ew, drawH, 176, 252, 256, 256);
            int pw=Math.max(1,ew/2),ph=Math.max(1,Math.min(drawH,eh*2/3));
            int px=ex+Math.clamp((ew-pw)/2+(int)Math.round(gaze*(ew-pw)/2),0,ew-pw);
            if(drawH>=2)g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, atlas, px, yy+(drawH-ph)/2, 176f, 0f, pw, ph, 80, 80, 256, 256);
         }
         
      }
   }

   public static void dialogue(net.minecraft.client.gui.GuiGraphicsExtractor g,net.minecraft.client.Minecraft client,String message){
      if(message==null||message.isBlank()){last="";return;}
      long now=net.minecraft.util.Util.getMillis();
      if(!message.equals(last)){last=message;changed=now;}
      var font=client.font;
      int w=Math.min(420,g.guiWidth()-20), h=g.guiHeight();
      if(w<64||h<110)return;
      int x=(g.guiWidth()-w)/2, bottom=h-80;
      int header=30;
      var full=font.split(net.minecraft.network.chat.Component.literal(message),w-28);
      int capacity=Math.max(1,(bottom-header-12)/11);
      int pages=(full.size()+capacity-1)/capacity;
      long age=Math.max(0,now-changed);
      long lifetime=Math.clamp(500L+message.length()*160L,1200L,12000L);
      int page=pages<=1?0:Math.min(pages-1,(int)(age/Math.max(200L,lifetime/pages)));
      int start=page*capacity, rows=Math.min(capacity,full.size()-start);
      int lineY=bottom-rows*11-7, top=Math.max(0,lineY-header);
      panel(g,x,top,x+w,bottom,0xE51C1713,0xFF94734C);
      g.fill(x+4,top+4,x+w-4,top+5,0xFFCCAA72);
      portraitGuide(g,x+8,top+5,20,age,'\0',0.0);
      g.text(font,net.minecraft.network.chat.Component.literal("БОРЯ"),x+36,top+7,0xFFFFD58B);
      g.text(font,net.minecraft.network.chat.Component.literal("рядом"),x+36,top+17,0xFFB8A38B);
      if(pages>1)g.text(font,net.minecraft.network.chat.Component.literal((page+1)+" / "+pages),x+w-42,top+10,0xFFE8D4B7);
      g.fill(x+8,lineY-4,x+w-8,lineY-3,0xFF6D5741);
      int count=BoryaOptions.motion()?Math.min(message.length(),(int)Math.min(Integer.MAX_VALUE,age/13+1)):message.length();
      if(count>0&&count<message.length()&&Character.isHighSurrogate(message.charAt(count-1)))count--;
      var visible=font.split(net.minecraft.network.chat.Component.literal(message.substring(0,count)),w-28);
      for(int i=0;i<rows&&start+i<visible.size();i++){
         var line=visible.get(start+i);
         g.text(font,line,x+14,lineY+i*11,0xFFFFF1DE,true);
      }
   }
}
