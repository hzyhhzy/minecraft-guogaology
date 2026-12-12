package dev.guogaology.world;

import static dev.guogaology.world.NaturalForms.*;
import static dev.guogaology.world.CombinatorialForms.DIGIT;
import static java.lang.Math.*;

/** Freestanding notation and traces of abandoned calculations. */
final class FieldRelics {
    private FieldRelics() {}
    private static final double TAU = PI * 2;

    /** A tower of smaller and smaller powers. The + and - faces are mirror pairs. */
    static void spire(VoxelBrush b,int x,int y,int z,long salt) {
        var t=CombinatorialForms.tower(salt);
        int n=2+t.height()/17;
        int bottom=t.radius()+2;
        for(int k=0;k<3;k++) {
            int r=bottom-k;
            b.box(x-r,y-2+k,z-r,x+r,y-2+k,z+r,k==1?RED_SANDSTONE:SANDSTONE);
        }
        for(int i=0;i<n;i++){
            int floor=y+t.height()*i/n;
            int roof=y+t.height()*(i+1)/n-1;
            int r=max(2,bottom-1-(bottom-3)*i/(n-1));
            int digit=DIGIT+((i&1)==0?t.a():t.b());
            // Alternating dark drum and projecting sandstone eaves; daylight
            // passes behind each of the four inscribed faces.
            b.box(x-1,floor,z-1,x+1,roof,z+1,POWER_BRICK);
            for(int q=0;q<3;q++){
                int wide=r+(q==1?1:0);
                for(int u=-wide;u<=wide;u++){
                    int v=wide-max(0,abs(u)-wide+2);
                    b.box(x+u,floor+q,z-v,x+u,floor+q,z+v,q==1?SANDSTONE:RED_SANDSTONE);
                }
            }
            for(int a:new int[]{-1,1})for(int c:new int[]{-1,1}){
                int ux=x+a*(r-1),uz=z+c*(r-1);
                b.box(ux,floor+2,uz,ux,roof,uz,POWER_BRICK);
                b.set(ux,floor+3,uz,SANDSTONE);
                b.set(ux,roof-1,uz,SANDSTONE);
                b.set(x+a*r,floor+2,z+c*r,RED_SANDSTONE);
                b.set(x+a*r,floor+3,z+c*r,digit);
                int dx=(a+c)/2,dz=(a-c)/2;
                int px=x+dx*r,pz=z+dz*r;
                b.box(px,floor+2,pz,px,roof,pz,POWER_BRICK);
                for(int j=floor+3;j<roof-2;j++)b.set(px,j,pz,digit);
                int len=max(1,r-1);
                for(int side:new int[]{-1,1}){
                    b.line(px,roof,pz,px+dz*len*side,roof-len,pz+dx*len*side,0,SANDSTONE);
                    b.line(px+dz*len*side,roof-len,pz+dx*len*side,
                            x+(dx+dz*side)*len,roof,z+(dz+dx*side)*len,0,POWER_BRICK);
                }
                b.set(px,roof,pz,SANDSTONE);
            }
        }
        int tip=y+t.height()+CombinatorialForms.antennaHeight(salt)-1;
        b.box(x,y+t.height(),z,x,tip,z,POWER_BRICK);
        for(int s:new int[]{-1,1}){
            b.line(x,tip+1,z,x+s*2,tip-1,z,0,SANDSTONE);
            b.line(x,tip+1,z,x,tip-1,z+s*2,0,SANDSTONE);
        }
    }

    // Keep the six panes touching the centre. The three TREE labels have
    // distinct profiles, so the pigment need not do all the work.
    static void glassNode(VoxelBrush b,int x,int y,int z,boolean scg,int label) {
        int glass=scg?SCG_SHELL:TREE_SHELL+label;
        for(int sign:new int[]{-1,1}){
            b.set(x+sign,y,z,glass);
            b.set(x,y+sign,z,glass);
            b.set(x,y,z+sign,glass);
            if(scg){
                // Two opposed staples meet at the socket of a trivalent joint.
                b.box(x+sign,y+sign,z-1,x+sign,y+sign,z+1,SCG_EDGE);
                b.box(x-1,y+sign,z-sign,x+1,y+sign,z-sign,glass);
            }else if(label==0){
                b.set(x,y+2*sign,z,glass);
                for(int t:new int[]{-1,1}){
                    b.set(x+t,y+sign,z,glass);
                    b.set(x,y+sign,z+t,glass);
                }
            }else{
                b.set(x+2*sign,y,z,glass);
                b.set(x,y,z+2*sign,glass);
                for(int t:new int[]{-1,1}){
                    b.set(x+sign,y,z+t,glass);
                    b.set(x+sign,y+(label==1?1:-1),z+t,glass);
                }
            }
        }
    }

