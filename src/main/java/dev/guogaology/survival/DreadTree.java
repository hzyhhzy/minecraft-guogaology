package dev.guogaology.survival;

import dev.guogaology.world.VoxelBrush;
import static dev.guogaology.survival.SanctuaryLayout.*;
import static java.lang.Math.*;

/**
 * The tree is a recursive expression. Each fork carries a smaller inverted tree,
 * and the same anxious face occurs in the trunk, the hanging lamps and the seed.
 * Draw around the actual stair and digit envelopes, never through them.
 */
final class DreadTree {
    private DreadTree(){}
    private static int n(double d){return (int)round(d);}
    private static Point r(double radius,int y,double a){return new Point(n(cos(a)*radius),y,n(sin(a)*radius));}

    static void grow(SanctuaryLayout p){
        var brush=new VoxelBrush(-64,64,0,299,-64,64,(x,y,z,m)->{
            if(p.at(x,y,z)==KEEP)p.set(x,y,z,(byte)m);
        });
        // Eight claw roots. Leave a nave open to all four approaches.
        for(int i=0;i<8;i++){
            double a=(i+.5)*PI/4;
            Point foot=r(61,1,a),knee=r(50,37,a+.065),shoulder=r(35,65,a-.08);
            limb(brush,foot,knee,6,LOG);
            limb(brush,knee,shoulder,5,DARK);
            limb(brush,shoulder,r(19,80,a),5,LOG);
            for(int d:new int[]{-1,1}){
                Point claw=r(63,0,a+d*.20);
                limb(brush,claw,r(53,24,a),3,RELIEF_RECESS);
                limb(brush,r(60,2,a+d*.085),r(45,42,a+d*.07),2,LEAF);
                limb(brush,r(57,26,a),r(63,47,a+d*.12),1,LOG);
            }
        }
        // Fan the feet out over the water in the four corners. Three jointed
        // fingers break the surface on each hand, turned back towards the tree.
        for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
            Point palm=new Point(sx*49,4,sz*49);
            for(int mirror:new int[]{-1,1}){
                Point elbow=new Point(sx*(42+mirror*13),9,sz*(42-mirror*13));
                limb(brush,new Point(sx*(36+mirror*15),21,sz*(36-mirror*15)),elbow,4,LOG);
                limb(brush,elbow,palm,3,RELIEF_RECESS);
            }
            for(int finger=-1;finger<=1;finger++){
                int x=sx*(55+finger*6),z=sz*(55-finger*6),h=19-5*abs(finger);
                Point knuckle=new Point(x,6,z);
                limb(brush,palm,knuckle,3,LOG);
                limb(brush,knuckle,new Point(x+sx*2,h,z+sz*2),2,LOG);
                limb(brush,new Point(x+sx*2,h,z+sz*2),new Point(x-sx*3,h+5,z-sz*3),1,RELIEF_EDGE);
                brush.set(x-sx*3,h+5,z-sz*3,LIGHT);
            }
        }
        // The spire is a loosely wound bundle of black boughs. Alternate the chirality.
        for(int k=0;k<6;k++){
            int y=19+k*37,arms=10-k;
            for(int j=0;j<arms;j++){
                double a=2*PI*j/arms+k*.84,dir=(k%2==0?1:-1);
                double radius=58-k*6.9;
                int h=y+30+(j*7+k*5)%13;
                Point fork=r(radius*.70,y+16,a+.17*dir),tip=r(radius,h,a);
                limb(brush,r(10,y-10,a),fork,5,LOG);
                limb(brush,fork,tip,3,LOG);
                limb(brush,fork,r(radius*.67,h+4,a-.24*dir),2,DARK);
                limb(brush,r(radius*.67,h+4,a-.24*dir),r(radius*.52,h+15,a-.31*dir),1,LOG);
                for(int d:new int[]{-1,1}){
                    Point thorn=r(radius-2,h+17+(j%3)*3,a+d*.10);
                    limb(brush,tip,thorn,1,LOG);
                    brush.cone(thorn.x(),thorn.y()-5,thorn.z(),0,1,0,13,3,LEAF);
                }
                for(int t=0;t<5;t++){
                    double f=t/5.0;
                    Point q=r(radius*(.72+.28*f),n(y+15+(h-y-16)*f),a+.17*(1-f)*dir);
                    int depth=9+(k*5+j*11+t*7)%20;
                    brush.cone(q.x(),q.y(),q.z(),0,-1,0,depth,5-t*.55,LEAF);
                    if(t%2==0){
                        brush.box(q.x(),q.y()-depth-6,q.z(),q.x(),q.y()-depth,q.z(),CHAIN);
                        brush.set(q.x(),q.y()-depth-7,q.z(),LIGHT);
                    }
                }
            }
        }
        // Finish the skin only after all the lamp and cable collision checks.
        for(var center:p.emojiLampCenters())funeralLamp(p,center);
        var paths=p.interiorClearance();
        for(int side=0;side<4;side++){
            // Masks lean overhead at the threshold. The foundation is the open mouth.
            face(p,paths,side,46,51,17);
            for(int d:new int[]{-1,1}){
                double a=side*PI/2+PI/2+d*.56;
                limb(brush,r(23,245,a),r(32,271,a),3,DARK);
                limb(brush,r(32,271,a),r(27,293,a-.19*d),2,LOG);
                limb(brush,r(27,293,a-.19*d),r(18,299,a-.23*d),1,LEAF);
                limb(brush,r(30,271,a),r(40,287,a+.08*d),1,LOG);
            }
        }
        // Cold brow, glowing sweat, grim mouth. Keep the inside for the final chamber.
        for(int x=-25;x<=25;x++)for(int z=-25;z<=25;z++)for(int y=250;y<300;y++){
            double dx=x-.5,dz=z-.5,dy=y-274.5;
            if(dx*dx+dy*dy+dz*dz>625)continue;
            int u=n(abs(dx)>abs(dz)?copySign(1,dx)*-dz:copySign(1,dz)*dx);
            int part=EmojiRelief.at(u/18.,dy/19.);
            byte m=switch(part){
                case EmojiRelief.EYE,EmojiRelief.MOUTH->INK;
                case EmojiRelief.BROW->RELIEF_RECESS;
                case EmojiRelief.TEAR->LIGHT;
                case EmojiRelief.RIM,EmojiRelief.OUTSIDE->DARK;
                default->dy>6?RELIEF_EDGE:dy>3?RELIEF_TEAR:RELIEF_BODY;
            };
            if(part==EmojiRelief.EYE&&abs(u)==5&&abs(dy)<1.5)m=GOLD;
            p.set(x,y,z,m);
        }
    }
    private static void limb(VoxelBrush b,Point a,Point c,int thickness,byte m){
        b.tube(a.x(),a.y(),a.z(),c.x(),c.y(),c.z(),thickness+.15,m);
    }
    private static void funeralLamp(SanctuaryLayout p,Point center){
        for(int i=-6;i<=6;i++)for(int j=-6;j<=6;j++)for(int k=-6;k<=6;k++){
            if(i*i+j*j+k*k>42)continue;
            int x=center.x()+i,y=center.y()+j,z=center.z()+k;
            int tone=p.at(x,y,z)-PIXEL;
            if(tone<0||tone>10)continue;
            byte material=switch(tone){
                case 0->LIGHT;
                case 1,2,3->RELIEF_BODY;
                case 4,6->RELIEF_RECESS;
                case 5->INK;
                case 8->j<=0?LIGHT:RELIEF_TEAR;
                default->RELIEF_EDGE;
            };
            p.set(x,y,z,material);
        }
    }

    private static void face(SanctuaryLayout p,java.util.BitSet paths,int side,int cy,int z0,int r){
        for(int v=-r;v<=r;v++)for(int u=-r;u<=r;u++){
            int part=EmojiRelief.at(u/(double)r,v/(double)r);
            if(part==EmojiRelief.OUTSIDE)continue;
            boolean hole=part==EmojiRelief.EYE||part==EmojiRelief.MOUTH;
            int depth=z0+n(sqrt(max(0,r*r-u*u-v*v))*.48);
            byte m=switch(part){
                case EmojiRelief.RIM,EmojiRelief.BROW->DARK;
                case EmojiRelief.TEAR->LIGHT;
                case EmojiRelief.EYE,EmojiRelief.MOUTH->INK;
                default->v>=4?RELIEF_EDGE:RELIEF_BODY;
            };
            for(int j=-4;j<=(hole?-2:0);j++){
                int d=depth+j,x=switch(side){case 0->u;case 1->d;case 2->-u;default->-d;};
                int z=switch(side){case 0->d;case 1->-u;case 2->-d;default->u;};
                byte old=p.at(x,cy+v,z);
                if(old==KEEP||old==LEAF||old==LOG||old==DARK||
                        old==AIR&&!paths.get(((cy+v)*p.depth+z+p.depth/2)*p.width+x+p.width/2))
                    p.set(x,cy+v,z,part==EmojiRelief.EYE&&v==0&&abs(u)==5?GOLD:m);
            }
        }
    }
}
