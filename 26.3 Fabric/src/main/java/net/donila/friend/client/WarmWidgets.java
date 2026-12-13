package net.donila.friend.client;
/** Local widgets: no changes to Minecraft or other mods' global controls. */
public final class WarmWidgets {
   private WarmWidgets(){}
   public static Builder button(net.minecraft.network.chat.Component title,net.minecraft.client.gui.components.Button.OnPress action){return new Builder(title,action);}
   public static final class Builder{
      private final net.minecraft.network.chat.Component title;private final net.minecraft.client.gui.components.Button.OnPress action;private int x,y,w=100,h=20;
      Builder(net.minecraft.network.chat.Component t,net.minecraft.client.gui.components.Button.OnPress a){title=t;action=a;}
      public Builder bounds(int x,int y,int w,int h){this.x=x;this.y=y;this.w=Math.max(1,w);this.h=Math.max(1,h);return this;}
      public net.minecraft.client.gui.components.Button build(){return new WarmButton(x,y,w,h,title,action);}
   }
   private static final class WarmButton extends net.minecraft.client.gui.components.Button{
      WarmButton(int x,int y,int w,int h,net.minecraft.network.chat.Component t,net.minecraft.client.gui.components.Button.OnPress a){super(x,y,w,h,t,a,DEFAULT_NARRATION);}
      @Override protected void extractContents(net.minecraft.client.gui.GuiGraphicsExtractor g,int mx,int my,float dt){
         int x=getX(),y=getY(),w=getWidth(),h=getHeight();boolean hot=active&&(isHovered||isFocused());
         BoryaUi.panel(g,x,y,x+w,y+h,hot?0xff513b26:active?0xff292119:0xff211d19,hot?0xffffd681:0xff795b39);
         var f=net.minecraft.client.Minecraft.getInstance().font;String label=getMessage().getString();int full=f.width(label),room=w-6;
         if(room<1||h<8)return;int color=active?0xfff8ead8:0xff998575;
         if(full<=room)g.centeredText(f,getMessage(),x+w/2,y+(h-8)/2,color);
         else if(hot){g.enableScissor(x+3,y,x+w-3,y+h);int travel=full-room;long phase=Math.floorMod(net.minecraft.util.Util.getMillis()/45,2L*travel+30);int offset=(int)Math.max(0,Math.min(travel,phase-10));if(phase>travel+20)offset=(int)Math.max(0,2L*travel+20-phase);g.text(f,net.minecraft.network.chat.Component.literal(label),x+3-offset,y+(h-8)/2,color);g.disableScissor();}
         else g.centeredText(f,net.minecraft.network.chat.Component.literal(f.plainSubstrByWidth(label,room)),x+w/2,y+(h-8)/2,color);
      }
   }
   public static class Field extends net.minecraft.client.gui.components.EditBox{
      public Field(net.minecraft.client.gui.Font f,int x,int y,int w,int h,net.minecraft.network.chat.Component t){super(f,x+3,y,Math.max(1,w-6),h,t);setBordered(false);setTextColor(0xfff8ead8);setTextColorUneditable(0xffb49a7e);}
      @Override public void extractWidgetRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g,int mx,int my,float dt){int x=getX(),y=getY(),w=getWidth(),h=getHeight();BoryaUi.panel(g,x-3,y,x+w+3,y+h,0xff191510,isFocused()?0xffffd681:0xff795b39);g.enableScissor(x,y,x+w,y+h);var pose=g.pose();pose.pushMatrix();try{pose.translate(0,(h-8)/2);super.extractWidgetRenderState(g,mx,my,dt);}finally{pose.popMatrix();g.disableScissor();}}
   }
}
