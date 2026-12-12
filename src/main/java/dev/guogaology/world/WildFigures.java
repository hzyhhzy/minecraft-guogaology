package dev.guogaology.world;

import static dev.guogaology.world.NaturalForms.*;

/**
 * Field-scale echoes of the large structures. Only inert building materials:
 * a silhouette is not a new source of crystals, cores, tape or rare drops.
 * The same brush is used for placement probes and final chunk slices.
 */
public final class WildFigures {
    public static final int REACH=26;
    private final VoxelBrush brush;
    private final int x,y,z;
    private final double co,si;
    private final long salt;

    private WildFigures(VoxelBrush brush,int x,int y,int z,long salt){
        this.brush=brush;this.x=x;this.y=y;this.z=z;this.salt=salt;
        double yaw=WorldNoise.unit(WorldNoise.mix(salt+321))*Math.PI*2;
        co=Math.cos(yaw);si=Math.sin(yaw);
    }
    public static void draw(VoxelBrush brush,int kind,int x,int y,int z,long salt){
        if(y< -55||y>265)return;
        var f=new WildFigures(brush,x,y,z,salt);
        switch(kind){
            case 0 -> f.folds();
            case 1 -> f.exponents();
            case 2 -> f.corolla();
            case 3 -> f.emptyOrbit();
            case 4 -> f.harp();
            case 5 -> f.wave();
            case BiomeRegions.FRONTIER -> f.nesting();
        }
    }
    private void stroke(double a,double b,double c,double d,double e,double f,double r,int m){
        brush.tube(x+co*a-si*c,y+b,z+si*a+co*c,x+co*d-si*f,y+e,z+si*d+co*f,r,m);
    }
    private void bead(double a,double h,double c,double r,int m){
        brush.ellipsoid(x+co*a-si*c,y+h,z+si*a+co*c,r,r,r,m);
    }
    // Three readings of the same split ridge, aligned on a single trunk.
    private void folds(){
        int h=12+(int)Math.floorMod(salt,11L);
        stroke(0,-3,0,0,h,0,2.5,SCG_EDGE);
        for(int j=-1;j<=1;j++){
            int k=h-j*3;
            stroke(0,4,0,0,k,j*4,1.55,Y_WOOD);
            for(int sign=-1;sign<=1;sign+=2){
                int u=sign*(8+j*2);
                stroke(0,k,j*4,u,k+8,j*4,1.65,SCG_EDGE);
                stroke(u,k+8,j*4,sign*17,k+4,j*4,1.3,SCG_EDGE);
                stroke(sign*17,k+4,j*4,sign*21,k+12,j*4,1.15,Y_WOOD);
                stroke(u,k+8,j*4,u,k+12,j*4,1.3,j==0?AstraCity.WHITE:CRYSTAL);
                if(j==0)bead(sign*21,k+12,0,2.3,Y_LEAF);
            }
        }
    }
    // The right shoulder of each wind-carved mesa holds a smaller copy of itself.
    private void exponents(){
        int n=3+(int)(salt&1),sign=(salt&2)==0?1:-1;
        double u=0,base=-4,scale=1;
        for(int j=0;j<n;j++){
            double top=base+scale*19;
            for(int h=(int)base;h<=top;h++){
                double t=(h-base)/(top-base);
                double r=scale*(3+3*Math.pow(1-t,3)+3.4*Math.pow(t,6));
                int m=t>.88||t>.54&&t<.65?RED_SANDSTONE:SANDSTONE;
                stroke(u-2*scale,h,0,u+2*scale,h,0,r*.68,m);
            }
            for(int side:new int[]{-1,1}){
                stroke(u,top-10*scale,side*2.2*scale,u,top-2*scale,side*2.2*scale,1,RED_SANDSTONE);
                for(int s:new int[]{-1,1})stroke(u+s*3*scale,top-5*scale,side*2.2*scale,u,top-2*scale,side*2.2*scale,1,RED_SANDSTONE);
            }
            base=top+scale;u+=sign*5*scale;scale*=.715;
        }
    }
    // Each petal is supported by one bifurcation, with paired translucent tips.
    private void corolla(){
        int h=11+(int)Math.floorMod(salt,13),n=5+(int)((salt>>>5)&1);
        stroke(0,-2,0,0,h,0,2.25,BIRCH_WOOD);
        for(int i=0;i<n;i++){
            double a=i*2*Math.PI/n,b=Math.cos(a),c=Math.sin(a);
            stroke(0,5,0,6*b,1,6*c,1.45,BIRCH_WOOD);
            stroke(0,h-4,0,8*b,h+4,8*c,1.65,BIRCH_WOOD);
            for(int side:new int[]{-1,1}){
                double u=14*b-side*3*c,v=14*c+side*3*b;
                stroke(8*b,h+4,8*c,u,h+9,v,1.15,Y_LEAF);
                stroke(u,h+9,v,16*b,h+14,16*c,1.35,CRYSTAL);
            }
            bead(16*b,h+14,16*c,1.6,AstraCity.WHITE);
        }
        bead(0,h,0,2.7,Y_LEAF);
    }
    // The two broken orbits share a centre, but neither closes the missing arc.
    private void emptyOrbit(){
        double r=12+Math.floorMod(salt,7);
        for(int j=0;j<2;j++){
            double radius=r-j*5;
            for(int i=0;i<84;i++){
                if(Math.floorMod(i+17*j,84)<19)continue;
                double a=i*Math.PI/42,b=(i+1)*Math.PI/42;
                stroke(radius*Math.cos(a),r+radius*Math.sin(a),j*7*Math.cos(a),
                    radius*Math.cos(b),r+radius*Math.sin(b),j*7*Math.cos(b),j==0?1.5:1.05,
                    i%14==0?AstraCity.WHITE:j==0?CRYSTAL:ABSENCE_GLASS);
            }
        }
        for(int i=0;i<5;i++)bead(r*Math.cos(i*.27),r+r*Math.sin(i*.27),0,1.4-i*.18,CRYSTAL);
    }
    // The eight string lengths follow the existing Tianyi melody.
    private void harp(){
        int rise=(int)Math.floorMod(salt,9);
        for(int side:new int[]{-1,1}){
            stroke(0,-2,0,side*13,11,0,2,LAVER_VEIN);
            stroke(side*13,11,0,side*15,29+rise,0,1.45,LAVER);
            stroke(side*15,29+rise,0,side*11,33+rise,0,1.35,YARN_CYAN);
        }
        stroke(-15,28+rise,0,15,28+rise,0,1.3,LAVER_VEIN);
        for(int i=0;i<8;i++){
            double u=i*3-10.5;
            int h=26+rise-ThemeRelief.note(i)*2;
            stroke(u,Math.abs(u)*.83,0,u,28+rise,0,.84,YARN_WHITE);
            bead(u,h,0,1.55,YARN_CYAN);
        }
    }
    private void wave(){
        int h=19+(int)Math.floorMod(salt,14);
        stroke(0,-3,0,0,h,0,1.8,AstraCity.MINT);
        for(int j=0;j<3;j++){
            double r=7+j*6;
            for(int i=0;i<72;i++){
                double a=i*Math.PI/36,b=(i+1)*Math.PI/36;
                if(j==2&&i%24>19)continue;
                stroke(r*Math.cos(a),h+Math.cos(a*3+j)*2-j*4,r*Math.sin(a),
                    r*Math.cos(b),h+Math.cos(b*3+j)*2-j*4,r*Math.sin(b),1.14,
                    i%12==0?AstraCity.LIGHT:j==1?AstraCity.MINT:AstraCity.WHITE);
            }
        }
        for(int i=0;i<3;i++){
            double a=i*Math.PI*2/3;
            stroke(0,h-16,0,13*Math.cos(a),h-3,13*Math.sin(a),1.2,AstraCity.MINT);
        }
        bead(0,h+2,0,3.15,AstraCity.MINT_GLASS);bead(0,h+2,0,1.55,AstraCity.LIGHT);
    }
    private void nesting(){
        stroke(0,-2,0,0,7,0,2.8,SCG_EDGE);
        for(int k=0;k<4;k++){
            int r=19-k*5;
            double angle=k*Math.PI/5;
            for(int sign:new int[]{-1,1})for(int dy:new int[]{-1,1}){
                stroke(0,24+dy*r,0,sign*r*Math.cos(angle),24,sign*r*Math.sin(angle),
                        1.45,k%2==0?SANDSTONE:UnderworldScenery.SMOKED_GLASS);
            }
            bead(0,24+r,0,1.9,RED_SANDSTONE);
        }
    }
}