    /** Four radial arrows bearing 3s. Also used by natural and bonemeal growth. */
    static void graham(VoxelBrush b,int x,int y,int z,int h,long salt) {
        int fork=y+h/3;
        b.box(x,y-1,z,x,fork+1,z,POWER_BRICK);
        double angle=WorldNoise.unit(salt)*TAU;
        for(int i=0;i<4;i++) {
            double t=angle+i*PI*.5, c=cos(t),s=sin(t);
            double r=2.6+h*.15;
            int cap=y+h-((i+floorMod(salt,3))%3);
            int a=(int)round(x+c*r),d=(int)round(z+s*r);
            b.line(x,y+1,z,x+1.5*c,y-1,z+1.5*s,0,POWER_BRICK);
            b.line(x,fork,z,a,cap-2,d,0,POWER_BRICK);
            b.box(a,cap-2,d,a,cap-1,d,POWER_BRICK);
            b.set(a,cap,d,DIGIT+3);
            for(int side:new int[]{-1,1}){
                int u=(int)round(a-side*1.6*s),v=(int)round(d+side*1.6*c);
                b.line(a,cap-1,d,u,cap-2,v,0,POWER_BRICK);
                b.set(u,cap-3,v,DIGIT+3);
            }
            int innerX=(int)round(x+c*r*.54),innerZ=(int)round(z+s*r*.54);
            b.line(a,cap-2,d,innerX,cap-2,innerZ,0,POWER_BRICK);
            b.set(innerX,cap-1,innerZ,DIGIT+3);
        }
    }

    // Three distinct incomplete projections: a slashed empty set, nested
    // missing rooms and an ascending stair that has lost its landing.
    static void absence(VoxelBrush b,int x,int y,int z,long salt) {
        var plane=new Plane(b,x,y,z,WorldNoise.unit(WorldNoise.mix(salt+21*733))*TAU);
        switch(floorMod(salt>>>8,3)) {
            case 0 -> {
                int r=8+floorMod(salt,5);
                for(int band=0;band<2;band++) {
                    int rr=r-band*2;
                    for(int i=0;i<72;i++){
                        if(floorMod(i+band*11,36)<6)continue;
                        double a=TAU*i/72,d=a+TAU/72;
                        plane.stroke(rr*cos(a),r+1+rr*sin(a),band*2,rr*cos(d),r+1+rr*sin(d),band*2,
                                band==0?(i%18<6?UnderworldScenery.SMOKED_GLASS:SCG_SHELL):ABSENCE_GLASS);
                    }
                }
                for(int i=-r;i<r;i++)if(abs(i)>2)
                    plane.stroke(i,r+1+i,0,i+1,r+2+i,0,UnderworldScenery.SMOKED_GLASS);
            }
            case 1 -> {
                for(int k=0;k<3;k++){
                    int r=9-3*k, h=k*4;
                    for(int side:new int[]{-1,1}){
                        int u=side*r;
                        plane.stroke(u,h,-r,u,h+r,-r,SCG_SHELL);
                        plane.stroke(u,h+r+2,-r,u,h+2*r,-r,ABSENCE_GLASS);
                        plane.stroke(u,h+2*r,-r,u,h+2*r,r,SCG_SHELL);
                        plane.stroke(u,h+2*r,-r,u,h+2*r,-r+2,UnderworldScenery.SMOKED_GLASS);
                        plane.stroke(u,h+2*r,r,u,h+r,r,SCG_SHELL);
                        plane.stroke(u,h,-r,u,h,0,ABSENCE_GLASS);
                        plane.stroke(u,h+2*r,-r,side*2,h+2*r,-r,SCG_SHELL);
                        plane.stroke(u,h+2*r,r,0,h+2*r,r,SCG_SHELL);
                        plane.stroke(u,h,-r,u,h+2,-r,UnderworldScenery.SMOKED_GLASS);
                    }
                }
            }
            default -> {
                for(int n=0;n<=17;n++){
                    if(n==5||n==6||n==12||n==16)continue;
                    int span=n<6?3:n<12?2:1;
                    plane.stroke(n,n+1,-span,n,n+1,span,SCG_SHELL);
                    plane.stroke(n,n+1,-span,n,n+1,-span+1,UnderworldScenery.SMOKED_GLASS);
                    if(n%3!=1)plane.stroke(n,n+1,-span,n,n+3,-span,SCG_SHELL);
                    if(n<9)plane.stroke(n,n+1,span,n,n+3,span,ABSENCE_GLASS);
                }
                plane.stroke(-6,0,0,-6,10,0,SCG_SHELL);
                plane.stroke(-6,10,0,-2,10,0,SCG_SHELL);
                plane.stroke(-6,0,0,-6,2,0,UnderworldScenery.SMOKED_GLASS);
            }
        }
    }

