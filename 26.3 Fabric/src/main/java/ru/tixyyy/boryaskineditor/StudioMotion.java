package ru.tixyyy.boryaskineditor;

/** Pure geometry for the warm border scroll indicator. No Minecraft state. */
public final class StudioMotion {
    public record Point(int x,int y){}
    public record Track(int height,int length,int max){
        public int offset(int scroll){return max==0?0:(int)Math.round((double)(height-length)*Math.clamp(scroll,0,max)/max);}
        public int index(double y){return max==0?0:(int)Math.round(Math.clamp((y-length/2.0)/Math.max(1,height-length),0,1)*max);}
    }
    public static Track track(int height,int count,int visible){
        int h=Math.max(1,height),max=Math.max(0,count-visible);
        int len=max==0?Math.min(h,12):Math.min(h,Math.max(8,(int)((long)h*Math.max(1,visible)/Math.max(1,count))));
        return new Track(h,len,max);
    }
    public static int perimeter(int w,int h){return Math.max(1,2*(w+h)-12);}
    /** Clockwise from the start of the top-right diagonal. Actual rounded outline. */
    public static Point point(int w,int h,int index){
        if(w<6||h<6)return new Point(0,0);
        int k=Math.floorMod(index,perimeter(w,h));
        if(k==0)return new Point(w-2,1);k--;
        if(k<h-4)return new Point(w-1,k+2);k-=h-4;
        if(k==0)return new Point(w-2,h-2);k--;
        if(k<w-4)return new Point(w-3-k,h-1);k-=w-4;
        if(k==0)return new Point(1,h-2);k--;
        if(k<h-4)return new Point(0,h-3-k);k-=h-4;
        if(k==0)return new Point(1,1);k--;
        return new Point(2+k,0);
    }
    static double ease(double f){f=Math.clamp(f,0,1);return f*f*(3-2*f);}
    static double distance(double from,double to){return to-from-Math.floor(to-from+.5);}
    /** Progress measured in turns; re-target without jumping when a search is cleared. */
    public static final class Flight {
        private long start=Long.MIN_VALUE;
        private boolean cancel;
        private double from, current=Double.NaN;
        public void search(long now,boolean clearing){
            // Repeated keystrokes while the same search is animating do not reset it.
            if(!clearing&&!cancel&&active(now))return;
            start=now;cancel=clearing;from=current;
        }
        public boolean active(long now){return start!=Long.MIN_VALUE&&now>=start&&now-start<(cancel?480:2400);}
        public double position(long now,double target,boolean animate){
            if(!animate||!active(now)){current=target;return current;}
            if(Double.isNaN(from))from=target;
            double f=(now-start)/(cancel?480.0:2400.0), pos;
            if(cancel)pos=from+distance(from,target)*ease(f);
            else if(f<.18)pos=from+distance(from,0)*ease(f/.18);
            else if(f<.78)pos=ease((f-.18)/.60); // one full clockwise lap
            else pos=1+distance(0,target)*ease((f-.78)/.22);
            current=pos-Math.floor(pos);return current;
        }
    }
    private StudioMotion(){}
}
