package dev.guogaology.survival;

import dev.guogaology.world.ThemeRelief;
import static dev.guogaology.survival.SanctuaryLayout.*;

/** Walking-height details. Only exchange solid, flush surface material. */
final class SanctuaryInlay {
    private SanctuaryInlay(){}
    static void finish(SanctuaryLayout p){
        int r=p.theme==SurvivalTheme.GUOGAO?19:SanctuaryArenas.radius(p.theme);
        for(int z=-r;z<=r;z++)for(int x=-r;x<=r;x++){
            int xx=p.arena.x()+x,zz=p.arena.z()+z;
            for(int h=0;h<=4;h++){
                int y=p.arena.y()+h;
                byte old=p.at(xx,y,zz);
                if(p.at(xx,y+1,zz)>AIR)continue;
                if(p.theme==SurvivalTheme.GUOGAO){
                    if(old!=DARK||h!=0)continue;
                }else if(old!=FLOOR&&!(p.theme==SurvivalTheme.WEAVER&&old==PATTERN)
                        &&!(p.theme==SurvivalTheme.ABSENCE&&old==GLASS))continue;
                byte ink=pattern(p.theme,x,z);
                if(ink!=KEEP)p.set(xx,y,zz,ink);
            }
        }
    }

    static byte pattern(SurvivalTheme theme,int x,int z){
        int a=Math.abs(x),b=Math.abs(z);
        int r=(int)Math.round(Math.hypot(x,z));
        return switch(theme){
            case MATRIX -> {
                // A pair of brackets surrounds three rows of height samples.
                if(a==19&&b<=8||b==8&&a>=16&&a<=19)yield RELIEF_EDGE;
                if(a<=13&&b<=5&&z%4==0&&Math.floorMod(x+13,3)<2){
                    int c=(x+13)/3,rank=ThemeRelief.matrixValue(0,(z+4)/4,c);
                    yield rank==0?RELIEF_BODY:rank==1?RELIEF_TEAR:rank==2?TEAL:CYAN;
                }
                yield b==13&&a<19||a==24&&b<12?TRIM:KEEP;
            }
            case POWER -> {
                // One arrow, then two, then four at successively larger radii.
                if(r==5||r==12||r==17)yield DARK;
                if(r==16||r==4)yield GOLD;
                if(r<=3&&x==0||b==2-a&&z<0)yield TRIM;
                double step=r<12?Math.PI:Math.PI/2;
                double angle=Math.abs(Math.IEEEremainder(Math.atan2(x,-z),step));
                yield Math.abs(r+angle*r-(r<12?10:16))<.8&&angle<.49?TRIM:KEEP;
            }
            case HYDRA -> {
                double d=Math.abs(Math.IEEEremainder(Math.atan2(x,z),Math.PI/3));
                if(Math.abs(r-(6+3*Math.cos(6*d)))<.85)yield RELIEF_EDGE;
                if(r<6)yield TEAL;
                if(r>10&&Math.abs(r*Math.sin(d)-Math.abs(r-16)*.55)<.7)yield SET_GLASS;
                yield a==0||b==0?RELIEF_EDGE:KEEP;
            }
            case ABSENCE -> {
                if(a==b&&x*z>0&&a<=18)yield CYAN;
                if(r==6||r==24&&Math.abs(a-b)>1)yield RELIEF_EDGE;
                yield Math.min(a,b)==2&&r%6<4?SPAR:KEEP;
            }
            case WEAVER -> {
                if(a>18||b>16)yield KEEP;
                int col=Math.min(8,(x+18)/4),row=Math.min(8,1+(z+16)/4);
                if((x+18)%4==0||(z+16)%4==0)yield RELIEF_EDGE;
                if(!ThemeRelief.loomCell(row,col))yield MAIN;
                yield x%4==0&&Math.floorMod(z,4)==2?FIBER_WHITE:YARN;
            }
            case ASTRA -> {
                int u=Math.max(a,b),v=Math.min(a,b);
                if(u==8||u==11)yield TRIM;
                if(u<8)yield v==4&&u==4?CYAN:u<5?TEAL:RELIEF_EDGE;
                if(v%4==0&&u<=23-v/3)yield u==23-v/3?LIGHT:RELIEF_EDGE;
                yield KEEP;
            }
            case FRONTIER -> {
                if(b<=3&&a<=23){
                    if(b==3)yield TRIM;
                    if(b<=1&&Math.floorMod(x+23,4)<2)
                        yield Integer.bitCount((x+23)/4)%2==0?DARK:PROOF;
                }
                if(a==b&&a<=10||a+b==16)yield FORMULA;
                yield KEEP;
            }
            case GUOGAO -> {
                // Preserve the recessed face; trace its surrounding eight sectors.
                double arc=Math.abs(Math.IEEEremainder(Math.atan2(x,z),Math.PI/4));
                if(r==15&&arc>.10)yield GOLD;
                if(r>=12&&r<=17&&arc<.05)yield r==17?PIXEL+11:RELIEF_EDGE;
                yield KEEP;
            }
        };
    }
}
