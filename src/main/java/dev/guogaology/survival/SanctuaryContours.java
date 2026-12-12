package dev.guogaology.survival;

import dev.guogaology.world.VoxelBrush;
import static dev.guogaology.survival.SanctuaryLayout.*;
import static java.lang.Math.*;

/** Open structures. A continuous floor or gallery is built before a route is cut into it.
 * No random palette substitutions. Every repeated element has a structural role. */
final class SanctuaryContours {
    private SanctuaryContours(){}
    private static int n(double x){return (int)round(x);}
    private static Point polar(double radius,int y,double a){return new Point(n(radius*cos(a)),y,n(radius*sin(a)));}
    private static void link(SanctuaryLayout p,byte m,double width,Point... points){
        for(int i=1;i<points.length;i++)p.beam(points[i-1],points[i],width,m);
    }
    private static VoxelBrush brush(SanctuaryLayout p){
        return new VoxelBrush(-p.width/2,p.width/2,0,p.height-1,-p.depth/2,p.depth/2,
                (x,y,z,m)->p.set(x,y,z,(byte)m));
    }
    private static void pedestal(SanctuaryLayout p,int x,int z,int floor,int radius,byte face,byte border){
        p.disk(x,z,floor-1,floor,radius,face);
        p.ring(x,z,floor-2,floor,radius-1,radius,border);
    }

    // The outline is a missing disc. Two incomplete, slightly displaced faces
    // of the same object make a parallax sight through the middle of the site.
    static void absence(SanctuaryLayout p){
        for(int i=0;i<8;i++){
            double a=i*PI/4;
            int x=n(47*cos(a)),z=n(47*sin(a)),y=7+i%3*7;
            for(int u=-14;u<=14;u++)for(int v=-14;v<=14;v++){
                int d=max(max(abs(u),abs(v)),abs(u)+abs(v)-8);
                if(d>14)continue;
                p.box(x+u,y-1,z+v,x+u,y,z+v,d==14?SPAR:GLASS);
                if(d==12&&(u==0||v==0))p.set(x+u,y,z+v,LHO_O);
            }
            p.sampleNiche(new Point(x+6,y,z-6));
            for(int j=-1;j<=1;j++){
                Point tip=polar(58,y+8+3*j,a+.095*j);
                p.box(tip.x(),y-5-2*j,tip.z(),tip.x(),tip.y(),tip.z(),SPAR);
                p.set(tip.x(),tip.y()+1,tip.z(),j<0?LHO_L:j==0?LHO_H:LHO_O);
                p.set(tip.x(),tip.y()+4,tip.z(),j==1?PHANTOM_PSI:j<0?PHANTOM_Z:PHANTOM_FOS);
            }
        }
        for(int side:new int[]{-1,1}){
            // Only the outermost arc has any opaque mass. The other arcs evaporate.
            for(int band=0;band<3;band++){
                Point last=null;
                for(int i=0;i<=360;i++){
                    double a=i*PI/180;
                    int phase=floorMod(i+side*64+band*28,360);
                    if(phase<34+band*21||abs(phase-212)<5+band*7){last=null;continue;}
                    double r=28-band*3.75;
                    Point q=new Point(n(cos(a)*r),34+n(sin(a)*r),side*(42+3*band)+n(4*sin(a)));
                    if(last!=null)link(p,band==0?RELIEF_EDGE:band==1?SPAR:GLASS,band==0?1.75:1,last,q);
                    if(i%30==0&&band==0){
                        Point end=new Point(n(cos(a)*32),34+n(sin(a)*30),q.z());
                        link(p,SPAR,1,q,end);
                        p.set(end.x(),end.y(),end.z(),CYAN);
                    }
                    last=q;
                }
            }
        }
        // Floating hour hand / empty-set stroke across the gap, broken in the middle.
        for(int d:new int[]{-1,1})for(int i=10;i<=44;i++){
            int x=i*d,y=34-n(x*.63);
            if(i==17||i==22)continue;
            p.sphere(x,y,d*3,i<20?1:1.55,i%6==0?SPAR:RELIEF_EDGE);
        }
        p.ring(0,0,29,30,33,37,GLASS);
    }

