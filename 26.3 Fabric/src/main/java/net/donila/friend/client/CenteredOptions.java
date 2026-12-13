package net.donila.friend.client;
import java.util.List;
/** Pure geometry for the extra OptionsScreen row, including a safe centered fallback. */
public final class CenteredOptions {
   public record Rect(int x,int y,int w,int h){}
   public record Placement(int x,int y,int width,int shiftY){}
   private CenteredOptions(){}
   private static boolean fits(List<Rect> used,int x,int y,int width,int shift){
      for(Rect r:used){int top=r.y()+shift;if(x<r.x()+r.w()+4&&x+width+4>r.x()&&y<top+r.h()+4&&y+24>top)return false;}return true;
   }
   public static Placement place(int w,int h,List<Rect> used){
      for(int desired:new int[]{150,115,80}){int width=Math.min(desired,w-12);if(width<65)continue;int x=(w-width)/2;for(int y=24;y+20<=h-4;y++)if(fits(used,x,y,width,0))return new Placement(x,y,width,0);}
      // If the existing rows can move up together without touching the title, reserve a centered bottom row.
      if(!used.isEmpty()&&w>=77&&h>=52){int first=used.stream().mapToInt(Rect::y).min().orElse(24),last=used.stream().mapToInt(r->r.y()+r.h()).max().orElse(24);int shift=Math.min(0,h-28-last);int width=Math.min(150,w-12),x=(w-width)/2,y=h-24;
         if(first+shift>=24&&fits(used,x,y,width,shift))return new Placement(x,y,width,shift);}
      return null;
   }
}
