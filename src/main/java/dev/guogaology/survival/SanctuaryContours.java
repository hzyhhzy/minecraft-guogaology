package dev.guogaology.survival;

import dev.guogaology.world.ThemeRelief;
import static dev.guogaology.survival.SanctuaryLayout.*;

/**
 * Large structural forms. Written before paths, headroom, exhibits and caches,
 * using the same finite blueprint and collision reservation as the rooms.
 */
final class SanctuaryContours {
    private SanctuaryContours(){}
    private static int n(double v){return (int)Math.round(v);}
    private static Point polar(double r,int y,double a){return new Point(n(r*Math.cos(a)),y,n(r*Math.sin(a)));}
    private static void jewel(SanctuaryLayout p,Point q,double r,byte m){p.sphere(q.x(),q.y(),q.z(),r,m);}

    // A stepped set of nine actual BMS columns. Their heights follow the top
    // row, and the two successive readings are cut into the front and back.
    static void matrixRoof(SanctuaryLayout p){
        for(int col=0;col<9;col++){
            int x=(col-4)*8,top=65+ThemeRelief.matrixValue(1,0,col)*3;
            for(int u=-4;u<4;u++){
                int ridge=top+3-Math.abs(u);
                int xx=x+u;
                p.box(xx,62,-35,xx,63,35,Math.abs(u)<3?GLASS:RELIEF_EDGE);
                for(int z=-36;z<=36;z++){
                    boolean rib=z%12==0||u==-4;
                    p.box(xx,ridge-1,z,xx,ridge,z,rib?RELIEF_EDGE:SPAR);
                    if(u==0&&z%12==0)p.set(xx,ridge,z,CYAN);
                }
                for(int sign:new int[]{-1,1}){
                    int end=sign*36;
                    p.box(xx,63,end,xx,ridge,end,TRIM);
                    int value=ThemeRelief.matrixValue(1,sign==1?1:2,col);
                    if(u>=-2&&u<2&&value>0)p.box(xx,64,end,xx,63+value*3,end,GLASS);
                }
            }
        }
        // Paired bracket ends and a bifurcating buttress in each corner.
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
            int x=sx*44,z=sz*44;
            p.box(x-10,62,z-10,x+10,63,z+10,RELIEF_EDGE);
            for(int i=-2;i<=2;i++){
                int h=66+(2-Math.abs(i))*5,xx=x+4*i;
                p.box(xx-1,64,z-8,xx+1,h,z+8,TRIM);
                p.box(xx-1,h,z-8,xx+1,h,z+8,RELIEF_EDGE);
                p.box(xx,64,z-9,xx,h,z-9,GLASS);
                p.box(xx,64,z+9,xx,h,z+9,GLASS);
                p.set(xx,h+1,z+9,CYAN);p.set(xx,h+1,z-9,CYAN);
            }
            for(int y:new int[]{12,36,58}){
                p.box(x-11,y,z-11,x+11,y+1,z-10,RELIEF_EDGE);
                p.box(x-11,y,z+10,x+11,y+1,z+11,RELIEF_EDGE);
                p.box(x-11,y,z-9,x-10,y+1,z+9,RELIEF_EDGE);
                p.box(x+10,y,z-9,x+11,y+1,z+9,RELIEF_EDGE);
            }
            for(int i=-1;i<=1;i++){
                int xx=x+i*7;
                p.box(xx-1,3,sz*55,xx+1,62,sz*55,RELIEF_EDGE);
                for(int y=6;y<61;y+=8)p.set(xx,y,sz*56,LIGHT);
            }
        }
        // More than one layer of arch is visible on the approach.
        for(int sign:new int[]{-1,1})for(int j=0;j<3;j++){
            int x=sign*(12+j*4),z=53-j*7;
            p.beam(new Point(x,2,z),new Point(x,15+j*4,z),1.9,RELIEF_EDGE);
            p.beam(new Point(x,15+j*4,z),new Point(0,26+j*5,z),1.9,RELIEF_EDGE);
            p.beam(new Point(x,15+j*4,z+2),new Point(0,26+j*5,z+2),1.1,CYAN);
        }
    }

    // Two accelerating ascents cross successive window bays; the arrowheads
    // break the eaves in profile. Keep the 16 actual windows per storey open.
    static void power(SanctuaryLayout p){
        for(int side=0;side<2;side++){
            Point prev=null;
            for(int h=0;h<=227;h++){
                int floor=Math.min(9,h/23);
                double a=side*Math.PI-.86+h*(.011+h*.00012);
                double radius=36.5-.018*h;
                Point q=polar(radius,h+2,a);
                if(prev!=null)p.beam(prev,q,1.55,MAIN);
                p.beam(polar(radius+1,h+2,a-.016),polar(radius+1,h+2,a+.016),.96,GOLD);
                if(h%23==15){
                    p.beam(polar(PowerPagoda.radius(floor),h+2,a),q,1.6,TRIM);
                    for(int k:new int[]{-1,1})
                        p.beam(polar(radius,h-5,a+k*.22),q,1.5,TRIM);
                    jewel(p,q,1.55,LIGHT);
                }
                prev=q;
            }
        }
        // The roof itself is an iteration. Four diminishing tiled tiers
        // concentrate the ascent into a single golden finial.
        for(int i=0;i<4;i++){
            int y=227+5*i,r=28-i*7;
            p.disk(0,0,y,y,r,DARK);
            p.ring(0,0,y,y+1,r-2,r,GOLD);
            p.cone(0,0,y+1,y+5,r-2,Math.max(1,r-11),DARK,true);
            for(int corner=0;corner<8;corner++){
                double a=corner*Math.PI/4;
                Point q=polar(r+1,y+2,a);
                p.beam(polar(Math.max(1,r-10),y+5,a),q,1,TRIM);
                jewel(p,q,1.1,LIGHT);
            }
        }
        p.box(-1,245,-1,1,249,1,GOLD);
        for(int sign:new int[]{-1,1}){
            p.box(sign*9-1,2,31,sign*9+1,15,33,TRIM);
            p.beam(new Point(sign*13,11,33),new Point(0,23,33),1.9,GOLD);
            p.beam(new Point(sign*9,10,35),new Point(0,18,35),1.2,LIGHT);
        }
    }

    // Six calyces. Each structural fork produces two more botanical ribs;
    // the coloured glass leaves point away from the central open court.
    static void garden(SanctuaryLayout p){
        for(int i=0;i<6;i++){
            double a=i*Math.PI/3;
            int x=n(Math.cos(a)*43),z=n(Math.sin(a)*43);
            p.ring(x,z,25,26,12,16,RELIEF_EDGE);
            for(int l=0;l<8;l++){
                double u=l*Math.PI/4+a;
                Point prev=null;
                for(int j=0;j<=17;j++){
                    double t=j/17.0,r=15*(1-t)+6*Math.sin(t*Math.PI);
                    double v=u+t*.47,half=5.7*Math.sin(Math.PI*t);
                    Point q=new Point(x+n(r*Math.cos(v)),26+j,z+n(r*Math.sin(v)));
                    for(int k=-n(half);k<=n(half);k++)
                        p.set(q.x()-n(k*Math.sin(v)),q.y(),q.z()+n(k*Math.cos(v)),
                                k==0?TRIM:Math.abs(k)==n(half)?RELIEF_EDGE:l%2==0?SET_GLASS:LEAF);
                    if(prev!=null)p.beam(prev,q,1.05,RELIEF_EDGE);
                    prev=q;
                }
                p.beam(new Point(x,26,z),new Point(x+n(13*Math.cos(u)),26,z+n(13*Math.sin(u))),1.1,RELIEF_EDGE);
            }
            Point knee=polar(39,43,a);
            p.beam(polar(43,26,a),knee,2.8,RELIEF_EDGE);
            for(int s:new int[]{-1,1}){
                Point elbow=polar(39,52,a+s*.24);
                p.beam(knee,elbow,2.2,TRIM);
                p.beam(elbow,polar(20,64,a+s*.27),1.7,TRIM);
                Point tip=polar(48,58+(i%2)*5,a+s*.34);
                p.beam(elbow,tip,1.45,RELIEF_EDGE);
                jewel(p,tip,4.2,SET_GLASS);jewel(p,tip,2.2,TEAL);jewel(p,tip,1.2,LIGHT);
            }
            // Dense aerial roots support each of the six terrace edges.
            for(int d:new int[]{-1,1}){
                Point foot=polar(58,1,a+d*.25);
                p.beam(foot,polar(46,20,a+d*.28),2.45,RELIEF_EDGE);
                p.beam(polar(46,20,a+d*.28),polar(40,25,a),2.1,TRIM);
            }
        }
    }

    // A missing folio has unclosed corners and no pyramidal cap. Two
    // differently oriented fragments read as an empty-set sign from the gate.
    static void folio(SanctuaryLayout p,int x,int y,int z,int index){
        for(int j=0;j<3;j++){
            int h=y+25+j*4;
            for(int k=-13;k<=13;k++){
                if(k<9-j*3)p.box(x+k,h,z-13,x+k,h,z-12,j==1?TRIM:SPAR);
                if(k>-8+j*2)p.box(x+k,h,z+12,x+k,h,z+13,j==1?TRIM:SPAR);
                if(k<-2||j==0)p.set(x-13,h,z+k,SPAR);
                if(k>2||j==0)p.set(x+13,h,z+k,SPAR);
            }
        }
        for(int d:new int[]{-1,1}){
            int xx=x+13*d,zz=z+13*d;
            p.box(xx,y,zz,xx,y+33,zz,RELIEF_EDGE);
            for(int k=0;k<=3;k++){
                int h=y+k*8;
                p.box(xx-1,h,zz-1,xx+1,h,zz+1,SPAR);
                p.set(xx,h,zz,LIGHT);
            }
            int len=(index%3+1)*2;
            p.beam(new Point(xx,y,zz),new Point(xx-d*len,y,zz),1,RELIEF_EDGE);
        }
    }
    static void voidLens(SanctuaryLayout p){
        for(int j=0;j<2;j++){
            int z=j==0?60:-59;
            for(int k=0;k<180;k++){
                if(Math.floorMod(k+6,90)<8)continue;
                double a=k*Math.PI/90,b=(k+1)*Math.PI/90;
                for(int t=0;t<=1;t++){
                    int r=t==0?27:30;
                    Point from=new Point(n(r*Math.cos(a)),33+n(r*Math.sin(a)),z);
                    Point to=new Point(n(r*Math.cos(b)),33+n(r*Math.sin(b)),z);
                    p.beam(from,to,t==0?1.3:.84,t==0?RELIEF_EDGE:SPAR);
                    if(k%15==0)p.beam(from,new Point(from.x(),from.y(),z+(j==0?2:-2)),1.05,CYAN);
                }
            }
            // Leave a split across the slash, matching the two missing arcs.
            for(int d:new int[]{-1,1}){
                p.beam(new Point(d*5,33+d*5,z),new Point(28*d,33+d*28,z),1.6,RELIEF_EDGE);
                p.beam(new Point(d*5,33+d*5,z+1),new Point(28*d,33+d*28,z+1),.96,LIGHT);
            }
        }
    }

    // The roof is a loom. Eight bays are read from the same legal iBLP
    // as the valley terraces. A node opens a skylight in the woven tile.
    static void loomRoof(SanctuaryLayout p){
        for(int z=-56;z<=56;z++)for(int x=-68;x<=68;x++){
            double u=(x+68)/136.0,v=(z+56)/112.0;
            if(u+v>1.02)continue;
            int row=Math.min(8,1+(int)(v*8)),col=Math.min(8,(int)(u*9));
            int j=9-row;
            double a=u*9-col,b=v*8-Math.floor(v*8);
            int roof=42+n(20*(1-Math.abs(u-v)));
            boolean warp=a<.16,weft=b<.18;
            byte m=ThemeRelief.loomCell(j,col)?SPAR:MAIN;
            if(warp||weft)m=warp&&weft?LIGHT:warp?FIBER_WHITE:RELIEF_EDGE;
            p.box(x,roof,z,x,roof+2,z,m);
            boolean top=((col+row)&1)==0;
            if(warp&&top||weft&&!top)p.set(x,roof+3,z,warp?FIBER_WHITE:RELIEF_EDGE);
        }
        // On the outside of the hypotenuse, not behind its glass. The
        // white strings carry the same eight-note phrase twice.
        Point topLast=null, footLast=null;
        for(int i=0;i<16;i++){
            double f=(i+.5)/16;
            int x=-53+n(117*f),z=52-n(96*f),top=41+n(19*(1-Math.abs(2*f-1)));
            int h=top-8-ThemeRelief.note(i)*2;
            var tip=new Point(x,top,z);
            var foot=new Point(x,9,z);
            if(i!=0){
                p.beam(topLast,tip,2,RELIEF_EDGE);
                p.beam(footLast,foot,1.8,RELIEF_EDGE);
            }
            topLast=tip;footLast=foot;
            p.beam(new Point(x-5,top,z-5),tip,1.5,TRIM);
            p.beam(new Point(x-5,9,z-5),foot,1.3,TRIM);
            p.beam(foot,tip,1.07,FIBER_WHITE);
            p.sphere(x,h,z,2.7,RELIEF_EDGE);
            p.sphere(x+1,h,z+1,1.9,CYAN);
            p.set(x+2,h,z+2,LIGHT);
        }
        for(int i=0;i<=12;i++){
            int x=-60+8*i,h=46+ThemeRelief.note(i)*2;
            p.box(x-1,4,-56,x+1,h,-55,RELIEF_EDGE);
            p.box(x-1,h,-56,x+1,h+1,-55,FIBER_WHITE);
        }
    }

    static void astra(SanctuaryLayout p){
        // Transmission lines connect all four compute towers to the torus
        // above them. Two wave fronts pass underneath the knot.
        for(int j=0;j<2;j++){
            int r=j==0?49:34;
            Point last=null;
            for(int i=0;i<=192;i++){
                double a=i*Math.PI/96;
                Point q=polar(r,90-j*10+n(6*Math.cos(a*4)),a);
                if(last!=null)p.beam(last,q,1.5,i%16<2?LIGHT:j==0?TRIM:MAIN);
                if(i%24==0)p.beam(q,polar(r,70,a),1.4,TRIM);
                last=q;
            }
        }
        for(int side=0;side<4;side++){
            double a=side*Math.PI*.5;
            for(int d:new int[]{-1,1}){
                Point last=null;
                for(int k=0;k<=68;k++){
                    int u=d*(k>42?10:22-Math.max(0,k-30)),r=51;
                    Point q=new Point(n(r*Math.cos(a)-u*Math.sin(a)),k+2,n(r*Math.sin(a)+u*Math.cos(a)));
                    if(last!=null)p.beam(last,q,1.42,RELIEF_EDGE);
                    if(k%13==0)jewel(p,q,1.65,LIGHT);
                    last=q;
                }
                Point outer=polar(46,71,a+d*.22);
                p.beam(last,outer,1.8,TRIM);p.beam(outer,polar(14,94,a+d*.22),1.8,MAIN);
            }
        }
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
            int x=38*sx,z=38*sz;
            // Staggering the four corner radiators makes even a side view legible.
            for(int j=0;j<4;j++){
                int h=105+j*5-(sx==sz?0:9);
                int u=x+sx*(j*4-6);
                p.box(u-1,95,z-5,u+1,h,z+5,TRIM);
                p.box(u,97,z-6,u,h,z-6,RELIEF_EDGE);
                p.box(u,97,z+6,u,h,z+6,RELIEF_EDGE);
                p.box(u-1,h,z-5,u+1,h+1,z+5,LIGHT);
            }
            for(int level=0;level<5;level++){
                int y=3+level*17;
                for(int j=-8;j<=8;j+=4){
                    int tip=y+6+Math.floorMod(level+j/4,4)*2;
                    p.box(x+j,y,sz*52,x+j,tip,sz*52,RELIEF_EDGE);
                    p.box(sx*52,y,z+j,sx*52,tip,z+j,RELIEF_EDGE);
                    p.set(x+j,tip,sz*52,LIGHT);p.set(sx*52,tip,z+j,LIGHT);
                }
            }
        }
    }
    static void frontier(SanctuaryLayout p){
        // Exposed capstans and the return path of the punched tape, on the
        // front and back. Only the real 89-block tape on the bridge can run.
        for(int sign:new int[]{-1,1})for(int side:new int[]{-1,1}){
            int x=sign*44,z=side*40;
            for(int h=0;h<2;h++){
                int y=21+36*h;
                for(int u=-18;u<=18;u++)for(int v=-18;v<=18;v++){
                    double r=Math.hypot(u,v),a=Math.atan2(v,u);
                    if(r>17.5)continue;
                    boolean cog=Math.floorMod(n(a*12/Math.PI),2)==0;
                    if(r>16&&!cog)continue;
                    byte m=r<3?LIGHT:r<5||r>=14?TRIM:r>=12?DARK:
                            Math.abs(Math.sin(a*3+h*1.57))*r<1.8?FLOOR:FORMULA;
                    int depth=r<5?4:r>13?3:1;
                    p.box(x+u,y+v,Math.min(z-side*3,z+side*depth),x+u,y+v,Math.max(z-side*3,z+side*depth),m);
                }
                p.box(x-2,y-2,Math.min(z,side*36),x+2,y+2,Math.max(z,side*36),DARK);
            }
            for(int j=0;j<2;j++){
                int u=x+(j==0?-15:15);
                p.box(u-2,21,z-1,u+2,57,z+1,FLOOR);
                for(int y=22;y<=56;y+=4){
                    p.set(u-1,y,z+2*side,DARK);
                    if(Integer.bitCount(y/4)%2==0)p.set(u+1,y,z+2*side,DARK);
                    else p.set(u+1,y,z+2*side,TRIM);
                }
            }
            // The raised paper arch clears the front door and all chest decks.
            Point last=null;
            for(int k=0;k<=29;k++){
                int h=42+n(16*Math.cos(k*Math.PI/58));
                Point q=new Point(k*sign,h,side*39);
                if(last!=null)p.beam(last,q,1.65,FLOOR);
                p.box(k*sign,h-2,side*41,k*sign,h+2,side*41,FLOOR);
                if(k%4==1)p.set(k*sign,h,side*41,DARK);
                last=q;
            }
        }
    }

    // Read the final shell, including its light bands, before projecting
    // offshoots. A hollow room, a stair or a lamp is never a writable voxel.
    static void descent(SanctuaryLayout p){
        var brush=new dev.guogaology.world.VoxelBrush(-64,64,0,247,-64,64,(x,y,z,m)->{
            if(p.at(x,y,z)==KEEP||p.at(x,y,z)==LEAF)p.set(x,y,z,(byte)m);
        });
        for(int tier=0;tier<7;tier++){
            int y=15+30*tier;
            for(int arm=0;arm<6;arm++){
                double a=(arm+.5)*Math.PI/3+tier*.44;
                int base=n(guogaoCrownRadius(y));
                int r=Math.min(60,base+17);
                Point root=polar(base-3,y,a),bend=polar(r-7,y+7,a);
                brush.tube(root.x(),y,root.z(),bend.x(),y+7,bend.z(),2.35,LOG);
                for(int sign:new int[]{-1,1}){
                    double v=a+sign*.14;
                    Point joint=polar(r-2,y+10,v);
                    brush.tube(bend.x(),y+7,bend.z(),joint.x(),y+10,joint.z(),1.8,LOG);
                    for(int fork:new int[]{-1,1}){
                        double t=v+fork*.083;
                        int h=y+21+fork*3;
                        Point tip=polar(r,h,t);
                        brush.tube(joint.x(),y+10,joint.z(),tip.x(),h,tip.z(),1.4,LOG);
                        for(int j=0;j<3;j++)
                            brush.cone(tip.x(),h-8+j*3,tip.z(),0,1,0,5,4-j,LEAF);
                        brush.ellipsoid(tip.x(),h+3,tip.z(),1.7,2.4,1.7,GOLD);
                    }
                    if(arm%2==0){
                        int end=y-tier%3;
                        brush.line(joint.x(),y+10,joint.z(),joint.x(),end,joint.z(),0,RELIEF_RECESS);
                        brush.ellipsoid(joint.x(),end,joint.z(),2.3,3,2.3,VIOLET);
                        brush.ellipsoid(joint.x(),end-3,joint.z(),1.3,1.8,1.3,PIXEL+11);
                    }
                }
            }
        }
    }
}
