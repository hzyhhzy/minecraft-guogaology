package dev.guogaology.world;

/** Mountain/lowland shaping before caves; existing forest relief is the baseline. */
public final class UnderworldLandforms {
    private UnderworldLandforms(){}
    public static final class Column {
        private final double[] weights;
        private final double cliffTop,cliffWall,mireTop,forestSteps,groove,root,arch;
        private final int ledge;
        public Column(long seed,int x,int z,double broad,double medium,double detail){
            weights=UnderworldRegions.weights(seed,x,z);
            double warp=WorldNoise.fbm(seed+460211,x,z,310)*29;
            double across=x*.83205+z*.55470+warp;
            double along=-x*.55470+z*.83205;
            double phase=across/176.0-Math.floor(across/176.0);
            // Paired escarpments share ledge spacing, but the opposite face is offset.
            double step=Math.floor((along+WorldNoise.n2(seed+460237,x,z,190)*25)/48);
            double offset=Math.floorMod((long)step,4)*8+(phase<.5?0:13);
            // Tall terraced escarpments provide real Y250+ rims for the giant descent
            // chains. Keep the existing drainage, fissures and staggered ledge rhythm;
            // chains attach to this shared terrain instead of building their own hills.
            double top=276+broad*20+medium*10+offset*.5;
            cliffTop=Math.clamp(Math.floor(top/15)*15,255,300)+detail*.45;
            cliffWall=(Math.abs(phase-.5)-.105)*176+WorldNoise.noise(seed+460249,x/71.0,0,z/71.0)*5;
            // Weathered shafts narrow into ribs. The upper shelves are offset
            // on alternate faces: one stair ends halfway up its counterpart.
            groove=WorldNoise.n2(seed+470077,x,z,38)*6;
            root=WorldNoise.n2(seed+470083,x,z,87)*15;
            arch=153+64*WorldNoise.n2(seed+470089,x,z,127);
            ledge=14*(int)Math.floor((across+along*.33)/42);
            forestSteps=ThemeRelief.descent(seed,x,z,detail);
            // Stepped banks outline low wetland pools, without filling the canal.
            double mire=WorldNoise.fbm(seed+460271,x,z,91)*9;
            mireTop=2.0+mire*.52+Math.floor((mire+2)/4)*3+detail*.7;
        }
        // y and ledge are integers. Choosing the nearer multiple gives the
        // absolute IEEE remainder exactly, including negative coordinates.
        private static int offset(int n,int span){
            int d=Math.abs(n%span);
            return Math.min(d,span-d);
        }
        boolean needsForestTerrain(){return weights[UnderworldRegions.FOREST]!=0;}
        public double density(double original,int y){
            double cliffs=0,forest=0;
            if(weights[UnderworldRegions.STRATA]!=0){
                double lip=5-offset(y+ledge,54)*.42;
                double flank=cliffWall+Math.max(-8,lip)+groove;
                cliffs=Math.min(cliffTop-y,flank);
                // Deep windows leave the Y250+ rim and the canyon bottom intact.
                cliffs=Math.min(cliffs,Math.max(Math.abs(y-arch)-28,Math.abs(root)-3));
            }
            double marsh=mireTop+Math.max(0,root-6)*2-y;
            if(needsForestTerrain()){
                forest=original+forestSteps*Math.clamp((y-55)/46.0,0,1)*Math.clamp((310-y)/30.0,0,1);
                double rib=6-offset(y+ledge,36)*.8;
                forest=Math.min(forest,Math.max(Math.abs(y-arch)-32,Math.abs(root)-5));
                forest+=Math.clamp((y-24)/48.,0,1)*Math.clamp((310-y)/34.,0,1)*(rib+groove*.65);
            }
            return forest*weights[UnderworldRegions.FOREST]+cliffs*weights[UnderworldRegions.STRATA]+marsh*weights[UnderworldRegions.MARSH];
        }
    }
}