    // A mountain range made of columns of a matrix. Seven pencil-thin
    // archives, staggered along z. The city is held up by its two brackets.
    static void matrix(SanctuaryLayout p){
        for(int x=-53;x<=53;x++)for(int z=-53;z<=53;z++){
            int d=max(abs(x),abs(z));
            if(abs(x)+abs(z)>99)continue;
            int edge=min(53-abs(x),53-abs(z));
            p.box(x,0,z,x,3,z,edge<2?TRIM:FLOOR);
            if(d>=24&&d<50)p.box(x,14,z,x,16,z,d==49||d==24?TRIM:FLOOR);
            if(d>=29&&d<44)p.box(x,38,z,x,40,z,d==43?TRIM:FLOOR);
        }
        // The same seven heights are projected onto a forward mountain ridge.
        // A raised centre leaves room for the two walks through the gate.
        int[] skyline={1,3,2,5,3,4,2};
        for(int i=0;i<7;i++){
            int x=12*(i-3),h=26+skyline[i]*7,bottom=i==3?16:3;
            p.box(x-3,bottom,43,x+3,h,47,TRIM);
            p.box(x-2,bottom,48,x+2,h,48,RELIEF_EDGE);
            for(int j=bottom+3;j<h-5;j+=7){
                p.box(x-2,j,49,x+2,j,49,MAIN);
                p.set(x,j,50,CYAN);
            }
            for(int d:new int[]{-1,1}){
                link(p,WHITE,1.1,new Point(x+d*3,h-4,47),new Point(x+d*3,h+2,47),
                     new Point(x,h+6,47));
                link(p,RELIEF_EDGE,1.45,new Point(x,h-1,44),new Point(x+d*6,h-8,43));
            }
            p.box(x-2,h-3,48,x+2,h+1,50,CYAN);
            p.set(x,h-1,51,LIGHT);
            if(i>0){
                Point prev=new Point(x-12,26+skyline[i-1]*7,49);
                link(p,RELIEF_EDGE,1.65,prev,new Point(x,h,49));
                link(p,CYAN,.98,new Point(x-12,prev.y(),51),new Point(x,h,51));
                link(p,TRIM,1.6,new Point(x-12,16,45),new Point(x-6,23,45),new Point(x,16,45));
            }
        }
        for(int row=0;row<3;row++)for(int col=0;col<7;col++){
            int x=(col-3)*13,z=-49+row*7;
            int height=39+skyline[col]*8-row*7;
            p.box(x-5,4,z-2,x+5,height,z+2,MAIN);
            for(int d:new int[]{-1,1}){
                p.box(x+4*d,4,z-3,x+4*d,height+1,z+3,TRIM);
                p.box(x+4*d,17,z+3,x+4*d,height,z+3,WHITE);
            }
            p.box(x-4,height,z-3,x+4,height+1,z+3,CYAN);
            // One 3 x 7 BMS on the outer face. Cells share their source panel
            // even when their columns belong to different chunks.
            for(int u=-2;u<=2;u++)for(int v=0;v<5;v++){
                p.bms(x+u,20+row*7+v,-52,new Point(0,30,-52),2-row,col);
                p.bms(x+u,height-6+v,z+3,new Point(0,30,-52),2-row,col);
            }
        }
        for(int d:new int[]{-1,1}){
            for(int k=0;k<6;k++){
                int z=42-15*k,x=d*(44+k%2*4),y=26+8*k;
                p.box(x-3,3,z-4,x+3,y,z+4,TRIM);
                p.box(x-4,y-3,z-5,x+4,y,z+5,MAIN);
                p.box(x-4,y,z-5,x+4,y,z+5,WHITE);
                p.box(x-1,4,z+5,x+1,y-4,z+5,RELIEF_EDGE);
                if(k<5)link(p,CYAN,1.35,new Point(x,y,z),new Point(d*(48-k%2*4),y+8,z-15));
            }
            // The two tall open brackets frame the playable mountain diagram.
            p.box(d*50-2,3,18,d*50+2,69,23,RELIEF_EDGE);
            for(int y:new int[]{5,68}){
                p.box(min(d*35,d*51),y-1,18,max(d*35,d*51),y+1,23,RELIEF_EDGE);
                p.box(min(d*35,d*51),y,24,max(d*35,d*51),y,24,CYAN);
            }
            for(int k=0;k<4;k++){
                int x=d*(9+k*9),h=10+7*k;
                p.box(x-3,3,28,x+3,h,36,MAIN);
                p.box(x-3,h,28,x+3,h+1,36,TRIM);
                p.box(x-1,4,37,x+1,h,37,NUMBER);
                Point q=new Point(x,h+2,33);
                p.sphere(x,h+2,33,2,CYAN);
                if(k>0)link(p,Y_WOOD,1,q,new Point(x-9*d,h-5,33));
                if(k>=2)link(p,Y_WOOD,1.5,q,new Point(x,h+9,17),new Point(x,h+9,-13));
            }
            // A second, steeper forward approach to the arena.
            p.walk(new Point(d*13,3,36),new Point(d*33,16,31),3);
            p.walk(new Point(d*33,16,31),new Point(d*36,40,-8),3);
        }
    }

