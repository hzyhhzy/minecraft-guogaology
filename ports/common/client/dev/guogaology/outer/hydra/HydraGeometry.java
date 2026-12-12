package dev.guogaology.outer.hydra;

import java.util.*;

/** Minimal voxel heads and flexible four-sided vertebrae; collars mark logical branch levels. */
public final class HydraGeometry {
    public record Quad(float[] xyz,int color){}
    public static List<Quad> mesh(HydraEntity hydra){return mesh(hydra,1);}
    public static List<Quad> mesh(HydraEntity hydra,float partialTick){
        List<Quad> out=new ArrayList<>();Map<Integer,HydraLayout.Point> points=new HashMap<>();points.put(0,HydraLayout.ROOT);
        double stage=hydra.tree().phase==1?0:hydra.mode()==HydraEntity.GRAFT?hydra.progress():1;
        body(out,stage,hydra.mode()==HydraEntity.OVERLOAD?hydra.progress():0);
        var frame=hydra.poses(partialTick);var poses=frame.byId();Map<Integer,Integer> depths=new HashMap<>();depths.put(0,0);
        for(var part:hydra.layout()){
            int depth=depths.getOrDefault(part.parent(),0)+1;depths.put(part.id(),depth);
            var pose=poses.get(part.id());if(pose==null)continue;var p=pose.p();points.put(part.id(),p);
            var start=points.getOrDefault(part.parent(),HydraLayout.ROOT);
            double grown=Math.max(p.subtract(start).length()*1.035,frame.length()*pose.size());
            if(pose.size()>.005){
                var chain=HydraNeck.curve(start,p,grown,pose.curveSeed());
                double width=(part.head()?.23:.29)*Math.min(1,pose.size()*2);
                for(int i=1;i<chain.size();i++){
                    var a=chain.get(i-1);var b=chain.get(i);int color=i%2==0?shade(neckColor(depth),1.18):neckColor(depth);
                    stick(out,a,b,width,color);
                    // Short contrasting bands read as small vertebrae without adding six-faced cubes.
                    if(i<chain.size()-1)stick(out,a.mix(b,.78),b,width*1.10,shade(neckColor(depth),.62));
                }
            }
            if(!part.head()){
                double g=pose.size();if(g>0){box(out,p.x(),p.y(),p.z(),.90*g,.68*g,.90*g,boneColor(depth));
                    for(int mark=0;mark<Math.min(3,depth);mark++)box(out,p.x(),p.y()+(mark-(Math.min(3,depth)-1)/2.0)*.18*g,p.z(),.98*g,.08*g,.98*g,shade(neckColor(depth),.65));}
                continue;
            }
            head(out,p,pose.yaw(),pose.pitch(),depth,hydra.mode()==HydraEntity.OVERLOAD,pose.size());
        }
        return List.copyOf(out);
    }
    private static int neckColor(int depth){return switch(depth){case 1->0xff285448;case 2->0xff1e5966;case 3->0xff3d427c;default->0xff763e62;};}
    private static int boneColor(int depth){return switch(depth){case 1->0xffddb470;case 2->0xff83e5d2;case 3->0xffc7b2fe;default->0xffd6be80;};}
    private static void body(List<Quad> out,double stage,double overload){
        // Low, broad coils and overlapping armor form a roughly five-block body.
        int plate=overload>0?0xff7b493b:stage>0?0xff8c4939:0xff236586;
        box(out,0,.65,0,4.9,1.0,4.2,0xff243331);
        box(out,-.15,1.45,-.1,4.2,1.0,3.7,0xff30413d);
        box(out,0,2.2,-.1,4.8,.85,3.2,plate);
        box(out,0,2.85,-.15,2.8,.65,2.4,0xff283b3c);
        // A squared coiled tail and dark scale seams break up the cube silhouette.
        box(out,1.95,.75,1.6,1.2,.65,1.2,0xff192b2b);
        for(int side:new int[]{-1,1}){
            box(out,side*2.15,1.6,.25,.45,.6,2.5,plate);
            for(int i=0;i<3;i++)box(out,side*2.39,1.68,-.7+i*.75,.05,.12,.48,0xff172c32);
            box(out,side*.86,2.78,1.13,.68,.17,.18,plate);
        }
        // Overlapping dorsal scales frame both sides of the central breastplate.
        int inlay=overload>0?0xffffad62:stage>0?0xffffca72:0xff74ebdf;
        for(int side:new int[]{-1,1}){
            for(int i=0;i<3;i++){
                double x=side*(.67+i*.54);
                box(out,x,2.13+i*.11,1.59,.53,.54,.24,shade(plate,1.16-i*.14));
                box(out,x,1.91+i*.11,1.72,.38,.085,.06,inlay);
                box(out,x,2.83+i*.08,-1.15,.38,.66+i*.17,.46,shade(plate,1.16));
                box(out,x,3.21+i*.165,-1.25,.21,.29,.25,inlay);
            }
            box(out,side*1.94,.52,-.22,.91,.64,3.94,0xff172936);
            box(out,side*1.94,.65,1.91,.85,.52,.38,plate);
        }
        box(out,0,2.12,1.74,1.02,.79,.22,0xff142533);
        box(out,0,2.12,1.88,.65,.57,.11,plate);
        box(out,0,2.12,1.96,.39,.34,.07,inlay);
        box(out,0,1.72,1.83,2.5,.42,.08,0xff142528);
        box(out,0,2.34,1.55,1.15,.12,.06,stage>0?0xffd7a355:0xff70a9bd);
        if(stage>0){
            // Phase II stands up: split armored shoulders and a branching bony crown.
            box(out,0,2.75+stage*.48,-.28,2.2,.5+stage*1.45,2.0,0xff35423d);
            for(int side:new int[]{-1,1}){
                box(out,side*(1.1+stage*.4),2.9+stage*.45,-.12,1.2,.4+stage*.9,1.75,plate);
                box(out,side*1.18,3.2+stage*.68,-.5,.58,stage*1.30,.7,0xff9a9476);
                box(out,side*1.65,3.3+stage*.95,-.65,.32,stage*.65,.42,0xffb2a98b);
                box(out,side*.85,3.1+stage*.6,.92,.46,stage*.24,.08,0xffd4a65a);
            }
            box(out,0,3.6+stage*.55,-.66,.42,stage*.75,.5,0xffb4ad8b);
        }
    }
    private static void head(List<Quad> out,HydraLayout.Point p,double yaw,double pitch,int depth,boolean overload,double growth){
        if(growth<.01)return;
        List<Quad> local=new ArrayList<>();
        box(local,0,0,-.06,1.08,.74,.82,neckColor(depth));
        box(local,0,-.17,.43,.86,.31,.74,shade(neckColor(depth),1.22));
        box(local,0,-.37,.49,.80,.18,.76,0xff263a32);
        box(local,0,-.23,.815,.64,.18,.035,0xff301719);
        for(int side:new int[]{-1,1}){
            box(local,side*.34,.30,-.17,.22,.20,.74,boneColor(depth));
            double horn=.14+.04*Math.min(3,depth);box(local,side*.41,.26+horn/2,-.47,.13,horn,.24,boneColor(depth));
            if(depth>=2)box(local,side*.50,-.06,-.17,.08,.30,.32,boneColor(depth));
            box(local,side*.22,.17,.34,.42,.15,.20,0xff26372f);
            // Slanted narrow eyes, without round pupils or cute specular dots.
            float x=side*.30f;local.add(new Quad(new float[]{x-side*.13f,.035f,.447f,x+side*.13f,.12f,.447f,x+side*.13f,.045f,.447f,x-side*.13f,-.025f,.447f},overload?0xffff573b:0xffffbc4e));
            // Short backward crown and split muzzle keep the silhouette readable from below.
            box(local,side*.39,.39+horn,-.61,.105,.17,.22,shade(boneColor(depth),1.2));
            box(local,side*.24,-.085,.816,.11,.055,.042,0xff13212c);
            fang(local,side*.23);
        }
        for(int mark=0;mark<Math.min(3,depth);mark++)box(local,0,.375,-.28+mark*.21,.23,.08,.10,boneColor(depth));
        box(local,0,-.06,.81,.22,.12,.06,0xff1d2f29);
        double sin=Math.sin(yaw),cos=Math.cos(yaw),sp=Math.sin(pitch),cp=Math.cos(pitch);
        for(Quad q:local){float[] v=q.xyz().clone();for(int i=0;i<4;i++){
            double x=v[i*3]*growth,y=v[i*3+1]*growth,z=(v[i*3+2]*.8-.132)*growth;
            double py=y*cp+z*sp,pz=z*cp-y*sp;
            v[i*3]=(float)(p.x()+x*cos+pz*sin);v[i*3+1]=(float)(p.y()+py);v[i*3+2]=(float)(p.z()-x*sin+pz*cos);
        }out.add(new Quad(v,q.color()));}
    }
    private static void fang(List<Quad> out,double x){
        float a=(float)(x-.055),b=(float)(x+.055),tip=(float)x;
        out.add(new Quad(new float[]{a,-.12f,.84f,b,-.12f,.84f,tip,-.43f,.89f,tip,-.43f,.89f},0xffc8c6a7));
        out.add(new Quad(new float[]{b,-.12f,.84f,b,-.12f,.92f,tip,-.43f,.89f,tip,-.43f,.89f},0xff9d9e85));
        out.add(new Quad(new float[]{b,-.12f,.92f,a,-.12f,.92f,tip,-.43f,.89f,tip,-.43f,.89f},0xffddd7b5));
        out.add(new Quad(new float[]{a,-.12f,.92f,a,-.12f,.84f,tip,-.43f,.89f,tip,-.43f,.89f},0xff9d9e85));
    }
    private static void box(List<Quad> out,double x,double y,double z,double w,double h,double d,int color){
        float a=(float)(x-w/2),b=(float)(x+w/2),c=(float)(y-h/2),e=(float)(y+h/2),f=(float)(z-d/2),g=(float)(z+d/2);
        out.add(new Quad(new float[]{a,c,g,b,c,g,b,e,g,a,e,g},color));out.add(new Quad(new float[]{b,c,f,a,c,f,a,e,f,b,e,f},shade(color,.68)));
        out.add(new Quad(new float[]{b,c,g,b,c,f,b,e,f,b,e,g},shade(color,.84)));out.add(new Quad(new float[]{a,c,f,a,c,g,a,e,g,a,e,f},shade(color,.76)));
        out.add(new Quad(new float[]{a,e,g,b,e,g,b,e,f,a,e,f},shade(color,1.08)));out.add(new Quad(new float[]{a,c,f,b,c,f,b,c,g,a,c,g},shade(color,.55)));
    }
    private static int shade(int c,double n){return 0xff000000|Math.min(255,(int)(((c>>16)&255)*n))<<16|Math.min(255,(int)(((c>>8)&255)*n))<<8|Math.min(255,(int)((c&255)*n));}
    private static void stick(List<Quad> out,HydraLayout.Point a,HydraLayout.Point b,double width,int color){
        double dx=b.x()-a.x(),dy=b.y()-a.y(),dz=b.z()-a.z(),length=Math.sqrt(dx*dx+dy*dy+dz*dz);if(length<1e-6)return;
        double ux=-dz,uy=0,uz=dx,u=Math.sqrt(ux*ux+uz*uz);if(u<1e-6){ux=1;uz=0;u=1;}ux=ux/u*width;uz=uz/u*width;
        double vx=dy*uz/length,vy=(dz*ux-dx*uz)/length,vz=-dy*ux/length;
        double[][] ring={{ux+vx,uy+vy,uz+vz},{-ux+vx,-uy+vy,-uz+vz},{-ux-vx,-uy-vy,-uz-vz},{ux-vx,uy-vy,uz-vz}};
        for(int i=0;i<4;i++){var p=ring[i];var q=ring[(i+1)%4];out.add(new Quad(new float[]{(float)(a.x()+p[0]),(float)(a.y()+p[1]),(float)(a.z()+p[2]),(float)(a.x()+q[0]),(float)(a.y()+q[1]),(float)(a.z()+q[2]),(float)(b.x()+q[0]),(float)(b.y()+q[1]),(float)(b.z()+q[2]),(float)(b.x()+p[0]),(float)(b.y()+p[1]),(float)(b.z()+p[2])},shade(color,.75+i*.08)));}
    }
    public static void emit(List<Quad> mesh,com.mojang.blaze3d.vertex.PoseStack.Pose pose,com.mojang.blaze3d.vertex.VertexConsumer out,int light){
        for(var q:mesh){var v=q.xyz();double ax=v[3]-v[0],ay=v[4]-v[1],az=v[5]-v[2],bx=v[6]-v[0],by=v[7]-v[1],bz=v[8]-v[2];
            double nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx,d=Math.sqrt(nx*nx+ny*ny+nz*nz);if(d<1e-10)continue;
            for(int i=0;i<4;i++)out.addVertex(pose,v[i*3],v[i*3+1],v[i*3+2]).setColor(q.color()).setUv(.5f,.5f)
                .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,(float)(nx/d),(float)(ny/d),(float)(nz/d));
        }
    }
    private HydraGeometry(){}
}
