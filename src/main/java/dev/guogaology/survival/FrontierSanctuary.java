package dev.guogaology.survival;

import static dev.guogaology.survival.SanctuaryLayout.*;

/** An open proof book. Sections fan out from the spine beneath a real running tape. */
final class FrontierSanctuary {
    private FrontierSanctuary(){}
    static void finishTape(SanctuaryLayout p){
        // Pierce the gantry after rooms/exhibits, retaining the authored 89 cells.
        p.box(-44,72,-1,44,76,2,AIR);
        p.box(-44,71,-1,44,71,2,DARK);
        p.box(-44,72,0,44,72,0,TURING);
        p.set(-45,72,0,SECONDARY_RAW);p.set(45,72,0,SECONDARY_RAW);
    }
    static void build(SanctuaryLayout p){
        // Each horizontal page hosts one floor of proof exhibits. The tipped
        // pages continue under it towards the spine. Keep a free central crossing.
        for(int side:new int[]{-1,1})for(int k=0;k<5;k++){
            int y=2+18*k;
            for(int x=0;x<=62;x++){
                int h=x>=30?y:Math.max(0,y-((30-x)*(k+1))/4);
                int width=38-Math.max(0,x-54);
                if(k>0&&x<30&&k<4)continue;
                p.box(side*x,h-2,-width,side*x,h,width,FLOOR);
                for(int d:new int[]{-1,1}){
                    p.box(side*x,h-3,d*width,side*x,h,d*width,PROOF);
                    p.set(side*x,h,d*width,TRIM);
                    if(k>0&&x>27)for(int fold=1;fold<=3;fold++){
                        int v=h-(62-x)*fold/8;
                        int z=d*(width-fold);
                        p.box(side*x,v-1,z,side*x,v,z,FLOOR);
                        p.set(side*x,v-1,z,FORMULA);
                    }
                }
                if(x==62)p.box(side*x,h-3,-width,side*x,h,width,TRIM);
            }
        }
        for(int side:new int[]{-1,1}){
            for(int z:new int[]{-28,-12,12,28}){
                p.box(side*58-1,2,z-2,side*58+1,74,z+2,PROOF);
                for(int y=2;y<=74;y+=9)p.box(side*58-2,y,z-2,side*58+2,y,z+2,TRIM);
            }
            // Section bindings and the punched, folded endpaper. Its enlarged
            // tape dots are architecture, separate from the operating machine.
            for(int face:new int[]{-1,1}){
                int z=face*38;
                for(int x:new int[]{31,54}){
                    p.box(side*x-2,1,z-1,side*x+2,75,z+1,DARK);
                    p.box(side*x-1,2,z+2*face,side*x+1,74,z+2*face,PROOF);
                    for(int y=2;y<=74;y+=9)
                        p.box(side*x-2,y,z-2,side*x+2,y+1,z+2,TRIM);
                }
                for(int x=0;x<=49;x++){
                    int y=14+x*7/8;
                    p.box(side*x,y-4,Math.min(z,z+face*3),side*x,y+4,Math.max(z,z+face*3),PROOF);
                    p.box(side*x,y-3,z+face*4,side*x,y+3,z+face*4,FLOOR);
                    p.set(side*x,y-4,z+face*4,TRIM);
                    p.set(side*x,y+4,z+face*4,TRIM);
                    int tick=(x+3)/7;
                    if(Math.abs(x-tick*7)<=1){
                        int u=14+tick*7*7/8;
                        p.box(side*x,u-1,z+face*5,side*x,u+1,z+face*5,INK);
                        if((0b1001011&(1<<tick))==0&&x==tick*7)
                            p.set(side*x,u,z+face*5,FLOOR);
                    }
                }
            }
            // Fanned, curved leaves spring from the spine of the book, with
            // proof marks broken up into lines on the turned page.
            for(int sheet=0;sheet<4;sheet++)for(int t=0;t<=50;t++){
                double angle=t*.028;
                int x=side*(int)Math.round((18+sheet*13)*Math.sin(angle));
                int y=63+sheet*2+(int)Math.round((27-sheet*5)*Math.sin(angle*1.5));
                for(int z=-33;z<=33;z++){
                    byte m=Math.abs(z)==33?TRIM:Math.abs(z)%4==0&&t>13&&t<47&&Math.floorMod(t+z,14)!=0?PROOF:FLOOR;
                    if(Math.abs(z)>6)p.box(x-1,y-1,z,x+1,y,z,m);
                }
            }
            p.box(side*12-2,69,-5,side*12+2,92,5,PROOF);
            p.box(side*12-1,81,6,side*12+1,91,6,FORMULA);
        }
        // Mirror of the landing with the auxiliary cache.
        p.box(-46,57,-2,-42,60,2,AIR);
        p.box(-14,92,-5,14,94,5,TRIM);
        p.box(-44,70,-5,44,71,7,DARK);
        p.box(-44,71,5,44,71,8,TRIM);
        p.box(-9,2,-41,9,63,-38,PROOF);
        for(int k=0;k<7;k++)p.box(-10,3+9*k,-42,10,4+9*k,-37,TRIM);
    }
    static void connect(SanctuaryLayout p){
        p.walk(new Point(0,0,42),new Point(0,2,31),5);
        for(int sign:new int[]{-1,1}){
            p.walk(new Point(0,2,31),new Point(sign*36,2,30),5);
            Point previous=new Point(sign*36,2,30);
            for(int level=1;level<=4;level++){
                // Returning flights use the opposite side of the room; the landing has full headroom.
                int z=level%2==1?-30:30,y=2+level*18;
                Point next=new Point(sign*(level%2==1?36:52),y,z);
                p.walk(previous,next,3);
                previous=new Point(sign*(level%2==1?52:36),y,z);
                p.walk(next,previous,3);
            }
            p.walk(new Point(sign*36,38,30),new Point(sign*26,44,22),5);
            p.walk(new Point(sign*26,44,22),new Point(sign*26,45,10),3);
            p.walk(new Point(sign*26,45,10),new Point(sign*12,42,10),3);
            p.walk(new Point(sign*12,42,10),new Point(0,42,10),3);
            p.walk(new Point(sign*36,74,30),new Point(sign*20,72,8),3);
            p.walk(new Point(sign*20,72,8),new Point(0,72,8),3);
        }
        p.walk(new Point(0,42,10),new Point(0,42,0),5);
        p.walk(new Point(0,42,0),new Point(0,42,-20),3);
        p.walk(new Point(0,42,-20),new Point(0,45,-26),3);
    }
}