    // Cut one head, two grow back. Each of the three root arches forks at the
    // gallery into two necks. Each neck terminates in a six-petalled blossom.
    static void garden(SanctuaryLayout p){
        VoxelBrush b=brush(p);
        pedestal(p,0,0,2,42,SOIL,MAIN);
        for(int i=0;i<6;i++){
            double a=i*PI/3;
            int x=n(44*cos(a)),z=n(44*sin(a));
            pedestal(p,x,z,2,15,SOIL,TRIM);
            pedestal(p,x,z,26,14,MAIN,TRIM);
            link(p,LOG,3,new Point(0,8,0),new Point(x/2,2,z/2),new Point(x,2,z));
            for(int j=-1;j<=1;j++){
                double t=a+j*.23;
                link(p,TRIM,1.7,polar(51,2,t),polar(39,14,a),polar(48,25,t));
            }
            p.walk(polar(30,26,a),polar(45,26,a),5);
        }
        p.ring(0,0,22,24,28,45,MAIN);
        for(int y=2;y<=23;y++)p.ring(0,0,y,y,6,9+(int)(abs(y-13)*.6),LOG);
        for(int i=0;i<3;i++){
            double a=2*PI*i/3-PI/2;
            Point fork=polar(40,31,a);
            link(p,LOG,4,new Point(0,12,0),polar(27,15,a-.16),fork);
            for(int d:new int[]{-1,1}){
                double t=a+d*.50;
                int h=48+floorMod(i*7+d*6,16);
                Point curl=polar(46,40,a+d*.28),tip=polar(39,h,t);
                link(p,LOG,3.2,fork,curl,polar(44,h-6,t),tip);
                link(p,RELIEF_EDGE,1.6,polar(43,30,a),polar(49,40,a+d*.28),polar(47,h-6,t),tip);
                // Outline of the seed pod, open towards the sky.
                for(int j=0;j<6;j++){
                    double q=j*PI/3+t;
                    int x=tip.x(),z=tip.z();
                    for(int k=0;k<10;k++){
                        double f=k*.1,r=1+k;
                        double y=h-3+f*9+sin(f*PI)*2.4;
                        double w=1+2.2*sin(f*PI);
                        b.ellipsoid(x+cos(q)*r,y,z+sin(q)*r,w,2,w,j%2==0?MAIN:VIOLET);
                        b.ellipsoid(x+cos(q)*r,h-6+f*6,z+sin(q)*r,w,1.6,w,RELIEF_EDGE);
                    }
                    Point bud=new Point(x+n(5*cos(q)),h+7,z+n(5*sin(q)));
                    link(p,TEAL,.9,tip,bud);
                    p.sphere(bud.x(),bud.y(),bud.z(),1.35,GOLD);
                }
                b.ellipsoid(tip.x(),h+2,tip.z(),3,6,3,CYAN);
                // Hanging roots are sparse, and leave the higher passage clear.
                for(int j=0;j<9;j++){
                    Point root=polar(49+j%3,40,a+d*(.24+j*.02));
                    int bottom=30+floorMod(j*7+i,9);
                    b.box(root.x(),bottom,root.z(),root.x(),40,root.z(),LEAF);
                }
            }
        }
        p.walk(new Point(0,2,39),new Point(0,2,31),5);
        p.walk(new Point(0,2,31),new Point(-36,26,31),5);
        p.walk(new Point(-36,26,31),new Point(-36,26,12),5);
    }

