package dev.guogaology.world;

import static java.lang.Math.*;

/** Palette local to the decidability plateau; no active tape, buttons or rewards in this painter. */
final class FieldInstruments {
    private FieldInstruments() {}
    static final int IVORY=0,JADE=1,GLASS=2,AMBER=3,INK=4;
    private static final double TAU=2*PI;

    /** A set is visible through successively smaller sets. Four cutaway
     * sections open between the ribs instead of carving windows into an egg. */
    static void shell(VoxelBrush b,int x,int y,int z,int r,long salt){
        int sectors=4+floorMod(salt,3);
        double phase=TAU*WorldNoise.unit(salt);
        double cy=y+(r+3)*.4;
        for(int layer=0;layer<2;layer++){
            double radius=r*(layer==0?1:.77);
            int apex=y+r+3;
            for(int i=0;i<96;i++){
                double a=i*TAU/96,c=cos(a),s=sin(a);
                double arc=cos(sectors*(a-phase)+layer*PI);
                double u=x+c*radius,v=z+s*radius*.85;
                if(arc>-.76){
                    b.line(u,cy-1,v,u,cy+1,v,0,layer==0?JADE:IVORY);
                    b.set((int)round(u),(int)round(cy),(int)round(v),arc>.86?AMBER:IVORY);
                }
                for(int j=y-2;j<=apex+layer*2;j++){
                    double q=(j-cy)/(r+3);
                    if(j>cy && q>.33+.28*arc)break;
                    if(arc<.18 && (j>y+1||layer==1))continue;
                    double rr=radius*sqrt(1-q*q);
                    int color=arc>.91?IVORY:layer==1?GLASS:JADE;
                    b.set(x+(int)round(c*rr),j,z+(int)round(s*rr*.85),color);
                }
            }
        }
        // Inward-curving braces converge on an open rain funnel with a gold lip.
        for(int sector=0;sector<sectors;sector++){
            double theta=phase+sector*TAU/sectors,px=0,py=0,pz=0;
            for(int i=0;i<=18;i++){
                double t=i/18.,a=theta+.51*t*t,rr=r*(1-.77*pow(t,2.5));
                double xx=x+rr*cos(a),zz=z+.85*rr*sin(a),yy=cy+(r+3)*t;
                if(i>0)b.tube(px,py,pz,xx,yy,zz,1.1,i<15?JADE:IVORY);
                px=xx;py=yy;pz=zz;
            }
        }
        for(int i=0;i<48;i++){
            double a=i*TAU/48;
            b.set(x+(int)round(r*.23*cos(a)),(int)round(cy+r+3),z+(int)round(r*.20*sin(a)),AMBER);
        }
    }

    /** Clear envelope: no write to the entire tape, switch row or the
     * two blocks above either row. A small scale mark falls every four cells. */
    static void reader(VoxelBrush b,int x,int y,int z,boolean alongZ,int offset,int length){
        int dx=alongZ?1:0,dz=1-dx;
        boolean last=offset==length-1;
        if(offset%4==0||last) b.set(x,y-1,z,IVORY);
        b.set(x,y-2,z,offset%4==0?INK:JADE);
        if(offset%16==0||last){
            b.set(x,y-2,z,IVORY);
            for(int i=1;i<=3;i++){
                if(offset>=i)b.set(x-i*dz,y-5+i,z-i*dx,INK);
                if(offset+i<length)b.set(x+i*dz,y-5+i,z+i*dx,INK);
            }
        }
        if(offset<3||offset>length-4||offset%32!=8)return;
        for(int v=-1;v<=2;v++){
            int a=x+v*dx,c=z+v*dz;
            if(v==-1||v==2){
                b.box(a,y-1,c,a,y+3,c,INK);
                b.set(a,y+1,c,AMBER);
                for(int side:new int[]{-1,1}){
                    int u=a+side*dz,w=c+side*dx;
                    b.box(u,y+2,w,u,y+3,w,IVORY);
                    b.set(u,y+1,w,GLASS);
                }
            }
            b.set(a,y+4,c,IVORY);
            b.set(a,y+5,c,v==0||v==1?AMBER:JADE);
        }
        b.set(x,y+3,z,GLASS);
    }
}
