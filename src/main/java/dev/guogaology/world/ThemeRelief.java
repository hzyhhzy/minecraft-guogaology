package dev.guogaology.world;

/**
 * Horizontal motifs at the scale of a landscape. Evaluated once per terrain
 * column (including scenery probes), never inside the vertical noise loop.
 * Ground heights, island thicknesses and the Laver vault have distinct roles.
 */
public final class ThemeRelief {
    private ThemeRelief() {}

    // Three actual 3×9 prefixes from the BMS catalogue. Read across a ridge to
    // see the ordinals ascend, across its width to read the subordinate rows.
    private static final String[][] PREFIX={
        {"011223344","011212120","010101010"},
        {"011223344","011223343","010101010"},
        {"011223344","011212121","010101010"}
    };
    // iBLP rows, including column zero. Each raised cell has an inset rim.
    private static final String[] LOOM={"110000000","111000000","111100000","111110000",
            "000111000","111000100","111000110","111000011"};

    private static final int[] NOTES={1,3,5,8,6,5,3,2};
    public static int note(int i){return NOTES[i%NOTES.length];}
    public static int matrixValue(int page,int row,int col){return PREFIX[page][row].charAt(col)-'0';}
    public static boolean loomCell(int row,int col){return LOOM[row-1].charAt(col)=='1';}

    /**
     * Intersect one vertical line with the large solids before hollowing caves.
     * The signed spans are measured in blocks. Negative radii are deliberate:
     * an island or bridge fades out instead of popping out at a cell boundary.
     */
    record Section(double top,double center,double span,double cutY,double cutRadius){
        double density(int kind,int y,WaterField.Basin basin){
            double slab=span-Math.abs(center-y);
            return switch(kind){
                case 2,3 -> Math.max(slab,cutRadius-Math.abs(cutY-y));
                case 4 -> Math.max(basin.floor(top-y,y),Math.max(slab,cutRadius-Math.abs(cutY-y)));
                default -> basin.floor(Math.min(top-y,Math.abs(cutY-y)-cutRadius),y);
            };
        }
    }
    static Section section(long seed,int kind,double x,double z,double broad,double medium,double detail){
        double motif=offset(seed,kind,x,z,broad,medium,detail);
        double u=x+13*medium+5*detail,v=z-23*broad+3*detail;
        return switch(kind){
            case 0 -> {
                // Rows of a matrix become fault blocks, linked by undercut
                // bridges. The same crest recurs on three nested scales.
                double along=u*.962+v*.273,across=v*.962-u*.273;
                double row=phase(across,104);
                double hinge=phase(along,147);
                double ridge=1-ramp((row-27)/66);
                double teeth=1-ramp((edge(along,49)-12)/12);
                double top=65+38*broad+28*medium+motif*1.12+ridge*(38+34*teeth)+detail*3;
                double cut=Math.min(15-Math.abs(hinge-82)*.55,top-81);
                yield new Section(top,0,0,77+19*broad,cut);
            }
            case 1 -> {
                // Dry basins and truncated, nested square stacks. The basal
                // courses are broad and the upper courses close abruptly.
                double a=u*.89+v*.455,b=v*.89-u*.455;
                double d=Math.max(edge(a,212),edge(b,212));
                double height=76+49*broad+9*medium+motif*.51;
                for(int k=0;k<4;k++)height+=(12+k*4)*ramp((79-k*17-d)/8);
                yield new Section(height+detail*2,0,0,83+motif*.33,12-edge(a,106)*.85);
            }
            case 2 -> {
                // Two floating gardens. Forked ribs carry broad, nearly flat
                // leaves. Tips hang lower where the petiole joins the island.
                double rib=1-ramp((Math.abs(medium+.21*detail)-.04)/.19);
                double thickness=6+motif*1.08+18*medium+16*rib;
                double floor=111+39*broad+motif*.5+5*detail;
                double canopy=WorldNoise.n2(seed+674,u,v,128);
                yield new Section(0,floor-thickness*.34,thickness,
                        226+33*medium-11*rib,3+canopy*29+motif*.57);
            }
            case 3 -> {
                // A slow shear through the emptiness. Two different cuts of
                // a thin crescent, with uninterrupted air between them.
                double a=WorldNoise.fbm(seed+683,u,v,187);
                double b=WorldNoise.n2(seed+719,u,v,230);
                double near=motif*.74+a*28-8;
                double far=b*24-motif*.08-16;
                yield new Section(0,96+40*broad+16*medium+detail*3,near,
                        198+23*medium+19*broad,far);
            }
            case 4 -> {
                // The ceiling opens at the interstices of two real crossed
                // bands. A separate, playable iBLP relief stays on the floor.
                double a=(u+v)*.70710678,b=(u-v)*.70710678;
                double warp=edge(a+Math.sin(b/38)*8,152);
                double weft=edge(b,178);
                yield new Section(50+57*broad+19*medium+motif*1.42,
                        215+30*medium+14*Math.sin(b/38),22-.65*warp,
                        256+26*broad+13*Math.cos(a/33),23-.62*weft);
            }
            case BiomeRegions.FRONTIER -> {
                // A rank can stop on either side of the same proof fault.
                double fault=edge(u+.38*v,152);
                double top=108+66*broad+20*medium+1.55*motif+detail*2;
                double step=Math.floor(top/14)*14;
                yield new Section(top*.20+step*.80,0,0,
                        90+14*Math.floor((broad+.2)*3),Math.min(top-92,12-fault*.6));
            }
            default -> {
                // The shock front of Astra breaks the plain into concentric
                // terraces, leaving the relatively level centre to the city.
                double r=Math.hypot(phase(u,224)-112,phase(v,224)-112);
                double rim=22*ramp((r-41)/12)*(1-ramp((r-59)/17));
                yield new Section(79+35*broad+11*medium+motif*1.21+rim+detail,0,0,0,-90);
            }
        };
    }