    private record Plane(VoxelBrush b,int x,int y,int z,double c,double s) {
        Plane(VoxelBrush b,int x,int y,int z,double a){this(b,x,y,z,cos(a),sin(a));}
        void stroke(double u,double v,double w,double p,double q,double r,int block) {
            b.line(x+u*c-w*s,y+v,z+u*s+w*c,x+p*c-r*s,y+q,z+p*s+r*c,0,block);
        }
    }

    /** A continuous (2,3) torus knot. A second strand traces the seam on its
     * outside; at each crossing the front and back runs are at different depths. */
    static void astraKnot(VoxelBrush b,int x,int ground,int z,double scale,long salt) {
        double yaw=TAU*WorldNoise.unit(salt),c=cos(yaw),s=sin(yaw);
        double pitch=(WorldNoise.unit(WorldNoise.mix(salt))-.5)*1.16;
        double C=cos(pitch),S=sin(pitch),roll=TAU*WorldNoise.unit(WorldNoise.mix(salt+11));
        double R=25*scale+3,cy=ground+R+4;
        int wind=(salt&1)==0?-1:1;
        for(int layer=0;layer<2;layer++){
            double px=0,py=0,pz=0;
            for(int i=0;i<=156;i++){
                double t=i*TAU/156;
                double a=2*t+roll,r=R*(.685+.315*cos(3*t))+(layer==0?0:1.68);
                double u=r*cos(a),v=r*sin(a),w=wind*R*.33*sin(3*t)+layer*.8;
                double xx=x+c*u-s*(w*C+v*S),yy=cy+v*C-w*S,zz=z+s*u+c*(w*C+v*S);
                int material=layer==1?AstraCity.MINT:(i%26<3?AstraCity.MINT_GLASS:AstraCity.WHITE);
                if(i>0)b.tube(px,py,pz,xx,yy,zz,layer==0?1.62:.91,material);
                px=xx;py=yy;pz=zz;
            }
        }
        // The old six panes and the pearl stay at the optical centre.
        int Y=(int)round(cy);
        for(int axis=0;axis<3;axis++)for(int d:new int[]{-1,1}) {
            int dx=axis==0?d:0,dy=axis==1?d:0,dz=axis==2?d:0;
            b.set(x+dx,Y+dy,z+dz,SCG_SHELL);
            b.set(x+dx*2,Y+dy*2,z+dz*2,AstraCity.MINT);
        }
        b.set(x,Y,z,CLOUD_PEARL);
    }

    /** Two torn condensation fronts. Keep the inner column, pearl mask and
     * hanging fir anchor completely independent of the peripheral wisps. */
    static void wave(VoxelBrush b,int x,int y,int z,long salt){
        double r=cloudWidth(salt)*.5,h=cloudHeight(salt),phase=TAU*WorldNoise.unit(salt);
        for(int band=0;band<2;band++){
            double base=r*(band==0?1.14:1.34);
            double py=y+h*(band==0?.59:.53);
            for(int i=0;i<160;i++){
                int gap=floorMod(i+floorMod(salt,40),40);
                if(gap<(band==0?3:14))continue;
                double a=TAU*i/160,d=TAU*(i+1)/160;
                double ry=1.5*cos(a*3+phase);
                b.tube(x+cos(a)*base,py+ry,z+sin(a)*base,
                       x+cos(d)*base,py+1.5*cos(d*3+phase),z+sin(d)*base,
                       band==0?1.55:.94,band==0?CLOUD:CLOUD_SHADE);
                if(band==0 && gap>9 && gap<31) {
                    double radius=2+1.6*pow(sin((gap-10)*PI/21),2);
                    b.ellipsoid(x+cos(a)*base,py+ry+.41,z+sin(a)*base,radius,1.7,radius,CLOUD);
                }
            }
        }
    }
}
