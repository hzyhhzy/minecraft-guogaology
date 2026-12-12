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
            case 0 -> Math.max(0,(matrix(seed,u,v,0)+5)*.42);
            case 4 -> Math.max(0,loom(u,v,0)*.32);
            case 5 -> {
                double r=Math.hypot(phase(u,170)-85,phase(v,170)-85);
                yield 9*(1-ramp((Math.abs(r-34)-2)/10))+5*(1-ramp(Math.abs(r-61)/9));
            }
            case 6 -> {
                // Alternating long and short branches on the folded forest ridges.
                double d=edge(u,96),t=phase(v+d*.84,64);
                yield (1-ramp((d-24)/18))*(7*(1-ramp(Math.abs(t-19)/13))
                        +4*(1-ramp(Math.abs(t-43)/9)));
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
