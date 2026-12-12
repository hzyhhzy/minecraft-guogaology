package dev.guogaology.world;

import static dev.guogaology.world.NaturalForms.*;
import static java.lang.Math.*;

/** Whole plants in local coordinates. Even very small details use the site seed, never the output chunk. */
final class FieldBotany {
    private FieldBotany() {}
    private static final double TAU = PI*2;

    // The board itself is the actual BMS expression. Its enclosing brackets
    // also carry the load, with a cantilever on the uphill side.
    static void brackets(VoxelBrush b,int x,int y,int z,int w,int h,int turn,int root) {
        int dx=(turn&1)==0?1:0, dz=1-dx;
        int left=-w/2-1, right=left+w+1;
        int px=x+(left+1)*dx, pz=z+(left+1)*dz;
        b.box(px-1,root-1,pz-1,px+1,root,pz+1,SCG_EDGE);
        for(int end : new int[]{left,right}) {
            int a=x+end*dx, c=z+end*dz;
            b.box(a,y-1,c,a,y+h,c,Y_WOOD);
            b.set(a,y-1,c,SCG_EDGE);
            b.set(a,y+h,c,SCG_EDGE);
            b.set(a,y+h+1,c,Y_WOOD);
            int sign=end==left?1:-1;
            b.set(a+dx*sign,y+h+1,c+dz*sign,Y_WOOD);
        }
        b.line(x+left*dx,y-1,z+left*dz,x+right*dx,y-1,z+right*dz,0,Y_WOOD);
        int step=min(w-1,y-root-1);
        b.line(px,root,pz,px+dx*step,y-1,pz+dz*step,0,SCG_EDGE);
        // A small folded slate counterweight, never another row of loot.
        b.line(px,root,pz,px-2*dx,y-2,pz-2*dz,0,Y_WOOD);
    }

    /** Split trunk, then repeating, stepped fans parallel to the ridge. */
    static void yTree(VoxelBrush b,int x,int y,int z,long salt,int h) {
        double a=TAU*WorldNoise.unit(WorldNoise.mix(salt+24*733));
        double c=cos(a),s=sin(a);
        int fork=h*2/5;
        double lean=(WorldNoise.unit(WorldNoise.mix(salt+43))-.5)*h*.13;
        double X=x-lean*s,Z=z+lean*c;
        b.tube(x,y-1,z,X,y+fork,Z,max(.82,h*.044),Y_WOOD);
        for(int side : new int[]{-1,1}) {
            b.line(x+side*c*h*.11,y-1,z+side*s*h*.11,x,y+h*.2,z,0,Y_WOOD);
            double tip=side*h*(.29+WorldNoise.unit(WorldNoise.mix(salt+side*51))*.09);
            int high=y+h-(side<0?h/8:0);
            double tx=X+tip*c,tz=Z+tip*s;
            b.tube(X,y+fork,Z,tx,high-2,tz,max(.81,h*.034),Y_WOOD);
            int repeats=h<15?1:h<27?2:3;
            for(int j=0;j<repeats;j++) {
                double t=1-j*.24, start=max(0,t-.28);
                double drift=j==0?0:(j==1?1:-1)*h*.15;
                double xx=X+t*tip*c-s*drift,zz=Z+t*tip*s+c*drift;
                double yy=y+fork+(high-2-y-fork)*t;
                b.line(X+tip*c*start,y+fork+(high-2-y-fork)*start,Z+tip*s*start,xx,yy,zz,0,Y_WOOD);
                int r=1+h/10-(j>1?1:0);
                for(int u=-r;u<=r;u++) {
                    int v=abs(u), rise=r-v;
                    double ux=xx+c*u,uz=zz+s*u;
                    double w=(1+rise*.68);
                    b.line(ux+s*w,yy+rise*.74,uz-c*w,ux-s*w,yy+rise*.74,uz+c*w,0,Y_LEAF);
                    b.line(ux+s*w*.68,yy-1,uz-c*w*.68,ux-s*w*.68,yy-1,uz+c*w*.68,0,Y_LEAF);
                    b.line(ux,yy-1,uz,ux,yy+rise*.74,uz,0,Y_LEAF);
                    if(v==r && r>1)b.line(ux,yy-1,uz,ux,yy-1-r*.7,uz,0,Y_LEAF);
                }
                b.line(xx,yy-2,zz,xx,yy,zz,0,Y_WOOD);
            }
        }
    }