    static boolean onLoom(int x,int z){
        return x>=-66&&x<=60&&z>=-54&&z<=46&&5*x+6*z<=114;
    }

    // An open-air triangular zither. The strings share one sloping bridge.
    // Cloth passes alternately above and below each warp thread.
    static void loom(SanctuaryLayout p){
        for(int z=-54;z<=46;z++)for(int x=-66;x<=60;x++){
            if(!onLoom(x,z))continue;
            int edge=min(x+66,z+54);
            p.box(x,0,z,x,3,z,edge<2?TRIM:FLOOR);
            if(x>=-45&&z>=-29)continue;
            if(x<-47||z<-35)for(int y:new int[]{16,32}){
                p.box(x,y-2,z,x,y,z,edge<2||x==-48||z==-36?TRIM:PATTERN);
            }
        }
        for(int k=0;k<=15;k++){
            int x=-60+8*k;
            int h=61-n(44*pow(k/15.,1.5));
            int z=n(43-k*5.6);
            if(k<15){
                int h2=61-n(44*pow((k+1)/15.,1.5));
                link(p,RELIEF_EDGE,2.9,new Point(x,h,z),new Point(x+8,h2,n(43-(k+1)*5.6)));
                link(p,TRIM,1.3,new Point(x,h+2,z+1),new Point(x+8,h2+2,n(43-(k+1)*5.6)+1));
                link(p,LOG,2,new Point(x,4,z),new Point(x+8,4,n(43-(k+1)*5.6)));
            }
            p.box(x,4,z,x,h,z,k%3==0?GOLD:TRIM);
            if(k%4==0||k==15){
                p.box(x-2,3,z-2,x+2,h,z+2,RELIEF_EDGE);
                p.box(x-2,h-4,z-2,x+2,h-3,z+2,CYAN);
            }
            int pitch=5+(k*3)%8;
            p.sphere(x,pitch,z,1.65,k%3==0?TEAL:GOLD);
        }
        for(int k=0;k<8;k++){
            int z=-49+k*12,x=-62;
            p.box(x-1,4,z-1,x+1,52,z+1,LOG);
            p.box(x,4,z,x,52,z,TRIM);
            int u=-58+14*k;
            p.box(u-1,4,-53,u+1,49,-51,LOG);
            p.box(u-2,47,-54,u+2,50,-50,PATTERN);
        }
        for(int z=-50;z<33;z++)for(int x=-60;x<49;x++){
            int diag=5*x+6*z;
            if(diag> -64)continue;
            int dx=floorMod(x+60,12),dz=floorMod(z+50,12);
            if(dx>6&&dz>4)continue;
            double height=52+5*sin(x*.105+z*.05)+3*cos(z*.123)+.032*(-x+z);
            int y=n(height);
            byte m=dx<=6?(dx==0||dx==6?TRIM:dx==3?CYAN:PATTERN)
                    :(dz==0||dz==4?GOLD:RELIEF_EDGE);
            if(dx<=6&&dz<=4&&floorMod(floorDiv(x,12)+floorDiv(z,12),2)==0)m=TEAL;
            p.box(x,y-1,z,x,y,z,m);
            if(dx==3&&dz==2){
                p.box(x,y-4,z,x,y-2,z,CHAIN);
                p.set(x,y-5,z,LANTERN);
            }
        }
        p.walk(new Point(14,3,-27),new Point(14,16,-45),3);
        p.walk(new Point(14,16,-45),new Point(42,32,-45),3);
    }

