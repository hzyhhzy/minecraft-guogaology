package dev.guogaology.survival;

import static dev.guogaology.survival.SanctuaryLayout.*;

/** Ten suspended writing tablets on a turning spine of up-arrows. */
final class PowerPagoda {
    private PowerPagoda(){}
    private static final String[][] HEX_WINDOWS={
        {"01110","10001","10001","10001","10001","10001","01110"},
        {"00100","01100","00100","00100","00100","00100","01110"},
        {"01110","10001","00001","00010","00100","01000","11111"},
        {"11110","00001","00001","01110","00001","00001","11110"},
        {"00010","00110","01010","10010","11111","00010","00010"},
        {"11111","10000","10000","11110","00001","00001","11110"},
        {"01110","10000","10000","11110","10001","10001","01110"},
        {"11111","00001","00010","00100","01000","01000","01000"},
        {"01110","10001","10001","01110","10001","10001","01110"},
        {"01110","10001","10001","01111","00001","00001","01110"},
        {"00000","00000","01110","00001","01111","10001","01111"},
        {"10000","10000","10110","11001","10001","10001","11110"},
        {"00000","00000","01111","10000","10000","10000","01111"},
        {"00001","00001","01101","10011","10001","10001","01111"},
        {"00000","00000","01110","10001","11111","10000","01111"},
        {"00110","01001","01000","11100","01000","01000","01000"}
    };
    static int floor(int level){return 2+23*level;}
    static int radius(int level){return 32-(level+1)/2;}
    static void build(SanctuaryLayout p){
        // The ten tablets rotate through a quarter turn. Counterweights and
        // central columns carry the loads, with no enclosing cylindrical wall.
        for(int level=0;level<10;level++){
            int y=floor(level),r=radius(level);
            double turn=level*Math.PI/18,cs=Math.cos(turn),sn=Math.sin(turn);
            for(int x=-38;x<=38;x++)for(int z=-38;z<=38;z++){
                double u=x*cs+z*sn,v=z*cs-x*sn;
                double edge=Math.max(Math.abs(u),Math.abs(v)),sum=Math.abs(u)+Math.abs(v);
                if(edge>r+1||sum>r*1.55)continue;
                int depth=(int)Math.min(r+1-edge,r*1.55-sum);
                int drop=Math.min(3,depth/3+2);
                p.box(x,y-drop,z,x,y-2,z,MAIN);
                p.box(x,y-1,z,x,y,z,depth<2?TRIM:FLOOR);
                if(depth==1||depth==5)p.set(x,y-drop,z,GOLD);
                if(depth==0)p.set(x,y-2,z,DARK);
            }
            for(int side=0;side<4;side++){
                double a=turn+side*Math.PI/2;
                int dx=(int)Math.round(Math.cos(a)*(r+1)),dz=(int)Math.round(Math.sin(a)*(r+1));
                // Project legible hex signs onto a thin tablet cantilevered over the stair.
                for(int u=-16;u<16;u++){
                    int x=dx-(int)Math.round(u*Math.sin(a)),z=dz+(int)Math.round(u*Math.cos(a));
                    int index=3-(u+16)/8,col=(u+16)%8-1;
                    String[] glyph=HEX_WINDOWS[Math.floorMod(side*4+index-level*2,16)];
                    p.box(x,y+3,z,x,y+13,z,MAIN);
                    for(int row=0;row<7;row++)if(col>=0&&col<5&&glyph[row].charAt(4-col)=='1')
                        p.set(x,y+11-row,z,LIGHT);
                    p.set(x,y+3,z,TRIM);p.set(x,y+13,z,GOLD);
                    if(u==-16||u==15)p.box(x,y+1,z,x,y+16,z,LOG);
                }
                // Rotating arrow brackets point to the next expression.
                double angle=a+Math.PI*.25;
                int tip=level==9?244:y+20;
                Point stem=corner(angle,r+6,y-2),head=corner(angle,r+6,tip);
                p.beam(stem,head,1.8,MAIN);
                p.beam(corner(angle,r+8,y),corner(angle,r+8,tip),.95,GOLD);
                for(int d:new int[]{-1,1}){
                    p.beam(head,corner(angle+d*.25,r+6,tip-9),1.45,TRIM);
                    p.beam(stem,corner(angle+d*.23,r+3,y+2),1.65,MAIN);
                }
            }
            if(level<8){
                // Four corbelled arrow piers leave bays open for the exhibits.
                for(int i=0;i<4;i++){
                    double a=turn+i*Math.PI/2;
                    p.beam(corner(a,16,y+1),corner(a,16,y+20),1.3,DARK);
                    for(int d:new int[]{-1,1})p.beam(corner(a,16,y+13),corner(a+d*.37,16,y+7),1.25,GOLD);
                    int x=(int)Math.round(Math.cos(a)*16),z=(int)Math.round(Math.sin(a)*16);
                    p.box(x-1,y+18,z-1,x+1,y+20,z+1,TRIM);
                }
            }
        }
        // Open solar pyramid high above the last arena.
        for(int i=0;i<4;i++){
            double a=i*Math.PI/2;
            p.beam(corner(a,26,222),corner(a,0,248),1.5,TRIM);
            p.beam(corner(a,27,223),corner(a,0,249),.88,GOLD);
        }
        p.ring(0,0,227,228,22,25,DARK);
        p.sphere(0,236,0,6,GOLD);
        for(int side:new int[]{-1,1})for(int n=0;n<16;n++)p.set(side*6,4+n,28,(byte)(FIXED_NUMBER+n));
        // One complete turn between storeys. The stairs follow the interior circumference.
        p.path(new Point(0,2,28),new Point(25,2,0));
        for(int level=0;level<9;level++){
            double start=radius(level)-7,end=radius(level+1)-7;
            for(int step=1;step<=16;step++){
                double t=step/16.0,a=t*Math.PI*2,r=start+(end-start)*t;
                p.path(new Point((int)Math.round(Math.cos(a)*r),floor(level)+(int)Math.round(23*t),(int)Math.round(Math.sin(a)*r)));
            }
        }
        p.path(new Point(14,floor(9),0));
    }
    private static Point corner(double a,int r,int y){
        return new Point((int)Math.round(Math.cos(a)*r),y,(int)Math.round(Math.sin(a)*r));
    }
}