    /** Twin scrolls of a lowercase omega, in front of a shorter secondary fan. */
    static void omega(VoxelBrush b,int x,int y,int z,int h,long salt) {
        double a=WorldNoise.unit(WorldNoise.mix(salt+133*733))*TAU;
        for(int plane=1;plane>=0;plane--) {
            double c=cos(a+plane*PI/2),s=sin(a+plane*PI/2);
            double scale=plane==0?1:.74;
            for(int d : new int[]{-1,1}) {
                double r=(h*.18+.42)*scale, cy=y+h*(plane==0?.79:.62);
                double px=x,py=cy,pz=z;
                for(int i=1;i<=12;i++) {
                    double t=PI*1.13*i/12;
                    double u=d*r*(1-cos(t));
                    double xx=x+u*c,zz=z+u*s,yy=cy-r*.86*sin(t);
                    b.line(px,py,pz,xx,yy,zz,0,BIRCH_WOOD);
                    if(i==4||i==8||i==12) {
                        double size=i==12?1.83:1.3;
                        b.ellipsoid(xx,yy+.32,zz,size,1.25,size,Y_LEAF);
                        if(i==12) {
                            b.ellipsoid(xx,yy+1.2,zz,1.47,.86,1.47,Y_LEAF);
                            b.set((int)round(xx),(int)round(yy),(int)round(zz),OMEGA_GLYPH);
                        }
                    }
                    px=xx;py=yy;pz=zz;
                }
            }
        }
        b.line(x,y-1,z,x,y+h*.81,z,0,BIRCH_WOOD);
        b.ellipsoid(x,y+h*.85,z,1.72,1.36,1.72,Y_LEAF);
    }

    /** Radial gills, fluted rim and a cap that curls back on itself in two varieties. */
    static void mushroom(VoxelBrush b,int x,int y,int z,int h,long salt) {
        double a=TAU*WorldNoise.unit(WorldNoise.mix(salt+57));
        int flutes=6+floorMod(salt,4);
        double size=4+WorldNoise.unit(WorldNoise.mix(salt+79))*1.65;
        boolean reflex=(salt&4)==0;
        double cx=x+cos(a),cz=z+sin(a);
        b.tube(x,y-1,z,cx,y+h-1,cz,.99,MUSHROOM_STEM);
        for(int i=-7;i<=7;i++)for(int j=-7;j<=7;j++){
            double dx=x+i-cx,dz=z+j-cz,theta=atan2(dz,dx)-a;
            double scallop=cos(flutes*theta), r=hypot(dx,dz)/(size+.48*scallop);
            if(r>1.06)continue;
            double curve=reflex?1-pow(sin(min(1,r)*PI*.65),2):sqrt(max(0,1-r*r));
            int top=y+h-3+(int)round(curve*3+.32*scallop);
            int bottom=top-(scallop>.4?2:1);
            int color=(scallop>.7 && r>.39 && r<.93)||r<.27?Y_LEAF:GREAT_OMEGA_GLYPH;
            b.box(x+i,bottom,z+j,x+i,top-1,z+j,r>.91?GREAT_OMEGA_GLYPH:MUSHROOM_STEM);
            b.set(x+i,top,z+j,color);
            if(r>.91&&scallop>.6)b.set(x+i,bottom-1,z+j,GREAT_OMEGA_GLYPH);
        }
        for(int i=0;i<3;i++){
            double t=a+TAU*i/3;
            b.line(x,y+h*.32,z,cx+cos(t)*2,y+h*.53,cz+sin(t)*2,0,MUSHROOM_STEM);
        }
    }

    /** Kelp fronds open like pages: one midrib, alternating ridges and curled tips. */
    static void fronds(VoxelBrush b,int x,int y,int z,int h,long salt) {
        double a=TAU*WorldNoise.unit(WorldNoise.mix(salt+751));
        int leaves=3+floorMod(salt,3);
        for(int blade=0;blade<leaves;blade++){
            double t=a+blade*2.399963, c=cos(t),s=sin(t);
            double span=blade==0?2:3.4+WorldNoise.unit(WorldNoise.mix(salt+blade))*2.0;
            double high=blade==0?h:h*(.80-.06*blade);
            double px=x,py=y,pz=z;
            for(int i=0;i<=high*2;i++) {
                double u=i/(high*2);
                double distance=span*(1-cos(u*PI*.85))*.58;
                double roll=sin(u*PI*1.4)*u*1.4;
                double xx=x+c*distance-s*roll,zz=z+s*distance+c*roll,yy=y+u*high;
                double width=(1.2+h*.08)*pow(sin(PI*u),.65);
                // Curved profile: the rim drops behind the central vein.
                for(int side : new int[]{-1,1}){
                    double reach=side*width;
                    b.line(xx,yy,zz,xx-s*reach-.42*c*width,yy-.5,zz+c*reach-.42*s*width,0,LAVER);
                }
                b.line(px,py,pz,xx,yy,zz,0,LAVER_VEIN);
                px=xx;py=yy;pz=zz;
            }
        }
    }