    static double offset(long seed,int kind,double x,double z,double broad,double medium,double detail) {
        double u=x+WorldNoise.n2(seed+71161,x,z,141)*12;
        double v=z+WorldNoise.n2(seed+71209,x,z,167)*13;
        return switch(kind){
            case 0 -> matrix(seed,u+.24*v,v-.24*u,medium);
            case 1 -> desert(seed,u,v,broad,detail);
            case 2 -> garden(seed,u,v,medium);
            case 3 -> absence(seed,u,v);
            case 4 -> loom(u,v,detail);
            case 5 -> astra(seed,x,z,u,v,detail);
            case BiomeRegions.FRONTIER -> hierarchy(seed,u,v,medium);
            default -> 0;
        };
    }
    private static double ramp(double t){
        t=Math.clamp(t,0,1);
        return t*t*(3-2*t);
    }
    private static double phase(double x,double period){return x-period*Math.floor(x/period);}
    private static double edge(double x,double period){return Math.abs(phase(x,period)-period*.5);}
    private static double matrix(long seed,double u,double v,double medium){
        int page=(int)Math.floor(u/180),row=(int)Math.floor(v/84);
        String[] a=PREFIX[Math.floorMod(WorldNoise.hash(seed,page,107,row),PREFIX.length)];
        int i=(int)(phase(u,180)/20),j=(int)(phase(v,84)/28);
        double cut=Math.max(edge(u,20)/10,edge(v,28)/14);
        double cell=a[j].charAt(i)-'0';
        double step=(cell*10+4)*(.85+medium*.27);
        return step*(1-.58*ramp((cut-.69)*3.2))-8 + (j==0?6:-2);
    }
    private static double desert(long seed,double u,double v,double broad,double detail){
        // A nested series of mesas on a windward bed of climbing dunes.
        double wind=.48*u+.88*v+8*Math.sin(u/35);
        double dune=phase(wind,36)/36;
        double sand=10*(Math.min(dune/.79,(1-dune)/.21)-.44);
        double d=WorldNoise.n2(seed+71227,u,v,78)*.68+broad*.32+detail*.05;
        return sand+15*ramp((d-.04)*11)+20*ramp((d-.28)*13)+26*ramp((d-.50)*18)-9;
    }
    private static double garden(long seed,double u,double v,double medium){
        // A common vein forks two more times into a tree of floating lobes.
        double x=phase(u,160)-80,z=phase(v,160)-80;
        long salt=WorldNoise.hash(seed,(int)Math.floor(u/160),19,(int)Math.floor(v/160));
        double angle=Math.atan2(z,x)+WorldNoise.unit(salt)*Math.PI*2;
        double r=Math.hypot(x,z),t=angle*(3+Math.floorMod(salt,3));
        double veins=Math.cos(t)*.56+Math.cos(2*t)*.29+Math.cos(4*t)*.15;
        double lobe=1-ramp((r-39-24*veins)/16);
        return 17*lobe-6+veins*6*ramp(r/26)*(1-ramp((r-54)/23))+medium*3;
    }
    private static double absence(long seed,double u,double v){
        double x=phase(u,176)-88,z=phase(v,176)-88;
        long h=WorldNoise.hash(seed,(int)Math.floor(u/176),71,(int)Math.floor(v/176));
        double r=Math.hypot(x,z),a=Math.atan2(z,x)+WorldNoise.unit(h)*Math.PI*2;
        // Erode the interior and a missing arc of every annulus. Preserve the
        // empty coast in TerrainField and leave the two levels out of register.
        double ring=1-ramp((Math.abs(r-54)-5)/14);
        return 22*ring*ramp((.78-Math.cos(a))*5)-26*(1-ramp((r-21)/18))-5;
    }
    private static double loom(double u,double v,double detail){
        double x=(u+v)*.70710678,z=(v-u)*.70710678;
        double row=phase(z,176),col=phase(x,198);
        int c=(int)(col/22),r=(int)(row/22);
        double ink=loomCell(r+1,c)?1:0;
        double weft=1-ramp((edge(z,22)-5)/6);
        double warp=1-ramp((edge(x,22)-5)/6);
        return (ink*20+3)*weft*warp + 4*Math.sin(x/17+z/48)-4+detail*1.7;
    }
    private static double astra(long seed,double x,double z,double u,double v,double detail){
        // Interference fronts between flat city blocks. Do not pile craters
        // on the 64m building plots or break their road/door alignment.
        double r=Math.hypot(phase(u,224)-112,phase(v,224)-112);
        double wave=(11*Math.cos(r*.18)+5*Math.cos(r*.36))*(1-ramp((r-78)/32));
        double street=Math.max(edge(x,64),edge(z,64));
        double wilderness=ramp((WorldNoise.n2(seed+71437,x,z,165)+.1)*3);
        return wave*(.22+.78*wilderness)+ramp((street-20)/10)*3+detail;
    }
    private static double hierarchy(long seed,double u,double v,double medium){
        double x=phase(u,156)-78,z=phase(v,156)-78;
        double r=Math.max(Math.max(Math.abs(x),Math.abs(z)),.74*(Math.abs(x)+Math.abs(z)));
        double rank=0;
        for(double size=62;size>=16;size-=22)rank+=ramp((size-r)/6);
        double tape=1-ramp((Math.abs(z+Math.sin(u/46)*6)-4)/8);
        double shift=WorldNoise.n2(seed+71471,u,v,127);
        return (rank*(11+3*shift)-9)*(1-.7*tape)-tape*10+medium*3;
    }
    // The Outer world is still a walkable survival landscape. Use low, broad
    // positive landforms, with no holes in the native aquifer or the LHO rim.
    public static double foothill(long seed,int kind,int x,int z){
        double u=x+WorldNoise.n2(seed+173,x,z,113)*6;
        double v=z+WorldNoise.n2(seed+317,x,z,91)*8;
        return switch(kind){
            case 0 -> {
                double folded=.76*u+.65*v;
                double shelf=1-ramp((edge(folded,76)-11)/19);
                yield Math.min(17,Math.max(0,(matrix(seed,u,v,0)+4)*.36)+shelf*5);
            }
            case 4 -> {
                double line=edge(u,36);
                double pluck=1-ramp((line-4)/8);
                yield Math.min(16,Math.max(0,loom(u,v,0)*.36)+pluck*4);
            }
            case 5 -> {
                double dx=phase(u,170)-85,dz=phase(v,170)-85;
                double r=Math.hypot(dx,dz);
                double ripple=1-ramp((Math.abs(r-34)-3)/10);
                // A rising, six-lobed wavefront around a quiet centre.
                yield (10+4*Math.cos(6*Math.atan2(dz,dx)))*ripple+6*(1-ramp(Math.abs(r-61)/9));
            }
            case 6 -> {
                // Alternating long and short branches on the folded forest ridges.
                double d=edge(u,96),t=phase(v+d*.84,64);
                yield (1-ramp((d-24)/18))*(9*(1-ramp(Math.abs(t-19)/13))
                        +5*(1-ramp(Math.abs(t-43)/9)))+5*(1-ramp((d-3)/9));
            }
            case 8 -> Math.max(0,descent(seed,x,z,0)*.58);
            default -> 0;
        };
    }

    static double descent(long seed,int x,int z,double detail){
        double a=x*.73+z*.68+WorldNoise.n2(seed+71491,x,z,94)*11;
        double b=x*.68-z*.73;
        // Echo the descending chevrons of the long chains in the high forest.
        double crest=phase(a+edge(b,96)*.8,68);
        return Math.floor(crest/17)*7-13-14*ramp((crest-59)/9)+detail;
    }
}
