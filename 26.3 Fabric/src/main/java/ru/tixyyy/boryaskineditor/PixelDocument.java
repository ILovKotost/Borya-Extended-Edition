package ru.tixyyy.boryaskineditor;
import java.util.*;
/** Bounded undo, exact ARGB, no dependencies on render thread. */
public final class PixelDocument {
    private int[] data; private int[] start,saved; private final Deque<int[]> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
    public PixelDocument(int[] p){if(p==null||p.length!=4096)throw new IllegalArgumentException("64x64 skin required"); data=p.clone(); saved=p.clone();}
    public int get(int x,int y){return data[y*64+x];} public int[] copy(){return data.clone();}
    public boolean dirty(){return !Arrays.equals(saved,data);} public void saved(){saved=data.clone();}
    public boolean canUndo(){return !undo.isEmpty();} public boolean canRedo(){return !redo.isEmpty();}
    public void begin(){if(start==null)start=data.clone();}
    public void end(){if(start!=null&&!Arrays.equals(start,data)){undo.push(start);while(undo.size()>64)undo.removeLast();redo.clear();}start=null;}
    public void undo(){end();if(!undo.isEmpty()){redo.push(data);data=undo.pop();}}
    public void redo(){end();if(!redo.isEmpty()){undo.push(data);data=redo.pop();}}
    public void clear(){begin();Arrays.fill(data,0);end();}
    public void stamp(int x,int y,int size,int color,int ox,int oy,int side,boolean mirror){for(int j=0;j<size;j++)for(int i=0;i<size;i++){int a=x+i-(size-1)/2,b=y+j-(size-1)/2;if(a>=ox&&a<ox+side&&b>=oy&&b<oy+side&&a>=0&&a<64&&b>=0&&b<64){data[b*64+a]=color;if(mirror)data[b*64+2*ox+side-1-a]=color;}}}
    public void line(int x,int y,int tx,int ty,int size,int color,int ox,int oy,int side,boolean mirror){int dx=Math.abs(tx-x),sx=x<tx?1:-1,dy=-Math.abs(ty-y),sy=y<ty?1:-1,err=dx+dy;while(true){stamp(x,y,size,color,ox,oy,side,mirror);if(x==tx&&y==ty)break;int e=2*err;if(e>=dy){err+=dy;x+=sx;}if(e<=dx){err+=dx;y+=sy;}}}
    public void fill(int x,int y,int color,int ox,int oy,int side){int old=get(x,y);if(old==color)return;int[] q=new int[4096];int read=0,write=0;q[write++]=y*64+x;data[y*64+x]=color;while(read<write){int v=q[read++],a=v%64,b=v/64;for(int k=0;k<4;k++){int nx=a+(k==0?-1:k==1?1:0),ny=b+(k==2?-1:k==3?1:0);if(nx<ox||nx>=ox+side||ny<oy||ny>=oy+side||nx<0||nx>=64||ny<0||ny>=64)continue;int n=ny*64+nx;if(data[n]==old){data[n]=color;q[write++]=n;}}}}
}