    /** Suspended or rooted resonator: strings span two continuous curved rails.
     * Unequal note lengths repeat at 1/2, 1/4, ... of the span. */
    static void strings(VoxelBrush b,int x,int y,int z,int h,boolean hanging,long salt) {
        int up=hanging?-1:1;
        double angle=TAU*WorldNoise.unit(WorldNoise.mix(salt+123)),c=cos(angle),s=sin(angle);
        int r=max(4,(int)(h*.32));
        int slant=(salt&8)==0?-1:1;
        double twist=(.07+.06*WorldNoise.unit(WorldNoise.mix(salt+81)))*h;
        for(int k=-r;k<=r;k++){
            double t=k/(double)r;
            double low=h*(.09+.34*t*t);
            double high=h*(.79+slant*.17*t-.085*cos(PI*t));
            double xx=x+k*c,zz=z+k*s;
            double d=twist*sin(PI*t);
            double bottom=y+up*low,top=y+up*high;
            if((k+r)%2==0||abs(k)==r){
                b.line(xx-s*d,bottom,zz+c*d,xx+s*d,top,zz-c*d,0,YARN_WHITE);
                if(abs(k)!=r){
                    double beat=1.0/(2+Integer.numberOfTrailingZeros(k+r));
                    b.set((int)round(xx+s*d*(2*beat-1)),(int)round(bottom+(top-bottom)*beat),
                            (int)round(zz-c*d*(2*beat-1)),LAVER_VEIN);
                }
            }
            if(abs(k)==r) b.tube(xx,bottom,zz,xx,top,zz,1.12,LAVER_VEIN);
            if(k==-r)continue;
            double next=(k+1)/(double)r,ds=twist*sin(PI*next);
            b.tube(xx-s*d,bottom,zz+c*d,xx+c-s*ds,y+up*h*(.09+.34*next*next),zz+s+c*ds,1.04,YARN_CYAN);
            b.tube(xx+s*d,top,zz-c*d,xx+c+s*ds,y+up*h*(.79+slant*.17*next-.085*cos(PI*next)),zz+s-c*ds,1.04,YARN_CYAN);
        }
        b.tube(x,y,z,x,y+up*h*.12,z,1.24,LAVER_VEIN);
        // Two long selvages turn around the sound box, then separate above it.
        for(int side:new int[]{-1,1}){
            double px=x,py=y,pz=z;
            for(int j=1;j<=32;j++){
                double t=j/32.,u=r*side*(1.36*sin(t*PI*.75)),v=side*r*.32*sin(t*TAU);
                double xx=x+u*c-v*s,zz=z+u*s+v*c,yy=y+up*h*t*(.92+side*.08);
                b.line(px,py,pz,xx,yy,zz,0,YARN_CYAN);
                px=xx;py=yy;pz=zz;
            }
        }
    }