    // Six vertical accelerators around a toroidal campus. From the computing
    // floor a plume breaks through the concentric rings and carries the knot.
    static void astra(SanctuaryLayout p){
        VoxelBrush b=brush(p);
        pedestal(p,0,0,2,50,MAIN,TRIM);
        for(int level=0;level<4;level++){
            int y=new int[]{18,36,48,70}[level];
            int r=level==2?34:46;
            p.ring(0,0,y-2,y,20,r,MAIN);
            p.ring(0,0,y-1,y-1,r,r+1,RELIEF_EDGE);
            p.ring(0,0,y,y,r,r+1,TRIM);
            for(int i=0;i<36;i++){
                double a=i*PI/18;
                Point light=polar(r+1,y-1,a);
                p.set(light.x(),light.y(),light.z(),CYAN);
            }
        }
        for(int i=0;i<6;i++){
            double a=i*PI/3;
            Point axis=polar(44,0,a);
            int x=axis.x(),z=axis.z(),h=80+(i%3)*9;
            for(int y=0;y<h;y++){
                int r=4+n(3*abs(cos(y*.082+i)));
                p.disk(x,z,y,y,r,MAIN);
                p.ring(x,z,y,y,r-1,r,y%16==0?WHITE:y%16<4?TRIM:GLASS);
                p.disk(x,z,y,y,r-2,AIR);
                Point rail=polar(r+1,y,a);
                p.box(x+rail.x()-1,y,z+rail.z()-1,x+rail.x()+1,y,z+rail.z()+1,RELIEF_EDGE);
                p.set(x+rail.x(),y,z+rail.z(),LIGHT);
            }
            p.disk(x,z,h,h,7,TRIM);
            p.disk(x,z,h+1,h+1,4,LIGHT);
            link(p,MAIN,2,polar(44,h,a),polar(34,h+6,a),polar(22,84,a));
            link(p,TRIM,1.5,polar(44,h+3,a),polar(34,h+9,a),polar(22,87,a));
            p.box(x,h+1,z,x,h+10,z,SPAR);
            p.set(x,h+11,z,LIGHT);
        }
        // Two offset satellites of each ring contain the small hardware galleries.
        for(int x:new int[]{-38,38})for(int z:new int[]{-38,38}){
            for(int y:new int[]{2,18,36,70}){
                pedestal(p,x,z,y,12,MAIN,TRIM);
                int d=x/38,e=z/38;
                link(p,MAIN,2,new Point(x,y-2,z),new Point(x-13*d,y-2,z-13*e));
                for(int slot=-2;slot<=2;slot++){
                    p.box(x+slot*3,y+1,z+7*e,x+slot*3+1,y+4,z+7*e,SERVER);
                    p.set(x+slot*3,y+5,z+7*e,LIGHT);
                }
                for(int k=0;k<18;k++){
                    double a=atan2(z,x)+k*.16-1.36;
                    Point q=polar(11,0,a);
                    p.box(x+q.x(),y+1,z+q.z(),x+q.x(),y+6,z+q.z(),k%4==0?TRIM:GLASS);
                }
            }
        }
        for(int y=58;y<90;y++){
            int r=6+n(.031*(y-73)*(y-73));
            p.disk(0,0,y,y,r+1,CLOUD_SHADE);
            p.disk(0,0,y,y,r,CLOUD);
        }
        for(int i=0;i<13;i++){
            double a=2*PI*i/13;
            Point q=polar(24,88+i%3*2,a);
            b.ellipsoid(q.x(),q.y()-3,q.z(),13,6,13,CLOUD_SHADE);
            b.ellipsoid(q.x(),q.y()+1,q.z(),13,8+i%4,13,CLOUD);
        }
        b.ellipsoid(0,94,0,23,12,23,CLOUD);
        p.ring(0,0,79,80,24,29,TRIM);
        p.ring(0,0,80,80,29,30,WHITE);
        p.ring(0,0,93,93,42,43,CYAN);
        AstraCrown.place(p);
    }
}
