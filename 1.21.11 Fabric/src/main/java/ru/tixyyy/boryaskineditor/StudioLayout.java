package ru.tixyyy.boryaskineditor;
/** Coordinates in scaled GUI pixels. No Minecraft dependencies. */
public final class StudioLayout {
    public record Rect(int x,int y,int w,int h) {
        public int right(){return x+w;} public int bottom(){return y+h;}
        public boolean hit(double a,double b){return a>=x&&a<right()&&b>=y&&b<bottom();}
        public boolean overlaps(Rect b){return x<b.right()&&right()>b.x&&y<b.bottom()&&bottom()>b.y;}
    }
    public record Wardrobe(Rect list,Rect preview,Rect actions,Rect footer,int row){}
    public record Paint(Rect canvas,Rect tools,Rect footer,int pixel,int side){}
    public static Wardrobe wardrobe(int w,int h){
        int m=5, top=h<135?20:30, foot=h-20, bottom=foot-(h<135?3:12), aw=Math.min(178,Math.max(74,w/3));
        int lw=(w-aw-4*m)/2, pw=w-aw-lw-4*m;
        if(w>=180) return new Wardrobe(new Rect(m,top,lw,bottom-top),new Rect(2*m+lw,top,pw,bottom-top),new Rect(w-m-aw,top,aw,bottom-top),new Rect(m,foot,w-2*m,18),h>=150?20:16);
        int available=Math.max(0, bottom-top-m);
        int split=Math.min(Math.max(0,available-22),Math.max(30,available/2)), left=(w-3*m)/2;
        return new Wardrobe(new Rect(m,top,left,split),new Rect(2*m+left,top,w-3*m-left,split),new Rect(m,top+split+m,w-2*m,available-split),new Rect(m,foot,w-2*m,18),12);
    }
    public static Paint paint(int w,int h,int wanted){
        int m=5,top=27, foot=h-23, th=foot-top-12, tw=Math.min(170,Math.max(74,w/3));
        int avail=w-tw-3*m; int side=wanted;
        while(side>8&&(side>avail||side>th))side/=2;
        int p=Math.max(1,Math.min(avail/side,th/side));
        return new Paint(new Rect(m+(avail-side*p)/2,top+(th-side*p)/2,side*p,side*p),new Rect(w-m-tw,top,tw,th),new Rect(m,foot,w-2*m,18),p,side);
    }
    public record EyeEditor(Rect preview, Rect tools, int swatch, int columns, int row) {}

    public static EyeEditor eyes(int w, int h) {
        int width = Math.min(420, Math.max(1, w - 12));
        int left = (w - width) / 2;
        boolean wide = width >= 294 || width >= 108 && h < 160;
        int controls = wide ? Math.min(208, Math.max(72, width * 54 / 100)) : width;
        int columns = wide || h >= 176 ? 9 : 18;
        int swatchLimit = wide ? Math.clamp((h - 77) / (18 / columns), 4, 17) : 17;
        int swatch = Math.clamp((controls - 10) / columns, 4, swatchLimit);
        int paletteHeight = 18 / columns * swatch;
        int row = wide ? Math.clamp((h - 33 - paletteHeight) / 6, 8, 16)
            : Math.clamp((h - 64 - paletteHeight) / 6, 9, 15);
        int toolsHeight = paletteHeight + 6 * row + 12;
        int toolsY = wide ? Math.max(17, (h - toolsHeight) / 2 + 5)
            : Math.max(33, h - toolsHeight - 4);
        Rect preview = wide ? new Rect(left, 17, width - controls - 6, h - 22)
            : new Rect(left, 17, width, Math.max(14, toolsY - 19));
        return new EyeEditor(preview, new Rect(left + width - controls, toolsY, controls, toolsHeight),
            swatch, columns, row);
    }

    private StudioLayout(){}
}