    // The two expressions share the same blue forehead and single tear.
    private static final String[] MASK={
        "..fffff..", ".fffffff.", "ffbfffbff", "fbbaaabbf",
        "baaabaaab", "taeaaaeaa", "tae___eaa", ".aa___aa.", "..aaaaa.."
    };
    private static void mask(VoxelBrush b,int x,int y,int z,int h,long salt){
        boolean alongX=(salt&4)==0;
        int dx=alongX?1:0,dz=1-dx, top=y+h-1;
        boolean closed=(salt&8)!=0;
        // Both sides remain readable. A pair of drooping hoods and cheekbones
        // gives the tree volume in profile without duplicating its four lights.
        for(int d : new int[]{-1,1}){
            b.line(x,y-1,z,x+dx*3*d,y+2,z+dz*3*d,0,FIR_WOOD);
            b.line(x+dx*3*d,y+2,z+dz*3*d,x+dx*5*d,top-1,z+dz*5*d,0,FIR_WOOD);
            b.line(x+dx*5*d,top-1,z+dz*5*d,x+dx*3*d,top+1,z+dz*3*d,0,FIR_WOOD);
            b.line(x+dx*3*d,top+1,z+dz*3*d,x,top,z,0,FIR_WOOD);
            b.line(x+dz*3*d,y-1,z+dx*3*d,x,y+3,z,0,FIR_WOOD);
            for(int j=0;j<3;j++){
                int a=4+j;
                int xx=x+d*a*dx,zz=z+d*a*dz;
                b.line(x+5*d*dx,top-1,z+5*d*dz,xx,top-j,zz,0,FIR_LEAF);
                b.line(xx,top-j,zz,xx,top-j-1-floorMod(salt>>>(j+6),4),zz,0,FIR_LEAF);
            }
        }
        for(int depth:new int[]{-1,1}){
            int u=x+dz*depth,v=z+dx*depth;
            b.ellipsoid(u,top,v,dx==1?3.8:1.6,1.5,dz==1?3.8:1.6,FIR_LEAF);
            for(int sign:new int[]{-1,1}){
                int a=u+4*dx*sign,c=v+4*dz*sign;
                b.line(a,top-2,c,u+2*dx*sign,top,v+2*dz*sign,0,FIR_LEAF);
                b.line(a,top-2,c,a,top-4,c,0,FIR_LEAF);
                b.line(a,top-5,c,u+3*dx*sign,top-7,v+3*dz*sign,0,FIR_WOOD);
            }
        }
        b.box(x,y-1,z,x,top-7,z,FIR_WOOD);
        for(int row=0;row<MASK.length;row++)for(int i=-4;i<=4;i++){
            char cell=MASK[row].charAt(i+4);
            if(cell=='.')continue;
            int xx=x+i*dx,zz=z+i*dz;
            int mat=switch(cell){
                case 'f' -> FIR_LEAF;
                case 'e' -> EMOJI+floorMod(salt+row,6)+(closed?6:0);
                case 'b','_' -> UnderworldScenery.BLACKSTONE;
                case 't' -> YARN_CYAN;
                default -> FIR_WOOD;
            };
            if(closed && cell=='_' && row==6)mat=FIR_WOOD;
            b.set(xx,top-row,zz,mat);
        }
    }

    /** Crooked gallows willows. A lamp always hangs below a branch in the dark. */
    static void weeping(VoxelBrush b,int x,int y,int z,int h,long salt,boolean lanterns) {
        double angle=TAU*WorldNoise.unit(WorldNoise.mix(salt+13));
        double cx=x+cos(angle)*h*.11,cz=z+sin(angle)*h*.11;
        if(lanterns && h>=10 && (salt&1)==0){
            mask(b,x,y,z,h,salt);
            return;
        }
        int fork=y+(int)round(h*.54);
        b.tube(x,y-1,z,cx,fork,cz,h>=11?1.12:.85,FIR_WOOD);
        for(int i=0;i<4;i++){
            double t=angle+PI*.5*i+.28*sin(i+angle),c=cos(t),s=sin(t);
            double reach=1.55+h*(.16+.06*sin(angle+i));
            int X=(int)round(cx+c*reach),Z=(int)round(cz+s*reach);
            int top=y+h-((i+floorMod(salt,3))%3);
            top=max(top,fork+1);
            b.line(x,y+h*.25,z,x+2*c,y-1,z+2*s,0,FIR_WOOD);
            double elbowX=cx+c*reach*.58,elbowZ=cz+s*reach*.58;
            b.line(cx,fork,cz,elbowX,top,elbowZ,0,FIR_WOOD);
            b.line(elbowX,top,elbowZ,X,top-1,Z,0,FIR_WOOD);
            b.ellipsoid(elbowX,top,elbowZ,1.9,1.32,1.9,FIR_LEAF);
            for(int side : new int[]{-1,1}){
                int a=(int)round(elbowX-s*side),v=(int)round(elbowZ+c*side);
                int drop=1+(int)(WorldNoise.unit(WorldNoise.mix(salt+i*9+side))*h*.43);
                b.box(a,top-drop,v,a,top,v,FIR_LEAF);
            }
            int end=max(y+1,top-2-floorMod(salt>>>(6*i),max(1,h/4)));
            b.box(X,end+1,Z,X,top-1,Z,FIR_WOOD);
            if(lanterns){
                int face=EMOJI+floorMod(salt+i*7L,6)+(floorMod(WorldNoise.mix(salt+i),8)==0?6:0);
                b.set(X,end,Z,face);
            }else{
                int fruit=FRUIT+floorMod(salt+i,4);
                b.ellipsoid(X,end,Z,1.28,1.42,1.28,fruit);
                b.set(X,end+1,Z,FIR_WOOD);
            }
        }
    }
}
