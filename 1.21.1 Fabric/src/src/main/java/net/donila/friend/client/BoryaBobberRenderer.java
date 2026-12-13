package net.donila.friend.client;
import net.minecraft.*;
import net.donila.friend.entity.BoryaBobber;
/** Draw one billboard and one segmented line from the bobber to Borya's off hand. */
public final class BoryaBobberRenderer extends class_897<BoryaBobber>{
 private static final class_2960 TEX=class_2960.method_60656("textures/entity/fishing_hook.png");
 public BoryaBobberRenderer(class_5617.class_5618 ctx){super(ctx);}
 @Override public class_2960 method_3931(BoryaBobber b){return TEX;}
 @Override public void method_3936(BoryaBobber b,float yaw,float dt,class_4587 pose,class_4597 buffers,int light){
  var owner=b.owner();if(owner==null)return;
  pose.method_22903();pose.method_22907(field_4676.method_24197());
  var mat=pose.method_23760();var v=buffers.getBuffer(class_1921.method_23578(TEX));
  vertex(v,mat,-.125f,-.125f,0,1,light);vertex(v,mat,.125f,-.125f,1,1,light);vertex(v,mat,.125f,.125f,1,0,light);vertex(v,mat,-.125f,.125f,0,0,light);pose.method_22909();
  var p=b.method_30950(dt).method_1031(0,-.02,0);var q=net.donila.friend.task.Рыбалка.rodTip(owner,dt);
  // Work in bobber-local coordinates. Clamp only pathological stale positions instead of
  // dropping the entire line, which previously left some clients with a bobber only.
  float dx=(float)(q.field_1352-p.field_1352),dy=(float)(q.field_1351-p.field_1351),dz=(float)(q.field_1350-p.field_1350);
  float distance=(float)Math.sqrt(dx*dx+dy*dy+dz*dz);
  if(!Float.isFinite(distance)||distance<.001f)return;
  if(distance>12f){float factor=12f/distance;dx*=factor;dy*=factor;dz*=factor;distance=12f;}
  var line=buffers.getBuffer(class_1921.method_23594());var m=pose.method_23760();
  float sag=Math.min(.42f,distance*.035f);
  for(int i=0;i<24;i++){
   float t=i/24f,u=(i+1)/24f;
   float x=dx*t,y=dy*t-4f*sag*t*(1f-t),z=dz*t;
   float xx=dx*u,yy=dy*u-4f*sag*u*(1f-u),zz=dz*u;
   float len=Math.max(.0001f,(float)Math.sqrt((xx-x)*(xx-x)+(yy-y)*(yy-y)+(zz-z)*(zz-z)));
   float nx=(xx-x)/len,ny=(yy-y)/len,nz=(zz-z)/len;
   line.method_56824(m,x,y,z).method_1336(48,39,30,255).method_60831(m,nx,ny,nz);
   line.method_56824(m,xx,yy,zz).method_1336(48,39,30,255).method_60831(m,nx,ny,nz);
  }
 }
 private static void vertex(class_4588 v,class_4587.class_4665 m,float x,float y,float u,float w,int light){v.method_56824(m,x,y,0).method_1336(255,255,255,255).method_22913(u,w).method_22922(class_4608.field_21444).method_60803(light).method_60831(m,0,1,0);}
}
